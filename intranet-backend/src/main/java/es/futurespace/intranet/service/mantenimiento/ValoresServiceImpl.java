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

/**
 * Clase que implementa interfaz ValoresService para la gestion de operaciones relativas a Valores
 */
@Service
public class ValoresServiceImpl implements ValoresService {
    private static final Logger log = FsLogManager.getLogger(ValoresServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";
    private static final String LOG_TRACE_RESPONSE = "[{}] {}";


    private final ValoresRepository valoresRepository;

    @Autowired
    public ValoresServiceImpl(ValoresRepository valoresRepository) {
        this.valoresRepository = valoresRepository;
    }

    /**
     * Metodo que obtiene todos los valores existentes
     * @return listado de objetos CtValores con los compromisos existentes
     */
    @Override
    public List<CtValores> getAllValores()  {
        try{
            ValoresOnStartupCache valoresStartupCache = ValoresOnStartupCache.getInstance();
            List<CtValores> valoresList=valoresStartupCache.getAllValores();

            log.debug("[{}] valores.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    valoresList.size());
            if (log.isTraceEnabled()) {
                valoresList.forEach(e -> log.trace(LOG_TRACE_RESPONSE, SecurityUtils.getCurrentUserLogin(), e));
            }

            return valoresList;
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que da de alta un valor
     * @param valores objeto CtValores con la informacion del valor a dar de alta
     * @return objeto CtValores creado
     * @throws Exception si ya existe un valor con el mismo nombre al dar el alta el valor
     */
    @Override
    public CtValores createValores(CtValores valores) throws Exception {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(),valores);

            ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

            /* Chech if valores is valid*/
            validateDescripcion(valores.getDescripcion());
            validateNameExists(valoresCache, valores.getIdValores(),valores.getDescripcion(),SecurityUtils.getCurrentUserUidCia());

            /* Set params for valores */
            CtValores valoresNew = new CtValores();
            valoresNew.setDescripcion(valores.getDescripcion());
            valoresNew.setClave(valores.getClave());
            valoresNew.setTipo(valores.getTipo());
            valoresNew.setValor(valores.getValor());
            valoresNew.setIdCiaUsuarioAlta(valores.getIdCiaUsuarioAlta());

            /* Saving valores */
            valoresRepository.save(valoresNew);

            /* Refresh cache */
            valoresCache.reconfigure();

            return valoresCache.getValoresByDesc(valores.getDescripcion());

        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getStackTrace() /*Utilities.printStackTrace(e)*/);
            throw e;
        }
    }

    /**
     * Metodo que actualiza un valor
     * @param valores objeto CtValores con la información del valor a actualizar
     * @return objeto CtValores actualizado
     * @throws Exception si no se encuentra el valor a actualizar
     */
    @Override
    public CtValores updateValores(CtValores valores) throws Exception {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), valores);

            ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

            /* Check valores is valid */
            validateIdValores(valores.getIdValores());
            validateDescripcion(valores.getDescripcion());
            validateNameExists(valoresCache,valores.getIdValores(),valores.getDescripcion(),SecurityUtils.getCurrentUserUidCia());
            validateKey(valores.getClave());
            validateType(valores.getTipo());
            validateValue(valores.getValor());

            /* Set params for valores */
            CtValores valoresAux = valoresCache.getValoresById(valores.getIdValores());
            valoresAux.setDescripcion(valores.getDescripcion());
            valoresAux.setValor(valores.getValor());
            valoresAux.setTipo(valores.getTipo());
            valoresAux.setClave(valores.getClave());
            valoresAux.setIdCiaUsuarioModificacion(valores.getIdCiaUsuarioModificacion());

            /* Saving valores */
            valoresRepository.updateValores(valoresAux.getIdValores(),valoresAux.getDescripcion(),
                    valoresAux.getTipo(),valoresAux.getClave(), valoresAux.getValor(),
                    valoresAux.getIdCiaUsuarioModificacion());
            valoresCache.reconfigure();
            CtValores valoresReturn=valoresRepository.findCtValoresById(valoresAux.getIdValores());

            log.debug("[{}] CtValores = {}",SecurityUtils.getCurrentUserLogin(), valores);
            return valoresReturn;

        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que da de baja de manera logica un valor
     * @param  valores objeto CtValores con la información del valor a dar de baja
     * @return objeto CtValores dado de baja
     * @throws Exception si no se encuentra el compromiso
     */
    @Override
    public CtValores bajaValores(CtValores valores) throws Exception {
        try {
            log.debug("[{}] {}", SecurityUtils.getCurrentUserLogin(), valores);

            ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

            /* Check valores is valid */
            validateIdValores(valores.getIdValores());
            validateNameExists(valoresCache, valores.getIdValores(),valores.getDescripcion(),SecurityUtils.getCurrentUserUidCia());

            /* Set params for valores */
            CtValores valoresAux = valoresCache.getValoresById(valores.getIdValores());
            valoresAux.setIdCiaUsuarioBaja(valores.getIdCiaUsuarioBaja());
            valoresAux.setFechaBaja(new Date(System.currentTimeMillis()));

            /* Saving valores */
            valoresRepository.save(valoresAux);

            /* Refresh cache */
            valoresCache.reconfigure();

            return valoresCache.getValoresById(valores.getIdValores());

        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene todos los valores activos
     * @return listado de objetos CtValores con los compromisos activos
     */
    @Override
    public List<CtValores> getValoresFiltereActive() {
        try{
            ValoresOnStartupCache valoresOnStartupCache =ValoresOnStartupCache.getInstance();
            List<CtValores> valoresList=valoresOnStartupCache.getAllValoresFilterActive();

            log.debug("[{}] valores.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    valoresList.size());
            if (log.isTraceEnabled()) {
                valoresList.forEach(e -> log.trace("[{}] {}", SecurityUtils.getCurrentUserLogin(), e));
            }
            return  valoresList;
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene un valor a partir de su descripción
     * @param descripcion String del valor a buscar
     * @return objeto CtValores con la informacion del valor encontrado
     * @throws IntranetException si no se encuentra el valor a partir de la descripción
     */
    @Override
    public CtValores findValoresByDescripcion(String descripcion) throws IntranetException {
        try {
            ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

            /* Chech if valores is valid*/
            CtValores valores = new CtValores();
            valores.setDescripcion(descripcion);
            validateDescripcion(descripcion);

            CtValores valoresObtenido = valoresCache.getValoresByDesc(descripcion);

            log.debug("[{}] valores = ", valoresObtenido);
            if (valoresObtenido == null) {
                log.error("[{}] valores con nombre[{}] = null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        descripcion,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.VALORES_NOT_FOUND);
            }

            return valoresObtenido;
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene un valor a partir de su id
     * @param idValores id del valor a buscar
     * @return objeto CtValores con la informacion del valor encontrado
     * @throws IntranetException si no se encuentra el valor a partir del id
     */
    @Override
    public CtValores findValoresByIdValores(Integer idValores) throws IntranetException {
        try {
            ValoresOnStartupCache valoresCache = ValoresOnStartupCache.getInstance();

            /* Chech if tipoDesarrollo is valid*/
            CtValores valores = new CtValores();
            valores.setIdValores(idValores);
            validateIdValores(idValores);

            CtValores valoresObtenido = valoresCache.getValoresById(idValores);

            log.debug("[{}] tipoDesarrollo = ", valoresObtenido);
            if (valoresObtenido == null) {
                log.error("[{}] valores con id[{}] = null. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        idValores,
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.VALORES_NOT_FOUND);
            }

            return valoresObtenido;
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo que obtiene un valor a partir de su clave y su tipo
     * @param clave String del compromiso a buscar
     * @param tipo Integer del compromiso a buscar
     * @return objeto CtValores con la informacion del valor encontrado
     * @throws IntranetException si no se encuentra el valor a partir del id
     */
    @Override
    public CtValores findValoresByClaveAndTipo(String clave, Integer tipo) throws IntranetException{
        ValoresOnStartupCache valoresOnStartupCache = ValoresOnStartupCache.getInstance();
        CtValores resultado = valoresOnStartupCache.getByClaveByTipo(clave, tipo);
        if(resultado == null){
            log.error("[{}] valores con clave:{} y tipo:{} = null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    clave,
                    tipo,
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.VALORES_NOT_FOUND);
        }
        return resultado;
    }

    /**
     * Metodo auxiliar que valida que el tipo a asignar no este vacio
     * @param type Integer del valor a validar
     * @throws IntranetException excepcion si el tipo es nula
     */
    private void validateType(Integer type) throws  IntranetException{
        if(type==null){
            log.error("[{}] valores con tipo[{}] no existe. tipo no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    type,
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.VALORES_TYPE_NULL);
        }
    }

    /**
     * Metodo auxiliar que valida que la clave a asignar no este vacio
     * @param key String del valor a validar
     * @throws IntranetException excepcion si la clve es nula
     */
    private void validateKey(String key) throws  IntranetException{
        if(key==null){
            log.error("[{}] valores con clave[{}] no existe. clave no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    key,
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.VALORES_TYPE_NULL);
        }
    }

    /**
     * Metodo auxiliar que valida que el valor a asignar no este vacio
     * @param value String del valor a validar
     * @throws IntranetException excepcion si la clve es nula
     */
    private void validateValue(Integer value) throws IntranetException{
        if(value==null){
            log.error("[{}] valores con valor[{}] no existe. Valor no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    value,
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.VALORES_VALUE_NULL);
        }
    }

    /**
     * Metodo auxiliar que valida que la descripción a asignar no este vacio
     * @param descripcion String del valor a validar
     * @throws IntranetException excepcion si la descripción es nula
     */
    private void validateDescripcion(String descripcion) throws IntranetException {
        if(descripcion == null){
            log.error("[{}] valores con descripcion[{}] no existe. descripcion no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    descripcion,
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
    }

    /**
     * Metodo auxiliar que valida que el id de una valor no este vacio
     * @param idValores id del valor a validar
     * @throws IntranetException excepcion si el id es nulo
     */
    private void validateIdValores(Integer idValores) throws IntranetException {
        if (idValores == null) {
            log.error("[{}] valores con id[{}] no existe. id no puede ser null. Lanzando {}",
                    SecurityUtils.getCurrentUserLogin(),
                    idValores,
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_VALORES_NULL);
        }
    }

    /**
     * Metodo auxiliar que valida un objeto CtValores ya existe
     * @param idValores id del valor a validar
     * @param descripcion String del valor a validar
     * @param userLoggedIn usuario logado
     * @throws IntranetException excepcion si el objeto CtValores ya existe
     */
    private void validateNameExists(ValoresOnStartupCache valores, Integer idValores, String descripcion, Integer userLoggedIn) throws IntranetException {
        CtValores valoresAux = valores.getValoresByDesc(descripcion);
        if(valoresAux != null && descripcionExists(valoresAux, descripcion, idValores)){
            log.error("[{}] Valor con descripcion[{}] ya existe. id[{}] encontrado. Lanzando {}",
                    userLoggedIn, descripcion, idValores, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.VALORES_ALREADY_EXSISTS);
        }
    }

    private static boolean descripcionExists(CtValores valores, String descripcion, Integer id){
        return valores.getDescripcion().equals(descripcion) && valores.getFechaBaja() == null &&
                !valores.getIdValores().equals(id);
    }
}
