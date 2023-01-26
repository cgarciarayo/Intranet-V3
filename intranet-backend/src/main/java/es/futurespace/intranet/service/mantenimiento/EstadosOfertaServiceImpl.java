package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.EstadosOfertaOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EstadoOfertaRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.*;

@Service
public class EstadosOfertaServiceImpl implements EstadosOfertaService {

    private static final Logger log = FsLogManager.getLogger(EstadosOfertaServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    EstadoOfertaRepository estadoOfertaRepository;

    @Autowired
    public EstadosOfertaServiceImpl(EstadoOfertaRepository estadoOfertaRepository) {
        this.estadoOfertaRepository = estadoOfertaRepository;
    }

    /**
     * Devuelve una lista con todos los estados de oferta
     *
     * @return List<CtEstadosOferta> Lista con los estados de oferta
     */
    @Override
    public List<CtEstadosOferta> getAllEstadosOferta() {
        try {
            List<CtEstadosOferta> estadosOfertaList = estadoOfertaRepository.findAll();
            return estadosOfertaList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve una lista con todos los estados de oferta activos
     *
     * @return List<CtEstadosOferta> Lista con los estados de oferta con el campo fechaBaja!=null
     */
    @Override
    public List<CtEstadosOferta> getAllEstadosOfertaFilterActive() {
        try {
            List<CtEstadosOferta> estadosOfertaList = estadoOfertaRepository.findAllFilterActives();
            return estadosOfertaList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtEstadosOferta getEstadoOfertaById(Integer idEstadoOferta) throws IntranetException {
        try {

            EstadosOfertaOnStartupCache estadoOfertaCache = EstadosOfertaOnStartupCache.getInstance();
            CtEstadosOferta estadoOfertaAux = new CtEstadosOferta();
            estadoOfertaAux.setIdEstadoOferta(idEstadoOferta);

            /* Check estadoOfertaAux is valid */
            validateIdEstadoOferta(estadoOfertaAux);
            validateExistIdEstadoOferta(estadoOfertaAux, estadoOfertaCache);

            return estadoOfertaCache.getEstadoOfertaById(idEstadoOferta);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve el estado de oferta con el nombre de entrada asociado
     *
     * @param nombre Nombre asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta devuelto
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, NAME_NULL
     */
    @Override
    public CtEstadosOferta getEstadoOfertaByName(String nombre) throws IntranetException {
        try {

            EstadosOfertaOnStartupCache estadoOfertaCache = EstadosOfertaOnStartupCache.getInstance();
            CtEstadosOferta estadoOfertaAux = new CtEstadosOferta();
            estadoOfertaAux.setNombre(nombre);

            /* Check estadoOfertaAux is valid */
            validateNombreEstadoOferta(estadoOfertaAux);
            validateExistNombreEstadoOferta(estadoOfertaAux, estadoOfertaCache);

            return estadoOfertaCache.getEstadoOfertaByName(nombre);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Crea un estado de oferta con el estadoOferta de entrada
     *
     * @param estadoOferta Obeto asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta creado
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, ESTADO_OFERTA_ALREADY_EXIST, ID_ESTADO_OFERTA_NULL, NAME_NULL,
     */
    @Override
    public CtEstadosOferta createEstadoOferta(CtEstadosOferta estadoOferta) throws IntranetException {
        try {

            Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();

            /* Check tipoDesarrollo is valid */
            validateNombreEstadoOferta(estadoOferta);
            //validateNotExistNameEstadoOferta(estadoOferta);
            CtEstadosOferta ctEstadosOferta = null;

            ctEstadosOferta = estadoOfertaRepository.findCtEstadosOfertaByNombre(estadoOferta.getNombre());

            if (ctEstadosOferta != null) {
                //En el caso de que exista compruebo que si tiene fecha de baja o id del usuario que la haya dado de baja
                //Este método se usa cuando esta dado de baja y se recupera
                if (ctEstadosOferta.getFechaBaja() != null || ctEstadosOferta.getIdCiaUsuarioBaja() != null) {
                    log.debug(LogConstants.LOG_BUG_CREATE_ESTADOOFERTA);
                    ctEstadosOferta.setFechaBaja(null);
                    ctEstadosOferta.setIdCiaUsuarioBaja(null);
                } else {
                    log.error(LogConstants.LOG_COMPROMISOS_NOMBRE_EXIST,
                            idCiaEmpleado, ctEstadosOferta.getNombre(), ctEstadosOferta.getIdEstadoOferta(), IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.ESTADO_OFERTA_ALREADY_EXIST);
                }

                ctEstadosOferta.setIdCiaUsuarioAlta(idCiaEmpleado);
                estadoOfertaRepository.recreateProject(ctEstadosOferta.getIdEstadoOferta());
            } else {
                estadoOferta.setIdCiaUsuarioAlta(idCiaEmpleado);
                estadoOferta.setFechaAlta(new Date(System.currentTimeMillis()));
                estadoOfertaRepository.save(estadoOferta);
            }

            estadoOferta = estadoOfertaRepository.findCtEstadosOfertaByNombre(estadoOferta.getNombre());

            log.info(LOG_INFO + LogConstants.LOG_INFO_CREATE_ESTADOOFERTA,
                    SecurityUtils.getCurrentUserLogin(),
                    RequestMethod.POST);

            return estadoOferta;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Actualiza un estado de oferta con el estadoOferta de entrada
     *
     * @param estadoOferta Obeto asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta actualizado
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, ESTADO_OFERTA_ALREADY_EXIST, ID_ESTADO_OFERTA_NULL, NAME_NULL,
     */
    @Override
    public CtEstadosOferta updateEstadoOferta(CtEstadosOferta estadoOferta) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            CtEstadosOferta oldEstadosOferta = estadoOfertaRepository.findById(estadoOferta.getIdEstadoOferta()).get();

            if(oldEstadosOferta != null){
                log.debug("[{}] {}", userLoggedIn, estadoOferta);
                validateIdEstadoOferta(estadoOferta);
                validateNombreEstadoOferta(estadoOferta);

                //Comprobar que el nuevo nombre no existiese anteriormente
                CtEstadosOferta existeConOtroNombre = null;
                existeConOtroNombre = estadoOfertaRepository.findCtEstadosOfertaByNombre(estadoOferta.getNombre());

                if(existeConOtroNombre != null){
                    log.error(LogConstants.LOG_ESTADOS_NOMBRE_EXIST, userLoggedIn, estadoOferta.getNombre(), estadoOferta.getIdEstadoOferta(), IntranetException.class.getSimpleName());
                    throw new IntranetException(ErroresEnum.ESTADO_OFERTA_ALREADY_EXIST);
                }

                //Comprobar que sea distinto que el nuevo
                if (!estadoOferta.getNombre().equals(oldEstadosOferta.getNombre())) {
                    oldEstadosOferta.setNombre(estadoOferta.getNombre());
                }

                //insertamos última fecha de modificación y el usuario que la está realizando
                oldEstadosOferta.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

                estadoOfertaRepository.updateEstadoOferta(oldEstadosOferta.getIdEstadoOferta(),
                        oldEstadosOferta.getNombre(), oldEstadosOferta.getIdCiaUsuarioModi());

            }
            else{
                log.error(LogConstants.LOG_UPDATE_CTESTADO, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.ESTADO_OFERTA_NOT_FOUND);
            }

            CtEstadosOferta estadosOfertaReturn = estadoOfertaRepository.findById(oldEstadosOferta.getIdEstadoOferta()).get();

            log.debug(LogConstants.LOG_CTESTADOOFERTA, userLoggedIn, estadoOferta);

            return  estadosOfertaReturn;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtEstadosOferta altaEstadosOferta(CtEstadosOferta estadoOferta, String userLoggedIn) throws IntranetException {
        try {

            CtEstadosOferta oldEstadoOferta = estadoOfertaRepository.findById(estadoOferta.getIdEstadoOferta()).get();

            if(estadoOferta != null){
                log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, estadoOferta);
                validateIdEstadoOferta(estadoOferta);
                validateNombreEstadoOferta(estadoOferta);
                log.debug(LogConstants.LOG_UPDATE_ID_ESTADOS_OFERTA, userLoggedIn, estadoOferta.getIdEstadoOferta());


                //actualizamos fecha de alta y de baja ,insertamos última fecha de modificación y el usuario que la está realizando
                oldEstadoOferta.setFechaBaja(null);
                oldEstadoOferta.setIdCiaUsuarioBaja(null);
                oldEstadoOferta.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
                oldEstadoOferta.setFechaAlta(new Date(System.currentTimeMillis()));
                estadoOfertaRepository.save(oldEstadoOferta);

                log.debug(LogConstants.LOG_CT_ESTADOS_OFERTA_ALTA, userLoggedIn, estadoOferta, estadoOferta.getIdCiaUsuarioAlta(), estadoOferta.getFechaAlta());
                return oldEstadoOferta;
            }else{
                log.error(LogConstants.LOG_CT_ESTADOS_OFERTA_NOT_EXIST, userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.COMMITMENT_NOT_FOUND_TO_UPDATE);
            }



        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


    /**
     * Da de baja un estado de oferta con el estadoOferta de entrada
     *
     * @param idEstadoProyecto Objeto asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta con fecha de baja actualizada
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, ID_ESTADO_OFERTA_NULL
     */
    @Override
    public CtEstadosOferta bajaEstadosOferta(Integer idEstadoProyecto) throws Exception {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {

            CtEstadosOferta estadosOferta = estadoOfertaRepository.findById(idEstadoProyecto).get();


            if (estadosOferta == null) {
                log.error(LogConstants.LOG_TRY_BAJA_CTESTADOOFERTA, userLoggedIn, idEstadoProyecto, IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND);
            }

            log.debug(LogConstants.LOG_BAJA_CTESTADOOFERTA, userLoggedIn, idEstadoProyecto);

            estadosOferta.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            estadosOferta.setFechaBaja(new Date(System.currentTimeMillis()));
            estadoOfertaRepository.save(estadosOferta);

            log.debug(LogConstants.LOG_BAJA_CTESTADOPROYECTO, userLoggedIn, idEstadoProyecto,
                    estadosOferta.getIdCiaUsuarioBaja(), estadosOferta.getFechaBaja());
            return estadosOferta;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Comprueba que el id de estadoOferta es válido
     *
     * @param estadoOferta Objeto estado de oferta a validar
     * @throws IntranetException ID_ESTADO_OFERTA_NULL
     */
    private void validateIdEstadoOferta(CtEstadosOferta estadoOferta) throws IntranetException {
        if (estadoOferta.getIdEstadoOferta() == null) {
            log.error(LogConstants.LOG_CTESTADOOFERTA_ID_NOTNULL,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_ESTADO_OFERTA_NULL);
        }
    }

    /**
     * Comprueba que el nombre de estadoOferta es válido
     *
     * @param estadoOferta Objeto estado de oferta a validar
     * @throws IntranetException NAME_NULL
     */
    private void validateNombreEstadoOferta(CtEstadosOferta estadoOferta) throws IntranetException {
        if (estadoOferta.getNombre() == null) {
            log.error(LogConstants.LOG_CTESTADOOFERTA_NOMBRE_NOTNULL,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if (estadoOferta.getNombre().length() >= 50) {
            log.error(LogConstants.LOG_CTESTADOOFERTA_NOMBRE_LESS,
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }


    /**
     * Comprueba que el id del estadoOferta existe
     *
     * @param estadoOferta Objeto estado de oferta a validar
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND
     */
    private void validateExistIdEstadoOferta(CtEstadosOferta estadoOferta, EstadosOfertaOnStartupCache estadosOfertaCache) throws IntranetException {
        CtEstadosOferta estadoOfertaAux = estadosOfertaCache.getEstadoOfertaById(estadoOferta.getIdEstadoOferta());

        if (estadoOfertaAux == null) {
            log.error(LogConstants.LOG_ESTADOOFERTA_NOT_EXIST,
                    SecurityUtils.getCurrentUserLogin(),
                    estadoOferta.getIdEstadoOferta(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADO_OFERTA_NOT_FOUND);
        }
    }

    /**
     * Comprueba que el nombre del estadoOferta existe
     *
     * @param estadoOferta Objeto estado de oferta a validar
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND
     */
    private void validateExistNombreEstadoOferta(CtEstadosOferta estadoOferta, EstadosOfertaOnStartupCache estadosOfertaCache) throws IntranetException {
        CtEstadosOferta estadoOfertaAux = estadosOfertaCache.getEstadoOfertaByName(estadoOferta.getNombre());

        if (estadoOfertaAux == null) {
            log.error(LogConstants.LOG_ESTADOOFERTA_NOT_EXIST,
                    SecurityUtils.getCurrentUserLogin(),
                    estadoOferta.getIdEstadoOferta(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADO_OFERTA_NOT_FOUND);
        }
    }

    /**
     * Comprueba que el nombre del estadoOferta no existe
     *
     * @param estadoOferta Objeto estado de oferta a validar
     * @throws IntranetException ESTADO_OFERTA_ALREADY_EXIST
     */
    private void validateNotExistNameEstadoOferta(CtEstadosOferta estadoOferta, EstadosOfertaOnStartupCache estadosOfertaCache) throws IntranetException {
        CtEstadosOferta estadoOfertaAux = estadosOfertaCache.getEstadoOfertaByName(estadoOferta.getNombre());

        if (estadoOfertaAux != null && estadoOfertaAux.getFechaBaja() == null) {
            log.error(LogConstants.LOG_ESTADOOFERTA_EXIST,
                    SecurityUtils.getCurrentUserLogin(),
                    estadoOferta.getNombre(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADO_OFERTA_ALREADY_EXIST);
        }
    }

}
