package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.repository.proyectos.TiposCalculoRentabilidadRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;

import java.util.HashMap;
import java.util.List;

public class TiposCalculoRentabilidadOnStartUpCache implements ObserverInterface {

    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(TiposCalculoRentabilidadOnStartUpCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    private static final String KEY_VALUE_PUESTO = "inserting <k={},v={}>";

    //instancia única de la clase
    private static TiposCalculoRentabilidadOnStartUpCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    private List<CtTipoCalculoRentabilidad> tiposRentabilidadList;
    private HashMap<Integer, CtTipoCalculoRentabilidad> tiposRentabilidadMapById;
    private HashMap<String, CtTipoCalculoRentabilidad> tiposRentabilidadHashMapByDesc;

    //constructor oculto
    private TiposCalculoRentabilidadOnStartUpCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", TiposCalculoRentabilidadOnStartUpCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché si la instancia no existe, se crea
    //devuelve la referencia única al objeto
    public static TiposCalculoRentabilidadOnStartUpCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new TiposCalculoRentabilidadOnStartUpCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtTipoCalculoRentabilidad> tiposRentabilidadListAuxes = getTiposRentabilidadList();
        HashMap<Integer, CtTipoCalculoRentabilidad> tiposRentabilidadMapByIdAux = getAllTiposRentabilidadById();
        HashMap<String, CtTipoCalculoRentabilidad> tiposRentabilidadHashMapByDescAux = getAllTiposRentabilidadByDesc();

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            tiposRentabilidadList = tiposRentabilidadListAuxes;
            tiposRentabilidadMapById= tiposRentabilidadMapByIdAux;
            tiposRentabilidadHashMapByDesc = tiposRentabilidadHashMapByDescAux;
        }

        long endTime = System.currentTimeMillis();
        String mensaje = String.format("initMaps CtTipoCalculoRentabilidad - time [%s]", endTime - startTime);
        log.info(mensaje);
    }

    private List<CtTipoCalculoRentabilidad> getTiposRentabilidadList(){
        TiposCalculoRentabilidadRepository rentabilidadRepository = ApplicationContextHolder.getContext().getBean(
                TiposCalculoRentabilidadRepository.class);
        tiposRentabilidadList = rentabilidadRepository.findAll();
        log.info("TiposRentabilidadList size = {}", tiposRentabilidadList.size());
        return tiposRentabilidadList;
    }

    private HashMap<Integer, CtTipoCalculoRentabilidad> getAllTiposRentabilidadById() {
        HashMap<Integer, CtTipoCalculoRentabilidad> map = new HashMap<>();
        tiposRentabilidadList.forEach(tipoCalculoRentabilidad -> {
            log.trace(KEY_VALUE_PUESTO, tipoCalculoRentabilidad.getIdTipoCalculoRent(), tipoCalculoRentabilidad);
            map.put(tipoCalculoRentabilidad.getIdTipoCalculoRent(), tipoCalculoRentabilidad);
        });
        return map;
    }

    private HashMap<String, CtTipoCalculoRentabilidad> getAllTiposRentabilidadByDesc() {
        HashMap<String, CtTipoCalculoRentabilidad> map = new HashMap<>();
        tiposRentabilidadList.forEach(tipoCalculoRentabilidad -> {
            log.trace(KEY_VALUE_PUESTO, tipoCalculoRentabilidad.getIdTipoCalculoRent(), tipoCalculoRentabilidad);
            map.put(tipoCalculoRentabilidad.getDescripcion(), tipoCalculoRentabilidad);
        });
        return map;
    }

    public CtTipoCalculoRentabilidad getTipoRentabilidadById(Integer id){
        synchronized (lock) {
            return tiposRentabilidadMapById.get(id);
        }
    }
    public CtTipoCalculoRentabilidad getTipoRentabilidadByDesc(String desc){
        synchronized (lock) {
            return tiposRentabilidadHashMapByDesc.get(desc);
        }
    }
    public List<CtTipoCalculoRentabilidad> getAllTiposRentabilidad(){
        synchronized (lock) {
            return tiposRentabilidadList;
        }
    }

    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", TiposCalculoRentabilidadOnStartUpCache.class.getSimpleName());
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
