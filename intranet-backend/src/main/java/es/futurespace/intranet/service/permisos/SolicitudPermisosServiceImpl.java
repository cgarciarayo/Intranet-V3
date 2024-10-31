package es.futurespace.intranet.service.permisos;

import es.futurespace.intranet.dto.permisos.SolicitudPermisosDTO;
import es.futurespace.intranet.dto.permisos.ValidacionPermisosDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmManager;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.excel.PermisosExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesProyectosRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.permisos.PermisosRepository;
import es.futurespace.intranet.repository.permisos.SolicitudesPermisosRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.service.proyectos.EquiposTrabajoService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalField;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;
import static es.futurespace.intranet.utils.enums.ErroresEnum.*;
import static java.time.temporal.ChronoUnit.DAYS;

/**
 * SERVICIO DE SOLICITUD DE PERMISOS
 */

@Service
@Log4j2
public class SolicitudPermisosServiceImpl implements SolicitudPermisosService {

    /*Constantes de los estados de las solicitudes*/
    private static final Integer ESTADO_PENDIENTE_MANAGER = 1;
    private static final Integer ESTADO_RECHAZADA_MANAGER = 2;
    private static final Integer ESTADO_PENDIENTE_RRHH = 3;
    private static final Integer ESTADO_RECHAZADA_RRHH = 4;
    private static final Integer ESTADO_JUSTIFICANTE_PENDIENTE = 5;
    private static final Integer ESTADO_APROBADA = 6;
    private static final Integer ESTADO_CANCELADA = 7;
    private static final Integer ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE = 8;
    private static final String PERMISSION = Constants.PETICIONESPERMISOS_PERMISOS;
    private static final String BARRA = System.getProperty("file.separator");
    private static final String ROOT_DIRECTORY = (BARRA.equals("\\")) ? "C:\\" : "/home/future/";

    private static final String DIRECTORIO_JUSTIFIANTES = "Justificantes";
    private final SolicitudesPermisosRepository solicitudesPermisosRepository;
    private final PermisosRepository permisosRepository;
    private final EmailService emailService;
    private final EmpleadosRepository empleadosRepository;
    private final PeriodoImputacionesRepository periodoImputacionesRepository;
    private final IaImputacionesHorasRepository imputacionesHorasRepository;
    private final IaImputacionesProyectosRepository imputacionesProyectosRepository;
    private final EmpleadosService empleadosService;

    private final EquiposTrabajoService equiposTrabajoService;


    public SolicitudPermisosServiceImpl(SolicitudesPermisosRepository solicitudesPermisosRepository,
                                        EmailService emailService, EmpleadosRepository empleadosRepository,
                                        PermisosRepository permisosRepository, PeriodoImputacionesRepository periodoImputacionesRepository,
                                        IaImputacionesHorasRepository imputacionesHorasRepository,
                                        IaImputacionesProyectosRepository imputacionesProyectosRepository, EmpleadosService empleadosService, EquiposTrabajoService equiposTrabajoService) {
        this.solicitudesPermisosRepository = solicitudesPermisosRepository;
        this.emailService = emailService;
        this.empleadosRepository = empleadosRepository;
        this.permisosRepository = permisosRepository;
        this.periodoImputacionesRepository = periodoImputacionesRepository;
        this.imputacionesProyectosRepository = imputacionesProyectosRepository;
        this.imputacionesHorasRepository = imputacionesHorasRepository;
        this.empleadosService = empleadosService;
        this.equiposTrabajoService = equiposTrabajoService;
    }

    /**
     * Método para obtener las solicitudes de permisos según el identificador del empleado
     *
     * @param idCiaEmpleado Identificador del empleado
     * @return Lista con las solicitudes de permisos
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public List<SolicitudPermisosDTO> getSolicitudesPermisos(Integer idCiaEmpleado) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            List<SolicitudPermisosDTO> solicitudPermisosDTOS = new ArrayList<>();
            List<PmSolicitudPermiso> solicitudPermisos = solicitudesPermisosRepository.getPmSolicitudPermisoByIdCiaEmpleado(idCiaEmpleado);
            log.info(LogConstants.LOG_CREATING_DTO, userLoggedIn, StackTraceElement.class);
            //Creo el DTO
            return getSolicitudPermisosDTOS(solicitudPermisos,solicitudPermisosDTOS);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }

    }
    public List<SolicitudPermisosDTO> getSolicitudesCalendarioInfo(Integer idCiaEmpleado) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            List<PmSolicitudPermiso> solicitudes=solicitudesPermisosRepository.getPmSolicitudPermisoByIdCiaEmpleadoAprobado(idCiaEmpleado);
            List<SolicitudPermisosDTO> solicitudPermisosDTOS = new ArrayList<>();
            return getSolicitudPermisosDTOS(solicitudes,solicitudPermisosDTOS);
        }catch (IntranetException e){
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * Obtiene todas las solicitudes de permiso que se encuentren en los estados:
     * ESTADO_PENDIENTE_MANAGER
     *
     * @return Lista de las solicitudes de permisos
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public List<SolicitudPermisosDTO> getSolicitudesConsulta() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        List<SolicitudPermisosDTO> permisosBuscados = new ArrayList<>();
        try {
            List<PmSolicitudPermiso> permisosList = solicitudesPermisosRepository.findAll();
            log.info(LogConstants.LOG_CREATING_DTO, userLoggedIn, StackTraceElement.class);
            //Creo el DTO
            for (PmSolicitudPermiso permisos : permisosList) {
                SolicitudPermisosDTO solicitud;
                //Compruebo si está justificado
                boolean justificado = permisos.getJustificante() != null;
                //Obtengo el nombre completo
                String nombreCompleto = permisos.getEmpleado().getNombre() + " " + permisos.getEmpleado().getPrimerApellido() +
                        " " + permisos.getEmpleado().getSegundoApellido();
                //Solo se quiere las solicitudes en ESTADO_PENDIENTE_MANAGER
                if (ESTADO_PENDIENTE_MANAGER.equals(permisos.getIdEstado())) {
                    solicitud = new SolicitudPermisosDTO(permisos, justificado, nombreCompleto);
                    permisosBuscados.add(solicitud);
                }
            }
            return permisosBuscados;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * Método para obtener las solicitudes en función del estado que se busque
     *
     * @param idEstado Identificador de estado buscado
     * @return Lista de solicitudes en ese estado
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public List<SolicitudPermisosDTO> getSolicitudesByEstado(Integer idEstado, Integer idEstado2) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            List<PmSolicitudPermiso> solicitudesDePermiso;
            if (ESTADO_PENDIENTE_MANAGER.equals(idEstado)) {
                //En caso de que este en pendiente de manager, se debe buscar los empleados que tienen como manager
                // al empleado loggeado que crea la petición
                solicitudesDePermiso = solicitudesPermisosRepository.getPermisosPendientesDeValidarPorManagerByIdCiaManager(SecurityUtils.getCurrentUserUidCia());
            } else {
                if(idEstado2!=0){
                    solicitudesDePermiso = solicitudesPermisosRepository.getPmSolicitudPermisoByIdEstados(idEstado,idEstado2);
                }else{
                    solicitudesDePermiso = solicitudesPermisosRepository.getPmSolicitudPermisoByIdEstado(idEstado);
                }
            }
            List<SolicitudPermisosDTO> solicitudPermisosDTOS = new ArrayList<>();
            //Devuelve los DTOS
            return getSolicitudPermisosDTOS(solicitudesDePermiso, solicitudPermisosDTOS);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }
    }

    /**
     * Método para crear los DTOS de las solicitudes de permisos
     *
     * @param solicitudesDePermiso  Lista de solicitudes
     * @param solicitudPermisosDTOS Lista vacía del DTO que se desea devolver
     * @return Devuelve la lista de DTOS
     */
    private List<SolicitudPermisosDTO> getSolicitudPermisosDTOS(List<PmSolicitudPermiso> solicitudesDePermiso, List<SolicitudPermisosDTO> solicitudPermisosDTOS) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_CREATING_DTO, userLoggedIn, StackTraceElement.class);
        for (PmSolicitudPermiso solicitud : solicitudesDePermiso) {
            SolicitudPermisosDTO permiso;
            //Compruebo si está justificado
            Boolean justificado = StringUtils.hasText(solicitud.getJustificante());
            //Compruebo si tiene el justificante pendiente
            Boolean justificantePendiente = ESTADO_JUSTIFICANTE_PENDIENTE.equals(solicitud.getIdEstado());
            //Comprueba si está cancelado
            Boolean cancelado = ESTADO_CANCELADA.equals(solicitud.getIdEstado());
            //Obtengo el nombre completo
            String nombreCompleto = solicitud.getEmpleado().getNombre() + " " + solicitud.getEmpleado().getPrimerApellido() +
                    " " + solicitud.getEmpleado().getSegundoApellido();
            permiso = new SolicitudPermisosDTO(solicitud, justificado, justificantePendiente, cancelado, solicitud.getMotivo(), nombreCompleto);
            solicitudPermisosDTOS.add(permiso);
        }
        return solicitudPermisosDTOS;
    }

    /**
     * Método para obtener las solicitudes con los justificantes pendientes
     *
     * @return Lista de solicitudes
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public List<PmSolicitudPermiso> getJusitificantePendiente() throws IntranetException {
        try {
            return solicitudesPermisosRepository.getPmSolicitudPermisoByIdEstado(ESTADO_JUSTIFICANTE_PENDIENTE);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }


    /**
     * Método para obtener las solicitudes por año tipo  permiso y empleado
     * @param idCiaEmpleado Identificador del empleado
     * @param year Año buscado
     * @param idTipoPermiso tipo de permiso
     * @return Lista de permisos
     * @throws IntranetException IntranetException Excepción controlada de tipo IntranetException
     */
    public List<SolicitudPermisosDTO> getSolicitudByNombreAndByYearAndTypePermission(Integer idCiaEmpleado, Integer year, Integer idTipoPermiso) throws IntranetException {
    String userLoggedIn = SecurityUtils.getCurrentUserLogin();
    try {
        List<PmSolicitudPermiso> permisosEmpleado;

        // hace una búsqueda para todos los permisos al estar los "filtros" a 0
        if (idCiaEmpleado == 0 && year == 0 && idTipoPermiso == 0) {
            log.info(LogConstants.LOG_GET_BY_YEAR_EMPLOYEE, userLoggedIn, idCiaEmpleado, year);
            permisosEmpleado = solicitudesPermisosRepository.getAllFilteredTotal();
        } else {
            // Construye el log y llama al método adecuado
            String logMessage = buildLogMessage(idCiaEmpleado, year, idTipoPermiso);
            log.info(logMessage, userLoggedIn, idCiaEmpleado, year, idTipoPermiso);

            permisosEmpleado = fetchPermisosEmpleado(idCiaEmpleado, year, idTipoPermiso);
        }

        // Crea los DTOs a partir de los permisos
        List<SolicitudPermisosDTO> solicitudPermisosDTOS = new ArrayList<>();
        log.info(LogConstants.LOG_CREATING_DTO, userLoggedIn, StackTraceElement.class);
        //Se crea el DTO
        for (PmSolicitudPermiso permisos : permisosEmpleado) {
            SolicitudPermisosDTO permiso;
            String nombreCompleto = permisos.getEmpleado().getNombre() + " " + permisos.getEmpleado().getPrimerApellido() +
                    " " + permisos.getEmpleado().getSegundoApellido();
            permiso = new SolicitudPermisosDTO(permisos, nombreCompleto);
            solicitudPermisosDTOS.add(permiso);
        }
        return solicitudPermisosDTOS;

    } catch (Exception e) {
        log.error(e);
        throw new IntranetException(SolicitudPermisosDTO.class, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

// Construye el mensaje de log basado en los parámetros
private String buildLogMessage(Integer idCiaEmpleado, Integer year, Integer idTipoPermiso) {
    if (idCiaEmpleado != 0 && year != 0 && idTipoPermiso != 0) {
        return LogConstants.LOG_GET_BY_YEAR_EMPLOYEE_TYPE;
    } else if (idCiaEmpleado != 0 && year != 0) {
        return LogConstants.LOG_GET_BY_YEAR_EMPLOYEE;
    } else if (idCiaEmpleado != 0 && idTipoPermiso != 0) {
        return LogConstants.LOG_GET_BY_EMPLOYEE_TYPE;
    } else if (year != 0 && idTipoPermiso != 0) {
        return LogConstants.LOG_GET_BY_YEAR_TYPE;
    } else if (idCiaEmpleado != 0) {
        return LogConstants.LOG_GET_BY_EMPLOYEE;
    } else if (year != 0) {
        return LogConstants.LOG_GET_BY_YEAR;
    } else if (idTipoPermiso != 0) {
        return LogConstants.LOG_GET_BY_TYPE;
    } else {
        return LogConstants.LOG_GET_BY_YEAR_EMPLOYEE;
    }
}

// Llama al método adecuado para obtener los permisos
private List<PmSolicitudPermiso> fetchPermisosEmpleado(Integer idCiaEmpleado, Integer year, Integer idTipoPermiso) {
    if (idCiaEmpleado != 0 && year != 0 && idTipoPermiso != 0) {
        return solicitudesPermisosRepository.getPmSolicitudPermisoByIdCiaEmpleadoYearAndTipo(idCiaEmpleado, year, idTipoPermiso);
    } else if (idCiaEmpleado != 0 && year != 0) {
        return solicitudesPermisosRepository.getPmSolicitudPermisoByIdCiaEmpleadoAndYear(idCiaEmpleado, year);
    } else if (idCiaEmpleado != 0 && idTipoPermiso != 0) {
        return solicitudesPermisosRepository.getPmSolicitudPermisoByIdCiaEmpleadoAndTipoAprobado(idCiaEmpleado, idTipoPermiso);
    } else if (year != 0 && idTipoPermiso != 0) {
        return solicitudesPermisosRepository.getPmSolicitudPermisoByYearAndTipoAprobado(year, idTipoPermiso);
    } else if (idCiaEmpleado != 0) {
        return solicitudesPermisosRepository.getPmSolicitudPermisoByIdCiaEmpleadoAprobada(idCiaEmpleado);
    } else if (year != 0) {
        return solicitudesPermisosRepository.getPmSolicitudPermisoByYearAprobado(year);
    } else if (idTipoPermiso != 0) {
        return solicitudesPermisosRepository.getPmSolicitudPermisoByTipoAprobado(idTipoPermiso);
    } else {
        return solicitudesPermisosRepository.getAllFilteredTotal();
    }
}
    /**
     * Método para obtener los PLS de los proyectos a los que pertenece el empleado
     *
     * @param solicitud Solicitud de permiso
     * @return Lista de PLs
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public List<EmEmpleados> getPlsEmpleado(PmSolicitudPermiso solicitud) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userIdCia = SecurityUtils.getCurrentUserUidCia();
        //Se obtienen todos los Proyectos a los que pertenece el empleado
        List<PrProyectos> proyectosEmpleadoList = equiposTrabajoService.getAllProjectsAssignedEmployeeSinceDate(solicitud.getIdCiaEmpleado(), new Date(System.currentTimeMillis()));
        List<EmEmpleados> plsEmpleado = new ArrayList<>();
        log.info(LogConstants.LOG_GET_PLS_EMPLOYEE, userLoggedIn, userIdCia);
        //Obtengo los Pls de esos proyectos
        for (PrProyectos proyecto : proyectosEmpleadoList) {
            plsEmpleado.add(proyecto.getResponsableTecnico());
        }
        return plsEmpleado;
    }

    /**
     * Método para crear una solicitud de permiso
     *
     * @param solicitud La solicitud que se crea
     * @return Devuelve la solicitud creada
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public PmSolicitudPermiso createSolicitud(SolicitudPermisosDTO solicitud) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        try {
            log.info(LogConstants.LOG_GET_SOLICITUD_PERMISO, userLoggedIn, solicitud.getIdSolicitudPermiso());
            //Busco la solicitud
            PmSolicitudPermiso solicitudExistente = solicitudesPermisosRepository.findByIdSolicitudPermiso(solicitud.getIdSolicitudPermiso());
            //Se comprueba si existe ya esa solicitud
            if (solicitudExistente != null) {
                log.error(LogConstants.LOG_PERMISSION_ID_ALREADY_EXIST, userLoggedIn, solicitud.getIdSolicitudPermiso());
                throw new IntranetException(ErroresEnum.PERMISSION_REQUEST_ALREADY_EXIST);
            }
            PmSolicitudPermiso solicitudPermiso = new PmSolicitudPermiso();
            //Se crea la solicitud
            solicitudPermiso.setIdCiaEmpleado(solicitud.getIdCiaEmpleado());
            solicitudPermiso.setIdTipoPermiso(solicitud.getIdTipoPermiso());
            solicitudPermiso.setFechaSolicitud(new java.util.Date());
            solicitudPermiso.setFechaInicio(solicitud.getFechaInicio());
            solicitudPermiso.setFechaFin(solicitud.getFechaFin());
            solicitudPermiso.setIdCiaUsuarioAlta(userUidCia);
            solicitudPermiso.setIdEstado(ESTADO_PENDIENTE_MANAGER);
            solicitudesPermisosRepository.save(solicitudPermiso);

            /* Notificaciones */

            Optional<EmEmpleados> empleadoSolicitante = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaEmpleado());
            CtTipoPermiso permiso = permisosRepository.getCtTipoPermisoByIdTipoPermiso(solicitudPermiso.getIdTipoPermiso());

            EmEmpleados to = null;
            if (empleadoSolicitante.isPresent()) {
                to = empleadoSolicitante.get();
            }
            EmManager manager = null;
            if (empleadoSolicitante.isPresent()) {
                manager = empleadoSolicitante.get().getManager();
            }
            String tipoPermiso = permiso.getNombre();
            EmEmpleados empleado = to;
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(solicitud.getFechaInicio());
            String periodo;
            //Compruebo si es por horas
            if (calendar.get(Calendar.HOUR) != 0) {
                periodo = "[" + formateDateConHoras(solicitud.getFechaInicio()) + "]" + "  - " + "[" + formateDateConHoras(solicitud.getFechaFin()) + "]";
            } else {
                periodo = "[" + formateDate(solicitud.getFechaInicio()) + "]" + "  -  " + "[" + formateDate(solicitud.getFechaFin()) + "]";
            }
            //To: empleado ; cc: nadie
            notificacionSolicitudPermisos(to, null, empleado, periodo, tipoPermiso);
            //To: manager ; cc:nadie
            notificacionManagerRRHH(manager, null, empleado, periodo, tipoPermiso);
            return solicitudPermiso;
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(SolicitudPermisosDTO.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Método que se encarga de cancelar la solicitud del permiso
     *
     * @param idSolicitud Identificador del permiso
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void cancelSolicitud(Integer idSolicitud) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            log.info(LogConstants.LOG_GET_SOLICITUD_PERMISO, userLoggedIn, idSolicitud);
            //Obtengo el permiso
            PmSolicitudPermiso solicitudPermiso = solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
            //Se comprueba que existe la solicitud
            if (solicitudPermiso == null) {
                log.error(LogConstants.LOG_PERMISSION_REQUEST_NOT_FOUND, userLoggedIn, idSolicitud);
                throw new IntranetException(ErroresEnum.PERMISSION_REQUEST_NOT_FOUND);
            }
            //Compruebo que no se encuentre ya aprobada
            if (!ESTADO_APROBADA.equals(solicitudPermiso.getIdEstado())) {
                log.info(LogConstants.LOG_UPDATE_STATE_SOLICITUD, userLoggedIn, ESTADO_CANCELADA);
                //Se modifica el estado ha cancelado
                solicitudPermiso.setIdEstado(ESTADO_CANCELADA);
                solicitudesPermisosRepository.save(solicitudPermiso);

                /* Notificaciones */
                EmEmpleados empleado = solicitudPermiso.getEmpleado();
                EmManager to = empleado.getManager();
                String tipoPermiso = solicitudPermiso.getPermiso().getNombre();
                String periodo = "[" + formateDate(solicitudPermiso.getFechaInicio()) + "]" + "  -  " + "[" + formateDate(solicitudPermiso.getFechaFin()) + "]";
                //To: mánager ; cc: empleado
                notificacionCancelacionPermiso(to, empleado, empleado, periodo, tipoPermiso);
            }
        } catch (IntranetException e) {
            log.error(e);
            throw e;
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    /**
     * Método que se encarga de modificar el estado de la solicitud, en función de la decisión del mánager.
     *
     * @param idSolicitud El identificador de la solicitud que válida.
     * @param isValidada  Decisión de si es validada o no
     * @param motivo      En caso de rechazo, el motivo del rechazo
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void checkResponseValidationPermisoManager(Integer idSolicitud, Boolean isValidada, String motivo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_MANAGER_CHECK_PERMISSION, userLoggedIn);

        try {
            // Obtengo la solicitud de permiso
            PmSolicitudPermiso solicitudPermiso = solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);

            if (solicitudPermiso == null) {
                log.error(LogConstants.LOG_PERMISSION_REQUEST_NOT_FOUND, userLoggedIn, idSolicitud);                
                throw new IntranetException(PERMISSION_REQUEST_NOT_FOUND);
            }

            // Verificación del tipo de permiso
            CtTipoPermiso tipoPermiso = solicitudPermiso.getPermiso();

            if (tipoPermiso == null) {
                throw new IntranetException(ErroresEnum.PERMISSION_TYPE_NOT_FOUND.getValue());
            }

            if (tipoPermiso.getFechaBaja() != null) {
                throw new IntranetException(ErroresEnum.PERMISSION_TYPE_INACTIVE.getValue());
            }

            String nombreTipoPermiso = tipoPermiso.getNombre();
            String periodo = "[" + formateDate(solicitudPermiso.getFechaInicio()) + "] - [" + formateDate(solicitudPermiso.getFechaFin()) + "]";

            // Validar o rechazar la solicitud según la entrada
            if (Boolean.TRUE.equals(isValidada)) {
                log.info(LogConstants.LOG_UPDATE_STATE_SOLICITUD, userLoggedIn, ESTADO_PENDIENTE_RRHH);
                solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud, ESTADO_PENDIENTE_RRHH, null);

                EmEmpleados empleado = solicitudPermiso.getEmpleado();
                notificacionManagerRRHH(null, empleado, empleado, periodo, nombreTipoPermiso);
            } else {
                log.info(LogConstants.LOG_UPDATE_STATE_SOLICITUD, userLoggedIn, ESTADO_RECHAZADA_MANAGER);
                solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud, ESTADO_RECHAZADA_MANAGER, motivo);

                EmEmpleados empleado = solicitudPermiso.getEmpleado();
                EmManager cc = new EmManager();
                notificacionRechazoPermiso(empleado, cc, empleado, periodo, nombreTipoPermiso, motivo);
            }
        } catch (IntranetException e) {
            log.error("Error en la validación de permisos: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado: {}", e.getMessage());
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    /**
     * Método que se encarga de modificar el estado de la solicitud, en función de la decisión del
     * integrante de RRHH
     *
     * @param idSolicitud El identificador de la solicitud que válida.
     * @param isValidada  Decisión de si es validada o no
     * @param motivo      En caso de rechazo, el motivo del rechazo
     * @param  rechazoPermiso Rechazar el permiso en cualquier estado
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void checkResponseValidationPermisoRRHH(Integer idSolicitud, Boolean isValidada, String motivo, Boolean rechazoPermiso) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_RRHH_CHECK_PERMISSION, userLoggedIn);
        try {
            if(rechazoPermiso==null){
                rechazoPermiso=false;
            }
            //Obtengo el permiso
            PmSolicitudPermiso solicitudPermiso = solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
            Integer estadoSolicitud = solicitudPermiso.getIdEstado();
            //Según si se ha validado o rechazado
            if (Boolean.TRUE.equals(isValidada)) {
                String tipoPermiso = solicitudPermiso.getPermiso().getNombre();
                String periodo = "[" + formateDate(solicitudPermiso.getFechaInicio()) + "]" + " - " + "[" + formateDate(solicitudPermiso.getFechaFin()) + "]";
                EmEmpleados empleado = solicitudPermiso.getEmpleado();
                //CASO: solicitud se encuentra en ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE
                if (ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE.equals(estadoSolicitud)) {
                    log.info(LogConstants.LOG_UPDATE_STATE_SOLICITUD, userLoggedIn, ESTADO_APROBADA);
                    //Pasa de ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE -> ESTADO_APROBADA
                    solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud, ESTADO_APROBADA, null);
                    //Se imputa a la IA
                    imputacionesSolicitudesAprobadas(solicitudPermiso);
                    /* Notificaciones */
                    //To: empleado ; cc: nadie
                    notificacionJustificanteAprobado(empleado, null, empleado, periodo);
                } else {
                    log.info(LogConstants.LOG_UPDATE_STATE_SOLICITUD, userLoggedIn, ESTADO_JUSTIFICANTE_PENDIENTE);
                    //Pasa de ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE -> ESTADO_JUSTIFICANTE_PENDIENTE
                    solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud, ESTADO_JUSTIFICANTE_PENDIENTE, motivo);
                    solicitudesPermisosRepository.updateJustificanteNull(idSolicitud);
                    eliminacionJustificante(idSolicitud);

                    /* Notificaciones */
                    EmEmpleados to = solicitudPermiso.getEmpleado();
                    EmManager manager = solicitudPermiso.getEmpleado().getManager();
                    //To: empleado ; cc: manager
                    notificacionSolicitudAprobada(to, manager, empleado, periodo);
                    List<EmEmpleados> pls = getPlsEmpleado(solicitudPermiso);
                    notificacionPls(pls, null, empleado, tipoPermiso, periodo);
                }
            } else {
                EmEmpleados to = solicitudPermiso.getEmpleado();
                EmManager cc = to.getManager();
                String tipoPermiso = solicitudPermiso.getPermiso().getNombre();
                String periodo = "[" + formateDate(solicitudPermiso.getFechaInicio()) + "]" + " - " + "[" + formateDate(solicitudPermiso.getFechaFin()) + "]";
                if (ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE.equals(solicitudPermiso.getIdEstado()) && !rechazoPermiso) {
                    log.info(LogConstants.LOG_UPDATE_STATE_SOLICITUD, userLoggedIn, ESTADO_JUSTIFICANTE_PENDIENTE);
                    //Pasa de ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE -> ESTADO_JUSTIFICANTE_PENDIENTE
                    solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud, ESTADO_JUSTIFICANTE_PENDIENTE, motivo);
                    solicitudesPermisosRepository.updateJustificanteNull(idSolicitud);
                    eliminacionJustificante(idSolicitud);
                    /* Notificaciones */
                    //To: empleado ; cc: nadie
                    notificacionRechazoJustificante(to, null, to, periodo, motivo);
                } else {
                    log.info(LogConstants.LOG_UPDATE_STATE_SOLICITUD, userLoggedIn, ESTADO_RECHAZADA_RRHH);
                    //Pasa de ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE -> ESTADO_RECHAZADA_RRHH
                    solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud, ESTADO_RECHAZADA_RRHH, motivo);
                    /* Notificaciones */
                    //To: empleado ; cc: manager
                    notificacionRechazoPermiso(to, cc, to, periodo, tipoPermiso, motivo);
                }
            }
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    /*-----------IMPUTACIONES SEMANALES-----------*/

    /**
     * Método para imputar solicitudes aprobadas
     *
     * @param solicitud Solicitud a imputar
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    @Override
    public void imputacionesSolicitudesAprobadas(PmSolicitudPermiso solicitud) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        try {
            Date fechaInicio = new Date(solicitud.getFechaInicio().getTime());
            Date fechaFin = new Date(solicitud.getFechaFin().getTime());
            int idCiaEmpleado = solicitud.getIdCiaEmpleado();
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
            IaPeriodoImputaciones iaPeriodoImputaciones = new IaPeriodoImputaciones();
            //Se insertan los datos
            iaPeriodoImputaciones.setIdCiaEmpleado(idCiaEmpleado);
            iaPeriodoImputaciones.setFechaInicio(fechaInicio);
            iaPeriodoImputaciones.setFechaFin(fechaFin);
            iaPeriodoImputaciones.setIdEstadoImputacion(3);
            iaPeriodoImputaciones.setObservaciones(PERMISSION);
            iaPeriodoImputaciones.setIdCiaValidador(userUidCia);
            iaPeriodoImputaciones.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
            iaPeriodoImputaciones.setFechaAlta(new Date(System.currentTimeMillis()));
            iaPeriodoImputaciones.setIdCiaUsuarioModi(null);
            iaPeriodoImputaciones.setFechaModi(null);
            guardarIaImputaciones(solicitud, fechaInicio, fechaFin, idCiaEmpleado, empleado,
                    iaPeriodoImputaciones);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Método para calcular la cantidad de horas que se debe imputar a un permiso por horas
     * @param diffTime
     * @return
     */
    private float calcularHorasImputadas (long diffTime){
        float horasImputadas;
        long minutosTotales = diffTime / 60000;
        long horas = minutosTotales / 60;
        long minutos = minutosTotales % 60;

        //Obtengo la diferencia de horas en formato float
        horasImputadas = horas + (minutos / 60.0f);

        return horasImputadas;
    }
    /**
     * Método para guardar las imputaciones
     *
     * @param solicitudPermisos     Permiso a guardar
     * @param fechaInicio           Fecha de inicion de la imputación
     * @param fechaFin              Fecha fin de la imputación
     * @param idCiaEmpleado         Identificador del empleado
     * @param empleado              Empleado
     * @param iaPeriodoImputaciones Periodo de imputaciones
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */

    public void guardarIaImputaciones(PmSolicitudPermiso solicitudPermisos, Date fechaInicio, Date fechaFin,
                                      int idCiaEmpleado, EmEmpleados empleado, IaPeriodoImputaciones iaPeriodoImputaciones) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        try {
            periodoImputacionesRepository.save(iaPeriodoImputaciones);
         /*Una vez se han insertado los datos a la tabla periodo imputaciones, se hace un get
           para obtener el parámetro idPeriodoImputación, que se genera automáticamente y será un dato
           de la siguiente tabla ia imputaciones proyecto*/
            Integer idPeriodoImputacion = periodoImputacionesRepository.getIdPeriodoImputacion(idCiaEmpleado,
                    fechaInicio,
                    fechaFin,
                    PERMISSION);
            Integer idActividad = solicitudPermisos.getPermiso().getIdActividad();
            //Post en la tabla de imputación proyectos
            IaImputacionesProyectos iaImputacionesProyectos = new IaImputacionesProyectos();
            iaImputacionesProyectos.setIdPeriodoImputacion(idPeriodoImputacion);
            iaImputacionesProyectos.setIdProyecto(0);
            iaImputacionesProyectos.setIdTipoActividad(idActividad);
            iaImputacionesProyectos.setIdEstadoImputacion(3);
            iaImputacionesProyectos.setObservaciones(PERMISSION);
            iaImputacionesProyectos.setIdCiaValidador(userUidCia);
            iaImputacionesProyectos.setFechaAlta(empleado.getFechaAlta());
            iaImputacionesProyectos.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
            iaImputacionesProyectos.setFechaModi(null);
            iaImputacionesProyectos.setIdCiaUsuarioModi(null);
            imputacionesProyectosRepository.save(iaImputacionesProyectos);
            //Obtengo el idPeriodoImputacion para pasar todos los datos posteriormente a la siguiente tabla:
            Integer idImputacionProyecto = imputacionesProyectosRepository.getIdImputacionProyecto(
                    idPeriodoImputacion, 0, idActividad, 3);
            //Jornada que tiene el empleado
            BigDecimal jornadaEmpleado = empleado.getHorasSemanales();
            if (jornadaEmpleado == null) {
                jornadaEmpleado = new BigDecimal(40);
            }
            int jornada = jornadaEmpleado.intValue();
            float horasImputadas = jornada / 5f;

            long diffTime = fechaFin.getTime() - fechaInicio.getTime();
            LocalDate fIni = LocalDate.parse(fechaInicio.toString());
            LocalDate fFin = LocalDate.parse(fechaFin.toString());

            long diffDays = DAYS.between(fIni, fFin);

            //Comprueba que la solicitud tenga como horas 0. Significará que es por días
            if (diffDays== 0 && diffTime!=0) {
                horasImputadas = calcularHorasImputadas(diffTime);

                procesarImputacionesPorDias(fechaInicio,  fechaFin, horasImputadas, idImputacionProyecto, empleado);
            }
            else if (esMismaSemana(fIni, fFin)) {
                procesarImputacionesPorDias(fechaInicio, fechaFin, horasImputadas, idImputacionProyecto, empleado);
            } else {
                procesarImputacionesPorSemanas(fechaInicio, fechaFin, horasImputadas, idImputacionProyecto, empleado);
            }
            log.info(LogConstants.LOG_RRHH_VALIDATION_PERMISSION_ID, userLoggedIn,
                    solicitudPermisos.getIdSolicitudPermiso());
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    /**
     * Método para comprobar si la imputación es dentro de una misma semana o comprende varias
     * @param fIni
     * @param fFin
     * @return
     */
    private boolean esMismaSemana(LocalDate fIni, LocalDate fFin) {
        TemporalField weekOfYear = WeekFields.of(Locale.getDefault()).weekOfYear();
        return fIni.get(weekOfYear) == fFin.get(weekOfYear) && fIni.getYear() == fFin.getYear();
    }

    /**
     * Método que realiza la imputación para permisos por dias sueltos, permisos por horas, o un rango de fechas dentro de una misma semana
     * @param fechaInicio
     * @param fechaFin
     * @param horasImputadas
     * @param idImputacionProyecto
     * @param empleado
     */
    public void procesarImputacionesPorDias(Date fechaInicio, Date fechaFin, float horasImputadas, int idImputacionProyecto, EmEmpleados empleado) {
        try {
            // Inicializa las fechas de inicio y fin a partir de los parámetros recibidos

            LocalDate fIni = LocalDate.parse(fechaInicio.toString());
            LocalDate fFin = LocalDate.parse(fechaFin.toString());

            // Calcula la diferencia en días entre las dos fechas
            long diffDays = ChronoUnit.DAYS.between(fIni, fFin);

            // Crea una lista que representará las horas imputadas para cada día de la semana
            // Inicialmente, todos los días tienen 0 horas imputadas
            List<Float> semana = new ArrayList<>(Arrays.asList(0f, 0f, 0f, 0f, 0f, 0f, 0f));

            // Obtener el día de la semana para las fechas de inicio y fin (donde 0 = Lunes, 6 = Domingo)
            int diaInicial = fIni.getDayOfWeek().getValue() - 1;
            int diaFinal = fFin.getDayOfWeek().getValue() - 1;

            // Rellena la lista 'semana' con las horas imputadas
            if (diffDays == 0) {
                // Si es un solo día, imputar horas solo para el día inicial
                semana.set(diaInicial, horasImputadas);
            } else {
                // Si es un periodo, imputar horas para todos los días entre el inicial y el final
                for (int i = diaInicial; i <= diaFinal; i++) {
                    if (diaInicial < 5) {// Solo de lunes a viernes (0 = Lunes, 4 = Viernes)
                        semana.set(i, horasImputadas);
                    }
                }
            }

            // Calcula el lunes anterior a la fecha de inicio (o la fecha de inicio si es un lunes)
            LocalDate lunesAnterior = fIni.minusDays(diaInicial);

            // Crea y guarda las imputaciones en la base de datos
            for (int i = 0; i < semana.size(); i++) {
                // Crea una nueva instancia de IaImputacionesHoras
                IaImputacionesHoras iaImputacionesHoras = new IaImputacionesHoras();
                iaImputacionesHoras.setIdImputacionProyecto(idImputacionProyecto);
                iaImputacionesHoras.setHorasImputadas(semana.get(i));
                iaImputacionesHoras.setFechaAlta(empleado.getFechaAlta());
                iaImputacionesHoras.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
                iaImputacionesHoras.setFechaModi(null);
                iaImputacionesHoras.setIdCiaUsuarioModi(null);

                // Calcula la fecha de imputación a partir del lunes anterior y el índice del día actual
                LocalDate fechaImputacion = lunesAnterior.plusDays(i);
                iaImputacionesHoras.setFechaImputacion(Date.valueOf(fechaImputacion));

                // Guarda la imputación en la base de datos (ahora se guarda siempre, independientemente de las horas)
                imputacionesHorasRepository.save(iaImputacionesHoras);
            }
        } catch(Exception e){
            log.error(LOG_ERROR_RESPONSE,empleado.getIdCiaEmpleado(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    public void procesarImputacionesPorSemanas(Date fechaInicio, Date fechaFin, float horasImputadas, int idImputacionProyecto, EmEmpleados empleado) {
        try{
            LocalDate fIni = LocalDate.parse(fechaInicio.toString());
            LocalDate fFin = LocalDate.parse(fechaFin.toString());

            // Calcula la diferencia en días entre las dos fechas
            long totalDays = ChronoUnit.DAYS.between(fIni, fFin) + 1; // +1 para incluir el día final

            // Crea una lista que representará las horas imputadas para cada día de la semana
            // Inicialmente, todos los días tienen 0 horas imputadas
            List<Float> semana = new ArrayList<>(Arrays.asList(0f, 0f, 0f, 0f, 0f, 0f, 0f));

            // Inicializa las fechas de recorrido
            LocalDate currentStart = fIni;

            // Itera a través de cada semana completa o parcial
            while (totalDays > 0) {
                // Calcula el día de la semana para la fecha actual
                int diaInicial = currentStart.getDayOfWeek().getValue() - 1;  // Convertir a índice basado en 0

                // Calcula cuántos días quedan en la semana actual
                int daysInWeek = (int) Math.min(totalDays, 7 - diaInicial);

                // Rellena la lista 'semana' con las horas imputadas para los días correspondientes
                for (int i = 0; i < daysInWeek; i++) {
                    int diaActual = diaInicial + i;
                    if (diaActual < 5) {  // Solo de lunes a viernes (0 = Lunes, 4 = Viernes)
                        semana.set(diaActual, horasImputadas);
                    }
                }
                // Calcula el lunes de la semana actual
                LocalDate lunes = currentStart.minusDays(diaInicial);

                // Crea y guarda las imputaciones en la base de datos para la semana actual
                for (int i = 0; i < semana.size(); i++) {
                    IaImputacionesHoras iaImputacionesHoras = new IaImputacionesHoras();
                    iaImputacionesHoras.setIdImputacionProyecto(idImputacionProyecto);
                    iaImputacionesHoras.setHorasImputadas(semana.get(i));
                    iaImputacionesHoras.setFechaAlta(empleado.getFechaAlta());
                    iaImputacionesHoras.setIdCiaUsuarioAlta(empleado.getIdCiaUsuarioAlta());
                    iaImputacionesHoras.setFechaModi(null);
                    iaImputacionesHoras.setIdCiaUsuarioModi(null);

                    LocalDate fechaImputacion = lunes.plusDays(i);
                    iaImputacionesHoras.setFechaImputacion(Date.valueOf(fechaImputacion));

                    imputacionesHorasRepository.save(iaImputacionesHoras);
                }

                // Reduce el número total de días restantes
                totalDays -= daysInWeek;

                // Mueve la fecha de inicio al primer día de la siguiente semana
                currentStart = currentStart.plusDays(daysInWeek);

                // Reinicia la lista 'semana' a 0 horas para la siguiente iteración
                semana = new ArrayList<>(Arrays.asList(0f, 0f, 0f, 0f, 0f, 0f, 0f));
            }
        } catch(Exception e){
            log.error(LOG_ERROR_RESPONSE, empleado.getIdCiaEmpleado(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    /*-----------JUSTIFICANTES-------------*/

    /**
     * Método para la subida del justificante
     *
     * @param multipartFile Archivo multiparfile
     * @param usuario       Usuario que lo sube
     * @param idSolicitud   Identificador de la solicitud
     * @throws IOException       Excepción de tipo IOException
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void subidaJustificante(MultipartFile multipartFile, String extension, String usuario, Integer idSolicitud) throws IOException, IntranetException {
        PmSolicitudPermiso solicitud = solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
        Path directorio = Paths.get(ROOT_DIRECTORY + DIRECTORIO_JUSTIFIANTES + BARRA + usuario);

        if (!Files.exists(directorio)) {
            Files.createDirectories(directorio);
        }
        try {
            /* Formato nombre del archivo guardado*/
            String fechaInicio = formateDate(solicitud.getFechaInicio());
            String fechaFin = formateDate(solicitud.getFechaFin());
            fechaFin = fechaFin.replace("/", "-");
            fechaInicio = fechaInicio.replace("/", "-");
            //Creo el nombre del archivo
            String fileName = usuario + fechaInicio + "_" + fechaFin + "." + extension;
            File file = new File(directorio + BARRA + fileName);
            //Hago las validaciones necesarias
            validateFilenameLength(fileName, usuario);
            validateFileExtension(fileName, usuario);
            //Guardo la ruta en la bbdd
            solicitud.setJustificante(file.toString());
            log.info(LogConstants.LOG_UPLOAD_JUSTIFICANTE, usuario, fileName);
            //Actualizo el estado de la solicitud
            solicitudesPermisosRepository.updateSolicitudPermisoState(idSolicitud, ESTADO_PENDIENTE_VALIDACION_JUSTIFICANTE, null);
            solicitudesPermisosRepository.save(solicitud);
            //Guardo el archivo subido con el nombre generado y la ruta generada
            try (FileOutputStream fileOutputStream = new FileOutputStream(file)) {
                fileOutputStream.write(multipartFile.getBytes());
            }
            /* Notificaciones */
            EmEmpleados empleado = solicitud.getEmpleado();
            String periodo = "[" + formateDate(solicitud.getFechaInicio()) + "]" + "  -  " + "[" + formateDate(solicitud.getFechaFin()) + "]";
            //To: RRHH ; cc:empleado
            notificacionAltaJustificante(null, empleado, empleado, periodo);

        } catch (Exception e) {
            log.error(e);
            throw e;
        }
    }

    /**
     * Método que elimina el justificante guardado en local
     *
     * @param idSolicitud Identificador de la solicitud
     * @throws IOException Excepción de tipo IOException
     */
    public void eliminacionJustificante(Integer idSolicitud) throws IOException, IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        //Obtengo la solicitud que se desea eliminar
        PmSolicitudPermiso solicitudPermiso = solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
        try {
            //Se obtiene la ruta en donde se encuentra el archivo
            Path uploadDirectory = Paths.get(solicitudPermiso.getJustificante());
            log.info(LogConstants.LOG_DELETE_JUSTIFICANTE, userLoggedIn, idSolicitud);
            //Se elimina
            Files.delete(uploadDirectory);
        } catch (Exception e) {
            log.error(e);
            throw e;
        }
    }

    /**
     * Método para descargar el justificante
     *
     * @param idSolicitud  Identificador de la solicitud
     * @param userLoggedIn Usuario que lo desea descargar
     * @return Resource del justificante
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    @Override
    public Resource descargaJustificante(Integer idSolicitud, String userLoggedIn) throws IntranetException {
        //Se obtiene la solicitud
        PmSolicitudPermiso solicitudPermiso = solicitudesPermisosRepository.findByIdSolicitudPermiso(idSolicitud);
        if ((solicitudPermiso.getJustificante() == null || solicitudPermiso.getJustificante().isEmpty())) {
            throw new IntranetException(FILE_NOT_FOUND);
        }
        try {
            log.info(LogConstants.LOG_DOWNLOAD_JUSTIFICANTE, userLoggedIn, idSolicitud);
            //Se obtiene la ruta en donde se encuentra el archivo
            Path uploadDirectory = Paths.get(solicitudPermiso.getJustificante());
            if (Files.exists(uploadDirectory)) {
                //Devuelve el archivo
                return new UrlResource(uploadDirectory.toUri());
            } else {
                throw new IntranetException(FILE_NOT_FOUND);
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(e);
        }

    }


    /*---------------FORMATO FECHAS---------------*/

    /**
     * Método para dar formato a la fecha
     *
     * @param fecha Fecha que se desea formatear
     * @return Fecha formateada
     */
    public String formateDate(java.util.Date fecha) {
        //Formato dd/MM/yyyy
        DateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");
        return formatoFecha.format(fecha);

    }

    /**
     * Método para dar formato a la fecha por horas
     *
     * @param fecha Fecha que se desea formatear
     * @return Fecha formateada
     */
    public String formateDateConHoras(java.util.Date fecha) {
        //formato hh:mm dd/MM/yyyy
        DateFormat formatoFecha = new SimpleDateFormat("hh:mm dd/MM/yyy");
        return formatoFecha.format(fecha);
    }

    /*---------------NOTIFICACIONES---------------*/

    /**
     * Método para notificar de la solicitud de permiso
     *
     * @param to          Destinatario
     * @param cc          En copia
     * @param empleado    Empleado solicitante
     * @param periodo     Periodo solicitado
     * @param tipoPermiso Tipo de permiso solicitado
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void notificacionSolicitudPermisos(EmEmpleados to, EmEmpleados cc, EmEmpleados empleado, String periodo, String tipoPermiso) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_EMAIL_SOLICITUD_PERMISO, userLoggedIn);
            emailService.solicitudPermisos(SecurityUtils.getCurrentUserLogin(), to, cc, empleado, periodo, tipoPermiso);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    /**
     * @param to          Destinatario
     * @param cc          En copia
     * @param empleado    Empleado solicitante
     * @param periodo     Periodo de la solicitud
     * @param tipoPermiso Tipo de permiso
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void notificacionManagerRRHH(EmManager to, EmEmpleados cc, EmEmpleados empleado, String periodo, String tipoPermiso) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_EMAIL_MANAGER_RRHH, userLoggedIn);
            emailService.notificacionPermisoManagerRRHH(SecurityUtils.getCurrentUserLogin(), to, cc, empleado, periodo, tipoPermiso);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    /**
     * Método para notificar del rechazo de un permiso
     *
     * @param to          Destinatario
     * @param cc          En copia
     * @param empleado    Empleado solicitante
     * @param periodo     Periodo solicitado
     * @param tipoPermiso Tipo de permiso solicitado
     * @param motivo      Motivo del rechazo
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void notificacionRechazoPermiso(EmEmpleados to, EmManager cc, EmEmpleados empleado, String periodo, String tipoPermiso, String motivo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_EMAIL_RECHAZO_SOLICITUD, userLoggedIn);

            log.info("EmEmpleados to:, EmManager cc:, EmEmpleados empleado:, String periodo, String tipoPermiso, String motivo {} {} {} {} {} {} ", to, cc, empleado, periodo, tipoPermiso, motivo);

            // Validación para evitar NullPointerException
            if (to == null || to.getEmail() == null || to.getEmail().isEmpty()) {
                log.error("Destinatario o correo no válido.");
                throw new IntranetException("El destinatario o el correo no son válidos.");
            }
            if (periodo == null || motivo == null || motivo.isEmpty()) {
                log.error("El periodo o el motivo son nulos o vacíos.");
                throw new IntranetException("El periodo o el motivo no pueden ser nulos o vacíos.");
            }

            // Verifica si el CC (copia) es válido, y procede a enviar el correo
            if (cc != null && cc.getEmail() != null && !cc.getEmail().isEmpty()) {
                // Enviar con CC
                emailService.rechazoSolicitudPermiso(SecurityUtils.getCurrentUserLogin(), to, cc, empleado, periodo, tipoPermiso, motivo);
            } else {
                // Enviar sin CC
                emailService.rechazoSolicitudPermiso(SecurityUtils.getCurrentUserLogin(), to, null, empleado, periodo, tipoPermiso, motivo);
                log.warn("El EmManager cc es nulo o no tiene un email válido, no se incluirá en la copia del correo.");
            }
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    /**
     * Método para generar la notificación cunado la solicitud se encuentra aprobada (sin justificante)
     *
     * @param to       Destinatario
     * @param cc       En copia
     * @param empleado Empleado solicitante
     * @param periodo  Periodo de la solicitud
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void notificacionSolicitudAprobada(EmEmpleados to, EmManager cc, EmEmpleados empleado, String periodo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_EMAIL_APROBACION_SOLICITUD, userLoggedIn);
            emailService.notificacionPermisoAprobado(SecurityUtils.getCurrentUserLogin(), to, cc, empleado, periodo);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    /**
     * Método para notificar la cancelación de permiso por parte del solicitante
     *
     * @param to          Destinatario
     * @param cc          En copia
     * @param empleado    Empleado solicitante
     * @param periodo     Periodo solicitado
     * @param tipoPermiso Tipo de permiso solicitado
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void notificacionCancelacionPermiso(EmManager to, EmEmpleados cc, EmEmpleados empleado, String periodo, String tipoPermiso) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_EMAIL_CANCELACION_SOLICITUD, userLoggedIn);
            emailService.cancelacionSolicitudPermiso(SecurityUtils.getCurrentUserLogin(), to, cc, empleado, periodo, tipoPermiso);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    /**
     * Método para notificar la subida del justificante del empleado solicitante
     *
     * @param to       Destinatario
     * @param cc       En copia
     * @param empleado Empleado solicitante
     * @param periodo  Periodo de la solicitud
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void notificacionAltaJustificante(EmEmpleados to, EmEmpleados cc, EmEmpleados empleado, String periodo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_EMAIL_ALTA_JUSTIFICANTE, userLoggedIn);
            emailService.notificacionAltaJustificante(SecurityUtils.getCurrentUserLogin(), to, cc, empleado, periodo);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    /**
     * Método para la notificación a los PLs
     *
     * @param to          Destinatario
     * @param cc          En copia
     * @param empleado    Empleado solicitante
     * @param periodo     Periodo solicitado
     * @param tipoPermiso Tipo de permiso solicitado
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void notificacionPls(List<EmEmpleados> to, List<EmEmpleados> cc, EmEmpleados empleado, String tipoPermiso, String periodo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_EMAIL_PLS_PERMISOS, userLoggedIn);
            emailService.avisoPermisoPls(SecurityUtils.getCurrentUserLogin(), to, cc, empleado, tipoPermiso, periodo);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    /**
     * Método para la notificación cunado se aprueba el justificante
     *
     * @param to       Destinatario
     * @param cc       En copia
     * @param empleado Empleado solicitante
     * @param periodo  Periodo de solicitud
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void notificacionJustificanteAprobado(EmEmpleados to, EmEmpleados cc, EmEmpleados empleado, String periodo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_EMAIL_JUSTIFICANTE_APROBADO, userLoggedIn);
            emailService.notificacionJustificanteAprobado(SecurityUtils.getCurrentUserLogin(), to, cc, empleado, periodo);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    /**
     * Notificación cuando se rechaza el justificante
     *
     * @param to       Destinatario
     * @param cc       En copia
     * @param empleado Empleado solicitante
     * @param periodo  Periodo de la solicitud
     * @param motivo   Motivo del rechazo
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    public void notificacionRechazoJustificante(EmEmpleados to, EmEmpleados cc, EmEmpleados empleado, String periodo, String motivo) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            log.info(LogConstants.LOG_EMAIL_RECHAZO_JUSTIFICANTE, userLoggedIn);
            emailService.notificacionJustificanteRechazado(SecurityUtils.getCurrentUserLogin(), to, cc, empleado, periodo, motivo);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error(e);
            throw new IntranetException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    /*---------------VALIDACIONES JUSTIFICANTE---------------*/

    /**
     * Método para la validación de la longitud del nombre del justificante
     *
     * @param justificante Justificante que se desea comprobar
     * @param userLoggedIn Usuario loggeado
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    private void validateFilenameLength(String justificante, String userLoggedIn) throws IntranetException {
        if (justificante.contains("\\")) {
            justificante = justificante.substring(justificante.lastIndexOf('\\') + 1);
        } else if (justificante.contains("/")) {
            justificante = justificante.substring(justificante.lastIndexOf('/') + 1);
        }

        if (justificante.length() > 100) {
            log.error(LogConstants.LOG_CARACTER2,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(MAX_LENGTH_FIELD_EXCEEDED);
        }
    }

    /**
     * Método utilizado para comprobar la extensión del formato subido
     *
     * @param justificante Nombre del justificante con su extensión
     * @param userLoggedIn Usuario loggeado
     * @throws IntranetException Excepción controlada de tipo IntranetException
     */
    private void validateFileExtension(String justificante, String userLoggedIn) throws IntranetException {
        final String REGEX = "^.*\\s*\\.+(?:XLSX|DOCX|PDF|PNG)$";
        if (justificante.contains("\\")) {
            justificante = justificante.substring(justificante.lastIndexOf('\\') + 1);
        } else if (justificante.contains("/")) {
            justificante = justificante.substring(justificante.lastIndexOf('/') + 1);
        }

        final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
        final Matcher MATCHER = PATTERN.matcher(justificante);

        if (!MATCHER.find()) {
            log.error(LogConstants.LOG_EXTENSION,
                    userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(INVALID_FILE_EXTENSION);
        }
    }

    public ModelAndView getPermisosExcel(List<ValidacionPermisosDTO> listaPermisos, HttpServletResponse response) throws IntranetException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        log.info(LogConstants.LOG_EXPORTPROJECTEXCEL, userLoggedIn);

        try
        {
            Map<String, Object> mapaAuxiliar = new HashMap<>();
            mapaAuxiliar.put(Constants.CONTENIDO_LITERAL, listaPermisos);

            response.setHeader("Content-Disposition", "attachment; filename=\"consultaProyectos.xlsx\"");
            PermisosExcelView permisosExcelView = new PermisosExcelView();

            return new ModelAndView(permisosExcelView, mapaAuxiliar);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

}