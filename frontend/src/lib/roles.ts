import type { Role } from '@/config/auth/types';

/** Ruoli NEXUS nell'ordine fisso in cui si salvano e si mostrano (US-117). */
export const ROLES: readonly Role[] = ['TUTOR', 'CALL_CENTER', 'ADMIN'];

/** Ruoli in ordine fisso, senza ripetizioni. */
export const sortRoles = (roles: readonly Role[]): Role[] => ROLES.filter((r) => roles.includes(r));

/** Vede tutte le segnalazioni e tutti i progetti: Operatore del Call Center, o ADMIN in sola lettura (US-118). */
export const hasGlobalVisibility = (roles: readonly Role[]): boolean =>
  roles.includes('CALL_CENTER') || roles.includes('ADMIN');

/** Lavora la coda, le aziende, la bacheca e le richieste di contatto: solo l'Operatore (US-118). */
export const worksQueue = (roles: readonly Role[]): boolean => roles.includes('CALL_CENTER');
