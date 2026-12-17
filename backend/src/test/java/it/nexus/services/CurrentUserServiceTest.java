package it.nexus.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import it.nexus.config.security.AuthenticatedUser;
import it.nexus.config.security.UserAuthenticationToken;
import it.nexus.domain.Project;
import it.nexus.domain.TestEntities;
import it.nexus.domain.dto.CurrentUserDTO;
import it.nexus.domain.dto.ReportProjectDTO;
import it.nexus.domain.enumeration.Role;
import it.nexus.mapper.CurrentUserMapper;
import it.nexus.repository.SupervisorProjectRepository;
import it.nexus.repository.TutoringRepository;
import it.nexus.repository.UserProjectRepository;
import it.nexus.services.impl.CurrentUserServiceImpl;

@ExtendWith(MockitoExtension.class)
class CurrentUserServiceTest {

    @Mock
    CurrentUserMapper mapper;

    @Mock
    UserProjectRepository userProjectRepository;

    @Mock
    TutoringRepository tutoringRepository;

    @Mock
    SupervisorProjectRepository supervisorProjectRepository;

    @InjectMocks
    CurrentUserServiceImpl service;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentUser_returnsDto_whenAuthenticated() {
        AuthenticatedUser user = new AuthenticatedUser("id-1", "tutor1", "Tutor", "Uno", "t@x.it", Set.of(Role.TUTOR));
        SecurityContextHolder.getContext().setAuthentication(new UserAuthenticationToken(user, null));
        CurrentUserDTO dto = new CurrentUserDTO("id-1", "tutor1", "Tutor", "Uno", "t@x.it", Set.of(Role.TUTOR), false,
                false);
        when(mapper.toDto(user)).thenReturn(dto);
        when(userProjectRepository.existsByUserExternalIdAndCoordinatorTrue("id-1")).thenReturn(true);
        when(userProjectRepository.hasActiveProject("id-1")).thenReturn(false);
        when(tutoringRepository.existsByTutorExternalIdAndClosedAtIsNull("id-1")).thenReturn(true);

        assertThat(service.getCurrentUser()).isEqualTo(dto.withCoordinator(true).withTutoring(true));
    }

    @Test
    void getCurrentUser_senzaRuoloTutor_nienteCoordinamentoNeTutoraggi() {
        AuthenticatedUser user = new AuthenticatedUser("id-2", "operatore.cc", "Op", "Cc", "o@x.it",
                Set.of(Role.CALL_CENTER));
        SecurityContextHolder.getContext().setAuthentication(new UserAuthenticationToken(user, null));
        CurrentUserDTO dto = new CurrentUserDTO("id-2", "operatore.cc", "Op", "Cc", "o@x.it", Set.of(Role.CALL_CENTER),
                false, false);
        when(mapper.toDto(user)).thenReturn(dto);

        assertThat(service.getCurrentUser()).isEqualTo(dto);
    }

    @Test
    void reportProjects_supervisoreECoordinatore_unSoloElencoPerNome() {
        authenticate(Role.TUTOR, Role.SUPERVISOR);
        Project gol = project(1L, "GOL");
        Project polis = project(2L, "polis");
        Project alfa = project(3L, "Alfa");
        when(supervisorProjectRepository.findProjectsSupervisedBy("id-1")).thenReturn(List.of(polis, gol));
        when(userProjectRepository.findProjectsCoordinatedBy("id-1")).thenReturn(List.of(gol, alfa));

        assertThat(service.reportProjects()).extracting(ReportProjectDTO::name)
                .containsExactly("Alfa", "GOL", "polis");
    }

    @Test
    void reportProjects_ognunoSoloConIlSuoRuolo() {
        // i progetti restano a chi perde il ruolo (US-1410): senza il ruolo non si leggono nemmeno
        authenticate(Role.SUPERVISOR);
        assertThat(service.reportProjects()).isEmpty();
        verifyNoInteractions(userProjectRepository);

        authenticate(Role.TUTOR);
        assertThat(service.reportProjects()).isEmpty();
        verify(supervisorProjectRepository, times(1)).findProjectsSupervisedBy("id-1");
    }

    private static void authenticate(Role... roles) {
        SecurityContextHolder.getContext().setAuthentication(new UserAuthenticationToken(
                new AuthenticatedUser("id-1", "tutor1", "Tutor", "Uno", "t@x.it", Set.of(roles)), null));
    }

    private static Project project(Long id, String name) {
        Project project = TestEntities.project(name);
        project.setName(name);
        ReflectionTestUtils.setField(project, "id", id);
        return project;
    }

    @Test
    void getCurrentUser_throws_whenAnonymous() {
        assertThatThrownBy(() -> service.getCurrentUser())
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
    }
}
