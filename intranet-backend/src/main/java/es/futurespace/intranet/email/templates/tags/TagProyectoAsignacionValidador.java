package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagProyectoAsignacionValidador extends MailTagBuilder {

    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.PROYECTO_ASIGNACION_VALIDADOR;

    public TagProyectoAsignacionValidador(String idProyecto, String proyecto, String empleado) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.ID_PROYECTO.getValue(), idProyecto);
        tags.put(MailTags.PROYECTO.getValue(), proyecto);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
    }
}