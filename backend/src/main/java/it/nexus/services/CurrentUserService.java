package it.nexus.services;

import java.util.List;

import it.nexus.domain.dto.CurrentUserDTO;
import it.nexus.domain.dto.ReportProjectDTO;

public interface CurrentUserService {

    /** Restituisce l'utente autenticato della richiesta corrente. */
    CurrentUserDTO getCurrentUser();

    /**
     * I progetti di cui l'utente autenticato scarica i report, per nome e una volta sola: quelli di cui è Supervisore
     * (US-1410) e quelli che coordina (US-1411). Vuoto se non ne ha.
     */
    List<ReportProjectDTO> reportProjects();
}
