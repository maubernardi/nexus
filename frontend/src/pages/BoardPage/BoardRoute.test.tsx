import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import type { Role } from '@/config/auth/types';
import { fetchCurrentUser } from '@/config/api/userApi';
import { BoardRoute } from '@/pages/BoardPage/BoardRoute';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/userApi', () => ({ fetchCurrentUser: vi.fn() }));
// le due bacheche hanno i loro test: qui conta solo quale si apre
vi.mock('@/pages/BoardPage/BoardPage', () => ({ BoardPage: () => <h1>Gestione della bacheca</h1> }));
vi.mock('@/pages/TutorBoardPage/TutorBoardPage', () => ({
  TutorBoardPage: () => <h1>Bacheca del Tutor</h1>,
}));

const renderAs = (roles: Role[], path = '/bacheca') => {
  vi.mocked(fetchCurrentUser).mockResolvedValue({
    id: 'u',
    username: 'u',
    firstName: 'Utente',
    lastName: 'Prova',
    roles,
  });
  return renderRoutes({
    routes: [
      {
        path: '/bacheca',
        element: (
          <main>
            <BoardRoute />
          </main>
        ),
      },
    ],
    initialPath: path,
  });
};

describe('<BoardRoute>', () => {
  it('il Tutor consulta, il Call Center gestisce, senza scelta', async () => {
    const { unmount } = renderAs(['TUTOR']);
    expect(await screen.findByRole('heading', { name: 'Bacheca del Tutor' })).toBeInTheDocument();
    expect(screen.queryByRole('navigation')).not.toBeInTheDocument();
    unmount();
    renderAs(['CALL_CENTER']);
    expect(await screen.findByRole('heading', { name: 'Gestione della bacheca' })).toBeInTheDocument();
    expect(screen.queryByRole('navigation')).not.toBeInTheDocument();
  });

  it('Tutor e Operatore: dalla gestione alle candidature e ritorno (US-117)', async () => {
    const user = userEvent.setup();
    renderAs(['TUTOR', 'CALL_CENTER']);
    expect(await screen.findByRole('heading', { name: 'Gestione della bacheca' })).toBeInTheDocument();
    const nav = screen.getByRole('navigation', { name: 'Bacheca: gestione o candidature' });
    expect(nav).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Gestione degli annunci' })).toHaveAttribute(
      'aria-current',
      'page',
    );
    await expectNoAxeViolations();

    await user.click(screen.getByRole('link', { name: 'Candida un beneficiario' }));
    expect(await screen.findByRole('heading', { name: 'Bacheca del Tutor' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Candida un beneficiario' })).toHaveAttribute(
      'aria-current',
      'page',
    );
  });
});
