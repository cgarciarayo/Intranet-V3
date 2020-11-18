package es.futurespace.intranet.security;

import es.futurespace.intranet.utils.Constants;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Implementation of AuditorAware based on Spring Security.
 */
@Component
public class SpringSecurityAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        Optional<String> userName = SecurityUtils.getCurrentUserLogin();
        return (userName != null ? userName : Optional.of(Constants.SYSTEM_ACCOUNT));
    }
}
