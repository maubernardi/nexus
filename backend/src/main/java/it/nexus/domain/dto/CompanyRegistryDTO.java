package it.nexus.domain.dto;

import it.nexus.domain.enumeration.RegistryOutcome;

/**
 * Società del Registro Imprese abbinata all'azienda (US-516): partita IVA, nome e comune della sede come li scrive il
 * Registro, se è cancellata ed esito (proposta, trascritta, scartata).
 */
public record CompanyRegistryDTO(String vatCode, String name, String town, boolean cancelled,
        RegistryOutcome outcome) {
}
