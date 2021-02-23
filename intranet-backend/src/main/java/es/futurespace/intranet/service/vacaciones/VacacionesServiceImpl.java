package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.dto.mantenimiento.CalendarioDTO;
import es.futurespace.intranet.entity.mantenimiento.ClCalendario;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.CalendarioRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.CalendarioService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.utils.definitions.IntranetGlobalDefinitions;
import es.futurespace.intranet.utils.enums.EstadoVacacionesEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import es.futurespace.intranet.utils.vacaciones.PeticionesVacacionesExcelView;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import javax.inject.Inject;
import javax.transaction.Transactional;
import java.sql.Date;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static java.lang.Integer.parseInt;

@Service
public class VacacionesServiceImpl implements VacacionesService {

    private static final Logger log = FsLogManager.getLogger(VacacionesServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";
    /* Constantes de clase */
    private static final String NOMBRE = "nombre";
    private static final String APELLIDO1 = "apellido1";
    private static final String APELLIDO2 = "apellido2";
    private static final String PROYECTOS = "proyectos";
    private static final String FINICIO = "fechaInicio";
    private static final String FFIN = "fechaFin";
    private static final String DESCRIPCION = "descripcion";
    private static final String EMPLEADOS = "empleados";
    private static final String VALORES = "valores";
    private static final String ERRORJSON = "Error al parsear un JSON";
    private static final String CLIENTE = "cliente";
    private static final String NOMBREM = "nombreM";
    private static final String APELLIDO1M = "apellido1M";
    private static final String APELLIDO2M = "apellido2M";
    private static final String ESTADO = "estado";


    @Autowired
    private EmpleadosRepository empleadosRepository;

    @Autowired
    private EmpleadosService empleadosService;

    @Autowired
    private VacacionesService vacacionesService;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private SolicitudesVacacionesRepository solicitudesVacacionesRepository;

    @Autowired
    private SolicitudesVacacionesProyectoRepository solicitudesVacacionesProyectoRepository;

    @Autowired
    private EquiposTrabajoService equiposTrabajoService;

    @Autowired
    private CalendarioRepository calendarioRepository;

    @Inject
    PeticionesVacacionesExcelView peticionesVacacionesExcelView;

    @Autowired
    private CalendarioService calendarioService;

    //////////////////////////////////////////////// Solicitudes \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Devuelve el calendario de vacaciones del empleado
     * TODO v: Por ahora solo devuelve el calendario de la oficina
     * @param idCiaEmpleado idCia del empleado
     * @param idOficina idOficina donde esta el empleado
     * @return CalendarioDTO calendario con los dias de calendario de empresa
     * @throws IntranetException
     */
    @Override
    public CalendarioDTO getUserVacationCalendar(Integer idCiaEmpleado, Integer idOficina) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Getting vacation calendar of employee with idCia: {}; idOficina: {}",
                userLoggedIn, idCiaEmpleado, idOficina);
        try{
            return calendarioService.getCalendario(idOficina, userLoggedIn);

        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Guarda todas las solicitudes de vacaciones de la lista vacationRequestList en BD del empleado dado por su idCia y
     * su idOficina
     * @param idCiaEmpleado idCia del empleado que al que se le quieren guardar vacaciones
     * @param idOficina id de la oficina donde se encuentra el empleado
     * @param vacationRequestsList lista de solicitudes de vacaciones que se quieren guardar
     * @return List<VcSolicitudesVacaciones> lista de todas las solicitudes de vacaciones del empleado dado por su idCio e idOficina
     * @throws IntranetException
     */
    @Override
    @Transactional
    public List<VcSolicitudesVacaciones> saveUserVacationRequests(Integer idCiaEmpleado, Integer idOficina, List<VcSolicitudesVacaciones> vacationRequestsList) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info("[{}] Saving vacation request of employee with idCia: {}; idOficina: {}; number of vacation request: {}",
                userLoggedIn,idCiaEmpleado, idOficina, vacationRequestsList.size());

        try {
            CalendarioDTO calendar = calendarioService.getCalendario(idOficina, userLoggedIn);
            java.sql.Date fechaCaducidad =  calendarioService.getFechaCaducidad(idOficina);
            List<Integer> idProjectsEmployeeList = equiposTrabajoService.findByIdEmpleado(idCiaEmpleado, new Date(System.currentTimeMillis()));

            VcSolicitudesVacaciones vacationRequestAux;
            Integer idEstadoVacaciones = (idProjectsEmployeeList.isEmpty() ?
                    EstadoVacacionesEnum.PENDIENTE_MANAGER : EstadoVacacionesEnum.PENDIENTE_PL).getIdEstadoVacaciones();

            /* Repeat operations for every vacation requests */
            for(int i=0; i<vacationRequestsList.size(); i++){
                VcSolicitudesVacaciones vacationRequest = new VcSolicitudesVacaciones();
                vacationRequestAux = vacationRequestsList.get(i);

                /* Setting params */
                vacationRequest.setIdCiaEmpleado(idCiaEmpleado);
                vacationRequest.setIdEstadoVacaciones(idEstadoVacaciones);
                vacationRequest.setFechaInicio(vacationRequestAux.getFechaInicio());
                vacationRequest.setFechaFin(vacationRequestAux.getFechaFin());
                vacationRequest.setDiasPasadoConsumidos(vacationRequestAux.getDiasPasadoConsumidos());
                vacationRequest.setDiasPresenteConsumidos(vacationRequestAux.getDiasPresenteConsumidos());
                vacationRequest.setIdCiaUsuarioAlta(userUidCia);

                /* Validate requested days */
                validateVacationRequest(vacationRequest, calendar, fechaCaducidad);

                /* Save requested days */
                solicitudesVacacionesRepository.save(vacationRequest);
                saveVacationRequestsProject(vacationRequest.getIdSolicitudVacaciones(), idProjectsEmployeeList);

                /* Updating pending vacation days of the employee */
                empleadosService.updateVacationDaysEmployee(idCiaEmpleado,
                        Optional.ofNullable(vacationRequest.getDiasPasadoConsumidos()).orElse(0),
                        Optional.ofNullable(vacationRequest.getDiasPresenteConsumidos()).orElse(0));

                // TODO v: send email to the validators
            }
            return solicitudesVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado);
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<VcSolicitudesVacaciones> getUserVacationRequests(Integer idCiaEmpleado) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] Getting vacation request of employee with idCia: {})"
                , userLoggedIn, idCiaEmpleado);

        try {
            return solicitudesVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado);
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    @Transactional
    public VcSolicitudesVacaciones cancelVacationRequest(Integer idPeticionVacaciones) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        log.info("[{}] Canceling vacation request with id: {}",
                userLoggedIn, idPeticionVacaciones);

        try {
            VcSolicitudesVacaciones cancelledVacationRequest = solicitudesVacacionesRepository.getOne(idPeticionVacaciones);

            solicitudesVacacionesRepository.updateEstadoVacaciones(
                    idPeticionVacaciones,
                    EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones(),
                    userUidCia,
                    "Cancelada por el usuario");

            solicitudesVacacionesProyectoRepository.updateStateByIdVacationRequest(
                    idPeticionVacaciones,
                    EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());

            empleadosService.updateVacationDaysEmployee(
                    userUidCia,
                    - Optional.ofNullable(cancelledVacationRequest.getDiasPasadoConsumidos()).orElse(0),
                    - Optional.ofNullable(cancelledVacationRequest.getDiasPresenteConsumidos()).orElse(0));

            return cancelledVacationRequest;
        }
        catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Guarda un registro de solicitudVacacionesProyecto en BD por cada proyecto en la lista de idProjectsEmployee
     * Estos registros facilitan la busqueda del PL actual en el proyecto para validar la solicitud de vacaciones
     * @param idVacationRequest
     * @param idProjectsEmployee
     */
    private void saveVacationRequestsProject(Integer idVacationRequest, List<Integer> idProjectsEmployee) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] saveVacationRequestsProject( idVacationRequest: {}, idProjectsList.size(): {})"
                , userLoggedIn, idVacationRequest, idProjectsEmployee.size());

        Iterator<Integer> it = idProjectsEmployee.iterator();
        Integer idProject;
        while(it.hasNext()){
            idProject = it.next();
            VcSolicitudesVacacionesProyecto vacationRequestProject = new VcSolicitudesVacacionesProyecto();

            vacationRequestProject.setIdSolicitudVacaciones(idVacationRequest);
            vacationRequestProject.setIdProyecto(idProject);
            solicitudesVacacionesProyectoRepository.save(vacationRequestProject);
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    @Override
    public List<VcSolicitudesVacaciones> findPeticionesByDateAndByEmployees(List<Integer> idsCiaEmpleados, Date fechaInicio, Date fechaFin, List<Long> idsEstados, String userLoggedIn) {

        List<VcSolicitudesVacaciones> peticionesVacaciones = new ArrayList<>();
        try{
            peticionesVacaciones =  solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados);
        }catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return peticionesVacaciones;
    }


    /*Consutla generica usada por Project Lider, usada en consutlas por projectLider*/
    @Override
    public List<VcSolicitudesVacaciones> findPeticionesByProjectID(Date fechaInicio, Date fechaFin, List<Integer> idsProyecto, List<Long> idsEstados, String userLoggedIn) {

        List<VcSolicitudesVacaciones> peticionesVacaciones = new ArrayList<>();
        try{
            peticionesVacaciones =  solicitudesVacacionesProyectoRepository.getVacationByProjectID(fechaInicio, fechaFin, idsProyecto,idsEstados);
        }catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return peticionesVacaciones;
    }

    @Override
    public List<VcSolicitudesVacaciones> findAllPeticionesOfAllEmployeesByDate(Date fechaInicio, Date fechaFin, List<Long> idsEstados, String userLoggedIn) {
        List<VcSolicitudesVacaciones> peticionesVacaciones = new ArrayList<>();
        try{
            peticionesVacaciones =  solicitudesVacacionesRepository.findAllPeticionesOfAllEmployeesByDate(fechaInicio, fechaFin, idsEstados);
        }catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
        return peticionesVacaciones;
    }


    /* TODO v: POSIBLE MEJORA, Implemenentar hasmap en la cache de calendario cuya key
     * son los dias de jornada, asi evitamos un bulce
     * para realizar busqueda de jornada */
    private void validateVacationRequest (VcSolicitudesVacaciones request, CalendarioDTO calendar, java.sql.Date fechaCaducidad) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<ClCalendario> listaJornadas = calendar.getListaJornadas();
        ClCalendario jornada;
        boolean errorFind = false;

//        if((diasPasadoSolicitados+diasPresenteSolicitados) != diffDays){
//            log.error("[{}] Vacation dates and days requeste does not match: " +
//                            "[startDate: {}, endDate{}, pastDaysConsumed: {}, presentDaysConsumed: {}]. Throwing {}",
//                    userLoggedIn, fechaInicio, fechaFin, diasPasadoSolicitados, diasPresenteSolicitados, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.VACATION_DAYS_DATES_MISMATCH);
//        }

        // TODO v: implement
//
//        /* Find wich date match with the start date */
//        for(int i=0; i<listaJornadas.size() && !errorFind; i++){
//            jornada = listaJornadas.get(i);
//
//            /* Check if the start date of the vacation request is in between of the work week*/
//            if(jornada.getFechaInicio().before(request.getFechaInicio()) &&
//                    jornada.getFechaFin().after(request.getFechaInicio())){
//
//
//            }
//        }
//
//        if(errorFind){
//            log.error("[{}] Error calculatign vacacation days. Throwing {}",
//                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
//            throw new IntranetException(ErroresEnum.EXCEEDED_NUMBER_VACATION_DAYS_REQUESTED);
//        }
    }



    /********************************************************************************************************************************************
     ********************************************************************************************************************************************
     ********************************************************************************************************************************************
     *****************************************************CONSULTAS******************************************************************************
     ********************************************************************************************************************************************
     ********************************************************************************************************************************************
     */






   /* @Autowired
    private ProyectosEmpleadosRepository proyectosEmpleadosRepository;*/

    /* Metodo que devuelve la lista de Peticiones vacaciones a los metodos de
     * getPeticionesVacacionesString (devuelve un ResponseEntity) y a getPeticionesVacacionesExcel (devuelve un ModelAndView) */

    /**
     *
     * @param periodo Rango de fechas que se desea consultar
     * @param idsCiaEmpleados id cia de los emepleados si se desea consultar por empleado
     * @param idsEmpleadosManager id cia de los managers si se desea consultar por manager
     * @param estadoAbrev Estado en el que se encuentran las vacaciones (aprobadas, pendiente, etc)
     * @return Retorna un objeto json con los datos consultados
     */
    @Override
    public List<VcSolicitudesVacaciones> getPeticionesVacaciones(String periodo, List<Integer> idsCiaEmpleados, List<Integer> idsEmpleadosManager, char estadoAbrev) throws IntranetException {
        checkDateNullOrEmpty(periodo);

        String[] fechas = periodo.split(" ");
        Date fechaInicio = Date.valueOf(fechas[0]);
        Date fechaFin = Date.valueOf(fechas[1]);

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();
        List<Integer> idsEmpleadosaConsultar = new ArrayList<>();
        List<Long> idsEstados = getIdsEstadosDeVacaciones(estadoAbrev); /* recuperamos los codigos de estado para la contulta */

       if(fechaInicio == null && fechaFin == null ) {
           try {
               throw new IntranetException(ErroresEnum.RANGE_PERIOT_NULL);
           } catch (IntranetException e) {
               e.printStackTrace();
           }
       }
       try{

           if(!idsCiaEmpleados.isEmpty()){  //Si hay filtro de empleados
               peticiones.addAll(solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsCiaEmpleados, fechaInicio, fechaFin, idsEstados));

           } else if(!idsEmpleadosManager.isEmpty()){ //Si se ha seleccionado uno o varios manager  en el filtro
                idsEmpleadosaConsultar.addAll(empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(idsEmpleadosManager)); //Carga empleados de manager a consultar
                if(!idsEmpleadosaConsultar.isEmpty()) { //Si los manager tienen empleados asociados
                   peticiones.addAll(solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees
                           (idsEmpleadosaConsultar, fechaInicio, fechaFin, idsEstados)); //Carga las peticiones de los empleados cargados anteriormente
               }
           }
           else{ //En el caso de no seleccionar ningún filtro, carga los datos de todos los empleados
               peticiones.addAll(solicitudesVacacionesRepository.findAllPeticionesOfAllEmployeesByDate(fechaInicio, fechaFin, idsEstados));
           }
       } catch (Exception e) {
           log.error(LOG_ERROR_RESPONSE,  e.getClass().getSimpleName(), e.getMessage());
           errorLog.error(ERROR_LOG_RESPONSE, Utilities.printStackTrace(e));
           throw e;
       }

        if (!peticiones.isEmpty()) { // si se han cargado datos
            return peticiones;
        }
        return Collections.emptyList();
    }

    private void checkDateNullOrEmpty(String periodo) throws IntranetException {
        if(periodo == null || periodo.isEmpty()) {
            throw new IntranetException(ErroresEnum.RANGE_PERIOT_NULL);
        }
    }

    @Override
    public List<VcSolicitudesVacaciones> getPeticionesVacacionesPL(String periodo, List<Integer> idsEmpleados, List<Integer> idsProyectos, char estadoAbrev) {
        //Si el usuario logueado no tiene rol de admin, devuelve error acceso denegado

        List<Long> idsEmp = new ArrayList<>();
        String[] fechas = periodo.split(" ");
        Date fInicio = Date.valueOf(fechas[0]);
        Date fFin = Date.valueOf(fechas[1]);
        /*revisar codigo*/
        List<Long> idsEstados = getIdsEstadosDeVacaciones(estadoAbrev);

        if (null == fechas[0] || null == fechas[1])
            return Collections.emptyList();


        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();
        if(!idsEmpleados.isEmpty()) {
            peticiones = solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsEmpleados, fInicio, fFin, idsEstados);
        }

        return peticiones;
    }

    @Override
    public List<VcSolicitudesVacaciones> getPeticionesVacacionesManager(String periodo, List<Integer> idsEmpleados,
                                                                        char estadoAbrev)  throws IntranetException {

        String[] fechas = periodo.split(" ");
        Date fechaInicio = Date.valueOf(fechas[0]);
        Date fechaFin = Date.valueOf(fechas[1]);


        List<Long> idsEstados = getIdsEstadosDeVacaciones(estadoAbrev);

        if (null == fechas[0] || null == fechas[1])
            {
                try {
                    throw new IntranetException(ErroresEnum.RANGE_PERIOT_NULL);
                } catch (IntranetException e) {
                    e.printStackTrace();
                }
            }

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();
        try{
            if(!idsEmpleados.isEmpty()){
                peticiones = solicitudesVacacionesRepository.findPeticionesByDateAndByEmployees(idsEmpleados, fechaInicio,
                        fechaFin, idsEstados);
            }
            } catch (Exception e) {
                log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
                errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
                throw e;
            }
            if (!peticiones.isEmpty()) {
                return peticiones;
        }
        return Collections.emptyList();
    }

    private List<VcSolicitudesVacaciones> filtrarPeticiones(List<VcSolicitudesVacaciones> auxPeticiones) {
        List<Long> idsRechazadoOCancelado = new ArrayList<>();
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones());//13L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones());//14L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones());//15L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());//17L

        List<VcSolicitudesVacaciones> peticiones = new ArrayList<>();
        for(VcSolicitudesVacaciones auxPeticion : auxPeticiones){
            if (auxPeticiones.isEmpty()){
                auxPeticiones.add(auxPeticion);
            } else{
                boolean add = true;
                for(VcSolicitudesVacaciones peticion : peticiones){
                    if(peticion.getFechaInicio().equals(auxPeticion.getFechaInicio()) && idsRechazadoOCancelado.contains(auxPeticion.getEstadoVacaciones().getEstado())){
                        add = false;
                    }
                }
                if(add){
                    peticiones.add(auxPeticion);
                }
            }
        }

        return peticiones;
    }

    @Override
    public List<EmEmpleados> getEmpleadosManager(List<Integer> idsEmpleados, Date fIni, Date fFin) {


        Integer userLoggedIn = SecurityUtils.getCurrentUserUidCia();
        List<Integer> listCurrentUser = new ArrayList<>();
        listCurrentUser.add(userLoggedIn);
        List<EmEmpleados> empleados;
        List<Integer> idsEmpManager =empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(listCurrentUser);

        if(idsEmpleados.isEmpty()){
            List<Integer> idsEmp;
            idsEmp = idsEmpManager;
            empleados = empleadosRepository.getAllActiveEmployeesOnDateRangeByIdCIa(idsEmp, fIni, fFin);
        } else{
            List<Integer> idsEmp = new ArrayList<>();
            for(Integer id : idsEmpleados){
                idsEmp.add(id.intValue());
            }
            empleados = empleadosRepository.getAllActiveEmployeesOnDateRangeByIdCIa(idsEmp, fIni, fFin);
        }

        return empleados;
    }

    @Override
    public ModelAndView RetornarModelAndView(String periodo, List<VcSolicitudesVacaciones> peticiones, char estadoAbrev) {

        String[] fechas = periodo.split(" ");
        Map<String, Object> mapa = new HashMap<>();
        mapa.put(FINICIO, Date.valueOf(fechas[0]));
        mapa.put(FFIN, Date.valueOf(fechas[1]));
        mapa.put(ESTADO, estadoAbrev);
        mapa.put(VALORES, peticiones);
        return new ModelAndView(peticionesVacacionesExcelView, mapa);
    }

    @Override
    public JSONObject serializaDiasVacacionesManager(List<EmEmpleados> empleados) {
        JSONObject objetoEmpleados = new JSONObject();

        try {
            JSONArray arrayEmpleados = new JSONArray();

            for (EmEmpleados empleado : empleados) {
                JSONObject objetoEmpleado = new JSONObject();

                objetoEmpleado.put("id", empleado.getIdCiaEmpleado());
                objetoEmpleado.put(NOMBRE, empleado.getNombre());
                objetoEmpleado.put(APELLIDO1, empleado.getPrimerApellido());
                objetoEmpleado.put(APELLIDO2, empleado.getSegundoApellido());


                objetoEmpleado.put(NOMBREM, empleado.getManager().getNombre());
                objetoEmpleado.put(APELLIDO1M, empleado.getManager().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2M, empleado.getManager().getSegundoApellido());

                objetoEmpleado.put("diasPasado", empleado.getDiasVacacionesPasado());
                objetoEmpleado.put("diasPressente", empleado.getDiasVacacionesPresente());
                objetoEmpleado.put("diasfuturo", empleado.getDiasVacacionesFuturo());

                arrayEmpleados.put(objetoEmpleado);
            }
            objetoEmpleados.put(EMPLEADOS, arrayEmpleados);

        } catch (JSONException jsone) {
            log.error(ERRORJSON, jsone);
        }
        return objetoEmpleados;
    }

    @Override
    public JSONObject serializaPeticionVacacionesPL(List<VcSolicitudesVacaciones> peticiones, List<PrEquiposTrabajo> proyectosEmpleados, Date fInicio, Date fFin) {
        Map<PrProyectos, Map<EmEmpleados, List<VcSolicitudesVacaciones>>> mapaPrEmpPeticiones = new LinkedHashMap<>();
        JSONObject objetoPeticiones = new JSONObject();
        LocalDate fInicioLocalD = fInicio.toLocalDate();
        LocalDate fFinLocalD = fFin.toLocalDate();

        proyectosEmpleados.forEach(pr -> {
            peticiones.forEach(pet -> {
                // si el empleado de la peticion y de la relacion proyecto-empleado son el mismo
                if (pet.getEmpleado().equals(pr.getEmpleado())) {
                    // existen tres casos:  1. el mapa contiene el proyecto pero no el empleado, 2. el mapa no contiene el proyecto
                    //                      3. el mapa contiene el proyecto y el empleado
                    // los casos 1 y 2 los controlamos en los ifs, y para los 3 acabamos insertando la peticion en el mapa
                    if (mapaPrEmpPeticiones.containsKey(pr.getProyecto())) {
                        if (!mapaPrEmpPeticiones.get(pr.getProyecto()).containsKey(pr.getEmpleado())) {
                            mapaPrEmpPeticiones.get(pr.getProyecto()).put(pr.getEmpleado(), new LinkedList<>());
                        }
                    } else {
                        mapaPrEmpPeticiones.put(pr.getProyecto(), new LinkedHashMap<>());
                        mapaPrEmpPeticiones.get(pr.getProyecto()).put(pr.getEmpleado(), new LinkedList<>());
                    }
                    // insertamos la peticion
                    mapaPrEmpPeticiones.get(pr.getProyecto()).get(pr.getEmpleado()).add(pet);
                }
            });
        });
        try {
            //
            JSONObject objetoJson = new JSONObject();
            for (Map.Entry<PrProyectos, Map<EmEmpleados, List<VcSolicitudesVacaciones>>> proyectos : mapaPrEmpPeticiones.entrySet()) {
                JSONObject objetoProyecto = new JSONObject();
                JSONArray arrayEmpleados = new JSONArray();
                objetoProyecto.put("id", proyectos.getKey().getIdProyecto());
                objetoProyecto.put(DESCRIPCION, proyectos.getKey().getNombre());
                //objetoProyecto.put(CLIENTE, proyectos.getKey().getCliente().getNombre());
                for (Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado : proyectos.getValue().entrySet()) {
                    JSONObject objetoEmpleado = new JSONObject();

                    objetoEmpleado.put("id", empleado.getKey().getIdCiaEmpleado());
                    objetoEmpleado.put(NOMBRE, empleado.getKey().getNombre());
                    objetoEmpleado.put(APELLIDO1, empleado.getKey().getPrimerApellido());
                    objetoEmpleado.put(APELLIDO2, empleado.getKey().getSegundoApellido());

                //Condigo pendiente de desarrollar
                 /*   objetoEmpleado.put(NOMBREM, empleado.getKey().getEmpleadoResponsable().getNombre());
                    objetoEmpleado.put(APELLIDO1M, empleado.getKey().getEmpleadoResponsable().getPrimerApellido());
                    objetoEmpleado.put(APELLIDO2M, empleado.getKey().getEmpleadoResponsable().getSegundoApellido());
                */
                    /* lista con los dias que se han pedido */
                    float sumaTotal = 0;
                    ArrayList<JSONArray> arrays = obtieneArrays(fInicioLocalD, fFinLocalD, empleado);

                    JSONArray arrayHoras = arrays.get(0);
                    JSONArray arrayEstados = arrays.get(1);

                    for(int i=0; i<arrayHoras.length(); i++){
                        if(arrayHoras.getInt(i) != 0){
                            sumaTotal++;
                            arrayHoras.put(i, 1);
                        }
                    }

                    arrayHoras.put(sumaTotal);
                    insertarPrimeroEnArray(arrayHoras, sumaTotal);
                    insertarPrimeroEnArrayString(arrayEstados, "");
                    objetoEmpleado.put("peticionesVacaciones", arrayHoras);
                    objetoEmpleado.put("estadoPeticiones", arrayEstados);
                    arrayEmpleados.put(objetoEmpleado);


                }
                objetoProyecto.put(EMPLEADOS, arrayEmpleados);
                objetoJson.put(proyectos.getKey().getIdProyecto().toString(), objetoProyecto);
            }

            objetoPeticiones.put(PROYECTOS, objetoJson);
        } catch (JSONException jsone) {
            log.error(ERRORJSON, jsone);
        }
        return objetoPeticiones;

    }

    @Override
    public JSONObject serializaPeticionVacacionesManager(List<VcSolicitudesVacaciones> peticiones, java.sql.Date fInicio, java.sql.Date fFin) {
        JSONObject objetoPeticiones = new JSONObject();

        Map<EmEmpleados, List<VcSolicitudesVacaciones>> mapaEmpleadoPeticiones;
        //esta parte lo que hace es meter en un mapa de mapas la informacion, para ordenarla por proyecto y empleado
        LocalDate fInicioLocalD = fInicio.toLocalDate();
        LocalDate fFinLocalD = fFin.toLocalDate();
        /* devolveremos la ingo del protecto 0 (id, descripcion y cliente) */
        PrProyectos proyecto0 = proyectoRepository.getProyecto0();
        mapaEmpleadoPeticiones = crearMapaPeticiones(peticiones);

        try {

            // en el objeto devolvere la info preparada para imprimir: proyecto, empleados y pet. vacaciones por cada empleado
            JSONObject objetoJson = new JSONObject();
            JSONObject objetoProyecto = new JSONObject();
            objetoProyecto.put("id", proyecto0.getIdProyecto());
            objetoProyecto.put(DESCRIPCION, proyecto0.getNombre());
            objetoProyecto.put(CLIENTE, proyecto0.getCliente().getNombre());

            JSONArray arrayEmpleados = new JSONArray();

            for (Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado : mapaEmpleadoPeticiones.entrySet()) {
                JSONObject objetoEmpleado = new JSONObject();

                objetoEmpleado.put("id", empleado.getKey().getIdCiaEmpleado());
                objetoEmpleado.put(NOMBRE, empleado.getKey().getNombre());
                objetoEmpleado.put(APELLIDO1, empleado.getKey().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2, empleado.getKey().getSegundoApellido());

                objetoEmpleado.put(NOMBREM, empleado.getKey().getManager().getNombre());
                objetoEmpleado.put(APELLIDO1M, empleado.getKey().getManager().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2M, empleado.getKey().getManager().getSegundoApellido());

                /* lista con los dias que se han pedido */
                float sumaTotal = 0;
                ArrayList<JSONArray> arrays = obtieneArrays(fInicioLocalD, fFinLocalD, empleado);

                JSONArray arrayHoras = arrays.get(0);
                JSONArray arrayEstados = arrays.get(1);

                for(int i=0; i<arrayHoras.length(); i++){
                    if(arrayHoras.getInt(i) != 0){
                        sumaTotal++;
                        arrayHoras.put(i, 1);
                    }
                }

                arrayHoras.put(sumaTotal);
                insertarPrimeroEnArray(arrayHoras, sumaTotal);
                insertarPrimeroEnArrayString(arrayEstados, "");
                objetoEmpleado.put("peticionesVacaciones", arrayHoras);
                objetoEmpleado.put("estadoPeticiones", arrayEstados);
                arrayEmpleados.put(objetoEmpleado);

            }
            objetoProyecto.put(EMPLEADOS, arrayEmpleados);
            objetoJson.put("0", objetoProyecto);
            objetoPeticiones.put(PROYECTOS, objetoJson);

        } catch (JSONException jsone) {
            log.error(ERRORJSON, jsone);
        }
        return objetoPeticiones;
    }


    @Override
    public JSONObject serializaPeticionVacaciones(List<VcSolicitudesVacaciones> peticiones, Date fInicio, Date fFin) {
        JSONObject objetoPeticiones = new JSONObject();

        Map<EmEmpleados, List<VcSolicitudesVacaciones>> mapaEmpleadoPeticiones = new LinkedHashMap<>();
        //esta parte lo que hace es meter en un mapa de mapas la informacion, para ordenarla por proyecto y empleado
        LocalDate fInicioLocalD = fInicio.toLocalDate();
        LocalDate fFinLocalD = fFin.toLocalDate();
        /* devolveremos la ingo del protecto 0 (id, descripcion y cliente) */
        PrProyectos proyecto0 = proyectoRepository.getProyecto0();
        for (VcSolicitudesVacaciones peti : peticiones) {
            EmEmpleados idEmpleadoAux = peti.getEmpleado();
            if(mapaEmpleadoPeticiones.containsKey(idEmpleadoAux)){
                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);
            }else{
                mapaEmpleadoPeticiones.put(idEmpleadoAux, new ArrayList<VcSolicitudesVacaciones>());
                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);
            }
        }
        try {
            // en el objeto devolvere la info preparada para imprimir: proyecto, empleados y pet. vacaciones por cada empleado
            JSONObject objetoJson = new JSONObject();
            JSONObject objetoProyecto = new JSONObject();
            objetoProyecto.put("id", proyecto0.getIdProyecto());
            objetoProyecto.put(DESCRIPCION, proyecto0.getNombre());
            objetoProyecto.put(CLIENTE, proyecto0.getCliente().getNombre());

            JSONArray arrayEmpleados = new JSONArray();

            for (Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado : mapaEmpleadoPeticiones.entrySet()) {
                JSONObject objetoEmpleado = new JSONObject();

                objetoEmpleado.put("id", empleado.getKey().getIdCiaEmpleado());
                objetoEmpleado.put(NOMBRE, empleado.getKey().getNombre());
                objetoEmpleado.put(APELLIDO1, empleado.getKey().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2, empleado.getKey().getSegundoApellido());


                objetoEmpleado.put(NOMBREM, empleado.getKey().getManager().getNombre());
                objetoEmpleado.put(APELLIDO1M, empleado.getKey().getManager().getPrimerApellido());
                objetoEmpleado.put(APELLIDO2M, empleado.getKey().getManager().getSegundoApellido());

                /* lista con los dias que se han pedido */
                float sumaTotal = 0;
                ArrayList<JSONArray> arrays = obtieneArrays(fInicioLocalD, fFinLocalD, empleado);

                JSONArray arrayHoras = arrays.get(0);
                JSONArray arrayEstados = arrays.get(1);

                for(int i=0; i<arrayHoras.length(); i++){
                    if(arrayHoras.getInt(i) != 0){
                        sumaTotal++;
                        arrayHoras.put(i, 1);
                    }
                }

                arrayHoras.put(sumaTotal);
                insertarPrimeroEnArray(arrayHoras, sumaTotal);
                insertarPrimeroEnArrayString(arrayEstados, "");
                objetoEmpleado.put("peticionesVacaciones", arrayHoras);
                objetoEmpleado.put("estadoPeticiones", arrayEstados);
                arrayEmpleados.put(objetoEmpleado);
            }
            objetoProyecto.put(EMPLEADOS, arrayEmpleados);
            objetoJson.put("0", objetoProyecto);
            objetoPeticiones.put(PROYECTOS, objetoJson);

        } catch (JSONException jsone) {
            log.error(ERRORJSON, jsone);
        }
        return objetoPeticiones;
    }

    @Override
    public List<Long> getIdsEstadosDeVacaciones(char estadoAbrev){
        List<Long> idsEstados = new ArrayList<>();

        /* recuperamos los codigos de estado para la contulta */
        if(estadoAbrev=='P'){
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones()); //PPL
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_MANAGER.getIdEstadoVacaciones()); //PM
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_RRHH.getIdEstadoVacaciones()); //PRRHH
            idsEstados.add((long) EstadoVacacionesEnum.DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones()); //DPRRHH
        } else if(estadoAbrev=='R'){
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_PL.getIdEstadoVacaciones()); //RPL
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones()); //RM
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones()); //RRRHH
        } else if(estadoAbrev=='V'){
            idsEstados.add((long) EstadoVacacionesEnum.VALIDADA.getIdEstadoVacaciones()); //Validado
        }  else if(estadoAbrev=='D'){
            idsEstados.add((long) EstadoVacacionesEnum.DISFRUTADA.getIdEstadoVacaciones()); //Disfrutado
        } else if(estadoAbrev=='C'){
            idsEstados.add((long) EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones()); //Cancelado
        } else { /* todos los estados */
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_PL.getIdEstadoVacaciones()); //PPL
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_MANAGER.getIdEstadoVacaciones()); //PM
            idsEstados.add((long) EstadoVacacionesEnum.PENDIENTE_RRHH.getIdEstadoVacaciones()); //PRRHH
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_PL.getIdEstadoVacaciones()); //RPL
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones()); //RM
            idsEstados.add((long) EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones()); //RRRHH
            idsEstados.add((long) EstadoVacacionesEnum.VALIDADA.getIdEstadoVacaciones()); //Validado
            idsEstados.add((long) EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones()); //Cancelado
            idsEstados.add((long) EstadoVacacionesEnum.DISFRUTADA.getIdEstadoVacaciones()); //Disfrutado
            idsEstados.add((long) EstadoVacacionesEnum.DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones()); //DPRRHH
        }

        return idsEstados;
    }
    /**
     * @param array JSONArray
     * @param suma  float
     */
    public void insertarPrimeroEnArray(JSONArray array, float suma) {
        try {
            int pos = 0;
            // este bucle es para mover todos los objetos una posicion
            for (int i = array.length(); i > pos; i--) {
                array.put(i, array.get(i - 1));
            }
            array.put(pos, suma);
        } catch (JSONException e) {
            log.error("ERROR", e);
        }
    }

    public void insertarPrimeroEnArrayString(JSONArray array, String primero) {
        try {
            int pos = 0;
            // este bucle es para mover todos los objetos una posicion
            for (int i = array.length(); i > pos; i--) {
                array.put(i, array.get(i - 1));
            }
            array.put(pos, primero);
        } catch (JSONException e) {
            log.error("ERROR", e);
        }
    }
    private ArrayList<JSONArray> obtieneArrays(LocalDate fInicioLocalD, LocalDate fFinLocalD, Map.Entry<EmEmpleados, List<VcSolicitudesVacaciones>> empleado) throws JSONException {
        JSONArray arrayHoras = new JSONArray();
        JSONArray arrayEstados = new JSONArray();
        List<Long> idsRechazadoOCancelado = new ArrayList<>();
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_PL.getIdEstadoVacaciones());//13L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_MANAGER.getIdEstadoVacaciones());//14L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.RECHAZADA_RRHH.getIdEstadoVacaciones());//15L
        idsRechazadoOCancelado.add((long) EstadoVacacionesEnum.CANCELADA.getIdEstadoVacaciones());//17L

        //Procedencia es la sede que se desea consultar 1 para Madrid 0 para Cuenca
        Integer procedencia = 1;
        EmEmpleados e = empleado.getKey();

        if(e.getIdOficina().equals(1)){
            procedencia=1;
        } else if(e.getIdOficina().equals(2)){
            procedencia=2;
        }

        int cont=0;
        for (LocalDate dia = fInicioLocalD; dia.isBefore(fFinLocalD.plusDays(1)); dia = dia.plusDays(1)) {
            //cada dia de la petición
            arrayHoras.put(0);
            arrayEstados.put("");
            for (VcSolicitudesVacaciones p : empleado.getValue()) {
                /* itero sobre las fechas de la peticion, ya que solo tiene f inicio y fin, y no del dia en si */
                for (LocalDate diaVacac = p.getFechaInicio().toLocalDate(); diaVacac.isBefore(p.getFechaFin().toLocalDate().plusDays(1)); diaVacac = diaVacac.plusDays(1)) {
                    /* si es el mismo dia lo introduzco en el array */
                    if (diaVacac.equals(dia)) {
                        if(arrayEstados.get(cont) !=""){
                            if (!idsRechazadoOCancelado.contains(p.getEstadoVacaciones().getIdEstadoVacaciones())){
                                if(calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia) == null){
                                    procedencia = 1;
                                }
                                arrayHoras.put(cont, calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia).doubleValue());//8 horas a mano, ver si puedo comparar con IH
                                //arrayHoras.put(cont, 8); //8 horas a mano, ver si puedo comparar con IH
                                arrayEstados.put(cont, p.getEstadoVacaciones().getEstado());
                            }
                        } else{
                            if(calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia) == null){
                                procedencia = 1;
                            }
                            arrayHoras.put(cont, calendarioRepository.HorasCalculadasProcedencia(Date.valueOf(diaVacac), procedencia).doubleValue()); //8 horas a mano, ver si puedo comparar con IH

                            arrayEstados.put(cont, p.getEstadoVacaciones().getEstado());
                        }
                        break;
                    }
                }
            }
            cont++;
        }

        ArrayList<JSONArray> arrays = new ArrayList<>();
        arrays.add(arrayHoras);
        arrays.add(arrayEstados);
        return arrays;
    }
    private Map<EmEmpleados, List<VcSolicitudesVacaciones>> crearMapaPeticiones(List<VcSolicitudesVacaciones> peticiones){
        Map<EmEmpleados, List<VcSolicitudesVacaciones>> mapaEmpleadoPeticiones = new LinkedHashMap<>();
        for (VcSolicitudesVacaciones peti : peticiones) {

            EmEmpleados idEmpleadoAux = peti.getEmpleado();
            if(mapaEmpleadoPeticiones.containsKey(idEmpleadoAux)){

                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);

            } else{
                mapaEmpleadoPeticiones.put(idEmpleadoAux, new ArrayList<VcSolicitudesVacaciones>());
                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);
            }
        }
        return mapaEmpleadoPeticiones;
    }



    /********************************************************************************************************************************************
     ********************************************************************************************************************************************
     ********************************************************************************************************************************************
     *****************************************************VALIDACIONES***************************************************************************
     ********************************************************************************************************************************************
     ********************************************************************************************************************************************
     */

    @Override
    public List<VcSolicitudesVacaciones> getValidateByPL(Integer idCiaPL) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getValidateByPL", userLoggedIn);

        try {
            List<VcSolicitudesVacaciones> listaSolicitudes = solicitudesVacacionesRepository.findSolicitudesPorPL(idCiaPL);

            return listaSolicitudes;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }
    @Override
    public List<VcSolicitudesVacaciones> getValidateByManager(List<Integer> empleados) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getValidateByManager", userLoggedIn);

        try {
            List<VcSolicitudesVacaciones> listaSolicitudes = new ArrayList<>();

            for (Integer idCiaEmpleado:empleados){
                List<VcSolicitudesVacaciones> listaAux = solicitudesVacacionesRepository.findByIdCiaEmpleado(idCiaEmpleado);

                listaSolicitudes.addAll(listaAux);
            }
            return listaSolicitudes;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<VcSolicitudesVacaciones> getValidateByRRHH() {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getValidateByRRHH", userLoggedIn);

        try {
            List<VcSolicitudesVacaciones> listaSolicitudes = solicitudesVacacionesRepository.findSolicitudesPorRRHH();

            return listaSolicitudes;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public boolean setHollidaysValidated(Integer idSolicitudesVacaciones, Integer idEstadoVacaciones, Integer idCiaUsuarioModi) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] setHollidaysValidated", userLoggedIn);

        try {
            solicitudesVacacionesRepository.updateEstadoVacaciones(idSolicitudesVacaciones, idEstadoVacaciones, idCiaUsuarioModi, null);
            return true;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public boolean setHollidaysRejected(Integer idSolicitudesVacaciones, Integer idEstadoVacaciones, Integer idCiaUsuarioModi, String descripcion) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] setHollidaysRejected", userLoggedIn);

        try {
            solicitudesVacacionesRepository.updateEstadoVacaciones(idSolicitudesVacaciones, idEstadoVacaciones, idCiaUsuarioModi, descripcion);
            return true;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public VcSolicitudesVacaciones getSolicitudesVacaciones(Integer idSolicitudesVacaciones) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getSolicitudesVacaciones", userLoggedIn);

        try {
            VcSolicitudesVacaciones emSolicitudesVacaciones = solicitudesVacacionesRepository.getOne(idSolicitudesVacaciones);
            return emSolicitudesVacaciones;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public boolean todoValidadoPL(Integer idSolicitudesVacaciones, Integer idProyecto) {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] getSolicitudesVacaciones", userLoggedIn);

        try {
            boolean todoValidado = true;
            solicitudesVacacionesRepository.updateEstadoSolicitudesProyecto(idSolicitudesVacaciones, idProyecto, 11);

            List<Integer> estados = solicitudesVacacionesRepository.findEstadosPorSolicitudes(idSolicitudesVacaciones);
            if(estados!=null){
                for (Integer est: estados){
                    if (est==10)
                        todoValidado=false;
                }
            }
            return todoValidado;
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }



}
