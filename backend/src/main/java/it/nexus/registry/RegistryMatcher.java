package it.nexus.registry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import it.nexus.domain.RegistrySociety;

/**
 * Abbinamento tra le aziende senza partita IVA e le società del Registro Imprese (US-516), senza accessi al database.
 *
 * <ol>
 * <li><b>Esatto</b>: stesso nome e stesso comune, l'unica società così nel Registro, una partita IVA che nessun'altra
 * azienda ha e che nessun'altra azienda riceve nella stessa importazione. La partita IVA si trascrive.</li>
 * <li><b>Proposta nello stesso comune</b>: la società più simile, con il coefficiente di Dice sulle parole dei nomi
 * almeno {@value #MIN_SIMILARITY}; a pari merito l'unica non cancellata.</li>
 * <li><b>Proposta con lo stesso nome altrove</b> (PO, 14/12): l'unica società del Registro con quel nome, in un altro
 * comune o per un'azienda senza comune.</li>
 * </ol>
 * Le società con la partita IVA di un'altra azienda, o trascritta a un'altra azienda nella stessa importazione, non si
 * propongono e non si trascrivono: così una seconda importazione con gli stessi file dà gli stessi risultati.
 */
final class RegistryMatcher {

    /** Somiglianza minima della proposta nello stesso comune (prova del 14/12: 0,7 dà 907 proposte, 0,8 ne dà 610). */
    static final double MIN_SIMILARITY = 0.8;

    /** Azienda da abbinare: id, nome e comune della sede legale come li ha NEXUS ({@code null} se mancano). */
    record Candidate(long id, String name, String town) {

        @Override
        public String toString() {
            return "Candidate[id=" + id + "]";
        }
    }

    /** Esito dell'abbinamento di un'azienda. */
    sealed interface Match {
    }

    /** Abbinamento esatto: la partita IVA si trascrive. */
    record Exact(RegistrySociety society) implements Match {
    }

    /** Proposta da valutare; {@code sameTown} = la società ha la sede nello stesso comune dell'azienda. */
    record Proposal(RegistrySociety society, boolean sameTown) implements Match {
    }

    /** Nessuna società. */
    record None() implements Match {
    }

    /** Abbinamenti per id dell'azienda, e quanti esatti avevano la partita IVA di un'altra azienda. */
    record Result(Map<Long, Match> matches, int exactWithTakenVat) {
    }

    /** Una società con i dati per il confronto; uguale solo a sé stessa, come chiave delle mappe. */
    private static final class Entry {

        private final RegistrySociety society;
        private final String town;
        private final Set<String> words;

        private Entry(RegistrySociety society, String name, String town) {
            this.society = society;
            this.town = town;
            this.words = RegistryMatcher.words(name);
        }

        RegistrySociety society() {
            return society;
        }

        String town() {
            return town;
        }

        Set<String> words() {
            return words;
        }
    }

    private final Map<String, List<Entry>> byNameAndTown = new HashMap<>();
    private final Map<String, List<Entry>> byName = new HashMap<>();
    /** Comune → parola → società del comune con quella parola. */
    private final Map<String, Map<String, List<Entry>>> wordsByTown = new HashMap<>();
    private final Set<String> takenVatCodes;

    /** {@code takenVatCodes}: le partite IVA che le aziende di NEXUS hanno già. */
    RegistryMatcher(Collection<RegistrySociety> societies, Set<String> takenVatCodes) {
        this.takenVatCodes = Set.copyOf(takenVatCodes);
        for (RegistrySociety society : societies) {
            String name = RegistryNames.name(society.name());
            if (name.isEmpty()) {
                continue;
            }
            Entry entry = new Entry(society, name, RegistryNames.town(society.town()));
            byNameAndTown.computeIfAbsent(key(name, entry.town()), k -> new ArrayList<>()).add(entry);
            byName.computeIfAbsent(name, k -> new ArrayList<>()).add(entry);
            Map<String, List<Entry>> words = wordsByTown.computeIfAbsent(entry.town(), k -> new HashMap<>());
            entry.words().forEach(w -> words.computeIfAbsent(w, k -> new ArrayList<>()).add(entry));
        }
    }

    /** Abbinamento delle aziende, nell'ordine dato; il risultato non dipende dall'ordine. */
    Result match(List<Candidate> companies) {
        int exactWithTakenVat = 0;
        Map<Long, RegistrySociety> exact = new HashMap<>();
        Map<String, Integer> claims = new HashMap<>();
        for (Candidate company : companies) {
            String name = RegistryNames.name(company.name());
            String town = RegistryNames.town(company.town());
            if (name.isEmpty() || town.isEmpty()) {
                continue;
            }
            List<Entry> same = byNameAndTown.getOrDefault(key(name, town), List.of());
            if (same.size() == 1) {
                RegistrySociety society = same.getFirst().society();
                if (takenVatCodes.contains(society.vatCode())) {
                    exactWithTakenVat++;
                } else {
                    exact.put(company.id(), society);
                    claims.merge(society.vatCode(), 1, Integer::sum);
                }
            }
        }
        // le partite IVA trascritte ora sono come quelle che le aziende hanno già
        Set<String> excluded = new HashSet<>(takenVatCodes);
        exact.values().stream().map(RegistrySociety::vatCode).filter(v -> claims.get(v) == 1).forEach(excluded::add);
        Map<Long, Match> matches = new LinkedHashMap<>();
        for (Candidate company : companies) {
            RegistrySociety society = exact.get(company.id());
            matches.put(company.id(), society != null && claims.get(society.vatCode()) == 1
                    ? new Exact(society) : proposal(company, excluded));
        }
        return new Result(matches, exactWithTakenVat);
    }

    private Match proposal(Candidate company, Set<String> excluded) {
        String name = RegistryNames.name(company.name());
        if (name.isEmpty()) {
            return new None();
        }
        String town = RegistryNames.town(company.town());
        if (!town.isEmpty()) {
            RegistrySociety similar = mostSimilar(words(name), town, excluded);
            if (similar != null) {
                return new Proposal(similar, true);
            }
        }
        List<Entry> sameName = byName.getOrDefault(name, List.of());
        if (sameName.size() == 1 && !excluded.contains(sameName.getFirst().society().vatCode())) {
            Entry entry = sameName.getFirst();
            return new Proposal(entry.society(), entry.town().equals(town));
        }
        return new None();
    }

    /** La società libera del comune più simile, se almeno {@link #MIN_SIMILARITY} e una sola in testa. */
    private RegistrySociety mostSimilar(Set<String> words, String town, Set<String> excluded) {
        Map<String, List<Entry>> index = wordsByTown.getOrDefault(town, Map.of());
        Map<Entry, Integer> shared = new IdentityHashMap<>();
        for (String word : words) {
            index.getOrDefault(word, List.of()).stream().filter(e -> !excluded.contains(e.society().vatCode()))
                    .forEach(e -> shared.merge(e, 1, Integer::sum));
        }
        double best = 0;
        List<Entry> top = new ArrayList<>();
        for (Map.Entry<Entry, Integer> candidate : shared.entrySet()) {
            double similarity = 2.0 * candidate.getValue() / (words.size() + candidate.getKey().words().size());
            if (similarity > best) {
                best = similarity;
                top.clear();
            }
            if (similarity == best) {
                top.add(candidate.getKey());
            }
        }
        if (best < MIN_SIMILARITY) {
            return null;
        }
        if (top.size() == 1) {
            return top.getFirst().society();
        }
        List<Entry> registered = top.stream().filter(e -> !e.society().cancelled()).toList();
        return registered.size() == 1 ? registered.getFirst().society() : null;
    }

    private static String key(String name, String town) {
        return name + '|' + town;
    }

    /** Le parole distinte di un nome già normalizzato («BAR BAR» ne ha una). */
    private static Set<String> words(String name) {
        return Set.copyOf(Arrays.asList(name.split(" ")));
    }
}
