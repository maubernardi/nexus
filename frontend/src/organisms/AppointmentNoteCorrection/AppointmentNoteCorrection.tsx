import { useEffect, useRef, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

import { Button } from '@/components/ui/button';
import { Textarea } from '@/components/ui/textarea';
import { apiError } from '@/config/api/errors';
import type { TicketDetail } from '@/config/api/ticketApi';
import { useCorrectAppointmentNote } from '@/config/hooks/useTickets';
import { useFocusAfterRender } from '@/hooks/useFocusAfterRender';
import { FormField } from '@/molecules/FormField/FormField';

type Feedback = { kind: 'status' | 'alert'; text: string };

const MAX = 1000;

/**
 * Correzione della nota dell'appuntamento (US-804): solo il Tutor della segnalazione, in «Appuntamento». La nota è
 * obbligatoria (PO, 30/11); quella di prima resta nella cronologia, l'operatore vede la nuova senza avvisi.
 */
export const AppointmentNoteCorrection = ({ ticket }: { ticket: TicketDetail }) => {
  const { t } = useTranslation();
  const correct = useCorrectAppointmentNote();
  const [open, setOpen] = useState(false);
  const [value, setValue] = useState('');
  // la versione dell'apertura del modulo: se intanto la segnalazione cambia, il server lo dice (niente sovrascritture)
  const [version, setVersion] = useState(ticket.version);
  const [error, setError] = useState<string | undefined>();
  const [feedback, setFeedback] = useState<Feedback | null>(null);
  const feedbackRef = useRef<HTMLParagraphElement>(null);
  const fieldRef = useRef<HTMLTextAreaElement>(null);
  // il pulsante torna con la chiusura del modulo: il focus ci va dopo il render
  const { ref: toggleRef, requestFocus: focusToggle } = useFocusAfterRender<HTMLButtonElement>();

  useEffect(() => {
    if (open) fieldRef.current?.focus();
  }, [open]);
  useEffect(() => {
    if (feedback) feedbackRef.current?.focus();
  }, [feedback]);

  const close = (): void => {
    setOpen(false);
    setError(undefined);
    focusToggle();
  };

  const submit = async (event: FormEvent<HTMLFormElement>): Promise<void> => {
    event.preventDefault();
    const note = value.trim();
    if (note === '') {
      setError(t('form.errors.required'));
      fieldRef.current?.focus();
      return;
    }
    try {
      await correct.mutateAsync({ id: ticket.id, form: { version, note } });
      setOpen(false);
      setError(undefined);
      setFeedback({ kind: 'status', text: t('work.appointment.corrected') });
    } catch (e) {
      const body = apiError(e);
      const fieldError = body?.fieldErrors?.[0]?.message;
      if (fieldError) {
        setError(fieldError);
        fieldRef.current?.focus();
      } else {
        setOpen(false);
        setFeedback({ kind: 'alert', text: body?.message ?? t('form.errors.generic') });
      }
    }
  };

  return (
    <div className="space-y-3">
      {feedback && (
        <p
          ref={feedbackRef}
          role={feedback.kind}
          tabIndex={-1}
          className={
            feedback.kind === 'alert'
              ? 'rounded-md border-2 border-destructive p-3 font-medium text-destructive'
              : 'rounded-md border-l-4 border-primary bg-background p-3 font-medium'
          }
        >
          {feedback.text}
        </p>
      )}
      {open ? (
        <form
          noValidate
          aria-label={t('work.appointment.correctForm')}
          onSubmit={(e) => void submit(e)}
          className="space-y-3"
        >
          <FormField
            id="work-appointment-note-correction"
            label={t('work.appointment.correctLabel')}
            hint={t('work.appointment.correctHint')}
            required
            error={error}
            className="max-w-xl"
          >
            {(p) => (
              <Textarea
                {...p}
                ref={fieldRef}
                rows={3}
                maxLength={MAX}
                value={value}
                onChange={(e) => {
                  setValue(e.target.value);
                  setError(undefined);
                }}
              />
            )}
          </FormField>
          <div className="flex flex-wrap gap-3">
            <Button type="submit" disabled={correct.isPending}>
              {t('work.appointment.correctSave')}
            </Button>
            <Button type="button" variant="outline" onClick={close}>
              {t('work.appointment.correctCancel')}
            </Button>
          </div>
        </form>
      ) : (
        <Button
          ref={toggleRef}
          type="button"
          variant="outline"
          size="sm"
          onClick={() => {
            setFeedback(null);
            setValue(ticket.appointmentNote ?? '');
            setVersion(ticket.version);
            setOpen(true);
          }}
        >
          {t('work.appointment.correct')}
        </Button>
      )}
    </div>
  );
};
