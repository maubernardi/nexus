import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import type { InitialEntry } from 'react-router';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  deleteBeneficiaryCv,
  downloadBeneficiaryCv,
  fetchBeneficiary,
  uploadBeneficiaryCv,
  type Beneficiary,
} from '@/config/api/beneficiaryApi';
import { BeneficiaryPage } from '@/pages/BeneficiaryPage/BeneficiaryPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/beneficiaryApi', () => ({
  fetchBeneficiary: vi.fn(),
  uploadBeneficiaryCv: vi.fn(),
  deleteBeneficiaryCv: vi.fn(),
  downloadBeneficiaryCv: vi.fn(),
  CV_MAX_BYTES: 5 * 1024 * 1024,
}));

const mario: Beneficiary = {
  id: 'B1',
  firstName: 'Mario',
  lastName: 'Rossi',
  birthYear: 1998,
  gender: 'M',
  nationality: 'IT',
  citizenship: null,
  residenceZone: { id: 'Z1', code: 'NOVOLI', name: 'Firenze Novoli' },
  hasDrivingLicense: true,
  licenseTypes: ['B'],
  hasVehicle: false,
  transportMode: null,
  hasLaw68: true,
  educationLevel: null,
  constraints: null,
  languages: [{ language: 'en', level: 'B1' }],
  createdAt: '2026-10-01T08:00:00Z',
  ownerTutorName: 'Tutor Uno',
  editable: true,
  careAgencyLocked: false,
  caseManagerRequired: false,
  tutoring: { startProjects: [], startable: false, closable: false, history: [], careAgencyMissing: false },
};

const renderPage = (initialPath: InitialEntry = '/beneficiari/B1') =>
  renderRoutes({
    routes: [
      {
        path: '/beneficiari/:id',
        element: (
          <main>
            <BeneficiaryPage />
          </main>
        ),
      },
    ],
    initialPath,
  });

describe('<BeneficiaryPage>', () => {
  beforeEach(() => {
    vi.mocked(fetchBeneficiary).mockClear();
  });

  it('tutoraggio in corso, con l’esito dell’avvio dalla ricerca per codice fiscale (US-1403)', async () => {
    vi.mocked(fetchBeneficiary).mockResolvedValue({
      ...mario,
      tutoring: {
        open: {
          projectName: 'GOL',
          tutorName: 'Tutor Uno',
          startedAt: '2026-12-02',
          mine: true,
          diary: true,
        },
        startProjects: [{ id: 'P1', code: 'GOL', name: 'GOL' }],
        startable: false,
        closable: false,
        history: [],
        careAgencyMissing: false,
      },
    });
    renderPage({ pathname: '/beneficiari/B1', state: { tutoringStarted: true } });

    expect(await screen.findByText('Preso in carico: ora segui tu Mario Rossi.')).toHaveFocus();
    expect(screen.getByRole('heading', { level: 2, name: 'Presa in carico' })).toBeInTheDocument();
    expect(
      screen.getByText('Lo hai in carico tu, nel progetto GOL, dal 2 dicembre 2026.'),
    ).toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('mostra i dati in testo e, al proprietario, il link di modifica', async () => {
    vi.mocked(fetchBeneficiary).mockResolvedValue(mario);
    renderPage();

    expect(await screen.findByRole('heading', { level: 1, name: 'Mario Rossi' })).toBeInTheDocument();
    expect(screen.getByText('Inserito da Tutor Uno')).toBeInTheDocument();
    expect(screen.getByText('Italia')).toBeInTheDocument();
    expect(screen.getByText('inglese (B1 – Intermedio)', { exact: false })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Modifica' })).toHaveAttribute(
      'href',
      '/beneficiari/B1/modifica',
    );
    await expectNoAxeViolations();
  });

  it('codice fiscale: c’è, oppure «da inserire» con l’invito alla modifica (US-207)', async () => {
    vi.mocked(fetchBeneficiary).mockResolvedValue({ ...mario, fiscalCode: 'RSSMRA85T10A562S' });
    const { unmount } = renderPage();
    expect(await screen.findByText('RSSMRA85T10A562S')).toBeInTheDocument();
    unmount();

    vi.mocked(fetchBeneficiary).mockResolvedValue({ ...mario, fiscalCode: undefined });
    renderPage();
    expect(await screen.findByText('Da inserire: usa «Modifica»')).toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('nascita e residenza; i dati del Call Center non indicati (US-208)', async () => {
    vi.mocked(fetchBeneficiary).mockResolvedValue({
      ...mario,
      birthDate: '1998-03-15',
      birthPlace: 'Prato',
      residenceMunicipality: {
        id: 'M2',
        istatCode: '048043',
        cadastralCode: 'I684',
        name: 'Sesto Fiorentino',
        provinceName: 'Firenze',
        provinceAbbreviation: 'FI',
        validFrom: '1900-01-01',
      },
      residenceStreet: 'Via Gramsci',
      residenceStreetNumber: '12',
      residenceZone: undefined,
      hasDrivingLicense: undefined,
      licenseTypes: [],
      hasVehicle: undefined,
      hasLaw68: undefined,
    });
    renderPage();

    const birth = await screen.findByRole('region', { name: 'Nascita e residenza' });
    const value = (region: HTMLElement, label: string) =>
      within(region).getByText(label, { selector: 'dt' }).nextElementSibling;
    expect(value(birth, 'Data di nascita')).toHaveTextContent('15/03/1998');
    expect(value(birth, 'Luogo di nascita')).toHaveTextContent('Prato');
    expect(value(birth, 'Residenza')).toHaveTextContent('Via Gramsci 12, Sesto Fiorentino (FI)');
    expect(value(birth, 'Zona di residenza')).toHaveTextContent('Non indicata');
    const mobility = screen.getByRole('region', { name: 'Mobilità' });
    expect(value(mobility, 'Patente')).toHaveTextContent('Non indicato');
    expect(value(mobility, 'Dispone di un veicolo proprio')).toHaveTextContent('Non indicato');
    const confidential = screen.getByRole('region', { name: 'Informazioni riservate' });
    expect(value(confidential, 'Iscritto al collocamento mirato (L. 68/99)')).toHaveTextContent(
      'Non indicato',
    );
    await expectNoAxeViolations();
  });

  it('a chi non è proprietario mostra i dati senza modifica', async () => {
    vi.mocked(fetchBeneficiary).mockResolvedValue({ ...mario, editable: false });
    renderPage();

    await screen.findByRole('heading', { level: 1, name: 'Mario Rossi' });
    expect(screen.queryByRole('link', { name: 'Modifica' })).not.toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Torna alla Home' })).toBeInTheDocument();
  });

  it('arrivando da una segnalazione, il ritorno riporta alla segnalazione', async () => {
    vi.mocked(fetchBeneficiary).mockResolvedValue({ ...mario, editable: false });
    renderPage({ pathname: '/beneficiari/B1', state: { fromTicket: { id: 'T9', number: 24 } } });

    expect(await screen.findByRole('link', { name: 'Torna alla segnalazione n. 24' })).toHaveAttribute(
      'href',
      '/segnalazioni/T9',
    );
  });

  it('beneficiario non visibile: stesso messaggio di inesistente', async () => {
    const notFound = new AxiosError('Not Found', '404', undefined, undefined, {
      status: 404,
      statusText: 'Not Found',
      headers: {},
      config: { headers: new AxiosHeaders() },
      data: { status: 404, message: 'Beneficiario non trovato' },
    });
    vi.mocked(fetchBeneficiary).mockImplementation(() => Promise.reject(notFound));
    renderPage();

    expect(
      await screen.findByRole('heading', { level: 1, name: 'Beneficiario non trovato' }),
    ).toBeInTheDocument();
  });

  describe('curriculum (US-205)', () => {
    const pdf = new File(['%PDF-1.7'], 'CV Mario.pdf', { type: 'application/pdf' });

    it('il proprietario carica un PDF; un altro file è rifiutato prima di inviarlo', async () => {
      vi.mocked(fetchBeneficiary).mockResolvedValue(mario);
      vi.mocked(uploadBeneficiaryCv).mockResolvedValue({
        ...mario,
        cvFileName: 'CV Mario.pdf',
        cvSizeBytes: 245_000,
      });
      const user = userEvent.setup({ applyAccept: false });
      renderPage();

      const section = await screen.findByRole('region', { name: 'Curriculum' });
      expect(within(section).getByText('Nessun CV caricato.')).toBeInTheDocument();
      await expectNoAxeViolations();

      await user.upload(
        within(section).getByLabelText('Carica il CV'),
        new File(['x'], 'foto.png', { type: 'image/png' }),
      );
      await user.click(within(section).getByRole('button', { name: 'Carica' }));
      const rejected = await within(section).findByRole('alert');
      expect(rejected).toHaveTextContent('Il CV deve essere un file PDF.');
      expect(rejected).toHaveFocus();
      expect(uploadBeneficiaryCv).not.toHaveBeenCalled();

      await user.upload(within(section).getByLabelText('Carica il CV'), pdf);
      await user.click(within(section).getByRole('button', { name: 'Carica' }));
      expect(uploadBeneficiaryCv).toHaveBeenCalledWith({ id: 'B1', file: pdf });
      const uploaded = await within(section).findByRole('status');
      expect(uploaded).toHaveTextContent('CV caricato.');
      await waitFor(() => expect(uploaded).toHaveFocus());
      expect(within(section).getByText('CV Mario.pdf (239 KB)')).toBeInTheDocument();
      expect(within(section).getByLabelText('Sostituisci il CV')).toBeInTheDocument();
    });

    it('chi non è proprietario lo scarica, senza caricarlo né toglierlo', async () => {
      vi.mocked(fetchBeneficiary).mockResolvedValue({
        ...mario,
        editable: false,
        cvFileName: 'CV Mario.pdf',
        cvSizeBytes: 2_500_000,
      });
      vi.mocked(downloadBeneficiaryCv).mockResolvedValue(new Blob(['%PDF-1.7'], { type: 'application/pdf' }));
      URL.createObjectURL = vi.fn(() => 'blob:cv');
      URL.revokeObjectURL = vi.fn();
      const user = userEvent.setup();
      renderPage();

      const section = await screen.findByRole('region', { name: 'Curriculum' });
      expect(within(section).getByText('CV Mario.pdf (2,4 MB)')).toBeInTheDocument();
      expect(within(section).queryByLabelText(/Carica il CV|Sostituisci il CV/)).not.toBeInTheDocument();
      expect(within(section).queryByRole('button', { name: 'Togli il CV' })).not.toBeInTheDocument();
      await user.click(within(section).getByRole('button', { name: 'Scarica il CV' }));
      expect(downloadBeneficiaryCv).toHaveBeenCalledWith('B1');
      expect(deleteBeneficiaryCv).not.toHaveBeenCalled();
      await expectNoAxeViolations();
    });
  });
});
