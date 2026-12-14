import { axiosInstance } from '@/config/api/axiosInstance';
import { ENDPOINTS } from '@/config/api/Endpoint';
import type { Municipality } from '@/config/api/municipalityApi';
import type { ReferenceItem } from '@/config/api/referenceApi';

/** Dato arrivato vuoto dal database attuale, con un segnaposto ancora da sostituire (US-508). */
export type CompanyMissingData = 'NAME' | 'VAT_CODE';

/** Referente dell'azienda (US-510); i campi vuoti sono assenti. */
export type CompanyContact = {
  name?: string | null;
  /** Ruolo dal catalogo, anche se nel frattempo disattivato. */
  role?: ReferenceItem | null;
  phone?: string | null;
  mobile?: string | null;
  email?: string | null;
};

export type CompanyContactForm = {
  name: string | null;
  roleId: string | null;
  phone: string | null;
  mobile: string | null;
  email: string | null;
};

/** Esito della società del Registro Imprese abbinata (US-516). */
export type CompanyRegistryOutcome = 'PROPOSED' | 'APPLIED' | 'REJECTED';

/**
 * Società del Registro Imprese abbinata all'azienda (US-516): partita IVA, nome e comune della sede come li scrive il
 * Registro, se è cancellata ed esito.
 */
export type CompanyRegistry = {
  vatCode: string;
  name: string;
  town: string;
  cancelled: boolean;
  outcome: CompanyRegistryOutcome;
};

export type Company = {
  id: string;
  name: string;
  vatCode: string;
  legalAddress: string | null;
  /** Comune della sede legale (US-1007), con la provincia della versione scelta. */
  legalMunicipality?: Municipality | null;
  /** Categoria merceologica (US-509); assente se non indicata. */
  businessCategory?: ReferenceItem | null;
  /** Descrizione dell'attività (US-509). */
  activity?: string | null;
  /** Zona del catalogo (US-511); assente se non indicata. */
  zone?: ReferenceItem | null;
  /** Sede operativa (US-510). */
  operatingAddress?: string | null;
  operatingMunicipality?: Municipality | null;
  phone: string | null;
  /** Cellulare, fax e seconda email dell'azienda (US-510). */
  mobile?: string | null;
  fax?: string | null;
  email: string | null;
  secondaryEmail?: string | null;
  /** Referenti in ordine (US-510). */
  contacts?: CompanyContact[];
  /** Affidabilità, da 1 a 4 stelle (US-514); assente se non valutata. */
  reliability?: number | null;
  /** Interesse al progetto, 1 o 2 pollici (US-514); assente se non valutato. */
  projectInterest?: number | null;
  /** Nave scuola (US-515): adatta a un primo tirocinio. */
  trainingShip?: boolean;
  active: boolean;
  version: number;
  updatedAt: string;
  /** Dati da completare (US-508); vuoto se l'azienda è completa. */
  missingData?: CompanyMissingData[];
  /** Società del Registro Imprese abbinata (US-516); assente se non c'è. */
  registry?: CompanyRegistry | null;
};

/** Proposta del Registro Imprese da valutare (US-516): solo finché manca la partita IVA. */
export const isRegistryToEvaluate = (company: Company): boolean =>
  company.registry?.outcome === 'PROPOSED' && (company.missingData ?? []).includes('VAT_CODE');

/** La partita IVA è ancora quella trascritta dal Registro Imprese (US-516), non cambiata a mano. */
export const isRegistryVatCode = (company: Company): boolean =>
  company.registry?.outcome === 'APPLIED' && company.registry.vatCode === company.vatCode;

export type CompanyForm = {
  name: string;
  vatCode: string;
  legalAddress: string | null;
  legalMunicipalityId: string | null;
  businessCategoryId: string | null;
  activity: string | null;
  /** Zona del catalogo (US-511); null = nessuna. */
  zoneId: string | null;
  operatingAddress: string | null;
  operatingMunicipalityId: string | null;
  phone: string | null;
  mobile: string | null;
  fax: string | null;
  email: string | null;
  secondaryEmail: string | null;
  contacts: CompanyContactForm[];
  /** Stelle e pollici (US-514); null = non valutata. */
  reliability: number | null;
  projectInterest: number | null;
  /** Nave scuola (US-515). */
  trainingShip: boolean;
  /** Solo in modifica: versione vista (blocco ottimistico). */
  version?: number;
};

export type CompanySearch = {
  search?: string;
  includeInactive?: boolean;
  /** Solo le aziende con un dato da completare (US-508). */
  toComplete?: boolean;
  /** Solo le aziende della categoria merceologica (US-509). */
  businessCategoryId?: string;
  /** Solo le aziende della zona (US-511). */
  zoneId?: string;
  /** Solo le aziende con almeno queste stelle (1–4) e questi pollici (1–2) (US-514). */
  minReliability?: number;
  minProjectInterest?: number;
  /** Solo le navi scuola (US-515). */
  trainingShip?: boolean;
  /** Solo le aziende con una proposta del Registro Imprese da valutare (US-516). */
  toEvaluate?: boolean;
  /** Pagina, da 0 (US-513). */
  page: number;
  /** Aziende per pagina: una di {@link COMPANY_PAGE_SIZES}. */
  size: number;
};

/** Aziende per pagina che si possono scegliere, come nel backend (US-513, PO 24/11). */
export const COMPANY_PAGE_SIZES = [10, 25, 50, 100] as const;
export const DEFAULT_COMPANY_PAGE_SIZE = 25;

/** Una pagina dell'elenco: `total` conta tutte le aziende che rispondono ai filtri. */
export type CompanyPage = {
  companies: Company[];
  total: number;
  page: number;
  size: number;
};

export const searchCompanies = async (params: CompanySearch): Promise<CompanyPage> => {
  const { data } = await axiosInstance.get<CompanyPage>(ENDPOINTS.companies, { params });
  // l'API omette i campi vuoti
  return { ...data, companies: data.companies ?? [] };
};

/**
 * Azienda nell'elenco del Tutor (US-511): solo i dati essenziali. Indirizzo e comune sono della sede operativa, se
 * indicata, altrimenti della legale. I campi vuoti sono assenti.
 */
export type CompanyDirectoryItem = {
  id: string;
  name: string;
  businessCategory?: ReferenceItem | null;
  zone?: ReferenceItem | null;
  address?: string | null;
  /** Comune con la sigla della provincia, per esempio «Prato (PO)». */
  municipality?: string | null;
  reliability?: number | null;
  projectInterest?: number | null;
  /** Nave scuola (US-515). */
  trainingShip?: boolean;
  /** Media delle valutazioni dei tirocini e quante sono (US-1104); assenti senza valutazioni. */
  reviewAverage?: number | null;
  reviewCount?: number | null;
};

export type CompanyDirectorySearch = {
  /** Ricerca sul solo nome. */
  search?: string;
  businessCategoryId?: string;
  zoneId?: string;
  /** Pagina, da 0. */
  page: number;
  size: number;
};

export type CompanyDirectoryPage = {
  companies: CompanyDirectoryItem[];
  total: number;
  page: number;
  size: number;
};

/** Elenco delle aziende per il Tutor (US-511): sole aziende attive, una pagina alla volta. */
export const searchCompanyDirectory = async (
  params: CompanyDirectorySearch,
): Promise<CompanyDirectoryPage> => {
  const { data } = await axiosInstance.get<CompanyDirectoryPage>(`${ENDPOINTS.companies}/directory`, {
    params,
  });
  // l'API omette i campi vuoti
  return { ...data, companies: data.companies ?? [] };
};

/** Un'azienda attiva per la scheda in sola lettura del Tutor (US-1104). */
export const fetchCompanyDirectoryItem = async (id: string): Promise<CompanyDirectoryItem> => {
  const { data } = await axiosInstance.get<CompanyDirectoryItem>(`${ENDPOINTS.companies}/directory/${id}`);
  return data;
};

/** Aziende attive con un nome simile a quello scritto (US-507), al massimo 5, con i dati essenziali. */
export const fetchSimilarCompanies = async (name: string): Promise<CompanyDirectoryItem[]> => {
  const { data } = await axiosInstance.get<CompanyDirectoryItem[]>(
    `${ENDPOINTS.companies}/directory/similar`,
    {
      params: { name },
    },
  );
  return data;
};

/** Valutazione di un tirocinio nella scheda dell'azienda (US-1104); la nota è assente se il Tutor non l'ha scritta. */
export type CompanyReview = {
  /** Data di fine del tirocinio, ISO. */
  endDate: string;
  average: number;
  note?: string | null;
  tutorName: string;
};

/** Una pagina delle valutazioni, dalla più recente; `average` è la media delle medie, assente senza valutazioni. */
export type CompanyReviews = {
  average?: number | null;
  reviews: CompanyReview[];
  total: number;
  page: number;
  size: number;
};

export const fetchCompanyReviews = async (id: string, page: number): Promise<CompanyReviews> => {
  const { data } = await axiosInstance.get<CompanyReviews>(`${ENDPOINTS.companies}/${id}/reviews`, {
    params: { page },
  });
  // l'API omette i campi vuoti
  return { ...data, reviews: data.reviews ?? [] };
};

export const fetchCompany = async (id: string): Promise<Company> => {
  const { data } = await axiosInstance.get<Company>(`${ENDPOINTS.companies}/${id}`);
  return data;
};

export const createCompany = async (payload: CompanyForm): Promise<Company> => {
  const { data } = await axiosInstance.post<Company>(ENDPOINTS.companies, payload);
  return data;
};

export const updateCompany = async ({
  id,
  payload,
}: {
  id: string;
  payload: CompanyForm;
}): Promise<Company> => {
  const { data } = await axiosInstance.put<Company>(`${ENDPOINTS.companies}/${id}`, payload);
  return data;
};

/** «Usa questa partita IVA» o «Non è lei» sulla proposta del Registro Imprese (US-516). */
export const chooseCompanyRegistry = async ({
  id,
  version,
  choice,
}: {
  id: string;
  version: number;
  choice: 'accept' | 'reject';
}): Promise<Company> => {
  const { data } = await axiosInstance.post<Company>(`${ENDPOINTS.companies}/${id}/registry/${choice}`, {
    version,
  });
  return data;
};

export const setCompanyActive = async ({
  id,
  version,
  active,
}: {
  id: string;
  version: number;
  active: boolean;
}): Promise<Company> => {
  const { data } = await axiosInstance.post<Company>(
    `${ENDPOINTS.companies}/${id}/${active ? 'activate' : 'deactivate'}`,
    { version },
  );
  return data;
};
