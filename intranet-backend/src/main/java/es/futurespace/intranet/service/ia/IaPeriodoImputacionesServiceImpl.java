package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.*;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.PeriodosVacacionesRepository;
import es.futurespace.intranet.service.mantenimiento.calendario.CalendarioServiceImpl;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.EmpleadoConstants;
import es.futurespace.intranet.utils.constants.IasConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.ia.ImputacionesUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Pair;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import static es.futurespace.intranet.utils.enums.ErroresEnum.NOT_IMPUTATIONS_IN_PERIOD;

@Service
@Log4j2
public class IaPeriodoImputacionesServiceImpl implements IaPeriodoImputacionesService {

    private final IaPeriodoImputacionesRepository iaPeriodoImputacionesRepository;

    private final PeriodoImputacionesRepository periodoImputacionesRepository;

    private final EmpleadosRepository empleadosRepository;

    private final IaImputacionesHorasRepository imputacionesHorasRepository;

    private final CtEstadosImputacionesRepository ctEstadosImputacionesRepository;

    private final IaImputacionesProyectosRepository imputacionesProyectosRepository;

    private final ProyectoRepository proyectosRepository;

    private final PeriodosVacacionesRepository periodosVacacionesRepository;

    private final CalendarioServiceImpl calendarioService;



    public IaPeriodoImputacionesServiceImpl(IaPeriodoImputacionesRepository iaPeriodoImputacionesRepository,
                                            PeriodoImputacionesRepository periodoImputacionesRepository, EmpleadosRepository empleadosRepository,
                                            IaImputacionesHorasRepository imputacionesHorasRepository, IaImputacionesProyectosRepository imputacionesProyectosRepository,
                                            ProyectoRepository proyectosRepository, PeriodosVacacionesRepository periodosVacacionesRepository, CalendarioServiceImpl calendarioService, CtEstadosImputacionesRepository ctEstadosImputacionesRepository) {
        this.iaPeriodoImputacionesRepository = iaPeriodoImputacionesRepository;
        this.periodoImputacionesRepository = periodoImputacionesRepository;
        this.empleadosRepository = empleadosRepository;
        this.imputacionesHorasRepository = imputacionesHorasRepository;
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
        this.proyectosRepository = proyectosRepository;
        this.periodosVacacionesRepository = periodosVacacionesRepository;
        this.calendarioService = calendarioService;
        this.ctEstadosImputacionesRepository = ctEstadosImputacionesRepository;
    }


    private List<IaPeriodoImputaciones> ias;

    @Override
    public List<IAsPasadasDTO> getData(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> estadosIAs) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            List<IAsPasadasDTO> list;

            if (estadosIAs.isEmpty()) {
                ias = iaPeriodoImputacionesRepository.obtenerImputacionesPorRangoFechas
                                                            (idCiaEmpleado, fechaInicio, fechaFin);
                list = this.builderIAPasadaDTO(ias);
            } else {
                ias = iaPeriodoImputacionesRepository.obtenerImputacionesPorRangoFechasEstado
                                                            (idCiaEmpleado, fechaInicio, fechaFin, estadosIAs);
                list = this.builderIAPasadaDTO(ias);
            }

            // Elimina el último elemento si la lista no está vacía
            if (!list.isEmpty()) {
                list.remove(list.size() - 1);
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

            //Se crea una lista sin duplicados con los ids de los empleados que se van a procesar en el siguiente bucle
            Set<Integer> empleadosProcesados = new HashSet<>();

            ImputacionesProyectoDTO imputacionesProyectoDTO = null;

            //Bucle para recorrer la lista obtenida de IA periodo imputaciones
            for (IaPeriodoImputaciones ia : ias) {
                //Cada vez que itere el bucle se crea un nuevo DTO para ir añadiendo datos a la lista
                imputacionesProyectoDTO = new ImputacionesProyectoDTO();
                //Si coincide el id empleado que entra nuevo a la siguiente iteración
                if (empleadosProcesados.contains(ia.getIdCiaEmpleado())){
                    continue;
                }

                Optional<EmEmpleados> empleadoOp=empleadosRepository.getActiveEmployee(ia.getIdCiaEmpleado());
                if(empleadoOp.isEmpty()) {
                    continue;
                }

                EmEmpleados empleado = empleadoOp.get();

                // Establecer el id de este empleado como procesado
                empleadosProcesados.add(empleado.getIdCiaEmpleado());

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

                //Recuperamos todos los registros de imputaciones a proyectos del empleado
                List<Integer> imputacionesProyectos = imputacionesProyectosRepository.getAllImputedProjectsByFechaAndIdCiaEmpleado
                                                            (fechaInicio, fechaFin, ia.getIdCiaEmpleado());

                List<Float> arrayList = new ArrayList<>();

                for (Integer imputacionesProyecto : imputacionesProyectos) {
                        List<Float> horasProyecto = imputacionesHorasRepository.obtenerNumeroHorasImputadasPorFechaImputacionProyecto
                                                                (fechaInicio, fechaFin, imputacionesProyecto);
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
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<Integer> idPeriodosImputacionesManager = new ArrayList<>();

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

            List<Integer> idEmpleadosManager = empleadosRepository.getEmployeeIdCiaByIdCiaManager(SecurityUtils.getCurrentUser().getUid());

            List<Integer> idPeriodosImputacionesManagerLastWeek = periodoImputacionesRepository.getIdPeriodoImputacionByDatesAndStateAndEmpleado(fechaInicio, fechaFin, idEstadoImputacion, 0, idEmpleadosManager);
            idPeriodosImputacionesManager.addAll(idPeriodosImputacionesManagerLastWeek);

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
     * Método para actualizar el estado de las imputaciones a validadas o rechazadas.
     * @param idImputacionProyecto id de la imputación a un proyecto determinado
     * @param estado Variable que establece si se está validando o rechazando un periodo de imputación
     * @param comentario Observaciones que se establecen al rechazar un periodo de imputación a proyecto
     */
    @Override
    public void validateIAByIdImputacionProyecto
                    (List<Integer> idImputacionProyecto, boolean estado, String comentario) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        try {
            Integer numeroRegistros;

            if (idImputacionProyecto != null) {
                if (estado) {
                    numeroRegistros = imputacionesProyectosRepository.validateImputacionProyectoById
                    (idImputacionProyecto, IasConstants.VALIDADA, null);

                    checkPeriodValidations(imputacionesProyectosRepository.getIdsPeriodoByIdImputacionProyecto
                                                (idImputacionProyecto).get(0));

                } else {
                    numeroRegistros = imputacionesProyectosRepository.validateImputacionProyectoById
                    (idImputacionProyecto, IasConstants.RECHAZADA, comentario);

                    Integer idPeriodoImputacion = imputacionesProyectosRepository.getIdsPeriodoByIdImputacionProyecto
                                                                                            (idImputacionProyecto).get(0);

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
     * Método para actualizar el estado de un periodo de validación
     * @param idPeriodo id del periodo de imputación que se va a gestionar
     */
    private void checkPeriodValidations(Integer idPeriodo) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            boolean todosOK = true;
            // Lista de estados de las imputaciones a proyectos
            List<Integer> estados = imputacionesProyectosRepository.getEstadosImputacionesByIdPeriodo(idPeriodo);

            for (Integer id : estados) {
                // Si todas las imputaciones a proyectos están en estado VALIDADA la variable todosOK sigue siendo true
                if (!Objects.equals(id, IasConstants.VALIDADA)) {
                    todosOK = false;
                    break;
                }
            }

            if (todosOK) {
                //Si todos las imputaciones a proyecto están validadas(estado 3) se valida el periodo de imputación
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

    @Override
    @Transactional(readOnly = true) // solo lectura
    public Optional<IaPeriodoImputaciones> findById(Integer id) {
        log.info("Buscando IaPeriodoImputaciones con id: {}", id);
        return iaPeriodoImputacionesRepository.findById(id);
    }

    @Override
    @Transactional
    public IaPeriodoImputaciones patch(Integer id, IaPeriodoImputacionesUpdateDTO periodoUpdateDTO) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info("Usuario {} ({}) intentando actualizar IaPeriodoImputaciones con id: {}", userLoggedIn, userUidCia, id);

        // 1. Buscar la entidad existente
        IaPeriodoImputaciones existingPeriodo = iaPeriodoImputacionesRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("IaPeriodoImputaciones con id {} no encontrado para actualizar.", id);
                    return new IntranetException(NOT_IMPUTATIONS_IN_PERIOD);
                });

        boolean modified = false; // Para saber si realmente se cambió algo

        // 2. Aplicar cambios SOLO si el campo está presente en el DTO (no es null)
        if (periodoUpdateDTO.getFechaInicio() != null) {
            log.debug("[ID:{}] Patching fechaInicio de {} a {}", id, existingPeriodo.getFechaInicio(), periodoUpdateDTO.getFechaInicio());
            existingPeriodo.setFechaInicio(periodoUpdateDTO.getFechaInicio());
            modified = true;
        }

        if (periodoUpdateDTO.getIdCiaEmpleado() != null ) {
            log.debug("[ID:{}] Patching idCiaEmpleado de {} a {}", id, existingPeriodo.getIdCiaEmpleado(), periodoUpdateDTO.getIdCiaEmpleado());
            existingPeriodo.setIdCiaEmpleado(periodoUpdateDTO.getIdCiaEmpleado());
            modified = true;
        }

        if (periodoUpdateDTO.getFechaFin() != null) {
            log.debug("[ID:{}] Patching fechaFin de {} a {}", id, existingPeriodo.getFechaFin(), periodoUpdateDTO.getFechaFin());
            existingPeriodo.setFechaFin(periodoUpdateDTO.getFechaFin());
            modified = true;
        }

        if (periodoUpdateDTO.getIdEstadoImputacion() != null) {
            Optional<CtEstadosImputaciones> estadoOpt = ctEstadosImputacionesRepository.findById(periodoUpdateDTO.getIdEstadoImputacion());
            if (estadoOpt.isEmpty()) throw new IntranetException("Estado de imputación no válido: " + periodoUpdateDTO.getIdEstadoImputacion());

            log.debug("[ID:{}] Patching idEstadoImputacion de {} a {}", id, existingPeriodo.getIdEstadoImputacion(), periodoUpdateDTO.getIdEstadoImputacion());
            existingPeriodo.setIdEstadoImputacion(periodoUpdateDTO.getIdEstadoImputacion());
            modified = true;
        }

        if (periodoUpdateDTO.getObservaciones() != null) {
            log.debug("[ID:{}] Patching observaciones", id);
            existingPeriodo.setObservaciones(periodoUpdateDTO.getObservaciones());
            modified = true;
        }

        if (periodoUpdateDTO.getIdCiaUsuarioAlta() != null) {
            log.debug("[ID:{}] Patching IdCiaUsuarioAlta", id);
            existingPeriodo.setIdCiaUsuarioAlta(periodoUpdateDTO.getIdCiaUsuarioAlta());
            modified = true;
        }

        if (periodoUpdateDTO.getFechaAlta() != null) {
            log.debug("[ID:{}] Patching Fecha Alta", id);
            existingPeriodo.setFechaAlta(periodoUpdateDTO.getFechaAlta());
            modified = true;
        }

        if (periodoUpdateDTO.getIdCiaValidador() != null) {
            if (empleadosRepository.findActiveEmployeeById(periodoUpdateDTO.getIdCiaValidador()).isEmpty()) {
                  throw new IntranetException("Validador no válido o inactivo: " + periodoUpdateDTO.getIdCiaValidador());
             }
            log.debug("[ID:{}] Patching idCiaValidador de {} a {}", id, existingPeriodo.getIdCiaValidador(), periodoUpdateDTO.getIdCiaValidador());
            existingPeriodo.setIdCiaValidador(periodoUpdateDTO.getIdCiaValidador());
            modified = true;
        }

        // 3. Actualizar campos de auditoría SOLO si algo cambió
        if (modified) {
            log.debug("[ID:{}] Estableciendo campos de auditoría por modificación", id);
            existingPeriodo.setIdCiaUsuarioModi(userUidCia);
            existingPeriodo.setFechaModi(new java.util.Date()); // Fecha y hora actual
            // 4. Guardar la entidad actualizada
            IaPeriodoImputaciones updatedPeriodo = iaPeriodoImputacionesRepository.save(existingPeriodo);
            log.info("IaPeriodoImputaciones con id {} actualizado PARCIALMENTE correctamente por usuario {}", id, userLoggedIn);
            return updatedPeriodo;
        } else {
            log.info("IaPeriodoImputaciones con id {} no fue modificado (no se enviaron campos para actualizar)", id);
            return existingPeriodo; // Devolver la entidad sin cambios
        }
    }

    @Override
    @Transactional
    public IaPeriodoImputaciones create(IaPeriodoImputacionesCreateDTO createDTO) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info("Usuario {} ({}) intentando crear nuevo IaPeriodoImputaciones", userLoggedIn, userUidCia);

        // Verificar si el empleado existe y está activo
        /*empleadosRepository.findActiveEmployeeById(createDTO.getIdCiaEmpleado())
                .orElseThrow(() -> {
                    log.warn("Intento de crear periodo de imputación para empleado inexistente o inactivo {}",createDTO.getIdCiaEmpleado());
                    return new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
                });*/
        // Verificar si el usuairo de alta (idCiaUsuarioAlta) existe y está activo
        /*empleadosRepository.findActiveEmployeeById(createDTO.getIdCiaUsuarioAlta())
                .orElseThrow(() -> {
                    log.warn("Intento de crear periodo de imputación con usuario de alta inexistente o inactivo {}",createDTO.getIdCiaEmpleado());
                    return new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
                });*/
        // Verificar si el estado (si se proporciona) existe
        /*if (createDTO.getIdEstadoImputacion() != null) {
            ctEstadosImputacionesRepository.findById(createDTO.getIdEstadoImputacion())
                    .orElseThrow(() -> {
                        log.warn("Intento de crear periodo de imputación con estado de imputación inexistente: {}", createDTO.getIdEstadoImputacion());
                        return new IntranetException("Estado de imputación con ID "+createDTO.getIdEstadoImputacion() + " no encontrado.");
                    });*/
        // Verificar si el validador (si se proporciona) existe y está activo
        /*if (createDTO.getIdCiaValidador() != null) {
            empleadosRepository.findActiveEmployeeById(createDTO.getIdCiaValidador())
                    .orElseThrow(() -> new IntranetException(("Validador con ID " + createDTO.getIdCiaValidador() + " no encontrado o inactivo.").getClass(), ErroresEnum.EMPLOYEE_NOT_FOUND));
        }*/
        IaPeriodoImputaciones newPeriodo = new IaPeriodoImputaciones();

        newPeriodo.setIdCiaEmpleado(createDTO.getIdCiaEmpleado());
        newPeriodo.setFechaInicio(createDTO.getFechaInicio());
        newPeriodo.setFechaFin(createDTO.getFechaFin());
        newPeriodo.setIdEstadoImputacion(createDTO.getIdEstadoImputacion());
        newPeriodo.setObservaciones(createDTO.getObservaciones());
        newPeriodo.setIdCiaValidador(createDTO.getIdCiaValidador());
        newPeriodo.setIdCiaUsuarioAlta(createDTO.getIdCiaUsuarioAlta());
        newPeriodo.setFechaAlta(createDTO.getFechaAlta());
        newPeriodo.setIdCiaUsuarioModi(createDTO.getIdCiaUsuarioModi());
        newPeriodo.setFechaModi(createDTO.getFechaModi());

        try {
            IaPeriodoImputaciones savedPeriodo = iaPeriodoImputacionesRepository.save(newPeriodo);
            log.info("Nuevo IaPeriodoImputaciones creado con ID: {}", savedPeriodo.getIdPeriodoImputacion());
            return savedPeriodo;
        } catch (Exception e) {
            log.error("Error al guardar el nuevo IaPeriodoImputaciones: {}", e.getMessage(), e);
            throw new IntranetException("Error al crear el periodo de imputación en la base de datos.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IaPeriodoImputaciones> findByIdCiaEmpleadoPage(Integer idCiaEmpleado, Pageable pageable) throws IntranetException {
        log.info("Buscando periodos de imputación para idCiaEmpleado: {}", idCiaEmpleado);
        Optional<EmEmpleados> empleadoOpt = empleadosRepository.findActiveEmployeeById(idCiaEmpleado);
        if (empleadoOpt.isEmpty()) {
            log.warn("Empleado con idCiaEmpleado {} no encontrado o no activo. No se buscarán periodos.", idCiaEmpleado);
            throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
        }
        try {
            log.debug("Empleado {} encontrado, buscando sus periodos de imputación.", idCiaEmpleado);
            Page<IaPeriodoImputaciones> periodos = iaPeriodoImputacionesRepository.obtenerImputacionesEmpleadoPage(idCiaEmpleado, pageable);
            return periodos;
        } catch (Exception e) {
            log.error("Error buscando periodos por idCiaEmpleado {}: {}", idCiaEmpleado, e.getMessage(), e);
            throw new IntranetException("Error al buscar periodos para el empleado.".getClass(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IaPeriodoImputaciones> findByFechaModiAfter(java.util.Date fecha, Pageable pageable) throws IntranetException {
        if (fecha == null) {
            throw new IntranetException("La fecha 'modificadoDespues' no puede ser nula.");
        }
        // Queremos buscar DESPUÉS de ese día, es decir, >= al día siguiente a las 00:00:00
        // O, lo que es lo mismo, > fecha a las 23:59:59.999
        // Por lo tanto, si recibimos 2025-04-29, buscaremos estrictamente después de: 2025-04-29T23:59:59.999 (fin del día)
        Calendar cal = Calendar.getInstance();
        cal.setTime(fecha);
        // Ajustar la hora a 23:59:59.999 del día proporcionado
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        java.util.Date fechaFinDelDia = cal.getTime();

        log.info("Buscando periodos de imputación modificados estrictamente después de: {} (fin del día)", fechaFinDelDia);
        try {
            return iaPeriodoImputacionesRepository.findByFechaModiAfterQuery(fechaFinDelDia, pageable);
        } catch (Exception e) {
            log.error("Error buscando periodos modificados después de {}: {}", fechaFinDelDia, e.getMessage(), e);
            throw new IntranetException("Error al buscar periodos modificados después de una fecha.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IaPeriodoImputaciones> findByFechaModiBetween(java.util.Date fechaInicio, java.util.Date fechaFin, Pageable pageable) throws IntranetException {
        if (fechaInicio == null || fechaFin == null) {
            throw new IntranetException("Las fechas 'modificadoInicio' y 'modificadoFin' no pueden ser nulas para búsqueda por rango.");
        }
        if (fechaInicio.after(fechaFin)) {
            log.warn("La fecha de inicio ({}) es posterior a la fecha de fin ({}) en la búsqueda por fecha de modificación.", fechaInicio, fechaFin);
            throw new IntranetException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }

        // fechaInicio es YYYY-MM-DD (representa inicio de ese día, 00:00:00)
        // fechaFin es YYYY-MM-DD (representa inicio de ese día, 00:00:00)
        // Queremos incluir todo el día de fechaFin.
        // Por lo tanto, el rango es [fechaInicio 00:00:00.000, fechaFin 23:59:59.999]
        Calendar cal = Calendar.getInstance();
        cal.setTime(fechaInicio);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        java.util.Date inicioDelRango = cal.getTime();


        // Ajustar fechaFin para que sea el final del día
        cal.setTime(fechaFin);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        java.util.Date finDelRango = cal.getTime();

        log.info("Buscando periodos de imputación modificados entre {} (inicio del día) y {} (fin del día)", inicioDelRango, finDelRango);
        try {
            return iaPeriodoImputacionesRepository.findByFechaModiBetweenQuery(inicioDelRango, finDelRango, pageable);
        } catch (Exception e) {
            log.error("Error buscando periodos modificados entre {} y {}: {}", inicioDelRango, finDelRango, e.getMessage(), e);
            throw new IntranetException("Error al buscar periodos modificados en un rango de fechas.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IaPeriodoImputaciones> findByFechaInicio(java.util.Date fechaInicioUtil, Pageable pageable) throws IntranetException {
        log.info("Buscando periodos paginados por fechaInicio: {} con paginación: {}", fechaInicioUtil, pageable);
        if (fechaInicioUtil == null) {
            throw new IntranetException(ErroresEnum.FECHA_INICIO_NULL);
        }
        java.sql.Date fechaInicioSql = new java.sql.Date(fechaInicioUtil.getTime());
        try {
            return iaPeriodoImputacionesRepository.findByFechaInicio(fechaInicioSql, pageable);
        } catch (Exception e) {
            log.error("Error buscando periodos paginados por fechaInicio {}: {}", fechaInicioSql, e.getMessage(), e);
            throw new IntranetException("Error al buscar periodos paginados por fecha de inicio.".getClass(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IaPeriodoImputaciones> findByIdCiaValidador(Integer idCiaValidador, Pageable pageable) throws IntranetException {
        log.info("Buscando periodos paginados por idCiaValidador: {} con paginación: {}", idCiaValidador, pageable);
        if (idCiaValidador == null) {
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }

        Optional<EmEmpleados> validadorOpt = empleadosRepository.findActiveEmployeeById(idCiaValidador);

        if (validadorOpt.isEmpty()) {
            log.warn("Validador con idCiaEmpleado {} no encontrado o no activo. No se buscarán periodos validados por él.", idCiaValidador);
            throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
        }
        try {
            log.debug("Validador {} encontrado, buscando periodos validados por él paginados.", idCiaValidador);
            return iaPeriodoImputacionesRepository.findByIdCiaValidador(idCiaValidador, pageable);
        } catch (Exception e) {
            log.error("Error buscando periodos paginados por idCiaValidador {}: {}", idCiaValidador, e.getMessage(), e);
            throw new IntranetException("Error al buscar periodos paginados por validador.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IaPeriodoImputaciones> findByIdCiaEmpleadoAndFechaInicioAndFechaFin(
            Integer idCiaEmpleado, java.util.Date fechaInicioUtil, java.util.Date fechaFinUtil, Pageable pageable) throws IntranetException {

        log.info("Buscando periodos paginados por idCiaEmpleado: {}, fechaInicio: {}, fechaFin: {} con paginación: {}",
                idCiaEmpleado, fechaInicioUtil, fechaFinUtil, pageable);

        // Validaciones de parámetros obligatorios
        if (idCiaEmpleado == null) {
            log.warn("idCiaEmpleado es nulo en la búsqueda por tres campos.");
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        if (fechaInicioUtil == null) {
            log.warn("fechaInicio es nula en la búsqueda por tres campos para empleado {}.", idCiaEmpleado);
            throw new IntranetException(ErroresEnum.FECHA_INICIO_NULL);
        }
        if (fechaFinUtil == null) {
            log.warn("fechaFin es nula en la búsqueda por tres campos para empleado {} con fechaInicio {}.", idCiaEmpleado, fechaInicioUtil);
            throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        }

        Optional<EmEmpleados> empleadoOpt = empleadosRepository.findActiveEmployeeById(idCiaEmpleado);
        if (empleadoOpt.isEmpty()) {
            log.warn("Empleado con idCiaEmpleado {} no encontrado o no activo. No se buscarán periodos por tres campos.", idCiaEmpleado);
            throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
        }
        if (fechaInicioUtil.after(fechaFinUtil)) {
            log.warn("Fecha de inicio ({}) es posterior a fecha de fin ({}) en búsqueda por tres campos para empleado {}.", fechaInicioUtil, fechaFinUtil, idCiaEmpleado);
            throw new IntranetException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }
        java.sql.Date fechaInicioSql = new java.sql.Date(fechaInicioUtil.getTime());
        java.sql.Date fechaFinSql = new java.sql.Date(fechaFinUtil.getTime());

        try {
            log.debug("Buscando periodos paginados por idCiaEmpleado {}, fechaInicio {} y fechaFin {}.", idCiaEmpleado, fechaInicioSql, fechaFinSql);
            return iaPeriodoImputacionesRepository.findByIdCiaEmpleadoAndFechaInicioAndFechaFin(idCiaEmpleado, fechaInicioSql, fechaFinSql, pageable);
        } catch (Exception e) {
            log.error("Error buscando periodos paginados por idCiaEmpleado {}, fechaInicio {} y fechaFin {}: {}",
                    idCiaEmpleado, fechaInicioSql, fechaFinSql, e.getMessage(), e);
            throw new IntranetException("Error al buscar periodos paginados por empleado y rango de fechas.".getClass(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IaPeriodoImputaciones> findByFechaInicioAndFechaFin(
            java.util.Date fechaInicioUtil, java.util.Date fechaFinUtil, Pageable pageable) throws IntranetException {

        log.info("Buscando periodos paginados por fechaInicio (util): {} y fechaFin (util): {} con paginación: {}",
                fechaInicioUtil, fechaFinUtil, pageable);

        if (fechaInicioUtil == null) {
            log.warn("fechaInicio es nula en la búsqueda por rango de fechas.");
            throw new IntranetException(ErroresEnum.FECHA_INICIO_NULL);
        }
        if (fechaFinUtil == null) {
            log.warn("fechaFin es nula en la búsqueda por rango de fechas con fechaInicio {}.", fechaInicioUtil);
            throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        }

        if (fechaInicioUtil.after(fechaFinUtil)) {
            log.warn("Fecha de inicio ({}) es posterior a fecha de fin ({}) en búsqueda por rango de fechas.", fechaInicioUtil, fechaFinUtil);
            throw new IntranetException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }

        java.sql.Date fechaInicioSql = new java.sql.Date(fechaInicioUtil.getTime());
        java.sql.Date fechaFinSql = new java.sql.Date(fechaFinUtil.getTime());


        log.debug("Buscando periodos paginados por fechaInicio (sql): {} y fechaFin (sql): {}",
                fechaInicioSql, fechaFinSql);
        try {
            return iaPeriodoImputacionesRepository.findByFechaInicioAndFechaFin(fechaInicioSql, fechaFinSql, pageable);
        } catch (Exception e) {
            log.error("Error buscando periodos paginados por fechaInicio {} y fechaFin {}: {}",
                    fechaInicioSql, fechaFinSql, e.getMessage(), e);
            throw new IntranetException("Error al buscar periodos paginados por rango de fechas.");
        }
    }

    @Override
    @Transactional
    public List<IaPeriodoImputaciones> batchPatchByEmpleadoAndFechaModi(
            Integer empleadoId, java.util.Date fechaModiInicioUtil, java.util.Date fechaModiFinUtil, IaPeriodoImputacionesUpdateDTO updateDTO) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        log.info("Usuario {} ({}) intentando actualizar masivamente periodos para empleado ID: {} con rango fechaModi: {} - {}",
                userLoggedIn, userUidCia, empleadoId, fechaModiInicioUtil, fechaModiFinUtil);

        //Validar parámetros de búsqueda
        if (empleadoId == null) {
            log.warn("idCiaEmpleado es nulo en la actualización masiva.");
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        if (fechaModiInicioUtil == null) {
            log.warn("Fecha de inicio es nula en la actualización masiva para empleado {}.", empleadoId);
            throw new IntranetException(ErroresEnum.FECHA_INICIO_NULL);
        }
        if (fechaModiFinUtil == null) {
            log.warn("Fecha de fin de fechaModi es nula en la actualización masiva para empleado {}.", empleadoId);
            throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        }

        if (fechaModiInicioUtil.after(fechaModiFinUtil)) {
            log.warn("Fecha de inicio ({}) es posterior a fecha de fin ({}) en la actualización masiva para empleado {}.", fechaModiInicioUtil, fechaModiFinUtil, empleadoId);
            throw new IntranetException(ErroresEnum.INIT_DATE_AFTER_FINAL);
        }

        Optional<EmEmpleados> empleadoOpt = empleadosRepository.findActiveEmployeeById(empleadoId);
        if (empleadoOpt.isEmpty()) {
            log.warn("Empleado con idCiaEmpleado {} no encontrado o no activo. No se realizará actualización masiva.", empleadoId);
            throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
        }

        if (updateDTO == null) {
            log.warn("DTO de actualización es nulo en la actualización masiva para empleado {} y rango de fechaModi.", empleadoId);
            throw new IntranetException("El DTO no puede ser null");
        }
        Calendar calInicio = Calendar.getInstance();
        calInicio.setTime(fechaModiInicioUtil);
        calInicio.set(Calendar.HOUR_OF_DAY, 0);
        calInicio.set(Calendar.MINUTE, 0);
        calInicio.set(Calendar.SECOND, 0);
        calInicio.set(Calendar.MILLISECOND, 0);
        java.util.Date inicioDelRangoUtil = calInicio.getTime();

        Calendar calFin = Calendar.getInstance();
        calFin.setTime(fechaModiFinUtil);
        calFin.set(Calendar.HOUR_OF_DAY, 23);
        calFin.set(Calendar.MINUTE, 59);
        calFin.set(Calendar.SECOND, 59);
        calFin.set(Calendar.MILLISECOND, 999);
        java.util.Date finDelRangoUtil = calFin.getTime();

        List<IaPeriodoImputaciones> periodosToUpdate;
        try {
            periodosToUpdate = iaPeriodoImputacionesRepository.findByIdCiaEmpleadoAndFechaModiBetween(empleadoId, inicioDelRangoUtil, finDelRangoUtil);
            log.info("Encontrados {} periodos para actualizar masivamente con criterios empleado {} y fechaModi {} - {}",
                    periodosToUpdate.size(), empleadoId, inicioDelRangoUtil, finDelRangoUtil);
        } catch (Exception e) {
            log.error("Error buscando periodos para actualización masiva: {}", e.getMessage(), e);
            throw new IntranetException("Error al buscar periodos para la actualización masiva.");
        }

        if (periodosToUpdate.isEmpty()) {
            log.warn("No se encontraron periodos para actualizar masivamente con criterios empleado {} y fechaModi {} - {}",
                    empleadoId, inicioDelRangoUtil, finDelRangoUtil);
            return periodosToUpdate; //Devuelve 0 registros actualizados si no se encontraron para empezar
        }


        //Aplicar los cambios del DTO a cada registro encontrado
        boolean anyModifiedInBatch = false; // Flag para saber si AL MENOS un registro fue modificado en la lista

        for (IaPeriodoImputaciones periodo : periodosToUpdate) {
            boolean currentPeriodModified = false; // Flag para saber si ESTE registro fue modificado

            if (updateDTO.getFechaInicio() != null) {
                periodo.setFechaInicio(updateDTO.getFechaInicio());
                currentPeriodModified = true;
            }
            if (updateDTO.getFechaFin() != null) {
                periodo.setFechaFin(updateDTO.getFechaFin());
                currentPeriodModified = true;
            }
            if (updateDTO.getIdEstadoImputacion() != null) {
                /*Optional<CtEstadosImputaciones> estadoOpt = ctEstadosImputacionesRepository.findById(updateDTO.getIdEstadoImputacion());
                if (estadoOpt.isEmpty()) throw new IntranetException("Estado de imputación no válido");*/
                periodo.setIdEstadoImputacion(updateDTO.getIdEstadoImputacion());
                currentPeriodModified = true;
            }
            if (updateDTO.getObservaciones() != null) {
                periodo.setObservaciones(updateDTO.getObservaciones());
                currentPeriodModified = true;
            }
            if (updateDTO.getIdCiaValidador() != null) {
                /*if (empleadosRepository.findActiveEmployeeById(updateDTO.getIdCiaValidador()).isEmpty()) {
                    throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
                }*/
                periodo.setIdCiaValidador(updateDTO.getIdCiaValidador());
                currentPeriodModified = true;
            }
            if (updateDTO.getIdCiaUsuarioAlta() != null) {
                periodo.setIdCiaUsuarioAlta(updateDTO.getIdCiaUsuarioAlta());
                currentPeriodModified = true;
            }

            if (updateDTO.getFechaAlta() != null) {
                periodo.setFechaAlta(updateDTO.getFechaAlta());
                currentPeriodModified = true;
            }

            //Actualizar campos de auditoría de modificación en CADA registro modificado
            if (currentPeriodModified) {
                if (userUidCia == null) {
                    log.error("Usuario logueado ID (userUidCia) es null al intentar registrar modificación en batch patch.");
                }
                periodo.setIdCiaUsuarioModi(userUidCia);
                periodo.setFechaModi(new java.util.Date());
                anyModifiedInBatch = true; // Marcar que al menos uno fue modificado
            }
        }

        //Guardar los registros modificados
        //Solo guardamos si al menos un registro tuvo campos marcados para modificación en el DTO
        if (anyModifiedInBatch) {
            try {
                iaPeriodoImputacionesRepository.saveAll(periodosToUpdate); // saveAll es más eficiente
                log.info("Guardados {} periodos en la actualización masiva para empleado ID: {}", periodosToUpdate.size(), empleadoId);
            } catch (Exception e) {
                log.error("Error al guardar los periodos en la actualización masiva: {}", e.getMessage(), e);
                throw new IntranetException("Error al guardar los periodos actualizados masivamente.");
            }
        } else {
            log.info("Ningún campo del DTO fue marcado para modificación, o no se encontraron periodos. No se guardaron cambios en la base de datos.");
        }
        return periodosToUpdate;
    }
}
