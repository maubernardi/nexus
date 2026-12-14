package it.nexus.registry;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Nomi confrontabili tra NEXUS e il Registro Imprese (US-516): senza accenti, maiuscole e punteggiatura, e senza la
 * forma giuridica, per esteso o abbreviata. «Rossi Costruzioni S.r.l.» e «ROSSI COSTRUZIONI SOCIETA' A RESPONSABILITA'
 * LIMITATA» diventano entrambi «ROSSI COSTRUZIONI». Le stesse regole della prova sui file veri del 14/12.
 */
final class RegistryNames {

    /** Forme giuridiche dopo la normalizzazione: prima le più lunghe, perché vince la prima che corrisponde. */
    private static final Pattern LEGAL_FORMS = Pattern.compile("\\b("
            + "SOCIETA A RESPONSABILITA LIMITATA( SEMPLIFICATA| CON UNICO SOCIO| A CAPITALE RIDOTTO)?"
            + "|SOCIETA IN NOME COLLETTIVO|SOCIETA IN ACCOMANDITA SEMPLICE|SOCIETA PER AZIONI"
            + "|SOCIETA COOPERATIVA( SOCIALE)?( A RESPONSABILITA LIMITATA)?|SOC COOP( SOC)?( A R L)?"
            + "|COOPERATIVA SOCIALE"
            + "|S R L S|S R L|SRLS|SRL|S N C|SNC|S A S|SAS|S P A|SPA|A R L|ARL|SCARL|S C A R L|SOC COOP|COOP|ONLUS"
            + "|UNIPERSONALE|IN LIQUIDAZIONE|LIQUIDAZIONE|IN BREVE"
            + ")\\b");
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern NOT_ASCII = Pattern.compile("[^\\x00-\\x7F]");
    private static final Pattern SEPARATORS = Pattern.compile("[^A-Z0-9]+");
    private static final Pattern SPACES = Pattern.compile("\\s+");

    private RegistryNames() {
    }

    /** Il nome per il confronto; vuoto se resta solo la forma giuridica. */
    static String name(String value) {
        return SPACES.matcher(LEGAL_FORMS.matcher(text(value)).replaceAll(" ")).replaceAll(" ").strip();
    }

    /** Il comune per il confronto: «Sant'Agata» e «SANT AGATA» sono uguali. */
    static String town(String value) {
        return text(value);
    }

    /** Senza accenti e caratteri non ASCII, in maiuscolo, con la punteggiatura ridotta a uno spazio. */
    private static String text(String value) {
        if (value == null) {
            return "";
        }
        String ascii = NOT_ASCII.matcher(MARKS.matcher(Normalizer.normalize(value, Normalizer.Form.NFKD))
                .replaceAll("")).replaceAll("");
        return SEPARATORS.matcher(ascii.toUpperCase(Locale.ROOT)).replaceAll(" ").strip();
    }
}
