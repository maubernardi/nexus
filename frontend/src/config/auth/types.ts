export type Role = 'TUTOR' | 'CALL_CENTER' | 'ADMIN' | 'SUPERVISOR';

export type AuthMode = 'mock' | 'keycloak';

export type CurrentUser = {
  id: string;
  username: string;
  firstName?: string;
  lastName?: string;
  email?: string;
  roles: Role[];
  /** Tutor che coordina almeno un progetto (US-112). */
  coordinator?: boolean;
  /** Tutor con un progetto attivo o con prese in carico aperte: vede «I miei beneficiari in carico» (US-1413). */
  tutoring?: boolean;
};
