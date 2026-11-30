package it.nexus.domain;

import java.io.Serial;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import it.nexus.domain.enumeration.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Utente di NEXUS. {@code externalId} è il soggetto dell'identity provider; {@code roles} è una copia dei ruoli
 * NEXUS in Keycloak (fonte autorevole), riallineata a ogni richiesta. Uno o più ruoli (US-117), in ordine fisso
 * {@code TUTOR, CALL_CENTER, ADMIN}. Gli utenti si disattivano, non si cancellano.
 */
@Getter
@Setter
@Entity
@Table(name = "app_user")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AppUser extends AbstractTsidEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "external_id", nullable = false, unique = true, length = 100)
    private String externalId;

    @Column(name = "username", nullable = false, unique = true, length = 100)
    private String username;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "email", nullable = false, length = 254)
    private String email;

    @Column(name = "phone", length = 30)
    private String phone;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "roles", nullable = false, length = 20)
    private Role[] roles = new Role[0];

    @Column(name = "active", nullable = false)
    private boolean active = true;

    /** Nuovo utente creato dall'ADMIN (US-103), già presente nell'identity provider con il soggetto {@code externalId}. */
    public AppUser(String externalId, String username, String firstName, String lastName, String email, String phone,
            Collection<Role> roles) {
        this.externalId = externalId;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        setRoles(roles);
    }

    /** Ruoli dell'utente, in ordine fisso. */
    public Set<Role> getRoles() {
        EnumSet<Role> set = EnumSet.noneOf(Role.class);
        set.addAll(Arrays.asList(roles));
        return Collections.unmodifiableSet(set);
    }

    /** Sostituisce i ruoli: senza ripetizioni e in ordine fisso, come vuole il vincolo del database. */
    public void setRoles(Collection<Role> roles) {
        EnumSet<Role> set = EnumSet.noneOf(Role.class);
        set.addAll(roles);
        this.roles = set.toArray(Role[]::new);
    }

    public boolean hasRole(Role role) {
        return Arrays.asList(roles).contains(role);
    }
}
