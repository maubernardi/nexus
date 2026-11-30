package it.nexus.config.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.annotation.RestController;

/**
 * L'ADMIN è solo amministrazione (US-118): nessuna API è riservata a «Call Center e ADMIN». Il lavoro del Call Center
 * chiede il ruolo CALL_CENTER; ciò che vale per tutti nomina anche il Tutor. Fa eccezione solo l'elenco dei progetti,
 * che serve ai filtri della consultazione dell'ADMIN. Una API nuova deve scegliere.
 */
class AdminNotCallCenterTest {

    private static final Set<String> ALLOWED = Set.of("ReferenceDataResource.projects");

    @Test
    void nessunaApiDelCallCenterAncheAllAdmin() throws Exception {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));
        List<String> callCenterAndAdmin = new ArrayList<>();
        int checked = 0;
        for (var candidate : scanner.findCandidateComponents("it.nexus.web.rest")) {
            Class<?> resource = ClassUtils.forName(candidate.getBeanClassName(), getClass().getClassLoader());
            for (Method method : resource.getDeclaredMethods()) {
                PreAuthorize rule = method.getAnnotation(PreAuthorize.class);
                if (rule == null) {
                    continue;
                }
                checked++;
                String roles = rule.value();
                if (roles.contains(".CALL_CENTER") && roles.contains(".ADMIN") && !roles.contains(".TUTOR")) {
                    callCenterAndAdmin.add(resource.getSimpleName() + "." + method.getName());
                }
            }
        }
        assertThat(checked).as("API controllate").isGreaterThan(100);
        assertThat(callCenterAndAdmin).containsExactlyInAnyOrderElementsOf(ALLOWED);
    }
}
