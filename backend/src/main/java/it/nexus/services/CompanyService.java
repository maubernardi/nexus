package it.nexus.services;

import java.util.List;

import it.nexus.domain.dto.CompanyDTO;
import it.nexus.domain.dto.CompanyDirectoryItemDTO;
import it.nexus.domain.dto.CompanyDirectoryPageDTO;
import it.nexus.domain.dto.CompanyFormDTO;
import it.nexus.domain.dto.CompanyPageDTO;

/** Anagrafica delle aziende ospitanti (US-501): Call Center e ADMIN. Nessuna cancellazione, solo disattivazione. */
public interface CompanyService {

    /** Aziende per pagina ammesse nell'elenco (US-513, PO 24/11). */
    List<Integer> PAGE_SIZES = List.of(10, 25, 50, 100);

    /** Aziende per pagina se non è indicato (US-513). */
    int DEFAULT_PAGE_SIZE = 25;

    /**
     * Una pagina dell'elenco con i filtri, ordinato per nome; {@code page} parte da 0 (US-513).
     *
     * @throws it.nexus.web.errors.BadRequestException se la pagina è negativa, la dimensione non è tra
     *         {@link #PAGE_SIZES}, o stelle e pollici minimi sono fuori da 1–4 e 1–2 (US-514)
     */
    CompanyPageDTO search(CompanySearch filters, int page, int size);

    /**
     * Elenco del Tutor (US-511): sole aziende attive, con i dati essenziali; ricerca sul solo nome, filtri per categoria
     * merceologica e zona. Pagine come {@link #search}.
     *
     * @throws it.nexus.web.errors.BadRequestException se la pagina è negativa o la dimensione non è tra
     *         {@link #PAGE_SIZES}
     */
    CompanyDirectoryPageDTO directory(String search, String businessCategoryId, String zoneId, int page, int size);

    /**
     * Un'azienda dell'elenco del Tutor, per la sua scheda in sola lettura (US-1104): stessi dati dell'elenco.
     *
     * @throws it.nexus.web.errors.NotFoundException se non esiste o è disattivata
     */
    CompanyDirectoryItemDTO directoryItem(String id);

    /**
     * Aziende attive con un nome simile a quello scritto (US-507), al massimo {@link #SIMILAR_MAX}, con i soli dati
     * dell'elenco del Tutor; nessuna se il nome è più corto di 3 caratteri.
     */
    List<CompanyDirectoryItemDTO> similar(String name);

    /** Quante aziende simili al massimo (US-507). */
    int SIMILAR_MAX = 5;

    CompanyDTO getById(String id);

    CompanyDTO create(CompanyFormDTO dto);

    /** @throws it.nexus.web.errors.ConflictException se la versione è superata */
    CompanyDTO update(String id, CompanyFormDTO dto);

    /** Attiva o disattiva; @throws it.nexus.web.errors.ConflictException se la versione è superata */
    CompanyDTO setActive(String id, long expectedVersion, boolean active);

    /**
     * «Usa questa partita IVA» (US-516): trascrive la partita IVA della società proposta dal Registro Imprese; il nome
     * dell'azienda non cambia.
     *
     * @throws it.nexus.web.errors.ConflictException se la versione è superata, se l'azienda non ha più la proposta da
     *         valutare o ha già la partita IVA, o se un'altra azienda ha quella partita IVA
     */
    CompanyDTO acceptRegistry(String id, long expectedVersion);

    /**
     * «Non è lei» (US-516): toglie la proposta del Registro Imprese, e un'importazione nuova non la ripropone.
     *
     * @throws it.nexus.web.errors.ConflictException se la versione è superata o l'azienda non ha più la proposta da
     *         valutare
     */
    CompanyDTO rejectRegistry(String id, long expectedVersion);
}
