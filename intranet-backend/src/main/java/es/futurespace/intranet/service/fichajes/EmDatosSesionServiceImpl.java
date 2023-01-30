package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.repository.fichajes.EmDatosSesionRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class EmDatosSesionServiceImpl implements EmDatosSesionService {


    private static final Logger log = FsLogManager.getLogger(EmDatosSesionServiceImpl.class);

    private final EmDatosSesionRepository emDatosSesionRepository;

    private final EmpleadosRepository empleadosRepository;

    @Autowired
    public EmDatosSesionServiceImpl(EmpleadosRepository empleadosRepository,
                                    EmDatosSesionRepository emDatosSesionRepository) {
        this.empleadosRepository = empleadosRepository;
        this.emDatosSesionRepository = emDatosSesionRepository;
    }

    @Override
    public Date getUltimoInicioSesion(Integer idCiaEmpleado) {
        return emDatosSesionRepository.obtenerUltimoInicioSesion(idCiaEmpleado);
    }

    @Override
    public void updateUltimaFecha(String username) {
        Integer idCiaEmpleado = empleadosRepository.findIdByEmail(username + Constants.DOMINIO_FUTURE).get(0);
        emDatosSesionRepository.actualizarUltimaFechaAutenticacion(idCiaEmpleado);
    }

    @Override
    public boolean primeraIncorporacion(String username) {
        Integer idCiaEmpleado = empleadosRepository.findIdByEmail(username + Constants.DOMINIO_FUTURE).get(0);
        if (!emDatosSesionRepository.existsByEmpleado_IdCiaEmpleadoEquals(idCiaEmpleado) && idCiaEmpleado != null) {
            emDatosSesionRepository.primeraIncorporacion(idCiaEmpleado);
            return true;
        }
        return false;
    }

    /**
     * Este método actualiza el número de intentos fallidos de inicio de sesión hasta 10, deshabilita el usuario, y
     * determina una fecha de desbloqueo, a partir de la cual, se podrá volver a iniciar sesión.
     *
     * @param username
     */
    @Override
    public boolean updateInicioSesionFallidos(String username) {
        try {
            Integer idCiaEmpleado = empleadosRepository.findIdByEmail(username + Constants.DOMINIO_FUTURE).get(0);
            Integer numeroIniciosFallidos = emDatosSesionRepository.obtenerIniciosSesionFallidos(idCiaEmpleado);
            Integer habilitada = emDatosSesionRepository.estaHabilitada(idCiaEmpleado);
            Date fechaDesbloqueo = null;

            if (numeroIniciosFallidos == null) numeroIniciosFallidos = 0;

            if (numeroIniciosFallidos <= Constants.INICIOS_FALLIDOS_PERMITIDOS && habilitada == Constants.CUENTA_HABILITADA) {
                numeroIniciosFallidos++;
                emDatosSesionRepository.actualizarInicioSesionFallido(numeroIniciosFallidos, idCiaEmpleado);
                log.error(LogConstants.LOG_ERROR_INICIO_FALLIDO, numeroIniciosFallidos);
            }
            if (numeroIniciosFallidos == (Constants.INICIOS_FALLIDOS_PERMITIDOS + 1) && habilitada == Constants.CUENTA_HABILITADA) {
                fechaDesbloqueo = new Date(System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(Constants.TIEMPO_BLOQUEO));
                emDatosSesionRepository.actualizarFechaDesbloqueo(fechaDesbloqueo, idCiaEmpleado);
                emDatosSesionRepository.actualizarHabilitada(Constants.CUENTA_DESHABILITADA, idCiaEmpleado);
                log.error(LogConstants.LOG_ERROR_BLOQUEO_CUENTA, username, fechaDesbloqueo);

            } else if (numeroIniciosFallidos >= (Constants.INICIOS_FALLIDOS_PERMITIDOS + 1) && habilitada == Constants.CUENTA_DESHABILITADA) {
                numeroIniciosFallidos++;
                emDatosSesionRepository.actualizarInicioSesionFallido(numeroIniciosFallidos, idCiaEmpleado);
                log.error(LogConstants.LOG_ERROR_CONTADOR_FALLOS, username, numeroIniciosFallidos);
            }
        } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
            log.error(LogConstants.LOG_ERROR_USER_NOT_EXIST, username, indexOutOfBoundsException.getMessage());
            return false;
        } catch (BadCredentialsException badCredentialsException) {
            log.error(LogConstants.LOG_ERROR_CRED_FALLO);
            return false;
        }
        return true;
    }

    /**
     * Método que comprueba si la cuenta está habilitada o no, y si el tiempo actual es posterior al tiempo de desbloqueo,
     * en caso de que la cuenta este deshabilitada. habilitada = 0 [Cuenta deshabilitada] y habilitada = 1 [Cuenta habilitada]
     *
     * @param username Nombre de usuario
     */
    @Override
    public boolean desbloqueaCuentaByUsername(String username) {
        Integer idCiaEmpleado = empleadosRepository.findIdByEmail(username + Constants.DOMINIO_FUTURE).get(0);
        Integer cuentaHabilitada = emDatosSesionRepository.estaHabilitada(idCiaEmpleado);
        Date fechaDesbloqueo = emDatosSesionRepository.obtenerFechaDesbloqueo(idCiaEmpleado);

        if (fechaDesbloqueo != null && cuentaHabilitada == Constants.CUENTA_DESHABILITADA && idCiaEmpleado != null
                && fechaDesbloqueo.before(new Date(System.currentTimeMillis()))) {
            // Inicio de sesion correcto con la cuenta bloqueada posterior a la fecha de desbloqueo
            emDatosSesionRepository.actualizarHabilitada(Constants.CUENTA_HABILITADA, idCiaEmpleado);  // Se habilita la cuenta
            emDatosSesionRepository.actualizarInicioSesionFallido(0, idCiaEmpleado);     // Se resetean los inicios de sesion
            log.info(LogConstants.LOG_INFO_CUENTA, username);
            return true;
        } else if ((cuentaHabilitada == Constants.CUENTA_HABILITADA) && (emDatosSesionRepository.obtenerIniciosSesionFallidos(idCiaEmpleado) <= 3)) {
            // Inicio de sesion correcto con la cuenta desbloqueada
            emDatosSesionRepository.actualizarInicioSesionFallido(0, idCiaEmpleado);     // Se resetean los inicios de sesion
            return true;
        } else {
            // Inicio de sesion correcto con la cuenta bloqueada anterior a la fecha de desbloqueo
            Integer iniciosSesionFallidos = emDatosSesionRepository.obtenerIniciosSesionFallidos(idCiaEmpleado);
            emDatosSesionRepository.actualizarInicioSesionFallido((iniciosSesionFallidos + 1), idCiaEmpleado);
        }
        return false;
    }

}
