package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.repository.mantenimiento.CompromisoRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;


import java.util.HashMap;
import java.util.List;

public class CompromisosOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static Logger log = FsLogManager.getLogger(CompromisosOnStartupCache.class);
    private static Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static CompromisosOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    private List<CtCompromisos> compromisoList;
    private HashMap<Integer, CtCompromisos> compromisoHashMapById;
    private HashMap<String, CtCompromisos> compromisoHashMapByDesc;

    //constructor oculto
    private CompromisosOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", CompromisosOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static CompromisosOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new CompromisosOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtCompromisos> compromisoListAux = getCompromisoList();
        HashMap<Integer, CtCompromisos> compromisoHashMapByIdAux = getAllCompromisoById(compromisoListAux);
        HashMap<String, CtCompromisos> compromisoHashMapByDescAux = getAllCompromisoByDesc(compromisoListAux);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            compromisoList = compromisoListAux;
            compromisoHashMapById = compromisoHashMapByIdAux;
            compromisoHashMapByDesc = compromisoHashMapByDescAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    private List<CtCompromisos> getCompromisoList(){
        CompromisoRepository compromisoRepository = ApplicationContextHolder.getContext().getBean(CompromisoRepository.class);
        List<CtCompromisos> compromisoList = compromisoRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
        log.debug("CompromisoList size = {}", compromisoList.size());
        return compromisoList;
    }

    private HashMap<Integer, CtCompromisos> getAllCompromisoById(List<CtCompromisos> compromisoList) {
        HashMap<Integer, CtCompromisos> map = new HashMap<>();
        compromisoList.forEach(compromiso -> {
            log.trace("inserting <k={},v={}>", compromiso.getIdCompromiso(), compromiso.toString());
            map.put(compromiso.getIdCompromiso(), compromiso);
        });
        return map;
    }

    private HashMap<String, CtCompromisos> getAllCompromisoByDesc(List<CtCompromisos> compromisoList) {
        HashMap<String, CtCompromisos> map = new HashMap<>();
        compromisoList.forEach(compromiso -> {
            log.trace("inserting <k={},v={}>", compromiso.getIdCompromiso(), compromiso.toString());
            map.put(compromiso.getNombre(), compromiso);
        });
        return map;
    }

    public CtCompromisos getCompromisoById(Integer id){
        synchronized (lock) {
            return compromisoHashMapById.get(id);
        }
    }
    public CtCompromisos getCompromisoByDesc(String desc){
        synchronized (lock) {
            return compromisoHashMapByDesc.get(desc);
        }
    }
    public List<CtCompromisos> getAllCompromiso(){
        synchronized (lock) {
            return compromisoList;
        }
    }

    @Override
    public void reconfigure() throws Exception {
        log.info("Reconfiguration event for {}", CompromisosOnStartupCache.class.getSimpleName());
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
