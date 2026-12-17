import { useState } from 'react';
import { FileDown } from 'lucide-react';
import { useForm } from 'react-hook-form';
import { useTranslation } from 'react-i18next';

import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { NativeSelect } from '@/components/ui/native-select';
import type { ReportProject } from '@/config/api/referenceApi';
import { useDownloadProjectReport } from '@/config/hooks/useReports';
import { useErrorSummaryFocus } from '@/hooks/useErrorSummaryFocus';
import { saveBlob } from '@/lib/download';
import { todayIso } from '@/lib/isoDate';
import { ErrorSummary, type SummaryError } from '@/molecules/ErrorSummary/ErrorSummary';
import { FormField } from '@/molecules/FormField/FormField';

type Values = { projectId: string; date: string; from: string };

const FIELDS = ['projectId', 'from', 'date'] as const satisfies readonly (keyof Values)[];
const fieldId = (name: keyof Values): string => `project-report-${name}`;

/** Il nome del file, come lo scrive il server: «report-POLIS-2026-12-17.xlsx». */
const filename = (code: string, date: string): string =>
  `report-${code.replace(/[^A-Za-z0-9_-]/g, '-')}-${date}.xlsx`;

/** Una data scritta a metà arriva come campo vuoto: per «Dal», facoltativo, passerebbe in silenzio. */
const isIncomplete = (id: string): boolean =>
  (document.getElementById(id) as HTMLInputElement | null)?.validity.badInput ?? false;

/**
 * Scelta del report di un progetto (US-1411): progetto, facoltativo il primo giorno («Dal») e poi l'ultimo («Al»),
 * sempre in quest'ordine (PO, 17/12). Con un solo progetto è già scelto. L'esito si annuncia nella regione di stato
 * e il focus resta sul pulsante.
 */
export const ProjectReportForm = ({ projects }: { projects: readonly ReportProject[] }) => {
  const { t } = useTranslation();
  const download = useDownloadProjectReport();
  const [status, setStatus] = useState<{ text: string; error?: boolean } | null>(null);
  const {
    register,
    handleSubmit,
    formState: { errors, submitCount },
  } = useForm<Values>({
    defaultValues: { projectId: projects.length === 1 ? projects[0].id : '', date: todayIso(), from: '' },
    mode: 'onSubmit',
    reValidateMode: 'onChange',
    shouldFocusError: false,
  });
  const { summaryRef, requestSummaryFocus } = useErrorSummaryFocus(submitCount, errors);

  const labels: Record<keyof Values, string> = {
    projectId: t('reports.form.project'),
    date: t('reports.form.date'),
    from: t('reports.form.from'),
  };
  const summary: SummaryError[] = FIELDS.flatMap((field) => {
    const message = errors[field]?.message;
    return message ? [{ fieldId: fieldId(field), message: `${labels[field]}: ${message}` }] : [];
  });

  const onValid = async ({ projectId, date, from }: Values): Promise<void> => {
    const project = projects.find((p) => p.id === projectId);
    if (!project || download.isPending) return;
    const name = filename(project.code, date);
    setStatus({ text: t('reports.form.preparing') });
    try {
      saveBlob(await download.mutateAsync({ projectId, date, from: from || undefined }), name);
      setStatus({ text: t('reports.form.downloaded', { filename: name }) });
    } catch {
      setStatus({ text: t('reports.form.error'), error: true });
    }
  };

  const onInvalid = (): void => {
    setStatus(null);
    requestSummaryFocus();
  };

  return (
    <section
      aria-labelledby="project-report-heading"
      className="space-y-4 rounded-xl border border-border bg-card p-4"
    >
      <h2 id="project-report-heading" className="text-lg font-semibold text-primary">
        {t('reports.form.heading')}
      </h2>
      <form noValidate onSubmit={handleSubmit(onValid, onInvalid)} className="max-w-xl space-y-4">
        {submitCount > 0 && <ErrorSummary ref={summaryRef} errors={summary} />}
        <FormField
          id={fieldId('projectId')}
          label={labels.projectId}
          required
          error={errors.projectId?.message}
        >
          {(p) => (
            <NativeSelect {...p} {...register('projectId', { required: t('reports.form.errors.project') })}>
              <option value="">{t('reports.form.chooseProject')}</option>
              {projects.map((project) => (
                <option key={project.id} value={project.id}>
                  {project.active ? project.name : t('reports.inactive', { name: project.name })}
                </option>
              ))}
            </NativeSelect>
          )}
        </FormField>
        <div className="grid gap-4 sm:grid-cols-2">
          <FormField
            id={fieldId('from')}
            label={labels.from}
            hint={t('reports.form.fromHint')}
            error={errors.from?.message}
          >
            {(p) => (
              <Input
                {...p}
                type="date"
                max={todayIso()}
                {...register('from', {
                  validate: {
                    complete: () => !isIncomplete(fieldId('from')) || t('reports.form.errors.incomplete'),
                    order: (v, { date }) => !v || !date || v <= date || t('reports.form.errors.order'),
                  },
                })}
              />
            )}
          </FormField>
          <FormField
            id={fieldId('date')}
            label={labels.date}
            required
            hint={t('reports.form.dateHint')}
            error={errors.date?.message}
          >
            {(p) => (
              <Input
                {...p}
                type="date"
                max={todayIso()}
                {...register('date', {
                  required: t('reports.form.errors.date'),
                  validate: (v) => v <= todayIso() || t('reports.form.errors.future'),
                  deps: 'from',
                })}
              />
            )}
          </FormField>
        </div>
        <Button
          type="submit"
          size="lg"
          className="h-auto min-h-10 max-w-full shrink py-2 whitespace-normal aria-disabled:cursor-not-allowed aria-disabled:opacity-50"
          // durante lo scaricamento il pulsante resta attivo: disabilitato perderebbe il focus
          aria-disabled={download.isPending || undefined}
        >
          <FileDown aria-hidden="true" />
          {t('reports.form.submit')}
        </Button>
        <p role="status" className={status?.error ? 'font-medium text-destructive' : 'text-muted-foreground'}>
          {status?.text}
        </p>
      </form>
    </section>
  );
};
