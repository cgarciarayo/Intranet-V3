package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.IaPeriodoImputacionesRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.PeriodosVacacionesRepository;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioServiceImpl;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.EmpleadoConstants;
import es.futurespace.intranet.utils.constants.IasConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.ia.ImputacionesUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.util.Pair;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.OUT_OF_TIME_VALIDATION;

@Service
@Log4j2
public class IaPeriodoImputacionesServiceImpl implements IaPeriodoImputacionesService {

    private final IaPeriodoImputacionesRepository iaPeriodoImputacionesRepository;

    private final PeriodoImputacionesRepository periodoImputacionesRepository;

    private final EmpleadosRepository empleadosRepository;

    private final IaImputacionesHorasRepository imputacionesHorasRepository;

    private final IaImputacionesProyectosRepository imputacionesProyectosRepository;

    private final ProyectoRepository proyectosRepository;

    private final PeriodosVacacionesRepository periodosVacacionesRepository;

    private final CalendarioServiceImpl calendarioService;



    public IaPeriodoImputacionesServiceImpl(IaPeriodoImputacionesRepository iaPeriodoImputacionesRepository,
                                            PeriodoImputacionesRepository periodoImputacionesRepository, EmpleadosRepository empleadosRepository,
                                            IaImputacionesHorasRepository imputacionesHorasRepository, IaImputacionesProyectosRepository imputacionesProyectosRepository,
                                            ProyectoRepository proyectosRepository, PeriodosVacacionesRepository periodosVacacionesRepository, CalendarioServiceImpl calendarioService) {
        this.iaPeriodoImputacionesRepository = iaPeriodoImputacionesRepository;
        this.periodoImputacionesRepository = periodoImputacionesRepository;
        this.empleadosRepository = empleadosRepository;
        this.imputacionesHorasRepository = imputacionesHorasRepository;
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
        this.proyectosRepository = proyectosRepository;
        this.periodosVacacionesRepository = periodosVacacionesRepository;
        this.calendarioService = calendarioService;
    }


    private List<IaPeriodoImputaciones> ias;

    @Override
    public List<IAsPasadasDTO> getData(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> estadosIAs) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            List<IAsPasadasDTO> list;

            if (estadosIAs.isEmpty()) {
                ias = iaPeriodoImputacionesRepository.obtenerImputacionesPorRangoFechas(idCiaEmpleado, fechaInicio, fechaFin);
                list = this.builderIAPasadaDTO(ias);
            } else {
                ias = iaPeriodoImputacionesRepository.obtenerImputacionesPorRangoFechasEstado(idCiaEmpleado, fechaInicio, fechaFin, estadosIAs);
                list = this.builderIAPasadaDTO(ias);
            }

            return list;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<IaPeriodoImputaciones> getAll() {
        return iaPeriodoImputacionesRepository.findAll();
    }

    @Override
    public List<IaPeriodoImputaciones> getDataWithOutDates(Integer idCiaEmpleado, List<Integer> estadosIAs) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            if (estadosIAs.isEmpty()) {
                ias = iaPeriodoImputacionesRepository.obtenerImputacionesEmpleado(idCiaEmpleado);
            } else {
                ias = iaPeriodoImputacionesRepository.obtenerImputacionesPorIdEstado(idCiaEmpleado, estadosIAs);
            }

            return ias;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<ImputacionesProyectoDTO> getIaAdmin(Date fechaInicio, Date fechaFin, List<Integer> idEstadoImputacion) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            if (idEstadoImputacion == null || idEstadoImputacion.get(0) == 7) {
                ias = periodoImputacionesRepository.getAllIaPeriodoImputacionesFromAdmin(fechaInicio, fechaFin);
            } else {
                ias = periodoImputacionesRepository.getAllIaPeriodoImputacionesEstadosFromAdmin(fechaInicio, fechaFin, idEstadoImputacion.get(0));
            }

            //Lista sobre la que se iran añadiendo los objetos del DTO que se retornará
            List<ImputacionesProyectoDTO> imputacionesSemanalesDTOList = new ArrayList<>();

            //Bucle para recorrer la lista obtenida de IA periodo imputaciones
            ImputacionesProyectoDTO imputacionesProyectoDTO = null;
            for (IaPeriodoImputaciones ia : ias) {
                //Cada vez que se reproduzca el bucle crearé objetos discretos para ir añadiendo datos a las listas
                imputacionesProyectoDTO = new ImputacionesProyectoDTO();
                Optional<EmEmpleados> empleadoOp=empleadosRepository.getActiveEmployee(ia.getIdCiaEmpleado());
                if(empleadoOp.isEmpty()) {
                    continue;
                }
                EmEmpleados empleado = empleadoOp.get();
                if (ia.getIdEstadoImputacion() == null) {
                    imputacionesProyectoDTO.setIdEstadoImputacion(6);
                } else {
                    imputacionesProyectoDTO.setIdEstadoImputacion(ia.getIdEstadoImputacion());
                }

                //Objeto EmpleadoDTO que generar a raíz de un empleado, para insertarlo en ImputacionPryectosDTO
                EmpleadosIaDTO empleadosIaDTO = new EmpleadosIaDTO();
                empleadosIaDTO.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
                empleadosIaDTO.setNombre(empleado.getNombre());
                empleadosIaDTO.setPrimerApellido(empleado.getPrimerApellido());
                empleadosIaDTO.setSegundoApellido(empleado.getSegundoApellido());

                List<IaImputacionesProyectos> imputacionesProyectos = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(ia.getIdPeriodoImputacion());
                List<Float> arrayList = new ArrayList<>();

                for (IaImputacionesProyectos imputacionesProyecto : imputacionesProyectos) {
                        List<Float> horasProyecto = imputacionesHorasRepository.obtenerNumeroHorasImputadasPorFechaImputacionProyecto(fechaInicio, fechaFin, imputacionesProyecto.getIdImputacionProyecto());
                        arrayList.addAll(horasProyecto);
                }

                List<Pair<Float, Integer>> horasImputadas = new ArrayList<>();

                for (Float ih : arrayList) {
                    horasImputadas.add(Pair.of(ih, 0));
                }
                empleadosIaDTO.setHorasImputadas(horasImputadas);
                imputacionesProyectoDTO.setEmpleados(empleadosIaDTO);

                imputacionesSemanalesDTOList.add(imputacionesProyectoDTO);
            }

            return imputacionesSemanalesDTOList;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Devuelve las imputaciones de los empleados pendientes de validar del pasado al proyecto 0 al mánager
     *
     * @return ias, lista de imputaciones de actividad de los empleados
     * @throws IntranetException cuando el que realiza la consulta no tiene permisos de manager
     */

    @Override
    public Map<String, Map<String, Map<String, List<List<ValidacionIAsHorasDTO>>>>> getImputacionesPendientesValidar(String vistaOrigen) throws IntranetException {
        List<Integer> idPeriodosImputaciones;
        List<Integer> idImputacionesProyectos = new ArrayList<>();

        List<Integer> idEmpleados = new ArrayList<>();
        List<Integer> idProyectos = new ArrayList<>();

        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, -7);
        java.util.Date lastWeek = c.getTime();
        java.sql.Date sqlLastWeekDate = new java.sql.Date(lastWeek.getTime());

        LocalDate fechaMesAnterior = LocalDate.now();
        fechaMesAnterior = fechaMesAnterior.minusDays(fechaMesAnterior.getDayOfWeek().getValue()-1L); // Obtener el lunes de la semana actual
        fechaMesAnterior = fechaMesAnterior.minusDays(28L); //Fecha del lunes de hace 4 semanas

        java.sql.Date fechaInicioPeriodoImputacion = Date.valueOf(fechaMesAnterior);

        switch (vistaOrigen) {
            case IasConstants.MANAGER_VIEW:
                //Empleados de los que se es manager
                idEmpleados = empleadosRepository.getEmployeeIdCiaByIdCiaManager(SecurityUtils.getCurrentUser().getUid());

                idProyectos = Collections.singletonList(0);

                //Obtengo los id's de los periodos de imputación desde una semana atrás, en estado pendiente, al proy 0, de la lista de empleados de los que soy manager
                idPeriodosImputaciones = periodoImputacionesRepository.getIdPeriodoImputacionesModificadas(fechaInicioPeriodoImputacion,sqlLastWeekDate, Arrays.asList(0), idEmpleados);

                //Obtengo los id's de las imputaciones al proyecto 0 de los periodos anteriores
                idImputacionesProyectos = imputacionesProyectosRepository.getImputacionProyectosByIdProyectosPendientesCompletasYModificadas(idPeriodosImputaciones, Arrays.asList(0));
                break;
            case IasConstants.VALIDADOR_VIEW:
                //Empleados de los que se es
                idEmpleados = empleadosRepository.getIdCiaEmpleadosListByIdCiaValidador(SecurityUtils.getCurrentUser().getUid());

                idProyectos = proyectosRepository.findIdProyectosByValidator(SecurityUtils.getCurrentUser().getUid());

                idPeriodosImputaciones = periodoImputacionesRepository.getIdPeriodoImputacionesModificadas(fechaInicioPeriodoImputacion,sqlLastWeekDate, idProyectos, idEmpleados);

                //Obtengo los id's de las imputaciones al proyecto 0 de los periodos anteriores
                idImputacionesProyectos = imputacionesProyectosRepository.getImputacionProyectosByIdProyectosPendientesCompletasYModificadas(idPeriodosImputaciones, idProyectos);
                break;
            case IasConstants.RT_VIEW:
                //Empleados de los que se es RT
                idEmpleados = empleadosRepository.getIdCiaEmpleadosListByIdCiaRT(SecurityUtils.getCurrentUser().getUid());

                idProyectos = proyectosRepository.findIdsProyectoByRT(SecurityUtils.getCurrentUser().getUid());

                idPeriodosImputaciones = periodoImputacionesRepository.getIdPeriodoImputacionesModificadas(fechaInicioPeriodoImputacion,sqlLastWeekDate, idProyectos, idEmpleados);

                //Obtengo los id's de las imputaciones al proyecto 0 de los periodos anteriores
                idImputacionesProyectos = imputacionesProyectosRepository.getImputacionProyectosByIdProyectosPendientesCompletasYModificadas(idPeriodosImputaciones, idProyectos);
                break;
        }

        //Mapa cuyo string hará referencia al periodo de imputación junto con la lista que contendrá la imputación de cada dia
        Map<String, List<List<ValidacionIAsHorasDTO>>> mapIdEmpleadoImputaciones;
        //Mapa que relacionará el idCia del empelado con el mapa anterior
        Map<String, Map<String, List<List<ValidacionIAsHorasDTO>>>> mapIdEmpleadoPeriodo;
        //Mapa que relacionará al proyecto 0 con el mapa anterior
        Map<String, Map<String, Map<String, List<List<ValidacionIAsHorasDTO>>>>> result = new TreeMap<>();

        //Recorro los empleados a validar
        for (Integer idProyecto : idProyectos) {

            mapIdEmpleadoPeriodo = new TreeMap<>();

            PrProyectos proyecto = proyectosRepository.findProyectoById(idProyecto);

            for (Integer idEmpleado : idEmpleados) {

                mapIdEmpleadoImputaciones = new TreeMap<>();

                //Accedo a las imputaciones del emplado al proyecto 0
                List<ValidacionIAsHorasDTO> iaHorasEmpleado = imputacionesHorasRepository.obtenerIasEmpleadosPorIdImputacionProyectoIdProyecto(idEmpleado, idImputacionesProyectos, idProyecto);

                /*
                TODO - Arrojar excepción en caso de que al lista de iaHorasEmpleado tenga menos de 7 elementos, eso querrá decir
                que hay inconsistencia en BBDD en las imputaciones de la semana, y que se han creado menos de 7 registros para la semana.
                 */

                EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(idEmpleado).get();

                //En el caso de que existan imputaciones..
                if (!iaHorasEmpleado.isEmpty()) {
                    String actividad=null;
                    String periodoImputacionProyecto = null;
                    //Objeto de tipo Set para que no se seteen elementos repetidos
                    Set<Integer> idImputacionesProyecto = new TreeSet<>();

                    //Lista con los ids de las imputaciones al proyecto 0 del empleado seleccionado
                    for (ValidacionIAsHorasDTO validacionHoras : iaHorasEmpleado) {
                        idImputacionesProyecto.add(validacionHoras.getIdImputacionProyecto());
                    }

                    //Recorro la lista de ids seleccionados anteriormente
                    for (Integer i : idImputacionesProyecto) {

                        List<ValidacionIAsHorasDTO> validacionHorasPeriodo = new ArrayList<>();
                        //Dentro de cada iteracción de ids recorro la lista de validacion de horas
                        List<List<ValidacionIAsHorasDTO>> imputacionesProyecto = new ArrayList<>();

                        //Iterador que usaré para comprobar si el empleado ha imputado a dicho proyecto
                        Iterator<ValidacionIAsHorasDTO> iterator = iaHorasEmpleado.iterator();
                        while (iterator.hasNext()) {

                            ValidacionIAsHorasDTO validacionHoras = iterator.next();

                            //En el caso de que se cumple seteo todos los paráetros que necesito
                            if (Objects.equals(validacionHoras.getIdImputacionProyecto(), i)) {

                                ValidacionIAsProyectosDTO validacionProyecto = imputacionesProyectosRepository.getIaProjectByIdImputacionProyecto(validacionHoras.getIdImputacionProyecto());
                                ValidacionIAsPeriodosDTO validacionPeriodo = periodoImputacionesRepository.getIaPeriodByIdPeriodoImputacion(validacionProyecto.getIdPeriodoImputacion());
                                validacionProyecto.setPeriodoImputacion(validacionPeriodo);
                                validacionHoras.setImputacionProyecto(validacionProyecto);

                                //Periodo
                                periodoImputacionProyecto = validacionHoras.getImputacionProyecto().getPeriodoImputacion().getFechaInicio().toString() + ' '
                                        + validacionHoras.getImputacionProyecto().getPeriodoImputacion().getFechaFin().toString();
                                validacionHorasPeriodo.add(validacionHoras);
                                actividad = validacionProyecto.getIdTipoActividad() + "-" + validacionProyecto.getTipoActividad().getNombre();
                                //Borramos el elemento seleccionado para que el iterador no vuelva a iterar sobre él
                                iterator.remove();
                            }
                        }
                        //Put al mapa
                        addToMapList(mapIdEmpleadoImputaciones, periodoImputacionProyecto, validacionHorasPeriodo);
                        //mapIdEmpleadoImputaciones.put(periodoImputacionProyecto+"/" + actividad, validacionHorasPeriodo);
                    }
                    //Put al mapa
                    mapIdEmpleadoPeriodo.put(
                            idEmpleado.toString() + " - " + empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido(),
                            mapIdEmpleadoImputaciones);
                }
            }
            //Put al mapa
            if(mapIdEmpleadoPeriodo.size() != 0){
                result.put(idProyecto.toString() + " - " + proyecto.getNombre() , mapIdEmpleadoPeriodo);
            }
        }
        return result;
    }

    public static void addToMapList(Map<String, List<List<ValidacionIAsHorasDTO>>> map, String key, List<ValidacionIAsHorasDTO> valueToAdd) {
        if (map.containsKey(key)) {
            List<List<ValidacionIAsHorasDTO>> list = map.get(key);
            list.add(valueToAdd);
        } else {
            List<List<ValidacionIAsHorasDTO>> list = new ArrayList<>();
            list.add(valueToAdd);
            map.put(key, list);
        }
    }

    /**
     * Revisa el periodo de fechas en busca de imputaciones con los estados de imputacion indicados, solo devuelve las
     * fechas de los periodos en los que se han encontrado registros
     * @param fechaInicio fecha inicio del filtro de búsqueda
     * @param fechaFin fecha fin del filtro de búsqueda
     * @param estadosImputacion estados de imputacion a buscar
     * @param vistaOrigen indicador de la pagina desde la que se esta haciendo la solicitud
     * @return lista de pares fechaInicio fechaFin
     */
    public List<List<Date>> getPeriodosWithImputaciones(Date fechaInicio, Date fechaFin, List<Integer> estadosImputacion, String vistaOrigen) throws IntranetException{

        List<String> nombreRoles = SecurityUtils.getCurrentUser().getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        List<Integer> idProyectos = new ArrayList<>();

        if (nombreRoles.contains(EmpleadoConstants.ROLE_JEFE_PROYECTO) && vistaOrigen.equals(IasConstants.RT_VIEW)) {
            idProyectos = proyectosRepository.findIdsProyectoByRT(SecurityUtils.getCurrentUser().getUid());
        }
        else if (nombreRoles.contains((IasConstants.ROLE_VALIDADOR)) && vistaOrigen.equals(IasConstants.VALIDADOR_VIEW)) {
            idProyectos = proyectosRepository.findIdsProyectosByValidator(SecurityUtils.getCurrentUser().getUid());
        }
        else if (nombreRoles.contains(IasConstants.ROLE_MANAGER) && (vistaOrigen.equals(IasConstants.MANAGER_VIEW))){
            idProyectos.add(0);
        }

        /* Se añade una query para que traiga las fechas de los periodos a imputar en el proyecto 0 de los empleados que
        que están asignados al manager que realiza la validación */
        if(nombreRoles.contains(IasConstants.ROLE_MANAGER) && (vistaOrigen.equals(IasConstants.MANAGER_VIEW))){
            //Crear un lista con los ids de los empleado
            List<EmEmpleados> listaEmpleadosPorManager = empleadosRepository.findEmpleadosByIdCiaManager(SecurityUtils.getCurrentUser().getUid());
            List<Integer> listaIdCiaEmpleados = new ArrayList<>();

            //Se guardan los ids de los empleados en listaIdCiaEmpleados
            for(EmEmpleados empleados: listaEmpleadosPorManager){
                listaIdCiaEmpleados.add(empleados.getIdCiaEmpleado());
            }

            return periodoImputacionesRepository.findPeriodosImputacionByFechaAndEstadoAndProyectoByEmpleadosList(fechaInicio, fechaFin, estadosImputacion, idProyectos, listaIdCiaEmpleados);

        } else {
            return periodoImputacionesRepository.findPeriodosImputacionByFechaAndEstadoAndProyecto(fechaInicio, fechaFin, estadosImputacion, idProyectos);

        }

    }

    /**
     * Devuelve las imputaciones de los empleados pendientes de validar para un periodo concreto
     *
     * @param fechaInicio fecha de inicio de la consulta
     * @param fechaFin    fecha de fin de la consulta
     * @return ias, lista de imputaciones de actividad de los empleados
     * @throws IntranetException cuando el que realiza la consulta no tiene permisos de manager
     */
    @Override
    public Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> getImputacionesByPeriodAndState(Date fechaInicio, Date fechaFin, Integer idEstadoImputacion, String vistaOrigen)
            throws IntranetException {
        List<String> nombreRoles = SecurityUtils.getCurrentUser().getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        List<Integer> idProyectos = new ArrayList<>();
        List<Integer> idImputacionesProyectos = new ArrayList<>();
        Date newFechaInicio = null;
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<Integer> idPeriodosImputacionesManager = new ArrayList<>();
        List<Integer> idPeriodosImputacionesManagerFreeDays = new ArrayList<>();
        int validDay;

        if (nombreRoles.contains(EmpleadoConstants.ROLE_JEFE_PROYECTO) && vistaOrigen.equals(IasConstants.RT_VIEW)) {
            idProyectos = proyectosRepository.findIdsProyectoByRT(SecurityUtils.getCurrentUser().getUid());
        }

        if (nombreRoles.contains((IasConstants.ROLE_VALIDADOR)) && vistaOrigen.equals(IasConstants.VALIDADOR_VIEW)) {
            idProyectos = proyectosRepository.findIdsProyectosByValidator(SecurityUtils.getCurrentUser().getUid());
        }

        if ((nombreRoles.contains(EmpleadoConstants.ROLE_JEFE_PROYECTO) && vistaOrigen.equals(IasConstants.RT_VIEW)) ||
                (nombreRoles.contains((IasConstants.ROLE_VALIDADOR)) && vistaOrigen.equals(IasConstants.VALIDADOR_VIEW))) {
            //      Definir constantes para los estados de las imputaciones
            List<Integer> idPeriodosImputaciones = periodoImputacionesRepository.getIdPeriodoImputacionByDatesAndState(fechaInicio, fechaFin, idEstadoImputacion, idProyectos);
            List<Integer> idImputacionesProyectosPLValidador = imputacionesProyectosRepository.getIdImputacionProyectoByProyectosAndIdImputacion(idPeriodosImputaciones, idProyectos, idEstadoImputacion);
            idImputacionesProyectos.addAll(idImputacionesProyectosPLValidador);
        }

//      Si el empleado tiene rol de manager busco tambien las imputaciones al proyecto 0 de los empleados de los que es manager
        if (nombreRoles.contains(IasConstants.ROLE_MANAGER) && (vistaOrigen.equals(IasConstants.MANAGER_VIEW))) {

            Date nowDate = new Date(System.currentTimeMillis());

            //Esta funcion devolverá un número del 1 al 7 siendo 1 Domingo y 7 Sábado
            //Nosotros queremos saber si el rango está entre el 2 (Lunes) y 5 (Jueves)
            validDay = getDayNumberOld(nowDate);

            List<Integer> idEmpleadosManager = empleadosRepository.getEmployeeIdCiaByIdCiaManager(SecurityUtils.getCurrentUser().getUid());

            /**
             * new Fecha Inicio guardará la fecha inicio nueva de las imputaciones en caso de que existan días festivos, vacaciones o días future.
             * Esto lo que busca es actualizar la fecha de inicio en caso de que si haya habido días festivos y por tanto permita
             *llevar al front las ias que estan permitidas validar
             */
            newFechaInicio = getFechaInicioByLastHolidaysOrFreeDays(fechaInicio, fechaFin);

            try {
                //Revisar si en el periodo de imputación el mánager ha tenido vacaciones o ha habido dias festivos o future
                if (newFechaInicio != null) {
                    idPeriodosImputacionesManagerFreeDays = periodoImputacionesRepository.getIdPeriodoImputacionByFIniAndStateAndEmpleado(newFechaInicio, idEstadoImputacion, 0, idEmpleadosManager);
                } else {
                    if (validDay > 5 || validDay < 2) {
                        //Fuera de periodo de validación
                        log.error(LogConstants.LOG_ERROR_IA_PERIOD_END,userLoggedIn);
                        throw new IntranetException(OUT_OF_TIME_VALIDATION);
                    } else {
                        log.error(LogConstants.LOG_ERROR_IA_VALIDACION,userLoggedIn);
                    }
                }
            } catch (Exception e) {
                log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
                throw e;
            }

            List<Integer> idPeriodosImputacionesManagerLastWeek = periodoImputacionesRepository.getIdPeriodoImputacionByDatesAndStateAndEmpleado(fechaInicio, fechaFin, idEstadoImputacion, 0, idEmpleadosManager);
            idPeriodosImputacionesManager.addAll(idPeriodosImputacionesManagerLastWeek);
            if (!idPeriodosImputacionesManagerFreeDays.isEmpty()) {
                idPeriodosImputacionesManager.addAll(idPeriodosImputacionesManagerFreeDays);
            }
            List<Integer> idImputacionesProyectosManager = imputacionesProyectosRepository.getIdImputacionProyectoByProyectosAndIdImputacion(idPeriodosImputacionesManager, Collections.singletonList(0), idEstadoImputacion);
            idImputacionesProyectos.addAll(idImputacionesProyectosManager);
            idProyectos.add(0);

        }

        Map<Integer, List<ValidacionIAsHorasDTO>> mapIdEmpleadoImputaciones;
        Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> result = new TreeMap<>();

//      Selecciono los proyectos de los que soy RT y que aparecen en el periodo de imputación

        List<Integer> idProyectosPeriodo = imputacionesProyectosRepository.getIdProyectosImputadosByIdProyecto(idProyectos, idImputacionesProyectos);

        for (Integer idProyecto : idProyectosPeriodo) {
            mapIdEmpleadoImputaciones = new TreeMap<>();
            List<Integer> idEmpleadosProyecto = imputacionesHorasRepository.obtenerEmpleadosPorIdProyectoImputacionProyecto(idProyecto, idImputacionesProyectos);

            for (Integer idEmpleado : idEmpleadosProyecto) {

                List<ValidacionIAsHorasDTO> iaHorasEmpleado = getIaHorasImputadasList(idEmpleado, idImputacionesProyectos, idProyecto,fechaInicio.toLocalDate(),fechaFin.toLocalDate());

                for (ValidacionIAsHorasDTO validacionHoras : iaHorasEmpleado) {

                    ValidacionIAsProyectosDTO validacionProyecto = imputacionesProyectosRepository.getIaProjectByIdImputacionProyecto(validacionHoras.getIdImputacionProyecto());
                    ValidacionIAsPeriodosDTO validacionPeriodo = periodoImputacionesRepository.getIaPeriodByIdPeriodoImputacion(validacionProyecto.getIdPeriodoImputacion());

                    validacionProyecto.setPeriodoImputacion(validacionPeriodo);

                    validacionHoras.setImputacionProyecto(validacionProyecto);
                }

                mapIdEmpleadoImputaciones.put(idEmpleado, iaHorasEmpleado);
            }
            result.put(idProyecto, mapIdEmpleadoImputaciones);
        }
        return result;
    }

    private List<ValidacionIAsHorasDTO> getIaHorasImputadasList(Integer idEmpleado, List<Integer> idImputacionesProyectos, Integer idProyecto, LocalDate fechaInicio, LocalDate fechaFin){

        List<LocalDate> rangoDias = Stream.iterate(fechaInicio, date -> date.plusDays(1)).limit(ChronoUnit.DAYS.between(fechaInicio, fechaFin)+1).collect(Collectors.toList());

        List<ValidacionIAsHorasDTO> iAsHorasDTOList = new ArrayList<>();

        for(Integer imputacionProyecto : idImputacionesProyectos){
            List<Integer> busquedaImputacionesProyecto = new ArrayList<>();
            busquedaImputacionesProyecto.add(imputacionProyecto);
            List<ValidacionIAsHorasDTO> iaHorasEmpleado = imputacionesHorasRepository.obtenerIasEmpleadosPorIdImputacionProyectoIdProyecto(idEmpleado, busquedaImputacionesProyecto, idProyecto);
            if(iaHorasEmpleado.isEmpty()){
                continue;
            }
            for (LocalDate dia: rangoDias){
                ValidacionIAsHorasDTO validacionIAsHorasDTO = iaHorasEmpleado.stream().filter(ia -> ia.getFechaImputacion().toLocalDate().equals(dia)).findFirst().orElse(null);

                if (validacionIAsHorasDTO == null){
                    validacionIAsHorasDTO = new ValidacionIAsHorasDTO(null, imputacionProyecto, Date.valueOf(dia),0F);
                }
                iAsHorasDTOList.add(validacionIAsHorasDTO);
            }

        }
        return iAsHorasDTOList;
    }

    /**
     * Método para saber que día de la semana es pasandole una fecha terminada
     *
     * @param date
     * @return
     */
    public static int getDayNumberOld(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.DAY_OF_WEEK);
    }

    /**
     * Método comprobador de si entre dos fechas ha habido días festivos o días future
     *
     * @param fechaInicio
     * @param fechaFin
     * @return
     */
    private AtomicInteger verifyIfLastPeriodThereWasFreeDays(Date fechaInicio, Date fechaFin) throws IntranetException {

        AtomicInteger contador = new AtomicInteger();
        List<CaCalendarios> calendariosList = new ArrayList<>();
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            calendariosList = calendarioService.getCalendarsByEmployeeAndDates(SecurityUtils.getCurrentUser().getUid(), fechaInicio, fechaFin);

            if (!calendariosList.isEmpty()) {
                calendariosList.forEach(item -> {
                    if (item.getTipoDia() != null) {
                        if (item.getTipoDia().getNombre().equals(Constants.NOMBRE_DIA_FUTURE) || item.getTipoDia().getNombre().equals(Constants.NOMBRE_DIA_FESTIVO)) {
                            contador.getAndIncrement();
                        } else {
                            log.error(LogConstants.LOG_ERROR_NOT_FESTIVE,userLoggedIn);
                        }
                    } else {
                        log.error(LogConstants.LOG_ERROR_NOT_EXIST,userLoggedIn);
                    }
                });
            } else {
                contador.set(0);
            }

        } catch (IntranetException e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new RuntimeException(e);
        }

        return contador;
    }

    /**
     * Método para meter la lógica necesaria para saber si entre el rango de fechas
     * el empleago loggeado ha estado de vacaciones o ha habido algún dia festivo
     *
     * @param fechaInicio
     * @param fechaFin
     * @return
     */
    private Date getFechaInicioByLastHolidaysOrFreeDays(Date fechaInicio, Date fechaFin) throws IntranetException {

        //Empleado logueado
        Integer idCiaEmpleado = SecurityUtils.getCurrentUser().getUid();

        //Variables
        java.util.Date oneMoreWeekAgo;
        AtomicInteger diasFestivos;

        //Calendario
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        java.util.Date result = cal.getTime();
        java.sql.Date monthAgo = new Date(result.getTime());

        Date today = new java.sql.Date(System.currentTimeMillis());
        cal.setTime(today);
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1;

        AtomicInteger contadorDias = new AtomicInteger(0);

        //Consulta a los periodos de vacaciones del último mes
        List<VcPeriodosVacaciones> periodosVacaciones =
                periodosVacacionesRepository.findPeriodosVacacionesByEmpleadoFrom(idCiaEmpleado, monthAgo, fechaFin, IasConstants.SOLICITUD_VACACIONES_VALIDADA);

        if (!periodosVacaciones.isEmpty()) {
            validateFechaInicioByLastHolidaysOrFreeDays(periodosVacaciones, fechaInicio, fechaFin, contadorDias);
        }

        //Una vez se tienen los días de vacaciones del periodo de validación se obtienen los días festivos o future
        diasFestivos = verifyIfLastPeriodThereWasFreeDays(fechaInicio, fechaFin);
        contadorDias.getAndAdd(diasFestivos.get());

        /*
        En el caso de que el día de la semana sea menor al número de días 'libres', se permitirá validar el periodo pasado
        TODO: En el caso de que se quiera hacer con más periodos de validación. Habrá que evaluar la semana anterior también
        y en el caso de las siguientes lineas compararlo con los días del mes.
         */
        if (dayOfWeek <= contadorDias.get()) {
            //Seteo de la fecha inicio
            cal.setTime(fechaInicio);

            //Resto una semana
            cal.add(Calendar.DAY_OF_YEAR, -7);

            //Creo la nueva fecha Inicio que retornará la funcion
            java.util.Date newFechaInicio = cal.getTime();
            oneMoreWeekAgo = new Date(newFechaInicio.getTime());
        } else {
            oneMoreWeekAgo = null;
        }

        return (Date) oneMoreWeekAgo;
    }

    private void validateFechaInicioByLastHolidaysOrFreeDays(List<VcPeriodosVacaciones> periodosVacaciones, Date fechaInicio, Date fechaFin,
                                                             AtomicInteger contadorDias) {
        periodosVacaciones.forEach(item -> {
            //Evaluaciones para la semana anterior
            //Caso en el que el usuario ha estado toda la semana de vacaciones
            if (((item.getFechaInicio().before(fechaInicio) || item.getFechaInicio().equals(fechaInicio)) &&
                    (item.getFechaFin().after(fechaFin) || item.getFechaFin().equals(fechaFin))) ||
                    //Caso en el que termina vacaciones en el periodo de imputacion
                    (item.getFechaInicio().before(fechaInicio) && item.getFechaFin().before(fechaFin)) ||
                    //Caso en el que empieza vacaciones durante el periodo de imputacion
                    (item.getFechaInicio().after(fechaInicio) && item.getFechaInicio().before(fechaFin)) ||
                    //Caso en el que empieza y termina vacaciones en el mismo periodo
                    (item.getFechaInicio().after(fechaInicio) && item.getFechaFin().before(fechaFin)) ||
                    //Caso en el que iniciase las vacaciones la semana del periodo
                    (item.getFechaInicio().equals(fechaInicio) && item.getFechaFin().before(fechaFin))
            ) {
                contadorDias.addAndGet(diffDays(item.getFechaInicio(), item.getFechaFin()) + 1);
            }
        });
    }
    /**
     * Función para calcular la diferencia de días entre dos fechas
     *
     * @param fechaInicio
     * @param fechaFin
     * @return
     */
    private int diffDays(Date fechaInicio, Date fechaFin) {
        long diffTime = fechaFin.getTime() - fechaInicio.getTime();
        return (int) TimeUnit.DAYS.convert(diffTime, TimeUnit.MILLISECONDS);
    }

    /**
     * Método para obtener las imputaciones a otros proyectos de una IA en la que se ha imputado al proyecto 0
     * para informar al Mánager de la distribución de las horas en la ia
     */
    public Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> getImputationOtherProjectsInfo(Date fechaInicio, Date fechaFin, String vistaOrigen)
            throws IntranetException {

        List<String> nombreRoles = SecurityUtils.getCurrentUser().getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());


        //Si el empleado tiene rol de manager busco tambien las imputaciones al proyecto 0 de los empleados de los que es manager
        if (nombreRoles.contains(IasConstants.ROLE_MANAGER) && vistaOrigen.equals(IasConstants.MANAGER_VIEW)) {

            //Obtengo los empleados de los que se es Manager
            List<Integer> idEmpleadosManager = empleadosRepository.getEmployeeIdCiaByIdCiaManager(SecurityUtils.getCurrentUser().getUid());

            //Obtengo los proyectos a los que estásn asociados los empleados de los que soy mánager

            //Obtengo los proyectos a los que han imputado los empleados de los que soy mánager
            List<Integer> idPeriodos = periodoImputacionesRepository.getImputationsOnDateRangeByIdCiaEmpleados(idEmpleadosManager, fechaInicio, fechaFin);
            List<Integer> idProyectos = imputacionesProyectosRepository.getIdProyectosByIdPeriodoImputacion(idPeriodos);

            List<Integer> idProyectosWithOut0 = new ArrayList<>();
            for (int i = 0; i < idProyectos.size(); i++) {
                if (idProyectos.get(i) != 0) {
                    idProyectosWithOut0.add(idProyectos.get(i));
                }
            }

            //idPeriodoImputacion
            //Obtengo los idPeriodoImputaciones de los empleados de los que se es mánager y que hayan imputado al proyecto 0
            List<Integer> idEstados = new ArrayList<>();
            idEstados.add(2);
            idEstados.add(5);
            List<Integer> idPeriodosImputacionesManager = periodoImputacionesRepository.getIdPeriodoImputacionByDatesAndStatesAndEmpleado(fechaInicio, fechaFin, idEstados, 0, idEmpleadosManager);

            //idImputacionProyectos
            //Una vez tenemos los id's de los periodos accedemos a las imputaciones de todos los proyectos del periodo pasado en los que se ha imputado al 0
            List<Integer> idPeriodoImputacionP0Manager = imputacionesProyectosRepository.getIdImputacionProyectoByProyectos(idPeriodosImputacionesManager, Collections.singletonList(0));

            //Obtengo los periodos de la misma semana en los que se han imputado al 0
            List<Integer> idImputacionesProyectosManager =
                    imputacionesProyectosRepository.getIdImputacionProyectoByProyectosWithEstadoImputacion(idPeriodosImputacionesManager, idProyectosWithOut0, idEstados);
            idProyectos.add(0);

            //Empleados que han imputado al proy 0
            List<Integer> idEmpleadosProyecto = imputacionesHorasRepository.obtenerEmpleadosPorIdProyectoImputacionProyecto(0, idPeriodoImputacionP0Manager);

            //Lista de otros proyectos a los que se han imputado en el mismo periodo
            List<Integer> idOtrosProyectos = imputacionesProyectosRepository.getIdProyectoByIdImputacionProyecto(idImputacionesProyectosManager);

            //Lista de imputaciones a proyectos:
            //Id del empleado, Id del proyecto y las imputaciones
            return EmpleadoProyectos(idEmpleadosProyecto, idOtrosProyectos, idImputacionesProyectosManager);

        } else {
            return null;
        }
    }

    private Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> EmpleadoProyectos(List<Integer> idEmpleadosProyecto, List<Integer> idOtrosProyectos,
                                                                                      List<Integer> idImputacionesProyectosManager) {
        //Id del proyecto y la lista de imputaciones
        Map<Integer, List<ValidacionIAsHorasDTO>> imputacionProyecto;
        Map<Integer, Map<Integer, List<ValidacionIAsHorasDTO>>> empleadoProyectos = new TreeMap<>();
        for (Integer idEmpleado : idEmpleadosProyecto) {
            imputacionProyecto = new TreeMap<>();

            for (Integer idProyecto : idOtrosProyectos) {

                List<ValidacionIAsHorasDTO> iaHorasEmpleado = imputacionesHorasRepository.obtenerIasEmpleadosPorIdImputacionProyectoIdProyecto(idEmpleado, idImputacionesProyectosManager, idProyecto);

                for (ValidacionIAsHorasDTO validacionHoras : iaHorasEmpleado) {

                    ValidacionIAsProyectosDTO validacionProyecto = imputacionesProyectosRepository.getIaProjectByIdImputacionProyecto(validacionHoras.getIdImputacionProyecto());
                    ValidacionIAsPeriodosDTO validacionPeriodo = periodoImputacionesRepository.getIaPeriodByIdPeriodoImputacion(validacionProyecto.getIdPeriodoImputacion());

                    validacionProyecto.setPeriodoImputacion(validacionPeriodo);

                    validacionHoras.setImputacionProyecto(validacionProyecto);
                }
                if (!iaHorasEmpleado.isEmpty()) {
                    imputacionProyecto.put(idProyecto, iaHorasEmpleado);
                }
            }
            if (imputacionProyecto.size() != 0) {
                empleadoProyectos.put(idEmpleado, imputacionProyecto);
            }
        }
        return empleadoProyectos;
    }
    /**
     * Método para actualizar el estado de las imputaciones a validadas
     *
     * @param idImputacionProyecto id de la imputación a un proyecto determinado
     */
    @Override
    public void validateIAByIdImputacionProyecto(List<Integer> idImputacionProyecto, boolean estado, String comentario) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        // Este método se utiliza para comprobar que todas las imputaciones de un periodo han sido validadas o no
        // En caso de que hayan sido validadas, hace un post y pasa el estado de la imputacion del periodo a VALIDADA
        try {
            Integer numeroRegistros;

            if (idImputacionProyecto != null) {
                if (estado) {

                    numeroRegistros = imputacionesProyectosRepository.validateImputacionProyectoById(idImputacionProyecto, IasConstants.VALIDADA, null, userUidCia);
                    checkPeriodValidations(imputacionesProyectosRepository.getIdsPeriodoByIdImputacionProyecto(idImputacionProyecto).get(0));
                } else {
                    numeroRegistros = imputacionesProyectosRepository.validateImputacionProyectoById(idImputacionProyecto, IasConstants.RECHAZADA, comentario, userUidCia);
                    Integer idPeriodoImputacion = imputacionesProyectosRepository.getIdsPeriodoByIdImputacionProyecto(idImputacionProyecto).get(0);
                    iaPeriodoImputacionesRepository.actualizarEstadoImputacion(IasConstants.RECHAZADA, idPeriodoImputacion);
                  // Integer numeroRegistrosPendientes = imputacionesProyectosRepository.validateImputacionProyectoByIdPeriodo(idImputacionProyecto, idPeriodoImputacion, Constants.COMPLETADA);
                   // log.info(LogConstants.LOG_INFO_COONTADOR_IMP, numeroRegistrosPendientes);
                }
               log.info(LogConstants.LOG_INFO_ACT_REGISTROS,userLoggedIn, numeroRegistros);
            }

//           Hemos tenido que comprobar el estado del resto de imputaciones que tengan ese periodo para,
//            en el caso de que todas estén validadas, ese periodo se valide automáticamente o que si se
//            rechaza el resto de imputaciones de ese periodo vuelvan a pendientes de validar

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //////////////////////////////////////////////// Checks \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para construir del DTO IAs Pasadas
     *
     * @param ias un lista de los periodos de imputaciones
     * @return una lista de DTOs
     **/
    private List<IAsPasadasDTO> builderIAPasadaDTO(List<IaPeriodoImputaciones> ias) {

        return ias.stream().map(ImputacionesUtil::generarIAsPasadasDTO).collect(Collectors.toList());
    }

    /**
     * Método para actualizar e estado de un periodo de validación
     */
    private void checkPeriodValidations(Integer idPeriodo) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            boolean todosOK = true;
            List<Integer> estados = imputacionesProyectosRepository.getEstadosImputacionesByIdPeriodo(idPeriodo);
            for (Integer id : estados) {
                if (!Objects.equals(id, IasConstants.VALIDADA)) {
                    todosOK = false;
                    break;
                }
            }
            if (todosOK) {
                periodoImputacionesRepository.validatePeriodoById(idPeriodo, IasConstants.VALIDADA);
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que crea una lista de imputaciones vacías
     *
     */

    @Override
    @Scheduled(cron = "${iasVacias}")
    public void createIaVacia(){
        List<EmEmpleados> activos= empleadosRepository.getAllActiveEmployees();

        Date actual= new Date(System.currentTimeMillis());
        for(EmEmpleados empleado: activos) {
            if (!iaPeriodoImputacionesRepository.existsByidCiaEmpleadoAndfechaInicioAndfechaFin(empleado.getIdCiaEmpleado(), actual, java.sql.Date.valueOf(actual.toLocalDate().plusDays(6)))) {
                IaPeriodoImputaciones ia = new IaPeriodoImputaciones();
                ia.setIdEstadoImputacion(1);
                ia.setIdCiaUsuarioAlta(0);
                ia.setFechaAlta(actual);
                ia.setFechaInicio(actual);
                ia.setFechaFin(java.sql.Date.valueOf(actual.toLocalDate().plusDays(6)));
                ia.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
                iaPeriodoImputacionesRepository.save(ia);
            }
        }
    }
}
