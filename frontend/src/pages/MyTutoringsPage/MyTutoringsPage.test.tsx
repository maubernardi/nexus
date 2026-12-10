import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { fetchTutorings, type TutoringItem, type TutoringPage } from '@/config/api/tutoringApi';
import { fetchCurrentUser } from '@/config/api/userApi';
import type { CurrentUser } from '@/config/auth/types';
import { MyTutoringsPage } from '@/pages/MyTutoringsPage/MyTutoringsPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/tutoringApi', () => ({ fetchTutorings: vi.fn() }));
vi.mock('@/config/api/userApi', () => ({ fetchCurrentUser: vi.fn() }));

const GOL = { id: 'P1', code: 'GOL', name: 'GOL' };
const POLIS = { id: 'P2', code: 'POLIS', name: 'POLIS' };

const tutor = (coordinator = false): CurrentUser => ({
  id: 'U1',
  username: 'tutor1',
  firstName: 'Mario',
  lastName: 'Rossi',
  roles: ['TUTOR'],
  coordinator,
  tutoring: true,
});

const item = (overrides: Partial<TutoringItem> = {}): TutoringItem => ({
  id: 'TU1',
  beneficiaryId: 'B1',
  firstName: 'Anna',
  lastName: 'Bianchi',
  projectName: 'GOL',
  tutorName: 'Mario Rossi',
  startedAt: '2026-12-02',
  mine: true,
  meetingCount: 0,
  diary: true,
  ...overrides,
});

const pageOf = (tutorings: TutoringItem[], overrides: Partial<TutoringPage> = {}): TutoringPage => ({
  tutorings,
  total: tutorings.length,
  page: 0,
  size: 25,
  projects: [GOL],
  ...overrides,
});

const renderPage = (path = '/beneficiari-in-carico') =>
  renderRoutes({
    routes: [
      {
        path: '/beneficiari-in-carico',
        element: (
          <main>
            <MyTutoringsPage />
          </main>
        ),
      },
      { path: '/beneficiari/:id', element: <p>Scheda del beneficiario</p> },
    ],
    initialPath: path,
  });

describe('<MyTutoringsPage> (US-1408)', () => {
  beforeEach(() => {
    vi.mocked(fetchTutorings).mockReset();
    vi.mocked(fetchCurrentUser).mockResolvedValue(tutor());
  });

  it('i miei beneficiari in carico: beneficiario, progetto e avvio; il nome apre la scheda', async () => {
    vi.mocked(fetchTutorings).mockResolvedValue(
      pageOf([
        item(),
        item({
          id: 'TU2',
          beneficiaryId: 'B2',
          firstName: 'Carlo',
          lastName: 'Conti',
          lastMeetingDate: '2026-12-01',
          meetingCount: 3,
        }),
      ]),
    );
    const user = userEvent.setup();
    renderPage();

    const table = await screen.findByRole('table', { name: 'Beneficiari in carico, in ordine di cognome' });
    expect(
      within(table)
        .getAllByRole('columnheader')
        .map((h) => h.textContent),
    ).toEqual(['Beneficiario', 'Progetto', 'In carico dal', 'Ultimo incontro', 'Incontri']);
    expect(within(table).getAllByRole('row')[1]).toHaveTextContent('Bianchi AnnaGOL2 dicembre 2026Nessuno0');
    // ultimo incontro e numero di incontri dal diario (US-1404)
    expect(within(table).getAllByRole('row')[2]).toHaveTextContent('1 dicembre 20263');
    expect(screen.getByRole('status')).toHaveTextContent('2 beneficiari in carico');
    expect(
      screen.getByText('I beneficiari che hai in carico. Apri il nome per la scheda del beneficiario.'),
    ).toBeInTheDocument();
    // un solo progetto: niente filtro
    expect(screen.queryByRole('combobox', { name: 'Progetto' })).not.toBeInTheDocument();
    expect(fetchTutorings).toHaveBeenCalledWith({ page: 0, size: 25 });
    await expectNoAxeViolations();

    await user.click(screen.getByRole('link', { name: 'Bianchi Anna' }));
    expect(await screen.findByText('Scheda del beneficiario')).toBeInTheDocument();
  });

  it('presa in carico senza il tutoraggio: «Senza diario», niente numero di incontri (US-1413)', async () => {
    vi.mocked(fetchTutorings).mockResolvedValue(pageOf([item({ diary: false })]));
    renderPage();

    const table = await screen.findByRole('table', { name: 'Beneficiari in carico, in ordine di cognome' });
    expect(within(table).getAllByRole('row')[1]).toHaveTextContent(
      'Bianchi AnnaGOL2 dicembre 2026Senza diario—',
    );
    await expectNoAxeViolations();
  });

  it('il Coordinatore vede anche il Tutor di ogni tutoraggio', async () => {
    vi.mocked(fetchCurrentUser).mockResolvedValue(tutor(true));
    vi.mocked(fetchTutorings).mockResolvedValue(
      pageOf([item(), item({ id: 'TU2', lastName: 'Conti', tutorName: 'Lucia Verdi', mine: false })]),
    );
    renderPage();

    expect(
      await screen.findByText(
        'I beneficiari che hai in carico e quelli dei Tutor dei progetti che coordini. Apri il nome per la scheda del beneficiario.',
      ),
    ).toBeInTheDocument();
    const table = await screen.findByRole('table');
    await waitFor(() =>
      expect(
        within(table)
          .getAllByRole('columnheader')
          .map((h) => h.textContent),
      ).toEqual(['Beneficiario', 'Progetto', 'Tutor', 'In carico dal', 'Ultimo incontro', 'Incontri']),
    );
    expect(within(table).getAllByRole('row')[2]).toHaveTextContent('Lucia Verdi');
  });

  it('ricerca per nome e cognome e filtro per progetto, nell’indirizzo', async () => {
    vi.mocked(fetchTutorings).mockResolvedValue(pageOf([item()], { projects: [GOL, POLIS] }));
    const user = userEvent.setup();
    renderPage();

    await user.type(
      await screen.findByRole('searchbox', { name: 'Cerca per nome e cognome' }),
      'anna bianchi',
    );
    await user.click(screen.getByRole('button', { name: 'Cerca' }));
    await waitFor(() =>
      expect(fetchTutorings).toHaveBeenLastCalledWith({ search: 'anna bianchi', page: 0, size: 25 }),
    );

    await user.selectOptions(screen.getByRole('combobox', { name: 'Progetto' }), 'POLIS');
    await waitFor(() =>
      expect(fetchTutorings).toHaveBeenLastCalledWith({
        search: 'anna bianchi',
        projectId: 'P2',
        page: 0,
        size: 25,
      }),
    );

    await user.click(screen.getByRole('button', { name: 'Azzera i filtri' }));
    await waitFor(() => expect(fetchTutorings).toHaveBeenLastCalledWith({ page: 0, size: 25 }));
    await expectNoAxeViolations();
  });

  it('nessun tutoraggio aperto, o nessuno con la ricerca', async () => {
    vi.mocked(fetchTutorings).mockResolvedValue(pageOf([], { projects: [] }));
    const { unmount } = renderPage();
    await waitFor(() =>
      expect(screen.getByRole('status')).toHaveTextContent('Nessun beneficiario in carico.'),
    );
    expect(screen.queryByRole('table')).not.toBeInTheDocument();
    unmount();

    renderPage('/beneficiari-in-carico?q=zeta');
    await waitFor(() =>
      expect(screen.getByRole('status')).toHaveTextContent(
        'Nessun beneficiario in carico corrisponde alla ricerca.',
      ),
    );
  });

  it('a pagine come le aziende', async () => {
    const many = Array.from({ length: 10 }, (_, i) =>
      item({ id: `TU${i}`, beneficiaryId: `B${i}`, lastName: `Cognome${i}` }),
    );
    vi.mocked(fetchTutorings).mockResolvedValue(pageOf(many, { total: 12, size: 10 }));
    const user = userEvent.setup();
    renderPage('/beneficiari-in-carico?perPagina=10');

    await waitFor(() =>
      expect(screen.getByRole('status')).toHaveTextContent('12 beneficiari in carico: dal 1 al 10'),
    );
    const pages = screen.getByRole('navigation', { name: 'Pagine dei beneficiari in carico' });
    await user.click(within(pages).getByRole('button', { name: /successiva/i }));
    await waitFor(() => expect(fetchTutorings).toHaveBeenLastCalledWith({ page: 1, size: 10 }));
  });

  it('errore di caricamento con «Riprova»', async () => {
    vi.mocked(fetchTutorings).mockRejectedValue(new Error('rete'));
    renderPage();
    expect(await screen.findByRole('alert', {}, { timeout: 3000 })).toHaveTextContent(
      'Impossibile caricare i beneficiari in carico.',
    );
    expect(screen.getByRole('button', { name: 'Riprova' })).toBeInTheDocument();
  });
});
