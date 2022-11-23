package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import es.futurespace.intranet.repository.mantenimiento.ProbabilidadesVentaRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ProbabilidadesVentaOnStartupCache implements ObserverInterface {
    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(ProbabilidadesVentaOnStartupCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static ProbabilidadesVentaOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtProbabilidadesVenta> ctProbabilidadesVentaList;
    private HashMap<Integer, CtProbabilidadesVenta> probabilidadesVentaHashMapById;
    private HashMap<Integer, CtProbabilidadesVenta> probabilidadVentaHashMapByProbabilidad;

    //constructor oculto

    /**
     * Constructor oculto que inicializa las lista de la cache
     */
    private ProbabilidadesVentaOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", ProbabilidadesVentaOnStartupCache.class.getSimpleName());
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
    public static ProbabilidadesVentaOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new ProbabilidadesVentaOnStartupCache();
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
        List<CtProbabilidadesVenta> ctProbabilidadesVentaListAuxes = getCtProbabilidadesVentaList();
        HashMap<Integer, CtProbabilidadesVenta> probabilidadesVentaHashMapByIdAux = getAllProbabilidadesVentaById(ctProbabilidadesVentaListAuxes);
        HashMap<Integer, CtProbabilidadesVenta> probabilidadVentaHashMapByProbabilidadAux = getAllProbabilidadesVentaByProbabilidad(ctProbabilidadesVentaListAuxes);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            ctProbabilidadesVentaList = ctProbabilidadesVentaListAuxes;
            probabilidadesVentaHashMapById = probabilidadesVentaHashMapByIdAux;
            probabilidadVentaHashMapByProbabilidad = probabilidadVentaHashMapByProbabilidadAux;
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
    private List<CtProbabilidadesVenta> getCtProbabilidadesVentaList() {
        ProbabilidadesVentaRepository probabilidadesVentaRepository = ApplicationContextHolder.getContext().getBean(ProbabilidadesVentaRepository.class);
        List<CtProbabilidadesVenta> ctProbabilidadesVentaListOrdenado = probabilidadesVentaRepository.findAll(Sort.by(Sort.Direction.DESC, "probabilidad"));
        log.debug("ctProbabilidadesVentaList size = {}", ctProbabilidadesVentaListOrdenado.size());
        return ctProbabilidadesVentaListOrdenado;
    }

    /**
     * Metodo que una vez que la lista de todos los datos se encuentre en memoria inicializada, inicializa un hashmap con estos datos para poder buscarlos por id
     *
     * @param ctProbabilidadesVentaList la lista de todos los datos en la BBDD
     * @return el hashmap con los datos organizados por id
     */
    private HashMap<Integer, CtProbabilidadesVenta> getAllProbabilidadesVentaById(List<CtProbabilidadesVenta> ctProbabilidadesVentaList) {
        HashMap<Integer, CtProbabilidadesVenta> map = new HashMap<>();
        ctProbabilidadesVentaList.forEach(probabilidadesVenta -> {
            log.trace("inserting <k={},v={}>", probabilidadesVenta.getIdProbabilidadesVenta(), probabilidadesVenta);
            map.put(probabilidadesVenta.getIdProbabilidadesVenta(), probabilidadesVenta);
        });
        return map;
    }

    /**
     * Metodo que una vez que la lista de todos los datos se encuentre en memoria, inicializa un hashmap con estos datos para poder buscarlos por nombre
     *
     * @param ctProbabilidadesVentaList la lista de todos los datos en la BBDD
     * @return el hashmap con los datos organizados por nombre
     */
    private HashMap<Integer, CtProbabilidadesVenta> getAllProbabilidadesVentaByProbabilidad(List<CtProbabilidadesVenta> ctProbabilidadesVentaList) {
        HashMap<Integer, CtProbabilidadesVenta> map = new HashMap<>();
        ctProbabilidadesVentaList.forEach(probabilidadesVenta -> {
            log.trace("inserting <k={},v={}>", probabilidadesVenta.getProbabilidad(), probabilidadesVenta);
            map.put(probabilidadesVenta.getProbabilidad(), probabilidadesVenta);
        });
        return map;
    }

    /**
     * Metodo que busca en el hashmap de los datos organizados por id, un tipo de proyecto
     *
     * @param idProbabilidadesVenta id del tipo de proyecto a buscar
     * @return el tipo de proyecto en cuestion
     */
    public CtProbabilidadesVenta getProbabilidadesVentaById(Integer idProbabilidadesVenta) {
        synchronized (lock) {
            return probabilidadesVentaHashMapById.get(idProbabilidadesVenta);
        }
    }

    /**
     * Metodo que busca en el hashmap de los datos organizados por nombre, un tipo de proyecto
     *
     * @param probabilidad nombre del tipo de proyecto a buscar
     * @return el tipo de proyecto en cuestion
     */
    public CtProbabilidadesVenta getProbabilidadesVentaByProbabilidad(Integer probabilidad) {
        synchronized (lock) {
            return probabilidadVentaHashMapByProbabilidad.get(probabilidad);
        }
    }

    /**
     * Metodos que devuelve la lista en cache de todos los datos en la BBDD ordenados, y en funcion del booleano, devolvera solo aquellos con fechaBaja igual a null o todos
     *
     * @param soloActivos determina si se devuelven todos, o solo aquellos con fechaBaja igual a null
     * @return La lista de todos los datos en la BBDD ordenados filtrados
     */
    public List<CtProbabilidadesVenta> getAllProbabilidadesVenta(boolean soloActivos) {
        synchronized (lock) {
            if (soloActivos) {
                List<CtProbabilidadesVenta> listaResultado = new ArrayList<>();
                for (CtProbabilidadesVenta ctProbabilidadesVenta : ctProbabilidadesVentaList) {
                    if (ctProbabilidadesVenta.getFechaBaja() == null)
                        listaResultado.add(ctProbabilidadesVenta);
                }
                return listaResultado;
            } else
                return ctProbabilidadesVentaList;
        }
    }

    /**
     * Metodo que llama de nuevo a initmaps para recibir nuevos datos
     */
    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", ProbabilidadesVentaOnStartupCache.class.getSimpleName());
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
