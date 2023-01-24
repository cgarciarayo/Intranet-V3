package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.repository.mantenimiento.EstadosProyectoRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class EstadosProyectoOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(EstadosProyectoOnStartupCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static EstadosProyectoOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtEstadosProyecto> ctEstadosProyectoList;
    private HashMap<Integer, CtEstadosProyecto> estadosProyectoHashMapById;
    private HashMap<String, CtEstadosProyecto> estadosProyectoHashMapByName;

    //constructor oculto
    private EstadosProyectoOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static EstadosProyectoOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new EstadosProyectoOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps() {
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtEstadosProyecto> ctEstadosProyectoListAux = getEstadosProyectoList();
        HashMap<Integer, CtEstadosProyecto> estadosProyectoHashMapByIdAux = getAllEstadosProyectoById(ctEstadosProyectoListAux);
        HashMap<String, CtEstadosProyecto> estadosProyectoHashMapByNameAux = getAllEstadosProyectoByName(ctEstadosProyectoListAux);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            ctEstadosProyectoList = ctEstadosProyectoListAux;
            estadosProyectoHashMapById = estadosProyectoHashMapByIdAux;
            estadosProyectoHashMapByName = estadosProyectoHashMapByNameAux;
        }

        long endTime = System.currentTimeMillis();
    }

    private List<CtEstadosProyecto> getEstadosProyectoList() {
        EstadosProyectoRepository estadosProyectoRepository = ApplicationContextHolder.getContext().getBean(EstadosProyectoRepository.class);
        List<CtEstadosProyecto> ctEstadosProyectoList = estadosProyectoRepository.findByOrderByNombreAsc();
        return ctEstadosProyectoList;
    }

    private HashMap<Integer, CtEstadosProyecto> getAllEstadosProyectoById(List<CtEstadosProyecto> ctEstadosProyectoList) {
        HashMap<Integer, CtEstadosProyecto> map = new HashMap<>();
        ctEstadosProyectoList.forEach(estadosProyecto -> {
            map.put(estadosProyecto.getIdEstadoProyecto(), estadosProyecto);
        });
        return map;
    }

    private HashMap<String, CtEstadosProyecto> getAllEstadosProyectoByName(List<CtEstadosProyecto> ctEstadosProyectoList) {
        HashMap<String, CtEstadosProyecto> map = new HashMap<>();
        ctEstadosProyectoList.forEach(estadosProyecto -> {
            map.put(estadosProyecto.getNombre(), estadosProyecto);
        });
        return map;
    }


    public CtEstadosProyecto getEstadosProyectoById(Integer id) {
        synchronized (lock) {
            return estadosProyectoHashMapById.get(id);
        }
    }

    public CtEstadosProyecto getEstadosProyectoByName(String nombre) {
        synchronized (lock) {
            return estadosProyectoHashMapByName.get(nombre);
        }
    }

    public List<CtEstadosProyecto> getAllEstadosProyecto(boolean filterActive) {
        synchronized (lock) {
            if (filterActive) {
                List<CtEstadosProyecto> listaResultado = new ArrayList<>();
                for (CtEstadosProyecto ctEstadosProyecto : ctEstadosProyectoList) {
                    if (ctEstadosProyecto.getFechaBaja() == null)
                        listaResultado.add(ctEstadosProyecto);
                }
                return listaResultado;
            } else
                return ctEstadosProyectoList;
        }
    }


    @Override
    public void reconfigure() throws Exception {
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
