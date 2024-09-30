package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagEmpleadoManagerVacacionesNoCaducan extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.EMPLEADO_MANAGER_VACACIONES_NO_CADUCAN;
    public TagEmpleadoManagerVacacionesNoCaducan(String empleado){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
    }
}
