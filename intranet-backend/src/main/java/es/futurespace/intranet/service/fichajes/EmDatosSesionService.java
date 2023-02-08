package es.futurespace.intranet.service.fichajes;

import org.springframework.stereotype.Service;

@Service
public interface EmDatosSesionService {

    void updateUltimaFecha(String username);

    boolean primeraIncorporacion(String username);

    boolean updateInicioSesionFallidos(String username);

    boolean desbloqueaCuentaByUsername(String username);
}
