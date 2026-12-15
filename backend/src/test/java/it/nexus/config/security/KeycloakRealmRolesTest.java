package it.nexus.config.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import it.nexus.domain.enumeration.Role;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Ruoli di Keycloak (US-1410): i realm di produzione e di sviluppo (da cui nasce quello del collaudo) hanno tutti e
 * soli i ruoli di {@link Role}, con la stessa descrizione; gli utenti finti del realm di sviluppo sono quelli del
 * profilo mock, con gli stessi ruoli; lo script del server che aggiunge i ruoli mancanti li elenca tutti, con la stessa
 * descrizione.
 */
class KeycloakRealmRolesTest {

    private static final Path PRODUCTION = Path.of("..", "infra", "deploy", "keycloak", "nexus-realm.json");
    private static final Path DEVELOPMENT = Path.of("..", "infra", "keycloak", "nexus-realm.json");
    private static final Path SCRIPT = Path.of("..", "infra", "deploy", "keycloak-realm-roles.sh");
    private static final Path MOCK_USERS = Path.of("src", "main", "resources", "application-security-mock.yml");

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private static JsonNode realm(Path path) {
        return JSON.readTree(path.toFile());
    }

    /** Nome e descrizione dei ruoli del realm. */
    private static Map<String, String> roles(Path path) {
        Map<String, String> roles = new TreeMap<>();
        for (JsonNode role : realm(path).get("roles").get("realm")) {
            roles.put(role.get("name").asString(), role.path("description").asString(""));
        }
        return roles;
    }

    private static Set<String> nexusRoles() {
        return Arrays.stream(Role.values()).map(Role::name).collect(Collectors.toCollection(TreeSet::new));
    }

    @Test
    void realmDiProduzione_conTuttiESoliIRuoli() {
        Map<String, String> roles = roles(PRODUCTION);
        assertThat(roles.keySet()).isEqualTo(nexusRoles());
        assertThat(roles.values()).allSatisfy(d -> assertThat(d).isNotBlank());
        assertThat(roles).containsEntry("SUPERVISOR", "Supervisore");
    }

    @Test
    void realmDiSviluppo_comeQuelloDiProduzione() {
        assertThat(roles(DEVELOPMENT)).isEqualTo(roles(PRODUCTION));
    }

    @Test
    void utentiFinti_conIRuoliDiNexus_comeNelProfiloMock() throws IOException {
        Map<String, Set<String>> realmUsers = new TreeMap<>();
        for (JsonNode user : realm(DEVELOPMENT).get("users")) {
            if (user.has("serviceAccountClientId")) {
                continue;
            }
            Set<String> roles = new TreeSet<>();
            user.get("realmRoles").forEach(r -> roles.add(r.asString()));
            realmUsers.put(user.get("username").asString(), roles);
        }
        assertThat(realmUsers.values()).allSatisfy(r -> assertThat(nexusRoles()).containsAll(r));
        assertThat(realmUsers).containsEntry("supervisore", Set.of("SUPERVISOR"));
        assertThat(mockUsers()).isEqualTo(realmUsers);
    }

    /** Username e ruoli degli utenti del profilo mock, dalle righe «username: …» e «roles: [...]». */
    private static Map<String, Set<String>> mockUsers() throws IOException {
        Map<String, Set<String>> users = new TreeMap<>();
        String username = null;
        for (String line : Files.readAllLines(MOCK_USERS)) {
            Matcher name = Pattern.compile("^\\s+username: (\\S+)$").matcher(line);
            Matcher roles = Pattern.compile("^\\s+roles: \\[(.*)]$").matcher(line);
            if (name.matches()) {
                username = name.group(1);
            } else if (roles.matches() && username != null) {
                users.put(username, Arrays.stream(roles.group(1).split(",\\s*"))
                        .collect(Collectors.toCollection(TreeSet::new)));
                username = null;
            }
        }
        return users;
    }

    @Test
    void scriptDelServer_conTuttiIRuoli() throws IOException {
        Map<String, String> listed = new LinkedHashMap<>();
        Matcher entry = Pattern.compile("(?m)^\\s+\"([A-Z_]+)=([^\"]+)\"$").matcher(Files.readString(SCRIPT));
        while (entry.find()) {
            listed.put(entry.group(1), entry.group(2));
        }
        assertThat(new TreeMap<>(listed)).isEqualTo(roles(PRODUCTION));
        // nell'ordine fisso dei ruoli (US-117)
        assertThat(listed.keySet())
                .containsExactly(Arrays.stream(Role.values()).map(Role::name).toArray(String[]::new));
    }
}
