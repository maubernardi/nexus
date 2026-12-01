package it.nexus.domain.dto;

/** Progetto dell'utente con le funzionalità accese (US-1401), per le scelte dei moduli. */
public record MyProjectDTO(String id, String code, String name, boolean referrals, boolean tutoring) {
}
