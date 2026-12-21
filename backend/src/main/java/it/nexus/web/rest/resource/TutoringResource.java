package it.nexus.web.rest.resource;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.nexus.domain.dto.TutorOptionDTO;
import it.nexus.domain.dto.TutoringCloseDTO;
import it.nexus.domain.dto.TutoringPageDTO;
import it.nexus.domain.dto.TutoringStartDTO;
import it.nexus.domain.dto.TutoringStartedDTO;
import it.nexus.domain.dto.TutoringTransferDTO;
import it.nexus.services.TutoringService;
import it.nexus.web.rest.PathAPI;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(PathAPI.BASE_PATH_V1 + "/tutorings")
@RequiredArgsConstructor
@Tag(name = "Presa in carico")
public class TutoringResource {

    private final TutoringService tutoringService;

    @GetMapping
    @PreAuthorize("hasRole(@requestsAuthorizer.TUTOR)")
    @Operation(summary = "I miei beneficiari in carico e, per il Coordinatore, quelli dei suoi progetti (US-1408)")
    public ResponseEntity<TutoringPageDTO> mine(@RequestParam(required = false) String search,
            @RequestParam(required = false) String projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + TutoringService.DEFAULT_PAGE_SIZE) int size) {
        return ResponseEntity.ok(tutoringService.mine(search, projectId, page, size));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasRole(@requestsAuthorizer.TUTOR)")
    @Operation(summary = "Chiude la presa in carico con l'esito: il suo Tutor o il Coordinatore del progetto (US-1405)")
    public ResponseEntity<Void> close(@PathVariable String id, @RequestBody @Valid TutoringCloseDTO dto) {
        tutoringService.close(id, dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/transfer-targets")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "I Tutor del progetto a cui spostare la presa in carico: ADMIN e Coordinatore (US-1409)")
    public ResponseEntity<List<TutorOptionDTO>> transferTargets(@PathVariable String id) {
        return ResponseEntity.ok(tutoringService.transferTargets(id));
    }

    @PostMapping("/{id}/transfer")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.TUTOR, @requestsAuthorizer.ADMIN)")
    @Operation(summary = "Sposta la presa in carico a un altro Tutor del progetto: ADMIN e Coordinatore (US-1409)")
    public ResponseEntity<Void> transfer(@PathVariable String id, @RequestBody @Valid TutoringTransferDTO dto) {
        tutoringService.transfer(id, dto);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    @PreAuthorize("hasRole(@requestsAuthorizer.TUTOR)")
    @Operation(summary = "Prende in carico un beneficiario, indicato con il codice fiscale (US-1403, US-1413)")
    public ResponseEntity<TutoringStartedDTO> start(@RequestBody @Valid TutoringStartDTO dto) {
        TutoringStartedDTO started = tutoringService.start(dto);
        return ResponseEntity.created(URI.create(PathAPI.BASE_PATH_V1 + "/tutorings/" + started.id())).body(started);
    }
}
