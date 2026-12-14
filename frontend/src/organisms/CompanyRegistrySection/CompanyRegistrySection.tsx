import { useTranslation } from 'react-i18next';

import { Button } from '@/components/ui/button';
import type { CompanyRegistry } from '@/config/api/companyApi';

type CompanyRegistrySectionProps = {
  registry: CompanyRegistry;
  onAccept: () => void;
  onReject: () => void;
  /** Una scelta è in corso: i pulsanti aspettano. */
  pending?: boolean;
};

/**
 * Proposta del Registro Imprese per un'azienda senza partita IVA (US-516): nome, partita IVA e comune della sede della
 * società, «Cancellata nel Registro Imprese» scritto e non solo colorato, la fonte come chiede la licenza, e le due
 * scelte. L'esito lo mostra la scheda.
 */
export const CompanyRegistrySection = ({
  registry,
  onAccept,
  onReject,
  pending = false,
}: CompanyRegistrySectionProps) => {
  const { t } = useTranslation();
  return (
    <section
      aria-labelledby="company-registry"
      className="space-y-3 rounded-xl border-2 border-warning-foreground bg-card p-4"
    >
      <h2 id="company-registry" className="text-lg font-semibold text-primary">
        {t('company.registry.heading')}
      </h2>
      <p>{t('company.registry.intro')}</p>
      <dl className="grid gap-x-4 gap-y-1 sm:grid-cols-[auto_1fr]">
        <dt className="font-semibold">{t('company.registry.name')}</dt>
        <dd>{registry.name}</dd>
        <dt className="font-semibold">{t('company.registry.vatCode')}</dt>
        <dd className="tabular-nums">{registry.vatCode}</dd>
        <dt className="font-semibold">{t('company.registry.town')}</dt>
        <dd>{registry.town}</dd>
      </dl>
      {registry.cancelled && <p className="font-semibold">{t('company.registry.cancelled')}</p>}
      <p className="text-sm text-muted-foreground">{t('company.registry.source')}</p>
      <div className="flex flex-wrap gap-3">
        <Button size="lg" onClick={onAccept} disabled={pending}>
          {t('company.registry.accept')}
        </Button>
        <Button size="lg" variant="outline" onClick={onReject} disabled={pending}>
          {t('company.registry.reject')}
        </Button>
      </div>
    </section>
  );
};
