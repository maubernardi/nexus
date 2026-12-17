package it.nexus.services;

import java.time.LocalDate;

/** Report dei numeri di un progetto per il Supervisore e per il Coordinatore (US-1411): solo numeri, mai persone. */
public interface ProjectReportService {

    /** File Excel pronto da scaricare. */
    record ReportFile(String filename, byte[] content) {
    }

    /**
     * I numeri del progetto alla data: beneficiari attivi, tirocini attivi e segnalazioni inserite.
     *
     * @param projectId uno dei progetti dei report dell'utente ({@link CurrentUserService#reportProjects()})
     * @param date la data dei numeri, non futura
     * @param from primo giorno delle segnalazioni da contare; nullo = dall'inizio
     */
    ReportFile generate(String projectId, LocalDate date, LocalDate from);
}
