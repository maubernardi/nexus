import { useEffect, useId, useRef, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useNavigate } from 'react-router';

import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import type { BeneficiaryLookup } from '@/config/api/beneficiaryApi';
import { apiError } from '@/config/api/errors';
import { useLookupBeneficiary } from '@/config/hooks/useBeneficiaries';
import { isValidFiscalCode, normalizeFiscalCode } from '@/lib/fiscalCode';
import type { BeneficiaryLinkState } from '@/pages/BeneficiaryPage/BeneficiaryPage';
import { BeneficiaryTutoringSection } from '@/organisms/BeneficiaryTutoringSection/BeneficiaryTutoringSection';

type FiscalCodeLookupProps = {
  /**
   * Primo passo del censimento (US-208): testi propri e, se nessuno ha il codice, si passa al modulo con il codice già
   * scritto invece di dirlo.
   */
  census?: {
    heading: string;
    intro: string;
    submit: string;
    onNotFound: (code: string) => void;
    /** Il codice di prima, tornando da «Cambia il codice fiscale»: il focus va sulla casella. */
    initialCode?: string;
  };
};

/**
 * Ricerca di un beneficiario con il codice fiscale esatto (US-1403), per avviarne il tutoraggio anche se lo segue un
 * altro Tutor: nessun elenco dei beneficiari di altri. Il codice va nel corpo della richiesta, mai nell'indirizzo.
 */
export const FiscalCodeLookup = ({ census }: FiscalCodeLookupProps) => {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const lookup = useLookupBeneficiary();
  const headingId = useId();
  const fieldId = useId();
  const errorId = useId();
  const inputRef = useRef<HTMLInputElement>(null);
  const [value, setValue] = useState(census?.initialCode ?? '');
  const [error, setError] = useState<string | null>(null);
  const [notFound, setNotFound] = useState(false);
  const [found, setFound] = useState<{ code: string; beneficiary: BeneficiaryLookup } | null>(null);
  const returning = census?.initialCode !== undefined;

  useEffect(() => {
    if (returning) inputRef.current?.focus();
  }, [returning]);

  const onSubmit = async (event: FormEvent<HTMLFormElement>): Promise<void> => {
    event.preventDefault();
    const code = normalizeFiscalCode(value);
    setFound(null);
    setNotFound(false);
    if (!code) {
      setError(t('fiscalCodeLookup.required'));
      inputRef.current?.focus();
      return;
    }
    if (!isValidFiscalCode(code)) {
      setError(t('fiscalCodeLookup.invalid'));
      inputRef.current?.focus();
      return;
    }
    setError(null);
    try {
      setFound({ code, beneficiary: await lookup.mutateAsync(code) });
    } catch (e) {
      const status = apiError(e)?.status;
      if (status === 404 && census) census.onNotFound(code);
      else if (status === 404) setNotFound(true);
      else setError(t('fiscalCodeLookup.error'));
    }
  };

  const b = found?.beneficiary;
  const name = b ? `${b.firstName} ${b.lastName}` : '';

  return (
    <section aria-labelledby={headingId} className="space-y-3 rounded-xl border border-border bg-card p-4">
      <h2 id={headingId} className="text-lg font-semibold text-primary">
        {census?.heading ?? t('fiscalCodeLookup.heading')}
      </h2>
      <p className="text-muted-foreground">{census?.intro ?? t('fiscalCodeLookup.intro')}</p>
      <form noValidate onSubmit={(e) => void onSubmit(e)} className="space-y-1">
        <label htmlFor={fieldId} className="block text-sm font-medium">
          {t('fiscalCodeLookup.label')}
        </label>
        <div className="flex flex-wrap gap-3">
          <Input
            ref={inputRef}
            id={fieldId}
            value={value}
            autoComplete="off"
            spellCheck={false}
            autoCapitalize="characters"
            maxLength={24}
            aria-invalid={error ? true : undefined}
            aria-describedby={error ? errorId : undefined}
            onChange={(e) => setValue(e.target.value)}
            className="max-w-xs flex-1 font-mono uppercase"
          />
          <Button
            type="submit"
            size="lg"
            variant={census ? 'default' : 'outline'}
            disabled={lookup.isPending}
          >
            {census?.submit ?? t('fiscalCodeLookup.submit')}
          </Button>
        </div>
        {error && (
          <p id={errorId} role="alert" className="text-sm font-medium text-destructive">
            {error}
          </p>
        )}
      </form>

      {/* annuncio dell'esito: aria-live senza role, la pagina ha già il suo «status» con il conteggio */}
      <div aria-live="polite">
        {notFound && <p className="font-medium">{t('fiscalCodeLookup.notFound')}</p>}
        {b && (
          <p className="font-medium">
            {t('fiscalCodeLookup.resultCaption')}: {name},{' '}
            {t('fiscalCodeLookup.birthYear', { year: b.birthYear })}
          </p>
        )}
      </div>
      {b && found && (
        <div className="space-y-3">
          {b.visible && (
            <Link
              to={`/beneficiari/${b.id}`}
              aria-label={t('fiscalCodeLookup.openFor', { name })}
              className="inline-block text-primary underline underline-offset-4"
            >
              {t('fiscalCodeLookup.open')}
            </Link>
          )}
          <BeneficiaryTutoringSection
            name={name}
            fiscalCode={found.code}
            tutoring={b.tutoring}
            headingLevel={3}
            diary={false}
            onStarted={(started) =>
              void navigate(`/beneficiari/${started.beneficiaryId}`, {
                state: { tutoringStarted: true } satisfies BeneficiaryLinkState,
              })
            }
          />
        </div>
      )}
    </section>
  );
};
