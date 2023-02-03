package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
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
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.validation.constraints.NotNull;
import java.sql.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.ERROR_LOG;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.INVALID_ID_PROJECT;
import static es.futurespace.intranet.utils.enums.ErroresEnum.PROJECT_WORKTEAM_IS_DISCHARGED;


/**
 * Clase que implementa los metodos de la interfaz EquiposTrabajo (metodos relacionados con los equipos de trabajo de un proyecto)
 */
@Service
public class EquiposTrabajoServiceImpl implements EquiposTrabajoService {

    // Constantes de clase
    private static final Logger log = LogManager.getLogger(EquiposTrabajoServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final String PROJECT_NOT_EXIST = LogConstants.PROJECTCODE_NOT_EXIST;

    private final EquiposTrabajoRepository equiposTrabajoRepository;

    private final ProyectoRepository proyectoRepository;

    private final EmpleadosRepository empleadosRepository;


    private final EmailService emailService;

    @Autowired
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
            errorLog.error(ERROR_LOG, userLogged, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para guardar el equipo de trabajo de un proyecto
     *
     * @param empleadosList - empleados que forman parte del equipo de trabajo
     * @param idProyecto    - id de proyecto
     */
    public void saveEmpleadosEquipoTrabajo(List<EmpleadoEquipoDTO> empleadosList, Integer idProyecto) throws MessagingException, IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_SAVE_EMPLEADOSEQUIPOTRABAJO, userLogged, idProyecto);

            PrProyectos proyecto = proyectoRepository.getProyectoById(idProyecto);

            for (EmpleadoEquipoDTO empleado : empleadosList) {
                this.createWorkTeam(empleado, proyecto);
            }

        } catch (MessagingException e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLogged, Utilities.printStackTrace(e));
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
            errorLog.error(ERROR_LOG, userLogged, Utilities.printStackTrace(e));
            throw e;
        }
    }


    @Override
    public List<PrEquiposTrabajo> findByIds(List<Integer> idsProyectos, String userLogged) throws IntranetException {
        try {
            for (Integer idProyecto : idsProyectos) {
                validateProyecto(idProyecto, userLogged);
            }
            return equiposTrabajoRepository.findById(idsProyectos);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
            throw e;
        }
    }

    @Override
    public List<PrProyectos> getAllProjectsAssignedEmployeeSinceDate(Integer idCiaEmpleado, Date fechaInicio) throws IntranetException {
        String userLogged = SecurityUtils.getCurrentUserLogin();
        try {
            validateIdCiaEmpleado(idCiaEmpleado, userLogged);
            return equiposTrabajoRepository.findProjectsByIdCiaEmpleadoAndDate(idCiaEmpleado, fechaInicio);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLogged, Utilities.printStackTrace(e));
            throw e;
        }
    }

    private void createWorkTeam(EmpleadoEquipoDTO empleadoDTO, PrProyectos proyecto) throws MessagingException, IntranetException {
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(empleadoDTO.getIdCiaEmpleado())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

        PrEquiposTrabajo equipoTrabajo = new PrEquiposTrabajo();
        equipoTrabajo.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
        equipoTrabajo.setEmpleado(empleado);
        equipoTrabajo.setIdProyecto(proyecto.getIdProyecto());
        equipoTrabajo.setProyecto(proyecto);
        equipoTrabajo.setFechaAlta(new Date(System.currentTimeMillis()));
        equipoTrabajo.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
        equipoTrabajo.setFechaInicio(this.formatString(empleadoDTO.getFechaInicio()));
        equipoTrabajo.setFechaFin(this.formatString(empleadoDTO.getFechaFin()));
        equipoTrabajo.setDedicacion(empleadoDTO.getDedicacion());

        equiposTrabajoRepository.save(equipoTrabajo);

        emailService.avisoAsignacion(SecurityUtils.getCurrentUserLogin(), empleado, proyecto);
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
        EmEmpleados empleadoAValidar;
        Date currentDate = Date.valueOf(LocalDate.now());

        log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO, userLogged, proyecto.getIdProyecto());

        // Para evitar conflictos a la hora de crear un proyecto
        if (proyecto.getIdProyecto() != null) {
            validateProyecto(proyecto.getIdProyecto(), userLogged);
        }


        if (proyecto.getFechaInicio() == null || proyecto.getFechaFin() == null) {
            log.error(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO2,
                    userLogged, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_DATES);
        }

        if (!empleadosList.isEmpty()) {
            // Validar empleados
            boolean encontrado = false;
            for (EmpleadoEquipoDTO empleado : empleadosList) {
                // Comprobar que el RT está en el equipo de trabajo
                if (!encontrado) encontrado = empleado.getIdCiaEmpleado().equals(proyecto.getIdCiaRT());

                validateIdCiaEmpleado(empleado.getIdCiaEmpleado(), userLogged);
                empleadoAValidar = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaEmpleado())
                        .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

                if (empleadoAValidar.getFechaBajaCia() != null && empleadoAValidar.getFechaBajaCia().getTime() < currentDate.getTime()) {
                    log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO3,
                            userLogged, empleadoAValidar.getIdCiaEmpleado(), proyecto.getIdProyecto());

                    log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO4, userLogged,
                            proyecto.getIdProyecto());
                    throw new IntranetException(PROJECT_WORKTEAM_IS_DISCHARGED);
                }
            }
            if (!encontrado) {
                log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO5,
                        userLogged, proyecto.getIdProyecto());

                log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO4, userLogged,
                        proyecto.getIdProyecto());
                throw new IntranetException(PROJECT_WORKTEAM_IS_DISCHARGED);
            }
        } else {
            log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO5,
                    userLogged, proyecto.getIdProyecto());

            log.info(LogConstants.LOG_VALIDATEEQUIPOSTRABAJO4, userLogged,
                    proyecto.getIdProyecto());
            throw new IntranetException(PROJECT_WORKTEAM_IS_DISCHARGED);
        }
    }

    private void validateIdCiaEmpleado(Integer idCiaEmpleado, String userLogged) throws IntranetException {
        if (idCiaEmpleado == null) {
            log.error(LogConstants.LOG_VALIDATEIDCIAEMPLEADO,
                    userLogged, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        }
        if (empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado) == null) {
            log.error(LogConstants.LOG_VALIDATEIDCIAEMPLEADO2,
                    userLogged, IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_EMPLOYEE);
        }
    }

    private void validateProyecto(Integer idProyecto, String userLogged) throws IntranetException {
        if (proyectoRepository.getProyectoById(idProyecto) == null) {
            log.info(PROJECT_NOT_EXIST, userLogged, idProyecto);
            throw new IntranetException(INVALID_ID_PROJECT);
        }
    }
}
