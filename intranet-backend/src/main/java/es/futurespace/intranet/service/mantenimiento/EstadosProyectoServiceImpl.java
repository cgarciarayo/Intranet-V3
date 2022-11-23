package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.EstadosProyectoOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EstadosProyectoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.constants.Constants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.EstadosProyectoEnum.*;

@Service
public class EstadosProyectoServiceImpl implements EstadosProyectoService {

    private static final Logger log = FsLogManager.getLogger(EstadosProyectoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();


    private final EstadosProyectoRepository estadosProyectoRepository;

    @Autowired
    public EstadosProyectoServiceImpl(EstadosProyectoRepository estadosProyectoRepository) {
        this.estadosProyectoRepository = estadosProyectoRepository;
    }

    /**
     * método que devuelve una lista con todos los estadosProyecto. El parametro booleano que define
     * si se devuelven todos los estadosProyecto o solo los activos
     *
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @param filterActive parametro booleano que define si se devuelven todos los estadosProyecto o solo los activos
     * @return la lista de estadosProyecto con status 200 (OK)
     */
    @Override
    public List<CtEstadosProyecto> getAllEstadosProyecto(String userLoggedIn, boolean filterActive) {
        try {
            EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();
            List<CtEstadosProyecto> ctEstadosProyectoList = estadosProyectoCache.getAllEstadosProyecto(filterActive);
            return ctEstadosProyectoList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que devuelve una lista con los estados de proyecto que corresponden a un proyecto activo o a cualquier
     * proyecto
     *
     * @param userLoggedIn usuario que está realizando la operación
     * @param filterActive booleano para indicar si se quieren solo los estados para proyectos activos (true) o los
     *                     estados para todos los proyectos (false).
     * @return la lista de estadosProyecto
     */
    @Override
    public List<CtEstadosProyecto> getEstadosProyectoForActiveProjectsOrAllProjects(String userLoggedIn, boolean filterActive) {
        List<CtEstadosProyecto> estadosProyectoList = new ArrayList<>();
        try {
            estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(PROPUESTA.getIdEstadoProyecto()));
            estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(PEDIDO.getIdEstadoProyecto()));
            estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(ACUERDO.getIdEstadoProyecto()));
            if (!filterActive) {
                estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(FINALIZADO.getIdEstadoProyecto()));
                estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(CIERRE.getIdEstadoProyecto()));
                estadosProyectoList.add(estadosProyectoRepository.getEstadoProyectoById(PERDIDA.getIdEstadoProyecto()));
            }
            return estadosProyectoList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que crea un nuevo estadosProyecto dado de alta en la base de datos
     *
     * @param ctEstadosProyecto estadosProyecto que se va a insertar en la base de datos
     * @param userLoggedIn      usuario persistido en sesion (usuario logeado)
     * @return el estadosProyecto insertadi con status 200 (OK)
     * @throws Exception si no se puede crear el estadosProyecto (nombre nulo o ya existe)
     */
    @Override
    public CtEstadosProyecto createEstadosProyecto(CtEstadosProyecto ctEstadosProyecto, String userLoggedIn) throws Exception {
        try {
            EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();
            String nombre = ctEstadosProyecto.getNombre();
            //validacion
            validateNameEstadosProyecto(nombre, userLoggedIn);
            validateNameEstadosProyectoNotExists(estadosProyectoCache, nombre, userLoggedIn);
            //añadimos el usuario creación al objeto
            ctEstadosProyecto.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            ctEstadosProyecto = estadosProyectoRepository.save(ctEstadosProyecto);
            estadosProyectoCache.reconfigure();
            return ctEstadosProyecto;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un estadosProyecto
     *
     * @param ctEstadosProyecto estadosProyecto modificado para actualizar en Base de datos
     * @param userLoggedIn      usuario persistido en sesión (usuario logeado)
     * @return el estadosProyecto modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre nulo o ya existe)
     */
    @Override
    public CtEstadosProyecto updateEstadosProyecto(CtEstadosProyecto ctEstadosProyecto, String userLoggedIn) throws Exception {
        try {
            EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();
            Integer idEstadoProyecto = ctEstadosProyecto.getIdEstadoProyecto();
            String nombre = ctEstadosProyecto.getNombre();
            CtEstadosProyecto result = estadosProyectoCache.getEstadosProyectoById(ctEstadosProyecto.getIdEstadoProyecto());
            if (result == null) {
                throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND_TO_UPDATE);
            }
            //validacion
            validateidEstadoProyecto(idEstadoProyecto, userLoggedIn);
            validateNameEstadosProyecto(nombre, userLoggedIn);
            validateNameEstadosProyectoNotExists(estadosProyectoCache, nombre, userLoggedIn);
            //setteamos el id del usuario de modificación
            ctEstadosProyecto.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
            estadosProyectoRepository.updateEstadosProyecto(
                    ctEstadosProyecto.getIdEstadoProyecto(),
                    ctEstadosProyecto.getNombre(),
                    ctEstadosProyecto.getIdCiaUsuarioModi());
            estadosProyectoCache.reconfigure();
            return ctEstadosProyecto;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para dar de baja un estadosProyecto  sin borrarlo de la base de datos
     *
     * @param idEstadoProyecto id del estadosProyecto al que se quiere dar de baja
     * @param userLoggedIn     usuario persistido en sesión (usuario logeado)
     * @return el estadosProyecto dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un estadosProyecto porque no exista
     */
    @Override
    public CtEstadosProyecto bajaEstadosProyecto(Integer idEstadoProyecto, String userLoggedIn) throws Exception {
        try {
            EstadosProyectoOnStartupCache estadosProyectoCache = EstadosProyectoOnStartupCache.getInstance();
            CtEstadosProyecto ctEstadosProyecto = estadosProyectoCache.getEstadosProyectoById(idEstadoProyecto);
            if (ctEstadosProyecto == null) {
                log.error("[{}] Intentando dar de baja un EstadosProyecto con id[{}] no existente. Lanzando {}",
                        userLoggedIn, idEstadoProyecto, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND);
            }
            validateidEstadoProyecto(idEstadoProyecto, userLoggedIn);
            ctEstadosProyecto.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            estadosProyectoRepository.dischargeEstadosProyecto(
                    ctEstadosProyecto.getIdEstadoProyecto(),
                    ctEstadosProyecto.getFechaBaja(),
                    ctEstadosProyecto.getIdCiaUsuarioBaja());
            estadosProyectoCache.reconfigure();
            return ctEstadosProyecto;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para validar que el nombre de un estadosProyecto no sea nulo
     *
     * @param nombre       nombre de un estadosProyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre es nulo
     */
    private void validateNameEstadosProyecto(String nombre, String userLoggedIn) throws IntranetException {
        if (nombre == null) {
            log.error("[{}] El campo nombre no esta especificado. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NAME_NULL);
        }
        if (nombre.length() >= 50) {
            log.error("[{}] EstadosProyecto con nombre[{}] demasiado largo. Nombre no puede conetener mas de 50 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(), nombre, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    /**
     * Método para validar que el id de un estadosProyecto no sea nulo
     *
     * @param idEstadoProyecto id del estadosProyecto
     * @param userLoggedIn     usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateidEstadoProyecto(Integer idEstadoProyecto, String userLoggedIn) throws IntranetException {
        if (idEstadoProyecto == null) {
            log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_ESTADOS_PROYECTO);
        }
    }

    /**
     * Método para validar si el nombre de un estadosProyecto que se va a modificar ya existe en un estadosProyecto no dado de baja
     *
     * @param estadosProyectoCache lista con todos los estadosProyecto en caché
     * @param nombre               nombre del estadosProyecto
     * @param userLoggedIn         usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el estadoProyecto ya existe
     */
    private void validateNameEstadosProyectoNotExists(EstadosProyectoOnStartupCache estadosProyectoCache, String nombre,
                                                      String userLoggedIn) throws IntranetException {
        CtEstadosProyecto ctEstadosProyecto = estadosProyectoCache.getEstadosProyectoByName(nombre);
        if (ctEstadosProyecto != null && ctEstadosProyecto.getFechaBaja() == null) {
            log.error("[{}] estadosProyecto con nombre[{}] ya existe. Lanzando {}",
                    userLoggedIn, nombre, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_ALREADY_EXISTS);
        }
    }
}
