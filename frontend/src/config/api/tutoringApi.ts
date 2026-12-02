import { axiosInstance } from '@/config/api/axiosInstance';
import { ENDPOINTS } from '@/config/api/Endpoint';
import type { ReferenceItem } from '@/config/api/referenceApi';

/** Avvio del tutoraggio (US-1403): il beneficiario si indica con il codice fiscale, nel corpo della richiesta. */
export type TutoringStart = { fiscalCode: string; projectId: string };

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
