import type { Role } from '@/config/auth/types';

export type MockUserOption = {
  username: string;
  displayName: string;
  roles: Role[];
};

/** Utenti fittizi allineati a backend/src/main/resources/application-security-mock.yml. */
export const MOCK_USERS: readonly MockUserOption[] = [
  { username: 'tutor1', displayName: 'Tutor Uno', roles: ['TUTOR'] },
  { username: 'tutor2', displayName: 'Tutor Due', roles: ['TUTOR'] },
  { username: 'operatore.cc', displayName: 'Operatore Call Center', roles: ['CALL_CENTER'] },
  { username: 'tutor.operatore', displayName: 'Tutor Operatore', roles: ['TUTOR', 'CALL_CENTER'] },
  { username: 'admin', displayName: 'Amministratore Nexus', roles: ['ADMIN'] },
  // solo i report dei suoi progetti (US-1410)
  { username: 'supervisore', displayName: 'Supervisore Progetti', roles: ['SUPERVISOR'] },
];
