import { axiosInstance } from '@/config/api/axiosInstance';
import { ENDPOINTS } from '@/config/api/Endpoint';
import type { TutoringOutcome } from '@/config/api/beneficiaryApi';
import type { ReferenceItem } from '@/config/api/referenceApi';
import type { TutorOption } from '@/config/api/ticketTransferApi';

/** Avvio del tutoraggio (US-1403): il beneficiario si indica con il codice fiscale, nel corpo della richiesta. */
export type TutoringStart = {
  fiscalCode: string;
  projectId: string;
  /** Giorno di avvio (ISO), scelto da chi avvia (PO, 03/12). */
  startDate: string;
  /** Ente che lo ha in carico, solo se la scheda non ce l’ha: obbligatorio per la presa in carico (PO, 10/12). */
  careAgencyId?: string;
  /**
   * Dalla scheda del beneficiario (US-208): se la scheda non ha il codice fiscale, quello scritto nella finestra entra
   * nella scheda; altrimenti deve essere il suo.
   */
  beneficiaryId?: string;
};

export type TutoringStarted = { id: string; beneficiaryId: string };

export const startTutoring = async (start: TutoringStart): Promise<TutoringStarted> => {
  const { data } = await axiosInstance.post<TutoringStarted>(ENDPOINTS.tutorings, start);
  return data;
};

/** Un tutoraggio aperto in «I miei tutoraggi» (US-1408); «mine»: lo segue l'utente, gli altri li vede da Coordinatore. */
export type TutoringItem = {
  id: string;
  beneficiaryId: string;
  firstName: string;
  lastName: string;
  projectName: string;
  tutorName: string;
  startedAt: string;
  mine: boolean;
  /** Data ISO dell'ultimo incontro (US-1404); assente senza incontri. */
  lastMeetingDate?: string;
  meetingCount: number;
  /** La presa in carico ha il diario degli incontri (US-1413); senza, ultimo incontro e numero non ci sono. */
  diary: boolean;
};

/** Una pagina di «I miei tutoraggi», «page» da 0; «projects»: i progetti per il filtro. */
export type TutoringPage = {
  tutorings: TutoringItem[];
  total: number;
  page: number;
  size: number;
  projects: ReferenceItem[];
};

export type TutoringSearch = { search?: string; projectId?: string; page: number; size: number };

export const fetchTutorings = async (params: TutoringSearch): Promise<TutoringPage> => {
  const { data } = await axiosInstance.get<TutoringPage>(ENDPOINTS.tutorings, { params });
  // l'API omette i campi vuoti
  return { ...data, tutorings: data.tutorings ?? [], projects: data.projects ?? [] };
};

/** Un incontro del diario (US-1404); «notes» solo al Tutor del tutoraggio e al Coordinatore del progetto. */
export type Meeting = { id: string; date: string; type: ReferenceItem; notes?: string };

/**
 * Diario degli incontri come lo vede l'utente (US-1404): «editable» per il Tutor del tutoraggio aperto, con le
 * tipologie che può scegliere; «notesVisible» per lui e per il Coordinatore.
 */
export type TutoringDiary = {
  tutoringId: string;
  tutorName: string;
  notesVisible: boolean;
  editable: boolean;
  meetings: Meeting[];
  types: ReferenceItem[];
};

/** Incontro nuovo o corretto: data ISO, tipologia, note. */
export type MeetingForm = { date: string; meetingTypeId: string; notes: string };

const meetingsUrl = (tutoringId: string): string => `${ENDPOINTS.tutorings}/${tutoringId}/meetings`;

export const fetchTutoringDiary = async (tutoringId: string): Promise<TutoringDiary> => {
  const { data } = await axiosInstance.get<TutoringDiary>(meetingsUrl(tutoringId));
  // l'API omette i campi vuoti
  return { ...data, meetings: data.meetings ?? [], types: data.types ?? [] };
};

export const addMeeting = async (tutoringId: string, form: MeetingForm): Promise<Meeting> => {
  const { data } = await axiosInstance.post<Meeting>(meetingsUrl(tutoringId), form);
  return data;
};

export const correctMeeting = async (
  tutoringId: string,
  meetingId: string,
  form: MeetingForm,
): Promise<Meeting> => {
  const { data } = await axiosInstance.put<Meeting>(`${meetingsUrl(tutoringId)}/${meetingId}`, form);
  return data;
};

/** Chiusura con l'esito e il giorno (ISO) scelto da chi chiude (US-1405; PO, 03/12). */
export type TutoringCloseForm = { outcome: TutoringOutcome; closeDate: string };

/** Chiusura del tutoraggio (US-1405): il suo Tutor o il Coordinatore del progetto. */
export const closeTutoring = async (tutoringId: string, form: TutoringCloseForm): Promise<void> => {
  await axiosInstance.post(`${ENDPOINTS.tutorings}/${tutoringId}/close`, form);
};

/** I Tutor attivi del progetto a cui spostare la presa in carico, tranne il suo (US-1409). */
export const fetchTransferTargets = async (tutoringId: string): Promise<TutorOption[]> => {
  const { data } = await axiosInstance.get<TutorOption[]>(
    `${ENDPOINTS.tutorings}/${tutoringId}/transfer-targets`,
  );
  return data;
};

/** Spostamento con il Tutor che la riceve e il giorno (ISO) scelto da chi sposta (US-1409). */
export type TutoringTransferForm = { tutorId: string; transferDate: string };

/** Sposta la presa in carico a un altro Tutor (US-1409): l’ADMIN o il Coordinatore del progetto. */
export const transferTutoring = async (tutoringId: string, form: TutoringTransferForm): Promise<void> => {
  await axiosInstance.post(`${ENDPOINTS.tutorings}/${tutoringId}/transfer`, form);
};
