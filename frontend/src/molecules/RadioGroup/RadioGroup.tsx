import { type Ref } from 'react';
import { CircleAlert } from 'lucide-react';

import { cn } from '@/lib/utils';

type RadioOption = { value: string; label: string };

type RadioGroupProps = {
  /** Id del gruppo: il riepilogo degli errori ci porta il focus. */
  id: string;
  legend: string;
  name: string;
  options: readonly RadioOption[];
  value: string;
  onChange: (value: string) => void;
  onBlur?: () => void;
  hint?: string;
  error?: string;
  className?: string;
  ref?: Ref<HTMLFieldSetElement>;
};

/**
 * Scelta singola come fieldset/legend con i pulsanti di opzione nativi: il gruppo si annuncia con il suo titolo e le
 * frecce passano da un'opzione all'altra. Serve per i dati facoltativi con «Non indicato» (US-208).
 */
export const RadioGroup = ({
  id,
  legend,
  name,
  options,
  value,
  onChange,
  onBlur,
  hint,
  error,
  className,
  ref,
}: RadioGroupProps) => {
  const hintId = hint ? `${id}-hint` : undefined;
  const errorId = error ? `${id}-error` : undefined;
  const describedBy = [hintId, errorId].filter(Boolean).join(' ') || undefined;

  return (
    <fieldset
      id={id}
      ref={ref}
      tabIndex={-1}
      aria-describedby={describedBy}
      className={cn('space-y-2', className)}
    >
      <legend className="text-sm font-medium">{legend}</legend>
      {hint && (
        <p id={hintId} className="text-sm text-muted-foreground">
          {hint}
        </p>
      )}
      <div className="flex flex-wrap gap-x-6">
        {options.map((option) => (
          <label key={option.value} className="flex min-h-11 items-center gap-3">
            <input
              type="radio"
              name={name}
              value={option.value}
              checked={value === option.value}
              onChange={() => onChange(option.value)}
              onBlur={onBlur}
              className="size-5 accent-primary"
            />
            <span>{option.label}</span>
          </label>
        ))}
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
