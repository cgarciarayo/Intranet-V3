package es.futurespace.intranet.service.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.solicitudes.SolicitudesSobreesfuerzoRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;

import static es.futurespace.intranet.exception.ErroresEnum.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_ADMIN;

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
    public SolicitudesServiceImpl(SolicitudesSobreesfuerzoRepository solicitudesSobreesfuerzoRepository, EmpleadosRepository empleadosRepository, EmailService emailService) {
        this.solicitudesSobreesfuerzoRepository = solicitudesSobreesfuerzoRepository;
        this.empleadosRepository = empleadosRepository;
        this.emailService = emailService;
    }

    @Override
    public List<EmDiasSobreesfuerzo> getSolicitudesSobreesfuerzoPendienteValidar() throws IntranetException {
        this.checkAdminPermissions();
        return solicitudesSobreesfuerzoRepository.getSolicitudesSobreesfuerzoByIdEstado(ESTADO_PENDIENTE);
    }

    @Override
    public void validarSolicitudSobreesfuerzo(EmDiasSobreesfuerzo solicitudSobreesfuerzo) throws IntranetException {
        this.checkAdminPermissions();

        EmDiasSobreesfuerzo sobreesfuerzo = solicitudesSobreesfuerzoRepository.getSolicitudSobreesfuerzoById(solicitudSobreesfuerzo.getIdSolicitudSE());
        if (sobreesfuerzo == null)
            throw new IntranetException(ERROR_SOLICITUD_NOT_FOUND);

        solicitudSobreesfuerzo.setFechaModi(new Timestamp(System.currentTimeMillis()));
        solicitudSobreesfuerzo.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

        if (solicitudesSobreesfuerzoRepository.updateSolicitudSobreesfuerzo(solicitudSobreesfuerzo.getIdEstado(), new Timestamp(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia(), solicitudSobreesfuerzo.getIdSolicitudSE()) != 1)
            throw new IntranetException(ERROR_SOLICITUD_UPDATE_ESTADO);

        EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(solicitudSobreesfuerzo.getIdCiaEmpleado());
        emp.setDiasSobreesfuerzo(emp.getDiasSobreesfuerzo() + solicitudSobreesfuerzo.getNumeroDias());
        emp.setDiasVacacionesTotal(emp.getDiasVacacionesTotal() + solicitudSobreesfuerzo.getNumeroDias());
        empleadosRepository.updateDiasSobreesfuerzoEmpleado(emp.getDiasSobreesfuerzo(), emp.getDiasVacacionesTotal(), solicitudSobreesfuerzo.getIdCiaUsuarioModi(), emp.getIdCiaEmpleado());

        try {
            if (solicitudSobreesfuerzo.getIdEstado() == ESTADO_VALIDADA)
                emailService.solicitudSobreesfuerzoValidada(SecurityUtils.getCurrentUserLogin(), solicitudSobreesfuerzo, sobreesfuerzo.getEmpleado(), sobreesfuerzo.getEmSolicitor());
//            else if (sobreesfuerzo.getIdEstado() == ESTADO_RECHAZADA)
//                emailService.solicitudSobreesfuerzoRechazada(SecurityUtils.getCurrentUserLogin(), solicitudSobreesfuerzo, sobreesfuerzo.getEmpleado(), sobreesfuerzo.getEmSolicitor());
        }catch (Exception e){
            e.printStackTrace();
        }
    }

//    private void sendMail(EmDiasSobreesfuerzo sobreesfuerzo, EmEmpleados emp, EmEmpleados man) {
////        String emailManager = emp.getEmail();
////        String emailEmpleado = man.getEmail();
//        String emailManager = "amrubio@futurespace.es";
//        String emailEmpleado = "jcano@futurespace.es";
//        String a = "fdbonilla@futurespace.es";
//        List<String> to = new ArrayList<>();
//        to.add(emailManager);
//
//        String manager = man.getNombre() + " " + man.getPrimerApellido() + " " + man.getSegundoApellido();
//        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
//        String body = "";
//        if(sobreesfuerzo.getIdEstado() == ESTADO_VALIDADA)
//            body = String.format(MailConstants.OVEREXERTION_DAYS_REQUEST_VALIDATED_BY_RRHH, sobreesfuerzo.getNumeroDias(), manager, empleado);
//        else if(sobreesfuerzo.getIdEstado() == ESTADO_RECHAZADA)
//            body = String.format(MailConstants.OVEREXERTION_DAYS_REQUEST_REJECTED_BY_RRHH, sobreesfuerzo.getNumeroDias(), manager, empleado, "PORQUE PUEDO");
//
//        try {
//            emailService.solicitudSobreesfuerzoValidada(SecurityUtils.getCurrentUserLogin(), to, new ArrayList<String>(), body);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//    }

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
            log.error("[{}] - User has not admin role", userLoggedIn);
            throw new IntranetException(UNAUTHORIZED_ROL);
        }
    }
}
