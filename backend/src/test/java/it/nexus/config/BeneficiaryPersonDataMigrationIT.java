package it.nexus.config;

import static org.assertj.core.api.Assertions.assertThat;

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
 * V71 (US-208): codice fiscale, nascita e residenza passano dalle schede dei tirocini a quella del beneficiario. Ogni
 * dato viene dalla scheda più recente che lo ha, la residenza intera; solo dove il beneficiario non lo ha; il codice
 * fiscale solo se nessun altro beneficiario lo ha e se porta a un solo beneficiario. Poi le schede dei tirocini si
 * svuotano, anche quelle dei beneficiari anonimizzati.
 */
@Testcontainers
class BeneficiaryPersonDataMigrationIT {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(DockerImageName.parse("postgres:19.0-alpine"));

    private static final String AUDIT = "now(), 'test', now(), 'test'";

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
    void datiDelleSchedeDeiTirocini_nellaSchedaDelBeneficiario() {
        flyway("latest").clean();
        flyway("70").migrate();
        // ogni comando apre una connessione: lo schema va nell'indirizzo
        String url = POSTGRES.getJdbcUrl() + (POSTGRES.getJdbcUrl().contains("?") ? "&" : "?") + "currentSchema=nexus";
        JdbcTemplate jdbc = new JdbcTemplate(
                new DriverManagerDataSource(url, POSTGRES.getUsername(), POSTGRES.getPassword()));
        jdbc.update("INSERT INTO zone (id, code, name, created_at, created_by, updated_at, updated_by) VALUES "
                + "(1, 'ZTEST', 'Zona', " + AUDIT + ")");
        jdbc.update("INSERT INTO job_category (id, code, name, created_at, created_by, updated_at, updated_by) VALUES "
                + "(2, 'CTEST', 'Cameriere', " + AUDIT + ")");
        jdbc.update("INSERT INTO project (id, code, name, created_at, created_by, updated_at, updated_by) VALUES "
                + "(3, 'PTEST', 'Progetto', " + AUDIT + ")");
        jdbc.update("INSERT INTO app_user (id, external_id, username, first_name, last_name, email, roles, created_at, "
                + "created_by, updated_at, updated_by) VALUES (5, 'ext-5', 'tutor1', 'Tu', 'Tor', 'tutor1@test.it', "
                + "ARRAY['TUTOR']::varchar(20)[], " + AUDIT + ")");
        jdbc.update("INSERT INTO province (id, code, name, abbreviation, valid_from, created_at, created_by, "
                + "updated_at, updated_by) VALUES (6, '048', 'Firenze', 'FI', DATE '2020-01-01', " + AUDIT + ")");
        jdbc.update("INSERT INTO municipality (id, cadastral_code, istat_code, name, province_id, valid_from, "
                + "created_at, created_by, updated_at, updated_by) VALUES (7, 'D612', '048017', 'Firenze', 6, "
                + "DATE '2020-01-01', " + AUDIT + ")");

        String beneficiary = "INSERT INTO beneficiary (id, owner_tutor_id, first_name, last_name, birth_year, gender, "
                + "residence_zone_id, fiscal_code, anonymized_at, created_at, created_by, updated_at, updated_by) "
                + "VALUES (?, 5, ?, ?, 1990, 'F', 1, ?, ?::timestamptz, " + AUDIT + ")";
        // due tirocini: dati dal più recente, quelli che mancano lì dal precedente
        jdbc.update(beneficiary, 10L, "Be", "Ne", null, null);
        // ha già il codice: il suo resta, e resta suo
        jdbc.update(beneficiary, 11L, "Be", "Ne", "BNCLRA80A41H501D", null);
        // il codice del suo tirocinio è già di un altro beneficiario
        jdbc.update(beneficiary, 12L, "Be", "Ne", null, null);
        // stesso codice nei tirocini di due beneficiari: a nessuno dei due
        jdbc.update(beneficiary, 13L, "Be", "Ne", null, null);
        jdbc.update(beneficiary, 14L, "Be", "Ne", null, null);
        // anonimizzato: niente dati nuovi
        jdbc.update(beneficiary, 15L, null, null, null, "2026-11-01T00:00:00Z");
        jdbc.update("UPDATE beneficiary SET birth_year = 1980 WHERE id = 11");

        String ticket = "INSERT INTO ticket (id, tutor_id, project_id, beneficiary_id, type, status, "
                + "requested_job_category_id, created_at, created_by, updated_at, updated_by) "
                + "VALUES (?, 5, 3, ?, 'NORMAL', 'FORM_RESTITUZIONE', 2, ?::timestamptz, 'test', now(), 'test')";
        String internship = "INSERT INTO internship (id, ticket_id, fiscal_code, birth_date, birth_place, "
                + "residence_municipality_id, residence, residence_street_number, created_at, created_by, updated_at, "
                + "updated_by) VALUES (?, ?, ?, ?::date, ?, ?, ?, ?, " + AUDIT + ")";
        jdbc.update(ticket, 20L, 10L, "2026-10-01T10:00:00Z");
        jdbc.update(internship, 40L, 20L, "VRDGPP80A01D612X", "1985-12-10", "Roma", 7L, "Via Vecchia", "1");
        jdbc.update(ticket, 21L, 10L, "2026-11-01T10:00:00Z");
        jdbc.update(internship, 41L, 21L, "RSSMRA85T10A562S", null, " Firenze ", null, "Via Nuova", null);
        jdbc.update(ticket, 22L, 11L, "2026-11-01T10:00:00Z");
        jdbc.update(internship, 42L, 22L, "NRELCU80A01D612Y", null, "Siena", null, null, null);
        jdbc.update(ticket, 23L, 12L, "2026-11-01T10:00:00Z");
        jdbc.update(internship, 43L, 23L, "BNCLRA80A41H501D", null, null, null, null, null);
        jdbc.update(ticket, 24L, 13L, "2026-11-01T10:00:00Z");
        jdbc.update(internship, 44L, 24L, "GLLLNE90A41D612Z", null, null, null, null, null);
        jdbc.update(ticket, 25L, 14L, "2026-11-01T10:00:00Z");
        jdbc.update(internship, 45L, 25L, "GLLLNE90A41D612Z", null, null, null, null, null);
        jdbc.update(ticket, 26L, 15L, "2026-11-01T10:00:00Z");
        jdbc.update(internship, 46L, 26L, null, null, "Lucca", null, null, null);

        flyway("latest").migrate();

        Map<String, Object> both = person(jdbc, 10L);
        // codice, luogo e residenza dal più recente; la data, che lì manca, dal precedente
        assertThat(both).containsEntry("fiscal_code", "RSSMRA85T10A562S")
                .containsEntry("birth_date", "1985-12-10")
                .containsEntry("birth_place", "Firenze")
                // la residenza è intera: quella del più recente, senza comune né numero
                .containsEntry("residence_street", "Via Nuova")
                .containsEntry("residence_street_number", null)
                .containsEntry("residence_municipality_id", null);
        // l'anno di nascita è quello della data
        assertThat(((Number) both.get("birth_year")).intValue()).isEqualTo(1985);

        // il suo codice resta; il luogo, che non aveva, viene dal tirocinio
        assertThat(person(jdbc, 11L)).containsEntry("fiscal_code", "BNCLRA80A41H501D").containsEntry("birth_place", "Siena");
        assertThat(person(jdbc, 12L).get("fiscal_code")).isNull();
        assertThat(person(jdbc, 13L).get("fiscal_code")).isNull();
        assertThat(person(jdbc, 14L).get("fiscal_code")).isNull();
        assertThat(person(jdbc, 15L).get("birth_place")).isNull();

        // le schede dei tirocini non hanno più i dati della persona
        assertThat(jdbc.queryForObject("SELECT count(*) FROM internship WHERE fiscal_code IS NOT NULL OR birth_date "
                + "IS NOT NULL OR birth_place IS NOT NULL OR residence_municipality_id IS NOT NULL OR residence IS NOT "
                + "NULL OR residence_street_number IS NOT NULL", Long.class)).isZero();
    }

    private static Map<String, Object> person(JdbcTemplate jdbc, long id) {
        return jdbc.queryForMap("SELECT fiscal_code, birth_date::text AS birth_date, birth_year, birth_place, "
                + "residence_municipality_id, residence_street, residence_street_number FROM beneficiary WHERE id = ?",
                id);
    }
}
