package es.futurespace.intranet.security;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.beans.factory.annotation.Autowired;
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

        if (authentication.getPrincipal() instanceof String) {
            return (String) authentication.getPrincipal();
        }

        if (authentication.getPrincipal() instanceof AuthenticatedUser) {
            return ((AuthenticatedUser) authentication.getPrincipal()).getUsername();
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

        if (authentication.getPrincipal() instanceof String) {
            return (Integer) authentication.getPrincipal();
        }

        if (authentication.getPrincipal() instanceof AuthenticatedUser) {
            return ((AuthenticatedUser) authentication.getPrincipal()).getUid();
        }

        throw new IntranetException(ErroresEnum.UNAUTHORIZED);
    }
}
