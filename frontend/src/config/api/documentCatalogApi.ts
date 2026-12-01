import { axiosInstance } from '@/config/api/axiosInstance';
import { ENDPOINTS } from '@/config/api/Endpoint';
import type { ReferenceItem } from '@/config/api/referenceApi';

/** Dettagli dei cataloghi per i documenti reali (US-115, US-1011), solo per l'ADMIN. */

export type CompetenceSite = {
  id: string;
  code: string;
  name: string;
  active: boolean;
  projects: ReferenceItem[];
};

/** Tipi ammessi da un progetto; vuoto = tutti. */
export type ProjectInternshipTypes = {
  project: ReferenceItem;
  active: boolean;
  internshipTypes: ReferenceItem[];
};

/** Funzionalità accese in un progetto (US-1401). */
export type ProjectFeatures = {
  project: ReferenceItem;
  active: boolean;
  referrals: boolean;
  tutoring: boolean;
};

/** Codice di «Pregresso», la tipologia di incontro che c'è sempre nei progetti con il tutoraggio (US-1402). */
export const PRIOR_MEETING_TYPE = 'PREGRESSO';

/** Tipologie di incontro di un progetto (US-1402): prima «Pregresso», poi quelle scelte per nome. */
export type ProjectMeetingTypes = {
  project: ReferenceItem;
  active: boolean;
  tutoring: boolean;
  meetingTypes: ReferenceItem[];
};

/**
 * Dati dei documenti di un progetto (US-1011): il riferimento all'avviso in vigore (`defaultNotice` = è il testo
 * predefinito) e la riga di intestazione con codice e CUP, omessa se manca.
 */
/** Dati del soggetto promotore di un progetto (US-1013): tutti facoltativi, le date come aaaa-mm-gg. */
export const PROMOTER_FIELDS = [
  'name',
  'address',
  'fiscalCode',
  'representative',
  'representativeRole',
  'representativeBirthPlace',
  'representativeBirthDate',
  'phone',
  'email',
  'pec',
  'inailPosition',
  'rcInsurer',
  'rcPolicy',
  'rcExpiry',
] as const;

export type PromoterField = (typeof PROMOTER_FIELDS)[number];

export type ProjectPromoter = Partial<Record<PromoterField, string>>;

/** Variabile libera di un progetto (US-1013): il nome è il segnaposto {NOME} dei suoi modelli. */
export type ProjectVariable = { name: string; value: string; description?: string };

export type ProjectDocuments = {
  project: ReferenceItem;
  active: boolean;
  noticeReference: string;
  defaultNotice: boolean;
  headerLine?: string;
  promoter?: ProjectPromoter;
  variables?: ProjectVariable[];
};

export type ProjectDocumentsUpdate = {
  id: string;
  noticeReference: string | null;
  headerLine: string | null;
  promoter: Record<PromoterField, string | null>;
  variables: { name: string; value: string; description: string | null }[];
};

export const CARE_AGENCY_KINDS = [
  'COMUNE',
  'UNIONE_COMUNI',
  'COMUNITA_MONTANA',
  'SOCIETA_DELLA_SALUTE',
  'AZIENDA_SANITARIA',
  'UIEPE',
  'ALTRO',
] as const;
export type CareAgencyKind = (typeof CARE_AGENCY_KINDS)[number];

export type CareAgencyData = {
  kind: CareAgencyKind;
  fiscalCode?: string;
  legalAddress?: string;
  representativeName?: string;
  representativeRole?: string;
  representativeBirthPlace?: string;
  /** Data ISO. */
  representativeBirthDate?: string;
  referentName?: string;
  referentPhone?: string;
  referentEmail?: string;
};

export type CareAgency = CareAgencyData & {
  id: string;
  code: string;
  name: string;
  active: boolean;
  version: number;
};

const base = ENDPOINTS.documentCatalogs;

export const fetchCompetenceSites = async (): Promise<CompetenceSite[]> => {
  const { data } = await axiosInstance.get<CompetenceSite[]>(`${base}/competence-sites`);
  return data;
};

export const setCompetenceSiteProjects = async ({
  id,
  ids,
}: {
  id: string;
  ids: string[];
}): Promise<CompetenceSite> => {
  const { data } = await axiosInstance.put<CompetenceSite>(
    `${base}/competence-sites/${encodeURIComponent(id)}/projects`,
    { ids },
  );
  return data;
};

export const fetchProjectInternshipTypes = async (): Promise<ProjectInternshipTypes[]> => {
  const { data } = await axiosInstance.get<ProjectInternshipTypes[]>(`${base}/project-internship-types`);
  return data;
};

export const setProjectInternshipTypes = async ({
  id,
  ids,
}: {
  id: string;
  ids: string[];
}): Promise<ProjectInternshipTypes> => {
  const { data } = await axiosInstance.put<ProjectInternshipTypes>(
    `${base}/projects/${encodeURIComponent(id)}/internship-types`,
    { ids },
  );
  return data;
};

export const fetchProjectFeatures = async (): Promise<ProjectFeatures[]> => {
  const { data } = await axiosInstance.get<ProjectFeatures[]>(`${base}/project-features`);
  return data;
};

/** Accende o spegne segnalazioni e tutoraggio: spenti, non se ne avviano di nuovi; gli aperti proseguono. */
export const setProjectFeatures = async ({
  id,
  referrals,
  tutoring,
}: {
  id: string;
  referrals: boolean;
  tutoring: boolean;
}): Promise<ProjectFeatures> => {
  const { data } = await axiosInstance.put<ProjectFeatures>(
    `${base}/projects/${encodeURIComponent(id)}/features`,
    { referrals, tutoring },
  );
  return data;
};

export const fetchProjectMeetingTypes = async (): Promise<ProjectMeetingTypes[]> => {
  const { data } = await axiosInstance.get<ProjectMeetingTypes[]>(`${base}/project-meeting-types`);
  return data;
};

/** Tipologie ammesse oltre a «Pregresso», che c'è sempre. */
export const setProjectMeetingTypes = async ({
  id,
  ids,
}: {
  id: string;
  ids: string[];
}): Promise<ProjectMeetingTypes> => {
  const { data } = await axiosInstance.put<ProjectMeetingTypes>(
    `${base}/projects/${encodeURIComponent(id)}/meeting-types`,
    { ids },
  );
  return data;
};

export const fetchProjectDocuments = async (): Promise<ProjectDocuments[]> => {
  const { data } = await axiosInstance.get<ProjectDocuments[]>(`${base}/project-documents`);
  return data;
};

/**
 * Testi vuoti = avviso predefinito, nessuna intestazione, dato del promotore assente. Le variabili sono l'elenco
 * completo: quelle che mancano si tolgono (US-1013).
 */
export const updateProjectDocuments = async ({
  id,
  ...body
}: ProjectDocumentsUpdate): Promise<ProjectDocuments> => {
  const { data } = await axiosInstance.put<ProjectDocuments>(
    `${base}/projects/${encodeURIComponent(id)}/documents`,
    body,
  );
  return data;
};

export const fetchCareAgencies = async (): Promise<CareAgency[]> => {
  const { data } = await axiosInstance.get<CareAgency[]>(`${base}/care-agencies`);
  return data;
};

export const updateCareAgency = async ({
  id,
  version,
  data: body,
}: {
  id: string;
  version: number;
  data: CareAgencyData;
}): Promise<CareAgency> => {
  const { data } = await axiosInstance.put<CareAgency>(`${base}/care-agencies/${encodeURIComponent(id)}`, {
    ...body,
    version,
  });
  return data;
};
