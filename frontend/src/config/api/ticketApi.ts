import { axiosInstance } from '@/config/api/axiosInstance';
import type { BeneficiarySummary } from '@/config/api/beneficiaryApi';
import type { BoardPostStatus } from '@/config/api/boardPostApi';
import { ENDPOINTS } from '@/config/api/Endpoint';
import type { Role } from '@/config/auth/types';
import type { ReferenceItem } from '@/config/api/referenceApi';
import type { AppointmentFailureCause, TicketStatus, TicketType } from '@/lib/domainValues';

/** Tipologia del catalogo (`jobCategoryId`) oppure nuova tipologia da approvare (`jobFreeText`, US-302). */
export type TicketCreate = {
  beneficiaryId: string;
  projectId: string;
  jobCategoryId: string | null;
  jobFreeText: string | null;
  /** Sede di competenza (US-308): obbligatoria se il progetto ne ha. */
  competenceSiteId: string | null;
  /** Tipo di tirocinio (US-605): tra quelli ammessi dal progetto. */
  internshipTypeId: string;
};

export type Ticket = {
  id: string;
  number: number;
  type: TicketType;
  status: TicketStatus;
  fastTrack: boolean;
  /** Da rimandare nelle richieste di cambio di stato (blocco ottimistico). */
  version: number;
  beneficiary: BeneficiarySummary;
  project: ReferenceItem;
  requestedJobCategory: ReferenceItem | null;
  createdAt: string;
};

/** Campi dell'elenco per la nuova tipologia (US-302). */
type NewCategoryInfo = {
  /** Nuova tipologia proposta dal Tutor, in attesa di approvazione. */
  requestedJobFreeText: string | null;
};

/** Candidatura di un beneficiario del Tutor a un annuncio della bacheca (US-306): nasce una segnalazione speciale. */
export type TicketSpecialCreate = {
  boardPostId: string;
  beneficiaryId: string;
  /** Solo per un annuncio aperto a tutti: per uno riservato vale il progetto dell'annuncio. */
  projectId: string | null;
  /** Sede di competenza (US-308): obbligatoria se il progetto ne ha. */
  competenceSiteId: string | null;
  /** Tipo di tirocinio (US-605): tra quelli ammessi dal progetto. */
  internshipTypeId: string;
};

export const submitSpecialTicket = async (payload: TicketSpecialCreate): Promise<Ticket> => {
  const { data } = await axiosInstance.post<Ticket>(`${ENDPOINTS.tickets}/special`, payload);
  return data;
};

export const submitTicket = async (payload: TicketCreate): Promise<Ticket> => {
  const { data } = await axiosInstance.post<Ticket>(ENDPOINTS.tickets, payload);
  return data;
};

/** Tirocinio finito alla data prevista e non chiuso (US-1203): finché ce ne sono, il Tutor non apre segnalazioni. */
export type InternshipToClose = {
  ticketId: string;
  ticketNumber: number;
  /** Fine prevista, con le proroghe (aaaa-mm-gg). */
  endDate: string;
};

export const fetchInternshipsToClose = async (): Promise<InternshipToClose[]> => {
  const { data } = await axiosInstance.get<InternshipToClose[]>(`${ENDPOINTS.tickets}/internships-to-close`);
  return data;
};

/** Riga dell'elenco delle segnalazioni (Home, US-303). */
export type TicketListItem = Ticket &
  NewCategoryInfo & {
    tutorName: string;
    assignedOperatorName: string | null;
    /** Ultimo giorno utile del timer attivo (aaaa-mm-gg), null senza scadenza (US-307). */
    timerDeadline: string | null;
    /** Promemoria del timer già inviato: scadenza vicina (US-307). */
    timerDueSoon: boolean;
  };

/** Viste dell'elenco: MINE e PROJECT per il Tutor, le altre per Call Center e ADMIN. */
export type TicketListView = 'MINE' | 'PROJECT' | 'TO_TAKE' | 'TO_APPROVE' | 'ASSIGNED_TO_ME' | 'ALL';

export type TicketListQuery = { view: TicketListView; status?: TicketStatus; projectId?: string };

export const fetchTickets = async (query: TicketListQuery): Promise<TicketListItem[]> => {
  const { data } = await axiosInstance.get<TicketListItem[]>(ENDPOINTS.tickets, { params: query });
  return data;
};

export const takeCharge = async ({
  id,
  version,
}: {
  id: string;
  version: number;
}): Promise<TicketListItem> => {
  const { data } = await axiosInstance.post<TicketListItem>(`${ENDPOINTS.tickets}/${id}/take-charge`, {
    version,
  });
  return data;
};

/** Segnalazione a cui è assegnata una mansione (US-605), con il tipo di tirocinio; l'API omette il tipo se manca. */
export type JobSlotAssignment = {
  ticketNumber: number;
  internshipType?: ReferenceItem | null;
};

export type JobSlotMatch = {
  id: string;
  title: string;
  description: string | null;
  companyId: string;
  companyName: string;
  /** L'azienda è una nave scuola (US-515): il 🚢 accanto al nome. */
  companyTrainingShip?: boolean;
  jobCategory: ReferenceItem;
  zone: ReferenceItem;
  version: number;
  /** Segnalazioni di altri tipi a cui la mansione è già assegnata (US-605): l'avviso nell'abbinamento. */
  assignments?: JobSlotAssignment[];
};

export type TicketDetail = {
  id: string;
  number: number;
  type: TicketType;
  status: TicketStatus;
  fastTrack: boolean;
  version: number;
  beneficiary: BeneficiarySummary;
  /** Facoltativa dal censimento (US-208): assente se non indicata. */
  beneficiaryZone?: ReferenceItem;
  project: ReferenceItem;
  requestedJobCategory: ReferenceItem | null;
  requestedJobFreeText: string | null;
  tutorName: string;
  assignedOperatorName: string | null;
  assignedToMe: boolean;
  proposal: JobSlotMatch | null;
  createdAt: string;
  /** L'utente corrente è il Tutor della segnalazione: può accettare la proposta (US-701). */
  myTicket: boolean;
  /** Ultimo giorno lavorativo del timer della proposta accettata (aaaa-mm-gg), se attivo. */
  timerDeadline: string | null;
  /** Ultimo annuncio nato dal rilancio in bacheca di questa segnalazione (US-803); l'API omette i campi vuoti. */
  relaunchPostId?: string | null;
  relaunchPostNumber?: number | null;
  relaunchPostStatus?: BoardPostStatus | null;
  /** Annuncio della bacheca a cui è candidata la segnalazione speciale (US-306). */
  boardPostId?: string | null;
  boardPostNumber?: number | null;
  /** Report di restituzione inviato (US-1101), solo in FORM_RESTITUZIONE. */
  closureReport?: ClosureReport;
  /** Sede di competenza (US-308), se c'è. */
  competenceSite?: ReferenceItem;
  /** L'utente corrente può correggere la sede: ADMIN o Coordinatore del progetto. */
  canChangeCompetenceSite: boolean;
  /** Tipo di tirocinio (US-605); assente se il Tutor non l'ha ancora indicato. */
  internshipType?: ReferenceItem | null;
  /** Il Tutor della segnalazione può indicarlo o correggerlo, fino all'avvio del tirocinio. */
  canChangeInternshipType: boolean;
  /** I tipi che il Tutor può scegliere. */
  internshipTypes?: ReferenceItem[];
  /** Il Tutor della segnalazione corregge la richiesta (US-309): prima della proposta o da riaperta. */
  canCorrectRequest: boolean;
  /** ...e anche il progetto: solo prima della proposta; nella riaperta si corregge la mansione (PO, 28/11). */
  canCorrectProject: boolean;
  /** Nota dell'appuntamento in vigore (US-804), solo in «Appuntamento»; l'API la omette se non c'è. */
  appointmentNote?: string;
  /** Il Tutor della segnalazione corregge la nota dell'appuntamento: solo in «Appuntamento». */
  canCorrectAppointmentNote: boolean;
  /** Il tutoraggio a cui è collegata (US-1407); il diario resta nella scheda del beneficiario. */
  tutoring?: TicketTutoring;
};

/** Tutoraggio collegato alla segnalazione (US-1407): Tutor, avvio e, se è chiuso, chiusura. */
export type TicketTutoring = {
  tutorName: string;
  startedAt: string;
  closedAt?: string;
};

/**
 * Report di restituzione inviato (US-1101), non più modificabile. L'API omette i campi vuoti: testi non scritti, la
 * voce dell'esito non scelto (formula se non assunto, motivo se assunto) e la fine effettiva nei report inviati prima
 * di US-1009.
 */
export type ClosureReport = {
  /** Fine effettiva del tirocinio (aaaa-mm-gg), per la relazione finale. */
  actualEndDate?: string;
  /** Motivo di chiusura (US-1103): interruzione anticipata o chiusura regolare; assente nei report di prima. */
  closureReason?: ReferenceItem;
  /** Descrizione dell'interruzione anticipata; assente con la chiusura regolare. */
  interruptionDetails?: string;
  companySatisfaction: number;
  beneficiarySatisfaction: number;
  objectives?: string;
  difficulties?: string;
  hired: boolean;
  hiringFormula?: ReferenceItem;
  noHireReason?: ReferenceItem;
  jobSlotStillAvailable: boolean;
  submittedAt: string;
  submittedBy: string;
  /** Valutazione dell'azienda (US-1104): voti da 1 a 5 e nota; assenti nei report inviati prima. */
  companyInteraction?: number;
  companyWelcome?: number;
  companyTraining?: number;
  companyReviewNote?: string;
  /** Il Tutor ha proposto l'azienda come nave scuola (US-515). */
  trainingShipProposed?: boolean;
};

/** Report di restituzione dal modulo (US-1101): conta la formula se assunto, il motivo se non assunto. */
export type ClosureReportForm = {
  actualEndDate: string;
  /** Solo con la fine effettiva prima di quella prevista (US-1103); altrimenti il server usa la chiusura regolare. */
  closureReasonId: string | null;
  /** Descrizione dell'interruzione anticipata, obbligatoria con il motivo (PO, 16/11). */
  interruptionDetails: string | null;
  companySatisfaction: number;
  beneficiarySatisfaction: number;
  objectives: string | null;
  difficulties: string | null;
  hired: boolean;
  hiringFormulaId: string | null;
  noHireReasonId: string | null;
  jobSlotStillAvailable: boolean;
  /** Valutazione dell'azienda (US-1104): tre voti da 1 a 5 e la nota facoltativa. */
  companyInteraction: number;
  companyWelcome: number;
  companyTraining: number;
  companyReviewNote: string | null;
  /** «L'azienda è adatta come nave scuola?» (US-515): null = nessuna risposta. */
  trainingShipProposed: boolean | null;
};

export type CompatibleFilters = { zoneId?: string; jobCategoryId?: string };

export const fetchTicket = async (id: string): Promise<TicketDetail> => {
  const { data } = await axiosInstance.get<TicketDetail>(`${ENDPOINTS.tickets}/${id}`);
  return data;
};

/** Voce della cronologia (US-305); `action` è il nome della transizione o dell'azione registrata nell'audit. */
export type TicketEvent = {
  at: string;
  authorName: string;
  /** Ruoli con cui l'autore ha agito (US-119): assenti negli eventi registrati prima. */
  authorRoles?: Role[];
  action: string;
  fromStatus: TicketStatus | null;
  toStatus: TicketStatus | null;
  detail: string | null;
  note: string | null;
};

export const fetchTicketHistory = async (id: string): Promise<TicketEvent[]> => {
  const { data } = await axiosInstance.get<TicketEvent[]>(`${ENDPOINTS.tickets}/${id}/history`);
  return data;
};

export const fetchCompatibleJobSlots = async (
  id: string,
  filters: CompatibleFilters,
): Promise<JobSlotMatch[]> => {
  const { data } = await axiosInstance.get<JobSlotMatch[]>(
    `${ENDPOINTS.tickets}/${id}/compatible-job-slots`,
    {
      params: filters,
    },
  );
  return data;
};

export const matchTicket = async ({
  id,
  jobSlotId,
  ticketVersion,
  jobSlotVersion,
}: {
  id: string;
  jobSlotId: string;
  ticketVersion: number;
  jobSlotVersion: number;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/match`, {
    jobSlotId,
    ticketVersion,
    jobSlotVersion,
  });
  return data;
};

export const takeOverTicket = async ({
  id,
  version,
}: {
  id: string;
  version: number;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/take-over`, {
    version,
  });
  return data;
};

export const acceptProposal = async ({
  id,
  version,
}: {
  id: string;
  version: number;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/accept`, { version });
  return data;
};

/** Il Call Center approva la corsia veloce (US-403): proposta con la mansione dell'annuncio, annuncio archiviato. */
export const approveFastTrack = async ({
  id,
  version,
}: {
  id: string;
  version: number;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/fast-track/approve`, {
    version,
  });
  return data;
};

/** Il Call Center rifiuta la corsia veloce con il motivo (US-404): resta in lavorazione normale. */
export const rejectFastTrack = async ({
  id,
  version,
  reason,
}: {
  id: string;
  version: number;
  reason: string;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/fast-track/reject`, {
    version,
    reason,
  });
  return data;
};

export const approveCategory = async ({
  id,
  name,
  version,
}: {
  id: string;
  name: string;
  version: number;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/category/approve`, {
    name,
    version,
  });
  return data;
};

export const rejectCategory = async ({
  id,
  jobCategoryId,
  reason,
  version,
}: {
  id: string;
  jobCategoryId: string;
  reason: string;
  version: number;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/category/reject`, {
    jobCategoryId,
    reason,
    version,
  });
  return data;
};

/** Il Tutor della segnalazione avvia il tirocinio (US-1003): solo con la scheda completa. */
export const startInternship = async ({
  id,
  version,
}: {
  id: string;
  version: number;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/start`, { version });
  return data;
};

/** Il Tutor della segnalazione invia il report di restituzione (US-1101): il percorso si chiude. */
export const submitClosureReport = async ({
  id,
  version,
  report,
}: {
  id: string;
  version: number;
  report: ClosureReportForm;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/closure-report`, {
    version,
    ...report,
  });
  return data;
};

export const appointmentSet = async ({
  id,
  version,
  note,
}: {
  id: string;
  version: number;
  note: string | null;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/appointment-set`, {
    version,
    note,
  });
  return data;
};

export const appointmentFailed = async ({
  id,
  version,
  cause,
  note,
  relaunch,
}: {
  id: string;
  version: number;
  cause: AppointmentFailureCause;
  note: string | null;
  /** Chiede il rilancio della mansione in bacheca (US-803). */
  relaunch: boolean;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/appointment-failed`, {
    version,
    cause,
    note,
    relaunch,
  });
  return data;
};

export const rejectProposal = async ({
  id,
  version,
  reason,
}: {
  id: string;
  version: number;
  reason: string;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.post<TicketDetail>(`${ENDPOINTS.tickets}/${id}/reject`, {
    version,
    reason,
  });
  return data;
};

export type CompanyExclusion = {
  companyId: string;
  companyName: string;
  reason: string | null;
  createdAt: string;
  authorName: string;
  /** Solo per un'esclusione tolta (US-606): l'API omette i campi vuoti. */
  removedAt?: string;
  removalAuthorName?: string;
  removalReason?: string;
};

export const fetchExclusions = async (id: string): Promise<CompanyExclusion[]> => {
  const { data } = await axiosInstance.get<CompanyExclusion[]>(`${ENDPOINTS.tickets}/${id}/exclusions`);
  return data;
};

export const excludeCompany = async ({
  id,
  companyId,
  reason,
}: {
  id: string;
  companyId: string;
  reason: string;
}): Promise<CompanyExclusion[]> => {
  const { data } = await axiosInstance.post<CompanyExclusion[]>(`${ENDPOINTS.tickets}/${id}/exclusions`, {
    companyId,
    reason,
  });
  return data;
};

/** Toglie l'esclusione di un'azienda con il motivo (US-606): torna tra le compatibili, l'esclusione resta tra le tolte. */
export const removeExclusion = async ({
  id,
  companyId,
  reason,
}: {
  id: string;
  companyId: string;
  reason: string;
}): Promise<CompanyExclusion[]> => {
  const { data } = await axiosInstance.post<CompanyExclusion[]>(
    `${ENDPOINTS.tickets}/${id}/exclusions/${companyId}/removal`,
    { reason },
  );
  return data;
};

/** Indica o corregge il tipo di tirocinio (US-605): il Tutor della segnalazione, fino all'avvio. */
export const changeInternshipType = async ({
  id,
  internshipTypeId,
}: {
  id: string;
  internshipTypeId: string;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.put<TicketDetail>(
    `${ENDPOINTS.tickets}/${encodeURIComponent(id)}/internship-type`,
    { internshipTypeId },
  );
  return data;
};

/**
 * Correzione di progetto e mansione richiesta (US-309): solo il Tutor della segnalazione, prima della proposta. Sede e
 * tipo servono se cambia il progetto; il testo libero se la tipologia nuova aspetta l'approvazione.
 */
export type TicketRequestCorrection = {
  version: number;
  projectId: string;
  jobCategoryId: string | null;
  jobFreeText: string | null;
  competenceSiteId: string | null;
  internshipTypeId: string | null;
};

export const correctTicketRequest = async ({
  id,
  form,
}: {
  id: string;
  form: TicketRequestCorrection;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.put<TicketDetail>(
    `${ENDPOINTS.tickets}/${encodeURIComponent(id)}/request`,
    form,
  );
  return data;
};

/** Correzione della nota dell'appuntamento (US-804): solo il Tutor della segnalazione, in «Appuntamento». */
export const correctAppointmentNote = async ({
  id,
  form,
}: {
  id: string;
  form: { version: number; note: string };
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.put<TicketDetail>(
    `${ENDPOINTS.tickets}/${encodeURIComponent(id)}/appointment-note`,
    form,
  );
  return data;
};

/** Corregge la sede di competenza (US-308): solo ADMIN e Coordinatore del progetto. */
export const changeCompetenceSite = async ({
  id,
  competenceSiteId,
}: {
  id: string;
  competenceSiteId: string;
}): Promise<TicketDetail> => {
  const { data } = await axiosInstance.put<TicketDetail>(
    `${ENDPOINTS.tickets}/${encodeURIComponent(id)}/competence-site`,
    { competenceSiteId },
  );
  return data;
};
