import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  chooseCompanyRegistry,
  fetchCompany,
  setCompanyActive,
  updateCompany,
  type Company,
  type CompanyRegistry,
} from '@/config/api/companyApi';
import { CompanyEditPage } from '@/pages/CompanyEditPage/CompanyEditPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/jobSlotApi', () => ({
  fetchJobSlots: vi.fn().mockResolvedValue([]),
  createJobSlot: vi.fn(),
  updateJobSlot: vi.fn(),
  setJobSlotActive: vi.fn(),
}));
vi.mock('@/config/api/companyHistoryApi', () => ({
  fetchCompanyHistory: vi.fn().mockResolvedValue({
    summary: {
      proposals: 0,
      accepted: 0,
      failedAppointments: 0,
      internships: 0,
      hirings: 0,
      negativeOutcomes: 0,
    },
    events: [],
  }),
}));
vi.mock('@/config/api/companyLegalDataApi', () => ({
  fetchLegalRepresentative: vi.fn().mockResolvedValue(null),
  saveLegalRepresentative: vi.fn(),
  fetchAtecoCodes: vi.fn().mockResolvedValue([]),
  addAtecoCode: vi.fn(),
  removeAtecoCode: vi.fn(),
}));
vi.mock('@/config/api/companyNoteApi', () => ({
  fetchCompanyNotes: vi.fn().mockResolvedValue([]),
  addCompanyNote: vi.fn(),
}));
vi.mock('@/config/api/referenceApi', () => ({
  fetchZones: vi.fn().mockResolvedValue([]),
  fetchJobCategories: vi.fn().mockResolvedValue([]),
  fetchBusinessCategories: vi.fn().mockResolvedValue([]),
  fetchContactRoles: vi.fn().mockResolvedValue([{ id: 'R13', code: 'TITOLARE', name: 'Titolare' }]),
  fetchMyProjects: vi.fn(),
  fetchProjects: vi.fn(),
}));
vi.mock('@/config/api/companyApi', async (importOriginal) => ({
  // le regole vere sui dati del Registro Imprese, funzioni finte
  ...(await importOriginal<object>()),
  searchCompanies: vi.fn(),
  fetchCompany: vi.fn(),
  createCompany: vi.fn(),
  updateCompany: vi.fn(),
  setCompanyActive: vi.fn(),
  chooseCompanyRegistry: vi.fn(),
}));

const rossi: Company = {
  id: 'C1',
  name: 'Officina Rossi',
  vatCode: '12345678901',
  legalAddress: 'Via Roma 1',
  contacts: [{ name: 'Paola Neri', role: { id: 'R13', code: 'TITOLARE', name: 'Titolare' } }],
  phone: null,
  email: null,
  active: true,
  version: 3,
  updatedAt: '2026-10-02T08:00:00Z',
};

const renderPage = () =>
  renderRoutes({
    routes: [
      {
        path: '/aziende/:id',
        element: (
          <main>
            <CompanyEditPage />
          </main>
        ),
      },
    ],
    initialPath: '/aziende/C1',
  });

describe('<CompanyEditPage>', () => {
  beforeEach(() => {
    vi.mocked(fetchCompany).mockResolvedValue(rossi);
    vi.mocked(updateCompany).mockReset();
    vi.mocked(setCompanyActive).mockReset();
    vi.mocked(chooseCompanyRegistry).mockReset();
  });

  it('modifica con la versione vista e annuncia il salvataggio', async () => {
    const user = userEvent.setup();
    vi.mocked(updateCompany).mockResolvedValue({ ...rossi, name: 'Officina Rossi S.r.l.', version: 4 });
    renderPage();

    const name = await screen.findByLabelText(/^Ragione sociale/);
    expect(name).toHaveValue('Officina Rossi');
    // un solo ritorno all'elenco, sopra il titolo, nell'intestazione fissa della scheda (US-1312)
    const back = screen.getByRole('link', { name: 'Torna all’elenco delle aziende' });
    const heading = screen.getByRole('heading', { level: 1 });
    expect(back.compareDocumentPosition(heading)).toBe(Node.DOCUMENT_POSITION_FOLLOWING);
    expect(back.closest('[data-page-header]')).toBe(heading.closest('[data-page-header]'));
    await user.clear(name);
    await user.type(name, 'Officina Rossi S.r.l.');
    await user.click(screen.getByRole('button', { name: 'Salva modifiche' }));

    const outcome = await screen.findByText('Modifiche salvate.');
    await waitFor(() => expect(outcome).toHaveFocus());
    expect(vi.mocked(updateCompany).mock.calls[0][0]).toMatchObject({
      id: 'C1',
      payload: {
        name: 'Officina Rossi S.r.l.',
        version: 3,
        // i referenti tornano com'erano (US-510)
        contacts: [{ name: 'Paola Neri', roleId: 'R13', phone: null, mobile: null, email: null }],
      },
    });
    await expectNoAxeViolations();
  });

  it('azienda da completare: dice quali dati mancano e non mostra gli zeri (US-508)', async () => {
    vi.mocked(fetchCompany).mockResolvedValue({
      ...rossi,
      name: 'Azienda senza nome n. 1234',
      vatCode: '00000000000',
      missingData: ['NAME', 'VAT_CODE'],
    });
    renderPage();

    expect(await screen.findByText(/^P\.IVA da completare · Attiva$/)).toBeInTheDocument();
    expect(
      screen.getByText(
        'Da completare: mancano la ragione sociale e la partita IVA, che il database attuale non aveva. Inseriscile nei dati dell’azienda e salva.',
      ),
    ).toBeInTheDocument();
    expect(screen.queryByText(/00000000000/)).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('azienda senza partita IVA: un dato solo', async () => {
    vi.mocked(fetchCompany).mockResolvedValue({
      ...rossi,
      vatCode: '00000000000',
      missingData: ['VAT_CODE'],
    });
    renderPage();

    expect(
      await screen.findByText(
        'Da completare: manca la partita IVA, che il database attuale non aveva. Inseriscila nei dati dell’azienda e salva.',
      ),
    ).toBeInTheDocument();
    expect(screen.getByLabelText(/^Ragione sociale/)).toHaveValue('Officina Rossi');
  });

  it('disattiva e, se il server rifiuta, mostra il motivo', async () => {
    const user = userEvent.setup();
    vi.mocked(setCompanyActive)
      .mockResolvedValueOnce({ ...rossi, active: false, version: 4 })
      .mockRejectedValueOnce(
        new AxiosError('Conflict', '409', undefined, undefined, {
          status: 409,
          statusText: 'Conflict',
          headers: {},
          config: { headers: new AxiosHeaders() },
          data: {
            status: 409,
            message:
              'Non si può disattivare l’azienda: la mansione «Magazziniere» è bloccata dalla segnalazione n. 30',
          },
        }),
      );
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'Disattiva azienda' }));
    expect(await screen.findByText('Azienda disattivata.')).toHaveFocus();
    expect(setCompanyActive).toHaveBeenCalledWith({ id: 'C1', version: 3, active: false }, expect.anything());

    await user.click(await screen.findByRole('button', { name: 'Riattiva azienda' }));
    // il motivo del rifiuto arriva dal server (US-504)
    expect(await screen.findByText(/bloccata dalla segnalazione n\. 30/)).toHaveFocus();
  });

  describe('Registro Imprese (US-516)', () => {
    const registry: CompanyRegistry = {
      vatCode: '01234567890',
      name: 'OFFICINA ROSSI 2 S.N.C.',
      town: 'SESTO FIORENTINO',
      cancelled: true,
      outcome: 'PROPOSED',
    };
    const proposed: Company = { ...rossi, vatCode: '00000000000', missingData: ['VAT_CODE'], registry };

    it('proposta da valutare: «Usa questa partita IVA» con la versione vista', async () => {
      const user = userEvent.setup();
      vi.mocked(fetchCompany).mockResolvedValue(proposed);
      vi.mocked(chooseCompanyRegistry).mockResolvedValue({
        ...proposed,
        vatCode: '01234567890',
        missingData: [],
        registry: { ...registry, outcome: 'APPLIED' },
        version: 4,
      });
      renderPage();

      const section = await screen.findByRole('region', { name: 'Partita IVA dal Registro Imprese' });
      expect(section).toHaveTextContent('OFFICINA ROSSI 2 S.N.C.');
      expect(section).toHaveTextContent('SESTO FIORENTINO');
      expect(section).toHaveTextContent('Cancellata nel Registro Imprese');
      await expectNoAxeViolations();
      await user.click(screen.getByRole('button', { name: 'Usa questa partita IVA' }));

      expect(await screen.findByText('Partita IVA dal Registro Imprese inserita.')).toHaveFocus();
      expect(chooseCompanyRegistry).toHaveBeenCalledWith(
        { id: 'C1', version: 3, choice: 'accept' },
        expect.anything(),
      );
      // la proposta non c'è più, la partita IVA viene dal Registro
      expect(
        screen.queryByRole('region', { name: 'Partita IVA dal Registro Imprese' }),
      ).not.toBeInTheDocument();
      expect(
        screen.getByText(/P\.IVA 01234567890 dal Registro Imprese \(«OFFICINA ROSSI 2 S\.N\.C\.»\)/),
      ).toBeVisible();
    });

    it('«Non è lei»: la proposta sparisce e l’azienda resta da completare', async () => {
      const user = userEvent.setup();
      vi.mocked(fetchCompany).mockResolvedValue(proposed);
      vi.mocked(chooseCompanyRegistry).mockResolvedValue({
        ...proposed,
        registry: { ...registry, outcome: 'REJECTED' },
        version: 4,
      });
      renderPage();

      await user.click(await screen.findByRole('button', { name: 'Non è lei' }));

      expect(await screen.findByText('Proposta tolta: l’azienda resta da completare.')).toHaveFocus();
      expect(chooseCompanyRegistry).toHaveBeenCalledWith(
        { id: 'C1', version: 3, choice: 'reject' },
        expect.anything(),
      );
      expect(
        screen.queryByRole('region', { name: 'Partita IVA dal Registro Imprese' }),
      ).not.toBeInTheDocument();
      expect(screen.getByText(/^P\.IVA da completare · Attiva$/)).toBeInTheDocument();
    });

    it('proposta già valutata da un collega: il messaggio del server', async () => {
      const user = userEvent.setup();
      vi.mocked(fetchCompany).mockResolvedValue(proposed);
      vi.mocked(chooseCompanyRegistry).mockRejectedValue(
        new AxiosError('Conflict', '409', undefined, undefined, {
          status: 409,
          statusText: 'Conflict',
          headers: {},
          config: { headers: new AxiosHeaders() },
          data: {
            status: 409,
            message: 'L’azienda è stata modificata nel frattempo: ricarica la pagina e riprova',
          },
        }),
      );
      renderPage();

      await user.click(await screen.findByRole('button', { name: 'Usa questa partita IVA' }));
      expect(await screen.findByText(/ricarica la pagina e riprova/)).toHaveFocus();
    });

    it('partita IVA trascritta da una società cancellata: Registro, nome, stato e fonte', async () => {
      vi.mocked(fetchCompany).mockResolvedValue({
        ...rossi,
        vatCode: '01234567890',
        registry: { ...registry, outcome: 'APPLIED' },
      });
      renderPage();

      // «Cancellata nel Registro Imprese» è in grassetto, in un elemento suo
      const line = (await screen.findByText(/dal Registro Imprese/)).closest('p');
      expect(line).toHaveTextContent(
        'P.IVA 01234567890 dal Registro Imprese («OFFICINA ROSSI 2 S.N.C.») · Cancellata nel Registro Imprese · Attiva',
      );
      expect(screen.getByText('Fonte: Registro Imprese, dati ad elevato valore (CC BY 4.0)')).toBeVisible();
      expect(
        screen.queryByRole('region', { name: 'Partita IVA dal Registro Imprese' }),
      ).not.toBeInTheDocument();
      await expectNoAxeViolations();
    });

    it('partita IVA cambiata a mano: niente Registro accanto', async () => {
      vi.mocked(fetchCompany).mockResolvedValue({
        ...rossi,
        registry: { ...registry, outcome: 'APPLIED' },
      });
      renderPage();

      expect(await screen.findByText(/^P\.IVA 12345678901 · Attiva$/)).toBeInTheDocument();
      expect(screen.queryByText(/Registro Imprese/)).not.toBeInTheDocument();
    });
  });
});
