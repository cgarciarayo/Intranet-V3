package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagAlarmaProyecto extends MailTagBuilder {

    /*****************************************************************************
     * Modificación: para todas las alarmas se utiliza la misma plantilla para   *
     * enviar el mail correspondiente. Para que el asunto del mail cuadre        *
     * con todas las alarmas, se ha editado a AVISO_INTRANET para que            *
     * ese mismo nombre aparezca y sea acorde con el tipo de mail                *
     * que se está recibiendo.                                                   *
     *****************************************************************************/
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.AVISO_INTRANET/*ALARMA_PROYECTO*/;


    public TagAlarmaProyecto(String subject, String body) {
        super(HTML_FILE_ENUM);

        tags.put(MailTags.ASUNTO_ALARMA_PROYECTO.getValue(), subject);
        tags.put(MailTags.CUERPO_ALARMA_PROYECTO.getValue(), body);
    }
}
