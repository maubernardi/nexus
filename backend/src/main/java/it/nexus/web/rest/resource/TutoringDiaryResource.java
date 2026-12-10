package it.nexus.web.rest.resource;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.nexus.domain.dto.MeetingDTO;
import it.nexus.domain.dto.MeetingFormDTO;
import it.nexus.domain.dto.TutoringDiaryDTO;
import it.nexus.services.TutoringDiaryService;
import it.nexus.web.rest.PathAPI;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(PathAPI.BASE_PATH_V1 + "/tutorings/{tutoringId}/meetings")
@RequiredArgsConstructor
@Tag(name = "Presa in carico")
public class TutoringDiaryResource {

    private final TutoringDiaryService diaryService;

    @GetMapping
    @PreAuthorize("hasRole(@requestsAuthorizer.TUTOR)")
    @Operation(summary = "Diario della presa in carico, con le note solo al suo Tutor e al Coordinatore (US-1404)")
    public ResponseEntity<TutoringDiaryDTO> diary(@PathVariable String tutoringId) {
        return ResponseEntity.ok(diaryService.diary(tutoringId));
    }

    @PostMapping
    @PreAuthorize("hasRole(@requestsAuthorizer.TUTOR)")
    @Operation(summary = "Registra un incontro nel diario della presa in carico aperta (US-1404)")
    public ResponseEntity<MeetingDTO> add(@PathVariable String tutoringId, @RequestBody @Valid MeetingFormDTO form) {
        MeetingDTO meeting = diaryService.add(tutoringId, form);
        return ResponseEntity.created(URI.create(
                PathAPI.BASE_PATH_V1 + "/tutorings/" + tutoringId + "/meetings/" + meeting.id())).body(meeting);
    }

    @PutMapping("/{meetingId}")
    @PreAuthorize("hasRole(@requestsAuthorizer.TUTOR)")
    @Operation(summary = "Corregge un incontro del diario finché la presa in carico è aperta (US-1404, Q17)")
    public ResponseEntity<MeetingDTO> correct(@PathVariable String tutoringId, @PathVariable String meetingId,
            @RequestBody @Valid MeetingFormDTO form) {
        return ResponseEntity.ok(diaryService.correct(tutoringId, meetingId, form));
    }
}
