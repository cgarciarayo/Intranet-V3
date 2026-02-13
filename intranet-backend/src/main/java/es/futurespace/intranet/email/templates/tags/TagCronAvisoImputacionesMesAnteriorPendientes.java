package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class TagCronAvisoImputacionesMesAnteriorPendientes extends MailTagBuilder {

    private static final HtmlFileEnum HTML_FILE_ENUM =
            HtmlFileEnum.CRON_AVISO_IMPUTACIONES_MES_ANTERIOR_PENDIENTES;

    public TagCronAvisoImputacionesMesAnteriorPendientes(
            String nombreEmpleado,
            String fechaInicio,
            String fechaFin,
            Map<LocalDate, Float> faltas
    ) {
        super(HTML_FILE_ENUM);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String listaFaltasHtml = faltas.entrySet().stream()
                .map(e -> "<li>" +
                          e.getKey().format(fmt) +
                          " → " +
                          String.format(Locale.ROOT, "%.2f", e.getValue()) +
                          " h</li>")
                .collect(Collectors.joining("\n"));

        tags.put(MailTags.NOMBRE_EMPLEADO.getValue(), nombreEmpleado);
        tags.put(MailTags.FECHA_INICIO.getValue(), fechaInicio);
        tags.put(MailTags.FECHA_FIN.getValue(), fechaFin);
        tags.put(MailTags.LISTA_FALTAS.getValue(), listaFaltasHtml);
    }
}
