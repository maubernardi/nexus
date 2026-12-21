import { useEffect, useId, useRef, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router';

import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { NativeSelect } from '@/components/ui/native-select';
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogTitle } from '@/components/ui/dialog';
import {
  TUTORING_OUTCOMES,
  type BeneficiaryTutoring,
  type TutoringHistoryItem,
  type TutoringNotice,
  type TutoringOutcome,
  type TutoringTicket,
} from '@/config/api/beneficiaryApi';
import { apiError } from '@/config/api/errors';
import type { TutoringStarted } from '@/config/api/tutoringApi';
import { useActiveCareAgencies } from '@/config/hooks/useReferenceData';
import {
  useCloseTutoring,
  useStartTutoring,
  useTransferTargets,
  useTransferTutoring,
} from '@/config/hooks/useTutoring';
import { isValidFiscalCode, normalizeFiscalCode } from '@/lib/fiscalCode';
import { formatIsoDate, formatIsoDateLong, todayIso } from '@/lib/isoDate';
import { TutoringDiary } from '@/organisms/TutoringDiary/TutoringDiary';
import { BENEFICIARY_PARAM } from '@/pages/TicketNewPage/TicketNewPage';

type BeneficiaryTutoringSectionProps = {
  /**
   * Il beneficiario della scheda: per inserire la segnalazione dal tutoraggio aperto (US-1407) e per prenderlo in carico
   * anche senza codice fiscale nella scheda (US-208).
   */
  beneficiaryId?: string;
  /** Nome per i testi e per il nome accessibile del pulsante. */
  name: string;
  /** Codice fiscale del beneficiario; se manca si scrive nella finestra «Prendi in carico» (US-208). */
  fiscalCode?: string;
  tutoring: BeneficiaryTutoring;
  /** Livello del titolo: 2 nella scheda, 3 dentro il risultato della ricerca. */
  headingLevel?: 2 | 3;
  /** Dopo l'avvio; senza, l'esito si annuncia nella sezione. */
  onStarted?: (started: TutoringStarted) => void;
  /** Il diario degli incontri del tutoraggio aperto, a chi lo vede (US-1404); non nel risultato della ricerca. */
  diary?: boolean;
};

/**
 * Testo del tutoraggio aperto o della segnalazione aperta di un altro Tutor (la propria non blocca, PO 02/12): il nome
 * del Tutor solo a chi è dello stesso progetto.
 */
const useNoticeText = (): ((notice: TutoringNotice, kind: 'open' | 'ticket') => string) => {
  const { t } = useTranslation();
  return (notice, kind) => {
    const project = notice.projectName;
    if (kind === 'open') {
      const date = notice.startedAt ? formatIsoDateLong(notice.startedAt) : '';
      if (notice.mine) return t('tutoring.openMine', { project, date });
      return notice.tutorName
        ? t('tutoring.openWith', { name: notice.tutorName, project, date })
        : t('tutoring.openElsewhere', { project });
    }
    return notice.tutorName
      ? t('tutoring.ticketWith', { name: notice.tutorName, project })
      : t('tutoring.ticketElsewhere', { project });
  };
};

/**
 * Presa in carico del beneficiario (US-1403, US-1413; fino al 09/12 «tutoraggio»): quella in corso, con «Chiudi la
 * presa in carico» per il suo Tutor e il Coordinatore (US-1405), «Sposta a un altro Tutor» per l'ADMIN e il
 * Coordinatore nella scheda (US-1409), le segnalazioni collegate, il diario solo nei progetti
 * con il tutoraggio e, per il suo Tutor, «Inserisci una segnalazione» (US-1407); oppure per il Tutor il pulsante
 * «Prendi in carico» o il motivo per cui non si prende (una presa in carico aperta o la segnalazione aperta di un altro
 * Tutor, Q15). Non compare a chi non ha progetti attivi, se il beneficiario non è
 * in carico.
 */
export const BeneficiaryTutoringSection = ({
  beneficiaryId,
  name,
  fiscalCode,
  tutoring,
  headingLevel = 2,
  onStarted,
  diary = true,
}: BeneficiaryTutoringSectionProps) => {
  const { t } = useTranslation();
  const headingId = useId();
  const noticeText = useNoticeText();
  const [dialogOpen, setDialogOpen] = useState(false);
  const [started, setStarted] = useState(false);
  const startedRef = useRef<HTMLParagraphElement>(null);
  const [closeOpen, setCloseOpen] = useState(false);
  const [closed, setClosed] = useState<TutoringOutcome | null>(null);
  const closedRef = useRef<HTMLParagraphElement>(null);
  const [transferOpen, setTransferOpen] = useState(false);
  const [transferred, setTransferred] = useState<Transferred | null>(null);
  const transferredRef = useRef<HTMLParagraphElement>(null);

  useEffect(() => {
    if (started) startedRef.current?.focus();
  }, [started]);

  useEffect(() => {
    if (closed) closedRef.current?.focus();
  }, [closed]);

  useEffect(() => {
    if (transferred) transferredRef.current?.focus();
  }, [transferred]);

  const canStartHere = tutoring.startProjects.length > 0;
  // lo storico solo nella scheda (US-1406), anche a chi non avvia tutoraggi (Call Center, ADMIN)
  const history = diary ? tutoring.history : [];
  if (!tutoring.open && !canStartHere && history.length === 0) return null;
  const Heading = headingLevel === 2 ? 'h2' : 'h3';

  let status: string;
  if (tutoring.open) status = noticeText(tutoring.open, 'open');
  else if (tutoring.openTicket) status = noticeText(tutoring.openTicket, 'ticket');
  else status = t('tutoring.notStarted');

  return (
    <section aria-labelledby={headingId} className="space-y-3 rounded-xl border border-border bg-card p-4">
      <Heading id={headingId} className="text-lg font-semibold text-primary">
        {t('tutoring.heading')}
      </Heading>
      {started && (
        <p
          ref={startedRef}
          tabIndex={-1}
          className="rounded-md border-l-4 border-primary bg-muted p-3 font-medium"
        >
          {t('tutoring.started', { name })}
        </p>
      )}
      {closed && (
        <p
          ref={closedRef}
          tabIndex={-1}
          className="rounded-md border-l-4 border-primary bg-muted p-3 font-medium"
        >
          {t('tutoring.closed', { outcome: t(`tutoring.outcomes.${closed}`) })}
        </p>
      )}
      {transferred && (
        <p
          ref={transferredRef}
          tabIndex={-1}
          className="rounded-md border-l-4 border-primary bg-muted p-3 font-medium"
        >
          {t('tutoring.transferred', { tutor: transferred.tutor, date: formatIsoDateLong(transferred.date) })}
        </p>
      )}
      <p>{status}</p>
      {diary && tutoring.open?.tickets && <LinkedTickets tickets={tutoring.open.tickets} />}
      {diary && beneficiaryId && tutoring.ticketProjectId && (
        <Button asChild size="lg" variant="outline" className="mr-3">
          <Link
            // il progetto è quello della presa in carico (US-1414): basta il beneficiario
            to={`/segnalazioni/nuova?${new URLSearchParams({ [BENEFICIARY_PARAM]: beneficiaryId }).toString()}`}
            aria-label={t('tutoring.sendTicketFor', { name })}
          >
            {t('tutoring.sendTicket')}
          </Link>
        </Button>
      )}
      {tutoring.closable && tutoring.open?.id && (
        <>
          <Button
            type="button"
            size="lg"
            variant="outline"
            className="mr-3"
            aria-label={t('tutoring.closeFor', { name })}
            onClick={() => setCloseOpen(true)}
          >
            {t('tutoring.close')}
          </Button>
          <CloseDialog
            open={closeOpen}
            name={name}
            tutoringId={tutoring.open.id}
            startedAt={tutoring.open.startedAt}
            onClose={() => setCloseOpen(false)}
            onClosed={(outcome) => {
              setCloseOpen(false);
              setStarted(false);
              setTransferred(null);
              setClosed(outcome);
            }}
          />
        </>
      )}
      {diary && tutoring.open && tutoring.transferableId && (
        <>
          <Button
            type="button"
            size="lg"
            variant="outline"
            aria-label={t('tutoring.transferFor', { name })}
            onClick={() => setTransferOpen(true)}
          >
            {t('tutoring.transfer')}
          </Button>
          <TransferDialog
            // una finestra nuova per ogni presa in carico: dopo lo spostamento riparte vuota
            key={tutoring.transferableId}
            open={transferOpen}
            name={name}
            tutoringId={tutoring.transferableId}
            startedAt={tutoring.open.startedAt}
            onClose={() => setTransferOpen(false)}
            onTransferred={(result) => {
              setTransferOpen(false);
              setStarted(false);
              setClosed(null);
              setTransferred(result);
            }}
          />
        </>
      )}
      {diary && tutoring.open?.id && tutoring.open.diary && (
        <TutoringDiary tutoringId={tutoring.open.id} headingLevel={headingLevel === 2 ? 3 : 4} />
      )}
      {tutoring.startable && (fiscalCode || beneficiaryId) && (
        <>
          <Button
            type="button"
            size="lg"
            aria-label={t('tutoring.startFor', { name })}
            onClick={() => setDialogOpen(true)}
          >
            {t('tutoring.start')}
          </Button>
          <StartDialog
            open={dialogOpen}
            name={name}
            beneficiaryId={beneficiaryId}
            fiscalCode={fiscalCode}
            projects={tutoring.startProjects}
            careAgencyMissing={tutoring.careAgencyMissing}
            onClose={() => setDialogOpen(false)}
            onStarted={(result) => {
              setDialogOpen(false);
              if (onStarted) onStarted(result);
              else setStarted(true);
            }}
          />
        </>
      )}
      {history.length > 0 && <TutoringHistory items={history} headingLevel={headingLevel === 2 ? 3 : 4} />}
    </section>
  );
};

/**
 * Segnalazioni collegate al tutoraggio (US-1407): dal numero si apre la segnalazione; restano collegate anche dopo la
 * chiusura (Q16). Niente se non ce ne sono.
 */
const LinkedTickets = ({ tickets }: { tickets: TutoringTicket[] }) => {
  const { t } = useTranslation();
  if (tickets.length === 0) return null;
  return (
    <div>
      <p className="font-medium">{t('tutoring.linkedTickets', { count: tickets.length })}</p>
      <ul className="list-disc pl-6">
        {tickets.map((ticket) => (
          <li key={ticket.id}>
            <Link to={`/segnalazioni/${ticket.id}`} className="text-primary underline underline-offset-4">
              {t('tutoring.ticketLink', { number: ticket.number })}
            </Link>{' '}
            {t('tutoring.ticketStatus', { status: t(`enums.ticketStatus.${ticket.status}`) })}
          </li>
        ))}
      </ul>
    </div>
  );
};

type TutoringHistoryProps = {
  items: TutoringHistoryItem[];
  headingLevel: 3 | 4;
};

/**
 * Tutoraggi precedenti (US-1406), dal più recente: progetto, Tutor, date ed esito; il diario in sola lettura si apre a
 * richiesta, solo per i Tutor (con l'id).
 */
const TutoringHistory = ({ items, headingLevel }: TutoringHistoryProps) => {
  const { t } = useTranslation();
  const headingId = useId();
  const Heading = headingLevel === 3 ? 'h3' : 'h4';
  const [shown, setShown] = useState<ReadonlySet<string>>(new Set());

  const toggle = (id: string): void =>
    setShown((current) => {
      const next = new Set(current);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });

  return (
    <section aria-labelledby={headingId} className="space-y-3 border-t border-border pt-3">
      <Heading id={headingId} className="font-semibold">
        {t('tutoring.historyHeading')}
      </Heading>
      <ul className="divide-y divide-border">
        {items.map((item, index) => {
          const from = formatIsoDateLong(item.startedAt);
          const to = formatIsoDateLong(item.closedAt);
          const key = item.id ?? `chiuso-${index}`;
          const open = item.id !== undefined && shown.has(item.id);
          const diaryId = `diario-${key}`;
          return (
            <li key={key} className="space-y-2 py-3">
              <p className="font-medium">{item.projectName}</p>
              <p>
                {t('tutoring.historyLine', {
                  tutor: item.tutorName,
                  from,
                  to,
                  outcome: t(`tutoring.outcomes.${item.outcome}`),
                })}
              </p>
              {item.tickets && <LinkedTickets tickets={item.tickets} />}
              {item.id && item.diary && (
                <>
                  <Button
                    type="button"
                    variant="outline"
                    aria-expanded={open}
                    aria-controls={open ? diaryId : undefined}
                    aria-label={t(open ? 'tutoring.hideMeetingsFor' : 'tutoring.showMeetingsFor', {
                      project: item.projectName,
                      from,
                    })}
                    onClick={() => item.id && toggle(item.id)}
                  >
                    {t(open ? 'tutoring.hideMeetings' : 'tutoring.showMeetings')}
                  </Button>
                  {open && (
                    <div id={diaryId}>
                      <TutoringDiary
                        tutoringId={item.id}
                        headingLevel={4}
                        label={t('tutoring.historyDiary', { project: item.projectName, from })}
                      />
                    </div>
                  )}
                </>
              )}
            </li>
          );
        })}
      </ul>
    </section>
  );
};

type StartDialogProps = {
  open: boolean;
  name: string;
  beneficiaryId?: string;
  /** Assente se la scheda non lo ha: si scrive qui ed entra nella scheda con la presa in carico (US-208). */
  fiscalCode?: string;
  projects: BeneficiaryTutoring['startProjects'];
  /** Manca l’ente che lo ha in carico: si sceglie qui, è obbligatorio per la presa in carico (PO, 10/12). */
  careAgencyMissing: boolean;
  onClose: () => void;
  onStarted: (started: TutoringStarted) => void;
};

const failure = (e: unknown, fallback: string): string => {
  const body = apiError(e);
  if (body?.fieldErrors?.[0]?.message) return body.fieldErrors[0].message;
  return body && (body.status === 400 || body.status === 404 || body.status === 409) && body.message
    ? body.message
    : fallback;
};

/**
 * Conferma della presa in carico (US-1403, US-1413): con più progetti attivi, prima si sceglie il progetto; se la scheda
 * non ha l'ente che lo ha in carico, si sceglie qui (PO, 10/12).
 */
const StartDialog = ({
  open,
  name,
  beneficiaryId,
  fiscalCode,
  projects,
  careAgencyMissing,
  onClose,
  onStarted,
}: StartDialogProps) => {
  const { t } = useTranslation();
  const start = useStartTutoring();
  // gli enti servono solo se manca nella scheda, e solo a finestra aperta
  const agencies = useActiveCareAgencies(open && careAgencyMissing);
  const [careAgencyId, setCareAgencyId] = useState('');
  const [agencyError, setAgencyError] = useState(false);
  const agencyId = useId();
  const errorId = useId();
  const single = projects.length === 1 ? projects[0] : undefined;
  const [projectId, setProjectId] = useState<string>(single?.id ?? '');
  const [startDate, setStartDate] = useState(todayIso);
  const [error, setError] = useState<string | null>(null);
  const [dateError, setDateError] = useState(false);
  const dateId = useId();
  const today = todayIso();
  const codeId = useId();
  const [code, setCode] = useState('');
  const [codeError, setCodeError] = useState(false);

  const onSubmit = async (event: FormEvent<HTMLFormElement>): Promise<void> => {
    event.preventDefault();
    const chosen = single?.id ?? projectId;
    const typed = normalizeFiscalCode(code);
    setDateError(false);
    setAgencyError(false);
    setCodeError(false);
    if (!fiscalCode && !isValidFiscalCode(typed)) {
      setCodeError(true);
      setError(t(typed ? 'tutoring.fiscalCodeInvalid' : 'tutoring.fiscalCodeRequired'));
      return;
    }
    if (!chosen) {
      setError(t('tutoring.projectRequired'));
      return;
    }
    if (careAgencyMissing && !careAgencyId) {
      setAgencyError(true);
      setError(t('tutoring.careAgencyRequired'));
      return;
    }
    // la data di avvio la sceglie chi avvia (PO, 03/12): non futura
    if (!startDate || startDate > today) {
      setDateError(true);
      setError(t(startDate ? 'tutoring.startDateFuture' : 'tutoring.startDateRequired'));
      return;
    }
    setError(null);
    try {
      onStarted(
        await start.mutateAsync({
          fiscalCode: fiscalCode ?? typed,
          ...(beneficiaryId ? { beneficiaryId } : {}),
          projectId: chosen,
          startDate,
          ...(careAgencyMissing ? { careAgencyId } : {}),
        }),
      );
    } catch (e) {
      const field = apiError(e)?.fieldErrors?.[0]?.field;
      setDateError(field === 'startDate');
      setAgencyError(field === 'careAgencyId');
      setCodeError(field === 'fiscalCode');
      setError(failure(e, t('tutoring.error')));
    }
  };

  return (
    <Dialog
      open={open}
      onOpenChange={(o) => {
        if (!o) {
          setError(null);
          onClose();
        }
      }}
    >
      <DialogContent className="sm:max-w-xl">
        <DialogTitle>{t('tutoring.startTitle', { name })}</DialogTitle>
        <DialogDescription>{t('tutoring.startDescription')}</DialogDescription>
        <form noValidate onSubmit={(e) => void onSubmit(e)} className="space-y-4">
          {!fiscalCode && (
            <div className="space-y-1">
              <label htmlFor={codeId} className="block text-sm font-medium">
                {t('tutoring.fiscalCode')}
              </label>
              <p id={`${codeId}-hint`} className="text-sm text-muted-foreground">
                {t('tutoring.fiscalCodeHint')}
              </p>
              <Input
                id={codeId}
                value={code}
                onChange={(e) => setCode(e.target.value)}
                autoComplete="off"
                spellCheck={false}
                autoCapitalize="characters"
                maxLength={24}
                aria-invalid={codeError || undefined}
                aria-describedby={codeError ? `${codeId}-hint ${errorId}` : `${codeId}-hint`}
                className="max-w-xs font-mono uppercase"
              />
            </div>
          )}
          {single ? (
            <p className="font-medium">{t('tutoring.projectOnly', { project: single.name })}</p>
          ) : (
            <fieldset aria-describedby={error ? errorId : undefined} className="space-y-2">
              <legend className="text-sm font-medium">{t('tutoring.project')}</legend>
              {projects.map((p) => (
                <label key={p.id} className="flex min-h-11 items-center gap-3">
                  <input
                    type="radio"
                    name="tutoring-project"
                    value={p.id}
                    checked={projectId === p.id}
                    onChange={() => setProjectId(p.id)}
                    className="size-5 accent-primary"
                  />
                  <span>{p.name}</span>
                </label>
              ))}
            </fieldset>
          )}
          <DateField
            id={dateId}
            label={t('tutoring.startDate')}
            value={startDate}
            max={today}
            onChange={setStartDate}
            errorId={dateError ? errorId : undefined}
          />
          {careAgencyMissing && (
            <div className="space-y-1">
              <label htmlFor={agencyId} className="block text-sm font-medium">
                {t('tutoring.careAgency')}
              </label>
              <p id={`${agencyId}-hint`} className="text-sm text-muted-foreground">
                {t('tutoring.careAgencyHint')}
              </p>
              <NativeSelect
                id={agencyId}
                value={careAgencyId}
                onChange={(e) => setCareAgencyId(e.target.value)}
                aria-invalid={agencyError || undefined}
                aria-describedby={agencyError ? `${agencyId}-hint ${errorId}` : `${agencyId}-hint`}
                className="max-w-md"
              >
                <option value="">{t('form.select')}</option>
                {(agencies.data ?? []).map((a) => (
                  <option key={a.id} value={a.id}>
                    {a.name}
                  </option>
                ))}
              </NativeSelect>
            </div>
          )}
          {error && (
            <p id={errorId} role="alert" className="font-medium text-destructive">
              {error}
            </p>
          )}
          <div className="flex flex-wrap justify-end gap-3">
            <DialogClose asChild>
              <Button type="button" variant="outline">
                {t('common.cancel')}
              </Button>
            </DialogClose>
            <Button type="submit" disabled={start.isPending}>
              {t('tutoring.confirm')}
            </Button>
          </div>
        </form>
      </DialogContent>
    </Dialog>
  );
};

type CloseDialogProps = {
  open: boolean;
  name: string;
  tutoringId: string;
  /** Giorno di avvio, la chiusura non va prima. */
  startedAt?: string;
  onClose: () => void;
  onClosed: (outcome: TutoringOutcome) => void;
};

/** Chiusura del tutoraggio con l'esito obbligatorio (US-1405). */
const CloseDialog = ({ open, name, tutoringId, startedAt, onClose, onClosed }: CloseDialogProps) => {
  const { t } = useTranslation();
  const close = useCloseTutoring();
  const errorId = useId();
  const dateId = useId();
  const [outcome, setOutcome] = useState<TutoringOutcome | ''>('');
  const [closeDate, setCloseDate] = useState(todayIso);
  const [error, setError] = useState<string | null>(null);
  const [dateError, setDateError] = useState(false);
  const today = todayIso();

  /** Il primo problema della data: vuota, futura, prima dell'avvio (PO, 03/12). */
  const dateProblem = (): string | null => {
    if (!closeDate) return t('tutoring.closeDateRequired');
    if (closeDate > today) return t('tutoring.closeDateFuture');
    if (startedAt && closeDate < startedAt) {
      return t('tutoring.closeDateBeforeStart', { date: formatIsoDate(startedAt) });
    }
    return null;
  };

  const onSubmit = async (event: FormEvent<HTMLFormElement>): Promise<void> => {
    event.preventDefault();
    setDateError(false);
    if (!outcome) {
      setError(t('tutoring.outcomeRequired'));
      return;
    }
    const problem = dateProblem();
    if (problem) {
      setDateError(true);
      setError(problem);
      return;
    }
    setError(null);
    try {
      await close.mutateAsync({ tutoringId, outcome, closeDate });
      onClosed(outcome);
    } catch (e) {
      setDateError(apiError(e)?.fieldErrors?.[0]?.field === 'closeDate');
      setError(failure(e, t('tutoring.closeError')));
    }
  };

  return (
    <Dialog
      open={open}
      onOpenChange={(o) => {
        if (!o) {
          setError(null);
          onClose();
        }
      }}
    >
      <DialogContent className="sm:max-w-xl">
        <DialogTitle>{t('tutoring.closeTitle', { name })}</DialogTitle>
        <DialogDescription>{t('tutoring.closeDescription')}</DialogDescription>
        <form noValidate onSubmit={(e) => void onSubmit(e)} className="space-y-4">
          <fieldset aria-describedby={error && !dateError ? errorId : undefined} className="space-y-2">
            <legend className="text-sm font-medium">{t('tutoring.outcome')}</legend>
            {TUTORING_OUTCOMES.map((o) => (
              <label key={o} className="flex min-h-11 items-center gap-3">
                <input
                  type="radio"
                  name="tutoring-outcome"
                  value={o}
                  checked={outcome === o}
                  onChange={() => setOutcome(o)}
                  className="size-5 accent-primary"
                />
                <span>{t(`tutoring.outcomes.${o}`)}</span>
              </label>
            ))}
          </fieldset>
          <DateField
            id={dateId}
            label={t('tutoring.closeDate')}
            value={closeDate}
            min={startedAt}
            max={today}
            onChange={setCloseDate}
            errorId={dateError ? errorId : undefined}
          />
          {error && (
            <p id={errorId} role="alert" className="font-medium text-destructive">
              {error}
            </p>
          )}
          <div className="flex flex-wrap justify-end gap-3">
            <DialogClose asChild>
              <Button type="button" variant="outline">
                {t('common.cancel')}
              </Button>
            </DialogClose>
            <Button type="submit" disabled={close.isPending}>
              {t('tutoring.closeConfirm')}
            </Button>
          </div>
        </form>
      </DialogContent>
    </Dialog>
  );
};

/** Lo spostamento appena fatto, per il messaggio di esito (US-1409). */
type Transferred = { tutor: string; date: string };

type TransferDialogProps = {
  open: boolean;
  name: string;
  tutoringId: string;
  /** Giorno di avvio, lo spostamento non va prima. */
  startedAt?: string;
  onClose: () => void;
  onTransferred: (result: Transferred) => void;
};

/**
 * Spostamento della presa in carico a un altro Tutor del progetto (US-1409): il Tutor e il giorno, oggi se non si
 * cambia; i Tutor arrivano all'apertura della finestra.
 */
const TransferDialog = ({
  open,
  name,
  tutoringId,
  startedAt,
  onClose,
  onTransferred,
}: TransferDialogProps) => {
  const { t } = useTranslation();
  const transfer = useTransferTutoring();
  const targets = useTransferTargets(tutoringId, open);
  const errorId = useId();
  const tutorFieldId = useId();
  const dateId = useId();
  const [tutorId, setTutorId] = useState('');
  const [transferDate, setTransferDate] = useState(todayIso);
  const [error, setError] = useState<string | null>(null);
  const [errorField, setErrorField] = useState<'tutor' | 'date' | null>(null);
  const today = todayIso();
  const options = targets.data ?? [];
  const noTargets = targets.isSuccess && options.length === 0;

  /** Il primo problema della data: vuota, futura, prima dell'avvio. */
  const dateProblem = (): string | null => {
    if (!transferDate) return t('tutoring.transferDateRequired');
    if (transferDate > today) return t('tutoring.transferDateFuture');
    if (startedAt && transferDate < startedAt) {
      return t('tutoring.transferDateBeforeStart', { date: formatIsoDate(startedAt) });
    }
    return null;
  };

  const fail = (field: 'tutor' | 'date' | null, message: string): void => {
    setErrorField(field);
    setError(message || null);
  };

  const onSubmit = async (event: FormEvent<HTMLFormElement>): Promise<void> => {
    event.preventDefault();
    if (!tutorId) {
      fail('tutor', t('tutoring.transferTutorRequired'));
      return;
    }
    const problem = dateProblem();
    if (problem) {
      fail('date', problem);
      return;
    }
    fail(null, '');
    try {
      await transfer.mutateAsync({ tutoringId, tutorId, transferDate });
      onTransferred({ tutor: options.find((o) => o.id === tutorId)?.name ?? '', date: transferDate });
    } catch (e) {
      const field = apiError(e)?.fieldErrors?.[0]?.field;
      fail(
        field === 'tutorId' ? 'tutor' : field === 'transferDate' ? 'date' : null,
        failure(e, t('tutoring.transferError')),
      );
    }
  };

  return (
    <Dialog
      open={open}
      onOpenChange={(o) => {
        if (!o) {
          setError(null);
          setErrorField(null);
          onClose();
        }
      }}
    >
      <DialogContent className="sm:max-w-xl">
        <DialogTitle>{t('tutoring.transferTitle', { name })}</DialogTitle>
        <DialogDescription>{t('tutoring.transferDescription')}</DialogDescription>
        <form noValidate onSubmit={(e) => void onSubmit(e)} className="space-y-4">
          <div className="space-y-1">
            <label htmlFor={tutorFieldId} className="block text-sm font-medium">
              {t('tutoring.transferTutor')}
            </label>
            <NativeSelect
              id={tutorFieldId}
              value={tutorId}
              onChange={(e) => setTutorId(e.target.value)}
              // attivo anche mentre i Tutor arrivano: all'apertura il focus va qui, sul primo campo
              disabled={noTargets}
              aria-invalid={errorField === 'tutor' || undefined}
              aria-describedby={errorField === 'tutor' ? errorId : undefined}
              className="max-w-md"
            >
              <option value="">{t('form.select')}</option>
              {options.map((o) => (
                <option key={o.id} value={o.id}>
                  {o.name}
                </option>
              ))}
            </NativeSelect>
            {targets.isPending && <p className="text-sm text-muted-foreground">{t('common.loading')}</p>}
            {targets.isError && (
              <p role="alert" className="font-medium text-destructive">
                {t('tutoring.transferTargetsError')}
              </p>
            )}
            {noTargets && <p>{t('tutoring.transferNoTargets')}</p>}
          </div>
          <DateField
            id={dateId}
            label={t('tutoring.transferDate')}
            value={transferDate}
            min={startedAt}
            max={today}
            onChange={setTransferDate}
            errorId={errorField === 'date' ? errorId : undefined}
          />
          {error && (
            <p id={errorId} role="alert" className="font-medium text-destructive">
              {error}
            </p>
          )}
          <div className="flex flex-wrap justify-end gap-3">
            <DialogClose asChild>
              <Button type="button" variant="outline">
                {t('common.cancel')}
              </Button>
            </DialogClose>
            <Button type="submit" disabled={transfer.isPending || noTargets}>
              {t('tutoring.transferConfirm')}
            </Button>
          </div>
        </form>
      </DialogContent>
    </Dialog>
  );
};

type DateFieldProps = {
  id: string;
  label: string;
  value: string;
  min?: string;
  max: string;
  onChange: (value: string) => void;
  /** L'errore che riguarda la data, se c'è. */
  errorId?: string;
};

/** Data di avvio o di chiusura del tutoraggio, scelta da chi la registra (PO, 03/12). */
const DateField = ({ id, label, value, min, max, onChange, errorId }: DateFieldProps) => (
  <div className="space-y-1">
    <label htmlFor={id} className="block text-sm font-medium">
      {label}
    </label>
    <Input
      id={id}
      type="date"
      value={value}
      min={min}
      max={max}
      aria-invalid={errorId ? true : undefined}
      aria-describedby={errorId}
      onChange={(e) => onChange(e.target.value)}
      className="max-w-3xs"
    />
  </div>
);
