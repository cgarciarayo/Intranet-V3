package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.repository.mantenimiento.TiposActividadRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * Clase cache de TipoActividad
 */
public class TipoActividadOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(TipoActividadOnStartupCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static TipoActividadOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    private List<CtTiposActividad> ctTiposActividadList;
    private HashMap<Integer, CtTiposActividad> tipoActividadHashMapById;
    private HashMap<String, CtTiposActividad> tipoActividadHashMapByName;
    private List<CtTiposActividad> ctTiposActividadActividadesGraciaList;
    private List<Integer> tipoActividadAllByIdList;

    /**
     * Constructor oculto de TipoActividad que instancia las caches
     */
    private TipoActividadOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", TipoActividadOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    /**
     * Método de acceso a la caché, si la instancia no existe, se crea
     * devuelve la referencia única al objeto
     *
     * @return instance el objeto cache instanciado
     */
    public static TipoActividadOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new TipoActividadOnStartupCache();
            }
        }
        return instance;
    }

    /**
     * Método synchronized que inicializa las listas/mapas donde almacenamos las caches
     */
    private synchronized void initMaps() {
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtTiposActividad> ctTiposActividadListAuxes = getTipoActividadList();
        HashMap<Integer, CtTiposActividad> tipoActividadHashMapByIdAux = getAllTipoActividadById(ctTiposActividadListAuxes);
        HashMap<String, CtTiposActividad> tipoActividadHashMapByDescAux = getAllTipoActividadByName(ctTiposActividadListAuxes);
        List<CtTiposActividad> ctTiposActividadActividadesGraciaListAuxes = getAllTipoActividadActividadesGraciaList();
        List<Integer> tipoActividadAllByIdListAux = getAllTipoActividadAllByIdList();

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            ctTiposActividadList = ctTiposActividadListAuxes;
            tipoActividadHashMapById = tipoActividadHashMapByIdAux;
            tipoActividadHashMapByName = tipoActividadHashMapByDescAux;
            ctTiposActividadActividadesGraciaList = ctTiposActividadActividadesGraciaListAuxes;
            tipoActividadAllByIdList = tipoActividadAllByIdListAux;

        }
        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    /**
     * Método que llama a la BDD para obtener la lista de tiposActividad
     *
     * @return ctTiposActividadList la lista de tiposActividad
     */
    private List<CtTiposActividad> getTipoActividadList() {
        TiposActividadRepository tiposActividadRepository = ApplicationContextHolder.getContext().getBean(TiposActividadRepository.class);
        ctTiposActividadList = tiposActividadRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
        log.debug("TipoActividadList size = {}", ctTiposActividadList.size());
        return ctTiposActividadList;
    }

    /**
     * Devuelve la lista de las Actividades por Id
     *
     * @param ctTiposActividadList el objeto tipoActividad
     * @return map el mapa de las Actividades por Id
     */
    private HashMap<Integer, CtTiposActividad> getAllTipoActividadById(List<CtTiposActividad> ctTiposActividadList) {
        HashMap<Integer, CtTiposActividad> map = new HashMap<>();
        ctTiposActividadList.forEach(tipoActividad -> {
            log.trace("inserting <k={},v={}>", tipoActividad.getIdTipoActividad(), tipoActividad.toString());
            map.put(tipoActividad.getIdTipoActividad(), tipoActividad);
        });
        return map;
    }

    /**
     * Devuelve la lista de las Actividades por nombre
     *
     * @param ctTiposActividadList el objeto tipoActividad
     * @return map el mapa de las Actividades por Id
     */
    private HashMap<String, CtTiposActividad> getAllTipoActividadByName(List<CtTiposActividad> ctTiposActividadList) {
        HashMap<String, CtTiposActividad> map = new HashMap<>();
        ctTiposActividadList.forEach(tipoActividad -> {
            log.trace("inserting <k={},v={}>", tipoActividad.getIdTipoActividad(), tipoActividad.toString());
            map.put(tipoActividad.getNombre(), tipoActividad);
        });
        return map;
    }

    /**
     * Devuelve la lista de las Actividades que se consideran de gracia
     *
     * @return ctTiposActividadActividadesGraciaList la lista de las Actividades de gracia
     */
    private List<CtTiposActividad> getAllTipoActividadActividadesGraciaList() {
        TiposActividadRepository tiposActividadRepository = ApplicationContextHolder.getContext().getBean(TiposActividadRepository.class);
        ctTiposActividadActividadesGraciaList = tiposActividadRepository.getActividadesGracia();
        log.debug("TipoActividadList size = {}", ctTiposActividadActividadesGraciaList.size());
        return ctTiposActividadActividadesGraciaList;
    }

    /**
     * Devuelve una lista de todos los tipoActividad por Id
     *
     * @return tipoActividadAllByIdList la lista de todos los tipoActividad por Id
     */
    private List<Integer> getAllTipoActividadAllByIdList() {
        TiposActividadRepository tiposActividadRepository = ApplicationContextHolder.getContext().getBean(TiposActividadRepository.class);
        tipoActividadAllByIdList = tiposActividadRepository.findAllIds();
        log.debug("TipoActividadList size = {}", tipoActividadAllByIdList.size());
        return tipoActividadAllByIdList;
    }

    /**
     * Devuelve el tipoActividad por Id
     *
     * @param id el id del tipoActividad
     * @return tipoActividadHashMapById el tipoActividad
     */
    public CtTiposActividad getTipoActividadById(Integer id) {
        synchronized (lock) {
            return tipoActividadHashMapById.get(id);
        }
    }

    /**
     * Devuelve el tipoActividad por nombre
     *
     * @param nombre nombre del tipoActividad
     * @return tipoActividadHashMapByName el tipoActividad
     */
    public CtTiposActividad getTipoActividadByName(String nombre) {
        synchronized (lock) {
            return tipoActividadHashMapByName.get(nombre);
        }
    }

    /**
     * Devuelve una lista de todos los tipoActividad
     *
     * @return ctTiposActividadList la lista de todos los tipoActividad
     */
    public List<CtTiposActividad> getAllTipoActividad() {
        synchronized (lock) {
            return ctTiposActividadList;
        }
    }

    /**
     * Devuelve una lista de actividades de gracia
     *
     * @return ctTiposActividadActividadesGraciaList la lista de actividades de gracia
     */
    public List<CtTiposActividad> getTipoActividadActividadesGraciaList() {
        synchronized (lock) {
            return ctTiposActividadActividadesGraciaList;
        }
    }

    /**
     * Devuelve una lista de los tipoActividad que no cumplen estar en la lista de activos
     *
     * @param ids ids de los tipos actividad no activos
     * @return tipoActividadByIdCtTiposActIsNotInList lista de los tipoActividad que no cumplen estar en la lista de activos
     */
    public List<CtTiposActividad> getTipoActividadByIdTipoActIsNotInList(List<Integer> ids) {
        synchronized (lock) {
            ctTiposActividadList = getTipoActividadList();
            List<CtTiposActividad> tipoActividadByIdCtTiposActIsNotInList = new ArrayList<>();
            for (Integer id : ids) {
                for (CtTiposActividad ctTiposActividad : ctTiposActividadList) {
                    if (!id.equals(ctTiposActividad.getIdTipoActividad()) &&
                            !tipoActividadByIdCtTiposActIsNotInList.contains(ctTiposActividad)) {
                        tipoActividadByIdCtTiposActIsNotInList.add(ctTiposActividad);
                    }
                }
            }
            return tipoActividadByIdCtTiposActIsNotInList;
        }
    }

    /**
     * Devuelve una lista de los tipoActividad que cumplen estar en la lista de activos
     *
     * @param id1 id de la primera actividad que cumple el requisito
     * @param id2 id de la segunda actividad que cumple el requisito
     * @return tipoActividadFindByIdTipoActOrIdTipoActOrderByIdCtTiposActAscList lista de los tipoActividad que cumplen estar en la lista de activos
     */
    public List<CtTiposActividad> findByIdTipoActOrIdTipoActOrderByIdTipoActAscList(Integer id1, Integer id2) {
        synchronized (lock) {
            ctTiposActividadList = getTipoActividadList();
            List<CtTiposActividad> tipoActividadFindByIdTipoActOrIdTipoActOrderByIdCtTiposActAscList = new ArrayList<>();
            for (CtTiposActividad ctTiposActividad : ctTiposActividadList) {
                if (ctTiposActividad.getIdTipoActividad().equals(id1) || ctTiposActividad.getIdTipoActividad().equals(id2)) {
                    tipoActividadFindByIdTipoActOrIdTipoActOrderByIdCtTiposActAscList.add(ctTiposActividad);
                }
            }
            tipoActividadFindByIdTipoActOrIdTipoActOrderByIdCtTiposActAscList.sort(Comparator.comparingLong(CtTiposActividad::getIdTipoActividad));
            return tipoActividadFindByIdTipoActOrIdTipoActOrderByIdCtTiposActAscList;
        }
    }

    /**
     * Devuelve una lista de ids de los tipoActividad activos
     *
     * @return tipoActividadAllByIdList lista de ids de los tipoActividad activos
     */
    public List<Integer> getTipoActividadAllById() {
        synchronized (lock) {
            return tipoActividadAllByIdList;
        }
    }

    /**
     * Reinicializa de nuevo
     */
    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", TipoActividadOnStartupCache.class.getSimpleName());
        initMaps();
    }

    /**
     * Devuelve el nombre
     *
     * @return name
     */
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
