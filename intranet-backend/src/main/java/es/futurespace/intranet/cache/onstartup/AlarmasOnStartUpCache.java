package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.repository.mantenimiento.AlarmasRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class AlarmasOnStartUpCache implements ObserverInterface {
    // Control de acceso entre varios hilos a la misma base de datos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(AlarmasOnStartUpCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    //Instancia de la clase
    private static AlarmasOnStartUpCache instance = null;

    //DATA STRUCTURES
    private List<AlAlarmas> alAlarmasList;
    //EVENTS AND PERIODIC
    private List<AlAlarmas> alAlarmasListEvent;
    private List<AlAlarmas> alAlarmasListPeriodic;
    private HashMap<Integer, AlAlarmas> alarmasHashMapById;
    private HashMap<String, AlAlarmas> alarmasHashMapByNombre;

    /**
     * Constructor privado para inicializar las listas
     */
    private AlarmasOnStartUpCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al incializar {}", AlarmasOnStartUpCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //Metodo de acceso a la cache
    //Si la instancia no existe ya se crea
    //La unica referencia de la cache

    /**
     * Metodo que crea la unica instnacia de la cache de alarmas
     *
     * @return La instancia de la cache
     */
    public static AlarmasOnStartUpCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new AlarmasOnStartUpCache();
            }
        }
        return instance;
    }

    /**
     * Metodo de inicializacion de las data structures que maneja la cache
     */
    private synchronized void initMaps() {
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //Creation os the lists
        List<AlAlarmas> alAlarmasListAux = getAllAlarmasListInit();
        List<AlAlarmas> alAlarmasListPeriodicAux = getAllAlarmasPeriodicInit(alAlarmasListAux);
        List<AlAlarmas> alAlarmasListEventAux = getAllAlarmasEventInit(alAlarmasListAux);
        HashMap<Integer, AlAlarmas> alAlarmasHashMapByIdAux = getAllAlarmasById(alAlarmasListAux);
        HashMap<String, AlAlarmas> alAlarmasHashMapByNombreAux = getAllAlarmasByNombre(alAlarmasListAux);

        synchronized (lock) {
            alAlarmasList = alAlarmasListAux;
            alAlarmasListPeriodic = alAlarmasListPeriodicAux;
            alAlarmasListEvent = alAlarmasListEventAux;
            alarmasHashMapById = alAlarmasHashMapByIdAux;
            alarmasHashMapByNombre = alAlarmasHashMapByNombreAux;
        }

        long endTime = System.currentTimeMillis();
        String endTimeString = String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime);
        log.info(endTimeString);
    }

    /**
     * Metodo que recoge todas las alarmas existentes ordenadas por nombre alfabeticamente
     *
     * @return La lista con todas las alarmas
     */
    private List<AlAlarmas> getAllAlarmasListInit() {
        AlarmasRepository alarmasRepository = ApplicationContextHolder.getContext()
                .getBean(AlarmasRepository.class);
        List<AlAlarmas> alAlarmasListOrdenado = alarmasRepository
                .findAll(Sort.by(Sort.Direction.DESC, "nombre"));
        log.debug("alAlarmasList size = {}", alAlarmasListOrdenado.size());
        return alAlarmasListOrdenado;
    }

    /**
     * Metodo que recoge todas las alarmas periodicas en una lista
     *
     * @return La lista con las alarmas periodicas
     */
    private List<AlAlarmas> getAllAlarmasPeriodicInit(List<AlAlarmas> alarmasList) {
        List<AlAlarmas> alAlarmasListPeriodic = new ArrayList<>();
        alarmasList.forEach(alarma -> {
            if (alarma.getTipoAlarma()) //If true is periodic
                alAlarmasListPeriodic.add(alarma);
        });
        return alAlarmasListPeriodic;
    }

    /**
     * Metodo que recoge todas las alarmas evento en una lista
     *
     * @return La lista con las alarmas eventos
     */
    private List<AlAlarmas> getAllAlarmasEventInit(List<AlAlarmas> alarmasList) {
        List<AlAlarmas> alAlarmasListEvent = new ArrayList<>();
        alarmasList.forEach(alarma -> {
            if (!alarma.getTipoAlarma())  //If false is event
                alAlarmasListEvent.add(alarma);
        });
        return alAlarmasListEvent;
    }

    /**
     * Metodo que inicializa el mapa de alarmas organizado por el id
     *
     * @return El mapa de las alarmas organizado por el id
     */
    private HashMap<Integer, AlAlarmas> getAllAlarmasById(List<AlAlarmas> alarmasList) {
        HashMap<Integer, AlAlarmas> map = new HashMap<>();

        alarmasList.forEach(alarma -> {
            log.trace("inserting <k={}, v={}>", alarma.getIdAlarma(), alarma);
            map.put(alarma.getIdAlarma(), alarma);
        });
        return map;
    }

    /**
     * Metodo que inicializa el mapa de alarmas organizado por el nombre
     *
     * @return El mapa de alarmas inicializado por el nombre
     */
    private HashMap<String, AlAlarmas> getAllAlarmasByNombre(List<AlAlarmas> alarmasList) {
        HashMap<String, AlAlarmas> map = new HashMap<>();
        alarmasList.forEach(alarma -> {
            log.trace("inserting <k={}, v={}>", alarma.getNombre(), alarma);
            map.put(alarma.getNombre(), alarma);
        });
        return map;
    }
    /*PUBLIC SYNCHRONIZED METHODS ACCESSING TO CACHE*/

    /**
     * Obtiene una alarma por su id del mapa de los ids
     *
     * @param idAlarma el id de la alarma que se buscc
     * @return La alarma con el id dado o null
     */
    public AlAlarmas getAlarmaById(Integer idAlarma) {
        synchronized (lock) {
            return alarmasHashMapById.get(idAlarma);
        }
    }

    /**
     * Obtiene una alarma por su nombre en el mapa de los nombres
     *
     * @param nombre el nombre de la alarma a buscar
     * @return La alarma con el nombre dado o null
     */
    public AlAlarmas getAlarmaByNombre(String nombre) {
        synchronized (lock) {
            return alarmasHashMapByNombre.get(nombre);
        }
    }

    /**
     * Metodo que devuelve todas las alarmas en la cache, o si el booleano esta activado, devuelve solo
     * las que no tienen la fecha de baja
     *
     * @param soloActivos booleano que indica si solo se quieren aquellas que no esten dadas de baja o todas
     * @return la lista de las alarmas
     */
    public List<AlAlarmas> getAllAlarmas(boolean soloActivos) {
        if (soloActivos) {
            List<AlAlarmas> result = new ArrayList<>();
            for (AlAlarmas alAlarma : alAlarmasList) {
                if (alAlarma.getFechaBaja() == null)
                    result.add(alAlarma);
            }
            return result;
        } else
            return alAlarmasList;
    }

    public List<AlAlarmas> getAllAlarmasEvent(boolean soloActivos) {
        if (soloActivos) {
            List<AlAlarmas> result = new ArrayList<>();
            for (AlAlarmas alAlarma : alAlarmasListEvent) {
                if (alAlarma.getFechaBaja() == null)
                    result.add(alAlarma);
            }
            return result;
        } else
            return alAlarmasListEvent;
    }

    public List<AlAlarmas> getAllAlarmasPeriodic(boolean soloActivos) {
        if (soloActivos) {
            List<AlAlarmas> result = new ArrayList<>();
            for (AlAlarmas alAlarma : alAlarmasListPeriodic) {
                if (alAlarma.getFechaBaja() == null)
                    result.add(alAlarma);
            }
            return result;
        } else
            return alAlarmasListPeriodic;
    }


    /**
     * Reconfigura la cache, se tiene que llamar cada vez que se añada un dato nuevo
     */
    @Override
    public void reconfigure() {
        initMaps();
    }

    /**
     * Devuelve el observer name
     *
     * @return El observer name
     */
    @Override
    public String getObserverName() {
        return getClass().getSimpleName();
    }

    /**
     * Devuelve el order del Observer
     *
     * @return El order del observer
     */
    @Override
    public int getObserverOrder() {
        return 0;
    }
}
