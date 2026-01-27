package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

import java.sql.Date;

public class TagAvisoCaducidadSobreesfuerzo extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.AVISO_CADUCIDAD_SOBREESFUERZO;

    public TagAvisoCaducidadSobreesfuerzo(String manager, String empleado, String diasPorConsumir, String fechaCaducidad){
        super(HTML_FILE_ENUM);
        tags.put(MailTags.MANAGER.getValue(), manager);
        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.DIAS_SOBREESFUERZO.getValue(), diasPorConsumir);
        tags.put(MailTags.FECHA.getValue(), fechaCaducidad);
    }
}
