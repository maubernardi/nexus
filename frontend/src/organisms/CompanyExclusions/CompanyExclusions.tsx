import { useEffect, useRef, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

import { Button } from '@/components/ui/button';
import { Textarea } from '@/components/ui/textarea';
import { apiError } from '@/config/api/errors';
import type { CompanyExclusion } from '@/config/api/ticketApi';
import { useExclusions, useRemoveExclusion } from '@/config/hooks/useTickets';
import { useFocusAfterRender } from '@/hooks/useFocusAfterRender';
import { FormField } from '@/molecules/FormField/FormField';

type Feedback = { kind: 'status' | 'alert'; text: string };

const MAX = 500;
const dateTime = new Intl.DateTimeFormat('it-IT', { dateStyle: 'short', timeStyle: 'short' });
const when = (iso: string): string => dateTime.format(new Date(iso));

/**
 * Aziende escluse per la segnalazione, con motivo, autore e data (US-603). Il Call Center toglie un'esclusione con il
 * motivo (US-606): l'azienda torna tra le compatibili e l'esclusione resta tra quelle tolte.
 */
export const CompanyExclusions = ({ ticketId }: { ticketId: string }) => {
  const { t } = useTranslation();
  const exclusions = useExclusions(ticketId);
  const remove = useRemoveExclusion();
  const [removing, setRemoving] = useState<CompanyExclusion | null>(null);
  const [reason, setReason] = useState('');
  const [error, setError] = useState<string | undefined>();
  const [feedback, setFeedback] = useState<Feedback | null>(null);
  const { ref: feedbackRef, requestFocus: focusFeedback } = useFocusAfterRender<HTMLParagraphElement>();
  const fieldRef = useRef<HTMLTextAreaElement>(null);
  const toggles = useRef(new Map<string, HTMLButtonElement>());

  useEffect(() => {
    if (removing) fieldRef.current?.focus();
  }, [removing]);

  if (!exclusions.data) return null;
  const active = exclusions.data.filter((x) => !x.removedAt);
  const removed = exclusions.data.filter((x) => x.removedAt);

  const open = (x: CompanyExclusion): void => {
    setFeedback(null);
    setReason('');
    setError(undefined);
    setRemoving(x);
  };

  const close = (): void => {
    const companyId = removing?.companyId;
    setRemoving(null);
    setError(undefined);
    if (companyId) toggles.current.get(companyId)?.focus();
  };

  const done = (next: Feedback): void => {
    setRemoving(null);
    setFeedback(next);
    focusFeedback();
  };

  const submit = async (event: FormEvent<HTMLFormElement>, x: CompanyExclusion): Promise<void> => {
    event.preventDefault();
    const text = reason.trim();
    if (text === '') {
      setError(t('form.errors.required'));
      fieldRef.current?.focus();
      return;
    }
    try {
      await remove.mutateAsync({ id: ticketId, companyId: x.companyId, reason: text });
      done({ kind: 'status', text: t('exclusion.removed', { company: x.companyName }) });
    } catch (e) {
      const body = apiError(e);
      const fieldError = body?.fieldErrors?.[0]?.message;
      if (fieldError) {
        setError(fieldError);
        fieldRef.current?.focus();
      } else {
        done({ kind: 'alert', text: body?.message ?? t('form.errors.generic') });
      }
    }
  };

  return (
    <section
      aria-labelledby="work-exclusions"
      className="space-y-3 rounded-xl border border-border bg-card p-4"
    >
      <h3 id="work-exclusions" className="font-semibold text-primary">
        {t('exclusion.heading')}
      </h3>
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
      {active.length === 0 ? (
        <p>{t('exclusion.empty')}</p>
      ) : (
        <ul className="space-y-3">
          {active.map((x) => {
            const formId = `exclusion-removal-${x.companyId}`;
            const isOpen = removing?.companyId === x.companyId;
            return (
              <li
                key={`${x.companyId}-${x.createdAt}`}
                className="space-y-2 border-l-4 border-primary/40 pl-3"
              >
                <p className="font-medium break-words">{x.companyName}</p>
                {x.reason && <p className="break-words">{x.reason}</p>}
                <p className="text-sm text-muted-foreground">
                  {t('exclusion.meta', { date: when(x.createdAt), author: x.authorName })}
                </p>
                <Button
                  ref={(el) => {
                    if (el) toggles.current.set(x.companyId, el);
                    else toggles.current.delete(x.companyId);
                  }}
                  type="button"
                  variant="outline"
                  size="sm"
                  aria-expanded={isOpen}
                  aria-controls={isOpen ? formId : undefined}
                  onClick={() => (isOpen ? close() : open(x))}
                >
                  {t('exclusion.remove')}
                  {/* spazio come nodo a sé: nome accessibile "Togli l’esclusione di Alfa" */}{' '}
                  <span className="sr-only">{t('exclusion.removeTarget', { company: x.companyName })}</span>
                </Button>
                {isOpen && (
                  <form
                    id={formId}
                    noValidate
                    aria-label={t('exclusion.removeForm', { company: x.companyName })}
                    onSubmit={(e) => void submit(e, x)}
                    className="space-y-3 rounded-xl border-2 border-primary p-4"
                  >
                    <p>{t('exclusion.removeText', { company: x.companyName })}</p>
                    <FormField
                      id={`${formId}-reason`}
                      label={t('exclusion.removeReason')}
                      required
                      error={error}
                      className="max-w-xl"
                    >
                      {(p) => (
                        <Textarea
                          {...p}
                          ref={fieldRef}
                          rows={2}
                          maxLength={MAX}
                          value={reason}
                          onChange={(e) => {
                            setReason(e.target.value);
                            setError(undefined);
                          }}
                        />
                      )}
                    </FormField>
                    <div className="flex flex-wrap gap-3">
                      <Button type="submit" disabled={remove.isPending}>
                        {t('exclusion.removeConfirm')}
                      </Button>
                      <Button type="button" variant="outline" onClick={close}>
                        {t('exclusion.removeCancel')}
                      </Button>
                    </div>
                  </form>
                )}
              </li>
            );
          })}
        </ul>
      )}
      {removed.length > 0 && (
        <>
          <h4 id="work-exclusions-removed" className="font-semibold">
            {t('exclusion.removedHeading')}
          </h4>
          <ul aria-labelledby="work-exclusions-removed" className="space-y-2">
            {removed.map((x) => (
              <li key={`${x.companyId}-${x.createdAt}`} className="border-l-4 border-border pl-3">
                <p className="font-medium break-words">{x.companyName}</p>
                <p className="break-words">
                  {x.reason
                    ? t('exclusion.excludedWith', {
                        date: when(x.createdAt),
                        author: x.authorName,
                        reason: x.reason,
                      })
                    : t('exclusion.excludedOn', { date: when(x.createdAt), author: x.authorName })}
                </p>
                <p className="break-words">
                  {t('exclusion.removedWith', {
                    date: when(x.removedAt ?? x.createdAt),
                    author: x.removalAuthorName,
                    reason: x.removalReason,
                  })}
                </p>
              </li>
            ))}
          </ul>
        </>
      )}
    </section>
  );
};
