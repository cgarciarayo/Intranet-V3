package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.repository.fichajes.EmDatosSesionRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.utils.constants.Constants;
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
        return emDatosSesionRepository.getUltimoInicioSesion(idCiaEmpleado);
    }

    @Override
    public void updateUltimaFecha(String username) {
        Integer idCiaEmpleado = empleadosRepository.findIdByEmail(username + Constants.DOMINIO_FUTURE).get(0);
        emDatosSesionRepository.updateUltimaFecha(idCiaEmpleado);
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
            Integer numeroIniciosFallidos = emDatosSesionRepository.getIniciosSesionFallidos(idCiaEmpleado);
            Integer habilitada = emDatosSesionRepository.getHabilitada(idCiaEmpleado);
            Date fechaDesbloqueo = null;

            if (numeroIniciosFallidos == null) numeroIniciosFallidos = 0;

            if (numeroIniciosFallidos <= Constants.INICIOS_FALLIDOS_PERMITIDOS && habilitada == Constants.CUENTA_HABILITADA) {
                numeroIniciosFallidos++;
                emDatosSesionRepository.updateInicioSesionFallido(numeroIniciosFallidos, idCiaEmpleado);
                log.error("*****  Numero de inicios de sesion fallidos: {}  *****", numeroIniciosFallidos);
            }
            if (numeroIniciosFallidos == (Constants.INICIOS_FALLIDOS_PERMITIDOS + 1) && habilitada == Constants.CUENTA_HABILITADA) {
                fechaDesbloqueo = new Date(System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(Constants.TIEMPO_BLOQUEO));
                emDatosSesionRepository.updateFechaDesbloqueo(fechaDesbloqueo, idCiaEmpleado);
                emDatosSesionRepository.updateHabilitada(Constants.CUENTA_DESHABILITADA, idCiaEmpleado);
                log.error("*****  Se le ha bloqueado la cuenta al usuario {} hasta el {} " +
                        "por superar el numero de inicios de sesion permitidos *****", username, fechaDesbloqueo);

            } else if (numeroIniciosFallidos >= (Constants.INICIOS_FALLIDOS_PERMITIDOS + 1) && habilitada == Constants.CUENTA_DESHABILITADA) {
                numeroIniciosFallidos++;
                emDatosSesionRepository.updateInicioSesionFallido(numeroIniciosFallidos, idCiaEmpleado);
                log.error("*****  El usuario {} tiene la cuenta bloqueada, numero de inicios de sesion fallidos: {}", username, numeroIniciosFallidos);
            }
        } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
            log.error("El usuario {} no existe en la base de datos: {}", username, indexOutOfBoundsException.getMessage());
            return false;
        } catch (BadCredentialsException badCredentialsException) {
            log.error("Credenciales incorrectas ****");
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
        Integer cuentaHabilitada = emDatosSesionRepository.getHabilitada(idCiaEmpleado);
        Date fechaDesbloqueo = emDatosSesionRepository.getFechaDesbloqueo(idCiaEmpleado);

        if (fechaDesbloqueo != null && cuentaHabilitada == Constants.CUENTA_DESHABILITADA && idCiaEmpleado != null
                && fechaDesbloqueo.before(new Date(System.currentTimeMillis()))) {
            // Inicio de sesion correcto con la cuenta bloqueada posterior a la fecha de desbloqueo
            emDatosSesionRepository.updateHabilitada(Constants.CUENTA_HABILITADA, idCiaEmpleado);  // Se habilita la cuenta
            emDatosSesionRepository.updateInicioSesionFallido(0, idCiaEmpleado);     // Se resetean los inicios de sesion
            log.info("*****  El usuario {} tiene la cuenta habilitada  *****", username);
            return true;
        } else if ((cuentaHabilitada == Constants.CUENTA_HABILITADA) && (emDatosSesionRepository.getIniciosSesionFallidos(idCiaEmpleado) <= 3)) {
            // Inicio de sesion correcto con la cuenta desbloqueada
            emDatosSesionRepository.updateInicioSesionFallido(0, idCiaEmpleado);     // Se resetean los inicios de sesion
            return true;
        } else {
            // Inicio de sesion correcto con la cuenta bloqueada anterior a la fecha de desbloqueo
            Integer iniciosSesionFallidos = emDatosSesionRepository.getIniciosSesionFallidos(idCiaEmpleado);
            emDatosSesionRepository.updateInicioSesionFallido((iniciosSesionFallidos + 1), idCiaEmpleado);
        }
        return false;
    }

}
