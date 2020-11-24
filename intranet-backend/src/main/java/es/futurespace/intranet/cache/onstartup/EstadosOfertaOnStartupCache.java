package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.repository.mantenimiento.EstadoOfertaRepository;
import es.futurespace.intranet.repository.mantenimiento.TipoDesarrolloRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;

import java.util.HashMap;
import java.util.List;

public class EstadosOfertaOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static Logger log = FsLogManager.getLogger(EstadosOfertaOnStartupCache.class);
    private static Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static EstadosOfertaOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtEstadosOferta> estadosOfertaList;
    private List<CtEstadosOferta> estadosOfertaListFilterActive;
    private HashMap<Integer, CtEstadosOferta> estadosOfertaHashMapById;
    private HashMap<String, CtEstadosOferta> estadosOfertaHashMapByName;

    /* JPA repository interface for estadoOferta */
    private EstadoOfertaRepository estadoOfertaRepository = ApplicationContextHolder.getContext().getBean(EstadoOfertaRepository.class);

    //constructor oculto
    private EstadosOfertaOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", EstadosOfertaOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static EstadosOfertaOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new EstadosOfertaOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtEstadosOferta> estadosOfertaListAux = getEstadosOfertaList();
        List<CtEstadosOferta> estadosOfertaListFilterActiveAux = getEstadosOfertaListFiltered();
        HashMap<Integer, CtEstadosOferta> estadosOfertaHashMapByIdAux = getAllEstadosOfertaById(estadosOfertaListAux);
        HashMap<String, CtEstadosOferta> estadosOfertaHashMapByNameAux = getAllEstadosOfertaByName(estadosOfertaListAux);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            estadosOfertaList = estadosOfertaListAux;
            estadosOfertaListFilterActive = estadosOfertaListFilterActiveAux;
            estadosOfertaHashMapById = estadosOfertaHashMapByIdAux;
            estadosOfertaHashMapByName = estadosOfertaHashMapByNameAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    private List<CtEstadosOferta> getEstadosOfertaList(){
        List<CtEstadosOferta> list = estadoOfertaRepository.findAll(Sort.by(Sort.Direction.DESC, "nombre"));
        log.debug("EstadoOfertaList size = {}", list.size());
        return list;
    }

    private List<CtEstadosOferta> getEstadosOfertaListFiltered(){
        List<CtEstadosOferta> list = estadoOfertaRepository.findAllFilterActives();
        log.debug("EstadoOfertaList size = {}", list.size());
        return list;
    }

    private HashMap<Integer, CtEstadosOferta> getAllEstadosOfertaById(List<CtEstadosOferta> estadosOfertaList) {
        HashMap<Integer, CtEstadosOferta> map = new HashMap<>();
        estadosOfertaList.forEach( estadoOferta -> {
            log.trace("inserting <k={},v={}>",  estadoOferta.getIdEstadoOferta(),  estadoOferta);
            map.put( estadoOferta.getIdEstadoOferta(),  estadoOferta);
        });
        return map;
    }
    private HashMap<String, CtEstadosOferta> getAllEstadosOfertaByName(List<CtEstadosOferta> estadosOfertaList) {
        HashMap<String, CtEstadosOferta> map = new HashMap<>();
        estadosOfertaList.forEach(estadosOferta -> {
            log.trace("inserting <k={},v={}>", estadosOferta.getNombre(), estadosOferta);
            map.put(estadosOferta.getNombre(), estadosOferta);
        });
        return map;
    }

    public CtEstadosOferta getEstadoOfertaById(Integer id){
        synchronized (lock) {
            return estadosOfertaHashMapById.get(id);
        }
    }
    public CtEstadosOferta getEstadoOfertaByName(String name){
        synchronized (lock) {
            return estadosOfertaHashMapByName.get(name);
        }
    }

    public List<CtEstadosOferta> getAllEstadosOferta(){
        synchronized (lock) {
            return estadosOfertaList;
        }
    }

    public List<CtEstadosOferta> getAllEstadosOfertaFilterActive(){
        synchronized (lock) {
            return estadosOfertaListFilterActive;
        }
    }

    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", EstadosOfertaOnStartupCache.class.getSimpleName());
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
