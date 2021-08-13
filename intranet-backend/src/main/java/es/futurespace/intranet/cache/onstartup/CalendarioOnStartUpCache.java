package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.entity.vacaciones.CaCalendariosVacaciones;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.TiposJornadasRepository;
import es.futurespace.intranet.repository.vacaciones.CaCalendariosVacacionesRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CalendarioOnStartUpCache implements ObserverInterface {
    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(CalendarioOnStartUpCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    private static final int ID_OFICINA_MADRID = 1;
    private static final int ID_OFICINA_CUENCA = 2;

    //instancia única de la clase
    private static CalendarioOnStartUpCache instance = null;

    private final CalendarioRepository calendarioRepository = ApplicationContextHolder.getContext().getBean(CalendarioRepository.class);
    private final TiposJornadasRepository tiposJornadasRepository = ApplicationContextHolder.getContext().getBean(TiposJornadasRepository.class);
    private final CaCalendariosVacacionesRepository vacacionesDatosGeneralesRepository = ApplicationContextHolder.getContext().getBean(CaCalendariosVacacionesRepository.class);

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché

    private HashMap<Integer, List<CaCalendarios>> calendarioMadridMap; //Calendario de Madrid mapeado por años
    private HashMap<Integer, List<CaCalendarios>> calendarioCuencaMap; //Calendario de Cuenca mapeado por años

    private HashMap<Integer, List<CaTiposJornadas>> tiposJornadaMadridMap; //Tipos de jornada de Madrid mapeado por años
    private HashMap<Integer, List<CaTiposJornadas>> tiposJornadaCuencaMap; //Tipos de jornada de Cuenca mapeado por años

    private HashMap<Integer, CaCalendariosVacaciones> calendarioVacacionesMap; //Fecha de caducidad y dias de vacaciones de Madrid mapeado por años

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

    /**
     * Devuelve la única instancia de CalendarioOnStartUpCache.
     * En caso de no existir, se crea una y se retorna.
     * @return CalendarioOnStartUpCache
     */
    public static CalendarioOnStartUpCache getInstance() {
        synchronized (lock) {
            if (instance == null) {
                instance = new CalendarioOnStartUpCache();
            }
        }
        return instance;
    }

    private HashMap<Integer, List<CaCalendarios>> getCalendarMap(int idOficina){
        HashMap<Integer, List<CaCalendarios>> map = new HashMap<>();
        List<CaCalendarios> calendarioPeriodoList;

        for(int year=2018; year< LocalDate.now().getYear(); year++){
            calendarioPeriodoList = calendarioRepository.findByIdOfficeAndYear(idOficina, year);
            map.put(year, calendarioPeriodoList);
        }

        return map;
    }

    private HashMap<Integer, List<CaTiposJornadas>> getWorkdayTypesMap(int idOficina){
        HashMap<Integer, List<CaTiposJornadas>> map = new HashMap<>();
        List<CaTiposJornadas> tiposJornadaList;

        for(int year=2018; year <= LocalDate.now().plusYears(1).getYear(); year++){
            tiposJornadaList = tiposJornadasRepository.findByIdOfficeAndYear(idOficina, year);
            map.put(year, tiposJornadaList);
        }

        return map;
    }

    private HashMap<Integer, CaCalendariosVacaciones> getVacationCalendarMap() {
        HashMap<Integer, CaCalendariosVacaciones> map = new HashMap<>();
        List<CaCalendariosVacaciones> datosVacacionesList = vacacionesDatosGeneralesRepository.findAll();

        for(CaCalendariosVacaciones datosVacaciones : datosVacacionesList){
            map.put(datosVacaciones.getPeriodoAplicacion(), datosVacaciones);
        }

        return map;
    }

    private synchronized void initMaps(){
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        HashMap<Integer, List<CaCalendarios>> calendarioMadridMapAux = getCalendarMap(ID_OFICINA_MADRID);
        HashMap<Integer, List<CaCalendarios>> calendarioCuencaMapAux = getCalendarMap(ID_OFICINA_CUENCA);

        HashMap<Integer, List<CaTiposJornadas>> tiposJornadaMadridMapAux = getWorkdayTypesMap(ID_OFICINA_MADRID);
        HashMap<Integer, List<CaTiposJornadas>> tiposJornadaCuencaMapAux = getWorkdayTypesMap(ID_OFICINA_CUENCA);

        HashMap<Integer, CaCalendariosVacaciones> datosVacacionesMapAux = getVacationCalendarMap();

        synchronized (lock) {
            calendarioMadridMap = calendarioMadridMapAux;
            calendarioCuencaMap = calendarioCuencaMapAux;

            tiposJornadaMadridMap = tiposJornadaMadridMapAux;
            tiposJornadaCuencaMap = tiposJornadaCuencaMapAux;

            calendarioVacacionesMap = datosVacacionesMapAux;
        }

        long endTime = System.currentTimeMillis();
        log.info("initMaps PcmNenPrTCampaignData - time {}", endTime - startTime);
    }


    /**
     * Devuelve la lista de objetos de calendario correspondientes a la oficina y el año especificados
     * @param idOficina identificador de la oficina
     * @param year año del calendario
     * @return List<CaCalendarios>
     */
    public List<CaCalendarios> findCalendarByOfficeAndYear(Integer idOficina, Integer year) {
        List<CaCalendarios> resultList = new ArrayList<>();

        if(idOficina != null && year != null) {
            switch (idOficina) {
                case ID_OFICINA_MADRID:
                    resultList = calendarioMadridMap.get(year);
                    break;
                case ID_OFICINA_CUENCA:
                    resultList = calendarioCuencaMap.get(year);
                    break;
                default:
                    break;
            }
        }
        return resultList;
    }

    public List<CaTiposJornadas> findWorkdayTypesByIdOfficeAndYear(Integer idOficina, Integer year) {
        List<CaTiposJornadas> resultList = new ArrayList<>();

        if(idOficina != null && year != null) {
            switch (idOficina) {
                case ID_OFICINA_MADRID:
                    resultList = tiposJornadaMadridMap.get(year);
                    break;
                case ID_OFICINA_CUENCA:
                    resultList = tiposJornadaCuencaMap.get(year);
                    break;
                default:
                    break;
            }
        }
        return resultList;
    }

    public CaCalendariosVacaciones findVacationCalendarByYear(Integer year) {
        return year != null ? calendarioVacacionesMap.get(year) : null;
    }

    @Override
    public void reconfigure() {
        log.info("Reconfiguration event for {}", CalendarioOnStartUpCache.class.getSimpleName());
        initMaps();
    }

    @Override
    public String getObserverName() {
        return getClass().getSimpleName();
    }

    @Override
    public int getObserverOrder() {
        return 0;
    }
}

