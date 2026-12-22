import { act, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import { OfflineStartPage } from '@/pages/OfflineStartPage/OfflineStartPage';
import { expectNoAxeViolations } from '@/tests/axe';

describe('<OfflineStartPage> (US-1301)', () => {
  it('spiega che serve la connessione, senza dati, con il focus sul titolo e il titolo della pagina', async () => {
    render(<OfflineStartPage reload={vi.fn()} />);

    const heading = screen.getByRole('heading', { level: 1, name: 'Sei offline' });
    expect(heading).toHaveFocus();
    expect(document.title).toBe('Sei offline · NEXUS');
    expect(screen.getByText('Per entrare in NEXUS serve la connessione a Internet.')).toBeInTheDocument();
    expect(screen.getByText('Quando la connessione torna, NEXUS si apre da solo.')).toBeInTheDocument();
    expect(screen.getByRole('main')).not.toHaveTextContent(/tutor|beneficiar|segnalazion/i);
    await expectNoAxeViolations();
  });

  it('«Riprova» ricarica l’app', async () => {
    const reload = vi.fn();
    render(<OfflineStartPage reload={reload} />);

    await userEvent.click(screen.getByRole('button', { name: 'Riprova' }));

    expect(reload).toHaveBeenCalledTimes(1);
  });

  it('quando torna la rete si ricarica da sola, una volta sola e non dopo essere stata tolta', () => {
    const reload = vi.fn();
    const { unmount } = render(<OfflineStartPage reload={reload} />);

    act(() => {
      window.dispatchEvent(new Event('online'));
    });
    expect(reload).toHaveBeenCalledTimes(1);

    unmount();
    window.dispatchEvent(new Event('online'));
    expect(reload).toHaveBeenCalledTimes(1);
  });
});
