import { useMutation, useQueryClient, type UseMutationResult } from '@tanstack/react-query';

import { startTutoring, type TutoringStart, type TutoringStarted } from '@/config/api/tutoringApi';
import { BENEFICIARIES_KEY } from '@/config/hooks/useBeneficiaries';

/** Avvio del tutoraggio (US-1403): cambiano la scheda, l'elenco dei beneficiari e chi la modifica. */
export const useStartTutoring = (): UseMutationResult<TutoringStarted, unknown, TutoringStart> => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (start: TutoringStart) => startTutoring(start),
    onSettled: () => queryClient.invalidateQueries({ queryKey: BENEFICIARIES_KEY }),
  });
};
