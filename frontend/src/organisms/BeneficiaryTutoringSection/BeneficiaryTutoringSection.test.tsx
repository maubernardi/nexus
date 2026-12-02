import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import type { BeneficiaryTutoring } from '@/config/api/beneficiaryApi';
import { startTutoring } from '@/config/api/tutoringApi';
import { BeneficiaryTutoringSection } from '@/organisms/BeneficiaryTutoringSection/BeneficiaryTutoringSection';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

vi.mock('@/config/api/tutoringApi', () => ({ startTutoring: vi.fn() }));

const GOL = { id: 'P1', code: 'GOL', name: 'GOL' };
const POLIS = { id: 'P2', code: 'POLIS', name: 'POLIS' };
const CODE = 'RSSMRA95A01D612X';

type Options = { fiscalCode?: string; editable?: boolean };

const render = (tutoring: BeneficiaryTutoring, options: Options = { fiscalCode: CODE }) =>
  renderWithProviders(
    <main>
      <h1>Mario Rossi</h1>
      <BeneficiaryTutoringSection
        name="Mario Rossi"
        fiscalCode={options.fiscalCode}
        editable={options.editable}
        tutoring={tutoring}
      />
    </main>,
  );

const conflict = (message: string): AxiosError =>
  new AxiosError('Conflict', 'ERR_BAD_REQUEST', undefined, undefined, {
    status: 409,
    statusText: 'Conflict',
    headers: {},
    config: { headers: new AxiosHeaders() },
    data: { status: 409, message },
  });

describe('<BeneficiaryTutoringSection> (US-1403)', () => {
  beforeEach(() => {
    vi.mocked(startTutoring).mockReset();
  });

  it('tutoraggio mio in corso: progetto e data, nessun pulsante', async () => {
    render({
      open: { projectName: 'GOL', tutorName: 'Mario Bianchi', startedAt: '2026-12-02T10:00:00Z', mine: true },
      startProjects: [GOL],
      startable: false,
    });

    expect(screen.getByRole('heading', { level: 2, name: 'Tutoraggio' })).toBeInTheDocument();
    expect(screen.getByText('Lo segui tu, nel progetto GOL, dal 2 dicembre 2026.')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /Avvia il tutoraggio/ })).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('in tutoraggio con un collega dello stesso progetto, o solo il progetto se è un altro', () => {
    const { unmount } = render({
      open: { projectName: 'GOL', tutorName: 'Lucia Verdi', startedAt: '2026-12-01T10:00:00Z', mine: false },
      startProjects: [],
      startable: false,
    });
    expect(
      screen.getByText('In tutoraggio con Lucia Verdi, nel progetto GOL, dal 1 dicembre 2026.'),
    ).toBeInTheDocument();
    unmount();

    render({ open: { projectName: 'POLIS', mine: false }, startProjects: [GOL], startable: false });
    expect(screen.getByText('In tutoraggio nel progetto POLIS.')).toBeInTheDocument();
  });

  it('segnalazione aperta: chi la segue, oppure il solo progetto', () => {
    const { unmount } = render({
      openTicket: { projectName: 'GOL', tutorName: 'Lucia Verdi', mine: false },
      startProjects: [GOL],
      startable: false,
    });
    expect(
      screen.getByText(
        'Ha una segnalazione aperta con Lucia Verdi, nel progetto GOL: il tutoraggio si avvia quando è chiusa.',
      ),
    ).toBeInTheDocument();
    unmount();

    render({ openTicket: { projectName: 'POLIS', mine: false }, startProjects: [GOL], startable: false });
    expect(
      screen.getByText(
        'Ha una segnalazione aperta nel progetto POLIS: il tutoraggio si avvia quando è chiusa.',
      ),
    ).toBeInTheDocument();
  });

  it('senza codice fiscale: serve il codice, da inserire con «Modifica»', () => {
    render({ startProjects: [GOL], startable: false }, { fiscalCode: undefined, editable: true });
    expect(
      screen.getByText('Per avviare il tutoraggio serve il codice fiscale: inseriscilo con «Modifica».'),
    ).toBeInTheDocument();
    expect(screen.queryByRole('button')).not.toBeInTheDocument();
  });

  it('senza progetti con il tutoraggio e senza tutoraggio: nessuna sezione', () => {
    render({ startProjects: [], startable: false });
    expect(screen.queryByRole('heading', { name: 'Tutoraggio' })).not.toBeInTheDocument();
  });

  it('un solo progetto: conferma e avvio con il codice fiscale', async () => {
    vi.mocked(startTutoring).mockResolvedValue({ id: 'TU1', beneficiaryId: 'B1' });
    const user = userEvent.setup();
    render({ startProjects: [GOL], startable: true });

    expect(screen.getByText('Non è in tutoraggio.')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio di Mario Rossi' }));
    const dialog = await screen.findByRole('dialog', { name: 'Avvia il tutoraggio di Mario Rossi' });
    expect(dialog).toHaveTextContent('Nel progetto GOL.');
    await expectNoAxeViolations();
    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio' }));

    expect(startTutoring).toHaveBeenCalledWith({ fiscalCode: CODE, projectId: 'P1' });
    expect(await screen.findByText('Tutoraggio avviato: ora segui tu Mario Rossi.')).toHaveFocus();
  });

  it('più progetti: si sceglie il progetto, e l’avviso del server resta nel dialogo', async () => {
    vi.mocked(startTutoring).mockRejectedValue(conflict('In tutoraggio con Lucia Verdi'));
    const user = userEvent.setup();
    render({ startProjects: [GOL, POLIS], startable: true });

    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio di Mario Rossi' }));
    await screen.findByRole('dialog');
    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio' }));
    expect(screen.getByRole('alert')).toHaveTextContent('Scegli il progetto');
    expect(startTutoring).not.toHaveBeenCalled();

    await user.click(screen.getByRole('radio', { name: 'POLIS' }));
    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio' }));
    expect(startTutoring).toHaveBeenCalledWith({ fiscalCode: CODE, projectId: 'P2' });
    expect(await screen.findByRole('alert')).toHaveTextContent('In tutoraggio con Lucia Verdi');
    expect(screen.getByRole('group', { name: 'Progetto del tutoraggio' })).toBeInTheDocument();
    await expectNoAxeViolations();
  });
});
