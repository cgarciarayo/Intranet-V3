package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.UnidadesEjecucionOnStartupCache;
import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.enums.PuestosEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.constants.LogConstants.ERROR_LOG;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.RolesEnum.*;


/**
 * Clase que implementa interfaz UnidadesEjecucionService para la gestion de operaciones relativas a Unidades de Ejecucion
 */
@Service
public class UnidadesEjecucionServiceImpl implements UnidadesEjecucionService {

    private static final Logger log = FsLogManager.getLogger(UnidadesEjecucionServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();


    private final UnidadEjecucionRepository unidadEjecucionRepository;

    private final EmpleadosRepository empleadosRepository;

    @Autowired
    UnidadesEjecucionServiceImpl(UnidadEjecucionRepository unidadEjecucionRepository, EmpleadosRepository empleadosRepository) {
        this.unidadEjecucionRepository = unidadEjecucionRepository;
        this.empleadosRepository = empleadosRepository;
    }

    /**
     * Metodo para dar de alta una nueva unidad de ejecucion
     *
     * @param unidadEjecucion Unidad de ejecucion a insertar en Base de Datos
     * @param userLoggedIn    usuario persistido en sesion (usuario logeado)
     * @return la unidad de ejecucion dada de alta
     * @throws IntranetException en el caso de que no se pueda dar de alta
     */
    @Override
    public CtUnidadesEjecucion createUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion, String userLoggedIn) throws IntranetException {
        try {
            UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

            log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, unidadEjecucion);
            // validacion
            String nombre = unidadEjecucion.getNombre().toLowerCase();
            log.debug(LogConstants.LOG_UNEJEC_SEARCH, userLoggedIn, nombre);
            List<String> uEVerification = unidadEjecucionRepository.verification(nombre);
            validateNombre(nombre, userLoggedIn);
            if (uEVerification.contains(nombre)) {
                log.error(LogConstants.LOG_UNEJEC_EXIST,
                        userLoggedIn, nombre, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EU_ALREADY_EXISTS);

            } else if (unidadEjecucion.getIdCiaDirector() == null) {
                log.error(LogConstants.LOG_UNEJEC_DIRECTOR,
                        userLoggedIn, nombre, unidadEjecucion.getIdUnidadEjecucion());
                throw new IntranetException(ErroresEnum.ID_CIA_DIRECTOR_NULL);
            }
            unidadEjecucion = unidadEjecucionRepository.save(unidadEjecucion);
            unidadesEjecucionCache.reconfigure();

            log.debug(LogConstants.LOG_DEBUG_OUT, userLoggedIn, unidadEjecucion);
            return unidadEjecucion;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para actualizar una unidad de ejecucion
     *
     * @param unidadEjecucion CtUnidadesEjecucion para actualizar en Base de datos
     * @param userLoggedIn    usuario persistido en sesion (usuario logeado)
     * @return la unidad de ejecucion actualizada
     * @throws IntranetException en el caso de que no se pueda modificar
     */
    @Override
    public CtUnidadesEjecucion updateUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion, String userLoggedIn) throws IntranetException {
        try {
            UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

            log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, unidadEjecucion);
            //validacion
            validateNombre(unidadEjecucion.getNombre(), userLoggedIn);
            CtUnidadesEjecucion result = unidadesEjecucionCache.getUnidadEjecucionById(unidadEjecucion.getIdUnidadEjecucion());
            if (result == null) {
                log.error(LogConstants.LOG_UNEJEC_TRY_UPDATE, userLoggedIn,
                        IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EU_NOT_FOUND_TO_UPDATE);
            }
            log.debug(LogConstants.LOG_UNEJEC_UPDATE, userLoggedIn, unidadEjecucion.getIdUnidadEjecucion());

            if (!unidadEjecucion.getNombre().equals(result.getNombre())) {
                result.setNombre(unidadEjecucion.getNombre());
            }
            if (!unidadEjecucion.getIdCiaDirector().equals(result.getIdCiaDirector())) {
                result.setIdCiaDirector(unidadEjecucion.getIdCiaDirector());
            }
            if (unidadEjecucion.getIdCiaPM() == null || !unidadEjecucion.getIdCiaPM().equals(result.getIdCiaPM())) {
                result.setIdCiaPM(unidadEjecucion.getIdCiaPM());
            }

            //insertamos última fecha de modificación y el usuario que la está realizando
            result.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

            unidadEjecucionRepository.updateUnidadEjecucion(result.getIdUnidadEjecucion(), result.getNombre(),
                    result.getIdCiaDirector(), result.getIdCiaPM(), result.getIdCiaUsuarioModi());
            unidadesEjecucionCache.reconfigure();
            Optional<CtUnidadesEjecucion> unidadEjecucionReturn = unidadEjecucionRepository.findById(result.getIdUnidadEjecucion());

            log.debug(LogConstants.LOG_DEBUG_OUT, userLoggedIn, unidadEjecucion);
            return unidadEjecucionReturn.orElseGet(CtUnidadesEjecucion::new);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<CtUnidadesEjecucion> getAllUnits() {
        return unidadEjecucionRepository.findAll();
    }

    /**
     * Metodo que obtiene todas las unidades de ejecucion activas
     *
     * @param userLoggedIn String con el usuario logado
     * @return listado de objetos CtUnidadesEjecucion con las unidades de ejecucion activas
     */
    @Override
    public List<CtUnidadesEjecucion> getUnidadesEjecucionActivasList(String userLoggedIn) {
        try {
            List<CtUnidadesEjecucion> unidadEjecucionActiveList = unidadEjecucionRepository.searchActives();
            log.debug(LogConstants.LOG_EJECUACION_SIZE, userLoggedIn, unidadEjecucionActiveList.size());

            return unidadEjecucionActiveList;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene las unidades de ejecución activas en un período de tiempo
     *
     * @param userLoggedIn String con el usuario logado
     * @param fechaInicio  Date con la fecha de inicio que selecciona el usuario
     * @param fechaFin     Date con la fecha de final que selecciona el usuario
     * @param userUidCia   Integer con la id del empleado en la compañía
     * @return listado de objetos CtUnidadesEjecucion con las unidades de ejecución activas en el período seleccionado
     */
    public List<CtUnidadesEjecucion> getAllActiveExecutionUnitsOnDateRange(java.sql.Date fechaInicio,
                                                                           java.sql.Date fechaFin, Integer userUidCia,
                                                                           String userLoggedIn) {
        try {
            List<CtUnidadesEjecucion> unidadesEjecucion;

            unidadesEjecucion = unidadEjecucionRepository.getAllActiveExecutionUnitsOnDateRange(fechaInicio, fechaFin);
            log.debug(LogConstants.LOG_EJECUACION_SIZE, userLoggedIn, unidadesEjecucion.size());

            return unidadesEjecucion;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }


    }

    /**
     * Metodo que obtiene una lista con todos las unidades de ejecucion en formato no pageable
     *
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return la lista de CtUnidadesEjecucion
     * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion
     */
    @Override
    public List<CtUnidadesEjecucion> getAllUnidadesEjecucionNoPage(String userLoggedIn) throws IntranetException {
        try {
            UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

            List<CtUnidadesEjecucion> unidadEjecucionNoPage = unidadesEjecucionCache.getAllUnidadEjecucion();
            log.debug(LogConstants.LOG_UNEJEC_SIZE, userLoggedIn, unidadEjecucionNoPage.size());
            if (unidadEjecucionNoPage == null) {
                throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
            }
            return unidadEjecucionNoPage;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene una lista de Unidades Ejecucion con comprobación de si el usuario es ADMIN
     *
     * @param empleado     empleado sobre el que se realiza la busqueda
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return la lista de CtUnidadesEjecucion
     * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion
     */
    @Override
    public List<CtUnidadesEjecucion> listUnidadesEjecucionByUserAuthority(EmEmpleados empleado, String userLoggedIn) throws IntranetException {
        try {
            UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

            log.debug(LogConstants.LOG_COMPROBAR_ROL, userLoggedIn, empleado);
            List<CtUnidadesEjecucion> returnList;
            log.info(LogConstants.LOG_UNEJEC, userLoggedIn, RequestMethod.GET, empleado);
            returnList = unidadesEjecucionCache.getAllUnidadEjecucion();

            if (returnList == null) {
                throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
            }
            return returnList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que recupera una unidad de ejecucion a partir de su id
     *
     * @param id           id a partir del que realizar la busqueda de unidad de ejecucion
     * @param userLoggedIn String con el usuario logado
     * @return objeto CtUnidadesEjecucion con la informacion de la unidad de dejecucion solicitada
     * @throws IntranetException en el caso de que no pueda recuperarse la unidad de eejcucion
     */
    @Override
    public CtUnidadesEjecucion getUnidadEjecucionById(Integer id, String userLoggedIn) throws IntranetException {
        try {

            UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

            //validacion
            validateId(id, userLoggedIn);
            CtUnidadesEjecucion unidadEjecucion = unidadesEjecucionCache.getUnidadEjecucionById(id);
            log.debug(LogConstants.LOG_UNEJEC2, unidadEjecucion);
            if (unidadEjecucion == null) {
                log.error(LogConstants.LOG_UNEJEC_IDNULL, userLoggedIn, id,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
            }
            return unidadEjecucion;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene todos los id de unidades de ejecucion
     *
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return la lista de id
     * @throws IntranetException en el caso de que no puedan recuperarse los id
     */
    @Override
    public List<Integer> getAllIdsUnidadesEjecucion(String userLoggedIn) throws IntranetException {
        try {
            UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

            List<Integer> idsUnidadEjecucion = unidadesEjecucionCache.getAllUnidadEjecucionIdList();
            log.debug(LogConstants.LOG_ID_UNEJEC_SIZE, userLoggedIn, idsUnidadEjecucion.size());
            if (idsUnidadEjecucion == null) {
                throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
            }
            return idsUnidadEjecucion;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene una unidad de ejecucion a partir de su nombre
     *
     * @param nombre       nombre sobre el que realizar la busqueda de unidades de ejecucion
     * @param userLoggedIn usuario persistido en sesion (usuario logeado)
     * @return objeto CtUnidadesEjecucion con la informacion de la unidad de ejecucion solicitada
     * @throws IntranetException en el caso de que no pueda recuperarse la unidad de ejecucion
     */
    @Override
    public CtUnidadesEjecucion findUnidadEjecucionByName(String nombre, String userLoggedIn) throws IntranetException {
        try {
            UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();
            CtUnidadesEjecucion unidadEjecucion = unidadesEjecucionCache.getUnidadEjecucionByName(nombre);
            if (unidadEjecucion == null) {
                throw new IntranetException(ErroresEnum.EU_NOT_FOUND_BY_NAME);
            }
            log.debug(LogConstants.LOG_DEBUG_OUT, userLoggedIn, unidadEjecucion);
            return unidadEjecucion;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene una lista de unidades de ejecucion sin director
     *
     * @param idsUnidadesEjecucionConDirector listado de id de unidades de ejecucion con director
     * @param userLoggedIn                    usuario persistido en sesion (usuario logeado)
     * @return la lista de CtUnidadesEjecucion
     * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion
     */
    @Override
    public List<CtUnidadesEjecucion> getUnidadesEjecucionWithouthDirector(List<Integer> idsUnidadesEjecucionConDirector,
                                                                          String userLoggedIn) throws IntranetException {
        try {
            UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();
            List<CtUnidadesEjecucion> unidadesEjecucion = unidadesEjecucionCache.unidadEjecucionNotPosibles(idsUnidadesEjecucionConDirector);
            log.debug(LogConstants.LOG_UNDS_EJEC_SIZE, userLoggedIn, unidadesEjecucion.size());
            if (unidadesEjecucion.isEmpty()) {
                log.error(LogConstants.LOG_UNDS_EJEC_IDNULL, idsUnidadesEjecucionConDirector, userLoggedIn,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
            }
            if (log.isTraceEnabled()) {
                unidadesEjecucion.forEach(e -> log.trace(LogConstants.LOG_DEBUG_IN, userLoggedIn, e));
            }
            return unidadesEjecucion;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene una listado de ids de unidades de ejecucion a partir del idCia del empleado
     *
     * @param idCiaEmpleado idCia del empleado
     * @return la lista de ids de unidades de ejecucion asociadas al empleado
     */
    @Override
    public List<CtUnidadesEjecucion> getUnidadEjecucionByIdCiaDirector(Integer idCiaEmpleado, String userLoggedIn) {
        try {
            return unidadEjecucionRepository.findUnidadEjecucionByIdCiaDirector(idCiaEmpleado);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para dar de baja de manera logica una Unidad de Ejecucion
     *
     * @param idUnidadEjecucion id de la unidad de ejeecucion a dar de baja
     * @param userLoggedIn      usuario persistido en sesion (usuario logeado)
     * @return la unidad de ejecucion dada de baja
     * @throws IntranetException en el caso de que no se pueda dar de baja la unidad de ejecucion
     */
    @Override
    public CtUnidadesEjecucion deleteUnidadEjecucion(Integer idUnidadEjecucion, String userLoggedIn) throws IntranetException {
        try {
            //validación
            UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();
            CtUnidadesEjecucion deleteUnidadEjecucion = unidadesEjecucionCache.getUnidadEjecucionById(idUnidadEjecucion);
            if (deleteUnidadEjecucion == null) {
                log.error(LogConstants.LOG_UNDS_EJEC_TRY_BAJA,
                        userLoggedIn, idUnidadEjecucion, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
            }
            log.debug(LogConstants.LOG_UNDS_EJEC_BAJA, userLoggedIn, idUnidadEjecucion);

            deleteUnidadEjecucion.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            deleteUnidadEjecucion.setFechaBaja(new Date(System.currentTimeMillis()));
            deleteUnidadEjecucion = unidadEjecucionRepository.saveAndFlush(deleteUnidadEjecucion);
            unidadesEjecucionCache.reconfigure();
            log.debug(LogConstants.LOG_UNDS_EJEC_BAJA_MOD, userLoggedIn,
                    idUnidadEjecucion, deleteUnidadEjecucion.getIdCiaUsuarioBaja(), deleteUnidadEjecucion.getFechaBaja());
            return deleteUnidadEjecucion;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtUnidadesEjecucion altaUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion, String userLoggedIn) throws IntranetException {
        try {

            CtUnidadesEjecucion oldUnidadEjecucion = unidadEjecucionRepository.findById(unidadEjecucion.getIdUnidadEjecucion()).get();

            if(unidadEjecucion != null){
                log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, unidadEjecucion);
                validateNombre(unidadEjecucion.getNombre(), userLoggedIn);

                log.debug(LogConstants.LOG_UPDATE_ID_COMPROMISOS, userLoggedIn, unidadEjecucion.getIdUnidadEjecucion());


                //actualizamos fecha de alta y de baja ,insertamos última fecha de modificación y el usuario que la está realizando
                oldUnidadEjecucion.setFechaBaja(null);
                oldUnidadEjecucion.setIdCiaUsuarioBaja(null);
                oldUnidadEjecucion.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                oldUnidadEjecucion.setFechaAlta(new Date(System.currentTimeMillis()));
                unidadEjecucionRepository.save(oldUnidadEjecucion);

                log.debug(LogConstants.LOG_CTCOMPROMISOS_ALTA, userLoggedIn, unidadEjecucion, unidadEjecucion.getIdCiaUsuarioAlta(), unidadEjecucion.getFechaAlta());
                return oldUnidadEjecucion;
            }else{
                log.error(LogConstants.LOG_CTCOMPROMISOS_NOT_EXIST, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND_TO_UPDATE);
            }



        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que encuentra el empleado PM de una unidad de ejecucion
     *
     * @param userLoggedIn String con el usuario logado
     * @return listado de objetos EmEmpleado de la consulta
     */
    @Override
    public EmEmpleados findEmpleadoPM(UnidadesEjecucionDTO u, String userLoggedIn) {
        Integer idCiaPM = u.getIdCiaPM();
        return empleadosRepository.findByIdCiaEmpleadoLimited(idCiaPM);
    }

    /**
     * Metodo que obtiene el empleado ddirector de una unidad de ejecucion
     *
     * @param u            objeto UnidadesEjecucionDTO con la informacion de la unidad de ejecucion
     * @param userLoggedIn String con el usuario logado
     * @return objeto EmEmpleado con la informacion del empleado director
     */
    @Override
    public EmEmpleados findEmpleadoDirector(UnidadesEjecucionDTO u, String userLoggedIn) {
        Integer idCiaDirector = u.getIdCiaDirector();
        return empleadosRepository.findByIdCiaEmpleadoLimited(idCiaDirector);
    }

    /**
     * Metodo que setea la informacion completa del empleado director y PM (si existe) en la unidad de ejecucion
     * a partir de los campos idEmpleado
     *
     * @param unidadesEjecucion listado de CtUnidadesEjecucion con los campos de director y PM a incluir
     * @param userLoggedIn      String con el usuario logado
     * @return listado de objetos UnidadesEjecucionDTO con los empleados añadidos
     */
    @Override
    public List<UnidadesEjecucionDTO> setEmpleados(List<CtUnidadesEjecucion> unidadesEjecucion, String userLoggedIn) {

        List<UnidadesEjecucionDTO> unidadesEjecucionDTOList = new ArrayList<>();

        for (CtUnidadesEjecucion uE : unidadesEjecucion) {
            unidadesEjecucionDTOList.add(new UnidadesEjecucionDTO(uE));
        }

        for (UnidadesEjecucionDTO u : unidadesEjecucionDTOList) {
            u.setEmpleadoDirector(findEmpleadoDirector(u, userLoggedIn));
            if (u.getIdCiaPM() != null) {
                u.setEmpleadoPM(this.findEmpleadoPM(u, userLoggedIn));
            }
        }

        return unidadesEjecucionDTOList;
    }

    /**
     * Metood auxiliar que valida que el nombre a asignar no este vacio y no supere la longitud maxima
     *
     * @param nombre       campo nombre sobre el que se realiza la validacion
     * @param userLoggedIn usuario logado
     * @throws IntranetException error de validacion si la longitud supera el maximo establecido
     */
    private void validateNombre(String nombre, String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_NOMBRE_VALID, userLoggedIn, nombre);
        if (nombre == null) {
            log.error(LogConstants.LOG_NOMBRE_NOT_ESPECIFICADO, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if (nombre.length() > 60) {
            log.error(LogConstants.LOG_NOMBRE_MORE_EXT, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    /**
     * Metodo auxiliar que valida el campo id de tipo Integer de la unidad de ejecucion
     *
     * @param id           id a validar
     * @param userLoggedIn usuario logado
     * @throws IntranetException excepcion si no pasa validacion
     */
    private void validateId(Integer id, String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_ID_VALID, userLoggedIn, id);
        if (id <= 0) {
            log.error(LogConstants.LOG_ID_LESS, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
        }
    }

    /**
     * Busca todos los proyectos en los que el empleado participa o participó como RT, RC, Director o TAM/SDM y
     * obtiene las unidades de ejecución de esos proyectos
     *
     * @param fromActiveProjects si esta a true solo busca entre los proyectos activos y si está a false busca entre todos
     * @return una lista con las unidades de ejecución encontradas
     * @throws IntranetException si el usuario no tiene los roles necesarios
     */
    public List<CtUnidadesEjecucion> getEUFromProjectsByCurrentUser(boolean fromActiveProjects) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if (empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null
                && empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_DIRECTOR.getIdRol())).findAny().orElse(null) == null
                && empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_RESP_COMERCIAL.getIdRol())).findAny().orElse(null) == null
                && empleado.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_JEFE_PROYECTO.getIdRol())).findAny().orElse(null) == null
                && (empleado.getIdPuesto() == PuestosEnum.TAM.getIdPuesto() || empleado.getIdPuesto() == PuestosEnum.SDM.getIdPuesto())) {
            throw new IntranetException(ErroresEnum.UNAUTHORIZED_ROL);
        }
        try {
            if (empleado.getRoles().stream().filter(
                    rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) != null) {
                log.info(LogConstants.LOG_EMPLOYEE_ADMIN_RCS, userLoggedIn);
                if (fromActiveProjects) {
                    log.info(LogConstants.LOG_GET_RC_ACTIVE_PROJECT, userLoggedIn);
                    return unidadEjecucionRepository.getAllEUFromActiveProjects();
                } else {
                    log.info(LogConstants.LOG_GET_RC_ALL_PROJECT, userLoggedIn);
                    return unidadEjecucionRepository.getAllEUFromAllProjects();
                }
            }

            if (fromActiveProjects) {
                log.info(LogConstants.LOG_GET_RC_ACTIVE_PROJECT_USER, userLoggedIn);
                return unidadEjecucionRepository.getAllEUFromActiveProjectsByUser(empleado.getIdCiaEmpleado());
            } else {
                log.info(LogConstants.LOG_GET_RC_ALL_PROJECT_USER, userLoggedIn);
                return unidadEjecucionRepository.getAllEUFromAllProjectsByUser(empleado.getIdCiaEmpleado());
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }
}


