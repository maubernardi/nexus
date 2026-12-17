import { screen } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import type { CurrentUser } from '@/config/auth/types';
import { useCurrentUser } from '@/config/hooks/useCurrentUser';
import { RoleRoute } from '@/config/routing/RoleRoute';
import { renderWithProviders } from '@/tests/renderWithProviders';

vi.mock('@/config/hooks/useCurrentUser', () => ({ useCurrentUser: vi.fn() }));

const as = (user: Partial<CurrentUser>) =>
  vi.mocked(useCurrentUser).mockReturnValue({ data: user } as ReturnType<typeof useCurrentUser>);

const report = (orCoordinator: boolean) =>
  renderWithProviders(
    <RoleRoute roles={['SUPERVISOR']} orCoordinator={orCoordinator}>
      <p>Contenuto</p>
    </RoleRoute>,
  );

describe('<RoleRoute>', () => {
  beforeEach(() => {
    vi.mocked(useCurrentUser).mockReset();
  });

  it('mostra la pagina al ruolo indicato', () => {
    as({ roles: ['SUPERVISOR'] });
    report(false);
    expect(screen.getByText('Contenuto')).toBeInTheDocument();
  });

  it('con orCoordinator la mostra anche a chi coordina, non agli altri Tutor (US-1411)', () => {
    as({ roles: ['TUTOR'], coordinator: true });
    const coordinator = report(true);
    expect(screen.getByText('Contenuto')).toBeInTheDocument();
    coordinator.unmount();

    as({ roles: ['TUTOR'], coordinator: false });
    report(true);
    expect(screen.queryByText('Contenuto')).not.toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Accesso non consentito' })).toBeInTheDocument();
  });

  it('senza orCoordinator il Coordinatore non entra', () => {
    as({ roles: ['TUTOR'], coordinator: true });
    report(false);
    expect(screen.queryByText('Contenuto')).not.toBeInTheDocument();
  });
});
