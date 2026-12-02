import {
  keepPreviousData,
  useMutation,
  useQuery,
  useQueryClient,
  type UseMutationResult,
  type UseQueryResult,
} from '@tanstack/react-query';

import {
  fetchTutorings,
  startTutoring,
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
