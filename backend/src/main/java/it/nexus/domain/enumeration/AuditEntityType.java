package it.nexus.domain.enumeration;

/** Tipi di oggetto registrati nell'audit ({@code audit_event.entity_type}). */
public enum AuditEntityType {
    TICKET,
    BENEFICIARY,
    COMPANY,
    JOB_SLOT,
    BOARD_POST,
    PROJECT,
    ZONE,
    JOB_CATEGORY,
    INTERNSHIP_TYPE,
    HIRING_FORMULA,
    NO_HIRE_REASON,
    APP_USER,
    CALENDAR,
    MUNICIPALITY_IMPORT,
    COMPETENCE_SITE,
    CARE_AGENCY,
    DOCUMENT_TEMPLATE,
    CLOSURE_REASON,
    BUSINESS_CATEGORY,
    CONTACT_ROLE,
    /** Testi dei messaggi cambiati dall'ADMIN (US-1204). */
    MESSAGE_TEXT,
    /** Richieste di contatto di un'azienda (US-507). */
    CONTACT_REQUEST,
    /** Tipologie di incontro del tutoraggio (US-1402). */
    MEETING_TYPE
}
