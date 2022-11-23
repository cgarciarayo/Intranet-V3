package es.futurespace.intranet.service.fichajes;

import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public interface EmDatosSesionService {
    Date getUltimoInicioSesion(Integer idCiaEmpleado);

    void updateUltimaFecha(String username);

    boolean primeraIncorporacion(String username);

    boolean updateInicioSesionFallidos(String username);

    boolean desbloqueaCuentaByUsername(String username);
}
