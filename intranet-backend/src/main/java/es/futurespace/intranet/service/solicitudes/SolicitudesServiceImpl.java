package es.futurespace.intranet.service.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.solicitudes.SolicitudesSobreesfuerzoRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.sql.Timestamp;
import java.util.List;

import static es.futurespace.intranet.utils.enums.ErroresEnum.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_ADMIN;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_MANAGER;

@Service
public class SolicitudesServiceImpl implements SolicitudesService {

    private static final Logger log = FsLogManager.getLogger(SolicitudesServiceImpl.class);

    private static final Integer ESTADO_PENDIENTE = 1;
    private static final Integer ESTADO_VALIDADA = 2;
    private static final Integer ESTADO_RECHAZADA = 3;

    private final SolicitudesSobreesfuerzoRepository solicitudesSobreesfuerzoRepository;
    private final EmpleadosRepository empleadosRepository;
    private final EmailService emailService;

    @Autowired
    public SolicitudesServiceImpl(SolicitudesSobreesfuerzoRepository solicitudesSobreesfuerzoRepository,
                                  EmpleadosRepository empleadosRepository, EmailService emailService) {
        this.solicitudesSobreesfuerzoRepository = solicitudesSobreesfuerzoRepository;
        this.empleadosRepository = empleadosRepository;
        this.emailService = emailService;
    }

    /**
     * Este método devuelve todas las solicitudes de sobreesfuerzo pendientes de validar por RRHH, de tal forma que
     * las solicitudes más antiguas son las que llegan antes que las más nuevas.
     *
     * @return
     * @throws IntranetException
     */
    @Override
    public List<EmDiasSobreesfuerzo> getSolicitudesSobreesfuerzoPendienteValidar() throws IntranetException {
        //this.checkAdminPermissions();

        List<EmDiasSobreesfuerzo> sobreEsfuerzoList = solicitudesSobreesfuerzoRepository.getSolicitudesSobreesfuerzoByIdEstado(ESTADO_PENDIENTE);

        for (EmDiasSobreesfuerzo solicitud : sobreEsfuerzoList) {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaEmpleado());
            empleado.setManager(null);
            EmEmpleados emSolitor = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaSolicitor());
            emSolitor.setManager(null);

            solicitud.setEmSolicitor(emSolitor);
            solicitud.setEmpleado(empleado);
        }
        return sobreEsfuerzoList;
    }

    @Override
    public Page<EmDiasSobreesfuerzo> getAllSolicitudesSobreesfuerzoByManager(Pageable pageable) throws IntranetException {
        this.checkManagerPermissions();
        Page<EmDiasSobreesfuerzo> sobreEsfuerzoList = solicitudesSobreesfuerzoRepository.getAllSolicitudesByFechaAlta(pageable.previousOrFirst());
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();
        for (EmDiasSobreesfuerzo solicitud : sobreEsfuerzoList) {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaEmpleado());
            empleado.setManager(null);
            EmEmpleados emSolitor = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaSolicitor());
            emSolitor.setManager(null);
            if (userUidCia.toString().equals(empleado.getIdCiaManager().toString())) {
                solicitud.setEmSolicitor(emSolitor);
                solicitud.setEmpleado(empleado);
            }
        }
        return sobreEsfuerzoList;
    }

    @Override
    public Page<EmDiasSobreesfuerzo> getAllSolicitudesSobreesfuerzoByFechaAlta(Pageable pageable) throws IntranetException {
        this.checkAdminPermissions();
        if (pageable == null) {
            log.error(LogConstants.LOG_PAGEABLE_NULL);
            throw new IntranetException(ERROR_GETTING_PAGINATION_DATA);
        }
        Page<EmDiasSobreesfuerzo> sobreEsfuerzoList
                = solicitudesSobreesfuerzoRepository.getAllSolicitudesByFechaAltaPage(pageable.previousOrFirst());
        for (EmDiasSobreesfuerzo solicitud : sobreEsfuerzoList) {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaEmpleado());
            empleado.setManager(null);
            EmEmpleados emSolitor = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaSolicitor());
            emSolitor.setManager(null);

            solicitud.setEmSolicitor(emSolitor);
            solicitud.setEmpleado(empleado);
        }
        return sobreEsfuerzoList;
    }

    @Override
    public void validarSolicitudSobreesfuerzo(EmDiasSobreesfuerzo solicitudSobreesfuerzo, String motivoRechazo) throws IntranetException {
        //this.checkAdminPermissions();

        EmDiasSobreesfuerzo sobreesfuerzo =
                solicitudesSobreesfuerzoRepository.getSolicitudSobreesfuerzoById(solicitudSobreesfuerzo.getIdSolicitudSE());
        if (sobreesfuerzo == null)
            throw new IntranetException(ERROR_SOLICITUD_NOT_FOUND);

        solicitudSobreesfuerzo.setFechaModi(new Timestamp(System.currentTimeMillis())); // Cambiar new TimeStamp por new Date y probar de nuevo
        solicitudSobreesfuerzo.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

        if (solicitudesSobreesfuerzoRepository.updateSolicitudSobreesfuerzo(solicitudSobreesfuerzo.getIdEstado(), new Timestamp(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia(), solicitudSobreesfuerzo.getIdSolicitudSE()) != 1)
            throw new IntranetException(ERROR_SOLICITUD_UPDATE_ESTADO);

        try {
            if (solicitudSobreesfuerzo.getIdEstado().equals(ESTADO_VALIDADA)) {
                // Si la solicitud es validada por RRHH, se añaden dias de sobreesfuerzo a las vacaciones del empleado adjunto a la solicitud
                EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(solicitudSobreesfuerzo.getIdCiaEmpleado());
                emp.setDiasSobreesfuerzo(emp.getDiasSobreesfuerzo() + solicitudSobreesfuerzo.getNumeroDias());
                emp.setDiasVacacionesTotal(emp.getDiasVacacionesTotal() + solicitudSobreesfuerzo.getNumeroDias());
                empleadosRepository.updateDiasSobreesfuerzoEmpleado(emp.getDiasSobreesfuerzo(), emp.getDiasVacacionesTotal(), solicitudSobreesfuerzo.getIdCiaUsuarioModi(), emp.getIdCiaEmpleado());

                emailService.solicitudSobreesfuerzoValidada(SecurityUtils.getCurrentUserLogin(), solicitudSobreesfuerzo,
                        empleadosRepository.getEmployeeByidCia(sobreesfuerzo.getIdCiaEmpleado()),
                        empleadosRepository.getEmployeeByidCia(sobreesfuerzo.getIdCiaSolicitor()));
            } else if (solicitudSobreesfuerzo.getIdEstado().equals(ESTADO_RECHAZADA)) {
                emailService.solicitudSobreesfuerzoRechazada(SecurityUtils.getCurrentUserLogin(), solicitudSobreesfuerzo,
                        empleadosRepository.getEmployeeByidCia(sobreesfuerzo.getIdCiaEmpleado()),
                        empleadosRepository.getEmployeeByidCia(sobreesfuerzo.getIdCiaSolicitor()), motivoRechazo);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void saveSobreesfuerzo(EmDiasSobreesfuerzo emDiasSobreesfuerzo) throws IntranetException {
        solicitudesSobreesfuerzoRepository.saveSobreesfuerzo(emDiasSobreesfuerzo.getIdCiaEmpleado(),
                emDiasSobreesfuerzo.getIdCiaSolicitor(), emDiasSobreesfuerzo.getNumeroDias(),
                emDiasSobreesfuerzo.getJustificacion(), emDiasSobreesfuerzo.getIdEstado(), emDiasSobreesfuerzo.getIdProyecto());
        try {
            emailService.avisoSolicitudSobreesfuerzo(SecurityUtils.getCurrentUserLogin(), emDiasSobreesfuerzo,
                    empleadosRepository.getEmployeeByidCia(emDiasSobreesfuerzo.getIdCiaEmpleado()),
                    empleadosRepository.getEmployeeByidCia(emDiasSobreesfuerzo.getIdCiaSolicitor()),
                    emDiasSobreesfuerzo.getJustificacion());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de administrador
     *
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkAdminPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_ADMIN.getIdRol())).findAny().orElse(null) == null) {
            log.error(LogConstants.LOG_NOT_ADMIN_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }

    /**
     * Método para comprobar si el empleado tiene rol de manager
     *
     * @throws IntranetException cuando no tiene permisos ni de manager ni de administrador
     */
    private void checkManagerPermissions() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleadoLogged = SecurityUtils.getCurrentUser();
        if (empleadoLogged.getRoles().stream().filter(
                rol -> rol.getIdRol().equals(ROLE_MANAGER.getIdRol())).findAny().orElse(null) == null) {
            log.error(LogConstants.LOG_NOT_MANAGER_ROLE, userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }
}
