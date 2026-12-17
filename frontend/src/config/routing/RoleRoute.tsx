import type { Role } from '@/config/auth/types';
import { useCurrentUser } from '@/config/hooks/useCurrentUser';
import { ForbiddenPage } from '@/pages/ForbiddenPage/ForbiddenPage';

type RoleRouteProps = {
  roles: readonly Role[];
  /** Anche a chi coordina almeno un progetto (US-112), qualunque siano i ruoli indicati. */
  orCoordinator?: boolean;
  children: React.ReactNode;
};

/** Mostra la pagina solo ai ruoli indicati (la sicurezza vera resta nelle API: qui si evita solo un'interfaccia inutilizzabile). */
export const RoleRoute = ({ roles, orCoordinator = false, children }: RoleRouteProps) => {
  const { data: user } = useCurrentUser();
  const allowed =
    (user?.roles.some((r) => roles.includes(r)) ?? false) || (orCoordinator && Boolean(user?.coordinator));
  return allowed ? children : <ForbiddenPage />;
};
