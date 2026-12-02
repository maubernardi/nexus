package it.nexus.config.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerMapping;

import it.nexus.domain.enumeration.Role;

/** Ruoli con cui l'utente agisce (US-119): i suoi ruoli ammessi dall'endpoint della richiesta. */
class ActingRolesTest {

    /** Endpoint finti, con le autorizzazioni come nelle risorse vere. */
    static class Endpoints {

        @PreAuthorize("hasRole(@requestsAuthorizer.CALL_CENTER)")
        public void callCenter() {
        }

        @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.CALL_CENTER)")
        public void tutorOrCallCenter() {
        }

        @PreAuthorize("hasRole(@requestsAuthorizer.ADMIN) or hasRole(@requestsAuthorizer.TUTOR)")
        public void adminOrTutor() {
        }

        @PreAuthorize("isAuthenticated()")
        public void anyone() {
        }
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        RequestContextHolder.resetRequestAttributes();
    }

    private static void as(Role... roles) {
        SecurityContextHolder.getContext().setAuthentication(new UserAuthenticationToken(new AuthenticatedUser("id",
                "tutor.operatore", "Tutor", "Operatore", "t@nexus.local", Set.of(roles), Instant.now()), null));
    }

    private static void calling(String method) throws NoSuchMethodException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE,
                new HandlerMethod(new Endpoints(), Endpoints.class.getMethod(method)));
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Test
    void soloIlRuoloAmmesso() throws Exception {
        as(Role.TUTOR, Role.CALL_CENTER);
        calling("callCenter");
        assertThat(ActingRoles.current()).containsExactly(Role.CALL_CENTER);
    }

    @Test
    void tuttiIRuoliAmmessi_inOrdine() throws Exception {
        as(Role.CALL_CENTER, Role.TUTOR);
        calling("tutorOrCallCenter");
        assertThat(ActingRoles.current()).containsExactly(Role.TUTOR, Role.CALL_CENTER);
        calling("adminOrTutor");
        assertThat(ActingRoles.current()).containsExactly(Role.TUTOR);
    }

    @Test
    void endpointSenzaRuoli_tuttiQuelliDellUtente() throws Exception {
        as(Role.TUTOR, Role.ADMIN);
        calling("anyone");
        assertThat(ActingRoles.current()).containsExactly(Role.TUTOR, Role.ADMIN);
    }

    @Test
    void senzaUtenteOFuoriDaUnaRichiesta_nessunRuolo() throws Exception {
        calling("callCenter");
        assertThat(ActingRoles.current()).isNull();
        RequestContextHolder.resetRequestAttributes();
        as(Role.CALL_CENTER);
        assertThat(ActingRoles.current()).isNull();
    }
}
