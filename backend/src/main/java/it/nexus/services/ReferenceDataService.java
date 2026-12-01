package it.nexus.services;

import java.util.List;

import it.nexus.domain.dto.MyProjectDTO;
import it.nexus.domain.dto.ReferenceItemDTO;

public interface ReferenceDataService {

    List<ReferenceItemDTO> activeZones();

    List<ReferenceItemDTO> activeJobCategories();

    /** Tipi di tirocinio attivi, per la scheda del tirocinio (US-108). */
    List<ReferenceItemDTO> activeInternshipTypes();

    /** Sedi di competenza attive di un progetto (US-308). */
    List<ReferenceItemDTO> activeCompetenceSites(String projectId);

    /** Enti di presa in carico attivi (US-206). */
    List<ReferenceItemDTO> activeCareAgencies();

    /** Formule di assunzione attive, per il report di restituzione (US-109). */
    List<ReferenceItemDTO> activeHiringFormulas();

    /** Motivi della mancata assunzione attivi, per il report di restituzione (US-109). */
    List<ReferenceItemDTO> activeNoHireReasons();

    /** Interruzioni anticipate attive (US-1103): i motivi di chiusura tranne la chiusura regolare. */
    List<ReferenceItemDTO> activeInterruptionReasons();

    /** Categorie merceologiche attive, per il modulo e l'elenco delle aziende (US-509). */
    List<ReferenceItemDTO> activeBusinessCategories();

    /** Tipi di tirocinio attivi ammessi dal progetto, per i moduli di segnalazione (US-605); progetto ignoto: nessuno. */
    List<ReferenceItemDTO> projectInternshipTypes(String projectId);

    /** Ruoli dei referenti attivi, per il modulo dell'azienda (US-510). */
    List<ReferenceItemDTO> activeContactRoles();

    List<ReferenceItemDTO> activeProjects();

    /** Progetti attivi a cui è assegnato l'utente corrente, con le funzionalità accese (US-1401). */
    List<MyProjectDTO> myActiveProjects();
}
