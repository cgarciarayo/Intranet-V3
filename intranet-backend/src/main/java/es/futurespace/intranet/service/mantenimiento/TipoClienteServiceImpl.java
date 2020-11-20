package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoClienteOnStartupCache;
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
    public List<CtTipoCliente> getAllTipoCliente(Integer idCia) {
        try {
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();
            List<CtTipoCliente> tipoClientesList = tipoClienteCache.getAllTipoCliente();
            log.debug("[{}] tipoClienteList.size = {}", idCia, tipoClientesList.size());
            if(log.isTraceEnabled()){
                tipoClientesList.forEach(e -> log.trace("[{}] {}",idCia, e));
            }
            return tipoClientesList;
        } catch (Exception e){
            log.error("[{}] {} : {}", idCia, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", idCia, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtTipoCliente getTipoCliente(Integer id, Integer idCia) throws IntranetException {
        try {
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();
            //validacion
            validateId(id, idCia);
            CtTipoCliente tipoCliente = TipoClienteOnStartupCache.getInstance().getTipoClienteById(id);
            log.debug("[{}] tipoCliente = ", tipoCliente);
            if(tipoCliente == null){
                log.error("[{}] tipoCliente con id[{}] = null. Lanzando {}", idCia, id,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPOCLIENTE_NOT_FOUND);
            }
            return tipoCliente;
        } catch (Exception e){
            log.error("[{}] {} : {}", idCia, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", idCia, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtTipoCliente createTipoCliente(CtTipoCliente tipoCliente, Integer idCia) throws Exception {
        try {
            TipoClienteOnStartupCache tipoclienteCache = TipoClienteOnStartupCache.getInstance();
            // validacion
            String nombre = tipoCliente.getNombre();
            validateName(nombre, idCia);
            log.debug("[{}] Buscando Tipo de cliente con nombre=[{}]", idCia, nombre);
            if (tipoclienteCache.getTipoClienteByName(nombre) != null) {
                log.error("[{}] tipo cliente con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                        idCia, nombre, tipoCliente.getIdTiposCliente(), IntranetException.class.getSimpleName());
                throw new IntranetException("TipoCliente already exists", ENTITY_NAME, ERROR_CAMPOS_REPETIDOS_CODE,
                        ERROR_CAMPOS_REPETIDOS_DESC);
            }
            tipoCliente.setIdCiaUsuarioAlta(idCia);
            tipoCliente=tipoClienteRepository.save(tipoCliente);
            tipoclienteCache.reconfigure();
            log.debug("[{}] UnidadEjecucion = {}",idCia, tipoCliente.toString());
            return tipoCliente;
        } catch (Exception e) {
            log.error("[{}] {} : {}", idCia, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", idCia, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtTipoCliente updateTipoCliente(CtTipoCliente tipoCliente, Integer idCia) throws Exception {
        try {
            TipoClienteOnStartupCache tipoClienteCache=TipoClienteOnStartupCache.getInstance();
            log.debug("[{}] {}", idCia, tipoCliente.toString());
            //validacion
            validateName(tipoCliente.getNombre(), idCia);
            CtTipoCliente result = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTiposCliente());
            if (result == null) {
                throw new IntranetInvalidParamException("Trying to update non existent UnidadEjecucion",
                        ENTITY_NAME, ERROR_NOT_FOUND_CODE, ERROR_NOT_FOUND_NAME);
            }
            log.debug("[{}] Actualizando Tipo Cliente con id[{}]", idCia, tipoCliente.getIdTiposCliente());

            if(!tipoCliente.getNombre().equals(result.getNombre())){
                result.setNombre(tipoCliente.getNombre());
            }
            //insertamos última fecha de modificación y el usuario que la está realizando
            result.setIdCiaUsuarioModificacion(SecurityUtils.getCurrentUserUidCia());
            tipoCliente = tipoClienteRepository.save(result);
            tipoClienteCache.reconfigure();
            log.debug("[{}] Tipo cliente = {}"+idCia, tipoCliente.toString());
            return tipoCliente;
        } catch (Exception e) {
            log.error("[{}] {} : {}", idCia, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", idCia, Utilities.printStackTrace(e));
            throw e;
        }
    }


    /*public List<TipoCliente> getTipoClienteActivoList(Integer idCia) throws IntranetException {
        try{
            List<TipoCliente> tipoClientesActiveList = tipoClienteRepository.getAllNotFechaBaja();
            log.debug("[{}] TipoClienteActiveList.size = {}", idCia, tipoClientesActiveList.size());

            return tipoClientesActiveList;

        } catch (Exception e){
            log.error("[{}] {} : {}", idCia, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", idCia, Utilities.printStackTrace(e));
            throw  e;
        }
    }*/

    @Override
    public CtTipoCliente findTipoclienteByName(String nombre, Integer idCia) throws IntranetException {
        try {
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();
            CtTipoCliente tipoCliente = tipoClienteCache.getTipoClienteByName(nombre);
            if (tipoCliente == null) {
                throw new IntranetException("UnidadEjecucion not foun by description",
                        ENTITY_NAME, ERROR_NOT_FOUND_CODE, ERROR_NOT_FOUND_NAME);

            }
            log.debug("[{}] UnidadEjecucion = {}", idCia, tipoCliente.toString());
            return tipoCliente;
        } catch (Exception e) {
            log.error("[{}] {} : {}", idCia, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", idCia, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtTipoCliente bajaTipoCliente(Integer tipoClienteid, Integer idCia) throws Exception {
        try{
            //validación
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();
            CtTipoCliente deleteTipoCliente = tipoClienteCache.getTipoClienteById(tipoClienteid);
            if (deleteTipoCliente == null) {
                log.error("[{}] Intentando dar de baja un tipo cliente con id[{}] no existente. Lanzando {}",
                        idCia, tipoClienteid, IntranetException.class.getSimpleName());
                throw new IntranetException("TipoCliente not found",
                        ENTITY_NAME, ERROR_NOT_FOUND_CODE, ERROR_NOT_FOUND_NAME);
            }
            deleteTipoCliente.setIdCiaUsuarioBaja(idCia);
            deleteTipoCliente.setFechaBaja(new Date(System.currentTimeMillis()));
            log.debug("[{}] Dando de baja TipoCliente con id[{}]", idCia, tipoClienteid);

            deleteTipoCliente.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
            tipoClienteRepository.save(deleteTipoCliente);
            tipoClienteCache.reconfigure();
            log.debug("[{}] TipoCliente con id[{}] dada de baja. idCiausuarioBaja=[{}], fechaBaja=[{}]", idCia,
                    tipoClienteid,deleteTipoCliente.getIdCiaUsuarioBaja(), deleteTipoCliente.getFechaBaja());
            return deleteTipoCliente;
        } catch (Exception e){
            log.error("[{}] {} : {}", idCia, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", idCia, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<CtTipoCliente> getTipoClienteActivoList(Integer idCia) throws IntranetException {
        return null;
    }

    @Override
    public void validateName(String nombre, Integer idCia) throws IntranetException{
        log.debug("[{}] Validando el nombre [{}]",idCia, nombre);
        if (nombre == null) {
            log.error("[{}] El campo nombre no esta especificado. Lanzando {}", idCia,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetInvalidParamException("UnidadEjecucion description is null",
                    ENTITY_NAME, ERROR_CAMPO_VACIO_CODE, ERROR_CAMPO_VACIO_NAME);
        }
    }

    @Override
    public void validateId(Integer id, Integer userLoggedIn) throws IntranetException {
        log.debug("[{}] Validando id [{}]",userLoggedIn, id);
        if(id == null){
            log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", userLoggedIn,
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
