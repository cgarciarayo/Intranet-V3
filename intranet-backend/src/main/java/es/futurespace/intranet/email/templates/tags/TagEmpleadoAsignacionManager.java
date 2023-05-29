package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagEmpleadoAsignacionManager extends MailTagBuilder {
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.EMPLEADO_ASIGNACION_MANAGER;
    public TagEmpleadoAsignacionManager(String manager,String empleado){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.MANAGER.getValue(),manager);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
    }
}
