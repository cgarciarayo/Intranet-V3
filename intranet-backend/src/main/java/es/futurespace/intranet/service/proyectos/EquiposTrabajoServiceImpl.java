package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.excel.EquipoTrabajoExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.ModelAndView;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import java.sql.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.INVALID_ID_PROJECT;
import static es.futurespace.intranet.utils.enums.ErroresEnum.PROJECT_WORKTEAM_IS_DISCHARGED;


/**
 * Clase que implementa los métodos de la interfaz EquiposTrabajo (métodos relacionados con los equipos de trabajo de un proyecto)
 */
@Service
@Log4j2
public class EquiposTrabajoServiceImpl implements EquiposTrabajoService {


    private final EquiposTrabajoRepository equiposTrabajoRepository;

    private final ProyectoRepository proyectoRepository;

    private final EmpleadosRepository empleadosRepository;

    private final EmailService emailService;

    public EquiposTrabajoServiceImpl(EquiposTrabajoRepository equiposTrabajoRepository,
                                     ProyectoRepository proyectoRepository,
                                     EmpleadosRepository empleadosRepository,
                                     EmailService emailService) {
        this.equiposTrabajoRepository = equiposTrabajoRepository;
        this.proyectoRepository = proyectoRepository;
        this.empleadosRepository = empleadosRepository;
        this.emailService = emailService;
    }

    /**
     * Metodo para guardar el equipo de trabajo de un proyecto
     *
     * @param empleadosList - empleados que forman parte del equipo de trabajo
     * @param idProyecto    - id de proyecto
     */
    public void saveEquipoTrabajo(List<EmpleadoEquipoDTO> empleadosList, Integer idProyecto) throws IntranetException, MessagingException {
        String userLogged = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_SAVE_EMPLEADOSEQUIPOTRABAJO, userLogged, idProyecto);

            PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);

            for (EmpleadoEquipoDTO empleado : empleadosList) {
                this.createWorkTeam(empleado, proyecto);
            }
        } catch (MessagingException e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Metodo para actualizar el equipo de trabajo de un proyecto
     *
     * @param empleadosNuevos - empleados que forman parte del equipo de trabajo
     * @param idProyecto      - id de proyecto
     */
    public void updateEquipoTrabajo(List<EmpleadoEquipoDTO> empleadosNuevos, Integer idProyecto) throws IntranetException, MessagingException {
        String userLogged = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_UPDATE_EQUIPOTRABAJO, userLogged, idProyecto);

            PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);
            List<Integer> idEmpleadosViejosEquipoTrabajo = equiposTrabajoRepository.getIdCiaEmpleadosById(idProyecto);

            // Recorre la lista de empleados nuevos y los que no pertenezcan al equipo de trabajo los añade
            for (EmpleadoEquipoDTO empleado : empleadosNuevos) {
                if (!idEmpleadosViejosEquipoTrabajo.contains(empleado.getIdCiaEmpleado())) {
                    this.createWorkTeam(empleado, proyecto);
                    idEmpleadosViejosEquipoTrabajo = equiposTrabajoRepository.getIdCiaEmpleadosById(idProyecto);
                } else {
                    PrEquiposTrabajo empleadoEquipo = equiposTrabajoRepository.findByIdCiaEmpleadoAndIdProyecto(empleado.getIdCiaEmpleado(), idProyecto);
                    empleadoEquipo.setFechaInicio(this.formatString(empleado.getFechaInicio()));
                    empleadoEquipo.setFechaFin(this.formatString(empleado.getFechaFin()));
                    empleadoEquipo.setDedicacion(empleado.getDedicacion());
                    empleadoEquipo.setFechaModi(new java.util.Date());
                    equiposTrabajoRepository.updateFechasEquipoTrabajo(empleadoEquipo.getFechaInicio(), empleadoEquipo.getFechaFin(), empleado.getIdCiaEmpleado(), idProyecto);
                }
            }

            // Recorre la lista de empleados del equipo de trabajo y los que ya no deben estar los borra
            for (Integer idCiaEmpleadoViejo : idEmpleadosViejosEquipoTrabajo) {
                boolean encontrado = false;
                for (EmpleadoEquipoDTO empleadoNuevo : empleadosNuevos) {
                    if (idCiaEmpleadoViejo.equals(empleadoNuevo.getIdCiaEmpleado())) {
                        encontrado = true;
                        break;
                    }
                }
                if (!encontrado)
                    equiposTrabajoRepository.deleteByIdCiaEmpleadoAndIdProyecto(idCiaEmpleadoViejo, proyecto.getIdProyecto());
            }
        } catch (MessagingException e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que añade al equipo de trabajo las nuevas tuplas de los empleados que ya estaban en el equipo, pero que
     * ahora se les asigna un nuevo periodo de trabajo.
     * @param empleadosNuevos
     * @param empleadosRepetidos
     * @param idProyecto
     * @throws IntranetException
     * @throws MessagingException
     */
    public void nuevoPeriodoEmpleadoEquipoTrabajo(List<EmpleadoEquipoDTO> empleadosNuevos, List<EmpleadoEquipoDTO> empleadosRepetidos, Integer idProyecto) throws IntranetException, MessagingException {

        String userLogged = SecurityUtils.getCurrentUserLogin();

        try {

            PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);

            for(int i=0; i<empleadosRepetidos.size(); i++)
            {
                this.createWorkTeam(empleadosRepetidos.get(i), proyecto);
            }

        }catch (MessagingException e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método que crea la vista para exportar el archivo Excel para el equipo de empleados de un proyecto.
     * @param equipoTrabajo
     * @param response
     * @return
     * @throws IntranetException
     */
    public ModelAndView getEquipoTrabajoExcel(List<EmpleadoEquipoDTO> equipoTrabajo, HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_EXPORTPROJECTEXCEL, userLoggedIn);

        try
        {
            Map<String, Object> mapaAuxiliar = new HashMap<>();
            mapaAuxiliar.put(Constants.CONTENIDO_LITERAL, equipoTrabajo);

            response.setHeader("Content-Disposition", "attachment; filename=\"EquipoTrabajo.xlsx\"");
            EquipoTrabajoExcelView equipoTrabajoExcelView = new EquipoTrabajoExcelView();

            return new ModelAndView(equipoTrabajoExcelView, mapaAuxiliar);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<PrEquiposTrabajo> findByIds(List<Integer> idsProyectos, String userLogged) throws IntranetException {
        try {
            for (Integer idProyecto : idsProyectos) {
                validateProyecto(idProyecto, userLogged);
            }
            log.info(LogConstants.LOG_FIND_PROYECTS_BYID,userLogged,idsProyectos);
            return equiposTrabajoRepository.findById(idsProyectos);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<PrProyectos> getAllProjectsAssignedEmployeeSinceDate(Integer idCiaEmpleado, Date fechaInicio) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            validateIdCiaEmpleado(idCiaEmpleado, userLogged);
            return equiposTrabajoRepository.findProjectsByIdCiaEmpleadoAndDateWithGarantiaOrFechaFin(idCiaEmpleado, fechaInicio);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    private void createWorkTeam(EmpleadoEquipoDTO empleadoDTO, PrProyectos proyecto) throws MessagingException, IntranetException {
        DateTimeFormatter formatoEntrada = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(empleadoDTO.getIdCiaEmpleado())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));
        try {
            log.info(LogConstants.LOG_CREATING_WORKTEAM, SecurityUtils.getCurrentUserLogin(),proyecto.getIdProyecto());
            PrEquiposTrabajo equipoTrabajo = new PrEquiposTrabajo();
            equipoTrabajo.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
            equipoTrabajo.setEmpleado(empleado);
            equipoTrabajo.setIdProyecto(proyecto.getIdProyecto());
            equipoTrabajo.setProyecto(proyecto);
            equipoTrabajo.setFechaAlta(new Date(System.currentTimeMillis()));
            equipoTrabajo.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            if(empleadoDTO.getFechaInicio().charAt(2)=='/'){
                String fechaInicioFormateada = LocalDate.parse(empleadoDTO.getFechaInicio(), formatoEntrada).toString();
                equipoTrabajo.setFechaInicio(Date.valueOf(fechaInicioFormateada));
            }else{
                equipoTrabajo.setFechaInicio(Date.valueOf(empleadoDTO.getFechaInicio()));
            }

            if(empleadoDTO.getFechaFin().charAt(2)=='/'){
                String fechaFinFormateada = LocalDate.parse(empleadoDTO.getFechaFin(), formatoEntrada).toString();
                equipoTrabajo.setFechaFin(Date.valueOf(fechaFinFormateada));
            }else{
                equipoTrabajo.setFechaFin(Date.valueOf(empleadoDTO.getFechaFin()));
            }
            equipoTrabajo.setDedicacion(empleadoDTO.getDedicacion());

            //Mantener este código comentado hasta comprobar que no es necesario en Equipo de Trabajo
            /*if(Objects.equals(empleadoDTO.getIdCiaEmpleado(), proyecto.getIdCiaRT())){
                empleadoDTO.setEstado(1);
            }else{
                empleadoDTO.setEstado(0);
            }*/
            equipoTrabajo.setEstado(empleadoDTO.getEstado());


            equiposTrabajoRepository.save(equipoTrabajo);

            emailService.avisoAsignacion(SecurityUtils.getCurrentUserLogin(), empleado, proyecto);

        }catch (IntranetException e){
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * Método para cambiar de String fecha en formato dd/MM/yyyy a sql.Date
     **/
    private Date formatString(String fecha) {
        if (fecha == null || fecha.isEmpty()) {
            return null;
        } else {
            DateFormat sourceFormat = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
            try {
                return new Date(sourceFormat.parse(fecha).getTime());
            } catch (ParseException e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    /////////////////////////////VALIDACIONES\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    /**
     * Método para validar que los empleados que se han asignado como validadores son válidos
     *
     * @param empleadosList empleados que se han elegido para el equipo de trabajo de un proyecto
     * @param proyecto      proyecto al que se van a asignar los empleados
     * @throws IntranetException si no se cumple alguna de las validaciones
     */
    public void validateEquiposTrabajo(List<EmpleadoEquipoDTO> empleadosList, @NotNull PrProyectos proyecto) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();

        log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO, userLogged, proyecto.getIdProyecto());

        // Para evitar conflictos a la hora de crear un proyecto
        if (proyecto.getIdProyecto() != null) {
            validateProyecto(proyecto.getIdProyecto(), userLogged);
        }

        if (proyecto.getFechaInicio() == null || proyecto.getFechaFin() == null) {
            log.error(LogConstants.LOG_ERROR_VALIDATEEQUIPOSTRABAJO2,
                    userLogged, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DATES);
        }

        if (!empleadosList.isEmpty()) {
            validarListaEmpleados(empleadosList, proyecto, userLogged);
        } else {
            log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO5,
                    userLogged, proyecto.getIdProyecto());

            log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO4, userLogged,
                    proyecto.getIdProyecto());
            throw new IntranetException(PROJECT_WORKTEAM_IS_DISCHARGED);
        }
    }

    private void validarListaEmpleados(List<EmpleadoEquipoDTO> empleadosList, PrProyectos proyecto,
                                       String userLogged) throws IntranetException {

        Date currentDate = Date.valueOf(LocalDate.now());
        log.info(LogConstants.LOG_VALIDATELISTAEMPLEADOS, userLogged, proyecto.getIdProyecto());
        // Validar empleados
        boolean encontrado = false;
        for (EmpleadoEquipoDTO empleado : empleadosList) {
            // Comprobar que el RT está en el equipo de trabajo
            if (!encontrado) encontrado = empleado.getIdCiaEmpleado().equals(proyecto.getIdCiaRT());

            validateIdCiaEmpleado(empleado.getIdCiaEmpleado(), userLogged);
            EmEmpleados empleadoAValidar = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaEmpleado())
                    .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

            /******************************************************************************************************
             * Modificación: ahora se requiere que se permita guardar el proyecto con empleados que ya no están   *
             * en la empresa, pero estuvieron en dicho proyecto.                                                  *
             ******************************************************************************************************/

            /*if (empleadoAValidar.getFechaBajaCia() != null && empleadoAValidar.getFechaBajaCia().getTime() < currentDate.getTime()) {
                log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO3,
                        userLogged, empleadoAValidar.getIdCiaEmpleado(), proyecto.getIdProyecto());

                log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO4, userLogged,
                        proyecto.getIdProyecto());
                throw new IntranetException(PROJECT_WORKTEAM_IS_DISCHARGED);
            }*/
        }
        if (!encontrado) {
            log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO5,
                    userLogged, proyecto.getIdProyecto());

            log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO4, userLogged,
                    proyecto.getIdProyecto());
            throw new IntranetException(PROJECT_WORKTEAM_IS_DISCHARGED);
        }
    }

    private void validateIdCiaEmpleado(Integer idCiaEmpleado, String userLogged) throws IntranetException {
        log.info(LogConstants.LOG_VALIDATEIDCIAEMPLEADO,userLogged,idCiaEmpleado);
        if (idCiaEmpleado == null) {
            log.error(LogConstants.LOG_ERROR_VALIDATEIDCIAEMPLEADO,
                    userLogged, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        if (empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado).isEmpty()) {
            log.error(LogConstants.LOG_ERROR_VALIDATEIDCIAEMPLEADO2,
                    userLogged, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_EMPLOYEE);
        }
    }

    private void validateProyecto(Integer idProyecto, String userLogged) throws IntranetException {
        log.error(LogConstants.LOG_ERROR_VALIDATEIDCIAEMPLEADO2,
                userLogged, idProyecto);
        if (proyectoRepository.getProyectoById(idProyecto) == null) {
            log.info(LogConstants.PROJECTCODE_NOT_EXIST, userLogged, idProyecto);
            throw new IntranetException(INVALID_ID_PROJECT);
        }
    }
}
