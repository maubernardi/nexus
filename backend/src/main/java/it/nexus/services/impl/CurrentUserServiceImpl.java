package it.nexus.services.impl;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;

import it.nexus.config.security.SecurityUtils;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.dto.CurrentUserDTO;
import it.nexus.mapper.CurrentUserMapper;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.services.CurrentUserService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CurrentUserServiceImpl implements CurrentUserService {

    private final CurrentUserMapper mapper;
    private final UserProjectRepository userProjectRepository;
    private final TutoringRepository tutoringRepository;

    @Override
    public CurrentUserDTO getCurrentUser() {
        return SecurityUtils.getCurrentUser()
                .map(user -> {
                    boolean tutor = user.roles().contains(Role.TUTOR);
                    return mapper.toDto(user)
                            .withCoordinator(tutor && userProjectRepository.existsByUserExternalIdAndCoordinatorTrue(
                                    user.id()))
                            // anche con il tutoraggio spento nel progetto, finché ha tutoraggi aperti (US-1408)
                            .withTutoring(tutor && (userProjectRepository.hasTutoringProject(user.id())
                                    || tutoringRepository.existsByTutorExternalIdAndClosedAtIsNull(user.id())));
                })
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Nessun utente autenticato"));
    }
}
