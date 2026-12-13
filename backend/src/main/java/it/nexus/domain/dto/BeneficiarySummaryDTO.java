package it.nexus.domain.dto;

import java.util.List;

import it.nexus.domain.enumeration.RetentionStatus;

/**
 * Beneficiario in sintesi, per elenchi e selezioni. {@code openTicketNumber} è valorizzato solo nell'elenco del Tutor:
 * numero della segnalazione aperta, che impedisce di inviarne un'altra. {@code retention}: conservazione dei dati,
 * assente se normale (US-1303). {@code inChargeProject}: solo nell'elenco del Tutor, il progetto in cui lo ha in
 * carico; la segnalazione nasce lì (US-1414), assente se non lo ha in carico. {@code referralMissing}: solo
 * nell'elenco del Tutor, i dati che mancano per inserire la segnalazione (US-209), assente se non manca nulla.
 */
public record BeneficiarySummaryDTO(String id, String firstName, String lastName, Integer birthYear, String residenceZoneName,
        Long openTicketNumber, RetentionStatus retention, boolean fiscalCodeMissing,
        TutoringNoticeDTO blockingTutoring, ReferenceItemDTO inChargeProject, List<String> referralMissing) {

    public BeneficiarySummaryDTO withOpenTicketNumber(Long number) {
        return new BeneficiarySummaryDTO(id, firstName, lastName, birthYear, residenceZoneName, number, retention,
                fiscalCodeMissing, blockingTutoring, inChargeProject, referralMissing);
    }

    /** Nell'elenco del Tutor: il tutoraggio aperto di un altro Tutor, che impedisce la segnalazione (US-1407, Q21). */
    public BeneficiarySummaryDTO withBlockingTutoring(TutoringNoticeDTO tutoring) {
        return new BeneficiarySummaryDTO(id, firstName, lastName, birthYear, residenceZoneName, openTicketNumber,
                retention, fiscalCodeMissing, tutoring, inChargeProject, referralMissing);
    }

    /** Nell'elenco del Tutor: il progetto della sua presa in carico, dove nasce la segnalazione (US-1414). */
    public BeneficiarySummaryDTO withInChargeProject(ReferenceItemDTO project) {
        return new BeneficiarySummaryDTO(id, firstName, lastName, birthYear, residenceZoneName, openTicketNumber,
                retention, fiscalCodeMissing, blockingTutoring, project, referralMissing);
    }

    /** Nell'elenco del Tutor: i dati che mancano per la segnalazione (US-209); vuoto diventa assente. */
    public BeneficiarySummaryDTO withReferralMissing(List<String> missing) {
        return new BeneficiarySummaryDTO(id, firstName, lastName, birthYear, residenceZoneName, openTicketNumber,
                retention, fiscalCodeMissing, blockingTutoring, inChargeProject,
                missing == null || missing.isEmpty() ? null : List.copyOf(missing));
    }
}
