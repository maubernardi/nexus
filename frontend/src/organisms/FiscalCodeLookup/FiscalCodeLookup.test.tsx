import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { lookupBeneficiary, type BeneficiaryLookup } from '@/config/api/beneficiaryApi';
import { startTutoring } from '@/config/api/tutoringApi';
import { FiscalCodeLookup } from '@/organisms/FiscalCodeLookup/FiscalCodeLookup';
import { todayIso } from '@/lib/isoDate';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/beneficiaryApi', () => ({ lookupBeneficiary: vi.fn() }));
vi.mock('@/config/api/tutoringApi', () => ({ startTutoring: vi.fn() }));

/** Codice fittizio ma valido (struttura e carattere di controllo). */
const CODE = 'DMDCBF92C15D612V';

const found = (overrides: Partial<BeneficiaryLookup> = {}): BeneficiaryLookup => ({
  id: 'B10',
  firstName: 'Beneficiario',
  lastName: 'Demo Dieci',
  birthYear: 1992,
  visible: false,
  tutoring: {
    startProjects: [{ id: 'P1', code: 'GOL', name: 'GOL' }],
    startable: true,
    closable: false,
    history: [],
    careAgencyMissing: false,
  },
  ...overrides,
});

const notFound = (): AxiosError =>
  new AxiosError('Not Found', 'ERR_BAD_REQUEST', undefined, undefined, {
    status: 404,
    statusText: 'Not Found',
    headers: {},
    config: { headers: new AxiosHeaders() },
    data: { status: 404, message: 'Nessun beneficiario ha questo codice fiscale' },
  });

const render = () =>
  renderRoutes({
    routes: [
      {
        path: '/beneficiari',
        element: (
          <main>
            <h1>I miei beneficiari</h1>
            <FiscalCodeLookup />
          </main>
        ),
      },
      { path: '/beneficiari/:id', element: <p>Scheda aperta</p> },
    ],
    initialPath: '/beneficiari',
  });

const field = () => screen.getByRole('textbox', { name: 'Codice fiscale' });
const submit = () => screen.getByRole('button', { name: 'Trova' });

describe('<FiscalCodeLookup> (US-1403)', () => {
  beforeEach(() => {
    vi.mocked(lookupBeneficiary).mockReset();
    vi.mocked(startTutoring).mockReset();
  });

  it('vuoto o non valido: errore sul campo, nessuna ricerca', async () => {
    const user = userEvent.setup();
    render();

    expect(
      screen.getByRole('heading', { level: 2, name: 'Trova con il codice fiscale' }),
    ).toBeInTheDocument();
    await user.click(submit());
    expect(screen.getByRole('alert')).toHaveTextContent('Scrivi il codice fiscale');
    await user.type(field(), 'RSSMRA');
    await user.click(submit());
    expect(screen.getByRole('alert')).toHaveTextContent('Codice fiscale non valido');
    expect(field()).toHaveAttribute('aria-invalid', 'true');
    expect(field()).toHaveFocus();
    expect(lookupBeneficiary).not.toHaveBeenCalled();
    await expectNoAxeViolations();
  });

  it('nessun beneficiario con quel codice', async () => {
    vi.mocked(lookupBeneficiary).mockRejectedValue(notFound());
    const user = userEvent.setup();
    render();

    await user.type(field(), CODE);
    await user.click(submit());

    expect(await screen.findByText('Nessun beneficiario ha questo codice fiscale.')).toBeInTheDocument();
  });

  it('trovato un beneficiario di altri: nome, anno e avvio del tutoraggio, poi la sua scheda', async () => {
    vi.mocked(lookupBeneficiary).mockResolvedValue(found());
    vi.mocked(startTutoring).mockResolvedValue({ id: 'TU1', beneficiaryId: 'B10' });
    const user = userEvent.setup();
    render();

    // minuscole e spazi si normalizzano prima della ricerca
    await user.type(field(), ` ${CODE.toLowerCase()} `);
    await user.click(submit());

    expect(lookupBeneficiary).toHaveBeenCalledWith(CODE);
    expect(
      await screen.findByText('Beneficiario trovato: Beneficiario Demo Dieci, Anno di nascita 1992'),
    ).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: /Apri la scheda/ })).not.toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 3, name: 'Presa in carico' })).toBeInTheDocument();
    await expectNoAxeViolations();

    await user.click(screen.getByRole('button', { name: 'Prendi in carico Beneficiario Demo Dieci' }));
    await user.click(await screen.findByRole('button', { name: 'Prendi in carico' }));

    expect(startTutoring).toHaveBeenCalledWith({ fiscalCode: CODE, projectId: 'P1', startDate: todayIso() });
    expect(await screen.findByText('Scheda aperta')).toBeInTheDocument();
  });

  it('trovato un beneficiario che vedo già: il link alla scheda', async () => {
    vi.mocked(lookupBeneficiary).mockResolvedValue(found({ visible: true }));
    const user = userEvent.setup();
    render();

    await user.type(field(), CODE);
    await user.click(submit());

    expect(
      await screen.findByRole('link', { name: 'Apri la scheda di Beneficiario Demo Dieci' }),
    ).toHaveAttribute('href', '/beneficiari/B10');
  });
});
