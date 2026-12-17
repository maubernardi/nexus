import { useMutation, type UseMutationResult } from '@tanstack/react-query';

import { downloadProjectReport, type ProjectReportRequest } from '@/config/api/reportApi';

/** Scaricamento del report di un progetto (US-1411). Senza rete fallisce subito, invece di aspettare che torni. */
export const useDownloadProjectReport = (): UseMutationResult<Blob, unknown, ProjectReportRequest> =>
  useMutation({ mutationFn: downloadProjectReport, networkMode: 'always' });
