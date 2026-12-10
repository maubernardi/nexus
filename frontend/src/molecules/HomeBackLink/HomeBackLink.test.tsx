import { screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import { HomeBackLink } from '@/molecules/HomeBackLink/HomeBackLink';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

describe('<HomeBackLink>', () => {
  it('porta alla Home', async () => {
    renderWithProviders(
      <main>
        <h1>Sezione</h1>
        <HomeBackLink />
      </main>,
    );

    expect(screen.getByRole('link', { name: 'Torna alla Home' })).toHaveAttribute('href', '/');
    await expectNoAxeViolations();
  });
});
