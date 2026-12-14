package it.nexus.registry;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.nexus.domain.RegistrySociety;

/** Righe dei CSV del Registro Imprese (US-516), inventate con le forme dei file veri. */
class RegistryCsvReaderTest {

    private static final String HEADER = "Ragione sociale,Forma Giuridica,Codice Fiscale,Stato attivita',"
            + "Data di registrazione,Indirizzo della sede legale,Codice NACE,Data Aggiornamento,Data Erogazione";

    @TempDir Path dir;

    @Test
    void ragioneSocialeConLaVirgola() {
        RegistrySociety society = RegistryCsvReader.parse("ROSSI, BIANCHI E C. S.N.C.,SOCIETA' IN NOME COLLETTIVO,"
                + "01234567890,Cancellata,1998-03-02,VIA ROMA_1_FI_FIRENZE_50100,56.10.11,2026-12-01,2026-12-10");
        assertThat(society).isEqualTo(new RegistrySociety("01234567890", "ROSSI, BIANCHI E C. S.N.C.", "FIRENZE",
                true));
    }

    @Test
    void indirizzoConLaVirgolaEComuneDiPiuParole() {
        RegistrySociety society = RegistryCsvReader.parse("BAR SPORT 2 S.N.C.,SOCIETA' IN NOME COLLETTIVO,"
                + "09876543210,Registrata,2010-01-15,VIA DEI MILLE, 3_3_FI_SESTO FIORENTINO_50019,56.30.00,"
                + "2026-12-01,2026-12-10");
        assertThat(society).isEqualTo(new RegistrySociety("09876543210", "BAR SPORT 2 S.N.C.", "SESTO FIORENTINO",
                false));
    }

    @Test
    void nomeTraVirgolette() {
        RegistrySociety society = RegistryCsvReader.parse("\"IL GIGLIO, \"\"BAR\"\" S.R.L.\",SOCIETA' A RESPONSABILITA'"
                + " LIMITATA,11223344556,Registrata,2012-05-05,VIA NUOVA_2_PO_PRATO_59100,56.30.00,2026-12-01,"
                + "2026-12-10");
        assertThat(society.name()).isEqualTo("IL GIGLIO, \"BAR\" S.R.L.");
        assertThat(society.town()).isEqualTo("PRATO");
    }

    @Test
    void rigaSenzaCodiceFiscaleConLoStato() {
        assertThat(RegistryCsvReader.parse("ROSSI SRL,SRL,0123456789,Registrata,2010-01-01,VIA_1_FI_FIRENZE_50100,"
                + "56.10.11,2026-12-01,2026-12-10")).isNull();
        assertThat(RegistryCsvReader.parse("ROSSI SRL,SRL,01234567890,Sospesa,2010-01-01,VIA_1_FI_FIRENZE_50100,"
                + "56.10.11,2026-12-01,2026-12-10")).isNull();
    }

    @Test
    void rigaSenzaComune() {
        assertThat(RegistryCsvReader.parse("ROSSI SRL,SRL,01234567890,Registrata,2010-01-01,VIA ROMA 1,56.10.11,"
                + "2026-12-01,2026-12-10")).isNull();
    }

    @Test
    void cartellaConIConteggi() throws Exception {
        Files.writeString(dir.resolve("500-srl.csv"), HEADER + "\n"
                + "ROSSI SRL,SRL,01234567890,Registrata,2010-01-01,VIA ROMA_1_FI_FIRENZE_50100,56.10.11,2026-12-01,"
                + "2026-12-10\n"
                + "riga rotta\n\n", StandardCharsets.UTF_8);
        Files.writeString(dir.resolve("501-snc.CSV"), HEADER + "\n"
                + "BIANCHI SNC,SNC,09876543210,Cancellata,2010-01-01,VIA ROMA_1_PO_PRATO_59100,56.10.11,2026-12-01,"
                + "2026-12-10\n", StandardCharsets.UTF_8);
        Files.writeString(dir.resolve("leggimi.txt"), "non è un CSV", StandardCharsets.UTF_8);

        RegistryCsvReader.Result result = RegistryCsvReader.read(dir);

        assertThat(result.files()).isEqualTo(2);
        assertThat(result.rows()).isEqualTo(3);
        assertThat(result.unreadable()).isEqualTo(1);
        assertThat(result.societies()).extracting(RegistrySociety::vatCode)
                .containsExactly("01234567890", "09876543210");
    }
}
