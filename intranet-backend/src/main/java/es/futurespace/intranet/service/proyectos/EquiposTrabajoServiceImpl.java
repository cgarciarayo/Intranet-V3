package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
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

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import static es.futurespace.intranet.exception.ErroresEnum.INVALID_ID_PROYECT;
import static es.futurespace.intranet.utils.Constants.ERROR_LOG_RESPONSE;
import static es.futurespace.intranet.utils.Constants.LOG_ERROR_RESPONSE;


/** Clase que implementa los metodos de la interfaz EquiposTrabajo (metodos relacionados con los equipos de trabajo de un proyecto) */
@Service
public class EquiposTrabajoServiceImpl implements EquiposTrabajoService {

    // Constantes de clase
    private static final Logger log = LogManager.getLogger(EquiposTrabajoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String PROJECT_NOT_EXIST = "[{}] - Project with code {} does not exist. Can not get " +
            "its validators";;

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
     * Obtener una lista de ProyectosEmpleados asignados al proyecto introducido por parametros
     * @param idProyecto - id del proyecto
     * @return lista de los equipos de trabajo que estén trabajando en ese proyecto*/
    public List<PrEquiposTrabajo> findByIds(List<Integer> idProyecto,String userLoggedIn) throws IntranetException {
        try{
            validateListIdProyectoNotNull(idProyecto,userLoggedIn);
            return equiposTrabajoRepository.findById(idProyecto);
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Obtener una lista de Empleado asignados al proyecto introducido por parametros
     * @param idProyecto id del proyecto que queremos obtener el equipo de trbaajo asignado
     * @param userLoggedIn datos del ususario que realiza la consulta
     * @return lista de empleados asignados a ese proyecto
     * @throws IntranetException
     */
    public List<EmEmpleados> getEmpleadoPorProyecto(Integer idProyecto,String userLoggedIn) throws IntranetException {
        try {
            validateIdProyectoNotNull(idProyecto,userLoggedIn);
            return equiposTrabajoRepository.getEmpleadosDelProyectoById(idProyecto);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Obtener una lista de ids de proyecto de proyectos con empleado asignado
     * */
    public List<Integer> empleadosProyectoIdOnly(){
        List<Integer> proyectos = new ArrayList<>();
        try {
            proyectos = equiposTrabajoRepository.getCountEmpleadosProyecto();
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
        return proyectos;
    }

    /**
     * Metodo para obtener los idCias de los empleados en un proyecto
     * @param idProyecto id del proyecto
     * @param userLoggedIn lista de empleados asignados a ese proyecto
     * @return lista de id del equipo de trabajo del proyecto
     * @throws IntranetException
     */
    public List<Integer> getIdByIdEmpleadosDelProyecto(Integer idProyecto,String userLoggedIn) throws IntranetException{
        try{
            validateIdProyectoNotNull(idProyecto,userLoggedIn);
            return equiposTrabajoRepository.getIdCiaEmpleadosById(idProyecto);

        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * metodo que devuelve los esquipos de trabajo de un proyecto
     * @param idProyecto id del proyecto
     * @param userLoggedIn lista de empleados asignados a ese proyecto
     * @return lista con los equipos de trabajo del proyecto
     * @throws IntranetException
     */
   public  List<PrEquiposTrabajo> findByIdProyecto(Integer idProyecto,String userLoggedIn) throws IntranetException{
       try{
           validateIdProyectoNotNull(idProyecto,userLoggedIn);
           return equiposTrabajoRepository.findById(idProyecto);

       }catch (Exception e) {
           log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
           errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
           throw e;
       }
   }

    /**
     * Obtiene un objeto ProyectosEmpleados por id de empleado y proyecto
     * @param idCiaEmpleado - id empleado
     * @param idProyecto - id proyecto
     * @return - Objeto ProyectosEmpleados
     */
    public PrEquiposTrabajo findByIdEmpleadoAndIdProyecto(Integer idCiaEmpleado, Integer idProyecto,String userLoggedIn) throws IntranetException{
        try{
            validateIdProyectoNotNull(idProyecto,userLoggedIn);
            validateIdCiaEmpleado(idCiaEmpleado,userLoggedIn);
            return equiposTrabajoRepository.findByIdEmpleadoAndIdProyecto(idCiaEmpleado, idProyecto);
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    public void saveEquipoTrabajo(List<EmEmpleados> empleadosList, Integer idProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
        List<Mail> correos = new ArrayList<>();

        // TODO comprobar validaciones
        validateIdProyectoNotNull(idProyecto, userLoggedIn);

        if (proyectoRepository.getProyectoById(idProyecto)==null){
            log.info(PROJECT_NOT_EXIST, userLoggedIn, idProyecto);
            throw new IntranetException(INVALID_ID_PROYECT);
        }

        if(empleadosList.isEmpty()){
            log.info("[{}] - List of validators to save for project {} is empty, any validator will be register",
                    userLoggedIn,idProyecto);
        } else {
            for (EmEmpleados empleado : empleadosList) {
                PrEquiposTrabajo equipoTrabajo = new PrEquiposTrabajo();
                equipoTrabajo.setEmpleado(empleado);
                equipoTrabajo.setProyecto(proyecto);
                equipoTrabajo.setFechaInicio(proyecto.getFechaInicio());
                equipoTrabajo.setFechaFin(proyecto.getFechaFin());
                equipoTrabajo.setFechaAlta(new Date(System.currentTimeMillis()));
                equipoTrabajo.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

                String textoSubject = String.format(MailConstants.PROYECTO_IMPUTADO_SUBJECT, proyecto.getIdProyecto(), proyecto.getNombre());
                String textoBody = String.format(MailConstants.PROYECTO_IMPUTADO_BODY, proyecto.getNombre(), proyecto.getIdProyecto());

                correos.add(new Mail(empleado.getEmail(), "", textoSubject, textoBody));
                equiposTrabajoRepository.saveAndFlush(equipoTrabajo);
            }
        }
    }

        /**
         * Metodo para asignar el equipo de trabajo a un proyecto
         * @param empleadosList - empleados que forman parte del equipo de trabajo
         * @param idProyecto - id de proyecto
         * @return correo a enviar
         * @throws IntranetException
         */
    public List<Mail> updateEquipoTrabajo(List<EmEmpleados> empleadosList, Integer idProyecto) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
        List<PrEquiposTrabajo> equiposTrabajoList = equiposTrabajoRepository.findById(idProyecto);
        List<EmEmpleados> empleadosEquipoTrabajo = equiposTrabajoRepository.getEmpleadosDelProyectoById(idProyecto);
        List<Mail> correos = new ArrayList<>();

        // TODO comprobar validaciones
        validateIdProyectoNotNull(idProyecto,userLoggedIn);
        validateIdProyect(equiposTrabajoList,idProyecto,userLoggedIn);

        for(PrEquiposTrabajo et: equiposTrabajoList){
            validateEquipoTrabajo(et,userLoggedIn);
        }

        for(EmEmpleados empleado : empleadosList){
            if(!empleadosEquipoTrabajo.contains(empleado)){
                PrEquiposTrabajo equipoTrabajo = new PrEquiposTrabajo();
                equipoTrabajo.setEmpleado(empleado);
                equipoTrabajo.setProyecto(proyecto);
                equipoTrabajo.setFechaInicio(proyecto.getFechaInicio());
                equipoTrabajo.setFechaFin(proyecto.getFechaFin());
                equipoTrabajo.setFechaAlta(new Date(System.currentTimeMillis()));
                equipoTrabajo.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

                String textoSubject = String.format(MailConstants.PROYECTO_IMPUTADO_SUBJECT,proyecto.getIdProyecto(),proyecto.getNombre());
                String textoBody = String.format(MailConstants.PROYECTO_IMPUTADO_BODY,proyecto.getNombre(),proyecto.getIdProyecto());

                correos.add(new Mail(empleado.getEmail(), "", textoSubject, textoBody));
                equiposTrabajoRepository.saveAndFlush(equipoTrabajo);
            }
        }
        return correos;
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

    /** Obtiene una lista de los empleados que no han imputado al proyecto
     * @param idProyecto  - ide de proyecto
     * @param  fechaInicio- fecha de inicio del empleado en el proyecto
     * @param fechaFin- fecha fin del empleado en el proyecto
     * @return - Lista de empleados*/
    public List<EmEmpleados> getEmpleadosNoHanImputadoAlProyecto (Integer idProyecto ,Date fechaInicio,Date fechaFin,String userLoggedIn) throws IntranetException {
        try{
        validateDates(fechaInicio,fechaFin,userLoggedIn);
        validateIdProyectoNotNull(idProyecto,userLoggedIn);

        //Lista de empleados que están vinculados al proyecto
        List<Integer> empleadosEnProyecto = getIdByIdEmpleadosDelProyecto(idProyecto,userLoggedIn);


        //Carga de empleados que han imputado al proyecto en los periodos que pasamos como parametro
        List<Integer> empNoHanImputadoprImputado = equiposTrabajoRepository.findIdCiaempleadoInProyectoWithFInicioAndFFin(idProyecto, fechaInicio, fechaFin);
        List<EmEmpleados> empDeProyectoSinImputar = new ArrayList<>();
        //Carga en la lista los empleados que no han imputado al proyecto
        for (Integer idemp : empleadosEnProyecto) {
            //Si la lista de empleados que no han imputado al proyecto no contiene a los empleados que pertenecen al proyecto, se agregan a la lista de pendientes.
            if (!empNoHanImputadoprImputado.contains(idemp)) {
                empDeProyectoSinImputar.add(empleadosRepository.findByIdCiaEmpleado(idemp));
            }
        }
            return empDeProyectoSinImputar;
        }catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<Integer> findByIdEmpleado(Integer userLoggedIn, Date valueOf) {
        try{
            return equiposTrabajoRepository.findIdProjectByIdEmpleadoAndDate(userLoggedIn,valueOf);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }

    }

    /**
     * Devuelve una lista de los proyectos en los que se encuentra el empleado dado por su idCia a partir de la fechaInicio
     * @param idCiaEmpleado IdCia del empleado a obtener sus proyetos
     * @param fechaInicio Fecha a partir de la cual se quiere buscar
     * @return List<PrProyectos> Lista de proyectos en los que se encuentra el empleado
     */
    @Override
    public List<PrProyectos> getAllProjectsAssignedEmployeeSinceDate(Integer idCiaEmpleado, Date fechaInicio) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            validateIdCiaEmpleado(idCiaEmpleado, userLoggedIn);
            validateDates(fechaInicio,fechaInicio,userLoggedIn);

            return equiposTrabajoRepository.findProjectsByIdEmpleadoAndDate(idCiaEmpleado, fechaInicio);
        }
        catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG_RESPONSE, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /////////////////////////////VALIDACIONES\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Validación de que el equipo de trabajo que queremos modificar se corresponde con el proyecto que queremos modificar
     * @param equipoTrabajo equipo de trbajo con los empleados que añadimos
     * @param idproyecto proyecto que queremos asignar un equipo
     * @param userLoggedIn nombre de la persona que está realizando la acción
     * @throws IntranetException
     */
    private void validateIdProyect(List<PrEquiposTrabajo> equipoTrabajo, Integer idproyecto, String userLoggedIn)  throws IntranetException{
        boolean idCorrecto=false;
        for(PrEquiposTrabajo et:equipoTrabajo){
            idCorrecto=et.getProyecto().getIdProyecto().equals(idproyecto);
        }
        if(!idCorrecto){
            log.error("[{}] idProyecto is not valid. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(INVALID_ID_PROYECT);
        }
        if (idproyecto == null) {
            log.error("[{}] idProyecto is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(INVALID_ID_PROYECT);

        }
    }

    private void validateEquipoTrabajo(PrEquiposTrabajo equiposTrabajo,String userLoggedIn) throws IntranetException {
        Integer idCiaEmpleado = equiposTrabajo.getEmpleado().getIdCiaEmpleado();
        Integer idProyecto= equiposTrabajo.getProyecto().getIdProyecto();
        java.util.Date fechaAlta = equiposTrabajo.getFechaAlta();
        Date fechaInicio=equiposTrabajo.getFechaInicio();
        Date fechaFin=equiposTrabajo.getFechaFin();
        Integer dedicacion=equiposTrabajo.getDedicacion();

        if(idProyecto == null){
            log.error("[{}] idProyecto is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_PROYECT_NULL);
        }

        if(fechaAlta == null){
            log.error("[{}] fechaAlta is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DATES);
        }

        if(fechaInicio == null){
            log.error("[{}] fechaInicio is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.FECHA_INICIO_NULL);
        }
        if(fechaFin == null){
            log.error("[{}] fechaFin is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        }

        if(dedicacion == null){
            log.error("[{}] dedicacion is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.DEDICACION_NULL);
        }
        if(idCiaEmpleado == null){
            log.error("[{}] email is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
    }

    private void validateIdProyectoNotNull(Integer idProyecto, String userLoggedIn) throws IntranetException{
        if(idProyecto==null){
            log.error("[{}] idProyecto is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_PROYECT_NULL);
        }
    }

    private void validateListIdProyectoNotNull(List<Integer> idProyecto, String userLoggedIn) throws IntranetException{
        boolean nulo=false;
        for(Integer id: idProyecto){
            if(id==null) {
                nulo=true;
            }
        }
        if(nulo){
            log.error("[{}] idProyecto is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_PROYECT_NULL);
        }
    }

    private void validateIdCiaEmpleado(Integer idCiaEmpleado,String userLoggedIn) throws IntranetException{
        if(idCiaEmpleado==null){
            log.error("[{}] idCiaEmpleado is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        if(empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado) ==null){
            log.error("[{}] idCiaEmpleado is not valid. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_EMPLOYEE);
        }
    }

    private void validateDates(Date fechaInicio,Date fechaFin, String userLoggedIn) throws IntranetException {
        if(fechaInicio==null){
            log.error("[{}] fechaInicio is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.FECHA_INICIO_NULL);
        }
        if(fechaFin==null){
            log.error("[{}] fechaFin is null. Throwing {}",
                    userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
        }

    }
}
