package it.nexus.services.impl;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.config.TimeConfig;
import it.nexus.domain.dto.ReportProjectDTO;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TutoringOutcome;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.ClosureReportRepository;
import it.nexus.repository.ClosureReportRepository.Concluded;
import it.nexus.repository.InternshipRepository;
import it.nexus.repository.InternshipRepository.ActiveInternships;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TicketRepository.JobCount;
import it.nexus.repository.TicketRepository.Wait;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.TutoringRepository.OutcomeCount;
import it.nexus.services.CurrentUserService;
import it.nexus.services.ProjectReportService;
import it.nexus.services.reports.BeneficiaryStatistics;
import it.nexus.services.reports.ProjectReportWorkbook;
import it.nexus.services.reports.ReportSheet;
import it.nexus.services.reports.ReportSheet.Column;
import it.nexus.services.reports.ReportSheet.Line;
import it.nexus.web.errors.FieldValidationException;
import it.nexus.web.errors.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProjectReportServiceImpl implements ProjectReportService {

    /** Gli stati nell'ordine del percorso, con i nomi delle schermate (gli stessi di {@code it.ts}). */
    private static final Map<TicketStatus, String> STATUS_LABELS = statusLabels();

    /** Gli esiti della presa in carico, con i nomi delle schermate. */
    private static final Map<TutoringOutcome, String> OUTCOME_LABELS = new EnumMap<>(Map.of(
            TutoringOutcome.CONCLUDED, "Concluso",
            TutoringOutcome.DROPPED_OUT, "Abbandono",
            TutoringOutcome.EMPLOYED, "Inserito al lavoro"));

    private static final List<Column> WITH_PERCENT = List.of(Column.NUMBER, Column.PERCENT);

    private final CurrentUserService currentUserService;
    private final TutoringRepository tutoringRepository;
    private final InternshipRepository internshipRepository;
    private final TicketRepository ticketRepository;
    private final ClosureReportRepository closureReportRepository;
    private final Clock clock;

    @Override
    public ReportFile generate(String projectId, LocalDate date, LocalDate from) {
        ReportProjectDTO project = currentUserService.reportProjects().stream()
                .filter(p -> p.id().equals(projectId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Progetto non trovato"));
        checkPeriod(date, from);
        Long id = TsidMapper.toInternal(project.id());
        Interval period = new Interval(from == null ? LocalDate.EPOCH : from, date);
        List<ReportSheet> sheets = new ArrayList<>(
                List.of(beneficiaries(id, date), internships(id, date), tickets(id, period)));
        sheets.addAll(new BeneficiaryStatistics(
                tutoringRepository.findPeopleInCharge(id, period.since(), period.until()), date).sheets());
        sheets.addAll(List.of(jobs(id, period), outcomes(id, period), waits(id, period)));
        byte[] content = new ProjectReportWorkbook(project.name(), date, from).write(sheets);
        // il codice è scelto dall'ADMIN: nel nome del file restano lettere, cifre, trattini e trattini bassi
        String code = project.code().replaceAll("[^A-Za-z0-9_-]", "-");
        return new ReportFile("report-%s-%s.xlsx".formatted(code, date), content);
    }

    private void checkPeriod(LocalDate date, LocalDate from) {
        if (date == null) {
            throw new FieldValidationException("date", "Scegli la data");
        }
        if (date.isAfter(LocalDate.now(clock))) {
            throw new FieldValidationException("date", "La data non può essere futura");
        }
        if (from != null && from.isAfter(date)) {
            throw new FieldValidationException("from", "«Dal» non può essere dopo «Al»");
        }
    }

    private ReportSheet beneficiaries(Long projectId, LocalDate date) {
        return new ReportSheet("Beneficiari attivi", false,
                "Le persone in carico a un Tutor del progetto alla data, compreso il giorno della chiusura della presa in "
                        + "carico. Ogni persona conta una volta.",
                List.of(Column.NUMBER),
                List.of(Line.main("Beneficiari attivi", tutoringRepository.countBeneficiariesInCharge(projectId, date))));
    }

    private ReportSheet internships(Long projectId, LocalDate date) {
        ActiveInternships count = internshipRepository.countActiveOn(projectId, date);
        return new ReportSheet("Tirocini attivi", false,
                "I tirocini già iniziati e non ancora conclusi alla data, compreso l’ultimo giorno. Vale la fine effettiva "
                        + "del report di restituzione, non la fine prevista. I tirocini sospesi quel giorno sono compresi.",
                List.of(Column.NUMBER),
                List.of(Line.main("Tirocini attivi", count.getActive()),
                        Line.detail("di cui sospesi", count.getSuspended())));
    }

    private ReportSheet tickets(Long projectId, Interval period) {
        Map<TicketStatus, Long> byStatus = new EnumMap<>(TicketStatus.class);
        ticketRepository.countInsertedByStatus(projectId, period.start(), period.end())
                .forEach(c -> byStatus.merge(TicketStatus.fromStored(c.getStatus()), c.getTotal(), Long::sum));
        List<Line> lines = new ArrayList<>();
        lines.add(Line.main("Segnalazioni inserite", byStatus.values().stream().mapToLong(Long::longValue).sum()));
        // tutti gli stati, anche con zero: i file di date diverse si confrontano riga per riga
        STATUS_LABELS.forEach((status, label) -> lines.add(Line.detail(label, byStatus.getOrDefault(status, 0L))));
        return new ReportSheet("Segnalazioni inserite", true,
                "Le segnalazioni del progetto inserite nel periodo, estremi compresi, per lo stato che avevano alla fine "
                        + "dell’ultimo giorno, non quello di oggi.",
                List.of(Column.NUMBER), List.copyOf(lines));
    }

    private ReportSheet jobs(Long projectId, Interval period) {
        Map<String, Long> byJob = ticketRepository.countInsertedByJob(projectId, period.start(), period.end()).stream()
                .collect(Collectors.toMap(JobCount::getName, JobCount::getTotal));
        long total = byJob.values().stream().mapToLong(Long::longValue).sum();
        List<Line> lines = new ArrayList<>();
        lines.add(Line.total("Segnalazioni", total));
        lines.addAll(BeneficiaryStatistics.ranking(byJob, total));
        return new ReportSheet("Mansioni richieste", true,
                "Le segnalazioni del progetto inserite nel periodo, estremi compresi, per la mansione richiesta, dalla più "
                        + "richiesta. Una mansione scritta a mano conta solo dopo la conferma del Call Center: le "
                        + "segnalazioni in attesa di approvazione non sono comprese.",
                WITH_PERCENT, List.copyOf(lines));
    }

    private ReportSheet outcomes(Long projectId, Interval period) {
        Map<TutoringOutcome, Long> closed = tutoringRepository
                .countClosedByOutcome(projectId, period.since(), period.until()).stream()
                .collect(Collectors.toMap(OutcomeCount::getOutcome, OutcomeCount::getTotal));
        long closedTotal = closed.values().stream().mapToLong(Long::longValue).sum();
        Concluded internships = closureReportRepository.countConcluded(projectId, period.since(), period.until());
        List<Line> lines = new ArrayList<>();
        lines.add(Line.total("Prese in carico chiuse", closedTotal));
        OUTCOME_LABELS.forEach((outcome, label) -> lines.add(
                Line.part(label, closed.getOrDefault(outcome, 0L), closedTotal)));
        lines.add(Line.total("Tirocini conclusi", internships.getTotal()));
        lines.add(Line.part("Con assunzione", internships.getHired(), internships.getTotal()));
        lines.add(Line.part("Senza assunzione", internships.getTotal() - internships.getHired(), internships.getTotal()));
        return new ReportSheet("Esiti", true,
                "Le prese in carico chiuse e i tirocini conclusi nel periodo, estremi compresi, anche se cominciati prima. "
                        + "Lo spostamento a un altro Tutor non è un esito e non conta. Per i tirocini vale la fine effettiva "
                        + "del report di restituzione. Le percentuali sono sul totale delle prese in carico chiuse e su "
                        + "quello dei tirocini conclusi.",
                WITH_PERCENT, List.copyOf(lines));
    }

    private ReportSheet waits(Long projectId, Interval period) {
        Wait proposal = ticketRepository.waitForProposal(projectId, period.since(), period.until());
        Wait internship = ticketRepository.waitForInternship(projectId, period.since(), period.until());
        return new ReportSheet("Tempi", true,
                "I giorni di calendario passati in media dall’inserimento della segnalazione, per le prime proposte fatte e "
                        + "per i tirocini iniziati nel periodo, estremi compresi, anche se la segnalazione è di prima. "
                        + "Accanto, su quante segnalazioni è fatta la media; senza segnalazioni la media è vuota.",
                List.of(Column.AVERAGE_DAYS, Column.TICKETS),
                List.of(Line.detail("Dalla segnalazione alla prima proposta dell’azienda", proposal.getDays(),
                                proposal.getTickets()),
                        Line.detail("Dalla segnalazione all’inizio del tirocinio", internship.getDays(),
                                internship.getTickets())));
    }

    /** Il periodo dei numeri, estremi compresi; gli istanti vanno dalla prima mezzanotte italiana a quella dopo la fine. */
    private record Interval(LocalDate since, LocalDate until) {

        Instant start() {
            return since.atStartOfDay(TimeConfig.ZONE).toInstant();
        }

        Instant end() {
            return until.plusDays(1).atStartOfDay(TimeConfig.ZONE).toInstant();
        }
    }

    private static Map<TicketStatus, String> statusLabels() {
        Map<TicketStatus, String> labels = new EnumMap<>(TicketStatus.class);
        labels.put(TicketStatus.NUOVA, "Nuova");
        labels.put(TicketStatus.IN_ATTESA_APPROVAZIONE, "In attesa di approvazione");
        labels.put(TicketStatus.IN_LAVORAZIONE, "In lavorazione");
        labels.put(TicketStatus.PROPOSTA_AZIENDA, "Proposta all’azienda");
        labels.put(TicketStatus.PROPOSTA_ACCOLTA, "Proposta accolta");
        labels.put(TicketStatus.APPUNTAMENTO, "Appuntamento");
        labels.put(TicketStatus.IN_TIROCINIO, "In tirocinio");
        labels.put(TicketStatus.FORM_RESTITUZIONE, "Report di restituzione");
        labels.put(TicketStatus.RIAPERTO, "Riaperto");
        return labels;
    }
}
