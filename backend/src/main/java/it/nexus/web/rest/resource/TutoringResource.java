package it.nexus.web.rest.resource;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.nexus.domain.dto.TutoringStartDTO;
import it.nexus.domain.dto.TutoringStartedDTO;
import it.nexus.services.TutoringService;
import it.nexus.web.rest.PathAPI;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(PathAPI.BASE_PATH_V1 + "/tutorings")
@RequiredArgsConstructor
@Tag(name = "Tutoraggio")
public class TutoringResource {

    private final TutoringService tutoringService;

    @PostMapping
    @PreAuthorize("hasRole(@requestsAuthorizer.TUTOR)")
    @Operation(summary = "Avvia il tutoraggio di un beneficiario, indicato con il codice fiscale (US-1403)")
    public ResponseEntity<TutoringStartedDTO> start(@RequestBody @Valid TutoringStartDTO dto) {
        TutoringStartedDTO started = tutoringService.start(dto);
        return ResponseEntity.created(URI.create(PathAPI.BASE_PATH_V1 + "/tutorings/" + started.id())).body(started);
    }
}
