import { fireEvent, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { fetchReportProjects } from '@/config/api/referenceApi';
import { downloadProjectReport } from '@/config/api/reportApi';
import { saveBlob } from '@/lib/download';
import { dayAfter, todayIso } from '@/lib/isoDate';
import { ReportsPage } from '@/pages/ReportsPage/ReportsPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderRoutes } from '@/tests/renderWithProviders';

vi.mock('@/config/api/referenceApi', () => ({ fetchReportProjects: vi.fn() }));
vi.mock('@/config/api/reportApi', () => ({ downloadProjectReport: vi.fn() }));
vi.mock('@/lib/download', () => ({ saveBlob: vi.fn() }));

const GOL = { id: 'P1', code: 'GOL', name: 'GOL', active: true };
const OLD = { id: 'P2', code: 'OLD 2', name: 'Vecchio progetto', active: false };
const SUBMIT = 'Scarica il report (.xlsx)';

const renderPage = () =>
  renderRoutes({
    routes: [
      {
        path: '/report',
        element: (
          <main>
            <ReportsPage />
          </main>
        ),
      },
    ],
    initialPath: '/report',
  });

const project = () => screen.findByRole('combobox', { name: 'Progetto (obbligatorio)' });
const date = () => screen.getByLabelText(/^Al /);
const from = () => screen.getByLabelText('Dal');
const submit = () => userEvent.click(screen.getByRole('button', { name: SUBMIT }));

describe('<ReportsPage> (US-1411, US-1412)', () => {
  beforeEach(() => {
    vi.mocked(fetchReportProjects).mockReset().mockResolvedValue([GOL, OLD]);
    vi.mocked(downloadProjectReport)
      .mockReset()
      .mockResolvedValue(new Blob(['xlsx']));
    vi.mocked(saveBlob).mockReset();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('propone i progetti, con i disattivati segnati, oggi come data e la spiegazione dei fogli', async () => {
    const { container } = renderPage();

    expect(screen.getByRole('heading', { level: 1, name: 'Report' })).toBeInTheDocument();
    expect(await project()).toHaveValue('');
    expect(
      within(await project())
        .getAllByRole('option')
        .map((o) => o.textContent),
    ).toEqual(['Scegli il progetto', 'GOL', 'Vecchio progetto (disattivato)']);
    expect(date()).toHaveValue(todayIso());
    // prima «Dal», poi «Al» (PO, 17/12)
    expect(from().compareDocumentPosition(date()) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    expect(from()).toHaveValue('');
    expect(screen.getAllByRole('term').map((dt) => dt.textContent)).toEqual([
      'Beneficiari attivi',
      'Tirocini attivi',
      'Segnalazioni inserite',
      'Statistiche sui beneficiari',
      'Mansioni richieste',
      'Esiti',
      'Tempi',
    ]);
    expect(from()).toHaveAccessibleDescription(/il primo giorno per le segnalazioni e le statistiche/);
    await expectNoAxeViolations(container);
  });

  it('con un solo progetto è già scelto: si scarica subito, con il nome del server', async () => {
    vi.mocked(fetchReportProjects).mockResolvedValue([GOL]);
    renderPage();
    expect(await project()).toHaveValue('P1');
    await submit();

    expect(downloadProjectReport).toHaveBeenCalledWith(
      { projectId: 'P1', date: todayIso(), from: undefined },
      expect.anything(),
    );
    const name = `report-GOL-${todayIso()}.xlsx`;
    expect(saveBlob).toHaveBeenCalledWith(expect.any(Blob), name);
    expect(screen.getByRole('status')).toHaveTextContent(`Report scaricato: ${name}`);
    expect(screen.getByRole('button', { name: SUBMIT })).toHaveFocus();
  });

  it('progetto, data e «Dal» scelti; nel nome del file solo lettere, cifre e trattini', async () => {
    renderPage();
    await userEvent.selectOptions(await project(), 'P2');
    fireEvent.change(date(), { target: { value: '2026-10-25' } });
    fireEvent.change(from(), { target: { value: '2026-10-01' } });
    await submit();

    expect(downloadProjectReport).toHaveBeenCalledWith(
      { projectId: 'P2', date: '2026-10-25', from: '2026-10-01' },
      expect.anything(),
    );
    expect(saveBlob).toHaveBeenCalledWith(expect.any(Blob), 'report-OLD-2-2026-10-25.xlsx');
  });

  it('senza progetto e con le date sbagliate: riepilogo con il focus e nessuno scaricamento', async () => {
    const { container } = renderPage();
    await project();
    fireEvent.change(date(), { target: { value: dayAfter(todayIso()) } });
    await submit();

    const summary = await screen.findByRole('alert');
    expect(summary).toHaveFocus();
    expect(summary).toHaveTextContent('Progetto: Scegli il progetto');
    expect(summary).toHaveTextContent('Al: La data non può essere futura');
    await expectNoAxeViolations(container);

    await userEvent.selectOptions(await project(), 'P1');
    fireEvent.change(date(), { target: { value: '2026-10-25' } });
    fireEvent.change(from(), { target: { value: '2026-10-26' } });
    await submit();
    expect(await screen.findByRole('alert')).toHaveTextContent('Dal: Non può essere dopo «Al»');
    expect(from()).toHaveAttribute('aria-invalid', 'true');

    // corretto «Al», anche «Dal» torna valido
    fireEvent.change(date(), { target: { value: '2026-10-27' } });
    await waitFor(() => expect(screen.queryByRole('alert')).not.toBeInTheDocument());
    expect(downloadProjectReport).not.toHaveBeenCalled();

    fireEvent.change(date(), { target: { value: '' } });
    expect(await screen.findByRole('alert')).toHaveTextContent('Al: Scegli la data');
  });

  it('«Dal» scritto a metà: lo segnala, invece di contare dall’inizio', async () => {
    vi.mocked(fetchReportProjects).mockResolvedValue([GOL]);
    renderPage();
    await project();
    vi.spyOn(from() as HTMLInputElement, 'validity', 'get').mockReturnValue({
      badInput: true,
    } as ValidityState);
    await submit();
    expect(await screen.findByRole('alert')).toHaveTextContent('Dal: Completa la data o svuota il campo');
    expect(downloadProjectReport).not.toHaveBeenCalled();
  });

  it('se lo scaricamento non riesce lo dice, e si riprova', async () => {
    vi.mocked(fetchReportProjects).mockResolvedValue([GOL]);
    vi.mocked(downloadProjectReport).mockRejectedValueOnce(new Error('rete'));
    const { container } = renderPage();
    await project();
    await submit();
    expect(screen.getByRole('status')).toHaveTextContent('Report non scaricato');
    expect(saveBlob).not.toHaveBeenCalled();
    await expectNoAxeViolations(container);
    await submit();
    expect(screen.getByRole('status')).toHaveTextContent('Report scaricato');
  });

  it('durante lo scaricamento il pulsante non ne avvia un altro', async () => {
    vi.mocked(fetchReportProjects).mockResolvedValue([GOL]);
    vi.mocked(downloadProjectReport).mockReturnValue(new Promise(() => {}));
    renderPage();
    await project();
    await submit();
    expect(screen.getByRole('status')).toHaveTextContent('Preparazione del report…');
    expect(screen.getByRole('button', { name: SUBMIT })).toHaveAttribute('aria-disabled', 'true');
    await submit();
    expect(downloadProjectReport).toHaveBeenCalledTimes(1);
  });

  it('senza progetti lo dice', async () => {
    vi.mocked(fetchReportProjects).mockResolvedValue([]);
    renderPage();
    expect(await screen.findByText('Nessun progetto assegnato.')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: SUBMIT })).not.toBeInTheDocument();
  });

  it('se i progetti non arrivano, si riprova', async () => {
    vi.mocked(fetchReportProjects)
      .mockReset()
      .mockRejectedValueOnce(new Error('rete'))
      .mockResolvedValue([GOL]);
    renderPage();
    expect(await screen.findByRole('alert')).toHaveTextContent('Impossibile caricare i tuoi progetti');
    await userEvent.click(screen.getByRole('button', { name: 'Riprova' }));
    expect(await project()).toHaveValue('P1');
  });
});
