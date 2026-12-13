import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { fetchMyBeneficiaries, type BeneficiarySummary } from '@/config/api/beneficiaryApi';
import { fetchTutorBoardPost, type TutorBoardPost } from '@/config/api/boardPostApi';
import { fetchMyProjects } from '@/config/api/referenceApi';
import { fetchInternshipsToClose, submitSpecialTicket, type Ticket } from '@/config/api/ticketApi';
import { CandidaturePage } from '@/pages/CandidaturePage/CandidaturePage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/boardPostApi', () => ({ fetchTutorBoardPost: vi.fn() }));
vi.mock('@/config/api/beneficiaryApi', () => ({ fetchMyBeneficiaries: vi.fn() }));
vi.mock('@/config/api/referenceApi', () => ({
  fetchZones: vi.fn(),
  fetchJobCategories: vi.fn(),
  fetchMyProjects: vi.fn(),
  fetchProjects: vi.fn(),
  fetchCompetenceSites: vi.fn(async () => []),
  // tipi di tirocinio del progetto (US-605): uno solo, già scelto
  fetchProjectInternshipTypes: vi.fn(async () => [
    { id: 'IT2', code: 'EXTRACURRICULARE', name: 'Extracurriculare' },
  ]),
}));
vi.mock('@/config/api/ticketApi', () => ({
  submitSpecialTicket: vi.fn(),
  // tirocini finiti da chiudere (US-1203): di solito nessuno
  fetchInternshipsToClose: vi.fn(async () => []),
}));

const GOL = { id: 'PR1', code: 'GOL', name: 'GOL', referrals: true, tutoring: false };
const POLIS = { id: 'PR2', code: 'POLIS', name: 'POLIS', referrals: true, tutoring: false };

// come lo manda l'API: i campi vuoti (età, progetto se aperto a tutti) sono omessi
const post = (overrides: Partial<TutorBoardPost> = {}): TutorBoardPost => ({
  id: 'P4',
  number: 4,
  jobCategory: { id: 'J1', code: 'MAG', name: 'Magazziniere' },
  zone: { id: 'Z1', code: 'NORD', name: 'Firenze Nord' },
  weeklyHours: 30,
  publishedAt: '2026-10-27T09:00:00Z',
  candidatureInProgress: false,
  ...overrides,
});

const IN_GOL = { id: 'PR1', code: 'GOL', name: 'GOL' };
const IN_POLIS = { id: 'PR2', code: 'POLIS', name: 'POLIS' };

// in carico al Tutor in GOL, salvo indicazione (US-1414): si candida solo chi è in carico
const beneficiary = (
  id: string,
  lastName: string,
  openTicketNumber?: number,
  inChargeProject: typeof IN_GOL | null = IN_GOL,
): BeneficiarySummary => ({
  id,
  firstName: 'Mario',
  lastName,
  birthYear: 1998,
  residenceZoneName: 'Firenze Nord',
  ...(openTicketNumber ? { openTicketNumber } : {}),
  ...(inChargeProject ? { inChargeProject } : {}),
});

const created: Ticket = {
  id: 'T41',
  number: 41,
  type: 'SPECIAL',
  status: 'IN_LAVORAZIONE',
  fastTrack: true,
  version: 0,
  beneficiary: beneficiary('B2', 'Verdi'),
  project: GOL,
  requestedJobCategory: { id: 'J1', code: 'MAG', name: 'Magazziniere' },
  createdAt: '2026-10-28T10:00:00Z',
};

const conflict = (message: string) =>
  new AxiosError('Conflict', '409', undefined, undefined, {
    status: 409,
    statusText: 'Conflict',
    headers: {},
    config: { headers: new AxiosHeaders() },
    data: { status: 409, message },
  });

const renderPage = () =>
  renderRoutes({
    routes: [
      {
        path: '/bacheca/:id/candidatura',
        element: (
          <main>
            <CandidaturePage />
          </main>
        ),
      },
    ],
    initialPath: '/bacheca/P4/candidatura',
  });

describe('<CandidaturePage>', () => {
  beforeEach(() => {
    vi.mocked(fetchInternshipsToClose).mockResolvedValue([]);
    vi.mocked(fetchTutorBoardPost).mockReset();
    vi.mocked(submitSpecialTicket).mockReset();
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([
      beneficiary('B1', 'Rossi', 12),
      beneficiary('B2', 'Verdi'),
    ]);
    vi.mocked(fetchMyProjects).mockResolvedValue([GOL, POLIS]);
  });

  it('annuncio riservato: progetto fisso, beneficiari con segnalazione aperta non scelti, esito con il focus', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchTutorBoardPost).mockResolvedValue(post({ project: GOL }));
    vi.mocked(submitSpecialTicket).mockResolvedValue(created);
    renderPage();

    expect(
      await screen.findByRole('heading', { level: 1, name: 'Candidatura all’annuncio #4' }),
    ).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Annuncio #4 · Magazziniere' })).toBeInTheDocument();
    expect(
      await screen.findByText('Progetto della segnalazione: GOL (l’annuncio è riservato a questo progetto).'),
    ).toBeInTheDocument();
    expect(screen.queryByRole('combobox', { name: /Progetto/ })).not.toBeInTheDocument();
    expect(
      screen.getByRole('option', { name: /Rossi Mario \(1998\) – segnalazione n. 12 aperta/ }),
    ).toBeDisabled();
    // l'unico beneficiario disponibile è già scelto
    expect(screen.getByRole('combobox', { name: /Beneficiario/ })).toHaveValue('B2');
    await expectNoAxeViolations();

    await user.click(screen.getByRole('button', { name: 'Invia la candidatura' }));

    const heading = await screen.findByRole('heading', { name: 'Candidatura inviata: segnalazione n. 41' });
    await waitFor(() => expect(heading).toHaveFocus());
    expect(vi.mocked(submitSpecialTicket).mock.calls[0][0]).toEqual({
      boardPostId: 'P4',
      beneficiaryId: 'B2',
      projectId: null,
      competenceSiteId: null,
      internshipTypeId: 'IT2',
    });
    expect(screen.getByRole('link', { name: 'Apri la segnalazione' })).toHaveAttribute(
      'href',
      '/segnalazioni/T41',
    );
  });

  it('dati da completare: li elenca, porta alla scheda e non invia (US-209)', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([
      { ...beneficiary('B2', 'Verdi'), referralMissing: ['transportMode'] },
    ]);
    vi.mocked(fetchTutorBoardPost).mockResolvedValue(post({ project: GOL }));
    renderPage();

    // l'unico beneficiario è già scelto: l'elenco c'è subito
    const field = await screen.findByRole('combobox', { name: /Beneficiario/ });
    expect(field).toHaveValue('B2');
    expect(screen.getByRole('option', { name: 'Verdi Mario (1998) – dati da completare' })).toBeEnabled();
    expect(field).toHaveAccessibleDescription(
      expect.stringContaining('Mancano: mezzo di trasporto abituale.'),
    );
    expect(
      screen.getByRole('link', { name: 'Completa i dati nella scheda del beneficiario' }),
    ).toHaveAttribute('href', '/beneficiari/B2/modifica');

    await user.click(screen.getByRole('button', { name: 'Invia la candidatura' }));
    expect(
      await screen.findByRole('link', { name: 'Beneficiario: Mancano dati per inserire la segnalazione' }),
    ).toBeInTheDocument();
    expect(submitSpecialTicket).not.toHaveBeenCalled();
    await expectNoAxeViolations();
  });

  it('in tutoraggio con un altro Tutor: visibile ma non scelto (US-1407, Q21)', async () => {
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([
      {
        ...beneficiary('B1', 'Rossi'),
        blockingTutoring: { projectName: 'GOL', tutorName: 'Lucia Bianchi', mine: false, diary: true },
      },
      beneficiary('B2', 'Verdi'),
    ]);
    vi.mocked(fetchTutorBoardPost).mockResolvedValue(post({ project: GOL }));
    renderPage();

    expect(
      await screen.findByRole('option', { name: /Rossi Mario \(1998\) – in carico a Lucia Bianchi/ }),
    ).toBeDisabled();
    expect(screen.getByRole('combobox', { name: /Beneficiario/ })).toHaveValue('B2');
  });

  it('annuncio aperto a tutti: il progetto è quello della presa in carico (US-1414)', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([
      beneficiary('B1', 'Rossi', undefined, IN_GOL),
      beneficiary('B2', 'Verdi', undefined, IN_POLIS),
    ]);
    vi.mocked(fetchTutorBoardPost).mockResolvedValue(post());
    vi.mocked(submitSpecialTicket).mockResolvedValue(created);
    renderPage();

    const chosen = await screen.findByRole('combobox', { name: /Beneficiario/ });
    expect(
      screen.getByText('È quello della presa in carico: scegli prima il beneficiario.'),
    ).toBeInTheDocument();
    expect(screen.queryByRole('combobox', { name: /Progetto/ })).not.toBeInTheDocument();
    await user.selectOptions(chosen, 'B2');
    expect(screen.getByText('Il progetto della presa in carico: POLIS.')).toBeInTheDocument();
    await expectNoAxeViolations();

    await user.click(screen.getByRole('button', { name: 'Invia la candidatura' }));
    await screen.findByRole('heading', { name: 'Candidatura inviata: segnalazione n. 41' });
    expect(vi.mocked(submitSpecialTicket).mock.calls[0][0]).toMatchObject({ projectId: 'PR2' });
  });

  it('annuncio riservato: chi non è in carico o è in carico in un altro progetto non si sceglie (US-1414)', async () => {
    vi.mocked(fetchMyBeneficiaries).mockResolvedValue([
      beneficiary('B1', 'Rossi', undefined, null),
      beneficiary('B2', 'Verdi', undefined, IN_POLIS),
      beneficiary('B3', 'Bianchi', undefined, IN_GOL),
    ]);
    vi.mocked(fetchTutorBoardPost).mockResolvedValue(post({ project: GOL }));
    renderPage();

    expect(
      await screen.findByRole('option', { name: 'Rossi Mario (1998) – da prendere in carico' }),
    ).toBeDisabled();
    expect(
      screen.getByRole('option', { name: 'Verdi Mario (1998) – in carico a te nel progetto POLIS' }),
    ).toBeDisabled();
    expect(screen.getByRole('combobox', { name: /Beneficiario/ })).toHaveValue('B3');
    await expectNoAxeViolations();
  });

  it('annuncio appena bloccato da un altro Tutor: il motivo del server con il focus', async () => {
    const user = userEvent.setup();
    vi.mocked(fetchTutorBoardPost).mockResolvedValue(post({ project: GOL }));
    vi.mocked(submitSpecialTicket).mockRejectedValue(
      conflict('L’annuncio #4 ha già una candidatura in valutazione'),
    );
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'Invia la candidatura' }));

    expect(
      await screen.findByText('Candidatura non inviata: L’annuncio #4 ha già una candidatura in valutazione'),
    ).toHaveFocus();
  });

  it('candidatura già in valutazione: nessun modulo', async () => {
    vi.mocked(fetchTutorBoardPost).mockResolvedValue(post({ candidatureInProgress: true }));
    renderPage();

    expect(
      await screen.findByRole('heading', { name: 'Candidatura già in valutazione' }),
    ).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Invia la candidatura' })).not.toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Torna alla bacheca' })).toHaveAttribute('href', '/bacheca');
  });

  it('annuncio non più in bacheca o di un altro progetto', async () => {
    vi.mocked(fetchTutorBoardPost).mockRejectedValue(
      new AxiosError('Not Found', '404', undefined, undefined, {
        status: 404,
        statusText: 'Not Found',
        headers: {},
        config: { headers: new AxiosHeaders() },
        data: { status: 404, message: 'Annuncio non trovato' },
      }),
    );
    renderPage();

    expect(
      await screen.findByRole('heading', { level: 1, name: 'Annuncio non trovato' }),
    ).toBeInTheDocument();
  });

  it('con un tirocinio finito da chiudere niente candidatura: l’elenco porta alla segnalazione', async () => {
    vi.mocked(fetchTutorBoardPost).mockResolvedValue(post({ project: GOL }));
    vi.mocked(fetchInternshipsToClose).mockResolvedValue([
      { ticketId: 'T12', ticketNumber: 12, endDate: '2026-11-20' },
    ]);
    renderPage();

    expect(
      await screen.findByRole('heading', { name: 'Prima chiudi i tirocini finiti' }),
    ).toBeInTheDocument();
    expect(
      screen.getByRole('link', { name: 'Segnalazione n. 12, fine prevista il 20/11/2026' }),
    ).toHaveAttribute('href', '/segnalazioni/T12');
    expect(screen.queryByRole('button', { name: /Invia/ })).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });
});
