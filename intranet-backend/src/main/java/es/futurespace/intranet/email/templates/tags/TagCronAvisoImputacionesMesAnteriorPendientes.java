package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.dto.ia.IaSemanaIncompletaDTO;
import es.futurespace.intranet.email.templates.MailTags;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class TagCronAvisoImputacionesMesAnteriorPendientes extends MailTagBuilder {

    private static final HtmlFileEnum HTML_FILE_ENUM =
            HtmlFileEnum.CRON_AVISO_IMPUTACIONES_INCOMPLETAS_MES_ANTERIOR;

    public TagCronAvisoImputacionesMesAnteriorPendientes(
            String empleado,
            String fechaInicio,
            String fechaFin,
            List<IaSemanaIncompletaDTO> semanasIncompletas
    ) {
        super(HTML_FILE_ENUM);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String listaFaltasHtml = semanasIncompletas.stream()
                .map(semana -> "<li>" +
                               "Semana del " +
                               semana.getFechaInicioSemana().format(fmt) +
                               " al " +
                               semana.getFechaFinSemana().format(fmt) +
                               " → faltan " +
                               String.format(Locale.ROOT, "%.2f", semana.getHorasFaltantes()) +
                               " h</li>")
                .collect(Collectors.joining("\n"));

        tags.put(MailTags.EMPLEADO.getValue(), empleado);
        tags.put(MailTags.FECHA_INICIO.getValue(), fechaInicio);
        tags.put(MailTags.FECHA_FIN.getValue(), fechaFin);
        tags.put(MailTags.LISTA_FALTAS.getValue(), listaFaltasHtml);
    }
}