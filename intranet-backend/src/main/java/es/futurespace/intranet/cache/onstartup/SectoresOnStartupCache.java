package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.repository.mantenimiento.SectoresRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class SectoresOnStartupCache implements ObserverInterface {

    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static Logger log = FsLogManager.getLogger(SectoresOnStartupCache.class);
    private static Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static SectoresOnStartupCache instance = null;

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<CtSectores> ctSectoresList;
    private HashMap<Integer, CtSectores> sectoresHashMapById;
    private HashMap<String, CtSectores> sectoresHashMapByName;

    //constructor oculto
    private SectoresOnStartupCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", SectoresOnStartupCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static SectoresOnStartupCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new SectoresOnStartupCache();
            }
        }
        return instance;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<CtSectores> ctSectoresListAuxes = getSectoresList();
        HashMap<Integer, CtSectores> sectoresHashMapByIdAux = getAllSectoresById(ctSectoresListAuxes);
        HashMap<String, CtSectores> sectoresHashMapByNameAux = getAllSectoresByName(ctSectoresListAuxes);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            ctSectoresList = ctSectoresListAuxes;
            sectoresHashMapById = sectoresHashMapByIdAux;
            sectoresHashMapByName = sectoresHashMapByNameAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    private List<CtSectores> getSectoresList(){
        SectoresRepository sectoresRepository = ApplicationContextHolder.getContext().getBean(SectoresRepository.class);
        List<CtSectores> ctSectoresList = sectoresRepository.findByOrderByNombreAsc();
        log.debug("SectoresList size = {}", ctSectoresList.size());
        return ctSectoresList;
    }

    private HashMap<Integer, CtSectores> getAllSectoresById(List<CtSectores> ctSectoresList) {
        HashMap<Integer, CtSectores> map = new HashMap<>();
        ctSectoresList.forEach(sectores -> {
            log.trace("inserting <k={},v={}>", sectores.getIdSector(), sectores.toString());
            map.put(sectores.getIdSector(), sectores);
        });
        return map;
    }

    private HashMap<String, CtSectores> getAllSectoresByName(List<CtSectores> ctSectoresList) {
        HashMap<String, CtSectores> map = new HashMap<>();
        ctSectoresList.forEach(sectores -> {
            log.trace("inserting <k={},v={}>", sectores.getIdSector(), sectores.toString());
            map.put(sectores.getNombre(), sectores);
        });
        return map;
    }


    public CtSectores getSectoresById(Integer id){
        synchronized (lock) {
            return sectoresHashMapById.get(id);
        }
    }
    public CtSectores getSectoresByName(String nombre){
        synchronized (lock) {
            return sectoresHashMapByName.get(nombre);
        }
    }
    public List<CtSectores> getAllSectores(boolean filterActive){
        synchronized (lock) {
            if (filterActive){
                List<CtSectores> listaResultado = new ArrayList<>();
                for (CtSectores ctSectores : ctSectoresList) {
                    if (ctSectores.getFechaBaja() == null)
                        listaResultado.add(ctSectores);
                }
                return listaResultado;
            } else
            return ctSectoresList;
        }
    }


    @Override
    public void reconfigure() throws Exception {
        log.info("Reconfiguration event for {}", SectoresOnStartupCache.class.getSimpleName());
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
