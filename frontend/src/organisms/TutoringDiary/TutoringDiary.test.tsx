import { fireEvent, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AxiosError, AxiosHeaders } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import {
  addMeeting,
  correctMeeting,
  fetchTutoringDiary,
  type TutoringDiary as Diary,
} from '@/config/api/tutoringApi';
import { TutoringDiary } from '@/organisms/TutoringDiary/TutoringDiary';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

vi.mock('@/config/api/tutoringApi', () => ({
  fetchTutoringDiary: vi.fn(),
  addMeeting: vi.fn(),
  correctMeeting: vi.fn(),
}));

const A3 = { id: 'MT1', code: 'A3', name: 'A3' };
const B3 = { id: 'MT2', code: 'B3', name: 'B3' };
const PRIOR = { id: 'MT0', code: 'PREGRESSO', name: 'Pregresso' };
const OLD = { id: 'MT9', code: 'VECCHIA', name: 'Tipologia disattivata' };

const diary = (overrides: Partial<Diary> = {}): Diary => ({
  tutoringId: 'TU1',
  tutorName: 'Mario Rossi',
  notesVisible: true,
  editable: true,
  meetings: [
    { id: 'M2', date: '2026-12-01', type: A3, notes: 'Colloquio sul curriculum' },
    { id: 'M1', date: '2026-11-20', type: OLD, notes: 'Primo incontro' },
  ],
  types: [A3, B3, PRIOR],
  ...overrides,
});

const badRequest = (field: string, message: string): AxiosError =>
  new AxiosError('Bad Request', 'ERR_BAD_REQUEST', undefined, undefined, {
    status: 400,
    statusText: 'Bad Request',
    headers: {},
    config: { headers: new AxiosHeaders() },
    data: { status: 400, message: 'Dati non validi', fieldErrors: [{ field, message }] },
  });

const render = () =>
  renderWithProviders(
    <main>
      <h1>Mario Rossi</h1>
      <h2>Tutoraggio</h2>
      <TutoringDiary tutoringId="TU1" />
    </main>,
  );

describe('<TutoringDiary> (US-1404)', () => {
  beforeEach(() => {
    vi.mocked(fetchTutoringDiary).mockReset();
    vi.mocked(addMeeting).mockReset();
    vi.mocked(correctMeeting).mockReset();
  });

  it('il Tutor del tutoraggio: incontri dal più recente con le note, e i pulsanti', async () => {
    vi.mocked(fetchTutoringDiary).mockResolvedValue(diary());
    render();

    expect(screen.getByRole('heading', { level: 3, name: 'Diario degli incontri' })).toBeInTheDocument();
    const items = within(await screen.findByRole('list', { name: 'Incontri, dal più recente' })).getAllByRole(
      'listitem',
    );
    expect(items[0]).toHaveTextContent('1 dicembre 2026: A3');
    expect(items[0]).toHaveTextContent('Colloquio sul curriculum');
    expect(items[1]).toHaveTextContent('20 novembre 2026: Tipologia disattivata');
    expect(screen.getByRole('button', { name: 'Registra un incontro' })).toBeInTheDocument();
    expect(
      screen.getByRole('button', { name: 'Correggi l’incontro del 1 dicembre 2026' }),
    ).toBeInTheDocument();
    expect(fetchTutoringDiary).toHaveBeenCalledWith('TU1');
    await expectNoAxeViolations();
  });

  it('registra un incontro: controlli sui campi, poi l’esito con il focus', async () => {
    vi.mocked(fetchTutoringDiary).mockResolvedValue(diary({ meetings: [] }));
    vi.mocked(addMeeting).mockResolvedValue({
      id: 'M3',
      date: '2026-12-02',
      type: B3,
      notes: 'Visita in azienda',
    });
    const user = userEvent.setup();
    render();

    expect(await screen.findByText('Nessun incontro registrato.')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Registra un incontro' }));
    const dialog = await screen.findByRole('dialog', { name: 'Registra un incontro' });
    await expectNoAxeViolations();

    // tipologia e note mancanti; poi una data futura
    await user.click(within(dialog).getByRole('button', { name: 'Salva l’incontro' }));
    expect(within(dialog).getByRole('combobox', { name: 'Tipologia' })).toHaveFocus();
    expect(within(dialog).getByText('Scegli la tipologia')).toBeInTheDocument();
    expect(within(dialog).getByText('Scrivi le note dell’incontro')).toBeInTheDocument();
    fireEvent.change(within(dialog).getByLabelText('Data dell’incontro'), {
      target: { value: '2999-01-01' },
    });
    await user.selectOptions(within(dialog).getByRole('combobox', { name: 'Tipologia' }), 'B3');
    await user.type(within(dialog).getByRole('textbox', { name: 'Note' }), '  Visita in azienda  ');
    await user.click(within(dialog).getByRole('button', { name: 'Salva l’incontro' }));
    expect(within(dialog).getByText('La data dell’incontro non può essere futura')).toBeInTheDocument();
    expect(within(dialog).getByLabelText('Data dell’incontro')).toHaveFocus();
    expect(addMeeting).not.toHaveBeenCalled();

    fireEvent.change(within(dialog).getByLabelText('Data dell’incontro'), {
      target: { value: '2026-12-02' },
    });
    await user.click(within(dialog).getByRole('button', { name: 'Salva l’incontro' }));

    expect(addMeeting).toHaveBeenCalledWith('TU1', {
      date: '2026-12-02',
      meetingTypeId: 'MT2',
      notes: 'Visita in azienda',
    });
    expect(await screen.findByText('Incontro registrato.')).toHaveFocus();
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('corregge un incontro: i suoi valori nella finestra, anche con una tipologia disattivata', async () => {
    vi.mocked(fetchTutoringDiary).mockResolvedValue(diary());
    vi.mocked(correctMeeting).mockResolvedValue({
      id: 'M1',
      date: '2026-11-20',
      type: OLD,
      notes: 'Corretto',
    });
    const user = userEvent.setup();
    render();

    await user.click(await screen.findByRole('button', { name: 'Correggi l’incontro del 20 novembre 2026' }));
    const dialog = await screen.findByRole('dialog', { name: 'Correggi l’incontro del 20 novembre 2026' });
    expect(within(dialog).getByLabelText('Data dell’incontro')).toHaveValue('2026-11-20');
    expect(within(dialog).getByRole('combobox', { name: 'Tipologia' })).toHaveDisplayValue(
      'Tipologia disattivata',
    );
    const notes = within(dialog).getByRole('textbox', { name: 'Note' });
    expect(notes).toHaveValue('Primo incontro');
    await user.clear(notes);
    await user.type(notes, 'Corretto');
    await user.click(within(dialog).getByRole('button', { name: 'Salva l’incontro' }));

    expect(correctMeeting).toHaveBeenCalledWith('TU1', 'M1', {
      date: '2026-11-20',
      meetingTypeId: 'MT9',
      notes: 'Corretto',
    });
    expect(await screen.findByText('Incontro corretto.')).toHaveFocus();
  });

  it('l’errore del server resta sul suo campo', async () => {
    vi.mocked(fetchTutoringDiary).mockResolvedValue(diary());
    vi.mocked(addMeeting).mockRejectedValue(badRequest('meetingTypeId', 'Scegli una tipologia del progetto'));
    const user = userEvent.setup();
    render();

    await user.click(await screen.findByRole('button', { name: 'Registra un incontro' }));
    const dialog = await screen.findByRole('dialog');
    await user.selectOptions(within(dialog).getByRole('combobox', { name: 'Tipologia' }), 'A3');
    await user.type(within(dialog).getByRole('textbox', { name: 'Note' }), 'Note');
    await user.click(within(dialog).getByRole('button', { name: 'Salva l’incontro' }));

    expect(await within(dialog).findByText('Scegli una tipologia del progetto')).toBeInTheDocument();
    expect(within(dialog).getByRole('combobox', { name: 'Tipologia' })).toHaveAttribute(
      'aria-invalid',
      'true',
    );
    await expectNoAxeViolations();
  });

  it('un collega del progetto: date e tipologie, senza note né pulsanti', async () => {
    vi.mocked(fetchTutoringDiary).mockResolvedValue(
      diary({
        notesVisible: false,
        editable: false,
        types: [],
        meetings: [{ id: 'M2', date: '2026-12-01', type: A3 }],
      }),
    );
    render();

    expect(await screen.findByText('1 dicembre 2026: A3')).toBeInTheDocument();
    expect(
      screen.getByText(
        'Le note le leggono solo il Tutor della presa in carico, il Tutor a cui è stata spostata e il Coordinatore del progetto.',
      ),
    ).toBeInTheDocument();
    expect(screen.queryByRole('button')).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });
});
