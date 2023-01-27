package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoClienteOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.TipoClienteRepository;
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

@Service
public class TipoClienteServiceImpl implements TipoClienteService {

    private static final Logger log = FsLogManager.getLogger(TipoClienteServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();


    private final TipoClienteRepository tipoClienteRepository;

    @Autowired
    public TipoClienteServiceImpl(TipoClienteRepository tipoClienteRepository) {
        this.tipoClienteRepository = tipoClienteRepository;
    }

    /**
     * Método que obtiene una lista con todos los tipos de cliente de la Base de Datos
     *
     * @return lista de tipos de cliente
     */
    @Override
    public List<CtTiposCliente> getAllTipoCliente() {
        try {
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();
            List<CtTiposCliente> tipoClientesList = tipoClienteCache.getAllTipoCliente();
            log.debug(LogConstants.LOG_TIPOCLIENTE_SIZE,
                    SecurityUtils.getCurrentUserLogin(),
                    tipoClientesList.size());
            if (log.isTraceEnabled()) {
                tipoClientesList.forEach(e -> log.trace(LOG_DEBUG_IN, SecurityUtils.getCurrentUserLogin(), e));
            }
            return tipoClientesList;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }


    /**
     * Método que obtiene un objeto con los datos del tipo de cliente
     *
     * @return objeto de CtTiposCliente del tipo de cliente con la id introducida
     * @throws IntranetException en el caso de que no se encuentre la id del tipo de cliente
     */
    @Override
    public CtTiposCliente getTipoClienteById(Integer idTipoCliente) throws IntranetException {
        try {
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();

            /* Chech if valores is valid*/
            CtTiposCliente tipoCliente = new CtTiposCliente();
            tipoCliente.setIdTipoCliente(idTipoCliente);
            validateId(tipoCliente);

            CtTiposCliente tipoClienteObtenido = tipoClienteCache.getTipoClienteById(idTipoCliente);

            log.debug(LogConstants.LOG_TIPOCLIENTE, tipoClienteObtenido);
            if (tipoClienteObtenido == null) {
                log.error(LogConstants.LOG_TIPOCLIENTE_IDNULL,
                        SecurityUtils.getCurrentUserLogin(),
                        idTipoCliente,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPOCLIENTE_NOT_FOUND);
            }

            return tipoClienteObtenido;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que crea un nuevo tipo de cliente
     *
     * @param tipoCliente es un objeto de tipo cliente que está formado por todos los parámeros
     *                    nesarios para crear un nuevo tipoCliente.
     * @return objeto con el tipoCliente que se ha creado
     * @throws Exception si al falla crear el nuevo tipo de cliente
     */
    @Override
    public CtTiposCliente createTipoCliente(CtTiposCliente tipoCliente) throws Exception {
        try {
            TipoClienteOnStartupCache tipoclienteCache = TipoClienteOnStartupCache.getInstance();

            validateName(tipoCliente);
            validateNotExistTipoCliente(tipoCliente, tipoclienteCache);
            CtTiposCliente tipoClienteNew = new CtTiposCliente();
            tipoClienteNew.setNombre(tipoCliente.getNombre());
            tipoClienteNew.setIdCiaUsuarioAlta(tipoCliente.getIdCiaUsuarioAlta());
            tipoClienteRepository.save(tipoClienteNew);
            tipoclienteCache.reconfigure();
            return tipoclienteCache.getTipoClienteByName(tipoCliente.getNombre());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), e.getStackTrace() /*Utilities.printStackTrace(e)*/);
            throw e;
        }
    }

    /**
     * Método que modifica un tipo de cliente
     *
     * @param tipoCliente TipoCliente que se va a modificar
     * @return objeto con el tipoCliente que se ha modificado
     * @throws Exception en el caso de que falle la modificación
     */
    @Override
    public CtTiposCliente updateTipoCliente(CtTiposCliente tipoCliente) throws Exception {
        try {
            log.debug(LOG_DEBUG_IN, SecurityUtils.getCurrentUserLogin(), tipoCliente);

            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();

            /* Check valores is valid */
            validateId(tipoCliente);
            validateName(tipoCliente);
            validateNameExists(tipoCliente, tipoClienteCache);

            tipoClienteRepository.updateTiposCliente(tipoCliente.getIdTipoCliente(), tipoCliente.getNombre(), tipoCliente.getIdCiaUsuarioModi());
            tipoClienteCache.reconfigure();
            Optional<CtTiposCliente> tipoClienteReturn = tipoClienteRepository.findById(tipoCliente.getIdTipoCliente());

            log.debug(LogConstants.LOG_CT_TIPOCLIENTE, SecurityUtils.getCurrentUserLogin(), tipoCliente);
            return tipoClienteReturn.orElseGet(CtTiposCliente::new);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }


    @Override
    public CtTiposCliente altaTipoCliente(CtTiposCliente tipoCliente, String userLoggedIn) throws IntranetException {
        try {

            CtTiposCliente oldTipoCliente = tipoClienteRepository.findById(tipoCliente.getIdTipoCliente()).get();

            if(tipoCliente != null){
                //actualizamos fecha de alta y de baja ,insertamos última fecha de modificación y el usuario que la está realizando
                oldTipoCliente.setFechaBaja(null);
                oldTipoCliente.setIdCiaUsuarioBaja(null);
                oldTipoCliente.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                oldTipoCliente.setFechaAlta(new Date(System.currentTimeMillis()));
                tipoClienteRepository.save(oldTipoCliente);

                log.debug(LogConstants.LOG_ALTA_TIPOCLIENTE, userLoggedIn, tipoCliente, tipoCliente.getIdCiaUsuarioAlta(), tipoCliente.getFechaAlta());
                return oldTipoCliente;
            }else{
                log.error(LogConstants.LOG_TIPOCLIENTE_NOT_EXIST, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND_TO_UPDATE);
            }



        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que busca un tipo de cliente por el nombre
     *
     * @param nombre String con el nombre que queremos buscar
     * @return objeto del tipo de cliente obtenido
     * @throws IntranetException si no encuetra un tipo de cliente que coincida con el nombre introducido
     */
    @Override
    public CtTiposCliente getTipoClienteByName(String nombre) throws IntranetException {
        try {
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();
            CtTiposCliente tipoClienteNew = new CtTiposCliente();
            tipoClienteNew.setNombre(nombre);
            validateName(tipoClienteNew);
            CtTiposCliente tipoClienteObtenido = tipoClienteCache.getTipoClienteByName(nombre);
            if (tipoClienteObtenido == null) {
                throw new IntranetException(ErroresEnum.TIPOCLIENTE_NOT_FOUND);
            }
            return tipoClienteObtenido;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que da de baja un tipo de cliente y guarda la fecha en la base de datos
     *
     * @param tipoCliente Iinteger con el identificador único del tipocliente para buscarlo en la lista
     *                    de la base de datos del tipo de cliente
     * @return objeto con el tipoCLiente que se ha dado de baja
     * @throws Exception si falla al dar de baja el tipo de cliente
     */
    @Override
    public CtTiposCliente bajaTipoCliente(CtTiposCliente tipoCliente) throws Exception {
        try {
            log.debug(LOG_DEBUG_IN, SecurityUtils.getCurrentUserLogin(), tipoCliente);

            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();

            /* Check valores is valid */
            validateId(tipoCliente);
            validateNameExists(tipoCliente, tipoClienteCache);

            CtTiposCliente tipoClienteAux = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTipoCliente());
            tipoClienteAux.setIdCiaUsuarioBaja(tipoCliente.getIdCiaUsuarioBaja());
            tipoClienteRepository.save(tipoClienteAux);
            tipoClienteCache.reconfigure();

            return tipoClienteCache.getTipoClienteById(tipoCliente.getIdTipoCliente());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Método que devuelve los tipos de cliente que no estén dados de baja
     *
     * @return lista de tipos de cliente activos
     */
    @Override
    public List<CtTiposCliente> getTipoClienteFiltereActive() {
        try {
            TipoClienteOnStartupCache tipoClienteOnStartupCache = TipoClienteOnStartupCache.getInstance();
            List<CtTiposCliente> tipoClienteList = tipoClienteOnStartupCache.getAllTipoClienteFilterActive();

            log.debug(LogConstants.LOG_TIPOCLIENTE_SIZE,
                    SecurityUtils.getCurrentUserLogin(),
                    tipoClienteList.size());
            if (log.isTraceEnabled()) {
                tipoClienteList.forEach(e -> log.trace(LOG_DEBUG_IN, SecurityUtils.getCurrentUserLogin(), e));
            }

            return tipoClienteList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Métidi que comprueba que el nombre del tipo de cliente no esté vacío ni tenga más de 50 caracteres
     *
     * @param tipoCliente objeto del tipo de cliente que se va a validar
     * @throws IntranetException si el nombre del tipoCLiente está vacío o tiene más de 50 caracteres
     */
    private void validateName(CtTiposCliente tipoCliente) throws IntranetException {
        log.debug(LogConstants.LOG_NOMBRE_VALID, SecurityUtils.getCurrentUserLogin(), tipoCliente.getNombre());
        if (tipoCliente.getNombre() == null) {
            log.error(LogConstants.LOG_NOMBRE_NOT_ESPECIFICADO, SecurityUtils.getCurrentUserLogin(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPOCLIENTE_NAME_NULL);
        }
        if (tipoCliente.getNombre().length() >= 50) {
            log.error(LogConstants.LOG_NOMBRE_EX_TAM, SecurityUtils.getCurrentUserLogin(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }


    /**
     * Método que comprueba que la id del tipo de cliente no esté vacía
     *
     * @param tipoCliente objeto del tipo de cliente que se va a validar
     * @throws IntranetException si la id del tipoCliente está vacía
     */
    private void validateId(CtTiposCliente tipoCliente) throws IntranetException {
        log.debug(LogConstants.LOG_ID_VALID, SecurityUtils.getCurrentUserLogin(), tipoCliente.getIdTipoCliente());
        if (tipoCliente.getIdTipoCliente() == null) {
            log.error(LogConstants.LOG_TIPOCLIENTE_NOT_EXIST, SecurityUtils.getCurrentUserLogin(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_TIPOCLIENTE);
        }
    }

    /**
     * Método que comprueba que el nombre del tipoCliente está en la base de datos
     *
     * @param tipoCliente      objeto con los datos de un tipo de cliente
     * @param tipoClienteCache lista con todos los tipoCLiente en caché
     * @throws IntranetException si el nombre del tipoCliente no existe
     */
    private void validateNameExists(CtTiposCliente tipoCliente, TipoClienteOnStartupCache tipoClienteCache) throws IntranetException {
        CtTiposCliente tiposClienteAux1 = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTipoCliente());
        CtTiposCliente tiposClienteAux2 = tipoClienteCache.getTipoClienteByName(tipoCliente.getNombre());

        if (tiposClienteAux1 == null && tiposClienteAux2 == null) {
            log.error(LogConstants.LOG_VALORES_NOT_EXIST,
                    SecurityUtils.getCurrentUserLogin(),
                    tipoCliente.getNombre(),
                    tipoCliente.getIdTipoCliente(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPOCLIENTE_NOT_FOUND);
        }
    }

    /**
     * Método que comprueba que un tipoCLiente no está ya en la base de datos
     *
     * @param tipoCliente      objeto con los datos de un tipo de cliente
     * @param tipoClienteCache lista con todos los tipoCLiente en caché
     * @throws IntranetException si el id del tipoCliente y el nombre ya existían
     */
    private void validateNotExistTipoCliente(CtTiposCliente tipoCliente, TipoClienteOnStartupCache tipoClienteCache) throws IntranetException {
        CtTiposCliente tiposClienteAux1 = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTipoCliente());
        CtTiposCliente tiposClienteAux2 = tipoClienteCache.getTipoClienteByName(tipoCliente.getNombre());

        if (tiposClienteAux1 != null || tiposClienteAux2 != null) {
            log.error(LogConstants.LOG_VALORES_EXIST,
                    SecurityUtils.getCurrentUserLogin(),
                    tipoCliente.getNombre(),
                    tiposClienteAux2.getIdTipoCliente(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPOCLIENTE_ALREADY_EXIST);
        }

    }
}
