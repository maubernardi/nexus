package it.nexus.services.impl;

import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.config.security.AuthenticatedUser;
import it.nexus.config.security.UserNotEnabledException;
import it.nexus.domain.AppUser;
import it.nexus.domain.enumeration.Role;
import it.nexus.repository.AppUserRepository;
import it.nexus.services.RegisteredUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class RegisteredUserServiceImpl implements RegisteredUserService {

    private final AppUserRepository appUserRepository;

    @Override
    public void verifyAndSyncRole(AuthenticatedUser user) {
        AppUser appUser = appUserRepository.findByExternalId(user.id())
                .filter(AppUser::isActive)
                .orElseThrow(UserNotEnabledException::new);

        // un token emesso prima dell'ultima modifica in NEXUS (es. il cambio dei ruoli dell'ADMIN, US-105/US-117) ha i
        // ruoli vecchi: valgono fino alla scadenza ma non riportano indietro NEXUS
        boolean staleToken = user.issuedAt() != null && appUser.getUpdatedAt() != null
                && user.issuedAt().isBefore(appUser.getUpdatedAt().truncatedTo(ChronoUnit.SECONDS));
        Set<Role> tokenRoles = user.roles().isEmpty() ? Set.of() : EnumSet.copyOf(user.roles());
        if (!staleToken && !tokenRoles.isEmpty() && !tokenRoles.equals(appUser.getRoles())) {
            // toString() dell'entità riporta solo tipo e id: nessun dato personale nei log
            log.info("Ruoli di {} riallineati all'identity provider: {} -> {}", appUser, appUser.getRoles(), tokenRoles);
            appUser.setRoles(tokenRoles);
        }
    }
}
