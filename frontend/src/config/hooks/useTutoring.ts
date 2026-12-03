import {
  keepPreviousData,
  useMutation,
  useQuery,
  useQueryClient,
  type UseMutationResult,
  type UseQueryResult,
} from '@tanstack/react-query';

import type { TutoringOutcome } from '@/config/api/beneficiaryApi';
import {
  addMeeting,
  closeTutoring,
  correctMeeting,
  fetchTutoringDiary,
  fetchTutorings,
  startTutoring,
  type Meeting,
  type MeetingForm,
  type TutoringDiary,
  type TutoringPage,
  type TutoringSearch,
  type TutoringStart,
  type TutoringStarted,
} from '@/config/api/tutoringApi';
import { BENEFICIARIES_KEY } from '@/config/hooks/useBeneficiaries';

export const TUTORINGS_KEY = ['tutorings'] as const;

/** «I miei tutoraggi» (US-1408), a pagine: la pagina precedente resta mentre arriva la nuova. */
export const useTutorings = (params: TutoringSearch): UseQueryResult<TutoringPage> =>
  useQuery({
    queryKey: [...TUTORINGS_KEY, params],
    queryFn: () => fetchTutorings(params),
    placeholderData: keepPreviousData,
  });

/** Avvio del tutoraggio (US-1403): cambiano la scheda, l'elenco dei beneficiari, chi la modifica e i miei tutoraggi. */
export const useStartTutoring = (): UseMutationResult<TutoringStarted, unknown, TutoringStart> => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (start: TutoringStart) => startTutoring(start),
    onSettled: () =>
      Promise.all([
        queryClient.invalidateQueries({ queryKey: BENEFICIARIES_KEY }),
        queryClient.invalidateQueries({ queryKey: TUTORINGS_KEY }),
      ]),
  });
};

const diaryKey = (tutoringId: string) => [...TUTORINGS_KEY, tutoringId, 'meetings'] as const;

/** Diario degli incontri di un tutoraggio (US-1404). */
export const useTutoringDiary = (tutoringId: string): UseQueryResult<TutoringDiary> =>
  useQuery({ queryKey: diaryKey(tutoringId), queryFn: () => fetchTutoringDiary(tutoringId) });

export type MeetingSave = { meetingId?: string; form: MeetingForm };

/**
 * Registra un incontro o, con «meetingId», lo corregge (US-1404): cambiano il diario e l'ultimo incontro in «I miei
 * tutoraggi»; la scheda no.
 */
export const useSaveMeeting = (tutoringId: string): UseMutationResult<Meeting, unknown, MeetingSave> => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ meetingId, form }: MeetingSave) =>
      meetingId ? correctMeeting(tutoringId, meetingId, form) : addMeeting(tutoringId, form),
    onSettled: () => queryClient.invalidateQueries({ queryKey: TUTORINGS_KEY }),
  });
};

export type TutoringClose = { tutoringId: string; outcome: TutoringOutcome; closeDate: string };

/** Chiusura del tutoraggio (US-1405): cambiano la scheda, i beneficiari del Tutor e i suoi tutoraggi. */
export const useCloseTutoring = (): UseMutationResult<void, unknown, TutoringClose> => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ tutoringId, outcome, closeDate }: TutoringClose) =>
      closeTutoring(tutoringId, { outcome, closeDate }),
    onSettled: () =>
      Promise.all([
        queryClient.invalidateQueries({ queryKey: BENEFICIARIES_KEY }),
        queryClient.invalidateQueries({ queryKey: TUTORINGS_KEY }),
      ]),
  });
};
