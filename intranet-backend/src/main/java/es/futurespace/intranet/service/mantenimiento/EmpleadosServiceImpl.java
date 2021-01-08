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
import java.util.*;

@Service
public class EmpleadosServiceImpl implements EmpleadosService{

    private static final Logger log = LogManager.getLogger(EmpleadosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";

    @Autowired
    private EmpleadosRepository empleadosRepository;

    @Autowired
    private  EmpleadosPorManagerExcelView empleadosDeManagerExcelView;

    //////////////////////////////////////////////////revisado\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    public List<EmEmpleados> getAllEmployees (boolean actives){

        List<EmEmpleados> empleados;

        try{
            if(actives){
                empleados = empleadosRepository.getAllEmpleadosActives();
            }else {
                empleados = empleadosRepository.findAll();
            }
        }catch (Exception e){
            log.error("Error getting list of employees", e);
            throw e;
        }
        return empleados;
    }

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



    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////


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

    public EmEmpleados newEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn ){
        try {
            empleado.setIdCiaUsuarioAlta(userUidCia);
            empleadosRepository.save(empleado);

            log.info("Employee created");
            return empleado;
        }catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    public EmEmpleados updateEmployee(EmEmpleados empleado, Integer userUidCia, String userLoggedIn)
            throws IntranetException {
        try{
            Integer idCiaEmpleado = empleado.getIdCiaEmpleado();
            EmEmpleados employeeToUdpate = getEmployeeToUpdate(idCiaEmpleado);

            if(employeeToUdpate != null){

                //validateEmployee(empleado,userLoggedIn);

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

                empleadosRepository.updateEmployee(idCiaEmpleado, tarjeta, horasSemanales, fechaAltaCia, fechaBajaCia,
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

    private EmEmpleados getEmployeeToUpdate(Integer idCiaEmpleado) throws IntranetException {
        EmEmpleados employeeAux;
        EmEmpleados employeeToUpdate = null;
        try {
            employeeAux = empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado);
            if (employeeAux != null){
                employeeToUpdate = employeeAux;
            }
        } catch (Exception e){
            log.error("Employee not found. Send ID:{}", idCiaEmpleado, e);
            throw new IntranetException(ErroresEnum.DOCUMENT_NOT_FOUND);
        }
        return employeeToUpdate;
    }

    ////////////////////////////////////////////////Empleados de manager////////////////////////////////////////////////////////


    /**
     * Obtenemos todos los manager de la base de datos
     * @return empleados manager
     * @throws IntranetException
     */
    public List<EmEmpleados> getAllManager() throws IntranetException {
        try {
            List<EmEmpleados> managers = empleadosRepository.findEmpleadosWithIdRol(6);
            System.out.println(managers);
            log.debug("[{}] Managers.size = {}",
                    SecurityUtils.getCurrentUserLogin(),
                    managers.size());
            if (log.isTraceEnabled()) {
                managers.forEach(e -> log.trace("[{}] {}", SecurityUtils.getCurrentUserLogin(), e));
            }
            return managers;
        }catch (Exception e) {
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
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
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * devuelve todos los empleados de los manager seleccionados
     * @param idManager lista de los ids de los managers
     * @return lista de todos los empleados de esos managers
     * @throws IntranetException
     */

    @Override
    public Map<Integer,List<EmEmpleados>> getAllEmpleadoPorManager(List<Integer> idManager) throws IntranetException {
        try {
            List<Integer> idEmpleado;
            List<EmEmpleados> empleados = new ArrayList<>();
            List<Integer> todosEmpleados =new ArrayList();
            //validateidManager(idManager);
            for(Integer idManagers: idManager ){
                idEmpleado=empleadosRepository.findEmpleadoByIdCiaManager(idManagers);
                for(Integer idUnManager: idEmpleado){
                    todosEmpleados.add(idUnManager);
                }
            }
            //cargamos los id de los managers
            for(Integer id: todosEmpleados){
                empleados.add(empleadosRepository.findByIdCiaEmpleado(id));
            }
            //Map to separate the employees for managers
            Map<Integer, List<EmEmpleados>> mapEmpleados = new TreeMap<>();
            List<EmEmpleados> resultado=new ArrayList<>();
            List<EmEmpleados> aux=new ArrayList<>();

            //Carga el Mapa clave (Id- IdCia del manager) valor : (lista de empleados a su cargo)
            for (Integer ciaMan : idManager) {
                for (EmEmpleados emp : empleados) {
                    if (emp.getIdCiaManager().equals(ciaMan)) {
                        aux.add(emp);
                    }
                }
                mapEmpleados.put(ciaMan, aux);
                aux= new ArrayList<>();
            }
            return mapEmpleados;
        }catch (Exception e) {
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    public ModelAndView getEmpleadosIdDeManagerExcelView(List<Integer> idsEmpleadosManager, HttpServletResponse response){
        List<Integer> idMan = new ArrayList<>();
        List<Integer> idsEmpManager=new ArrayList<>();
        List<EmEmpleados> listaTodosManager;

        Integer user = SecurityUtils.getCurrentUserUidCia();

        if (user == null) {
            return null;
        }

        if (!idsEmpleadosManager.isEmpty()) { //Si se ha filtrado por algún manager
            for (Integer id : idsEmpleadosManager) {
                idMan.add(empleadosRepository.findByIdCiaEmpleado(id).getIdCiaEmpleado()); // carga los ID de los manager
            }
        }else{ //En el caso de no filtrar por ningún manager, se devuelven todos.
            listaTodosManager = empleadosRepository.findEmpleadosWithIdRol(6); //Carga los idCia de todos los manager
            for(EmEmpleados e: listaTodosManager){
                idsEmpManager.add(e.getIdCiaEmpleado());
            }
            for (Integer id : idsEmpManager) {
                idMan.add(empleadosRepository.findByIdCiaEmpleado(id).getIdCiaEmpleado()); // carga los ID de todos los manager
            }
        }
        List <Integer> idEmpleadosaux;
        List <Integer> idEmpleados= new ArrayList<>();
        List<EmEmpleados> empleados = new ArrayList<>() ;
        for(Integer id: idMan){
            idEmpleadosaux=empleadosRepository.findEmpleadoByIdCiaManager(id);
            for(Integer idEmpleado: idEmpleadosaux){
                idEmpleados.add(idEmpleado);
            }
        }
        for(Integer idEmpleado: idEmpleados){
            empleados.add(empleadosRepository.findByIdCiaEmpleado(idEmpleado));
        }
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("manager", idMan);
        mapa.put("empleados", empleados);

        response.setHeader("Content-Disposition", "attachment; filename=\"empleadosPorManager.xls\"");
        return new ModelAndView(empleadosDeManagerExcelView, mapa);
    }


    ////////////////////////////////////////////// Validaciones \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    // Pendiente de implementar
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

        if(tarjeta == null && fechaBajaCia != null){
            log.error("[{}] card is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }

        if(horasSemanales == null){
            log.error("[{}] card is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }

        if(fechaAltaCia == null){
            log.error("[{}] card is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }
        if(nombre == null){
            log.error("[{}] name is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }
        if(primerApellido == null){
            log.error("[{}] surname is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }

        if(email == null){
            log.error("[{}] email is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }

        if(idPuesto == null){
            log.error("[{}] position id is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }

        if(idOficina == null){
            log.error("[{}] office id is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.OFFICE_ID_NULL);
        }


    }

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

}