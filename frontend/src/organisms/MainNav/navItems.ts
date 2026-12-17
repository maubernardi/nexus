import {
  Building2,
  ChartColumn,
  CalendarDays,
  FileText,
  ArrowLeftRight,
  ListOrdered,
  ListTree,
  Mail,
  Megaphone,
  PhoneOutgoing,
  UserCog,
  Users,
  type LucideIcon,
} from 'lucide-react';

import type { Role } from '@/config/auth/types';

export type NavItem = {
  to: string;
  labelKey:
    | 'nav.home'
    | 'nav.beneficiaries'
    | 'nav.allBeneficiaries'
    | 'nav.companies'
    | 'nav.board'
    | 'nav.users'
    | 'nav.catalogs'
    | 'nav.documentTemplates'
    | 'nav.messageTexts'
    | 'nav.calendar'
    | 'nav.coordination'
    | 'nav.reports'
    | 'nav.myContactRequests'
    | 'nav.contactRequests';
  icon: LucideIcon;
  /** Ruoli abilitati; vuoto = tutti. */
  roles: readonly Role[];
  /** Solo per chi coordina almeno un progetto (US-112). */
  coordinatorOnly?: boolean;
  /** Voce del sottomenu «Amministrazione» (decisione del PO, 08/11: il menu dell'ADMIN non ci stava). */
  admin?: boolean;
  /** Etichetta se un'altra voce visibile ha la stessa (più ruoli insieme, US-117). */
  altLabelKey?: 'nav.allBeneficiaries';
  /** Numero accanto alla voce: le richieste di contatto da acquisire (US-507). */
  count?: 'openContactRequests';
};

export const NAV_ITEMS: readonly NavItem[] = [
  { to: '/', labelKey: 'nav.home', icon: ListOrdered, roles: [] },
  { to: '/beneficiari', labelKey: 'nav.beneficiaries', icon: Users, roles: ['TUTOR'] },
  // US-1303: l'ADMIN vede i beneficiari di tutti, con la conservazione dei dati
  {
    to: '/beneficiari/tutti',
    labelKey: 'nav.beneficiaries',
    altLabelKey: 'nav.allBeneficiaries',
    icon: Users,
    roles: ['ADMIN'],
  },
  // il Tutor vede l'elenco in sola lettura (US-511)
  { to: '/aziende', labelKey: 'nav.companies', icon: Building2, roles: ['TUTOR', 'CALL_CENTER'] },
  // richieste di contatto di un'azienda (US-507): le invia il Tutor, le lavora il Call Center (l'ADMIN no, US-118)
  { to: '/richieste', labelKey: 'nav.myContactRequests', icon: PhoneOutgoing, roles: ['TUTOR'] },
  {
    to: '/richieste-contatto',
    labelKey: 'nav.contactRequests',
    icon: PhoneOutgoing,
    roles: ['CALL_CENTER'],
    count: 'openContactRequests',
  },
  {
    to: '/coordinamento',
    labelKey: 'nav.coordination',
    icon: ArrowLeftRight,
    roles: ['TUTOR'],
    coordinatorOnly: true,
  },
  { to: '/bacheca', labelKey: 'nav.board', icon: Megaphone, roles: ['TUTOR', 'CALL_CENTER'] },
  // i report dei progetti: per il Supervisore (US-1410) e per chi coordina (US-1411); con tutti e due, una voce sola
  { to: '/report', labelKey: 'nav.reports', icon: ChartColumn, roles: ['SUPERVISOR'] },
  { to: '/report', labelKey: 'nav.reports', icon: ChartColumn, roles: ['TUTOR'], coordinatorOnly: true },
  { to: '/utenti', labelKey: 'nav.users', icon: UserCog, roles: ['ADMIN'], admin: true },
  { to: '/cataloghi', labelKey: 'nav.catalogs', icon: ListTree, roles: ['ADMIN'], admin: true },
  { to: '/modelli', labelKey: 'nav.documentTemplates', icon: FileText, roles: ['ADMIN'], admin: true },
  // US-1204: testi delle notifiche e delle email
  { to: '/testi', labelKey: 'nav.messageTexts', icon: Mail, roles: ['ADMIN'], admin: true },
  { to: '/calendario', labelKey: 'nav.calendar', icon: CalendarDays, roles: ['ADMIN'], admin: true },
];
