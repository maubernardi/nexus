import { afterEach, describe, expect, it, vi } from 'vitest';

import { canStartAuth } from '@/config/auth/authService';

vi.mock('@/config/auth/authConfig', () => ({
  AUTH_MODE: 'mock',
  KEYCLOAK_CONFIG: { url: 'http://localhost:8180', realm: 'nexus', clientId: 'nexus-frontend' },
  MOCK_USER_HEADER: 'X-USER-ID',
}));

describe('canStartAuth senza Keycloak (US-1301)', () => {
  afterEach(() => vi.restoreAllMocks());

  it("l'accesso di sviluppo parte anche senza rete: la shell mostra già l'avviso", () => {
    vi.spyOn(navigator, 'onLine', 'get').mockReturnValue(false);
    expect(canStartAuth()).toBe(true);
  });
});
