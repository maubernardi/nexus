import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { fetchUsers, resendInvitation, type AdminUser } from '@/config/api/userAdminApi';
import { UsersPage, type UsersPageState } from '@/pages/UsersPage/UsersPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/userAdminApi', () => ({
  fetchUsers: vi.fn(),
  createUser: vi.fn(),
  resendInvitation: vi.fn(),
}));

const users: AdminUser[] = [
  {
    id: 'U1',
    username: 'mario.rossi',
    firstName: 'Mario',
    lastName: 'Rossi',
    email: 'mario@example.org',
    roles: ['TUTOR'],
    active: true,
    projects: [
      { id: 'P1', code: 'GOL', name: 'GOL' },
      { id: 'P2', code: 'POLIS', name: 'POLIS' },
    ],
  },
  {
    id: 'U2',
    username: 'anna.verdi',
    firstName: 'Anna',
    lastName: 'Verdi',
    email: 'anna@example.org',
    roles: ['CALL_CENTER'],
    active: false,
    projects: [],
  },
];

const renderPage = (state?: UsersPageState) =>
  renderRoutes({
    routes: [
      {
        path: '/utenti',
        element: (
          <main>
            <UsersPage />
          </main>
        ),
      },
    ],
    initialPath: { pathname: '/utenti', state },
  });

describe('<UsersPage>', () => {
  beforeEach(() => {
    vi.mocked(fetchUsers).mockResolvedValue(users);
    vi.mocked(resendInvitation).mockReset();
  });

  it('elenco con ruolo e stato, collegamento al nuovo utente', async () => {
    renderPage();

    expect(screen.getByRole('heading', { level: 1, name: 'Utenti' })).toBeInTheDocument();
    const table = await screen.findByRole('table', { name: 'Utenti: 2 persone' });
    const rows = within(table).getAllByRole('row');
    expect(rows[1]).toHaveTextContent('Rossi Mario');
    expect(rows[1]).toHaveTextContent('Tutor territoriale');
    expect(rows[1]).toHaveTextContent('Attivo');
    expect(rows[2]).toHaveTextContent('Disattivato');
    // progetti (US-104): solo i Tutor li hanno; Call Center e ADMIN li vedono tutti
    expect(rows[1]).toHaveTextContent('GOL, POLIS');
    expect(rows[2]).toHaveTextContent('Tutti');
    expect(within(rows[1]).getByRole('link', { name: 'Progetti di Rossi Mario' })).toHaveAttribute(
      'href',
      '/utenti/U1/progetti',
    );
    expect(within(rows[1]).getByRole('link', { name: 'Segnalazioni di Rossi Mario' })).toHaveAttribute(
      'href',
      '/utenti/U1/segnalazioni',
    );
    // l'invito si reinvia solo agli utenti attivi; progetti e segnalazioni solo per i Tutor
    expect(within(rows[2]).queryByRole('button')).not.toBeInTheDocument();
    expect(
      within(rows[2])
        .getAllByRole('link')
        .map((l) => l.textContent),
    ).toEqual(['Dati', 'Accesso e ruoli', 'Accessi']);
    // dati dell'utente per tutti (US-116)
    expect(within(rows[2]).getByRole('link', { name: 'Dati di Verdi Anna' })).toHaveAttribute(
      'href',
      '/utenti/U2/dati',
    );
    // registro degli accessi per tutti (US-113)
    expect(within(rows[2]).getByRole('link', { name: 'Accessi di Verdi Anna' })).toHaveAttribute(
      'href',
      '/utenti/U2/accessi',
    );
    expect(screen.getByRole('link', { name: 'Accessi non riusciti' })).toHaveAttribute(
      'href',
      '/utenti/accessi-falliti',
    );
    // accesso e ruolo per tutti (US-105)
    expect(within(rows[2]).getByRole('link', { name: 'Accesso e ruoli di Verdi Anna' })).toHaveAttribute(
      'href',
      '/utenti/U2/accesso',
    );
    expect(screen.getByRole('link', { name: 'Nuovo utente' })).toHaveAttribute('href', '/utenti/nuovo');
    await expectNoAxeViolations();
  });

  it('Supervisore (US-1410): i suoi progetti segnati e «Progetti», senza le segnalazioni', async () => {
    vi.mocked(fetchUsers).mockResolvedValue([
      {
        id: 'U3',
        username: 'sara.bianchi',
        firstName: 'Sara',
        lastName: 'Bianchi',
        email: 'sara@example.org',
        roles: ['SUPERVISOR'],
        active: true,
        projects: [],
        supervisedProjects: [{ id: 'P2', code: 'POLIS', name: 'POLIS' }],
      },
      {
        id: 'U4',
        username: 'luca.neri',
        firstName: 'Luca',
        lastName: 'Neri',
        email: 'luca@example.org',
        roles: ['TUTOR', 'SUPERVISOR'],
        active: true,
        projects: [{ id: 'P1', code: 'GOL', name: 'GOL' }],
        coordinatedProjects: [{ id: 'P1', code: 'GOL', name: 'GOL' }],
        supervisedProjects: [],
      },
    ]);
    renderPage();

    const table = await screen.findByRole('table', { name: 'Utenti: 2 persone' });
    const rows = within(table).getAllByRole('row');
    expect(rows[1]).toHaveTextContent('Supervisore');
    expect(rows[1]).toHaveTextContent('POLIS (Supervisore)');
    expect(within(rows[1]).getByRole('link', { name: 'Progetti di Bianchi Sara' })).toHaveAttribute(
      'href',
      '/utenti/U3/progetti',
    );
    expect(
      within(rows[1]).queryByRole('link', { name: 'Segnalazioni di Bianchi Sara' }),
    ).not.toBeInTheDocument();
    expect(rows[2]).toHaveTextContent('Tutor territoriale, Supervisore');
    expect(rows[2]).toHaveTextContent('GOL (Coordinatore)');
    expect(within(rows[2]).getAllByRole('link', { name: 'Progetti di Neri Luca' })).toHaveLength(1);
    await expectNoAxeViolations();
  });

  it('nuovo invito: conferma o messaggio del server', async () => {
    const user = userEvent.setup();
    renderPage();
    const button = await screen.findByRole('button', { name: 'Invia di nuovo l’invito a Rossi Mario' });

    vi.mocked(resendInvitation).mockResolvedValueOnce();
    await user.click(button);
    expect(resendInvitation).toHaveBeenCalledWith('U1');
    const sent = await screen.findByRole('status');
    expect(sent).toHaveTextContent('Invito inviato a mario@example.org');
    await waitFor(() => expect(sent).toHaveFocus());

    vi.mocked(resendInvitation).mockRejectedValueOnce(
      new AxiosError('503', '503', undefined, undefined, {
        status: 503,
        statusText: '503',
        headers: {},
        config: { headers: new AxiosHeaders() },
        data: { status: 503, message: 'L’email per impostare la password non è partita' },
      }),
    );
    await user.click(button);
    expect(await screen.findByRole('alert')).toHaveTextContent(
      'L’email per impostare la password non è partita',
    );
  });

  it('conferma dopo il salvataggio dei progetti', async () => {
    renderPage({ projectsSaved: 'Mario Rossi' });
    expect(await screen.findByRole('status')).toHaveTextContent('Progetti di Mario Rossi aggiornati.');
  });

  it('esito di «Accesso e ruoli»', async () => {
    renderPage({ notice: 'Mario Rossi è disattivato: non può più accedere.' });
    expect(await screen.findByRole('status')).toHaveTextContent('Mario Rossi è disattivato');
  });

  it('esito di «Dati» come avviso: invito non partito (US-116)', async () => {
    renderPage({ notice: 'Dati di Mario Rossi salvati, ma il nuovo invito non è partito.', alert: true });
    const alert = await screen.findByRole('alert');
    expect(alert).toHaveTextContent('Dati di Mario Rossi salvati, ma il nuovo invito non è partito.');
    await waitFor(() => expect(alert).toHaveFocus());
  });
});
