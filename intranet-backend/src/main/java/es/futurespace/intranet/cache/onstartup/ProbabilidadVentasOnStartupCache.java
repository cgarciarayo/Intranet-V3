package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadVentas;
import es.futurespace.intranet.repository.mantenimiento.ProbabilidadVentasRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ProbabilidadVentasOnStartupCache implements ObserverInterface {
    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static Logger log = FsLogManager.getLogger(ProbabilidadVentasOnStartupCache.class);
    private static Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static ProbabilidadVentasOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtProbabilidadVentas> ctProbabilidadVentasList;
    private HashMap<Integer, CtProbabilidadVentas> probabilidadVentasHashMapById;
    private HashMap<Integer, CtProbabilidadVentas> probabilidadVentaHashMapByProbabilidad;

    //constructor oculto

    /**
     * Constructor oculto que inicializa las lista de la cache
     */
    private ProbabilidadVentasOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", ProbabilidadVentasOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devuelve la referencia única al objeto

    /**
     * Metodo publico que llama al constructor oculto para que inicialize las instanacias de la cache
     * @return La cache incializada
     */
    public static ProbabilidadVentasOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new ProbabilidadVentasOnStartupCache();
            }
        }
        return instance;
    }

    /**
     * Metodo que inicializa los mapas, y la lista de los datos en la cache
     */
    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtProbabilidadVentas> ctProbabilidadVentasListAuxes = getCtProbabilidadVentasList();
        HashMap<Integer, CtProbabilidadVentas> probabilidadVentasHashMapByIdAux = getAllProbabilidadVentasById(ctProbabilidadVentasListAuxes);
        HashMap<Integer, CtProbabilidadVentas> probabilidadVentaHashMapByProbabilidadAux = getAllProbabilidadVentasByProbabilidad(ctProbabilidadVentasListAuxes);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            ctProbabilidadVentasList = ctProbabilidadVentasListAuxes;
            probabilidadVentasHashMapById = probabilidadVentasHashMapByIdAux;
            probabilidadVentaHashMapByProbabilidad = probabilidadVentaHashMapByProbabilidadAux;
        }

        long endTime = System.currentTimeMillis();
        String endTimeString = String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime);
        log.info(endTimeString);
    }

    /**
     * Metodo que iniciliza la lista de la cache con todos los datos en BBDD ordenados alfabeticamente
     * @return La lista de todos los datos en la BBDD ordenados
     */
    private List<CtProbabilidadVentas> getCtProbabilidadVentasList(){
        ProbabilidadVentasRepository probabilidadVentasRepository = ApplicationContextHolder.getContext().getBean(ProbabilidadVentasRepository.class);
        List<CtProbabilidadVentas> ctProbabilidadVentasListOrdenado = probabilidadVentasRepository.findAll(Sort.by(Sort.Direction.DESC,"probabilidad"));
        log.debug("ctProbabilidadVentasList size = {}", ctProbabilidadVentasListOrdenado.size());
        return ctProbabilidadVentasListOrdenado;
    }

    /**
     * Metodo que una vez que la lista de todos los datos se encuentre en memoria inicializada, inicializa un hashmap con estos datos para poder buscarlos por id
     * @param ctProbabilidadVentasList la lista de todos los datos en la BBDD
     * @return el hashmap con los datos organizados por id
     */
    private HashMap<Integer, CtProbabilidadVentas> getAllProbabilidadVentasById(List<CtProbabilidadVentas> ctProbabilidadVentasList) {
        HashMap<Integer, CtProbabilidadVentas> map = new HashMap<>();
        ctProbabilidadVentasList.forEach(probabilidadVentas -> {
            log.trace("inserting <k={},v={}>",  probabilidadVentas.getIdProbabilidadVentas(),  probabilidadVentas);
            map.put( probabilidadVentas.getIdProbabilidadVentas(), probabilidadVentas);
        });
        return map;
    }
    /**
     * Metodo que una vez que la lista de todos los datos se encuentre en memoria, inicializa un hashmap con estos datos para poder buscarlos por nombre
     * @param ctProbabilidadVentasList la lista de todos los datos en la BBDD
     * @return el hashmap con los datos organizados por nombre
     */
    private HashMap<Integer, CtProbabilidadVentas> getAllProbabilidadVentasByProbabilidad(List<CtProbabilidadVentas> ctProbabilidadVentasList) {
        HashMap<Integer, CtProbabilidadVentas> map = new HashMap<>();
        ctProbabilidadVentasList.forEach(probabilidadVentas -> {
            log.trace("inserting <k={},v={}>", probabilidadVentas.getProbabilidad(), probabilidadVentas);
            map.put(probabilidadVentas.getProbabilidad(), probabilidadVentas);
        });
        return map;
    }

    /**
     * Metodo que busca en el hashmap de los datos organizados por id, un tipo de proyecto
     * @param idProbabilidadVentas id del tipo de proyecto a buscar
     * @return el tipo de proyecto en cuestion
     */
    public CtProbabilidadVentas getProbabilidadVentasById(Integer idProbabilidadVentas){
        synchronized (lock) {
            return probabilidadVentasHashMapById.get(idProbabilidadVentas);
        }
    }
    /**
     * Metodo que busca en el hashmap de los datos organizados por nombre, un tipo de proyecto
     * @param probabilidad nombre del tipo de proyecto a buscar
     * @return el tipo de proyecto en cuestion
     */
    public CtProbabilidadVentas getProbabilidadVentasByProbabilidad(Integer probabilidad){
        synchronized (lock) {
            return probabilidadVentaHashMapByProbabilidad.get(probabilidad);
        }
    }

    /**
     * Metodos que devuelve la lista en cache de todos los datos en la BBDD ordenados, y en funcion del booleano, devolvera solo aquellos con fechaBaja igual a null o todos
     * @param soloActivos determina si se devuelven todos, o solo aquellos con fechaBaja igual a null
     * @return La lista de todos los datos en la BBDD ordenados filtrados
     */
    public List<CtProbabilidadVentas> getAllProbabilidadVentas(boolean soloActivos){
        synchronized (lock) {
            if(soloActivos) {
                List<CtProbabilidadVentas> listaResultado = new ArrayList<>();
                for (CtProbabilidadVentas ctProbabilidadVentas : ctProbabilidadVentasList) {
                    if (ctProbabilidadVentas.getFechaBaja() == null)
                        listaResultado.add(ctProbabilidadVentas);
                }
                return listaResultado;
            }
            else
                return ctProbabilidadVentasList;
        }
    }

    /**
     * Metodo que llama de nuevo a initmaps para recibir nuevos datos
     *
     */
    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", ProbabilidadVentasOnStartupCache.class.getSimpleName());
        initMaps();
    }

    /**
     * Metodo que devuelve el observer name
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
