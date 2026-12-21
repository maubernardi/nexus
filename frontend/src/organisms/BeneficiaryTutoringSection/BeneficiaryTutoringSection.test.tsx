import { fireEvent, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import type { BeneficiaryTutoring } from '@/config/api/beneficiaryApi';
import { fetchCareAgencies } from '@/config/api/referenceApi';
import {
  closeTutoring,
  fetchTransferTargets,
  fetchTutoringDiary,
  startTutoring,
  transferTutoring,
} from '@/config/api/tutoringApi';
import { BeneficiaryTutoringSection } from '@/organisms/BeneficiaryTutoringSection/BeneficiaryTutoringSection';
import { todayIso } from '@/lib/isoDate';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

vi.mock('@/config/api/referenceApi', async (importOriginal) => ({
  ...(await importOriginal<object>()),
  fetchCareAgencies: vi.fn(),
}));

vi.mock('@/config/api/tutoringApi', () => ({
  startTutoring: vi.fn(),
  closeTutoring: vi.fn(),
  fetchTutoringDiary: vi.fn(),
  fetchTransferTargets: vi.fn(),
  transferTutoring: vi.fn(),
}));

const GOL = { id: 'P1', code: 'GOL', name: 'GOL' };
const POLIS = { id: 'P2', code: 'POLIS', name: 'POLIS' };
const CODE = 'RSSMRA95A01D612X';

type Options = { fiscalCode?: string; beneficiaryId?: string };

/** Senza «careAgencyMissing» l'ente c'è già nella scheda. */
const render = (
  given: Omit<BeneficiaryTutoring, 'careAgencyMissing'> & { careAgencyMissing?: boolean },
  options: Options = { fiscalCode: CODE },
) => {
  const tutoring: BeneficiaryTutoring = { careAgencyMissing: false, ...given };
  return renderWithProviders(
    <main>
      <h1>Mario Rossi</h1>
      <BeneficiaryTutoringSection
        beneficiaryId={options.beneficiaryId}
        name="Mario Rossi"
        fiscalCode={options.fiscalCode}
        tutoring={tutoring}
      />
    </main>,
  );
};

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
      open: {
        projectName: 'GOL',
        tutorName: 'Mario Bianchi',
        startedAt: '2026-12-02',
        mine: true,
        diary: true,
      },
      startProjects: [GOL],
      startable: false,
      closable: false,
      history: [],
    });

    expect(screen.getByRole('heading', { level: 2, name: 'Presa in carico' })).toBeInTheDocument();
    expect(
      screen.getByText('Lo hai in carico tu, nel progetto GOL, dal 2 dicembre 2026.'),
    ).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /Prendi in carico/ })).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('in tutoraggio con un collega dello stesso progetto, o solo il progetto se è un altro', () => {
    const { unmount } = render({
      open: {
        projectName: 'GOL',
        tutorName: 'Lucia Verdi',
        startedAt: '2026-12-01',
        mine: false,
        diary: true,
      },
      startProjects: [],
      startable: false,
      closable: false,
      history: [],
    });
    expect(
      screen.getByText('In carico a Lucia Verdi, nel progetto GOL, dal 1 dicembre 2026.'),
    ).toBeInTheDocument();
    unmount();

    render({
      open: { projectName: 'POLIS', mine: false, diary: true },
      startProjects: [GOL],
      startable: false,
      closable: false,
      history: [],
    });
    expect(screen.getByText('In carico nel progetto POLIS.')).toBeInTheDocument();
  });

  it('segnalazione aperta: chi la segue, oppure il solo progetto', () => {
    const { unmount } = render({
      openTicket: { projectName: 'GOL', tutorName: 'Lucia Verdi', mine: false, diary: true },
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
      openTicket: { projectName: 'POLIS', mine: false, diary: true },
      startProjects: [GOL],
      startable: false,
      closable: false,
      history: [],
    });
    expect(screen.getByText('Ha una segnalazione aperta nel progetto POLIS.')).toBeInTheDocument();
  });

  it('scheda senza codice fiscale: si scrive nella finestra ed entra nella scheda (US-208)', async () => {
    vi.mocked(startTutoring).mockResolvedValue({ id: 'TU1', beneficiaryId: 'B1' });
    const user = userEvent.setup();
    render(
      { startProjects: [GOL], startable: true, closable: false, history: [] },
      { fiscalCode: undefined, beneficiaryId: 'B1' },
    );
    expect(screen.getByText('Non è preso in carico.')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Prendi in carico Mario Rossi' }));
    await screen.findByRole('dialog', { name: 'Prendi in carico Mario Rossi' });
    const code = screen.getByRole('textbox', { name: 'Codice fiscale' });
    expect(code).toHaveAccessibleDescription(
      'La scheda non ha il codice fiscale: scrivilo qui, entra nella scheda con la presa in carico.',
    );
    await user.click(screen.getByRole('button', { name: 'Prendi in carico' }));
    expect(screen.getByRole('alert')).toHaveTextContent('Scrivi il codice fiscale');
    expect(code).toHaveAttribute('aria-invalid', 'true');
    await user.type(code, 'RSSMRA85T10A562T');
    await user.click(screen.getByRole('button', { name: 'Prendi in carico' }));
    expect(screen.getByRole('alert')).toHaveTextContent(
      'Codice fiscale non valido: controlla i 16 caratteri',
    );
    expect(startTutoring).not.toHaveBeenCalled();
    await expectNoAxeViolations();

    await user.clear(code);
    await user.type(code, 'rssmra85t10a562s ');
    await user.click(screen.getByRole('button', { name: 'Prendi in carico' }));
    expect(startTutoring).toHaveBeenCalledWith({
      fiscalCode: 'RSSMRA85T10A562S',
      beneficiaryId: 'B1',
      projectId: 'P1',
      startDate: todayIso(),
    });
  });

  it('dalla scheda con il codice fiscale: si manda anche il beneficiario (US-208)', async () => {
    vi.mocked(startTutoring).mockResolvedValue({ id: 'TU1', beneficiaryId: 'B1' });
    const user = userEvent.setup();
    render(
      { startProjects: [GOL], startable: true, closable: false, history: [] },
      { fiscalCode: CODE, beneficiaryId: 'B1' },
    );

    await user.click(screen.getByRole('button', { name: 'Prendi in carico Mario Rossi' }));
    await screen.findByRole('dialog', { name: 'Prendi in carico Mario Rossi' });
    expect(screen.queryByRole('textbox', { name: 'Codice fiscale' })).not.toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Prendi in carico' }));
    expect(startTutoring).toHaveBeenCalledWith({
      fiscalCode: CODE,
      beneficiaryId: 'B1',
      projectId: 'P1',
      startDate: todayIso(),
    });
  });

  it('senza progetti con il tutoraggio e senza tutoraggio: nessuna sezione', () => {
    render({ startProjects: [], startable: false, closable: false, history: [] });
    expect(screen.queryByRole('heading', { name: 'Presa in carico' })).not.toBeInTheDocument();
  });

  it('un solo progetto: conferma e avvio con il codice fiscale', async () => {
    vi.mocked(startTutoring).mockResolvedValue({ id: 'TU1', beneficiaryId: 'B1' });
    const user = userEvent.setup();
    render({ startProjects: [GOL], startable: true, closable: false, history: [] });

    expect(screen.getByText('Non è preso in carico.')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Prendi in carico Mario Rossi' }));
    const dialog = await screen.findByRole('dialog', { name: 'Prendi in carico Mario Rossi' });
    expect(dialog).toHaveTextContent('Nel progetto GOL.');
    await expectNoAxeViolations();
    await user.click(screen.getByRole('button', { name: 'Prendi in carico' }));

    expect(startTutoring).toHaveBeenCalledWith({ fiscalCode: CODE, projectId: 'P1', startDate: todayIso() });
    expect(await screen.findByText('Preso in carico: ora segui tu Mario Rossi.')).toHaveFocus();
  });

  it('senza ente nella scheda: si sceglie con la presa in carico (PO, 10/12)', async () => {
    vi.mocked(fetchCareAgencies).mockResolvedValue([
      { id: 'E1', code: 'COMUNE_FI', name: 'Comune di Firenze' },
    ]);
    vi.mocked(startTutoring).mockResolvedValue({ id: 'TU1', beneficiaryId: 'B1' });
    const user = userEvent.setup();
    render({ startProjects: [GOL], startable: true, closable: false, history: [], careAgencyMissing: true });

    await user.click(screen.getByRole('button', { name: 'Prendi in carico Mario Rossi' }));
    await screen.findByRole('dialog', { name: 'Prendi in carico Mario Rossi' });
    const agency = screen.getByRole('combobox', { name: 'Ente che lo ha in carico' });
    expect(agency).toHaveAccessibleDescription('Nella scheda non c’è: serve per prenderlo in carico.');
    await user.click(screen.getByRole('button', { name: 'Prendi in carico' }));
    expect(screen.getByRole('alert')).toHaveTextContent('Scegli l’ente che lo ha in carico');
    expect(agency).toHaveAttribute('aria-invalid', 'true');
    expect(startTutoring).not.toHaveBeenCalled();

    await user.selectOptions(agency, await screen.findByRole('option', { name: 'Comune di Firenze' }));
    await expectNoAxeViolations();
    await user.click(screen.getByRole('button', { name: 'Prendi in carico' }));
    expect(startTutoring).toHaveBeenCalledWith({
      fiscalCode: CODE,
      projectId: 'P1',
      startDate: todayIso(),
      careAgencyId: 'E1',
    });
  });

  it('presa in carico senza il tutoraggio: niente diario, né ora né nello storico (US-1413)', async () => {
    render({
      open: {
        projectName: 'POLIS',
        tutorName: 'Mario Bianchi',
        startedAt: '2026-12-02',
        mine: true,
        id: 'TU1',
        diary: false,
      },
      startProjects: [GOL],
      startable: false,
      closable: true,
      history: [
        {
          id: 'TU0',
          projectName: 'POLIS',
          tutorName: 'Lucia Verdi',
          startedAt: '2026-10-01',
          closedAt: '2026-11-01',
          outcome: 'CONCLUDED',
          diary: false,
        },
      ],
    });

    expect(
      screen.getByText('Lo hai in carico tu, nel progetto POLIS, dal 2 dicembre 2026.'),
    ).toBeInTheDocument();
    expect(
      screen.getByRole('button', { name: 'Chiudi la presa in carico di Mario Rossi' }),
    ).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Diario degli incontri' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /Mostra gli incontri/ })).not.toBeInTheDocument();
    expect(fetchTutoringDiary).not.toHaveBeenCalled();
    await expectNoAxeViolations();
  });

  it('più progetti: si sceglie il progetto, e l’avviso del server resta nel dialogo', async () => {
    vi.mocked(startTutoring).mockRejectedValue(conflict('In carico a Lucia Verdi'));
    const user = userEvent.setup();
    render({ startProjects: [GOL, POLIS], startable: true, closable: false, history: [] });

    await user.click(screen.getByRole('button', { name: 'Prendi in carico Mario Rossi' }));
    await screen.findByRole('dialog');
    await user.click(screen.getByRole('button', { name: 'Prendi in carico' }));
    expect(screen.getByRole('alert')).toHaveTextContent('Scegli il progetto');
    expect(startTutoring).not.toHaveBeenCalled();

    await user.click(screen.getByRole('radio', { name: 'POLIS' }));
    await user.click(screen.getByRole('button', { name: 'Prendi in carico' }));
    expect(startTutoring).toHaveBeenCalledWith({ fiscalCode: CODE, projectId: 'P2', startDate: todayIso() });
    expect(await screen.findByRole('alert')).toHaveTextContent('In carico a Lucia Verdi');
    expect(screen.getByRole('group', { name: 'Progetto della presa in carico' })).toBeInTheDocument();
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
        diary: true,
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
    await user.click(screen.getByRole('button', { name: 'Chiudi la presa in carico di Mario Rossi' }));
    const dialog = await screen.findByRole('dialog', { name: 'Chiudi la presa in carico di Mario Rossi' });
    expect(screen.getByRole('group', { name: 'Esito' })).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Chiudi la presa in carico' }));
    expect(screen.getByRole('alert')).toHaveTextContent('Scegli l’esito');
    expect(closeTutoring).not.toHaveBeenCalled();
    await expectNoAxeViolations();

    await user.click(screen.getByRole('radio', { name: 'Inserito al lavoro' }));
    await user.click(screen.getByRole('button', { name: 'Chiudi la presa in carico' }));

    expect(closeTutoring).toHaveBeenCalledWith('TU1', {
      outcome: 'EMPLOYED',
      closeDate: todayIso(),
    });
    expect(await screen.findByText('Presa in carico chiusa con l’esito «Inserito al lavoro».')).toHaveFocus();
    expect(dialog).not.toBeInTheDocument();
  });

  it('senza il diritto di chiudere, nessun pulsante', () => {
    render({
      open: {
        projectName: 'GOL',
        tutorName: 'Lucia Verdi',
        startedAt: '2026-12-01',
        mine: false,
        diary: true,
      },
      startProjects: [GOL],
      startable: false,
      closable: false,
      history: [],
    });
    expect(screen.queryByRole('button', { name: /Chiudi la presa in carico/ })).not.toBeInTheDocument();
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
        diary: true,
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
          diary: true,
        },
      ],
    });

    expect(screen.getByRole('heading', { level: 3, name: 'Prese in carico precedenti' })).toBeInTheDocument();
    expect(screen.getByText('POLIS')).toBeInTheDocument();
    expect(
      screen.getByText('Con Lucia Verdi, dal 20 settembre 2026 al 15 novembre 2026. Esito: Abbandono.'),
    ).toBeInTheDocument();
    const toggle = screen.getByRole('button', {
      name: 'Mostra gli incontri della presa in carico in POLIS dal 20 settembre 2026',
    });
    expect(toggle).toHaveAttribute('aria-expanded', 'false');
    await user.click(toggle);

    expect(await screen.findByText('1 ottobre 2026: Pregresso')).toBeInTheDocument();
    expect(fetchTutoringDiary).toHaveBeenCalledWith('TU0');
    expect(screen.getByRole('heading', { level: 4, name: 'Diario degli incontri' })).toBeInTheDocument();
    expect(
      screen.getByRole('region', {
        name: 'Diario degli incontri della presa in carico in POLIS dal 20 settembre 2026',
      }),
    ).toBeInTheDocument();
    // il diario del tutoraggio chiuso: in sola lettura, nessun pulsante
    const closedDiary = screen.getByRole('region', {
      name: 'Diario degli incontri della presa in carico in POLIS dal 20 settembre 2026',
    });
    expect(within(closedDiary).queryByRole('button')).not.toBeInTheDocument();
    expect(
      screen.getByRole('button', {
        name: 'Nascondi gli incontri della presa in carico in POLIS dal 20 settembre 2026',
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
          diary: true,
        },
      ],
    });

    expect(screen.getByText('Non è preso in carico.')).toBeInTheDocument();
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

    await user.click(screen.getByRole('button', { name: 'Prendi in carico Mario Rossi' }));
    const date = await screen.findByLabelText('Data di avvio');
    expect(date).toHaveValue(todayIso());
    fireEvent.change(date, { target: { value: '2999-01-01' } });
    await user.click(screen.getByRole('button', { name: 'Prendi in carico' }));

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
        diary: true,
        id: 'TU1',
      },
      startProjects: [GOL],
      startable: false,
      closable: true,
      history: [],
    });

    await user.click(screen.getByRole('button', { name: 'Chiudi la presa in carico di Mario Rossi' }));
    await user.click(await screen.findByRole('radio', { name: 'Concluso' }));
    const date = screen.getByLabelText('Data di chiusura');
    fireEvent.change(date, { target: { value: '2026-11-30' } });
    await user.click(screen.getByRole('button', { name: 'Chiudi la presa in carico' }));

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

  it('dalla presa in carico aperta «Inserisci una segnalazione», con il beneficiario (US-1414)', async () => {
    render(
      {
        open: {
          projectName: 'GOL',
          tutorName: 'Mario Bianchi',
          startedAt: '2026-12-02',
          mine: true,
          diary: true,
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
      '/segnalazioni/nuova?beneficiario=B1',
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
          diary: true,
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
            diary: true,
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
              diary: true,
              tickets: [{ id: 'T12', number: 12, status: 'NUOVA' }],
            },
            startProjects: [GOL],
            startable: false,
            closable: false,
            // lo spostamento si fa solo dalla scheda (US-1409)
            transferableId: 'TU1',
            history: [],
            careAgencyMissing: false,
            ticketProjectId: 'P1',
          }}
        />
      </main>,
    );

    expect(screen.queryByRole('link')).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /Sposta a un altro Tutor/ })).not.toBeInTheDocument();
  });
});

describe('<BeneficiaryTutoringSection> spostamento a un altro Tutor (US-1409)', () => {
  // l'ADMIN non vede il diario: senza «id», la presa in carico da spostare arriva in «transferableId»
  const OPEN = {
    projectName: 'GOL',
    tutorName: 'Mario Bianchi',
    startedAt: '2026-12-02',
    mine: false,
    diary: true,
  };

  const badRequest = (field: string, message: string): AxiosError =>
    new AxiosError('Bad Request', 'ERR_BAD_REQUEST', undefined, undefined, {
      status: 400,
      statusText: 'Bad Request',
      headers: {},
      config: { headers: new AxiosHeaders() },
      data: { status: 400, message: 'Dati non validi', fieldErrors: [{ field, message }] },
    });

  beforeEach(() => {
    vi.mocked(transferTutoring).mockReset();
    vi.mocked(fetchTransferTargets).mockResolvedValue([
      { id: 'U3', name: 'Paolo Bianchi' },
      { id: 'U2', name: 'Lucia Verdi' },
    ]);
    vi.mocked(fetchTutoringDiary).mockResolvedValue({
      tutoringId: 'TU1',
      tutorName: 'Mario Bianchi',
      notesVisible: true,
      editable: false,
      meetings: [],
      types: [],
    });
  });

  it('il Tutor si sceglie, la data è oggi; poi l’esito con il focus', async () => {
    vi.mocked(transferTutoring).mockResolvedValue();
    const user = userEvent.setup();
    render({
      open: OPEN,
      startProjects: [],
      startable: false,
      closable: true,
      transferableId: 'TU1',
      history: [],
    });

    await user.click(
      screen.getByRole('button', { name: 'Sposta a un altro Tutor la presa in carico di Mario Rossi' }),
    );
    const dialog = await screen.findByRole('dialog', {
      name: 'Sposta a un altro Tutor la presa in carico di Mario Rossi',
    });
    expect(within(dialog).getByLabelText('Data dello spostamento')).toHaveValue(todayIso());
    expect(await within(dialog).findByRole('option', { name: 'Paolo Bianchi' })).toBeInTheDocument();
    await user.click(within(dialog).getByRole('button', { name: 'Sposta la presa in carico' }));
    expect(within(dialog).getByRole('alert')).toHaveTextContent('Scegli il Tutor');
    expect(within(dialog).getByLabelText('Nuovo Tutor')).toHaveAttribute('aria-invalid', 'true');
    expect(transferTutoring).not.toHaveBeenCalled();
    await expectNoAxeViolations();

    await user.selectOptions(within(dialog).getByLabelText('Nuovo Tutor'), 'Paolo Bianchi');
    await user.click(within(dialog).getByRole('button', { name: 'Sposta la presa in carico' }));

    expect(fetchTransferTargets).toHaveBeenCalledWith('TU1');
    expect(transferTutoring).toHaveBeenCalledWith('TU1', { tutorId: 'U3', transferDate: todayIso() });
    expect(await screen.findByText(/^Presa in carico spostata a Paolo Bianchi dal /)).toHaveFocus();
    expect(dialog).not.toBeInTheDocument();
  });

  it('l’errore del server resta nella finestra, sul campo giusto', async () => {
    vi.mocked(transferTutoring).mockRejectedValue(
      badRequest(
        'transferDate',
        'La data dello spostamento non può essere prima dell’ultimo incontro (10/12/2026)',
      ),
    );
    const user = userEvent.setup();
    render({
      open: OPEN,
      startProjects: [],
      startable: false,
      closable: false,
      transferableId: 'TU1',
      history: [],
    });

    await user.click(screen.getByRole('button', { name: /Sposta a un altro Tutor/ }));
    const dialog = await screen.findByRole('dialog');
    await within(dialog).findByRole('option', { name: 'Lucia Verdi' });
    await user.selectOptions(within(dialog).getByLabelText('Nuovo Tutor'), 'Lucia Verdi');
    await user.click(within(dialog).getByRole('button', { name: 'Sposta la presa in carico' }));

    expect(await within(dialog).findByRole('alert')).toHaveTextContent(
      'La data dello spostamento non può essere prima dell’ultimo incontro (10/12/2026)',
    );
    expect(within(dialog).getByLabelText('Data dello spostamento')).toHaveAttribute('aria-invalid', 'true');
    expect(within(dialog).getByLabelText('Nuovo Tutor')).not.toHaveAttribute('aria-invalid');
  });

  it('la data: non prima dell’avvio', async () => {
    const user = userEvent.setup();
    render({
      open: OPEN,
      startProjects: [],
      startable: false,
      closable: false,
      transferableId: 'TU1',
      history: [],
    });

    await user.click(screen.getByRole('button', { name: /Sposta a un altro Tutor/ }));
    const dialog = await screen.findByRole('dialog');
    await within(dialog).findByRole('option', { name: 'Lucia Verdi' });
    await user.selectOptions(within(dialog).getByLabelText('Nuovo Tutor'), 'Lucia Verdi');
    fireEvent.change(within(dialog).getByLabelText('Data dello spostamento'), {
      target: { value: '2026-11-30' },
    });
    await user.click(within(dialog).getByRole('button', { name: 'Sposta la presa in carico' }));

    expect(within(dialog).getByRole('alert')).toHaveTextContent(
      'La data dello spostamento non può essere prima dell’avvio (02/12/2026)',
    );
    expect(transferTutoring).not.toHaveBeenCalled();
  });

  it('senza altri Tutor attivi nel progetto non si sposta', async () => {
    vi.mocked(fetchTransferTargets).mockResolvedValue([]);
    const user = userEvent.setup();
    render({
      open: OPEN,
      startProjects: [],
      startable: false,
      closable: false,
      transferableId: 'TU1',
      history: [],
    });

    await user.click(screen.getByRole('button', { name: /Sposta a un altro Tutor/ }));
    const dialog = await screen.findByRole('dialog');
    expect(
      await within(dialog).findByText('Nel progetto non ci sono altri Tutor attivi.'),
    ).toBeInTheDocument();
    expect(within(dialog).getByRole('button', { name: 'Sposta la presa in carico' })).toBeDisabled();
    await expectNoAxeViolations();
  });

  it('senza il diritto di spostare, nessun pulsante; nello storico l’esito dello spostamento', () => {
    render({
      open: OPEN,
      startProjects: [],
      startable: false,
      closable: true,
      history: [
        {
          projectName: 'GOL',
          tutorName: 'Lucia Verdi',
          startedAt: '2026-11-02',
          closedAt: '2026-12-02',
          outcome: 'TRANSFERRED',
          diary: true,
        },
      ],
    });

    expect(screen.queryByRole('button', { name: /Sposta a un altro Tutor/ })).not.toBeInTheDocument();
    expect(screen.getByText(/Esito: Spostato a un altro Tutor\./)).toBeInTheDocument();
  });
});
