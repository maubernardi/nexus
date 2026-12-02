package it.nexus.domain;

import java.io.Serial;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Incontro del diario del tutoraggio (US-1404): data, tipologia (US-1402) e note. Si corregge finché il tutoraggio è
 * aperto e non si cancella (Q17). Le note sono dati delicati: fuori da {@code toString()}, dai log e dall'audit.
 */
@Getter
@Entity
@Table(name = "tutoring_meeting")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TutoringMeeting extends AbstractTsidEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Lunghezza massima delle note ({@code ck_tutoring_meeting_notes}). */
    public static final int NOTES_MAX = 4000;

    /** Le note dopo l'anonimizzazione del beneficiario (US-1303): restano data e tipologia, dati statistici. */
    public static final String ANONYMIZED_NOTES = "Note cancellate con l'anonimizzazione.";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tutoring_id", nullable = false, updatable = false)
    private Tutoring tutoring;

    @Column(name = "meeting_date", nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meeting_type_id", nullable = false)
    private MeetingType type;

    @Column(name = "notes", nullable = false)
    private String notes;

    public TutoringMeeting(Tutoring tutoring, LocalDate date, MeetingType type, String notes) {
        this.tutoring = tutoring;
        correct(date, type, notes);
    }

    /** Anonimizzazione del beneficiario: le note sono dati personali e si cancellano. */
    public void anonymize() {
        this.notes = ANONYMIZED_NOTES;
    }

    /** Correzione dell'incontro (Q17): tutti i campi insieme. */
    public final void correct(LocalDate date, MeetingType type, String notes) {
        this.date = date;
        this.type = type;
        this.notes = notes;
    }
}
