package it.nexus.services.impl;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.nexus.config.security.AuthenticatedUser;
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
        AuthenticatedUser user = SecurityUtils.getCurrentUser()
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Nessun utente autenticato"));
        // chi perde un ruolo tiene i progetti (US-1410): contano solo con il ruolo
        Stream<Project> supervised = user.roles().contains(Role.SUPERVISOR)
                ? supervisorProjectRepository.findProjectsSupervisedBy(user.id()).stream() : Stream.empty();
        Stream<Project> coordinated = user.roles().contains(Role.TUTOR)
                ? userProjectRepository.findProjectsCoordinatedBy(user.id()).stream() : Stream.empty();
        Map<Long, Project> byId = Stream.concat(supervised, coordinated)
                .collect(Collectors.toMap(Project::getId, Function.identity(), (first, same) -> first));
        return byId.values().stream()
                .sorted(Comparator.comparing(Project::getName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Project::getId))
                .map(p -> new ReportProjectDTO(TsidMapper.toExternal(p.getId()), p.getCode(), p.getName(),
                        p.isActive()))
                .toList();
    }
}
