package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.exception.IntranetException;
import org.springframework.stereotype.Service;

@Service
public interface EmDatosSesionService {

    void updateUltimaFecha(String username) throws IntranetException;

    boolean primeraIncorporacion(String username) throws IntranetException;

    boolean updateInicioSesionFallidos(String username) throws IntranetException;

    boolean desbloqueaCuentaByUsername(String username) throws IntranetException;
}
