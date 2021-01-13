package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.excel.EmpleadosPorManagerExcelView;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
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

    @Autowired
    private EmpleadosRepository empleadosRepository;

    @Autowired
    private  EmpleadosPorManagerExcelView empleadosDeManagerExcelView;

    /**
     * Método que obtiene la lista de empleados activos o no activos dependiendo se la vista*
     * (*) En caso de que la llamada se haga desde una vista diferente al panel de "mantenimiento de empleados",
     * los datos que se mandan de un empleado son: idCia, nombre, apellidos e email
     * @param actives indica si se deben mostrar solo los activos
     * @param originView indica desde que vista se realiza la petición para, en función de esta, mandar los datos
     *                   de los empleados capados o no.
     * @return devuelve una lista de empleados según las condiciones de la petición
     */
    public List<EmEmpleados> getAllEmployees (boolean actives, String originView){

        List<EmEmpleados> empleados;

        try{
            // Obtiene los empleados activos desde la vista de mantenimiento "Empleados"
            if(actives && originView.equals("empleados")){
                empleados = empleadosRepository.getAllEmpleadosActives();

            // Obtiene los empleados activos con campos campados desde cualquier otra vista
            } else if(actives) {
                empleados = empleadosRepository.getAllEmpleadosActivesLimited();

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

    // TODO: Hacer método transaccional y añadir rol base. Rollback en caso de que algo falle.
    /**
     * Método para dar de alta un nuevo empleado
     * @param empleado objeto con los datos del empleado
     * @param userUidCia idCia del usuario que realiza la petición
     * @param userLoggedIn nombre de usuario que realiza la petición
     * @return devuelve el empleado guardado
     * @throws IntranetException excepción que salta cuando se validan los campos del empleado
     */
    public EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn )
            throws IntranetException {
        try {
            boolean empleadoExiste = employeeExists(empleado.getIdCiaEmpleado(), CREATE);

            if(!empleadoExiste){
                validateEmployee(empleado, userLoggedIn);
                empleado.setIdCiaUsuarioAlta(userUidCia);
                empleadosRepository.save(empleado);

                log.info("Employee created");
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
                validateEmployee(empleado,userLoggedIn);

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
                Integer diasVacaciones = empleado.getDiasVacaciones();
                Integer diasVacacionesPasado = empleado.getDiasVacacionesPasado();
                Integer diasVacacionesFuturo = empleado.getDiasVacacionesFuturo();

                empleadosRepository.updateEmployee(idCiaEmpleadoActualizado, tarjeta, horasSemanales, fechaAltaCia, fechaBajaCia,
                        nombre, primerApellido, segundoApellido, email, idPuesto, idOficina, excluidoNotificaciones,
                        idCiaManager, diasVacaciones, diasVacacionesPasado, diasVacacionesFuturo, userUidCia);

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
            if (empleadoExistente != null && operation.equals(UPDATE)) {
                empleadoExiste = true;
                log.info("employee to update found");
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
    /////////////////////////////////////////// Empleados de manager \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Obtenemos todos los manager de la base de datos
     * @return empleados manager
     * @throws IntranetException
     */
    public List<EmEmpleados> getAllManager() throws IntranetException {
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

    /**
     * Devuelve todos los empleados de un manager por el id de manager
     * @param idManager idCia del maanger
     * @return lista de empleados de ese manager
     * @throws IntranetException
     */
    @Override
    public List<EmEmpleados> getAllEmpleadosManagerById(List<Integer> idManager) throws IntranetException {
        try {
            String user=SecurityUtils.getCurrentUserLogin();
            validateExistingManager(idManager,user);
            List<EmEmpleados> resultado = new ArrayList<>();
            for(Integer id:idManager){
                resultado.add(empleadosRepository.findByIdCiaEmpleado(id));
            }

            log.debug("[{}] Empleado.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    resultado.size());
            if (log.isTraceEnabled()) {
                resultado.forEach(e -> log.trace("[{}] {}", SecurityUtils.getCurrentUserLogin(), e));
            }
            return resultado;
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    // TODO: repasar método, hay una variable que nunca se usa. Repasar si son necesarios los bucles for
    /**
     * devuelve todos los empleados de los manager seleccionados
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
            }
            else{
                empleados=empleadosRepository.findEmpleadoByIdCiaManager(idCiaManagers);
                //Carga el Mapa clave (Id- IdCia del manager) valor : (lista de empleados a su cargo)
                for (Integer ciaMan : idCiaManagers) {
                    for (EmEmpleados emp : empleados) {
                        if (emp.getIdCiaManager().equals(ciaMan)) {
                            aux.add(emp);
                        }
                    }
                    mapEmpleados.put(ciaMan, aux);
                    aux= new ArrayList<>();
                }
            }
            return mapEmpleados;
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    // TODO: Encapsularlo en un try/catch y controlar las excepciones
    public ModelAndView getEmpleadosIdDeManagerExcelView(List<Integer> idsEmpleadosManager, HttpServletResponse response){
        List<Integer> idsCiaManagers;
        List<EmEmpleados> listaEmpleados;

        if (!idsEmpleadosManager.isEmpty()) { //Si se ha filtrado por algún manager
            listaEmpleados=empleadosRepository.findEmpleadoByIdCiaManager(idsEmpleadosManager);
        }else{ //En el caso de no filtrar por ningún manager, se devuelven todos.
            idsCiaManagers=empleadosRepository.findAllIdCiaManagersActive();
            listaEmpleados = empleadosRepository.findEmpleadoByIdCiaManager(idsCiaManagers);
        }

        Map<String, Object> mapa = new HashMap<>();
        mapa.put("empleados", listaEmpleados);

        response.setHeader("Content-Disposition", "attachment; filename=\"empleadosPorManager.xls\"");
        return new ModelAndView(empleadosDeManagerExcelView, mapa);
    }

    ////////////////////////////////////////////// Vacaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    public Integer findNumTotalVacationsAvailableByEmpleado() {
        Integer numVacationsAvailable;
        Integer idCiaEmpleado = SecurityUtils.getCurrentUserUidCia();
        try {
            numVacationsAvailable = empleadosRepository.findVacationsTotalAvailableEmployee(idCiaEmpleado);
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
            pendinVacations = empleadosRepository.findNumPendingVacationsEmployee(idCiaEmpleado);
        } catch (Exception e) {
            log.error("Error getting num vacations consumed employees");
            throw e;
        }
        return pendinVacations;
    }


    ////////////////////////////////////////////// Validaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para comprobar que los campos obligatorios para dar de alta o actualizar un empleado no llegan nulos
     * @param empleado objeto con los datos del empleado
     * @param userLoggedIn nombre de usuario que realiza la petición
     * @throws IntranetException excepción lanzada cuando un campo llega nulo
     */
    private void validateEmployee (EmEmpleados empleado, String userLoggedIn) throws IntranetException{

        String tarjeta = empleado.getTarjeta();
        BigDecimal horasSemanales = empleado.getHorasSemanales();
        Date fechaAltaCia = empleado.getFechaAltaCia();
        Date fechaBajaCia = empleado.getFechaBajaCia();
        String nombre = empleado.getNombre();
        String primerApellido = empleado.getPrimerApellido();
        String email = empleado.getEmail();
        Integer idPuesto = empleado.getIdPuesto();
        Integer idOficina = empleado.getIdOficina();
        Integer idCiaManager = empleado.getIdCiaManager();

        if(tarjeta == null && fechaBajaCia == null){
            log.error("[{}] card is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.CARD_NULL);
        }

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
        List<EmEmpleados> todosManagers= empleadosRepository.findManagersWithEmployees();
        List<Integer> managers=new ArrayList<>();
        for(EmEmpleados e:todosManagers){
            managers.add(e.getIdCiaEmpleado());
        }
        if(idsCiaManagers == null){
            log.error("[{}] manager id is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_CIA_MANAGER_NULL);
        }
        for(Integer id: idsCiaManagers){
            if(!managers.contains(id)){
                log.error("[{}] manager id is not valid. Throwing {}",
                        userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_ID_MANAGER);
            }
        }

    }
}