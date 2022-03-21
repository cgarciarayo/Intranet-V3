package es.futurespace.intranet.service.email;


import es.futurespace.intranet.email.templates.MailBean;
import es.futurespace.intranet.email.templates.MailTemplateLoader;
import es.futurespace.intranet.email.templates.tags.*;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.mail.MailSender;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import static es.futurespace.intranet.utils.enums.EstadoVacacionesEnum.*;
import static java.time.temporal.ChronoUnit.DAYS;


@Service
public class EmailService {

    private static final Logger log = FsLogManager.getLogger(EmailService.class);
    private static final String LOG_MAIL_VACATION_REQUEST = "[{}] Preparing to send vacation request email [{}]";
    private static final String LOG_MAIL_VACATION_CANCELED = "[{}] Preparing to send email to cancel vacation [{}]";
    private static final String LOG_MAIL_VACATION_VALIDATED = "[{}] Preparing to send validated vacation email [{}]";
    private static final String LOG_MAIL_VACATION_REJECTED = "[{}] Preparing to send rejected holidays email [{}]";
    private static final String LOG_MAIL_BANK_ACCOUNT_CHANGED = "[{}] Preparing to send bank account changed email [{}]";
    private static final String LOG_MAIL_PROJECT_ALARM = "[{}] Preparing to send project alarm [{}]";
    private static final String LOG_MAIL_CRON_SIGNINGS = "[{}] Preparing to send cron notice[{}]";
    private static final String LOG_MAIL_CRON_HOLIDAYS = "[{}] Preparing to send cron holidays notice[{}]";
    private static final String LOG_MAIL_CARD_NOTIFICATION = "[{}] Preparing to send card notice[{}]";
    private static final String LOG_MAIL_OVEREXERTION_DAYS = "[{}] Preparing to send validated overexertion days email [{}]";
    private static final String LOG_MAIL_BODY_GENERATED = "[{}] Mail body generated";
    private static final String LOG_MAIL_SENT = "[{}] Mail sent";
    private static final String ENV_MAIL_RRHH = "mail.rrhh";

    private static final String CRON_VACACATION_REMINDER = "reminder";
    private static final String CRON_VACACATION_SUCCESS = "success";
    private static final String CRON_VACACATION_ERROR = "error";

    private static final String ERROR_CARDS_MATCH = "cards not match";
    private static final String ERROR_SIGNS_RASPBERRY = "get signs from raspberry";

    private final MailSender mailSender;
    private final Environment env;

    @Autowired
    public EmailService(@Qualifier("smtpMailSender") MailSender mailSender, Environment env) {
        this.mailSender = mailSender;
        this.env = env;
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
    public void solicitudVacaciones(String trId, EmEmpleados emp, List<PrProyectos> proyectosEmpleadoList, List<String> periodos) throws MessagingException {
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        List<String> to = Arrays.asList(env.getProperty(ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        MailBean mailBean;
        LocalDate fechaInicio = LocalDate.parse(periodos.get(0).substring(0, 10), DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        // Dia solicitado MENOR o IGUAL a fecha actual
        if (DAYS.between(LocalDate.now(), fechaInicio) <= 0) {
            // Correo para RRHH y el Manager
            log.debug(LOG_MAIL_VACATION_REQUEST, trId, to.subList(0, 2));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacaciones(empleado, periodos.toString()));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(0, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
        // Dia solicitado MAYOR a fecha actual y empleado solicitante sin proyecto
        else if (proyectosEmpleadoList.isEmpty()) {
            // Correo para Manager
            log.debug(LOG_MAIL_VACATION_REQUEST, trId, to.get(1));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacaciones(empleado, periodos.toString()));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
        // Dia solicitado MAYOR a fecha actual y empleado solicitante con proyecto
        else {
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {
                //Correo para PL
                String proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                String emailPL = proyectoAux.getResponsableTecnico().getEmail();
                log.debug(LOG_MAIL_VACATION_REQUEST, trId, emailPL);
                mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesPL(empleado, proyectoIdNombre, periodos.toString()));
                log.debug(LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(Arrays.asList(emailPL), null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LOG_MAIL_SENT, trId);
            }
        }

        // Correo para empleado solicitante
        log.debug(LOG_MAIL_VACATION_REQUEST, trId, to.get(2));
        mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesEmpleado(periodos.toString()));
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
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
    public void cancelaVacaciones(String trId, EmEmpleados emp, List<PrProyectos> proyectosEmpleadoList, List<String> periodos, Integer estadoSolicitud) throws MessagingException {
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        List<String> to = Arrays.asList(env.getProperty(ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        MailBean mailBean;

        // Solicitud cancelada PENDIENTE de VALIDACION PL/RT
        if (estadoSolicitud.equals(PENDIENTE_PL.getIdEstadoVacaciones())) {
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {
                // Aviso PL
                String proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                String emailPL = proyectoAux.getResponsableTecnico().getEmail();
                log.debug(LOG_MAIL_VACATION_CANCELED, trId, emailPL);
                mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesCanceladaPL(empleado, proyectoIdNombre, periodos.toString()));
                log.debug(LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(Arrays.asList(emailPL), null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LOG_MAIL_SENT, trId);
            }
        }
        // Solicitud cancelada PENDIENTE de VALIDACION MANAGER
        else if (estadoSolicitud.equals(PENDIENTE_MANAGER.getIdEstadoVacaciones())) {
            // Aviso manager
            log.debug(LOG_MAIL_VACATION_REQUEST, trId, to.get(1));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesCancelada(empleado, periodos.toString()));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
        // Solicitud cancelada PENDIENTE de VALIDACION RRHH o esta VALIDADA
        else if (estadoSolicitud.equals(PENDIENTE_RRHH.getIdEstadoVacaciones()) || estadoSolicitud.equals(VALIDADA.getIdEstadoVacaciones())) {
            //Aviso a RRHH y Manager
            log.debug(LOG_MAIL_VACATION_REQUEST, trId, to.subList(0, 2));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesCancelada(empleado, periodos.toString()));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(0, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }

        // Confirmación al empleado de cancelación de solicitud de vacaciones
        log.debug(LOG_MAIL_VACATION_CANCELED, trId, to.get(2));
        mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesCanceladaEmpleado(periodos.toString()));
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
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
        List<String> to = Arrays.asList(env.getProperty(ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        MailBean mailBean;

        // Validacion pendiente PL
        if (estadoSolicitud == PENDIENTE_PL.getIdEstadoVacaciones()) {
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {
                // Aviso PL
                String proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                String emailPL = proyectoAux.getResponsableTecnico().getEmail();
                log.debug(LOG_MAIL_VACATION_CANCELED, trId, emailPL);
                MailTagBuilder tag = urgente ? new TagSolicitudVacacionesRecordatorioPLUrgente(empleado, proyectoIdNombre, periodo) : new TagSolicitudVacacionesRecordatorioPL(empleado, proyectoIdNombre, periodo);
                mailBean = MailTemplateLoader.generateBody(trId, tag);
                log.debug(LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(Arrays.asList(emailPL), null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LOG_MAIL_SENT, trId);
            }
        }
        // Validacion pendiente Manager
        else if (estadoSolicitud == PENDIENTE_MANAGER.getIdEstadoVacaciones()) {
            // Aviso manager
            log.debug(LOG_MAIL_VACATION_CANCELED, trId, to.get(1));
            MailTagBuilder tag = urgente ? new TagSolicitudVacacionesRecordatorioUrgente(empleado, periodo) : new TagSolicitudVacacionesRecordatorio(empleado, periodo);
            mailBean = MailTemplateLoader.generateBody(trId, tag);
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
        // Validadcion pendiente RRHH
        else if (estadoSolicitud == (PENDIENTE_RRHH.getIdEstadoVacaciones()) || estadoSolicitud == (DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones())) {
            log.debug(LOG_MAIL_VACATION_CANCELED, trId, to.get(0));
            MailTagBuilder tag = urgente ? new TagSolicitudVacacionesRecordatorioUrgente(empleado, periodo) : new TagSolicitudVacacionesRecordatorio(empleado, periodo);
            mailBean = MailTemplateLoader.generateBody(trId, tag);
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(0, 1), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
    }

    /**
     * Envia correos correspondientes a la validacion de vacaciones
     *
     * @param trId            identificador de la operacion
     * @param emp             empleado que ha solicitado las vacaciones
     * @param periodos        dias de vacaciones solicitados
     * @param estadoSolicitud estado de la solicitud a validar
     * @throws MessagingException Si falla el envio de correos
     */
    public void solicitudVacacionesValidada(String trId, EmEmpleados emp, List<String> periodos, Integer estadoSolicitud) throws MessagingException {
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        List<String> to = Arrays.asList(env.getProperty(ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        MailBean mailBean;

        // Validad por PL
        if (estadoSolicitud == PENDIENTE_PL.getIdEstadoVacaciones()) {
            // Correo a empleado solicitud validada por PL
            log.debug(LOG_MAIL_VACATION_VALIDATED, trId, to.get(2));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesValidadaByPL(periodos.toString()));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
            // Aviso a manager para validar
            log.debug(LOG_MAIL_VACATION_REQUEST, trId, to.get(1));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacaciones(empleado, periodos.toString()));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
        // Validada por MANAGER
        else if (estadoSolicitud == PENDIENTE_MANAGER.getIdEstadoVacaciones()) {
            String manager = emp.getManager().getNombre() + " " + emp.getManager().getPrimerApellido() + " " + emp.getManager().getSegundoApellido();
            // Correo a empleado solicitud validada por manager
            log.debug(LOG_MAIL_VACATION_VALIDATED, trId, to.get(2));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesValidadaByManager(manager, periodos.toString()));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
            // Aviso a RRHH para validar
            log.debug(LOG_MAIL_VACATION_REQUEST, trId, to.get(0));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacaciones(empleado, periodos.toString()));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(0, 1), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
        // Validada por RRHH
        else if (estadoSolicitud == (VALIDADA.getIdEstadoVacaciones()) || estadoSolicitud == (DISFRUTADA.getIdEstadoVacaciones())) {
            // Correo a empleado solicitud validada por RRHH
            log.debug(LOG_MAIL_VACATION_VALIDATED, trId, to.get(2));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesValidada(periodos.toString()));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
    }

    /**
     * Envia correos correspondientes al rechazo de vacaciones
     *
     * @param trId            identificador de la operacion
     * @param emp             empleado que ha solicitado las vacaciones
     * @param periodos        dias de vacaciones solicitados
     * @param estadoSolicitud estado de la solicitud a validar
     * @param rechazo         motivo del rechazo
     * @throws MessagingException Si falla el envio de correos
     */
    public void solicitudVacacionesRechazada(String trId, EmEmpleados emp, List<PrProyectos> proyectos, List<String> periodos, Integer estadoSolicitud, String rechazo) throws MessagingException {
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        List<String> to = Arrays.asList(env.getProperty(ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());

        // Rechazada por PL
        if (estadoSolicitud == RECHAZADA_PL.getIdEstadoVacaciones()) {
            // Correo al empleado
            log.debug(LOG_MAIL_VACATION_REJECTED, trId, to.get(2));
            MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazadaByPL(periodos.toString(), rechazo));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
        // Rechazo por manager
        else if (estadoSolicitud == RECHAZADA_MANAGER.getIdEstadoVacaciones()) {
            String manager = emp.getManager().getNombre() + " " + emp.getManager().getPrimerApellido() + " " + emp.getManager().getSegundoApellido();
            // Correo al empleado
            log.debug(LOG_MAIL_VACATION_REJECTED, trId, to.get(2));
            MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazadaByManager(manager, periodos.toString(), rechazo));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);

            // Correo a los PL
            for (PrProyectos pro : proyectos) {
                String proyectoIdNombre = pro.getIdProyecto() + " - " + pro.getNombre();
                String emailPL = pro.getResponsableTecnico().getEmail();
                log.debug(LOG_MAIL_VACATION_CANCELED, trId, emailPL);
                mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazadaByManagerPL(empleado, proyectoIdNombre, periodos.toString(), manager, rechazo));
                log.debug(LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(Arrays.asList(emailPL), null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LOG_MAIL_SENT, trId);
            }
        }
        // Rechazo por RRHH
        else if (estadoSolicitud == RECHAZADA_RRHH.getIdEstadoVacaciones()) {
            // Correo al empleado
            log.debug(LOG_MAIL_VACATION_REJECTED, trId, to.get(2));
            MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazada(periodos.toString(), rechazo));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
            // Correo a los PL
            for (PrProyectos pro : proyectos) {
                String proyectoIdNombre = pro.getIdProyecto() + " - " + pro.getNombre();
                String emailPL = pro.getResponsableTecnico().getEmail();
                log.debug(LOG_MAIL_VACATION_REJECTED, trId, emailPL);
                mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazadaByRRHHPL(empleado, proyectoIdNombre, periodos.toString(), rechazo));
                log.debug(LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(Arrays.asList(emailPL), null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LOG_MAIL_SENT, trId);
            }
            // Correo al manager
            log.debug(LOG_MAIL_VACATION_REJECTED, trId, to.get(1));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazadaByRRHHManager(empleado, periodos.toString(), rechazo));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
    }

    /**
     * Envia un correo a rrhh para actualizar el numero de cuenta del empleado.
     *
     * @param trId identificador de la operacion
     * @param emp  empleado que actualiza el numero de cuenta.
     */
    public void solicitudCambioCuentaBancaria(String trId, EmEmpleados emp) throws MessagingException {
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        List<String> to = Arrays.asList(env.getProperty(ENV_MAIL_RRHH), emp.getEmail());
        log.debug(LOG_MAIL_BANK_ACCOUNT_CHANGED, trId, to.get(0));
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudCambioCuentaBancaria(empleado));
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    /**
     * Envia los correos para las alarmas
     *
     * @param trId    identificador de la operacion
     * @param to      email de los receptores
     * @param subject asunto del correo
     * @param body    cuerpo del correo
     * @throws MessagingException
     */
    public void alarmaProyecto(String trId, List<String> to, String subject, String body) throws MessagingException {
        log.debug(LOG_MAIL_PROJECT_ALARM, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagAlarmaProyecto(subject, body));
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    /**
     * Método para enviar los correos de avisos relativos al cron de fichajes
     *
     * @param trId        identificador de la operacion
     * @param emp         empleado que ha solicitado las vacaciones
     * @param horas       horas de overtime
     * @param fechaLimite fecha limite de ficaje
     * @throws MessagingException Si falla el envio de correos
     */
    public void cronFichajes(String trId, EmEmpleados emp, Integer horas, String fechaLimite, boolean cutOff) throws MessagingException {
        List<String> to = Arrays.asList(emp.getManager().getEmail(), emp.getEmail());
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        String idCia = emp.getIdCiaEmpleado().toString();
        MailBean mailBean;
        // Correo por overtime
        if (!cutOff) {
            log.debug(LOG_MAIL_CRON_SIGNINGS, trId, to.get(1));
            mailBean = MailTemplateLoader.generateBody(trId, new TagCronFichajesOvertime(horas.toString(), fechaLimite));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
        // Correo por cut off
        else {
            // Correo a empleado
            log.debug(LOG_MAIL_CRON_SIGNINGS, trId, to.get(1));
            mailBean = MailTemplateLoader.generateBody(trId, new TagCronFichajesCutOff(horas.toString(), fechaLimite));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
            // Correo a manager
            log.debug(LOG_MAIL_CRON_SIGNINGS, trId, to.get(0));
            mailBean = MailTemplateLoader.generateBody(trId, new TagCronFichajesCutOffManager(empleado, idCia, horas.toString(), fechaLimite));
            log.debug(LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(0, 1), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LOG_MAIL_SENT, trId);
        }
    }

    /**
     * Envia los correos para el cron de vacaciones
     *
     * @param trId      identificador de la operacion
     * @param operacion tipo de correo
     * @throws MessagingException
     */
    public void cronVacaciones(String trId, String operacion) throws MessagingException {
        List<String> to = Arrays.asList(env.getProperty(ENV_MAIL_RRHH));
        MailBean mailBean;
        switch (operacion) {
            case CRON_VACACATION_REMINDER:
                log.debug(LOG_MAIL_CRON_HOLIDAYS, trId, to);
                mailBean = MailTemplateLoader.generateBody(trId, new TagCronVacacionesNextYearReminder());
                log.debug(LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LOG_MAIL_SENT, trId);
                break;
            case CRON_VACACATION_SUCCESS:
                log.debug(LOG_MAIL_CRON_HOLIDAYS, trId, to);
                mailBean = MailTemplateLoader.generateBody(trId, new TagCronVacacionesNextYearSuccess());
                log.debug(LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LOG_MAIL_SENT, trId);
                break;
            case CRON_VACACATION_ERROR:
                log.debug(LOG_MAIL_CRON_HOLIDAYS, trId, to);
                mailBean = MailTemplateLoader.generateBody(trId, new TagCronVacacionesNextYearError());
                log.debug(LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LOG_MAIL_SENT, trId);
                break;
            default:
                break;
        }
    }

    /**
     * Método para enviar un correo a RRHH cuando ha habido un error al eliminar una tarjeta
     *
     * @param trId    identificador de la operacion
     * @param card    tarjeta borrado fallado
     * @param modulos modulo de control de acceso
     * @throws MessagingException
     */
    public void avisoTarjetasErrorDeleteCard(String trId, AcTarjetas card, String modulos) throws MessagingException {
        List<String> to = Arrays.asList(env.getProperty(ENV_MAIL_RRHH));
        log.debug(LOG_MAIL_CARD_NOTIFICATION, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagAvisoTarjetaErrorDeleteCard(card.getIdCiaEmpleado().toString(), modulos));
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    /**
     * Método para enviar un correo a RRHH cuando ha habido un error al eliminar una tarjeta
     *
     * @param trId      identificador de la operacion
     * @param error     informacion del error
     * @param tipoError tipo de error sufrido
     * @throws MessagingException
     */
    public void avisoTarjetasError(String trId, String error, String tipoError) throws MessagingException {
        List<String> to = Arrays.asList(env.getProperty(ENV_MAIL_RRHH));
        MailBean mailBean;
        switch (tipoError) {
            case ERROR_CARDS_MATCH:
                log.debug(LOG_MAIL_CARD_NOTIFICATION, trId, to);
                mailBean = MailTemplateLoader.generateBody(trId, new TagAvisoTarjetaErrorCardsMatch(error));
                log.debug(LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LOG_MAIL_SENT, trId);
                break;
            case ERROR_SIGNS_RASPBERRY:
                log.debug(LOG_MAIL_CARD_NOTIFICATION, trId, to);
                mailBean = MailTemplateLoader.generateBody(trId, new TagAvisoTarjetaErrorSingsRaspberry(error));
                log.debug(LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LOG_MAIL_SENT, trId);
                break;
        }
    }

    public void avisoAsignacion(String trId, String email, String subject, String body)
            throws MessagingException {
        log.debug("[{}] Preparing to send assigment notice[{}]", trId, email);
        TagAvisoAsignacionProyecto tagAvisoAsignacionProyecto = new TagAvisoAsignacionProyecto(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAvisoAsignacionProyecto);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        //EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void avisoAsignacionValidador(String trId, String email, String subject, String body)
            throws MessagingException {
        log.debug("[{}] Preparing to send assigment notice[{}]", trId, email);
        TagAvisoAsignacionValidador tagAvisoAsignacionValidador = new TagAvisoAsignacionValidador(body, subject);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAvisoAsignacionValidador);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        //EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void avisoRT(String trId, String email, String subject, String body)
            throws MessagingException {
        log.debug("[{}] Preparing to send notification email, employee asigned as a RT [{}]", trId, email);
        TagAsignacionRT tagAsignacionRT = new TagAsignacionRT(subject, body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAsignacionRT);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        //EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void avisoRC(String trId, String email, String subject, String body)
            throws MessagingException {
        log.debug("[{}] Preparing to send notification email, employee asigned as a RC [{}]", trId, email);
        TagAsignacionRC tagAsignacionRC = new TagAsignacionRC(subject, body);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagAsignacionRC);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        //EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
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
        List<String> to = Arrays.asList(man.getEmail(), emp.getEmail());
        String manager = man.getNombre() + " " + man.getPrimerApellido() + " " + man.getSegundoApellido();
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();

        log.debug(LOG_MAIL_OVEREXERTION_DAYS, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudSobreesfuerzoValidada(manager, empleado, ss.getNumeroDias().toString()));
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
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
    public void solicitudSobreesfuerzoRechazada(String trId, EmDiasSobreesfuerzo ss, EmEmpleados emp, EmEmpleados man) throws MessagingException {
        List<String> to = Arrays.asList(man.getEmail(), emp.getEmail());
        String manager = man.getNombre() + " " + man.getPrimerApellido() + " " + man.getSegundoApellido();
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();

        log.debug(LOG_MAIL_OVEREXERTION_DAYS, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudSobreesfuerzoRechazada(manager, empleado, ss.getNumeroDias().toString(), "PORQUE PUEDO"));
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    /*
    public void sendAltaEmail(String trId, AgrTCredenciales credenciales, String email, String empresaNombre)
            throws MessagingException {
        log.debug("[{}] Preparing to send alta mail for email [{}] and nombreEmpresa [{}]", trId, email, empresaNombre);
        long expirationDays = Long.parseLong(WebConfigCache.getSingletonConfig().getConfig(WebadmConfig.KEY_SECRET_EXPIRATION_DAYS.value));
        credenciales.setApiSecret(Cypher.decryptDatabaseStr(credenciales.getApiSecret()));
        LocalDateTime ldt = credenciales.getFechaGeneracion().toInstant().atZone(ZoneId.systemDefault())
                .toLocalDateTime().plus(expirationDays, ChronoUnit.DAYS);
        Date expirationDate = java.util.Date.from(ldt.atZone(ZoneId.systemDefault())
                .toInstant());

        String formattedDate = formatSpanishDate(expirationDate, DateTimePatternDef.SPANISH_EMAIL_DATETIME_FORMAT);
        TagEmpresaAlta tagEmpresaAlta = new TagEmpresaAlta(empresaNombre, credenciales.getApiKey(),
                credenciales.getApiSecret(), formattedDate);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagEmpresaAlta);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        //EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void sendAltaEmail(String trId, AgrTUser user, String url)
            throws MessagingException {
        log.debug("[{}] Preparing to send alta email for user {}", trId, user.getUserName());
        //String formattedExpirationTokenDate = formatSpanishDate(user.getPasswordResetTokenExpirationDateTime(), DateTimePatternDef.SPANISH_EMAIL_DATETIME_FORMAT);
        TagUsuarioAlta tagUsuarioAlta = new TagUsuarioAlta(user.getUserName(),
                user.getUserLogin(),url,
                formattedExpirationTokenDate);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagUsuarioAlta);


        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        ////EmailSenderWrapper.send(trId, user.getUserEmail(), mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }


    public void sendCredencialesEmail(String trId, AgrTCredenciales credenciales, String email, String empresaNombre)
            throws MessagingException {
        log.debug("[{}] Preparing to send credenciales mail for email [{}] and nombreEmpresa [{}]", trId, email, empresaNombre);
        String formattedDate = formatSpanishDate(credenciales.getFechaGeneracion(), DateTimePatternDef.SPANISH_EMAIL_DATETIME_FORMAT);
        TagEmpresaEnvioCredenciales tagEmpresaEnvioCredenciales = new TagEmpresaEnvioCredenciales(empresaNombre, credenciales.getApiKey(),
                Cypher.decryptDatabaseStr(credenciales.getApiSecret()), formattedDate);
        //MailBean mailBean = MailTemplateLoader.generateBody(trId, tagEmpresaEnvioCredenciales);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        ////EmailSenderWrapper.send(trId, email, mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }

    public void sendRecoveryPasswordEmail(String trId, AgrTUser user, String url) throws MessagingException{
        log.debug("[{}] Preparing to send new credenciales mail for username [{}]", trId, user.getUserName());
        String formattedTokenExpiryDate = formatSpanishDate(user.getPasswordResetTokenExpirationDateTime(), DateTimePatternDef.SPANISH_EMAIL_DATETIME_FORMAT);
        TagUsuarioEnvioNuevasCredenciales tagUsuarioEnvioNuevasCredenciales = new TagUsuarioEnvioNuevasCredenciales(user.getUserLogin(),
                user.getUserName(), url, formattedTokenExpiryDate, null);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, tagUsuarioEnvioNuevasCredenciales);
        log.debug(LOG_MAIL_BODY_GENERATED, trId);
        //EmailSenderWrapper.send(trId, user.getUserEmail(), mailBean.getSubject(), mailBean.getBody());
        log.debug(LOG_MAIL_SENT, trId);
    }
    */
}

