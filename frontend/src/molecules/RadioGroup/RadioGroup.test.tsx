import { useState } from 'react';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it } from 'vitest';

import { RadioGroup } from '@/molecules/RadioGroup/RadioGroup';
import { expectNoAxeViolations } from '@/tests/axe';

const OPTIONS = [
  { value: 'true', label: 'Sì' },
  { value: 'false', label: 'No' },
  { value: '', label: 'Non indicato' },
];

const Harness = ({ error }: { error?: string }) => {
  const [value, setValue] = useState('');
  return (
    <main>
      <RadioGroup
        id="vehicle"
        legend="Dispone di un veicolo proprio"
        name="vehicle"
        hint="Facoltativo"
        options={OPTIONS}
        value={value}
        onChange={setValue}
        error={error}
      />
    </main>
  );
};

describe('RadioGroup', () => {
  it('annuncia il gruppo con il titolo e sceglie una sola opzione', async () => {
    const user = userEvent.setup();
    render(<Harness />);

    const group = screen.getByRole('group', { name: 'Dispone di un veicolo proprio' });
    expect(group).toHaveAccessibleDescription('Facoltativo');
    expect(screen.getByRole('radio', { name: 'Non indicato' })).toBeChecked();

    await user.click(screen.getByRole('radio', { name: 'Sì' }));
    expect(screen.getByRole('radio', { name: 'Sì' })).toBeChecked();
    expect(screen.getByRole('radio', { name: 'Non indicato' })).not.toBeChecked();
    await expectNoAxeViolations();
  });

  it('collega l’errore al gruppo', async () => {
    render(<Harness error="Scegli almeno un tipo di patente" />);

    expect(screen.getByRole('group', { name: 'Dispone di un veicolo proprio' })).toHaveAccessibleDescription(
      'Facoltativo Scegli almeno un tipo di patente',
    );
    await expectNoAxeViolations();
  });
});
