import { useEffect, useRef, useState, type ReactNode } from 'react';
import { CircleCheck } from 'lucide-react';
import { useForm, useWatch, type FieldPath } from 'react-hook-form';
import { useTranslation } from 'react-i18next';
import { Link, useParams } from 'react-router';

import { PageHeading } from '@/atoms/PageHeading/PageHeading';
import { Button } from '@/components/ui/button';
import { NativeSelect } from '@/components/ui/native-select';
import type { TutorBoardPost } from '@/config/api/boardPostApi';
import { apiError } from '@/config/api/errors';
import type { Ticket } from '@/config/api/ticketApi';
import { useReportableBeneficiaries } from '@/config/hooks/useBeneficiaries';
import { useTutorBoardPost } from '@/config/hooks/useBoardPosts';
import {
  useMyProjects,
  useProjectCompetenceSites,
  useProjectInternshipTypes,
} from '@/config/hooks/useReferenceData';
import { useInternshipsToClose, useSubmitSpecialTicket } from '@/config/hooks/useTickets';
import { useErrorSummaryFocus } from '@/hooks/useErrorSummaryFocus';
import {
  beneficiaryOption,
  isReportable,
  noneReportableNotice,
  referralMissing,
  type ProjectAllowed,
} from '@/lib/reportableBeneficiaries';
import { ErrorSummary, type SummaryError } from '@/molecules/ErrorSummary/ErrorSummary';
import { FormField } from '@/molecules/FormField/FormField';
import { InternshipsToCloseNotice } from '@/molecules/InternshipsToCloseNotice/InternshipsToCloseNotice';
import { ReferralMissingNotice } from '@/molecules/ReferralMissingNotice/ReferralMissingNotice';
import { TutorBoardPostCard } from '@/molecules/TutorBoardPostCard/TutorBoardPostCard';
import { HomeBackLink } from '@/molecules/HomeBackLink/HomeBackLink';

/**
 * Candidatura di un beneficiario del Tutor a un annuncio della bacheca (US-306): nasce una segnalazione speciale con la
 * corsia veloce. La prima candidatura blocca l'annuncio finché il Call Center non decide (review Sprint 6, §8.1).
 */
export const CandidaturePage = () => {
  const { t } = useTranslation();
  const { id = '' } = useParams();
  const post = useTutorBoardPost(id);
  const [created, setCreated] = useState<Ticket | null>(null);
  const successRef = useRef<HTMLHeadingElement>(null);

  // candidatura inviata: il focus va sul titolo del riquadro di esito
  useEffect(() => {
    if (created) successRef.current?.focus();
  }, [created]);

  if (post.isError) {
    const notFound = apiError(post.error)?.status === 404;
    return (
      <div className="space-y-4">
        <div className="space-y-2">
          <HomeBackLink />
          <PageHeading>{t(notFound ? 'candidature.notFound' : 'board.loadError')}</PageHeading>
        </div>
        {notFound && <p>{t('candidature.notFoundText')}</p>}
        <Button asChild size="lg" variant="outline">
          <Link to="/bacheca">{t('candidature.back')}</Link>
        </Button>
      </div>
    );
  }
  if (!post.data) {
    return <p role="status">{t('common.loading')}</p>;
  }
  const p = post.data;

  return (
    <div className="space-y-6">
      <div className="space-y-2">
        <HomeBackLink />
        <PageHeading>{t('candidature.heading', { number: p.number })}</PageHeading>
      </div>
      {created ? (
        <section
          aria-labelledby="candidature-success"
          className="space-y-4 rounded-xl border border-l-4 border-border border-l-primary bg-card p-6"
        >
          <h2
            id="candidature-success"
            ref={successRef}
            tabIndex={-1}
            className="flex items-center gap-2 text-xl font-semibold text-primary"
          >
            <CircleCheck aria-hidden="true" className="size-6" />
            {t('candidature.success.heading', { number: created.number })}
          </h2>
          <p>
            {t('candidature.success.text', {
              name: `${created.beneficiary.firstName} ${created.beneficiary.lastName}`,
              post: p.number,
            })}
          </p>
          <div className="flex flex-wrap gap-3">
            <Button asChild size="lg">
              <Link to={`/segnalazioni/${created.id}`}>{t('candidature.success.open')}</Link>
            </Button>
            <Button asChild size="lg" variant="outline">
              <Link to="/bacheca">{t('candidature.back')}</Link>
            </Button>
          </div>
        </section>
      ) : (
        <>
          <p className="text-muted-foreground">{t('candidature.intro')}</p>
          <div className="max-w-xl">
            <TutorBoardPostCard post={p} />
          </div>
          {p.candidatureInProgress ? (
            <Notice id="candidature-in-progress" heading={t('candidature.inProgressHeading')}>
              <p>{t('candidature.inProgressText')}</p>
              <Button asChild size="lg" variant="outline">
                <Link to="/bacheca">{t('candidature.back')}</Link>
              </Button>
            </Notice>
          ) : (
            <CandidatureForm post={p} onSuccess={setCreated} />
          )}
        </>
      )}
    </div>
  );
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

type Values = {
  beneficiaryId: string;
  projectId: string;
  competenceSiteId: string;
  internshipTypeId: string;
};

const FIELDS = ['beneficiaryId', 'projectId', 'competenceSiteId', 'internshipTypeId'] as const;
const fieldId = (field: keyof Values): string => `candidature-${field}`;
const MISSING_ID = 'candidature-beneficiary-missing';

/** Scelta del beneficiario e, per un annuncio aperto a tutti, del progetto della segnalazione. */
const CandidatureForm = ({
  post: p,
  onSuccess,
}: {
  post: TutorBoardPost;
  onSuccess: (t: Ticket) => void;
}) => {
  const { t } = useTranslation();
  const beneficiaries = useReportableBeneficiaries();
  // annuncio riservato: il progetto è il suo, non si sceglie
  const projects = useMyProjects(!p.project);
  // tirocini finiti e non chiusi (US-1203): finché ce ne sono, niente candidature
  const toClose = useInternshipsToClose();

  if (beneficiaries.isError || projects.isError) {
    return (
      <div role="alert" className="space-y-3 rounded-md border-2 border-destructive bg-card p-4">
        <p className="font-medium text-destructive">{t('ticket.loadError')}</p>
        <Button
          variant="outline"
          onClick={() => {
            void beneficiaries.refetch();
            void projects.refetch();
          }}
        >
          {t('ticket.retry')}
        </Button>
      </div>
    );
  }
  if (!beneficiaries.data || (!p.project && !projects.data) || toClose.isPending) {
    return <p role="status">{t('ticket.loading')}</p>;
  }
  if (toClose.data && toClose.data.length > 0) {
    return <InternshipsToCloseNotice items={toClose.data} />;
  }
  if (beneficiaries.data.length === 0) {
    return (
      <Notice id="candidature-no-beneficiaries" heading={t('ticket.empty.beneficiariesHeading')}>
        <p>{t('ticket.empty.beneficiariesText')}</p>
        <Button asChild size="lg">
          <Link to="/beneficiari/nuovo">{t('ticket.empty.beneficiariesAction')}</Link>
        </Button>
      </Notice>
    );
  }
  if (!p.project && projects.data?.length === 0) {
    return (
      <Notice id="candidature-no-projects" heading={t('ticket.empty.projectsHeading')}>
        <p>{t('ticket.empty.projectsText')}</p>
      </Notice>
    );
  }
  // solo i progetti con le segnalazioni accese (US-1401)
  const referralProjects = (projects.data ?? []).filter((project) => project.referrals);
  if (!p.project && referralProjects.length === 0) {
    return (
      <Notice id="candidature-no-referral-projects" heading={t('ticket.empty.referralProjectsHeading')}>
        <p>{t('ticket.empty.referralProjectsText')}</p>
      </Notice>
    );
  }
  // nessuno si segnala: segnalazione aperta, da prendere in carico, in carico ad altri o in un altro progetto
  // (US-1407, Q21, US-1414)
  const noneReportable = noneReportableNotice(beneficiaries.data, projectAllowedFor(p, referralProjects));
  if (noneReportable) {
    return (
      <Notice id="candidature-all-open" heading={t(noneReportable.heading)}>
        <p>{t(noneReportable.text)}</p>
        <Button asChild size="lg">
          <Link to="/beneficiari/nuovo">{t('ticket.empty.beneficiariesAction')}</Link>
        </Button>
      </Notice>
    );
  }
  return (
    <CandidatureFields
      post={p}
      beneficiaries={beneficiaries.data}
      projects={referralProjects}
      onSuccess={onSuccess}
    />
  );
};

type CandidatureFieldsProps = {
  post: TutorBoardPost;
  beneficiaries: NonNullable<ReturnType<typeof useReportableBeneficiaries>['data']>;
  projects: NonNullable<ReturnType<typeof useMyProjects>['data']>;
  onSuccess: (t: Ticket) => void;
};

/** Dove nasce la candidatura: l'annuncio riservato vale solo nel suo progetto, gli altri nei progetti con le segnalazioni. */
const projectAllowedFor =
  (post: TutorBoardPost, referralProjects: { id: string }[]): ProjectAllowed =>
  (id) =>
    post.project ? post.project.id === id : referralProjects.some((project) => project.id === id);

const CandidatureFields = ({ post: p, beneficiaries, projects, onSuccess }: CandidatureFieldsProps) => {
  const { t } = useTranslation();
  const submit = useSubmitSpecialTicket();
  const [refused, setRefused] = useState<string | null>(null);
  const refusedRef = useRef<HTMLParagraphElement>(null);
  const projectAllowed = projectAllowedFor(p, projects);
  const available = beneficiaries.filter((b) => isReportable(b, projectAllowed));
  const onlyOption = (items: { id: string }[]): string => (items.length === 1 ? items[0].id : '');
  const {
    register,
    handleSubmit,
    setError,
    setValue,
    control,
    formState: { errors, isSubmitting, submitCount },
  } = useForm<Values>({
    defaultValues: {
      beneficiaryId: onlyOption(available),
      projectId: '',
      competenceSiteId: '',
      internshipTypeId: '',
    },
    mode: 'onSubmit',
    reValidateMode: 'onChange',
    shouldFocusError: false,
  });
  const { summaryRef, requestSummaryFocus } = useErrorSummaryFocus(submitCount, errors);
  // il progetto della segnalazione è quello della presa in carico del beneficiario scelto (US-1414); per un annuncio
  // riservato coincide con il suo. Da lì le sedi di competenza (US-308) e i tipi di tirocinio
  const beneficiaryId = useWatch({ control, name: 'beneficiaryId' });
  const chosen = available.find((b) => b.id === beneficiaryId);
  const projectOfCharge = chosen?.inChargeProject;
  // zona e mezzo di trasporto servono anche per la candidatura: il modulo li elenca e non invia (US-209)
  const chosenMissing = referralMissing(chosen);
  const projectId = p.project?.id ?? projectOfCharge?.id ?? '';
  const sites = useProjectCompetenceSites(projectId);
  const siteOptions = projectId === '' ? [] : (sites.data ?? []);
  const onlySiteId = siteOptions.length === 1 ? siteOptions[0].id : '';
  useEffect(() => {
    setValue('competenceSiteId', onlySiteId);
  }, [projectId, onlySiteId, setValue]);
  // tipi di tirocinio ammessi dal progetto della segnalazione (US-605)
  const types = useProjectInternshipTypes(projectId);
  const typeOptions = projectId === '' ? [] : (types.data ?? []);
  const onlyTypeId = typeOptions.length === 1 ? typeOptions[0].id : '';
  useEffect(() => {
    setValue('internshipTypeId', onlyTypeId);
  }, [projectId, onlyTypeId, setValue]);

  useEffect(() => {
    if (refused) refusedRef.current?.focus();
  }, [refused]);

  const required = { value: true, message: t('form.errors.required') };
  const labels: Record<keyof Values, string> = {
    beneficiaryId: t('ticket.fields.beneficiary'),
    projectId: t('ticket.fields.project'),
    competenceSiteId: t('ticket.fields.competenceSite'),
    internshipTypeId: t('ticket.fields.internshipType'),
  };
  const summary: SummaryError[] = FIELDS.flatMap((field) => {
    const message = errors[field]?.message;
    return message ? [{ fieldId: fieldId(field), message: `${labels[field]}: ${message}` }] : [];
  });

  const onValid = async (v: Values): Promise<void> => {
    setRefused(null);
    try {
      onSuccess(
        await submit.mutateAsync({
          boardPostId: p.id,
          beneficiaryId: v.beneficiaryId,
          projectId: p.project ? null : (projectOfCharge?.id ?? null),
          competenceSiteId: siteOptions.length > 0 ? v.competenceSiteId : null,
          internshipTypeId: v.internshipTypeId,
        }),
      );
    } catch (error) {
      const body = apiError(error);
      const fieldErrors = (body?.fieldErrors ?? []).filter((fe) =>
        (FIELDS as readonly string[]).includes(fe.field),
      );
      if (fieldErrors.length > 0) {
        fieldErrors.forEach((fe) =>
          setError(fe.field as FieldPath<Values>, { type: 'server', message: fe.message }),
        );
        requestSummaryFocus();
      } else {
        // annuncio appena bloccato da un'altra candidatura o uscito dalla bacheca: il motivo lo dà il server
        setRefused(body?.status === 409 || body?.status === 404 ? body.message : t('form.errors.generic'));
      }
    }
  };

  return (
    <section aria-labelledby="candidature-form" className="space-y-4">
      <h2 id="candidature-form" className="text-lg font-semibold text-primary">
        {t('candidature.formHeading')}
      </h2>
      <form noValidate onSubmit={handleSubmit(onValid, requestSummaryFocus)} className="space-y-6">
        {submitCount > 0 && <ErrorSummary ref={summaryRef} errors={summary} />}
        {refused && (
          <p
            ref={refusedRef}
            tabIndex={-1}
            className="rounded-md border-2 border-destructive bg-card p-4 font-medium text-destructive"
          >
            {t('candidature.refused', { reason: refused })}
          </p>
        )}
        <div className="grid max-w-2xl gap-4">
          <div className="space-y-2">
            <FormField
              id={fieldId('beneficiaryId')}
              label={labels.beneficiaryId}
              hint={t('candidature.beneficiaryHint')}
              required
              error={errors.beneficiaryId?.message}
            >
              {(f) => (
                <NativeSelect
                  {...f}
                  aria-describedby={
                    [f['aria-describedby'], chosenMissing.length > 0 ? MISSING_ID : null]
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
          {p.project ? (
            <p>{t('candidature.projectFixed', { project: p.project.name })}</p>
          ) : (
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
          )}
          {siteOptions.length > 0 && (
            <FormField
              id={fieldId('competenceSiteId')}
              label={labels.competenceSiteId}
              hint={t('ticket.hints.competenceSite')}
              required
              error={errors.competenceSiteId?.message}
            >
              {(f) => (
                <NativeSelect
                  {...f}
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
            {(f) => (
              <NativeSelect
                {...f}
                disabled={projectId === '' || !types.data}
                // senza beneficiario (e quindi senza progetto) il menu è spento e basta l'errore del beneficiario
                {...register('internshipTypeId', {
                  validate: (v) => projectId === '' || v !== '' || t('form.errors.required'),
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
        </div>
        <div className="flex flex-wrap gap-3">
          <Button type="submit" size="lg" disabled={isSubmitting}>
            {isSubmitting ? t('candidature.submitting') : t('candidature.submit')}
          </Button>
          <Button asChild size="lg" variant="outline">
            <Link to="/bacheca">{t('candidature.back')}</Link>
          </Button>
        </div>
      </form>
    </section>
  );
};
