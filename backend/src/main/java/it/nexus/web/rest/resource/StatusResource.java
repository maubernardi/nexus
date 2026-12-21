package it.nexus.web.rest.resource;

import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.health.contributor.Status;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.nexus.web.rest.PathAPI;
import lombok.RequiredArgsConstructor;

/**
 * Indirizzo pubblico per il controllo esterno del sito (US-1311): il piano gratuito di UptimeRobot non controlla la
 * risposta 401 dell'API. Dice solo «attivo» o «non attivo», dallo stesso stato di salute del controllo del container
 * (database e disco; l'SMTP è escluso): nessun componente, nessuna versione, nessun dato.
 */
@RestController
@RequestMapping(PathAPI.BASE_PATH_V1 + "/status")
@RequiredArgsConstructor
@Tag(name = "Stato")
public class StatusResource {

    static final String ACTIVE = "attivo";
    static final String INACTIVE = "non attivo";

    private final HealthEndpoint healthEndpoint;

    // senza produces: il tipo è fissato nella risposta, così va bene qualunque Accept del servizio di controllo
    @GetMapping
    @PreAuthorize("permitAll()")
    @Operation(summary = "Pubblico: «attivo» se il backend e il database rispondono, altrimenti «non attivo» (503)")
    public ResponseEntity<String> status() {
        boolean up = Status.UP.equals(healthEndpoint.health().getStatus());
        return ResponseEntity.status(up ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE)
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.TEXT_PLAIN)
                .body(up ? ACTIVE : INACTIVE);
    }
}
