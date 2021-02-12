package es.futurespace.intranet.service.mantenimiento.empleados;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.excel.EmpleadosPorManagerExcelView;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.RolesService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

@Service
public class EmpleadosServiceImpl implements EmpleadosService{

    // Constantes de clase
    private static final Logger log = LogManager.getLogger(EmpleadosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";
    private static final String CREATE = "create";
    private static final String UPDATE = "update";
    private static final String CONFIRM = "confirm";

    @Autowired
    private EmpleadosRepository empleadosRepository;

    @Autowired
    private RolesService rolesService;

    @Autowired
    private  EmpleadosPorManagerExcelView empleadosDeManagerExcelView;

    /**
     * Método que obtiene la lista de empleados activos o no activos dependiendo se la vista*
     * (*) En caso de que la llamada se haga desde una vista diferente al panel de "mantenimiento de empleados",
     * los datos que se mandan de un empleado son: idCia, nombre, apellidos e email
     * @param active indica si se deben mostrar solo los activos
     * @param originView indica desde que vista se realiza la petición para, en función de esta, mandar los datos
     *                   de los empleados capados o no.
     * @return devuelve una lista de empleados según las condiciones de la petición
     */
    public List<EmEmpleados> getAllEmployees (boolean active, String originView){

        List<EmEmpleados> empleados;

        try{
            // Obtiene los empleados activos desde la vista de mantenimiento "Empleados"
            if(active && originView.equals("empleados")){
                empleados = empleadosRepository.getAllActiveEmployees();

            // Obtiene los empleados activos con campos campados desde cualquier otra vista
            } else if(active) {
                empleados = empleadosRepository.getAllActiveEmployeesLimited();

            // Obtiene todos los empleados, activos y no activos
            } else {
                empleados = empleadosRepository.findAll();
            }
        }catch (Exception e){
            log.error("Error getting list of employees", e);
            throw e;
        }
        return empleados;
    }

    // TODO: Terminar de ajustar método, logs y javadoc
    public List<EmEmpleados> getAllActiveEmployeesOnDateRange(Date fechaInicio, Date fechaFin, Integer userUidCia,
                                                              String userLoggedIn){
        List<EmEmpleados> empleados;

        try{
            empleados = empleadosRepository.getAllActiveEmployeesOnDateRangeLimited(fechaInicio, fechaFin);

        } catch (Exception e){
            log.error("",e);
            throw e;
        }

        return empleados;
    }

    /**
     * Método para obtener un empleado a partir de su idCia
     * @param idCiaEmpleado idCia del empleado que se quieres obtener
     * @return devuelve el empleado solicitado
     */
    public EmEmpleados findEmpleadoByIdCia(Integer idCiaEmpleado){

        EmEmpleados empleado = null;

        try{
            if(idCiaEmpleado != null){
                empleado = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado);
            }
        }catch (Exception e){
            log.error("Error getting list of employees", e);
            throw e;
        }
        return empleado;
    }

    /**
     * Método para dar de alta un nuevo empleado y asignarle el rol por defecto "ROLE_USER"
     * @param empleado objeto con los datos del empleado
     * @param userUidCia idCia del usuario que realiza la petición
     * @param userLoggedIn nombre de usuario que realiza la petición
     * @return devuelve el empleado guardado
     * @throws IntranetException excepción que salta cuando se validan los campos del empleado
     */
    @Transactional
    public EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn )
            throws IntranetException {
        try {
            Integer idCiaNuevoEmpleado = empleado.getIdCiaEmpleado();
            // Comprueba que no exista previamente un empleado con ese idCia
            boolean empleadoExiste = employeeExists(idCiaNuevoEmpleado, CREATE);

            // Realiza la operación de guardado si el empleado no existe previamente
            if(!empleadoExiste){
                // Valida que no haya nulos en los campos obligatorios
                validateEmployee(empleado, CREATE, userLoggedIn);
                // Añade el idCia del usuario que realiza el alta
                empleado.setIdCiaUsuarioAlta(userUidCia);
                /* Comprueba si al nuevo empleado se le han incluido días de vacaciones y
                 de ser así, se suman al contador "diasVacacionesTotal"
                 */
                Integer diasVacacionesPresente = empleado.getDiasVacacionesPresente();
                if(diasVacacionesPresente > 0 ){
                    empleado.setDiasVacacionesTotal(diasVacacionesPresente);
                } else {
                    empleado.setDiasVacacionesTotal(0);
                }
                empleadosRepository.save(empleado);

                log.info("Employee created");
            }
            // Comprueba que el nuevo empleado ya se ha guardado
            boolean empleadoCreado = employeeExists(idCiaNuevoEmpleado, CONFIRM);

            if(empleadoCreado){
                // Parámetros necesarios para asignarle el rol por defecto
                Integer idRoleRoleUser = 8;
                List<Integer> listaNuevoEmpleado = new ArrayList<>();
                listaNuevoEmpleado.add(idCiaNuevoEmpleado);

                // Le asigna el rol por defecto "ROLE_USER"
                rolesService.addRoleToEmpleados(idRoleRoleUser,listaNuevoEmpleado,userLoggedIn);
            }

            return empleado;
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método para actualizar los datos de un empleado
     * @param empleado Objeto con los datos a actualizar
     * @param userUidCia idCia del usuario que realiza la petición
     * @param userLoggedIn nombre de usuario que realiza la petición
     * @return devuelve el empleado actualizado
     * @throws IntranetException excepción que se lanza en las validaciones de los campos de empleado
     */
    public EmEmpleados updateEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn)
            throws IntranetException {
        try{
            // idCia del empleado que se va a actualizar
            Integer idCiaEmpleadoActualizado = empleado.getIdCiaEmpleado();
            // Comprueba que el empleado a actualizar exista
            boolean empleadoExiste = employeeExists(idCiaEmpleadoActualizado, UPDATE);

            if(empleadoExiste){
                // Valida que no haya nulos en los campos obligatorios
                validateEmployee(empleado, UPDATE, userLoggedIn);

                String tarjeta = empleado.getTarjeta();
                BigDecimal horasSemanales = empleado.getHorasSemanales();
                Date fechaAltaCia = empleado.getFechaAltaCia();
                Date fechaBajaCia = empleado.getFechaBajaCia();
                String nombre = empleado.getNombre();
                String primerApellido = empleado.getPrimerApellido();
                String segundoApellido = empleado.getSegundoApellido();
                String email = empleado.getEmail();
                Integer idPuesto = empleado.getIdPuesto();
                Integer idOficina = empleado.getIdOficina();
                boolean excluidoNotificaciones = empleado.isExcluidoNotificaciones();
                Integer idCiaManager = empleado.getIdCiaManager();
                Integer diasVacacionesPasado = empleado.getDiasVacacionesPasado();
                boolean vacacionesPasadoNoCaducan = empleado.isVacacionesPasadoNoCaducan();
                Integer diasVacacionesPresente = empleado.getDiasVacacionesPresente();
                Integer diasVacacionesFuturo = empleado.getDiasVacacionesFuturo();

                empleadosRepository.updateEmployee(idCiaEmpleadoActualizado, tarjeta, horasSemanales, fechaAltaCia,
                        fechaBajaCia, nombre, primerApellido, segundoApellido, email, idPuesto, idOficina,
                        excluidoNotificaciones, idCiaManager, diasVacacionesPasado, vacacionesPasadoNoCaducan,
                        diasVacacionesPresente, diasVacacionesFuturo, userUidCia);

                log.info("Employee updated");
            }
            return empleado;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que comprueba si un empleado ya existe y dependiendo de la operación, realiza una acción.
     * Operación de alta: Si el idCia ya existe, lanza una excepción. Si no existe, devuelve "false" y continúa
     *                    el proceso de alta
     * Operación de actualización: Si el idCia ya existe, devuelve "true" y continúa con el proceso de actualización.
     *                             En caso de que el idCia no exista, salta una excepción
     * @param idCiaEmpleado idCia del Empleado que se da de alta o actualiza
     * @param operation operación que se está realizando en la comprobación: alta o actualización de un empleado
     * @return devuelve true o false en función del resultado y de la operación
     * @throws IntranetException excepción que salta cuando no se encuentra
     */
    private boolean employeeExists(Integer idCiaEmpleado, String operation) throws IntranetException {
        EmEmpleados empleadoExistente;
        boolean empleadoExiste = false;
        try {
            empleadoExistente = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado);
            if (empleadoExistente != null && (operation.equals(UPDATE) || operation.equals(CONFIRM))) {
                empleadoExiste = true;
                log.info("employee found");
            } else if (empleadoExistente == null && operation.equals(CREATE)) {
                log.info("the company id: {} is free", idCiaEmpleado);
            } else if(empleadoExistente != null && operation.equals(CREATE)) {
                throw new IntranetException(ErroresEnum.ID_CIA_ALREADY_EXISTS);
            } else {
                throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
            }
        } catch (Exception e){
            if(operation.equals(UPDATE)){
                log.error("employee not found. Send ID:{}", idCiaEmpleado, e);
            } else{
                log.error("employee company id:{} already exists", idCiaEmpleado, e);
            }
            throw e;
        }
        return empleadoExiste;
    }

    //////////////////////////////////////////////// Puestos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para obtener los empleados con un puesto determinado
     * @param idPuesto id del puesto por el que se ha filtrado
     * @return devuelve una lista con los empleados que tienen ese puesto
     */
    public List<EmEmpleados> findEmpleadoByIdPuesto (Integer idPuesto){

        List<EmEmpleados> empleados;

        try {
            empleados = empleadosRepository.findEmpleadoByIdPuesto(idPuesto);

        }catch (Exception e) {
            log.error("Error getting list of employees with position id:{}",idPuesto, e);
            throw e;
        }

        return empleados;
    }

    //////////////////////////////////////////////// Roles \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Metodo para obtener un listado de empleados con el idRol indicado
     * @param idRol id del rol del que obtener el listado de empleados que lo contengan
     * @return listado de EmEmpleados con el idRol solicitado
     */
    @Override
    public List<EmEmpleados> findEmpleadosWithIdRol(Integer idRol) {
        List<EmEmpleados> empleados;

        try {
            empleados = empleadosRepository.findEmpleadosWithIdRol(idRol);

        }catch (Exception e) {
            log.error("Error getting list of employees with role id:{}",idRol, e);
            throw e;
        }

        return empleados;
    }

    @Override
    public List<EmEmpleados> getAllActiveEmployeesOnDateRangeByIdCIa(List<Integer> idsCiaEmpleados, Date fechaInicio, Date fechaFin) {
        try {
            List<EmEmpleados> empleados = empleadosRepository.getAllActiveEmployeesOnDateRangeByIdCIa(idsCiaEmpleados, fechaInicio, fechaFin);
            log.debug("[{}] empleados.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    empleados.size());
            return empleados;
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<Integer> findIdsCiaEmpleadoManagerByIdCiaManager(List<Integer> idsCiaManagers) {
        try {
            List<Integer> idCiaEmpleados = empleadosRepository.findIdsCiaEmpleadoManagerByIdCiaManager(idsCiaManagers);
            log.debug("[{}] empleados.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    idCiaEmpleados.size());
            return idCiaEmpleados;
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }


    /////////////////////////////////////////// Empleados de manager \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Metodo para obtener todos los managers que tienen algun empleado a su cargo en ese momento
     * @return empleados manager
     */
    public List<EmEmpleados> getAllManager()  {
        try {
            List<EmEmpleados> managers = empleadosRepository.findManagersWithEmployees();
            System.out.println(managers);
            log.debug("[{}] Managers.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    managers.size());
            if (log.isTraceEnabled()) {
                managers.forEach(e -> log.trace("[{}] {}", SecurityUtils.getCurrentUserLogin(), e));
            }
            return managers;
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    public List<EmEmpleados> getAllActiveEmployeesOnDateRangeByManager (Date fechaInicio, Date fechaFin,
                                                                        List<Integer> idsCiaManagers){

        List<EmEmpleados> empleadosDeManager;

        empleadosDeManager = empleadosRepository.findEmployeesByIdCiaManagerOnDateRange
                (fechaInicio, fechaFin, idsCiaManagers);


        return empleadosDeManager;
    }



    /**
     * devuelve todos los empleados de los manager seleccionados, y en caso de no seleccionar niguno, de vuelve los empleados de todos los managers activos
     * @param idCiaManagers lista de los ids de los managers
     * @return lista de todos los empleados de esos managers
     * @throws IntranetException
     */
    @Override
    public Map<Integer,List<EmEmpleados>> getAllEmpleadoPorManager(List<Integer> idCiaManagers) throws IntranetException {
        try {
            String user=SecurityUtils.getCurrentUserLogin();
            validateExistingManager(idCiaManagers,user);
            List<EmEmpleados> empleados;
            List<Integer> idCiaMan=new ArrayList<>();
            List<EmEmpleados> auxManagers;
            //Map to separate the employees for managers
            Map<Integer, List<EmEmpleados>> mapEmpleados = new TreeMap<>();
            List<EmEmpleados> aux=new ArrayList<>();

            if(idCiaManagers.isEmpty()){
                auxManagers=empleadosRepository.findManagersWithEmployees();
                for(EmEmpleados e:auxManagers){
                    idCiaMan.add(e.getIdCiaEmpleado());
                }
            }
            else{
                idCiaMan=idCiaManagers;
            }
            empleados=empleadosRepository.findEmpleadoByIdCiaManager(idCiaMan);
            //Carga el Mapa clave (Id- IdCia del manager) valor : (lista de empleados a su cargo)
            for (Integer id : idCiaMan) {
                for (EmEmpleados emp : empleados) {
                    if (emp.getIdCiaManager().equals(id)) {
                        aux.add(emp);
                    }
                }
                mapEmpleados.put(id, aux);
                aux= new ArrayList<>();
            }
            return mapEmpleados;
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Método que crea el excel para descargar con todos los empleados por manager
     * @param idsEmpleadosManager Lista con los IdCia de lo managers que queremos obtener la información
     * @param response respuesta del servidor al crear el excel
     * @return Excel con una lista de los empleados por manager
     */
    public ModelAndView getEmpleadosIdDeManagerExcelView(List<Integer> idsEmpleadosManager, HttpServletResponse response){
       try{
           List<Integer> idMan = new ArrayList<>();
           List<EmEmpleados> listaEmpleados;

           if (!idsEmpleadosManager.isEmpty()) { //Si se ha filtrado por algún manager
               idMan=idsEmpleadosManager;
               listaEmpleados=empleadosRepository.findEmpleadoByIdCiaManager(idsEmpleadosManager);
           }else{ //En el caso de no filtrar por ningún manager, se devuelven todos.
               idMan=empleadosRepository.findAllIdCiaManagersActive();
               listaEmpleados = empleadosRepository.findEmpleadoByIdCiaManager(idMan);
           }

           Map<String, Object> mapa = new HashMap<>();
           mapa.put("manager",idMan);
           mapa.put("empleados", listaEmpleados);

           response.setHeader("Content-Disposition", "attachment; filename=\"empleadosPorManager.xls\"");
           return new ModelAndView(empleadosDeManagerExcelView, mapa);

        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }

    }

    ////////////////////////////////////////////// Vacaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\


    /**
     * Actualiza los campos de diasVacacionesPasado y diasVacacionesPresente del empleado dado por su idCiaEmpleado
     * Dichos campos se estableceran de la siguiente forma:
     * diasVacacionesPasado = diasVacacionesPasado - consumePastDays
     * diasVacacionesPresente = diasVacacionesPresente - consumedPresentDays
     * @param idCiaEmpleado no puede ser null y debe existir en BD
     * @param consumedPastDays si es null o menor que 0, se establece a 0, no puede ser < 0
     * @param consumedPresentDays si es null, se establece a 0, no puede ser < 0
     * @return EmEmpleados empleado con los contadores de vacaciones actualizados
     * @throws IntranetException EMPLOYEE_NOT_FOUND, EXCEEDED_NUMBER_VACATION_DAYS_REQUESTED, NEGATIVE_VACATION_DAYS
     */
    @Transactional
    @Override
    public EmEmpleados updateVacationDaysEmployee(Integer idCiaEmpleado, Integer consumedPastDays, Integer consumedPresentDays) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info("[{}] updateVacationDaysEmployee( idCia: {}, consumedPastDays: {}, consumedPresenDays: {})",
                userLoggedIn, idCiaEmpleado, consumedPastDays, consumedPresentDays);

        try {
            /* Validate input params */
            if(findEmpleadoByIdCia(idCiaEmpleado) == null){
                log.error("[{}] Employee with idCia:{} not found. Throwing {}",
                        userLoggedIn, idCiaEmpleado, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
            }

            Integer pendingPastDays = Optional.ofNullable(empleadosRepository.findPastVacationDaysEmployee(idCiaEmpleado))
                    .orElse(0);
            Integer pendingPresentDays = Optional.ofNullable(empleadosRepository.findPresentVacationDaysEmployee(idCiaEmpleado))
                    .orElse(0);
            consumedPastDays = Optional.ofNullable(consumedPastDays).orElse(0);
            consumedPresentDays = Optional.ofNullable(consumedPresentDays).orElse(0);

            if(pendingPastDays<0 || pendingPresentDays<0 || consumedPastDays<0 || consumedPresentDays<0){
                log.error("[{}] Vacation days cannot be negative; input values:[{}, {}, {}, {}]. Throwing {}",
                        userLoggedIn, pendingPastDays, pendingPresentDays, consumedPastDays, consumedPresentDays, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.NEGATIVE_VACATION_DAYS);
            }

            /* Check the update calling is valid */
            validateVacationDaysUpdate(consumedPastDays, pendingPastDays,
                    consumedPresentDays, pendingPresentDays);

            /* Calculate new value for past and present vacation days */
            Integer updatedPastDays = pendingPastDays - consumedPastDays;
            Integer updatedPresentDays = pendingPresentDays - consumedPresentDays;

            /* Saving new values in the employee*/
            empleadosRepository.updatePastVacationdaysEmployee(idCiaEmpleado, updatedPastDays);
            empleadosRepository.updatePresentVacationdaysEmployee(idCiaEmpleado, updatedPresentDays);

            return empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado);
        }
        catch (Exception e){
            log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    public Integer findNumTotalVacationsAvailableByEmpleado() {
        Integer numVacationsAvailable;
        Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();
        try {
            numVacationsAvailable = empleadosRepository.findTotalVacationDaysEmployee(idCiaEmpleado);
        } catch (Exception e) {
            log.error("Error getting num vacations available employees");
            throw e;
        }
        return numVacationsAvailable;
    }

    public Integer findNumPendingVacationsByEmpleado() {
        Integer pendinVacations;
        Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();
        try {
            pendinVacations = empleadosRepository.findPresentVacationDaysEmployee(idCiaEmpleado);
        } catch (Exception e) {
            log.error("Error getting num vacations consumed employees");
            throw e;
        }
        return pendinVacations;
    }

    public List<Integer> getEmpleadosByManager(Integer idCiaManager) throws IntranetException {
        List<Integer> listaEmpleados;
        try {
            listaEmpleados = empleadosRepository.findIdCiaEmpleadoByIdCiaManager(idCiaManager);
        } catch (Exception e) {
            log.error("Error getting idCiaEmpleado by idCiaManager");
            throw e;
        }
        return listaEmpleados;
    }

    ////////////////////////////////////////////// Validaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para comprobar que los campos obligatorios para dar de alta o actualizar un empleado no llegan nulos y
     * que el email no esté siendo utilizado  en un empleado activo
     * @param empleado objeto con los datos del empleado
     * @param operation indica si es la validación de un alta o una modificación
     * @param userLoggedIn nombre de usuario que realiza la petición
     * @throws IntranetException excepción lanzada cuando un campo llega nulo
     */
    private void validateEmployee (EmEmpleados empleado, String operation, String userLoggedIn) throws IntranetException{

        Integer idCiaEmpleado = empleado.getIdCiaEmpleado();
        BigDecimal horasSemanales = empleado.getHorasSemanales();
        Date fechaAltaCia = empleado.getFechaAltaCia();
        Date fechaBajaCia = empleado.getFechaBajaCia();
        String nombre = empleado.getNombre();
        String primerApellido = empleado.getPrimerApellido();
        String email = empleado.getEmail();
        Integer idPuesto = empleado.getIdPuesto();
        Integer idOficina = empleado.getIdOficina();
        Integer idCiaManager = empleado.getIdCiaManager();

        if(horasSemanales == null){
            log.error("[{}] hours per week is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.HOURS_PER_WEEK_NULL);
        }

        if(fechaAltaCia == null){
            log.error("[{}] card is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EMPLOYEE_JOINING_DATE_NULL);
        }

        if(fechaBajaCia != null){
            LocalDate fechaBaja = fechaBajaCia.toLocalDate();
            LocalDate fechaAlta = fechaAltaCia.toLocalDate();

            if( fechaBaja.isBefore(fechaAlta)) {
                log.error("[{}] company leaving date is before company joining date. Throwing {}",
                        userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_COMPANY_LEAVING_DATE);
            }
        }

        if(nombre == null){
            log.error("[{}] name is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.NAME_NULL);
        }
        if(primerApellido == null){
            log.error("[{}] surname is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.SURNAME_NULL);
        }

        if(email == null){
            log.error("[{}] email is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EMAIL_NULL);
        }
        // Valida que el email no esté siendo utilizado en un empleado activo
        else {
            List<Object> listaEmailsEmpleadosActivos = new ArrayList<>();

            // Obtiene la lista de emails de empleados activos para el alta
            if(operation.equals(CREATE)){
                listaEmailsEmpleadosActivos = empleadosRepository.getEmailsListOfActivesEmployees();
            }
            /* Obtiene la lista de emails de empleados activos para la actualización, excluyendo el que
            hay  guardado previamente antes de la actualización.

            Esto evita que se dé un falso positivo cuando se va a actualizar un empleado
             */
            else if (operation.equals(UPDATE)){
                listaEmailsEmpleadosActivos =
                        empleadosRepository.getEmailsListOfActivesEmployeesExceptIdCiaEmpleado(idCiaEmpleado);
            }

            boolean emailExiste = listaEmailsEmpleadosActivos.contains(email);

            if(emailExiste){
                log.error("[{}] email already exists. Throwing {}",
                        userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.EMAIL_ALREADY_EXISTS);
            }
        }

        if(idPuesto == null){
            log.error("[{}] position id is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.POSITION_ID_NULL);
        }

        if(idOficina == null){
            log.error("[{}] office id is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }

        if(idCiaManager == null){
            log.error("[{}] office id is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_CIA_MANAGER_NULL);
        }
    }
    private void validateExistingManager(List<Integer> idsCiaManagers, String userLoggedIn) throws IntranetException{
        List<EmEmpleados> todosManagers= empleadosRepository.findEmpleadosWithIdRol(6);
        List<Integer> managers=new ArrayList<>();
        for(EmEmpleados e:todosManagers){
            managers.add(e.getIdCiaEmpleado());
        }
        for(Integer id: idsCiaManagers){
            if(!managers.contains(id)){
                log.error("[{}] manager id is not valid. Throwing {}",
                        userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_ID_MANAGER);
            }
        }
    }

    private void validateVacationDaysUpdate(int consumedPastDays, Integer pendingPastDays,
                                            int consumedPresentDays, Integer pendingPresentDays) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        if(pendingPastDays - consumedPastDays < 0 || pendingPresentDays - consumedPresentDays < 0){
            log.error("[{}] Error calculatign vacacation days. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.EXCEEDED_NUMBER_VACATION_DAYS_REQUESTED);
        }
    }
}