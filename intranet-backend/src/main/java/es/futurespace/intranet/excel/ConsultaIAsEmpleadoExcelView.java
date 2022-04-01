package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.ia.EmpleadosIaDTO;
import es.futurespace.intranet.dto.ia.ImputacionesEmpleadoDTO;
import javafx.util.Pair;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

        List<ImputacionesEmpleadoDTO> imputaciones = (List<ImputacionesEmpleadoDTO>) mapAuxiliar.get("contenido");
        int impSize = imputaciones.size();

        Sheet sheet = workbook.createSheet("Consulta de Imputaciones"); // hoja de Excel
        Row row; // fila

        Date dateFechaInicio = (Date) mapAuxiliar.get("fechaInicio");
        Date dateFechaFin = (Date) mapAuxiliar.get("fechaFin");
        if (imputaciones.isEmpty()) {
            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue("Fecha inicio consulta");
            cellCFIni.setCellStyle(headerCellStyle);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(dateFechaInicio.toString());

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue("Fecha fin consulta");
            cellCFFin.setCellStyle(headerCellStyle);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(dateFechaFin.toString());

            // Sin imputaciones en el rango de fechas
            iRow++;
            row = sheet.createRow(iRow);
            Cell cell = row.createCell(iColumn);
            cell.setCellValue("No existen imputaciones de actividad para los días seleccionados");
        } else {
            LocalDate ldFechaInicio = dateFechaInicio.toLocalDate();
            LocalDate ldFechaFin = dateFechaFin.toLocalDate();
            LocalDate ldFechaPuntero;

            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue("Fecha inicio consulta");
            cellCFIni.setCellStyle(headerCellStyle);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(dateFechaInicio.toString());

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue("Fecha fin consulta");
            cellCFFin.setCellStyle(headerCellStyle);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(dateFechaFin.toString());

            // Leyenda
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCEstados = row.createCell(iColumn);
            cellCEstados.setCellValue("Leyenda");
            cellCEstados.setCellStyle(headerCellStyle);

            Cell cellDistintas = row.createCell(1);
            cellDistintas.setCellValue(DISTINTAS_HORAS);
            cellDistintas.setCellStyle(setBackgroundStyle(DISTINTAS_HORAS, workbook));

            Cell cellPendiente = row.createCell(2);
            cellPendiente.setCellValue(PENDIENTE);
            cellPendiente.setCellStyle(setBackgroundStyle(PENDIENTE, workbook));

            Cell cellCompletada = row.createCell(3);
            cellCompletada.setCellValue(COMPLETADA);
            cellCompletada.setCellStyle(setBackgroundStyle(COMPLETADA, workbook));

            Cell cellValidada = row.createCell(4);
            cellValidada.setCellValue(VALIDADA);
            cellValidada.setCellStyle(setBackgroundStyle(VALIDADA, workbook));

            Cell cellRechazada = row.createCell(5);
            cellRechazada.setCellValue(RECHAZADA);
            cellRechazada.setCellStyle(setBackgroundStyle(RECHAZADA, workbook));

            Cell cellModificada = row.createCell(6);
            cellModificada.setCellValue(MODIFICADA);
            cellModificada.setCellStyle(setBackgroundStyle(MODIFICADA, workbook));

            // Cabeceras
            iRow = iRow + 3;
            row = sheet.createRow(iRow);
            iColumn = 0;

            // Cód. Proyecto
            Cell cellCIdProyecto = row.createCell(iColumn);
            cellCIdProyecto.setCellValue("Cód. Proy.");
            cellCIdProyecto.setCellStyle(headerCellStyle);
            // Nombre Proyecto
            iColumn++;
            Cell cellCProyecto = row.createCell(iColumn);
            cellCProyecto.setCellValue("Nombre Proyecto");
            cellCProyecto.setCellStyle(headerCellStyle);
            // Unidad de Ejecución
            iColumn++;
            Cell cellCUnidadEjecucion = row.createCell(iColumn);
            cellCUnidadEjecucion.setCellValue("Unidad de Ejecución");
            cellCUnidadEjecucion.setCellStyle(headerCellStyle);
            // Actividad
            iColumn++;
            Cell cellCActividad = row.createCell(iColumn);
            cellCActividad.setCellValue("Actividad");
            cellCActividad.setCellStyle(headerCellStyle);
            // Total
            iColumn++;
            Cell cellCTotal = row.createCell(iColumn);
            cellCTotal.setCellValue("Total");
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

            int i = 0; // TODO Implementar control de flujo para que al cambiar el proyecto-actividad de la imputación, vuelva a empezar por aquí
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
            iColumn++;
            ldFechaPuntero = ldFechaInicio;
            // TODO Retomar desarrollo aquí
/*            //List<String> fechaImputacion = empleado.getFechaImputacion();
            List<Pair<Float, Integer>> horasImputadas = empleado.getHorasImputadas();
            int j = 0;
            int k = 0;
            while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {
                String fechaPuntero = formatter.format(Date.valueOf(ldFechaPuntero.toString()));
                Float horasDia;
                Cell cellHoras = row.createCell(iColumn);
                if (j < imputaciones.size() && ldFechaPuntero.isEqual((imputaciones.get(j).getFecha()).toLocalDate())) {
                    horasDia = imputaciones.get(j).getHorasImputadas();
                    cellHoras.setCellValue(horasDia);
                    cellHoras.setCellStyle(setBackgroundStyle(imputaciones.get(j).getEstado(), workbook));
                    j++;
                } else {
                    horasDia = 0.0f;
                    cellHoras.setCellValue(horasDia);
                }
                Float sumaHorasDia = tiempoTotalDias.get(k);
                if (null == sumaHorasDia) sumaHorasDia = 0.0f;
                sumaHorasDia += horasDia;
                tiempoTotalDias.put(k, sumaHorasDia);
                iColumn++;
                ldFechaPuntero = ldFechaPuntero.plusDays(1);
                k++;
            }

            // Total
            Float horasTotales = imp.getHorasImputadas(); // TODO Calcular después de insertar cada fila, sumando las horas
            cellTotal.setCellValue(horasTotales);
            tiempoTotal.add(horasTotales);


            // Horas imputadas
            iColumn++;
            ldFechaPuntero = ldFechaInicio;
            List<String> fechaImputacion = empleado.getFechaImputacion();
            List<Pair<Float, Integer>> horasImputadas = empleado.getHorasImputadas();
            int j = 0;
            int k = 0;
            while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {
                String fechaPuntero = formatter.format(Date.valueOf(ldFechaPuntero.toString()));
                Float horasDia;
                Cell cellHoras = row.createCell(iColumn);
                if (j < fechaImputacion.size() && fechaPuntero.equals(fechaImputacion.get(j))) {
                    Pair<Float, Integer> horasImputadasDia = horasImputadas.get(j);
                    horasDia = horasImputadasDia.getKey();
                    cellHoras.setCellValue(horasDia);
                    cellHoras.setCellStyle(setBackgroundStyle(horasImputadasDia.getValue(), workbook));
                    j++;
                } else {
                    horasDia = 0.0f;
                    cellHoras.setCellValue(horasDia);
                }
                Float sumaHorasDia = tiempoTotalDias.get(k);
                if (null == sumaHorasDia) sumaHorasDia = 0.0f;
                sumaHorasDia += horasDia;
                tiempoTotalDias.put(k, sumaHorasDia);
                iColumn++;
                ldFechaPuntero = ldFechaPuntero.plusDays(1);
                k++;
            }
        }*/
            // Tiempo total
/*            iRow++;
            row = sheet.createRow(iRow);
            iColumn = 3;

            Cell cellCTiempoTotal = row.createCell(iColumn);
            cellCTiempoTotal.setCellValue("Total horas imputadas");
            cellCTiempoTotal.setCellStyle(headerCellStyle);
            // Suma de horas totales
            Float sumaTiempoTotal = 0.0f;
            for (int i = 0; i < tiempoTotal.size(); i++) {
                sumaTiempoTotal += tiempoTotal.get(i);
            }
            iColumn++;
            Cell cellTiempoTotal = row.createCell(iColumn);
            cellTiempoTotal.setCellValue(sumaTiempoTotal);
            // Horas por día
            iColumn++;
            ldFechaPuntero = ldFechaInicio;
            int k = 0;
            while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {
                Cell cellHorasTotalDia = row.createCell(iColumn);
                cellHorasTotalDia.setCellValue(tiempoTotalDias.get(k));
                iColumn++;
                ldFechaPuntero = ldFechaPuntero.plusDays(1);
                k++;
            }*/
        }
    }

    private CellStyle setBackgroundStyle(String estadoImputacion, Workbook workbook) {
        CellStyle backgroundStyle = workbook.createCellStyle(); // Creación de estilo de celda coloreada
        backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); // Fondo de color sólido
        // Colores de fondo
        switch (estadoImputacion) {
            case DISTINTAS_HORAS:
                backgroundStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
                break;
            case PENDIENTE:
                backgroundStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                break;
            case COMPLETADA:
                backgroundStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
                break;
            case VALIDADA:
                backgroundStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
                break;
            case RECHAZADA:
                backgroundStyle.setFillForegroundColor(IndexedColors.PINK.getIndex());
                break;
            case MODIFICADA:
                backgroundStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
                break;
            default:
                backgroundStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
                break;
        }
        return backgroundStyle;
    }
}
