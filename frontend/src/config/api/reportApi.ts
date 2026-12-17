import { axiosInstance } from '@/config/api/axiosInstance';
import { ENDPOINTS } from '@/config/api/Endpoint';

/** Progetto e date di un report (US-1411), in formato aaaa-mm-gg; senza `from` le segnalazioni si contano dall'inizio. */
export type ProjectReportRequest = { projectId: string; date: string; from?: string };

/** I numeri del progetto alla data, in Excel (.xlsx). */
export const downloadProjectReport = async ({
  projectId,
  date,
  from,
}: ProjectReportRequest): Promise<Blob> => {
  const { data } = await axiosInstance.get<Blob>(`${ENDPOINTS.projectReports}/${projectId}`, {
    params: from ? { date, from } : { date },
    responseType: 'blob',
  });
  return data;
};
