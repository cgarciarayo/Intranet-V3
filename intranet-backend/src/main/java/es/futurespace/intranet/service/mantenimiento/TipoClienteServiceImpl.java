package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.TipoClienteOnStartupCache;

import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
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
import java.util.Optional;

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
    public CtTipoCliente getTipoClienteById(Integer idTipoCli) throws IntranetException {
        try {
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();

            /* Chech if valores is valid*/
            CtTipoCliente tipoCliente = new CtTipoCliente();
            tipoCliente.setIdTipoCli(idTipoCli);
            validateId(tipoCliente);

            CtTipoCliente tipoClienteObtenido = tipoClienteCache.getTipoClienteById(idTipoCli);

            log.debug("[{}] tipoCliente = ", tipoClienteObtenido);
            if (tipoClienteObtenido == null) {
                log.error("[{}] tipoCliente con id[{}] = null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        idTipoCli,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPOCLIENTE_NOT_FOUND);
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

            /* Check valores is valid */
            validateId(tipoCliente);
            validateName(tipoCliente);
            validateNameExists(tipoCliente,tipoClienteCache);

            CtTipoCliente tipoClienteAux = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTipoCli());
            tipoClienteAux.setNombre(tipoCliente.getNombre());
            tipoClienteAux.setIdCiaUsuarioModificacion(tipoCliente.getIdCiaUsuarioModificacion());
            //tipoClienteRepository.save(tipoClienteAux);
            tipoClienteRepository.updateTiposCliente(tipoClienteAux.getIdTipoCli(),tipoClienteAux.getNombre(),tipoClienteAux.getIdCiaUsuarioModificacion());
            tipoClienteCache.reconfigure();
            Optional<CtTipoCliente> tipoClienteReturn = tipoClienteRepository.findById(tipoClienteAux.getIdTipoCli());

            log.debug("[{}] CtTipoCliente = {}",SecurityUtils.getCurrentUserLogin(), tipoCliente);
            return tipoClienteReturn.orElseGet(CtTipoCliente::new);

        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtTipoCliente getTipoClienteByName(String nombre) throws IntranetException {
        try {
            TipoClienteOnStartupCache tipoClienteCache = TipoClienteOnStartupCache.getInstance();
            CtTipoCliente tipoClienteNew=new CtTipoCliente();
            tipoClienteNew.setNombre(nombre);
            validateName(tipoClienteNew);
            CtTipoCliente tipoClienteObtenido = tipoClienteCache.getTipoClienteByName(nombre);
            if (tipoClienteObtenido == null) {
                throw new IntranetException(ErroresEnum.TIPOCLIENTE_NOT_FOUND);
            }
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

            /* Check valores is valid */
            validateId(tipoCliente);
            validateNameExists(tipoCliente,tipoClienteCache);

            CtTipoCliente tipoClienteAux = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTipoCli());
            tipoClienteAux.setIdCiaUsuarioBaja(tipoCliente.getIdCiaUsuarioBaja());
            tipoClienteAux.setFechaBaja(new Date(System.currentTimeMillis()));
            tipoClienteRepository.save(tipoClienteAux);
            tipoClienteCache.reconfigure();

            return tipoClienteCache.getTipoClienteById(tipoCliente.getIdTipoCli());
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
        if (tipoCliente.getNombre().length() >= 50) {
            log.error("[{}] El campo nombre excede el máximo permitido. Lanzando {}", SecurityUtils.getCurrentUserLogin(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    private void validateId(CtTipoCliente tipoCliente) throws IntranetException {
        log.debug("[{}] Validando id [{}]",SecurityUtils.getCurrentUserLogin(), tipoCliente.getIdTipoCli());
        if( tipoCliente.getIdTipoCli() == null){
            log.error("[{}] TipoCliente no existe. Lanzando {}", SecurityUtils.getCurrentUserLogin(),
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_TIPOCLIENTE);
        }
    }

    private void validateNameExists(CtTipoCliente tipoCliente,TipoClienteOnStartupCache tipoClienteCache) throws IntranetException {
        CtTipoCliente tiposClienteAux1 = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTipoCli());
        CtTipoCliente tiposClienteAux2 = tipoClienteCache.getTipoClienteByName(tipoCliente.getNombre());

        if (tiposClienteAux1 == null && tiposClienteAux2 == null) {
            log.error("[{}] valores con nombre[{}] no existe. id[{}] No encontrado. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    tipoCliente.getNombre(),
                    tipoCliente.getIdTipoCli(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPOCLIENTE_NOT_FOUND);
        }
    }

    private void validateNotExistTipoCliente(CtTipoCliente tipoCliente, TipoClienteOnStartupCache tipoClienteCache) throws IntranetException {
        CtTipoCliente tiposClienteAux1 = tipoClienteCache.getTipoClienteById(tipoCliente.getIdTipoCli());
        CtTipoCliente tiposClienteAux2 = tipoClienteCache.getTipoClienteByName(tipoCliente.getNombre());

        if (tiposClienteAux1 != null || tiposClienteAux2 != null) {
            log.error("[{}] valores con nombre[{}] ya existe. id[{}] Encontrado. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    tipoCliente.getNombre(),
                    tiposClienteAux2.getIdTipoCli(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPOCLIENTE_ALREADY_EXIST);
        }

    }
}
