package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.repository.mantenimiento.TipoProyectoRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class TipoProyectoOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(TipoProyectoOnStartupCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static TipoProyectoOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtTiposProyecto> ctTiposProyectoList;
    private HashMap<Integer, CtTiposProyecto> tipoProyectoHashMapById;
    private HashMap<String, CtTiposProyecto> tipoProyectoHashMapByNombre;

    //constructor oculto

    /**
     * Constructor oculto que inicializa las lista de la cache
     */
    private TipoProyectoOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", TipoProyectoOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devuelve la referencia única al objeto

    /**
     * Metodo publico que llama al constructor oculto para que inicialize las instanacias de la cache
     *
     * @return La cache incializada
     */
    public static TipoProyectoOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new TipoProyectoOnStartupCache();
            }
        }
        return instance;
    }

    /**
     * Metodo que inicializa los mapas, y la lista de los datos en la cache
     */
    private synchronized void initMaps() {
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtTiposProyecto> ctTiposProyectoListAuxes = getTipoProyectoList();
        HashMap<Integer, CtTiposProyecto> tipoProyectoHashMapByIdAux = getAllTipoProyectoById(ctTiposProyectoListAuxes);
        HashMap<String, CtTiposProyecto> tipoProyectoHashMapByDescAux = getAllTipoProyectoByNombre(ctTiposProyectoListAuxes);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            ctTiposProyectoList = ctTiposProyectoListAuxes;
            tipoProyectoHashMapById = tipoProyectoHashMapByIdAux;
            tipoProyectoHashMapByNombre = tipoProyectoHashMapByDescAux;
        }

        long endTime = System.currentTimeMillis();
        String endTimeString = String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime);
        log.info(endTimeString);
    }

    /**
     * Metodo que iniciliza la lista de la cache con todos los datos en BBDD ordenados alfabeticamente
     *
     * @return La lista de todos los datos en la BBDD ordenados
     */
    private List<CtTiposProyecto> getTipoProyectoList() {
        TipoProyectoRepository tipoProyectoRepository = ApplicationContextHolder.getContext().getBean(TipoProyectoRepository.class);
        List<CtTiposProyecto> ctTiposProyectoListOrdenado = tipoProyectoRepository.findByOrderByNombreAsc();
        log.debug("TipoProyectoList size = {}", ctTiposProyectoListOrdenado.size());
        return ctTiposProyectoListOrdenado;
    }

    /**
     * Metodo que una vez que la lista de todos los datos se encuentre en memoria inicializada, inicializa un hashmap con estos datos para poder buscarlos por id
     *
     * @param ctTiposProyectoList la lista de todos los datos en la BBDD
     * @return el hashmap con los datos organizados por id
     */
    private HashMap<Integer, CtTiposProyecto> getAllTipoProyectoById(List<CtTiposProyecto> ctTiposProyectoList) {
        HashMap<Integer, CtTiposProyecto> map = new HashMap<>();
        ctTiposProyectoList.forEach(tipoProyecto -> {
            log.trace("inserting <k={},v={}>", tipoProyecto.getIdTipoProyecto(), tipoProyecto);
            map.put(tipoProyecto.getIdTipoProyecto(), tipoProyecto);
        });
        return map;
    }

    /**
     * Metodo que una vez que la lista de todos los datos se encuentre en memoria, inicializa un hashmap con estos datos para poder buscarlos por nombre
     *
     * @param ctTiposProyectoList la lista de todos los datos en la BBDD
     * @return el hashmap con los datos organizados por nombre
     */
    private HashMap<String, CtTiposProyecto> getAllTipoProyectoByNombre(List<CtTiposProyecto> ctTiposProyectoList) {
        HashMap<String, CtTiposProyecto> map = new HashMap<>();
        ctTiposProyectoList.forEach(tipoProyecto -> {
            log.trace("inserting <k={},v={}>", tipoProyecto.getNombre(), tipoProyecto);
            map.put(tipoProyecto.getNombre(), tipoProyecto);
        });
        return map;
    }

    /**
     * Metodo que busca en el hashmap de los datos organizados por id, un tipo de proyecto
     *
     * @param idTipoProyecto id del tipo de proyecto a buscar
     * @return el tipo de proyecto en cuestion
     */
    public CtTiposProyecto getTipoProyectoById(Integer idTipoProyecto) {
        synchronized (lock) {
            return tipoProyectoHashMapById.get(idTipoProyecto);
        }
    }

    /**
     * Metodo que busca en el hashmap de los datos organizados por nombre, un tipo de proyecto
     *
     * @param nombre nombre del tipo de proyecto a buscar
     * @return el tipo de proyecto en cuestion
     */
    public CtTiposProyecto getTipoProyectoByNombre(String nombre) {
        synchronized (lock) {
            return tipoProyectoHashMapByNombre.get(nombre);
        }
    }

    /**
     * Metodos que devuelve la lista en cache de todos los datos en la BBDD ordenados, y en funcion del booleano, devolvera solo aquellos con fechaBaja igual a null o todos
     *
     * @param soloActivos determina si se devuelven todos, o solo aquellos con fechaBaja igual a null
     * @return La lista de todos los datos en la BBDD ordenados filtrados
     */
    public List<CtTiposProyecto> getAllTipoProyecto(boolean soloActivos) {
        synchronized (lock) {
            if (soloActivos) {
                List<CtTiposProyecto> listaResultado = new ArrayList<>();
                for (CtTiposProyecto ctTiposProyecto : ctTiposProyectoList) {
                    if (ctTiposProyecto.getFechaBaja() == null)
                        listaResultado.add(ctTiposProyecto);
                }
                return listaResultado;
            } else
                return ctTiposProyectoList;
        }
    }

    /**
     * Metodo que llama de nuevo a initmaps para recibir nuevos datos
     */
    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", TipoProyectoOnStartupCache.class.getSimpleName());
        initMaps();
    }

    /**
     * Metodo que devuelve el observer name
     *
     * @return observer name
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
