package es.futurespace.intranet.service.mantenimiento.alarma;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.mail.MailSender;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.util.List;

@Service
public class AlarmaEventoManager {
    @Autowired
    @Qualifier("smtpMailSender")
    private MailSender mailSender;

    private final EmailService emailService;

    @Autowired
    private EmpleadosService empleadosService;

    @Autowired
    private AlarmaService alarmaService;

    private static final Logger log = LogManager.getLogger(AlarmaEventoManager.class);

    private static final String MAIL_NOT_SENT = "Mail no enviado: ";

    public AlarmaEventoManager(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Metodo que sera llamado por lo que antes fue el super service, que cuando este detecte que se ha trigereado un evento, llamara este metodo
     * para que se envien los emails correspondientes
     * @param tipoEvento
     * @param emails
     * @param observaciones
     * @param proyecto
     * @param fechaInicioPeriodo
     * @param fechaFinPeriodo
     * @param user
     */
    public void trigger(TipoEvento tipoEvento, List<String> emails,
                        String observaciones, PrProyectos proyecto, String fechaInicioPeriodo,
                        String fechaFinPeriodo, String user, String userLoggedIn){
        switch(tipoEvento) {
            case MODIF_PROYECTO:
                triggerUpdatedProject(emails, proyecto, user, userLoggedIn);
                break;
            case IA_RECHAZADO:
                triggerIARechazado(emails, observaciones, user, userLoggedIn);
                break;
            case IA_MODIFICADO:
                triggerIAModificado(emails, proyecto, fechaInicioPeriodo, fechaFinPeriodo,
                        user, observaciones, userLoggedIn);

        }
    }

    public void triggerUpdatedProject(List<String> emails, PrProyectos proyecto, String user, String userLoggedIn){
        List<AlAlarmas> listaAlarmas = alarmaService.getAllEventosUpdatedProject(userLoggedIn, true);
        String asunto;
        String cuerpo;
        if(listaAlarmas != null){
            for(AlAlarmas alarma : listaAlarmas){
                try{
                    for(String email : emails){
                        asunto = alarma.getAsunto() + ": " + proyecto.getIdProyecto() + "-" + proyecto.getNombre();
                        cuerpo = alarma.getPlantilla() + "\n  Proyecto: " + proyecto.getIdProyecto()
                                + "-" + proyecto.getNombre()
                                + "\n  Empleado: " + user;
                        //Borrar
                        //mailSender.send(email, "", asunto, cuerpo);
                        emailService.alarmaProyecto(userLoggedIn, email, asunto, cuerpo);
                        log.debug("Mail enviado, proyecto modificado");
                    }
                }catch(MessagingException messagingException){
                    log.error(MAIL_NOT_SENT + messagingException);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

    }

    public void triggerIARechazado(List<String> emails, String observaciones,
                                   String user, String userLoggedIn){
        //TODO: Comentar con Montse que este metodo esta entero comentado

    }

    public void triggerIAModificado(List<String> emails, PrProyectos proyecto, String fechaInicioPeriodo,
                                    String fechaFinPeriodo, String user, String observaciones, String userLoggedIn){
        List<AlAlarmas> listAlarmas = alarmaService.getAllEventosModifiedIA(userLoggedIn, true);
        String asunto;
        String cuerpo;
        Integer idCiaUserCC = SecurityUtils.getCurrentUserUidCia();
        EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaUserCC);
        if(listAlarmas != null) {
            for (AlAlarmas alarma : listAlarmas) {

                try {
                    asunto = alarma.getAsunto();
                    cuerpo = alarma.getPlantilla();
                    //We substitute the <EMPLEADO>, <PROYECTO> and <PERIODO>
                    cuerpo = cuerpo.replaceAll("&lt;EMPLEADO&gt;", user);
                    cuerpo = cuerpo.replaceAll("&lt;PROYECTO&gt;", proyecto.getIdProyecto() + " - " + proyecto.getNombre());
                    cuerpo = cuerpo.replaceAll("&lt;PERIODO&gt;", fechaInicioPeriodo + " - " +
                            fechaFinPeriodo);
                    for (String email : emails) {
                        //mailSender.send(email, empleado.getEmail(), asunto, cuerpo);
                        emailService.alarmaProyecto(userLoggedIn, empleado.getEmail(), asunto, cuerpo);
                    }

                } catch (MessagingException m) {
                    log.debug(MAIL_NOT_SENT + m);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

    }



}
