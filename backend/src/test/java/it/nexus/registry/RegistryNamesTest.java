package it.nexus.registry;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Nomi confrontabili tra NEXUS e il Registro Imprese (US-516). */
class RegistryNamesTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
        "Rossi Costruzioni S.r.l.|ROSSI COSTRUZIONI",
        "ROSSI COSTRUZIONI SOCIETA' A RESPONSABILITA' LIMITATA|ROSSI COSTRUZIONI",
        "ROSSI COSTRUZIONI SOCIETA' A RESPONSABILITA' LIMITATA SEMPLIFICATA|ROSSI COSTRUZIONI",
        "Caffè Città s.n.c. di Neri & C.|CAFFE CITTA DI NERI C",
        "LA NUOVA SOCIETA' COOPERATIVA SOCIALE ONLUS|LA NUOVA",
        "Bianchi S.a.s. in liquidazione|BIANCHI",
        "Verdi SRL unipersonale|VERDI",
        "S.R.L.|''",
        "  |''",
    })
    void nome(String value, String expected) {
        assertThat(RegistryNames.name(value)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
        "Sesto Fiorentino|SESTO FIORENTINO",
        "Sant'Andrea|SANT ANDREA",
        "CASTELFRANCO PIANDISCO'|CASTELFRANCO PIANDISCO",
        "Castelfranco Piandiscò|CASTELFRANCO PIANDISCO",
    })
    void comune(String value, String expected) {
        assertThat(RegistryNames.town(value)).isEqualTo(expected);
    }
}
