package it.nexus.web.rest.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.health.actuate.endpoint.CompositeHealthDescriptor;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.health.contributor.Status;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/** US-1311: «attivo» solo con lo stato di salute UP; con ogni altro stato «non attivo» e 503. */
class StatusResourceTest {

    private final HealthEndpoint healthEndpoint = mock(HealthEndpoint.class);
    private final StatusResource resource = new StatusResource(healthEndpoint);

    private void health(Status status) {
        // HealthDescriptor è sigillata: si imita la sua sottoclasse composta, quella che l'endpoint restituisce
        CompositeHealthDescriptor descriptor = mock(CompositeHealthDescriptor.class);
        when(descriptor.getStatus()).thenReturn(status);
        when(healthEndpoint.health()).thenReturn(descriptor);
    }

    @Test
    void status_isActive_whenHealthUp() {
        health(Status.UP);

        ResponseEntity<String> response = resource.status();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("attivo");
        assertThat(response.getHeaders().getCacheControl()).isEqualTo("no-store");
    }

    @ParameterizedTest
    @ValueSource(strings = {"DOWN", "OUT_OF_SERVICE", "UNKNOWN"})
    void status_isInactive_whenHealthNotUp(String code) {
        health(new Status(code));

        ResponseEntity<String> response = resource.status();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).isEqualTo("non attivo");
        assertThat(response.getHeaders().getCacheControl()).isEqualTo("no-store");
    }
}
