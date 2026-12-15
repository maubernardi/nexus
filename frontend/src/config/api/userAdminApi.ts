import { axiosInstance } from '@/config/api/axiosInstance';
import { ENDPOINTS } from '@/config/api/Endpoint';
import type { ReferenceItem } from '@/config/api/referenceApi';
import type { Role } from '@/config/auth/types';

/**
 * Utente di NEXUS nell'elenco dell'ADMIN (US-103), con i progetti assegnati per nome: quelli del Tutor (US-104) e,
 * a parte, quelli del Supervisore (US-1410).
 */
export type AdminUser = {
  id: string;
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
  /** Uno o più ruoli, in ordine fisso (US-117). */
  roles: Role[];
  active: boolean;
  projects: ReferenceItem[];
  /** Progetti che il Tutor coordina (US-112). */
  coordinatedProjects?: ReferenceItem[];
  /** Progetti del Supervisore (US-1410). */
  supervisedProjects?: ReferenceItem[];
};

export type NewUserForm = {
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  roles: Role[];
};

/** `invitationSent` falso: l'email per la password non è partita, si reinvia dall'elenco. */
export type UserCreated = {
  user: AdminUser;
  invitationSent: boolean;
};

export const fetchUsers = async (): Promise<AdminUser[]> => {
  const { data } = await axiosInstance.get<AdminUser[]>(ENDPOINTS.users);
  return data;
};

export const createUser = async (form: NewUserForm): Promise<UserCreated> => {
  const { data } = await axiosInstance.post<UserCreated>(ENDPOINTS.users, form);
  return data;
};

export const resendInvitation = async (id: string): Promise<void> => {
  await axiosInstance.post(`${ENDPOINTS.users}/${id}/invitation`);
};

export const fetchUser = async (id: string): Promise<AdminUser> => {
  const { data } = await axiosInstance.get<AdminUser>(`${ENDPOINTS.users}/${id}`);
  return data;
};

/**
 * Progetti scelti dall'ADMIN, elenco per elenco: quelli del Tutor con quelli che coordina (US-112), e quelli del
 * Supervisore (US-1410). Un elenco assente lascia i suoi progetti come sono.
 */
export type UserProjectsVars = {
  id: string;
  projectIds?: string[];
  coordinatedProjectIds?: string[];
  supervisedProjectIds?: string[];
};

/** Sostituisce i progetti degli elenchi mandati; un elenco vuoto li toglie tutti. */
export const updateUserProjects = async ({ id, ...lists }: UserProjectsVars): Promise<AdminUser> => {
  const { data } = await axiosInstance.put<AdminUser>(`${ENDPOINTS.users}/${id}/projects`, lists);
  return data;
};

/** Che cosa tocca disattivare l'utente o cambiargli il ruolo (US-105). */
export type UserImpact = {
  /** Segnalazioni aperte di cui è il Tutor: bloccano, prima vanno spostate. */
  openTickets: number;
  /** Ticket acquisiti come operatore: tornano in coda. */
  ticketsInCharge: number;
  /** È l'ADMIN collegato: non può toccare se stesso. */
  self: boolean;
};

export const fetchUserImpact = async (id: string): Promise<UserImpact> => {
  const { data } = await axiosInstance.get<UserImpact>(`${ENDPOINTS.users}/${id}/impact`);
  return data;
};

export const setUserActive = async ({ id, active }: { id: string; active: boolean }): Promise<AdminUser> => {
  const { data } = await axiosInstance.put<AdminUser>(`${ENDPOINTS.users}/${id}/active`, { active });
  return data;
};

/** Ruoli dell'utente (US-117): sostituisce l'insieme, in NEXUS e in Keycloak. */
export const changeUserRoles = async ({ id, roles }: { id: string; roles: Role[] }): Promise<AdminUser> => {
  const { data } = await axiosInstance.put<AdminUser>(`${ENDPOINTS.users}/${id}/roles`, { roles });
  return data;
};

/** Dati che l'ADMIN può correggere (US-116); lo username solo se l'utente non ha ancora impostato la password. */
export type UserDetails = {
  id: string;
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
  active: boolean;
  usernameEditable: boolean;
};

export type UserDetailsForm = {
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
};

/**
 * `invitationSent` c'è solo se l'email è cambiata a un utente che non ha ancora la password: vero se il nuovo invito è
 * partito.
 */
export type UserDetailsSaved = {
  user: UserDetails;
  invitationSent?: boolean;
};

export const fetchUserDetails = async (id: string): Promise<UserDetails> => {
  const { data } = await axiosInstance.get<UserDetails>(`${ENDPOINTS.users}/${id}/details`);
  return data;
};

export const updateUserDetails = async ({
  id,
  form,
}: {
  id: string;
  form: UserDetailsForm;
}): Promise<UserDetailsSaved> => {
  const { data } = await axiosInstance.put<UserDetailsSaved>(`${ENDPOINTS.users}/${id}/details`, form);
  return data;
};
