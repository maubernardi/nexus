import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  changeUserRoles,
  fetchUser,
  fetchUserImpact,
  setUserActive,
  type AdminUser,
} from '@/config/api/userAdminApi';
import { UserAccountPage } from '@/pages/UserAccountPage/UserAccountPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/userAdminApi', () => ({
  fetchUsers: vi.fn(),
  fetchUser: vi.fn(),
  fetchUserImpact: vi.fn(),
  createUser: vi.fn(),
  resendInvitation: vi.fn(),
  updateUserProjects: vi.fn(),
  setUserActive: vi.fn(),
  changeUserRoles: vi.fn(),
}));

const operator: AdminUser = {
  id: 'U2',
  username: 'anna.verdi',
  firstName: 'Anna',
  lastName: 'Verdi',
  email: 'anna@example.org',
  roles: ['CALL_CENTER'],
  active: true,
  projects: [],
};

const renderPage = () =>
  renderRoutes({
    routes: [
      {
        path: '/utenti/:id/accesso',
        element: (
          <main>
            <UserAccountPage />
          </main>
        ),
      },
      { path: '/utenti', element: <p>Elenco degli utenti</p> },
    ],
    initialPath: '/utenti/U2/accesso',
  });

describe('<UserAccountPage>', () => {
  beforeEach(() => {
    vi.mocked(fetchUser).mockResolvedValue(operator);
    vi.mocked(fetchUserImpact).mockResolvedValue({ openTickets: 0, ticketsInCharge: 2, self: false });
    vi.mocked(setUserActive).mockReset();
    vi.mocked(changeUserRoles).mockReset();
  });

  it('disattivazione con l’avviso dei ticket acquisiti, poi torna all’elenco', async () => {
    const user = userEvent.setup();
    const { router } = renderPage();

    expect(
      await screen.findByRole('heading', { level: 1, name: 'Accesso e ruoli di Anna Verdi' }),
    ).toBeInTheDocument();
    expect(screen.getByText(/Ha 2 ticket acquisiti come operatore: torneranno in coda/)).toBeInTheDocument();
    await expectNoAxeViolations();

    vi.mocked(setUserActive).mockResolvedValueOnce({ ...operator, active: false });
    await user.click(screen.getByRole('button', { name: 'Disattiva l’utente' }));
    expect(setUserActive).toHaveBeenCalledWith({ id: 'U2', active: false });
    await waitFor(() => expect(router.state.location.pathname).toBe('/utenti'));
    expect(router.state.location.state).toEqual({
      notice: 'Anna Verdi è disattivato: non può più accedere.',
    });
  });

  it('ruoli: si aggiunge il Tutor e si toglie l’Operatore, con gli avvisi; errore di Keycloak mostrato', async () => {
    const user = userEvent.setup();
    renderPage();
    const roles = await screen.findByRole('group', { name: /^Ruoli di Anna Verdi/ });
    const button = screen.getByRole('button', { name: 'Salva i ruoli' });
    expect(button).toBeDisabled();
    expect(within(roles).getByRole('checkbox', { name: 'Operatore Call Center' })).toBeChecked();

    await user.click(within(roles).getByRole('checkbox', { name: 'Tutor territoriale' }));
    expect(screen.getByText(/Come Tutor segnala solo nei progetti assegnati/)).toBeInTheDocument();
    await user.click(within(roles).getByRole('checkbox', { name: 'Operatore Call Center' }));
    // non lavora più la coda: i ticket acquisiti tornano liberi
    expect(screen.getAllByText(/Ha 2 ticket acquisiti come operatore: torneranno in coda/)).toHaveLength(2);
    await expectNoAxeViolations();

    vi.mocked(changeUserRoles).mockRejectedValueOnce(
      new AxiosError('503', '503', undefined, undefined, {
        status: 503,
        statusText: '503',
        headers: {},
        config: { headers: new AxiosHeaders() },
        data: { status: 503, message: 'Non è stato possibile aggiornare l’account di accesso' },
      }),
    );
    await user.click(button);
    expect(changeUserRoles).toHaveBeenCalledWith({ id: 'U2', roles: ['TUTOR'] });
    const alert = await screen.findByRole('alert');
    expect(alert).toHaveTextContent('Non è stato possibile aggiornare l’account di accesso');
    await waitFor(() => expect(alert).toHaveFocus());
  });

  it('nessun ruolo: errore sul gruppo, nessuna richiesta', async () => {
    const user = userEvent.setup();
    renderPage();
    const roles = await screen.findByRole('group', { name: /^Ruoli di Anna Verdi/ });
    const operatorBox = within(roles).getByRole('checkbox', { name: 'Operatore Call Center' });
    await user.click(operatorBox);
    await user.click(screen.getByRole('button', { name: 'Salva i ruoli' }));
    expect(within(roles).getByText('Scegli almeno un ruolo')).toBeInTheDocument();
    // il focus va sulla prima casella del gruppo, che descrive l'errore
    expect(within(roles).getByRole('checkbox', { name: 'Tutor territoriale' })).toHaveFocus();
    expect(changeUserRoles).not.toHaveBeenCalled();
    await expectNoAxeViolations();
  });

  it('ruoli salvati: torna all’elenco con l’esito', async () => {
    const user = userEvent.setup();
    const { router } = renderPage();
    await user.click(await screen.findByRole('checkbox', { name: 'Tutor territoriale' }));
    vi.mocked(changeUserRoles).mockResolvedValueOnce({ ...operator, roles: ['TUTOR', 'CALL_CENTER'] });
    await user.click(screen.getByRole('button', { name: 'Salva i ruoli' }));
    expect(changeUserRoles).toHaveBeenCalledWith({ id: 'U2', roles: ['TUTOR', 'CALL_CENTER'] });
    await waitFor(() => expect(router.state.location.pathname).toBe('/utenti'));
    expect(router.state.location.state).toEqual({
      notice:
        'I ruoli di Anna Verdi ora sono: Tutor territoriale, Operatore Call Center. Valgono dal prossimo accesso.',
    });
  });

  it('Tutor con segnalazioni aperte: non si disattiva e il ruolo Tutor resta, gli altri si aggiungono', async () => {
    vi.mocked(fetchUser).mockResolvedValue({ ...operator, roles: ['TUTOR'] });
    vi.mocked(fetchUserImpact).mockResolvedValue({ openTickets: 3, ticketsInCharge: 0, self: false });
    renderPage();
    expect(await screen.findByText(/Ha 3 segnalazioni aperte come Tutor/)).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Sposta le segnalazioni' })).toHaveAttribute(
      'href',
      '/utenti/U2/segnalazioni',
    );
    expect(screen.queryByRole('button', { name: 'Disattiva l’utente' })).not.toBeInTheDocument();
    const tutor = screen.getByRole('checkbox', { name: 'Tutor territoriale' });
    expect(tutor).toBeChecked();
    expect(tutor).toBeDisabled();
    expect(tutor).toHaveAccessibleDescription('Resta finché ha 3 segnalazioni aperte: spostale prima.');
    expect(screen.getByRole('checkbox', { name: 'Operatore Call Center' })).toBeEnabled();
    await expectNoAxeViolations();
  });

  it('il proprio utente: non si disattiva e il ruolo di amministratore resta, gli altri si cambiano', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchUser).mockResolvedValue({ ...operator, roles: ['ADMIN'] });
    vi.mocked(fetchUserImpact).mockResolvedValue({ openTickets: 0, ticketsInCharge: 0, self: true });
    const { router } = renderPage();
    expect(await screen.findByText(/Questo è il tuo utente/)).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Disattiva l’utente' })).not.toBeInTheDocument();
    const admin = screen.getByRole('checkbox', { name: 'Amministratore' });
    expect(admin).toBeDisabled();
    expect(admin).toHaveAccessibleDescription(/Non puoi toglierti il ruolo di amministratore/);
    expect(screen.getByText(/valgono dal tuo prossimo accesso/)).toBeInTheDocument();
    await expectNoAxeViolations();

    await user.click(screen.getByRole('checkbox', { name: 'Tutor territoriale' }));
    vi.mocked(changeUserRoles).mockResolvedValueOnce({ ...operator, roles: ['TUTOR', 'ADMIN'] });
    await user.click(screen.getByRole('button', { name: 'Salva i ruoli' }));
    expect(changeUserRoles).toHaveBeenCalledWith({ id: 'U2', roles: ['TUTOR', 'ADMIN'] });
    await waitFor(() =>
      expect(router.state.location.state).toEqual({
        notice:
          'I tuoi ruoli ora sono: Tutor territoriale, Amministratore. Valgono dal tuo prossimo accesso: esci e rientra.',
      }),
    );
  });

  it('utente disattivato: si riattiva', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchUser).mockResolvedValue({ ...operator, active: false });
    vi.mocked(fetchUserImpact).mockResolvedValue({ openTickets: 0, ticketsInCharge: 0, self: false });
    renderPage();
    vi.mocked(setUserActive).mockResolvedValueOnce(operator);
    await user.click(await screen.findByRole('button', { name: 'Riattiva l’utente' }));
    expect(setUserActive).toHaveBeenCalledWith({ id: 'U2', active: true });
  });
});
