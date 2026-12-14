package it.nexus.services.impl;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.legacy.LegacyIds;
import it.nexus.registry.RegistryIds;
import it.nexus.repository.AppUserRepository;
import it.nexus.services.UserDisplayNameService;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserDisplayNameServiceImpl implements UserDisplayNameService {

    private final AppUserRepository appUserRepository;

    @Override
    public Map<String, String> displayNames(Collection<String> usernames) {
        Map<String, String> names = new HashMap<>();
        appUserRepository.findByUsernameIn(new HashSet<>(usernames))
                .forEach(u -> names.put(u.getUsername(), u.getFirstName() + " " + u.getLastName()));
        // righe importate dal database attuale (US-1309), per esempio le note del diario, e dal Registro Imprese (US-516)
        usernames.forEach(u -> names.putIfAbsent(u, switch (u) {
            case LegacyIds.AUTHOR -> "Database attuale";
            case RegistryIds.AUTHOR -> "Registro Imprese";
            default -> "Sistema";
        }));
        return names;
    }
}
