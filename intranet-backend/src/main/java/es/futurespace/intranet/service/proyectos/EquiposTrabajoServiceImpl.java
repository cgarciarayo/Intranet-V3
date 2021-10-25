package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmRolesEmpleado;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.Mail;
import es.futurespace.intranet.utils.definitions.MailConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static es.futurespace.intranet.exception.ErroresEnum.*;
import static es.futurespace.intranet.utils.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.Constants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_VALIDADOR;


/** Clase que implementa los metodos de la interfaz EquiposTrabajo (metodos relacionados con los equipos de trabajo de un proyecto) */
@Service
public class EquiposTrabajoServiceImpl implements EquiposTrabajoService {

    // Constantes de clase
    private static final Logger log = LogManager.getLogger(EquiposTrabajoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String PROJECT_NOT_EXIST = "[{}] - Project with code {} does not exist.";

    private final EquiposTrabajoRepository equiposTrabajoRepository;

    private final ProyectoRepository proyectoRepository;

    private final EmpleadosRepository empleadosRepository;

    @Autowired
    public EquiposTrabajoServiceImpl (EquiposTrabajoRepository equiposTrabajoRepository,
                                      ProyectoRepository proyectoRepository,
                                      EmpleadosRepository empleadosRepository){
        this.equiposTrabajoRepository = equiposTrabajoRepository;
        this.proyectoRepository = proyectoRepository;
        this.empleadosRepository = empleadosRepository;
    }



    /**
     * Metodo para guardar el equipo de trabajo de un proyecto
     * @param empleadosList - empleados que forman parte del equipo de trabajo
     * @param idProyecto - id de proyecto
     * @return lista de correos a enviar a cada empleado
     * @throws IntranetException si ocurre alguna excepcion
     */
    public List<Mail> saveEquipoTrabajo(List<EmEmpleados> empleadosList, Integer idProyecto) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();

        try {
            validateEquiposTrabajo(empleadosList, idProyecto);
            log.info("[{}] - Saving list of employees assigned as workteam in project {}",userLogged, idProyecto);

            PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
            List<Mail> correos = new ArrayList<>();

            for (EmEmpleados empleado : empleadosList) {
                correos.add(createWorkTeam(empleado, proyecto));
            }
            return correos;

        } catch (IntranetException e){
            throw e;
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLogged, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para actualizar el equipo de trabajo de un proyecto
     * @param empleadosNuevos - empleados que forman parte del equipo de trabajo
     * @param idProyecto - id de proyecto
     * @return lista de correos a enviar a cada empleado
     * @throws IntranetException si ocurre alguna excepcion
     */
    public List<Mail> updateEquipoTrabajo(List<EmEmpleados> empleadosNuevos, Integer idProyecto) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();

        try{
            validateEquiposTrabajo(empleadosNuevos, idProyecto);
            log.info("[{}] - Updating list of employees assigned as workteam in project {}",userLogged, idProyecto);

            PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
            List <Integer> idEmpleadosViejosEquipoTrabajo = equiposTrabajoRepository.getIdCiaEmpleadosById(idProyecto);
            List<Mail> correos = new ArrayList<>();

            // Recorre la lista de empleados nuevos y los que no pertenezcan al equipo de trabajo los añade
            for(EmEmpleados empleado : empleadosNuevos){
                if(!idEmpleadosViejosEquipoTrabajo.contains(empleado.getIdCiaEmpleado())){
                    correos.add(createWorkTeam(empleado, proyecto));
                }
            }

            // Recorre la lista de empleados del equipo de trabajo y los que ya no deben estar los borra
            for(Integer idCiaEmpleadoViejo : idEmpleadosViejosEquipoTrabajo){
                boolean encontrado = false;
                for(EmEmpleados empleadoNuevo : empleadosNuevos){
                    if (idCiaEmpleadoViejo.equals(empleadoNuevo.getIdCiaEmpleado())) {
                        encontrado = true;
                        break;
                    }
                }
                if(!encontrado) equiposTrabajoRepository.delete(equiposTrabajoRepository
                        .findByIdCiaEmpleadoAndIdProyecto(idCiaEmpleadoViejo, proyecto.getIdProyecto()));
            }

            return correos;
        } catch (IntranetException e){
            throw e;
        } catch (Exception e){
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLogged, Utilities.printStackTrace(e));
            throw e;
        }

/*
        /*Siempre vamos a recibir al menos un id en equipo de trabajo, porque no se puede guardar un proyecto sin
         * incorporar al equipo al PL.
         * Desde el front, siempre vamos a recibir los empleados que queremos que estén el proyecto, por lo que, lo
         * que hubiese antes nos va a dar igual. Siempre vamos a gaurdar el conjunto de empleados que se reciban.*/
/*
        List<Integer> idEquipostrabajo = new ArrayList<>();
        for (EmEmpleados emp : equipoTrabajo){
            idEquipostrabajo.add(id.getIdEquipoTrabajo());
        }

        List<EmEmpleados> empleadosNuevos = empleadosRepository.findEmpleadosfromWorkTeam(idEquipostrabajo);
        List<PrEquiposTrabajo> empleadosProyecto = equiposTrabajoRepository.findByIdProyecto(idProyecto);
        List<EmEmpleados> empleadosAnteriores = equiposTrabajoRepository.findByIdEmpleadosDelProyecto(idProyecto);
        PrProyectos proyecto2 = proyectoRepository.findProyectoById(idProyecto);

        //Si alguno de los que ya estaban asignados al proyecto, no está en la lista nueva
        //lo eliminamos
        for (PrEquiposTrabajo ep: empleadosProyecto) {
            try{
                //Si hay más de una asignación de un idEmp para ese idPro, saltará la excepción.
                if(!empleadosNuevos.contains(ep.getEmpleado())){
                    log.info("Desasignamos al empleado {} del proyecto {}", ep.getEmpleado().getIdCiaEmpleado(), ep.getProyecto().getIdProyecto());
                    equiposTrabajoRepository.delete(ep);
                }
            } catch (IncorrectResultSizeDataAccessException nure){
                //Si un empleado se ha guardado varias veces, lo eliminamos
                log.warn("Se ha encontrado el empleado {} asignado varias veces al proyecto {}", ep.getEmpleado().getIdEmpleado(), ep.getProyecto().getIdProyecto());
                equiposTrabajoRepository.delete(ep);
                throw nure;
            }
        }
        //ya tenemos la lista del equipo de trabajo nuevo, ahora tenemos que añadir los datos necesarios a los nuevos empleados
        for(PrEquiposTrabajo et: empleadosProyecto){
            for (EmEmpleados nuevo : empleadosNuevos) {
                if (!empleadosAnteriores.contains(nuevo) && et.getEmpleado().getIdCiaEmpleado().equals(nuevo.getIdCiaEmpleado())) {
                    // dar de alta
                    PrEquiposTrabajo equiposTrabajo = new PrEquiposTrabajo();
                    equiposTrabajo.setEmpleado(nuevo);
                    equiposTrabajo.setProyecto(proyecto2);
                    equiposTrabajo.setFechaInicio(et.getFechaInicio());
                    equiposTrabajo.setFechaFin(et.getFechaFin());
                    equiposTrabajo.setDedicacion(et.getDedicacion());
                    equiposTrabajo.setFechaAlta(new Date(System.currentTimeMillis()));
                    equiposTrabajo.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

                    String texto_subject = String.format(MailConstants.PROYECTO_IMPUTADO_SUBJECT,proyecto2.getIdProyecto(),proyecto2.getNombre());
                    String texto_body = String.format(MailConstants.PROYECTO_IMPUTADO_BODY,proyecto2.getNombre(),proyecto2.getIdProyecto());

                    correos.add(new Mail(nuevo.getEmail(), "", texto_subject, texto_body));
                    equiposTrabajoRepository.saveAndFlush(equiposTrabajo);
                }
            }
        }
        //Si en la lista recibida, hay empleados que no estaban antes, los agregamos
        return correos;
        */
    }

    @Override
    public List<PrEquiposTrabajo> findByIds(List<Integer> idsProyectos, String userLogged) throws IntranetException {
        try{
            for(Integer idProyecto : idsProyectos){
                validateProyecto(idProyecto, userLogged);
            }
            return equiposTrabajoRepository.findById(idsProyectos);
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<PrProyectos> getAllProjectsAssignedEmployeeSinceDate(Integer idCiaEmpleado, Date fechaInicio) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try{
            validateIdCiaEmpleado(idCiaEmpleado, userLogged);
            return equiposTrabajoRepository.findProjectsByIdCiaEmpleadoAndDate(idCiaEmpleado, fechaInicio);
        }
        catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLogged, Utilities.printStackTrace(e));
            throw e;
        }
    }

    private Mail createWorkTeam(EmEmpleados empleado, PrProyectos proyecto) {
        PrEquiposTrabajo equipoTrabajo = new PrEquiposTrabajo();
        equipoTrabajo.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
        equipoTrabajo.setEmpleado(empleado);
        equipoTrabajo.setIdProyecto(proyecto.getIdProyecto());
        equipoTrabajo.setProyecto(proyecto);
        equipoTrabajo.setFechaAlta(new Date(System.currentTimeMillis()));
        equipoTrabajo.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
        equipoTrabajo.setDedicacion(0);

        equiposTrabajoRepository.saveAndFlush(equipoTrabajo);

        String textoSubject = String.format(MailConstants.PROYECTO_IMPUTADO_SUBJECT,proyecto.getIdProyecto(),proyecto.getNombre());
        String textoBody = String.format(MailConstants.PROYECTO_IMPUTADO_BODY,proyecto.getNombre(),proyecto.getIdProyecto());

        return new Mail(empleado.getEmail(), "", textoSubject, textoBody);
    }

    /////////////////////////////VALIDACIONES\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para validar que los empleados que se han asignado como validadores son válidos
     * @param empleadosList empleados que se han elegido para el equipo de trabajo de un proyecto
     * @param idProyecto proyecto al que se van a asignar los empleados
     * @throws IntranetException si no se cumple alguna de las validaciones
     */
    private void validateEquiposTrabajo(List<EmEmpleados> empleadosList, @NotNull Integer idProyecto) throws IntranetException{
        String userLogged = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoAValidar;
        Date currentDate = Date.valueOf(LocalDate.now());

        log.info("[{}] - Validation of workteam for project {} has been started",userLogged,idProyecto);

        validateProyecto(idProyecto, userLogged);

        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);

        if(proyecto.getFechaInicio() == null || proyecto.getFechaFin() == null){
            log.error("[{}] any date is null. Throwing {}",
                    userLogged, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DATES);
        }

        if(!empleadosList.isEmpty()) {
            for (EmEmpleados empleado : empleadosList) {
                validateIdCiaEmpleado(empleado.getIdCiaEmpleado(), userLogged);
                empleadoAValidar = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaEmpleado());

                if (empleadoAValidar.getFechaBajaCia() != null && empleadoAValidar.getFechaBajaCia().getTime() < currentDate.getTime()) {
                    log.info("[{}] - Employee with code {} has been discharged an can not be validator for project {}",
                            userLogged, empleadoAValidar.getIdCiaEmpleado(), idProyecto);

                    log.info("[{}] - Validation of workteam for project {} has not been passed correctly", userLogged,
                            idProyecto);
                    throw new IntranetException(PROJECT_WORKTEAM_IS_DISCHARGED);
                }
            }
        }
    }

    private void validateIdCiaEmpleado(Integer idCiaEmpleado, String userLogged) throws IntranetException {
        if(idCiaEmpleado==null){
            log.error("[{}] idCiaEmpleado is null. Throwing {}",
                    userLogged, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        if(empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado) ==null){
            log.error("[{}] idCiaEmpleado is not valid. Throwing {}",
                    userLogged, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_EMPLOYEE);
        }
    }

    private void validateProyecto(Integer idProyecto, String userLogged) throws IntranetException {
        if (proyectoRepository.getProyectoById(idProyecto)==null){
            log.info(PROJECT_NOT_EXIST, userLogged, idProyecto);
            throw new IntranetException(INVALID_ID_PROYECT);
        }
    }
}
