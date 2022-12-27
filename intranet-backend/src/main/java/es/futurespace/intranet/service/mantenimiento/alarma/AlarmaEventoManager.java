package es.futurespace.intranet.service.mantenimiento.alarma;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.MailConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.util.List;

@Service
public class AlarmaEventoManager {

    private final EmailService emailService;

    @Autowired
    private AlarmaService alarmaService;

    private static final Logger log = LogManager.getLogger(AlarmaEventoManager.class);


    public AlarmaEventoManager(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Metodo que sera llamado por lo que antes fue el super service, que cuando este detecte que se ha trigereado un evento, llamara este metodo
     * para que se envien los emails correspondientes
     *
     * @param tipoEvento
     * @param emails
     * @param observaciones
     * @param proyecto
     * @param fechaInicioPeriodo
     * @param fechaFinPeriodo
     * @param user
     */
    public void trigger(TipoEvento tipoEvento, List<String> emails, String observaciones, PrProyectos proyecto, String fechaInicioPeriodo, String fechaFinPeriodo, String user) throws MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try {
            switch (tipoEvento) {
                case MODIF_PROYECTO:
                    triggerUpdatedProject(emails, proyecto, user, userLoggedIn);
                    break;
                case IA_RECHAZADO:
                    triggerIARechazado(emails, observaciones, user, userLoggedIn);
                    break;
                case IA_MODIFICADO:
                    triggerIAModificado(emails, proyecto, fechaInicioPeriodo, fechaFinPeriodo, user, observaciones, userLoggedIn);
            }
        } catch (MessagingException mes) {
            log.error(MailConstants.MAIL_NOT_SENT, mes);
        }
    }

    public void triggerUpdatedProject(List<String> emails, PrProyectos proyecto, String user, String userLoggedIn) throws MessagingException {
        List<AlAlarmas> listaAlarmas = alarmaService.getAllEventosUpdatedProject(userLoggedIn, true);
        if (listaAlarmas != null) {
            for (AlAlarmas alarma : listaAlarmas) {
                String asunto = alarma.getAsunto() + ": " + proyecto.getIdProyecto() + "-" + proyecto.getNombre();
                String cuerpo = alarma.getPlantilla() + "\n  Proyecto: " + proyecto.getIdProyecto() + "-" + proyecto.getNombre() + "\n  Empleado: " + user;
                emailService.alarmaProyecto(userLoggedIn, emails, asunto, cuerpo);
            }
        }

    }

    public void triggerIARechazado(List<String> emails, String observaciones, String user, String userLoggedIn) {
        //TODO: Comentar con Montse que este metodo esta entero comentado
    }

    public void triggerIAModificado(List<String> emails, PrProyectos proyecto, String fechaInicioPeriodo, String fechaFinPeriodo,
                                    String user, String observaciones, String userLoggedIn) throws MessagingException {

        List<AlAlarmas> listAlarmas = alarmaService.getAllEventosModifiedIA(userLoggedIn, true);
        if (listAlarmas != null) {
            for (AlAlarmas alarma : listAlarmas) {
                String cuerpo = alarma.getPlantilla();
                //We substitute the <EMPLEADO>, <PROYECTO> and <PERIODO>
                cuerpo = cuerpo.replace(Constants.REPLACE_EMPLEADO, user);
                cuerpo = cuerpo.replace(Constants.REPLACE_PROYECTO, proyecto.getIdProyecto() + " - " + proyecto.getNombre());
                cuerpo = cuerpo.replace(Constants.REPLACE_PERIODO, fechaInicioPeriodo + " - " + fechaFinPeriodo);
                emailService.alarmaProyecto(userLoggedIn, emails, alarma.getAsunto(), cuerpo);
            }
        }
    }
}
