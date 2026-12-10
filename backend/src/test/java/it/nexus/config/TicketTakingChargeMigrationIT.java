package it.nexus.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * V70 (US-1414): le segnalazioni aperte senza presa in carico si collegano a quella del loro Tutor nello stesso
 * progetto, oppure ne ricevono una nuova se nessuno ha in carico il beneficiario; le chiuse e quelle di un beneficiario
 * in carico a un altro Tutor restano come sono.
 */
@Testcontainers
class TicketTakingChargeMigrationIT {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(DockerImageName.parse("postgres:19.0-alpine"));

    private static Flyway flyway(String target) {
        return Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .schemas("nexus")
                .defaultSchema("nexus")
                .cleanDisabled(false)
                .locations("classpath:db/migration")
                .target(target)
                .load();
    }

    @Test
    void segnalazioniAperte_collegateOConUnaPresaInCaricoNuova() {
        flyway("latest").clean();
        flyway("69").migrate();
        // ogni comando apre una connessione: lo schema va nell'indirizzo
        String url = POSTGRES.getJdbcUrl() + (POSTGRES.getJdbcUrl().contains("?") ? "&" : "?") + "currentSchema=nexus";
        JdbcTemplate jdbc = new JdbcTemplate(
                new DriverManagerDataSource(url, POSTGRES.getUsername(), POSTGRES.getPassword()));
        String audit = "now(), 'test', now(), 'test'";
        jdbc.update("INSERT INTO zone (id, code, name, created_at, created_by, updated_at, updated_by) VALUES "
                + "(1, 'ZTEST', 'Zona', " + audit + ")");
        jdbc.update("INSERT INTO job_category (id, code, name, created_at, created_by, updated_at, updated_by) VALUES "
                + "(2, 'CTEST', 'Cameriere', " + audit + ")");
        jdbc.update("INSERT INTO project (id, code, name, tutoring_enabled, created_at, created_by, updated_at, "
                + "updated_by) VALUES (3, 'PDIARIO', 'Con il tutoraggio', true, " + audit + "), (4, 'PSOLO', "
                + "'Senza tutoraggio', false, " + audit + ")");
        String user = "INSERT INTO app_user (id, external_id, username, first_name, last_name, email, roles, "
                + "created_at, created_by, updated_at, updated_by) VALUES (?, ?, ?, 'Tu', 'Tor', ?, "
                + "ARRAY['TUTOR']::varchar(20)[], " + audit + ")";
        jdbc.update(user, 5L, "ext-5", "tutor1", "tutor1@test.it");
        jdbc.update(user, 6L, "ext-6", "tutor2", "tutor2@test.it");
        for (long b = 10; b <= 14; b++) {
            jdbc.update("INSERT INTO beneficiary (id, owner_tutor_id, first_name, last_name, birth_year, gender, "
                    + "residence_zone_id, created_at, created_by, updated_at, updated_by) VALUES (?, 5, 'Be', 'Ne', "
                    + "1990, 'F', 1, " + audit + ")", b);
        }
        String tutoring = "INSERT INTO tutoring (id, beneficiary_id, project_id, tutor_id, with_diary, started_at, "
                + "created_at, created_by, updated_at, updated_by) VALUES (?, ?, ?, ?, true, DATE '2026-11-01', "
                + audit + ")";
        jdbc.update(tutoring, 30L, 11L, 3L, 5L);
        jdbc.update(tutoring, 31L, 12L, 3L, 6L);
        String ticket = "INSERT INTO ticket (id, tutor_id, project_id, beneficiary_id, type, status, "
                + "requested_job_category_id, created_at, created_by, updated_at, updated_by) "
                + "VALUES (?, 5, ?, ?, 'NORMAL', ?, 2, TIMESTAMPTZ '2026-11-20 23:30:00+00', 'test', now(), 'test')";
        jdbc.update(ticket, 20L, 3L, 10L, "NUOVA");
        jdbc.update(ticket, 21L, 3L, 11L, "IN_LAVORAZIONE");
        jdbc.update(ticket, 22L, 3L, 12L, "NUOVA");
        jdbc.update(ticket, 23L, 4L, 13L, "NUOVA");
        jdbc.update(ticket, 24L, 3L, 14L, "FORM_RESTITUZIONE");

        flyway("latest").migrate();

        Map<Long, Object> links = new HashMap<>();
        jdbc.queryForList("SELECT id, tutoring_id FROM nexus.ticket")
                .forEach(r -> links.put(((Number) r.get("id")).longValue(), r.get("tutoring_id")));
        // nessuno lo ha in carico: presa in carico nuova, con l'id della segnalazione
        assertThat(((Number) links.get(20L)).longValue()).isEqualTo(20L);
        // il suo Tutor lo ha già in carico nello stesso progetto: collegata
        assertThat(((Number) links.get(21L)).longValue()).isEqualTo(30L);
        // in carico a un altro Tutor: resta com'è
        assertThat(links.get(22L)).isNull();
        // progetto senza tutoraggio: presa in carico senza diario
        assertThat(((Number) links.get(23L)).longValue()).isEqualTo(23L);
        // chiusa: resta com'è
        assertThat(links.get(24L)).isNull();

        Map<String, Object> created = jdbc.queryForMap(
                "SELECT beneficiary_id, project_id, tutor_id, with_diary, started_at::text AS started_at, closed_at "
                        + "FROM nexus.tutoring WHERE id = 20");
        assertThat(created).containsEntry("with_diary", true).containsEntry("started_at", "2026-11-21");
        assertThat(((Number) created.get("tutor_id")).longValue()).isEqualTo(5L);
        assertThat(created.get("closed_at")).isNull();
        assertThat(jdbc.queryForObject("SELECT with_diary FROM nexus.tutoring WHERE id = 23", Boolean.class)).isFalse();
    }
}
