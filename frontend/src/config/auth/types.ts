export type Role = 'TUTOR' | 'CALL_CENTER' | 'ADMIN';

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
  /** Tutor in un progetto attivo o con prese in carico aperte: vede «Le mie prese in carico» (US-1408, US-1413). */
  tutoring?: boolean;
};
