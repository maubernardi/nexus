import { useTranslation } from 'react-i18next';

import { BackLink } from '@/molecules/BackLink/BackLink';

/**
 * «Torna alla Home» sopra il titolo delle pagine che si aprono dalla Home e dal menu (PO, 10/12, collaudo di
 * US-1413): da ogni sezione si torna alle funzioni principali con un clic. Le schede hanno il loro ritorno (`PageHeader`).
 */
export const HomeBackLink = () => {
  const { t } = useTranslation();
  return <BackLink to="/">{t('common.backToHome')}</BackLink>;
};
