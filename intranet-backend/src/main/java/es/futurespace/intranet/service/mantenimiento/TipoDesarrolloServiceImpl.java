package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoDesarrolloOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.TipoDesarrolloRepository;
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

import static es.futurespace.intranet.utils.constants.LogConstants.*;

@Service
public class TipoDesarrolloServiceImpl implements TipoDesarrolloService {

    private static final Logger log = FsLogManager.getLogger(TipoDesarrolloServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private final TipoDesarrolloRepository tipoDesarrolloRepository;

    @Autowired
    TipoDesarrolloServiceImpl(TipoDesarrolloRepository tipoDesarrolloRepository) {
        this.tipoDesarrolloRepository = tipoDesarrolloRepository;
    }

    /**
     * Devuelve una lista con todos los tipos de desarrollo
     *
     * @return List<CtTiposDesarrollo> Lista con todos los tipos de desarrollo
     */
    @Override
    public List<CtTiposDesarrollo> getAllTipoDesarrollo() {

        try {
            TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = TipoDesarrolloOnStartupCache.getInstance();
            List<CtTiposDesarrollo> tipoDesarrolloList = tipoDesarrolloOnStartupCache.getAllTipoDesarrollo();

            log.debug(LogConstants.LOG_TIPODESAROLLO_SIZE,
                    SecurityUtils.getCurrentUserLogin(),
                    tipoDesarrolloList.size());
            if (log.isTraceEnabled()) {
                tipoDesarrolloList.forEach(e -> log.trace(LOG_DEBUG_IN, SecurityUtils.getCurrentUserLogin(), e));
            }

            return tipoDesarrolloList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve una lista con todos los tipos de desarrollo activos
     *
     * @return List<CtTiposDesarrollo> Lista con los tipos de desarrollo con el campo fechaBaja!=null
     */
    @Override
    public List<CtTiposDesarrollo> getAllTipoDesarrolloFiltereActive() {
        try {
            TipoDesarrolloOnStartupCache tipoDesarrolloOnStartupCache = TipoDesarrolloOnStartupCache.getInstance();
            List<CtTiposDesarrollo> tipoDesarrolloList = tipoDesarrolloOnStartupCache.getAllTipoDesarrolloFilterActive();

            log.debug(LogConstants.LOG_TIPODESAROLLO_SIZE,
                    SecurityUtils.getCurrentUserLogin(),
                    tipoDesarrolloList.size());
            if (log.isTraceEnabled()) {
                tipoDesarrolloList.forEach(e -> log.trace(LOG_DEBUG_IN, SecurityUtils.getCurrentUserLogin(), e));
            }

            return tipoDesarrolloList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve el tipo de desarrollo con el idTipoDesarrollo asociado
     *
     * @param idTipoDesarrollo Id del tipo de desarrollo a buscar
     * @return CtTiposDesarrollo Objeto tipo de desarrollo encontrado con el idTipoDesarrollo asociado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND
     */
    @Override
    public CtTiposDesarrollo getTipoDesarrolloById(Integer idTipoDesarrollo) throws IntranetException {
        try {
            TipoDesarrolloOnStartupCache tipoDesarrolloCache = TipoDesarrolloOnStartupCache.getInstance();

            /* Chech if tipoDesarrollo is valid*/
            CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
            tipoDesarrollo.setIdTipoDesarrollo(idTipoDesarrollo);
            validateIdTipoDesarrollo(tipoDesarrollo);

            CtTiposDesarrollo tipoDesarrolloObtenido = tipoDesarrolloCache.getTipoDesarrolloById(idTipoDesarrollo);

            log.debug(LogConstants.LOG_TIPODESAROLLO, tipoDesarrolloObtenido);
            if (tipoDesarrolloObtenido == null) {
                log.error(LogConstants.LOG_TIPODESAROLLO_IDNULL,
                        SecurityUtils.getCurrentUserLogin(),
                        idTipoDesarrollo,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
            }

            return tipoDesarrolloObtenido;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve el tipo de desarrollo con el nombre asociado
     *
     * @param nombre Nombre del tipo de desarrollo a buscar
     * @return CtTiposDesarrollo Objeto tipo de desarrollo encontrado con el nombre asociado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, NAME_NULL
     */
    @Override
    public CtTiposDesarrollo getTipoDesarrolloByName(String nombre) throws IntranetException {
        try {
            TipoDesarrolloOnStartupCache tipoDesarrolloCache = TipoDesarrolloOnStartupCache.getInstance();

            /* Chech if tipoDesarrollo is valid*/
            CtTiposDesarrollo tipoDesarrollo = new CtTiposDesarrollo();
            tipoDesarrollo.setNombre(nombre);
            validateNombreTipoDesarrollo(tipoDesarrollo);

            CtTiposDesarrollo tipoDesarrolloObtenido = tipoDesarrolloCache.getTipoDesarrolloByName(nombre);

            log.debug(LogConstants.LOG_TIPODESAROLLO, tipoDesarrolloObtenido);
            if (tipoDesarrolloObtenido == null) {
                log.error(LogConstants.LOG_TIPODESAROLLO_NOMBRENULL,
                        SecurityUtils.getCurrentUserLogin(),
                        nombre,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
            }

            return tipoDesarrolloObtenido;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Crea un tipo de desarrollo con el tipoDesarrollo de entrada
     *
     * @param tipoDesarrollo objeto tipo de desarrollo a crear
     * @return CtTiposDesarrollo objeto tipo de desarrollo creado
     * @throws IntranetException TIPO_DESARROLLO_ALREADY_EXIST, NAME_NULL
     */
    @Override
    public CtTiposDesarrollo createTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        try {
            log.debug(LOG_DEBUG_IN, SecurityUtils.getCurrentUserLogin(), tipoDesarrollo);

            TipoDesarrolloOnStartupCache tipoDesarrolloCache = TipoDesarrolloOnStartupCache.getInstance();

            /* Chech if tipoDesarrollo is valid*/
            validateNombreTipoDesarrollo(tipoDesarrollo);
            validateNotExistTipoDesarrollo(tipoDesarrollo, tipoDesarrolloCache);

            /* Set params for tipoDesarrolloNew */
            CtTiposDesarrollo tipoDesarrolloNew = new CtTiposDesarrollo();
            tipoDesarrolloNew.setNombre(tipoDesarrollo.getNombre());
            tipoDesarrolloNew.setIdCiaUsuarioAlta(tipoDesarrollo.getIdCiaUsuarioAlta());

            /* Saving tipoDesarrolloNew */
            tipoDesarrolloRepository.save(tipoDesarrolloNew);

            /* Refresh cache */
            tipoDesarrolloCache.reconfigure();

            return tipoDesarrolloCache.getTipoDesarrolloByName(tipoDesarrollo.getNombre());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), e.getStackTrace() /*Utilities.printStackTrace(e)*/);
            throw e;
        }
    }

    @Override
    public CtTiposDesarrollo altaTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo, String userLoggedIn) throws IntranetException {
        try {

            CtTiposDesarrollo oldTipoDesarrollo = tipoDesarrolloRepository.findById(tipoDesarrollo.getIdTipoDesarrollo()).get();

            if(tipoDesarrollo != null){
                //actualizamos fecha de alta y de baja ,insertamos última fecha de modificación y el usuario que la está realizando
                oldTipoDesarrollo.setFechaBaja(null);
                oldTipoDesarrollo.setIdCiaUsuarioBaja(null);
                oldTipoDesarrollo.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                oldTipoDesarrollo.setFechaAlta(new Date(System.currentTimeMillis()));
                tipoDesarrolloRepository.save(oldTipoDesarrollo);

                log.debug(LogConstants.LOG_CTTIPOSDESARROLLO_ALTA, userLoggedIn, tipoDesarrollo, tipoDesarrollo.getIdCiaUsuarioAlta(), tipoDesarrollo.getFechaAlta());
                return oldTipoDesarrollo;
            }else{
                log.error(LogConstants.LOG_CTTIPOSDESARROLLO_NOT_EXIST, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND_TO_UPDATE);
            }



        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Actualiza un tipo de desarrollo con el tipoDesarrollo de entrada
     *
     * @param tipoDesarrollo Obeto asociado a un tipo de desarrollo
     * @return CtTiposDesarrollo Objeto tipo de desarrollo actualizado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, ID_TIPO_DESARROLLO_NULL, NAME_NULL
     */
    @Override
    public CtTiposDesarrollo updateTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        try {
            log.debug(LOG_DEBUG_IN, SecurityUtils.getCurrentUserLogin(), tipoDesarrollo);

            TipoDesarrolloOnStartupCache tipoDesarrolloCache = TipoDesarrolloOnStartupCache.getInstance();

            /* Check tipoDesarrollo is valid */
            validateIdTipoDesarrollo(tipoDesarrollo);
            validateNombreTipoDesarrollo(tipoDesarrollo);
            validateExistTipoDesarrollo(tipoDesarrollo, tipoDesarrolloCache);

            /* Saving tipoDesarrolloAux */
            tipoDesarrolloRepository.updateTipoDesarrollo(
                    tipoDesarrollo.getIdTipoDesarrollo(),
                    tipoDesarrollo.getNombre(),
                    tipoDesarrollo.getIdCiaUsuarioModi()
            );

            /* Refresh cache */
            tipoDesarrolloCache.reconfigure();

            return tipoDesarrolloCache.getTipoDesarrolloById(tipoDesarrollo.getIdTipoDesarrollo());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Da de baja un tipo de desarrollo con el tipoDesarrollo de entrada
     *
     * @param tipoDesarrollo Objeto asociado a un tipo de desarrollo
     * @return CtTiposDesarrollo Objeto tipo de desarrollo con fecha de baja actualizada
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, ID_TIPO_DESARROLLO_NULL
     */
    @Override
    public CtTiposDesarrollo dischargeTipodesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        try {
            log.debug(LOG_DEBUG_IN, SecurityUtils.getCurrentUserLogin(), tipoDesarrollo);

            TipoDesarrolloOnStartupCache tipoDesarrolloCache = TipoDesarrolloOnStartupCache.getInstance();

            /* Check tipoDesarrollo is valid */
            validateIdTipoDesarrollo(tipoDesarrollo);
            validateExistTipoDesarrollo(tipoDesarrollo, tipoDesarrolloCache);

            /* Updating ipoDesarrolloAux */
            tipoDesarrolloRepository.dischargeTipoDesarrollo(
                    tipoDesarrollo.getIdTipoDesarrollo(),
                    tipoDesarrollo.getFechaBaja(),
                    tipoDesarrollo.getIdCiaUsuarioBaja()
            );

            /* Refresh cache */
            tipoDesarrolloCache.reconfigure();

            return tipoDesarrolloCache.getTipoDesarrolloById(tipoDesarrollo.getIdTipoDesarrollo());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }


    }

    /**
     * Comprueba que el nombre de tipoDesarrollo es valido
     *
     * @param tipoDesarrollo Objeto tipo desarrollo a validar
     * @throws IntranetException NAME_NULL
     */
    private void validateNombreTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        if (tipoDesarrollo.getNombre() == null) {
            log.error(LogConstants.LOG_TDESAROLLO_NOMBRE_NOT_EXIST,
                    SecurityUtils.getCurrentUserLogin(),
                    tipoDesarrollo.getNombre(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if (tipoDesarrollo.getNombre().length() >= 50) {
            log.error(LogConstants.LOG_TDESAROLLO_NOMBRE_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    tipoDesarrollo.getNombre(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    /**
     * Comprueba que el id de tipoDesarrollo es valido
     *
     * @param tipoDesarrollo Objeto tipo desarrollo a validar
     * @throws IntranetException ID_TIPO_DESARROLLO_NULL
     */
    private void validateIdTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        if (tipoDesarrollo.getIdTipoDesarrollo() == null) {
            log.error(LogConstants.LOG_TDESAROLLO_NOMBRE_NOT_EXIST2,
                    SecurityUtils.getCurrentUserLogin(),
                    tipoDesarrollo.getNombre(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_TIPO_DESARROLLO_NULL);
        }
    }

    /**
     * Comprueba si el tipo desarrollo existe
     *
     * @param tipoDesarrollo      Objeto tipo desarrollo a validar
     * @param tipoDesarrolloCache Cache que contiene los tipos de desarrollo
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND
     */
    private void validateExistTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo, TipoDesarrolloOnStartupCache tipoDesarrolloCache) throws IntranetException {

        CtTiposDesarrollo tiposDesarrolloAux1 = tipoDesarrolloCache.getTipoDesarrolloById(tipoDesarrollo.getIdTipoDesarrollo());
        CtTiposDesarrollo tiposDesarrolloAux2 = tipoDesarrolloCache.getTipoDesarrolloByName(tipoDesarrollo.getNombre());

        if (tiposDesarrolloAux1 == null && tiposDesarrolloAux2 == null) {
            log.error(LogConstants.LOG_TDESAROLLO_NOMBRE_NOT_EXIST3,
                    SecurityUtils.getCurrentUserLogin(),
                    tipoDesarrollo.getNombre(),
                    tipoDesarrollo.getIdTipoDesarrollo(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
        }
    }

    /**
     * Comprueba si el tipo desarrollo no existe
     *
     * @param tipoDesarrollo Objeto tipo desarrollo a validar
     * @throws IntranetException TIPO_DESARROLLO_ALREADY_EXIST
     */
    private void validateNotExistTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo, TipoDesarrolloOnStartupCache tipoDesarrolloCache) throws IntranetException {
        CtTiposDesarrollo tiposDesarrolloAux1 = tipoDesarrolloCache.getTipoDesarrolloById(tipoDesarrollo.getIdTipoDesarrollo());
        CtTiposDesarrollo tiposDesarrolloAux2 = tipoDesarrolloCache.getTipoDesarrolloByName(tipoDesarrollo.getNombre());

        if (tiposDesarrolloAux1 != null || tiposDesarrolloAux2 != null) {
            log.error(LogConstants.LOG_TDESAROLLO_NOMBRE_EXIST,
                    SecurityUtils.getCurrentUserLogin(),
                    tipoDesarrollo.getNombre(),
                    tiposDesarrolloAux2.getIdTipoDesarrollo(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_ALREADY_EXIST);
        }

    }


}
