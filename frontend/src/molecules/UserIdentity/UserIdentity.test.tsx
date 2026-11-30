import { screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import { UserIdentity } from '@/molecules/UserIdentity/UserIdentity';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

describe('<UserIdentity>', () => {
  it('nome e ruolo', async () => {
    // nell'app sta nell'intestazione: qui dentro un landmark come lì
    renderWithProviders(
      <header>
        <UserIdentity
          user={{ id: 'u', username: 'tutor1', firstName: 'Tutor', lastName: 'Uno', roles: ['TUTOR'] }}
        />
      </header>,
    );
    expect(screen.getByText('Tutor Uno')).toBeInTheDocument();
    expect(screen.getByText('Tutor territoriale')).toBeInTheDocument();
    await expectNoAxeViolations();
  });

  it('più ruoli insieme, nell’ordine fisso (US-117)', () => {
    renderWithProviders(
      <UserIdentity
        user={{ id: 'u', username: 'x', firstName: 'Anna', lastName: 'Verdi', roles: ['ADMIN', 'TUTOR'] }}
        linkToProfile
      />,
    );
    const link = screen.getByRole('link');
    expect(link).toHaveTextContent('Ruoli: Tutor · Amministratore');
  });
});
