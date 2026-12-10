import { useTranslation } from 'react-i18next';

import { PageHeading } from '@/atoms/PageHeading/PageHeading';
import { CatalogSection } from '@/organisms/CatalogSection/CatalogSection';
import {
  CareAgenciesSection,
  CompetenceSitesSection,
  ProjectDocumentsSection,
  ProjectFeaturesSection,
  ProjectInternshipTypesSection,
  ProjectMeetingTypesSection,
} from '@/organisms/DocumentCatalogSections/DocumentCatalogSections';
import { MunicipalitiesSection } from '@/organisms/MunicipalitiesSection/MunicipalitiesSection';
import { HomeBackLink } from '@/molecules/HomeBackLink/HomeBackLink';

/**
 * Cataloghi per l'ADMIN: progetti (US-102), zone e tipologie di mansione (US-106), tipi di tirocinio (US-108), formule di assunzione e
 * motivi della mancata assunzione del report di restituzione (US-109), comuni e province dell'ISTAT (US-114), sedi di competenza, tipi per progetto ed enti di presa in carico (US-115), segnalazioni e tutoraggio per progetto (US-1401), tipologie di incontro per progetto (US-1402), intestazione e avviso dei documenti (US-1011), categorie merceologiche delle aziende (US-509). I valori reali della cooperativa senza rilasci.
 */
export const CatalogsPage = () => {
  const { t } = useTranslation();
  return (
    <div className="space-y-8">
      <div className="space-y-2">
        <HomeBackLink />
        <PageHeading>{t('pages.catalogs.heading')}</PageHeading>
      </div>
      <p className="text-muted-foreground">{t('pages.catalogs.intro')}</p>
      <CatalogSection kind="projects" />
      <ProjectFeaturesSection />
      <CatalogSection kind="meeting-types" />
      <ProjectMeetingTypesSection />
      <CatalogSection kind="zones" />
      <CatalogSection kind="job-categories" />
      <CatalogSection kind="business-categories" />
      <CatalogSection kind="contact-roles" />
      <CatalogSection kind="internship-types" />
      <ProjectInternshipTypesSection />
      <ProjectDocumentsSection />
      <CompetenceSitesSection />
      <CareAgenciesSection />
      <CatalogSection kind="hiring-formulas" />
      <CatalogSection kind="no-hire-reasons" />
      <CatalogSection kind="closure-reasons" />
      <MunicipalitiesSection />
    </div>
  );
};
