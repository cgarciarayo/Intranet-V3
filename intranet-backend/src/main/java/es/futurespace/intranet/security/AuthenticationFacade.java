package es.futurespace.intranet.security;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;

public interface AuthenticationFacade {
    String getLoggedUsername() throws IntranetException;

    Integer getLoggedIdCia() throws IntranetException;
}
