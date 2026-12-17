import { screen, within } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { fetchToAnonymizeCount } from '@/config/api/beneficiaryApi';
import { fetchOpenContactRequestCount } from '@/config/api/contactRequestApi';
import { fetchTickets, type TicketListItem } from '@/config/api/ticketApi';
import type { Role } from '@/config/auth/types';
import { HomeShortcuts } from '@/organisms/HomeShortcuts/HomeShortcuts';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

vi.mock('@/config/api/ticketApi', () => ({ fetchTickets: vi.fn() }));
vi.mock('@/config/api/contactRequestApi', () => ({ fetchOpenContactRequestCount: vi.fn() }));
vi.mock('@/config/api/beneficiaryApi', () => ({ fetchToAnonymizeCount: vi.fn() }));

const render = (roles: Role[], coordinator = false, tutoring = false) =>
  renderWithProviders(
    <main>
      <h1>Home</h1>
      <HomeShortcuts roles={roles} coordinator={coordinator} tutoring={tutoring} />
    </main>,
  );

const link = (name: string | RegExp) => screen.getByRole('link', { name });

describe('<HomeShortcuts> (US-1315)', () => {
  beforeEach(() => {
    vi.mocked(fetchTickets).mockReset();
    vi.mocked(fetchTickets).mockResolvedValue([{ id: 'T1' }, { id: 'T2' }, { id: 'T3' }] as TicketListItem[]);
    vi.mocked(fetchOpenContactRequestCount).mockResolvedValue(2);
    vi.mocked(fetchToAnonymizeCount).mockResolvedValue(4);
  });

  it('Tutor senza progetti attivi: tre pulsanti grandi e i collegamenti piccoli, senza gruppi', async () => {
    render(['TUTOR']);

    expect(screen.getByRole('heading', { level: 2, name: 'Funzioni principali' })).toBeInTheDocument();
    expect(screen.queryByRole('heading', { level: 3 })).not.toBeInTheDocument();
    expect(link('Nuova segnalazione')).toHaveAttribute('href', '/segnalazioni/nuova');
    expect(link('I miei beneficiari')).toHaveAttribute('href', '/beneficiari');
    expect(link('Bacheca')).toHaveAttribute('href', '/bacheca');
    // il censimento prende in carico in un progetto attivo (US-208): senza, non si propone
    expect(screen.queryByRole('link', { name: 'Censisci un beneficiario' })).not.toBeInTheDocument();
    // senza progetti con il tutoraggio, niente «I miei beneficiari in carico» (US-1408)
    expect(screen.queryByRole('link', { name: 'I miei beneficiari in carico' })).not.toBeInTheDocument();
    const more = screen.getByRole('list', { name: 'Altre funzioni' });
    expect(
      within(more)
        .getAllByRole('link')
        .map((l) => l.textContent),
    ).toEqual(['Aziende', 'Le mie richieste di contatto']);
    // il Tutor non chiede i conteggi del Call Center né dell'ADMIN
    expect(fetchTickets).not.toHaveBeenCalled();
    expect(fetchOpenContactRequestCount).not.toHaveBeenCalled();
    expect(fetchToAnonymizeCount).not.toHaveBeenCalled();
    await expectNoAxeViolations();
  });

  it('Tutor che coordina: anche il Coordinamento e i Report (US-1411)', () => {
    render(['TUTOR'], true);
    expect(link('Coordinamento')).toHaveAttribute('href', '/coordinamento');
    expect(link('Report')).toHaveAttribute('href', '/report');
    expect(
      within(screen.getByRole('list', { name: 'Altre funzioni' }))
        .getAllByRole('link')
        .map((l) => l.textContent),
    ).toEqual(['Aziende', 'Le mie richieste di contatto', 'Coordinamento', 'Report']);
  });

  it('Tutor che coordina e Supervisore: «Report» una volta sola, grande nel gruppo del Supervisore', () => {
    render(['TUTOR', 'SUPERVISOR'], true);
    expect(screen.getAllByRole('link', { name: 'Report' })).toHaveLength(1);
    expect(screen.getByRole('list', { name: 'Altre funzioni: Tutor territoriale' })).not.toHaveTextContent(
      'Report',
    );
  });

  it('Tutor con un progetto attivo: «Censisci un beneficiario» e «I miei beneficiari in carico» (US-1413, US-208)', () => {
    render(['TUTOR'], false, true);
    const main = screen.getAllByRole('list')[0];
    expect(
      within(main)
        .getAllByRole('link')
        .map((l) => l.textContent),
    ).toEqual([
      'Nuova segnalazione',
      'I miei beneficiari',
      'Censisci un beneficiario',
      'I miei beneficiari in carico',
      'Bacheca',
    ]);
    expect(link('I miei beneficiari in carico')).toHaveAttribute('href', '/beneficiari-in-carico');
    expect(link('Censisci un beneficiario')).toHaveAttribute('href', '/beneficiari/nuovo');
  });

  it('Operatore: i numeri da acquisire nel nome dei pulsanti', async () => {
    render(['CALL_CENTER']);

    expect(
      await screen.findByRole('link', { name: 'Coda delle segnalazioni (3 da acquisire)' }),
    ).toHaveAttribute('href', '/?vista=da-acquisire');
    expect(fetchTickets).toHaveBeenCalledWith({ view: 'TO_TAKE' });
    expect(
      await screen.findByRole('link', { name: 'Richieste di contatto (2 da acquisire)' }),
    ).toHaveAttribute('href', '/richieste-contatto');
    expect(link('Segnalazioni acquisite da me')).toHaveAttribute('href', '/?vista=acquisite');
    expect(link('Aziende')).toHaveAttribute('href', '/aziende');
    expect(link('Nuova azienda')).toHaveAttribute('href', '/aziende/nuova');
    expect(within(screen.getByRole('list', { name: 'Altre funzioni' })).getByRole('link')).toHaveTextContent(
      'Bacheca',
    );
    await expectNoAxeViolations();
  });

  it('Operatore senza nulla da acquisire: nessun numero', async () => {
    vi.mocked(fetchTickets).mockResolvedValue([]);
    vi.mocked(fetchOpenContactRequestCount).mockResolvedValue(0);
    render(['CALL_CENTER']);
    await screen.findByRole('link', { name: 'Coda delle segnalazioni' });
    expect(link('Richieste di contatto')).toBeInTheDocument();
  });

  it('Amministratore: utenti, cataloghi, beneficiari da anonimizzare già filtrati, modelli', async () => {
    render(['ADMIN']);

    expect(link('Utenti')).toHaveAttribute('href', '/utenti');
    expect(link('Nuovo utente')).toHaveAttribute('href', '/utenti/nuovo');
    expect(link('Progetti e cataloghi')).toHaveAttribute('href', '/cataloghi');
    expect(
      await screen.findByRole('link', { name: 'Beneficiari da anonimizzare (4 da anonimizzare)' }),
    ).toHaveAttribute('href', '/beneficiari/tutti?anonimizzare=1');
    expect(link('Modelli dei documenti')).toHaveAttribute('href', '/modelli');
    expect(
      within(screen.getByRole('list', { name: 'Altre funzioni' }))
        .getAllByRole('link')
        .map((l) => l.textContent),
    ).toEqual(['Testi dei messaggi', 'Calendario', 'Accessi falliti']);
    // l'ADMIN che non è Operatore non lavora la coda (US-118)
    expect(fetchTickets).not.toHaveBeenCalled();
    await expectNoAxeViolations();
  });

  it('Tutor e Operatore: due gruppi, ogni funzione una volta sola e grande se lo è in un ruolo', async () => {
    render(['CALL_CENTER', 'TUTOR']);

    const groups = screen.getAllByRole('heading', { level: 3 }).map((h) => h.textContent);
    expect(groups).toEqual(['Tutor territoriale', 'Operatore Call Center']);
    // Bacheca grande nel Tutor e non piccola nell'Operatore; Aziende grande nell'Operatore e non piccola nel Tutor
    expect(screen.getAllByRole('link', { name: 'Bacheca' })).toHaveLength(1);
    expect(screen.getAllByRole('link', { name: 'Aziende' })).toHaveLength(1);
    expect(screen.getByRole('list', { name: 'Altre funzioni: Tutor territoriale' })).toHaveTextContent(
      'Le mie richieste di contatto',
    );
    expect(
      screen.queryByRole('list', { name: 'Altre funzioni: Operatore Call Center' }),
    ).not.toBeInTheDocument();
    await screen.findByRole('link', { name: /Coda delle segnalazioni \(3/ });
    await expectNoAxeViolations();
  });

  it('Supervisore (US-1410): solo «Report», senza numeri da chiedere', async () => {
    render(['SUPERVISOR']);
    expect(screen.getAllByRole('link').map((a) => a.textContent)).toEqual(['Report']);
    expect(link('Report')).toHaveAttribute('href', '/report');
    expect(screen.queryByRole('heading', { level: 3 })).not.toBeInTheDocument();
    expect(fetchTickets).not.toHaveBeenCalled();
    expect(fetchOpenContactRequestCount).not.toHaveBeenCalled();
    expect(fetchToAnonymizeCount).not.toHaveBeenCalled();
    await expectNoAxeViolations();
  });

  it('Tutor e Supervisore: il gruppo del Supervisore dopo quello del Tutor', () => {
    render(['SUPERVISOR', 'TUTOR']);
    const groups = screen.getAllByRole('heading', { level: 3 }).map((h) => h.textContent);
    expect(groups).toEqual(['Tutor territoriale', 'Supervisore']);
    expect(link('Report')).toHaveAttribute('href', '/report');
  });

  it('nessun ruolo: niente sezione', () => {
    const { container } = render([]);
    expect(container.querySelector('section')).toBeNull();
  });
});
