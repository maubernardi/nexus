import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { lookupBeneficiary, type Beneficiary, type BeneficiaryLookup } from '@/config/api/beneficiaryApi';
import { fetchMyProjects } from '@/config/api/referenceApi';
import type { BeneficiaryCensus } from '@/organisms/BeneficiaryForm/BeneficiaryForm';
import { BeneficiaryNewPage } from '@/pages/BeneficiaryNewPage/BeneficiaryNewPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

vi.mock('@/config/api/beneficiaryApi', () => ({ lookupBeneficiary: vi.fn() }));
vi.mock('@/config/api/referenceApi', () => ({ fetchMyProjects: vi.fn(), fetchCareAgencies: vi.fn() }));
vi.mock('@/config/api/tutoringApi', () => ({ startTutoring: vi.fn() }));

// il modulo ha i suoi test: qui contano il codice passato, il ritorno alla ricerca e l'esito
vi.mock('@/organisms/BeneficiaryForm/BeneficiaryForm', () => ({
  BeneficiaryForm: ({
    census,
    onSuccess,
  }: {
    census: BeneficiaryCensus;
    onSuccess: (b: Beneficiary) => void;
  }) => (
    <div>
      <p>Modulo con il codice {census.fiscalCode}</p>
      <button type="button" onClick={census.onChangeFiscalCode}>
        Cambia il codice fiscale
      </button>
      <button
        type="button"
        onClick={() =>
          onSuccess({
            id: 'B1',
            firstName: 'Anna',
            lastName: 'Verdi',
            tutoring: { open: { projectName: 'Polis', mine: true, diary: false } },
          } as Beneficiary)
        }
      >
        Censisci (finto)
      </button>
    </div>
  ),
}));

/** Codice fittizio ma valido (struttura e carattere di controllo). */
const CODE = 'DMDCBF92C15D612V';

const notFound = (): AxiosError =>
  new AxiosError('Not Found', 'ERR_BAD_REQUEST', undefined, undefined, {
    status: 404,
    statusText: 'Not Found',
    headers: {},
    config: { headers: new AxiosHeaders() },
    data: { status: 404, message: 'Nessun beneficiario ha questo codice fiscale' },
  });

const render = () =>
  renderWithProviders(
    <main>
      <BeneficiaryNewPage />
    </main>,
  );

const field = () => screen.getByRole('textbox', { name: 'Codice fiscale' });

describe('<BeneficiaryNewPage> (US-208)', () => {
  beforeEach(() => {
    vi.mocked(fetchMyProjects).mockResolvedValue([
      { id: 'P1', code: 'POLIS', name: 'Polis', referrals: true, tutoring: false },
    ]);
    vi.mocked(lookupBeneficiary).mockReset();
  });

  it('codice non censito: il modulo con il codice; si torna alla ricerca e poi si censisce', async () => {
    vi.mocked(lookupBeneficiary).mockRejectedValue(notFound());
    const user = userEvent.setup();
    render();

    expect(
      await screen.findByRole('heading', { name: 'Codice fiscale del beneficiario' }),
    ).toBeInTheDocument();
    await expectNoAxeViolations();
    await user.type(field(), CODE.toLowerCase());
    await user.click(screen.getByRole('button', { name: 'Continua' }));

    const formHeading = await screen.findByRole('heading', { name: 'Dati del beneficiario' });
    await waitFor(() => expect(formHeading).toHaveFocus());
    expect(screen.getByText(`Modulo con il codice ${CODE}`)).toBeInTheDocument();

    // «Cambia il codice fiscale»: di nuovo la ricerca, con il codice di prima e il focus sulla casella
    await user.click(screen.getByRole('button', { name: 'Cambia il codice fiscale' }));
    await waitFor(() => expect(field()).toHaveFocus());
    expect(field()).toHaveValue(CODE);
    await user.click(screen.getByRole('button', { name: 'Continua' }));

    await user.click(await screen.findByRole('button', { name: 'Censisci (finto)' }));
    const heading = await screen.findByRole('heading', { name: 'Beneficiario censito' });
    await waitFor(() => expect(heading).toHaveFocus());
    expect(
      screen.getByText('Hai censito Anna Verdi: è in carico a te nel progetto Polis.'),
    ).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Apri la scheda' })).toHaveAttribute('href', '/beneficiari/B1');
    await expectNoAxeViolations();

    await user.click(screen.getByRole('button', { name: 'Censisci un altro beneficiario' }));
    expect(await screen.findByRole('textbox', { name: 'Codice fiscale' })).toHaveValue('');
  });

  it('codice già censito: la persona con «Prendi in carico», nessun modulo', async () => {
    vi.mocked(lookupBeneficiary).mockResolvedValue({
      id: 'B10',
      firstName: 'Beneficiario',
      lastName: 'Demo Dieci',
      birthYear: 1992,
      visible: true,
      tutoring: {
        startProjects: [{ id: 'P1', code: 'POLIS', name: 'Polis' }],
        startable: true,
        closable: false,
        history: [],
        careAgencyMissing: false,
      },
    } satisfies BeneficiaryLookup);
    const user = userEvent.setup();
    render();

    await user.type(await screen.findByRole('textbox', { name: 'Codice fiscale' }), CODE);
    await user.click(screen.getByRole('button', { name: 'Continua' }));

    expect(await screen.findByText(/Beneficiario trovato: Beneficiario Demo Dieci/)).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Apri la scheda di Beneficiario Demo Dieci' })).toHaveAttribute(
      'href',
      '/beneficiari/B10',
    );
    expect(
      screen.getByRole('button', { name: 'Prendi in carico Beneficiario Demo Dieci' }),
    ).toBeInTheDocument();
    expect(screen.queryByText(/Modulo con il codice/)).not.toBeInTheDocument();
  });

  it('senza progetti attivi: lo spiega al posto della ricerca', async () => {
    vi.mocked(fetchMyProjects).mockResolvedValue([]);
    render();

    expect(
      await screen.findByText(
        'Per censire un beneficiario serve un progetto attivo: il censimento lo prende in carico in un tuo progetto.',
      ),
    ).toBeInTheDocument();
    expect(screen.queryByRole('textbox')).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });
});
