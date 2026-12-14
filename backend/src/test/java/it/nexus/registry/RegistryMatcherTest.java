package it.nexus.registry;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import it.nexus.domain.RegistrySociety;
import it.nexus.registry.RegistryMatcher.Candidate;
import it.nexus.registry.RegistryMatcher.Exact;
import it.nexus.registry.RegistryMatcher.Match;
import it.nexus.registry.RegistryMatcher.None;
import it.nexus.registry.RegistryMatcher.Proposal;

/** Gli scenari dell'abbinamento della spec registry-import (US-516), con società inventate. */
class RegistryMatcherTest {

    private static RegistrySociety registered(String vat, String name, String town) {
        return new RegistrySociety(vat, name, town, false);
    }

    private static RegistrySociety cancelled(String vat, String name, String town) {
        return new RegistrySociety(vat, name, town, true);
    }

    private static Match match(List<RegistrySociety> societies, Candidate company) {
        return new RegistryMatcher(societies, Set.of()).match(List.of(company)).matches().get(company.id());
    }

    @Test
    void stessoNomeConLaFormaGiuridicaPerEsteso() {
        RegistrySociety society = registered("01234567890",
                "ROSSI COSTRUZIONI SOCIETA' A RESPONSABILITA' LIMITATA", "FIRENZE");
        assertThat(match(List.of(society), new Candidate(1, "Rossi Costruzioni S.r.l.", "Firenze")))
                .isEqualTo(new Exact(society));
    }

    @Test
    void societaCancellataTrascritta() {
        RegistrySociety society = cancelled("01234567890", "ROSSI SNC", "FIRENZE");
        assertThat(match(List.of(society), new Candidate(1, "Rossi s.n.c.", "Firenze")))
                .isEqualTo(new Exact(society));
    }

    @Test
    void dueAziendePerLaStessaSocieta_proposta() {
        RegistrySociety society = registered("01234567890", "ROSSI SRL", "FIRENZE");
        RegistryMatcher.Result result = new RegistryMatcher(List.of(society), Set.of()).match(List.of(
                new Candidate(1, "Rossi Srl", "Firenze"), new Candidate(2, "ROSSI", "Firenze")));
        assertThat(result.matches()).containsEntry(1L, new Proposal(society, true))
                .containsEntry(2L, new Proposal(society, true));
    }

    @Test
    void partitaIvaGiaDiUnAltraAzienda() {
        RegistrySociety society = registered("01234567890", "ROSSI SRL", "FIRENZE");
        RegistryMatcher.Result result = new RegistryMatcher(List.of(society), Set.of("01234567890"))
                .match(List.of(new Candidate(1, "Rossi", "Firenze")));
        assertThat(result.matches()).containsEntry(1L, new None());
        assertThat(result.exactWithTakenVat()).isEqualTo(1);
    }

    @Test
    void duePiuSocietaConLoStessoNomeNelComune_proposta() {
        RegistrySociety active = registered("01234567890", "BAR SPORT SNC", "PRATO");
        RegistrySociety closed = cancelled("09876543210", "BAR SPORT SAS", "PRATO");
        // nessun abbinamento esatto; a pari merito vince l'unica registrata
        assertThat(match(List.of(active, closed), new Candidate(1, "Bar Sport", "Prato")))
                .isEqualTo(new Proposal(active, true));
    }

    @Test
    void unaParolaInPiu() {
        RegistrySociety society = registered("01234567890", "BAR SPORT 2 S.N.C.", "PRATO");
        assertThat(match(List.of(society), new Candidate(1, "Bar Sport", "Prato")))
                .isEqualTo(new Proposal(society, true));
    }

    @Test
    void troppoDiversa() {
        // «BAR» e «BAR DEL CORSO»: 2·1/(1+3) = 0,5
        assertThat(match(List.of(registered("01234567890", "BAR DEL CORSO SRL", "PRATO")),
                new Candidate(1, "Bar", "Prato"))).isEqualTo(new None());
    }

    @Test
    void pariMeritoSenzaUnaSolaRegistrata() {
        assertThat(match(List.of(registered("01234567890", "BAR SPORT 1 SNC", "PRATO"),
                registered("09876543210", "BAR SPORT 2 SNC", "PRATO")), new Candidate(1, "Bar Sport", "Prato")))
                .isEqualTo(new None());
    }

    @Test
    void stessoNomeInUnAltroComune() {
        RegistrySociety society = registered("01234567890", "TRATTORIA DA GINO S.R.L.", "SESTO FIORENTINO");
        assertThat(match(List.of(society, registered("09876543210", "PIZZERIA DA GINO SRL", "FIRENZE")),
                new Candidate(1, "Trattoria Da Gino", "Firenze"))).isEqualTo(new Proposal(society, false));
    }

    @Test
    void senzaComune() {
        RegistrySociety society = registered("01234567890", "TRATTORIA DA GINO S.R.L.", "SESTO FIORENTINO");
        assertThat(match(List.of(society), new Candidate(1, "Trattoria Da Gino", null)))
                .isEqualTo(new Proposal(society, false));
    }

    @Test
    void stessoNomeInPiuComuni() {
        assertThat(match(List.of(registered("01234567890", "TRATTORIA DA GINO SRL", "SESTO FIORENTINO"),
                registered("09876543210", "TRATTORIA DA GINO SNC", "PRATO")),
                new Candidate(1, "Trattoria Da Gino", "Firenze"))).isEqualTo(new None());
    }

    @Test
    void laPartitaIvaTrascrittaNonSiProponeAUnAltraAzienda() {
        // «ROSSI» la riceve in modo esatto; «Rossi 2» non la deve avere come proposta (seconda importazione uguale)
        RegistrySociety society = registered("01234567890", "ROSSI SRL", "FIRENZE");
        RegistryMatcher.Result result = new RegistryMatcher(List.of(society), Set.of()).match(List.of(
                new Candidate(1, "Rossi", "Firenze"), new Candidate(2, "Rossi Mario", "Firenze")));
        assertThat(result.matches()).containsEntry(1L, new Exact(society)).containsEntry(2L, new None());
    }

    @Test
    void parolaRipetutaNelNome() {
        RegistrySociety society = registered("01234567890", "BAR BAR SRL", "FIRENZE");
        assertThat(match(List.of(society), new Candidate(1, "Bar Bar Bar", "Firenze")))
                .isEqualTo(new Proposal(society, true));
    }
}
