package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.CalendarioPK;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.repository.mantenimiento.CalendarioRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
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
//    private List<ClCalendario> diasList;
    private List<ClCalendario> diasMadrid;
    private List<ClCalendario> diasCuenca;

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

    private List<ClCalendario> getDiasMadridList() {
        List<ClCalendario> diasMadrid = calendarioRepository.getDiasMadrid();
        log.trace("DiasMadridList size = {}", diasMadrid.size());
        return diasMadrid;
    }

    private List<ClCalendario> getDiasCuencaList() {
        List<ClCalendario> diasCuenca = calendarioRepository.getDiasCuenca();
        log.trace("DiasCuencaList size = {}", diasCuenca.size());
        return diasCuenca;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
//        List<ClCalendario> diasListAux = getDiasList();
        List<ClCalendario> diasMadridListAux = getDiasMadridList();
        List<ClCalendario> diasCuencaListAux = getDiasCuencaList();

        //en tiempo de ejecución, se cambiará la referencia a las nuevas estructuras para que no penalice el servicio
        synchronized (lock) {
//            diasList = diasListAux;
            diasMadrid = diasMadridListAux;
            diasCuenca = diasCuencaListAux;
        }

        long endTime = System.currentTimeMillis();
        log.info(String.format("initMaps PcmNenPrTCampaignData - time [%s]", endTime - startTime));
    }

    public List<ClCalendario> getDiasMadrid(){
        synchronized (lock) {
            return diasMadrid;
        }
    }

    public List<ClCalendario> getDiasCuenca(){
        synchronized (lock) {
            return diasCuenca;
        }
    }

    @Override
    public void reconfigure() throws Exception {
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

