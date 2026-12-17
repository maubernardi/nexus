package it.nexus.services;

import java.time.LocalDate;

/** Report di un progetto per il Supervisore e per il Coordinatore (US-1411, US-1412): solo numeri, mai i nomi. */
public interface ProjectReportService {

    /** File Excel pronto da scaricare. */
    record ReportFile(String filename, byte[] content) {
    }

    /**
     * I numeri del progetto alla data (beneficiari attivi, tirocini attivi, segnalazioni inserite) e le statistiche del
     * periodo: le persone in carico, le mansioni richieste, gli esiti e i tempi.
     *
     * @param projectId uno dei progetti dei report dell'utente ({@link CurrentUserService#reportProjects()})
     * @param date la data dei numeri, non futura
     * @param from primo giorno del periodo, per le segnalazioni e le statistiche; nullo = dall'inizio
     */
    ReportFile generate(String projectId, LocalDate date, LocalDate from);
}
