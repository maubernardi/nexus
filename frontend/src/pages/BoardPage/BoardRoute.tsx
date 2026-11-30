import { useTranslation } from 'react-i18next';
import { Link, useSearchParams } from 'react-router';

import { useCurrentUser } from '@/config/hooks/useCurrentUser';
import { hasGlobalVisibility } from '@/lib/roles';
import { cn } from '@/lib/utils';
import { BoardPage } from '@/pages/BoardPage/BoardPage';
import { TutorBoardPage } from '@/pages/TutorBoardPage/TutorBoardPage';

const TUTOR_VIEW = 'tutor';

/**
 * `/bacheca`: consultazione per il Tutor (US-901), gestione per Call Center e ADMIN (US-902). Chi è insieme Tutor e
 * Operatore (US-117) passa dall'una all'altra: gestisce gli annunci e candida i suoi beneficiari.
 */
export const BoardRoute = () => {
  const { t } = useTranslation();
  const { data: user } = useCurrentUser();
  const [searchParams] = useSearchParams();
  const roles = user?.roles ?? [];
  const manages = hasGlobalVisibility(roles);
  if (!manages) return <TutorBoardPage />;
  if (!roles.includes('TUTOR')) return <BoardPage />;

  const asTutor = searchParams.get('vista') === TUTOR_VIEW;
  const tab = (active: boolean): string =>
    cn(
      'inline-flex min-h-11 items-center rounded-md border px-4 font-medium underline-offset-4 hover:underline',
      active ? 'border-primary bg-primary text-primary-foreground' : 'border-border bg-card text-primary',
    );
  return (
    <div className="space-y-6">
      <nav aria-label={t('board.roleViews')}>
        <ul className="flex flex-wrap gap-2">
          <li>
            <Link to="/bacheca" aria-current={asTutor ? undefined : 'page'} className={tab(!asTutor)}>
              {t('board.viewManage')}
            </Link>
          </li>
          <li>
            <Link
              to={`/bacheca?vista=${TUTOR_VIEW}`}
              aria-current={asTutor ? 'page' : undefined}
              className={tab(asTutor)}
            >
              {t('board.viewTutor')}
            </Link>
          </li>
        </ul>
      </nav>
      {asTutor ? <TutorBoardPage /> : <BoardPage />}
    </div>
  );
};
