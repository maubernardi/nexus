import { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useLocation, useParams } from 'react-router';

import { PageHeading } from '@/atoms/PageHeading/PageHeading';
import { TrainingShipBadge } from '@/atoms/TrainingShipBadge/TrainingShipBadge';
import { Button } from '@/components/ui/button';
import { apiError } from '@/config/api/errors';
import { isRegistryToEvaluate, isRegistryVatCode } from '@/config/api/companyApi';
import {
  useChooseCompanyRegistry,
  useCompany,
  useSetCompanyActive,
  useUpdateCompany,
} from '@/config/hooks/useCompanies';
import { isMissing } from '@/lib/companyCompletion';
import { AtecoCodesSection } from '@/organisms/AtecoCodesSection/AtecoCodesSection';
import { CompanyForm } from '@/organisms/CompanyForm/CompanyForm';
import { CompanyHistorySection } from '@/organisms/CompanyHistorySection/CompanyHistorySection';
import { CompanyRegistrySection } from '@/organisms/CompanyRegistrySection/CompanyRegistrySection';
import { CompanyReviewsSection } from '@/organisms/CompanyReviewsSection/CompanyReviewsSection';
import { CompanyNotesSection } from '@/organisms/CompanyNotesSection/CompanyNotesSection';
import { JobSlotsSection } from '@/organisms/JobSlotsSection/JobSlotsSection';
import { LegalRepresentativeSection } from '@/organisms/LegalRepresentativeSection/LegalRepresentativeSection';
import { BackLink } from '@/molecules/BackLink/BackLink';
import { PageHeader } from '@/molecules/PageHeader/PageHeader';

type Outcome =
  | 'created'
  | 'saved'
  | 'activated'
  | 'deactivated'
  | 'registryAccepted'
  | 'registryRejected'
  | 'conflict'
  | 'error';

/**
 * Scheda dell'azienda: dati e attivazione (US-501), legale rappresentante e codici ATECO (US-506), mansioni (US-502),
 * note (US-505), storico (US-503), dati da completare (US-508), proposta e partita IVA del Registro Imprese (US-516).
 */
export const CompanyEditPage = () => {
  const { t } = useTranslation();
  const { id = '' } = useParams();
  const location = useLocation();
  const company = useCompany(id);
  const updateCompany = useUpdateCompany();
  const setActive = useSetCompanyActive();
  const chooseRegistry = useChooseCompanyRegistry();
  const initial = (location.state as { outcome?: Outcome } | null)?.outcome ?? null;
  const [outcome, setOutcome] = useState<Outcome | null>(initial);
  // motivo del rifiuto spiegato dal server (es. mansioni bloccate, US-504)
  const [reason, setReason] = useState<string | null>(null);
  const outcomeRef = useRef<HTMLDivElement>(null);

  // esito annunciato portandovi il focus (anche all'arrivo dalla creazione)
  useEffect(() => {
    if (outcome && company.data) outcomeRef.current?.focus();
  }, [outcome, company.data]);

  if (company.isError) {
    const notFound = apiError(company.error)?.status === 404;
    return (
      <div className="space-y-4">
        <PageHeading>{t(notFound ? 'company.notFound' : 'company.loadError')}</PageHeading>
        <Button asChild size="lg" variant="outline">
          <Link to="/aziende">{t('company.backToList')}</Link>
        </Button>
      </div>
    );
  }
  if (!company.data) {
    return <p role="status">{t('common.loading')}</p>;
  }
  const c = company.data;

  /** Rifiuto del server: con il 409 il motivo che spiega (versione, proposta già valutata, partita IVA presa). */
  const onRefused = (error: unknown): void => {
    const body = apiError(error);
    setReason(body?.status === 409 ? body.message : null);
    setOutcome(body?.status === 409 ? 'conflict' : 'error');
  };

  const toggleActive = (): void => {
    setOutcome(null);
    setActive.mutate(
      { id: c.id, version: c.version, active: !c.active },
      {
        onSuccess: (updated) => setOutcome(updated.active ? 'activated' : 'deactivated'),
        onError: onRefused,
      },
    );
  };

  /** «Usa questa partita IVA» o «Non è lei» (US-516). */
  const choose = (choice: 'accept' | 'reject'): void => {
    setOutcome(null);
    chooseRegistry.mutate(
      { id: c.id, version: c.version, choice },
      {
        onSuccess: () => setOutcome(choice === 'accept' ? 'registryAccepted' : 'registryRejected'),
        onError: onRefused,
      },
    );
  };

  const isError = outcome === 'conflict' || outcome === 'error';
  const missing = c.missingData ?? [];
  const registryVat = isRegistryVatCode(c);

  const back = <BackLink to="/aziende">{t('company.backToList')}</BackLink>;

  return (
    <div className="space-y-6">
      <PageHeader back={back}>
        {c.name}
        {c.trainingShip && (
          <>
            {' '}
            <TrainingShipBadge size="lg" />
          </>
        )}
      </PageHeader>
      <p className="text-muted-foreground">
        {isMissing(c, 'VAT_CODE') ? t('company.vatMissing') : t('company.vatLine', { vat: c.vatCode })}
        {registryVat && <> {t('company.registry.fromRegistry', { name: c.registry?.name })}</>}
        {registryVat && c.registry?.cancelled && (
          <>
            {' · '}
            <span className="font-semibold text-foreground">{t('company.registry.cancelled')}</span>
          </>
        )}
        {' · '}
        {t(c.active ? 'company.active' : 'company.inactive')}
      </p>
      {registryVat && <p className="text-sm text-muted-foreground">{t('company.registry.source')}</p>}
      {missing.length > 0 && (
        <p className="rounded-md border-l-4 border-warning-foreground bg-warning p-4 text-warning-foreground">
          {t('company.toCompleteNotice', {
            count: missing.length,
            data: new Intl.ListFormat('it', { type: 'conjunction' }).format(
              missing.map((d) => t(`company.missingData.${d}`)),
            ),
          })}
        </p>
      )}

      {outcome && (
        <div
          ref={outcomeRef}
          tabIndex={-1}
          className={
            isError
              ? 'rounded-md border-2 border-destructive bg-card p-4 font-medium text-destructive'
              : 'rounded-md border-l-4 border-primary bg-card p-4 font-medium'
          }
        >
          {outcome === 'conflict' && reason ? reason : t(`company.outcome.${outcome}`)}
        </div>
      )}

      {c.registry && isRegistryToEvaluate(c) && (
        <CompanyRegistrySection
          registry={c.registry}
          onAccept={() => choose('accept')}
          onReject={() => choose('reject')}
          pending={chooseRegistry.isPending}
        />
      )}

      <section aria-labelledby="company-data" className="space-y-4">
        <h2 id="company-data" className="text-lg font-semibold text-primary">
          {t('company.sections.data')}
        </h2>
        <CompanyForm
          // nuova versione dopo il salvataggio: il modulo riparte dai dati aggiornati
          key={c.version}
          company={c}
          submitLabel={t('company.save')}
          onSubmit={(payload) => updateCompany.mutateAsync({ id: c.id, payload })}
          onSuccess={() => setOutcome('saved')}
        />
      </section>

      <LegalRepresentativeSection companyId={c.id} />

      <AtecoCodesSection companyId={c.id} />

      <JobSlotsSection companyId={c.id} companyActive={c.active} />

      <CompanyReviewsSection companyId={c.id} />

      <CompanyNotesSection companyId={c.id} />

      <CompanyHistorySection companyId={c.id} />

      <section
        aria-labelledby="company-status"
        className="space-y-3 rounded-xl border border-border bg-card p-4"
      >
        <h2 id="company-status" className="text-lg font-semibold text-primary">
          {t('company.sections.status')}
        </h2>
        <p>{t(c.active ? 'company.deactivateHelp' : 'company.activateHelp')}</p>
        <Button variant="outline" size="lg" onClick={toggleActive} disabled={setActive.isPending}>
          {t(c.active ? 'company.deactivate' : 'company.activate')}
        </Button>
      </section>
    </div>
  );
};
