package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class EmpleadosServiceImpl implements EmpleadosService{

    private static final Logger log = LogManager.getLogger(EmpleadosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
    private static final String ERROR_LOG_RESPONSE = "[{}] - {}";

    @Autowired
    private EmpleadosRepository empleadosRepository;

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
    public List<EmEmpleados> getAllEmpleadosManagerById(Integer idManager) throws IntranetException {
        try {
            List<EmEmpleados> resultado = new ArrayList<>();
            List<Integer> idCias = empleadosRepository.findEmpleadoByIdCiaManager(idManager);
            for(Integer id:idCias){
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
            validateidManager(idManager);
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

    private void validateidManager(List<Integer> idManager) throws IntranetException{
        for(Integer id: idManager){
            if (id == null || id <0) {
                log.error("[{}] El id no puede ser null ni menor que 0. Lanzando {}",
                        SecurityUtils.getCurrentUserLogin(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_ID_CLIENT);
            }
        }
    }
}