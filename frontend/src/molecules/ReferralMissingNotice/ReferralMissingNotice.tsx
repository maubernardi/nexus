import { useTranslation } from 'react-i18next';
import { Link } from 'react-router';

import type { ReferralItem } from '@/config/api/beneficiaryApi';

type ReferralMissingNoticeProps = {
  /** Id del testo con i dati mancanti, da aggiungere all'`aria-describedby` del campo del beneficiario. */
  id: string;
  /** Il beneficiario scelto; nessuno = niente avviso. */
  beneficiaryId?: string | null;
  missing: readonly ReferralItem[];
};

/**
 * I dati della scheda che mancano per inserire la segnalazione (US-209): solo i fatti (PO, 02/12) e il collegamento
 * alla modifica della scheda. La regione c'è sempre, vuota se non manca nulla: così l'elenco si annuncia quando compare
 * cambiando beneficiario.
 */
export const ReferralMissingNotice = ({ id, beneficiaryId = null, missing }: ReferralMissingNoticeProps) => {
  const { t } = useTranslation();

  return (
    <div role="status">
      {beneficiaryId && missing.length > 0 && (
        <div className="space-y-2 rounded-md border border-l-4 border-border border-l-primary bg-card p-4">
          <p id={id}>
            {t('ticket.referralMissing.text', {
              items: missing.map((m) => t(`ticket.referralMissing.items.${m}`)).join(', '),
            })}
          </p>
          <Link
            to={`/beneficiari/${encodeURIComponent(beneficiaryId)}/modifica`}
            className="inline-block font-medium text-primary underline underline-offset-4"
          >
            {t('ticket.referralMissing.link')}
          </Link>
        </div>
      )}
    </div>
  );
};
