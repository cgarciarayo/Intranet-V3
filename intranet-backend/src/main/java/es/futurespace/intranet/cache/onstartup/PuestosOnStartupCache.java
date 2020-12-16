package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

public class PuestosOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(PuestosOnStartupCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    private static final String KEY_VALUE_PUESTO = "inserting <k={},v={}>";

    //instancia única de la clase
    private static PuestosOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtPuestos> puestosList;
    private HashMap<Integer, CtPuestos> puestosHashMapById;
    private HashMap<String, CtPuestos> puestosHashMapByDesc;
    private HashMap<Integer, BigDecimal> puestosHashMapCosteHoraById;

    //constructor oculto
    private PuestosOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", PuestosOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static PuestosOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new PuestosOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtPuestos> puestosListAuxes = getPuestosList();
        HashMap<Integer, CtPuestos> puestosHashMapByIdAux = getAllPuestosById(puestosListAuxes);
        HashMap<String, CtPuestos> puestosHashMapByDescAux = getAllPuestosByDesc(puestosListAuxes);
        HashMap<Integer, BigDecimal> puestosHashMapCosteHoraByIdAux = getAllCosteHoraByIdAux(puestosListAuxes);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            puestosList = puestosListAuxes;
            puestosHashMapById = puestosHashMapByIdAux;
            puestosHashMapByDesc = puestosHashMapByDescAux;
            puestosHashMapCosteHoraById = puestosHashMapCosteHoraByIdAux;
        }

        long endTime = System.currentTimeMillis();
        String mensaje = String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime);
        log.info(mensaje);
    }

    private List<CtPuestos> getPuestosList(){
        PuestosRepository puestosRepository = ApplicationContextHolder.getContext().getBean(PuestosRepository.class);
        puestosList = puestosRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
        log.info("PuestosList size = {}", puestosList.size());
        return puestosList;
    }

    private HashMap<Integer, CtPuestos> getAllPuestosById(List<CtPuestos> puestosList) {
        HashMap<Integer, CtPuestos> map = new HashMap<>();
        puestosList.forEach(puestos -> {
            log.trace(KEY_VALUE_PUESTO, puestos.getIdPuesto(), puestos);
            map.put(puestos.getIdPuesto(), puestos);
        });
        return map;
    }

    private HashMap<String, CtPuestos> getAllPuestosByDesc(List<CtPuestos> puestosList) {
        HashMap<String, CtPuestos> map = new HashMap<>();
        puestosList.forEach(puestos -> {
            log.trace(KEY_VALUE_PUESTO, puestos.getIdPuesto(), puestos);
            map.put(puestos.getNombre(), puestos);
        });
        return map;
    }

    private HashMap<Integer, BigDecimal> getAllCosteHoraByIdAux(List<CtPuestos> puestosList) {
        HashMap<Integer, BigDecimal> map = new HashMap<>();
        puestosList.forEach(puestos -> {

            log.trace(KEY_VALUE_PUESTO, puestos.getIdPuesto(), puestos);
            map.put(puestos.getIdPuesto(), puestos.getCosteHora());
        });
        return map;
    }

    public CtPuestos getPuestosById(Integer id){
        synchronized (lock) {
            return puestosHashMapById.get(id);
        }
    }
    public CtPuestos getPuestosByDesc(String desc){
        synchronized (lock) {
            return puestosHashMapByDesc.get(desc);
        }
    }
    public List<CtPuestos> getAllPuestos(){
        synchronized (lock) {
            return puestosList;
        }
    }

    //TODO NO ENCONTRADO USO
    public BigDecimal getCosteHoraByIdAux(Integer idPuesto){
        synchronized (lock) {
            return puestosHashMapCosteHoraById.get(idPuesto);
        }
    }

    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", PuestosOnStartupCache.class.getSimpleName());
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
