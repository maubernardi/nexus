import { useEffect, useRef, useState } from 'react';
import { CircleCheck } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router';

import { PageHeading } from '@/atoms/PageHeading/PageHeading';
import { Button } from '@/components/ui/button';
import type { Beneficiary } from '@/config/api/beneficiaryApi';
import { useMyProjects } from '@/config/hooks/useReferenceData';
import { BeneficiaryForm } from '@/organisms/BeneficiaryForm/BeneficiaryForm';
import { FiscalCodeLookup } from '@/organisms/FiscalCodeLookup/FiscalCodeLookup';
import { HomeBackLink } from '@/molecules/HomeBackLink/HomeBackLink';

/** Il passo del censimento: la ricerca del codice fiscale (con quello di prima, tornando indietro) o il modulo. */
type Step = { kind: 'lookup'; code?: string } | { kind: 'form'; code: string };

/**
 * Censimento del beneficiario (US-208): si parte dal codice fiscale. Se è già censito lo si trova, con «Apri la scheda»
 * e «Prendi in carico»; altrimenti il modulo, con il codice già scritto, lo censisce prendendolo in carico in un
 * progetto attivo del Tutor.
 */
export const BeneficiaryNewPage = () => {
  const { t } = useTranslation();
  const projects = useMyProjects();
  const [step, setStep] = useState<Step>({ kind: 'lookup' });
  const [created, setCreated] = useState<Beneficiary | null>(null);
  const successRef = useRef<HTMLHeadingElement>(null);
  const formHeadingRef = useRef<HTMLHeadingElement>(null);

  // conferma annunciata: il focus va sul titolo del riquadro di esito
  useEffect(() => {
    if (created) successRef.current?.focus();
  }, [created]);

  // dal codice fiscale al modulo: il focus va sul titolo del modulo, che annuncia il passo
  useEffect(() => {
    if (step.kind === 'form') formHeadingRef.current?.focus();
  }, [step.kind]);

  const content = () => {
    if (projects.isPending) return <p role="status">{t('common.loading')}</p>;
    if (projects.isError) return <p role="alert">{t('beneficiary.census.projectsError')}</p>;
    if (projects.data.length === 0) {
      return (
        <p className="rounded-md border-l-4 border-primary bg-card p-4 font-medium">
          {t('beneficiary.census.noProjects')}
        </p>
      );
    }
    if (created) {
      return (
        <section
          aria-labelledby="beneficiary-success"
          className="space-y-4 rounded-xl border border-l-4 border-border border-l-primary bg-card p-6"
        >
          <h2
            id="beneficiary-success"
            ref={successRef}
            tabIndex={-1}
            className="flex items-center gap-2 text-xl font-semibold text-primary"
          >
            <CircleCheck aria-hidden="true" className="size-6" />
            {t('beneficiary.success.heading')}
          </h2>
          <p>
            {t('beneficiary.success.text', {
              name: `${created.firstName} ${created.lastName}`,
              project: created.tutoring.open?.projectName ?? '',
            })}
          </p>
          <div className="flex flex-wrap gap-3">
            <Button asChild size="lg">
              <Link to={`/beneficiari/${encodeURIComponent(created.id)}`}>
                {t('beneficiary.success.open')}
              </Link>
            </Button>
            <Button
              size="lg"
              variant="outline"
              onClick={() => {
                setCreated(null);
                setStep({ kind: 'lookup' });
              }}
            >
              {t('beneficiary.success.another')}
            </Button>
            <Button asChild size="lg" variant="outline">
              <Link to="/">{t('beneficiary.success.home')}</Link>
            </Button>
          </div>
        </section>
      );
    }
    if (step.kind === 'lookup') {
      return (
        <FiscalCodeLookup
          census={{
            heading: t('beneficiary.census.lookupHeading'),
            intro: t('beneficiary.census.lookupIntro'),
            submit: t('beneficiary.census.lookupSubmit'),
            onNotFound: (code) => setStep({ kind: 'form', code }),
            initialCode: step.code,
          }}
        />
      );
    }
    return (
      <section aria-labelledby="beneficiary-census-form" className="space-y-4">
        <h2
          id="beneficiary-census-form"
          ref={formHeadingRef}
          tabIndex={-1}
          className="text-xl font-semibold text-primary"
        >
          {t('beneficiary.census.formHeading')}
        </h2>
        <BeneficiaryForm
          census={{
            fiscalCode: step.code,
            projects: projects.data,
            onChangeFiscalCode: () => setStep({ kind: 'lookup', code: step.code }),
          }}
          onSuccess={setCreated}
        />
      </section>
    );
  };

  return (
    <div className="space-y-6">
      <div className="space-y-2">
        <HomeBackLink />
        <PageHeading>{t('pages.beneficiaryNew.heading')}</PageHeading>
      </div>
      {!created && <p className="text-muted-foreground">{t('pages.beneficiaryNew.intro')}</p>}
      {content()}
    </div>
  );
};
