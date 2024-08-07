package es.futurespace.intranet.security;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationFacadeImpl implements AuthenticationFacade {

    @Override
    public String getLoggedUsername() throws IntranetException {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();

        if (authentication == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        if (authentication.getPrincipal() instanceof String string) {
            return string;
        }

        if (authentication.getPrincipal() instanceof AuthenticatedUser authenticatedUser) {
            return authenticatedUser.getUsername();
        }

        throw new IntranetException(ErroresEnum.UNAUTHORIZED);
    }

    @Override
    public Integer getLoggedIdCia() throws IntranetException {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();

        if (authentication == null) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED);
        }

        if (authentication.getPrincipal() instanceof String string) {
            return Integer.valueOf(string);
        }

        if (authentication.getPrincipal() instanceof AuthenticatedUser authenticatedUser) {
            return authenticatedUser.getUid();
        }

        throw new IntranetException(ErroresEnum.UNAUTHORIZED);
    }
}