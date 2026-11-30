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

/** V59 (US-117): il ruolo di ogni utente diventa l'unico elemento dei suoi ruoli, e la colonna vecchia sparisce. */
@Testcontainers
class AppUserRolesMigrationIT {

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
    void ilRuoloDiOggiDiventaLUnicoDeiRuoli() {
        flyway("latest").clean();
        flyway("58").migrate();
        // ogni comando apre una connessione: lo schema va nell'indirizzo
        String url = POSTGRES.getJdbcUrl() + (POSTGRES.getJdbcUrl().contains("?") ? "&" : "?") + "currentSchema=nexus";
        JdbcTemplate jdbc = new JdbcTemplate(
                new DriverManagerDataSource(url, POSTGRES.getUsername(), POSTGRES.getPassword()));
        String user = "INSERT INTO app_user (id, external_id, username, first_name, last_name, email, role, created_at, "
                + "created_by, updated_at, updated_by) VALUES (?, ?, ?, 'No', 'Me', ?, ?, now(), 'test', now(), 'test')";
        jdbc.update(user, 1L, "ext-1", "tutor", "tutor@test.it", "TUTOR");
        jdbc.update(user, 2L, "ext-2", "operatore", "operatore@test.it", "CALL_CENTER");
        jdbc.update(user, 3L, "ext-3", "admin", "admin@test.it", "ADMIN");

        flyway("latest").migrate();

        Map<Long, String> roles = new HashMap<>();
        jdbc.queryForList("SELECT id, array_to_string(roles, ',') AS roles FROM nexus.app_user")
                .forEach(r -> roles.put(((Number) r.get("id")).longValue(), (String) r.get("roles")));
        assertThat(roles).containsExactlyInAnyOrderEntriesOf(Map.of(1L, "TUTOR", 2L, "CALL_CENTER", 3L, "ADMIN"));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM information_schema.columns WHERE table_schema = 'nexus' "
                + "AND table_name = 'app_user' AND column_name = 'role'", Integer.class)).isZero();
    }
}
