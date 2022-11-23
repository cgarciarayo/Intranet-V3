package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtTiposCliente;
import es.futurespace.intranet.repository.mantenimiento.TipoClienteRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;

import java.util.HashMap;
import java.util.List;

public class TipoClienteOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(TipoClienteOnStartupCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static TipoClienteOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtTiposCliente> tipoClienteList;
    private List<CtTiposCliente> tipoClienteListFilterActive;
    private HashMap<Integer, CtTiposCliente> tipoClienteHashMapById;
    private HashMap<String, CtTiposCliente> tipoClienteHashMapByName;

    /* JPA repository interface for tipoDesarrollo */
    private final TipoClienteRepository tipoClienteRepository = ApplicationContextHolder.getContext().getBean(TipoClienteRepository.class);

    //constructor oculto
    private TipoClienteOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", TipoClienteOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static TipoClienteOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new TipoClienteOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps() {
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtTiposCliente> tipoClienteListAux = getTipoClienteList();
        List<CtTiposCliente> tipoClienteListFilterActiveAux = getTipoClienteListFiltered();
        HashMap<Integer, CtTiposCliente> tipoClienteHashMapByIdAux = getAllTipoClienteById(tipoClienteListAux);
        HashMap<String, CtTiposCliente> tipoClienteHashMapByDescAux = getAllTipoClienteByName(tipoClienteListAux);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            tipoClienteList = tipoClienteListAux;
            tipoClienteListFilterActive = tipoClienteListFilterActiveAux;
            tipoClienteHashMapById = tipoClienteHashMapByIdAux;
            tipoClienteHashMapByName = tipoClienteHashMapByDescAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    private List<CtTiposCliente> getTipoClienteList() {
        List<CtTiposCliente> list = tipoClienteRepository.findAll(Sort.by(Sort.Direction.DESC, "nombre"));
        log.debug("TipoClienteList size = {}", list.size());
        return list;
    }

    private List<CtTiposCliente> getTipoClienteListFiltered() {
        List<CtTiposCliente> list = tipoClienteRepository.findAllFilterActives();
        log.debug("TipoClienteList size = {}", list.size());
        return list;
    }

    private HashMap<Integer, CtTiposCliente> getAllTipoClienteById(List<CtTiposCliente> tipoClienteList) {
        HashMap<Integer, CtTiposCliente> map = new HashMap<>();
        tipoClienteList.forEach(tipoCliente -> {
            log.trace("inserting <k={},v={}>", tipoCliente.getIdTipoCliente(), tipoCliente);
            map.put(tipoCliente.getIdTipoCliente(), tipoCliente);
        });
        return map;
    }

    private HashMap<String, CtTiposCliente> getAllTipoClienteByName(List<CtTiposCliente> tipoClienteList) {
        HashMap<String, CtTiposCliente> map = new HashMap<>();
        tipoClienteList.forEach(tipoCliente -> {
            log.trace("inserting <k={},v={}>", tipoCliente.getIdTipoCliente(), tipoCliente);
            map.put(tipoCliente.getNombre(), tipoCliente);
        });
        return map;
    }

    public CtTiposCliente getTipoClienteById(Integer id) {
        synchronized (lock) {
            return tipoClienteHashMapById.get(id);
        }
    }

    public CtTiposCliente getTipoClienteByName(String name) {
        synchronized (lock) {
            return tipoClienteHashMapByName.get(name);
        }
    }

    public List<CtTiposCliente> getAllTipoCliente() {
        synchronized (lock) {
            return tipoClienteList;
        }
    }

    public List<CtTiposCliente> getAllTipoClienteFilterActive() {
        synchronized (lock) {
            return tipoClienteListFilterActive;
        }
    }

    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", TipoClienteOnStartupCache.class.getSimpleName());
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
