package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.cache.onstartup.ValoresOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.ValoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ValoresServiceImpl implements ValoresService {
    private static final Logger log = FsLogManager.getLogger(TipoDesarrolloServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    @Autowired
    ValoresRepository valoresRepository;

    @Override
    public List<CtValores> getAllValores()  {
        try{
            ValoresOnStartupCache valoresStartupCache = ValoresOnStartupCache.getInstance();
            List<CtValores> valoresList=valoresStartupCache.getAllValores();

            log.debug("[{}] tipoDesarrolloList.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    valoresList.size());
            if (log.isTraceEnabled()) {
                valoresList.forEach(e -> log.trace("[{}] {}", SecurityUtils.getCurrentUserLogin(), e));
            }

            return valoresList;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtValores createValores(CtValores valores) throws Exception {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(),valores);

            ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

            /* Chech if tipoDesarrollo is valid*/
            validateDescripcion(valores.getDescripcion());
            validateNameExists(valoresCache, valores.getId(),valores.getDescripcion(),SecurityUtils.getCurrentUserUidCia());

            /* Set params for tipoDesarrolloNew */
            CtValores valoresNew = new CtValores();
            valoresNew.setDescripcion(valores.getDescripcion());
            valoresNew.setClave(valores.getClave());
            valoresNew.setTipo(valores.getTipo());
            valoresNew.setValor(valores.getValor());
            valoresNew.setIdCiaUsuarioAlta(valores.getIdCiaUsuarioAlta());

            /* Saving tipoDesarrolloNew */
            valoresRepository.save(valoresNew);

            /* Refresh cache */
            valoresCache.reconfigure();

            return valoresCache.getValoresByDesc(valores.getDescripcion());

        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), e.getStackTrace() /*Utilities.printStackTrace(e)*/);
            throw e;
        }
    }

    @Override
    public CtValores updateValores(CtValores valores) throws Exception {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), valores);

            ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

            /* Check tipoDesarrollo is valid */
            validateIdValores(valores.getId());
            validateDescripcion(valores.getDescripcion());
            validateNameExists(valoresCache,valores.getId(),valores.getDescripcion(),SecurityUtils.getCurrentUserUidCia());

            /* Set params for tipoDesarrolloAux */
            CtValores valoresAux = valoresCache.getValoresByDesc(valores.getDescripcion());
            valoresAux.setDescripcion(valores.getDescripcion());
            valoresAux.setValor(valores.getValor());
            valoresAux.setTipo(valores.getTipo());
            valoresAux.setClave(valores.getClave());
            valoresAux.setIdCiaUsuarioModificacion(valores.getIdCiaUsuarioModificacion());

            /* Saving tipoDesarrolloAux */
            valoresRepository.save(valoresAux);

            /* Refresh cache */
            valoresCache.reconfigure();

            return valoresCache.getValoresById(valores.getId());

        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtValores bajaValores(CtValores valores) throws Exception {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), valores);

            ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

            /* Check tipoDesarrollo is valid */
            validateIdValores(valores.getId());
            validateNameExists(valoresCache, valores.getId(),valores.getDescripcion(),SecurityUtils.getCurrentUserUidCia());

            /* Set params for tipoDesarrolloAux */
            CtValores valoresAux = valoresCache.getValoresById(valores.getId());
            valoresAux.setIdCiaUsuarioBaja(valores.getIdCiaUsuarioBaja());
            valoresAux.setFechaBaja(new Date(System.currentTimeMillis()));

            /* Saving tipoDesarrolloAux */
            valoresRepository.save(valoresAux);

            /* Refresh cache */
            valoresCache.reconfigure();

            return valoresCache.getValoresById(valores.getId());

        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<CtValores> getValoresFiltereActive() {
        try{
            ValoresOnStartupCache valoresOnStartupCache =ValoresOnStartupCache.getInstance();
            List<CtValores> valoresList=valoresOnStartupCache.getAllValoresFilterActive();

            log.debug("[{}] tipoDesarrolloList.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    valoresList.size());
            if (log.isTraceEnabled()) {
                valoresList.forEach(e -> log.trace("[{}] {}", SecurityUtils.getCurrentUserLogin(), e));
            }
            return  valoresList;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtValores findValoresByDescripcion(String descripcion) throws IntranetException {
        try {
            ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

            /* Chech if tipoDesarrollo is valid*/
            CtValores valores = new CtValores();
            valores.setDescripcion(descripcion);
            validateDescripcion(descripcion);

            CtValores valoresObtenido = valoresCache.getValoresByDesc(descripcion);

            log.debug("[{}] valores = ", valoresObtenido);
            if (valoresObtenido == null) {
                log.error("[{}] tipoDesarrollo con nombre[{}] = null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        descripcion,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
            }

            return valoresObtenido;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public CtValores findValoresByIdValores(Integer idValores) throws IntranetException {
        try {
            ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

            /* Chech if tipoDesarrollo is valid*/
            CtValores valores = new CtValores();
            valores.setId(idValores);
            validateIdValores(idValores);

            CtValores valoresObtenido = valoresCache.getValoresById(idValores);

            log.debug("[{}] tipoDesarrollo = ", valoresObtenido);
            if (valoresObtenido == null) {
                log.error("[{}] valores con id[{}] = null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        idValores,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND);
            }

            return valoresObtenido;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public void validateDescripcion(String descripcion) throws IntranetException {
        if(descripcion == null){
            log.error("[{}] valores con descripcion[{}] no existe. descripcion no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    descripcion,
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
    }

    @Override
    public void validateIdValores(Integer idValores) throws IntranetException {
        if (idValores == null) {
            log.error("[{}] valores con id[{}] no existe. id no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    idValores,
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_TIPO_DESARROLLO_NULL);
        }
    }

    @Override
    public void validateNameExists(ValoresOnStartupCache valores, Integer idValores, String descripcion, Integer userLoggedIn) throws IntranetException {
        CtValores valoresAux = valores.getValoresByDesc(descripcion);
        if(valoresAux != null && descripcionExists(valoresAux, descripcion, idValores)){
            log.error("[{}] tipocLIENTE con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
                    userLoggedIn, descripcion, idValores, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.TIPOCLIENTE_ALREADY_EXIST);
        }
    }

    private static boolean descripcionExists(CtValores valores, String descripcion, Integer id){
        return valores.getDescripcion().equals(descripcion) && valores.getFechaBaja() == null &&
                !valores.getId().equals(id);
    }
}
