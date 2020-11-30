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
            validateId(tipoCliente);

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

            validateName(tipoCliente);
            validateNotExistTipoCliente( tipoCliente, tipoclienteCache);
            CtTipoCliente tipoClienteNew = new CtTipoCliente();
            tipoClienteNew.setNombre(tipoCliente.getNombre());
            tipoClienteNew.setIdCiaUsuarioAlta(tipoCliente.getIdCiaUsuarioAlta());
            tipoClienteRepository.save(tipoClienteNew);
            tipoclienteCache.reconfigure();
            return tipoclienteCache.getTipoClienteByName(tipoCliente.getNombre());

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
            validateId(tipoCliente);
            validateName(tipoCliente);
            validateNameExists(tipoCliente,tipoClienteCache);

            CtTipoCliente tipoClienteAux = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTiposCliente());
            tipoClienteAux.setNombre(tipoCliente.getNombre());
            tipoClienteAux.setIdCiaUsuarioModificacion(tipoCliente.getIdCiaUsuarioModificacion());
            tipoClienteRepository.save(tipoClienteAux);
            tipoClienteCache.reconfigure();
            return tipoClienteCache.getTipoClienteById(tipoCliente.getIdTiposCliente());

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
            validateName(tipoClienteNew);
            CtTipoCliente tipoClienteObtenido = tipoClienteCache.getTipoClienteByName(nombre);
            if (tipoClienteObtenido == null) {
                throw new IntranetException(ErroresEnum.TIPOCLIENTE_NOT_FOUND);
            }
            log.debug("[{}] TipoCliente = {}", SecurityUtils.getCurrentUserLogin(), tipoClienteObtenido.toString());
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
            validateId(tipoCliente);
            validateNameExists(tipoCliente,tipoClienteCache);

            CtTipoCliente tipoClienteAux = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTiposCliente());
            tipoClienteAux.setIdCiaUsuarioBaja(tipoCliente.getIdCiaUsuarioBaja());
            tipoClienteAux.setFechaBaja(new Date(System.currentTimeMillis()));
            tipoClienteRepository.save(tipoClienteAux);
            tipoClienteCache.reconfigure();

            return tipoClienteCache.getTipoClienteById(tipoCliente.getIdTiposCliente());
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

    private void validateName(CtTipoCliente tipoCliente) throws IntranetException{
        log.debug("[{}] Validando el nombre [{}]",SecurityUtils.getCurrentUserLogin(), tipoCliente.getNombre());
        if (tipoCliente.getNombre() == null) {
            log.error("[{}] El campo nombre no esta especificado. Lanzando {}", SecurityUtils.getCurrentUserLogin(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPOCLIENTE_NAME_NULL);
        }
        if (tipoCliente.getNombre().length() > 100) {
            log.error("[{}] El campo nombre excede el máximo permitido. Lanzando {}", SecurityUtils.getCurrentUserLogin(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    private void validateId(CtTipoCliente tipoCliente) throws IntranetException {
        log.debug("[{}] Validando id [{}]",SecurityUtils.getCurrentUserLogin(), tipoCliente.getIdTiposCliente());
        if( tipoCliente.getIdTiposCliente()== null){
            log.error("[{}] TipoCliente no existe. Lanzando {}", SecurityUtils.getCurrentUserLogin(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_TIPOCLIENTE);
        }
    }

    private void validateNameExists(CtTipoCliente tipoCliente,TipoClienteOnStartupCache tipoClienteCache) throws IntranetException {
        CtTipoCliente tiposClienteAux1 = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTiposCliente());
        CtTipoCliente tiposClienteAux2 = tipoClienteCache.getTipoClienteByName(tipoCliente.getNombre());

        if (tiposClienteAux1 == null && tiposClienteAux2 == null) {
            log.error("[{}] tipo de desarrollo con nombre[{}] no existe. id[{}] No encontrado. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    tipoCliente.getNombre(),
                    tipoCliente.getIdTiposCliente(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPOCLIENTE_NOT_FOUND);
        }
    }

    private void validateNotExistTipoCliente(CtTipoCliente tipoCliente, TipoClienteOnStartupCache tipoClienteCache) throws IntranetException {
        CtTipoCliente tiposClienteAux1 = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTiposCliente());
        CtTipoCliente tiposClienteAux2 = tipoClienteCache.getTipoClienteByName(tipoCliente.getNombre());

        if (tiposClienteAux1 != null || tiposClienteAux2 != null) {
            log.error("[{}] tipo de desarrollo con nombre[{}] ya existe. id[{}] Encontrado. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    tipoCliente.getNombre(),
                    tiposClienteAux2.getIdTiposCliente(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPOCLIENTE_ALREADY_EXIST);
        }

    }
}
