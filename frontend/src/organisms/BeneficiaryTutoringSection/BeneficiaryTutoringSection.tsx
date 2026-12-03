import { useEffect, useId, useRef, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

import { Button } from '@/components/ui/button';
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogTitle } from '@/components/ui/dialog';
import {
  TUTORING_OUTCOMES,
  type BeneficiaryTutoring,
  type TutoringNotice,
  type TutoringOutcome,
} from '@/config/api/beneficiaryApi';
import { apiError } from '@/config/api/errors';
import type { TutoringStarted } from '@/config/api/tutoringApi';
import { useCloseTutoring, useStartTutoring } from '@/config/hooks/useTutoring';
import { TutoringDiary } from '@/organisms/TutoringDiary/TutoringDiary';

const dateFormat = new Intl.DateTimeFormat('it-IT', { dateStyle: 'long' });

type BeneficiaryTutoringSectionProps = {
  /** Nome per i testi e per il nome accessibile del pulsante. */
  name: string;
  /** Codice fiscale del beneficiario: serve all'avvio (US-207). */
  fiscalCode?: string;
  /** L'utente modifica la scheda: senza codice fiscale gli si dice di inserirlo con «Modifica». */
  editable?: boolean;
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
      const date = notice.startedAt ? dateFormat.format(new Date(notice.startedAt)) : '';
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
 * Tutoraggio del beneficiario (US-1403): quello in corso, con «Chiudi il tutoraggio» per il suo Tutor e il Coordinatore
 * (US-1405), oppure per il Tutor il pulsante «Avvia il tutoraggio» o il
 * motivo per cui non si avvia (un tutoraggio aperto o la segnalazione aperta di un altro Tutor, Q15; il codice fiscale
 * mancante, US-207). Non compare a chi non ha progetti con il tutoraggio, se il beneficiario non è in tutoraggio.
 */
export const BeneficiaryTutoringSection = ({
  name,
  fiscalCode,
  editable = false,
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

  useEffect(() => {
    if (started) startedRef.current?.focus();
  }, [started]);

  useEffect(() => {
    if (closed) closedRef.current?.focus();
  }, [closed]);

  const canStartHere = tutoring.startProjects.length > 0;
  if (!tutoring.open && !canStartHere) return null;
  const Heading = headingLevel === 2 ? 'h2' : 'h3';

  let status: string;
  if (tutoring.open) status = noticeText(tutoring.open, 'open');
  else if (tutoring.openTicket) status = noticeText(tutoring.openTicket, 'ticket');
  else if (!fiscalCode) status = t(editable ? 'tutoring.fiscalCodeNeededEdit' : 'tutoring.fiscalCodeNeeded');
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
      <p>{status}</p>
      {tutoring.closable && tutoring.open?.id && (
        <>
          <Button
            type="button"
            size="lg"
            variant="outline"
            aria-label={t('tutoring.closeFor', { name })}
            onClick={() => setCloseOpen(true)}
          >
            {t('tutoring.close')}
          </Button>
          <CloseDialog
            open={closeOpen}
            name={name}
            tutoringId={tutoring.open.id}
            onClose={() => setCloseOpen(false)}
            onClosed={(outcome) => {
              setCloseOpen(false);
              setStarted(false);
              setClosed(outcome);
            }}
          />
        </>
      )}
      {diary && tutoring.open?.id && (
        <TutoringDiary tutoringId={tutoring.open.id} headingLevel={headingLevel === 2 ? 3 : 4} />
      )}
      {tutoring.startable && fiscalCode && (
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
            fiscalCode={fiscalCode}
            projects={tutoring.startProjects}
            onClose={() => setDialogOpen(false)}
            onStarted={(result) => {
              setDialogOpen(false);
              if (onStarted) onStarted(result);
              else setStarted(true);
            }}
          />
        </>
      )}
    </section>
  );
};

type StartDialogProps = {
  open: boolean;
  name: string;
  fiscalCode: string;
  projects: BeneficiaryTutoring['startProjects'];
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

/** Conferma dell'avvio; con più progetti con il tutoraggio, prima si sceglie il progetto. */
const StartDialog = ({ open, name, fiscalCode, projects, onClose, onStarted }: StartDialogProps) => {
  const { t } = useTranslation();
  const start = useStartTutoring();
  const errorId = useId();
  const single = projects.length === 1 ? projects[0] : undefined;
  const [projectId, setProjectId] = useState<string>(single?.id ?? '');
  const [error, setError] = useState<string | null>(null);

  const onSubmit = async (event: FormEvent<HTMLFormElement>): Promise<void> => {
    event.preventDefault();
    const chosen = single?.id ?? projectId;
    if (!chosen) {
      setError(t('tutoring.projectRequired'));
      return;
    }
    setError(null);
    try {
      onStarted(await start.mutateAsync({ fiscalCode, projectId: chosen }));
    } catch (e) {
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
  onClose: () => void;
  onClosed: (outcome: TutoringOutcome) => void;
};

/** Chiusura del tutoraggio con l'esito obbligatorio (US-1405). */
const CloseDialog = ({ open, name, tutoringId, onClose, onClosed }: CloseDialogProps) => {
  const { t } = useTranslation();
  const close = useCloseTutoring();
  const errorId = useId();
  const [outcome, setOutcome] = useState<TutoringOutcome | ''>('');
  const [error, setError] = useState<string | null>(null);

  const onSubmit = async (event: FormEvent<HTMLFormElement>): Promise<void> => {
    event.preventDefault();
    if (!outcome) {
      setError(t('tutoring.outcomeRequired'));
      return;
    }
    setError(null);
    try {
      await close.mutateAsync({ tutoringId, outcome });
      onClosed(outcome);
    } catch (e) {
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
          <fieldset aria-describedby={error ? errorId : undefined} className="space-y-2">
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
