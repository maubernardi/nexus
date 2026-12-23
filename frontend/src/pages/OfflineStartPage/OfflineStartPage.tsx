import { useEffect, useRef } from 'react';
import { RotateCw } from 'lucide-react';
import { useTranslation } from 'react-i18next';

import { PageHeading } from '@/atoms/PageHeading/PageHeading';
import { Button } from '@/components/ui/button';

type OfflineStartPageProps = {
  /** Ricarica l'app: con la rete `main.tsx` riparte con l'accesso, senza rete il service worker ridà questa pagina. */
  reload?: () => void;
};

const reloadPage = (): void => window.location.reload();

/**
 * US-1301: NEXUS aperta senza rete. Fuori dalla shell e prima dell'accesso, come «Account non abilitato»: senza utente
 * non ci sono menu né dati. Appena torna la rete si ricarica da sola; «Riprova» fa lo stesso a mano.
 */
export const OfflineStartPage = ({ reload = reloadPage }: OfflineStartPageProps) => {
  const { t } = useTranslation();
  const headingRef = useRef<HTMLHeadingElement>(null);

  useEffect(() => {
    document.title = `${t('pages.offlineStart.title')} · ${t('app.name')}`;
    headingRef.current?.focus();
  }, [t]);

  useEffect(() => {
    window.addEventListener('online', reload);
    return () => window.removeEventListener('online', reload);
  }, [reload]);

  return (
    <main className="grid min-h-dvh place-items-center bg-background p-4">
      <div className="w-full max-w-lg space-y-4 rounded-xl border border-l-4 border-border border-l-warning bg-card p-6">
        <p className="font-semibold text-muted-foreground">{t('app.fullName')}</p>
        <PageHeading ref={headingRef}>{t('pages.offlineStart.heading')}</PageHeading>
        <p>{t('pages.offlineStart.description')}</p>
        <p>{t('pages.offlineStart.action')}</p>
        <Button size="lg" onClick={() => reload()}>
          <RotateCw aria-hidden="true" />
          {t('common.retry')}
        </Button>
      </div>
    </main>
  );
};
