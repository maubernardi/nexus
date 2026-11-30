package it.nexus.domain;

import java.io.Serial;
import java.time.Instant;

import org.hibernate.Hibernate;
import org.hibernate.annotations.Immutable;

import it.nexus.domain.id.TsidId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Esclusione di un'azienda tolta per una segnalazione (US-606), in sola aggiunta: il database rifiuta UPDATE, DELETE e
 * TRUNCATE e l'entità è {@link Immutable}. Conserva motivo, autore e istante dell'esclusione ({@code excluded*}) e il
 * motivo della rimozione; istante e autore della rimozione sono {@code createdAt}/{@code createdBy}.
 */
@Getter
@Entity
@Immutable
@Table(name = "removed_company_exclusion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RemovedCompanyExclusion extends AbstractCreationAuditingEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @TsidId
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false, updatable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false, updatable = false)
    private Company company;

    @Column(name = "exclusion_reason", updatable = false, length = 500)
    private String exclusionReason;

    @Column(name = "excluded_at", nullable = false, updatable = false)
    private Instant excludedAt;

    @Column(name = "excluded_by", nullable = false, updatable = false, length = 100)
    private String excludedBy;

    @Column(name = "reason", nullable = false, updatable = false, length = 500)
    private String reason;

    /** La rimozione dell'esclusione {@code exclusion}, con il motivo. */
    public RemovedCompanyExclusion(TicketCompanyBlacklist exclusion, String reason) {
        this.ticket = exclusion.getTicket();
        this.company = exclusion.getCompany();
        this.exclusionReason = exclusion.getReason();
        this.excludedAt = exclusion.getCreatedAt();
        this.excludedBy = exclusion.getCreatedBy();
        this.reason = reason;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        return id != null && id.equals(((RemovedCompanyExclusion) other).id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "RemovedCompanyExclusion{id=" + id + "}";
    }
}
