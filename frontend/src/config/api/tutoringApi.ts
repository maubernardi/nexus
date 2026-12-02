import { axiosInstance } from '@/config/api/axiosInstance';
import { ENDPOINTS } from '@/config/api/Endpoint';

/** Avvio del tutoraggio (US-1403): il beneficiario si indica con il codice fiscale, nel corpo della richiesta. */
export type TutoringStart = { fiscalCode: string; projectId: string };

export type TutoringStarted = { id: string; beneficiaryId: string };

export const startTutoring = async (start: TutoringStart): Promise<TutoringStarted> => {
  const { data } = await axiosInstance.post<TutoringStarted>(ENDPOINTS.tutorings, start);
  return data;
};
