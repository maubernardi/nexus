package it.nexus.services;

import java.util.List;

import it.nexus.domain.dto.CurrentUserDTO;
import it.nexus.domain.dto.ReportProjectDTO;

public interface CurrentUserService {

    /** Restituisce l'utente autenticato della richiesta corrente. */
    CurrentUserDTO getCurrentUser();

    /** I progetti dei report dell'utente autenticato, per nome: quelli di cui è Supervisore (US-1410). */
    List<ReportProjectDTO> reportProjects();
}
