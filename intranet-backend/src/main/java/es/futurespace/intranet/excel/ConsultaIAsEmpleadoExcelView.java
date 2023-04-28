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
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoField;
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
        headerFont.setColor(IndexedColors.BLACK.getIndex()); // Fuente de cabecera en azul
        CellStyle headerCellStyle = workbook.createCellStyle(); // Creación de estilo de celda de cabecera
        headerCellStyle.setFont(headerFont); // Estilo de celda de cabecera con fuente de cabecera

        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);


        List<ImputacionesEmpleadoDTO> imputaciones = (List<ImputacionesEmpleadoDTO>) mapAuxiliar.get("contenido");
        Collections.sort(imputaciones, Comparator.comparing(ImputacionesEmpleadoDTO::getCodigo).thenComparing(ImputacionesEmpleadoDTO::getUnidad).thenComparing(ImputacionesEmpleadoDTO::getActividad).thenComparing(ImputacionesEmpleadoDTO::getFecha));

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaIAs")); // hoja de Excel
        Row row = null; // fila

        Date dateFechaInicio = (Date) mapAuxiliar.get("fechaInicio");
        Date dateFechaFin = (Date) mapAuxiliar.get("fechaFin");
        if (imputaciones.isEmpty()) {
            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            sheet.autoSizeColumn(iColumn);

            // Fecha inicio
            setFechaInicio(row, sheet, iRow, iColumn, headerCellStyle, dateFechaInicio);


            // Fecha fin
            iRow++;
            setFechaFin(row, sheet, iRow, iColumn, headerCellStyle, dateFechaFin);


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
            setFechaInicio(row, sheet, iRow, iColumn, headerCellStyle, dateFechaInicio);

            // Fecha fin
            iRow++;
            setFechaFin(row, sheet, iRow, iColumn, headerCellStyle, dateFechaFin);


            // Leyenda
            iRow++;
            setLeyenda(workbook, headerCellStyle, sheet, iRow, iColumn);

            // Cabeceras
            iRow = iRow + 3;
            row = sheet.createRow(iRow);
            iColumn = 0;

            iColumn = setCabeceraFija(headerCellStyle, row, iColumn);

            iColumn++;
            List<Float> tiempoTotal = new ArrayList<>();
            Map<Integer, Float> tiempoTotalDias = new HashMap<>();


            setCabeceraDinamica(headerCellStyle, formatter, row, ldFechaInicio, ldFechaFin, iColumn);

            iRow = setImputacion(workbook, imputaciones, sheet, ldFechaInicio, ldFechaFin, iRow, tiempoTotal, tiempoTotalDias);

            // Total horas imputadas
            iRow++;
            row = sheet.createRow(iRow);
            iColumn = 3;

            Cell cellCTiempoTotal = row.createCell(iColumn);
            cellCTiempoTotal.setCellValue(LANGUAGE_FILE.getString("lTotalHoursCharged"));
            cellCTiempoTotal.setCellStyle(headerCellStyle);

            // Suma de horas totales
            Float sumaTiempoTotal = 0.0f;
            for (Float aFloat : tiempoTotal) {
                sumaTiempoTotal += aFloat;
            }
            iColumn++;
            Cell cellTiempoTotal = row.createCell(iColumn);
            cellTiempoTotal.setCellValue(sumaTiempoTotal);

            List<CaCalendarios> calendarios = (List<CaCalendarios>) mapAuxiliar.get("calendarios");

            // Horas por día
            iColumn++;

            calcularHorasDia(workbook, row, ldFechaInicio, ldFechaFin, iColumn, tiempoTotalDias, calendarios);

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

            horasEsperadasTotales = calcularHorasEsperadas(row, ldFechaFin, ldFechaPuntero, iColumn, calendarios, horasEsperadasTotales);

            // Total horas imputadas por proyecto-actividad
            calcularTiempoProyectoActividad(workbook, sumaTiempoTotal, cellTiempoTotal, cellTiempoEsperadoTotal, horasEsperadasTotales);

            autoAjustarColumnas(sheet, iColumn);
        }
    }

    private void autoAjustarColumnas(Sheet sheet, int iColumn){
        for(int i=0; i<= iColumn; i++){
            sheet.autoSizeColumn(i);
        }
    }

    private void calcularTiempoProyectoActividad(Workbook workbook, Float sumaTiempoTotal, Cell cellTiempoTotal, Cell cellTiempoEsperadoTotal, Float horasEsperadasTotales) {
        cellTiempoEsperadoTotal.setCellValue(horasEsperadasTotales);
        if (horasEsperadasTotales.floatValue() != sumaTiempoTotal.floatValue()) {
            cellTiempoTotal.setCellStyle(setBackgroundStyle(DISTINTAS_HORAS, workbook));
        }
    }

    private static Float calcularHorasEsperadas(Row row, LocalDate ldFechaFin, LocalDate ldFechaPuntero, int iColumn, List<CaCalendarios> calendarios, Float horasEsperadasTotales) {
        int k = 0;
        while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {
            float horasEsperadasDia = 8.0f;
            Cell cellHorasEsperadas = row.createCell(iColumn);
            if (k < calendarios.size() && ldFechaPuntero.isEqual((calendarios.get(k).getFechaCalendario()).toLocalDate())) {
                horasEsperadasDia = calendarios.get(k).getTipoJornada().getHoras().floatValue();
                cellHorasEsperadas.setCellValue(horasEsperadasDia);
                k++;
            } else {
                DayOfWeek diaSemana = DayOfWeek.of(ldFechaPuntero.get(ChronoField.DAY_OF_WEEK));
                if(diaSemana == DayOfWeek.SUNDAY || diaSemana == DayOfWeek.SATURDAY){
                    horasEsperadasDia = 0.0f;
                }
                cellHorasEsperadas.setCellValue(horasEsperadasDia);
            }
            horasEsperadasTotales += horasEsperadasDia;
            iColumn++;
            ldFechaPuntero = ldFechaPuntero.plusDays(1);
        }
        return horasEsperadasTotales;
    }

    private void calcularHorasDia(Workbook workbook, Row row, LocalDate ldFechaInicio, LocalDate ldFechaFin, int iColumn, Map<Integer, Float> tiempoTotalDias, List<CaCalendarios> calendarios) {
        LocalDate ldFechaPuntero;
        ldFechaPuntero = ldFechaInicio;
        int j = 0;
        int k = 0;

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
    }

    private int setImputacion(Workbook workbook, List<ImputacionesEmpleadoDTO> imputaciones, Sheet sheet, LocalDate ldFechaInicio, LocalDate ldFechaFin, int iRow, List<Float> tiempoTotal, Map<Integer, Float> tiempoTotalDias) {
        int iColumn;
        Row row;
        LocalDate ldFechaPuntero;
        int i = 0;
        do {
            //Tratamiento columnas fijas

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
            //Fecha puntero será la fecha iterativa desde fecha inicio hasta fecha fin
            ldFechaPuntero = ldFechaInicio;
            Float horasTotales = 0.0f;


            //Tratamiento columnas dinámicas

            while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {

                Float horasDia;
                Cell cellHoras = row.createCell(iColumn);

                if (compruebaCorrespondenciaImputacion(imputaciones, ldFechaPuntero, i, cellIdProyecto, cellActividad)) {

                    horasDia = imputaciones.get(i).getHorasImputadas();
                    cellHoras.setCellValue(horasDia);
                    cellHoras.setCellStyle(setBackgroundStyle(imputaciones.get(i).getEstado(), workbook));
                    i++;

                } else {
                    horasDia = 0.0f;
                    cellHoras.setCellValue(horasDia);
                }

                //Actualización horas totales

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
        } while (i < imputaciones.size());
        return iRow;
    }

    private static boolean compruebaCorrespondenciaImputacion(List<ImputacionesEmpleadoDTO> imputaciones, LocalDate ldFechaPuntero, int i, Cell cellIdProyecto, Cell cellActividad) {
        return i < imputaciones.size()
                && ldFechaPuntero.isEqual((imputaciones.get(i).getFecha()).toLocalDate())
                && cellActividad.getStringCellValue().equals(imputaciones.get(i).getActividad())
                && cellIdProyecto.getStringCellValue().equals(imputaciones.get(i).getCodigo().toString());
    }

    private static void setCabeceraDinamica(CellStyle headerCellStyle, SimpleDateFormat formatter, Row row, LocalDate ldFechaInicio, LocalDate ldFechaFin, int iColumn) {
        LocalDate ldFechaPuntero;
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
    }

    private static int setCabeceraFija(CellStyle headerCellStyle, Row row, int iColumn) {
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
        return iColumn;
    }

    private void setLeyenda(Workbook workbook, CellStyle headerCellStyle, Sheet sheet, int iRow, int iColumn) {
        Row row;
        row = sheet.createRow(iRow);
        Cell cellCEstados = row.createCell(iColumn);
        cellCEstados.setCellValue(LANGUAGE_FILE.getString("tLegend"));
        cellCEstados.setCellStyle(headerCellStyle);

        Cell cellCompletada = row.createCell(1);
        cellCompletada.setCellValue(LANGUAGE_FILE.getString("lCompletada"));
        cellCompletada.setCellStyle(setBackgroundStyle(COMPLETADA, workbook));

        Cell cellValidada = row.createCell(2);
        cellValidada.setCellValue(LANGUAGE_FILE.getString("lValidated"));
        cellValidada.setCellStyle(setBackgroundStyle(VALIDADA, workbook));

        Cell cellRechazada = row.createCell(3);
        cellRechazada.setCellValue(LANGUAGE_FILE.getString("lRejected"));
        cellRechazada.setCellStyle(setBackgroundStyle(RECHAZADA, workbook));

        Cell cellModificada = row.createCell(4);
        cellModificada.setCellValue(LANGUAGE_FILE.getString("lModificada"));
        cellModificada.setCellStyle(setBackgroundStyle(MODIFICADA, workbook));

        Cell cellDistintas = row.createCell(5);
        cellDistintas.setCellValue(LANGUAGE_FILE.getString("lDifferentCalculatedHours"));
        cellDistintas.setCellStyle(setBackgroundStyle(DISTINTAS_HORAS, workbook));

        Cell cellPendiente = row.createCell(6);
        cellPendiente.setCellValue(LANGUAGE_FILE.getString("lPending"));
        cellPendiente.setCellStyle(setBackgroundStyle(PENDIENTE, workbook));
    }


    private void setFechaInicio(Row row, Sheet sheet, Integer iRow, Integer iColumn, CellStyle headerCellStyle, Date dateFechaInicio){
        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
        row = sheet.createRow(iRow);
        Cell cellCFIni = row.createCell(iColumn);
        cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDate"));
        cellCFIni.setCellStyle(headerCellStyle);

        Cell cellFIni = row.createCell(1);
        cellFIni.setCellValue(formatter.format(dateFechaInicio));
    }

    private void setFechaFin(Row row, Sheet sheet, Integer iRow, Integer iColumn, CellStyle headerCellStyle, Date dateFechaFin){

        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
        row = sheet.createRow(iRow);
        Cell cellCFFin = row.createCell(iColumn);
        cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
        cellCFFin.setCellStyle(headerCellStyle);

        Cell cellFFin = row.createCell(1);
        cellFFin.setCellValue(formatter.format(dateFechaFin));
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
