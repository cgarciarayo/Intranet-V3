package es.futurespace.intranet.service.email;

import com.microsoft.graph.models.*;
import com.microsoft.graph.requests.AttachmentCollectionPage;
import com.microsoft.graph.requests.GraphServiceClient;
import es.futurespace.intranet.dto.ia.IaSemanaIncompletaDTO;
import es.futurespace.intranet.dto.mantenimiento.DomicilioEmpleadoEmailDTO;
import es.futurespace.intranet.email.templates.MailBean;
import es.futurespace.intranet.email.templates.MailTemplateLoader;
import es.futurespace.intranet.email.templates.tags.*;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.mantenimiento.EmManager;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.CorreoConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.RouterEnum;
import jakarta.mail.MessagingException;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

import static es.futurespace.intranet.utils.enums.EstadoVacacionesEnum.*;
import static java.time.temporal.ChronoUnit.DAYS;

@Service
@Log4j2
public class EmailService {

//    private final MailSender mailSender;
    private final Environment env;
    private final ValidadoresRepository validadoresRepository;
    private static final String url = "notification.url";

    @Value("${spring.profiles.active}")
    private String activeProfile;
    @Autowired
    private final GraphServiceClient<?> graphClient;

    public EmailService(Environment env, ValidadoresRepository validadoresRepository, GraphServiceClient<?> graphClient) {
        this.env = env;
        this.validadoresRepository = validadoresRepository;
        this.graphClient = graphClient;
    }

    /**
     * Envia correos correspondientes de solicitud de vacaciones
     *
     * @param trId                  identificador de la operacion
     * @param emp                   empleado que ha solicitado las vacaciones
     * @param proyectosEmpleadoList proyectos en los que se encuentra el empleado
     * @param periodos              dias de vacaciones solicitados
     * @throws MessagingException Si falla el envio de correso
     */
    public void solicitudVacaciones(String trId, EmEmpleados emp, List<PrProyectos> proyectosEmpleadoList, List<String> periodos) throws MessagingException, IntranetException {
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        List<String> to = Arrays.asList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        LocalDate fechaInicio = LocalDate.parse(periodos.get(0).substring(0, 10), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String urlEntorno = env.getProperty(url);
        String path;
        List<Integer> idProyectos = new ArrayList<>();
        String showActions = "Esta acción requiere de su validación en la web de la intranet.";

        // Dia solicitado MENOR o IGUAL a fecha actual
        if (DAYS.between(LocalDate.now(), fechaInicio) <= 0) {
            List<String> toSubList = to.subList(0, 2);
            List<String> emailPLs = new ArrayList<>();
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {
                //Correo para PL
                //Aviso a los PL's en copia
                //Que el PL no sea el mismo empleado
                if (!proyectoAux.getIdCiaRT().equals(emp.getIdCiaEmpleado())) {
                    String emailPL = proyectoAux.getResponsableTecnico().getEmail();
                    //Que el PL no este ya en el to y que no se añada varias veces el PL
                    if (!toSubList.contains(emailPL) && !emailPLs.contains(emailPL)) {
                        emailPLs.add(emailPL);
                    }
                }
            }
            // Correo para RRHH y el Manager
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.subList(0, 2));
            path = urlEntorno + RouterEnum.validacionVacacionesPL;
            showActions = "";
            enviarCorreo(to.subList(0, 2), emailPLs, null, trId, new TagSolicitudVacaciones(empleado, periodos.toString(), path,showActions));
        }
        // Dia solicitado MAYOR a fecha actual y empleado solicitante sin proyecto
        else if (proyectosEmpleadoList.isEmpty()) {
            // Correo para Manager
            path = urlEntorno + RouterEnum.validacionVacacionesManager;
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.get(1));
            enviarCorreo(to.subList(1, 2), null, null, trId, new TagSolicitudVacaciones(empleado, periodos.toString(), path,showActions));
        }
        // Dia solicitado MAYOR a fecha actual y empleado solicitante con proyecto
        else {
            //Agrupar correos PL
            List<String> emailValidador = new ArrayList<>();
            List<PrValidadores> validadoresAssigned2Project = new ArrayList<>();
            List<PrValidadores> validadoresAssigned2ProjectAux = new ArrayList<>();
            List<String> emailsManager = new ArrayList<>();

            for (PrProyectos proyectoAux : proyectosEmpleadoList) {


                if (!proyectoAux.getIdCiaRT().equals(emp.getIdCiaEmpleado())) {

                    idProyectos.add(proyectoAux.getIdProyecto());
                    validadoresAssigned2Project = validadoresRepository.findActiveValidadoresByIdProyecto(
                            proyectoAux.getIdProyecto());
                    validadoresAssigned2ProjectAux.addAll(validadoresAssigned2Project);
                } else {
                    if (!emailsManager.contains(emp.getManager().getEmail())) {
                        emailsManager.add(emp.getManager().getEmail());
                    }

                }
            }

            //Envío de correo a Validadores
            for (PrValidadores proyectoAuxValidador : validadoresAssigned2ProjectAux) {
                Integer idCiaEmpleado= SecurityUtils.getCurrentUserUidCia();
                if(Objects.equals(idCiaEmpleado, proyectoAuxValidador.getIdCiaEmpleado())){
                    continue;
                }
                String emailValid = proyectoAuxValidador.getEmpleado().getEmail();
                emailValidador.add(emailValid);
                String datoProyecto = proyectoAuxValidador.getIdProyecto().toString() + " - " + proyectoAuxValidador.getProyecto().getNombre();
                path = urlEntorno + RouterEnum.validacionVacacionesPL;
                enviarCorreo(emailValidador, null, null, trId,
                        new TagSolicitudVacacionesPL(empleado, datoProyecto, periodos.toString(), path));
                emailValidador.clear();
            }
            //Envío de correo a los PLs
            Map<String, String> listaMails = agruparCorreosPL(proyectosEmpleadoList, emp.getIdCiaEmpleado());
            for (String email : listaMails.keySet()) {
                log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, email);
                path = urlEntorno + RouterEnum.validacionVacacionesPL;
                enviarCorreo(Collections.singletonList(email), null, null, trId,
                        new TagSolicitudVacacionesPL(empleado, listaMails.get(email), periodos.toString(), path));
            }
            //Envío del correo al mánager, en caso de que el empleado sea PL y no este asignado a ningun otro proyecto
            if (!emailsManager.isEmpty() && listaMails.isEmpty()) {
                path = urlEntorno + RouterEnum.validacionVacacionesManager;
                log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.get(1));
                enviarCorreo(emailsManager, null, null, trId, new TagSolicitudVacaciones(empleado, periodos.toString(), path,showActions));
            }
        }

        // Correo para empleado solicitante
        log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.get(2));
        try {
            enviarCorreo(to.subList(2, 3), null, null, trId, new TagSolicitudVacacionesEmpleado(periodos.toString(),
                    empleado));
        } catch (MessagingException e) {
            throw e;
        }
    }

    /**
     * Envia correos correspondientes de cancelacion de vacaciones
     *
     * @param trId                  identificador de la operacion
     * @param emp                   empleado que ha solicitado las vacaciones
     * @param proyectosEmpleadoList proyectos en los que se encuentra el empleado
     * @param periodos              dias de vacaciones solicitados
     * @param estadoSolicitud       estado de la solicitud a cancelar
     * @throws MessagingException Si falla el envio de correos
     */
    public void cancelaVacaciones(String trId, EmEmpleados emp, List<PrProyectos> proyectosEmpleadoList,
                                  List<String> periodos, Integer estadoSolicitud) throws MessagingException {
        List<String> emailValidador = new ArrayList<>();
        List<PrValidadores> validadoresAssigned2Project = new ArrayList<>();
        List<PrValidadores> validadoresAssigned2ProjectAux = new ArrayList<>();
        List<Integer> idProyectos = new ArrayList<>();
        for (PrProyectos proyectoAux : proyectosEmpleadoList) {
            if (!proyectoAux.getIdCiaRT().equals(emp.getIdCiaEmpleado())) {
                idProyectos.add(proyectoAux.getIdProyecto());

                for (Integer idproyecto : idProyectos) {
                    validadoresAssigned2Project = validadoresRepository.findActiveValidadoresByIdProyecto(
                            idproyecto);
                    validadoresAssigned2ProjectAux.addAll(validadoresAssigned2Project);

                }
            }
        }

        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        List<String> to = Arrays.asList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());

        //Agrupar correos PL
        Map<String, String> listaMails = agruparCorreosPL(proyectosEmpleadoList, emp.getIdCiaEmpleado());

        // Solicitud cancelada PENDIENTE de VALIDACION PL/RT
        if (estadoSolicitud.equals(PENDIENTE_PL.getIdEstadoVacaciones())) {
            for (PrValidadores proyectoAuxValidador : validadoresAssigned2ProjectAux) {
                String emailValid = proyectoAuxValidador.getEmpleado().getEmail();
                String datoProyecto = proyectoAuxValidador.getIdProyecto().toString() + " - " + proyectoAuxValidador.getProyecto().getNombre();
                emailValidador.add(emailValid);
                enviarCorreo(emailValidador, null, null, trId,
                        new TagSolicitudVacacionesCanceladaPL(empleado, datoProyecto, periodos.toString()));

            }
            for (String email : listaMails.keySet()) {
                enviarCorreo(Collections.singletonList(email), null, null,
                        trId, new TagSolicitudVacacionesCanceladaPL(empleado, listaMails.get(email), periodos.toString()));
            }
        }

        // Solicitud cancelada PENDIENTE de VALIDACION MANAGER
        else if (estadoSolicitud.equals(PENDIENTE_MANAGER.getIdEstadoVacaciones())) {
            // Aviso manager
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.get(1));
            enviarCorreo(to.subList(1, 2), new ArrayList<>(listaMails.keySet()), null, trId,
                    new TagSolicitudVacacionesCancelada(empleado, periodos.toString()));
        }
        // Solicitud cancelada PENDIENTE de VALIDACION RRHH o esta VALIDADA
        else if (estadoSolicitud.equals(PENDIENTE_RRHH.getIdEstadoVacaciones()) || estadoSolicitud.equals(VALIDADA.getIdEstadoVacaciones())) {
            //Aviso a RRHH y Manager
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.subList(0, 2));
            enviarCorreo(to.subList(0, 2), new ArrayList<>(listaMails.keySet()), null, trId,
                    new TagSolicitudVacacionesCancelada(empleado, periodos.toString()));
        }

        // Confirmación al empleado de cancelación de solicitud de vacaciones
        log.debug(LogConstants.LOG_MAIL_VACATION_CANCELED, trId, to.get(2));
        enviarCorreo(to, null, null, trId,
                new TagSolicitudVacacionesCanceladaEmpleado(periodos.toString(), empleado));
    }

    /**
     * Envia correos correspondientes al recordatorio de validacion de vacaciones
     *
     * @param trId                  identificador de la operacion
     * @param emp                   empleado que ha solicitado las vacaciones
     * @param proyectosEmpleadoList proyectos en los que se encuentra el empleado
     * @param periodo               dias de vacaciones solicitados
     * @param estadoSolicitud       estado de la solicitud a cancelar
     * @param urgente               indica si la validacion es urgente
     * @throws MessagingException Si falla el envio de correos
     */
    public void recordatorioValidacion(String trId, EmEmpleados emp, List<PrProyectos> proyectosEmpleadoList, String periodo, Integer estadoSolicitud, boolean urgente) throws MessagingException {
        List<String> to = Arrays.asList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        String urlEntorno = env.getProperty(url);
        String path;

        // Validacion pendiente PL
        if (estadoSolicitud.equals(PENDIENTE_PL.getIdEstadoVacaciones())) {

            //Agrupar correos PL
            Map<String, String> listaMails = agruparCorreosPL(proyectosEmpleadoList, emp.getIdCiaEmpleado());

            for (String email : listaMails.keySet()) {
                path = urlEntorno + RouterEnum.validacionVacacionesPL;
                log.debug(LogConstants.LOG_MAIL_VACATION_CANCELED, trId, email);
                enviarCorreo(Collections.singletonList(email), null, null, trId,
                        urgente ? new TagSolicitudVacacionesRecordatorioPLUrgente(empleado, listaMails.get(email),
                                periodo, path) : new TagSolicitudVacacionesRecordatorioPL(empleado, listaMails.get(email), periodo, path)
                );
            }
        }
        // Validacion pendiente Manager
        else if (estadoSolicitud.equals(PENDIENTE_MANAGER.getIdEstadoVacaciones())) {
            // Aviso manager
            path = urlEntorno + RouterEnum.validacionVacacionesManager;
            log.debug(LogConstants.LOG_MAIL_VACATION_CANCELED, trId, to.get(1));
            enviarCorreo(to.subList(1, 2), null, null, trId,
                    urgente ? new TagSolicitudVacacionesRecordatorioUrgente(empleado, periodo, path) :
                            new TagSolicitudVacacionesRecordatorio(empleado, periodo, path)
            );
        }
        // Validadcion pendiente RRHH
        else if (estadoSolicitud.equals(PENDIENTE_RRHH.getIdEstadoVacaciones()) || estadoSolicitud.equals(DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones())) {
            log.debug(LogConstants.LOG_MAIL_VACATION_CANCELED, trId, to.get(0));
            path = urlEntorno + RouterEnum.validacionVacacionesRRHH;
            enviarCorreo(to.subList(0, 1), null, null, trId,
                    urgente ? new TagSolicitudVacacionesRecordatorioUrgente(empleado, periodo, path) :
                            new TagSolicitudVacacionesRecordatorio(empleado, periodo, path)
            );
        }
    }

    /**
     * Envia correos correspondientes a la validacion de vacaciones
     *
     * @param trId             identificador de la operacion
     * @param emp              empleado que ha solicitado las vacaciones
     * @param periodos         dias de vacaciones solicitados
     * @param estadoSolicitud  estado de la solicitud a validar
     * @param empleadoOperante
     * @throws MessagingException Si falla el envio de correos
     */
    public void solicitudVacacionesValidada(String trId, EmEmpleados emp, List<PrProyectos> proyectosEmpleadoList, List<String> periodos, Integer estadoSolicitud, EmEmpleados empleadoOperante, boolean PLIsManager, String plTag) throws MessagingException {
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        String emOperante = empleadoOperante.getNombre() + " " + empleadoOperante.getPrimerApellido() + " " + empleadoOperante.getSegundoApellido();
        List<String> to = Arrays.asList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        String urlEntorno = env.getProperty(url);
        String path;

        List<Integer> idProyectos = new ArrayList<>();

        for (PrProyectos proyectoAux : proyectosEmpleadoList) {
            idProyectos.add(proyectoAux.getIdProyecto());

        }

        // Validada por MANAGER
        // Si ha validado el PL, pero el PL es a parte manager de un empleado,
        if (estadoSolicitud.equals(PENDIENTE_MANAGER.getIdEstadoVacaciones()) || PLIsManager == true) {
            String manager = emp.getManager().getNombre() + " " + emp.getManager().getPrimerApellido() + " " + emp.getManager().getSegundoApellido();
            // Correo a empleado solicitud validada por manager
            log.debug(LogConstants.LOG_MAIL_VACATION_VALIDATED, trId, to.get(2));
            enviarCorreo(to.subList(2, 3), null, null, trId, new TagSolicitudVacacionesValidadaByManager(manager, periodos.toString(), empleado));
            // Aviso a RRHH para validar
            path = urlEntorno + RouterEnum.validacionVacacionesRRHH;
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.get(0));
            String showActions = "Esta acción requiere de su validación en la web de la intranet.";
            enviarCorreo(to.subList(0, 1), null, null, trId, new TagSolicitudVacaciones(empleado, periodos.toString(), path,showActions));
        }
        // Validado por PL
        else if (estadoSolicitud.equals(PENDIENTE_PL.getIdEstadoVacaciones())) {
            // Correo a empleado solicitud validada por PL
            log.debug(LogConstants.LOG_MAIL_VACATION_VALIDATED, trId, to.get(2));
            enviarCorreo(to.subList(2, 3), null, null, trId, new TagSolicitudVacacionesValidadaByPL(plTag, periodos.toString(), empleado));
            // Aviso a manager para validar
            path = urlEntorno + RouterEnum.validacionVacacionesManager;
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.get(1));
            String showActions = "Esta acción requiere de su validación en la web de la intranet.";
            enviarCorreo(to.subList(1, 2), null, null, trId, new TagSolicitudVacaciones(empleado, periodos.toString(), path,showActions));
        }
        // Validada por RRHH
        else if (estadoSolicitud.equals(VALIDADA.getIdEstadoVacaciones()) || estadoSolicitud.equals(DISFRUTADA.getIdEstadoVacaciones())) {
            // Correo a empleado solicitud validada por RRHH
            log.debug(LogConstants.LOG_MAIL_VACATION_VALIDATED, trId, to.get(2));
            enviarCorreo(to.subList(2, 3), null, null, trId, new TagSolicitudVacacionesValidada(periodos.toString(), empleado));
            Set<String> emailResponsables = new LinkedHashSet<>();
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {
                if (!proyectoAux.getIdCiaRT().equals(emp.getIdCiaEmpleado())) {
                    emailResponsables.add(proyectoAux.getResponsableTecnico().getEmail());
                }
            }
            emailResponsables.addAll(to.subList(1, 2));
            enviarCorreo(new ArrayList<>(emailResponsables), null, null, trId, new TagSolicitudVacacionesValidadaResponsables(empleado, periodos.toString()));
        }
    }

    /**
     * Envia correos correspondientes al rechazo de vacaciones
     *
     * @param trId            identificador de la operación
     * @param emp             empleado que ha solicitado las vacaciones
     * @param periodos        días de vacaciones solicitados
     * @param estadoSolicitud estado de la solicitud a validar
     * @param rechazo         motivo del rechazo
     * @throws MessagingException Si falla el envío de correos
     */
    public void solicitudVacacionesRechazada(String trId, EmEmpleados emp, List<PrProyectos> proyectos,
                                             List<String> periodos, Integer estadoSolicitud, String rechazo,
                                             EmEmpleados empleadoOperante, boolean PLIsManager) throws MessagingException {

        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        List<String> to = Arrays.asList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        List<String> emailPLs = new ArrayList<>();
        List<String> emailPLsManager = new ArrayList<>();
        List<String> emailPLsValidador = new ArrayList<>();
        List<Integer> idProyectos = new ArrayList<>();
        List<String> emailValidador = new ArrayList<>();
        List<PrValidadores> validadoresAssigned2Project = new ArrayList<>();
        List<PrValidadores> validadoresAssigned2ProjectAux = new ArrayList<>();

        for (PrProyectos proyectoAux : proyectos) {
            idProyectos.add(proyectoAux.getIdProyecto());

        }
        for (Integer idproyecto : idProyectos) {
            validadoresAssigned2Project = validadoresRepository.findActiveValidadoresByIdProyecto(
                    idproyecto);
            validadoresAssigned2ProjectAux.addAll(validadoresAssigned2Project);

        }

        for (PrProyectos proyectoAux : proyectos) {
            if (proyectoAux.getIdCiaRT() != null && proyectoAux.getIdCiaRT().intValue() != emp.getIdCiaEmpleado().intValue()) {
                String emailPL = proyectoAux.getResponsableTecnico().getEmail();
                //Que el PL no este ya en el to y que no se añada varias veces el PL
                if (!to.contains(emailPL) && !emailPLs.contains(emailPL)) {
                    emailPLs.add(emailPL);
                }
                for (PrValidadores proyectoAuxValidador : validadoresAssigned2ProjectAux) {
                    String emailValid = proyectoAuxValidador.getEmpleado().getEmail();
                    emailValidador.add(emailValid);
                    emailPLsValidador = Arrays.asList(emailValid, emailPL);
                    emailPLsManager = Arrays.asList(emailPL, emp.getManager().getEmail(), emailValid);

                }

            }
        }
        // Rechazada por PL
        if (estadoSolicitud.equals(RECHAZADA_PL.getIdEstadoVacaciones()) || PLIsManager == true) {

            // Correo al empleado
            log.debug(LogConstants.LOG_MAIL_VACATION_REJECTED, trId, to.get(2));
            if (PLIsManager) {
                String nombrePl = empleadoOperante.getNombre() + " " + empleadoOperante.getPrimerApellido() + " " + empleadoOperante.getSegundoApellido();
                enviarCorreo(to.subList(1, 3), emailPLs, null, trId,
                        new TagSolicitudVacacionesRechazadaByPL(nombrePl, periodos.toString(), rechazo, emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));

            } else {
                String nombrePl = empleadoOperante.getNombre() + " " + empleadoOperante.getPrimerApellido() + " " + empleadoOperante.getSegundoApellido();
                enviarCorreo(to.subList(2, 3), emailPLs, null, trId,
                        new TagSolicitudVacacionesRechazadaByPL(nombrePl, periodos.toString(), rechazo, emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
            }

        }
        // Rechazo por manager
        else if (estadoSolicitud.equals(RECHAZADA_MANAGER.getIdEstadoVacaciones())) {
            String manager = emp.getManager().getNombre() + " " + emp.getManager().getPrimerApellido() + " " + emp.getManager().getSegundoApellido();
            // Correo al empleado
            log.debug(LogConstants.LOG_MAIL_VACATION_REJECTED, trId, to.get(2));
            enviarCorreo(to.subList(2, 3), emailPLsManager, null, trId,
                    new TagSolicitudVacacionesRechazadaByManager(manager, periodos.toString(), rechazo, emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
        }
        // Rechazo por RRHH
        else if (estadoSolicitud.equals(RECHAZADA_RRHH.getIdEstadoVacaciones())) {
            // Correo al empleado
            log.debug(LogConstants.LOG_MAIL_VACATION_REJECTED, trId, to.get(2));
            enviarCorreo(to.subList(2, 3), null, null, trId, new TagSolicitudVacacionesRechazada(periodos.toString(), rechazo));
            //Agrupar correos PL
            Map<String, String> listaMails = agruparCorreosPL(proyectos, emp.getIdCiaEmpleado());

            // Correo a los PL
            for (String email : listaMails.keySet()) {
                log.debug(LogConstants.LOG_MAIL_VACATION_REJECTED, trId, email);
                enviarCorreo(Collections.singletonList(email), null, null, trId,
                        new TagSolicitudVacacionesRechazadaByRRHHPL(empleado, listaMails.get(email), periodos.toString(),
                                rechazo));
                for (PrValidadores proyectoAuxValidador : validadoresAssigned2ProjectAux) {
                    String emailValid = proyectoAuxValidador.getEmpleado().getEmail();
                    emailValidador.add(emailValid);
                    enviarCorreo(emailValidador, null, null, trId,
                            new TagSolicitudVacacionesRechazadaByRRHHPL(empleado, listaMails.get(email), periodos.toString(),
                                    rechazo));

                }
            }

            // Correo al manager si el email del PL es diferente al email del manager
            int idCiaManager = emp.getIdCiaManager();
            ArrayList<String> emailManagerList = new ArrayList<>();
            emailManagerList.add(emp.getManager().getEmail());
            boolean isManagerPl = false;
            for (PrProyectos proyecto: proyectos){
                if (proyecto.getIdCiaRT() == idCiaManager) {
                    isManagerPl = true;
                    break;
                }
            }
            if (!isManagerPl){
                log.debug(LogConstants.LOG_MAIL_VACATION_REJECTED, trId, to.get(1));
                enviarCorreo(emailManagerList, null, null, trId,
                        new TagSolicitudVacacionesRechazadaByRRHHManager(empleado, periodos.toString(), rechazo));

            }
        }
    }

    private Map<String, String> agruparCorreosPL(List<PrProyectos> proyectosEmpleadoList, Integer idCiaEmpleado) {

        Map<String, String> listaMails = new HashMap<>();

        // Ordena mail
        for (PrProyectos proyectoAux : proyectosEmpleadoList) {
            String proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
            String emailPL = proyectoAux.getResponsableTecnico().getEmail();
            //En el caso de que sea el PL el que haya solicitado las vacaciones no se mandará un correo a el mismo
            if (!proyectoAux.getIdCiaRT().equals(idCiaEmpleado)) {
                if (listaMails.containsKey(emailPL)) {
                    String proyectos = listaMails.get(emailPL);
                    proyectos += ", " + proyectoIdNombre;
                    listaMails.put(emailPL, proyectos);
                } else {
                    listaMails.put(emailPL, proyectoIdNombre);
                }
            }
        }

        return listaMails;
    }

    /**
     * Envia un correo a rrhh para actualizar el numero de cuenta del empleado.
     *
     * @param trId identificador de la operacion
     * @param emp  empleado que actualiza el numero de cuenta.
     */
    public void solicitudCambioCuentaBancaria(String trId, EmEmpleados emp) throws MessagingException {
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        List<String> to;
        if(emp.getIdOficina()==2){
            to = Arrays.asList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH));/*, env.getProperty(CorreoConstants.ENV_MAIL_ASESORIA_CUENCA1), env.getProperty(CorreoConstants.ENV_MAIL_ASESORIA_CUENCA2), emp.getEmail())*/
        }
        else {
            to = Arrays.asList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH)/*,env.getProperty(CorreoConstants.ENV_MAIL_ASESORIA), emp.getEmail()*/);
        }
        log.debug(LogConstants.LOG_MAIL_BANK_ACCOUNT_CHANGED, trId, to.get(0));
        enviarCorreo(to, null, null, trId, new TagSolicitudCambioCuentaBancaria(empleado,emp.getCuentaBancaria()));
    }

    /**
     * Envia los correos para las alarmas
     *
     * @param trId    identificador de la operacion
     * @param to      email de los receptores
     * @param subject asunto del correo
     * @param body    cuerpo del correo
     * @throws MessagingException Si falla el envio de correos
     */
    public void alarmaProyecto(String trId, List<String> to, String subject, String body) throws MessagingException {
        log.debug(LogConstants.LOG_MAIL_PROJECT_ALARM, trId, to);
        enviarCorreo(to, null, null, trId, new TagAlarmaProyecto(subject, body));
    }

    /**
     * Cron para enviar correo avisando de que faltan 3 dias para que finalice el proyecto
     */
    public void cronFinalizacionProyecto(String trId, List<String> to, List<String> cc, PrProyectos proyecto) throws MessagingException {
        log.debug(LogConstants.LOG_MAIL_PROJECT_ALARM, trId, to);
        enviarCorreo(to, cc, null, trId, new TagCronProyectoFechaFin(proyecto.getIdProyecto().toString(), proyecto.getNombre(), proyecto.getFechaFin().toString()));
    }

    /**
     * Método para enviar los correos de avisos de overtime de conexión online
     *
     * @param trId        identificador de la operacion
     * @param emp         empleado que ha solicitado las vacaciones
     * @param horas       horas de overtime
     * @param fechaLimite fecha limite de ficaje
     * @throws MessagingException Si falla el envio de correos
     */
    public void cronFichajesOvertime(String trId, EmEmpleados emp, Integer horas, String fechaLimite) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_CRON_SIGNINGS, trId, to);
        enviarCorreo(to, null, null, trId, new TagCronFichajesOvertime(horas.toString(), fechaLimite, emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
    }

    /**
     * Método para enviar los correos de avisos de desconexión online tras superar el overtime permitido
     *
     * @param trId        identificador de la operacion
     * @param emp         empleado que ha solicitado las vacaciones
     * @param horas       horas de overtime
     * @param fechaLimite fecha limite de ficaje
     * @throws MessagingException Si falla el envio de correos
     */
    public void cronFichajesCutOff(String trId, EmEmpleados emp,Integer horas, String fechaLimite) throws MessagingException {
        List<String> to = new ArrayList<>();
        to.add(emp.getEmail());
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        String idCia = emp.getIdCiaEmpleado().toString();
        log.debug(LogConstants.LOG_MAIL_CRON_SIGNINGS, trId, to);
        // Correo a empleado
        enviarCorreo(to, null, null, trId, new TagCronFichajesCutOff(horas.toString(), fechaLimite, empleado));
        // Correo a manager
        if (emp.getManager() != null){
            enviarCorreo(Collections.singletonList(emp.getManager().getEmail()), null, null, trId,
                    new TagCronFichajesCutOffManager(empleado, idCia, horas.toString(), fechaLimite, emp.getManager().getNombre() + " " + emp.getManager().getPrimerApellido() + " " + emp.getManager().getSegundoApellido()));
        }
    }



    /**
     * Método para enviar un correo a RRHH para que establezca los dias de vacaciones
     *
     * @param trId identificador de la operacion
     * @throws MessagingException si el envío de correos falla
     */
    public void cronVacacionesReminder(String trId) throws MessagingException {
        List<String> to = Collections.singletonList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        String urlEntorno = env.getProperty(url);
        String path = urlEntorno + RouterEnum.calendarios;
        log.debug(LogConstants.LOG_MAIL_CRON_HOLIDAYS, trId, to);
        enviarCorreo(to, null, null, trId, new TagCronVacacionesNextYearReminder(path));
    }

    /**
     * Cron que envía un correo electrónico a RRHH si existen vacaciones pendientes de justificar
     * por parte de RRHH
     *
     * @param trId identificador de la operación
     * @throws MessagingException si el envío de correos falla
     */
    public void cronVacacionesValidationRRHHReminder(String trId) throws MessagingException {
        List<String> to = Collections.singletonList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        String urlEntorno = env.getProperty(url);
        String path = urlEntorno + RouterEnum.validacionVacacionesRRHH;
        enviarCorreo(to, null, null, trId, new TagCronVacacionesReminderRRHH(path));
        log.debug(LogConstants.LOG_MAIL_CRON_HOLIDAYS, trId, to);
    }

    /**
     * Método para enviar un correo a RRHH para cuando la actualizacion de los contadores
     * de vacaciones de los empleados ha tenido exito
     *
     * @param trId identificador de la operacion
     * @throws MessagingException si el envío de correos falla
     */
    public void cronVacacionesSuccess(String trId) throws MessagingException {
        List<String> to = Collections.singletonList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        log.debug(LogConstants.LOG_MAIL_CRON_HOLIDAYS, trId, to);
        enviarCorreo(to, null, null, trId, new TagCronVacacionesNextYearSuccess());
    }

    /**
     * Método para enviar un correo a RRHH para cuando la actualizacion de los contadores
     * de vacaciones de los empleados ha sufrido algun error
     *
     * @param trId identificador de la operacion
     * @throws MessagingException si el envío de correos falla
     */
    public void cronVacacionesError(String trId) throws MessagingException {
        List<String> to = Collections.singletonList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        log.debug(LogConstants.LOG_MAIL_CRON_HOLIDAYS, trId, to);
        enviarCorreo(to, null, null, trId, new TagCronVacacionesNextYearError());
    }

    /**
     * Método para enviar un correo a RRHH cuando ha habido un error al eliminar una tarjeta
     *
     * @param trId    identificador de la operacion
     * @param card    tarjeta borrado fallado
     * @param modulos modulo de control de acceso
     * @throws MessagingException si el envío de correos falla
     */
    public void avisoTarjetasErrorDeleteCard(String trId, AcTarjetas card, String modulos) throws MessagingException {
        List<String> to = Collections.singletonList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        log.debug(LogConstants.LOG_MAIL_CARD_NOTIFICATION, trId, to);
        enviarCorreo(to, null, null, trId, new TagAvisoTarjetaErrorDeleteCard(card.getIdCiaEmpleado().toString(), modulos));
    }

    /**
     * Método para enviar un correo a RRHH cuando las tarjetas de fichajes de las raspberries
     * no coinciden con las de BBDD
     *
     * @param trId  identificador de la operacion
     * @param error informacion del error
     * @throws MessagingException si el envío de correos falla
     */
    public void avisoTarjetasErrorCardsMatch(String trId, String error) throws MessagingException {
        List<String> to = Collections.singletonList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        log.debug(LogConstants.LOG_MAIL_CARD_NOTIFICATION, trId, to);
        enviarCorreo(to, null, null, trId, new TagAvisoTarjetaErrorCardsMatch(error));
    }

    /**
     * Método para enviar un correo a RRHH cuando ha habido un error en el volcado de fichajes de las raspberries
     *
     * @param trId  identificador de la operacion
     * @param error informacion del error
     * @throws MessagingException si el envío de correos falla
     */
    public void avisoTarjetasErrorSignsRaspberry(String trId, String error) throws MessagingException {
        List<String> to = Collections.singletonList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        log.debug(LogConstants.LOG_MAIL_CARD_NOTIFICATION, trId, to);
        enviarCorreo(to, null, null, trId, new TagAvisoTarjetaErrorSingsRaspberry(error));
    }

    /**
     * Método para enviar correos de aviso al asignar un empleado al equipo de trabajo de un proyecto.
     *
     * @param trId identificador de la operacion
     * @param emp  empleado asignado
     * @param pro  proyecto al que se asigna
     * @throws MessagingException si el envío de correos falla
     */
    public void avisoAsignacion(String trId, EmEmpleados emp, PrProyectos pro) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to, "");
        enviarCorreo(to, null, null, trId, new TagProyectoAsignacion(pro.getIdProyecto().toString(), pro.getNombre(), emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
    }

    /**
     * Método para enviar correos de aviso al asignar un empleado como validador de un proyecto.
     *
     * @param trId identificador de la operacion
     * @param emp  empleado asignado
     * @param pro  proyecto al que se asigna
     * @throws MessagingException si el envío de correos falla
     */
    public void avisoAsignacionValidador(String trId, EmEmpleados emp, PrProyectos pro) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to, "");
        enviarCorreo(to, null, null, trId, new TagProyectoAsignacionValidador(pro.getIdProyecto().toString(), pro.getNombre(), emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
    }

    /**
     * Método para enviar correos de aviso al asignar un empleado como RT de un proyecto.
     *
     * @param trId identificador de la operacion
     * @param emp  empleado asignado
     * @param pro  proyecto al que se asigna
     * @throws MessagingException si el envío de correos falla
     */
    public void avisoPL(String trId, EmEmpleados emp, PrProyectos pro) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to, "");
        enviarCorreo(to, null, null, trId, new TagProyectoAsignacionPL(pro.getIdProyecto().toString(), pro.getNombre(), emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
    }
    /**
     * Método para enviar correos de aviso al asignar un empleado como PL de un proyecto.
     *
     * @param trId identificador de la operacion
     * @param emp  empleado asignado
     * @param pro  proyecto al que se asigna
     * @throws MessagingException si el envío de correos falla
     */
    /*public void avisoPL(String trId, EmEmpleados emp, PrProyectos pro) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to,"");
        enviarCorreo(to, null, null, trId, new TagProyectoAsignacionRT(pro.getIdProyecto().toString(), pro.getNombre(), emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
    }*/

    /**
     * Método para enviar correos de aviso al asignar un empleado como RC de un proyecto.
     *
     * @param trId identificador de la operacion
     * @param emp  empleado asignado
     * @param pro  proyecto al que se asigna
     * @throws MessagingException si el envío de correos falla
     */
    public void avisoRC(String trId, EmEmpleados emp, PrProyectos pro) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        List<String> tomanager = Collections.singletonList(emp.getManager().getEmail());
        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to, tomanager);
        enviarCorreo(to, tomanager, null, trId, new TagProyectoAsignacionRC(pro.getIdProyecto().toString(), pro.getNombre(), emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
    }

    public void avisoSegundoRC(String trId, EmEmpleados emp, PrProyectos pro) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to, "");
        enviarCorreo(to, null, null, trId, new TagProyectoAsignacionSegundoRT(pro.getIdProyecto().toString(), pro.getNombre(), empleado));
    }

    public void avisoManager(String trId, EmEmpleados emp, EmEmpleados man) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        List<String> toManager = Collections.singletonList(man.getEmail());
        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to, toManager);
        enviarCorreo(to, toManager, null, trId, new TagEmpleadoAsignacionManager(man.getNombre() + " " + man.getPrimerApellido() + " " + man.getSegundoApellido(), emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));

    }

    /**
     * El objetivo de este método es enviar un correo electrónico para notificar que las vacaciones de un empleado no
     * caducan. Se construye y envía el correo electrónico con una plantilla que incluye información del empleado.
     * @param trId El ID de transacción para el seguimiento
     * @param emp Representa al empleado al que se notifica.
     * @param man Representa al mánager del empleado que recibe una copia del correo.
     **/
    public void avisoVacacionesNoCaducan(String trId, EmEmpleados emp, EmEmpleados man) throws MessagingException {
        // Lista de destinatarios principales.
        List<String> to = Collections.singletonList(emp.getEmail());
        // Lista de destinatarios en copia.
        List<String> carbonCopy = Collections.singletonList(man.getEmail());

        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to, carbonCopy);
        enviarCorreo(to, carbonCopy, null, trId, new TagEmpleadoManagerVacacionesNoCaducan(emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));

    }

    /**
     * Envia correos correspondientes a la solicitud de sobreesfuerzo
     *
     * @param trId identificador de la operacion
     * @param ss   solicitud de sobresfuerzo
     * @param emp  empleado que ha solicitado las vacaciones
     * @param man  manager del empleado solicitante
     * @throws MessagingException Si falla el envio de correos
     */
    public void avisoSolicitudSobreesfuerzo(String trId, EmDiasSobreesfuerzo ss, EmEmpleados emp, EmEmpleados man) throws MessagingException {
        List<String> toRrhh = Collections.singletonList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        List<String> toEmpAndManager = Arrays.asList(man.getEmail(), emp.getEmail());
        String manager = man.getNombre() + " " + man.getPrimerApellido() + " " + man.getSegundoApellido();
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        String urlEntorno = env.getProperty(url);
        String path = urlEntorno + RouterEnum.validacionSolicitudesSobreesfuerzo;

        log.debug(LogConstants.LOG_MAIL_OVEREXERTION_DAYS_SOLICITUD, trId, toRrhh);
        enviarCorreo(toRrhh, null, null, trId, new TagSolicitudSobreesfuerzo(manager, empleado, ss.getNumeroDias().toString(), ss.getJustificacion(), path));

        log.debug(LogConstants.LOG_MAIL_OVEREXERTION_DAYS_SOLICITUD, trId, toEmpAndManager);
        enviarCorreo(toEmpAndManager, null, null, trId, new TagSolicitudSobreesfuerzoManagerEmpleado(manager, empleado, ss.getNumeroDias().toString(), ss.getJustificacion(), path));
    }

    /**
     * Envia correos correspondientes a la validacion de solicitudes de sobreesfuerzo
     *
     * @param trId identificador de la operacion
     * @param ss   solicitud de sobresfuerzo
     * @param emp  empleado que ha solicitado las vacaciones
     * @param man  manager del empleado solicitante
     * @throws MessagingException Si falla el envio de correos
     */
    public void solicitudSobreesfuerzoValidada(String trId, EmDiasSobreesfuerzo ss, EmEmpleados emp, EmEmpleados man) throws MessagingException {
        List<String> to = Arrays.asList(man.getEmail(), emp.getEmail(), env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        String manager = man.getNombre() + " " + man.getPrimerApellido() + " " + man.getSegundoApellido();
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();

        log.debug(LogConstants.LOG_MAIL_OVEREXERTION_DAYS, trId, to);
        enviarCorreo(to, null, null, trId, new TagSolicitudSobreesfuerzoValidada(manager, empleado, ss.getNumeroDias().toString()));
    }

    /**
     * Envia correos correspondientes al rechazo de solitudes de sobreesfuerzo
     *
     * @param trId identificador de la operacion
     * @param ss   solicitud de sobresfuerzo
     * @param emp  empleado que ha solicitado las vacaciones
     * @param man  manager del empleado solicitante
     * @throws MessagingException Si falla el envio de correos
     */
    public void solicitudSobreesfuerzoRechazada(String trId, EmDiasSobreesfuerzo ss, EmEmpleados emp, EmEmpleados man, String motivoRechazo) throws MessagingException {
        List<String> to = Arrays.asList(man.getEmail(), emp.getEmail(), env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        String manager = man.getNombre() + " " + man.getPrimerApellido() + " " + man.getSegundoApellido();
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();

        log.debug(LogConstants.LOG_MAIL_OVEREXERTION_DAYS, trId, to);
        enviarCorreo(to, null, null, trId, new TagSolicitudSobreesfuerzoRechazada(manager, empleado, ss.getNumeroDias().toString(), motivoRechazo));
    }

    /**
     * Envia correos correspondientes al recordatorio de rellenar una IA
     *
     * @param trId        identificador de la operacion
     * @param emp         empleado al que se le va a enviar el email
     * @param proyecto    proyecto al que no ha imputado el empleado
     * @param fechaInicio fecha de inicio del período de imputación
     * @param fechaFin    fecha de fin del período de imputación
     * @throws MessagingException Si falla el envio de correos
     */
    public void emailRecordatorioRellenarIA(String trId, EmEmpleados emp, PrProyectos proyecto,
                                            String fechaInicio, String fechaFin) throws MessagingException {

        if(emp!=null && !emp.isExcluidoNotificaciones()){
            String urlEntorno = env.getProperty(url);
            String path = urlEntorno + RouterEnum.iaSemanal;
            List<String> to = Collections.singletonList(emp.getEmail());
            log.debug(LogConstants.LOG_MAIL_ACTIVITY_ALLOCATION_REMINDER, trId, to);
            enviarCorreo(to, null, null, trId,
                    new TagRecordatorioIAPL(proyecto.getIdProyecto().toString(), proyecto.getNombre(), fechaInicio, fechaFin, path, emp.getNombre() + " " + emp.getPrimerApellido() + " "));

        }
    }

    /**
     * Envia correos correspondientes al rechazo de IAs
     *
     * @param trId        identificador de la operacion
     * @param emp         empleado al que se le va a enviar el email
     * @param proyecto    proyecto al que ha imputado el empleado
     * @param fechaInicio fecha de inicio del período de imputación
     * @param fechaFin    fecha de fin del período de imputación
     * @throws MessagingException Si falla el envio de correos
     */
    public void emailAvisoRechazoIA(String trId, EmEmpleados emp, PrProyectos proyecto,
                                    String fechaInicio, String fechaFin, String motivoRechazo) throws MessagingException, IntranetException {
        List<String> to = Collections.singletonList(emp.getEmail());
        List<String> emailsCCList = new ArrayList<>();
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        String urlEntorno = env.getProperty(url);
        String path = urlEntorno + RouterEnum.iaSemanal;
        int idValidador = SecurityUtils.getCurrentUserUidCia();
        List<PrValidadores> lista = validadoresRepository.findActiveValidadoresByIdProyecto(proyecto.getIdProyecto());

        if (proyecto.getIdProyecto() == 0) {
            emailsCCList.add(emp.getManager().getEmail());
        } else {
            if (proyecto.getIdCiaRT() != null && proyecto.getIdCiaRT().intValue() != emp.getIdCiaEmpleado().intValue()) {
                emailsCCList.add(proyecto.getResponsableTecnico().getEmail());
                for (PrValidadores validadores : lista) {
                    if (validadores.getIdCiaEmpleado().equals(idValidador))
                        emailsCCList.add(validadores.getEmpleado().getEmail());
                }
            }
        }
        for (String emailCC : emailsCCList) {
            //Que el email no este ya en el to y que no se añada varias veces
            if (!emailCC.isEmpty() && !to.contains(emailCC) && !emailsCCList.contains(emailCC)) {
                emailsCCList.add(emailCC);
            }
        }

        log.debug(LogConstants.LOG_MAIL_ACTIVITY_ALLOCATION_REJECT, trId, to);
        enviarCorreo(to, emailsCCList, null, trId,
                new TagRechazoIA(proyecto.getIdProyecto().toString(), proyecto.getNombre(), fechaInicio, fechaFin, motivoRechazo, path, empleado));
    }

    /**
     * Envia correos correspondientes al rechazo de IAs
     *
     * @param trId        identificador de la operacion
     * @param emp         empleado al que se le va a enviar el email
     * @param proyecto    proyecto al que ha imputado el empleado
     * @param fechaInicio fecha de inicio del período de imputación
     * @param fechaFin    fecha de fin del período de imputación
     * @throws MessagingException Si falla el envio de correos
     */
    public void emailAvisoManagerRtIARechazadaEditada(String trId, EmEmpleados emp, PrProyectos proyecto,
                                                      String fechaInicio, String fechaFin) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_ACTIVITY_ALLOCATION_REJECT, trId, to);
        String urlEntorno = env.getProperty(url);
        String path;
        if (proyecto.getIdProyecto() == 0) {
            path = urlEntorno + RouterEnum.validacionIAsManager;
        } else {
            path = urlEntorno + RouterEnum.validacionVacacionesPL;
        }
        enviarCorreo(to, null, null, trId,
                new TagIARechazadaEditada(proyecto.getIdProyecto().toString(), proyecto.getNombre(), fechaInicio, fechaFin, path, emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
    }
    public void emailAvisoRRHHRtIARechazadaEditada(String trId, PrProyectos proyecto,
                                                      String fechaInicio, String fechaFin, EmEmpleados emp) throws MessagingException {
        List<String> to;
        if (proyecto.getIdProyecto() != 0){
            to = Arrays.asList(emp.getEmail(), env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        }
        else{
            to = Arrays.asList(emp.getEmail(), emp.getManager().getEmail());
        }
        log.debug(LogConstants.LOG_MAIL_ACTIVITY_ALLOCATION_REJECT, trId, to);
        enviarCorreo(to, null, null, trId,
                new TagIAValidadaEditadaEmpRRHH(proyecto.getIdProyecto().toString(), proyecto.getNombre(), fechaInicio, fechaFin, emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
    }

    /**
     *
     * Envío de correos para el caso de IAs válidas tras edición en Intranet.
     *
     * @param trId
     * @param emp
     * @param proyecto
     * @param fechaInicio
     * @param fechaFin
     * @throws MessagingException
     */
    public void emailAvisoManagerRtIAEditada(String trId, EmEmpleados emp, PrProyectos proyecto,
                                             String fechaInicio, String fechaFin) throws MessagingException {

        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_ACTIVITY_ALLOCATION_REJECT, trId, to);
        String urlEntorno = env.getProperty(url);
        String path;
        if (proyecto.getIdProyecto() == 0) {
            path = urlEntorno + RouterEnum.validacionIAsManager;
        } else {
            path = urlEntorno + RouterEnum.validacionVacacionesPL;
        }
        enviarCorreo(to, null, null, trId,
                new TagIAValidadaEditada(proyecto.getIdProyecto().toString(), proyecto.getNombre(), fechaInicio, fechaFin, path, emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
    }
    public void emailAvisoRRHHRtIAEditada(String trId, PrProyectos proyecto,
                                          String fechaInicio, String fechaFin, EmEmpleados emp) throws MessagingException {

        List<String> to;
        if (proyecto.getIdProyecto() != 0){
            to = Arrays.asList(emp.getEmail(), env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        }
        else{
            to = Arrays.asList(emp.getEmail(), emp.getManager().getEmail());
        }
        log.debug(LogConstants.LOG_MAIL_ACTIVITY_ALLOCATION_REJECT, trId, to);
        enviarCorreo(to, null, null, trId,
                new TagIAValidadaEditadaEmpRRHH(proyecto.getIdProyecto().toString(), proyecto.getNombre(), fechaInicio, fechaFin, emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
    }

    public void emailAvisoCambioDomicilioHabitual(String trId, EmEmpleados emp, DomicilioEmpleadoEmailDTO direccion) throws MessagingException {
        List<String> to;
        if(emp.getIdOficina()==2){
            to = Arrays.asList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH), env.getProperty(CorreoConstants.ENV_MAIL_ASESORIA_CUENCA1),env.getProperty(CorreoConstants.ENV_MAIL_ASESORIA_CUENCA2), emp.getEmail());
        }
        else{
            to = Arrays.asList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH), env.getProperty(CorreoConstants.ENV_MAIL_ASESORIA), emp.getEmail());
        }
        log.debug(LogConstants.LOG_MAIL_RESICENSE_UPDATE, trId, to);
        enviarCorreo(to, null, null, trId,
                new TagSolicitudCambioDomicilio(emp.getNombre() + ' ' + emp.getPrimerApellido() + ' ' + emp.getSegundoApellido(),direccion));
    }
    public void emailAvisoCambioDomicilioProvisional(String trId, EmEmpleados emp, DomicilioEmpleadoEmailDTO direccion, String managerEmail) throws MessagingException {

        List<String> to = Arrays.asList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH), emp.getEmail(),managerEmail);

        log.debug(LogConstants.LOG_MAIL_RESICENSE_UPDATE, trId, to);
        enviarCorreo(to, null, null, trId,
                new TagSolicitudCambioDomicilioProvisional(emp.getNombre() + ' ' + emp.getPrimerApellido() + ' ' + emp.getSegundoApellido(),direccion));
    }

    /**
     * Correo de aviso a los mánagers de que empieza el periodo de validación al proyecto 0
     *
     * @param trId
     * @param emp
     * @param fechaInicio
     * @param fechaFin
     * @throws MessagingException
     */
    public void emailInicioPeriodoValidacionManager(String trId, EmEmpleados emp, String fechaInicio, String fechaFin) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_MANAGER_REMINDER, trId, to);
        String urlEntorno = env.getProperty(url);
        String path = urlEntorno + RouterEnum.validacionIAsManager;
        String nombreEmpleado = emp.getNombre() + ' ' + emp.getPrimerApellido() + ' ' + emp.getSegundoApellido();
        enviarCorreo(to, null, null, trId, new TagCronIaStartValidationsManager(nombreEmpleado, fechaInicio, fechaFin, path));
    }

    public void emailFinalPeriodoValidacionManager(String trId, EmEmpleados emp, String fechaInicio, String fechaFin) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_MANAGER_REMINDER, trId, to);
        String urlEntorno = env.getProperty(url);
        String path = urlEntorno + RouterEnum.validacionIAsManager;
        String nombreEmpleado = emp.getNombre() + ' ' + emp.getPrimerApellido() + ' ' + emp.getSegundoApellido();
        enviarCorreo(to, null, null, trId, new TagCronIaEndValidationsManager(nombreEmpleado, fechaInicio, fechaFin, path));
    }

    /**
     * Correo de aviso a los mánagers de que empieza el periodo de validación al proyecto 0
     *
     * @param trId
     * @param emp
     * @param fechaInicio
     * @param fechaFin
     * @throws MessagingException
     */
    public void emailInicioPeriodoValidacionRT(String trId, EmEmpleados emp, String fechaInicio, String fechaFin) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_MANAGER_REMINDER, trId, to);
        String urlEntorno = env.getProperty(url);
        String path = urlEntorno + RouterEnum.validacionIAsRT;
        String nombreEmpleado = emp.getNombre() + ' ' + emp.getPrimerApellido() + ' ' + emp.getSegundoApellido();
        enviarCorreo(to, null, null, trId, new TagCronIaStartValidationsRT(nombreEmpleado, fechaInicio, fechaFin, path));
    }

    public void emailFinalPeriodoValidacionRT(String trId, EmEmpleados emp, String fechaInicio, String fechaFin) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_MANAGER_REMINDER, trId, to);
        String urlEntorno = env.getProperty(url);
        String path = urlEntorno + RouterEnum.validacionIAsRT;
        String nombreEmpleado = emp.getNombre() + ' ' + emp.getPrimerApellido() + ' ' + emp.getSegundoApellido();
        enviarCorreo(to, null, null, trId, new TagCronIaEndValidationsRT(nombreEmpleado, fechaInicio, fechaFin, path));
    }

    /**
     * Envía correos correspondientes al recordatorio semanal de rellenar una IA
     *
     * @param trId identificador de la operacion
     * @param emp  empleado al que se le va a enviar el email
     * @throws MessagingException Si falla el envio de correos
     */
    public void cronRecordatorioRellenarIA(String trId, EmEmpleados emp) throws MessagingException {
        if(emp!=null && !emp.isExcluidoNotificaciones()) {
            List<String> to = Collections.singletonList(emp.getEmail());
            log.debug(LogConstants.LOG_MAIL_ACTIVITY_ALLOCATION_REMINDER, trId, to);
            String urlEntorno = env.getProperty(url);
            String path = urlEntorno + RouterEnum.iaSemanal;
            enviarCorreo(to, null, null, trId, new TagRecordatorioIAViernes(path, emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido()));
        }
    }

    public void solicitudPermisos(String trId, EmEmpleados destinatario, EmEmpleados copia,
                                  EmEmpleados empleado, String periodo, String tipoPermiso) throws MessagingException {
        List<String> to = Collections.singletonList(destinatario.getEmail());
        String empleadoSolicitante = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        enviarCorreo(to, null, null, trId, new TagSolicitudPermisos(empleadoSolicitante, tipoPermiso, periodo));

    }

    /**
     * Envía un correo electrónico de notificación para informar del rechazo de una solicitud de permiso.
     * 
     * @param trId        El ID de transacción relacionado con el envío del correo.
     * @param destinatario El empleado que recibirá el correo de notificación. 
     *                     Debe contener una dirección de correo electrónico válida.
     * @param copia       El manager que recibirá una copia del correo (CC), si se proporciona. 
     *                    Puede ser null si no se requiere enviar una copia.
     * @param empleado    El empleado que realizó la solicitud de permiso.
     * @param periodo     El periodo en el cual se solicitó el permiso.
     * @param tipoPermiso El tipo de permiso solicitado (e.g., vacaciones, permiso personal, etc.).
     * @param motivo      El motivo del rechazo de la solicitud, que se incluirá en el cuerpo del correo.
     * @throws MessagingException Si el destinatario no tiene un correo electrónico válido 
     *                            o si ocurre un error durante el envío del correo.
     */
    public void rechazoSolicitudPermiso(String trId, EmEmpleados destinatario, EmManager copia,
                                        EmEmpleados empleado, String periodo, String tipoPermiso, String motivo) throws MessagingException {

        if (destinatario == null || destinatario.getEmail() == null || destinatario.getEmail().isEmpty()) {
            throw new MessagingException("El destinatario no tiene un correo electrónico válido.");
        }

        List<String> to = Collections.singletonList(destinatario.getEmail());

        List<String> cc = null;

        if (copia != null && copia.getEmail() != null && !copia.getEmail().isEmpty()) {
            cc = Collections.singletonList(copia.getEmail());
        }
        String empleadoSolicitante = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();

        enviarCorreo(to, cc, null, trId, new TagRechazoSolicitudPermiso(empleadoSolicitante, tipoPermiso, periodo, motivo));
    }

    public void cancelacionSolicitudPermiso(String trId, EmManager destinatario, EmEmpleados copia,
                                            EmEmpleados empleado, String periodo, String tipoPermiso) throws MessagingException {
        List<String> to = Collections.singletonList(destinatario.getEmail());
        List<String> cc = Collections.singletonList(copia.getEmail());
        String empleadoSolicitante = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        enviarCorreo(to, cc, null, trId, new TagCancelacionPermiso(empleadoSolicitante, tipoPermiso, periodo));

    }

    public void justificantePendiente(String trId, EmEmpleados destinatario, EmEmpleados copia, String fechaSolicitud,
                                      String periodo, String tipoPermiso) throws MessagingException {
        List<String> to = Collections.singletonList(destinatario.getEmail());
        List<String> cc = Collections.singletonList(copia.getEmail());
        enviarCorreo(to, cc, null, trId, new TagCronJustificantePendiente(tipoPermiso, periodo, fechaSolicitud));

    }

    public void avisoPermisoPls(String trId, List<EmEmpleados> destinatario, List<EmEmpleados> copia, EmEmpleados empleado,
                                String periodo, String tipoPermiso) throws MessagingException {
        String empleadoSolicitante = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        for (EmEmpleados pl : destinatario) {
            List<String> to = Collections.singletonList(pl.getEmail());
            enviarCorreo(to, null, null, trId, new TagAvisoPermisoPls(empleadoSolicitante, tipoPermiso, periodo));
        }
    }

    public void notificacionPermisoManagerRRHH(String trId, EmManager destinatario, EmEmpleados copia, EmEmpleados empleado,
                                               String periodo, String tipoPermiso) throws MessagingException {
        List<String> to;
        if (destinatario == null) {
            to = Collections.singletonList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        } else {
            to = Collections.singletonList(destinatario.getEmail());
        }
        String empleadoSolicitante = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        enviarCorreo(to, null, null, trId, new TagAvisoManagerRRHH(empleadoSolicitante, periodo, tipoPermiso));
    }

    public void notificacionPermisoAprobado(String trId, EmEmpleados destinatario, EmManager copia, EmEmpleados empleado,
                                            String periodo) throws MessagingException {
        String empleadoSolicitud = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        List<String> cc = Collections.singletonList(copia.getEmail());
        List<String> to = Collections.singletonList(destinatario.getEmail());
        enviarCorreo(to, cc, null, trId, new TagSolicitudPermisoAprobada(empleadoSolicitud, periodo));
    }

    public void notificacionJustificanteAprobado(String trId, EmEmpleados destinatario, EmEmpleados copia, EmEmpleados empleado,
                                                 String periodo) throws MessagingException {
        String empleadoSolicitud = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        List<String> cc = Collections.singletonList(copia.getEmail());
        List<String> to = Collections.singletonList(destinatario.getEmail());
        enviarCorreo(to, null, null, trId, new TagNotificacionJustificanteAprobado(empleadoSolicitud, periodo));
    }

    public void notificacionJustificanteRechazado(String trId, EmEmpleados destinatario, EmEmpleados copia, EmEmpleados empleado,
                                                  String periodo, String motivo) throws MessagingException {
        String empleadoSolicitud = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        List<String> cc = Collections.singletonList(copia.getEmail());
        List<String> to = Collections.singletonList(destinatario.getEmail());
        enviarCorreo(to, cc, null, trId, new TagNotificacionJustificanteRechazado(empleadoSolicitud, periodo, motivo));

    }

    public void notificacionAltaJustificante(String trId, EmEmpleados destinatario, EmEmpleados copia, EmEmpleados empleado,
                                             String periodo) throws MessagingException {
        String empleadoSolicitud = empleado.getNombre() + " " + empleado.getPrimerApellido() + " " + empleado.getSegundoApellido();
        List<String> cc = Collections.singletonList(copia.getEmail());
        List<String> to;
        if (destinatario == null) {
            to = Collections.singletonList(env.getProperty(CorreoConstants.ENV_MAIL_RRHH));
        } else {
            to = Collections.singletonList(destinatario.getEmail());
        }
        enviarCorreo(to, cc, null, trId, new TagJustificanteAlta(empleadoSolicitud, periodo));
    }


    /**
     * Método encargado de crear el mensaje del correo electrónico con los datos pasados por parámetro
     * @param to Email o lista de destinatarios principales
     * @param cc Email o lista de destinatarios en copia
     * @param bcc Emails o lista de  destinatarios que recibirán el correo, pero los demás destinatarios (To y CC) no
     *            podrán ver sus direcciones
     * @param mailBean objeto que contiene el cuerpo y el título del mensaje
     * @return Devuelve un objeto Message con el título, el cuerpo y los diferentes destiantarios del mensaje
     * @throws MessagingException Se lanza cuando hay un error en durante el flujo al crear el mensaje que contendrá el
     *                            correo
     */
    private Message createMessage(List<String> to, List<String> cc, List<String> bcc, MailBean mailBean) throws MessagingException {

        // log.info(LogConstants.LOG_MAIL_CREATE_MESSAGE, EmailService.class.getSimpleName());

        try {
            Message message = new Message();

            // Aplicar prefijo al asunto del correo según el perfil activo
            String subjectWithPrefix = getSubjectPrefix(mailBean.getSubject());
            message.subject = subjectWithPrefix;
            message.body = new ItemBody();
            message.body.contentType = BodyType.HTML;
            message.body.content = mailBean.getBody();

            // Configurar destinatarios (To)
            List<Recipient> recipients = new ArrayList<>();
            for (String recipient : to) {
                recipients.add(createRecipient(recipient));
            }
            message.toRecipients = recipients;
            log.info(LogConstants.LOG_MAIL_TO, EmailService.class.getSimpleName(), to.size());

            // Configurar CC
            if (cc != null && !cc.isEmpty()) {
                List<Recipient> ccRecipients = new ArrayList<>();
                for (String recipient : cc) {
                    ccRecipients.add(createRecipient(recipient));
                }
                message.ccRecipients = ccRecipients;
                log.info(LogConstants.LOG_MAIL_CC, EmailService.class.getSimpleName(), to.size());
            }

            // Configurar BCC
            if (bcc != null && !bcc.isEmpty()) {
                List<Recipient> bccRecipients = new ArrayList<>();
                for (String recipient : bcc) {
                    bccRecipients.add(createRecipient(recipient));
                }
                message.bccRecipients = bccRecipients;
                log.info(LogConstants.LOG_MAIL_BCC, EmailService.class.getSimpleName(), to.size());
            }

            log.info(LogConstants.LOG_MAIL_INFO_CREATE, EmailService.class.getSimpleName());

            return message;

        } catch (Exception e) {
            log.error(LogConstants.LOG_MAIL_CREATE_MESSAGE_ERROR, EmailService.class.getSimpleName(), e);
            throw new MessagingException(LogConstants.LOG_ERROR_RESPONSE, e);
        }
    }

    /**
     * Este método se encarga de añadir imágenes embebidas (inline) al objeto Message que será enviado a través de
     * Microsoft Graph. Estas imágenes se referencian en el HTML del correo con sintaxis cid:nombreLogo.png.
     * @param message El mensaje del correo electrónico.
     * @param mailBean Contiene los adjunto inline.
     */
    private void addInlineAttachments(Message message, MailBean mailBean) {

        // Verifica que existan imágenes inline para adjuntar. Si la lista está vacía o es null, no hace nada.
        if (mailBean.getInlineAttachments() != null && !mailBean.getInlineAttachments().isEmpty()) {

            List<Attachment> attachments = new ArrayList<>();

            // Convertir tus FileAttachment en Attachments
            for (FileAttachment fileAttachment : mailBean.getInlineAttachments()) {
                attachments.add(fileAttachment);  // Agregar el FileAttachment a la lista
            }

            // Microsoft Graph espera una instancia de AttachmentCollectionPage como campo para message.attachments.
            AttachmentCollectionPage attachmentCollectionPage = new AttachmentCollectionPage(attachments, null);

            // Se asignan los adjuntos al mensaje final. Estos serán enviados embebidos en el HTML.
            message.attachments = attachmentCollectionPage;

        }
    }

    /**
     * Agrega un prefijo al asunto del correo según el perfil activo, es decir, desde que entorno se está enviando
     * el correo electrónico (Dev, Pre o Pro).
     * @param subject El título del mensaje
     * @return Devuelve el título del mensaje con el prefijo
     */
    private String getSubjectPrefix(String subject) {
        String subjectPrefix = "";

        if (Constants.SPRING_PROFILE_PREPRODUCTION.equals(activeProfile)) {
            subjectPrefix = CorreoConstants.SPRING_PROFILE_PREPRODUCTIONMAIL + " " + subject;
        } else if (Constants.SPRING_PROFILE_DEVELOPMENT.equals(activeProfile)) {
            subjectPrefix = CorreoConstants.SPRING_PROFILE_DES + " " + subject;
        } else if (Constants.SPRING_PROFILE_PRODUCTION.equals(activeProfile)) {
            subjectPrefix = subject;
        }else {
            subjectPrefix = "INTRANET LOCAL - " + subject;
        }

        return subjectPrefix;
    }

    /**
     * Método que crea un objeto Recipient que contendrá las direcciones de correos de los distintos destinatarios
     * de email o notificación.
     * @param email Dirección de correo electrónico
     * @return Devuelve un objeto Recipient con los emails de los destinatarios
     */
    private static Recipient createRecipient(String email) {
        EmailAddress emailAddress = new EmailAddress();
        emailAddress.address = email;
        Recipient recipient = new Recipient();
        recipient.emailAddress = emailAddress;
        return recipient;
    }

    public void avisoProyectosPropuestaTiempoExcesivo(EmEmpleados rc, EmEmpleados managerDelRc, PrProyectos proyecto){
        if (rc == null || rc.getEmail() == null || rc.getEmail().isBlank()) {
            log.warn("No se puede enviar el aviso de proyecto en propuesta tiempo excesivo porque el RC no existe o no tiene email. proyectoId={}",
                    proyecto.getIdProyecto());
            return;
        }
        List<String> to = Arrays.asList(rc.getEmail());
        List<String> cc = null;
        if (managerDelRc != null && managerDelRc.getEmail() != null && !managerDelRc.getEmail().isBlank()) {
            cc = Collections.singletonList(managerDelRc.getEmail());
        }
        String asunto = String.format("Aviso Proyecto %d en Propuesta sin cambios mas de 6 meses", proyecto.getIdProyecto());
        String cuerpo = String.format(
                "Este es un correo meramente informativo. Se ha detectado que el proyecto %d - %s sigue en propuesta desde hace más de 6 meses " +
                        "sin cambios de estado y ni oferta asociada. Por favor, revise el proyecto en caso de ser necesario.",
                proyecto.getIdProyecto(), proyecto.getNombre());

        try {
            enviarCorreo(to, cc, null, rc.getNombre(), new TagAlarmaProyecto(asunto, cuerpo));
            log.info("Aviso enviado para proyecto en propuesta tiempo excesivo. proyectoId={}, to={}, cc={}",
                    proyecto.getIdProyecto(), to, cc);
        } catch (MessagingException e) {
            log.error("Error enviando aviso de proyecto en propuesta tiempo excesivo. proyectoId={}, error={}",
                    proyecto.getIdProyecto(), e.getMessage(), e);
        }
    }
    public void avisoProyectoSinPlanning(EmEmpleados pl, EmEmpleados managerDelPl, PrProyectos proyecto) {
        if (pl == null || pl.getEmail() == null || pl.getEmail().isBlank()) {
            log.warn("No se puede enviar aviso de proyecto sin planning porque el PL no existe o no tiene email. proyectoId={}",
                    proyecto.getIdProyecto());
            return;
        }
        List<String> to = List.of(pl.getEmail());
        List<String> cc = managerDelPl != null && managerDelPl.getEmail() != null && !managerDelPl.getEmail().isBlank()
                ? List.of(managerDelPl.getEmail())
                : null;
        String nombreEstado = proyecto.getEstadoProyecto() != null
                ? proyecto.getEstadoProyecto().getNombre()
                : Objects.toString(proyecto.getIdEstadoProyecto(), "");
        String asunto = String.format("Aviso Proyecto %d con estado %s sin PLANIFICACIÓN",
                proyecto.getIdProyecto(), nombreEstado);
        String cuerpo = String.format(
                "Este es un correo meramente informativo. Se ha detectado que el proyecto %d - %s con estado %s no ha sido PLANIFICADO. Por favor, revise la planificación.",
                proyecto.getIdProyecto(),
                Objects.toString(proyecto.getNombre(), ""),
                nombreEstado);

        try {
            enviarCorreo(to, cc, null, pl.getNombre(), new TagAlarmaProyecto(asunto, cuerpo));
            log.info("Aviso enviado para proyecto sin planning. proyectoId={}, to={}, cc={}",
                    proyecto.getIdProyecto(), to, cc);
        } catch (MessagingException e) {
            log.error("Error enviando aviso de proyecto sin planning. proyectoId={}, error={}",
                    proyecto.getIdProyecto(), e.getMessage(), e);
        }
    }

    private String getNombreCompleto(EmEmpleados empleado) {
        return String.format("%s %s %s",
                        Objects.toString(empleado.getNombre(), ""),
                        Objects.toString(empleado.getPrimerApellido(), ""),
                        Objects.toString(empleado.getSegundoApellido(), ""))
                .trim()
                .replaceAll("\\s+", " ");
    }

    /**
     *
     * @param to Email o lista de destinatarios principales
     * @param cc Email o lista de destinatarios en copia
     * @param bcc Emails o lista de  destinatarios que recibirán el correo, pero los demás destinatarios (To y CC) no
     *            podrán ver sus direcciones
     * @param trId Nombre del email hasta la arroba
     * @param tagBuilder Contenido de las etiquetas necesarias para rellenar el cuerpo del mensaje
     * @throws MessagingException Se lanza cuando hay un error en durante el flujo al enviar un correo
     */
    private void enviarCorreo(List<String> to, List<String> cc, List<String> bcc, String trId, MailTagBuilder tagBuilder) throws MessagingException {
        try {
            // Generar el cuerpo del correo
            MailBean mailBean = MailTemplateLoader.generateBody(trId, tagBuilder);
            // log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);

            // Construir el mensaje de correo electrónico con Microsoft Graph
            Message message = createMessage(to, cc, bcc, mailBean);

            // Llamamos a addInlineAttachments para añadir los adjuntos al mensaje
            addInlineAttachments(message, mailBean);

            // Enviar el correo utilizando Microsoft Graph
            graphClient
                    .users(Objects.requireNonNull(env.getProperty("azure.mail.from-address")))  // Enviar el correo en nombre de "intranet.test@futurespace.es"
                    .sendMail(UserSendMailParameterSet
                            .newBuilder()
                            .withMessage(message)
                            .withSaveToSentItems(true)
                            .build())
                    .buildRequest()
                    .post();

            log.debug(LogConstants.LOG_MAIL_SENT, trId);

        } catch (Exception e) {
            log.error(LogConstants.LOG_MAIL_SEND_ERROR, EmailService.class.getSimpleName(), e.getClass(), e.getMessage());
            throw new MessagingException(LogConstants.LOG_ERROR_RESPONSE, e);
        }
    }

    public void cronAvisoImputacionesMesAnteriorPendientes(
            String trId,
            EmEmpleados emp,
            EmEmpleados manager,
            String fechaInicio,
            String fechaFin,
            List<IaSemanaIncompletaDTO> semanasIncompletas
    ) throws MessagingException {

        if (emp == null) return;
        if (emp.isExcluidoNotificaciones()) return;
        if (emp.getEmail() == null || emp.getEmail().isEmpty()) return;
        if (semanasIncompletas == null || semanasIncompletas.isEmpty()) return;

        // TO empleado
        List<String> to = Collections.singletonList(emp.getEmail());

        // CC manager
        List<String> cc = null;
        if (manager != null && manager.getEmail() != null && !manager.getEmail().isEmpty()) {
            cc = Collections.singletonList(manager.getEmail());
        }

        String nombreEmpleado =
                (emp.getNombre() != null ? emp.getNombre() : "") + " " +
                (emp.getPrimerApellido() != null ? emp.getPrimerApellido() : "") + " " +
                (emp.getSegundoApellido() != null ? emp.getSegundoApellido() : "");

        log.debug(LogConstants.LOG_MAIL_ACTIVITY_ALLOCATION_REMINDER, trId, to);

        enviarCorreo(
                to,
                cc,
                null,
                trId,
                new TagCronAvisoImputacionesMesAnteriorPendientes(
                        nombreEmpleado.trim(),
                        fechaInicio,
                        fechaFin,
                        semanasIncompletas
                )
        );
    }

}
