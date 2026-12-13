import { useMemo, useState } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import {
  Controller,
  useFieldArray,
  useForm,
  useWatch,
  type FieldErrors,
  type FieldPath,
} from 'react-hook-form';
import { useTranslation } from 'react-i18next';

import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { NativeSelect } from '@/components/ui/native-select';
import { Textarea } from '@/components/ui/textarea';
import type { Beneficiary, BeneficiaryCreate } from '@/config/api/beneficiaryApi';
import { apiError, toFormPath } from '@/config/api/errors';
import type { ReferenceItem } from '@/config/api/referenceApi';
import { useCreateBeneficiary } from '@/config/hooks/useBeneficiaries';
import { useActiveCareAgencies, useZones } from '@/config/hooks/useReferenceData';
import { useErrorSummaryFocus } from '@/hooks/useErrorSummaryFocus';
import {
  EDUCATION_LEVELS,
  GENDERS,
  LANGUAGE_LEVELS,
  LICENSE_TYPES,
  TRANSPORT_MODES,
  type EducationLevel,
  type Gender,
  type LanguageLevel,
  type LicenseType,
  type TransportMode,
} from '@/lib/domainValues';
import { isValidFiscalCode, normalizeFiscalCode } from '@/lib/fiscalCode';
import { todayIso } from '@/lib/isoDate';
import { countryOptions, languageOptions } from '@/lib/isoNames';
import { cn } from '@/lib/utils';
import { CheckboxGroup } from '@/molecules/CheckboxGroup/CheckboxGroup';
import { ErrorSummary, type SummaryError } from '@/molecules/ErrorSummary/ErrorSummary';
import { FormField } from '@/molecules/FormField/FormField';
import { MunicipalityField } from '@/molecules/MunicipalityField/MunicipalityField';
import {
  isUnchosen,
  toMunicipalityValue,
  type MunicipalityValue,
} from '@/molecules/MunicipalityField/municipalityValue';
import { RadioGroup } from '@/molecules/RadioGroup/RadioGroup';

/** Dato facoltativo a tre valori (US-208): «Sì», «No» o «Non indicato» (vuoto). */
type TriState = '' | 'true' | 'false';
/** Patente: «Sì» con i tipi, «Nessuna» o «Non indicato» (vuoto). */
type DrivingLicense = '' | 'YES' | 'NONE';

export type BeneficiaryFormValues = {
  firstName: string;
  lastName: string;
  fiscalCode: string;
  birthYear: string;
  birthDate: string;
  birthPlace: string;
  residenceMunicipality: MunicipalityValue;
  residenceStreet: string;
  residenceStreetNumber: string;
  gender: Gender | '';
  nationality: string;
  citizenship: string;
  residenceZoneId: string;
  drivingLicense: DrivingLicense;
  licenseTypes: LicenseType[];
  hasVehicle: TriState;
  transportMode: TransportMode | '';
  educationLevel: EducationLevel | '';
  hasLaw68: TriState;
  constraints: string;
  languages: { language: string; level: LanguageLevel | '' }[];
  email: string;
  phone: string;
  careAgencyId: string;
  caseManagerName: string;
  caseManagerOffice: string;
  caseManagerPhone: string;
  caseManagerEmail: string;
  /** Presa in carico del censimento (US-208). */
  projectId: string;
  startDate: string;
};

const EMPTY: BeneficiaryFormValues = {
  firstName: '',
  lastName: '',
  fiscalCode: '',
  birthYear: '',
  birthDate: '',
  birthPlace: '',
  residenceMunicipality: { text: '' },
  residenceStreet: '',
  residenceStreetNumber: '',
  gender: '',
  nationality: '',
  citizenship: '',
  residenceZoneId: '',
  drivingLicense: '',
  licenseTypes: [],
  hasVehicle: '',
  transportMode: '',
  educationLevel: '',
  hasLaw68: '',
  constraints: '',
  languages: [],
  email: '',
  phone: '',
  careAgencyId: '',
  caseManagerName: '',
  caseManagerOffice: '',
  caseManagerPhone: '',
  caseManagerEmail: '',
  projectId: '',
  startDate: '',
};

const EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;
const PHONE = /^[0-9 +./()-]*$/;
const orNull = (value: string): string | null => value.trim() || null;

const fieldId = (path: string): string => `beneficiary-${path.replace(/\./g, '-')}`;

const toBoolean = (value: TriState): boolean | null => (value === '' ? null : value === 'true');
const fromBoolean = (value?: boolean): TriState => (value === undefined ? '' : value ? 'true' : 'false');
/** Data di nascita completa (aaaa-mm-gg): l'anno si prende da lì. */
const birthDateYear = (value: string): string | undefined =>
  /^\d{4}-\d{2}-\d{2}$/.test(value) ? value.slice(0, 4) : undefined;

/** Il server parla dell'id del comune e del possesso della patente, il modulo dei loro campi. */
const SERVER_FIELDS: Record<string, FieldPath<BeneficiaryFormValues>> = {
  residenceMunicipalityId: 'residenceMunicipality',
  hasDrivingLicense: 'drivingLicense',
  licenseTypes: 'drivingLicense',
};

const toPayload = (v: BeneficiaryFormValues): BeneficiaryCreate => ({
  firstName: v.firstName.trim(),
  lastName: v.lastName.trim(),
  fiscalCode: normalizeFiscalCode(v.fiscalCode),
  birthYear: Number(birthDateYear(v.birthDate) ?? v.birthYear),
  gender: v.gender as Gender,
  nationality: v.nationality || null,
  citizenship: v.citizenship || null,
  residenceZoneId: v.residenceZoneId || null,
  hasDrivingLicense: v.drivingLicense === '' ? null : v.drivingLicense === 'YES',
  licenseTypes: v.drivingLicense === 'YES' ? v.licenseTypes : [],
  hasVehicle: toBoolean(v.hasVehicle),
  transportMode: v.transportMode || null,
  hasLaw68: toBoolean(v.hasLaw68),
  educationLevel: v.educationLevel || null,
  constraints: v.constraints.trim() || null,
  languages: v.languages.map((l) => ({ language: l.language, level: l.level as LanguageLevel })),
  email: orNull(v.email),
  phone: orNull(v.phone),
  careAgencyId: v.careAgencyId || null,
  caseManagerName: orNull(v.caseManagerName),
  caseManagerOffice: orNull(v.caseManagerOffice),
  caseManagerPhone: orNull(v.caseManagerPhone),
  caseManagerEmail: orNull(v.caseManagerEmail),
  birthDate: v.birthDate || null,
  birthPlace: orNull(v.birthPlace),
  residenceMunicipalityId: v.residenceMunicipality.municipality?.id ?? null,
  residenceStreet: orNull(v.residenceStreet),
  residenceStreetNumber: orNull(v.residenceStreetNumber),
  projectId: v.projectId || null,
  startDate: v.startDate || null,
});

const toValues = (b: Beneficiary): BeneficiaryFormValues => ({
  firstName: b.firstName,
  lastName: b.lastName,
  fiscalCode: b.fiscalCode ?? '',
  birthYear: String(b.birthYear),
  birthDate: b.birthDate ?? '',
  birthPlace: b.birthPlace ?? '',
  residenceMunicipality: toMunicipalityValue(b.residenceMunicipality),
  residenceStreet: b.residenceStreet ?? '',
  residenceStreetNumber: b.residenceStreetNumber ?? '',
  gender: b.gender,
  nationality: b.nationality ?? '',
  citizenship: b.citizenship ?? '',
  residenceZoneId: b.residenceZone?.id ?? '',
  drivingLicense:
    b.licenseTypes.length > 0 || b.hasDrivingLicense === true
      ? 'YES'
      : b.hasDrivingLicense === false
        ? 'NONE'
        : '',
  licenseTypes: b.licenseTypes,
  hasVehicle: fromBoolean(b.hasVehicle),
  transportMode: b.transportMode ?? '',
  educationLevel: b.educationLevel ?? '',
  hasLaw68: fromBoolean(b.hasLaw68),
  constraints: b.constraints ?? '',
  languages: b.languages.map((l) => ({ language: l.language, level: l.level })),
  email: b.email ?? '',
  phone: b.phone ?? '',
  careAgencyId: b.careAgency?.id ?? '',
  caseManagerName: b.caseManagerName ?? '',
  caseManagerOffice: b.caseManagerOffice ?? '',
  caseManagerPhone: b.caseManagerPhone ?? '',
  caseManagerEmail: b.caseManagerEmail ?? '',
  projectId: '',
  startDate: '',
});

/** Censimento (US-208): il codice fiscale già scritto e i progetti in cui il Tutor può prendere in carico. */
export type BeneficiaryCensus = {
  fiscalCode: string;
  projects: ReferenceItem[];
  onChangeFiscalCode: () => void;
};

type BeneficiaryFormProps = {
  /** In modifica (US-203): dati di partenza; assente nel censimento. */
  beneficiary?: Beneficiary;
  /** Nel censimento (US-208): codice fiscale in sola lettura e sezione «Presa in carico». */
  census?: BeneficiaryCensus;
  submitLabel?: string;
  submittingLabel?: string;
  /** Salvataggio; per default registra un nuovo beneficiario. */
  onSubmit?: (payload: BeneficiaryCreate) => Promise<Beneficiary>;
  onSuccess: (beneficiary: Beneficiary) => void;
};

/**
 * Censimento (US-201, US-208) e modifica (US-203) di un beneficiario: sezioni con errori sui campi e riepilogo
 * focalizzato all'invio. Nel censimento il codice fiscale è quello già cercato e il beneficiario nasce in carico.
 */
export const BeneficiaryForm = ({
  beneficiary,
  census,
  submitLabel,
  submittingLabel,
  onSubmit,
  onSuccess,
}: BeneficiaryFormProps) => {
  const { t } = useTranslation();
  const zones = useZones();
  const createBeneficiary = useCreateBeneficiary();
  const save = onSubmit ?? createBeneficiary.mutateAsync;
  // in modifica la zona attuale è sempre tra le opzioni: anche prima del caricamento e se nel frattempo è disattivata
  const zoneOptions = useMemo(() => {
    const active = zones.data ?? [];
    const current = beneficiary?.residenceZone;
    return current && !active.some((z) => z.id === current.id) ? [current, ...active] : active;
  }, [zones.data, beneficiary]);
  const careAgencies = useActiveCareAgencies();
  // l'ente già indicato resta tra le opzioni anche se nel frattempo è stato disattivato
  const careAgencyOptions = useMemo(() => {
    const active = careAgencies.data ?? [];
    const current = beneficiary?.careAgency;
    return current && !active.some((a) => a.id === current.id) ? [current, ...active] : active;
  }, [careAgencies.data, beneficiary]);
  const careAgencyLocked = beneficiary?.careAgencyLocked === true;
  // l'ente serve per la presa in carico (PO, 10/12): nel censimento e finché è preso in carico
  const careAgencyRequired = census !== undefined || beneficiary?.tutoring?.open !== undefined;
  const caseManagerRequired = beneficiary?.caseManagerRequired === true;
  const [genericError, setGenericError] = useState(false);
  const countries = useMemo(() => countryOptions(), []);
  const languages = useMemo(() => languageOptions(), []);
  const currentYear = new Date().getFullYear();
  const today = todayIso();
  const singleProject = census?.projects.length === 1 ? census.projects[0] : undefined;

  const {
    register,
    control,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting, submitCount },
  } = useForm<BeneficiaryFormValues>({
    defaultValues: beneficiary
      ? toValues(beneficiary)
      : {
          ...EMPTY,
          fiscalCode: census?.fiscalCode ?? '',
          projectId: singleProject?.id ?? '',
          startDate: today,
        },
    mode: 'onSubmit',
    reValidateMode: 'onChange',
    // il focus va al riepilogo degli errori (non al primo campo): lo gestisce useErrorSummaryFocus
    shouldFocusError: false,
  });
  const languageRows = useFieldArray({ control, name: 'languages' });
  const birthDate = useWatch({ control, name: 'birthDate' });
  const drivingLicense = useWatch({ control, name: 'drivingLicense' });
  const yearFromDate = birthDateYear(birthDate);

  const { summaryRef, requestSummaryFocus } = useErrorSummaryFocus(submitCount, errors);

  const required = { value: true, message: t('form.errors.required') };
  const notBlank = (value: string): true | string => value.trim() !== '' || t('form.errors.required');

  const labels: Record<string, string> = {
    firstName: t('beneficiary.fields.firstName'),
    lastName: t('beneficiary.fields.lastName'),
    fiscalCode: t('beneficiary.fields.fiscalCode'),
    birthDate: t('beneficiary.fields.birthDate'),
    birthYear: t('beneficiary.fields.birthYear'),
    gender: t('beneficiary.fields.gender'),
    nationality: t('beneficiary.fields.nationality'),
    citizenship: t('beneficiary.fields.citizenship'),
    residenceZoneId: t('beneficiary.fields.residenceZone'),
    birthPlace: t('beneficiary.fields.birthPlace'),
    residenceMunicipality: t('beneficiary.fields.residenceMunicipality'),
    residenceStreet: t('beneficiary.fields.residenceStreet'),
    residenceStreetNumber: t('beneficiary.fields.residenceStreetNumber'),
    drivingLicense: t('beneficiary.fields.drivingLicense'),
    hasVehicle: t('beneficiary.fields.hasVehicle'),
    transportMode: t('beneficiary.fields.transportMode'),
    educationLevel: t('beneficiary.fields.educationLevel'),
    languages: t('beneficiary.fields.languages'),
    hasLaw68: t('beneficiary.fields.hasLaw68'),
    constraints: t('beneficiary.fields.constraints'),
    email: t('beneficiary.fields.email'),
    phone: t('beneficiary.fields.phone'),
    careAgencyId: t('beneficiary.fields.careAgency'),
    caseManagerName: t('beneficiary.fields.caseManagerName'),
    caseManagerOffice: t('beneficiary.fields.caseManagerOffice'),
    caseManagerPhone: t('beneficiary.fields.caseManagerPhone'),
    caseManagerEmail: t('beneficiary.fields.caseManagerEmail'),
    projectId: t('beneficiary.fields.project'),
    startDate: t('beneficiary.fields.startDate'),
  };

  const triStateOptions = [
    { value: 'true', label: t('beneficiary.yes') },
    { value: 'false', label: t('beneficiary.no') },
    { value: '', label: t('beneficiary.notSpecified') },
  ];

  const summary: SummaryError[] = [];
  const collect = (errs: FieldErrors<BeneficiaryFormValues>): void => {
    for (const key of Object.keys(labels) as (keyof BeneficiaryFormValues)[]) {
      const error = errs[key];
      if (!error) continue;
      if (key === 'languages' && Array.isArray(error)) {
        error.forEach((row, i) => {
          for (const part of ['language', 'level'] as const) {
            const message = row?.[part]?.message;
            if (message) {
              const label = t(
                part === 'language' ? 'beneficiary.fields.language' : 'beneficiary.fields.level',
                {
                  n: i + 1,
                },
              );
              summary.push({ fieldId: fieldId(`languages.${i}.${part}`), message: `${label}: ${message}` });
            }
          }
        });
      }
      if ('message' in error && typeof error.message === 'string' && error.message) {
        summary.push({ fieldId: fieldId(key), message: `${labels[key]}: ${error.message}` });
      }
    }
  };
  collect(errors);

  const onValid = async (values: BeneficiaryFormValues): Promise<void> => {
    setGenericError(false);
    const seen = new Set<string>();
    const duplicate = values.languages.some((l) =>
      seen.has(l.language) ? true : (seen.add(l.language), false),
    );
    if (duplicate) {
      setError('languages', { type: 'duplicate', message: t('form.errors.duplicateLanguage') });
      requestSummaryFocus();
      return;
    }
    try {
      const payload = toPayload(values);
      // con un tirocinio aperto l'ente non si cambia: resta quello registrato
      onSuccess(
        await save(
          careAgencyLocked ? { ...payload, careAgencyId: beneficiary?.careAgency?.id ?? null } : payload,
        ),
      );
    } catch (error) {
      const fieldErrors = apiError(error)?.fieldErrors ?? [];
      if (fieldErrors.length > 0) {
        fieldErrors.forEach((fe) =>
          setError(SERVER_FIELDS[fe.field] ?? (toFormPath(fe.field) as FieldPath<BeneficiaryFormValues>), {
            type: 'server',
            message: fe.message,
          }),
        );
      } else {
        setGenericError(true);
      }
      requestSummaryFocus();
    }
  };

  const errorOf = (path: string): string | undefined => {
    const parts = path.split('.');
    let node: unknown = errors;
    for (const part of parts) node = (node as Record<string, unknown> | undefined)?.[part];
    return (node as { message?: string } | undefined)?.message;
  };

  return (
    <form noValidate onSubmit={handleSubmit(onValid, requestSummaryFocus)} className="space-y-8">
      {submitCount > 0 && <ErrorSummary ref={summaryRef} errors={summary} />}
      {genericError && (
        <p
          role="alert"
          className="rounded-md border-2 border-destructive bg-card p-4 font-medium text-destructive"
        >
          {t('form.errors.generic')}
        </p>
      )}

      <section aria-labelledby="beneficiary-section-personal" className="space-y-4">
        <h2 id="beneficiary-section-personal" className="text-lg font-semibold text-primary">
          {t('beneficiary.sections.personal')}
        </h2>
        <div className="grid gap-4 md:grid-cols-2">
          <FormField id={fieldId('firstName')} label={labels.firstName} required error={errorOf('firstName')}>
            {(p) => (
              <Input
                {...p}
                autoComplete="off"
                {...register('firstName', {
                  required,
                  maxLength: { value: 100, message: t('form.errors.maxLength', { max: 100 }) },
                  validate: notBlank,
                })}
              />
            )}
          </FormField>
          <FormField id={fieldId('lastName')} label={labels.lastName} required error={errorOf('lastName')}>
            {(p) => (
              <Input
                {...p}
                autoComplete="off"
                {...register('lastName', {
                  required,
                  maxLength: { value: 100, message: t('form.errors.maxLength', { max: 100 }) },
                  validate: notBlank,
                })}
              />
            )}
          </FormField>
          <FormField
            id={fieldId('fiscalCode')}
            label={labels.fiscalCode}
            required
            hint={census ? undefined : t('beneficiary.fields.fiscalCodeHint')}
            error={errorOf('fiscalCode')}
          >
            {(p) => (
              <div className="flex flex-wrap items-center gap-3">
                {/* nel censimento è il codice già cercato (US-208): si cambia ripartendo dalla ricerca */}
                <Input
                  {...p}
                  readOnly={census !== undefined}
                  autoComplete="off"
                  spellCheck={false}
                  maxLength={20}
                  className={cn('max-w-64 uppercase', census && 'bg-muted')}
                  {...register('fiscalCode', {
                    required,
                    validate: (value) => isValidFiscalCode(value) || t('beneficiary.errors.fiscalCode'),
                  })}
                />
                {census && (
                  <Button type="button" variant="outline" onClick={census.onChangeFiscalCode}>
                    {t('beneficiary.census.changeFiscalCode')}
                  </Button>
                )}
              </div>
            )}
          </FormField>
          <FormField id={fieldId('gender')} label={labels.gender} required error={errorOf('gender')}>
            {(p) => (
              <NativeSelect {...p} {...register('gender', { required })}>
                <option value="">{t('form.select')}</option>
                {GENDERS.map((g) => (
                  <option key={g} value={g}>
                    {t(`enums.gender.${g}`)}
                  </option>
                ))}
              </NativeSelect>
            )}
          </FormField>
          <FormField id={fieldId('nationality')} label={labels.nationality} error={errorOf('nationality')}>
            {(p) => (
              <NativeSelect {...p} {...register('nationality')}>
                <option value="">{t('form.select')}</option>
                {countries.map((c) => (
                  <option key={c.value} value={c.value}>
                    {c.label}
                  </option>
                ))}
              </NativeSelect>
            )}
          </FormField>
          <FormField id={fieldId('citizenship')} label={labels.citizenship} error={errorOf('citizenship')}>
            {(p) => (
              <NativeSelect {...p} {...register('citizenship')}>
                <option value="">{t('form.select')}</option>
                {countries.map((c) => (
                  <option key={c.value} value={c.value}>
                    {c.label}
                  </option>
                ))}
              </NativeSelect>
            )}
          </FormField>
        </div>
      </section>

      <section aria-labelledby="beneficiary-section-birth" className="space-y-4">
        <h2 id="beneficiary-section-birth" className="text-lg font-semibold text-primary">
          {t('beneficiary.sections.birthAndResidence')}
        </h2>
        <p className="text-sm text-muted-foreground">{t('beneficiary.fields.birthAndResidenceNote')}</p>
        <div className="grid gap-4 md:grid-cols-2">
          <FormField id={fieldId('birthDate')} label={labels.birthDate} error={errorOf('birthDate')}>
            {(p) => (
              <Input
                {...p}
                type="date"
                min="1900-01-01"
                max={today}
                className="max-w-48"
                {...register('birthDate', {
                  validate: (v) =>
                    !v || (v >= '1900-01-01' && v < today) || t('beneficiary.errors.birthDate'),
                })}
              />
            )}
          </FormField>
          {yearFromDate ? (
            // con la data di nascita l'anno si prende da lì (US-208)
            <p id={fieldId('birthYear')} tabIndex={-1} className="self-end py-2 text-sm">
              {t('beneficiary.fields.birthYearFromDate', { year: yearFromDate })}
            </p>
          ) : (
            <FormField
              id={fieldId('birthYear')}
              label={labels.birthYear}
              required
              hint={t('beneficiary.fields.birthYearHint')}
              error={errorOf('birthYear')}
            >
              {(p) => (
                <Input
                  {...p}
                  inputMode="numeric"
                  maxLength={4}
                  className="max-w-32"
                  {...register('birthYear', {
                    validate: (v, values) =>
                      birthDateYear(values.birthDate) !== undefined ||
                      (/^\d{4}$/.test(v) && Number(v) >= 1900 && Number(v) <= currentYear) ||
                      t(v.trim() === '' ? 'form.errors.required' : 'form.errors.birthYear', {
                        year: currentYear,
                      }),
                  })}
                />
              )}
            </FormField>
          )}
          <FormField
            id={fieldId('birthPlace')}
            label={labels.birthPlace}
            hint={t('beneficiary.fields.birthPlaceHint')}
            error={errorOf('birthPlace')}
          >
            {(p) => (
              <Input
                {...p}
                autoComplete="off"
                {...register('birthPlace', {
                  maxLength: { value: 200, message: t('form.errors.maxLength', { max: 200 }) },
                })}
              />
            )}
          </FormField>
          <FormField
            id={fieldId('residenceMunicipality')}
            label={labels.residenceMunicipality}
            hint={t('municipalityField.hint')}
            error={errorOf('residenceMunicipality')}
          >
            {(p) => (
              <Controller
                control={control}
                name="residenceMunicipality"
                rules={{ validate: (v) => !isUnchosen(v) || t('municipalityField.choose') }}
                render={({ field }) => (
                  <MunicipalityField
                    {...p}
                    ref={field.ref}
                    value={field.value}
                    onChange={field.onChange}
                    onBlur={field.onBlur}
                  />
                )}
              />
            )}
          </FormField>
          <FormField
            id={fieldId('residenceStreet')}
            label={labels.residenceStreet}
            error={errorOf('residenceStreet')}
          >
            {(p) => (
              <Input
                {...p}
                autoComplete="off"
                {...register('residenceStreet', {
                  maxLength: { value: 300, message: t('form.errors.maxLength', { max: 300 }) },
                })}
              />
            )}
          </FormField>
          <FormField
            id={fieldId('residenceStreetNumber')}
            label={labels.residenceStreetNumber}
            hint={t('beneficiary.fields.residenceStreetNumberHint')}
            error={errorOf('residenceStreetNumber')}
          >
            {(p) => (
              <Input
                {...p}
                autoComplete="off"
                className="max-w-32"
                {...register('residenceStreetNumber', {
                  maxLength: { value: 20, message: t('form.errors.maxLength', { max: 20 }) },
                })}
              />
            )}
          </FormField>
          <FormField
            id={fieldId('residenceZoneId')}
            label={labels.residenceZoneId}
            error={errorOf('residenceZoneId')}
          >
            {(p) => (
              <NativeSelect {...p} disabled={zones.isPending} {...register('residenceZoneId')}>
                <option value="">{t('beneficiary.fields.zoneNotSpecified')}</option>
                {zoneOptions.map((z) => (
                  <option key={z.id} value={z.id}>
                    {z.name}
                  </option>
                ))}
              </NativeSelect>
            )}
          </FormField>
        </div>
      </section>

      <section aria-labelledby="beneficiary-section-contacts" className="space-y-4">
        <h2 id="beneficiary-section-contacts" className="text-lg font-semibold text-primary">
          {t('beneficiary.sections.contacts')}
        </h2>
        <div className="grid gap-4 md:grid-cols-2">
          <FormField id={fieldId('email')} label={labels.email} error={errorOf('email')}>
            {(p) => (
              <Input
                {...p}
                type="email"
                autoComplete="off"
                {...register('email', {
                  maxLength: { value: 254, message: t('form.errors.maxLength', { max: 254 }) },
                  validate: (v) => v.trim() === '' || EMAIL.test(v.trim()) || t('beneficiary.errors.email'),
                })}
              />
            )}
          </FormField>
          <FormField id={fieldId('phone')} label={labels.phone} error={errorOf('phone')}>
            {(p) => (
              <Input
                {...p}
                type="tel"
                autoComplete="off"
                {...register('phone', {
                  maxLength: { value: 30, message: t('form.errors.maxLength', { max: 30 }) },
                  pattern: { value: PHONE, message: t('beneficiary.errors.phone') },
                })}
              />
            )}
          </FormField>
        </div>
      </section>

      <section aria-labelledby="beneficiary-section-mobility" className="space-y-4">
        <h2 id="beneficiary-section-mobility" className="text-lg font-semibold text-primary">
          {t('beneficiary.sections.mobility')}
        </h2>
        <Controller
          control={control}
          name="drivingLicense"
          rules={{
            validate: (v, values) =>
              v !== 'YES' || values.licenseTypes.length > 0 || t('beneficiary.errors.licenseTypes'),
          }}
          render={({ field }) => (
            <RadioGroup
              ref={field.ref}
              id={fieldId('drivingLicense')}
              name="drivingLicense"
              legend={labels.drivingLicense}
              options={[
                { value: 'YES', label: t('beneficiary.fields.drivingLicenseYes') },
                { value: 'NONE', label: t('beneficiary.fields.drivingLicenseNone') },
                { value: '', label: t('beneficiary.fields.drivingLicenseNotSpecified') },
              ]}
              value={field.value}
              onChange={field.onChange}
              onBlur={field.onBlur}
              error={errorOf('drivingLicense')}
            />
          )}
        />
        {drivingLicense === 'YES' && (
          <Controller
            control={control}
            name="licenseTypes"
            // scegliendo un tipo si ricontrolla «Patente», che porta l'errore
            rules={{ deps: ['drivingLicense'] }}
            render={({ field }) => (
              <CheckboxGroup
                legend={t('beneficiary.fields.licenseTypes')}
                hint={t('beneficiary.fields.licenseTypesHint')}
                options={LICENSE_TYPES.map((l) => ({ value: l, label: l }))}
                value={field.value}
                onChange={(value) => field.onChange(value as LicenseType[])}
              />
            )}
          />
        )}
        <div className="grid gap-4 md:grid-cols-2">
          <Controller
            control={control}
            name="hasVehicle"
            render={({ field }) => (
              <RadioGroup
                ref={field.ref}
                id={fieldId('hasVehicle')}
                name="hasVehicle"
                legend={labels.hasVehicle}
                options={triStateOptions}
                value={field.value}
                onChange={field.onChange}
                onBlur={field.onBlur}
              />
            )}
          />
          <FormField
            id={fieldId('transportMode')}
            label={labels.transportMode}
            error={errorOf('transportMode')}
          >
            {(p) => (
              <NativeSelect {...p} {...register('transportMode')}>
                <option value="">{t('form.select')}</option>
                {TRANSPORT_MODES.map((m) => (
                  <option key={m} value={m}>
                    {t(`enums.transportMode.${m}`)}
                  </option>
                ))}
              </NativeSelect>
            )}
          </FormField>
        </div>
      </section>

      <section aria-labelledby="beneficiary-section-education" className="space-y-4">
        <h2 id="beneficiary-section-education" className="text-lg font-semibold text-primary">
          {t('beneficiary.sections.education')}
        </h2>
        <FormField
          id={fieldId('educationLevel')}
          label={labels.educationLevel}
          error={errorOf('educationLevel')}
          className="md:w-1/2"
        >
          {(p) => (
            <NativeSelect {...p} {...register('educationLevel')}>
              <option value="">{t('form.select')}</option>
              {EDUCATION_LEVELS.map((e) => (
                <option key={e} value={e}>
                  {t(`enums.educationLevel.${e}`)}
                </option>
              ))}
            </NativeSelect>
          )}
        </FormField>
        <fieldset
          id={fieldId('languages')}
          tabIndex={-1}
          className="space-y-3"
          aria-describedby={errorOf('languages') ? `${fieldId('languages')}-error` : undefined}
        >
          <legend className="text-sm font-medium">{labels.languages}</legend>
          {languageRows.fields.length === 0 && (
            <p className="text-sm text-muted-foreground">{t('beneficiary.fields.noLanguages')}</p>
          )}
          {languageRows.fields.map((row, i) => (
            <div key={row.id} className="grid items-end gap-3 sm:grid-cols-[1fr_1fr_auto]">
              <FormField
                id={fieldId(`languages.${i}.language`)}
                label={t('beneficiary.fields.language', { n: i + 1 })}
                required
                error={errorOf(`languages.${i}.language`)}
              >
                {(p) => (
                  <NativeSelect {...p} {...register(`languages.${i}.language` as const, { required })}>
                    <option value="">{t('form.select')}</option>
                    {languages.map((l) => (
                      <option key={l.value} value={l.value}>
                        {l.label}
                      </option>
                    ))}
                  </NativeSelect>
                )}
              </FormField>
              <FormField
                id={fieldId(`languages.${i}.level`)}
                label={t('beneficiary.fields.level', { n: i + 1 })}
                required
                error={errorOf(`languages.${i}.level`)}
              >
                {(p) => (
                  <NativeSelect
                    {...p}
                    {...register(`languages.${i}.level` as const, {
                      required: { value: true, message: t('form.errors.languageLevel') },
                    })}
                  >
                    <option value="">{t('form.select')}</option>
                    {LANGUAGE_LEVELS.map((lv) => (
                      <option key={lv} value={lv}>
                        {t(`enums.languageLevel.${lv}`)}
                      </option>
                    ))}
                  </NativeSelect>
                )}
              </FormField>
              <Button
                type="button"
                variant="outline"
                size="icon-lg"
                aria-label={t('beneficiary.fields.removeLanguage', { n: i + 1 })}
                onClick={() => languageRows.remove(i)}
              >
                <Trash2 aria-hidden="true" />
              </Button>
            </div>
          ))}
          {errorOf('languages') && (
            <p id={`${fieldId('languages')}-error`} className="text-sm font-medium text-destructive">
              {errorOf('languages')}
            </p>
          )}
          <Button
            type="button"
            variant="outline"
            onClick={() => languageRows.append({ language: '', level: '' })}
          >
            <Plus aria-hidden="true" />
            {t('beneficiary.fields.addLanguage')}
          </Button>
        </fieldset>
      </section>

      <section
        aria-labelledby="beneficiary-section-confidential"
        className="space-y-4 rounded-xl border border-border bg-muted p-4"
      >
        <h2 id="beneficiary-section-confidential" className="text-lg font-semibold text-primary">
          {t('beneficiary.sections.confidential')}
        </h2>
        <p className="text-sm text-muted-foreground">{t('beneficiary.confidentialNote')}</p>
        <Controller
          control={control}
          name="hasLaw68"
          render={({ field }) => (
            <RadioGroup
              ref={field.ref}
              id={fieldId('hasLaw68')}
              name="hasLaw68"
              legend={labels.hasLaw68}
              options={triStateOptions}
              value={field.value}
              onChange={field.onChange}
              onBlur={field.onBlur}
            />
          )}
        />
        <FormField
          id={fieldId('constraints')}
          label={labels.constraints}
          hint={t('beneficiary.fields.constraintsHint')}
          error={errorOf('constraints')}
        >
          {(p) => (
            <Textarea
              {...p}
              rows={3}
              {...register('constraints', {
                maxLength: { value: 2000, message: t('form.errors.maxLength', { max: 2000 }) },
              })}
            />
          )}
        </FormField>
        <fieldset className="space-y-4 border-t border-border pt-4">
          <legend className="text-base font-semibold">{t('beneficiary.sections.care')}</legend>
          <p className="text-sm text-muted-foreground">{t('beneficiary.careNote')}</p>
          {careAgencyLocked ? (
            <div className="space-y-1">
              <p className="text-sm font-medium">{labels.careAgencyId}</p>
              <p>{beneficiary?.careAgency?.name ?? t('beneficiary.notSpecified')}</p>
              <p className="text-sm text-muted-foreground">{t('beneficiary.fields.careAgencyLocked')}</p>
            </div>
          ) : (
            <FormField
              id={fieldId('careAgencyId')}
              label={labels.careAgencyId}
              required={careAgencyRequired}
              hint={t(
                careAgencyRequired
                  ? 'beneficiary.fields.careAgencyCensusHint'
                  : 'beneficiary.fields.careAgencyHint',
              )}
              error={errorOf('careAgencyId')}
              className="max-w-md"
            >
              {(p) => (
                <NativeSelect
                  {...p}
                  {...register('careAgencyId', {
                    validate: (v) => !careAgencyRequired || v !== '' || t('tutoring.careAgencyRequired'),
                  })}
                >
                  <option value="">{t('form.select')}</option>
                  {careAgencyOptions.map((a) => (
                    <option key={a.id} value={a.id}>
                      {a.name}
                    </option>
                  ))}
                </NativeSelect>
              )}
            </FormField>
          )}
          {caseManagerRequired && (
            <p className="rounded-md border-l-4 border-primary bg-card p-3 text-sm font-medium">
              {t('beneficiary.caseManagerRequiredNote')}
            </p>
          )}
          <div className="grid gap-4 md:grid-cols-2">
            <FormField
              id={fieldId('caseManagerName')}
              label={labels.caseManagerName}
              required={caseManagerRequired}
              error={errorOf('caseManagerName')}
            >
              {(p) => (
                <Input
                  {...p}
                  autoComplete="off"
                  {...register('caseManagerName', {
                    maxLength: { value: 200, message: t('form.errors.maxLength', { max: 200 }) },
                    validate: (v) => !caseManagerRequired || notBlank(v),
                  })}
                />
              )}
            </FormField>
            <FormField
              id={fieldId('caseManagerOffice')}
              label={labels.caseManagerOffice}
              error={errorOf('caseManagerOffice')}
            >
              {(p) => (
                <Input
                  {...p}
                  autoComplete="off"
                  {...register('caseManagerOffice', {
                    maxLength: { value: 300, message: t('form.errors.maxLength', { max: 300 }) },
                  })}
                />
              )}
            </FormField>
            <FormField
              id={fieldId('caseManagerPhone')}
              label={labels.caseManagerPhone}
              required={caseManagerRequired}
              error={errorOf('caseManagerPhone')}
            >
              {(p) => (
                <Input
                  {...p}
                  type="tel"
                  autoComplete="off"
                  {...register('caseManagerPhone', {
                    maxLength: { value: 30, message: t('form.errors.maxLength', { max: 30 }) },
                    pattern: { value: PHONE, message: t('beneficiary.errors.phone') },
                    validate: (v) => !caseManagerRequired || notBlank(v),
                  })}
                />
              )}
            </FormField>
            <FormField
              id={fieldId('caseManagerEmail')}
              label={labels.caseManagerEmail}
              required={caseManagerRequired}
              error={errorOf('caseManagerEmail')}
            >
              {(p) => (
                <Input
                  {...p}
                  type="email"
                  autoComplete="off"
                  {...register('caseManagerEmail', {
                    maxLength: { value: 254, message: t('form.errors.maxLength', { max: 254 }) },
                    validate: (v) =>
                      v.trim() === ''
                        ? !caseManagerRequired || t('form.errors.required')
                        : EMAIL.test(v.trim()) || t('beneficiary.errors.email'),
                  })}
                />
              )}
            </FormField>
          </div>
        </fieldset>
      </section>

      {census && (
        <section aria-labelledby="beneficiary-section-taking" className="space-y-4">
          <h2 id="beneficiary-section-taking" className="text-lg font-semibold text-primary">
            {t('beneficiary.sections.taking')}
          </h2>
          <p className="text-sm text-muted-foreground">{t('beneficiary.census.takingNote')}</p>
          {singleProject ? (
            <p id={fieldId('projectId')} tabIndex={-1} className="font-medium">
              {t('beneficiary.fields.projectOnly', { project: singleProject.name })}
            </p>
          ) : (
            <Controller
              control={control}
              name="projectId"
              rules={{ required: { value: true, message: t('tutoring.projectRequired') } }}
              render={({ field }) => (
                <RadioGroup
                  ref={field.ref}
                  id={fieldId('projectId')}
                  name="projectId"
                  legend={labels.projectId}
                  options={census.projects.map((pr) => ({ value: pr.id, label: pr.name }))}
                  value={field.value}
                  onChange={field.onChange}
                  onBlur={field.onBlur}
                  error={errorOf('projectId')}
                />
              )}
            />
          )}
          <FormField
            id={fieldId('startDate')}
            label={labels.startDate}
            required
            hint={t('beneficiary.fields.startDateHint')}
            error={errorOf('startDate')}
          >
            {(p) => (
              <Input
                {...p}
                type="date"
                max={today}
                className="max-w-48"
                {...register('startDate', {
                  required: { value: true, message: t('tutoring.startDateRequired') },
                  validate: (v) => v <= today || t('tutoring.startDateFuture'),
                })}
              />
            )}
          </FormField>
        </section>
      )}

      <Button type="submit" size="lg" className="w-full sm:w-auto" disabled={isSubmitting}>
        {isSubmitting
          ? (submittingLabel ?? t('beneficiary.submitting'))
          : (submitLabel ?? t('beneficiary.submit'))}
      </Button>
    </form>
  );
};
