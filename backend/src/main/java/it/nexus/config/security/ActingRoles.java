package it.nexus.config.security;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerMapping;

import it.nexus.domain.enumeration.Role;

/**
 * Ruoli con cui l'utente della richiesta in corso è autorizzato all'azione (US-119): i suoi ruoli ammessi dal
 * {@code @PreAuthorize} dell'endpoint, tutti se sono più d'uno; tutti i suoi ruoli se l'endpoint non ne indica.
 * Senza utente o fuori da una richiesta (controlli notturni, importazione) non ci sono ruoli.
 */
public final class ActingRoles {

    /** I ruoli nelle espressioni di {@code @PreAuthorize}: le costanti di {@link RequestsAuthorizer}. */
    private static final Pattern ROLE = Pattern.compile("@requestsAuthorizer\\.([A-Z_]+)");

    private static final Map<Method, Set<Role>> ALLOWED = new ConcurrentHashMap<>();

    private ActingRoles() {
    }

    /** I ruoli in ordine di {@link Role}, oppure {@code null} se non ce ne sono. */
    public static Role[] current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof UserAuthenticationToken token)
                || !(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes request)) {
            return null;
        }
        Object handler = request.getRequest().getAttribute(HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE);
        Set<Role> allowed = handler instanceof HandlerMethod method
                ? ALLOWED.computeIfAbsent(method.getMethod(), m -> allowed(method))
                : Set.of();
        Set<Role> mine = token.getPrincipal().roles();
        Role[] roles = Arrays.stream(Role.values())
                .filter(mine::contains)
                .filter(r -> allowed.isEmpty() || allowed.contains(r))
                .toArray(Role[]::new);
        return roles.length == 0 ? null : roles;
    }

    /** I ruoli citati nel {@code @PreAuthorize} del metodo o della classe; vuoto = nessuna indicazione. */
    private static Set<Role> allowed(HandlerMethod method) {
        PreAuthorize rule = Optional
                .ofNullable(AnnotatedElementUtils.findMergedAnnotation(method.getMethod(), PreAuthorize.class))
                .orElseGet(() -> AnnotatedElementUtils.findMergedAnnotation(method.getBeanType(), PreAuthorize.class));
        Set<Role> roles = EnumSet.noneOf(Role.class);
        if (rule != null) {
            Matcher matcher = ROLE.matcher(rule.value());
            while (matcher.find()) {
                Role.fromName(matcher.group(1)).ifPresent(roles::add);
            }
        }
        return Set.copyOf(roles);
    }
}
