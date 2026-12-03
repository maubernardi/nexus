package it.nexus.domain;

import java.io.Serial;
import java.time.Instant;

import org.hibernate.annotations.Generated;

import it.nexus.domain.enumeration.TicketStatus;
import it.nexus.domain.enumeration.TicketType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Segnalazione / percorso di tirocinio. {@code number} è il progressivo leggibile assegnato dal database.
 * La mansione richiesta è una tipologia del catalogo oppure un testo libero (mai entrambi); azienda e zona della
 * proposta si ricavano da {@code jobSlot}. Lo stato si cambia solo tramite {@link it.nexus.services.TicketStateMachine}.
 */
@Getter
@Setter
@Entity
@Table(name = "ticket")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket extends AbstractTsidEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Generated
    @Column(name = "number", nullable = false, unique = true, insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Long number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tutor_id", nullable = false)
    private AppUser tutor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "beneficiary_id", nullable = false)
    private Beneficiary beneficiary;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 10)
    private TicketType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 40)
    private TicketStatus status;

    @Column(name = "is_fast_track", nullable = false)
    private boolean fastTrack;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_job_category_id")
    private JobCategory requestedJobCategory;

    @Column(name = "requested_job_free_text", length = 200)
    private String requestedJobFreeText;

    /** Post di bacheca da cui è nata la segnalazione (obbligatorio per {@code SPECIAL}). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_post_id")
    private BoardPost boardPost;

    /** Sede di competenza (US-308): il luogo dei documenti di fine tirocinio; assente se il progetto non ne ha. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competence_site_id")
    private CompetenceSite competenceSite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_cc_operator_id")
    private AppUser assignedCcOperator;

    /** Mansione abbinata dal Call Center; resta dopo il report di restituzione, per lo storico. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_slot_id")
    private JobSlot jobSlot;

    /**
     * La segnalazione occupa la mansione per il suo tipo di tirocinio (US-605): al più una segnalazione per mansione e
     * tipo ({@code uq_ticket_job_slot_internship_type}).
     */
    @Column(name = "job_slot_held", nullable = false)
    private boolean jobSlotHeld;

    /** Tipo di tirocinio indicato dal Tutor (US-605); assente solo nelle segnalazioni di prima, finché non lo indica. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "internship_type_id")
    private InternshipType internshipType;

    @Column(name = "timer_started_at")
    private Instant timerStartedAt;

    @Column(name = "timer_reminder_sent_at")
    private Instant timerReminderSentAt;

    @Column(name = "timer_deadline_at")
    private Instant timerDeadlineAt;

    /**
     * Tutoraggio a cui è collegata (US-1407): quello aperto da cui è stata inviata, o quello avviato dallo stesso Tutor
     * con la segnalazione già aperta. Stesso beneficiario e stesso progetto ({@code fk_ticket_tutoring}); il
     * collegamento resta dopo la chiusura del tutoraggio (Q16).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tutoring_id")
    private Tutoring tutoring;

    @Version
    @Column(name = "version", nullable = false)
    @Setter(AccessLevel.NONE)
    private long version;

    /** Nuova segnalazione: lo stato iniziale lo imposta la macchina a stati alla creazione. */
    public Ticket(AppUser tutor, Project project, Beneficiary beneficiary, TicketType type) {
        this.tutor = tutor;
        this.project = project;
        this.beneficiary = beneficiary;
        this.type = type;
    }

    @Override
    public String toString() {
        return "Ticket[id=" + externalId() + ", number=" + number + ", status=" + status + "]";
    }
}
