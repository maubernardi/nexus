import { axiosInstance } from '@/config/api/axiosInstance';
import { ENDPOINTS } from '@/config/api/Endpoint';
import type { Municipality } from '@/config/api/municipalityApi';
import type { ReferenceItem } from '@/config/api/referenceApi';
import type {
  EducationLevel,
  Gender,
  LanguageLevel,
  LicenseType,
  TicketStatus,
  TransportMode,
} from '@/lib/domainValues';

export type BeneficiaryLanguage = { language: string; level: LanguageLevel };

/**
 * Scheda del beneficiario dal modulo (US-208). Obbligatori nome, cognome, codice fiscale, sesso e anno di nascita (con la
 * data di nascita l'anno viene da lì); zona, patente, mezzo proprio e L. 68/99 facoltativi: `null` = non indicato.
 */
export type BeneficiaryCreate = {
  firstName: string;
  lastName: string;
  /** Obbligatorio (US-207), in maiuscolo. */
  fiscalCode: string;
  birthYear: number | null;
  gender: Gender;
  nationality: string | null;
  citizenship: string | null;
  residenceZoneId: string | null;
  /** Senza tipi: `false` = nessuna patente, `null` = non indicata. */
  hasDrivingLicense: boolean | null;
  licenseTypes: LicenseType[];
  hasVehicle: boolean | null;
  transportMode: TransportMode | null;
  hasLaw68: boolean | null;
  educationLevel: EducationLevel | null;
  constraints: string | null;
  languages: BeneficiaryLanguage[];
  /** Contatti e presa in carico (US-206), tutti facoltativi. */
  email: string | null;
  phone: string | null;
  careAgencyId: string | null;
  caseManagerName: string | null;
  caseManagerOffice: string | null;
  caseManagerPhone: string | null;
  caseManagerEmail: string | null;
  /** Nascita e residenza (US-208, prima nella scheda del tirocinio), facoltative. */
  birthDate: string | null;
  birthPlace: string | null;
  residenceMunicipalityId: string | null;
  residenceStreet: string | null;
  residenceStreetNumber: string | null;
  /** Presa in carico del censimento (US-208): progetto e data di avvio; la modifica li ignora. */
  projectId?: string | null;
  startDate?: string | null;
};

export type Beneficiary = Omit<
  BeneficiaryCreate,
  | 'fiscalCode'
  | 'birthYear'
  | 'residenceZoneId'
  | 'hasDrivingLicense'
  | 'hasVehicle'
  | 'hasLaw68'
  | 'careAgencyId'
  | 'email'
  | 'phone'
  | 'caseManagerName'
  | 'caseManagerOffice'
  | 'caseManagerPhone'
  | 'caseManagerEmail'
  | 'birthDate'
  | 'birthPlace'
  | 'residenceMunicipalityId'
  | 'residenceStreet'
  | 'residenceStreetNumber'
  | 'projectId'
  | 'startDate'
> & {
  id: string;
  birthYear: number;
  /** L'API omette i dati non indicati (US-208): zona, patente, mezzo proprio, L. 68/99, nascita e residenza. */
  residenceZone?: ReferenceItem;
  hasDrivingLicense?: boolean;
  hasVehicle?: boolean;
  hasLaw68?: boolean;
  birthDate?: string;
  birthPlace?: string;
  residenceMunicipality?: Municipality;
  residenceStreet?: string;
  residenceStreetNumber?: string;
  /** Assente nei beneficiari registrati prima di US-207: «da completare». */
  fiscalCode?: string;
  /** L'API omette i campi vuoti. */
  email?: string;
  phone?: string;
  careAgency?: ReferenceItem;
  caseManagerName?: string;
  caseManagerOffice?: string;
  caseManagerPhone?: string;
  caseManagerEmail?: string;
  /** Ha un tirocinio aperto: l'ente non si cambia (US-206). */
  careAgencyLocked: boolean;
  /** Ha un tirocinio di inclusione aperto: nome, mail e telefono del case manager obbligatori. */
  caseManagerRequired: boolean;
  createdAt: string;
  ownerTutorName: string;
  /** L'utente corrente può modificarlo: il Tutor del tutoraggio aperto o, senza, il proprietario (US-203, Q14). */
  editable: boolean;
  /** Tutoraggio in corso, blocchi e progetti per l'avvio, per l'utente corrente (US-1403). */
  tutoring: BeneficiaryTutoring;
  /** CV caricato (US-205); assenti se non c'è. */
  cvFileName?: string;
  cvSizeBytes?: number;
};

export type BeneficiarySummary = {
  id: string;
  firstName: string;
  lastName: string;
  birthYear: number;
  /** Assente se la zona non è indicata (US-208). */
  residenceZoneName?: string;
  /** Solo nell'elenco del Tutor: numero della segnalazione aperta (una sola per beneficiario). */
  openTicketNumber?: number | null;
  /** Conservazione dei dati (US-1303); assente se normale. */
  retention?: RetentionStatus;
  /** Senza codice fiscale: «da completare» (US-207). */
  fiscalCodeMissing?: boolean;
  /** Solo nell'elenco del Tutor: in tutoraggio con un altro Tutor, non si segnala (US-1407, Q21). */
  blockingTutoring?: TutoringNotice;
  /** Solo nell'elenco del Tutor: il progetto in cui lo ha in carico; la segnalazione nasce lì (US-1414). */
  inChargeProject?: ReferenceItem;
  /** Solo nell'elenco del Tutor: i dati che mancano per inserire la segnalazione (US-209); assente se nessuno. */
  referralMissing?: ReferralItem[];
};

/** Dati della scheda che servono per inserire la segnalazione (US-209, PO 13/12). */
export type ReferralItem = 'residenceZone' | 'transportMode';

/**
 * Tutoraggio aperto o segnalazione aperta di un beneficiario, come li vede l'utente (US-1403, Q15): nome del Tutor e
 * data solo a chi è dello stesso progetto; agli altri solo il progetto. «mine»: il Tutor è l’utente.
 */
export type TutoringNotice = {
  projectName: string;
  tutorName?: string;
  startedAt?: string;
  mine: boolean;
  /** Il tutoraggio aperto, solo a chi ne vede il diario degli incontri (US-1404). */
  id?: string;
  /** Le segnalazioni collegate al tutoraggio aperto che l’utente vede, solo nella scheda (US-1407). */
  tickets?: TutoringTicket[];
  /** La presa in carico ha il diario degli incontri: solo nei progetti con il tutoraggio (US-1413). */
  diary: boolean;
};

/** Segnalazione collegata a un tutoraggio (US-1407): dal numero si apre la segnalazione. */
export type TutoringTicket = {
  id: string;
  number: number;
  status: TicketStatus;
};

/**
 * Presa in carico nella scheda (US-1403, US-1413): «open» la presa in carico aperta, «openTicket» la segnalazione aperta
 * di un altro Tutor, che impedisce l’avvio (la propria no); «startProjects» i progetti attivi del Tutor, con o senza il
 * tutoraggio; «startable» se si prende in carico ora.
 */
export type BeneficiaryTutoring = {
  open?: TutoringNotice;
  openTicket?: TutoringNotice;
  startProjects: ReferenceItem[];
  startable: boolean;
  /** Può chiudere il tutoraggio aperto: il suo Tutor o il Coordinatore del progetto (US-1405). */
  closable: boolean;
  /**
   * La presa in carico aperta da spostare a un altro Tutor del progetto (US-1409): solo all’ADMIN e al Coordinatore del
   * progetto, nella scheda. A parte da «open.id», che arriva solo a chi ne vede il diario.
   */
  transferableId?: string;
  /** Tutoraggi chiusi, dal più recente (US-1406); vuoto nella ricerca per codice fiscale. */
  history: TutoringHistoryItem[];
  /** Progetto in cui il Tutor del tutoraggio aperto invia da lì una segnalazione collegata (US-1407), se ora può. */
  ticketProjectId?: string;
  /** Manca l’ente che lo ha in carico, obbligatorio per la presa in carico: lo sceglie chi la avvia (PO, 10/12). */
  careAgencyMissing: boolean;
};

/**
 * Un tutoraggio chiuso nello storico (US-1406), anche di altri progetti; «id» per il diario in sola lettura, solo ai
 * Tutor che vedono la scheda.
 */
export type TutoringHistoryItem = {
  id?: string;
  projectName: string;
  tutorName: string;
  startedAt: string;
  closedAt: string;
  outcome: TutoringOutcome;
  /** Segnalazioni collegate, che restano dopo la chiusura (US-1407, Q16). */
  tickets?: TutoringTicket[];
  /** La presa in carico aveva il diario degli incontri (US-1413). */
  diary: boolean;
};

/** Beneficiario trovato con il codice fiscale esatto (US-1403); «visible»: se ne apre già la scheda. */
export type BeneficiaryLookup = {
  id: string;
  firstName: string;
  lastName: string;
  birthYear: number;
  visible: boolean;
  tutoring: BeneficiaryTutoring;
};

/** Ricerca per codice fiscale esatto (US-1403): il codice va nel corpo, mai nell'indirizzo. */
export const lookupBeneficiary = async (fiscalCode: string): Promise<BeneficiaryLookup> => {
  const { data } = await axiosInstance.post<BeneficiaryLookup>(`${ENDPOINTS.beneficiaries}/lookup`, {
    fiscalCode,
  });
  return data;
};

/** Conservazione dei dati di un beneficiario (US-1303). */
export type RetentionStatus = 'TO_ANONYMIZE' | 'KEPT' | 'ANONYMIZED';

/** Beneficiario nell'elenco dell'ADMIN, con il suo Tutor e la conservazione dei dati (US-1303). */
export type BeneficiaryRetentionItem = {
  id: string;
  firstName: string;
  lastName: string;
  birthYear: number;
  residenceZoneName?: string;
  ownerTutorName: string;
  retention?: RetentionStatus;
  anonymizationDueSince?: string;
  keptReason?: string;
};

/** Quanti beneficiari sono da anonimizzare, per la Home dell'ADMIN (US-1315). */
export const fetchToAnonymizeCount = async (): Promise<number> => {
  const { data } = await axiosInstance.get<number>(`${ENDPOINTS.beneficiaries}/to-anonymize-count`);
  return data;
};

export const fetchAllBeneficiaries = async (): Promise<BeneficiaryRetentionItem[]> => {
  const { data } = await axiosInstance.get<BeneficiaryRetentionItem[]>(`${ENDPOINTS.beneficiaries}/all`);
  return data;
};

/** Anonimizza un beneficiario da anonimizzare: restano le iniziali e i dati statistici (US-1303). */
export const anonymizeBeneficiary = async (id: string): Promise<void> => {
  await axiosInstance.post(`${ENDPOINTS.beneficiaries}/${encodeURIComponent(id)}/anonymize`);
};

/** Tiene per sempre i dati di un beneficiario da anonimizzare, con il motivo (US-1303). */
export const keepBeneficiary = async ({ id, reason }: { id: string; reason: string }): Promise<void> => {
  await axiosInstance.post(`${ENDPOINTS.beneficiaries}/${encodeURIComponent(id)}/keep`, { reason });
};

export const createBeneficiary = async (payload: BeneficiaryCreate): Promise<Beneficiary> => {
  const { data } = await axiosInstance.post<Beneficiary>(ENDPOINTS.beneficiaries, payload);
  return data;
};

export const fetchMyBeneficiaries = async (): Promise<BeneficiarySummary[]> => {
  const { data } = await axiosInstance.get<BeneficiarySummary[]>(ENDPOINTS.beneficiaries);
  return data;
};

export const fetchBeneficiary = async (id: string): Promise<Beneficiary> => {
  const { data } = await axiosInstance.get<Beneficiary>(
    `${ENDPOINTS.beneficiaries}/${encodeURIComponent(id)}`,
  );
  return data;
};

export const updateBeneficiary = async ({
  id,
  payload,
}: {
  id: string;
  payload: BeneficiaryCreate;
}): Promise<Beneficiary> => {
  const { data } = await axiosInstance.put<Beneficiary>(
    `${ENDPOINTS.beneficiaries}/${encodeURIComponent(id)}`,
    payload,
  );
  return data;
};

/** CV del beneficiario (US-205): solo PDF fino a 5 MB, lo carica il Tutor proprietario. */
export const CV_MAX_BYTES = 5 * 1024 * 1024;

export const uploadBeneficiaryCv = async ({ id, file }: { id: string; file: File }): Promise<Beneficiary> => {
  const body = new FormData();
  body.append('file', file);
  const { data } = await axiosInstance.put<Beneficiary>(
    `${ENDPOINTS.beneficiaries}/${encodeURIComponent(id)}/cv`,
    body,
  );
  return data;
};

export const deleteBeneficiaryCv = async (id: string): Promise<Beneficiary> => {
  const { data } = await axiosInstance.delete<Beneficiary>(
    `${ENDPOINTS.beneficiaries}/${encodeURIComponent(id)}/cv`,
  );
  return data;
};

export const downloadBeneficiaryCv = async (id: string): Promise<Blob> => {
  const { data } = await axiosInstance.get<Blob>(`${ENDPOINTS.beneficiaries}/${encodeURIComponent(id)}/cv`, {
    responseType: 'blob',
  });
  return data;
};

/**
 * Esito della chiusura del tutoraggio (US-1405), uguale per tutti i progetti; «TRANSFERRED» lo mette solo lo
 * spostamento a un altro Tutor (US-1409).
 */
export type TutoringOutcome = 'CONCLUDED' | 'DROPPED_OUT' | 'EMPLOYED' | 'TRANSFERRED';

/** Gli esiti che si scelgono alla chiusura: non lo spostamento (US-1409). */
export const TUTORING_OUTCOMES: readonly TutoringOutcome[] = ['CONCLUDED', 'DROPPED_OUT', 'EMPLOYED'];
