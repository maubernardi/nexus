package it.nexus.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import it.nexus.domain.Beneficiary;
import it.nexus.domain.TestEntities;
import it.nexus.domain.Zone;
import it.nexus.domain.enumeration.TransportMode;
import it.nexus.web.errors.FieldValidationException;

/** Dati del beneficiario per la segnalazione (US-209, PO 13/12). */
class ReferralDataRulesTest {

    @Test
    void senzaZonaEMezzo_mancanoEntrambiNellOrdineDellaScheda() {
        Beneficiary beneficiary = TestEntities.beneficiary(null, null);
        beneficiary.setTransportMode(null);

        assertThat(ReferralDataRules.missing(beneficiary)).containsExactly("residenceZone", "transportMode");
    }

    @Test
    void conZonaEMezzo_nonMancaNulla_ancheSenzaPatenteVeicoloEL68() {
        Beneficiary beneficiary = TestEntities.beneficiary(null, new Zone("FI", "Firenze"));
        beneficiary.clearDrivingLicense();
        beneficiary.setHasVehicle(null);
        beneficiary.setHasLaw68(null);
        beneficiary.setTransportMode(TransportMode.BICICLETTA);

        assertThat(ReferralDataRules.missing(beneficiary)).isEmpty();
        ReferralDataRules.requireComplete(beneficiary);
    }

    @Test
    void datoMancante_erroreSulBeneficiarioConLElenco() {
        Beneficiary beneficiary = TestEntities.beneficiary(null, new Zone("FI", "Firenze"));
        beneficiary.setTransportMode(null);

        assertThatThrownBy(() -> ReferralDataRules.requireComplete(beneficiary))
                .isInstanceOfSatisfying(FieldValidationException.class, e -> {
                    assertThat(e.getField()).isEqualTo("beneficiaryId");
                    assertThat(e.getMessage()).isEqualTo("Per inserire la segnalazione completa nella scheda del "
                            + "beneficiario: il mezzo di trasporto abituale");
                });
    }
}
