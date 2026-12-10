import { useId } from 'react';
import { Plus } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router';

import type { Role } from '@/config/auth/types';
import { useToAnonymizeCount } from '@/config/hooks/useBeneficiaries';
import { useOpenContactRequestCount } from '@/config/hooks/useContactRequests';
import { useTicketList } from '@/config/hooks/useTickets';
import { shortcutsFor, type Shortcut, type ShortcutCount } from '@/organisms/HomeShortcuts/homeShortcuts';

type HomeShortcutsProps = {
  roles: readonly Role[];
  /** Coordina almeno un progetto: vede il Coordinamento (US-112). */
  coordinator?: boolean;
  /** Ha un progetto attivo o prese in carico aperte: vede «I miei beneficiari in carico» (US-1408, US-1413). */
  tutoring?: boolean;
};

const COUNT_TEXT = {
  toTake: 'nav.openContactRequests',
  openContactRequests: 'nav.openContactRequests',
  toAnonymize: 'home.toAnonymizeCount',
} as const satisfies Record<ShortcutCount, string>;

const focusRing = 'focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring';

const ShortcutCard = ({ shortcut, count = 0 }: { shortcut: Shortcut; count?: number }) => {
  const { t } = useTranslation();
  const Icon = shortcut.icon;
  return (
    <div className="flex h-full flex-col rounded-xl border border-border bg-card shadow-sm">
      <Link
        to={shortcut.to}
        className={`flex min-h-20 flex-1 items-center gap-3 rounded-xl p-4 text-base font-semibold text-primary hover:bg-accent ${focusRing}`}
      >
        <Icon aria-hidden="true" className="size-7 shrink-0" />
        <span>{t(`home.shortcuts.${shortcut.label}`)}</span>
        {count > 0 && shortcut.count && (
          <>
            {/* il numero si vede nel bollino e si sente nel nome del pulsante, come nel menu (US-507) */}
            <span
              aria-hidden="true"
              className="ml-auto inline-flex min-w-7 items-center justify-center rounded-full bg-gold px-2 text-sm font-bold text-brand"
            >
              {count}
            </span>{' '}
            <span className="sr-only">{t(COUNT_TEXT[shortcut.count], { count })}</span>
          </>
        )}
      </Link>
      {shortcut.secondary && (
        <Link
          to={shortcut.secondary.to}
          className={`mx-4 mb-2 inline-flex min-h-11 items-center gap-1 self-start rounded-md text-sm font-medium text-primary underline underline-offset-4 ${focusRing}`}
        >
          <Plus aria-hidden="true" className="size-4" />
          {t(`home.shortcuts.${shortcut.secondary.label}`)}
        </Link>
      )}
    </div>
  );
};

/**
 * Funzioni principali di ogni ruolo in cima alla Home (US-1315): pulsanti grandi e collegamenti più piccoli,
 * raggruppati per ruolo quando la persona ne ha più d'uno (US-117).
 */
export const HomeShortcuts = ({ roles, coordinator = false, tutoring = false }: HomeShortcutsProps) => {
  const { t } = useTranslation();
  const headingId = useId();
  const isOperator = roles.includes('CALL_CENTER');
  const toTake = useTicketList({ view: 'TO_TAKE' }, isOperator);
  const openRequests = useOpenContactRequestCount(isOperator);
  const toAnonymize = useToAnonymizeCount(roles.includes('ADMIN'));
  const counts: Record<ShortcutCount, number | undefined> = {
    toTake: toTake.data?.length,
    openContactRequests: openRequests.data,
    toAnonymize: toAnonymize.data,
  };
  const groups = shortcutsFor(roles, coordinator, tutoring);
  if (groups.length === 0) return null;
  const grouped = groups.length > 1;

  return (
    <section aria-labelledby={headingId} className="space-y-4">
      <h2 id={headingId} className="text-lg font-semibold text-primary">
        {t('home.heading')}
      </h2>
      {groups.map((g) => (
        <div key={g.role} className="space-y-3">
          {grouped && <h3 className="font-semibold">{t(`roles.${g.role}`)}</h3>}
          <ul className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
            {g.main.map((s) => (
              <li key={s.to}>
                <ShortcutCard shortcut={s} count={s.count ? counts[s.count] : undefined} />
              </li>
            ))}
          </ul>
          {g.more.length > 0 && (
            <ul
              aria-label={grouped ? t('home.moreOf', { role: t(`roles.${g.role}`) }) : t('home.more')}
              className="flex flex-wrap gap-x-6"
            >
              {g.more.map((s) => {
                const Icon = s.icon;
                return (
                  <li key={s.to}>
                    <Link
                      to={s.to}
                      className={`inline-flex min-h-11 items-center gap-2 rounded-md font-medium text-primary underline underline-offset-4 ${focusRing}`}
                    >
                      <Icon aria-hidden="true" className="size-4" />
                      {t(`home.shortcuts.${s.label}`)}
                    </Link>
                  </li>
                );
              })}
            </ul>
          )}
        </div>
      ))}
    </section>
  );
};
