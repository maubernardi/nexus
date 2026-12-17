import { useTranslation } from 'react-i18next';

import { PageHeading } from '@/atoms/PageHeading/PageHeading';
import { Button } from '@/components/ui/button';
import { useReportProjects } from '@/config/hooks/useReferenceData';
import { HomeBackLink } from '@/molecules/HomeBackLink/HomeBackLink';
import { ProjectReportForm } from '@/organisms/ProjectReportForm/ProjectReportForm';

/** I fogli del file, nell'ordine, con le regole scritte nel foglio; gli otto sulle persone sono una voce sola. */
const SHEETS = ['beneficiaries', 'internships', 'tickets', 'people', 'jobs', 'outcomes', 'times'] as const;

/**
 * Report di un progetto (US-1411, US-1412), per il Supervisore (US-1410) e per il Coordinatore: si scelgono progetto e date e si
 * scarica un Excel con i soli numeri, mai i nomi.
 */
export const ReportsPage = () => {
  const { t } = useTranslation();
  const projects = useReportProjects();

  return (
    <div className="space-y-6">
      <div className="space-y-2">
        <HomeBackLink />
        <PageHeading>{t('reports.heading')}</PageHeading>
      </div>
      <p className="text-muted-foreground">{t('reports.intro')}</p>
      {projects.isError && !projects.data ? (
        <div role="alert" className="space-y-3 rounded-md border-2 border-destructive bg-card p-4">
          <p className="font-medium text-destructive">{t('reports.loadError')}</p>
          <Button variant="outline" onClick={() => void projects.refetch()}>
            {t('common.retry')}
          </Button>
        </div>
      ) : !projects.data ? (
        <p>{t('common.loading')}</p>
      ) : projects.data.length === 0 ? (
        <p>{t('reports.none')}</p>
      ) : (
        <>
          <ProjectReportForm projects={projects.data} />
          <section aria-labelledby="report-contents" className="space-y-3">
            <h2 id="report-contents" className="text-lg font-semibold text-primary">
              {t('reports.contents.heading')}
            </h2>
            <p>{t('reports.contents.intro')}</p>
            <dl className="max-w-3xl space-y-3">
              {SHEETS.map((sheet) => (
                <div key={sheet}>
                  <dt className="font-semibold">{t(`reports.contents.${sheet}.name`)}</dt>
                  <dd>{t(`reports.contents.${sheet}.counting`)}</dd>
                </div>
              ))}
            </dl>
          </section>
        </>
      )}
    </div>
  );
};
