package it.nexus.domain;

import java.io.Serial;
import java.io.Serializable;
import org.springframework.data.domain.Persistable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Progetto di cui un Supervisore scarica i report (US-1410). A parte dai progetti del Tutor ({@link UserProject}), da
 * cui dipende la visibilità di segnalazioni e beneficiari: il Supervisore non vede le persone.
 */
@Getter
@Entity
@Table(name = "supervisor_project")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SupervisorProject extends AbstractCreationAuditingEntity implements Persistable<SupervisorProject.Id> {

    @Serial
    private static final long serialVersionUID = 1L;

    @EmbeddedId
    private Id id;

    /** Chiave assegnata dall'applicazione: un duplicato deve violare la chiave primaria, non diventare un update. */
    @Transient
    private boolean isNew = true;

    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @MapsId("projectId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id")
    private Project project;

    public SupervisorProject(AppUser user, Project project) {
        this.id = new Id(user.getId(), project.getId());
        this.user = user;
        this.project = project;
    }

    @Getter
    @Embeddable
    @EqualsAndHashCode
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    public static class Id implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Column(name = "user_id")
        private Long userId;

        @Column(name = "project_id")
        private Long projectId;

        public Id(Long userId, Long projectId) {
            this.userId = userId;
            this.projectId = projectId;
        }
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        this.isNew = false;
    }
}
