package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class UnidadesEjecucionOnStartupCache implements ObserverInterface{

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static Logger log = FsLogManager.getLogger(UnidadesEjecucionOnStartupCache.class);
    private static Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static UnidadesEjecucionOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtUnidadesEjecucion> unidadEjecucionList;
    private HashMap<Integer, CtUnidadesEjecucion> unidadEjecucionHashMapById;
    private HashMap<String, CtUnidadesEjecucion> unidadEjecucionHashMapByDesc;
    private List<Integer> unidadEjecucionAllIdList;

    //constructor oculto
    private UnidadesEjecucionOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", UnidadesEjecucionOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static UnidadesEjecucionOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new UnidadesEjecucionOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtUnidadesEjecucion> unidadEjecucionListAux = getUnidadEjecucionList();
        HashMap<Integer, CtUnidadesEjecucion> unidadEjecucionHashMapByIdAux = getAllUnidadEjecucionById(unidadEjecucionListAux);
        HashMap<String, CtUnidadesEjecucion> unidadEjecucionHashMapByDescAux = getAllUnidadEjecucionByDesc(unidadEjecucionListAux);
        List<Integer> unidadEjecucionAllIdListAux = getUnidadEjecucionIdList(unidadEjecucionListAux);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            unidadEjecucionList = unidadEjecucionListAux;
            unidadEjecucionHashMapById = unidadEjecucionHashMapByIdAux;
            unidadEjecucionHashMapByDesc = unidadEjecucionHashMapByDescAux;
            unidadEjecucionAllIdList = unidadEjecucionAllIdListAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    private List<CtUnidadesEjecucion> getUnidadEjecucionList(){
        UnidadEjecucionRepository unidadEjecucionRepository = ApplicationContextHolder.getContext().getBean(UnidadEjecucionRepository.class);
        unidadEjecucionList = unidadEjecucionRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
        log.debug("UnidadEjecucionList size = {}", unidadEjecucionList.size());
        return unidadEjecucionList;
    }

    private HashMap<Integer, CtUnidadesEjecucion> getAllUnidadEjecucionById(List<CtUnidadesEjecucion> unidadEjecucionList) {
        HashMap<Integer, CtUnidadesEjecucion> map = new HashMap<>();
        unidadEjecucionList.forEach(unidadEjecucion -> {
            log.trace("inserting <k={},v={}>", unidadEjecucion.getId(), unidadEjecucion);
            map.put(unidadEjecucion.getId(), unidadEjecucion);
        });
        return map;
    }

    private HashMap<String, CtUnidadesEjecucion> getAllUnidadEjecucionByDesc(List<CtUnidadesEjecucion> unidadEjecucionList) {
        HashMap<String, CtUnidadesEjecucion> map = new HashMap<>();
        unidadEjecucionList.forEach(unidadEjecucion -> {
            log.trace("inserting <k={},v={}>", unidadEjecucion.getId(), unidadEjecucion);
            map.put(unidadEjecucion.getNombre(), unidadEjecucion);
        });
        return map;
    }

    private List<Integer> getUnidadEjecucionIdList(List<CtUnidadesEjecucion> unidadEjecucionList){

        unidadEjecucionAllIdList = new ArrayList<>();

        unidadEjecucionList.forEach(unidadEjecucion -> {
            log.trace("inserting <k={},v={}>", unidadEjecucion.getId(), unidadEjecucion);
            unidadEjecucionAllIdList.add(unidadEjecucion.getId());
        });
        log.debug("UnidadEjecucionList size = {}", unidadEjecucionAllIdList.size());

        return unidadEjecucionAllIdList;
    }

    public CtUnidadesEjecucion getUnidadEjecucionById(Integer id){
        synchronized (lock) {
            return unidadEjecucionHashMapById.get(id);
        }
    }
    public CtUnidadesEjecucion getUnidadEjecucionByDesc(String desc){
        synchronized (lock) {
            return unidadEjecucionHashMapByDesc.get(desc);
        }
    }
    public List<CtUnidadesEjecucion> getAllUnidadEjecucion(){
        synchronized (lock) {
            return unidadEjecucionList;
        }
    }
    public List<Integer> getAllUnidadEjecucionIdList(){
        synchronized (lock) {
            return unidadEjecucionAllIdList;
        }
    }

    public Object [] findPMorDirector(Long idEmpleado){
        synchronized (lock) {
            Object[] empleadoDirector = new Object[0];
            EmpleadoRepository empleadoRepository = ApplicationContextHolder.getContext().getBean(EmpleadoRepository.class);
            List<Empleado>empleados = empleadoRepository.findAll();
            for (Empleado empleado: empleados){

                if(empleado.getIdEmpleadoCia().longValue()== idEmpleado){

                   empleadoDirector = empleado.getAuthorities().toArray();

                }
                log.trace("inserting v={}", Arrays.toString(empleadoDirector));
            }

            return empleadoDirector;
        }
    }

    public List<CtUnidadesEjecucion> unidadEjecucionNotPosibles(List<Integer>id){
        synchronized (lock) {
            List<CtUnidadesEjecucion> unidadEjecucionNotPosibles = new ArrayList<>();

            unidadEjecucionList = getUnidadEjecucionList();

            for(Integer ids: id){
                for (CtUnidadesEjecucion unidadEjecucion: unidadEjecucionList) {
                    if(!ids.equals(unidadEjecucion.getId())){
                        unidadEjecucionNotPosibles.add(unidadEjecucion);
                    }
                }
            }
            return unidadEjecucionNotPosibles;
        }
    }

    public List<CtUnidadesEjecucion> unidadEjecucionPosibles(Integer id){
        synchronized (lock) {

            List<CtUnidadesEjecucion> unidadEjecucionPosibles = new ArrayList<>();

            unidadEjecucionList = getUnidadEjecucionList();

            for (CtUnidadesEjecucion unidadEjecucion: unidadEjecucionList) {
                if(unidadEjecucion.getIdCiaDirector().equals(id)){
                    unidadEjecucionPosibles.add(unidadEjecucion);
                }
            }
            return unidadEjecucionPosibles;
        }
    }

    @Override
    public void reconfigure() throws Exception {
        log.info("Reconfiguration event for {}", UnidadesEjecucionOnStartupCache.class.getSimpleName());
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
