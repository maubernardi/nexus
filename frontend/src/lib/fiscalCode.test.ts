import { describe, expect, it } from 'vitest';

import { isValidFiscalCode, normalizeFiscalCode } from '@/lib/fiscalCode';

describe('fiscalCode', () => {
  it('valido: struttura e carattere di controllo, anche in minuscolo e con spazi', () => {
    expect(isValidFiscalCode('RSSMRA85T10A562S')).toBe(true);
    expect(isValidFiscalCode(' rssmra85t10a562s ')).toBe(true);
    // omocodia: le cifre sostituite da lettere
    expect(isValidFiscalCode('RSSMRA85T10A56NH')).toBe(true);
  });

  it('non valido: carattere di controllo, lunghezza o struttura sbagliati', () => {
    expect(isValidFiscalCode('RSSMRA85T10A562T')).toBe(false);
    expect(isValidFiscalCode('RSSMRA85T10A562')).toBe(false);
    expect(isValidFiscalCode('12345678901')).toBe(false);
    expect(isValidFiscalCode('')).toBe(false);
  });

  it('normalizza come il server', () => {
    expect(normalizeFiscalCode(' rssmra 85t10a562s ')).toBe('RSSMRA85T10A562S');
  });
});
