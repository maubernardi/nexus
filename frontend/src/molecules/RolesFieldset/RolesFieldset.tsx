import { type Ref } from 'react';
import { CircleAlert } from 'lucide-react';
import { useTranslation } from 'react-i18next';

import { Checkbox } from '@/components/ui/checkbox';
import type { Role } from '@/config/auth/types';
import { ROLES, sortRoles } from '@/lib/roles';
import { cn } from '@/lib/utils';

type RolesFieldsetProps = {
  /** Id della prima casella: il riepilogo degli errori ci porta il focus. */
  id: string;
  legend: string;
  value: readonly Role[];
  onChange: (roles: Role[]) => void;
  hint?: string;
  error?: string;
  /** Ruoli che non si possono cambiare, con il motivo scritto accanto alla casella. */
  locked?: Partial<Record<Role, string>>;
  className?: string;
  ref?: Ref<HTMLInputElement>;
};

/**
 * Ruoli di un utente (US-117): una casella per ruolo, almeno uno. Gruppo con legenda, aiuto ed errore collegati
 * (WCAG 1.3.1, 3.3.1, 3.3.2); un ruolo bloccato resta spuntato, con il motivo.
 */
export const RolesFieldset = ({
  id,
  legend,
  value,
  onChange,
  hint,
  error,
  locked = {},
  className,
  ref,
}: RolesFieldsetProps) => {
  const { t } = useTranslation();
  const hintId = hint ? `${id}-hint` : undefined;
  const errorId = error ? `${id}-error` : undefined;
  const describedBy = [hintId, errorId].filter(Boolean).join(' ') || undefined;

  return (
    <fieldset aria-describedby={describedBy} className={cn('space-y-2', className)}>
      <legend className="mb-1 text-sm font-medium">
        {legend}
        {/* spazio come nodo a sé: «Ruoli (obbligatorio)» e non «Ruoli(obbligatorio)» */}{' '}
        <span className="font-normal text-muted-foreground">({t('form.required')})</span>
      </legend>
      {hint && (
        <p id={hintId} className="text-sm text-muted-foreground">
          {hint}
        </p>
      )}
      <div className="flex flex-col gap-x-6 sm:flex-row sm:flex-wrap">
        {ROLES.map((role, i) => {
          const inputId = i === 0 ? id : `${id}-${role}`;
          const reason = locked[role];
          return (
            <div key={role} className="space-y-1">
              <label htmlFor={inputId} className="flex min-h-11 items-center gap-3">
                <Checkbox
                  id={inputId}
                  ref={i === 0 ? ref : undefined}
                  checked={value.includes(role)}
                  disabled={reason !== undefined}
                  aria-invalid={Boolean(error)}
                  aria-describedby={reason ? `${inputId}-locked` : undefined}
                  onChange={(e) =>
                    onChange(sortRoles(e.target.checked ? [...value, role] : value.filter((r) => r !== role)))
                  }
                />
                <span>{t(`roles.${role}`)}</span>
              </label>
              {reason && (
                <p id={`${inputId}-locked`} className="max-w-xs text-sm text-muted-foreground">
                  {reason}
                </p>
              )}
            </div>
          );
        })}
      </div>
      {error && (
        <p id={errorId} className="flex items-start gap-1.5 text-sm font-medium text-destructive">
          <CircleAlert aria-hidden="true" className="mt-0.5 size-4 shrink-0" />
          {error}
        </p>
      )}
    </fieldset>
  );
};
