package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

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
import it.nexus.domain.CareAgency;
import it.nexus.domain.Internship;
import it.nexus.domain.JobCategory;
import it.nexus.domain.Project;
import it.nexus.domain.SupervisorProject;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Ticket;
import it.nexus.domain.Tutoring;
import it.nexus.domain.UserProject;
import it.nexus.domain.Zone;
import it.nexus.domain.enumeration.EducationLevel;
import it.nexus.domain.enumeration.Gender;
import it.nexus.domain.enumeration.LicenseType;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TutoringOutcome;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.AppUserRepository;
import it.nexus.repository.InternshipRepository;
import it.nexus.repository.JobCategoryRepository;
import it.nexus.repository.ProjectRepository;
import it.nexus.repository.SupervisorProjectRepository;
import it.nexus.repository.TicketRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.repository.ZoneRepository;
import it.nexus.support.WorkflowScenarios;
import it.nexus.support.WorkflowScenarios.Actors;
import it.nexus.support.WorkflowScenarios.Place;
import jakarta.persistence.EntityManager;

/** Report di un progetto (US-1411, US-1412): chi lo scarica, come si conta e che cosa c'è nel file. */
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
    @Autowired ZoneRepository zones;
    @Autowired JobCategoryRepository categories;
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
    void file_unFoglioPerTema_conProgettoEDate_senzaPersone() throws Exception {
        Beneficiary person = scenarios.beneficiary(actors.tutor1(), place);
        inCharge(person, actors.tutor1(), polis, "2026-06-01", null);

        try (XSSFWorkbook workbook = workbook(polis, "2026-06-10", "2026-06-01")) {
            List<String> names = new ArrayList<>();
            StringBuilder all = new StringBuilder();
            for (Sheet sheet : workbook) {
                names.add(sheet.getSheetName());
                assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo(sheet.getSheetName());
                assertThat(sheet.getRow(1).getCell(0).getStringCellValue()).isEqualTo("Progetto: " + polis.getName());
                assertThat(sheet.getNumMergedRegions()).isZero();
                sheet.forEach(row -> row.forEach(cell -> all.append(cell).append('\n')));
            }
            assertThat(names).containsExactly("Beneficiari attivi", "Tirocini attivi", "Segnalazioni inserite", "Sesso",
                    "Fasce d’età", "Nazionalità", "Zona di residenza", "Titolo di studio", "Patente e veicolo proprio",
                    "Legge 68 del 1999", "Ente di presa in carico", "Mansioni richieste", "Esiti", "Tempi");
            assertThat(workbook.getSheetAt(0).getRow(2).getCell(0).getStringCellValue()).isEqualTo("Alla data");
            assertThat(workbook.getSheetAt(0).getRow(2).getCell(1).getLocalDateTimeCellValue().toLocalDate())
                    .isEqualTo("2026-06-10");
            for (Sheet sheet : List.of(workbook.getSheet("Segnalazioni inserite"), workbook.getSheet("Sesso"),
                    workbook.getSheet("Tempi"))) {
                assertThat(sheet.getRow(2).getCell(1).getLocalDateTimeCellValue().toLocalDate()).isEqualTo("2026-06-01");
                assertThat(sheet.getRow(3).getCell(1).getLocalDateTimeCellValue().toLocalDate()).isEqualTo("2026-06-10");
            }
            assertThat(all).doesNotContain(person.getFirstName()).doesNotContain(person.getLastName());
        }
    }

    @Test
    void progettoSenzaAttivita_tuttoAZero_percentualiEMedieVuote() throws Exception {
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
            for (int i = 3; i < 13; i++) {
                assertThat(table(workbook.getSheetAt(i)).values()).as(workbook.getSheetName(i))
                        .isNotEmpty().containsOnly(Arrays.asList(0.0, null));
            }
            assertThat(table(workbook.getSheet("Zona di residenza")).keySet()).containsExactly("Beneficiari", "Non indicato");
            assertThat(table(workbook.getSheet("Mansioni richieste")).keySet()).containsExactly("Segnalazioni");
            assertThat(table(workbook.getSheet("Tempi")).values()).containsOnly(Arrays.asList(null, 0.0));
        }
    }

    // --- statistiche: le persone in carico nel periodo

    @ParameterizedTest
    @CsvSource({
        // in carico dal 20/05 al 10/06: basta un giorno nel periodo, compreso quello della chiusura
        "2026-05-19, , 0", "2026-05-20, , 1", "2026-06-30, , 1",
        "2026-06-30, 2026-06-10, 1", "2026-06-30, 2026-06-11, 0", "2026-06-05, 2026-06-01, 1"})
    void statistiche_chiEraInCaricoAlmenoUnGiorno(String date, String from, double expected) throws Exception {
        inCharge(scenarios.beneficiary(actors.tutor1(), place), actors.tutor1(), polis, "2026-05-20", "2026-06-10");
        inCharge(scenarios.beneficiary(actors.tutor1(), place), actors.tutor1(), gol, "2026-01-01", null);

        try (XSSFWorkbook workbook = workbook(polis, date, from)) {
            // gli otto fogli sulle persone hanno lo stesso totale
            for (int i = 3; i < 11; i++) {
                assertThat(table(workbook.getSheetAt(i)).get("Beneficiari").getFirst()).isEqualTo(expected);
            }
        }
    }

    @Test
    void statistiche_duePreseInCarico_unaPersona() throws Exception {
        Beneficiary person = scenarios.beneficiary(actors.tutor1(), place);
        inCharge(person, actors.tutor1(), polis, "2026-05-01", "2026-05-20");
        inCharge(person, actors.tutor2(), polis, "2026-05-20", null);

        assertThat(table(polis, "2026-06-10", null, "Sesso"))
                .containsEntry("Beneficiari", List.of(1.0, 1.0)).containsEntry("Maschio", List.of(1.0, 1.0));
    }

    @Test
    void statistiche_vociPercentualiEDatiMancanti() throws Exception {
        Zone other = zones.save(TestEntities.zone("Z_REPORT"));
        CareAgency agency = scenarios.careAgency();
        person(b -> {
            b.setGender(Gender.F);
            b.setNationality("RO");
            b.setResidenceZone(other);
            b.setEducationLevel(EducationLevel.DIPLOMA);
            b.setLicenseTypes(LicenseType.B);
            b.setHasVehicle(true);
            b.setHasLaw68(true);
            b.setCareAgency(agency);
        });
        person(b -> {
            b.setGender(Gender.NON_DICHIARATO);
            b.setNationality("IT");
            b.setEducationLevel(EducationLevel.DIPLOMA);
            b.setLicenseTypes();
            b.setHasVehicle(false);
            b.setHasLaw68(false);
        });
        person(b -> b.setNationality("IT"));
        person(b -> b.setResidenceZone(null));

        try (XSSFWorkbook workbook = workbook(polis, "2026-06-10", null)) {
            assertThat(table(workbook.getSheet("Sesso"))).containsExactly(
                    entry("Beneficiari", List.of(4.0, 1.0)), entry("Maschio", List.of(2.0, 0.5)),
                    entry("Femmina", List.of(1.0, 0.25)), entry("Altro", List.of(0.0, 0.0)),
                    entry("Preferisce non dichiarare", List.of(1.0, 0.25)));
            // dal più frequente, con il nome italiano del Paese, e chi non ha il dato in fondo
            assertThat(table(workbook.getSheet("Nazionalità"))).containsExactly(
                    entry("Beneficiari", List.of(4.0, 1.0)), entry("Italia", List.of(2.0, 0.5)),
                    entry("Romania", List.of(1.0, 0.25)), entry("Non indicato", List.of(1.0, 0.25)));
            assertThat(table(workbook.getSheet("Zona di residenza"))).containsExactly(
                    entry("Beneficiari", List.of(4.0, 1.0)), entry(place.zone().getName(), List.of(2.0, 0.5)),
                    entry(other.getName(), List.of(1.0, 0.25)), entry("Non indicato", List.of(1.0, 0.25)));
            assertThat(table(workbook.getSheet("Titolo di studio"))).hasSize(11)
                    .containsEntry("Diploma di scuola superiore", List.of(2.0, 0.5))
                    .containsEntry("Dottorato", List.of(0.0, 0.0)).containsEntry("Non indicato", List.of(2.0, 0.5));
            assertThat(table(workbook.getSheet("Patente e veicolo proprio"))).containsExactly(
                    entry("Beneficiari", List.of(4.0, 1.0)), entry("Con la patente", List.of(1.0, 0.25)),
                    entry("Senza patente", List.of(1.0, 0.25)), entry("Patente non indicata", List.of(2.0, 0.5)),
                    entry("Con un veicolo proprio", List.of(1.0, 0.25)), entry("Senza veicolo proprio", List.of(1.0, 0.25)),
                    entry("Veicolo non indicato", List.of(2.0, 0.5)));
            assertThat(table(workbook.getSheet("Legge 68 del 1999"))).containsExactly(
                    entry("Beneficiari", List.of(4.0, 1.0)), entry("Iscritti al collocamento mirato", List.of(1.0, 0.25)),
                    entry("Non iscritti", List.of(1.0, 0.25)), entry("Non indicato", List.of(2.0, 0.5)));
            assertThat(table(workbook.getSheet("Ente di presa in carico"))).containsExactly(
                    entry("Beneficiari", List.of(4.0, 1.0)), entry(agency.getName(), List.of(1.0, 0.25)),
                    entry("Non indicato", List.of(3.0, 0.75)));
            // numeri veri con il loro formato, non testo
            Row row = workbook.getSheet("Sesso").getRow(7);
            assertThat(row.getCell(1).getCellStyle().getDataFormatString()).isEqualTo("#,##0");
            assertThat(row.getCell(2).getCellStyle().getDataFormatString()).isEqualTo("0.0%");
        }
    }

    @ParameterizedTest
    @CsvSource({
        // con la data di nascita, l'età compiuta quel giorno
        "2001-06-11, , Fino a 24 anni", "2001-06-10, , Da 25 a 34 anni", "1991-06-11, , Da 25 a 34 anni",
        "1991-06-10, , Da 35 a 44 anni", "1981-06-10, , Da 45 a 54 anni", "1971-06-11, , Da 45 a 54 anni",
        "1971-06-10, , 55 anni e oltre",
        // con il solo anno, la differenza degli anni
        ", 2002, Fino a 24 anni", ", 2001, Da 25 a 34 anni", ", 1971, 55 anni e oltre"})
    void fasceDiEta_conLaDataDiNascitaSeCE(LocalDate birthDate, Integer birthYear, String expected) throws Exception {
        person(b -> {
            if (birthDate == null) {
                b.setBirthYear(birthYear);
            } else {
                b.setBirthDate(birthDate);
            }
        });
        Map<String, List<Double>> ages = table(polis, "2026-06-10", null, "Fasce d’età");
        assertThat(ages).hasSize(6).containsEntry(expected, List.of(1.0, 1.0));
        assertThat(ages.values().stream().filter(v -> v.getFirst() > 0)).hasSize(2);
    }

    // --- statistiche: mansioni, esiti e tempi

    @Test
    void mansioni_soloQuelleDelCatalogo_dallaPiuRichiesta() throws Exception {
        JobCategory cook = categories.save(new JobCategory("R_CUOCO", "Aiuto cuoco di prova"));
        JobCategory gardener = categories.save(new JobCategory("R_GIARDINIERE", "Giardiniere di prova"));
        requesting(gardener, "2026-06-02T09:00");
        requesting(cook, "2026-06-03T09:00");
        requesting(gardener, "2026-06-10T23:59");
        requesting(cook, "2026-06-11T00:01");
        Ticket pending = ticket(polis, TicketStatus.IN_ATTESA_APPROVAZIONE, "2026-06-04T09:00");
        pending.setRequestedJobCategory(null);
        pending.setRequestedJobFreeText("Tecnico del suono");
        tickets.saveAndFlush(pending);

        try (XSSFWorkbook workbook = workbook(polis, "2026-06-10", "2026-06-01")) {
            assertThat(table(workbook.getSheet("Mansioni richieste"))).containsExactly(
                    entry("Segnalazioni", List.of(3.0, 1.0)), entry("Giardiniere di prova", List.of(2.0, 2.0 / 3)),
                    entry("Aiuto cuoco di prova", List.of(1.0, 1.0 / 3)));
        }
        // il Call Center l'ha approvata: ora è nel catalogo e conta
        pending.setRequestedJobFreeText(null);
        pending.setRequestedJobCategory(categories.save(new JobCategory("R_SUONO", "Tecnico del suono")));
        tickets.saveAndFlush(pending);
        assertThat(table(polis, "2026-06-10", "2026-06-01", "Mansioni richieste"))
                .containsEntry("Tecnico del suono", List.of(1.0, 0.25));
    }

    @Test
    void esiti_avvenutiNelPeriodo_ancheSeCominciatiPrima() throws Exception {
        closed("2026-05-31", TutoringOutcome.DROPPED_OUT);
        closed("2026-06-01", TutoringOutcome.EMPLOYED);
        closed("2026-06-10", TutoringOutcome.CONCLUDED);
        closed("2026-06-11", TutoringOutcome.CONCLUDED);
        // lo spostamento a un altro Tutor non è un esito: il percorso continua (US-1409)
        closed("2026-06-05", TutoringOutcome.TRANSFERRED);
        inCharge(scenarios.beneficiary(actors.tutor1(), place), actors.tutor1(), polis, "2026-06-02", null);
        for (String end : List.of("2026-05-31", "2026-06-01", "2026-06-05", "2026-06-11")) {
            closure(internship(polis, TicketStatus.FORM_RESTITUZIONE, "2026-02-01", "2026-12-31"), end, "2026-06-12T10:00");
        }
        hired(internship(polis, TicketStatus.FORM_RESTITUZIONE, "2026-02-01", "2026-12-31"), "2026-06-10");
        // senza la fine effettiva (prima di US-1009) vale l'invio, che in Italia è già l'11 giugno
        closure(internship(polis, TicketStatus.FORM_RESTITUZIONE, null, null), null, "2026-06-11T00:30");
        closure(internship(polis, TicketStatus.FORM_RESTITUZIONE, null, null), null, "2026-06-10T23:30");

        assertThat(table(polis, "2026-06-10", "2026-06-01", "Esiti")).containsExactly(
                entry("Prese in carico chiuse", List.of(2.0, 1.0)), entry("Concluso", List.of(1.0, 0.5)),
                entry("Abbandono", List.of(0.0, 0.0)), entry("Inserito al lavoro", List.of(1.0, 0.5)),
                entry("Tirocini conclusi", List.of(4.0, 1.0)), entry("Con assunzione", List.of(1.0, 0.25)),
                entry("Senza assunzione", List.of(3.0, 0.75)));
    }

    @Test
    void tempi_mediaDelleProposteEDegliIniziDelPeriodo() throws Exception {
        // 10 e 15 giorni: inserita la sera del 22 maggio, proposta la mattina del 1° giugno
        proposed("2026-05-22T23:30", "2026-06-01T08:00");
        proposed("2026-05-26T09:00", "2026-06-10T09:00");
        proposed("2026-05-26T09:00", "2026-06-11T00:30");
        // riaperta: vale la prima proposta, fatta prima del periodo
        Ticket reopened = proposed("2026-05-01T09:00", "2026-05-20T09:00");
        history(reopened, TicketStatus.PROPOSTA_AZIENDA, "2026-06-05T09:00");
        // inseriti il 1° dicembre 2025: 182 e 184 giorni; quello dell'11 giugno è fuori
        internship(polis, TicketStatus.IN_TIROCINIO, "2026-06-01", "2026-12-31");
        internship(polis, TicketStatus.FORM_RESTITUZIONE, "2026-06-03", "2026-12-31");
        internship(polis, TicketStatus.IN_TIROCINIO, "2026-06-11", "2026-12-31");
        internship(polis, TicketStatus.APPUNTAMENTO, "2026-06-05", "2026-12-31");

        assertThat(table(polis, "2026-06-10", "2026-06-01", "Tempi")).containsExactly(
                entry("Dalla segnalazione alla prima proposta dell’azienda", List.of(12.5, 2.0)),
                entry("Dalla segnalazione all’inizio del tirocinio", List.of(183.0, 2.0)));
        // iniziato prima di essere segnalato: zero giorni, non un'attesa negativa
        Ticket late = ticket(gol, TicketStatus.IN_TIROCINIO, "2026-06-08T09:00");
        Internship internship = new Internship(late);
        internship.setStartDate(LocalDate.parse("2026-06-01"));
        internships.saveAndFlush(internship);
        coordinates(actors.tutor1(), gol);
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(report("tutor1", gol, "2026-06-10", null)
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray()))) {
            assertThat(table(workbook.getSheet("Tempi")))
                    .containsEntry("Dalla segnalazione all’inizio del tirocinio", List.of(0.0, 1.0));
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

    private Map<String, List<Double>> table(Project project, String date, String from, String sheet) throws Exception {
        try (XSSFWorkbook workbook = workbook(project, date, from)) {
            return table(workbook.getSheet(sheet));
        }
    }

    /** Come {@link #numbers(Sheet)}, con le due colonne; una cella vuota è nulla. */
    private static Map<String, List<Double>> table(Sheet sheet) {
        Map<String, List<Double>> table = new LinkedHashMap<>();
        int r = 0;
        while (sheet.getRow(r) == null || !"Voce".equals(sheet.getRow(r).getCell(0).getStringCellValue())) {
            r++;
        }
        assertThat(sheet.getRow(r).getLastCellNum()).isEqualTo((short) 3);
        for (Row row = sheet.getRow(++r); row != null; row = sheet.getRow(++r)) {
            List<Double> values = new ArrayList<>();
            for (int c = 1; c <= 2; c++) {
                values.add(row.getCell(c) == null ? null : row.getCell(c).getNumericCellValue());
            }
            assertThat(table.put(row.getCell(0).getStringCellValue(), values)).isNull();
        }
        return table;
    }

    /** Una persona in carico su POLIS dal 1° maggio, con i dati indicati. */
    private void person(Consumer<Beneficiary> data) {
        Beneficiary person = scenarios.beneficiary(actors.tutor1(), place);
        data.accept(person);
        inCharge(person, actors.tutor1(), polis, "2026-05-01", null);
    }

    private void closed(String end, TutoringOutcome outcome) {
        Tutoring tutoring = new Tutoring(scenarios.beneficiary(actors.tutor1(), place), polis, actors.tutor1(),
                LocalDate.parse("2026-02-01"));
        tutoring.close(LocalDate.parse(end), outcome);
        tutorings.saveAndFlush(tutoring);
    }

    private void requesting(JobCategory category, String created) {
        Ticket ticket = ticket(polis, TicketStatus.NUOVA, created);
        ticket.setRequestedJobCategory(category);
        tickets.saveAndFlush(ticket);
    }

    private Ticket proposed(String created, String proposal) {
        Ticket ticket = ticket(polis, TicketStatus.PROPOSTA_AZIENDA, created);
        history(ticket, TicketStatus.NUOVA, created);
        history(ticket, TicketStatus.PROPOSTA_AZIENDA, proposal);
        return ticket;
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

    /** Come {@link #closure}, con l'assunzione. */
    private void hired(Ticket ticket, String actualEnd) {
        jdbc.update("""
                INSERT INTO closure_report (id, ticket_id, actual_end_date, company_satisfaction, beneficiary_satisfaction,
                                            hired, hiring_formula_id, job_slot_still_available, created_at, created_by)
                VALUES (?, ?, ?, 4, 4, true, (SELECT min(id) FROM hiring_formula), false, now(), 'test')
                """, TSID.fast().toLong(), ticket.getId(), Date.valueOf(actualEnd));
    }

    /** Istante di un'ora italiana. */
    private static Timestamp at(String local) {
        return Timestamp.from(LocalDateTime.parse(local).atZone(TimeConfig.ZONE).toInstant());
    }
}
