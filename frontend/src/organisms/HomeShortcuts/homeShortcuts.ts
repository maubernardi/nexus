import {
  ArrowLeftRight,
  Building2,
  ChartColumn,
  CalendarDays,
  ClipboardList,
  HeartHandshake,
  FilePlus2,
  FileText,
  ListOrdered,
  ListTree,
  Mail,
  Megaphone,
  PhoneOutgoing,
  ShieldAlert,
  ShieldX,
  UserCog,
  Users,
  type LucideIcon,
} from 'lucide-react';

import type { Role } from '@/config/auth/types';

/** Numeri accanto ai pulsanti: segnalazioni e richieste da acquisire, beneficiari da anonimizzare. */
export type ShortcutCount = 'toTake' | 'openContactRequests' | 'toAnonymize';

/** Testi in `home.shortcuts`. */
export type ShortcutLabel =
  | 'newTicket'
  | 'beneficiaries'
  | 'newBeneficiary'
  | 'tutorings'
  | 'board'
  | 'companies'
  | 'myContactRequests'
  | 'coordination'
  | 'queue'
  | 'assignedToMe'
  | 'contactRequests'
  | 'newCompany'
  | 'users'
  | 'newUser'
  | 'catalogs'
  | 'toAnonymize'
  | 'documentTemplates'
  | 'messageTexts'
  | 'calendar'
  | 'failedLogins'
  | 'reports';

export type Shortcut = {
  to: string;
  label: ShortcutLabel;
  icon: LucideIcon;
  /**
   * Azione più piccola nella stessa scheda, es. «Censisci un beneficiario»; `tutoringOnly`: solo a chi ha un progetto
   * attivo, perché il censimento prende in carico (US-208).
   */
  secondary?: { to: string; label: ShortcutLabel; tutoringOnly?: boolean };
  count?: ShortcutCount;
  /** Solo per chi coordina almeno un progetto (US-112). */
  coordinatorOnly?: boolean;
  /** Solo per il Tutor con un progetto attivo o con prese in carico aperte (US-1408, US-1413). */
  tutoringOnly?: boolean;
};

/** Le funzioni di un ruolo: i pulsanti grandi e i collegamenti più piccoli sotto. */
export type RoleShortcuts = { role: Role; main: readonly Shortcut[]; more: readonly Shortcut[] };

/**
 * Funzioni principali di ogni ruolo nella Home (US-1315, elenco confermato dal PO il 01/12, Q18), nell'ordine dei
 * ruoli; «I miei beneficiari in carico» del Tutor con US-1408 e US-1413, in tutti i progetti.
 */
export const HOME_SHORTCUTS: readonly RoleShortcuts[] = [
  {
    role: 'TUTOR',
    main: [
      { to: '/segnalazioni/nuova', label: 'newTicket', icon: FilePlus2 },
      {
        to: '/beneficiari',
        label: 'beneficiaries',
        icon: Users,
        secondary: { to: '/beneficiari/nuovo', label: 'newBeneficiary', tutoringOnly: true },
      },
      { to: '/beneficiari-in-carico', label: 'tutorings', icon: HeartHandshake, tutoringOnly: true },
      { to: '/bacheca', label: 'board', icon: Megaphone },
    ],
    more: [
      { to: '/aziende', label: 'companies', icon: Building2 },
      { to: '/richieste', label: 'myContactRequests', icon: PhoneOutgoing },
      { to: '/coordinamento', label: 'coordination', icon: ArrowLeftRight, coordinatorOnly: true },
      // US-1411: i numeri dei progetti che coordina
      { to: '/report', label: 'reports', icon: ChartColumn, coordinatorOnly: true },
    ],
  },
  {
    role: 'CALL_CENTER',
    main: [
      { to: '/?vista=da-acquisire', label: 'queue', icon: ListOrdered, count: 'toTake' },
      { to: '/?vista=acquisite', label: 'assignedToMe', icon: ClipboardList },
      {
        to: '/richieste-contatto',
        label: 'contactRequests',
        icon: PhoneOutgoing,
        count: 'openContactRequests',
      },
      {
        to: '/aziende',
        label: 'companies',
        icon: Building2,
        secondary: { to: '/aziende/nuova', label: 'newCompany' },
      },
    ],
    more: [{ to: '/bacheca', label: 'board', icon: Megaphone }],
  },
  {
    role: 'ADMIN',
    main: [
      { to: '/utenti', label: 'users', icon: UserCog, secondary: { to: '/utenti/nuovo', label: 'newUser' } },
      { to: '/cataloghi', label: 'catalogs', icon: ListTree },
      {
        to: '/beneficiari/tutti?anonimizzare=1',
        label: 'toAnonymize',
        icon: ShieldAlert,
        count: 'toAnonymize',
      },
      { to: '/modelli', label: 'documentTemplates', icon: FileText },
    ],
    more: [
      { to: '/testi', label: 'messageTexts', icon: Mail },
      { to: '/calendario', label: 'calendar', icon: CalendarDays },
      { to: '/utenti/accessi-falliti', label: 'failedLogins', icon: ShieldX },
    ],
  },
  // US-1410: il Supervisore ha solo i report dei suoi progetti
  { role: 'SUPERVISOR', main: [{ to: '/report', label: 'reports', icon: ChartColumn }], more: [] },
];

/**
 * Le funzioni dei ruoli della persona. Con più ruoli (US-117) ogni indirizzo compare una volta sola: come pulsante
 * grande se lo è in uno dei ruoli, altrimenti come collegamento nel primo ruolo che lo porta.
 */
export const shortcutsFor = (
  roles: readonly Role[],
  coordinator: boolean,
  tutoring = false,
): RoleShortcuts[] => {
  const visible = (s: Shortcut) => (!s.coordinatorOnly || coordinator) && (!s.tutoringOnly || tutoring);
  const groups = HOME_SHORTCUTS.filter((g) => roles.includes(g.role));
  const mainTargets = new Set(groups.flatMap((g) => g.main.map((s) => s.to)));
  const seen = new Set<string>();
  const once = (s: Shortcut): boolean => {
    if (seen.has(s.to)) return false;
    seen.add(s.to);
    return true;
  };
  return groups
    .map((g) => ({
      role: g.role,
      main: g.main
        .filter(visible)
        .filter(once)
        .map((s) => (s.secondary?.tutoringOnly && !tutoring ? { ...s, secondary: undefined } : s)),
      more: g.more.filter(visible).filter((s) => !mainTargets.has(s.to)),
    }))
    .map((g) => ({ ...g, more: g.more.filter(once) }));
};
