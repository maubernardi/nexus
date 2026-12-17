package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayInputStream;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import io.hypersistence.tsid.TSID;
import it.nexus.TestcontainersConfiguration;
import it.nexus.config.TimeConfig;
import it.nexus.config.security.MockHeaderAuthenticationFilter;
import it.nexus.domain.AppUser;
import it.nexus.domain.Beneficiary;
import it.nexus.domain.Internship;
import it.nexus.domain.Project;
import it.nexus.domain.SupervisorProject;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Ticket;
import it.nexus.domain.Tutoring;
import it.nexus.domain.UserProject;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TutoringOutcome;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.InternshipRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.SupervisorProjectRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;
import jakarta.persistence.EntityManager;

/** Report dei numeri di un progetto (US-1411): chi lo scarica, come si conta alla data e che cosa c'è nel file. */
@SpringBootTest
@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, WorkflowScenarios.class})
class ProjectReportIT {

    private static final String USER = MockHeaderAuthenticationFilter.HEADER;
    private static final String SUPERVISOR = "supervisore";

    @Autowired MockMvc mockMvc;
    @Autowired WorkflowScenarios scenarios;
    @Autowired AppUserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired UserProjectRepository userProjects;
    @Autowired SupervisorProjectRepository supervisorProjects;
    @Autowired TicketRepository tickets;
    @Autowired TutoringRepository tutorings;
    @Autowired InternshipRepository internships;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager em;

    private Actors actors;
    private Place place;
    private Project polis;
    private Project gol;

    @BeforeEach
    void setUp() {
        actors = scenarios.actors();
        place = scenarios.place();
        gol = scenarios.project("GOL", actors.tutor1(), actors.tutor2());
        polis = scenarios.project("POLIS", actors.tutor1(), actors.tutor2());
        AppUser supervisor = users.save(
                TestEntities.user(SUPERVISOR, Role.SUPERVISOR, "00000000-0000-4000-8000-000000000006"));
        supervisorProjects.saveAndFlush(new SupervisorProject(supervisor, polis));
    }

    // --- chi lo scarica

    @Test
    void supervisore_soloISuoiProgetti() throws Exception {
        report(SUPERVISOR, polis, "2026-06-10", null)
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=\"report-%s-2026-06-10.xlsx\"".formatted(polis.getCode())))
                .andExpect(header().string("Cache-Control", "no-store"));
        report(SUPERVISOR, gol, "2026-06-10", null).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/reports/projects/0000000000000").param("date", "2026-06-10")
                .header(USER, SUPERVISOR)).andExpect(status().isNotFound());
    }

    @Test
    void coordinatore_soloIProgettiCheCoordina() throws Exception {
        coordinates(actors.tutor1(), gol);

        mockMvc.perform(get("/api/v1/me/report-projects").header(USER, "tutor1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains(gol.getCode())));
        report("tutor1", gol, "2026-06-10", null).andExpect(status().isOk());
        report("tutor1", polis, "2026-06-10", null).andExpect(status().isNotFound());
        // progetti di Supervisore rimasti a chi non ha il ruolo (US-1410): non contano
        supervisorProjects.saveAndFlush(new SupervisorProject(actors.tutor1(), polis));
        report("tutor1", polis, "2026-06-10", null).andExpect(status().isNotFound());
    }

    @Test
    void tutorCheNonCoordina_nessunProgetto() throws Exception {
        mockMvc.perform(get("/api/v1/me/report-projects").header(USER, "tutor1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", empty()));
        report("tutor1", gol, "2026-06-10", null).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"operatore.cc", "admin"})
    void operatoreEAdmin_no(String user) throws Exception {
        report(user, polis, "2026-06-10", null).andExpect(status().isForbidden());
    }

    @Test
    void progettoDisattivato_restaScaricabile() throws Exception {
        polis.setActive(false);
        projects.saveAndFlush(polis);
        report(SUPERVISOR, polis, "2026-06-10", null).andExpect(status().isOk());
    }

    @Test
    void periodoNonValido_erroreSulCampo() throws Exception {
        LocalDate today = LocalDate.now(TimeConfig.ZONE);
        report(SUPERVISOR, polis, null, null)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors[0].field").value("date"));
        report(SUPERVISOR, polis, today.plusDays(1).toString(), null)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors[0].field").value("date"));
        report(SUPERVISOR, polis, "2026-06-10", "2026-06-11")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors[0].field").value("from"));
        report(SUPERVISOR, polis, "10/06/2026", null).andExpect(status().isBadRequest());
        report(SUPERVISOR, polis, today.toString(), today.toString()).andExpect(status().isOk());
    }

    // --- beneficiari attivi

    @ParameterizedTest
    @CsvSource({"2026-05-31, 0", "2026-06-01, 1", "2026-06-10, 1", "2026-06-11, 0"})
    void beneficiariAttivi_estremiCompresi(String date, long expected) throws Exception {
        Beneficiary person = scenarios.beneficiary(actors.tutor1(), place);
        inCharge(person, actors.tutor1(), polis, "2026-06-01", "2026-06-10");
        // di un altro progetto: mai
        inCharge(scenarios.beneficiary(actors.tutor1(), place), actors.tutor1(), gol, "2026-01-01", null);

        assertThat(numbers(polis, date, null, "Beneficiari attivi")).containsEntry("Beneficiari attivi", expected);
    }

    @Test
    void beneficiariAttivi_chiPassaDaUnTutorAllAltro_contaUnaVolta() throws Exception {
        Beneficiary person = scenarios.beneficiary(actors.tutor1(), place);
        inCharge(person, actors.tutor1(), polis, "2026-06-01", "2026-06-10");
        inCharge(person, actors.tutor2(), polis, "2026-06-10", null);
        inCharge(scenarios.beneficiary(actors.tutor1(), place), actors.tutor1(), polis, "2026-06-05", null);

        assertThat(numbers(polis, "2026-06-10", null, "Beneficiari attivi")).containsEntry("Beneficiari attivi", 2L);
    }

    // --- tirocini attivi

    @ParameterizedTest
    @CsvSource({"2026-04-30, 0", "2026-05-01, 1", "2026-06-15, 1", "2026-06-16, 0", "2026-06-30, 0"})
    void tirocinioConcluso_valeLaFineEffettiva(String date, long expected) throws Exception {
        Ticket ticket = internship(polis, TicketStatus.FORM_RESTITUZIONE, "2026-05-01", "2026-06-30");
        closure(ticket, "2026-06-15", "2026-06-20T10:00");

        assertThat(numbers(polis, date, null, "Tirocini attivi")).containsEntry("Tirocini attivi", expected);
    }

    @Test
    void tirocinioOltreLaFinePrevista_restaAttivo_eQuelloCheDeveIniziareNo() throws Exception {
        internship(polis, TicketStatus.IN_TIROCINIO, "2026-01-01", "2026-03-31");
        internship(polis, TicketStatus.IN_TIROCINIO, "2026-06-11", "2026-12-31");
        // solo appuntamento: la scheda c'è già ma il tirocinio non è avviato
        internship(polis, TicketStatus.APPUNTAMENTO, "2026-06-01", "2026-12-31");
        internship(gol, TicketStatus.IN_TIROCINIO, "2026-01-01", "2026-12-31");

        assertThat(numbers(polis, "2026-06-10", null, "Tirocini attivi"))
                .containsEntry("Tirocini attivi", 1L).containsEntry("di cui sospesi", 0L);
    }

    @ParameterizedTest
    @CsvSource({"2026-06-07, 0", "2026-06-08, 1", "2026-06-12, 1", "2026-06-13, 0"})
    void tirocinioSospeso_contaTraGliAttivi(String date, long suspended) throws Exception {
        Ticket ticket = internship(polis, TicketStatus.IN_TIROCINIO, "2026-05-01", "2026-12-31");
        Internship internship = internships.findByTicketId(ticket.getId()).orElseThrow();
        internship.addSuspension(LocalDate.parse("2026-06-08"), LocalDate.parse("2026-06-12"));
        internships.saveAndFlush(internship);
        internship(polis, TicketStatus.IN_TIROCINIO, "2026-05-01", "2026-12-31");

        assertThat(numbers(polis, date, null, "Tirocini attivi"))
                .containsEntry("Tirocini attivi", 2L).containsEntry("di cui sospesi", suspended);
    }

    @ParameterizedTest
    @CsvSource({"2026-05-03, 0", "2026-05-04, 1", "2026-06-20, 1", "2026-06-21, 0"})
    void dateMancanti_valgonoLAvvioEIlReport(String date, long expected) throws Exception {
        Ticket ticket = internship(polis, TicketStatus.FORM_RESTITUZIONE, null, null);
        // mezzanotte e mezza del 4 maggio in Italia: in UTC è ancora il 3
        history(ticket, TicketStatus.IN_TIROCINIO, "2026-05-04T00:30");
        closure(ticket, null, "2026-06-20T23:30");

        assertThat(numbers(polis, date, null, "Tirocini attivi")).containsEntry("Tirocini attivi", expected);
    }

    // --- segnalazioni inserite

    @Test
    void segnalazioni_perStatoAllaData_nonDiOggi() throws Exception {
        Ticket moved = ticket(polis, TicketStatus.PROPOSTA_AZIENDA, "2026-06-03T09:00");
        history(moved, TicketStatus.NUOVA, "2026-06-03T09:00");
        history(moved, TicketStatus.IN_LAVORAZIONE, "2026-06-05T09:00");
        history(moved, TicketStatus.PROPOSTA_AZIENDA, "2026-06-12T09:00");
        Ticket still = ticket(polis, TicketStatus.NUOVA, "2026-06-04T09:00");
        history(still, TicketStatus.NUOVA, "2026-06-04T09:00");
        ticket(gol, TicketStatus.NUOVA, "2026-06-04T09:00");

        assertThat(numbers(polis, "2026-06-04", null, "Segnalazioni inserite"))
                .containsEntry("Segnalazioni inserite", 2L).containsEntry("Nuova", 2L);
        assertThat(numbers(polis, "2026-06-10", null, "Segnalazioni inserite"))
                .containsEntry("Nuova", 1L).containsEntry("In lavorazione", 1L)
                .containsEntry("Proposta all’azienda", 0L);
        assertThat(numbers(polis, "2026-06-12", null, "Segnalazioni inserite"))
                .containsEntry("In lavorazione", 0L).containsEntry("Proposta all’azienda", 1L);
    }

    @Test
    void segnalazioni_delPeriodo_secondoLOraItaliana() throws Exception {
        ticket(polis, TicketStatus.NUOVA, "2026-05-31T23:59");
        ticket(polis, TicketStatus.NUOVA, "2026-06-01T00:01");
        ticket(polis, TicketStatus.NUOVA, "2026-06-10T23:59");
        ticket(polis, TicketStatus.NUOVA, "2026-06-11T00:01");

        assertThat(numbers(polis, "2026-06-10", "2026-06-01", "Segnalazioni inserite"))
                .containsEntry("Segnalazioni inserite", 2L);
        assertThat(numbers(polis, "2026-06-10", null, "Segnalazioni inserite"))
                .containsEntry("Segnalazioni inserite", 3L);
    }

    @Test
    void segnalazioni_conLoStoricoCheComincaDopo_ilSuoPrimoStato() throws Exception {
        Ticket ticket = ticket(polis, TicketStatus.IN_LAVORAZIONE, "2026-06-01T09:00");
        history(ticket, TicketStatus.NUOVA, "2026-06-20T09:00");
        history(ticket, TicketStatus.IN_LAVORAZIONE, "2026-06-21T09:00");
        ticket(polis, TicketStatus.RIAPERTO, "2026-06-01T09:00");

        assertThat(numbers(polis, "2026-06-10", null, "Segnalazioni inserite"))
                .containsEntry("Nuova", 1L).containsEntry("In lavorazione", 0L).containsEntry("Riaperto", 1L);
    }

    // --- il file

    @Test
    void file_treFogliConProgettoEDate_senzaPersone() throws Exception {
        Beneficiary person = scenarios.beneficiary(actors.tutor1(), place);
        inCharge(person, actors.tutor1(), polis, "2026-06-01", null);

        try (XSSFWorkbook workbook = workbook(polis, "2026-06-10", "2026-06-01")) {
            assertThat(workbook.getNumberOfSheets()).isEqualTo(3);
            assertThat(workbook.getSheetName(0)).isEqualTo("Beneficiari attivi");
            assertThat(workbook.getSheetName(1)).isEqualTo("Tirocini attivi");
            assertThat(workbook.getSheetName(2)).isEqualTo("Segnalazioni inserite");
            StringBuilder all = new StringBuilder();
            for (Sheet sheet : workbook) {
                assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo(sheet.getSheetName());
                assertThat(sheet.getRow(1).getCell(0).getStringCellValue()).isEqualTo("Progetto: " + polis.getName());
                assertThat(sheet.getNumMergedRegions()).isZero();
                sheet.forEach(row -> row.forEach(cell -> all.append(cell).append('\n')));
            }
            assertThat(workbook.getSheetAt(0).getRow(2).getCell(0).getStringCellValue()).isEqualTo("Alla data");
            assertThat(workbook.getSheetAt(0).getRow(2).getCell(1).getLocalDateTimeCellValue().toLocalDate())
                    .isEqualTo("2026-06-10");
            assertThat(workbook.getSheetAt(2).getRow(2).getCell(1).getLocalDateTimeCellValue().toLocalDate())
                    .isEqualTo("2026-06-01");
            assertThat(all).doesNotContain(person.getFirstName()).doesNotContain(person.getLastName());
        }
    }

    @Test
    void progettoSenzaAttivita_tuttiGliStatiAZero() throws Exception {
        try (XSSFWorkbook workbook = workbook(polis, "2026-06-10", null)) {
            assertThat(workbook.getSheetAt(2).getRow(2).getCell(1).getStringCellValue()).isEqualTo("inizio");
            assertThat(numbers(workbook.getSheetAt(0))).containsExactly(Map.entry("Beneficiari attivi", 0L));
            assertThat(numbers(workbook.getSheetAt(1)))
                    .containsExactly(Map.entry("Tirocini attivi", 0L), Map.entry("di cui sospesi", 0L));
            Map<String, Long> byStatus = numbers(workbook.getSheetAt(2));
            assertThat(byStatus.keySet()).containsExactly("Segnalazioni inserite", "Nuova", "In attesa di approvazione",
                    "In lavorazione", "Proposta all’azienda", "Proposta accolta", "Appuntamento", "In tirocinio",
                    "Report di restituzione", "Riaperto");
            assertThat(byStatus.values()).containsOnly(0L);
        }
    }

    // --- strumenti

    private ResultActions report(String user, Project project, String date, String from) throws Exception {
        MockHttpServletRequestBuilder request =
                get("/api/v1/reports/projects/" + TsidMapper.toExternal(project.getId())).header(USER, user);
        if (date != null) {
            request.param("date", date);
        }
        if (from != null) {
            request.param("from", from);
        }
        em.flush();
        return mockMvc.perform(request);
    }

    private XSSFWorkbook workbook(Project project, String date, String from) throws Exception {
        byte[] content = report(SUPERVISOR, project, date, from).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        return new XSSFWorkbook(new ByteArrayInputStream(content));
    }

    private Map<String, Long> numbers(Project project, String date, String from, String sheet) throws Exception {
        try (XSSFWorkbook workbook = workbook(project, date, from)) {
            return numbers(workbook.getSheet(sheet));
        }
    }

    /** Le righe dopo «Voce | Numero» fino alla prima vuota. */
    private static Map<String, Long> numbers(Sheet sheet) {
        Map<String, Long> numbers = new LinkedHashMap<>();
        int r = 0;
        while (sheet.getRow(r) == null || !"Voce".equals(sheet.getRow(r).getCell(0).getStringCellValue())) {
            r++;
        }
        for (Row row = sheet.getRow(++r); row != null; row = sheet.getRow(++r)) {
            Cell value = row.getCell(1);
            assertThat(value.getCellType()).isEqualTo(CellType.NUMERIC);
            numbers.put(row.getCell(0).getStringCellValue(), (long) value.getNumericCellValue());
        }
        return numbers;
    }

    private void coordinates(AppUser tutor, Project project) {
        UserProject assignment = userProjects.findByUserIdWithProject(tutor.getId()).stream()
                .filter(up -> up.getProject().getId().equals(project.getId())).findFirst().orElseThrow();
        assignment.setCoordinator(true);
        userProjects.saveAndFlush(assignment);
    }

    private void inCharge(Beneficiary person, AppUser tutor, Project project, String from, String to) {
        Tutoring tutoring = tutorings.saveAndFlush(new Tutoring(person, project, tutor, LocalDate.parse(from)));
        if (to != null) {
            tutoring.close(LocalDate.parse(to), TutoringOutcome.CONCLUDED);
            tutorings.saveAndFlush(tutoring);
        }
    }

    private Ticket ticket(Project project, TicketStatus status, String created) {
        Ticket ticket = TestEntities.ticket(actors.tutor1(), project, scenarios.beneficiary(actors.tutor1(), place),
                place.category());
        ticket.setStatus(status);
        Ticket saved = tickets.saveAndFlush(ticket);
        jdbc.update("UPDATE ticket SET created_at = ? WHERE id = ?", at(created), saved.getId());
        return saved;
    }

    private Ticket internship(Project project, TicketStatus status, String start, String expectedEnd) {
        Ticket ticket = ticket(project, status, "2025-12-01T09:00");
        Internship internship = new Internship(ticket);
        internship.setStartDate(start == null ? null : LocalDate.parse(start));
        internship.setExpectedEndDate(expectedEnd == null ? null : LocalDate.parse(expectedEnd));
        internships.saveAndFlush(internship);
        return ticket;
    }

    private void history(Ticket ticket, TicketStatus to, String when) {
        jdbc.update("""
                INSERT INTO ticket_status_history (id, ticket_id, to_status, created_at, created_by, updated_at, updated_by)
                VALUES (?, ?, ?, ?, 'test', now(), 'test')
                """, TSID.fast().toLong(), ticket.getId(), to.name(), at(when));
    }

    /** Il report di restituzione, con JDBC: dopo l'invio non si modifica, nemmeno nella data dell'invio (V26). */
    private void closure(Ticket ticket, String actualEnd, String sent) {
        jdbc.update("""
                INSERT INTO closure_report (id, ticket_id, actual_end_date, company_satisfaction, beneficiary_satisfaction,
                                            hired, no_hire_reason_id, job_slot_still_available, created_at, created_by)
                VALUES (?, ?, ?, 4, 4, false, (SELECT min(id) FROM no_hire_reason), true, ?, 'test')
                """, TSID.fast().toLong(), ticket.getId(), actualEnd == null ? null : Date.valueOf(actualEnd), at(sent));
    }

    /** Istante di un'ora italiana. */
    private static Timestamp at(String local) {
        return Timestamp.from(LocalDateTime.parse(local).atZone(TimeConfig.ZONE).toInstant());
    }
}
