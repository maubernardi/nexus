import type { TFunction } from 'i18next';

import type { Role } from '@/config/auth/types';

/** Ruoli NEXUS nell'ordine fisso in cui si salvano e si mostrano (US-117); il Supervisore in fondo (US-1410). */
export const ROLES: readonly Role[] = ['TUTOR', 'CALL_CENTER', 'ADMIN', 'SUPERVISOR'];

/** Ruoli in ordine fisso, senza ripetizioni. */
export const sortRoles = (roles: readonly Role[]): Role[] => ROLES.filter((r) => roles.includes(r));

/** Vede tutte le segnalazioni e tutti i progetti: Operatore del Call Center, o ADMIN in sola lettura (US-118). */
export const hasGlobalVisibility = (roles: readonly Role[]): boolean =>
  roles.includes('CALL_CENTER') || roles.includes('ADMIN');

/**
 * Ha un elenco delle segnalazioni: il Tutor, l'Operatore e l'ADMIN. Il Supervisore non vede le persone né le
 * segnalazioni (US-1410).
 */
export const seesTickets = (roles: readonly Role[]): boolean =>
  roles.includes('TUTOR') || hasGlobalVisibility(roles);

/** Lavora la coda, le aziende, la bacheca e le richieste di contatto: solo l'Operatore (US-118). */
export const worksQueue = (roles: readonly Role[]): boolean => roles.includes('CALL_CENTER');

/**
 * L'autore di un evento con i ruoli con cui ha agito (US-119): «Mario Rossi (Operatore)», «Mario Rossi (Tutor,
 * Operatore)». Gli eventi registrati prima non hanno ruoli: il solo nome.
 */
export const authorWithRoles = (t: TFunction, name: string, roles?: readonly Role[]): string =>
  roles && roles.length > 0
    ? t('common.authorWithRoles', {
        name,
        roles: sortRoles(roles)
          .map((r) => t(`rolesShort.${r}`))
          .join(', '),
      })
    : name;
