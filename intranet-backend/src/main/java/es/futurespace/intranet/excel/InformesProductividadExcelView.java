package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.ia.*;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class InformesProductividadExcelView extends AbstractXlsxView {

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
        headerFont.setColor(IndexedColors.BLACK.getIndex()); // Fuente de cabecera en azul
        CellStyle headerCellStyle = workbook.createCellStyle(); // Creación de estilo de celda de cabecera
        headerCellStyle.setFont(headerFont); // Estilo de celda de cabecera con fuente de cabecera

        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");

        List<InformesProductividadDTO> imputaciones = (List<InformesProductividadDTO>) mapAuxiliar.get("contenido");

        DataFormat format = workbook.createDataFormat();
        CellStyle cellStyleNumber = workbook.createCellStyle();
        cellStyleNumber.setDataFormat(format.getFormat("###,##0.0#"));

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tProductivityReport")); // hoja de Excel
        Row row; // fila

        Date dateFechaInicio = (Date) mapAuxiliar.get("fechaInicio");
        Date dateFechaFin = (Date) mapAuxiliar.get("fechaFin");
        if (imputaciones.isEmpty()) {
            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDateQuery"));
            cellCFIni.setCellStyle(headerCellStyle);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDateQuery"));
            cellCFFin.setCellStyle(headerCellStyle);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(formatter.format(dateFechaFin));

            // Sin imputaciones en el rango de fechas
            iRow++;
            row = sheet.createRow(iRow);
            Cell cell = row.createCell(iColumn);
            cell.setCellValue(LANGUAGE_FILE.getString("lNoIAs"));
        } else {

            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDateQuery"));
            cellCFIni.setCellStyle(headerCellStyle);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDateQuery"));
            cellCFFin.setCellStyle(headerCellStyle);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(formatter.format(dateFechaFin));

            // Leyenda
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCEstados = row.createCell(iColumn);
            cellCEstados.setCellValue(LANGUAGE_FILE.getString("tLegend"));
            cellCEstados.setCellStyle(headerCellStyle);

            Cell cellPendiente = row.createCell(1);
            cellPendiente.setCellValue(LANGUAGE_FILE.getString("lPending"));
            cellPendiente.setCellStyle(setBackgroundStyle(PENDIENTE, workbook));

            Cell cellCompletada = row.createCell(2);
            cellCompletada.setCellValue(LANGUAGE_FILE.getString("lCompletada"));
            cellCompletada.setCellStyle(setBackgroundStyle(COMPLETADA, workbook));

            Cell cellValidada = row.createCell(3);
            cellValidada.setCellValue(LANGUAGE_FILE.getString("lValidated"));
            cellValidada.setCellStyle(setBackgroundStyle(VALIDADA, workbook));

            Cell cellRechazada = row.createCell(4);
            cellRechazada.setCellValue(LANGUAGE_FILE.getString("lRejected"));
            cellRechazada.setCellStyle(setBackgroundStyle(RECHAZADA, workbook));

            Cell cellModificada = row.createCell(5);
            cellModificada.setCellValue(LANGUAGE_FILE.getString("lModificada"));
            cellModificada.setCellStyle(setBackgroundStyle(MODIFICADA, workbook));

            for (InformesProductividadDTO informe : imputaciones) {

                float totalColumna = 0;
                List<ImputacionesMesDTO> imputacionesSemanales= informe.getImputacionesSemanales().get(0).getImputacionesMes();
                int iMeses = 0;
                int longitud = 0;
                for(ImputacionesMesDTO i : imputacionesSemanales){
                    iMeses+=i.getImputaciones().size();
                }
                longitud = iMeses +
                        informe.getImputacionesSemanales().get(0).getImputacionesMes().size();
                List<Float> totalFila = new ArrayList<>(Collections.nCopies(longitud, (float) 0));


                iRow = iRow + 2;
                row = sheet.createRow(iRow);
                iColumn = 0;

                // Id Empleado
                Cell cellidCiaEmpleado = row.createCell(iColumn);
                cellidCiaEmpleado.setCellValue(LANGUAGE_FILE.getString("lEmployeeId"));
                cellidCiaEmpleado.setCellStyle(headerCellStyle);

                // Nombre Empleado
                iColumn++;
                Cell cellNombreEmpleado = row.createCell(iColumn);
                cellNombreEmpleado.setCellValue(LANGUAGE_FILE.getString("lName"));
                cellNombreEmpleado.setCellStyle(headerCellStyle);

                // 1º Apellido Empleado
                iColumn++;
                Cell cellApellido1Empleado = row.createCell(iColumn);
                cellApellido1Empleado.setCellValue(LANGUAGE_FILE.getString("lSurname"));
                cellApellido1Empleado.setCellStyle(headerCellStyle);

                // 2º Apellido Empleado
                iColumn++;
                Cell cellApellido2Empleado = row.createCell(iColumn);
                cellApellido2Empleado.setCellValue(LANGUAGE_FILE.getString("lSecondSurname"));
                cellApellido2Empleado.setCellStyle(headerCellStyle);

                if ((boolean) mapAuxiliar.get("conActividad")) { //MODIFICACIÓN: se agranda la tabla para cuadrar los nuevos campos.
                    iColumn += /*4*/6;
                } else {
                    iColumn += /*3*/5;
                }
                //Meses
                for (EstadosMesDTO estados : informe.getEstados()) {
                    Cell cellMonth = row.createCell(iColumn);
                    cellMonth.setCellValue(estados.getMonth());
                    cellMonth.setCellStyle(headerCellStyle);
                    for (String estado : estados.getEstados()) {
                        iColumn++;
                        cellMonth = row.createCell(iColumn);
                        cellMonth.setCellValue("");
                        cellMonth.setCellStyle(headerCellStyle);
                    }
                    iColumn++;
                    Cell cellEstado = row.createCell(iColumn);
                    cellEstado.setCellValue("");
                    cellEstado.setCellStyle(headerCellStyle);
                }

                iRow = iRow + 1;
                row = sheet.createRow(iRow);
                iColumn = 0;
                //Datos del empleado
                Cell cellIdEmpleado = row.createCell(iColumn);
                cellIdEmpleado.setCellValue(informe.getEmpleado().getIdCiaEmpleado());

                iColumn += 1;
                Cell cellNombre = row.createCell(iColumn);
                cellNombre.setCellValue(informe.getEmpleado().getNombre());

                iColumn += 1;
                Cell cellApellido1 = row.createCell(iColumn);
                cellApellido1.setCellValue(informe.getEmpleado().getPrimerApellido());

                iColumn += 1;
                Cell cellApellido2 = row.createCell(iColumn);
                cellApellido2.setCellValue(informe.getEmpleado().getSegundoApellido());

                if ((boolean) mapAuxiliar.get("conActividad")) { //MODIFICACIÓN: se agranda la tabla para cuadrar los nuevos campos.
                    iColumn = /*6*/8;
                } else {
                    iColumn = /*5*/7;
                }

                for (EstadosMesDTO estados : informe.getEstados()) {
                    int i = 1;
                    for (String estado : estados.getEstados()) {
                        iColumn++;
                        Cell cellEstado = row.createCell(iColumn);
                        cellEstado.setCellValue(i + "ª");
                        cellEstado.setCellStyle(headerCellStyle);
                        i++;
                    }
                    iColumn++;
                    Cell cellEstado = row.createCell(iColumn);
                    cellEstado.setCellValue("");
                    cellEstado.setCellStyle(headerCellStyle);
                }

                iRow += 1;
                row = sheet.createRow(iRow);
                iColumn = 0;
                // Unidad de ejecución
                Cell cellUnidadEjecucion = row.createCell(iColumn);
                cellUnidadEjecucion.setCellValue(LANGUAGE_FILE.getString("lEU"));
                cellUnidadEjecucion.setCellStyle(headerCellStyle);

                // MODIFICACIÓN: Linea de Negocio
                iColumn++;
                Cell cellLn = row.createCell(iColumn);
                cellLn.setCellValue(LANGUAGE_FILE.getString("lLN"));
                cellLn.setCellStyle(headerCellStyle);

                // Cód. Proyecto padre
                iColumn++;
                Cell cellProyectoPadre = row.createCell(iColumn);
                cellProyectoPadre.setCellValue(LANGUAGE_FILE.getString("lDadProyect"));
                cellProyectoPadre.setCellStyle(headerCellStyle);

                // Cód. Proyecto
                iColumn++;
                Cell cellCIdProyecto = row.createCell(iColumn);
                cellCIdProyecto.setCellValue(LANGUAGE_FILE.getString("hProjectCode"));
                cellCIdProyecto.setCellStyle(headerCellStyle);

                // Nombre Proyecto
                iColumn++;
                Cell cellCProyecto = row.createCell(iColumn);
                cellCProyecto.setCellValue(LANGUAGE_FILE.getString("hProjectName"));
                cellCProyecto.setCellStyle(headerCellStyle);

                // Tipo Proyecto
                iColumn++;
                Cell cellTipoProyecto = row.createCell(iColumn);
                cellTipoProyecto.setCellValue(LANGUAGE_FILE.getString("lTypeProject"));
                cellTipoProyecto.setCellStyle(headerCellStyle);

                // Cliente
                iColumn++;
                Cell cellCliente = row.createCell(iColumn);
                cellCliente.setCellValue(LANGUAGE_FILE.getString("lClient"));
                cellCliente.setCellStyle(headerCellStyle);

                // MODIFICACIÓN: Actividad
                iColumn++;
                Cell cellActividad = row.createCell(iColumn);
                cellActividad.setCellValue(LANGUAGE_FILE.getString("lActivity"));
                cellActividad.setCellStyle(headerCellStyle);

                // Actividad
                if ((boolean) mapAuxiliar.get("conActividad")) {
                    iColumn++;
                    Cell cellCActividad = row.createCell(iColumn);
                    cellCActividad.setCellValue(LANGUAGE_FILE.getString("lActivity"));
                    cellCActividad.setCellStyle(headerCellStyle);
                }
                // Datos
                for (EstadosMesDTO estados : informe.getEstados()) {
                    for (String estado : estados.getEstados()) {
                        iColumn++;
                        Cell cellEstado = row.createCell(iColumn);
                        cellEstado.setCellValue(estado);
                        cellEstado.setCellStyle(setBackgroundStyle(estado, workbook));
                    }
                    // Total
                    iColumn++;
                    Cell cellTotal = row.createCell(iColumn);
                    cellTotal.setCellValue(LANGUAGE_FILE.getString("hTotal"));
                    cellTotal.setCellStyle(headerCellStyle);
                }

                for (ImputacionesSemanalesDTO imputacion : informe.getImputacionesSemanales()) {

                    iRow = iRow + 1;
                    row = sheet.createRow(iRow);
                    iColumn = 0;
                    Cell cell = row.createCell(iColumn);
                    if (imputacion.getUnidadEjecucion() != null) {
                        cell.setCellValue(imputacion.getUnidadEjecucion());
                    } else {
                        cell.setCellValue("");
                    }

                    iColumn += 1; //MODIFICACIÓN: se añade Línea de Negocio.
                    cell = row.createCell(iColumn);
                    if (imputacion.getLineaNegocio() != null) {
                        cell.setCellValue(imputacion.getLineaNegocio());
                    } else {
                        cell.setCellValue("");
                    }

                    iColumn += 1;
                    cell = row.createCell(iColumn);
                    if (imputacion.getIdProyectoPadre() != null) {
                        cell.setCellValue(imputacion.getIdProyectoPadre());
                    } else {
                        cell.setCellValue("");
                    }

                    iColumn += 1;
                    cell = row.createCell(iColumn);
                    if (imputacion.getIdProyecto() != null) {
                        cell.setCellValue(imputacion.getIdProyecto());
                    } else {
                        cell.setCellValue("");
                    }

                    iColumn += 1;
                    cell = row.createCell(iColumn);
                    if (imputacion.getProyecto() != null) {
                        cell.setCellValue(imputacion.getProyecto());
                    } else {
                        cell.setCellValue("");
                    }

                    iColumn += 1;
                    cell = row.createCell(iColumn);
                    if (imputacion.getTipoProyecto() != null) {
                        cell.setCellValue(imputacion.getTipoProyecto());
                    } else {
                        cell.setCellValue("");
                    }

                    iColumn += 1;
                    cell = row.createCell(iColumn);
                    if (imputacion.getCliente() != null) {
                        cell.setCellValue(imputacion.getCliente());
                    } else {
                        cell.setCellValue("");
                    }

                    iColumn += 1; //MODIFICACIÓN: se añade Actividad.
                    cell = row.createCell(iColumn);
                    if (imputacion.getActividad() != null) {
                        cell.setCellValue(imputacion.getActividad());
                    } else {
                        cell.setCellValue("");
                    }

                    if ((boolean) mapAuxiliar.get("conActividad")) {
                        iColumn += 1;
                        cell = row.createCell(iColumn);
                        if (imputacion.getActividad() != null) {
                            cell.setCellValue(imputacion.getActividad());
                        } else {
                            cell.setCellValue("");
                        }
                    }

                    int i = 0;
                    for (ImputacionesMesDTO imputacionesMes : imputacion.getImputacionesMes()) {
                        totalColumna = 0;
                        for (ImputacionesEstadoYTotalDTO imputacionesEstadoYTotal : imputacionesMes.getImputaciones()) {
                            iColumn += 1;
                            cell = row.createCell(iColumn);
                            if (imputacion.getActividad() != null) {
                                cell.setCellValue(imputacionesEstadoYTotal.getTotalHoras());
                                cell.setCellStyle(cellStyleNumber);
                                totalColumna += imputacionesEstadoYTotal.getTotalHoras();
                                totalFila.set(i, totalFila.get(i) + imputacionesEstadoYTotal.getTotalHoras());
                                i++;
                            } else {
                                cell.setCellValue("");
                            }
                        }
                        iColumn += 1;
                        cell = row.createCell(iColumn);
                        cell.setCellValue(totalColumna);
                        cell.setCellStyle(cellStyleNumber);
                        totalFila.set(i, totalFila.get(i) + totalColumna);
                        i++;
                    }

                }

                iRow += 1;
                row = sheet.createRow(iRow);
                if ((boolean) mapAuxiliar.get("conActividad")) {
                    iColumn = 5;
                } else {
                    iColumn = 4;
                }
                iColumn += 3;
                Cell cell = row.createCell(iColumn);
                cell.setCellValue(LANGUAGE_FILE.getString("hTotal"));

                for (int i = 0; i < longitud; i++) {
                    iColumn += 1;
                    cell = row.createCell(iColumn);
                    cell.setCellValue(totalFila.get(i));
                    cell.setCellStyle(cellStyleNumber);
                }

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
