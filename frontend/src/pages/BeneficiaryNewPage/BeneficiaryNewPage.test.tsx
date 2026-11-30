import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import type { Beneficiary } from '@/config/api/beneficiaryApi';
import { BeneficiaryNewPage } from '@/pages/BeneficiaryNewPage/BeneficiaryNewPage';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

// il modulo ha i suoi test: qui conta l'esito dopo la registrazione
vi.mock('@/organisms/BeneficiaryForm/BeneficiaryForm', () => ({
  BeneficiaryForm: ({ onSuccess }: { onSuccess: (b: Beneficiary) => void }) => (
    <button
      type="button"
      onClick={() => onSuccess({ id: 'B1', firstName: 'Anna', lastName: 'Verdi' } as Beneficiary)}
    >
      Registra (finto)
    </button>
  ),
}));

describe('<BeneficiaryNewPage>', () => {
  it('dopo la registrazione: «Inserisci segnalazione» porta al modulo con il beneficiario (PO, 30/11)', async () => {
    const user = userEvent.setup();
    renderWithProviders(
      <main>
        <BeneficiaryNewPage />
      </main>,
    );
    await user.click(screen.getByRole('button', { name: 'Registra (finto)' }));

    const heading = await screen.findByRole('heading', { name: 'Beneficiario registrato' });
    await waitFor(() => expect(heading).toHaveFocus());
    expect(screen.getByRole('link', { name: 'Inserisci segnalazione' })).toHaveAttribute(
      'href',
      '/segnalazioni/nuova?beneficiario=B1',
    );
    expect(screen.queryByText('Segnala questo beneficiario')).not.toBeInTheDocument();
    await expectNoAxeViolations();
  });
});
