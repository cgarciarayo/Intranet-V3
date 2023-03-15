package es.futurespace.intranet.service.email;


import es.futurespace.intranet.email.templates.MailBean;
import es.futurespace.intranet.email.templates.MailTemplateLoader;
import es.futurespace.intranet.email.templates.tags.*;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.repository.mantenimiento.RolesEmpleadoRepository;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.constants.MailConstants;
import es.futurespace.intranet.utils.mail.MailSender;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static es.futurespace.intranet.utils.enums.EstadoVacacionesEnum.*;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_JEFE_PROYECTO;
import static java.time.temporal.ChronoUnit.DAYS;


@Service
@Log4j2
public class EmailService {
    private final RolesEmpleadoRepository rolesEmpleadoRepository;
    private final MailSender mailSender;
    private final Environment env;

    @Autowired
    public EmailService(RolesEmpleadoRepository rolesEmpleadoRepository, @Qualifier("smtpMailSender") MailSender mailSender, Environment env) {
        this.rolesEmpleadoRepository = rolesEmpleadoRepository;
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
        List<String> to = Arrays.asList(env.getProperty(MailConstants.ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        MailBean mailBean;
        LocalDate fechaInicio = LocalDate.parse(periodos.get(0).substring(0, 10), DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        // Dia solicitado MENOR o IGUAL a fecha actual
        if (DAYS.between(LocalDate.now(), fechaInicio) <= 0) {
            List<String> toSubList = to.subList(0, 2);
            List<String> emailPLs = new ArrayList<>();
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {
                //Correo para PL
                //Aviso a los PL's en copia
                //Que el PL no sea el mismo empleado
                if (proyectoAux.getIdCiaRT() != null && proyectoAux.getIdCiaRT().intValue() != emp.getIdCiaEmpleado().intValue()) {
                    String emailPL = proyectoAux.getResponsableTecnico().getEmail();
                    //Que el PL no este ya en el to y que no se añada varias veces el PL
                    if (!toSubList.contains(emailPL) && !emailPLs.contains(emailPL)) {
                        emailPLs.add(emailPL);
                    }
                }
            }
            // Correo para RRHH y el Manager
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.subList(0, 2));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacaciones(empleado, periodos.toString()));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to, emailPLs, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
        }
        // Dia solicitado MAYOR a fecha actual y empleado solicitante sin proyecto
        else if (proyectosEmpleadoList.isEmpty()) {
            // Correo para Manager
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.get(1));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacaciones(empleado, periodos.toString()));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
        }
        // Dia solicitado MAYOR a fecha actual y empleado solicitante con proyecto
        else {
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {
                //Correo para PL
                //En el caso de que sea el PL el que haya solicitado las vacaciones no se mandará un correo a el mismo
                List<Integer> rolesUser = rolesEmpleadoRepository.findIdRolesByIdCiaEmpleado(emp.getIdCiaEmpleado());
                if (!rolesUser.contains(ROLE_JEFE_PROYECTO.getIdRol())) {
                    String proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                    String emailPL = proyectoAux.getResponsableTecnico().getEmail();
                    log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, emailPL);
                    mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesPL(empleado, proyectoIdNombre, periodos.toString()));
                    log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
                    mailSender.send(Collections.singletonList(emailPL), null, null, mailBean.getSubject(), mailBean.getBody());
                    log.debug(LogConstants.LOG_MAIL_SENT, trId);
                }

            }
        }

        // Correo para empleado solicitante
        log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.get(2));
        mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesEmpleado(periodos.toString()));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        List<String> to = Arrays.asList(env.getProperty(MailConstants.ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        MailBean mailBean;

        // Solicitud cancelada PENDIENTE de VALIDACION PL/RT
        if (estadoSolicitud.equals(PENDIENTE_PL.getIdEstadoVacaciones())) {
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {
                // Aviso PL
                String proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                String emailPL = proyectoAux.getResponsableTecnico().getEmail();
                log.debug(LogConstants.LOG_MAIL_VACATION_CANCELED, trId, emailPL);
                mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesCanceladaPL(empleado, proyectoIdNombre, periodos.toString()));
                log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(Collections.singletonList(emailPL), null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LogConstants.LOG_MAIL_SENT, trId);
            }
        }
        // Solicitud cancelada PENDIENTE de VALIDACION MANAGER
        else if (estadoSolicitud.equals(PENDIENTE_MANAGER.getIdEstadoVacaciones())) {
            // Aviso manager
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.get(1));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesCancelada(empleado, periodos.toString()));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
        }
        // Solicitud cancelada PENDIENTE de VALIDACION RRHH o esta VALIDADA
        else if (estadoSolicitud.equals(PENDIENTE_RRHH.getIdEstadoVacaciones()) || estadoSolicitud.equals(VALIDADA.getIdEstadoVacaciones())) {
            //Aviso a RRHH y Manager
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.subList(0, 2));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesCancelada(empleado, periodos.toString()));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(0, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
        }

        // Confirmación al empleado de cancelación de solicitud de vacaciones
        log.debug(LogConstants.LOG_MAIL_VACATION_CANCELED, trId, to.get(2));
        mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesCanceladaEmpleado(periodos.toString()));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        List<String> to = Arrays.asList(env.getProperty(MailConstants.ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        MailBean mailBean;

        // Validacion pendiente PL
        if (estadoSolicitud.equals(PENDIENTE_PL.getIdEstadoVacaciones())) {
            for (PrProyectos proyectoAux : proyectosEmpleadoList) {
                // Aviso PL
                String proyectoIdNombre = proyectoAux.getIdProyecto() + " - " + proyectoAux.getNombre();
                String emailPL = proyectoAux.getResponsableTecnico().getEmail();
                log.debug(LogConstants.LOG_MAIL_VACATION_CANCELED, trId, emailPL);
                MailTagBuilder tag = urgente ? new TagSolicitudVacacionesRecordatorioPLUrgente(empleado, proyectoIdNombre, periodo) : new TagSolicitudVacacionesRecordatorioPL(empleado, proyectoIdNombre, periodo);
                mailBean = MailTemplateLoader.generateBody(trId, tag);
                log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(Collections.singletonList(emailPL), null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LogConstants.LOG_MAIL_SENT, trId);
            }
        }
        // Validacion pendiente Manager
        else if (estadoSolicitud.equals(PENDIENTE_MANAGER.getIdEstadoVacaciones())) {
            // Aviso manager
            log.debug(LogConstants.LOG_MAIL_VACATION_CANCELED, trId, to.get(1));
            MailTagBuilder tag = urgente ? new TagSolicitudVacacionesRecordatorioUrgente(empleado, periodo) : new TagSolicitudVacacionesRecordatorio(empleado, periodo);
            mailBean = MailTemplateLoader.generateBody(trId, tag);
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
        }
        // Validadcion pendiente RRHH
        else if (estadoSolicitud.equals(PENDIENTE_RRHH.getIdEstadoVacaciones()) || estadoSolicitud.equals(DISFRUTADA_PENDIENTE_RRHH.getIdEstadoVacaciones())) {
            log.debug(LogConstants.LOG_MAIL_VACATION_CANCELED, trId, to.get(0));
            MailTagBuilder tag = urgente ? new TagSolicitudVacacionesRecordatorioUrgente(empleado, periodo) : new TagSolicitudVacacionesRecordatorio(empleado, periodo);
            mailBean = MailTemplateLoader.generateBody(trId, tag);
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(0, 1), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        List<String> to = Arrays.asList(env.getProperty(MailConstants.ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        MailBean mailBean;

        // Validad por PL
        if (estadoSolicitud.equals(PENDIENTE_PL.getIdEstadoVacaciones())) {
            // Correo a empleado solicitud validada por PL
            log.debug(LogConstants.LOG_MAIL_VACATION_VALIDATED, trId, to.get(2));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesValidadaByPL(periodos.toString()));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
            // Aviso a manager para validar
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.get(1));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacaciones(empleado, periodos.toString()));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
        }
        // Validada por MANAGER
        else if (estadoSolicitud.equals(PENDIENTE_MANAGER.getIdEstadoVacaciones())) {
            String manager = emp.getManager().getNombre() + " " + emp.getManager().getPrimerApellido() + " " + emp.getManager().getSegundoApellido();
            // Correo a empleado solicitud validada por manager
            log.debug(LogConstants.LOG_MAIL_VACATION_VALIDATED, trId, to.get(2));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesValidadaByManager(manager, periodos.toString()));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
            // Aviso a RRHH para validar
            log.debug(LogConstants.LOG_MAIL_VACATION_REQUEST, trId, to.get(0));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacaciones(empleado, periodos.toString()));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(0, 1), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
        }
        // Validada por RRHH
        else if (estadoSolicitud.equals(VALIDADA.getIdEstadoVacaciones()) || estadoSolicitud.equals(DISFRUTADA.getIdEstadoVacaciones())) {
            // Correo a empleado solicitud validada por RRHH
            log.debug(LogConstants.LOG_MAIL_VACATION_VALIDATED, trId, to.get(2));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesValidada(periodos.toString()));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
    public void solicitudVacacionesRechazada(String trId, EmEmpleados emp,List<PrProyectos> proyectos, List<String> periodos, Integer estadoSolicitud, String rechazo) throws MessagingException {
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        List<String> to = Arrays.asList(env.getProperty(MailConstants.ENV_MAIL_RRHH), emp.getManager().getEmail(), emp.getEmail());
        List<String> emailPLs = new ArrayList<>();
        List<String> emailPLsManager = new ArrayList<>();



        for (PrProyectos proyectoAux : proyectos) {
            if (proyectoAux.getIdCiaRT() != null && proyectoAux.getIdCiaRT().intValue() != emp.getIdCiaEmpleado().intValue()) {
                String emailPL = proyectoAux.getResponsableTecnico().getEmail();
                //Que el PL no este ya en el to y que no se añada varias veces el PL
                if (!to.contains(emailPL) && !emailPLs.contains(emailPL)) {
                    emailPLs.add(emailPL);
                    emailPLsManager = Arrays.asList(emailPL,emp.getManager().getEmail());

                }

            }
        }
        // Rechazada por PL
        if (estadoSolicitud.equals(RECHAZADA_PL.getIdEstadoVacaciones())) {
            // Correo al empleado
            log.debug(LogConstants.LOG_MAIL_VACATION_REJECTED, trId, to.get(2));
            MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazadaByPL(periodos.toString(), rechazo));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(2, 3), emailPLs, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
        }
        // Rechazo por manager
        else if (estadoSolicitud.equals(RECHAZADA_MANAGER.getIdEstadoVacaciones())) {
            String manager = emp.getManager().getNombre() + " " + emp.getManager().getPrimerApellido() + " " + emp.getManager().getSegundoApellido();
            // Correo al empleado
            log.debug(LogConstants.LOG_MAIL_VACATION_REJECTED, trId, to.get(2));
            MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazadaByManager(manager, periodos.toString(), rechazo));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(2, 3),emailPLsManager, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);

            // Correo a los PL
            for (PrProyectos pro : proyectos) {
                String proyectoIdNombre = pro.getIdProyecto() + " - " + pro.getNombre();
                String emailPL = pro.getResponsableTecnico().getEmail();
                log.debug(LogConstants.LOG_MAIL_VACATION_CANCELED, trId, emailPL);
                mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazadaByManagerPL(empleado, proyectoIdNombre, periodos.toString(), manager, rechazo));
                log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(Collections.singletonList(emailPL), null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LogConstants.LOG_MAIL_SENT, trId);
            }
        }
        // Rechazo por RRHH
        else if (estadoSolicitud.equals(RECHAZADA_RRHH.getIdEstadoVacaciones())) {
            // Correo al empleado
            log.debug(LogConstants.LOG_MAIL_VACATION_REJECTED, trId, to.get(2));
            MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazada(periodos.toString(), rechazo));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(2, 3), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
            // Correo a los PL
            for (PrProyectos pro : proyectos) {
                String proyectoIdNombre = pro.getIdProyecto() + " - " + pro.getNombre();
                String emailPL = pro.getResponsableTecnico().getEmail();
                log.debug(LogConstants.LOG_MAIL_VACATION_REJECTED, trId, emailPL);
                mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazadaByRRHHPL(empleado, proyectoIdNombre, periodos.toString(), rechazo));
                log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
                mailSender.send(Collections.singletonList(emailPL), null, null, mailBean.getSubject(), mailBean.getBody());
                log.debug(LogConstants.LOG_MAIL_SENT, trId);
            }
            // Correo al manager
            log.debug(LogConstants.LOG_MAIL_VACATION_REJECTED, trId, to.get(1));
            mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudVacacionesRechazadaByRRHHManager(empleado, periodos.toString(), rechazo));
            log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
            mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
            log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        List<String> to = Arrays.asList(env.getProperty(MailConstants.ENV_MAIL_RRHH), emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_BANK_ACCOUNT_CHANGED, trId, to.get(0));
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudCambioCuentaBancaria(empleado));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagAlarmaProyecto(subject, body));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagCronFichajesOvertime(horas.toString(), fechaLimite));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
    public void cronFichajesCutOff(String trId, EmEmpleados emp, Integer horas, String fechaLimite) throws MessagingException {
        List<String> to = Arrays.asList(emp.getManager().getEmail(), emp.getEmail());
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
        String idCia = emp.getIdCiaEmpleado().toString();
        MailBean mailBean;
        log.debug(LogConstants.LOG_MAIL_CRON_SIGNINGS, trId, to);
        // Correo a empleado
        mailBean = MailTemplateLoader.generateBody(trId, new TagCronFichajesCutOff(horas.toString(), fechaLimite));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to.subList(1, 2), null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
        // Correo a manager
        mailBean = MailTemplateLoader.generateBody(trId, new TagCronFichajesCutOffManager(empleado, idCia, horas.toString(), fechaLimite));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to.subList(0, 1), null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
    }

    /**
     * Método para enviar un correo a RRHH para que establezca los dias de vacaciones
     *
     * @param trId identificador de la operacion
     * @throws MessagingException si el envío de correos falla
     */
    public void cronVacacionesReminder(String trId) throws MessagingException {
        List<String> to = Collections.singletonList(env.getProperty(MailConstants.ENV_MAIL_RRHH));
        log.debug(LogConstants.LOG_MAIL_CRON_HOLIDAYS, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagCronVacacionesNextYearReminder());
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
    }

    /**
     * Método para enviar un correo a RRHH para cuando la actualizacion de los contadores
     * de vacaciones de los empleados ha tenido exito
     *
     * @param trId identificador de la operacion
     * @throws MessagingException si el envío de correos falla
     */
    public void cronVacacionesSuccess(String trId) throws MessagingException {
        List<String> to = Collections.singletonList(env.getProperty(MailConstants.ENV_MAIL_RRHH));
        log.debug(LogConstants.LOG_MAIL_CRON_HOLIDAYS, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagCronVacacionesNextYearSuccess());
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
    }

    /**
     * Método para enviar un correo a RRHH para cuando la actualizacion de los contadores
     * de vacaciones de los empleados ha sufrido algun error
     *
     * @param trId identificador de la operacion
     * @throws MessagingException si el envío de correos falla
     */
    public void cronVacacionesError(String trId) throws MessagingException {
        List<String> to = Collections.singletonList(env.getProperty(MailConstants.ENV_MAIL_RRHH));
        log.debug(LogConstants.LOG_MAIL_CRON_HOLIDAYS, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagCronVacacionesNextYearError());
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        List<String> to = Collections.singletonList(env.getProperty(MailConstants.ENV_MAIL_RRHH));
        log.debug(LogConstants.LOG_MAIL_CARD_NOTIFICATION, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagAvisoTarjetaErrorDeleteCard(card.getIdCiaEmpleado().toString(), modulos));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        List<String> to = Collections.singletonList(env.getProperty(MailConstants.ENV_MAIL_RRHH));
        log.debug(LogConstants.LOG_MAIL_CARD_NOTIFICATION, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagAvisoTarjetaErrorCardsMatch(error));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
    }

    /**
     * Método para enviar un correo a RRHH cuando ha habido un error en el volcado de fichajes de las raspberries
     *
     * @param trId  identificador de la operacion
     * @param error informacion del error
     * @throws MessagingException si el envío de correos falla
     */
    public void avisoTarjetasErrorSignsRaspberry(String trId, String error) throws MessagingException {
        List<String> to = Collections.singletonList(env.getProperty(MailConstants.ENV_MAIL_RRHH));
        log.debug(LogConstants.LOG_MAIL_CARD_NOTIFICATION, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagAvisoTarjetaErrorSingsRaspberry(error));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagProyectoAsignacion(pro.getIdProyecto().toString(), pro.getNombre()));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagProyectoAsignacionValidador(pro.getIdProyecto().toString(), pro.getNombre()));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
    }

    /**
     * Método para enviar correos de aviso al asignar un empleado como RT de un proyecto.
     *
     * @param trId identificador de la operacion
     * @param emp  empleado asignado
     * @param pro  proyecto al que se asigna
     * @throws MessagingException si el envío de correos falla
     */
    public void avisoRT(String trId, EmEmpleados emp, PrProyectos pro) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagProyectoAsignacionRT(pro.getIdProyecto().toString(), pro.getNombre()));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
    }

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
        log.debug(LogConstants.LOG_MAIL_ASSIGMENT_NOTIFICATION, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagProyectoAsignacionRC(pro.getIdProyecto().toString(), pro.getNombre()));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, tomanager, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
    public void avisoSolicitudSobreesfuerzo(String trId, EmDiasSobreesfuerzo ss, EmEmpleados emp, EmEmpleados man, String motivo) throws MessagingException {
        List<String> to = Arrays.asList(man.getEmail(), emp.getEmail(), env.getProperty(MailConstants.ENV_MAIL_RRHH));
        String manager = man.getNombre() + " " + man.getPrimerApellido() + " " + man.getSegundoApellido();
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();

        log.debug(LogConstants.LOG_MAIL_OVEREXERTION_DAYS_SOLICITUD, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudSobreesfuerzo(manager, empleado, ss.getNumeroDias().toString(), motivo));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        List<String> to = Arrays.asList(man.getEmail(), emp.getEmail(), env.getProperty(MailConstants.ENV_MAIL_RRHH));
        String manager = man.getNombre() + " " + man.getPrimerApellido() + " " + man.getSegundoApellido();
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();

        log.debug(LogConstants.LOG_MAIL_OVEREXERTION_DAYS, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudSobreesfuerzoValidada(manager, empleado, ss.getNumeroDias().toString()));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        List<String> to = Arrays.asList(man.getEmail(), emp.getEmail(), env.getProperty(MailConstants.ENV_MAIL_RRHH));
        String manager = man.getNombre() + " " + man.getPrimerApellido() + " " + man.getSegundoApellido();
        String empleado = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();

        log.debug(LogConstants.LOG_MAIL_OVEREXERTION_DAYS, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagSolicitudSobreesfuerzoRechazada(manager, empleado, ss.getNumeroDias().toString(), motivoRechazo));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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

        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_ACTIVITY_ALLOCATION_REMINDER, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId,
                new TagRecordatorioIAPL(proyecto.getIdProyecto().toString(), proyecto.getNombre(), fechaInicio, fechaFin));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
    public void emailAvisoRechazoIA(String trId, EmEmpleados emp,PrProyectos proyecto, List<PrProyectos> proyectosEmpleadoList,
                                    String fechaInicio, String fechaFin, String motivoRechazo) throws MessagingException {
        List<String> to = Collections.singletonList(emp.getEmail());
        List<String> emailPLs = new ArrayList<>();
        for (PrProyectos proyectoAux : proyectosEmpleadoList) {
            if (proyectoAux.getIdCiaRT() != null && proyectoAux.getIdCiaRT().intValue() != emp.getIdCiaEmpleado().intValue()) {
                String emailPL = proyectoAux.getResponsableTecnico().getEmail();
                //Que el PL no este ya en el to y que no se añada varias veces el PL
                if (!to.contains(emailPL) && !emailPLs.contains(emailPL)) {
                    emailPLs.add(emailPL);
                }
            }
        }
        log.debug(LogConstants.LOG_MAIL_ACTIVITY_ALLOCATION_REJECT, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId,
                new TagRechazoIA(proyecto.getIdProyecto().toString(), proyecto.getNombre(), fechaInicio, fechaFin, motivoRechazo));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, emailPLs, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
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
        MailBean mailBean = MailTemplateLoader.generateBody(trId,
                new TagIARechazadaEditada(proyecto.getIdProyecto().toString(), proyecto.getNombre(), fechaInicio, fechaFin));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
    }

    public void emailAvisoCambioDomicilio(String trId, EmEmpleados emp) throws MessagingException {

        List<String> to = Arrays.asList(env.getProperty(MailConstants.ENV_MAIL_RRHH), env.getProperty(MailConstants.ENV_MAIL_ASESORIA), emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_RESICENSE_UPDATE, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId,
                new TagSolicitudCambioDomicilio(emp.getNombre() + ' ' + emp.getPrimerApellido() + ' ' + emp.getSegundoApellido()));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);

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

        List<String> to = Arrays.asList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_MANAGER_REMINDER, trId, to);
        String nombreEmpleado = emp.getNombre() + ' ' + emp.getPrimerApellido() + ' ' + emp.getSegundoApellido();
        MailBean mailBean = MailTemplateLoader.generateBody(trId,
                new TagCronIaStartValidationsManager(nombreEmpleado, fechaInicio, fechaFin));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);


    }

    public void emailFinalPeriodoValidacionManager(String trId, EmEmpleados emp, String fechaInicio, String fechaFin) throws MessagingException {

        List<String> to = Arrays.asList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_MANAGER_REMINDER, trId, to);
        String nombreEmpleado = emp.getNombre() + ' ' + emp.getPrimerApellido() + ' ' + emp.getSegundoApellido();
        MailBean mailBean = MailTemplateLoader.generateBody(trId,
                new TagCronIaEndValidationsManager(nombreEmpleado, fechaInicio, fechaFin));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);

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

        List<String> to = Arrays.asList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_MANAGER_REMINDER, trId, to);
        String nombreEmpleado = emp.getNombre() + ' ' + emp.getPrimerApellido() + ' ' + emp.getSegundoApellido();
        MailBean mailBean = MailTemplateLoader.generateBody(trId,
                new TagCronIaStartValidationsRT(nombreEmpleado, fechaInicio, fechaFin));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);


    }

    public void emailFinalPeriodoValidacionRT(String trId, EmEmpleados emp, String fechaInicio, String fechaFin) throws MessagingException {

        List<String> to = Arrays.asList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_MANAGER_REMINDER, trId, to);
        String nombreEmpleado = emp.getNombre() + ' ' + emp.getPrimerApellido() + ' ' + emp.getSegundoApellido();
        MailBean mailBean = MailTemplateLoader.generateBody(trId,
                new TagCronIaEndValidationsRT(nombreEmpleado, fechaInicio, fechaFin));
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);

    }


    /**
     * Envía correos correspondientes al recordatorio semanal de rellenar una IA
     *
     * @param trId        identificador de la operacion
     * @param emp         empleado al que se le va a enviar el email
     * @throws MessagingException Si falla el envio de correos
     */
    public void cronRecordatorioRellenarIA(String trId, EmEmpleados emp) throws MessagingException {

        List<String> to = Collections.singletonList(emp.getEmail());
        log.debug(LogConstants.LOG_MAIL_ACTIVITY_ALLOCATION_REMINDER, trId, to);
        MailBean mailBean = MailTemplateLoader.generateBody(trId, new TagRecordatorioIAViernes());
        log.debug(LogConstants.LOG_MAIL_BODY_GENERATED, trId);
        mailSender.send(to, null, null, mailBean.getSubject(), mailBean.getBody());
        log.debug(LogConstants.LOG_MAIL_SENT, trId);
    }

}

