package es.futurespace.intranet.service.fichajes;

import org.springframework.stereotype.Service;

import java.util.Date;
@Service
public interface EmDatosSesionService {
    Date getUltimoInicioSesion(Integer idCiaEmpleado);
    void updateUltimaFecha(Integer idCiaEmpleado);
    void primeraIncorporacion(Integer idCiaEmpleado);
    void updateInicioSesionFallidos(Integer idCiaEmpleado);
    void desbloqueaCuenta(Integer idCiaEmpleado);
}
