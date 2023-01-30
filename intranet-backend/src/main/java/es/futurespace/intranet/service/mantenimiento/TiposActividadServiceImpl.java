package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoActividadOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.TiposActividadRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.constants.LogConstants.ERROR_LOG;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

/**
 * Servicio de la Interfaz TiposActividadService
 */
@Service
public class TiposActividadServiceImpl implements TiposActividadService {

    private static final Logger log = FsLogManager.getLogger(TiposActividadServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();


    private final TiposActividadRepository tiposActividadRepository;

    @Autowired
    public TiposActividadServiceImpl(TiposActividadRepository tiposActividadRepository) {
        this.tiposActividadRepository = tiposActividadRepository;
    }

    /**
     * Método para dar de alta un nuevo ctTiposActividad
     *
     * @param ctTiposActividad ctTiposActividad que se va a insertar en Base de Datos
     * @param userLoggedIn     usuario persistido en sesión (usuario logeado)
     * @return el ctTiposActividad que se da de alta
     * @throws Exception en el caso de que no se pueda dar de alta (nombre nulo o repetido)
     */
    @Override
    public CtTiposActividad createTipoActividad(CtTiposActividad ctTiposActividad, String userLoggedIn) throws IntranetException {
        try {
            log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, ctTiposActividad);
            TipoActividadOnStartupCache tipoActividadCache = TipoActividadOnStartupCache.getInstance();

            // validacion
            String nombre = ctTiposActividad.getNombre();
            validateName(nombre, userLoggedIn);
            log.debug(LogConstants.LOG_TACTIV_SEARCH, userLoggedIn, nombre);
            if (tipoActividadCache.getTipoActividadByName(nombre) != null) {
                log.error(LogConstants.LOG_TACTIV_EXIST,
                        userLoggedIn, nombre, ctTiposActividad.getIdTipoActividad(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_ALREADY_EXISTS);
            }

            //añadimos usuario y fecha de creación al objeto
            ctTiposActividad.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            ctTiposActividad = tiposActividadRepository.save(ctTiposActividad);
            log.debug(LogConstants.LOG_CT_TACTIV, userLoggedIn, ctTiposActividad);
            tipoActividadCache.reconfigure();

            return ctTiposActividad;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(e);
        }
    }

    /**
     * Método para actualizar un ctTiposActividad
     *
     * @param ctTiposActividad ctTiposActividad modificado para actualizar en Base de datos
     * @param userLoggedIn     usuario persistido en sesión (usuario logeado)
     * @return el ctTiposActividad modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre nulo o repetido)
     */
    @Override
    public CtTiposActividad updateTipoActividad(CtTiposActividad ctTiposActividad, String userLoggedIn) throws IntranetException {
        try {
            log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, ctTiposActividad);
            TipoActividadOnStartupCache tipoActividadCache = TipoActividadOnStartupCache.getInstance();
            Integer idTipoActividad = ctTiposActividad.getIdTipoActividad();
            String nombre = ctTiposActividad.getNombre();
            CtTiposActividad result = tipoActividadCache.getTipoActividadById(idTipoActividad);
            if (result == null) {
                throw new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_NOT_FOUND_TO_UPDATE);
            }
            //validacion
            validateName(nombre, userLoggedIn);
            validateNameExists(tipoActividadCache, idTipoActividad, nombre, userLoggedIn);
            log.debug(LogConstants.LOG_UPDATE_TACTIV_ID, userLoggedIn, ctTiposActividad.getIdTipoActividad());

            if (!ctTiposActividad.getNombre().equals(result.getNombre())) {
                result.setNombre(nombre);
            }

            Integer usuarioModificacion = SecurityUtils.getCurrentUserUidCia();

            tiposActividadRepository.updateTipoActividad(
                    ctTiposActividad.getIdTipoActividad(),
                    ctTiposActividad.getNombre(),
                    usuarioModificacion
            );
            log.debug(LogConstants.LOG_CT_TACTIV, userLoggedIn, ctTiposActividad);

            tipoActividadCache.reconfigure();

            Optional<CtTiposActividad> tiposActividadReturn = tiposActividadRepository.findById(result.getIdTipoActividad());

            return tiposActividadReturn.orElseGet(CtTiposActividad::new);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(e);
        }
    }

    /**
     * Método para dar de baja un tipoActividad
     *
     * @param idTipoActividad id del tipoActividad al que se quiere dar de baja
     * @param userLoggedIn    usuario persistido en sesión (usuario logeado)
     * @return el tipoActividad dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un tipoActividad porque no exista
     */
    @Override
    public CtTiposActividad bajaTipoActividad(Integer idTipoActividad, String userLoggedIn) throws Exception {
        try {
            TipoActividadOnStartupCache tipoActividadOnStartupCache = TipoActividadOnStartupCache.getInstance();
            CtTiposActividad ctTiposActividad = tipoActividadOnStartupCache.getTipoActividadById(idTipoActividad);
            if (ctTiposActividad == null) {
                log.error(LogConstants.LOG_TRY_BAJA_TACTIV,
                        userLoggedIn, idTipoActividad, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_NOT_FOUND);
            }
            log.debug(LogConstants.LOG_BAJA_TACTIV, userLoggedIn, idTipoActividad);

            ctTiposActividad.setFechaBaja(new Date(System.currentTimeMillis()));
            ctTiposActividad.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            tiposActividadRepository.save(ctTiposActividad);
            log.debug(LogConstants.LOG_BAJA_TACTIV_MOD,
                    userLoggedIn, idTipoActividad, ctTiposActividad.getIdCiaUsuarioModi(), ctTiposActividad.getFechaBaja());

            tipoActividadOnStartupCache.reconfigure();

            return ctTiposActividad;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(e);
        }
    }

    /**
     * Método que obtiene una lista con todos los tipoActividad de la Base de Datos
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @param filterActive booleano que indica si tiene que filtrar por activos
     * @return la lista de tipoActividad
     */
    @Override
    public List<CtTiposActividad> getAllTipoActividad(String userLoggedIn, boolean filterActive) throws IntranetException {
        try {
            TipoActividadOnStartupCache tipoActividadCache = TipoActividadOnStartupCache.getInstance();
            List<CtTiposActividad> ctTiposActividadList = tipoActividadCache.getAllTipoActividad();
            log.debug(LogConstants.LOG_CT_TACTIV_SIZE, userLoggedIn, ctTiposActividadList.size());
            if (log.isTraceEnabled()) {
                ctTiposActividadList.forEach(e -> log.trace(LogConstants.LOG_DEBUG_IN, userLoggedIn, e));
            }
            return ctTiposActividadList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(e);
        }
    }

    /**
     * Método que obtiene una lista con todos los tipoActividad de la Base de Datos
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de tipoActividad
     */
    @Override
    public List<CtTiposActividad> getAllTipoActividadIA(String userLoggedIn) throws IntranetException {
        try {
            List<CtTiposActividad> ctTiposActividadList = tiposActividadRepository.findTiposActividadIA();
            log.debug(LogConstants.LOG_CT_TACTIV_SIZE, userLoggedIn, ctTiposActividadList.size());
            if (log.isTraceEnabled()) {
                ctTiposActividadList.forEach(e -> log.trace(LogConstants.LOG_DEBUG_IN, userLoggedIn, e));
            }
            return ctTiposActividadList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(e);
        }
    }

    /**
     * Método que obtiene una lista con tipoActividad de la Base de Datos que no tengan fechaBaja
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @param filterActive booleano que indica si tiene que filtrar por activos
     * @return la lista de tipoActividad
     */
    @Override
    public List<CtTiposActividad> getTipoActividadActivas(String userLoggedIn, boolean filterActive) throws IntranetException {
        try {
            List<CtTiposActividad> ctTiposActividadList = tiposActividadRepository.findTiposActividadActivos();
            log.debug(LogConstants.LOG_CT_TACTIV_SIZE, userLoggedIn, ctTiposActividadList.size());
            if (log.isTraceEnabled()) {
                ctTiposActividadList.forEach(e -> log.trace(LogConstants.LOG_DEBUG_IN, userLoggedIn, e));
            }
            return ctTiposActividadList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(e);
        }
    }

    /**
     * Método que obtiene un tipoActividad en función del idTipoActividad pasado por parámetro
     *
     * @param idTipoActividad id del tipoActividad que se quiere obtener
     * @param userLoggedIn    usuario persistido en sesión (usuario logeado)
     * @return el tipoActividad que coincide con el idTipoActividad pasado por parámetro
     * @throws IntranetException si no encuentra el tipoActividad
     */
    @Override
    public CtTiposActividad getTipoActividad(Integer idTipoActividad, String userLoggedIn) throws IntranetException {
        try {
            TipoActividadOnStartupCache tipoActividadCache = TipoActividadOnStartupCache.getInstance();
            //validacion
            validateId(idTipoActividad, userLoggedIn);
            CtTiposActividad ctTiposActividad = tipoActividadCache.getTipoActividadById(idTipoActividad);
            log.debug(LogConstants.LOG_CT_TACTIV, ctTiposActividad);
            if (ctTiposActividad == null) {
                log.error(LogConstants.LOG_CT_TACTIV_IDNULL, userLoggedIn, idTipoActividad,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_NOT_FOUND);
            }
            return ctTiposActividad;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(e);
        }
    }

    /**
     * Método que obtiene una lista con los tipoActividad 20 y 21
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de tipoActividad con id 20 y 21
     */
    public List<CtTiposActividad> getAllTipoActividadIQA(String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_DEBUG_GET_IQA);
        List<Integer> idProNoSeleccionables = new ArrayList<>();
        idProNoSeleccionables.add((int) 20L);
        idProNoSeleccionables.add((int) 21L);
        try {
            TipoActividadOnStartupCache tipoActividadCache = TipoActividadOnStartupCache.getInstance();
            return tipoActividadCache.getTipoActividadByIdTipoActIsNotInList(idProNoSeleccionables);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(e);
        }
    }

    @Override
    public CtTiposActividad altaTiposActividad(CtTiposActividad tipoActividad, String userLoggedIn) throws IntranetException {
        try {

            CtTiposActividad oldTipoActividad = tiposActividadRepository.findById(tipoActividad.getIdTipoActividad()).get();

            if(tipoActividad != null){
                //actualizamos fecha de alta y de baja ,insertamos última fecha de modificación y el usuario que la está realizando
                oldTipoActividad.setFechaBaja(null);
                oldTipoActividad.setIdCiaUsuarioBaja(null);
                oldTipoActividad.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                oldTipoActividad.setFechaAlta(new Date(System.currentTimeMillis()));
                tiposActividadRepository.save(oldTipoActividad);

                log.debug(LogConstants.LOG_CTTIPOSDESARROLLO_ALTA, userLoggedIn, tipoActividad, tipoActividad.getIdCiaUsuarioAlta(), tipoActividad.getFechaAlta());
                return oldTipoActividad;
            }else{
                log.error(LogConstants.LOG_TIPOACTIVIDAD_NOT_EXIST, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND_TO_UPDATE);
            }



        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que obtiene una lista con los tipoActividad 1 y 21
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de tipoActividad con id 1 y 21
     */
    public List<CtTiposActividad> getAllTipoActividadIQAFuture(String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_DEBUG_GET_IQA_FUTURE);
        List<Integer> idProNoSeleccionables = new ArrayList<>();
        idProNoSeleccionables.add((int) 1L);
        idProNoSeleccionables.add((int) 21L);
        try {
            TipoActividadOnStartupCache tipoActividadCache = TipoActividadOnStartupCache.getInstance();
            return tipoActividadCache.getTipoActividadByIdTipoActIsNotInList(idProNoSeleccionables);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(e);
        }
    }

    /**
     * Método que obtiene todos los tipoActividad para el proyecto 0 incluyendo Vacaciones
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de tipoActividad con id 21
     */
    public List<CtTiposActividad> getAllTipoActividadIQAFutureLargoPlazo(String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_DEBUG_GET_IQA_FUTURE2);
        List<Integer> idProNoSeleccionables = new ArrayList<>();
        idProNoSeleccionables.add((int) 21L);
        try {
            TipoActividadOnStartupCache tipoActividadCache = TipoActividadOnStartupCache.getInstance();
            return tipoActividadCache.getTipoActividadByIdTipoActIsNotInList(idProNoSeleccionables);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(e);
        }
    }

    /**
     * Método que obtiene la lista de actividades activas en un rango de fechas
     *
     * @param fechaInicio  Date fecha de incio  que selecciona el usuario
     * @param fechaFin     Date fecha de fin que selecciona el usuario
     * @param userUidCia   id del empleado de la empresa
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return listado de objetos CtTiposActividad con las actividades activas en un rango de fechas
     */
    public List<CtTiposActividad> getAllActiveActivityTypesOnDateRange(java.sql.Date fechaInicio, java.sql.Date fechaFin,
                                                                       Integer userUidCia, String userLoggedIn) throws IntranetException {
        List<CtTiposActividad> tiposActividad;
        try {
            tiposActividad = tiposActividadRepository.getAllActiveActivityTypesOnDateRange(fechaInicio, fechaFin);
            return tiposActividad;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw new IntranetException(e);
        }
    }


    /**
     * Método para validar que el nombre de un tipoActividad no sea nulo
     *
     * @param nombre       nombre de un tipoActividad
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre es nulo
     */
    public void validateName(String nombre, String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_NOMBRE_VALID, userLoggedIn, nombre);
        if (nombre == null) {
            log.error(LogConstants.LOG_NOMBRE_NOT_ESPECIFICADO, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
    }

    /**
     * Método para validar si el nombre de un tipoActividad que se va a modificar ya existe en un tipoActividad no dado de baja
     *
     * @param tipoActividadCache lista con todos los tipoActividad en caché
     * @param idTipoActividad    id del tipoActividad
     * @param nombre             nombre del tipoActividad
     * @param userLoggedIn       usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el tipoActividad ya existe
     */
    public void validateNameExists(TipoActividadOnStartupCache tipoActividadCache, Integer idTipoActividad, String nombre,
                                   String userLoggedIn) throws IntranetException {
        CtTiposActividad ctTiposActividad = tipoActividadCache.getTipoActividadByName(nombre);
        if (ctTiposActividad != null && nameExists(ctTiposActividad, nombre, idTipoActividad)) {
            log.error(LogConstants.LOG_CT_TACTIV_EXIST,
                    userLoggedIn, nombre, idTipoActividad, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_ALREADY_EXISTS);
        }
    }

    /**
     * Método que define si un nombre es válido
     *
     * @param ctTiposActividad el tipo de actividad que se quiere comprobar
     * @param nombre           el nuevo nombre del ctTiposActividad
     * @param idTipoActividad  id del ctTiposActividad
     * @return true si el nombre existe para un ctTiposActividad no dado de baja
     */
    private static boolean nameExists(CtTiposActividad ctTiposActividad, String nombre, Integer idTipoActividad) {
        return ctTiposActividad.getNombre().equals(nombre) && !ctTiposActividad.getIdTipoActividad().equals(idTipoActividad);
    }

    /**
     * Método para validar que el id de un tipoActividad no sea nulo
     *
     * @param idtipoActividad id del tipoActividad
     * @param userLoggedIn    usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el idTipoActividad no existe
     */
    public void validateId(Integer idtipoActividad, String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_ID_VALID, userLoggedIn, idtipoActividad);
        if (idtipoActividad == null) {
            log.error(LogConstants.LOG_ID_LESS, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_TIPO_ACTIVIDAD);
        }
    }
}
