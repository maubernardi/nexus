import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import {
  addInternshipAtecoCode,
  addInternshipLegalRepresentative,
  downloadInternshipDocument,
  fetchDocumentTemplateChoices,
  fetchInternship,
  saveInternship,
  type Internship,
} from '@/config/api/internshipApi';
import { fetchTicket, startInternship, type TicketDetail } from '@/config/api/ticketApi';
import { InternshipPage } from '@/pages/InternshipPage/InternshipPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/internshipApi', () => ({
  downloadInternshipDocument: vi.fn(),
  fetchDocumentTemplateChoices: vi.fn(),
  fetchInternship: vi.fn(),
  saveInternship: vi.fn(),
  addInternshipLegalRepresentative: vi.fn(),
  addInternshipAtecoCode: vi.fn(),
}));
vi.mock('@/config/api/ticketApi', () => ({ fetchTicket: vi.fn(), startInternship: vi.fn() }));

const error = (status: number, body: Record<string, unknown>) =>
  new AxiosError(String(status), String(status), undefined, undefined, {
    status,
    statusText: String(status),
    headers: {},
    config: { headers: new AxiosHeaders() },
    data: { status, ...body },
  });

const ticket = {
  id: 'T9',
  number: 9,
  status: 'APPUNTAMENTO',
  version: 5,
  beneficiary: {
    id: 'B1',
    firstName: 'Anna',
    lastName: 'Bianchi',
    birthYear: 1999,
    residenceZoneName: 'Novoli',
  },
  myTicket: true,
} as TicketDetail;

// come lo manda l'API: i campi vuoti sono omessi
const internship = (overrides: Partial<Internship> = {}): Internship => ({
  companyName: 'Demo Ristorazione',
  atecoCodes: [],
  internshipTypes: [{ id: 'T1', code: 'CURRICULARE', name: 'Curriculare' }],
  companyTutors: [],
  suspensions: [],
  trainingProjects: [],
  extensions: [],
  extensible: false,
  firstSlotStart: '09:00:00',
  firstSlotEnd: '13:00:00',
  secondSlotStart: '14:00:00',
  secondSlotEnd: '18:00:00',
  excludeHolidays: true,
  schedule: [],
  missingForStart: [],
  ...overrides,
});

const renderPage = () =>
  renderRoutes({
    routes: [
      {
        path: '/segnalazioni/:id/tirocinio',
        element: (
          <main>
            <InternshipPage />
          </main>
        ),
      },
    ],
    initialPath: '/segnalazioni/T9/tirocinio',
  });

describe('<InternshipPage>', () => {
  beforeEach(() => {
    vi.mocked(fetchTicket).mockResolvedValue(ticket);
    vi.mocked(saveInternship).mockReset();
    vi.mocked(addInternshipLegalRepresentative).mockReset();
    vi.mocked(addInternshipAtecoCode).mockReset();
    vi.mocked(startInternship).mockReset();
    vi.mocked(downloadInternshipDocument).mockReset();
    // nessun modello caricato: il modello generico, senza scelta (US-1010)
    vi.mocked(fetchDocumentTemplateChoices).mockResolvedValue([]);
  });

  afterEach(() => {
    vi.unstubAllGlobals();
    vi.restoreAllMocks();
  });

  it('documenti: Convenzione e Progetto Formativo si scaricano dalla scheda, con l’avviso se è incompleta', async () => {
    const user = userEvent.setup();
    // jsdom non crea URL di blob né naviga: si intercetta il link temporaneo del download
    vi.stubGlobal(
      'URL',
      class extends URL {
        static createObjectURL = vi.fn(() => 'blob:convenzione');
        static revokeObjectURL = vi.fn();
      },
    );
    const clicked: string[] = [];
    vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(function (this: HTMLAnchorElement) {
      clicked.push(this.download);
    });
    vi.mocked(fetchInternship).mockResolvedValue(internship({ missingForStart: ['fiscalCode'] }));
    vi.mocked(downloadInternshipDocument).mockResolvedValue(new Blob(['docx']));
    renderPage();

    const section = await screen.findByRole('region', { name: 'Documenti' });
    expect(
      within(section).getByText(
        'La scheda non è completa: nel documento i dati mancanti restano da completare a mano.',
      ),
    ).toBeInTheDocument();
    await expectNoAxeViolations();

    const button = within(section).getByRole('button', { name: 'Scarica la Convenzione (.docx)' });
    // il pulsante si attiva quando si sa se c'è un modello da scegliere
    await waitFor(() => expect(button).toBeEnabled());
    expect(within(section).queryByRole('combobox')).not.toBeInTheDocument();
    await user.click(button);

    expect(
      await within(section).findByText('Documento scaricato: Convenzione-segnalazione-9.docx'),
    ).toBeInTheDocument();
    expect(clicked).toEqual(['Convenzione-segnalazione-9.docx']);
    expect(vi.mocked(downloadInternshipDocument).mock.calls[0][0]).toEqual({
      ticketId: 'T9',
      kind: 'convenzione',
      target: {},
    });
    expect(button).toHaveFocus();

    await user.click(within(section).getByRole('button', { name: 'Scarica il Progetto Formativo (.docx)' }));
    expect(
      await within(section).findByText('Documento scaricato: Progetto-formativo-segnalazione-9.docx'),
    ).toBeInTheDocument();
    expect(clicked).toEqual(['Convenzione-segnalazione-9.docx', 'Progetto-formativo-segnalazione-9.docx']);
    expect(vi.mocked(downloadInternshipDocument).mock.calls[1][0]).toEqual({
      ticketId: 'T9',
      kind: 'progetto-formativo',
      target: {},
    });
    // la relazione finale si scarica a tirocinio chiuso
    const relazione = within(section).getByRole('group', { name: 'Relazione finale' });
    expect(within(relazione).queryByRole('button')).not.toBeInTheDocument();
    expect(
      within(relazione).getByText('Si scarica a tirocinio chiuso, dopo l’invio del report di restituzione.'),
    ).toBeInTheDocument();
  });

  it('documenti: una convenzione per proroga, un progetto formativo per progetto, la relazione finale a tirocinio chiuso (US-1011)', async () => {
    const user = userEvent.setup();
    vi.stubGlobal(
      'URL',
      class extends URL {
        static createObjectURL = vi.fn(() => 'blob:documento');
        static revokeObjectURL = vi.fn();
      },
    );
    const clicked: string[] = [];
    vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(function (this: HTMLAnchorElement) {
      clicked.push(this.download);
    });
    vi.mocked(fetchTicket).mockResolvedValue({ ...ticket, status: 'FORM_RESTITUZIONE' });
    const project = (number: number, jobTitle: string) => ({
      number,
      from: '2026-12-01',
      to: '2027-02-28',
      jobTitle,
      months: 3,
    });
    vi.mocked(fetchInternship).mockResolvedValue(
      internship({
        trainingProjects: [project(1, 'Aiuto cuoco'), project(2, 'Cuoco')],
        extensions: [
          {
            number: 1,
            agreementNumber: '2027/200',
            agreementDate: '2027-05-20',
            agreementSignedDate: '2027-05-25',
            from: '2027-06-01',
            to: '2027-07-15',
            trainingProjects: [project(1, 'Capo partita')],
          },
        ],
      }),
    );
    vi.mocked(downloadInternshipDocument).mockResolvedValue(new Blob(['docx']));
    renderPage();

    const section = await screen.findByRole('region', { name: 'Documenti' });
    const convenzione = within(section).getByRole('group', { name: 'Convenzione' });
    const progetti = within(section).getByRole('group', { name: 'Progetti formativi' });
    expect(
      within(convenzione)
        .getAllByRole('button')
        .map((b) => b.textContent),
    ).toEqual(['Scarica la Convenzione (.docx)', 'Scarica la Convenzione della proroga 1 (.docx)']);
    expect(
      within(progetti)
        .getAllByRole('button')
        .map((b) => b.textContent),
    ).toEqual([
      'Scarica il Progetto Formativo 1 (.docx)',
      'Scarica il Progetto Formativo 2 (.docx)',
      'Proroga 1: scarica il Progetto Formativo 1 (.docx)',
    ]);
    await expectNoAxeViolations();

    const extension = within(convenzione).getByRole('button', {
      name: 'Scarica la Convenzione della proroga 1 (.docx)',
    });
    await waitFor(() => expect(extension).toBeEnabled());
    await user.click(extension);
    expect(
      await within(section).findByText('Documento scaricato: Convenzione-proroga-1-segnalazione-9.docx'),
    ).toBeInTheDocument();
    expect(vi.mocked(downloadInternshipDocument).mock.calls[0][0]).toMatchObject({
      kind: 'convenzione',
      target: { extension: 1 },
    });

    await user.click(
      within(progetti).getByRole('button', { name: 'Proroga 1: scarica il Progetto Formativo 1 (.docx)' }),
    );
    await waitFor(() => expect(downloadInternshipDocument).toHaveBeenCalledTimes(2));
    expect(vi.mocked(downloadInternshipDocument).mock.calls[1][0]).toMatchObject({
      kind: 'progetto-formativo',
      target: { extension: 1, project: 1 },
    });

    const relazione = within(section).getByRole('button', { name: 'Scarica la Relazione finale (.docx)' });
    await waitFor(() => expect(relazione).toBeEnabled());
    await user.click(relazione);
    await waitFor(() => expect(downloadInternshipDocument).toHaveBeenCalledTimes(3));
    expect(vi.mocked(downloadInternshipDocument).mock.calls[2][0]).toMatchObject({
      kind: 'relazione-finale',
      target: {},
    });
    expect(clicked).toEqual([
      'Convenzione-proroga-1-segnalazione-9.docx',
      'Progetto-formativo-proroga-1-progetto-1-segnalazione-9.docx',
      'Relazione-finale-segnalazione-9.docx',
    ]);
  });

  it('documenti: durante il download il pulsante tiene il focus e non ne avvia un altro', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchInternship).mockResolvedValue(internship());
    vi.mocked(downloadInternshipDocument).mockReturnValue(new Promise(() => undefined));
    renderPage();

    const section = await screen.findByRole('region', { name: 'Documenti' });
    const button = within(section).getByRole('button', { name: 'Scarica la Convenzione (.docx)' });
    await waitFor(() => expect(button).toBeEnabled());
    await user.click(button);

    expect(await within(section).findByText('Preparazione del documento…')).toBeInTheDocument();
    expect(button).toHaveAttribute('aria-disabled', 'true');
    expect(button).toBeEnabled();
    expect(button).toHaveFocus();
    await user.click(button);
    expect(downloadInternshipDocument).toHaveBeenCalledTimes(1);
  });

  it('documenti: download non riuscito', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchInternship).mockResolvedValue(internship());
    vi.mocked(downloadInternshipDocument).mockRejectedValue(error(500, { message: 'Errore' }));
    renderPage();

    const section = await screen.findByRole('region', { name: 'Documenti' });
    expect(within(section).queryByText(/non è completa/)).not.toBeInTheDocument();
    const button = within(section).getByRole('button', { name: 'Scarica la Convenzione (.docx)' });
    await waitFor(() => expect(button).toBeEnabled());
    await user.click(button);

    expect(
      await within(section).findByText('Download non riuscito. Controlla la connessione e riprova.'),
    ).toBeInTheDocument();
  });

  it('documenti: con più modelli caricati il Tutor sceglie quale usare (US-1010)', async () => {
    const user = userEvent.setup();
    vi.stubGlobal(
      'URL',
      class extends URL {
        static createObjectURL = vi.fn(() => 'blob:convenzione');
        static revokeObjectURL = vi.fn();
      },
    );
    vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(() => undefined);
    vi.mocked(fetchInternship).mockResolvedValue(internship());
    vi.mocked(fetchDocumentTemplateChoices).mockImplementation(async (_ticketId, kind) =>
      kind === 'convenzione'
        ? [
            { id: 'M1', name: 'Convenzione GOL' },
            { id: 'M2', name: 'Convenzione Comune' },
          ]
        : [{ id: 'M3', name: 'Progetto formativo GOL' }],
    );
    vi.mocked(downloadInternshipDocument).mockResolvedValue(new Blob(['docx']));
    renderPage();

    const section = await screen.findByRole('region', { name: 'Documenti' });
    const select = await within(section).findByRole('combobox', { name: 'Modello della convenzione' });
    expect(select).toHaveAccessibleDescription(
      'Ci sono più modelli per questo documento: scegli quale usare.',
    );
    // un solo modello per il progetto formativo: nessuna scelta
    expect(within(section).getAllByRole('combobox')).toHaveLength(1);
    await expectNoAxeViolations();

    await user.click(within(section).getByRole('button', { name: 'Scarica la Convenzione (.docx)' }));
    expect(
      within(section).getByText('Scegli prima il modello: Modello della convenzione.'),
    ).toBeInTheDocument();
    expect(select).toHaveFocus();
    expect(downloadInternshipDocument).not.toHaveBeenCalled();

    await user.selectOptions(select, 'Convenzione Comune');
    await user.click(within(section).getByRole('button', { name: 'Scarica la Convenzione (.docx)' }));
    await waitFor(() => expect(downloadInternshipDocument).toHaveBeenCalled());
    expect(vi.mocked(downloadInternshipDocument).mock.calls[0][0]).toEqual({
      ticketId: 'T9',
      kind: 'convenzione',
      template: 'M2',
      target: {},
    });

    await user.click(within(section).getByRole('button', { name: 'Scarica il Progetto Formativo (.docx)' }));
    await waitFor(() => expect(downloadInternshipDocument).toHaveBeenCalledTimes(2));
    expect(vi.mocked(downloadInternshipDocument).mock.calls[1][0]).toEqual({
      ticketId: 'T9',
      kind: 'progetto-formativo',
      target: {},
    });
  });

  it('avvio con la scheda incompleta: l’elenco di ciò che manca porta ai campi', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchInternship).mockResolvedValue(
      internship({ missingForStart: ['companyTutors', 'fiscalCode', 'legalRepresentativeData'] }),
    );
    renderPage();

    const section = await screen.findByRole('region', { name: 'Avvio del tirocinio' });
    expect(
      within(section)
        .getAllByRole('link')
        .map((l) => l.textContent),
    ).toEqual([
      'Almeno un tutor aziendale',
      'Codice fiscale del beneficiario',
      'Codice fiscale, nascita e residenza del legale rappresentante: chiedi al Call Center di completarli',
    ]);
    expect(within(section).queryByRole('button', { name: 'Avvia il tirocinio' })).not.toBeInTheDocument();
    await expectNoAxeViolations();

    // i dati della persona si completano nella scheda del beneficiario (US-208): si va al collegamento
    await user.click(within(section).getByRole('link', { name: 'Codice fiscale del beneficiario' }));
    expect(
      screen.getByRole('link', { name: 'Completa o correggi i dati nella scheda del beneficiario' }),
    ).toHaveFocus();
    await user.click(within(section).getByRole('link', { name: /legale rappresentante/ }));
    expect(screen.getByRole('heading', { name: 'Dati dell’azienda per i documenti' })).toHaveFocus();
  });

  it('convenzione e progetti formativi tra i dati per l’avvio: i collegamenti portano alle sezioni', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchInternship).mockResolvedValue(
      internship({ missingForStart: ['agreement', 'trainingProjects'] }),
    );
    renderPage();

    const section = await screen.findByRole('region', { name: 'Avvio del tirocinio' });
    await user.click(
      within(section).getByRole('link', { name: 'La convenzione (numero, data e data di stipula)' }),
    );
    expect(screen.getByRole('heading', { level: 2, name: 'Convenzione' })).toHaveFocus();
    await user.click(within(section).getByRole('link', { name: 'Almeno un progetto formativo' }));
    expect(screen.getByRole('heading', { level: 2, name: 'Progetti formativi' })).toHaveFocus();
    await expectNoAxeViolations();
  });

  it('avvio con la scheda completa: conferma con il focus, annulla e poi avvia', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchInternship).mockResolvedValue(internship({ version: 3 }));
    vi.mocked(startInternship).mockResolvedValue({ ...ticket, status: 'IN_TIROCINIO', version: 6 });
    renderPage();

    const action = await screen.findByRole('button', { name: 'Avvia il tirocinio' });
    await user.click(action);
    expect(
      screen.getByRole('heading', { name: 'Avviare il tirocinio di Anna Bianchi presso Demo Ristorazione?' }),
    ).toHaveFocus();
    await expectNoAxeViolations();
    await user.click(screen.getByRole('button', { name: 'Annulla' }));
    expect(screen.getByRole('button', { name: 'Avvia il tirocinio' })).toHaveFocus();

    vi.mocked(fetchTicket).mockResolvedValue({ ...ticket, status: 'IN_TIROCINIO', version: 6 });
    await user.click(screen.getByRole('button', { name: 'Avvia il tirocinio' }));
    await user.click(screen.getByRole('button', { name: 'Sì, avvia' }));

    const done = await screen.findByText('Tirocinio avviato: la segnalazione è «In tirocinio».');
    await waitFor(() => expect(done).toHaveFocus());
    expect(vi.mocked(startInternship).mock.calls[0][0]).toEqual({ id: 'T9', version: 5 });
    expect(
      await screen.findByText(
        'Il tirocinio è avviato. Puoi comunque correggere la scheda: le modifiche restano nella cronologia.',
      ),
    ).toBeInTheDocument();
    expect(screen.queryByRole('region', { name: 'Avvio del tirocinio' })).not.toBeInTheDocument();
  });

  it('avvio rifiutato dal server: il motivo con il focus', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchInternship).mockResolvedValue(internship());
    vi.mocked(startInternship).mockRejectedValue(
      error(409, { message: 'Per avviare il tirocinio la scheda deve essere completa; mancano: la sede' }),
    );
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'Avvia il tirocinio' }));
    await user.click(screen.getByRole('button', { name: 'Sì, avvia' }));

    const refused = await screen.findByText(
      'Tirocinio non avviato: Per avviare il tirocinio la scheda deve essere completa; mancano: la sede',
    );
    await waitFor(() => expect(refused).toHaveFocus());
  });

  it('dati dell’azienda mancanti: il Tutor li aggiunge da qui, poi salva la scheda', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchInternship)
      .mockResolvedValueOnce(internship())
      .mockResolvedValueOnce(
        internship({ legalRepresentative: { firstName: 'Laura', lastName: 'Bianchi', version: 0 } }),
      )
      .mockResolvedValue(
        internship({
          legalRepresentative: { firstName: 'Laura', lastName: 'Bianchi', version: 0 },
          atecoCodes: [{ id: 'A1', code: '56.10.11' }],
        }),
      );
    vi.mocked(addInternshipLegalRepresentative).mockResolvedValue({
      firstName: 'Laura',
      lastName: 'Bianchi',
      version: 0,
    });
    vi.mocked(addInternshipAtecoCode).mockResolvedValue({ id: 'A1', code: '56.10.11' });
    vi.mocked(saveInternship).mockResolvedValue(internship({ version: 0 }));
    renderPage();

    expect(
      await screen.findByRole('heading', { level: 1, name: 'Scheda del tirocinio · segnalazione n. 9' }),
    ).toBeInTheDocument();
    expect(screen.getByText('Beneficiario: Anna Bianchi · Azienda: Demo Ristorazione')).toBeInTheDocument();
    expect(screen.getByText('Il legale rappresentante non è ancora indicato.')).toBeInTheDocument();
    await expectNoAxeViolations();

    await user.click(screen.getByRole('button', { name: 'Inserisci il legale rappresentante' }));
    expect(
      screen.getByRole('heading', { level: 4, name: 'Inserisci il legale rappresentante' }),
    ).toHaveFocus();
    await user.type(screen.getByLabelText(/^Nome/), 'Laura');
    await user.type(screen.getByLabelText(/^Cognome/), 'Bianchi');
    await user.click(screen.getByRole('button', { name: 'Salva' }));
    const added = await screen.findByText('Legale rappresentante inserito nella scheda dell’azienda.');
    await waitFor(() => expect(added).toHaveFocus());
    expect(vi.mocked(addInternshipLegalRepresentative).mock.calls[0][0]).toMatchObject({
      ticketId: 'T9',
      payload: { firstName: 'Laura', lastName: 'Bianchi', version: null },
    });
    expect(await screen.findByText('Laura Bianchi')).toBeInTheDocument();
    // c'è: da qui non si corregge
    expect(
      screen.queryByRole('button', { name: 'Inserisci il legale rappresentante' }),
    ).not.toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Aggiungi un codice ATECO' }));
    await user.type(screen.getByRole('textbox', { name: 'Codice (obbligatorio)' }), '56.10.11');
    await user.click(screen.getByRole('button', { name: 'Aggiungi' }));
    expect(
      await screen.findByText('Codice 56.10.11 aggiunto all’azienda: ora puoi sceglierlo nella scheda.'),
    ).toBeInTheDocument();
    expect(vi.mocked(addInternshipAtecoCode).mock.calls[0][0]).toEqual({
      ticketId: 'T9',
      code: '56.10.11',
      description: null,
    });
    await user.click(await screen.findByRole('radio', { name: /56\.10\.11/ }));
    await user.click(screen.getByRole('button', { name: 'Salva la scheda' }));

    const saved = await screen.findByText('Scheda del tirocinio salvata.');
    await waitFor(() => expect(saved).toHaveFocus());
    expect(vi.mocked(saveInternship).mock.calls[0][0]).toMatchObject({
      ticketId: 'T9',
      payload: { atecoCodeId: 'A1', version: null },
    });
  });

  it('conflitto al salvataggio: il motivo con il focus', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchInternship).mockResolvedValue(internship({ version: 2 }));
    vi.mocked(saveInternship).mockRejectedValue(
      error(409, { message: 'La scheda del tirocinio è stata modificata nel frattempo' }),
    );
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'Salva la scheda' }));

    const outcome = await screen.findByText(
      'Non salvata: La scheda del tirocinio è stata modificata nel frattempo',
    );
    await waitFor(() => expect(outcome).toHaveFocus());
  });

  it('scheda già salvata: il modulo riparte dai dati salvati e si corregge in qualunque momento', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchInternship).mockResolvedValue(
      internship({
        version: 4,
        legalRepresentative: { firstName: 'Laura', lastName: 'Bianchi', version: 0 },
        internshipType: { id: 'T1', code: 'CURRICULARE', name: 'Curriculare' },
        startDate: '2026-12-01',
        atecoCodes: [{ id: 'A1', code: '56.10.11' }],
        atecoCodeId: 'A1',
        companyTutors: [{ fullName: 'Anna Verdi', contact: '055 123456' }],
        suspensions: [{ from: '2026-12-22', to: '2027-01-06' }],
        schedule: [{ dayOfWeek: 1, firstSlot: true, secondSlot: false }],
        weeklyMinutes: 240,
        totalMinutes: 4800,
      }),
    );
    vi.mocked(saveInternship).mockResolvedValue(internship({ version: 5 }));
    renderPage();

    expect(await screen.findByLabelText('Data di inizio')).toHaveValue('2026-12-01');
    expect(screen.getByRole('radio', { name: /56\.10\.11/ })).toBeChecked();
    expect(screen.getByLabelText(/^Nome e cognome del tutor aziendale 1/)).toHaveValue('Anna Verdi');
    expect(screen.getByLabelText(/^Periodo 1: al/)).toHaveValue('2027-01-06');
    expect(screen.getByRole('checkbox', { name: 'Lunedì, Prima fascia' })).toBeChecked();
    expect(screen.getByText('Monte ore complessivo: 80 ore')).toBeInTheDocument();
    // il legale rappresentante c'è: da qui non si corregge
    expect(
      screen.queryByRole('button', { name: 'Inserisci il legale rappresentante' }),
    ).not.toBeInTheDocument();
    await expectNoAxeViolations();

    await user.click(screen.getByRole('button', { name: 'Salva la scheda' }));
    await screen.findByText('Scheda del tirocinio salvata.');
    expect(vi.mocked(saveInternship).mock.calls[0][0].payload).toMatchObject({
      internshipTypeId: 'T1',
      atecoCodeId: 'A1',
      version: 4,
    });
  });

  it('prima dell’appuntamento fissato: la scheda non c’è ancora', async () => {
    vi.mocked(fetchInternship).mockRejectedValue(
      error(409, { message: 'La scheda del tirocinio si compila dopo l’appuntamento fissato' }),
    );
    renderPage();

    expect(
      await screen.findByRole('heading', {
        level: 1,
        name: 'La scheda del tirocinio si compila dopo l’appuntamento fissato.',
      }),
    ).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Torna alla segnalazione' })).toHaveAttribute(
      'href',
      '/segnalazioni/T9',
    );
  });
});
