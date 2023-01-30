package es.futurespace.intranet.security;

import es.futurespace.intranet.exception.IntranetException;

public interface IAuthenticationFacade {
    String getLoggedUsername() throws IntranetException;

    Integer getLoggedIdCia() throws IntranetException;
}
