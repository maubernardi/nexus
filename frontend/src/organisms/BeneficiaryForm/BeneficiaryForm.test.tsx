import { fireEvent, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { createBeneficiary, type Beneficiary } from '@/config/api/beneficiaryApi';
import { fetchZones, type ReferenceItem } from '@/config/api/referenceApi';
import { todayIso } from '@/lib/isoDate';
import { BeneficiaryForm } from '@/organisms/BeneficiaryForm/BeneficiaryForm';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

vi.mock('@/config/api/referenceApi', () => ({
  fetchZones: vi.fn(),
  fetchJobCategories: vi.fn(),
  fetchCareAgencies: vi.fn(async () => [{ id: 'E1', code: 'COMUNE_DI_FIRENZE', name: 'Comune di Firenze' }]),
}));
vi.mock('@/config/api/beneficiaryApi', () => ({ createBeneficiary: vi.fn(), fetchMyBeneficiaries: vi.fn() }));

const ONE_PROJECT: ReferenceItem[] = [{ id: 'P1', code: 'POLIS', name: 'Polis' }];

/** Censimento (US-208): il codice fiscale è quello già cercato, il beneficiario nasce in carico. */
const renderCensus = (projects: ReferenceItem[] = ONE_PROJECT) => {
  const onSuccess = vi.fn();
  const onChangeFiscalCode = vi.fn();
  renderWithProviders(
    <main>
      <BeneficiaryForm
        census={{ fiscalCode: 'RSSMRA85T10A562S', projects, onChangeFiscalCode }}
        onSuccess={onSuccess}
      />
    </main>,
  );
  return { onSuccess, onChangeFiscalCode };
};

const submit = () => screen.getByRole('button', { name: 'Censisci' });

const fillRequired = async (user: ReturnType<typeof userEvent.setup>): Promise<void> => {
  await user.type(screen.getByLabelText(/^Nome \(obbligatorio\)/), 'Mario');
  await user.type(screen.getByLabelText(/^Cognome/), 'Rossi');
  await user.type(screen.getByLabelText(/^Anno di nascita/), '1998');
  await user.selectOptions(screen.getByLabelText(/^Genere/), 'M');
  await screen.findByRole('option', { name: 'Comune di Firenze' });
  await user.selectOptions(screen.getByLabelText(/^Ente che lo ha in carico/), 'E1');
};

const serverError = (fieldErrors: { field: string; message: string }[]) =>
  new AxiosError('Bad Request', '400', undefined, undefined, {
    status: 400,
    statusText: 'Bad Request',
    headers: {},
    config: { headers: new AxiosHeaders() },
    data: { status: 400, message: 'Dati non validi', fieldErrors },
  });

describe('<BeneficiaryForm>', () => {
  beforeEach(() => {
    vi.mocked(fetchZones).mockResolvedValue([{ id: 'Z1', code: 'NORD', name: 'Zona Nord' }]);
    vi.mocked(createBeneficiary).mockReset();
  });

  it('censimento: codice già scritto e in sola lettura, riepilogo degli obbligatori con l’ente', async () => {
    const user = userEvent.setup();
    const { onChangeFiscalCode } = renderCensus();

    expect(screen.getByLabelText(/^Codice fiscale/)).toHaveValue('RSSMRA85T10A562S');
    expect(screen.getByLabelText(/^Codice fiscale/)).toHaveAttribute('readonly');
    // zona, patente, mezzo proprio e L. 68/99 facoltativi (PO, 11/12)
    expect(screen.getByLabelText(/^Zona di residenza/)).not.toBeRequired();
    expect(screen.getAllByRole('radio', { name: 'Non indicato', checked: true })).toHaveLength(3);
    expect(screen.getByText('Progetto: Polis')).toBeInTheDocument();
    expect(screen.getByLabelText(/^Data di avvio della presa in carico/)).toHaveValue(todayIso());

    await user.click(submit());

    const summary = await screen.findByRole('alert');
    await waitFor(() => expect(summary).toHaveFocus());
    expect(summary).toHaveTextContent('Correggi 5 errori');
    expect(screen.getByRole('link', { name: 'Anno di nascita: Campo obbligatorio' })).toHaveAttribute(
      'href',
      '#beneficiary-birthYear',
    );
    expect(
      screen.getByRole('link', { name: 'Ente che lo ha in carico: Scegli l’ente che lo ha in carico' }),
    ).toHaveAttribute('href', '#beneficiary-careAgencyId');
    expect(screen.getByLabelText(/^Cognome/)).toHaveAttribute('aria-invalid', 'true');
    expect(createBeneficiary).not.toHaveBeenCalled();

    await user.click(screen.getByRole('button', { name: 'Cambia il codice fiscale' }));
    expect(onChangeFiscalCode).toHaveBeenCalled();
    await expectNoAxeViolations();
    // axe su un modulo con centinaia di elementi: con la suite in parallelo supera i 15 s predefiniti (azione A13)
  }, 30_000);

  it('rifiuta un anno di nascita futuro', async () => {
    const user = userEvent.setup();
    renderCensus();
    await fillRequired(user);
    await user.clear(screen.getByLabelText(/^Anno di nascita/));
    await user.type(screen.getByLabelText(/^Anno di nascita/), String(new Date().getFullYear() + 1));

    await user.click(submit());

    expect(
      await screen.findByRole('link', { name: /Anno di nascita: Inserisci un anno tra il 1900/ }),
    ).toBeInTheDocument();
  });

  it('con la data di nascita l’anno viene da lì; dati facoltativi «Non indicato»; presa in carico nel progetto scelto', async () => {
    const created = { id: 'C1', firstName: 'Mario', lastName: 'Rossi' } as Beneficiary;
    vi.mocked(createBeneficiary).mockResolvedValue(created);
    const user = userEvent.setup();
    const { onSuccess } = renderCensus([...ONE_PROJECT, { id: 'P2', code: 'AGORA', name: 'Agorà' }]);

    await user.type(screen.getByLabelText(/^Nome \(obbligatorio\)/), 'Mario');
    await user.type(screen.getByLabelText(/^Cognome/), 'Rossi');
    await user.selectOptions(screen.getByLabelText(/^Genere/), 'M');
    fireEvent.change(screen.getByLabelText('Data di nascita'), { target: { value: '1985-12-10' } });
    expect(await screen.findByText('Anno di nascita: 1985, dalla data di nascita.')).toBeInTheDocument();
    expect(screen.queryByLabelText(/^Anno di nascita/)).not.toBeInTheDocument();
    await user.type(screen.getByLabelText('Luogo di nascita'), 'Firenze');
    await user.type(screen.getByLabelText('Via o piazza di residenza'), 'Via Gramsci');
    await user.type(screen.getByLabelText('Numero civico'), '12');
    // patente: «Sì» chiede almeno un tipo
    await user.click(
      within(screen.getByRole('group', { name: 'Patente' })).getByRole('radio', { name: 'Sì' }),
    );
    await user.click(
      within(screen.getByRole('group', { name: 'Iscritto al collocamento mirato (L. 68/99)' })).getByRole(
        'radio',
        {
          name: 'No',
        },
      ),
    );
    await user.selectOptions(await screen.findByLabelText(/^Ente che lo ha in carico/), 'E1');
    await user.click(screen.getByRole('radio', { name: 'Agorà' }));
    await user.click(submit());
    expect(
      await screen.findByRole('link', { name: 'Patente: Scegli almeno un tipo di patente' }),
    ).toBeInTheDocument();
    expect(createBeneficiary).not.toHaveBeenCalled();

    await user.click(screen.getByRole('checkbox', { name: 'B' }));
    await user.click(submit());

    await waitFor(() => expect(onSuccess).toHaveBeenCalledWith(created));
    expect(vi.mocked(createBeneficiary).mock.calls[0]?.[0]).toEqual({
      firstName: 'Mario',
      lastName: 'Rossi',
      fiscalCode: 'RSSMRA85T10A562S',
      birthYear: 1985,
      gender: 'M',
      nationality: null,
      citizenship: null,
      residenceZoneId: null,
      hasDrivingLicense: true,
      licenseTypes: ['B'],
      hasVehicle: null,
      transportMode: null,
      hasLaw68: false,
      educationLevel: null,
      constraints: null,
      languages: [],
      email: null,
      phone: null,
      careAgencyId: 'E1',
      caseManagerName: null,
      caseManagerOffice: null,
      caseManagerPhone: null,
      caseManagerEmail: null,
      birthDate: '1985-12-10',
      birthPlace: 'Firenze',
      residenceMunicipalityId: null,
      residenceStreet: 'Via Gramsci',
      residenceStreetNumber: '12',
      projectId: 'P2',
      startDate: todayIso(),
    });
  });

  it('segnala la lingua ripetuta senza chiamare il server', async () => {
    const user = userEvent.setup();
    renderCensus();
    await fillRequired(user);
    for (const n of [1, 2]) {
      await user.click(screen.getByRole('button', { name: 'Aggiungi lingua' }));
      await user.selectOptions(screen.getByLabelText(new RegExp(`^Lingua ${n}`)), 'it');
      await user.selectOptions(screen.getByLabelText(new RegExp(`^Livello lingua ${n}`)), 'B1');
    }

    await user.click(submit());

    expect(
      await screen.findByRole('link', { name: 'Lingue conosciute: Hai indicato più volte la stessa lingua' }),
    ).toBeInTheDocument();
    expect(createBeneficiary).not.toHaveBeenCalled();
  });

  it('riporta sui campi gli errori del server, anche del comune, della patente e della presa in carico', async () => {
    vi.mocked(createBeneficiary).mockRejectedValue(
      serverError([
        { field: 'residenceMunicipalityId', message: 'Comune non valido' },
        { field: 'licenseTypes', message: 'Scegli almeno un tipo di patente' },
        { field: 'fiscalCode', message: 'Il codice fiscale non corrisponde alla data di nascita' },
        { field: 'projectId', message: 'Scegli uno dei tuoi progetti attivi' },
      ]),
    );
    const user = userEvent.setup();
    renderCensus();
    await fillRequired(user);

    await user.click(submit());

    expect(
      await screen.findByRole('link', { name: 'Comune di residenza: Comune non valido' }),
    ).toHaveAttribute('href', '#beneficiary-residenceMunicipality');
    expect(screen.getByRole('link', { name: 'Patente: Scegli almeno un tipo di patente' })).toHaveAttribute(
      'href',
      '#beneficiary-drivingLicense',
    );
    expect(
      screen.getByRole('link', {
        name: 'Codice fiscale: Il codice fiscale non corrisponde alla data di nascita',
      }),
    ).toBeInTheDocument();
    expect(
      screen.getByRole('link', { name: 'Progetto: Scegli uno dei tuoi progetti attivi' }),
    ).toHaveAttribute('href', '#beneficiary-projectId');
    expect(screen.getByRole('group', { name: 'Patente' })).toHaveAccessibleDescription(
      'Scegli almeno un tipo di patente',
    );
    await expectNoAxeViolations();
  }, 30_000);
});
