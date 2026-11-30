package it.nexus.web.rest.resource;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.nexus.domain.dto.ReferenceItemDTO;
import it.nexus.services.ReferenceDataService;
import it.nexus.web.rest.PathAPI;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(PathAPI.BASE_PATH_V1 + "/reference")
@RequiredArgsConstructor
@Tag(name = "Dati di riferimento")
public class ReferenceDataResource {

    private final ReferenceDataService referenceDataService;

    @GetMapping("/zones")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.CALL_CENTER, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "Zone attive")
    public ResponseEntity<List<ReferenceItemDTO>> zones() {
        return ResponseEntity.ok(referenceDataService.activeZones());
    }

    @GetMapping("/projects")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.CALL_CENTER, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "Progetti attivi, per i filtri del Call Center e della consultazione dell'ADMIN")
    public ResponseEntity<List<ReferenceItemDTO>> projects() {
        return ResponseEntity.ok(referenceDataService.activeProjects());
    }

    @GetMapping("/internship-types")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.CALL_CENTER, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "Tipi di tirocinio attivi (US-108); con projectId solo quelli ammessi dal progetto (US-605)")
    public ResponseEntity<List<ReferenceItemDTO>> internshipTypes(
            @RequestParam(name = "projectId", required = false) String projectId) {
        return ResponseEntity.ok(projectId == null ? referenceDataService.activeInternshipTypes()
                : referenceDataService.projectInternshipTypes(projectId));
    }

    @GetMapping("/competence-sites")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.CALL_CENTER, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "Sedi di competenza attive di un progetto (US-308)")
    public ResponseEntity<List<ReferenceItemDTO>> competenceSites(@RequestParam("projectId") String projectId) {
        return ResponseEntity.ok(referenceDataService.activeCompetenceSites(projectId));
    }

    @GetMapping("/care-agencies")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.CALL_CENTER, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "Enti di presa in carico attivi (US-206)")
    public ResponseEntity<List<ReferenceItemDTO>> careAgencies() {
        return ResponseEntity.ok(referenceDataService.activeCareAgencies());
    }

    @GetMapping("/business-categories")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.CALL_CENTER, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "Categorie merceologiche attive, per il modulo e gli elenchi delle aziende, anche del Tutor "
            + "(US-509, US-511)")
    public ResponseEntity<List<ReferenceItemDTO>> businessCategories() {
        return ResponseEntity.ok(referenceDataService.activeBusinessCategories());
    }

    @GetMapping("/contact-roles")
    @PreAuthorize("hasRole(@requestsAuthorizer.CALL_CENTER)")
    @Operation(summary = "Ruoli dei referenti attivi, per il modulo dell'azienda (US-510)")
    public ResponseEntity<List<ReferenceItemDTO>> contactRoles() {
        return ResponseEntity.ok(referenceDataService.activeContactRoles());
    }

    @GetMapping("/hiring-formulas")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.CALL_CENTER, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "Formule di assunzione attive, per il report di restituzione (US-109)")
    public ResponseEntity<List<ReferenceItemDTO>> hiringFormulas() {
        return ResponseEntity.ok(referenceDataService.activeHiringFormulas());
    }

    @GetMapping("/no-hire-reasons")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.CALL_CENTER, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "Motivi della mancata assunzione attivi, per il report di restituzione (US-109)")
    public ResponseEntity<List<ReferenceItemDTO>> noHireReasons() {
        return ResponseEntity.ok(referenceDataService.activeNoHireReasons());
    }

    @GetMapping("/interruption-reasons")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.CALL_CENTER, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "Motivi di interruzione anticipata attivi, per il report di restituzione (US-1103)")
    public ResponseEntity<List<ReferenceItemDTO>> interruptionReasons() {
        return ResponseEntity.ok(referenceDataService.activeInterruptionReasons());
    }

    @GetMapping("/job-categories")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.CALL_CENTER, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "Tipologie di mansione attive")
    public ResponseEntity<List<ReferenceItemDTO>> jobCategories() {
        return ResponseEntity.ok(referenceDataService.activeJobCategories());
    }
}
