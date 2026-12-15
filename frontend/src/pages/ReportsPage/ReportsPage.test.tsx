import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { fetchReportProjects } from '@/config/api/referenceApi';
import { ReportsPage } from '@/pages/ReportsPage/ReportsPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/referenceApi', () => ({ fetchReportProjects: vi.fn() }));

const renderPage = () =>
  renderRoutes({
    routes: [
      {
        path: '/report',
        element: (
          <main>
            <ReportsPage />
          </main>
        ),
      },
    ],
    initialPath: '/report',
  });

describe('<ReportsPage>', () => {
  beforeEach(() => {
    vi.mocked(fetchReportProjects).mockReset();
  });

  it('elenca i progetti del Supervisore, con i disattivati segnati', async () => {
    vi.mocked(fetchReportProjects).mockResolvedValue([
      { id: 'P1', code: 'GOL', name: 'GOL', active: true },
      { id: 'P2', code: 'OLD', name: 'Vecchio progetto', active: false },
    ]);
    const { container } = renderPage();

    expect(screen.getByRole('heading', { level: 1, name: 'Report' })).toBeInTheDocument();
    const list = await screen.findByRole('list');
    expect(list).toHaveTextContent('GOL');
    expect(list).toHaveTextContent('Vecchio progetto (disattivato)');
    expect(screen.getByRole('heading', { level: 2, name: 'I tuoi progetti' })).toBeInTheDocument();
    await expectNoAxeViolations(container);
  });

  it('senza progetti lo dice', async () => {
    vi.mocked(fetchReportProjects).mockResolvedValue([]);
    renderPage();
    expect(await screen.findByText('Nessun progetto assegnato.')).toBeInTheDocument();
  });

  it('se i progetti non arrivano, si riprova', async () => {
    vi.mocked(fetchReportProjects)
      .mockRejectedValueOnce(new Error('rete'))
      .mockResolvedValue([{ id: 'P1', code: 'GOL', name: 'GOL', active: true }]);
    renderPage();
    expect(await screen.findByRole('alert')).toHaveTextContent('Impossibile caricare i tuoi progetti');
    await userEvent.click(screen.getByRole('button', { name: 'Riprova' }));
    expect(await screen.findByRole('list')).toHaveTextContent('GOL');
  });
});
