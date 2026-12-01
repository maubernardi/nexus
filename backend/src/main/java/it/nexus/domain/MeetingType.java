package it.nexus.domain;

import java.io.Serial;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Tipologia di incontro del diario del tutoraggio (US-1402): catalogo dell'ADMIN. {@link #PRIOR} («Pregresso»)
 * riassume gli incontri fatti prima di NEXUS: c'è sempre nei progetti con il tutoraggio e non si disattiva.
 */
@Entity
@Table(name = "meeting_type")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MeetingType extends AbstractReferenceEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Codice di «Pregresso», fissato da V62. */
    public static final String PRIOR = "PREGRESSO";

    /** Nuova voce del catalogo. */
    public MeetingType(String code, String name) {
        setCode(code);
        setName(name);
    }

    public boolean isPrior() {
        return PRIOR.equals(getCode());
    }
}
