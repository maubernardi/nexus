/** Struttura del codice fiscale di persona fisica, anche con omocodia (le cifre sostituite da L M N P Q R S T U V). */
const STRUCTURE = /^[A-Z]{6}[0-9LMNPQRSTUV]{2}[ABCDEHLMPRST][0-9LMNPQRSTUV]{2}[A-Z][0-9LMNPQRSTUV]{3}[A-Z]$/;

/** Valori dei caratteri in posizione dispari (1ª, 3ª, …) per il carattere di controllo; cifre e lettere alla pari. */
const ODD = [1, 0, 5, 7, 9, 13, 15, 17, 19, 21, 2, 4, 18, 20, 11, 3, 6, 8, 12, 14, 16, 10, 22, 25, 24, 23];

const index = (c: string): number => (c >= '0' && c <= '9' ? c.charCodeAt(0) - 48 : c.charCodeAt(0) - 65);

/** Codice fiscale senza spazi e in maiuscolo, come lo salva il server (US-207). */
export const normalizeFiscalCode = (value: string): string => value.replace(/\s+/g, '').toUpperCase();

/**
 * Codice fiscale di persona fisica valido: struttura ufficiale e carattere di controllo (come `FiscalCodes` nel
 * backend). Maiuscole, minuscole e spazi indifferenti.
 */
export const isValidFiscalCode = (value: string): boolean => {
  const code = normalizeFiscalCode(value);
  if (!STRUCTURE.test(code)) return false;
  let sum = 0;
  for (let i = 0; i < 15; i++) {
    const n = index(code[i]);
    sum += i % 2 === 0 ? ODD[n] : n;
  }
  return code[15] === String.fromCharCode(65 + (sum % 26));
};
