import { fireEvent, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import type { BeneficiaryTutoring } from '@/config/api/beneficiaryApi';
import { closeTutoring, fetchTutoringDiary, startTutoring } from '@/config/api/tutoringApi';
import { BeneficiaryTutoringSection } from '@/organisms/BeneficiaryTutoringSection/BeneficiaryTutoringSection';
import { todayIso } from '@/lib/isoDate';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

vi.mock('@/config/api/tutoringApi', () => ({
  startTutoring: vi.fn(),
  closeTutoring: vi.fn(),
  fetchTutoringDiary: vi.fn(),
}));

const GOL = { id: 'P1', code: 'GOL', name: 'GOL' };
const POLIS = { id: 'P2', code: 'POLIS', name: 'POLIS' };
const CODE = 'RSSMRA95A01D612X';

type Options = { fiscalCode?: string; editable?: boolean; beneficiaryId?: string };

const render = (tutoring: BeneficiaryTutoring, options: Options = { fiscalCode: CODE }) =>
  renderWithProviders(
    <main>
      <h1>Mario Rossi</h1>
      <BeneficiaryTutoringSection
        beneficiaryId={options.beneficiaryId}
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
    vi.mocked(closeTutoring).mockReset();
    vi.mocked(fetchTutoringDiary).mockResolvedValue({
      tutoringId: 'TU1',
      tutorName: 'Mario Bianchi',
      notesVisible: true,
      editable: true,
      meetings: [],
      types: [],
    });
  });

  it('tutoraggio mio in corso: progetto e data, nessun pulsante', async () => {
    render({
      open: { projectName: 'GOL', tutorName: 'Mario Bianchi', startedAt: '2026-12-02', mine: true },
      startProjects: [GOL],
      startable: false,
      closable: false,
      history: [],
    });

    expect(screen.getByRole('heading', { level: 2, name: 'Tutoraggio' })).toBeInTheDocument();
    expect(screen.getByText('Lo segui tu, nel progetto GOL, dal 2 dicembre 2026.')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /Avvia il tutoraggio/ })).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('in tutoraggio con un collega dello stesso progetto, o solo il progetto se è un altro', () => {
    const { unmount } = render({
      open: { projectName: 'GOL', tutorName: 'Lucia Verdi', startedAt: '2026-12-01', mine: false },
      startProjects: [],
      startable: false,
      closable: false,
      history: [],
    });
    expect(
      screen.getByText('In tutoraggio con Lucia Verdi, nel progetto GOL, dal 1 dicembre 2026.'),
    ).toBeInTheDocument();
    unmount();

    render({
      open: { projectName: 'POLIS', mine: false },
      startProjects: [GOL],
      startable: false,
      closable: false,
      history: [],
    });
    expect(screen.getByText('In tutoraggio nel progetto POLIS.')).toBeInTheDocument();
  });

  it('segnalazione aperta: chi la segue, oppure il solo progetto', () => {
    const { unmount } = render({
      openTicket: { projectName: 'GOL', tutorName: 'Lucia Verdi', mine: false },
      startProjects: [GOL],
      startable: false,
      closable: false,
      history: [],
    });
    expect(
      screen.getByText('Ha una segnalazione aperta con Lucia Verdi, nel progetto GOL.'),
    ).toBeInTheDocument();
    unmount();

    render({
      openTicket: { projectName: 'POLIS', mine: false },
      startProjects: [GOL],
      startable: false,
      closable: false,
      history: [],
    });
    expect(screen.getByText('Ha una segnalazione aperta nel progetto POLIS.')).toBeInTheDocument();
  });

  it('senza codice fiscale: serve il codice, da inserire con «Modifica»', () => {
    render(
      { startProjects: [GOL], startable: false, closable: false, history: [] },
      { fiscalCode: undefined, editable: true },
    );
    expect(
      screen.getByText('Per avviare il tutoraggio serve il codice fiscale: inseriscilo con «Modifica».'),
    ).toBeInTheDocument();
    expect(screen.queryByRole('button')).not.toBeInTheDocument();
  });

  it('senza progetti con il tutoraggio e senza tutoraggio: nessuna sezione', () => {
    render({ startProjects: [], startable: false, closable: false, history: [] });
    expect(screen.queryByRole('heading', { name: 'Tutoraggio' })).not.toBeInTheDocument();
  });

  it('un solo progetto: conferma e avvio con il codice fiscale', async () => {
    vi.mocked(startTutoring).mockResolvedValue({ id: 'TU1', beneficiaryId: 'B1' });
    const user = userEvent.setup();
    render({ startProjects: [GOL], startable: true, closable: false, history: [] });

    expect(screen.getByText('Non è in tutoraggio.')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio di Mario Rossi' }));
    const dialog = await screen.findByRole('dialog', { name: 'Avvia il tutoraggio di Mario Rossi' });
    expect(dialog).toHaveTextContent('Nel progetto GOL.');
    await expectNoAxeViolations();
    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio' }));

    expect(startTutoring).toHaveBeenCalledWith({ fiscalCode: CODE, projectId: 'P1', startDate: todayIso() });
    expect(await screen.findByText('Tutoraggio avviato: ora segui tu Mario Rossi.')).toHaveFocus();
  });

  it('più progetti: si sceglie il progetto, e l’avviso del server resta nel dialogo', async () => {
    vi.mocked(startTutoring).mockRejectedValue(conflict('In tutoraggio con Lucia Verdi'));
    const user = userEvent.setup();
    render({ startProjects: [GOL, POLIS], startable: true, closable: false, history: [] });

    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio di Mario Rossi' }));
    await screen.findByRole('dialog');
    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio' }));
    expect(screen.getByRole('alert')).toHaveTextContent('Scegli il progetto');
    expect(startTutoring).not.toHaveBeenCalled();

    await user.click(screen.getByRole('radio', { name: 'POLIS' }));
    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio' }));
    expect(startTutoring).toHaveBeenCalledWith({ fiscalCode: CODE, projectId: 'P2', startDate: todayIso() });
    expect(await screen.findByRole('alert')).toHaveTextContent('In tutoraggio con Lucia Verdi');
    expect(screen.getByRole('group', { name: 'Progetto del tutoraggio' })).toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('chiusura del tutoraggio: esito obbligatorio, poi l’esito con il focus (US-1405)', async () => {
    vi.mocked(closeTutoring).mockResolvedValue();
    const user = userEvent.setup();
    render({
      open: {
        projectName: 'GOL',
        tutorName: 'Mario Bianchi',
        startedAt: '2026-12-02',
        mine: true,
        id: 'TU1',
      },
      startProjects: [GOL],
      startable: false,
      closable: true,
      history: [],
    });

    expect(
      await screen.findByRole('heading', { level: 3, name: 'Diario degli incontri' }),
    ).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Chiudi il tutoraggio di Mario Rossi' }));
    const dialog = await screen.findByRole('dialog', { name: 'Chiudi il tutoraggio di Mario Rossi' });
    expect(screen.getByRole('group', { name: 'Esito' })).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Chiudi il tutoraggio' }));
    expect(screen.getByRole('alert')).toHaveTextContent('Scegli l’esito');
    expect(closeTutoring).not.toHaveBeenCalled();
    await expectNoAxeViolations();

    await user.click(screen.getByRole('radio', { name: 'Inserito al lavoro' }));
    await user.click(screen.getByRole('button', { name: 'Chiudi il tutoraggio' }));

    expect(closeTutoring).toHaveBeenCalledWith('TU1', { outcome: 'EMPLOYED', closeDate: todayIso() });
    expect(await screen.findByText('Tutoraggio chiuso con l’esito «Inserito al lavoro».')).toHaveFocus();
    expect(dialog).not.toBeInTheDocument();
  });

  it('senza il diritto di chiudere, nessun pulsante', () => {
    render({
      open: { projectName: 'GOL', tutorName: 'Lucia Verdi', startedAt: '2026-12-01', mine: false },
      startProjects: [GOL],
      startable: false,
      closable: false,
      history: [],
    });
    expect(screen.queryByRole('button', { name: /Chiudi il tutoraggio/ })).not.toBeInTheDocument();
  });

  it('tutoraggi precedenti: progetto, Tutor, date ed esito; gli incontri a richiesta, in sola lettura (US-1406)', async () => {
    vi.mocked(fetchTutoringDiary).mockImplementation(async (id) => ({
      tutoringId: id,
      tutorName: id === 'TU0' ? 'Lucia Verdi' : 'Mario Rossi',
      notesVisible: id !== 'TU0',
      editable: id !== 'TU0',
      meetings:
        id === 'TU0'
          ? [{ id: 'M1', date: '2026-10-01', type: { id: 'MT0', code: 'PREGRESSO', name: 'Pregresso' } }]
          : [],
      types: [],
    }));
    const user = userEvent.setup();
    // con il diario del tutoraggio in corso: due diari nella pagina, con nomi diversi
    render({
      open: {
        projectName: 'GOL',
        tutorName: 'Mario Rossi',
        startedAt: '2026-12-02',
        mine: true,
        id: 'TU1',
      },
      startProjects: [GOL],
      startable: false,
      closable: false,
      history: [
        {
          id: 'TU0',
          projectName: 'POLIS',
          tutorName: 'Lucia Verdi',
          startedAt: '2026-09-20',
          closedAt: '2026-11-15',
          outcome: 'DROPPED_OUT',
        },
      ],
    });

    expect(screen.getByRole('heading', { level: 3, name: 'Tutoraggi precedenti' })).toBeInTheDocument();
    expect(screen.getByText('POLIS')).toBeInTheDocument();
    expect(
      screen.getByText('Con Lucia Verdi, dal 20 settembre 2026 al 15 novembre 2026. Esito: Abbandono.'),
    ).toBeInTheDocument();
    const toggle = screen.getByRole('button', {
      name: 'Mostra gli incontri del tutoraggio in POLIS dal 20 settembre 2026',
    });
    expect(toggle).toHaveAttribute('aria-expanded', 'false');
    await user.click(toggle);

    expect(await screen.findByText('1 ottobre 2026: Pregresso')).toBeInTheDocument();
    expect(fetchTutoringDiary).toHaveBeenCalledWith('TU0');
    expect(screen.getByRole('heading', { level: 4, name: 'Diario degli incontri' })).toBeInTheDocument();
    expect(
      screen.getByRole('region', {
        name: 'Diario degli incontri del tutoraggio in POLIS dal 20 settembre 2026',
      }),
    ).toBeInTheDocument();
    // il diario del tutoraggio chiuso: in sola lettura, nessun pulsante
    const closedDiary = screen.getByRole('region', {
      name: 'Diario degli incontri del tutoraggio in POLIS dal 20 settembre 2026',
    });
    expect(within(closedDiary).queryByRole('button')).not.toBeInTheDocument();
    expect(
      screen.getByRole('button', {
        name: 'Nascondi gli incontri del tutoraggio in POLIS dal 20 settembre 2026',
      }),
    ).toHaveAttribute('aria-expanded', 'true');
    await expectNoAxeViolations();
  });

  it('Call Center: lo storico senza incontri, anche senza progetti con il tutoraggio', () => {
    render({
      startProjects: [],
      startable: false,
      closable: false,
      history: [
        {
          projectName: 'GOL',
          tutorName: 'Mario Bianchi',
          startedAt: '2026-09-20',
          closedAt: '2026-11-15',
          outcome: 'EMPLOYED',
        },
      ],
    });

    expect(screen.getByText('Non è in tutoraggio.')).toBeInTheDocument();
    expect(
      screen.getByText(
        'Con Mario Bianchi, dal 20 settembre 2026 al 15 novembre 2026. Esito: Inserito al lavoro.',
      ),
    ).toBeInTheDocument();
    expect(screen.queryByRole('button')).not.toBeInTheDocument();
  });

  it('la data di avvio: proposta a oggi, mai futura (PO, 03/12)', async () => {
    const user = userEvent.setup();
    render({ startProjects: [GOL], startable: true, closable: false, history: [] });

    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio di Mario Rossi' }));
    const date = await screen.findByLabelText('Data di avvio');
    expect(date).toHaveValue(todayIso());
    fireEvent.change(date, { target: { value: '2999-01-01' } });
    await user.click(screen.getByRole('button', { name: 'Avvia il tutoraggio' }));

    expect(screen.getByRole('alert')).toHaveTextContent('La data di avvio non può essere futura');
    expect(date).toHaveAttribute('aria-invalid', 'true');
    expect(startTutoring).not.toHaveBeenCalled();
  });

  it('la data di chiusura: non prima dell’avvio (PO, 03/12)', async () => {
    const user = userEvent.setup();
    render({
      open: {
        projectName: 'GOL',
        tutorName: 'Mario Bianchi',
        startedAt: '2026-12-02',
        mine: true,
        id: 'TU1',
      },
      startProjects: [GOL],
      startable: false,
      closable: true,
      history: [],
    });

    await user.click(screen.getByRole('button', { name: 'Chiudi il tutoraggio di Mario Rossi' }));
    await user.click(await screen.findByRole('radio', { name: 'Concluso' }));
    const date = screen.getByLabelText('Data di chiusura');
    fireEvent.change(date, { target: { value: '2026-11-30' } });
    await user.click(screen.getByRole('button', { name: 'Chiudi il tutoraggio' }));

    expect(screen.getByRole('alert')).toHaveTextContent(
      'La data di chiusura non può essere prima dell’avvio (02/12/2026)',
    );
    expect(date).toHaveAttribute('aria-invalid', 'true');
    expect(closeTutoring).not.toHaveBeenCalled();
    await expectNoAxeViolations();
  });
});

describe('<BeneficiaryTutoringSection> segnalazione collegata (US-1407)', () => {
  beforeEach(() => {
    vi.mocked(fetchTutoringDiary).mockResolvedValue({
      tutoringId: 'TU1',
      tutorName: 'Mario Bianchi',
      notesVisible: true,
      editable: true,
      meetings: [],
      types: [],
    });
  });

  it('dal tutoraggio aperto «Inserisci una segnalazione» nel suo progetto, con il beneficiario', async () => {
    render(
      {
        open: {
          projectName: 'GOL',
          tutorName: 'Mario Bianchi',
          startedAt: '2026-12-02',
          mine: true,
          id: 'TU1',
          tickets: [],
        },
        startProjects: [GOL],
        startable: false,
        closable: true,
        history: [],
        ticketProjectId: 'P1',
      },
      { fiscalCode: CODE, beneficiaryId: 'B1' },
    );

    expect(screen.getByRole('link', { name: 'Inserisci una segnalazione per Mario Rossi' })).toHaveAttribute(
      'href',
      '/segnalazioni/nuova?beneficiario=B1&progetto=P1',
    );
    expect(screen.queryByText('Segnalazione collegata')).not.toBeInTheDocument();
    expect(await screen.findByRole('heading', { name: 'Diario degli incontri' })).toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('le segnalazioni collegate si aprono dal numero, anche nei tutoraggi precedenti (Q16)', async () => {
    render(
      {
        open: {
          projectName: 'GOL',
          tutorName: 'Mario Bianchi',
          startedAt: '2026-12-02',
          mine: false,
          tickets: [{ id: 'T12', number: 12, status: 'NUOVA' }],
        },
        startProjects: [],
        startable: false,
        closable: false,
        history: [
          {
            projectName: 'POLIS',
            tutorName: 'Lucia Verdi',
            startedAt: '2026-09-01',
            closedAt: '2026-10-31',
            outcome: 'CONCLUDED',
            tickets: [
              { id: 'T7', number: 7, status: 'FORM_RESTITUZIONE' },
              { id: 'T9', number: 9, status: 'IN_TIROCINIO' },
            ],
          },
        ],
      },
      { fiscalCode: CODE, beneficiaryId: 'B1' },
    );

    expect(screen.getByText('Segnalazione collegata')).toBeInTheDocument();
    expect(screen.getByText('Segnalazioni collegate')).toBeInTheDocument();
    const open = screen.getByRole('link', { name: 'Segnalazione n. 12' });
    expect(open).toHaveAttribute('href', '/segnalazioni/T12');
    expect(open.closest('li')).toHaveTextContent('Segnalazione n. 12 (Nuova)');
    expect(screen.getByRole('link', { name: 'Segnalazione n. 7' }).closest('li')).toHaveTextContent(
      'Segnalazione n. 7 (Report di restituzione)',
    );
    expect(screen.getByRole('link', { name: 'Segnalazione n. 9' })).toHaveAttribute(
      'href',
      '/segnalazioni/T9',
    );
    // non è il Tutor del tutoraggio: niente invio
    expect(screen.queryByRole('link', { name: /Inserisci una segnalazione/ })).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('nella ricerca per codice fiscale né segnalazioni né invio', () => {
    renderWithProviders(
      <main>
        <h1>Ricerca</h1>
        <BeneficiaryTutoringSection
          beneficiaryId="B1"
          name="Mario Rossi"
          fiscalCode={CODE}
          diary={false}
          tutoring={{
            open: {
              projectName: 'GOL',
              startedAt: '2026-12-02',
              mine: true,
              tickets: [{ id: 'T12', number: 12, status: 'NUOVA' }],
            },
            startProjects: [GOL],
            startable: false,
            closable: false,
            history: [],
            ticketProjectId: 'P1',
          }}
        />
      </main>,
    );

    expect(screen.queryByRole('link')).not.toBeInTheDocument();
  });
});
