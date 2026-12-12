import { useEffect, useRef, type ReactNode } from 'react';
import { Pencil } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { Link, useLocation, useParams } from 'react-router';

import { PageHeading } from '@/atoms/PageHeading/PageHeading';
import { Button } from '@/components/ui/button';
import { apiError } from '@/config/api/errors';
import { useBeneficiary } from '@/config/hooks/useBeneficiaries';
import { formatIsoDate } from '@/lib/isoDate';
import { isoName } from '@/lib/isoNames';
import { addressLine } from '@/molecules/MunicipalityField/municipalityValue';
import { BeneficiaryCvSection } from '@/organisms/BeneficiaryCvSection/BeneficiaryCvSection';
import { BeneficiaryTutoringSection } from '@/organisms/BeneficiaryTutoringSection/BeneficiaryTutoringSection';
import { BackLink } from '@/molecules/BackLink/BackLink';
import { PageHeader } from '@/molecules/PageHeader/PageHeader';

type Row = { label: string; value: ReactNode };

/**
 * Stato della navigazione verso la scheda: arrivando da una segnalazione, il link di ritorno riporta lì; dopo l'avvio
 * del tutoraggio dalla ricerca per codice fiscale si annuncia l'esito (US-1403).
 */
export type BeneficiaryLinkState = { fromTicket?: { id: string; number: number }; tutoringStarted?: boolean };

const Section = ({ id, title, rows }: { id: string; title: string; rows: Row[] }) => (
  <section aria-labelledby={id} className="space-y-3 rounded-xl border border-border bg-card p-4">
    <h2 id={id} className="text-lg font-semibold text-primary">
      {title}
    </h2>
    <dl className="grid gap-x-6 gap-y-3 sm:grid-cols-[18rem_1fr]">
      {rows.map(({ label, value }) => (
        <div key={label} className="contents">
          <dt className="text-sm font-medium text-muted-foreground">{label}</dt>
          <dd className="break-words whitespace-pre-line">{value}</dd>
        </div>
      ))}
    </dl>
  </section>
);

/**
 * Scheda del beneficiario (US-202): la vedono il Tutor proprietario, il Tutor del tutoraggio, i Tutor dei progetti in
 * cui è segnalato o in tutoraggio, il Call Center e l'ADMIN (US-204, US-1403); la modifica il Tutor del tutoraggio
 * aperto o, senza, il proprietario (US-203, Q14).
 */
export const BeneficiaryPage = () => {
  const { t } = useTranslation();
  const { id = '' } = useParams();
  const location = useLocation();
  const beneficiary = useBeneficiary(id);
  const state = location.state as ({ saved?: boolean } & BeneficiaryLinkState) | null;
  const saved = state?.saved === true;
  const tutoringStarted = state?.tutoringStarted === true;
  const fromTicket = state?.fromTicket;
  const outcomeRef = useRef<HTMLParagraphElement>(null);

  // esito del salvataggio annunciato portandovi il focus
  useEffect(() => {
    if ((saved || tutoringStarted) && beneficiary.data) outcomeRef.current?.focus();
  }, [saved, tutoringStarted, beneficiary.data]);

  if (beneficiary.isError) {
    const notFound = apiError(beneficiary.error)?.status === 404;
    return (
      <div className="space-y-4">
        <PageHeading>{t(notFound ? 'beneficiary.notFound' : 'beneficiary.loadError')}</PageHeading>
        <Button asChild size="lg" variant="outline">
          <Link to="/">{t('beneficiary.backToHome')}</Link>
        </Button>
      </div>
    );
  }
  if (!beneficiary.data) {
    return <p role="status">{t('common.loading')}</p>;
  }
  const b = beneficiary.data;
  const notSpecified = t('beneficiary.notSpecified');
  // dati facoltativi dal censimento (US-208): assenti = «Non indicato»
  const yesNo = (value?: boolean): string =>
    value === undefined ? notSpecified : t(value ? 'beneficiary.yes' : 'beneficiary.no');

  const back = fromTicket ? (
    <BackLink to={`/segnalazioni/${fromTicket.id}`}>
      {t('beneficiary.backToTicket', { number: fromTicket.number })}
    </BackLink>
  ) : (
    <BackLink to={b.editable ? '/beneficiari' : '/'}>
      {t(b.editable ? 'beneficiary.backToList' : 'beneficiary.backToHome')}
    </BackLink>
  );

  return (
    <div className="space-y-6">
      <PageHeader back={back}>
        {b.firstName} {b.lastName}
      </PageHeader>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <p className="text-muted-foreground">{t('beneficiary.owner', { name: b.ownerTutorName })}</p>
        {b.editable && (
          <Button asChild size="lg">
            <Link to={`/beneficiari/${b.id}/modifica`}>
              <Pencil aria-hidden="true" />
              {t('beneficiary.edit')}
            </Link>
          </Button>
        )}
      </div>

      {(saved || tutoringStarted) && (
        <p
          ref={outcomeRef}
          tabIndex={-1}
          className="rounded-md border-l-4 border-primary bg-card p-4 font-medium"
        >
          {saved ? t('beneficiary.saved') : t('tutoring.started', { name: `${b.firstName} ${b.lastName}` })}
        </p>
      )}

      <BeneficiaryTutoringSection
        beneficiaryId={b.id}
        name={`${b.firstName} ${b.lastName}`}
        fiscalCode={b.fiscalCode}
        tutoring={b.tutoring}
      />

      <Section
        id="beneficiary-personal"
        title={t('beneficiary.sections.personal')}
        rows={[
          {
            label: t('beneficiary.fields.fiscalCode'),
            // senza codice fiscale: da completare con «Modifica» (US-207)
            value: b.fiscalCode ?? (
              <span className="rounded-md border border-warning bg-warning px-2 py-0.5 font-medium text-warning-foreground">
                {t(b.editable ? 'beneficiary.fiscalCodeMissingEdit' : 'beneficiary.fiscalCodeMissing')}
              </span>
            ),
          },
          { label: t('beneficiary.fields.gender'), value: t(`enums.gender.${b.gender}`) },
          {
            label: t('beneficiary.fields.nationality'),
            value: b.nationality ? isoName(b.nationality, 'region') : notSpecified,
          },
          {
            label: t('beneficiary.fields.citizenship'),
            value: b.citizenship ? isoName(b.citizenship, 'region') : notSpecified,
          },
        ]}
      />
      <Section
        id="beneficiary-birth"
        title={t('beneficiary.sections.birthAndResidence')}
        rows={[
          {
            label: t(b.birthDate ? 'beneficiary.fields.birthDate' : 'beneficiary.fields.birthYear'),
            value: b.birthDate ? formatIsoDate(b.birthDate) : b.birthYear,
          },
          { label: t('beneficiary.fields.birthPlace'), value: b.birthPlace ?? notSpecified },
          {
            label: t('beneficiary.fields.residence'),
            value:
              addressLine(
                [b.residenceStreet, b.residenceStreetNumber].filter(Boolean).join(' '),
                b.residenceMunicipality,
              ) ?? notSpecified,
          },
          {
            label: t('beneficiary.fields.residenceZone'),
            value: b.residenceZone?.name ?? t('beneficiary.notSpecifiedFem'),
          },
        ]}
      />
      <Section
        id="beneficiary-contacts"
        title={t('beneficiary.sections.contacts')}
        rows={[
          { label: t('beneficiary.fields.email'), value: b.email ?? notSpecified },
          { label: t('beneficiary.fields.phone'), value: b.phone ?? notSpecified },
        ]}
      />
      <Section
        id="beneficiary-mobility"
        title={t('beneficiary.sections.mobility')}
        rows={[
          {
            label: t('beneficiary.fields.drivingLicense'),
            value:
              b.licenseTypes.length > 0
                ? b.licenseTypes.join(', ')
                : b.hasDrivingLicense === false
                  ? t('beneficiary.none')
                  : notSpecified,
          },
          { label: t('beneficiary.fields.hasVehicle'), value: yesNo(b.hasVehicle) },
          {
            label: t('beneficiary.fields.transportMode'),
            value: b.transportMode ? t(`enums.transportMode.${b.transportMode}`) : notSpecified,
          },
        ]}
      />
      <Section
        id="beneficiary-education"
        title={t('beneficiary.sections.education')}
        rows={[
          {
            label: t('beneficiary.fields.educationLevel'),
            value: b.educationLevel ? t(`enums.educationLevel.${b.educationLevel}`) : notSpecified,
          },
          {
            label: t('beneficiary.fields.languages'),
            value:
              b.languages.length > 0
                ? b.languages
                    .map((l) => `${isoName(l.language, 'language')} (${t(`enums.languageLevel.${l.level}`)})`)
                    .join(', ')
                : t('beneficiary.none'),
          },
        ]}
      />
      <Section
        id="beneficiary-confidential"
        title={t('beneficiary.sections.confidential')}
        rows={[
          { label: t('beneficiary.fields.hasLaw68'), value: yesNo(b.hasLaw68) },
          { label: t('beneficiary.fields.constraints'), value: b.constraints ?? t('beneficiary.none') },
          { label: t('beneficiary.fields.careAgency'), value: b.careAgency?.name ?? notSpecified },
          {
            label: t('beneficiary.fields.caseManager'),
            value: b.caseManagerName
              ? [b.caseManagerName, b.caseManagerOffice, b.caseManagerPhone, b.caseManagerEmail]
                  .filter(Boolean)
                  .join('\n')
              : notSpecified,
          },
        ]}
      />
      <BeneficiaryCvSection beneficiary={b} />
    </div>
  );
};
