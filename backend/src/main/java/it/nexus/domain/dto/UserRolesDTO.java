package it.nexus.domain.dto;

import java.util.Set;

import it.nexus.domain.enumeration.Role;
import jakarta.validation.constraints.NotEmpty;

/** Ruoli di un utente (US-117): uno o più tra Tutor, Operatore del Call Center e Admin. */
public record UserRolesDTO(@NotEmpty(message = "Scegli almeno un ruolo") Set<Role> roles) {
}
