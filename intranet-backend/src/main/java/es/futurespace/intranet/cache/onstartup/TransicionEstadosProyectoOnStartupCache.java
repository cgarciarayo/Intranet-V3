package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.proyectos.CtTransicionEstadosProyecto;
import es.futurespace.intranet.repository.proyectos.CtTransicionEstadosProyectoRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class TransicionEstadosProyectoOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(TransicionEstadosProyectoOnStartupCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static TransicionEstadosProyectoOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtTransicionEstadosProyecto> ctTransicionEstadosProyectoList;
    private HashMap<Integer,CtTransicionEstadosProyecto> ctTransicionEstadosHashMapById;

    //constructor oculto
    private TransicionEstadosProyectoOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", TransicionEstadosProyectoOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static TransicionEstadosProyectoOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new TransicionEstadosProyectoOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtTransicionEstadosProyecto> ctTransicionEstadosProyectoListAux = getCtTransicionEstadosProyectoList();
        HashMap<Integer, CtTransicionEstadosProyecto> ctTransicionEstadosHashMapByIdAux = getCtTransicionEstadosProyectoById(ctTransicionEstadosProyectoListAux);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            ctTransicionEstadosProyectoList = ctTransicionEstadosProyectoListAux;
            ctTransicionEstadosHashMapById = ctTransicionEstadosHashMapByIdAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    private List<CtTransicionEstadosProyecto> getCtTransicionEstadosProyectoList(){
        CtTransicionEstadosProyectoRepository ctTransicionEstadosProyectoRepository = ApplicationContextHolder.getContext().getBean(CtTransicionEstadosProyectoRepository.class);
        List<CtTransicionEstadosProyecto> ctTransicionEstadosProyectoList = ctTransicionEstadosProyectoRepository.findAll();
        log.debug("CtTransicionEstadosProyectoList size = {}", ctTransicionEstadosProyectoList.size());
        return ctTransicionEstadosProyectoList;
    }

    private HashMap<Integer,CtTransicionEstadosProyecto> getCtTransicionEstadosProyectoById(List<CtTransicionEstadosProyecto> ctTransicionEstadosProyectoList) {
        HashMap<Integer, CtTransicionEstadosProyecto> map = new HashMap<>();
        ctTransicionEstadosProyectoList.forEach(ctTransicionEstados -> {
            log.trace("inserting <k={},v={}>", ctTransicionEstados.getCtTransicionEstadosProyectoPK().getIdEstadoProyecto(), ctTransicionEstados.toString());
            map.put(ctTransicionEstados.getCtTransicionEstadosProyectoPK().getIdEstadoProyecto(), ctTransicionEstados);
        });
        return map;
    }

   @Deprecated
    public CtTransicionEstadosProyecto getCtTransicionEstadosProyectoById(Integer id) {
        synchronized (lock) {
            return ctTransicionEstadosHashMapById.get(id);
        }
    }
    @Deprecated
    public List<CtTransicionEstadosProyecto> getAllCtTransicionEstadosProyecto(){
        synchronized (lock) {
            return ctTransicionEstadosProyectoList;
        }
    }
    @Deprecated
    public List<Integer> getAllCtTransicionEstadosProyectoEstadoSiguienteById(Integer idEstadoActual){
        synchronized (lock) {
            List<CtTransicionEstadosProyecto> estadosProyectos = getCtTransicionEstadosProyectoList();
            List<Integer> estadosSiguiente = new ArrayList<>();

            for (CtTransicionEstadosProyecto ctTransicionEstadosProyectoAux: estadosProyectos){

                if(ctTransicionEstadosProyectoAux.getCtTransicionEstadosProyectoPK().getIdEstadoProyecto()==idEstadoActual){
                    estadosSiguiente.add(ctTransicionEstadosProyectoAux.getCtTransicionEstadosProyectoPK().getIdSiguienteEstadoProyecto());

            }
            log.trace("inserting v={}",  estadosSiguiente.toString());
        }

            return estadosSiguiente;
        }
    }

    @Override
    public void reconfigure() throws Exception {
        log.info("Reconfiguration event for {}", TransicionEstadosProyectoOnStartupCache.class.getSimpleName());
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
