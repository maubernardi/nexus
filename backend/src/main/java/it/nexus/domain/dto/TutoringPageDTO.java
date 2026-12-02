package it.nexus.domain.dto;

import java.util.List;

/**
 * Una pagina di «I miei tutoraggi» (US-1408), {@code page} parte da 0. {@code projects}: i progetti dei tutoraggi
 * visibili, per il filtro, indipendenti dalla ricerca.
 */
public record TutoringPageDTO(List<TutoringItemDTO> tutorings, long total, int page, int size,
        List<ReferenceItemDTO> projects) {
}
