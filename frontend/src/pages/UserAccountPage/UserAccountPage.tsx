import { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useNavigate, useParams } from 'react-router';

import { Button } from '@/components/ui/button';
import { apiError } from '@/config/api/errors';
import type { AdminUser, UserImpact } from '@/config/api/userAdminApi';
import type { Role } from '@/config/auth/types';
import { useChangeUserRoles, useSetUserActive, useUser, useUserImpact } from '@/config/hooks/useUsers';
import { useFocusAfterRender } from '@/hooks/useFocusAfterRender';
import { hasGlobalVisibility } from '@/lib/roles';
import type { UsersPageState } from '@/pages/UsersPage/UsersPage';
import { BackLink } from '@/molecules/BackLink/BackLink';
import { PageHeader } from '@/molecules/PageHeader/PageHeader';
import { RolesFieldset } from '@/molecules/RolesFieldset/RolesFieldset';

const link = 'font-medium text-primary underline underline-offset-4';
const section = 'space-y-3 rounded-xl border border-border bg-card p-4';

/**
 * Accesso e ruoli di un utente (US-105, US-117): l'ADMIN lo disattiva o lo riattiva e gli cambia i ruoli, in NEXUS e in
 * Keycloak. A un Tutor con segnalazioni aperte il ruolo Tutor si toglie solo dopo averle spostate (US-111); l'ADMIN non
 * si disattiva e non si toglie il ruolo di amministratore, ma può aggiungersi o togliersi gli altri.
 */
export const UserAccountPage = () => {
  const { t } = useTranslation();
  const { id = '' } = useParams();
  const user = useUser(id);
  const impact = useUserImpact(id);
  const failed = (user.isError && !user.data) || (impact.isError && !impact.data);

  return (
    <div className="space-y-6">
      <PageHeader back={<BackLink to="/utenti">{t('users.backToList')}</BackLink>}>
        {user.data
          ? t('users.account.heading', { name: `${user.data.firstName} ${user.data.lastName}` })
          : t('pages.userAccount.title')}
      </PageHeader>
      {failed ? (
        <div role="alert" className="space-y-3 rounded-md border-2 border-destructive bg-card p-4">
          <p className="font-medium text-destructive">{t('users.account.loadError')}</p>
          <Button
            variant="outline"
            onClick={() => {
              void user.refetch();
              void impact.refetch();
            }}
          >
            {t('common.retry')}
          </Button>
        </div>
      ) : !user.data || !impact.data ? (
        <p>{t('common.loading')}</p>
      ) : (
        <AccountForms user={user.data} impact={impact.data} />
      )}
    </div>
  );
};

type AccountFormsProps = { user: AdminUser; impact: UserImpact };

const AccountForms = ({ user, impact }: AccountFormsProps) => {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const setActive = useSetUserActive();
  const changeRoles = useChangeUserRoles();
  const [roles, setRoles] = useState<Role[]>(user.roles);
  const [rolesError, setRolesError] = useState<string | undefined>();
  const [error, setError] = useState<string | null>(null);
  const { ref: errorRef, requestFocus: focusError } = useFocusAfterRender<HTMLParagraphElement>();
  const rolesRef = useRef<HTMLInputElement>(null);
  const name = `${user.firstName} ${user.lastName}`;
  const busy = setActive.isPending || changeRoles.isPending;
  const self = impact.self;
  // un Tutor con segnalazioni aperte non si disattiva né perde il ruolo Tutor (decisione del PO, 06/11)
  const blocked = impact.openTickets > 0;
  const unchanged = roles.length === user.roles.length && roles.every((r) => user.roles.includes(r));
  const leavesQueue = hasGlobalVisibility(user.roles) && !hasGlobalVisibility(roles);
  const becomesTutor = roles.includes('TUTOR') && !user.roles.includes('TUTOR');
  const losesCoordination =
    !roles.includes('TUTOR') && user.roles.includes('TUTOR') && (user.coordinatedProjects ?? []).length > 0;
  // l'ADMIN non si toglie il ruolo di amministratore; il ruolo Tutor resta finché ci sono segnalazioni aperte
  const locked: Partial<Record<Role, string>> = {
    ...(self && user.roles.includes('ADMIN') ? { ADMIN: t('users.account.adminSelf') } : {}),
    ...(blocked && user.roles.includes('TUTOR')
      ? { TUTOR: t('users.account.tutorLocked', { count: impact.openTickets }) }
      : {}),
  };

  const done = (notice: string): void => {
    const state: UsersPageState = { notice };
    void navigate('/utenti', { state });
  };

  const fail = (e: unknown): void => {
    const body = apiError(e);
    setError(body && [400, 503].includes(body.status) && body.message ? body.message : t('users.error'));
    focusError();
  };

  const onToggle = async (): Promise<void> => {
    setError(null);
    try {
      await setActive.mutateAsync({ id: user.id, active: !user.active });
      done(t(user.active ? 'users.account.deactivated' : 'users.account.reactivated', { name }));
    } catch (e) {
      fail(e);
    }
  };

  const onRoles = async (): Promise<void> => {
    setError(null);
    if (roles.length === 0) {
      setRolesError(t('users.errors.roles'));
      rolesRef.current?.focus();
      return;
    }
    try {
      const saved = await changeRoles.mutateAsync({ id: user.id, roles });
      const list = saved.roles.map((r) => t(`roles.${r}`)).join(', ');
      done(
        self
          ? t('users.account.rolesChangedSelf', { roles: list })
          : t('users.account.rolesChanged', { name, roles: list }),
      );
    } catch (e) {
      fail(e);
    }
  };

  return (
    <>
      {error && (
        <p
          ref={errorRef}
          role="alert"
          tabIndex={-1}
          className="rounded-md border-2 border-destructive bg-card p-4 font-medium text-destructive"
        >
          {error}
        </p>
      )}
      {blocked && (
        <div className="space-y-2 rounded-md border-l-4 border-destructive bg-card p-4">
          <p className="font-medium">{t('users.account.blocked', { count: impact.openTickets })}</p>
          <Link to={`/utenti/${user.id}/segnalazioni`} className={link}>
            {t('users.account.toTickets')}
          </Link>
        </div>
      )}

      <section aria-labelledby="account-status" className={section}>
        <h2 id="account-status" className="text-lg font-semibold text-primary">
          {t('users.account.statusHeading')}
        </h2>
        {self ? (
          <p>{t('users.account.self')}</p>
        ) : (
          <>
            <p>
              {t(user.active ? 'users.account.isActive' : 'users.account.isInactive')}{' '}
              {t(user.active ? 'users.account.deactivateHint' : 'users.account.reactivateHint')}
            </p>
            {user.active && impact.ticketsInCharge > 0 && (
              <p className="font-medium">{t('users.account.inCharge', { count: impact.ticketsInCharge })}</p>
            )}
            {!(user.active && blocked) && (
              <Button
                type="button"
                variant={user.active ? 'destructive' : 'default'}
                disabled={busy}
                onClick={() => void onToggle()}
              >
                {t(user.active ? 'users.account.deactivate' : 'users.account.reactivate')}
              </Button>
            )}
          </>
        )}
      </section>

      <section aria-labelledby="account-roles" className={section}>
        <h2 id="account-roles" className="text-lg font-semibold text-primary">
          {t('users.account.rolesHeading')}
        </h2>
        <RolesFieldset
          id="account-roles-field"
          ref={rolesRef}
          legend={t('users.account.rolesLegend', { name })}
          hint={t(self ? 'users.account.rolesHintSelf' : 'users.account.rolesHint')}
          value={roles}
          onChange={(next) => {
            setRoles(next);
            setRolesError(undefined);
          }}
          error={rolesError}
          locked={locked}
        />
        {(leavesQueue && impact.ticketsInCharge > 0) || becomesTutor || losesCoordination ? (
          <ul className="list-disc space-y-1 pl-5 font-medium">
            {leavesQueue && impact.ticketsInCharge > 0 && (
              <li>{t('users.account.inCharge', { count: impact.ticketsInCharge })}</li>
            )}
            {becomesTutor && <li>{t('users.account.becomesTutor')}</li>}
            {losesCoordination && (
              <li>
                {t('users.account.losesCoordination', {
                  projects: (user.coordinatedProjects ?? []).map((p) => p.name).join(', '),
                })}
              </li>
            )}
          </ul>
        ) : null}
        <Button type="button" disabled={busy || unchanged} onClick={() => void onRoles()}>
          {t('users.account.saveRoles')}
        </Button>
      </section>
    </>
  );
};
