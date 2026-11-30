package it.nexus.services.identity;

import java.util.Set;

import it.nexus.domain.enumeration.Role;

/** Dati di un nuovo account nell'identity provider (US-103). {@code toString()} senza dati personali. */
public record NewIdentityUser(String username, String firstName, String lastName, String email, Set<Role> roles) {

    public NewIdentityUser {
        roles = Set.copyOf(roles);
    }

    @Override
    public String toString() {
        return "NewIdentityUser[roles=" + roles + "]";
    }
}
