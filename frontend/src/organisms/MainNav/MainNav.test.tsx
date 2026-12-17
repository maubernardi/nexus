import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { fetchOpenContactRequestCount } from '@/config/api/contactRequestApi';

import { MainNav } from '@/organisms/MainNav/MainNav';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes, renderWithProviders } from '@/tests/renderWithProviders';

vi.mock('@/config/api/contactRequestApi', () => ({
  fetchOpenContactRequestCount: vi.fn().mockResolvedValue(2),
}));

describe('<MainNav>', () => {
  it('espone un landmark nav etichettato con la pagina corrente marcata', async () => {
    renderWithProviders(<MainNav roles={['TUTOR']} />);
    expect(screen.getByRole('navigation', { name: 'Navigazione principale' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Home' })).toHaveAttribute('aria-current', 'page');
    // il Tutor vede le aziende, in sola lettura (US-511)
    expect(screen.getByRole('link', { name: 'Aziende' })).toHaveAttribute('href', '/aziende');
    await expectNoAxeViolations();
  });

  it('Coordinamento solo per il Tutor che coordina un progetto', () => {
    const { unmount } = renderWithProviders(<MainNav roles={['TUTOR']} />);
    expect(screen.queryAllByRole('link', { name: 'Coordinamento' })).toHaveLength(0);
    unmount();
    renderWithProviders(<MainNav roles={['TUTOR']} coordinator />);
    expect(screen.getAllByRole('link', { name: 'Coordinamento' }).length).toBeGreaterThan(0);
  });

  it('Report per chi coordina (US-1411), una voce sola se è anche Supervisore', () => {
    const { unmount } = renderWithProviders(<MainNav roles={['TUTOR']} />);
    expect(screen.queryByRole('link', { name: 'Report' })).not.toBeInTheDocument();
    unmount();
    const coordinator = renderWithProviders(<MainNav roles={['TUTOR']} coordinator />);
    expect(screen.getByRole('link', { name: 'Report' })).toHaveAttribute('href', '/report');
    coordinator.unmount();
    renderWithProviders(<MainNav roles={['TUTOR', 'SUPERVISOR']} coordinator />);
    expect(screen.getAllByRole('link', { name: 'Report' })).toHaveLength(1);
  });

  it('apre e chiude il menu mobile da tastiera, restituendo il focus al pulsante', async () => {
    renderWithProviders(<MainNav roles={['TUTOR']} />);
    const user = userEvent.setup();
    const toggle = screen.getByRole('button', { name: 'Apri menu' });
    expect(toggle).toHaveAttribute('aria-expanded', 'false');

    await user.click(toggle);
    expect(screen.getByRole('button', { name: 'Chiudi menu' })).toHaveAttribute('aria-expanded', 'true');

    await user.tab();
    await user.keyboard('{Escape}');
    expect(screen.getByRole('button', { name: 'Apri menu' })).toHaveFocus();
    expect(screen.getByRole('button', { name: 'Apri menu' })).toHaveAttribute('aria-expanded', 'false');
  });

  it('mostra il contenuto dedicato in cima al menu mobile', async () => {
    renderWithProviders(<MainNav roles={['TUTOR']} mobileHeader={<p>Tutor Uno</p>} />);
    const user = userEvent.setup();

    await user.click(screen.getByRole('button', { name: 'Apri menu' }));

    const panel = document.getElementById(
      screen.getByRole('button', { name: 'Chiudi menu' }).getAttribute('aria-controls') ?? '',
    );
    expect(panel).toHaveTextContent('Tutor Uno');
    await expectNoAxeViolations();
  });

  it('ADMIN: Utenti, Cataloghi, Modelli, Testi e Calendario nel sottomenu «Amministrazione», che si chiude con Esc', async () => {
    renderWithProviders(<MainNav roles={['ADMIN']} />);
    const user = userEvent.setup();
    const toggle = screen.getByRole('button', { name: 'Amministrazione' });
    expect(toggle).toHaveAttribute('aria-expanded', 'false');
    // solo amministrazione (US-118): le segnalazioni in lettura e i beneficiari da conservare, niente lavoro del Call Center
    expect(screen.getByRole('link', { name: 'Home' })).toHaveAttribute('href', '/');
    expect(screen.getByRole('link', { name: 'Beneficiari' })).toHaveAttribute('href', '/beneficiari/tutti');
    for (const name of ['Aziende', 'Bacheca', /^Richieste di contatto/]) {
      expect(screen.queryByRole('link', { name })).not.toBeInTheDocument();
    }

    await user.click(toggle);
    expect(toggle).toHaveAttribute('aria-expanded', 'true');
    const submenu = document.getElementById(toggle.getAttribute('aria-controls') ?? '') as HTMLElement;
    expect(
      within(submenu)
        .getAllByRole('link')
        .map((l) => l.getAttribute('href')),
    ).toEqual(['/utenti', '/cataloghi', '/modelli', '/testi', '/calendario']);
    await expectNoAxeViolations();

    await user.keyboard('{Escape}');
    expect(toggle).toHaveAttribute('aria-expanded', 'false');
    expect(toggle).toHaveFocus();
  });

  it('il Tutor non ha il sottomenu', () => {
    renderWithProviders(<MainNav roles={['TUTOR']} />);
    expect(screen.queryByRole('button', { name: 'Amministrazione' })).not.toBeInTheDocument();
  });

  it('richieste di contatto: «Richieste» per il Tutor, per il Call Center la voce con il numero (US-507)', async () => {
    const { unmount } = renderWithProviders(<MainNav roles={['TUTOR']} />);
    expect(screen.getByRole('link', { name: 'Richieste' })).toHaveAttribute('href', '/richieste');
    expect(fetchOpenContactRequestCount).not.toHaveBeenCalled();
    unmount();

    renderWithProviders(<MainNav roles={['CALL_CENTER']} />);
    const link = await screen.findByRole('link', { name: 'Richieste di contatto (2 da acquisire)' });
    expect(link).toHaveAttribute('href', '/richieste-contatto');
    expect(screen.queryByRole('link', { name: 'Richieste' })).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('ADMIN e Operatore: le richieste di contatto, con il numero, nel menu del Call Center', async () => {
    renderWithProviders(<MainNav roles={['CALL_CENTER', 'ADMIN']} />);
    expect(
      await screen.findByRole('link', { name: 'Richieste di contatto (2 da acquisire)' }),
    ).toHaveAttribute('href', '/richieste-contatto');
    expect(screen.getByRole('link', { name: 'Aziende' })).toBeInTheDocument();
  });

  it('Supervisore (US-1410): solo Home e Report', async () => {
    vi.mocked(fetchOpenContactRequestCount).mockClear();
    renderWithProviders(<MainNav roles={['SUPERVISOR']} />);
    const nav = screen.getByRole('navigation', { name: 'Navigazione principale' });
    const names = new Set(
      within(nav)
        .getAllByRole('link')
        .map((a) => a.textContent),
    );
    expect([...names]).toEqual(['Home', 'Report']);
    expect(within(nav).getAllByRole('link', { name: 'Report' })[0]).toHaveAttribute('href', '/report');
    expect(fetchOpenContactRequestCount).not.toHaveBeenCalled();
    await expectNoAxeViolations();
  });

  it('più ruoli insieme: le voci di tutti i ruoli, ognuna una volta sola (US-117)', async () => {
    renderWithProviders(<MainNav roles={['TUTOR', 'CALL_CENTER']} />);
    expect(screen.getByRole('link', { name: 'Beneficiari' })).toHaveAttribute('href', '/beneficiari');
    expect(screen.getByRole('link', { name: 'Richieste' })).toHaveAttribute('href', '/richieste');
    expect(
      await screen.findByRole('link', { name: 'Richieste di contatto (2 da acquisire)' }),
    ).toHaveAttribute('href', '/richieste-contatto');
    expect(screen.getAllByRole('link', { name: 'Aziende' })).toHaveLength(1);
    await expectNoAxeViolations();
  });

  it('Operatore e ADMIN: le richieste di contatto solo nel menu, non anche nel sottomenu', async () => {
    renderWithProviders(<MainNav roles={['CALL_CENTER', 'ADMIN']} />);
    const user = userEvent.setup();
    expect(await screen.findAllByRole('link', { name: /^Richieste di contatto/ })).toHaveLength(1);
    await user.click(screen.getByRole('button', { name: 'Amministrazione' }));
    const submenu = document.getElementById(
      screen.getByRole('button', { name: 'Amministrazione' }).getAttribute('aria-controls') ?? '',
    );
    expect(within(submenu as HTMLElement).queryByRole('link', { name: /^Richieste di contatto/ })).toBeNull();
    expect(within(submenu as HTMLElement).getByRole('link', { name: 'Utenti' })).toBeInTheDocument();
  });

  it('Tutor e ADMIN: i beneficiari del Tutor e quelli di tutti, distinti; attiva solo la voce giusta', () => {
    renderRoutes({
      routes: [{ path: '*', element: <MainNav roles={['TUTOR', 'ADMIN']} /> }],
      initialPath: '/beneficiari/tutti',
    });
    const mine = screen.getByRole('link', { name: 'Beneficiari' });
    const all = screen.getByRole('link', { name: 'Tutti i beneficiari' });
    expect(mine).toHaveAttribute('href', '/beneficiari');
    expect(all).toHaveAttribute('href', '/beneficiari/tutti');
    expect(all).toHaveAttribute('aria-current', 'page');
    expect(mine).not.toHaveAttribute('aria-current');
  });

  it('oltre 5 voci il menu resta a tendina anche sullo schermo largo; fino a 5 sta in riga', () => {
    const { unmount } = renderWithProviders(<MainNav roles={['TUTOR', 'CALL_CENTER']} />);
    // le classi xl: valgono solo sullo schermo largo: senza, il pulsante del menu resta visibile
    expect(screen.getByRole('button', { name: 'Apri menu' })).not.toHaveClass('xl:hidden');
    unmount();
    renderWithProviders(<MainNav roles={['TUTOR']} />);
    expect(screen.getByRole('button', { name: 'Apri menu' })).toHaveClass('xl:hidden');
  });
});
