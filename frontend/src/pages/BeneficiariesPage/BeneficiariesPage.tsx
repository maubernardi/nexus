import { useEffect, useMemo, useRef, useState, type FormEvent } from 'react';
import { Plus } from 'lucide-react';
import type { TFunction } from 'i18next';
import { useTranslation } from 'react-i18next';
import { Link, useSearchParams } from 'react-router';

import { PageHeading } from '@/atoms/PageHeading/PageHeading';
import { RetentionBadge } from '@/atoms/RetentionBadge/RetentionBadge';
import { Button } from '@/components/ui/button';
import { Checkbox } from '@/components/ui/checkbox';
import { Input } from '@/components/ui/input';
import type { BeneficiarySummary } from '@/config/api/beneficiaryApi';
import { useMyBeneficiaries } from '@/config/hooks/useBeneficiaries';
import { useCurrentUser } from '@/config/hooks/useCurrentUser';
import { cn } from '@/lib/utils';
import { FiscalCodeLookup } from '@/organisms/FiscalCodeLookup/FiscalCodeLookup';
import { RetentionDecision } from '@/organisms/RetentionDecision/RetentionDecision';
import { HomeBackLink } from '@/molecules/HomeBackLink/HomeBackLink';

// parametri dell'indirizzo: Indietro e link condivisi mantengono ricerca e filtro
const SEARCH_PARAM = 'q';
const TO_ANONYMIZE_PARAM = 'anonimizzare';

const normalize = (value: string): string =>
  value
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
    .toLocaleLowerCase('it');

/**
 * Chi lo ha in carico (US-1414): la scheda la modifica solo il Tutor della presa in carico, gli altri la leggono. Il
 * nome del Tutor solo a chi è dello stesso progetto, agli altri il progetto (Q15).
 */
const inChargeText = (b: BeneficiarySummary, t: TFunction): string => {
  if (b.inChargeProject) return t('beneficiary.inChargeMine', { project: b.inChargeProject.name });
  if (b.blockingTutoring?.tutorName)
    return t('beneficiary.inChargeOf', { name: b.blockingTutoring.tutorName });
  if (b.blockingTutoring)
    return t('beneficiary.inChargeElsewhere', { project: b.blockingTutoring.projectName });
  return t('beneficiary.notInCharge');
};

/**
 * I miei beneficiari (US-202): elenco del Tutor, con quelli che ha registrato e quelli che ha in carico (US-1403,
 * US-1414), e ricerca per nome. Quelli da anonimizzare sono evidenziati, si filtrano e il Tutor decide se anonimizzarli
 * o tenerne i dati (US-1303). Un beneficiario di altri si trova solo con il codice fiscale esatto (US-1403).
 */
export const BeneficiariesPage = () => {
  const { t } = useTranslation();
  const [searchParams, setSearchParams] = useSearchParams();
  const search = searchParams.get(SEARCH_PARAM) ?? '';
  const onlyToAnonymize = searchParams.get(TO_ANONYMIZE_PARAM) === '1';
  const beneficiaries = useMyBeneficiaries();
  // il censimento prende in carico: serve un progetto attivo (US-208)
  const canCensus = useCurrentUser().data?.tutoring === true;
  const [done, setDone] = useState<string | null>(null);
  const doneRef = useRef<HTMLParagraphElement>(null);
  const toAnonymize = (beneficiaries.data ?? []).filter((b) => b.retention === 'TO_ANONYMIZE').length;

  useEffect(() => {
    if (done) doneRef.current?.focus();
  }, [done]);

  const setOnlyToAnonymize = (checked: boolean): void =>
    setSearchParams((current) => {
      const next = new URLSearchParams(current);
      if (checked) next.set(TO_ANONYMIZE_PARAM, '1');
      else next.delete(TO_ANONYMIZE_PARAM);
      return next;
    });

  // pochi beneficiari per Tutor: la ricerca avviene nel browser, su nome e cognome in qualunque ordine
  const shown = useMemo(() => {
    const words = normalize(search).split(/\s+/).filter(Boolean);
    return (beneficiaries.data ?? []).filter((b) => {
      const name = normalize(`${b.firstName} ${b.lastName}`);
      return words.every((w) => name.includes(w)) && (!onlyToAnonymize || b.retention === 'TO_ANONYMIZE');
    });
  }, [beneficiaries.data, search, onlyToAnonymize]);

  const onSearch = (event: FormEvent<HTMLFormElement>): void => {
    event.preventDefault();
    const value = new FormData(event.currentTarget).get(SEARCH_PARAM);
    const q = typeof value === 'string' ? value.trim() : '';
    setSearchParams((current) => {
      const next = new URLSearchParams(current);
      if (q) next.set(SEARCH_PARAM, q);
      else next.delete(SEARCH_PARAM);
      return next;
    });
  };

  const th = 'px-3 py-2 text-left text-sm font-semibold whitespace-nowrap';
  const td = 'px-3 py-2 align-top';

  return (
    <div className="space-y-6">
      <div className="space-y-2">
        <HomeBackLink />
        <PageHeading>{t('pages.beneficiaries.heading')}</PageHeading>
      </div>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <p className="text-muted-foreground">{t('pages.beneficiaries.intro')}</p>
        {canCensus && (
          <Button asChild size="lg">
            <Link to="/beneficiari/nuovo">
              <Plus aria-hidden="true" />
              {t('beneficiary.new')}
            </Link>
          </Button>
        )}
      </div>

      <FiscalCodeLookup />

      <form
        role="search"
        onSubmit={onSearch}
        className="space-y-3 rounded-xl border border-border bg-card p-4"
      >
        <label htmlFor="beneficiary-search" className="block text-sm font-medium">
          {t('beneficiary.search')}
        </label>
        <div className="flex flex-wrap gap-3">
          {/* key: il campo si riallinea all'indirizzo (es. tasto Indietro) */}
          <Input
            key={search}
            id="beneficiary-search"
            name={SEARCH_PARAM}
            type="search"
            defaultValue={search}
            className="max-w-md flex-1"
          />
          <Button type="submit" size="lg" variant="outline">
            {t('beneficiary.searchSubmit')}
          </Button>
        </div>
        <label htmlFor="beneficiary-to-anonymize" className="flex min-h-11 items-center gap-3">
          <Checkbox
            id="beneficiary-to-anonymize"
            checked={onlyToAnonymize}
            onChange={(e) => setOnlyToAnonymize(e.target.checked)}
          />
          <span>{t('retention.filter', { count: toAnonymize })}</span>
        </label>
      </form>

      {done && (
        <p
          ref={doneRef}
          role="status"
          tabIndex={-1}
          className="rounded-md border-l-4 border-primary bg-card p-4 font-medium"
        >
          {done}
        </p>
      )}

      <p role="status" className="font-medium">
        {beneficiaries.data ? t('beneficiary.count', { count: shown.length }) : ''}
      </p>

      {beneficiaries.isError && !beneficiaries.data ? (
        <div role="alert" className="space-y-3 rounded-md border-2 border-destructive bg-card p-4">
          <p className="font-medium text-destructive">{t('common.loadError')}</p>
          <Button variant="outline" onClick={() => void beneficiaries.refetch()}>
            {t('common.retry')}
          </Button>
        </div>
      ) : !beneficiaries.data ? (
        <p>{t('common.loading')}</p>
      ) : shown.length === 0 ? (
        <p className="rounded-xl border border-border bg-card p-6">
          {t(beneficiaries.data.length === 0 ? 'beneficiary.empty' : 'beneficiary.noMatch')}
        </p>
      ) : (
        <div
          role="region"
          aria-labelledby="beneficiaries-caption"
          // eslint-disable-next-line jsx-a11y/no-noninteractive-tabindex -- regione scorrevole: deve essere raggiungibile da tastiera
          tabIndex={0}
          className="relative overflow-x-auto rounded-xl border border-border bg-card focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring"
        >
          <table className="w-full border-collapse text-sm max-lg:w-max max-lg:whitespace-nowrap">
            <caption id="beneficiaries-caption" className="sr-only">
              {t('beneficiary.caption')}
            </caption>
            <thead className="border-b border-border bg-muted">
              <tr>
                <th scope="col" className={th}>
                  {t('beneficiary.name')}
                </th>
                <th scope="col" className={th}>
                  {t('beneficiary.fields.birthYear')}
                </th>
                <th scope="col" className={th}>
                  {t('beneficiary.fields.residenceZone')}
                </th>
                <th scope="col" className={th}>
                  {t('beneficiary.inChargeColumn')}
                </th>
                <th scope="col" className={th}>
                  {t('beneficiary.openTicket')}
                </th>
                <th scope="col" className={th}>
                  {t('retention.column')}
                </th>
              </tr>
            </thead>
            <tbody>
              {shown.map((b) => (
                <tr
                  key={b.id}
                  className={cn(
                    'border-b border-border last:border-b-0',
                    b.retention === 'TO_ANONYMIZE' && 'bg-warning text-warning-foreground',
                  )}
                >
                  <th scope="row" className={`${td} text-left font-semibold`}>
                    <Link to={`/beneficiari/${b.id}`} className="text-primary underline underline-offset-4">
                      {b.lastName} {b.firstName}
                    </Link>
                    {/* senza codice fiscale: da completare (US-207) */}
                    {b.fiscalCodeMissing && (
                      <span className="mt-1 block w-fit rounded-md border border-warning bg-warning px-2 py-0.5 text-xs font-medium text-warning-foreground">
                        {t('beneficiary.fiscalCodeMissing')}
                      </span>
                    )}
                  </th>
                  <td className={`${td} tabular-nums`}>{b.birthYear}</td>
                  <td className={td}>{b.residenceZoneName ?? t('beneficiary.notSpecifiedFem')}</td>
                  <td className={td}>{inChargeText(b, t)}</td>
                  <td className={`${td} tabular-nums`}>
                    {b.openTicketNumber
                      ? t('beneficiary.ticketNumber', { number: b.openTicketNumber })
                      : t('beneficiary.noTicket')}
                  </td>
                  <td className={`${td} space-y-2`}>
                    <RetentionBadge status={b.retention} />
                    {b.retention === 'TO_ANONYMIZE' && (
                      <RetentionDecision id={b.id} name={`${b.lastName} ${b.firstName}`} onDone={setDone} />
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};
