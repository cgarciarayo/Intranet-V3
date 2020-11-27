package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.repository.mantenimiento.ValoresRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;

import java.util.HashMap;
import java.util.List;

public class ValoresOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(ValoresOnStartupCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static ValoresOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtValores> valoresList;
    private List<CtValores> valoresListFilterActive;
    private HashMap<Integer,CtValores> valoresHashMapById;
    private HashMap<String, CtValores> valoresHashMapByDesc;
    private HashMap<String, Integer> valoresHashMapDaysValidation;

    private ValoresRepository valoresRepository=ApplicationContextHolder.getContext().getBean(ValoresRepository.class);

    //constructor oculto
    private ValoresOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", ValoresOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static ValoresOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new ValoresOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtValores> valoresListAux = getValoresList();
        List<CtValores> valoresListFilterActiveAux=getValoresListFiltered();
        HashMap<Integer, CtValores> valoresHashMapByIdAux = getAllValoresById(valoresListAux);
        HashMap<String, CtValores> valoresHashMapByDescAux = getAllValoresByDesc(valoresListAux);
        HashMap<String, Integer> valoresHashMapDaysValidationAux = getAllValoresDaysValidation();

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            valoresList = valoresListAux;
            valoresListFilterActive=valoresListFilterActiveAux;
            valoresHashMapById = valoresHashMapByIdAux;
            valoresHashMapByDesc = valoresHashMapByDescAux;
            valoresHashMapDaysValidation = valoresHashMapDaysValidationAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    private HashMap<String, Integer> getAllValoresDaysValidation() {
        ValoresRepository valoresRepository  = ApplicationContextHolder.getContext().getBean(ValoresRepository.class);
        HashMap<String, Integer> map = new HashMap<>();
        List<CtValores> rolString = valoresRepository.getValoresByTipoString();
        for(CtValores valoresAux: rolString){
            log.trace("inserting <k={},v={}>", valoresAux.getId(), valoresAux.toString());
            map.put(valoresAux.getClave(), valoresAux.getValor());
        }

        log.debug("RolString size = {}", rolString.size());
        return map;
    }

    private List<CtValores> getValoresList(){
        List<CtValores> valoresList = valoresRepository.findAll(Sort.by(Sort.Direction.DESC, "descripcion"));
        log.debug("ValoresList size = {}", valoresList.size());
        return valoresList;
    }

    private List<CtValores> getValoresListFiltered(){
        List<CtValores> list=valoresRepository.findAllFilterActives();
        log.debug("ValoresList size = {}", list.size());
        return list;
    }

    private HashMap<Integer,CtValores> getAllValoresById(List<CtValores> valoresList) {
        HashMap<Integer, CtValores> map = new HashMap<>();
        valoresList.forEach( valores -> {
            log.trace("inserting <k={},v={}>",  valores.getId(),  valores.toString());
            map.put( valores.getId(),  valores);
        });
        return map;
    }

    private HashMap<String,CtValores> getAllValoresByDesc(List<CtValores> valoresList) {
        HashMap<String, CtValores> map = new HashMap<>();
        valoresList.forEach(valores -> {
            log.trace("inserting <k={},v={}>", valores.getId(), valores.toString());
            map.put(valores.getDescripcion(), valores);
        });
        return map;
    }

    public CtValores getValoresById(Integer id){
        synchronized (lock) {
            return valoresHashMapById.get(id);
        }
    }
    public CtValores getValoresByDesc(String desc){
        synchronized (lock) {
            return valoresHashMapByDesc.get(desc);
        }
    }
    public List<CtValores> getAllValores(){
        synchronized (lock) {
            return valoresList;
        }
    }

    public Integer getByRolString(String clave){
        synchronized (lock) {
            return valoresHashMapDaysValidation.get(clave);
        }
    }

    public List<CtValores> getAllValoresFilterActive(){
        synchronized (lock) {
            return valoresListFilterActive;
        }
    }

    public CtValores getByClaveByTipo(String clave, Integer tipo) {
        synchronized (lock) {
            List<CtValores> valoresList = getAllValores();

            for (CtValores valor : valoresList) {
                if (valor.getClave().equals(clave) && valor.getTipo().equals(tipo)) {
                    return valor;
                }
            }
            return null;
        }
    }

    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", ValoresOnStartupCache.class.getSimpleName());
        initMaps();
    }

    @Override
    public String getObserverName() {
        return getClass().getSimpleName();
    }

    /**
     * @return order (1..10); 1 = prioridad máxima, 10 = prioridad mínima
     */
    @Override
    public int getObserverOrder() {
        return 0;
    }
}

