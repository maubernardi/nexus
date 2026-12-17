package it.nexus.web.rest.resource;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.nexus.services.ProjectReportService;
import it.nexus.services.ProjectReportService.ReportFile;
import it.nexus.web.rest.PathAPI;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(PathAPI.BASE_PATH_V1 + "/reports")
@RequiredArgsConstructor
@Tag(name = "Report dei progetti")
public class ProjectReportResource {

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ProjectReportService projectReportService;

    @GetMapping("/projects/{projectId}")
    @PreAuthorize("hasAnyRole(@requestsAuthorizer.SUPERVISOR, @requestsAuthorizer.TUTOR)")
    @Operation(summary = "Scarica in Excel i numeri di un progetto a una data e le statistiche del periodo, solo del "
            + "Supervisore o del Coordinatore del progetto (US-1411, US-1412)")
    public ResponseEntity<byte[]> projectReport(@PathVariable String projectId,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from) {
        ReportFile report = projectReportService.generate(projectId, date, from);
        return ResponseEntity.ok()
                .contentType(XLSX)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(report.filename()).build().toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(report.content());
    }
}
