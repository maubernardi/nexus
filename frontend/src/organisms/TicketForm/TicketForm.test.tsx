import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { fetchMyBeneficiaries, type BeneficiarySummary } from '@/config/api/beneficiaryApi';
import { fetchJobCategories, fetchMyProjects, fetchProjectInternshipTypes } from '@/config/api/referenceApi';
import { submitTicket, type Ticket } from '@/config/api/ticketApi';
import { TicketForm } from '@/organisms/TicketForm/TicketForm';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

vi.mock('@/config/api/beneficiaryApi', () => ({ createBeneficiary: vi.fn(), fetchMyBeneficiaries: vi.fn() }));
vi.mock('@/config/api/referenceApi', () => ({
  fetchZones: vi.fn(),
  fetchJobCategories: vi.fn(),
  fetchMyProjects: vi.fn(),
  // tipi di tirocinio del progetto (US-605): uno solo, già scelto
  fetchProjectInternshipTypes: vi.fn(async () => [
    { id: 'IT2', code: 'EXTRACURRICULARE', name: 'Extracurriculare' },
  ]),
  // sedi di competenza (US-308): GOL ne ha due, gli altri progetti nessuna
  fetchCompetenceSites: vi.fn(async (projectId: string) =>
    projectId === 'P1'
      ? [
          { id: 'S1', code: 'FIRENZE', name: 'Firenze' },
          { id: 'S2', code: 'SESTO_FIORENTINO', name: 'Sesto Fiorentino' },
        ]
      : [],
  ),
}));
vi.mock('@/config/api/ticketApi', () => ({ submitTicket: vi.fn() }));

// in carico al Tutor (US-1414): Mario in GOL, Giulia in POLIS
const MARIO: BeneficiarySummary = {
  id: 'C1',
  firstName: 'Mario',
  lastName: 'Rossi',
  birthYear: 1998,
  residenceZoneName: 'Nord',
  inChargeProject: { id: 'P1', code: 'GOL', name: 'GOL' },
};
const GIULIA: BeneficiarySummary = {
  id: 'C2',
  firstName: 'Giulia',
  lastName: 'Verdi',
  birthYear: 2001,
  residenceZoneName: 'Sud',
  inChargeProject: { id: 'P2', code: 'POLIS', name: 'POLIS' },
};
const GOL = { id: 'P1', code: 'GOL', name: 'GOL', referrals: true, tutoring: false };
const POLIS = { id: 'P2', code: 'POLIS', name: 'POLIS', referrals: true, tutoring: false };

const renderForm = (props: Partial<Parameters<typeof TicketForm>[0]> = {}) =>
  renderWithProviders(
    <main>
      <TicketForm onSuccess={vi.fn()} {...props} />
    </main>,
  );

describe('<TicketForm>', () => {
  beforeEach(() => {
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([MARIO, GIULIA]);
    vi.mocked(fetchMyProjects).mockResolvedValue([GOL, POLIS]);
    vi.mocked(fetchJobCategories).mockResolvedValue([
      { id: 'J1', code: 'MAGAZZINIERE', name: 'Magazziniere' },
    ]);
    vi.mocked(submitTicket).mockReset();
  });

  it('mansione non nell’elenco: la descrive e la invia come nuova tipologia', async () => {
    const user = userEvent.setup();
    vi.mocked(submitTicket).mockResolvedValue({ status: 'IN_ATTESA_APPROVAZIONE' } as Ticket);
    renderForm();

    // Giulia è in carico in POLIS: la segnalazione nasce lì
    await user.selectOptions(await screen.findByLabelText(/^Beneficiario/), 'C2');
    await user.click(screen.getByLabelText('La mansione non è nell’elenco: la descrivo io'));
    expect(screen.queryByLabelText(/^Mansione richiesta/)).not.toBeInTheDocument();
    await expectNoAxeViolations();

    await user.click(screen.getByRole('button', { name: 'Inserisci segnalazione' }));
    expect(
      await screen.findByRole('link', { name: 'Nuova tipologia di mansione: Campo obbligatorio' }),
    ).toBeInTheDocument();

    await user.type(screen.getByLabelText(/^Nuova tipologia di mansione/), ' Tecnico del suono ');
    await user.click(screen.getByRole('button', { name: 'Inserisci segnalazione' }));
    await waitFor(() =>
      expect(vi.mocked(submitTicket).mock.calls[0][0]).toEqual({
        beneficiaryId: 'C2',
        projectId: 'P2',
        jobCategoryId: null,
        jobFreeText: 'Tecnico del suono',
        competenceSiteId: null,
        internshipTypeId: 'IT2',
      }),
    );
  });

  it('senza scelte mostra il riepilogo con due errori e vi sposta il focus', async () => {
    const user = userEvent.setup();
    renderForm();

    await user.click(await screen.findByRole('button', { name: 'Inserisci segnalazione' }));

    const summary = await screen.findByRole('alert');
    await waitFor(() => expect(summary).toHaveFocus());
    // il progetto viene dal beneficiario (US-1414): basta l'errore del beneficiario
    expect(summary).toHaveTextContent('Correggi 2 errori');
    expect(screen.getByRole('link', { name: 'Beneficiario: Campo obbligatorio' })).toHaveAttribute(
      'href',
      '#ticket-beneficiaryId',
    );
    expect(screen.getByLabelText(/^Beneficiario/)).toHaveAttribute('aria-invalid', 'true');
    expect(submitTicket).not.toHaveBeenCalled();
    await expectNoAxeViolations();
  });

  it('preseleziona beneficiario e unico progetto e invia il payload', async () => {
    vi.mocked(fetchMyProjects).mockResolvedValue([GOL]);
    const ticket = { id: 'T1', number: 42, status: 'NUOVA', beneficiary: MARIO } as Ticket;
    vi.mocked(submitTicket).mockResolvedValue(ticket);
    const onSuccess = vi.fn();
    const user = userEvent.setup();
    renderForm({ onSuccess, initialBeneficiaryId: 'C1' });

    expect(await screen.findByLabelText(/^Beneficiario/)).toHaveValue('C1');
    expect(screen.getByRole('option', { name: 'Rossi Mario (1998)' })).toBeInTheDocument();
    expect(screen.getByText('Il progetto della presa in carico: GOL.')).toBeInTheDocument();
    await user.selectOptions(screen.getByLabelText(/^Mansione richiesta/), 'J1');
    // GOL ha due sedi di competenza (US-308): la sede è obbligatoria
    await user.click(screen.getByRole('button', { name: 'Inserisci segnalazione' }));
    expect(
      await screen.findByRole('link', { name: 'Sede di competenza: Campo obbligatorio' }),
    ).toBeInTheDocument();
    await user.selectOptions(screen.getByLabelText(/^Sede di competenza/), 'S2');
    await user.click(screen.getByRole('button', { name: 'Inserisci segnalazione' }));

    await waitFor(() => expect(onSuccess).toHaveBeenCalledWith(ticket));
    expect(vi.mocked(submitTicket).mock.calls[0][0]).toEqual({
      beneficiaryId: 'C1',
      projectId: 'P1',
      jobCategoryId: 'J1',
      jobFreeText: null,
      competenceSiteId: 'S2',
      internshipTypeId: 'IT2',
    });
  });

  it('dati da completare: li elenca, porta alla scheda e non invia (US-209)', async () => {
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([
      MARIO,
      { ...GIULIA, referralMissing: ['residenceZone', 'transportMode'] },
    ]);
    const user = userEvent.setup();
    renderForm();

    const field = await screen.findByRole('combobox', { name: /^Beneficiario/ });
    expect(screen.getByRole('option', { name: 'Verdi Giulia (2001) – dati da completare' })).toBeEnabled();
    await user.selectOptions(field, 'C2');
    const text = 'Mancano: zona di residenza, mezzo di trasporto abituale.';
    expect(screen.getByRole('status')).toHaveTextContent(text);
    // l'elenco è collegato al campo: lo screen reader lo legge con il beneficiario
    expect(field).toHaveAccessibleDescription(expect.stringContaining(text));
    expect(
      screen.getByRole('link', { name: 'Completa i dati nella scheda del beneficiario' }),
    ).toHaveAttribute('href', '/beneficiari/C2/modifica');
    await user.selectOptions(screen.getByLabelText(/^Mansione richiesta/), 'J1');
    await user.click(screen.getByRole('button', { name: 'Inserisci segnalazione' }));

    expect(
      await screen.findByRole('link', { name: 'Beneficiario: Mancano dati per inserire la segnalazione' }),
    ).toHaveAttribute('href', '#ticket-beneficiaryId');
    expect(submitTicket).not.toHaveBeenCalled();
    await expectNoAxeViolations();

    // con un beneficiario completo l'elenco sparisce
    await user.selectOptions(field, 'C1');
    expect(screen.getByRole('status')).toBeEmptyDOMElement();
    expect(field).not.toHaveAccessibleDescription(expect.stringContaining('Mancano'));
  });

  it('ignora un beneficiario preselezionato che non è del Tutor', async () => {
    renderForm({ initialBeneficiaryId: 'ALTRUI' });
    expect(await screen.findByLabelText(/^Beneficiario/)).toHaveValue('');
  });

  it('riporta sul campo l’errore del server', async () => {
    vi.mocked(submitTicket).mockRejectedValue(
      new AxiosError('Bad Request', '400', undefined, undefined, {
        status: 400,
        statusText: 'Bad Request',
        headers: {},
        config: { headers: new AxiosHeaders() },
        data: {
          status: 400,
          message: 'Dati non validi',
          fieldErrors: [
            { field: 'projectId', message: 'Nel progetto POLIS le segnalazioni non sono attive' },
          ],
        },
      }),
    );
    const user = userEvent.setup();
    renderForm({ initialBeneficiaryId: 'C2' });
    await user.selectOptions(await screen.findByLabelText(/^Mansione richiesta/), 'J1');
    await user.click(screen.getByRole('button', { name: 'Inserisci segnalazione' }));

    expect(
      await screen.findByRole('link', {
        name: 'Progetto: Nel progetto POLIS le segnalazioni non sono attive',
      }),
    ).toHaveAttribute('href', '#ticket-projectId');
    expect(screen.getByText('Nel progetto POLIS le segnalazioni non sono attive')).toBeInTheDocument();
  });

  it('senza beneficiari spiega cosa fare e rimanda al censimento', async () => {
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([]);
    renderForm();

    expect(
      await screen.findByRole('heading', { name: 'Nessun beneficiario da segnalare' }),
    ).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Censisci un beneficiario' })).toHaveAttribute(
      'href',
      '/beneficiari/nuovo',
    );
    expect(screen.queryByRole('button', { name: 'Inserisci segnalazione' })).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('chi ha una segnalazione aperta è visibile ma non selezionabile', async () => {
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([{ ...MARIO, openTicketNumber: 12 }, GIULIA]);
    renderForm({ initialBeneficiaryId: 'C1' });

    const open = await screen.findByRole('option', {
      name: 'Rossi Mario (1998) – segnalazione n. 12 aperta',
    });
    expect(open).toBeDisabled();
    // la preselezione non vale per chi ha già una segnalazione aperta; resta l'unico disponibile
    expect(screen.getByLabelText(/^Beneficiario/)).toHaveValue('C2');
    expect(screen.getByLabelText(/^Beneficiario/)).toHaveAccessibleDescription(/ne è ammessa una alla volta/);
    await expectNoAxeViolations();
  });

  it('se tutti hanno una segnalazione aperta lo spiega al posto del modulo', async () => {
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([{ ...MARIO, openTicketNumber: 12 }]);
    renderForm();

    expect(
      await screen.findByRole('heading', {
        name: 'Tutti i tuoi beneficiari hanno già una segnalazione aperta',
      }),
    ).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Censisci un beneficiario' })).toHaveAttribute(
      'href',
      '/beneficiari/nuovo',
    );
    expect(screen.queryByRole('button', { name: 'Inserisci segnalazione' })).not.toBeInTheDocument();
  });

  it('in tutoraggio con un altro Tutor: visibile ma non selezionabile (US-1407, Q21)', async () => {
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([
      {
        ...MARIO,
        blockingTutoring: { projectName: 'GOL', tutorName: 'Lucia Bianchi', mine: false, diary: true },
      },
      { ...GIULIA, blockingTutoring: { projectName: 'POLIS', mine: false, diary: true } },
      { ...GIULIA, id: 'C3', firstName: 'Anna' },
    ]);
    renderForm({ initialBeneficiaryId: 'C1' });

    expect(
      await screen.findByRole('option', { name: 'Rossi Mario (1998) – in carico a Lucia Bianchi' }),
    ).toBeDisabled();
    // di un altro progetto si dice solo il progetto
    expect(
      screen.getByRole('option', { name: 'Verdi Giulia (2001) – in carico nel progetto POLIS' }),
    ).toBeDisabled();
    expect(screen.getByLabelText(/^Beneficiario/)).toHaveValue('C3');
    await expectNoAxeViolations();
  });

  it('se nessuno si può segnalare, tra segnalazioni aperte e tutoraggi di altri, lo spiega', async () => {
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([
      { ...MARIO, openTicketNumber: 12 },
      { ...GIULIA, blockingTutoring: { projectName: 'POLIS', mine: false, diary: true } },
    ]);
    renderForm();

    expect(
      await screen.findByRole('heading', { name: 'Nessuno dei tuoi beneficiari si può segnalare ora' }),
    ).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Inserisci segnalazione' })).not.toBeInTheDocument();
  });

  it('il progetto è quello della presa in carico; chi non è in carico non si sceglie (US-1414)', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([
      MARIO,
      GIULIA,
      { ...MARIO, id: 'C3', firstName: 'Anna', inChargeProject: undefined },
      { ...MARIO, id: 'C4', firstName: 'Luca', inChargeProject: { id: 'P9', code: 'ALTRO', name: 'ALTRO' } },
    ]);
    renderForm({ initialBeneficiaryId: 'C3' });

    // da prendere in carico: la preselezione non vale
    expect(
      await screen.findByRole('option', { name: 'Rossi Anna (1998) – da prendere in carico' }),
    ).toBeDisabled();
    // in carico in un progetto dove non segnala
    expect(
      screen.getByRole('option', { name: 'Rossi Luca (1998) – in carico a te nel progetto ALTRO' }),
    ).toBeDisabled();
    expect(screen.getByLabelText(/^Beneficiario/)).toHaveValue('');
    expect(
      screen.getByText('È quello della presa in carico: scegli prima il beneficiario.'),
    ).toBeInTheDocument();
    expect(screen.queryByRole('combobox', { name: /^Progetto/ })).not.toBeInTheDocument();

    await user.selectOptions(screen.getByLabelText(/^Beneficiario/), 'C2');
    expect(screen.getByText('Il progetto della presa in carico: POLIS.')).toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('senza progetti assegnati lo spiega', async () => {
    vi.mocked(fetchMyProjects).mockResolvedValue([]);
    renderForm();

    expect(await screen.findByRole('heading', { name: 'Nessun progetto assegnato' })).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Inserisci segnalazione' })).not.toBeInTheDocument();
  });

  it('solo nei progetti con le segnalazioni accese (US-1401)', async () => {
    vi.mocked(fetchMyProjects).mockResolvedValue([GOL, { ...POLIS, referrals: false, tutoring: true }]);
    renderForm();

    // Giulia è in carico in POLIS, senza segnalazioni: resta Mario, già scelto, in GOL
    expect(
      await screen.findByRole('option', { name: 'Verdi Giulia (2001) – in carico a te nel progetto POLIS' }),
    ).toBeDisabled();
    expect(screen.getByLabelText(/^Beneficiario/)).toHaveValue('C1');
    expect(screen.getByText('Il progetto della presa in carico: GOL.')).toBeInTheDocument();
  });

  it('nessun progetto con le segnalazioni accese: lo spiega (US-1401)', async () => {
    vi.mocked(fetchMyProjects).mockResolvedValue([{ ...GOL, referrals: false, tutoring: true }]);
    renderForm();

    expect(
      await screen.findByRole('heading', { name: 'Nessun progetto con le segnalazioni' }),
    ).toBeInTheDocument();
    expect(screen.getByText(/chiedi all’amministratore di attivarle/)).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Inserisci segnalazione' })).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('tipo di tirocinio: spento senza beneficiario, poi i tipi del progetto, obbligatorio (US-605)', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchProjectInternshipTypes).mockImplementation(async (projectId: string) =>
      projectId === 'P1'
        ? [
            { id: 'IT2', code: 'EXTRACURRICULARE', name: 'Extracurriculare' },
            { id: 'IT3', code: 'INCLUSIONE', name: 'Di inclusione' },
          ]
        : [{ id: 'IT2', code: 'EXTRACURRICULARE', name: 'Extracurriculare' }],
    );
    renderForm();

    const type = await screen.findByRole('combobox', { name: /^Tipo di tirocinio/ });
    expect(type).toBeDisabled();
    expect(type).toHaveDisplayValue('Scegli prima il beneficiario');
    // Mario è in carico in GOL
    await user.selectOptions(screen.getByRole('combobox', { name: /^Beneficiario/ }), 'C1');
    await waitFor(() => expect(type).toBeEnabled());
    expect(Array.from((type as HTMLSelectElement).options).map((o) => o.textContent)).toEqual([
      'Seleziona…',
      'Extracurriculare',
      'Di inclusione',
    ]);
    await user.click(screen.getByRole('button', { name: 'Inserisci segnalazione' }));
    expect(
      await screen.findByRole('link', { name: 'Tipo di tirocinio: Campo obbligatorio' }),
    ).toBeInTheDocument();
    await expectNoAxeViolations();
  });
});
