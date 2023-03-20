package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.ia.ImputacionesEmpleadoDTO;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.utils.constants.Constants;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class ConsultaIAsEmpleadoExcelView extends AbstractXlsxView {

    /* Constantes de clase */
    private static final String DISTINTAS_HORAS = "Distintas horas calculadas";
    private static final String PENDIENTE = "Pendiente";
    private static final String COMPLETADA = "Completada";
    private static final String VALIDADA = "Validada";
    private static final String RECHAZADA = "Rechazada";
    private static final String MODIFICADA = "Modificada";

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        Font headerFont = workbook.createFont(); // Creación de fuente de cabecera
        headerFont.setBold(true); // Fuente de cabecera en Negrita
        headerFont.setColor(IndexedColors.BLUE.getIndex()); // Fuente de cabecera en azul
        CellStyle headerCellStyle = workbook.createCellStyle(); // Creación de estilo de celda de cabecera
        headerCellStyle.setFont(headerFont); // Estilo de celda de cabecera con fuente de cabecera

        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);

        List<ImputacionesEmpleadoDTO> imputaciones = (List<ImputacionesEmpleadoDTO>) mapAuxiliar.get("contenido");
        Collections.sort(imputaciones, Comparator.comparing(ImputacionesEmpleadoDTO::getCodigo).thenComparing(ImputacionesEmpleadoDTO::getUnidad).thenComparing(ImputacionesEmpleadoDTO::getActividad).thenComparing(ImputacionesEmpleadoDTO::getFecha));

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaIAs")); // hoja de Excel
        Row row; // fila

        Date dateFechaInicio = (Date) mapAuxiliar.get("fechaInicio");
        Date dateFechaFin = (Date) mapAuxiliar.get("fechaFin");
        if (imputaciones.isEmpty()) {
            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDate"));
            cellCFIni.setCellStyle(headerCellStyle);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
            cellCFFin.setCellStyle(headerCellStyle);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(formatter.format(dateFechaFin));

            // Sin imputaciones en el rango de fechas
            iRow++;
            row = sheet.createRow(iRow);
            Cell cell = row.createCell(iColumn);
            cell.setCellValue(LANGUAGE_FILE.getString("lNoIAs"));
        } else {
            LocalDate ldFechaInicio = dateFechaInicio.toLocalDate();
            LocalDate ldFechaFin = dateFechaFin.toLocalDate();
            LocalDate ldFechaPuntero;

            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDate"));
            cellCFIni.setCellStyle(headerCellStyle);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
            cellCFFin.setCellStyle(headerCellStyle);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(formatter.format(dateFechaFin));

            // Leyenda
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCEstados = row.createCell(iColumn);
            cellCEstados.setCellValue(LANGUAGE_FILE.getString("tLegend"));
            cellCEstados.setCellStyle(headerCellStyle);

            Cell cellDistintas = row.createCell(1);
            cellDistintas.setCellValue(LANGUAGE_FILE.getString("lDifferentCalculatedHours"));
            cellDistintas.setCellStyle(setBackgroundStyle(DISTINTAS_HORAS, workbook));

            Cell cellPendiente = row.createCell(2);
            cellPendiente.setCellValue(LANGUAGE_FILE.getString("lPending"));
            cellPendiente.setCellStyle(setBackgroundStyle(PENDIENTE, workbook));

            Cell cellCompletada = row.createCell(3);
            cellCompletada.setCellValue(LANGUAGE_FILE.getString("lCompletada"));
            cellCompletada.setCellStyle(setBackgroundStyle(COMPLETADA, workbook));

            Cell cellValidada = row.createCell(4);
            cellValidada.setCellValue(LANGUAGE_FILE.getString("lValidated"));
            cellValidada.setCellStyle(setBackgroundStyle(VALIDADA, workbook));

            Cell cellRechazada = row.createCell(5);
            cellRechazada.setCellValue(LANGUAGE_FILE.getString("lRejected"));
            cellRechazada.setCellStyle(setBackgroundStyle(RECHAZADA, workbook));

            Cell cellModificada = row.createCell(6);
            cellModificada.setCellValue(LANGUAGE_FILE.getString("lModificada"));
            cellModificada.setCellStyle(setBackgroundStyle(MODIFICADA, workbook));

            // Cabeceras
            iRow = iRow + 3;
            row = sheet.createRow(iRow);
            iColumn = 0;

            // Cód. Proyecto
            Cell cellCIdProyecto = row.createCell(iColumn);
            cellCIdProyecto.setCellValue(LANGUAGE_FILE.getString("hProjectCode"));
            cellCIdProyecto.setCellStyle(headerCellStyle);
            // Nombre Proyecto
            iColumn++;
            Cell cellCProyecto = row.createCell(iColumn);
            cellCProyecto.setCellValue(LANGUAGE_FILE.getString("hProjectName"));
            cellCProyecto.setCellStyle(headerCellStyle);
            // Unidad de Ejecución
            iColumn++;
            Cell cellCUnidadEjecucion = row.createCell(iColumn);
            cellCUnidadEjecucion.setCellValue(LANGUAGE_FILE.getString("lEU"));
            cellCUnidadEjecucion.setCellStyle(headerCellStyle);
            // Actividad
            iColumn++;
            Cell cellCActividad = row.createCell(iColumn);
            cellCActividad.setCellValue(LANGUAGE_FILE.getString("lActivity"));
            cellCActividad.setCellStyle(headerCellStyle);
            // Total
            iColumn++;
            Cell cellCTotal = row.createCell(iColumn);
            cellCTotal.setCellValue(LANGUAGE_FILE.getString("hTotal"));
            cellCTotal.setCellStyle(headerCellStyle);
            // Datos
            iColumn++;
            List<Float> tiempoTotal = new ArrayList<>();
            Map<Integer, Float> tiempoTotalDias = new HashMap<>();
            // Fechas
            ldFechaPuntero = ldFechaInicio;
            while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {
                Cell cellF = row.createCell(iColumn);
                String fechaPuntero = formatter.format(Date.valueOf(ldFechaPuntero.toString()));
                cellF.setCellValue(fechaPuntero);
                cellF.setCellStyle(headerCellStyle);
                iColumn++;
                ldFechaPuntero = ldFechaPuntero.plusDays(1);
            }

            int i = 0;
            do {
                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 0;
                // Cód. Proyecto
                Cell cellIdProyecto = row.createCell(iColumn);
                cellIdProyecto.setCellValue(imputaciones.get(i).getCodigo().toString());
                // Nombre Proyecto
                iColumn++;
                Cell cellProyecto = row.createCell(iColumn);
                cellProyecto.setCellValue(imputaciones.get(i).getNombre());
                // Unidad de Ejecución
                iColumn++;
                Cell cellUnidadEjecucion = row.createCell(iColumn);
                cellUnidadEjecucion.setCellValue(imputaciones.get(i).getUnidad());
                // Actividad
                iColumn++;
                Cell cellActividad = row.createCell(iColumn);
                cellActividad.setCellValue(imputaciones.get(i).getActividad());
                // Total
                iColumn++;
                Cell cellTotal = row.createCell(iColumn);
                // Horas imputadas
                int j = 0;
                iColumn++;
                ldFechaPuntero = ldFechaInicio;
                Float horasTotales = 0.0f;
                while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {
                    Float horasDia;
                    Cell cellHoras = row.createCell(iColumn);
                    if (i < imputaciones.size() && ldFechaPuntero.isEqual((imputaciones.get(i).getFecha()).toLocalDate()) && cellActividad.getStringCellValue().equals(imputaciones.get(i).getActividad())) {
                        horasDia = imputaciones.get(i).getHorasImputadas();
                        cellHoras.setCellValue(horasDia);
                        cellHoras.setCellStyle(setBackgroundStyle(imputaciones.get(i).getEstado(), workbook));
                        i++;
                    } else {
                        horasDia = 0.0f;
                        cellHoras.setCellValue(horasDia);
                    }
                    horasTotales += horasDia;
                    Float sumaHorasDia = tiempoTotalDias.get(j);
                    if (null == sumaHorasDia) sumaHorasDia = 0.0f;
                    sumaHorasDia += horasDia;
                    tiempoTotalDias.put(j, sumaHorasDia);
                    iColumn++;
                    ldFechaPuntero = ldFechaPuntero.plusDays(1);
                    j++;
                }
                // Total horas imputadas por proyecto-actividad
                cellTotal.setCellValue(horasTotales);
                tiempoTotal.add(horasTotales);
            } while (i < imputaciones.size() && !Objects.equals(imputaciones.get(i - 1).getActividad(), imputaciones.get(i).getActividad()));

            // Total horas imputadas
            iRow++;
            row = sheet.createRow(iRow);
            iColumn = 3;

            Cell cellCTiempoTotal = row.createCell(iColumn);
            cellCTiempoTotal.setCellValue(LANGUAGE_FILE.getString("lTotalHoursCharged"));
            cellCTiempoTotal.setCellStyle(headerCellStyle);
            // Suma de horas totales
            Float sumaTiempoTotal = 0.0f;
            for (int j = 0; j < tiempoTotal.size(); j++) {
                sumaTiempoTotal += tiempoTotal.get(j);
            }
            iColumn++;
            Cell cellTiempoTotal = row.createCell(iColumn);
            cellTiempoTotal.setCellValue(sumaTiempoTotal);
            // Horas por día
            iColumn++;
            ldFechaPuntero = ldFechaInicio;
            int j = 0;
            int k = 0;
            List<CaCalendarios> calendarios = (List<CaCalendarios>) mapAuxiliar.get("calendarios");
            Collections.sort(calendarios, Comparator.comparing(CaCalendarios::getFechaCalendario));
            float horasEsperadasDia;
            while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {
                if (k < calendarios.size() && ldFechaPuntero.isEqual((calendarios.get(k).getFechaCalendario()).toLocalDate())) {
                    horasEsperadasDia = calendarios.get(k).getTipoJornada().getHoras().floatValue();
                    k++;
                } else {
                    horasEsperadasDia = 0.0f;
                }
                Cell cellHorasTotalDia = row.createCell(iColumn);
                cellHorasTotalDia.setCellValue(tiempoTotalDias.get(j));
                if (horasEsperadasDia != tiempoTotalDias.get(j)) {
                    cellHorasTotalDia.setCellStyle(setBackgroundStyle(DISTINTAS_HORAS, workbook));
                }
                iColumn++;
                ldFechaPuntero = ldFechaPuntero.plusDays(1);
                j++;
            }

            // Horas esperadas imputadas
            iRow++;
            row = sheet.createRow(iRow);
            iColumn = 3;

            Cell cellCTiempoEsperadoTotal = row.createCell(iColumn);
            cellCTiempoEsperadoTotal.setCellValue(LANGUAGE_FILE.getString("lTotalexpectedHours"));
            cellCTiempoEsperadoTotal.setCellStyle(headerCellStyle);

            iColumn++;
            Cell cellTiempoEsperadoTotal = row.createCell(iColumn);

            // Horas esperadas por día
            iColumn++;
            ldFechaPuntero = ldFechaInicio;
            Float horasEsperadasTotales = 0.0f;
            k = 0;
            while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {
                Cell cellHorasEsperadas = row.createCell(iColumn);
                if (k < calendarios.size() && ldFechaPuntero.isEqual((calendarios.get(k).getFechaCalendario()).toLocalDate())) {
                    horasEsperadasDia = calendarios.get(k).getTipoJornada().getHoras().floatValue();
                    cellHorasEsperadas.setCellValue(horasEsperadasDia);
                    k++;
                } else {
                    horasEsperadasDia = 0.0f;
                    cellHorasEsperadas.setCellValue(horasEsperadasDia);
                }
                horasEsperadasTotales += horasEsperadasDia;
                iColumn++;
                ldFechaPuntero = ldFechaPuntero.plusDays(1);
            }
            // Total horas imputadas por proyecto-actividad
            cellTiempoEsperadoTotal.setCellValue(horasEsperadasTotales);
            if (horasEsperadasTotales.floatValue() != sumaTiempoTotal.floatValue()) {
                cellTiempoTotal.setCellStyle(setBackgroundStyle(DISTINTAS_HORAS, workbook));
            }
        }
    }

    private CellStyle setBackgroundStyle(String estadoImputacion, Workbook workbook) {
        CellStyle backgroundStyle = workbook.createCellStyle(); // Creación de estilo de celda coloreada
        backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); // Fondo de color sólido
        HSSFWorkbook hwb = new HSSFWorkbook();
        HSSFPalette palette = hwb.getCustomPalette();
        // Colores de fondo
        switch (estadoImputacion) {
            case DISTINTAS_HORAS:
                HSSFColor distintasHoras = palette.findSimilarColor(190, 98, 214);
                short distintasHorasIndex = distintasHoras.getIndex();
                backgroundStyle.setFillForegroundColor(distintasHorasIndex);
                break;
            case PENDIENTE:
                HSSFColor pendiente = palette.findSimilarColor(251, 187, 97);
                short pendienteIndex = pendiente.getIndex();
                backgroundStyle.setFillForegroundColor(pendienteIndex);
                break;
            case COMPLETADA:
                HSSFColor completada = palette.findSimilarColor(81, 180, 78);
                short completadaIndex = completada.getIndex();
                backgroundStyle.setFillForegroundColor(completadaIndex);
                break;
            case VALIDADA:
                HSSFColor validada = palette.findSimilarColor(2, 111, 193);
                short validadaIndex = validada.getIndex();
                backgroundStyle.setFillForegroundColor(validadaIndex);
                break;
            case RECHAZADA:
                HSSFColor rechazada = palette.findSimilarColor(193, 22, 32);
                short rechazadaIndex = rechazada.getIndex();
                backgroundStyle.setFillForegroundColor(rechazadaIndex);
                break;
            case MODIFICADA:
                HSSFColor modificada = palette.findSimilarColor(198, 201, 38);
                short modificadaIndex = modificada.getIndex();
                backgroundStyle.setFillForegroundColor(modificadaIndex);
                break;
            default:
                backgroundStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
                break;
        }
        return backgroundStyle;
    }
}
