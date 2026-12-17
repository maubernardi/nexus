package it.nexus.services;

import java.util.IllformedLocaleException;
import java.util.Locale;

import it.nexus.domain.enumeration.EducationLevel;

/** Nomi italiani dei dati dell'anagrafica nei file che NEXUS genera: documenti del tirocinio (US-1004) e report (US-1412). */
public final class ItalianNames {

    private ItalianNames() {
    }

    /** Il Paese dal codice ISO 3166-1 alpha-2 dell'anagrafica, in italiano: «IT» → «Italia». */
    public static String country(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        try {
            String name = new Locale.Builder().setRegion(code.strip()).build().getDisplayCountry(Locale.ITALIAN);
            return name.isBlank() ? code : name;
        } catch (IllformedLocaleException e) {
            return code;
        }
    }

    /** Il titolo di studio come nell'anagrafica del beneficiario. */
    public static String education(EducationLevel level) {
        return level == null ? null : switch (level) {
            case NESSUN_TITOLO -> "Nessun titolo";
            case LICENZA_ELEMENTARE -> "Licenza elementare";
            case LICENZA_MEDIA -> "Licenza media";
            case QUALIFICA_PROFESSIONALE -> "Qualifica professionale";
            case DIPLOMA -> "Diploma di scuola superiore";
            case ITS -> "Diploma ITS";
            case LAUREA_TRIENNALE -> "Laurea triennale";
            case LAUREA_MAGISTRALE -> "Laurea magistrale";
            case DOTTORATO -> "Dottorato";
        };
    }
}
