package it.nexus.domain;

import java.io.Serial;
import java.time.LocalDate;

import it.nexus.domain.enumeration.TutoringOutcome;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Tutoraggio di un beneficiario (US-1403): il Tutor lo segue nel tempo, in un progetto con il tutoraggio acceso. Uno
 * solo aperto per beneficiario ({@code uq_tutoring_open_beneficiary}); chiuso non si riapre: ogni avvio è nuovo.
 */
@Getter
@Entity
@Table(name = "tutoring")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Tutoring extends AbstractTsidEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "beneficiary_id", nullable = false, updatable = false)
    private Beneficiary beneficiary;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false, updatable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tutor_id", nullable = false)
    private AppUser tutor;

    /** Giorno di avvio, scelto da chi lo avvia (PO, 03/12). */
    @Column(name = "started_at", nullable = false, updatable = false)
    private LocalDate startedAt;

    /** Chiusura con l'esito (US-1405); {@code null} finché è aperto. */
    @Column(name = "closed_at")
    private LocalDate closedAt;

    /** Esito della chiusura (US-1405), insieme a {@link #closedAt} ({@code ck_tutoring_closed_outcome}). */
    @Enumerated(EnumType.STRING)
    @Column(name = "outcome", length = 30)
    private TutoringOutcome outcome;

    /**
     * Con il diario degli incontri (US-1413): c'è se il progetto ha il tutoraggio acceso all'avvio, e arriva alle prese
     * in carico aperte quando l'ADMIN lo accende dopo (PO, 10/12: le funzionalità aggiunte valgono anche per il
     * pregresso); spegnendo il tutoraggio resta (US-1401). La presa in carico c'è in tutti i progetti.
     */
    @Column(name = "with_diary", nullable = false)
    private boolean withDiary;

    /** La presa in carico da cui questa è nata per spostamento (US-1409): il suo Tutor ne legge le note. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transferred_from_id", updatable = false)
    private Tutoring transferredFrom;

    /** Nuova presa in carico (fino al 09/12: tutoraggio), aperta da adesso, con il diario se il progetto lo prevede. */
    public Tutoring(Beneficiary beneficiary, Project project, AppUser tutor, LocalDate startedAt) {
        this.beneficiary = beneficiary;
        this.project = project;
        this.tutor = tutor;
        this.startedAt = startedAt;
        this.withDiary = project.isTutoringEnabled();
    }

    public boolean isOpen() {
        return closedAt == null;
    }

    /**
     * La presa in carico che continua questa sul nuovo Tutor, dallo stesso giorno (US-1409): stesso beneficiario e
     * progetto, e il diario se lo aveva questa, anche se nel frattempo il tutoraggio è stato spento (PO, 10/12).
     */
    public Tutoring continuedBy(AppUser newTutor, LocalDate on) {
        Tutoring next = new Tutoring(beneficiary, project, newTutor, on);
        next.withDiary = withDiary;
        next.transferredFrom = this;
        return next;
    }

    /** Chiusura con l'esito (US-1405): il diario diventa di sola lettura e il beneficiario si può riavviare. */
    public void close(LocalDate on, TutoringOutcome result) {
        this.closedAt = on;
        this.outcome = result;
    }
}
