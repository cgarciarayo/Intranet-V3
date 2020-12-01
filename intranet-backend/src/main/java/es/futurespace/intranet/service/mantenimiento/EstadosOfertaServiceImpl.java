package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.EstadosOfertaOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EstadoOfertaRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class EstadosOfertaServiceImpl implements EstadosOfertaService {

    private static final Logger log = FsLogManager.getLogger(EstadosOfertaServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    EstadoOfertaRepository estadoOfertaRepository;

    /**
     * Devuelve una lista con todos los estados de oferta
     * @return List<CtEstadosOferta> Lista con los estados de oferta
     */
    @Override
    public List<CtEstadosOferta> getAllEstadosOferta() {
        try {
            EstadosOfertaOnStartupCache estadoOfertaCache = EstadosOfertaOnStartupCache.getInstance();
            List<CtEstadosOferta> estadosOfertaList = estadoOfertaCache.getAllEstadosOferta();

            log.debug("[{}] estadosOfertaList.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    estadosOfertaList.size());
            if (log.isTraceEnabled()) {
                estadosOfertaList.forEach(e -> log.trace("[{}] {}", SecurityUtils.getCurrentUserLogin(), e));
            }

            return estadosOfertaList;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve una lista con todos los estados de oferta activos
     * @return List<CtEstadosOferta> Lista con los estados de oferta con el campo fechaBaja!=null
     */
    @Override
    public List<CtEstadosOferta> getAllEstadosOfertaFilterActive(){
        try {
            EstadosOfertaOnStartupCache estadoOfertaCache = EstadosOfertaOnStartupCache.getInstance();
            List<CtEstadosOferta> estadosOfertaList = estadoOfertaCache.getAllEstadosOfertaFilterActive();

            log.debug("[{}] estadosOfertaList.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    estadosOfertaList.size());
            if (log.isTraceEnabled()) {
                estadosOfertaList.forEach(e -> log.trace("[{}] {}", SecurityUtils.getCurrentUserLogin(), e));
            }

            return estadosOfertaList;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtEstadosOferta getEstadoOfertaById(Integer idEstadoOferta) throws IntranetException {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), idEstadoOferta);

            EstadosOfertaOnStartupCache estadoOfertaCache = EstadosOfertaOnStartupCache.getInstance();
            CtEstadosOferta estadoOfertaAux = new CtEstadosOferta();
            estadoOfertaAux.setIdEstadoOferta(idEstadoOferta);

            /* Check estadoOfertaAux is valid */
            validateIdEstadoOferta(estadoOfertaAux);
            validateExistIdEstadoOferta(estadoOfertaAux, estadoOfertaCache);

            return estadoOfertaCache.getEstadoOfertaById(idEstadoOferta);

        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Devuelve el estado de oferta con el nombre de entrada asociado
     * @param nombre Nombre asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta devuelto
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, NAME_NULL
     */
    @Override
    public CtEstadosOferta getEstadoOfertaByName(String nombre) throws IntranetException {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), nombre);

            EstadosOfertaOnStartupCache estadoOfertaCache = EstadosOfertaOnStartupCache.getInstance();
            CtEstadosOferta estadoOfertaAux = new CtEstadosOferta();
            estadoOfertaAux.setNombre(nombre);

            /* Check estadoOfertaAux is valid */
            validateNombreEstadoOferta(estadoOfertaAux);
            validateExistNombreEstadoOferta(estadoOfertaAux, estadoOfertaCache);

            return estadoOfertaCache.getEstadoOfertaByName(nombre);

        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Crea un estado de oferta con el estadoOferta de entrada
     * @param estadoOferta Obeto asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta creado
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, ESTADO_OFERTA_ALREADY_EXIST, ID_ESTADO_OFERTA_NULL, NAME_NULL,
     */
    @Override
    public CtEstadosOferta createEstadoOferta(CtEstadosOferta estadoOferta) throws IntranetException {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), estadoOferta);

            EstadosOfertaOnStartupCache estadoOfertaCache = EstadosOfertaOnStartupCache.getInstance();

            /* Check tipoDesarrollo is valid */
            validateNombreEstadoOferta(estadoOferta);
            validateNotExistNameEstadoOferta(estadoOferta, estadoOfertaCache);

            /* Set params for estadoOfertaAux */
            CtEstadosOferta estadoOfertaAux = new CtEstadosOferta();
            estadoOfertaAux.setNombre(estadoOferta.getNombre());
            estadoOfertaAux.setIdCiaUsuarioAlta(estadoOferta.getIdCiaUsuarioAlta());

            /* Saving estadoOfertaAux */
            estadoOfertaRepository.save(estadoOfertaAux);

            /* Refresh cache */
            estadoOfertaCache.reconfigure();

            return estadoOfertaCache.getEstadoOfertaByName(estadoOferta.getNombre());

        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Actualiza un estado de oferta con el estadoOferta de entrada
     * @param estadoOferta Obeto asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta actualizado
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, ESTADO_OFERTA_ALREADY_EXIST, ID_ESTADO_OFERTA_NULL, NAME_NULL,
     */
    @Override
    public CtEstadosOferta updateEstadoOferta(CtEstadosOferta estadoOferta) throws IntranetException {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), estadoOferta);

            EstadosOfertaOnStartupCache estadoOfertaCache = EstadosOfertaOnStartupCache.getInstance();

            /* Check tipoDesarrollo is valid */
            validateIdEstadoOferta(estadoOferta);
            validateNombreEstadoOferta(estadoOferta);
            validateExistIdEstadoOferta(estadoOferta, estadoOfertaCache);
            validateNotExistNameEstadoOferta(estadoOferta, estadoOfertaCache);

            /* Set params for estadoOfertaAux */
            CtEstadosOferta estadoOfertaAux = estadoOfertaCache.getEstadoOfertaById(estadoOferta.getIdEstadoOferta());
            estadoOfertaAux.setNombre(estadoOferta.getNombre());
            estadoOfertaAux.setIdCiaUsuarioModi(estadoOferta.getIdCiaUsuarioModi());

            /* Saving estadoOfertaAux */
            estadoOfertaRepository.save(estadoOfertaAux);

            /* Refresh cache */
            estadoOfertaCache.reconfigure();

            return estadoOfertaCache.getEstadoOfertaById(estadoOferta.getIdEstadoOferta());

        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Da de baja un estado de oferta con el estadoOferta de entrada
     * @param estadoOferta Objeto asociado a un estado de oferta
     * @return CtEstadosOferta Objeto estado de oferta con fecha de baja actualizada
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND, ID_ESTADO_OFERTA_NULL
     */
    @Override
    public CtEstadosOferta dischargeEstadoOferta(CtEstadosOferta estadoOferta) throws IntranetException {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), estadoOferta);

            EstadosOfertaOnStartupCache estadoOfertaCache = EstadosOfertaOnStartupCache.getInstance();

            /* Check tipoDesarrollo is valid */
            validateIdEstadoOferta(estadoOferta);
            validateExistIdEstadoOferta(estadoOferta, estadoOfertaCache);

            /* Set params for estadoOfertaAux */
            CtEstadosOferta estadoOfertaAux = estadoOfertaCache.getEstadoOfertaById(estadoOferta.getIdEstadoOferta());
            estadoOfertaAux.setIdCiaUsuarioBaja(estadoOferta.getIdCiaUsuarioBaja());
            estadoOfertaAux.setFechaBaja(new Date(System.currentTimeMillis()));

            /* Saving estadoOfertaAux */
            estadoOfertaRepository.save(estadoOfertaAux);

            /* Refresh cache */
            estadoOfertaCache.reconfigure();

            return estadoOfertaCache.getEstadoOfertaById(estadoOferta.getIdEstadoOferta());

        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Comprueba que el id de estadoOferta es valido
     * @param estadoOferta Objeto estado de oferta a validar
     * @throws IntranetException ID_ESTADO_OFERTA_NULL
     */
    private void validateIdEstadoOferta (CtEstadosOferta estadoOferta) throws IntranetException {
        if (estadoOferta.getIdEstadoOferta() == null) {
            log.error("[{}] El id del estado de oferta no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_ESTADO_OFERTA_NULL);
        }
    }
    /**
     * Comprueba que el nombre de estadoOferta es valido
     * @param estadoOferta Objeto estado de oferta a validar
     * @throws IntranetException NAME_NULL
     */
    private void validateNombreEstadoOferta (CtEstadosOferta estadoOferta) throws IntranetException {
        if (estadoOferta.getNombre() == null) {
            log.error("[{}] El nombre del estado de oferta no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if (estadoOferta.getNombre().length() >= 50) {
            log.error("[{}] El nombre del estado de oferta no puede exceder 50 caracteres. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }


    /**
     * Comprueba que el id del estadoOferta existe
     * @param estadoOferta Objeto estado de oferta a validar
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND
     */
    private void validateExistIdEstadoOferta(CtEstadosOferta estadoOferta, EstadosOfertaOnStartupCache estadosOfertaCache) throws IntranetException {
        CtEstadosOferta estadoOfertaAux = estadosOfertaCache.getEstadoOfertaById(estadoOferta.getIdEstadoOferta());

        if (estadoOfertaAux == null) {
            log.error("[{}] Estado de oferta con id[{}] no existe. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    estadoOferta.getIdEstadoOferta(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADO_OFERTA_NOT_FOUND);
        }
    }
    /**
     * Comprueba que el nombre del estadoOferta existe
     * @param estadoOferta Objeto estado de oferta a validar
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND
     */
    private void validateExistNombreEstadoOferta(CtEstadosOferta estadoOferta, EstadosOfertaOnStartupCache estadosOfertaCache) throws IntranetException {
        CtEstadosOferta estadoOfertaAux = estadosOfertaCache.getEstadoOfertaByName(estadoOferta.getNombre());

        if (estadoOfertaAux == null) {
            log.error("[{}] Estado de oferta con id[{}] no existe. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    estadoOferta.getIdEstadoOferta(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADO_OFERTA_NOT_FOUND);
        }
    }

    /**
     * Comprueba que el nombre del estadoOferta no existe existe
     * @param estadoOferta Objeto estado de oferta a validar
     * @throws IntranetException ESTADO_OFERTA_ALREADY_EXIST
     */
    private void validateNotExistNameEstadoOferta(CtEstadosOferta estadoOferta, EstadosOfertaOnStartupCache estadosOfertaCache) throws IntranetException {
        CtEstadosOferta estadoOfertaAux = estadosOfertaCache.getEstadoOfertaByName(estadoOferta.getNombre());

        if (estadoOfertaAux != null) {
            log.error("[{}] Estado de oferta con nombre {} ya existe. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    estadoOferta.getNombre(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ESTADO_OFERTA_ALREADY_EXIST);
        }
    }

}
