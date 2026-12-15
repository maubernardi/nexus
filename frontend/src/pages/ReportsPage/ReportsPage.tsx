import { useId } from 'react';
import { useTranslation } from 'react-i18next';

import { PageHeading } from '@/atoms/PageHeading/PageHeading';
import { Button } from '@/components/ui/button';
import { useReportProjects } from '@/config/hooks/useReferenceData';
import { HomeBackLink } from '@/molecules/HomeBackLink/HomeBackLink';

/**
 * Report del Supervisore (US-1410): i suoi progetti, solo numeri e mai le persone. La scelta del progetto e lo
 * scaricamento dei report arrivano con US-1411 e US-1412.
 */
export const ReportsPage = () => {
  const { t } = useTranslation();
  const projects = useReportProjects();
  const projectsHeadingId = useId();

  return (
    <div className="space-y-6">
      <div className="space-y-2">
        <HomeBackLink />
        <PageHeading>{t('reports.heading')}</PageHeading>
      </div>
      <p className="text-muted-foreground">{t('reports.intro')}</p>
      <section aria-labelledby={projectsHeadingId} className="space-y-3">
        <h2 id={projectsHeadingId} className="text-lg font-semibold text-primary">
          {t('reports.projectsHeading')}
        </h2>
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
          <ul className="max-w-xl space-y-2">
            {projects.data.map((p) => (
              <li key={p.id} className="rounded-md border border-border bg-card px-3 py-2">
                {p.active ? p.name : t('reports.inactive', { name: p.name })}
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  );
};
