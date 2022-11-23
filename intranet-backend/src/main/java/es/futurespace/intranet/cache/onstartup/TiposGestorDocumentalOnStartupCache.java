package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.proyectos.CtTiposGestorDocumental;
import es.futurespace.intranet.repository.proyectos.TiposGestorDocumentalRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.List;

public class TiposGestorDocumentalOnStartupCache implements ObserverInterface {

    //La referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(TiposGestorDocumentalOnStartupCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    //Instancia única de la clase
    private static TiposGestorDocumentalOnStartupCache instance = null;

    //Estructuras donde se almacenarán los datos cacheados
    private List<CtTiposGestorDocumental> tiposGestorDocumentalList;
    private HashMap<Integer, CtTiposGestorDocumental> tiposGestorDocumentalHashMapById;
    private HashMap<String, CtTiposGestorDocumental> tiposGestorDocumentalHashMapByDesc;

    //constructor oculto
    private TiposGestorDocumentalOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", TiposGestorDocumentalOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //Método de acceso a la caché
    //si la instancia no existe, se crea
    //Devueve la referencia única al objeto
    public static TiposGestorDocumentalOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new TiposGestorDocumentalOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps() {
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //Se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtTiposGestorDocumental> tiposGestorDocumentalListAux = getTiposGestorDocumentalList();
        HashMap<Integer, CtTiposGestorDocumental> tiposGestorDocumentalHashMapByIdAux = getAllTiposGestorDocumentalById(tiposGestorDocumentalListAux);
        HashMap<String, CtTiposGestorDocumental> tiposGestorDocumentalHashMapByDescAux = getAllTiposGestorDocumentalByDesc(tiposGestorDocumentalListAux);

        //En tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            tiposGestorDocumentalList = tiposGestorDocumentalListAux;
            tiposGestorDocumentalHashMapById = tiposGestorDocumentalHashMapByIdAux;
            tiposGestorDocumentalHashMapByDesc = tiposGestorDocumentalHashMapByDescAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    private List<CtTiposGestorDocumental> getTiposGestorDocumentalList() {
        TiposGestorDocumentalRepository tiposGestorDocumentalRepository = ApplicationContextHolder.getContext().getBean(TiposGestorDocumentalRepository.class);
        List<CtTiposGestorDocumental> tiposGestorDocumentalList = tiposGestorDocumentalRepository.findAll();
        log.debug("TiposGestorDocumentalList size = {}", tiposGestorDocumentalList.size());
        return tiposGestorDocumentalList;
    }

    private HashMap<Integer, CtTiposGestorDocumental> getAllTiposGestorDocumentalById(List<CtTiposGestorDocumental> tiposGestorDocumentalList) {
        HashMap<Integer, CtTiposGestorDocumental> map = new HashMap<>();
        tiposGestorDocumentalList.forEach(tiposGestorDocumental -> {
            log.trace("inserting <k={},v={}>", tiposGestorDocumental.getId(), tiposGestorDocumental.toString());
            map.put(tiposGestorDocumental.getId(), tiposGestorDocumental);
        });
        return map;
    }

    private HashMap<String, CtTiposGestorDocumental> getAllTiposGestorDocumentalByDesc(List<CtTiposGestorDocumental> tiposGestorDocumentalList) {
        HashMap<String, CtTiposGestorDocumental> map = new HashMap<>();
        tiposGestorDocumentalList.forEach(tiposGestorDocumental -> {
            log.trace("inserting <k={},v={}>", tiposGestorDocumental.getId(), tiposGestorDocumental.toString());
            map.put(tiposGestorDocumental.getDescripcion(), tiposGestorDocumental);
        });
        return map;
    }

    public CtTiposGestorDocumental getTiposGestorDocumentalById(Integer id) {
        synchronized (lock) {
            return tiposGestorDocumentalHashMapById.get(id);
        }
    }

    public CtTiposGestorDocumental getTiposGestorDocumentalByDesc(String desc) {
        synchronized (lock) {
            return tiposGestorDocumentalHashMapByDesc.get(desc);
        }
    }

    public List<CtTiposGestorDocumental> getAllTiposGestorDocumental() {
        synchronized (lock) {
            return tiposGestorDocumentalList;
        }
    }

    @Override
    public void reconfigure() throws Exception {
        log.info("Reconfiguration event for {}", TiposGestorDocumentalOnStartupCache.class.getSimpleName());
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
