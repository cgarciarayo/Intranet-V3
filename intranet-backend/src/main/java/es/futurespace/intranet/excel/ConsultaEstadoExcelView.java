package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.repository.ia.CtEstadosImputacionesRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.tomcat.jni.Local;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Component
public class ConsultaEstadoExcelView extends AbstractXlsxView {

    /* Constantes de clase */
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

        List<ConsultaEstadoDTO> imputaciones = (List<ConsultaEstadoDTO>) mapAuxiliar.get("contenido");

        Sheet sheet = workbook.createSheet("Consulta Estado"); // hoja de Excel
        Row row; // fila

        Date dateFechaInicio = (Date)mapAuxiliar.get("fechaInicio");
        Date dateFechaFin = (Date)mapAuxiliar.get("fechaFin");

        if (imputaciones.isEmpty()) {
            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue("Fecha inicio consulta");
            cellCFIni.setCellStyle(headerCellStyle);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue("Fecha fin consulta");
            cellCFFin.setCellStyle(headerCellStyle);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(formatter.format(dateFechaFin));

            // Sin imputaciones en el rango de fechas
            iRow++;
            row = sheet.createRow(iRow);
            Cell cell = row.createCell(iColumn);
            cell.setCellValue("No existen imputaciones de actividad para los días seleccionados");
        } else {

            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue("Fecha inicio consulta");
            cellCFIni.setCellStyle(headerCellStyle);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue("Fecha fin consulta");
            cellCFFin.setCellStyle(headerCellStyle);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(formatter.format(dateFechaFin));

            // Filtro seleccionado
            String cellValue = "";
            switch ((Integer) mapAuxiliar.get("source")) {
                case 1:
                    cellValue = "Mánagers seleccionados";
                    break;
                case 2:
                    cellValue = "RTs seleccionados";
                    break;
                default:
                    cellValue = "Empleados seleccionados";
            }
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellFilter = row.createCell(iColumn);
            cellFilter.setCellValue(cellValue);
            cellFilter.setCellStyle(headerCellStyle);

            for (String empleado : (List<String>) mapAuxiliar.get("nombreEmpleado")) {
                iColumn += 1;
                Cell cellFiltro = row.createCell(iColumn);
                cellFiltro.setCellValue(empleado);
            }

            // estado
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellEstados = row.createCell(0);
            cellEstados.setCellValue("Estado");
            cellEstados.setCellStyle(headerCellStyle);
            Cell cellEstadosString = row.createCell(1);
            cellEstadosString.setCellValue((String)mapAuxiliar.get("estado"));

            // Leyenda
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCEstados = row.createCell(0);
            cellCEstados.setCellValue("Leyenda");
            cellCEstados.setCellStyle(headerCellStyle);

            Cell cellPendiente = row.createCell(1);
            cellPendiente.setCellValue(PENDIENTE);
            cellPendiente.setCellStyle(setBackgroundStyle(PENDIENTE, workbook));

            Cell cellCompletada = row.createCell(2);
            cellCompletada.setCellValue(COMPLETADA);
            cellCompletada.setCellStyle(setBackgroundStyle(COMPLETADA, workbook));

            Cell cellValidada = row.createCell(3);
            cellValidada.setCellValue(VALIDADA);
            cellValidada.setCellStyle(setBackgroundStyle(VALIDADA, workbook));

            Cell cellRechazada = row.createCell(4);
            cellRechazada.setCellValue(RECHAZADA);
            cellRechazada.setCellStyle(setBackgroundStyle(RECHAZADA, workbook));

            Cell cellModificada = row.createCell(5);
            cellModificada.setCellValue(MODIFICADA);
            cellModificada.setCellStyle(setBackgroundStyle(MODIFICADA, workbook));

            iRow = iRow + 2;
            row = sheet.createRow(iRow);
            iColumn = 0;

            // Id Empleado
            Cell cellidCiaEmpleado = row.createCell(iColumn);
            cellidCiaEmpleado.setCellValue("Id Empleado");
            cellidCiaEmpleado.setCellStyle(headerCellStyle);

            // Nombre Empleado
            iColumn++;
            Cell cellNombreEmpleado = row.createCell(iColumn);
            cellNombreEmpleado.setCellValue("Nombre");
            cellNombreEmpleado.setCellStyle(headerCellStyle);

            // 1º Apellido Empleado
            iColumn++;
            Cell cellApellido1Empleado = row.createCell(iColumn);
            cellApellido1Empleado.setCellValue("1º Apellido");
            cellApellido1Empleado.setCellStyle(headerCellStyle);

            // 2º Apellido Empleado
            iColumn++;
            Cell cellApellido2Empleado = row.createCell(iColumn);
            cellApellido2Empleado.setCellValue("2º Apellido");
            cellApellido2Empleado.setCellStyle(headerCellStyle);

            Date fechaInicio = dateFechaInicio;
            Date fechaFin;
            Calendar c = Calendar.getInstance();
            for (int i = 0; i < imputaciones.get(0).getIdEstadoImputacion().size(); i++) {
                iColumn++;
                Cell cellDate = row.createCell(iColumn);
                c.setTime(fechaInicio);
                c.add(Calendar.DATE, 6);
                fechaFin = new Date(c.getTime().getTime());
                cellDate.setCellValue(fechaInicio + " - " + fechaFin);
                cellDate.setCellStyle(headerCellStyle);
                c.add(Calendar.DATE, 1);
                fechaInicio = new Date(c.getTime().getTime());
            }

            for (ConsultaEstadoDTO informe : imputaciones) {

                iRow = iRow + 1;
                row = sheet.createRow(iRow);
                iColumn = 0;

                Cell cellIdEmpleado = row.createCell(iColumn);
                cellIdEmpleado.setCellValue(informe.getIdCiaEmpleado());

                iColumn += 1;
                Cell cellNombre = row.createCell(iColumn);
                cellNombre.setCellValue(informe.getNombre());

                iColumn += 1;
                Cell cellApellido1 = row.createCell(iColumn);
                cellApellido1.setCellValue(informe.getPrimerApellido());

                iColumn += 1;
                Cell cellApellido2 = row.createCell(iColumn);
                cellApellido2.setCellValue(informe.getSegundoApellido());

                for (Integer estado : informe.getIdEstadoImputacion()) {
                    iColumn++;
                    if (estado != null) {
                        Cell cellEstado = row.createCell(iColumn);
                        String stringEstado;
                        switch (estado) {
                            case 1:
                                stringEstado = PENDIENTE;
                                break;
                            case 2:
                                stringEstado = COMPLETADA;
                                break;
                            case 3:
                                stringEstado = VALIDADA;
                                break;
                            case 4:
                                stringEstado = RECHAZADA;
                                break;
                            case 5:
                                stringEstado = MODIFICADA;
                                break;
                            default:
                                stringEstado = "";
                        }

                        cellEstado.setCellValue(stringEstado);
                        cellEstado.setCellStyle(setBackgroundStyle(stringEstado, workbook));
                    }
                }
            }
        }
    }

    private CellStyle setBackgroundStyle(String estadoImputacion, Workbook workbook) {
        CellStyle backgroundStyle = workbook.createCellStyle(); // Creación de estilo de celda coloreada
        backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); // Fondo de color sólido
        // Colores de fondo
        switch (estadoImputacion) {
            case PENDIENTE:
                backgroundStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                break;
            case COMPLETADA:
                backgroundStyle.setFillForegroundColor(IndexedColors.TURQUOISE.getIndex());
                break;
            case VALIDADA:
                backgroundStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
                break;
            case RECHAZADA:
                backgroundStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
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
