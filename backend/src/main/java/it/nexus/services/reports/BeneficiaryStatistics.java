package it.nexus.services.reports;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import it.nexus.domain.enumeration.EducationLevel;
import it.nexus.domain.enumeration.Gender;
import it.nexus.repository.TutoringRepository.PersonInCharge;
import it.nexus.services.ItalianNames;
import it.nexus.services.reports.ReportSheet.Column;
import it.nexus.services.reports.ReportSheet.Line;

/**
 * I fogli con le statistiche sulle persone in carico nel periodo (US-1412): uno per tema, ognuno con lo stesso totale.
 * Nessun incrocio tra i temi. Le voci degli elenchi chiusi ci sono tutte, anche con zero, così i file di periodi diversi
 * si confrontano riga per riga; nazionalità, zone ed enti sono dal più frequente.
 */
public final class BeneficiaryStatistics {

    private static final String PEOPLE = "Beneficiari";
    private static final String MISSING = "Non indicato";
    private static final String COUNTING = "Le persone in carico a un Tutor del progetto almeno un giorno nel periodo, "
            + "compreso il giorno della chiusura della presa in carico. Ogni persona conta una volta, con i dati che ha "
            + "oggi nella scheda.";

    private final List<PersonInCharge> people;
    private final LocalDate date;

    /** @param date ultimo giorno del periodo: l'età è quella di quel giorno */
    public BeneficiaryStatistics(List<PersonInCharge> people, LocalDate date) {
        this.people = people;
        this.date = date;
    }

    public List<ReportSheet> sheets() {
        return List.of(gender(), age(), ranked("Nazionalità", p -> ItalianNames.country(p.nationality())),
                ranked("Zona di residenza", PersonInCharge::zone), education(), driving(), law68(),
                ranked("Ente di presa in carico", PersonInCharge::careAgency));
    }

    private ReportSheet gender() {
        return sheet("Sesso", COUNTING, List.of(
                part("Maschio", p -> p.gender() == Gender.M),
                part("Femmina", p -> p.gender() == Gender.F),
                part("Altro", p -> p.gender() == Gender.ALTRO),
                part("Preferisce non dichiarare", p -> p.gender() == Gender.NON_DICHIARATO)));
    }

    private ReportSheet age() {
        return sheet("Fasce d’età", COUNTING + " L’età è quella compiuta l’ultimo giorno del periodo; se nella scheda c’è "
                + "solo l’anno di nascita, è l’anno dell’ultimo giorno meno quello di nascita.", List.of(
                        part("Fino a 24 anni", p -> age(p) <= 24),
                        part("Da 25 a 34 anni", p -> age(p) >= 25 && age(p) <= 34),
                        part("Da 35 a 44 anni", p -> age(p) >= 35 && age(p) <= 44),
                        part("Da 45 a 54 anni", p -> age(p) >= 45 && age(p) <= 54),
                        part("55 anni e oltre", p -> age(p) >= 55)));
    }

    private int age(PersonInCharge person) {
        return person.birthDate() == null ? date.getYear() - person.birthYear()
                : Period.between(person.birthDate(), date).getYears();
    }

    private ReportSheet education() {
        List<Line> lines = new ArrayList<>(Arrays.stream(EducationLevel.values())
                .map(level -> part(ItalianNames.education(level), p -> p.educationLevel() == level))
                .toList());
        lines.add(part(MISSING, p -> p.educationLevel() == null));
        return sheet("Titolo di studio", COUNTING, lines);
    }

    /** Due dati nello stesso foglio: le voci si leggono da sole, senza guardare a quale gruppo appartengono. */
    private ReportSheet driving() {
        return sheet("Patente e veicolo proprio", COUNTING + " La patente e il veicolo sono due dati separati: le "
                + "percentuali di ognuno fanno il 100%.", List.of(
                        part("Con la patente", p -> Boolean.TRUE.equals(p.drivingLicense())),
                        part("Senza patente", p -> Boolean.FALSE.equals(p.drivingLicense())),
                        part("Patente non indicata", p -> p.drivingLicense() == null),
                        part("Con un veicolo proprio", p -> Boolean.TRUE.equals(p.vehicle())),
                        part("Senza veicolo proprio", p -> Boolean.FALSE.equals(p.vehicle())),
                        part("Veicolo non indicato", p -> p.vehicle() == null)));
    }

    private ReportSheet law68() {
        return sheet("Legge 68 del 1999", COUNTING, List.of(
                part("Iscritti al collocamento mirato", p -> Boolean.TRUE.equals(p.law68())),
                part("Non iscritti", p -> Boolean.FALSE.equals(p.law68())),
                part(MISSING, p -> p.law68() == null)));
    }

    /** Un foglio con le sole voci presenti, dalla più frequente; «Non indicato» in fondo, anche con zero. */
    private ReportSheet ranked(String name, Function<PersonInCharge, String> value) {
        Map<String, Long> counts = people.stream().map(value).filter(v -> v != null)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        List<Line> lines = new ArrayList<>(ranking(counts, people.size()));
        lines.add(part(MISSING, p -> value.apply(p) == null));
        return sheet(name, COUNTING, lines);
    }

    /** Le voci dalla più frequente, a parità in ordine alfabetico. */
    public static List<Line> ranking(Map<String, Long> counts, long total) {
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(e -> e.getKey().toLowerCase(Locale.ITALIAN)))
                .map(e -> Line.part(e.getKey(), e.getValue(), total))
                .toList();
    }

    private Line part(String label, Predicate<PersonInCharge> matches) {
        return Line.part(label, people.stream().filter(matches).count(), people.size());
    }

    private ReportSheet sheet(String name, String counting, List<Line> parts) {
        List<Line> lines = new ArrayList<>();
        lines.add(Line.total(PEOPLE, people.size()));
        lines.addAll(parts);
        return new ReportSheet(name, true, counting, List.of(Column.NUMBER, Column.PERCENT), List.copyOf(lines));
    }
}
