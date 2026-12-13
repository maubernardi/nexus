import { useEffect, useState, type ReactNode } from 'react';
import { useForm, useWatch, type FieldPath } from 'react-hook-form';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router';

import { Button } from '@/components/ui/button';
import { Checkbox } from '@/components/ui/checkbox';
import { Input } from '@/components/ui/input';
import { NativeSelect } from '@/components/ui/native-select';
import type { BeneficiarySummary } from '@/config/api/beneficiaryApi';
import { apiError } from '@/config/api/errors';
import type { ReferenceItem } from '@/config/api/referenceApi';
import type { Ticket } from '@/config/api/ticketApi';
import { useReportableBeneficiaries } from '@/config/hooks/useBeneficiaries';
import {
  useJobCategories,
  useMyProjects,
  useProjectCompetenceSites,
  useProjectInternshipTypes,
} from '@/config/hooks/useReferenceData';
import { useSubmitTicket } from '@/config/hooks/useTickets';
import { useErrorSummaryFocus } from '@/hooks/useErrorSummaryFocus';
import {
  beneficiaryOption,
  isReportable,
  noneReportableNotice,
  referralMissing,
} from '@/lib/reportableBeneficiaries';
import { ErrorSummary, type SummaryError } from '@/molecules/ErrorSummary/ErrorSummary';
import { FormField } from '@/molecules/FormField/FormField';
import { ReferralMissingNotice } from '@/molecules/ReferralMissingNotice/ReferralMissingNotice';

type TicketFormValues = {
  beneficiaryId: string;
  projectId: string;
  jobCategoryId: string;
  /** La mansione non è nell'elenco: il Tutor descrive una nuova tipologia (US-302). */
  newCategory: boolean;
  jobFreeText: string;
  /** Sede di competenza del progetto (US-308). */
  competenceSiteId: string;
  /** Tipo di tirocinio, tra quelli ammessi dal progetto (US-605). */
  internshipTypeId: string;
};

const FIELDS = [
  'beneficiaryId',
  'projectId',
  'competenceSiteId',
  'internshipTypeId',
  'jobCategoryId',
  'jobFreeText',
] as const;

const fieldId = (field: keyof TicketFormValues): string => `ticket-${field}`;
const MISSING_ID = 'ticket-beneficiary-missing';

type TicketFormProps = {
  onSuccess: (ticket: Ticket) => void;
  /**
   * Beneficiario da preselezionare (es. dalla scheda); ignorato se non si segnala. Il progetto è quello della sua
   * presa in carico (US-1414).
   */
  initialBeneficiaryId?: string | null;
};

/** Riquadro informativo al posto del modulo quando mancano i presupposti per compilarlo. */
const Notice = ({ id, heading, children }: { id: string; heading: string; children: ReactNode }) => (
  <section aria-labelledby={id} className="space-y-3 rounded-xl border border-border bg-card p-6">
    <h2 id={id} className="text-lg font-semibold text-primary">
      {heading}
    </h2>
    {children}
  </section>
);

/** Segnalazione normale di un beneficiario del Tutor (US-301). Carica i dati di scelta prima di mostrare il modulo. */
export const TicketForm = ({ onSuccess, initialBeneficiaryId = null }: TicketFormProps) => {
  const { t } = useTranslation();
  const beneficiaries = useReportableBeneficiaries();
  const projects = useMyProjects();
  const categories = useJobCategories();

  if (beneficiaries.isError || projects.isError || categories.isError) {
    return (
      <div role="alert" className="space-y-3 rounded-md border-2 border-destructive bg-card p-4">
        <p className="font-medium text-destructive">{t('ticket.loadError')}</p>
        <Button
          variant="outline"
          onClick={() => {
            void beneficiaries.refetch();
            void projects.refetch();
            void categories.refetch();
          }}
        >
          {t('ticket.retry')}
        </Button>
      </div>
    );
  }
  if (!beneficiaries.data || !projects.data || !categories.data) {
    return <p role="status">{t('ticket.loading')}</p>;
  }
  if (beneficiaries.data.length === 0) {
    return (
      <Notice id="ticket-no-beneficiaries" heading={t('ticket.empty.beneficiariesHeading')}>
        <p>{t('ticket.empty.beneficiariesText')}</p>
        <Button asChild size="lg">
          <Link to="/beneficiari/nuovo">{t('ticket.empty.beneficiariesAction')}</Link>
        </Button>
      </Notice>
    );
  }
  // solo i progetti con le segnalazioni accese (US-1401)
  const referralProjects = projects.data.filter((p) => p.referrals);
  // nessuno si segnala: segnalazione aperta, da prendere in carico o in carico ad altri (Q21, US-1414)
  const noneReportable = noneReportableNotice(beneficiaries.data, (id) =>
    referralProjects.some((p) => p.id === id),
  );
  if (projects.data.length > 0 && referralProjects.length > 0 && noneReportable) {
    return (
      <Notice id="ticket-all-open" heading={t(noneReportable.heading)}>
        <p>{t(noneReportable.text)}</p>
        <Button asChild size="lg">
          <Link to="/beneficiari/nuovo">{t('ticket.empty.beneficiariesAction')}</Link>
        </Button>
      </Notice>
    );
  }
  if (projects.data.length === 0) {
    return (
      <Notice id="ticket-no-projects" heading={t('ticket.empty.projectsHeading')}>
        <p>{t('ticket.empty.projectsText')}</p>
      </Notice>
    );
  }
  if (referralProjects.length === 0) {
    return (
      <Notice id="ticket-no-referral-projects" heading={t('ticket.empty.referralProjectsHeading')}>
        <p>{t('ticket.empty.referralProjectsText')}</p>
      </Notice>
    );
  }

  return (
    <TicketFormFields
      beneficiaries={beneficiaries.data}
      projects={referralProjects}
      categories={categories.data}
      initialBeneficiaryId={initialBeneficiaryId}
      onSuccess={onSuccess}
    />
  );
};

type TicketFormFieldsProps = {
  beneficiaries: BeneficiarySummary[];
  projects: ReferenceItem[];
  categories: ReferenceItem[];
  initialBeneficiaryId: string | null;
  onSuccess: (ticket: Ticket) => void;
};

const TicketFormFields = ({
  beneficiaries,
  projects,
  categories,
  initialBeneficiaryId,
  onSuccess,
}: TicketFormFieldsProps) => {
  const { t } = useTranslation();
  const submitTicket = useSubmitTicket();
  const [genericError, setGenericError] = useState(false);

  // si segnala solo chi è in carico al Tutor, in un progetto con le segnalazioni accese (US-1414)
  const projectAllowed = (id: string): boolean => projects.some((p) => p.id === id);
  const available = beneficiaries.filter((b) => isReportable(b, projectAllowed));
  // scelta obbligata già fatta: un solo progetto, oppure il beneficiario appena registrato
  const onlyOption = (items: { id: string }[]): string => (items.length === 1 ? items[0].id : '');
  const {
    register,
    handleSubmit,
    setError,
    setValue,
    control,
    formState: { errors, isSubmitting, submitCount },
  } = useForm<TicketFormValues>({
    defaultValues: {
      beneficiaryId: available.some((b) => b.id === initialBeneficiaryId)
        ? (initialBeneficiaryId ?? '')
        : onlyOption(available),
      // il progetto è quello della presa in carico del beneficiario scelto (US-1414, PO 10/12)
      projectId: '',
      jobCategoryId: '',
      newCategory: false,
      jobFreeText: '',
      competenceSiteId: '',
      internshipTypeId: '',
    },
    mode: 'onSubmit',
    reValidateMode: 'onChange',
    // il focus va al riepilogo degli errori (non al primo campo): lo gestisce useErrorSummaryFocus
    shouldFocusError: false,
  });
  const { summaryRef, requestSummaryFocus } = useErrorSummaryFocus(submitCount, errors);

  const required = { value: true, message: t('form.errors.required') };
  const labels: Record<(typeof FIELDS)[number], string> = {
    beneficiaryId: t('ticket.fields.beneficiary'),
    projectId: t('ticket.fields.project'),
    competenceSiteId: t('ticket.fields.competenceSite'),
    internshipTypeId: t('ticket.fields.internshipType'),
    jobCategoryId: t('ticket.fields.jobCategory'),
    jobFreeText: t('ticket.fields.jobFreeText'),
  };
  const newCategory = useWatch({ control, name: 'newCategory' });
  // il progetto viene dalla presa in carico del beneficiario scelto (US-1414)
  const beneficiaryId = useWatch({ control, name: 'beneficiaryId' });
  const chosen = available.find((b) => b.id === beneficiaryId);
  const projectOfCharge = chosen?.inChargeProject;
  // zona e mezzo di trasporto servono per la segnalazione: il modulo li elenca e non invia (US-209)
  const chosenMissing = referralMissing(chosen);
  useEffect(() => {
    setValue('projectId', projectOfCharge?.id ?? '');
  }, [projectOfCharge, setValue]);
  // sedi di competenza del progetto (US-308): il campo c'è solo se il progetto ne ha
  const projectId = useWatch({ control, name: 'projectId' });
  const sites = useProjectCompetenceSites(projectId);
  const siteOptions = projectId === '' ? [] : (sites.data ?? []);
  const onlySiteId = siteOptions.length === 1 ? siteOptions[0].id : '';
  useEffect(() => {
    // cambiando progetto la sede si sceglie di nuovo; con una sola sede è già scelta
    setValue('competenceSiteId', onlySiteId);
  }, [projectId, onlySiteId, setValue]);
  // tipi di tirocinio del progetto scelto (US-605): cambiando progetto il tipo si sceglie di nuovo
  const types = useProjectInternshipTypes(projectId);
  const typeOptions = projectId === '' ? [] : (types.data ?? []);
  const onlyTypeId = typeOptions.length === 1 ? typeOptions[0].id : '';
  useEffect(() => {
    setValue('internshipTypeId', onlyTypeId);
  }, [projectId, onlyTypeId, setValue]);
  const summary: SummaryError[] = FIELDS.flatMap((field) => {
    const message = errors[field]?.message;
    return message ? [{ fieldId: fieldId(field), message: `${labels[field]}: ${message}` }] : [];
  });

  const onValid = async (values: TicketFormValues): Promise<void> => {
    setGenericError(false);
    try {
      onSuccess(
        await submitTicket.mutateAsync({
          beneficiaryId: values.beneficiaryId,
          projectId: values.projectId,
          jobCategoryId: values.newCategory ? null : values.jobCategoryId,
          jobFreeText: values.newCategory ? values.jobFreeText.trim() : null,
          competenceSiteId: siteOptions.length > 0 ? values.competenceSiteId : null,
          internshipTypeId: values.internshipTypeId,
        }),
      );
    } catch (error) {
      const fieldErrors = (apiError(error)?.fieldErrors ?? []).filter((fe) =>
        (FIELDS as readonly string[]).includes(fe.field),
      );
      if (fieldErrors.length > 0) {
        fieldErrors.forEach((fe) =>
          setError(fe.field as FieldPath<TicketFormValues>, { type: 'server', message: fe.message }),
        );
      } else {
        setGenericError(true);
      }
      requestSummaryFocus();
    }
  };

  return (
    <form noValidate onSubmit={handleSubmit(onValid, requestSummaryFocus)} className="space-y-6">
      {submitCount > 0 && <ErrorSummary ref={summaryRef} errors={summary} />}
      {genericError && (
        <p
          role="alert"
          className="rounded-md border-2 border-destructive bg-card p-4 font-medium text-destructive"
        >
          {t('form.errors.generic')}
        </p>
      )}

      <div className="grid max-w-2xl gap-4">
        <div className="space-y-2">
          <FormField
            id={fieldId('beneficiaryId')}
            label={labels.beneficiaryId}
            hint={t('ticket.hints.beneficiary')}
            required
            error={errors.beneficiaryId?.message}
          >
            {(p) => (
              <NativeSelect
                {...p}
                aria-describedby={
                  [p['aria-describedby'], chosenMissing.length > 0 ? MISSING_ID : null]
                    .filter(Boolean)
                    .join(' ') || undefined
                }
                {...register('beneficiaryId', {
                  required,
                  validate: (v) =>
                    referralMissing(available.find((b) => b.id === v)).length === 0 ||
                    t('ticket.referralMissing.error'),
                })}
              >
                <option value="">{t('form.select')}</option>
                {beneficiaries.map((b) => (
                  <option key={b.id} value={b.id} disabled={!isReportable(b, projectAllowed)}>
                    {t(...beneficiaryOption(b, projectAllowed))}
                  </option>
                ))}
              </NativeSelect>
            )}
          </FormField>
          <ReferralMissingNotice id={MISSING_ID} beneficiaryId={chosen?.id} missing={chosenMissing} />
        </div>
        <div id={fieldId('projectId')} className="space-y-1">
          <p className="text-sm font-medium">{labels.projectId}</p>
          <p>
            {projectOfCharge
              ? t('ticket.projectOfCharge', { project: projectOfCharge.name })
              : t('ticket.projectChooseBeneficiary')}
          </p>
          {errors.projectId?.message && (
            <p className="text-sm font-medium text-destructive">{errors.projectId.message}</p>
          )}
        </div>
        {siteOptions.length > 0 && (
          <FormField
            id={fieldId('competenceSiteId')}
            label={labels.competenceSiteId}
            hint={t('ticket.hints.competenceSite')}
            required
            error={errors.competenceSiteId?.message}
          >
            {(p) => (
              <NativeSelect
                {...p}
                {...register('competenceSiteId', {
                  validate: (v) => siteOptions.length === 0 || v !== '' || t('form.errors.required'),
                })}
              >
                <option value="">{t('form.select')}</option>
                {siteOptions.map((site) => (
                  <option key={site.id} value={site.id}>
                    {site.name}
                  </option>
                ))}
              </NativeSelect>
            )}
          </FormField>
        )}
        <FormField
          id={fieldId('internshipTypeId')}
          label={labels.internshipTypeId}
          hint={t('ticket.hints.internshipType')}
          required
          error={errors.internshipTypeId?.message}
        >
          {(p) => (
            <NativeSelect
              {...p}
              disabled={projectId === '' || !types.data}
              // senza beneficiario (e quindi senza progetto) il menu è spento e basta l'errore del beneficiario
              {...register('internshipTypeId', {
                validate: (v, values) => values.projectId === '' || v !== '' || t('form.errors.required'),
              })}
            >
              <option value="">
                {t(projectId === '' ? 'ticket.chooseBeneficiaryFirst' : 'form.select')}
              </option>
              {typeOptions.map((type) => (
                <option key={type.id} value={type.id}>
                  {type.name}
                </option>
              ))}
            </NativeSelect>
          )}
        </FormField>
        {!newCategory && (
          <FormField
            id={fieldId('jobCategoryId')}
            label={labels.jobCategoryId}
            hint={t('ticket.hints.jobCategory')}
            required
            error={errors.jobCategoryId?.message}
          >
            {(p) => (
              <NativeSelect
                {...p}
                {...register('jobCategoryId', {
                  validate: (v, all) => all.newCategory || v !== '' || t('form.errors.required'),
                })}
              >
                <option value="">{t('form.select')}</option>
                {categories.map((category) => (
                  <option key={category.id} value={category.id}>
                    {category.name}
                  </option>
                ))}
              </NativeSelect>
            )}
          </FormField>
        )}
        <div className="flex min-h-11 items-center gap-3">
          <Checkbox id={fieldId('newCategory')} {...register('newCategory')} />
          <label htmlFor={fieldId('newCategory')} className="text-sm font-medium">
            {t('ticket.fields.newCategory')}
          </label>
        </div>
        {newCategory && (
          <FormField
            id={fieldId('jobFreeText')}
            label={labels.jobFreeText}
            hint={t('ticket.hints.jobFreeText')}
            required
            error={errors.jobFreeText?.message}
          >
            {(p) => (
              <Input
                {...p}
                autoComplete="off"
                {...register('jobFreeText', {
                  validate: (v, all) => !all.newCategory || v.trim() !== '' || t('form.errors.required'),
                  maxLength: { value: 200, message: t('form.errors.maxLength', { max: 200 }) },
                })}
              />
            )}
          </FormField>
        )}
      </div>

      <Button type="submit" size="lg" className="w-full sm:w-auto" disabled={isSubmitting}>
        {isSubmitting ? t('ticket.submitting') : t('ticket.submit')}
      </Button>
    </form>
  );
};
