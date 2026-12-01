package it.nexus.support;

import java.util.concurrent.atomic.AtomicInteger;

import it.nexus.validation.FiscalCodes;

/**
 * Codici fiscali FITTIZI ma validi per i test (US-207): struttura ufficiale e carattere di controllo giusto, uno diverso a
 * ogni chiamata, perché due beneficiari non possono avere lo stesso codice.
 */
public final class TestFiscalCodes {

    private static final int[] ODD = {1, 0, 5, 7, 9, 13, 15, 17, 19, 21, 2, 4, 18, 20, 11, 3, 6, 8, 12, 14, 16, 10,
            22, 25, 24, 23};
    private static final AtomicInteger NEXT = new AtomicInteger();

    private TestFiscalCodes() {
    }

    /** Un codice nuovo: comune fittizio Z + tre cifre che cambiano a ogni chiamata. */
    public static String next() {
        String code = withControl("TSTBNF80A01Z%03d".formatted(NEXT.incrementAndGet() % 1000));
        if (!FiscalCodes.isValid(code)) {
            throw new IllegalStateException("Codice di prova non valido: " + code);
        }
        return code;
    }

    /** I primi 15 caratteri più il carattere di controllo. */
    public static String withControl(String first15) {
        int sum = 0;
        for (int i = 0; i < 15; i++) {
            char c = first15.charAt(i);
            int index = Character.isDigit(c) ? c - '0' : c - 'A';
            sum += i % 2 == 0 ? ODD[index] : index;
        }
        return first15 + (char) ('A' + sum % 26);
    }
}
