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
  /** Tutor in un progetto con il tutoraggio o con un tutoraggio aperto: vede «I miei tutoraggi» (US-1408). */
  tutoring?: boolean;
};
