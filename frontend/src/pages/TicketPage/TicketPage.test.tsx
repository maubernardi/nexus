import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { fetchCompany } from '@/config/api/companyApi';
import {
  fetchJobCategories,
  fetchMyProjects,
  fetchProjectInternshipTypes,
  fetchZones,
} from '@/config/api/referenceApi';
import { fetchBoardPost } from '@/config/api/boardPostApi';
import {
  acceptProposal,
  approveFastTrack,
  rejectFastTrack,
  excludeCompany,
  appointmentFailed,
  appointmentSet,
  approveCategory,
  rejectCategory,
  rejectProposal,
  fetchCompatibleJobSlots,
  fetchExclusions,
  fetchTicket,
  fetchTicketHistory,
  changeCompetenceSite,
  changeInternshipType,
  correctAppointmentNote,
  correctTicketRequest,
  matchTicket,
  removeExclusion,
  takeOverTicket,
  type JobSlotMatch,
  type TicketDetail,
} from '@/config/api/ticketApi';
import { fetchCurrentUser } from '@/config/api/userApi';
import type { CurrentUser } from '@/config/auth/types';
import { TicketPage } from '@/pages/TicketPage/TicketPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { boardPost } from '@/tests/fixtures/boardPost';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/ticketApi', () => ({
  submitTicket: vi.fn(),
  fetchTickets: vi.fn(),
  takeCharge: vi.fn(),
  fetchTicket: vi.fn(),
  fetchTicketHistory: vi.fn(),
  fetchCompatibleJobSlots: vi.fn(),
  matchTicket: vi.fn(),
  takeOverTicket: vi.fn(),
  acceptProposal: vi.fn(),
  excludeCompany: vi.fn(),
  fetchExclusions: vi.fn().mockResolvedValue([]),
  removeExclusion: vi.fn(),
  appointmentFailed: vi.fn(),
  appointmentSet: vi.fn(),
  approveCategory: vi.fn(),
  rejectCategory: vi.fn(),
  rejectProposal: vi.fn(),
  approveFastTrack: vi.fn(),
  rejectFastTrack: vi.fn(),
  changeCompetenceSite: vi.fn(),
  changeInternshipType: vi.fn(),
  correctTicketRequest: vi.fn(),
  correctAppointmentNote: vi.fn(),
}));
vi.mock('@/config/api/boardPostApi', () => ({ fetchBoardPost: vi.fn() }));
vi.mock('@/config/api/referenceApi', () => ({
  fetchZones: vi.fn(),
  fetchJobCategories: vi.fn(),
  fetchMyProjects: vi.fn(),
  fetchProjects: vi.fn(),
  fetchProjectInternshipTypes: vi.fn(),
  fetchCompetenceSites: vi.fn(async () => [
    { id: 'S1', code: 'FIRENZE', name: 'Firenze' },
    { id: 'S2', code: 'SESTO_FIORENTINO', name: 'Sesto Fiorentino' },
  ]),
}));
vi.mock('@/config/api/userApi', () => ({ fetchCurrentUser: vi.fn() }));
vi.mock('@/config/api/companyApi', () => ({
  fetchCompany: vi.fn().mockResolvedValue({
    id: 'C1',
    name: 'Alfa Logistica',
    vatCode: '12345678901',
    legalAddress: 'Via Roma 1',
    legalMunicipality: {
      id: 'M1',
      name: 'Firenze',
      istatCode: '048017',
      cadastralCode: 'D612',
      provinceName: 'Firenze',
      provinceAbbreviation: 'FI',
      validFrom: '2026-01-01',
    },
    operatingAddress: 'Via dei Mille 3',
    operatingMunicipality: {
      id: 'M2',
      name: 'Prato',
      istatCode: '100005',
      cadastralCode: 'G999',
      provinceName: 'Prato',
      provinceAbbreviation: 'PO',
      validFrom: '2026-01-01',
    },
    contacts: [
      {
        name: 'Paola Neri',
        role: { id: 'R13', code: 'TITOLARE', name: 'Titolare' },
        mobile: '+39 333 1234567',
      },
      {
        role: { id: 'R3', code: 'RESPONSABILE_DEL_PERSONALE', name: 'Responsabile del personale' },
        email: 'personale@alfa.test',
      },
    ],
    phone: null,
    fax: '055 765432',
    email: 'info@alfa.test',
    active: true,
    version: 1,
    updatedAt: '2026-10-01T08:00:00Z',
  }),
  searchCompanies: vi.fn(),
  createCompany: vi.fn(),
  updateCompany: vi.fn(),
  setCompanyActive: vi.fn(),
}));
vi.mock('@/config/api/companyNoteApi', () => ({
  fetchCompanyNotes: vi.fn().mockResolvedValue([
    {
      id: 'N1',
      text: 'Contattare al mattino',
      createdAt: '2026-10-20T09:00:00Z',
      authorName: 'Paolo Verdi',
    },
  ]),
  addCompanyNote: vi.fn(),
}));
vi.mock('@/config/api/companyHistoryApi', () => ({
  fetchCompanyHistory: vi.fn().mockResolvedValue({
    summary: {
      proposals: 2,
      accepted: 1,
      failedAppointments: 0,
      internships: 1,
      hirings: 1,
      negativeOutcomes: 0,
    },
    events: [],
  }),
}));

const NOVOLI = { id: 'Z1', code: 'NOVOLI', name: 'Novoli' };
const MAG = { id: 'J1', code: 'MAG', name: 'Magazziniere' };

const detail = (overrides: Partial<TicketDetail> = {}): TicketDetail => ({
  id: 'T9',
  number: 9,
  type: 'NORMAL',
  status: 'IN_LAVORAZIONE',
  fastTrack: false,
  version: 2,
  beneficiary: {
    id: 'B1',
    firstName: 'Anna',
    lastName: 'Bianchi',
    birthYear: 1999,
    residenceZoneName: 'Novoli',
  },
  beneficiaryZone: NOVOLI,
  project: { id: 'P1', code: 'GOL', name: 'GOL' },
  requestedJobCategory: MAG,
  requestedJobFreeText: null,
  tutorName: 'Tutor Uno',
  assignedOperatorName: 'Operatore Call Center',
  assignedToMe: true,
  proposal: null,
  createdAt: '2026-10-01T08:00:00Z',
  myTicket: false,
  timerDeadline: null,
  canChangeCompetenceSite: false,
  internshipType: { id: 'IT2', code: 'EXTRACURRICULARE', name: 'Extracurriculare' },
  canChangeInternshipType: false,
  canCorrectRequest: false,
  canCorrectProject: false,
  canCorrectAppointmentNote: false,
  ...overrides,
});

const alfa: JobSlotMatch = {
  id: 'S1',
  title: 'Magazziniere',
  description: null,
  companyId: 'C1',
  companyName: 'Alfa Logistica',
  jobCategory: MAG,
  zone: NOVOLI,
  version: 4,
};

const renderPage = () =>
  renderRoutes({
    routes: [
      {
        path: '/segnalazioni/:id',
        element: (
          <main>
            <TicketPage />
          </main>
        ),
      },
    ],
    initialPath: '/segnalazioni/T9',
  });

describe('<TicketPage>', () => {
  beforeEach(() => {
    vi.mocked(fetchCurrentUser).mockResolvedValue({
      id: 'operatore.cc',
      username: 'operatore.cc',
      firstName: 'Operatore',
      lastName: 'Call Center',
      roles: ['CALL_CENTER'],
    });
    vi.mocked(fetchTicket).mockResolvedValue(detail());
    vi.mocked(fetchExclusions).mockResolvedValue([]);
    vi.mocked(fetchTicketHistory).mockResolvedValue([
      {
        at: '2026-10-01T08:00:00Z',
        authorName: 'Tutor Uno',
        action: 'SUBMIT',
        fromStatus: null,
        toStatus: 'NUOVA',
        detail: null,
        note: null,
      },
      {
        at: '2026-10-01T09:00:00Z',
        authorName: 'Operatore Call Center',
        authorRoles: ['CALL_CENTER'],
        action: 'TAKE_CHARGE',
        fromStatus: 'NUOVA',
        toStatus: 'IN_LAVORAZIONE',
        detail: 'Operatore Call Center',
        note: 'Chiamato il tutor',
      },
    ]);
    vi.mocked(fetchZones).mockResolvedValue([NOVOLI, { id: 'Z2', code: 'FIESOLE', name: 'Fiesole' }]);
    vi.mocked(fetchJobCategories).mockResolvedValue([MAG]);
    vi.mocked(fetchCompatibleJobSlots).mockReset();
    vi.mocked(fetchCompatibleJobSlots).mockResolvedValue([alfa]);
    vi.mocked(matchTicket).mockReset();
  });

  it('ADMIN che non è Operatore: la segnalazione in sola lettura, senza mansioni compatibili né esclusioni (US-118)', async () => {
    vi.mocked(fetchCurrentUser).mockResolvedValue({
      id: 'admin',
      username: 'admin',
      firstName: 'Amministratore',
      lastName: 'Nexus',
      roles: ['ADMIN'],
    });
    vi.mocked(fetchTicket).mockResolvedValue(detail({ assignedToMe: false }));
    vi.mocked(fetchCompatibleJobSlots).mockClear();
    renderPage();

    expect(await screen.findByRole('heading', { level: 1, name: /Segnalazione n\. 9/ })).toBeInTheDocument();
    expect(await screen.findByText(/Segnalazione inviata/)).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Aziende escluse' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /Proponi|Acquisisci|Acquisiscila tu/ })).toBeNull();
    expect(fetchCompatibleJobSlots).not.toHaveBeenCalled();
    await expectNoAxeViolations();
  });

  it('sede di competenza: la vede chiunque, la corregge solo chi può (US-308)', async () => {
    const user = userEvent.setup();
    const firenze = { id: 'S1', code: 'FIRENZE', name: 'Firenze' };
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ competenceSite: firenze, canChangeCompetenceSite: true }),
    );
    vi.mocked(changeCompetenceSite).mockResolvedValue(
      detail({ competenceSite: { id: 'S2', code: 'SESTO_FIORENTINO', name: 'Sesto Fiorentino' } }),
    );
    renderPage();

    expect(await screen.findByText('Firenze')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Correggi la sede di competenza' }));
    const select = screen.getByLabelText(/^Sede di competenza/);
    await waitFor(() => expect(select).toHaveFocus());
    await user.selectOptions(select, 'S2');
    await user.click(screen.getByRole('button', { name: 'Salva la sede' }));
    expect(vi.mocked(changeCompetenceSite).mock.calls[0][0]).toEqual({ id: 'T9', competenceSiteId: 'S2' });
    const outcome = await screen.findByText('Sede di competenza corretta: Sesto Fiorentino.');
    await waitFor(() => expect(outcome).toHaveFocus());
  });

  it('sede di competenza: annullando, il focus torna sul comando', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({
        competenceSite: { id: 'S1', code: 'FIRENZE', name: 'Firenze' },
        canChangeCompetenceSite: true,
      }),
    );
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'Correggi la sede di competenza' }));
    await user.click(screen.getByRole('button', { name: 'Annulla' }));
    expect(screen.getByRole('button', { name: 'Correggi la sede di competenza' })).toHaveFocus();
  });

  it('sede di competenza: senza permesso nessun comando', async () => {
    vi.mocked(fetchTicket).mockResolvedValue(detail());
    renderPage();
    expect(await screen.findByText('Non indicata')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Correggi la sede di competenza' })).not.toBeInTheDocument();
  });

  it('cerca di default per zona del beneficiario e mansione richiesta; i filtri si allargano', async () => {
    const user = userEvent.setup();
    renderPage();

    expect(await screen.findByRole('heading', { level: 1, name: 'Segnalazione n. 9' })).toBeInTheDocument();
    await screen.findByRole('table', { name: /proponibili/ });
    expect(fetchCompatibleJobSlots).toHaveBeenCalledWith('T9', { zoneId: 'Z1', jobCategoryId: 'J1' });
    expect(screen.getByRole('status')).toHaveTextContent('1 mansione compatibile');
    await expectNoAxeViolations();

    await user.selectOptions(screen.getByRole('combobox', { name: 'Zona' }), 'Tutte le zone');
    await waitFor(() =>
      expect(fetchCompatibleJobSlots).toHaveBeenLastCalledWith('T9', {
        zoneId: undefined,
        jobCategoryId: 'J1',
      }),
    );
  });

  it('proposta: conferma con focus, poi esito con focus e versioni inviate', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchCompatibleJobSlots).mockResolvedValue([{ ...alfa, companyTrainingShip: true }]);
    vi.mocked(matchTicket).mockResolvedValue(
      detail({ status: 'PROPOSTA_AZIENDA', version: 3, proposal: alfa }),
    );
    renderPage();

    const propose = await screen.findByRole('button', { name: 'Proponi Magazziniere presso Alfa Logistica' });
    // nave scuola (US-515): la nave accanto al nome dell'azienda nell'elenco delle compatibili
    expect(propose.closest('tr')?.querySelector('td')).toHaveTextContent(/^Alfa Logistica Nave scuola$/);
    await user.click(propose);
    expect(screen.getByRole('heading', { name: 'Conferma la proposta' })).toHaveFocus();
    expect(
      screen.getByText(/Proporre Anna Bianchi per la mansione «Magazziniere» presso Alfa Logistica/),
    ).toBeInTheDocument();
    await expectNoAxeViolations();
    await user.click(screen.getByRole('button', { name: 'Conferma proposta' }));

    const outcome = await screen.findByText(/Proposta inviata: «Magazziniere» presso Alfa Logistica/);
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(matchTicket).toHaveBeenCalledWith(
      { id: 'T9', jobSlotId: 'S1', ticketVersion: 2, jobSlotVersion: 4 },
      expect.anything(),
    );
  });

  it('Dettagli: dialogo con azienda, mansione, note e pregressi; Esc riporta il focus', async () => {
    const user = userEvent.setup();
    renderPage();

    const details = await screen.findByRole('button', {
      name: 'Dettagli Magazziniere presso Alfa Logistica',
    });
    await user.click(details);

    const dialog = await screen.findByRole('dialog', { name: '«Magazziniere» presso Alfa Logistica' });
    // referenti con ruolo e recapiti, sede operativa e fax (US-510)
    const contacts = await within(dialog).findAllByRole('listitem');
    expect(contacts[0]).toHaveTextContent('Paola Neri (Titolare) — Cellulare +39 333 1234567');
    expect(contacts[1]).toHaveTextContent('Responsabile del personale — Email personale@alfa.test');
    expect(within(dialog).getByText('Via dei Mille 3, Prato (PO)')).toBeInTheDocument();
    expect(within(dialog).getByText('055 765432')).toBeInTheDocument();
    // sede legale con il comune (US-1007)
    expect(within(dialog).getByText('Via Roma 1, Firenze (FI)')).toBeInTheDocument();
    expect(within(dialog).getByRole('heading', { level: 3, name: 'Mansione' })).toBeInTheDocument();
    expect(await within(dialog).findByText('Contattare al mattino')).toBeInTheDocument();
    expect(await within(dialog).findByText('Proposte')).toBeInTheDocument();
    expect(
      within(dialog).getByRole('link', { name: 'Apri la scheda completa dell’azienda' }),
    ).toHaveAttribute('href', '/aziende/C1');
    await expectNoAxeViolations();

    await user.keyboard('{Escape}');
    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());
    await waitFor(() => expect(details).toHaveFocus());
  });

  it('Dettagli: azienda senza partita IVA e con la categoria (US-508, US-509)', async () => {
    const alfa = await fetchCompany('C1');
    vi.mocked(fetchCompany).mockResolvedValueOnce({
      ...alfa,
      vatCode: '00000000000',
      missingData: ['VAT_CODE'],
      businessCategory: {
        id: 'K29',
        code: 'TRASPORTO_MERCI_TRASLOCHI',
        name: 'Trasporto merci / Traslochi / Imballaggi',
      },
      activity: 'Logistica e magazzino',
    });
    const user = userEvent.setup();
    renderPage();

    await user.click(
      await screen.findByRole('button', { name: 'Dettagli Magazziniere presso Alfa Logistica' }),
    );

    const dialog = await screen.findByRole('dialog', { name: '«Magazziniere» presso Alfa Logistica' });
    expect(await within(dialog).findByText('Da completare')).toBeInTheDocument();
    expect(within(dialog).queryByText('00000000000')).not.toBeInTheDocument();
    // categoria e attività dell'azienda (US-509)
    expect(within(dialog).getByText('Trasporto merci / Traslochi / Imballaggi')).toBeInTheDocument();
    expect(within(dialog).getByText('Logistica e magazzino')).toBeInTheDocument();
  });

  it('Dettagli: esclusione dell’azienda con motivo, esito ed elenco delle escluse', async () => {
    const user = userEvent.setup();
    vi.mocked(excludeCompany).mockResolvedValue([
      {
        companyId: 'C1',
        companyName: 'Alfa Logistica',
        reason: 'Non assume d’estate',
        createdAt: '2026-10-27T10:00:00Z',
        authorName: 'Operatore Call Center',
      },
    ]);
    renderPage();

    await user.click(
      await screen.findByRole('button', { name: 'Dettagli Magazziniere presso Alfa Logistica' }),
    );
    const dialog = await screen.findByRole('dialog');
    await user.click(within(dialog).getByRole('button', { name: 'Escludi questa azienda' }));
    await user.click(within(dialog).getByRole('button', { name: 'Conferma esclusione' }));
    expect(await within(dialog).findByText('Campo obbligatorio')).toBeInTheDocument();
    expect(excludeCompany).not.toHaveBeenCalled();
    await expectNoAxeViolations();

    await user.type(within(dialog).getByLabelText(/^Motivo dell’esclusione/), 'Non assume d’estate');
    await user.click(within(dialog).getByRole('button', { name: 'Conferma esclusione' }));

    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());
    const outcome = await screen.findByText(/Alfa Logistica esclusa per questa segnalazione/);
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(excludeCompany).toHaveBeenCalledWith(
      { id: 'T9', companyId: 'C1', reason: 'Non assume d’estate' },
      expect.anything(),
    );
    expect(screen.getByRole('heading', { name: 'Aziende escluse' })).toBeInTheDocument();
  });

  it('Esclusioni: togliere un’esclusione con il motivo; le tolte restano a parte (US-606)', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchExclusions).mockResolvedValue([
      {
        companyId: 'C3',
        companyName: 'Gamma S.r.l.',
        reason: 'Esclusa per prova',
        createdAt: '2026-11-10T10:00:00Z',
        authorName: 'Operatore Call Center',
        removedAt: '2026-11-12T09:00:00Z',
        removalAuthorName: 'Admin NEXUS',
        removalReason: 'Esclusa per sbaglio',
      },
      {
        companyId: 'C2',
        companyName: 'Beta Servizi',
        reason: 'Esito negativo',
        createdAt: '2026-11-20T10:00:00Z',
        authorName: 'Operatore Call Center',
      },
    ]);
    vi.mocked(removeExclusion).mockResolvedValue([]);
    renderPage();

    const removed = await screen.findByRole('list', { name: 'Esclusioni tolte' });
    expect(within(removed).getByText('Gamma S.r.l.')).toBeInTheDocument();
    expect(
      within(removed).getByText(/^Esclusa il .* da Operatore Call Center: Esclusa per prova$/),
    ).toBeInTheDocument();
    expect(
      within(removed).getByText(/^Tolta il .* da Admin NEXUS: Esclusa per sbaglio$/),
    ).toBeInTheDocument();
    expect(within(removed).queryByRole('button')).not.toBeInTheDocument();

    const toggle = screen.getByRole('button', { name: 'Togli l’esclusione di Beta Servizi' });
    await user.click(toggle);
    expect(toggle).toHaveAttribute('aria-expanded', 'true');
    let form = screen.getByRole('form', { name: 'Togli l’esclusione di Beta Servizi' });
    await waitFor(() => expect(within(form).getByLabelText(/^Perché togli l’esclusione/)).toHaveFocus());
    await user.click(within(form).getByRole('button', { name: 'Conferma' }));
    expect(await within(form).findByText('Campo obbligatorio')).toBeInTheDocument();
    expect(removeExclusion).not.toHaveBeenCalled();
    await expectNoAxeViolations();

    // «Annulla» chiude il modulo e riporta il focus sul pulsante
    await user.click(within(form).getByRole('button', { name: 'Annulla' }));
    expect(
      screen.queryByRole('form', { name: 'Togli l’esclusione di Beta Servizi' }),
    ).not.toBeInTheDocument();
    await waitFor(() => expect(toggle).toHaveFocus());

    await user.click(toggle);
    form = screen.getByRole('form', { name: 'Togli l’esclusione di Beta Servizi' });
    await user.type(within(form).getByLabelText(/^Perché togli l’esclusione/), 'Ha ripreso ad assumere');
    await user.click(within(form).getByRole('button', { name: 'Conferma' }));

    const done = await screen.findByText(
      'Beta Servizi non è più esclusa: torna tra le mansioni compatibili.',
    );
    await waitFor(() => expect(done).toHaveFocus());
    expect(removeExclusion).toHaveBeenCalledWith(
      { id: 'T9', companyId: 'C2', reason: 'Ha ripreso ad assumere' },
      expect.anything(),
    );
    await expectNoAxeViolations();
  });

  it('Esclusioni: già tolta da un collega, l’avviso del server (US-606)', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchExclusions).mockResolvedValue([
      {
        companyId: 'C2',
        companyName: 'Beta Servizi',
        reason: 'Esito negativo',
        createdAt: '2026-11-20T10:00:00Z',
        authorName: 'Operatore Call Center',
      },
    ]);
    vi.mocked(removeExclusion).mockRejectedValue(
      new AxiosError('Conflict', '409', undefined, undefined, {
        status: 409,
        statusText: 'Conflict',
        headers: {},
        config: { headers: new AxiosHeaders() },
        data: {
          status: 409,
          message: 'Beta Servizi non è esclusa per la segnalazione n. 9: ricarica la pagina',
        },
      }),
    );
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'Togli l’esclusione di Beta Servizi' }));
    const form = screen.getByRole('form', { name: 'Togli l’esclusione di Beta Servizi' });
    await user.type(within(form).getByLabelText(/^Perché togli l’esclusione/), 'Ha ripreso ad assumere');
    await user.click(within(form).getByRole('button', { name: 'Conferma' }));

    const alert = await screen.findByText(/non è esclusa per la segnalazione n\. 9/);
    expect(alert).toHaveAttribute('role', 'alert');
    await waitFor(() => expect(alert).toHaveFocus());
  });

  it('Dettagli: "Proponi" dal dialogo apre la stessa conferma', async () => {
    const user = userEvent.setup();
    renderPage();

    await user.click(
      await screen.findByRole('button', { name: 'Dettagli Magazziniere presso Alfa Logistica' }),
    );
    const dialog = await screen.findByRole('dialog');
    await user.click(within(dialog).getByRole('button', { name: 'Proponi' }));

    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());
    await waitFor(() => expect(screen.getByRole('heading', { name: 'Conferma la proposta' })).toHaveFocus());
    expect(matchTicket).not.toHaveBeenCalled();
  });

  it('mansione appena bloccata: spiega il motivo', async () => {
    const user = userEvent.setup();
    vi.mocked(matchTicket).mockRejectedValue(
      new AxiosError('Conflict', '409', undefined, undefined, {
        status: 409,
        statusText: 'Conflict',
        headers: {},
        config: { headers: new AxiosHeaders() },
        data: { status: 409, message: 'La mansione «Magazziniere» non è più disponibile.' },
      }),
    );
    renderPage();
    await user.click(await screen.findByRole('button', { name: /^Proponi Magazziniere/ }));
    await user.click(screen.getByRole('button', { name: 'Conferma proposta' }));

    expect(
      await screen.findByText(/Proposta non riuscita: La mansione «Magazziniere» non è più disponibile/),
    ).toHaveFocus();
  });

  it('acquisita da un collega: si può lavorare e acquisire, l’assegnazione resta', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ assignedToMe: false, assignedOperatorName: 'Collega Due' }),
    );
    vi.mocked(takeOverTicket).mockResolvedValue(detail({ assignedToMe: true, version: 3 }));
    renderPage();

    expect(await screen.findByText(/acquisita da Collega Due/)).toBeInTheDocument();
    expect(screen.getByText('Puoi lavorarla anche tu: l’assegnazione resta al collega.')).toBeInTheDocument();
    expect(await screen.findByRole('heading', { name: 'Mansioni compatibili' })).toBeInTheDocument();
    await screen.findByRole('button', { name: /^Proponi Magazziniere/ });
    await expectNoAxeViolations();

    await user.click(screen.getByRole('button', { name: 'Acquisiscila tu' }));
    expect(await screen.findByText(/Ora la segnalazione è acquisita da te/)).toHaveFocus();
    expect(takeOverTicket).toHaveBeenCalledWith({ id: 'T9', version: 2 }, expect.anything());
  });

  it('non ancora acquisita: niente ricerca, rimanda alla coda', async () => {
    // come lo manda l'API: i campi vuoti sono omessi, non null
    const unassigned: Partial<TicketDetail> = detail({ assignedToMe: false });
    delete unassigned.assignedOperatorName;
    vi.mocked(fetchTicket).mockResolvedValue(unassigned as TicketDetail);
    renderPage();

    expect(
      await screen.findByText('Acquisisci la segnalazione dalla coda per poterla abbinare.'),
    ).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Mansioni compatibili' })).not.toBeInTheDocument();
    expect(fetchCompatibleJobSlots).not.toHaveBeenCalled();
    expect(screen.queryByRole('button', { name: /Acquisiscila tu/ })).not.toBeInTheDocument();
  });

  it('dopo l’abbinamento mostra la proposta e non la ricerca', async () => {
    vi.mocked(fetchTicket).mockResolvedValue(detail({ status: 'PROPOSTA_AZIENDA', proposal: alfa }));
    renderPage();

    const proposal = await screen.findByRole('region', { name: 'Proposta all’azienda' });
    expect(within(proposal).getByText('Alfa Logistica')).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Mansioni compatibili' })).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('Tutor della segnalazione: accetta la proposta con conferma e vede la scadenza', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchCurrentUser).mockResolvedValue({
      id: 'tutor1',
      username: 'tutor1',
      firstName: 'Tutor',
      lastName: 'Uno',
      roles: ['TUTOR'],
    });
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ status: 'PROPOSTA_AZIENDA', proposal: alfa, myTicket: true, assignedToMe: false }),
    );
    vi.mocked(acceptProposal).mockResolvedValue(
      detail({
        status: 'PROPOSTA_ACCOLTA',
        proposal: alfa,
        myTicket: true,
        version: 3,
        timerDeadline: '2026-11-03',
      }),
    );
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'Accetta la proposta' }));
    expect(screen.getByRole('heading', { name: 'Conferma l’accettazione' })).toHaveFocus();
    expect(screen.getByText(/parte il timer di 7 giorni lavorativi/)).toBeInTheDocument();
    await expectNoAxeViolations();
    await user.click(screen.getByRole('button', { name: 'Conferma accettazione' }));

    const outcome = await screen.findByText('Proposta accettata. Scadenza del timer: martedì 03/11/2026.');
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(acceptProposal).toHaveBeenCalledWith({ id: 'T9', version: 2 }, expect.anything());
  });

  it('Tutor della segnalazione: appuntamento fissato con nota, il timer si ferma', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchCurrentUser).mockResolvedValue({
      id: 'tutor1',
      username: 'tutor1',
      firstName: 'Tutor',
      lastName: 'Uno',
      roles: ['TUTOR'],
    });
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ status: 'PROPOSTA_ACCOLTA', proposal: alfa, myTicket: true, timerDeadline: '2026-11-03' }),
    );
    vi.mocked(appointmentSet).mockResolvedValue(
      detail({ status: 'APPUNTAMENTO', proposal: alfa, myTicket: true, version: 4 }),
    );
    renderPage();

    expect(screen.queryByRole('button', { name: 'Accetta la proposta' })).not.toBeInTheDocument();
    await user.click(await screen.findByRole('button', { name: 'Appuntamento fissato' }));
    expect(screen.getByRole('heading', { name: 'Conferma l’appuntamento' })).toHaveFocus();
    expect(screen.getByText(/con Alfa Logistica è fissato\? Il timer si ferma/)).toBeInTheDocument();
    await expectNoAxeViolations();
    await user.type(screen.getByLabelText(/^Note \(facoltative\)/), 'Giovedì alle 10');
    // come nella realtà: ricaricata, la segnalazione è già in "Appuntamento" e il pulsante sparisce
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ status: 'APPUNTAMENTO', proposal: alfa, myTicket: true, version: 4 }),
    );
    await user.click(screen.getByRole('button', { name: 'Conferma appuntamento' }));

    const outcome = await screen.findByText('Appuntamento registrato: il timer è fermo.');
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(appointmentSet).toHaveBeenCalledWith(
      { id: 'T9', version: 2, note: 'Giovedì alle 10' },
      expect.anything(),
    );
    // con l'appuntamento fissato si compila la scheda del tirocinio (US-1001)
    expect(await screen.findByRole('link', { name: 'Apri la scheda del tirocinio' })).toHaveAttribute(
      'href',
      '/segnalazioni/T9/tirocinio',
    );
  });

  it('Tutor della segnalazione: appuntamento fallito con causa; con "Altro" la nota è obbligatoria', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchCurrentUser).mockResolvedValue({
      id: 'tutor1',
      username: 'tutor1',
      firstName: 'Tutor',
      lastName: 'Uno',
      roles: ['TUTOR'],
    });
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ status: 'APPUNTAMENTO', proposal: alfa, myTicket: true }),
    );
    vi.mocked(appointmentFailed).mockResolvedValue(
      detail({ status: 'RIAPERTO', myTicket: true, version: 5 }),
    );
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'L’appuntamento non è andato a buon fine' }));
    expect(screen.getByRole('heading', { name: 'Registra l’esito dell’appuntamento' })).toHaveFocus();
    await expectNoAxeViolations();
    await user.selectOptions(screen.getByLabelText(/^Causa/), 'ALTRO');
    await user.click(screen.getByRole('button', { name: 'Conferma' }));
    expect(await screen.findByText('Campo obbligatorio')).toBeInTheDocument();
    expect(appointmentFailed).not.toHaveBeenCalled();

    await user.selectOptions(screen.getByLabelText(/^Causa/), 'BENEFICIARIO_RINUNCIA');
    // come nella realtà: ricaricata, la segnalazione è già riaperta e la sezione della proposta sparisce
    vi.mocked(fetchTicket).mockResolvedValue(detail({ status: 'RIAPERTO', myTicket: true, version: 5 }));
    await user.click(screen.getByRole('button', { name: 'Conferma' }));

    const outcome = await screen.findByText(/Esito registrato: la segnalazione è tornata all’operatore/);
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(appointmentFailed).toHaveBeenCalledWith(
      { id: 'T9', version: 2, cause: 'BENEFICIARIO_RINUNCIA', note: null, relaunch: false },
      expect.anything(),
    );
  });

  it('Tutor della segnalazione: appuntamento fallito con il rilancio in bacheca', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchCurrentUser).mockResolvedValue({
      id: 'tutor1',
      username: 'tutor1',
      firstName: 'Tutor',
      lastName: 'Uno',
      roles: ['TUTOR'],
    });
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ status: 'APPUNTAMENTO', proposal: alfa, myTicket: true }),
    );
    const reopened = detail({
      status: 'RIAPERTO',
      myTicket: true,
      version: 5,
      relaunchPostId: 'P7',
      relaunchPostNumber: 7,
      relaunchPostStatus: 'DRAFT',
    });
    vi.mocked(appointmentFailed).mockResolvedValue(reopened);
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'L’appuntamento non è andato a buon fine' }));
    const relaunch = screen.getByRole('checkbox', { name: 'Chiedi il rilancio della mansione in bacheca' });
    expect(relaunch).toHaveAccessibleDescription(/riservata al progetto GOL/);
    await user.selectOptions(screen.getByLabelText(/^Causa/), 'AZIENDA_NON_CONFERMA');
    await user.click(relaunch);
    vi.mocked(fetchTicket).mockResolvedValue(reopened);
    await user.click(screen.getByRole('button', { name: 'Conferma' }));

    const outcome = await screen.findByText(/il rilancio in bacheca è stato chiesto/);
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(vi.mocked(appointmentFailed).mock.calls[0][0]).toMatchObject({ relaunch: true });
    // il Tutor vede numero e stato dell'annuncio, senza link alla gestione della bacheca
    expect(
      await screen.findByText('Hai chiesto il rilancio della mansione in bacheca: annuncio #7 (bozza).'),
    ).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Annuncio #7' })).not.toBeInTheDocument();
  });

  it('Call Center: link alla bozza del rilancio', async () => {
    const reopened: Partial<TicketDetail> = detail({
      status: 'RIAPERTO',
      relaunchPostId: 'P7',
      relaunchPostNumber: 7,
      relaunchPostStatus: 'DRAFT',
    });
    vi.mocked(fetchTicket).mockResolvedValue(reopened as TicketDetail);
    renderPage();

    expect(await screen.findByRole('link', { name: 'Annuncio #7' })).toHaveAttribute('href', '/bacheca/P7');
    expect(screen.getByText(/Stato: Bozza/)).toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('corsia veloce in attesa: mansione dell’annuncio, approvazione con conferma, niente ricerca', async () => {
    const user = userEvent.setup();
    const pending = detail({ type: 'SPECIAL', fastTrack: true, boardPostId: 'P4', boardPostNumber: 4 });
    vi.mocked(fetchTicket).mockResolvedValue(pending);
    vi.mocked(fetchBoardPost).mockResolvedValue(
      boardPost(4, { id: 'P4', status: 'PUBLISHED', jobSlot: alfa }),
    );
    const proposed = detail({
      type: 'SPECIAL',
      status: 'PROPOSTA_AZIENDA',
      proposal: alfa,
      boardPostId: 'P4',
      boardPostNumber: 4,
      version: 3,
    });
    vi.mocked(approveFastTrack).mockResolvedValue(proposed);
    renderPage();

    const section = await screen.findByRole('region', { name: 'Corsia veloce: candidatura all’annuncio #4' });
    expect(await within(section).findByText('Alfa Logistica')).toBeInTheDocument();
    expect(fetchCompatibleJobSlots).not.toHaveBeenCalled();
    expect(
      screen.queryByText('Acquisisci la segnalazione dalla coda per poterla abbinare.'),
    ).not.toBeInTheDocument();
    await expectNoAxeViolations();

    await user.click(within(section).getByRole('button', { name: 'Approva la corsia veloce' }));
    expect(
      screen.getByRole('heading', { name: 'Approvare la corsia veloce della segnalazione n. 9?' }),
    ).toHaveFocus();
    // come nella realtà: ricaricata, la segnalazione è già una proposta e la sezione sparisce
    vi.mocked(fetchTicket).mockResolvedValue(proposed);
    await user.click(screen.getByRole('button', { name: 'Sì, approva e proponi' }));

    const outcome = await screen.findByText(
      'Corsia veloce approvata: proposta inviata a Alfa Logistica per «Magazziniere».',
    );
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(vi.mocked(approveFastTrack).mock.calls[0][0]).toEqual({ id: 'T9', version: 2 });
    await waitFor(() =>
      expect(screen.queryByRole('region', { name: /Corsia veloce/ })).not.toBeInTheDocument(),
    );
  });

  it('corsia veloce: rifiuto con motivo obbligatorio, poi lavorazione normale', async () => {
    const user = userEvent.setup();
    const pending = detail({ type: 'SPECIAL', fastTrack: true, boardPostId: 'P4', boardPostNumber: 4 });
    vi.mocked(fetchTicket).mockResolvedValue(pending);
    vi.mocked(fetchBoardPost).mockResolvedValue(
      boardPost(4, { id: 'P4', status: 'PUBLISHED', jobSlot: alfa }),
    );
    vi.mocked(fetchCompatibleJobSlots).mockResolvedValue([]);
    const declassed = detail({
      type: 'SPECIAL',
      fastTrack: false,
      boardPostId: 'P4',
      boardPostNumber: 4,
      version: 3,
    });
    vi.mocked(rejectFastTrack).mockResolvedValue(declassed);
    renderPage();

    const section = await screen.findByRole('region', { name: /Corsia veloce/ });
    await within(section).findByText('Alfa Logistica');
    // annullare riporta il focus al pulsante che ha aperto la domanda
    await user.click(within(section).getByRole('button', { name: 'Rifiuta la corsia veloce' }));
    expect(
      screen.getByRole('heading', { name: 'Rifiutare la corsia veloce della segnalazione n. 9?' }),
    ).toHaveFocus();
    await user.click(within(section).getByRole('button', { name: 'Annulla' }));
    await waitFor(() =>
      expect(within(section).getByRole('button', { name: 'Rifiuta la corsia veloce' })).toHaveFocus(),
    );

    await user.click(within(section).getByRole('button', { name: 'Rifiuta la corsia veloce' }));
    await user.click(screen.getByRole('button', { name: 'Sì, rifiuta' }));
    expect(await screen.findByText('Campo obbligatorio')).toBeInTheDocument();
    expect(rejectFastTrack).not.toHaveBeenCalled();
    await expectNoAxeViolations();

    await user.type(screen.getByLabelText(/^Motivo/), 'Serve il patentino del muletto');
    // come nella realtà: ricaricata, la segnalazione è una normale lavorazione
    vi.mocked(fetchTicket).mockResolvedValue(declassed);
    await user.click(screen.getByRole('button', { name: 'Sì, rifiuta' }));

    const outcome = await screen.findByText(
      'Corsia veloce rifiutata: la segnalazione continua in lavorazione normale e l’annuncio #4 torna candidabile.',
    );
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(vi.mocked(rejectFastTrack).mock.calls[0][0]).toEqual({
      id: 'T9',
      version: 2,
      reason: 'Serve il patentino del muletto',
    });
    // ora si cercano le compatibili come per le altre
    expect(await screen.findByRole('heading', { name: 'Mansioni compatibili' })).toBeInTheDocument();
    expect(screen.queryByRole('region', { name: /Corsia veloce/ })).not.toBeInTheDocument();
  });

  it('corsia veloce non ancora acquisita: si vede, ma si decide dopo l’acquisizione', async () => {
    const unassigned: Partial<TicketDetail> = detail({
      type: 'SPECIAL',
      fastTrack: true,
      boardPostId: 'P4',
      boardPostNumber: 4,
      assignedToMe: false,
    });
    delete unassigned.assignedOperatorName;
    vi.mocked(fetchTicket).mockResolvedValue(unassigned as TicketDetail);
    vi.mocked(fetchBoardPost).mockResolvedValue(
      boardPost(4, { id: 'P4', status: 'PUBLISHED', jobSlot: alfa }),
    );
    renderPage();

    const section = await screen.findByRole('region', { name: /Corsia veloce/ });
    expect(await within(section).findByText('Alfa Logistica')).toBeInTheDocument();
    expect(within(section).queryByRole('button')).not.toBeInTheDocument();
    expect(
      screen.getByText('Acquisisci la segnalazione dalla coda per poterla abbinare.'),
    ).toBeInTheDocument();
  });

  it('segnalazione speciale: annuncio della candidatura, link solo per il Call Center', async () => {
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ type: 'SPECIAL', fastTrack: false, boardPostId: 'P4', boardPostNumber: 4 }),
    );
    const { unmount } = renderPage();

    expect(await screen.findByRole('link', { name: 'Annuncio #4' })).toHaveAttribute('href', '/bacheca/P4');
    expect(screen.getByText('Candidatura dalla bacheca')).toBeInTheDocument();
    unmount();

    vi.mocked(fetchCurrentUser).mockResolvedValue({
      id: 'tutor1',
      username: 'tutor1',
      firstName: 'Tutor',
      lastName: 'Uno',
      roles: ['TUTOR'],
    });
    renderPage();
    expect(await screen.findByText('Annuncio #4')).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Annuncio #4' })).not.toBeInTheDocument();
  });

  it('tutoraggio collegato: Tutor e date, si apre nella scheda del beneficiario (US-1407)', async () => {
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ tutoring: { tutorName: 'Lucia Verdi', startedAt: '2026-11-01' } }),
    );
    const { unmount } = renderPage();

    const link = await screen.findByRole('link', {
      name: 'Con Lucia Verdi, dal 1 novembre 2026, apri la presa in carico nella scheda del beneficiario',
    });
    expect(link).toHaveTextContent('Con Lucia Verdi, dal 1 novembre 2026');
    expect(link).toHaveAttribute('href', `/beneficiari/${detail().beneficiary.id}`);
    expect(screen.getByText('Presa in carico collegata')).toBeInTheDocument();
    await expectNoAxeViolations();
    unmount();

    // chiuso: resta collegato (Q16)
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ tutoring: { tutorName: 'Lucia Verdi', startedAt: '2026-11-01', closedAt: '2026-11-25' } }),
    );
    renderPage();
    expect(
      await screen.findByText('Con Lucia Verdi, dal 1 novembre 2026 al 25 novembre 2026 (chiuso)'),
    ).toBeInTheDocument();
  });

  it('senza tutoraggio collegato non se ne parla', async () => {
    renderPage();
    expect(await screen.findByText('Beneficiario')).toBeInTheDocument();
    expect(screen.queryByText('Presa in carico collegata')).not.toBeInTheDocument();
  });

  it('Call Center: una segnalazione riaperta si abbina di nuovo', async () => {
    vi.mocked(fetchTicket).mockResolvedValue(detail({ status: 'RIAPERTO' }));
    renderPage();

    expect(await screen.findByRole('heading', { name: 'Mansioni compatibili' })).toBeInTheDocument();
    expect(
      await screen.findByRole('button', { name: 'Proponi Magazziniere presso Alfa Logistica' }),
    ).toBeInTheDocument();
  });

  it('Tutor della segnalazione: rifiuta la proposta con motivo obbligatorio', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchCurrentUser).mockResolvedValue({
      id: 'tutor1',
      username: 'tutor1',
      firstName: 'Tutor',
      lastName: 'Uno',
      roles: ['TUTOR'],
    });
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ status: 'PROPOSTA_AZIENDA', proposal: alfa, myTicket: true, assignedToMe: false }),
    );
    vi.mocked(rejectProposal).mockResolvedValue(detail({ status: 'RIAPERTO', myTicket: true, version: 3 }));
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'Rifiuta la proposta' }));
    expect(screen.getByRole('heading', { name: 'Rifiuta la proposta' })).toHaveFocus();
    expect(
      screen.getByText(/Alfa Logistica non sarà più proposta per questa segnalazione/),
    ).toBeInTheDocument();
    await expectNoAxeViolations();
    await user.click(screen.getByRole('button', { name: 'Conferma rifiuto' }));
    expect(await screen.findByText('Campo obbligatorio')).toBeInTheDocument();
    expect(rejectProposal).not.toHaveBeenCalled();

    await user.type(screen.getByLabelText(/^Motivo/), 'Orari incompatibili');
    vi.mocked(fetchTicket).mockResolvedValue(detail({ status: 'RIAPERTO', myTicket: true, version: 3 }));
    await user.click(screen.getByRole('button', { name: 'Conferma rifiuto' }));

    const outcome = await screen.findByText(/Proposta rifiutata: la segnalazione è tornata all’operatore/);
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(rejectProposal).toHaveBeenCalledWith(
      { id: 'T9', version: 2, reason: 'Orari incompatibili' },
      expect.anything(),
    );
  });

  it('collega o Call Center: nessuna accettazione; scadenza visibile dopo l’accettazione', async () => {
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ status: 'PROPOSTA_ACCOLTA', proposal: alfa, timerDeadline: '2026-11-03' }),
    );
    renderPage();

    const proposal = await screen.findByRole('region', { name: 'Proposta all’azienda' });
    expect(within(proposal).getByText('martedì 03/11/2026 (7 giorni lavorativi)')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Accetta la proposta' })).not.toBeInTheDocument();
  });

  it('scheda del tirocinio: solo il Tutor della segnalazione la apre', async () => {
    vi.mocked(fetchTicket).mockResolvedValue(detail({ status: 'APPUNTAMENTO', proposal: alfa }));
    renderPage();

    await screen.findByRole('region', { name: 'Proposta all’azienda' });
    expect(screen.queryByRole('link', { name: /scheda del tirocinio/ })).not.toBeInTheDocument();
  });

  it('report di restituzione: durante il tirocinio il Tutor lo compila, inviato lo leggono tutti', async () => {
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ status: 'IN_TIROCINIO', proposal: alfa, myTicket: true }),
    );
    const { unmount } = renderPage();
    expect(await screen.findByRole('link', { name: 'Compila il report di restituzione' })).toHaveAttribute(
      'href',
      '/segnalazioni/T9/restituzione',
    );
    await expectNoAxeViolations();
    unmount();

    // collega o Call Center: nessun collegamento al modulo, il report inviato in sola lettura
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({
        status: 'FORM_RESTITUZIONE',
        proposal: alfa,
        closureReport: {
          companySatisfaction: 4,
          beneficiarySatisfaction: 5,
          hired: true,
          hiringFormula: { id: 'F2', code: 'TEMPO_INDETERMINATO', name: 'Tempo indeterminato' },
          jobSlotStillAvailable: false,
          submittedAt: '2026-10-30T09:30:00Z',
          submittedBy: 'Mario Rossi',
        },
      }),
    );
    renderPage();
    const report = await screen.findByRole('region', { name: 'Report di restituzione' });
    expect(report).toHaveTextContent('Sì, con Tempo indeterminato');
    expect(screen.queryByRole('link', { name: /report di restituzione/ })).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('Call Center: approva la nuova tipologia con il nome corretto', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({
        status: 'IN_ATTESA_APPROVAZIONE',
        assignedOperatorName: null,
        assignedToMe: false,
        requestedJobCategory: null,
        requestedJobFreeText: 'Tecnico del suono',
      }),
    );
    vi.mocked(approveCategory).mockResolvedValue(
      detail({
        status: 'NUOVA',
        requestedJobCategory: { id: 'J9', code: 'TECNICO_AUDIO', name: 'Tecnico audio' },
      }),
    );
    renderPage();

    const section = await screen.findByRole('region', { name: 'Nuova tipologia da approvare' });
    expect(within(section).getByText(/proposto la tipologia «Tecnico del suono»/)).toBeInTheDocument();
    await expectNoAxeViolations();
    const name = within(section).getByLabelText(/^Nome della tipologia/);
    expect(name).toHaveValue('Tecnico del suono');
    await user.clear(name);
    await user.type(name, 'Tecnico audio');
    await user.click(within(section).getByRole('button', { name: 'Approva e aggiungi al catalogo' }));

    const outcome = await screen.findByText(/Tipologia «Tecnico audio» approvata/);
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(approveCategory).toHaveBeenCalledWith(
      { id: 'T9', name: 'Tecnico audio', version: 2 },
      expect.anything(),
    );
  });

  it('Call Center: usa una tipologia del catalogo con il motivo (obbligatorio)', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({
        status: 'IN_ATTESA_APPROVAZIONE',
        assignedOperatorName: null,
        assignedToMe: false,
        requestedJobCategory: null,
        requestedJobFreeText: 'Magazzino',
      }),
    );
    vi.mocked(rejectCategory).mockResolvedValue(detail({ status: 'NUOVA', requestedJobCategory: MAG }));
    renderPage();

    const section = await screen.findByRole('region', { name: 'Nuova tipologia da approvare' });
    await within(section).findByRole('option', { name: 'Magazziniere' });
    await user.selectOptions(within(section).getByLabelText(/^Tipologia del catalogo/), 'J1');
    await user.click(within(section).getByRole('button', { name: 'Usa questa tipologia' }));
    expect(await within(section).findByText('Campo obbligatorio')).toBeInTheDocument();
    expect(rejectCategory).not.toHaveBeenCalled();

    await user.type(within(section).getByLabelText(/^Motivo per il Tutor/), 'È già nel catalogo');
    await user.click(within(section).getByRole('button', { name: 'Usa questa tipologia' }));
    expect(await screen.findByText(/Tipologia cambiata in «Magazziniere»/)).toBeInTheDocument();
    expect(rejectCategory).toHaveBeenCalledWith(
      { id: 'T9', jobCategoryId: 'J1', reason: 'È già nel catalogo', version: 2 },
      expect.anything(),
    );
  });

  it('cronologia: azioni, cambi di stato, autori, dettagli e note in una lista ordinata', async () => {
    renderPage();

    const history = await screen.findByRole('region', { name: 'Cronologia' });
    const items = await within(history).findAllByRole('listitem');
    expect(items).toHaveLength(2);
    expect(items[0]).toHaveTextContent('Segnalazione inviata – stato «Nuova»');
    expect(items[0]).toHaveTextContent('Tutor Uno');
    expect(items[1]).toHaveTextContent('Acquisizione – da «Nuova» a «In lavorazione»');
    expect(items[1]).toHaveTextContent('Nota: Chiamato il tutor');
    // il ruolo con cui l'autore ha agito (US-119); l'evento senza ruoli, il solo nome
    expect(items[1]).toHaveTextContent(/· Operatore Call Center \(Operatore\)$/);
    expect(items[0]).toHaveTextContent(/· Tutor Uno$/);
    await expectNoAxeViolations();
  });

  it('Tutor: dettaglio e cronologia in sola lettura, senza ricerca né acquisizione', async () => {
    vi.mocked(fetchCurrentUser).mockResolvedValue({
      id: 'tutor1',
      username: 'tutor1',
      firstName: 'Tutor',
      lastName: 'Uno',
      roles: ['TUTOR'],
    });
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({ assignedToMe: false, assignedOperatorName: 'Operatore Call Center' }),
    );
    renderPage();

    expect(await screen.findByRole('region', { name: 'Cronologia' })).toBeInTheDocument();
    expect(screen.getByRole('region', { name: 'Dati della segnalazione' })).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Mansioni compatibili' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Acquisiscila tu' })).not.toBeInTheDocument();
    expect(fetchCompatibleJobSlots).not.toHaveBeenCalled();
    expect(screen.getByRole('link', { name: 'Torna alle segnalazioni' })).toHaveAttribute('href', '/');
    // il nome del beneficiario apre la sua scheda; il nome accessibile comincia con il testo visibile
    expect(
      screen.getByRole('link', { name: /^Bianchi Anna \(\d{4}\), apri la scheda del beneficiario$/ }),
    ).toHaveAttribute('href', '/beneficiari/B1');
  });

  it('mansione già assegnata a un altro tipo: avviso nella riga, nei dettagli e nella conferma (US-605)', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchCompatibleJobSlots).mockResolvedValue([
      {
        ...alfa,
        assignments: [
          { ticketNumber: 30, internshipType: { id: 'IT3', code: 'INCLUSIONE', name: 'Di inclusione' } },
        ],
      },
    ]);
    renderPage();

    const table = await screen.findByRole('table', { name: /Mansioni proponibili/ });
    expect(
      within(table).getByText('Già assegnata alla segnalazione n. 30 (Di inclusione)'),
    ).toBeInTheDocument();
    await expectNoAxeViolations();

    await user.click(screen.getByRole('button', { name: 'Dettagli Magazziniere presso Alfa Logistica' }));
    const dialog = await screen.findByRole('dialog', { name: '«Magazziniere» presso Alfa Logistica' });
    expect(
      within(dialog).getByText('Già assegnata alla segnalazione n. 30 (Di inclusione)'),
    ).toBeInTheDocument();
    await user.click(within(dialog).getByRole('button', { name: 'Proponi' }));

    expect(screen.getByRole('heading', { name: 'Conferma la proposta' })).toHaveFocus();
    expect(screen.getByRole('button', { name: 'Conferma proposta' })).toHaveAccessibleDescription(
      'Già assegnata alla segnalazione n. 30 (Di inclusione)',
    );
  });

  it('tipo di tirocinio non indicato: il Call Center lo vede e non può proporre (US-605)', async () => {
    vi.mocked(fetchTicket).mockResolvedValue(detail({ internshipType: undefined }));
    renderPage();

    expect(await screen.findByText(/Il tipo di tirocinio non è indicato/)).toBeInTheDocument();
    expect(screen.getByText('Non indicato')).toBeInTheDocument();
    expect(
      await screen.findByRole('button', { name: 'Proponi Magazziniere presso Alfa Logistica' }),
    ).toBeDisabled();
  });

  it('il Tutor corregge il tipo di tirocinio, con il focus sull’esito (US-605)', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchCurrentUser).mockResolvedValue({
      id: 'tutor1',
      username: 'tutor1',
      firstName: 'Tutor',
      lastName: 'Uno',
      roles: ['TUTOR'],
    });
    const inclusion = { id: 'IT3', code: 'INCLUSIONE', name: 'Di inclusione' };
    vi.mocked(fetchTicket).mockResolvedValue(
      detail({
        myTicket: true,
        canChangeInternshipType: true,
        internshipTypes: [{ id: 'IT2', code: 'EXTRACURRICULARE', name: 'Extracurriculare' }, inclusion],
      }),
    );
    vi.mocked(changeInternshipType)
      .mockRejectedValueOnce(
        new AxiosError('Bad Request', '400', undefined, undefined, {
          status: 400,
          statusText: 'Bad Request',
          headers: {},
          config: { headers: new AxiosHeaders() },
          data: {
            status: 400,
            fieldErrors: [
              {
                field: 'internshipTypeId',
                message: 'Sulla mansione «Magazziniere» c’è già la segnalazione n. 30 (Di inclusione)',
              },
            ],
          },
        }),
      )
      .mockResolvedValueOnce(detail({ internshipType: inclusion }));
    renderPage();

    expect(await screen.findByText('Extracurriculare')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Cambia il tipo' }));
    const select = screen.getByLabelText(/^Tipo di tirocinio/);
    await waitFor(() => expect(select).toHaveFocus());
    await user.selectOptions(select, 'IT3');
    await user.click(screen.getByRole('button', { name: 'Salva il tipo' }));
    expect(
      await screen.findByText('Sulla mansione «Magazziniere» c’è già la segnalazione n. 30 (Di inclusione)'),
    ).toBeInTheDocument();
    expect(select).toHaveAttribute('aria-invalid', 'true');
    await expectNoAxeViolations();

    await user.click(screen.getByRole('button', { name: 'Salva il tipo' }));
    const outcome = await screen.findByText('Tipo di tirocinio: Di inclusione.');
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(vi.mocked(changeInternshipType).mock.calls[1][0]).toEqual({ id: 'T9', internshipTypeId: 'IT3' });
  });

  describe('correzione di progetto e mansione (US-309)', () => {
    const POLIS = { id: 'P2', code: 'POLIS', name: 'POLIS', referrals: true, tutoring: false };
    const CAM = { id: 'J2', code: 'CAMERIERE', name: 'Cameriere di sala e addetto al servizio ai tavoli' };
    const EXTRA = { id: 'IT2', code: 'EXTRACURRICULARE', name: 'Extracurriculare' };

    beforeEach(() => {
      vi.mocked(fetchCurrentUser).mockResolvedValue({
        id: 'tutor1',
        username: 'tutor1',
        firstName: 'Tutor',
        lastName: 'Uno',
        roles: ['TUTOR'],
      });
      vi.mocked(fetchMyProjects).mockResolvedValue([
        { id: 'P1', code: 'GOL', name: 'GOL', referrals: true, tutoring: false },
        POLIS,
      ]);
      vi.mocked(fetchJobCategories).mockResolvedValue([MAG, CAM]);
      vi.mocked(fetchProjectInternshipTypes).mockResolvedValue([
        { id: 'IT1', code: 'CURRICULARE', name: 'Curriculare' },
        EXTRA,
      ]);
      vi.mocked(correctTicketRequest).mockReset();
    });

    it('il Tutor cambia progetto e mansione: sede e tipo del progetto nuovo, esito con il focus', async () => {
      const user = userEvent.setup();
      vi.mocked(fetchTicket).mockResolvedValue(
        detail({
          status: 'NUOVA',
          myTicket: true,
          canCorrectRequest: true,
          canCorrectProject: true,
          assignedOperatorName: null,
          assignedToMe: false,
          competenceSite: { id: 'S9', code: 'EMPOLI', name: 'Empoli' },
        }),
      );
      vi.mocked(correctTicketRequest).mockResolvedValue(
        detail({ project: POLIS, requestedJobCategory: CAM, canCorrectRequest: true }),
      );
      renderPage();

      await user.click(await screen.findByRole('button', { name: 'Correggi progetto e mansione' }));
      const form = screen.getByRole('form', { name: 'Correzione di progetto e mansione' });
      const project = within(form).getByRole('combobox', { name: /^Progetto/ });
      await waitFor(() => expect(project).toHaveFocus());
      expect(project).toHaveValue('P1');
      expect(within(form).getByRole('combobox', { name: /^Mansione richiesta/ })).toHaveValue('J1');
      // con lo stesso progetto sede e tipo restano: niente campi
      expect(within(form).queryByRole('combobox', { name: /^Sede di competenza/ })).toBeNull();
      expect(within(form).queryByRole('combobox', { name: /^Tipo di tirocinio/ })).toBeNull();

      await user.selectOptions(project, 'P2');
      const site = await within(form).findByRole('combobox', { name: /^Sede di competenza/ });
      // il tipo della segnalazione resta, perché il progetto nuovo lo ammette
      await waitFor(() =>
        expect(within(form).getByRole('combobox', { name: /^Tipo di tirocinio/ })).toHaveValue('IT2'),
      );
      await user.click(within(form).getByRole('button', { name: 'Salva la correzione' }));
      const summary = await within(form).findByRole('alert');
      expect(summary).toHaveTextContent('Sede di competenza: Campo obbligatorio');
      expect(correctTicketRequest).not.toHaveBeenCalled();
      await expectNoAxeViolations();

      await user.selectOptions(site, 'S2');
      await user.selectOptions(within(form).getByRole('combobox', { name: /^Mansione richiesta/ }), 'J2');
      await user.click(within(form).getByRole('button', { name: 'Salva la correzione' }));
      await waitFor(() =>
        expect(vi.mocked(correctTicketRequest).mock.calls[0][0]).toEqual({
          id: 'T9',
          form: {
            version: 2,
            projectId: 'P2',
            jobCategoryId: 'J2',
            jobFreeText: null,
            competenceSiteId: 'S2',
            internshipTypeId: 'IT2',
          },
        }),
      );
      const outcome = await screen.findByText(
        'Correzione salvata: progetto POLIS, mansione Cameriere di sala e addetto al servizio ai tavoli.',
      );
      await waitFor(() => expect(outcome).toHaveFocus());
      expect(screen.queryByRole('form', { name: 'Correzione di progetto e mansione' })).toBeNull();
    });

    it('progetti con le segnalazioni accese, più quello di oggi anche se le ha spente (US-1401)', async () => {
      const user = userEvent.setup();
      vi.mocked(fetchMyProjects).mockResolvedValue([
        { id: 'P1', code: 'GOL', name: 'GOL', referrals: false, tutoring: true },
        POLIS,
        { id: 'P3', code: 'ALISEO', name: 'ALISEO', referrals: false, tutoring: true },
      ]);
      vi.mocked(fetchTicket).mockResolvedValue(
        detail({
          status: 'NUOVA',
          myTicket: true,
          canCorrectRequest: true,
          canCorrectProject: true,
          assignedOperatorName: null,
          assignedToMe: false,
        }),
      );
      renderPage();

      await user.click(await screen.findByRole('button', { name: 'Correggi progetto e mansione' }));
      const form = screen.getByRole('form', { name: 'Correzione di progetto e mansione' });
      const project = within(form).getByRole('combobox', { name: /^Progetto/ });
      expect(project).toHaveValue('P1');
      expect(
        within(project)
          .getAllByRole('option')
          .map((o) => o.textContent),
      ).toEqual(expect.arrayContaining(['GOL', 'POLIS']));
      expect(within(project).queryByRole('option', { name: 'ALISEO' })).toBeNull();
    });

    it('nuova tipologia in attesa: si corregge il testo; un rifiuto del server si annuncia', async () => {
      const user = userEvent.setup();
      vi.mocked(fetchTicket).mockResolvedValue(
        detail({
          status: 'IN_ATTESA_APPROVAZIONE',
          requestedJobCategory: null,
          requestedJobFreeText: 'Adetto al banco',
          myTicket: true,
          canCorrectRequest: true,
          canCorrectProject: true,
        }),
      );
      vi.mocked(correctTicketRequest).mockRejectedValue(
        new AxiosError('409', 'ERR_BAD_REQUEST', undefined, undefined, {
          status: 409,
          statusText: 'Conflict',
          headers: new AxiosHeaders(),
          config: { headers: new AxiosHeaders() },
          data: {
            status: 409,
            message: 'Dopo la proposta all’azienda progetto e mansione non si correggono più',
          },
        }),
      );
      renderPage();

      await user.click(await screen.findByRole('button', { name: 'Correggi progetto e mansione' }));
      const text = await screen.findByRole('textbox', { name: /^Nuova tipologia di mansione/ });
      expect(text).toHaveValue('Adetto al banco');
      expect(screen.queryByRole('combobox', { name: /^Mansione richiesta/ })).toBeNull();
      await user.clear(text);
      await user.type(text, '  Addetto al banco del pesce ');
      await user.click(screen.getByRole('button', { name: 'Salva la correzione' }));
      await waitFor(() =>
        expect(vi.mocked(correctTicketRequest).mock.calls[0][0].form).toEqual({
          version: 2,
          projectId: 'P1',
          jobCategoryId: null,
          jobFreeText: 'Addetto al banco del pesce',
          competenceSiteId: null,
          internshipTypeId: null,
        }),
      );
      const refusal = await screen.findByRole('alert');
      expect(refusal).toHaveTextContent(
        'Dopo la proposta all’azienda progetto e mansione non si correggono più',
      );
      await waitFor(() => expect(refusal).toHaveFocus());
    });

    it('riaperta: si corregge solo la mansione, il progetto resta', async () => {
      const user = userEvent.setup();
      vi.mocked(fetchTicket).mockResolvedValue(
        detail({ status: 'RIAPERTO', myTicket: true, canCorrectRequest: true }),
      );
      vi.mocked(correctTicketRequest).mockResolvedValue(
        detail({ status: 'RIAPERTO', requestedJobCategory: CAM, canCorrectRequest: true }),
      );
      renderPage();

      await user.click(await screen.findByRole('button', { name: 'Correggi la mansione' }));
      const form = screen.getByRole('form', { name: 'Correzione della mansione' });
      expect(form).toHaveTextContent('il progetto resta GOL');
      expect(within(form).queryByRole('combobox', { name: /^Progetto/ })).toBeNull();
      const job = within(form).getByRole('combobox', { name: /^Mansione richiesta/ });
      await waitFor(() => expect(job).toHaveFocus());
      await user.selectOptions(job, 'J2');
      await user.click(within(form).getByRole('button', { name: 'Salva la correzione' }));
      await waitFor(() =>
        expect(vi.mocked(correctTicketRequest).mock.calls[0][0].form).toEqual({
          version: 2,
          projectId: 'P1',
          jobCategoryId: 'J2',
          jobFreeText: null,
          competenceSiteId: null,
          internshipTypeId: null,
        }),
      );
      const outcome = await screen.findByText(
        'Correzione salvata: mansione Cameriere di sala e addetto al servizio ai tavoli.',
      );
      await waitFor(() => expect(outcome).toHaveFocus());
      await expectNoAxeViolations();
    });

    it('nuova: si corregge la mansione, il progetto della presa in carico non si cambia (US-1414)', async () => {
      const user = userEvent.setup();
      vi.mocked(fetchTicket).mockResolvedValue(
        detail({ status: 'NUOVA', myTicket: true, canCorrectRequest: true, canCorrectProject: false }),
      );
      renderPage();

      await user.click(await screen.findByRole('button', { name: 'Correggi la mansione' }));
      const form = screen.getByRole('form', { name: 'Correzione della mansione' });
      expect(form).toHaveTextContent('Il progetto è quello della presa in carico, GOL, e non si cambia.');
      expect(form).not.toHaveTextContent('riaperta');
      expect(within(form).queryByRole('combobox', { name: /^Progetto/ })).toBeNull();
      await expectNoAxeViolations();
    });

    it('annullando il focus torna sul comando; senza permesso nessun comando', async () => {
      const user = userEvent.setup();
      vi.mocked(fetchTicket).mockResolvedValue(
        detail({ myTicket: true, canCorrectRequest: true, canCorrectProject: true }),
      );
      const { unmount } = renderPage();
      await user.click(await screen.findByRole('button', { name: 'Correggi progetto e mansione' }));
      await user.click(await screen.findByRole('button', { name: 'Annulla' }));
      await waitFor(() =>
        expect(screen.getByRole('button', { name: 'Correggi progetto e mansione' })).toHaveFocus(),
      );
      unmount();

      vi.mocked(fetchTicket).mockResolvedValue(detail({ myTicket: true, status: 'PROPOSTA_AZIENDA' }));
      renderPage();
      expect(await screen.findByText('Magazziniere')).toBeInTheDocument();
      expect(screen.queryByRole('button', { name: 'Correggi progetto e mansione' })).toBeNull();
    });
  });

  describe('nota dell’appuntamento (US-804)', () => {
    const tutorUser = {
      id: 'tutor1',
      username: 'tutor1',
      firstName: 'Tutor',
      lastName: 'Uno',
      roles: ['TUTOR'] as CurrentUser['roles'],
    };

    beforeEach(() => {
      vi.mocked(correctAppointmentNote).mockReset();
    });

    it('il Tutor la corregge: obbligatoria, esito con il focus', async () => {
      const user = userEvent.setup();
      vi.mocked(fetchCurrentUser).mockResolvedValue(tutorUser);
      vi.mocked(fetchTicket).mockResolvedValue(
        detail({
          status: 'APPUNTAMENTO',
          proposal: alfa,
          myTicket: true,
          appointmentNote: 'Giovedì alle 10',
          canCorrectAppointmentNote: true,
        }),
      );
      vi.mocked(correctAppointmentNote).mockResolvedValue(
        detail({
          status: 'APPUNTAMENTO',
          proposal: alfa,
          myTicket: true,
          appointmentNote: 'Venerdì alle 11',
          canCorrectAppointmentNote: true,
          version: 3,
        }),
      );
      renderPage();

      const proposal = await screen.findByRole('region', { name: 'Proposta all’azienda' });
      expect(within(proposal).getByText('Giovedì alle 10')).toBeInTheDocument();
      await user.click(within(proposal).getByRole('button', { name: 'Correggi la nota dell’appuntamento' }));
      const form = within(proposal).getByRole('form', { name: 'Correzione della nota dell’appuntamento' });
      const note = within(form).getByRole('textbox', { name: /^Nota dell’appuntamento/ });
      await waitFor(() => expect(note).toHaveFocus());
      expect(note).toHaveValue('Giovedì alle 10');

      await user.clear(note);
      await user.click(within(form).getByRole('button', { name: 'Salva la nota' }));
      expect(await within(form).findByText('Campo obbligatorio')).toBeInTheDocument();
      expect(note).toHaveAttribute('aria-invalid', 'true');
      expect(correctAppointmentNote).not.toHaveBeenCalled();
      await expectNoAxeViolations();

      await user.type(note, ' Venerdì alle 11 ');
      await user.click(within(form).getByRole('button', { name: 'Salva la nota' }));
      await waitFor(() =>
        expect(vi.mocked(correctAppointmentNote).mock.calls[0][0]).toEqual({
          id: 'T9',
          form: { version: 2, note: 'Venerdì alle 11' },
        }),
      );
      const outcome = await screen.findByText('Nota dell’appuntamento corretta.');
      await waitFor(() => expect(outcome).toHaveFocus());
    });

    it('un rifiuto del server si annuncia; annullando il focus torna sul comando', async () => {
      const user = userEvent.setup();
      vi.mocked(fetchCurrentUser).mockResolvedValue(tutorUser);
      vi.mocked(fetchTicket).mockResolvedValue(
        detail({ status: 'APPUNTAMENTO', proposal: alfa, myTicket: true, canCorrectAppointmentNote: true }),
      );
      vi.mocked(correctAppointmentNote).mockRejectedValue(
        new AxiosError('409', 'ERR_BAD_REQUEST', undefined, undefined, {
          status: 409,
          statusText: 'Conflict',
          headers: new AxiosHeaders(),
          config: { headers: new AxiosHeaders() },
          data: { status: 409, message: 'La segnalazione n. 9 è cambiata nel frattempo: ricarica la pagina' },
        }),
      );
      renderPage();

      const toggle = await screen.findByRole('button', { name: 'Correggi la nota dell’appuntamento' });
      await user.click(toggle);
      await user.click(screen.getByRole('button', { name: 'Annulla' }));
      await waitFor(() =>
        expect(screen.getByRole('button', { name: 'Correggi la nota dell’appuntamento' })).toHaveFocus(),
      );

      await user.click(screen.getByRole('button', { name: 'Correggi la nota dell’appuntamento' }));
      // senza nota iniziale il campo parte vuoto
      const note = screen.getByRole('textbox', { name: /^Nota dell’appuntamento/ });
      expect(note).toHaveValue('');
      await user.type(note, 'Venerdì alle 11');
      await user.click(screen.getByRole('button', { name: 'Salva la nota' }));
      const alert = await screen.findByRole('alert');
      expect(alert).toHaveTextContent('è cambiata nel frattempo: ricarica la pagina');
      await waitFor(() => expect(alert).toHaveFocus());
    });

    it('l’operatore vede la nota in vigore, senza comando; senza nota lo dice', async () => {
      vi.mocked(fetchTicket).mockResolvedValue(
        detail({ status: 'APPUNTAMENTO', proposal: alfa, appointmentNote: 'Venerdì alle 11' }),
      );
      const { unmount } = renderPage();
      const proposal = await screen.findByRole('region', { name: 'Proposta all’azienda' });
      expect(within(proposal).getByText('Venerdì alle 11')).toBeInTheDocument();
      expect(
        within(proposal).queryByRole('button', { name: 'Correggi la nota dell’appuntamento' }),
      ).toBeNull();
      unmount();

      vi.mocked(fetchTicket).mockResolvedValue(detail({ status: 'APPUNTAMENTO', proposal: alfa }));
      renderPage();
      expect(await screen.findByText('Nessuna nota')).toBeInTheDocument();
    });
  });
});
