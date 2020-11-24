package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoClienteOnStartupCache;
import es.futurespace.intranet.cache.onstartup.TipoDesarrolloOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCliente;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.TipoClienteRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TipoClienteServiceImpl implements TipoClienteService{

    private static final Logger log = FsLogManager.getLogger(TipoClienteServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();


    private static final String ENTITY_NAME = "Tipo Cliente";
    private static final String ERROR_CAMPOS_REPETIDOS_CODE = "Campos repetidos";
    private static final String ERROR_CAMPO_VACIO_CODE = "Campo vacío";
    private static final String ERROR_CAMPO_VACIO_NAME = "Debes rellenar el nombre";
    private static final String ERROR_NOT_FOUND_CODE = "No existe";
    private static final String ERROR_NOT_FOUND_NAME = "Tipo Cliente no encontrado";
    private static final String ERROR_CAMPOS_REPETIDOS_DESC = "Existe un tipo cliente con ese nombre";

    @Autowired
    private TipoClienteRepository tipoClienteRepository;

    @Override
    public List<CtTipoCliente> getAllTipoCliente() {
        try {
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();
            List<CtTipoCliente> tipoClientesList = tipoClienteCache.getAllTipoCliente();
            log.debug("[{}] tipoClienteList.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    tipoClientesList.size());
            if(log.isTraceEnabled()){
                tipoClientesList.forEach(e -> log.trace("[{}] {}",SecurityUtils.getCurrentUserLogin(), e));
            }
            return tipoClientesList;

        } catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }



    @Override
    public CtTipoCliente findTipoclienteById(Integer idTipoCliente) throws IntranetException {
        try {
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();

            /* Chech if tipoDesarrollo is valid*/
            CtTipoCliente tipoCliente = new CtTipoCliente();
            tipoCliente.setIdTiposCliente(idTipoCliente);
            validateId(idTipoCliente);

            CtTipoCliente tipoClienteObtenido = tipoClienteCache.getTipoClienteById(idTipoCliente);

            log.debug("[{}] tipoCliente = ", tipoClienteObtenido);
            if (tipoClienteObtenido == null) {
                log.error("[{}] tipoCliente con id[{}] = null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        idTipoCliente,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
            }

            return tipoClienteObtenido;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtTipoCliente createTipoCliente(CtTipoCliente tipoCliente) throws Exception {
        try {
            TipoClienteOnStartupCache tipoclienteCache = TipoClienteOnStartupCache.getInstance();

            validateName(tipoCliente.getNombre());

            CtTipoCliente tipoClienteNew = new CtTipoCliente();
            CtTipoCliente tipoClienteAux = tipoclienteCache.getTipoClienteByName(tipoCliente.getNombre());
            CtTipoCliente tipoClienteCreated = null;

            if (tipoClienteAux == null) {

                // set the params for tipoDesarrolloNew
                tipoClienteNew.setNombre(tipoCliente.getNombre());
                tipoClienteNew.setIdCiaUsuarioAlta(tipoCliente.getIdCiaUsuarioAlta());

                tipoClienteRepository.save(tipoClienteNew);

                tipoclienteCache.reconfigure();

                tipoClienteCreated = tipoclienteCache.getTipoClienteByName(tipoCliente.getNombre());

            } else {
                log.error("[{}] tipo cliente con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(), tipoCliente.getNombre(), tipoCliente.getIdTiposCliente(), IntranetException.class.getSimpleName());
                throw new IntranetException("TipoCliente already exists", ENTITY_NAME, ERROR_CAMPOS_REPETIDOS_CODE,
                        ERROR_CAMPOS_REPETIDOS_DESC);
            }
            return tipoClienteCreated;
        } catch (Exception e) {
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), e.getStackTrace() /*Utilities.printStackTrace(e)*/);
            throw e;
        }
    }

    @Override
    public CtTipoCliente updateTipoCliente(CtTipoCliente tipoCliente) throws Exception {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), tipoCliente);

            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();

            /* Check tipoDesarrollo is valid */
            validateId(tipoCliente.getIdTiposCliente());
            validateName(tipoCliente.getNombre());

            CtTipoCliente tipoClienteAux = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTiposCliente());
            CtTipoCliente tipoClienteUpdated = null;

            /* Check if tipoDesarrolloAux exist*/
            if (tipoClienteAux != null) {
                // set the params for tipoDesarrolloAux
                tipoClienteAux.setNombre(tipoCliente.getNombre());
                tipoClienteAux.setIdCiaUsuarioModificacion(tipoCliente.getIdCiaUsuarioModificacion());
                tipoClienteRepository.save(tipoClienteAux);
                tipoClienteCache.reconfigure();
                tipoClienteUpdated = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTiposCliente());

            } else {
                log.error("[{}] tipo de desarrollo con nombre[{}] no existe. id[{}] no encontrado. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        tipoCliente.getNombre(),
                        tipoCliente.getIdTiposCliente(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
            }

            return tipoClienteUpdated;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtTipoCliente findTipoclienteByName(String nombre) throws IntranetException {
        try {
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();
            CtTipoCliente tipoClienteNew=new CtTipoCliente();
            tipoClienteNew.setNombre(nombre);
            validateName(nombre);
            CtTipoCliente tipoClienteObtenido = tipoClienteCache.getTipoClienteByName(nombre);
            if (tipoClienteObtenido == null) {
                throw new IntranetException("UnidadEjecucion not foun by description",
                        ENTITY_NAME, ERROR_NOT_FOUND_CODE, ERROR_NOT_FOUND_NAME);
            }
            log.debug("[{}] UnidadEjecucion = {}", SecurityUtils.getCurrentUserLogin(), tipoClienteObtenido.toString());
            return tipoClienteObtenido;
        } catch (Exception e) {
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtTipoCliente bajaTipoCliente(CtTipoCliente tipoCliente) throws Exception {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), tipoCliente);

            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();

            /* Check tipoDesarrollo is valid */
            validateId(tipoCliente.getIdTiposCliente());

            CtTipoCliente tipoClienteAux = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTiposCliente());
            CtTipoCliente tipoClienteDischarged = null;

            /* Check if tipoDesarrolloAux exist */
            if (tipoClienteAux != null) {

                // set the params for tipoDesarrolloAux
                tipoClienteAux.setIdCiaUsuarioBaja(tipoCliente.getIdCiaUsuarioBaja());
                tipoClienteAux.setFechaBaja(new Date(System.currentTimeMillis()));

                tipoClienteRepository.save(tipoClienteAux);

                tipoClienteCache.reconfigure();

                tipoClienteDischarged = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTiposCliente());

            } else {
                log.error("[{}] tipo de desarrollo con nombre[{}] no existe. id[{}] no encontrado. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        tipoCliente.getNombre(),
                        tipoCliente.getIdTiposCliente(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
            }

            return tipoClienteDischarged;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }

    }

    @Override
    public List<CtTipoCliente> getTipoClienteFiltereActive() {
            try {
                TipoClienteOnStartupCache tipoClienteOnStartupCache = TipoClienteOnStartupCache.getInstance();
                List<CtTipoCliente> tipoClienteList = tipoClienteOnStartupCache.getAllTipoClienteFilterActive();

                log.debug("[{}] tipoClienteList.size = {}",
                        SecurityUtils.getCurrentUserLogin(),
                        tipoClienteList.size());
                if (log.isTraceEnabled()) {
                    tipoClienteList.forEach(e -> log.trace("[{}] {}", SecurityUtils.getCurrentUserLogin(), e));
                }

                return tipoClienteList;
            }
            catch (Exception e){
                log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
                errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
                throw e;
            }
    }


    @Override
    public void validateName(String nombre) throws IntranetException{
        log.debug("[{}] Validando el nombre [{}]",SecurityUtils.getCurrentUserLogin(), nombre);
        if (nombre == null) {
            log.error("[{}] El campo nombre no esta especificado. Lanzando {}", SecurityUtils.getCurrentUserLogin(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetInvalidParamException("UnidadEjecucion description is null",
                    ENTITY_NAME, ERROR_CAMPO_VACIO_CODE, ERROR_CAMPO_VACIO_NAME);
        }
    }

    @Override
    public void validateId(Integer id) throws IntranetException {
        log.debug("[{}] Validando id [{}]",SecurityUtils.getCurrentUserLogin(), id);
        if(id == null){
            log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", SecurityUtils.getCurrentUserLogin(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_TIPOCLIENTE);
        }
    }

    @Override
    public void validateNameExists(TipoClienteOnStartupCache tipoClienteCache, Integer idTipoCliente, String nombre, Integer userLoggedIn) throws IntranetException {
        CtTipoCliente tipoCliente = tipoClienteCache.getTipoClienteByName(nombre);
        if(tipoCliente != null && nombreExists(tipoCliente, nombre, idTipoCliente)){
            log.error("[{}] tipocLIENTE con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                    userLoggedIn, nombre, idTipoCliente, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPOCLIENTE_ALREADY_EXIST);
        }
    }

    private static boolean nombreExists(CtTipoCliente tipoCliente, String nombre, Integer id){
        return tipoCliente.getNombre().equals(nombre) && tipoCliente.getFechaBaja() == null &&
                !tipoCliente.getIdTiposCliente().equals(id);
    }
}
