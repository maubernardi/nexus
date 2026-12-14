package it.nexus.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.nexus.domain.Company;
import it.nexus.domain.CompanyPlaceholders;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByVatCode(String vatCode);

    /** Aziende con quella partita IVA (il segnaposto, US-516), con il comune della sede legale, in ordine di id. */
    @EntityGraph(attributePaths = "legalMunicipality")
    List<Company> findByVatCodeOrderById(String vatCode);

    /** Le partite IVA delle aziende diverse da quella indicata (il segnaposto, US-516). */
    @Query("select c.vatCode from Company c where c.vatCode <> :vatCode")
    List<String> findVatCodesOtherThan(@Param("vatCode") String vatCode);

    /**
     * Ricerca per ragione sociale (senza distinzione di maiuscole) o partita IVA, ordinata per nome, una pagina alla
     * volta (US-513); con il comune della sede legale (US-1007), la categoria merceologica e la sede operativa (US-510)
     * già caricati; i referenti arrivano a lotti ({@code @BatchSize} su {@link Company#getContacts()}). Con
     * {@code toComplete} solo le aziende con un dato da completare (US-508); con {@code businessCategoryId} solo quelle
     * della categoria (US-509); con {@code minReliability} e {@code minProjectInterest} solo quelle con almeno quelle
     * stelle e quei pollici (US-514); con {@code toEvaluate} solo quelle senza partita IVA con una proposta del
     * Registro Imprese (US-516). La pagina non deve avere un ordinamento suo: vale quello della query.
     */
    default Page<Company> search(String search, boolean includeInactive, boolean toComplete, Long businessCategoryId,
            Long zoneId, Integer minReliability, Integer minProjectInterest, boolean trainingShip, boolean toEvaluate,
            Pageable page) {
        return search(search, includeInactive, toComplete, CompanyPlaceholders.VAT_CODE,
                CompanyPlaceholders.NAME_PREFIX + "%", businessCategoryId, zoneId, minReliability, minProjectInterest,
                trainingShip, toEvaluate, page);
    }

    @EntityGraph(attributePaths = {"legalMunicipality", "legalMunicipality.province", "businessCategory", "zone",
            "operatingMunicipality", "operatingMunicipality.province"})
    @Query(value = """
            select c from Company c
            where (:includeInactive = true or c.active = true)
              and (:search is null
                   or lower(c.name) like lower(concat('%', cast(:search as string), '%'))
                   or c.vatCode like concat(cast(:search as string), '%'))
              and (:toComplete = false or c.vatCode = :missingVatCode or c.name like :missingNamePattern)
              and (:businessCategoryId is null or c.businessCategory.id = :businessCategoryId)
              and (:zoneId is null or c.zone.id = :zoneId)
              and (:minReliability is null or c.reliability >= :minReliability)
              and (:minProjectInterest is null or c.projectInterest >= :minProjectInterest)
              and (:trainingShip = false or c.trainingShip = true)
              and (:toEvaluate = false
                   or (c.registryOutcome = it.nexus.domain.enumeration.RegistryOutcome.PROPOSED
                       and c.vatCode = :missingVatCode))
            order by lower(c.name), c.id
            """, countQuery = """
            select count(c) from Company c
            where (:includeInactive = true or c.active = true)
              and (:search is null
                   or lower(c.name) like lower(concat('%', cast(:search as string), '%'))
                   or c.vatCode like concat(cast(:search as string), '%'))
              and (:toComplete = false or c.vatCode = :missingVatCode or c.name like :missingNamePattern)
              and (:businessCategoryId is null or c.businessCategory.id = :businessCategoryId)
              and (:zoneId is null or c.zone.id = :zoneId)
              and (:minReliability is null or c.reliability >= :minReliability)
              and (:minProjectInterest is null or c.projectInterest >= :minProjectInterest)
              and (:trainingShip = false or c.trainingShip = true)
              and (:toEvaluate = false
                   or (c.registryOutcome = it.nexus.domain.enumeration.RegistryOutcome.PROPOSED
                       and c.vatCode = :missingVatCode))
            """)
    Page<Company> search(@Param("search") String search, @Param("includeInactive") boolean includeInactive,
            @Param("toComplete") boolean toComplete, @Param("missingVatCode") String missingVatCode,
            @Param("missingNamePattern") String missingNamePattern,
            @Param("businessCategoryId") Long businessCategoryId, @Param("zoneId") Long zoneId,
            @Param("minReliability") Integer minReliability, @Param("minProjectInterest") Integer minProjectInterest,
            @Param("trainingShip") boolean trainingShip, @Param("toEvaluate") boolean toEvaluate, Pageable page);

    /**
     * Elenco del Tutor (US-511): sole aziende attive, ricerca sul solo nome (mai sulla partita IVA, per
     * minimizzazione), filtri per categoria e zona; ordine per nome, una pagina alla volta.
     */
    @EntityGraph(attributePaths = {"legalMunicipality", "legalMunicipality.province", "businessCategory", "zone",
            "operatingMunicipality", "operatingMunicipality.province"})
    @Query(value = """
            select c from Company c
            where c.active = true
              and (:search is null or lower(c.name) like lower(concat('%', cast(:search as string), '%')))
              and (:businessCategoryId is null or c.businessCategory.id = :businessCategoryId)
              and (:zoneId is null or c.zone.id = :zoneId)
            order by lower(c.name), c.id
            """, countQuery = """
            select count(c) from Company c
            where c.active = true
              and (:search is null or lower(c.name) like lower(concat('%', cast(:search as string), '%')))
              and (:businessCategoryId is null or c.businessCategory.id = :businessCategoryId)
              and (:zoneId is null or c.zone.id = :zoneId)
            """)
    Page<Company> directory(@Param("search") String search, @Param("businessCategoryId") Long businessCategoryId,
            @Param("zoneId") Long zoneId, Pageable page);

    /**
     * Aziende attive con un nome simile (US-507), contro i doppioni prima di una richiesta di contatto: somiglianza dei
     * trigrammi (pg_trgm) tra i nomi interi, oppure del nome scritto dentro quello dell'azienda; dalla più simile. Senza
     * le aziende ancora senza nome (US-508).
     */
    @Query(value = """
            select c.* from company c
            where c.active
              and c.name not like :placeholderPrefix
              and (similarity(lower(c.name), lower(:name)) >= 0.3
                   or word_similarity(lower(:name), lower(c.name)) >= 0.6)
            order by greatest(similarity(lower(c.name), lower(:name)), word_similarity(lower(:name), lower(c.name))) desc,
                     lower(c.name), c.id
            limit :max
            """, nativeQuery = true)
    List<Company> findSimilarActive(@Param("name") String name, @Param("placeholderPrefix") String placeholderPrefix,
            @Param("max") int max);
}
