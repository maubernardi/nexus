package it.nexus.domain.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Progetti di un utente scelti dall'ADMIN: sostituiscono quelli assegnati, elenco per elenco; un elenco assente lascia
 * com'erano i suoi progetti, vuoto li toglie tutti.
 * <ul>
 * <li>{@code projectIds}: i progetti del Tutor (US-104); {@code coordinatedProjectIds}: tra questi, quelli che
 * coordina (US-112), assente = nessuno;</li>
 * <li>{@code supervisedProjectIds}: i progetti del Supervisore (US-1410), a parte da quelli del Tutor.</li>
 * </ul>
 */
public record UserProjectsDTO(
        @Size(max = 200, message = "Troppi progetti")
        List<@NotBlank(message = "Progetto non valido") String> projectIds,
        @Size(max = 200, message = "Troppi progetti")
        List<@NotBlank(message = "Progetto non valido") String> coordinatedProjectIds,
        @Size(max = 200, message = "Troppi progetti")
        List<@NotBlank(message = "Progetto non valido") String> supervisedProjectIds) {
}
