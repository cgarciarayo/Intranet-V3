package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCliente;
import es.futurespace.intranet.repository.mantenimiento.TipoClienteRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.List;

public class TipoClienteOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static Logger log = FsLogManager.getLogger(TipoClienteOnStartupCache.class);
    private static Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static TipoClienteOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtTipoCliente> tipoClienteList;
    private HashMap<Integer,CtTipoCliente> tipoClienteHashMapById;
    private HashMap<String, CtTipoCliente> tipoClienteHashMapByName;
    private List<CtTipoCliente> tipoClienteFechaBajaList;

    //constructor oculto
    private TipoClienteOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", TipoClienteOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static TipoClienteOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new TipoClienteOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtTipoCliente> tipoClienteListAux = getTipoClienteList();
        HashMap<Integer, CtTipoCliente> tipoClienteHashMapByIdAux = getAllTipoClienteById(tipoClienteListAux);
        HashMap<String, CtTipoCliente> tipoClienteHashMapByNameAux = getAllTipoClienteByName(tipoClienteListAux);
        //List<TipoCliente> tipoClienteFechaBajaListAux = getTipoClienteFechaBajaList();

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            tipoClienteList = tipoClienteListAux;
            tipoClienteHashMapById = tipoClienteHashMapByIdAux;
            tipoClienteHashMapByName = tipoClienteHashMapByNameAux;
            //tipoClienteFechaBajaList = tipoClienteFechaBajaListAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    private List<CtTipoCliente> getTipoClienteList(){
        TipoClienteRepository tipoClienteRepository = ApplicationContextHolder.getContext().getBean(TipoClienteRepository.class);
        List<CtTipoCliente> tipoClienteList = tipoClienteRepository.findAll();
        log.debug("TipoClienteList size = {}", tipoClienteList.size());
        return tipoClienteList;
    }

    private HashMap<Integer,CtTipoCliente> getAllTipoClienteById(List<CtTipoCliente> tipoClienteList) {
        HashMap<Integer, CtTipoCliente> map = new HashMap<>();
        tipoClienteList.forEach(tipoCliente -> {
            log.trace("inserting <k={},v={}>", tipoCliente.getIdTiposCliente(), tipoCliente.toString());
            map.put(tipoCliente.getIdTiposCliente(), tipoCliente);
        });
        return map;
    }

    private HashMap<String,CtTipoCliente> getAllTipoClienteByName(List<CtTipoCliente> tipoClienteList) {
        HashMap<String, CtTipoCliente> map = new HashMap<>();
        tipoClienteList.forEach(tipoCliente -> {
            log.trace("inserting <k={},v={}>", tipoCliente.getIdTiposCliente(), tipoCliente.toString());
            map.put(tipoCliente.getNombre(), tipoCliente);
        });
        return map;
    }

   /* private List<TipoCliente> getTipoClienteFechaBajaList(){
        TipoClienteRepository tipoClienteRepository = ApplicationContextHolder.getContext().getBean(TipoClienteRepository.class);
        List<TipoCliente> tipoClienteFechaBajaList = tipoClienteRepository.getAllNotFechaBaja();
        log.debug("TipoClienteFBajaList size = {}", tipoClienteFechaBajaList.size());
        return tipoClienteFechaBajaList;
    }*/

    public CtTipoCliente getTipoClienteById(Integer id){
        synchronized (lock) {
            return tipoClienteHashMapById.get(id);
        }
    }
    public CtTipoCliente getTipoClienteByName(String name){
        synchronized (lock) {
            return tipoClienteHashMapByName.get(name);
        }
    }
    public List<CtTipoCliente> getAllTipoCliente(){
        synchronized (lock) {
            return tipoClienteList;
        }
    }
    public List<CtTipoCliente> getAllTipoClienteFechaBajaList(){
        synchronized (lock) {
            return tipoClienteFechaBajaList;
        }
    }

    @Override
    public void reconfigure() throws Exception {
        log.info("Reconfiguration event for {}", TipoClienteOnStartupCache.class.getSimpleName());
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
