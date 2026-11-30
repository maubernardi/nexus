// Valori codificati del dominio: devono restare allineati agli enum del backend (it.nexus.domain.enumeration).
export const GENDERS = ['M', 'F', 'ALTRO', 'NON_DICHIARATO'] as const;
export type Gender = (typeof GENDERS)[number];

export const EDUCATION_LEVELS = [
  'NESSUN_TITOLO',
  'LICENZA_ELEMENTARE',
  'LICENZA_MEDIA',
  'QUALIFICA_PROFESSIONALE',
  'DIPLOMA',
  'ITS',
  'LAUREA_TRIENNALE',
  'LAUREA_MAGISTRALE',
  'DOTTORATO',
] as const;
export type EducationLevel = (typeof EDUCATION_LEVELS)[number];

export const TRANSPORT_MODES = ['AUTO_PROPRIA', 'MEZZI_PUBBLICI', 'BICICLETTA', 'A_PIEDI', 'ALTRO'] as const;
export type TransportMode = (typeof TRANSPORT_MODES)[number];

export const LICENSE_TYPES = [
  'AM',
  'A1',
  'A2',
  'A',
  'B',
  'BE',
  'C1',
  'C1E',
  'C',
  'CE',
  'D1',
  'D1E',
  'D',
  'DE',
  'CQC',
  'KB',
] as const;
export type LicenseType = (typeof LICENSE_TYPES)[number];

export const LANGUAGE_LEVELS = ['A1', 'A2', 'B1', 'B2', 'C1', 'C2', 'MADRELINGUA'] as const;
export type LanguageLevel = (typeof LANGUAGE_LEVELS)[number];

export const TICKET_STATUSES = [
  'NUOVA',
  'IN_ATTESA_APPROVAZIONE',
  'IN_LAVORAZIONE',
  'PROPOSTA_AZIENDA',
  'PROPOSTA_ACCOLTA',
  'APPUNTAMENTO',
  'IN_TIROCINIO',
  'FORM_RESTITUZIONE',
  'RIAPERTO',
] as const;
export type TicketStatus = (typeof TICKET_STATUSES)[number];

export const TICKET_TYPES = ['NORMAL', 'SPECIAL'] as const;
export type TicketType = (typeof TICKET_TYPES)[number];

/** Tipi di evento noti dello storico; altri tipi futuri si mostrano con il codice. */
export const COMPANY_EVENT_TYPES = [
  'PROPOSTA_INVIATA',
  'PROPOSTA_ACCOLTA',
  'PROPOSTA_RIFIUTATA',
  'APPUNTAMENTO_FISSATO',
  'APPUNTAMENTO_FALLITO',
  'TIROCINIO_AVVIATO',
  'TIROCINIO_CONCLUSO',
  'ESCLUSIONE',
  'ESCLUSIONE_TOLTA',
] as const;

/** Cause dell'appuntamento fallito (US-802); voci provvisorie. */
export const APPOINTMENT_FAILURE_CAUSES = [
  'AZIENDA_NON_CONFERMA',
  'BENEFICIARIO_RINUNCIA',
  'BENEFICIARIO_ASSENTE',
  'ALTRO',
] as const;
export type AppointmentFailureCause = (typeof APPOINTMENT_FAILURE_CAUSES)[number];
