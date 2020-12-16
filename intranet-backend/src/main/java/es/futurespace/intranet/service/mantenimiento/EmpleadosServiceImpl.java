package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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


    //SIRVE PARA OBTENER SOLO LOS MANAGERS
    public List<EmEmpleados> getAllManager() throws IntranetException {
        try {
            List<Integer> idCias = empleadosRepository.findIdManager();
            System.out.println(idCias);
            List<EmEmpleados> resultado = new ArrayList<>();
            List<EmEmpleados> aux = new ArrayList<>();

            for (Integer cadena : idCias) {
                aux.add(empleadosRepository.findByIdCiaEmpleado(cadena));
            }
            for(EmEmpleados em:aux){
                if(em.getFechaBaja()==null){
                    resultado.add(em);
                }
            }
            log.debug("[{}] Managers.size = {}",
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

    @Override
    public Map<String,List<EmEmpleados>> getAllEmpleadoPorManager(List<EmEmpleados> Manager) throws IntranetException {
        try {
            List<Integer> idManager = new ArrayList<>();
            List<Integer> idsEmpleadoManager = new ArrayList<>();
            List<EmEmpleados> empleados = new ArrayList<>();
            for (EmEmpleados e : Manager) {
                idManager.add(e.getIdCiaEmpleado());
            }
            idsEmpleadoManager = empleadosRepository.empleadosDeManagers(idManager);
            //Map to separate the employees for managers
            Map<String, List<EmEmpleados>> mapEmpleados = new TreeMap<>();
            List<EmEmpleados> resultado = new ArrayList<>();

            //Carga el Mapa clave (Id- IdCia del manager) valor : (lista de empleados a su cargo)
            for (Integer ciaMan : idsEmpleadoManager) {
                for (EmEmpleados emp : empleados) {
                    if (ciaMan.equals(emp.getIdCiaManager())) {
                        resultado.add(emp);
                    }
                }
                //clave del mapa, que es el manager
                String auxmanager = ciaMan.toString() + " - " + empleadosRepository.findByIdCiaEmpleado(ciaMan).getNombre()
                        + " " + empleadosRepository.findByIdCiaEmpleado(ciaMan).getPrimerApellido()
                        + " " + empleadosRepository.findByIdCiaEmpleado(ciaMan).getSegundoApellido();
                mapEmpleados.put(auxmanager, resultado);
                resultado = new ArrayList<>();
            }
            return mapEmpleados;
        }catch (Exception e) {
            log.error("[{}] {} : {}", SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error("[{}] - {}", SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }
}