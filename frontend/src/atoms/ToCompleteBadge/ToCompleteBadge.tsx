import { useTranslation } from 'react-i18next';

type ToCompleteBadgeProps = {
  /** La partita IVA ha una proposta del Registro Imprese da valutare (US-516). */
  toEvaluate?: boolean;
};

/**
 * Dato di un'azienda arrivato vuoto dal database attuale, da completare (US-508), oppure con una proposta del Registro
 * Imprese da valutare (US-516): testo, non solo colore.
 */
export const ToCompleteBadge = ({ toEvaluate = false }: ToCompleteBadgeProps) => {
  const { t } = useTranslation();
  return (
    <span className="inline-block rounded-full border border-warning-foreground bg-warning px-2 py-0.5 text-xs font-semibold whitespace-nowrap text-warning-foreground">
      {t(toEvaluate ? 'company.toEvaluate' : 'company.toComplete')}
    </span>
  );
};
