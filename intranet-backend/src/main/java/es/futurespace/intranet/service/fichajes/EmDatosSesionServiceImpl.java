package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.entity.fichajes.EmDatosSesion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.EmDatosSesionRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.constants.SesionConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
@Log4j2
public class EmDatosSesionServiceImpl implements EmDatosSesionService {

    private final EmDatosSesionRepository emDatosSesionRepository;

    private final EmpleadosRepository empleadosRepository;

    @Autowired
    public EmDatosSesionServiceImpl(EmpleadosRepository empleadosRepository,
                                    EmDatosSesionRepository emDatosSesionRepository) {
        this.empleadosRepository = empleadosRepository;
        this.emDatosSesionRepository = emDatosSesionRepository;
    }

    @Override
    public void updateUltimaFecha(String username) throws IntranetException {
        Integer idCiaEmpleado = empleadosRepository.findIdByEmail(username + SesionConstants.DOMINIO_FUTURE)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        emDatosSesionRepository.actualizarUltimaFechaAutenticacion(idCiaEmpleado);
    }

    @Override
    public boolean primeraIncorporacion(String username) throws IntranetException {
        Integer idCiaEmpleado = empleadosRepository.findIdByEmail(username + SesionConstants.DOMINIO_FUTURE)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        if (!emDatosSesionRepository.existsByEmpleado_IdCiaEmpleadoEquals(idCiaEmpleado) && idCiaEmpleado != null) {
            EmDatosSesion emDatosSesion = new EmDatosSesion();
            emDatosSesion.setIdCiaEmpleado(idCiaEmpleado);
            emDatosSesion.setHabilitada(SesionConstants.CUENTA_HABILITADA);
            emDatosSesion.setIniciosSesionFallidos(0);
            emDatosSesionRepository.save(emDatosSesion);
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
    public boolean updateInicioSesionFallidos(String username) throws IntranetException {
        Integer idCiaEmpleado = empleadosRepository.findIdByEmail(username + SesionConstants.DOMINIO_FUTURE)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

        Integer numeroIniciosFallidos = emDatosSesionRepository.obtenerIniciosSesionFallidos(idCiaEmpleado);
        Integer habilitada = emDatosSesionRepository.estaHabilitada(idCiaEmpleado);
        Date fechaDesbloqueo = null;

        if (numeroIniciosFallidos == null) numeroIniciosFallidos = 0;

        if (numeroIniciosFallidos <=SesionConstants.INICIOS_FALLIDOS_PERMITIDOS && habilitada != null && habilitada == SesionConstants.CUENTA_HABILITADA) {
            numeroIniciosFallidos++;
            emDatosSesionRepository.actualizarInicioSesionFallido(numeroIniciosFallidos, idCiaEmpleado);
            log.error(LogConstants.LOG_ERROR_INICIO_FALLIDO, username, numeroIniciosFallidos);
        } else if (numeroIniciosFallidos == (SesionConstants.INICIOS_FALLIDOS_PERMITIDOS + 1) && habilitada != null && habilitada == SesionConstants.CUENTA_HABILITADA) {
            fechaDesbloqueo = new Date(System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(SesionConstants.TIEMPO_BLOQUEO));
            emDatosSesionRepository.actualizarFechaDesbloqueo(fechaDesbloqueo, idCiaEmpleado);
            emDatosSesionRepository.actualizarHabilitada(SesionConstants.CUENTA_DESHABILITADA, idCiaEmpleado);
            log.error(LogConstants.LOG_ERROR_BLOQUEO_CUENTA, username, username, fechaDesbloqueo);

        } else if (numeroIniciosFallidos >= (SesionConstants.INICIOS_FALLIDOS_PERMITIDOS + 1) && habilitada != null && habilitada == SesionConstants.CUENTA_DESHABILITADA) {
            numeroIniciosFallidos++;
            emDatosSesionRepository.actualizarInicioSesionFallido(numeroIniciosFallidos, idCiaEmpleado);
            log.error(LogConstants.LOG_ERROR_CONTADOR_FALLOS, username, username, numeroIniciosFallidos);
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
    public boolean desbloqueaCuentaByUsername(String username) throws IntranetException {
        Integer idCiaEmpleado = empleadosRepository.findIdByEmail(username + SesionConstants.DOMINIO_FUTURE)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        Integer cuentaHabilitada = emDatosSesionRepository.estaHabilitada(idCiaEmpleado);
        Date fechaDesbloqueo = emDatosSesionRepository.obtenerFechaDesbloqueo(idCiaEmpleado);
        Integer iniciosSesionFallidos = emDatosSesionRepository.obtenerIniciosSesionFallidos(idCiaEmpleado);

        if (fechaDesbloqueo != null && cuentaHabilitada == SesionConstants.CUENTA_DESHABILITADA && fechaDesbloqueo.before(new Date(System.currentTimeMillis()))) {
            // Inicio de sesion correcto con la cuenta bloqueada posterior a la fecha de desbloqueo
            emDatosSesionRepository.actualizarHabilitada(SesionConstants.CUENTA_HABILITADA, idCiaEmpleado);  // Se habilita la cuenta
            emDatosSesionRepository.actualizarInicioSesionFallido(0, idCiaEmpleado);     // Se resetean los inicios de sesion
            log.info(LogConstants.LOG_INFO_CUENTA, username, username);
            return true;
        } else if ((cuentaHabilitada == SesionConstants.CUENTA_HABILITADA) && (iniciosSesionFallidos <= 3)) {
            // Inicio de sesion correcto con la cuenta desbloqueada
            emDatosSesionRepository.actualizarInicioSesionFallido(0, idCiaEmpleado);     // Se resetean los inicios de sesion
            return true;
        } else {
            // Inicio de sesion correcto con la cuenta bloqueada anterior a la fecha de desbloqueo
            emDatosSesionRepository.actualizarInicioSesionFallido((iniciosSesionFallidos + 1), idCiaEmpleado);
        }
        return false;
    }

}
