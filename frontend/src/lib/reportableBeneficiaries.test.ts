import { describe, expect, it } from 'vitest';

import type { BeneficiarySummary } from '@/config/api/beneficiaryApi';
import { beneficiaryOption, isReportable, referralMissing } from '@/lib/reportableBeneficiaries';

const inCharge: BeneficiarySummary = {
  id: 'b1',
  firstName: 'Mario',
  lastName: 'Rossi',
  birthYear: 1995,
  inChargeProject: { id: 'p1', code: 'GOL', name: 'GOL' },
};

describe('reportableBeneficiaries', () => {
  it('con dati da completare si sceglie e l’opzione lo dice (US-209)', () => {
    const missing: BeneficiarySummary = { ...inCharge, referralMissing: ['transportMode'] };

    expect(isReportable(missing)).toBe(true);
    expect(referralMissing(missing)).toEqual(['transportMode']);
    expect(beneficiaryOption(missing)[0]).toBe('ticket.beneficiaryOptionMissing');
    expect(beneficiaryOption(inCharge)[0]).toBe('ticket.beneficiaryOption');
  });

  it('il motivo per cui non si sceglie prevale sui dati da completare', () => {
    expect(
      beneficiaryOption({ ...inCharge, openTicketNumber: 7, referralMissing: ['residenceZone'] })[0],
    ).toBe('ticket.beneficiaryOptionOpen');
  });

  it('i dati che il modulo non sa nominare non si elencano', () => {
    const unknown = { ...inCharge, referralMissing: ['futureItem'] } as unknown as BeneficiarySummary;
    expect(referralMissing(unknown)).toEqual([]);
    expect(referralMissing(undefined)).toEqual([]);
  });
});
