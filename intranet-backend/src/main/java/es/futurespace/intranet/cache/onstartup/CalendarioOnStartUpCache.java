package es.futurespace.intranet.cache.onstartup;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.CacheObservable;
import es.futurespace.intranet.cache.ObserverInterface;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.entity.mantenimiento.calendario.CtTiposDia;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.CalendarioVacacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.TipoDiaRepository;
import es.futurespace.intranet.repository.mantenimiento.calendario.TiposJornadasRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class CalendarioOnStartUpCache implements ObserverInterface {
    //la referencia a este objeto se utiliza para el control de acceso a esta clase entre varios hilos distintos
    private static final Object lock = new Object();

    private static final Logger log = FsLogManager.getLogger(CalendarioOnStartUpCache.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    private static final int ID_OFICINA_MADRID = 1;
    private static final int ID_OFICINA_CUENCA = 2;
    private static final String NOMBRE_JORNADA_NORMAL = "Jornada Normal";

    //instancia única de la clase
    private static CalendarioOnStartUpCache instance = null;

    private final CalendarioRepository calendarioRepository = ApplicationContextHolder.getContext().getBean(CalendarioRepository.class);
    private final TiposJornadasRepository tiposJornadasRepository = ApplicationContextHolder.getContext().getBean(TiposJornadasRepository.class);
    private final CalendarioVacacionesRepository vacacionesDatosGeneralesRepository = ApplicationContextHolder.getContext().getBean(CalendarioVacacionesRepository.class);
    private final TipoDiaRepository tipoDiaRepository = ApplicationContextHolder.getContext().getBean(TipoDiaRepository.class);

    //estructuras donde se almacenarán los datos cacheados
    //NOTA: varía según los requisitos de cada caché

    private HashMap<Integer, List<CaCalendarios>> calendarioMadridMap; //Calendario de Madrid mapeado por años
    private HashMap<Integer, List<CaCalendarios>> calendarioCuencaMap; //Calendario de Cuenca mapeado por años

    private HashMap<Integer, List<CaTiposJornadas>> tiposJornadaMadridMap; //Tipos de jornada de Madrid mapeado por años
    private HashMap<Integer, List<CaTiposJornadas>> tiposJornadaCuencaMap; //Tipos de jornada de Cuenca mapeado por años

    private HashMap<Integer, CaCalendariosVacaciones> calendarioVacacionesMap; //Fecha de caducidad y dias de vacaciones de Madrid mapeado por años

    private List<CtTiposDia> tiposDiaList; // Lista con los tipos de dia del calendario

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
     *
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

    private HashMap<Integer, List<CaCalendarios>> getCalendarMap(int idOficina) {
        HashMap<Integer, List<CaCalendarios>> map = new HashMap<>();
        List<CaCalendarios> calendarioPeriodoList;

        for (int year = 2018; year <= LocalDate.now().plusYears(1).getYear(); year++) {
            calendarioPeriodoList = calendarioRepository.findByIdOfficeAndYear(idOficina, year);
            map.put(year, calendarioPeriodoList);
        }

        return map;
    }

    private HashMap<Integer, List<CaTiposJornadas>> getWorkdayTypesMap(int idOficina) {
        HashMap<Integer, List<CaTiposJornadas>> map = new HashMap<>();
        List<CaTiposJornadas> tiposJornadaList;

        for (int year = 2018; year <= LocalDate.now().plusYears(1).getYear(); year++) {
            tiposJornadaList = tiposJornadasRepository.findByIdOfficeAndYear(idOficina, year);
            map.put(year, tiposJornadaList);
        }

        return map;
    }

    private HashMap<Integer, CaCalendariosVacaciones> getVacationCalendarMap() {
        HashMap<Integer, CaCalendariosVacaciones> map = new HashMap<>();
        List<CaCalendariosVacaciones> datosVacacionesList = vacacionesDatosGeneralesRepository.findAll();

        for (CaCalendariosVacaciones datosVacaciones : datosVacacionesList) {
            map.put(datosVacaciones.getPeriodoAplicacion(), datosVacaciones);
        }

        return map;
    }

    private synchronized void initMaps() {
        log.info("initMaps()");
        long startTime = System.currentTimeMillis();

        //se crean estructuras auxiliares que llevarán los nuevos datos
        HashMap<Integer, List<CaCalendarios>> calendarioMadridMapAux = getCalendarMap(ID_OFICINA_MADRID);
        HashMap<Integer, List<CaCalendarios>> calendarioCuencaMapAux = getCalendarMap(ID_OFICINA_CUENCA);

        HashMap<Integer, List<CaTiposJornadas>> tiposJornadaMadridMapAux = getWorkdayTypesMap(ID_OFICINA_MADRID);
        HashMap<Integer, List<CaTiposJornadas>> tiposJornadaCuencaMapAux = getWorkdayTypesMap(ID_OFICINA_CUENCA);

        HashMap<Integer, CaCalendariosVacaciones> datosVacacionesMapAux = getVacationCalendarMap();

        List<CtTiposDia> tiposDiasListAux = tipoDiaRepository.findAll();

        synchronized (lock) {
            calendarioMadridMap = calendarioMadridMapAux;
            calendarioCuencaMap = calendarioCuencaMapAux;

            tiposJornadaMadridMap = tiposJornadaMadridMapAux;
            tiposJornadaCuencaMap = tiposJornadaCuencaMapAux;

            calendarioVacacionesMap = datosVacacionesMapAux;

            tiposDiaList = tiposDiasListAux;
        }

        long endTime = System.currentTimeMillis();
        log.info("initMaps PcmNenPrTCampaignData - time {}", endTime - startTime);
    }


    /**
     * Devuelve la lista de objetos de calendario correspondientes a la oficina y el año especificados
     *
     * @param idOficina identificador de la oficina
     * @param year      año del calendario
     * @return List<CaCalendarios> lista con los elementos de calendario
     */
    public List<CaCalendarios> findCalendarByOfficeAndYear(Integer idOficina, Integer year) {
        List<CaCalendarios> resultList = null;

        if (idOficina != null && year != null) {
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
        return Optional.ofNullable(resultList).orElse(new ArrayList<>());
    }

    /**
     * Devuelve la lista de tipos de jornada correspondientes a la oficina y el año especificados
     *
     * @param idOficina identificador de la oficina
     * @param year      año del calendario
     * @return List<CaTiposJornadas> lista con los objetos de tipo jornada
     */
    public List<CaTiposJornadas> findWorkdayTypesByIdOfficeAndYear(Integer idOficina, Integer year) {
        List<CaTiposJornadas> resultList = null;

        if (idOficina != null && year != null) {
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
        return Optional.ofNullable(resultList).orElse(new ArrayList<>());
    }

    /**
     * Devuelve el tipo de jornada correspondientes a la oficina, el año y el nombre especificado
     *
     * @param idOficina     identificador de la oficina
     * @param year          año del calendario
     * @param nombreJornada nombre del tipo de jornada
     * @return CaTiposJornadas o null si no se encuentra
     */
    public CaTiposJornadas findWorkdayTypeByIdOfficeYearAndName(Integer idOficina, Integer year, String nombreJornada) {
        List<CaTiposJornadas> auxList = findWorkdayTypesByIdOfficeAndYear(idOficina, year);
        CaTiposJornadas jornadaAux = null;
        boolean find = false;
        for (int i = 0; i < auxList.size() && !find; i++) {
            jornadaAux = auxList.get(i);
            if (jornadaAux.getNombre().equals(nombreJornada)) {
                find = true;
            }
        }
        return find ? jornadaAux : null;
    }

    /**
     * Devuelve el tipo de jornada correspondiente a la oficina y la fecha concreta
     * En caso de que no exista jornada especial para esa fecha, se devolverá la jornada normal de ese año
     * pero si todavia no se ha generado un registro de jornada normal para ese año entonces devuelve null
     *
     * @param idOficina identificador de la oficina
     * @param date      fecha concreta para buscar la jornada de ese dia
     * @return CaTiposJornadas o null si no se encuentra
     */
    public CaTiposJornadas findWorkdayTypeOfDate(Integer idOficina, java.sql.Date date) {
        List<CaCalendarios> calendariosList = findCalendarByOfficeAndYear(idOficina, date.toLocalDate().getYear());

        CaTiposJornadas jornadaAux = null;
        CaCalendarios calendarioAux;
        boolean find = false;
        // Buscamos primero si esa fecha tiene alguna jornada especial
        for (int i = 0; i < calendariosList.size() && !find; i++) {
            calendarioAux = calendariosList.get(i);
            if (calendarioAux.getFechaCalendario().toLocalDate().isEqual(date.toLocalDate())) {
                find = true;
                jornadaAux = calendarioAux.getTipoJornada();
            }
        }
        // Si no hay jornada especial para esa fecha, entonces sera Jornada Normal
        // Siempre que el registro de jornada normal para ese año este creado
        if (!find || jornadaAux == null) {
            jornadaAux = findWorkdayTypeByIdOfficeYearAndName(idOficina, date.toLocalDate().getYear(), NOMBRE_JORNADA_NORMAL);
        }
        return jornadaAux;
    }

    /**
     * Devuelve los datos de vacaciones del calendario correspondientes al año especificado
     *
     * @param year Año del que se quiere consultar los datos de vacaciones del calendario
     * @return CaCalendariosVacaciones o null si no existe calendario vacaciones para ese año
     */
    public CaCalendariosVacaciones findVacationCalendarByYear(Integer year) {
        return year != null ? calendarioVacacionesMap.get(year) : null;
    }

    /**
     * Devuelve el tipo de dia correspondiente con el nombre de entrada
     *
     * @param nombre nombre del tipo de dia a buscar
     * @return CtTiposDia o null si no existe el tipo dia con el nombre especificado
     */
    public CtTiposDia findDayTypeByName(String nombre) {
        CtTiposDia result = null;
        if (nombre != null) {
            for (int i = 0; i < tiposDiaList.size() && result == null; i++) {
                if (tiposDiaList.get(i).getNombre().equals(nombre)) {
                    result = tiposDiaList.get(i);
                }
            }
        }
        return result;
    }

    /**
     * Devuelve el objeto de calendario correspondiente a la oficina y una fecha especifica
     *
     * @param idOficina       identificador de la oficina
     * @param fechaCalendario fecha concreta del calendario
     * @return CaCalendarios o null si no se encuentra el objeto calendario
     */
    public CaCalendarios findCalendarByOfficeAndDate(Integer idOficina, Date fechaCalendario) {
        List<CaCalendarios> calendariosList = findCalendarByOfficeAndYear(idOficina, fechaCalendario.toLocalDate().getYear());
        CaCalendarios result = null;
        for (int i = 0; i < calendariosList.size() && result == null; i++) {
            if (calendariosList.get(i).getFechaCalendario().toLocalDate().isEqual(fechaCalendario.toLocalDate())) {
                result = calendariosList.get(i);
            }
        }

        return result;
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

