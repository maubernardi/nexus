package it.nexus.domain.dto;

import it.nexus.domain.enumeration.RetentionStatus;

/** Riepilogo per elenchi e selezioni. */
/**
 * Beneficiario in sintesi. {@code openTicketNumber} è valorizzato solo nell'elenco del Tutor: numero della segnalazione
 * aperta, che impedisce di inviarne un'altra. {@code retention}: conservazione dei dati, assente se normale (US-1303).
 */
public record BeneficiarySummaryDTO(String id, String firstName, String lastName, Integer birthYear, String residenceZoneName,
        Long openTicketNumber, RetentionStatus retention, boolean fiscalCodeMissing,
        TutoringNoticeDTO blockingTutoring) {

    public BeneficiarySummaryDTO withOpenTicketNumber(Long number) {
        return new BeneficiarySummaryDTO(id, firstName, lastName, birthYear, residenceZoneName, number, retention,
                fiscalCodeMissing, blockingTutoring);
    }

    /** Nell'elenco del Tutor: il tutoraggio aperto di un altro Tutor, che impedisce la segnalazione (US-1407, Q21). */
    public BeneficiarySummaryDTO withBlockingTutoring(TutoringNoticeDTO tutoring) {
        return new BeneficiarySummaryDTO(id, firstName, lastName, birthYear, residenceZoneName, openTicketNumber,
                retention, fiscalCodeMissing, tutoring);
    }
}
