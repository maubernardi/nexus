import { screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import { ReferralMissingNotice } from '@/molecules/ReferralMissingNotice/ReferralMissingNotice';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

describe('<ReferralMissingNotice>', () => {
  it('elenca i dati mancanti e porta alla modifica della scheda (US-209)', async () => {
    renderWithProviders(
      <main>
        <ReferralMissingNotice id="missing" beneficiaryId="b1" missing={['residenceZone', 'transportMode']} />
      </main>,
    );

    expect(screen.getByRole('status')).toHaveTextContent(
      'Mancano: zona di residenza, mezzo di trasporto abituale.',
    );
    expect(
      screen.getByRole('link', { name: 'Completa i dati nella scheda del beneficiario' }),
    ).toHaveAttribute('href', '/beneficiari/b1/modifica');
    await expectNoAxeViolations();
  });

  it('senza dati mancanti la regione resta vuota', () => {
    renderWithProviders(<ReferralMissingNotice id="missing" beneficiaryId="b1" missing={[]} />);
    expect(screen.getByRole('status')).toBeEmptyDOMElement();
  });

  it('senza beneficiario scelto la regione resta vuota', () => {
    renderWithProviders(<ReferralMissingNotice id="missing" missing={['transportMode']} />);
    expect(screen.getByRole('status')).toBeEmptyDOMElement();
  });
});
