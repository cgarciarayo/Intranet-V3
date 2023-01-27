package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.PuestosOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.constants.LogConstants.*;

/**
 * Clase que implementa interfaz PuestosService para la gestion de operaciones relativas a Puestos
 */
@Service
public class PuestosServiceImpl implements PuestosService {

    private static final Logger log = FsLogManager.getLogger(PuestosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private final PuestosRepository puestosRepository;

    private final EmpleadosService empleadosService;

    @Autowired
    public PuestosServiceImpl(PuestosRepository puestosRepository, EmpleadosService empleadosService) {
        this.puestosRepository = puestosRepository;

        this.empleadosService = empleadosService;
    }

    /**
     * Metodo que obtiene una lista con todos los puestos de la Base de Datos
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de CtPuestos
     */
    @Override
    public List<CtPuestos> getAllPuestos(String userLoggedIn) {
        try {
            PuestosOnStartupCache puestosCache = PuestosOnStartupCache.getInstance();
            List<CtPuestos> puestosList = puestosCache.getAllPuestos();
            log.debug(LogConstants.LOG_PUESTO_SIZE, userLoggedIn, puestosList.size());
            if (log.isTraceEnabled()) {
                puestosList.forEach(e -> log.trace(LOG_DEBUG_IN, userLoggedIn, e));
            }
            return puestosList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene un puesto en función del id pasado por parámetro
     *
     * @param idPuesto     id del puesto que se quiere obtener
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto que coincide con el id pasado por parámetro
     * @throws IntranetException si no encuentra el puesto
     */
    @Override
    public CtPuestos getPuestos(Integer idPuesto, String userLoggedIn) throws IntranetException {
        try {
            PuestosOnStartupCache puestosCache = PuestosOnStartupCache.getInstance();
            //validacion
            validateId(idPuesto, userLoggedIn);
            CtPuestos puestos = puestosCache.getPuestosById(idPuesto);
            log.debug(LogConstants.LOG_PUESTO, puestos);
            if (puestos == null) {
                log.error(LogConstants.LOG_PUESTO_IDNULL, userLoggedIn, idPuesto,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PUESTOS_NOT_FOUND);
            }
            return puestos;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para dar de alta un nuevo puesto
     *
     * @param puestos      Puesto que se va a insertar en Base de Datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto que se da de alta
     * @throws Exception en el caso de que no se pueda dar de alta (nombre o costeHora nulos, o ya
     *                   exista el puesto)
     */
    @Override
    public CtPuestos createPuestos(CtPuestos puestos, String userLoggedIn) throws Exception {
        try {
            log.debug(LOG_DEBUG_IN, userLoggedIn, puestos);
            PuestosOnStartupCache puestosCache = PuestosOnStartupCache.getInstance();

            String nombre = puestos.getNombre();
            validateNombre(nombre, userLoggedIn);
            log.debug(LogConstants.LOG_PUESTO_SEARCH, userLoggedIn, nombre);
            if (puestosCache.getPuestosByDesc(nombre) != null) {
                log.error(LogConstants.LOG_PUESTO_EXIST,
                        userLoggedIn, nombre, puestos.getIdPuesto(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PUESTO_ALREADY_EXISTS);
            }
            puestos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            puestos = puestosRepository.save(puestos);
            log.debug(LogConstants.LOG_CTPUESTO, userLoggedIn, puestos);
            puestosCache.reconfigure();

            return puestos;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para actualizar un Puesto
     *
     * @param puestos      Puesto modificado para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre o costeHora nulos, o ya
     *                   exista la nombre)
     */
    @Override
    public CtPuestos updatePuestos(CtPuestos puestos, String userLoggedIn) throws Exception {
        try {
            log.debug(LOG_DEBUG_IN, userLoggedIn, puestos);
            PuestosOnStartupCache puestosCache = PuestosOnStartupCache.getInstance();
            int idPuesto = puestos.getIdPuesto();
            String nombre = puestos.getNombre();
            CtPuestos result = puestosCache.getPuestosById(puestos.getIdPuesto());
            if (result == null) {
                throw new IntranetException(ErroresEnum.PUESTO_NOT_FOUND_TO_UPDATE);
            }
            //validacion
            validateNombre(nombre, userLoggedIn);
            validateNombreExists(puestosCache, idPuesto, nombre, userLoggedIn);
            log.debug(LogConstants.LOG_UPDATE_PUESTO, userLoggedIn, puestos.getIdPuesto());

            Integer usuarioModificacion = SecurityUtils.getCurrentUserUidCia();
            puestos.setIdCiaUsuarioModi(usuarioModificacion);
            log.debug(LogConstants.LOG_IDCIA_MODIF, userLoggedIn, puestos.getIdCiaUsuarioModi());
            puestosRepository.updatePuestos(puestos.getIdPuesto(), puestos.getNombre(), puestos.getConRentabilidad(),
                    puestos.getCosteHora(), puestos.getIdCiaUsuarioModi());

            puestosCache.reconfigure();
            Optional<CtPuestos> puestosReturn = puestosRepository.findById(result.getIdPuesto());

            log.debug(LogConstants.LOG_CTPUESTO, userLoggedIn, puestos);
            return puestosReturn.orElseGet(CtPuestos::new);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para dar de baja de manera logica un Puesto
     *
     * @param idPuesto     id del puesto al que se quiere dar de baja
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un puesto porque no exista
     */
    @Override
    public CtPuestos bajaPuestos(Integer idPuesto, String userLoggedIn) throws Exception {
        try {
            PuestosOnStartupCache puestosCache = PuestosOnStartupCache.getInstance();
            CtPuestos puestos = puestosCache.getPuestosById(idPuesto);
            log.debug(LogConstants.LOG_ID, userLoggedIn, idPuesto);
            if (!comprobarUsoPuesto(idPuesto)) {
                if (puestos == null) {
                    log.error(LogConstants.LOG_TRY_BAJA_CTPUESTO,
                            userLoggedIn, idPuesto, IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.PUESTOS_NOT_FOUND);
                }
                log.debug(LogConstants.LOG_BAJA_CTPUESTO, userLoggedIn, idPuesto);

                puestos.setFechaBaja(new Date(System.currentTimeMillis()));
                puestos.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
                puestos.setConRentabilidad(false);
                puestosRepository.save(puestos);
                log.debug(LogConstants.LOG_BAJA_CTPUESTO2,
                        userLoggedIn, idPuesto, puestos.getIdCiaUsuarioModi(), puestos.getFechaBaja());

                puestosCache.reconfigure();
            } else {
                throw new IntranetException(ErroresEnum.POSITION_ID_FOUND);
            }
            return puestos;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtPuestos altaPuestos(CtPuestos puestos, String userLoggedIn) throws IntranetException {
        try {
            log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, puestos);
            PuestosOnStartupCache puestosCache = PuestosOnStartupCache.getInstance();
            int idPuesto = puestos.getIdPuesto();
            String nombre = puestos.getNombre();
            CtPuestos result = puestosCache.getPuestosById(puestos.getIdPuesto());
            if (result == null) {
                throw new IntranetException(ErroresEnum.PUESTO_NOT_FOUND_TO_UPDATE);
            }

            CtPuestos oldPuestos = puestosRepository.findById(puestos.getIdPuesto()).get();

            if(puestos != null){
                validateNombre(nombre, userLoggedIn);
                validateNombreExists(puestosCache, idPuesto, nombre, userLoggedIn);
                log.debug(LogConstants.LOG_UPDATE_ID_PUESTOS, userLoggedIn, puestos.getIdPuesto());


                //actualizamos fecha de alta y de baja y el usuario que la está realizando
                oldPuestos.setFechaBaja(null);
                oldPuestos.setIdCiaUsuarioBaja(null);
                oldPuestos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                oldPuestos.setFechaAlta(new Date(System.currentTimeMillis()));
                puestosRepository.save(oldPuestos);

                log.debug(LogConstants.LOG_CT_PUESTOS_ALTA, userLoggedIn, puestos, puestos.getIdCiaUsuarioAlta(), puestos.getFechaAlta());
                return oldPuestos;
            }else{
                log.error(LogConstants.LOG_CT_PUESTOS_NOT_EXIST, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND_TO_UPDATE);
            }

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }
    /**
     * Metodo para validar que el nombre de un puesto no sea nulo
     *
     * @param nombre       nombre del puesto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre es nulo o su tamaño es superior al permitido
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
     * Metodo para validar que el id de un puesto no sea nulo
     *
     * @param idPuesto     id del puesto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateId(Integer idPuesto, String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_ID_VALID, userLoggedIn, idPuesto);
        if (idPuesto == null || idPuesto < 0) {
            log.error(LogConstants.LOG_ID_LESS, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_PUESTOS);
        }
    }

    /**
     * Metodo para validar si la nombre de un puesto que se va a modificar ya existe en un puesto no dado de baja
     *
     * @param puestosCache lista con todos los puestos en caché
     * @param idPuesto     id del puesto
     * @param nombre       nombre del puesto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException excepcion por validacion de nombre de puesto existente
     */
    private void validateNombreExists(PuestosOnStartupCache puestosCache, int idPuesto, String nombre, String userLoggedIn) throws IntranetException {
        CtPuestos puestos = puestosCache.getPuestosByDesc(nombre);
        if (puestos != null && nombreExists(puestos, nombre, idPuesto)) {
            log.error(LogConstants.LOG_PUESTO_EXIST,
                    userLoggedIn, nombre, idPuesto, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PUESTO_ALREADY_EXISTS);
        }
    }

    /**
     * Metodo para recuperar todos los puestos activos
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return listado de objetos Ctpuestos con los puestos activos
     */
    @Override
    public List<CtPuestos> getPuestosActivosList(String userLoggedIn) {
        try {
            List<CtPuestos> puestosActiveList = puestosRepository.searchActives();
            log.debug(LogConstants.LOG_EJECUACION_SIZE, userLoggedIn, puestosActiveList.size());
            return puestosActiveList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que define si un nombre es valido
     *
     * @param puestos  el puesto que se quiere comprobar
     * @param nombre   el nombre del puesto
     * @param idPuesto id del puesto
     * @return true si el nombre existe para un puesto no dado de baja
     */
    private static boolean nombreExists(CtPuestos puestos, String nombre, int idPuesto) {
        return puestos.getNombre().equals(nombre) && puestos.getFechaBaja() == null && !puestos.getIdPuesto().equals(idPuesto);
    }

    private boolean comprobarUsoPuesto(Integer idPuesto) {

        boolean encontrado = false;
        List<EmEmpleados> empleados = empleadosService.getAllEmployees(true, "empleados");
        try {
            if (idPuesto != null) {
                for (EmEmpleados e : empleados) {
                    if (idPuesto.equals(e.getIdPuesto())) {
                        log.debug(LogConstants.LOG_EMPLEADO_PUESTO, e.getIdEmpleado());
                        encontrado = true;
                    }
                }
            }
        } catch (Exception e) {
            throw e;
        }
        return encontrado;
    }

}
