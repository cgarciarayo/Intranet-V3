package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.CalendarioRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.List;

public class CalendarioOnStartUpCache implements ObserverInterface {
    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static Logger log = FsLogManager.getLogger(CalendarioOnStartUpCache.class);
    private static Logger logError = FsLogManager.getErrorLog();

    //instancia única de la clase
    private static CalendarioOnStartUpCache instance = null;

    private final CalendarioRepository calendarioRepository = ApplicationContextHolder.getContext().getBean(CalendarioRepository.class);

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché
    private List<ClCalendario> jornadasMadrid;
    private List<ClCalendario> diasMadrid;
    private List<ClCalendario> jornadasCuenca;
    private List<ClCalendario> diasCuenca;
    private HashMap<Integer, ClCalendario> diasCalendarioHashMapById;
    private List<ClCalendario> allDias;

    //constructor oculto
    private CalendarioOnStartUpCache() {
        CacheObservable.getInstance().addObserver(this);
        try {
            initMaps();
        } catch (Exception e) {
            log.debug("Fallo al inicializar {}", CalendarioOnStartUpCache.class.getSimpleName());
            logError.error(Utilities.printStackTrace(e));
        }
    }

    //método de acceso a la caché
    //si la instancia no existe, se crea
    //devueve la referencia única al objeto
    public static CalendarioOnStartUpCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new CalendarioOnStartUpCache();
            }
        }
        return instance;
    }

    //Metodos privados que llaman al repositorio

    private List<ClCalendario> getJornadasMadridList() {
        List<ClCalendario> jornadasMadrid = calendarioRepository.getJornadasMadrid();
        log.trace("jornadasMadridList size = {}", jornadasMadrid.size());
        return jornadasMadrid;
    }

    private List<ClCalendario> getDiasMadridList() {
        List<ClCalendario> diasMadrid = calendarioRepository.getDiasMadrid();
        log.trace("DiasMadridList size = {}", diasMadrid.size());
        return diasMadrid;
    }

    private List<ClCalendario> getJornadasCuencaList() {
        List<ClCalendario> jornadasCuenca = calendarioRepository.getJornadasCuenca();
        log.trace("JornadasCuencaList size = {}", jornadasCuenca.size());
        return jornadasCuenca;
    }

    private List<ClCalendario> getDiasCuencaList() {
        List<ClCalendario> diasCuenca = calendarioRepository.getDiasCuenca();
        log.trace("DiasCuencaList size = {}", diasCuenca.size());
        return diasCuenca;
    }

    private HashMap<Integer, ClCalendario> getDiasCalendarioById(List<ClCalendario> diaCalendario){
        HashMap<Integer, ClCalendario> map = new HashMap<>();
        diaCalendario.forEach (dia -> {
            log.trace("inserting <k={},v={}>", dia.getIdCalendario(), dia);
            map.put(dia.getIdCalendario(), dia);
        });
        return map;
    }

    private List<ClCalendario> getAllDiasList(){
        List<ClCalendario> diasCalendario = calendarioRepository.findAll();
        log.trace("AllDiasList size = {}", diasCalendario.size());
        return diasCalendario;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        List<ClCalendario> jornadasMadridAux = getJornadasMadridList();
        List<ClCalendario> diasMadridAux = getDiasMadridList();
        List<ClCalendario> jornadasCuencaAux = getJornadasCuencaList();
        List<ClCalendario> diasCuencaAux = getDiasCuencaList();
        List<ClCalendario> allDiasAux = getAllDiasList();
        HashMap<Integer, ClCalendario> diasCalendarioHashMapByIdAux = getDiasCalendarioById(allDiasAux);

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
            jornadasMadrid = jornadasMadridAux;
            diasMadrid = diasMadridAux;
            jornadasCuenca = jornadasCuencaAux;
            diasCuenca = diasCuencaAux;
            diasCalendarioHashMapById = diasCalendarioHashMapByIdAux;
            allDias = allDiasAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    //Metodos públicos para hacer las llamadas desde el service

    public List<ClCalendario> getJornadasMadrid(){
        synchronized (lock) {
            return jornadasMadrid;
        }
    }

    public List<ClCalendario> getDiasMadrid(){
        synchronized (lock) {
            return diasMadrid;
        }
    }

    public List<ClCalendario> getJornadasCuenca(){
        synchronized (lock) {
            return jornadasCuenca;
        }
    }

    public List<ClCalendario> getDiasCuenca(){
        synchronized (lock) {
            return diasCuenca;
        }
    }

    public List<ClCalendario> getAllDias(){
        synchronized (lock) {
            return allDias;
        }
    }

    public ClCalendario getDiasById(Integer idCalendario) {
        synchronized (lock) {
            return diasCalendarioHashMapById.get(idCalendario);
        }
    }

    //Metodos privados
    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", CalendarioOnStartUpCache.class.getSimpleName());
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

