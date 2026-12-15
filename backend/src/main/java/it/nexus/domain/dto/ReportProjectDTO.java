package it.nexus.domain.dto;

/** Progetto di cui l'utente scarica i report (US-1410): anche disattivato, finché l'ADMIN non lo toglie. */
public record ReportProjectDTO(String id, String code, String name, boolean active) {
}
