package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.repository.mantenimiento.TipoDesarrolloRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;

import java.util.HashMap;
import java.util.List;

public class TipoDesarrolloOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(TipoDesarrolloOnStartupCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static TipoDesarrolloOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtTiposDesarrollo> tipoDesarrolloList;
    private List<CtTiposDesarrollo> tipoDesarrolloListFilterActive;
    private HashMap<Integer, CtTiposDesarrollo> tipoDesarrolloHashMapById;
    private HashMap<String, CtTiposDesarrollo> tipoDesarrolloHashMapByName;

    /* JPA repository interface for tipoDesarrollo */
    private final TipoDesarrolloRepository tipoDesarrolloRepository = ApplicationContextHolder.getContext().getBean(TipoDesarrolloRepository.class);

    //constructor oculto
    private TipoDesarrolloOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", TipoDesarrolloOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static TipoDesarrolloOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new TipoDesarrolloOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps() {
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtTiposDesarrollo> tipoDesarrolloListAux = getTipoDesarrolloList();
        List<CtTiposDesarrollo> tipoDesarrolloListFilterActiveAux = getTipoDesarrolloListFiltered();
        HashMap<Integer, CtTiposDesarrollo> tipoDesarrolloHashMapByIdAux = getAllTipoDesarrolloById(tipoDesarrolloListAux);
        HashMap<String, CtTiposDesarrollo> tipoDesarrolloHashMapByDescAux = getAllTipoDesarrolloByName(tipoDesarrolloListAux);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            tipoDesarrolloList = tipoDesarrolloListAux;
            tipoDesarrolloListFilterActive = tipoDesarrolloListFilterActiveAux;
            tipoDesarrolloHashMapById = tipoDesarrolloHashMapByIdAux;
            tipoDesarrolloHashMapByName = tipoDesarrolloHashMapByDescAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    private List<CtTiposDesarrollo> getTipoDesarrolloList() {
        List<CtTiposDesarrollo> list = tipoDesarrolloRepository.findAll(Sort.by(Sort.Direction.DESC, "nombre"));
        log.debug("TipoDesarrolloList size = {}", list.size());
        return list;
    }

    private List<CtTiposDesarrollo> getTipoDesarrolloListFiltered() {
        List<CtTiposDesarrollo> list = tipoDesarrolloRepository.findAllFilterActives();
        log.debug("TipoDesarrolloList size = {}", list.size());
        return list;
    }

    private HashMap<Integer, CtTiposDesarrollo> getAllTipoDesarrolloById(List<CtTiposDesarrollo> tipoDesarrolloList) {
        HashMap<Integer, CtTiposDesarrollo> map = new HashMap<>();
        tipoDesarrolloList.forEach(tipoDesarrollo -> {
            log.trace("inserting <k={},v={}>", tipoDesarrollo.getIdTipoDesarrollo(), tipoDesarrollo);
            map.put(tipoDesarrollo.getIdTipoDesarrollo(), tipoDesarrollo);
        });
        return map;
    }

    private HashMap<String, CtTiposDesarrollo> getAllTipoDesarrolloByName(List<CtTiposDesarrollo> tipoDesarrolloList) {
        HashMap<String, CtTiposDesarrollo> map = new HashMap<>();
        tipoDesarrolloList.forEach(tipoDesarrollo -> {
            log.trace("inserting <k={},v={}>", tipoDesarrollo.getIdTipoDesarrollo(), tipoDesarrollo);
            map.put(tipoDesarrollo.getNombre(), tipoDesarrollo);
        });
        return map;
    }

    public CtTiposDesarrollo getTipoDesarrolloById(Integer id) {
        synchronized (lock) {
            return tipoDesarrolloHashMapById.get(id);
        }
    }

    public CtTiposDesarrollo getTipoDesarrolloByName(String name) {
        synchronized (lock) {
            return tipoDesarrolloHashMapByName.get(name);
        }
    }

    public List<CtTiposDesarrollo> getAllTipoDesarrollo() {
        synchronized (lock) {
            return tipoDesarrolloList;
        }
    }

    public List<CtTiposDesarrollo> getAllTipoDesarrolloFilterActive() {
        synchronized (lock) {
            return tipoDesarrolloListFilterActive;
        }
    }

    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", TipoDesarrolloOnStartupCache.class.getSimpleName());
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
