package it.nexus.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import it.nexus.domain.Beneficiary;
import it.nexus.web.errors.FieldValidationException;

/**
 * Dati del beneficiario che servono per inserire la segnalazione, normale o dalla bacheca (US-209, PO 13/12): la zona
 * di residenza e il mezzo di trasporto abituale, che il Call Center usa per cercare la mansione. Patente, veicolo
 * proprio e L. 68/99 restano facoltativi. Le stesse regole per il controllo e per l'elenco del Tutor.
 */
public final class ReferralDataRules {

    public static final String FIELD = "beneficiaryId";

    /** Come chiamare i dati mancanti nel messaggio d'errore. */
    private static final Map<String, String> LABELS = Map.of(
            "residenceZone", "la zona di residenza",
            "transportMode", "il mezzo di trasporto abituale");

    private ReferralDataRules() {
    }

    /** I dati che mancano, nell'ordine della scheda; vuoto se c'è tutto. */
    public static List<String> missing(Beneficiary beneficiary) {
        List<String> missing = new ArrayList<>();
        if (beneficiary.getResidenceZone() == null) {
            missing.add("residenceZone");
        }
        if (beneficiary.getTransportMode() == null) {
            missing.add("transportMode");
        }
        return missing;
    }

    /** Rifiuta la segnalazione se mancano dati, con l'elenco sul campo del beneficiario. */
    public static void requireComplete(Beneficiary beneficiary) {
        List<String> missing = missing(beneficiary);
        if (!missing.isEmpty()) {
            throw new FieldValidationException(FIELD, "Per inserire la segnalazione completa nella scheda del "
                    + "beneficiario: " + missing.stream().map(LABELS::get).collect(Collectors.joining(", ")));
        }
    }
}
