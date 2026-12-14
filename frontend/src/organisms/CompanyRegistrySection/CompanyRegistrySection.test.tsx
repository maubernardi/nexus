import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';

import type { CompanyRegistry } from '@/config/api/companyApi';
import { CompanyRegistrySection } from '@/organisms/CompanyRegistrySection/CompanyRegistrySection';
import { expectNoAxeViolations } from '@/tests/axe';
import { renderWithProviders } from '@/tests/renderWithProviders';

const registry: CompanyRegistry = {
  vatCode: '01234567890',
  name: 'BAR SPORT 2 S.N.C.',
  town: 'SESTO FIORENTINO',
  cancelled: false,
  outcome: 'PROPOSED',
};

describe('<CompanyRegistrySection>', () => {
  it('nome, partita IVA, comune e fonte della società proposta, con le due scelte (US-516)', async () => {
    const onAccept = vi.fn();
    const onReject = vi.fn();
    const { container } = renderWithProviders(
      <CompanyRegistrySection registry={registry} onAccept={onAccept} onReject={onReject} />,
    );

    expect(screen.getByRole('heading', { level: 2, name: 'Partita IVA dal Registro Imprese' })).toBeVisible();
    expect(screen.getByText('BAR SPORT 2 S.N.C.')).toBeVisible();
    expect(screen.getByText('01234567890')).toBeVisible();
    expect(screen.getByText('SESTO FIORENTINO')).toBeVisible();
    expect(screen.getByText('Fonte: Registro Imprese, dati ad elevato valore (CC BY 4.0)')).toBeVisible();
    expect(screen.queryByText('Cancellata nel Registro Imprese')).not.toBeInTheDocument();

    await userEvent.click(screen.getByRole('button', { name: 'Usa questa partita IVA' }));
    expect(onAccept).toHaveBeenCalledOnce();
    await userEvent.click(screen.getByRole('button', { name: 'Non è lei' }));
    expect(onReject).toHaveBeenCalledOnce();
    await expectNoAxeViolations(container);
  });

  it('società cancellata: scritto, non solo colorato', async () => {
    const { container } = renderWithProviders(
      <CompanyRegistrySection
        registry={{ ...registry, cancelled: true }}
        onAccept={vi.fn()}
        onReject={vi.fn()}
      />,
    );
    expect(screen.getByText('Cancellata nel Registro Imprese')).toBeVisible();
    await expectNoAxeViolations(container);
  });

  it('scelta in corso: i pulsanti aspettano', () => {
    renderWithProviders(
      <CompanyRegistrySection registry={registry} onAccept={vi.fn()} onReject={vi.fn()} pending />,
    );
    expect(screen.getByRole('button', { name: 'Usa questa partita IVA' })).toBeDisabled();
    expect(screen.getByRole('button', { name: 'Non è lei' })).toBeDisabled();
  });
});
