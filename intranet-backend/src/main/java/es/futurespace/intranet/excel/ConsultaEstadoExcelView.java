package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.ia.ConsultaEstadoDTO;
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
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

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
        headerFont.setColor(IndexedColors.BLACK.getIndex()); // Fuente de cabecera en azul
        CellStyle headerCellStyle = workbook.createCellStyle(); // Creación de estilo de celda de cabecera
        headerCellStyle.setFont(headerFont); // Estilo de celda de cabecera con fuente de cabecera

        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");

        DataFormat format = workbook.createDataFormat();
        CellStyle cellStyleDate = workbook.createCellStyle();
        cellStyleDate.setDataFormat(format.getFormat("dd.MM.yyyy"));
        cellStyleDate.setFont(headerFont);

        List<ConsultaEstadoDTO> imputaciones = (List<ConsultaEstadoDTO>) mapAuxiliar.get("contenido");

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaEstado")); // hoja de Excel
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
            cellCFIni.setCellStyle(cellStyleDate);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
            cellCFFin.setCellStyle(cellStyleDate);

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
            cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDate"));
            cellCFIni.setCellStyle(cellStyleDate);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
            cellCFFin.setCellStyle(cellStyleDate);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(formatter.format(dateFechaFin));

            iRow++;
            row = sheet.createRow(iRow);
            Cell cellFilter = row.createCell(iColumn);
            cellFilter.setCellValue(LANGUAGE_FILE.getString("lEmployees"));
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
            cellEstados.setCellValue(LANGUAGE_FILE.getString("lState"));
            cellEstados.setCellStyle(headerCellStyle);
            Cell cellEstadosString = row.createCell(1);
            cellEstadosString.setCellValue((String) mapAuxiliar.get("estado"));

            // Leyenda
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCEstados = row.createCell(0);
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

            iRow = iRow + 2;
            row = sheet.createRow(iRow);
            iColumn = 0;

            //Cabeceras

            // Id Empleado
            Cell cellidCiaEmpleado = row.createCell(iColumn);
            cellidCiaEmpleado.setCellValue(LANGUAGE_FILE.getString("lCodeEmployee"));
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

            Date fechaInicio = dateFechaInicio;
            Date fechaFin;
            Calendar c = Calendar.getInstance();
            for (int i = 0; i < imputaciones.get(0).getIdEstadoImputacion().size(); i++) {
                iColumn++;
                Cell cellDate = row.createCell(iColumn);
                c.setTime(fechaInicio);
                c.add(Calendar.DATE, 6);
                fechaFin = new Date(c.getTime().getTime());
                cellDate.setCellValue(formatter.format(fechaInicio) + " - " + formatter.format(fechaFin));
                cellDate.setCellStyle(cellStyleDate);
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
                                stringEstado = LANGUAGE_FILE.getString("lPending");
                                break;
                            case 2:
                                stringEstado = LANGUAGE_FILE.getString("lCompletada");
                                break;
                            case 3:
                                stringEstado = LANGUAGE_FILE.getString("lValidated");
                                break;
                            case 4:
                                stringEstado = LANGUAGE_FILE.getString("lRejected");
                                break;
                            case 5:
                                stringEstado = LANGUAGE_FILE.getString("lModificada");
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
