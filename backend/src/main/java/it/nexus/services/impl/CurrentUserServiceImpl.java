package it.nexus.services.impl;

import java.util.List;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.config.security.SecurityUtils;
import it.nexus.domain.enumeration.Role;
import it.nexus.domain.Project;
import it.nexus.domain.dto.CurrentUserDTO;
import it.nexus.domain.dto.ReportProjectDTO;
import it.nexus.mapper.CurrentUserMapper;
import it.nexus.mapper.TsidMapper;
import it.nexus.repository.SupervisorProjectRepository;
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
    private final SupervisorProjectRepository supervisorProjectRepository;

    @Override
    public CurrentUserDTO getCurrentUser() {
        return SecurityUtils.getCurrentUser()
                .map(user -> {
                    boolean tutor = user.roles().contains(Role.TUTOR);
                    return mapper.toDto(user)
                            .withCoordinator(tutor && userProjectRepository.existsByUserExternalIdAndCoordinatorTrue(
                                    user.id()))
                            // «I miei beneficiari in carico» (US-1408, US-1413): con un progetto attivo, o con
                            // prese in carico ancora aperte in progetti non più attivi
                            .withTutoring(tutor && (userProjectRepository.hasActiveProject(user.id())
                                    || tutoringRepository.existsByTutorExternalIdAndClosedAtIsNull(user.id())));
                })
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Nessun utente autenticato"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportProjectDTO> reportProjects() {
        String externalId = SecurityUtils.getCurrentUser()
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Nessun utente autenticato")).id();
        return supervisorProjectRepository.findByUserExternalId(externalId).stream()
                .map(sp -> {
                    Project p = sp.getProject();
                    return new ReportProjectDTO(TsidMapper.toExternal(p.getId()), p.getCode(), p.getName(),
                            p.isActive());
                })
                .toList();
    }
}
