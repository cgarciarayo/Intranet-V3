package es.futurespace.intranet.email.templates.tags;


import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagValidacionVacaciones extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.RECORDATORIO_VALDIACION_VACACIONES;
    public TagValidacionVacaciones(String body){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.VALIDACION_VACACIONES.getValue(), body);
    }
}
