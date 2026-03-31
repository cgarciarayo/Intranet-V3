package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

public class TagCronProyectoFechaFin extends MailTagBuilder{
    private static final HtmlFileEnum HTML_FILE_ENUM = HtmlFileEnum.CRON_AVISO_PROYECTO_FECHA_FIN;

    public TagCronProyectoFechaFin(String idProyecto, String proNombre, String fechaFin) {
        super(HTML_FILE_ENUM);
        tags.put(MailTags.ID_PROYECTO.getValue(), idProyecto);
        tags.put(MailTags.PROYECTO.getValue(),  proNombre);
        tags.put(MailTags.FECHA_FIN.getValue(), fechaFin);
    }
}
