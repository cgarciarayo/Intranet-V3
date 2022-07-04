package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import javafx.util.Pair;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.Constants.LANGUAGE_FILE;

@Component
public class ConsultaHorasTotalesExcelView extends AbstractXlsView {

    private static final int DAY_FUTURE = 0;
    private static final int DAY_FESTIVE = 1;
    private static final int MARRIAGE = 2;
    private static final int PATERNITY_MATERNITY = 3;
    private static final int MEDICAL_DISCHARGE = 4;
    private static final int COMPENSATION_DAYS = 5;
    private static final int REGULATORY_PERMITS = 6;
    private static final int DISEASE = 7;
    private static final int HOLIDAYS = 8;

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        // Cabeceras
        String[] cTotal = {LANGUAGE_FILE.getString("lCodeEmployee"), LANGUAGE_FILE.getString("hFullName"), LANGUAGE_FILE.getString("lStartDate"), LANGUAGE_FILE.getString("lEndDate"), LANGUAGE_FILE.getString("lTotalHours")};
        String[] cMes = {LANGUAGE_FILE.getString("lMonth"), LANGUAGE_FILE.getString("lHours")};
        String[] cDia = {LANGUAGE_FILE.getString("lDay"), LANGUAGE_FILE.getString("lState"), LANGUAGE_FILE.getString("lHours"), LANGUAGE_FILE.getString("activityTypes")};

        // Vista de datos
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLUE.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<AcFichajesHorasTotalesDTO> listaHorasTotales = (List<AcFichajesHorasTotalesDTO>) mapAuxiliar.get("contenido");

        for (AcFichajesHorasTotalesDTO horasTotalesEmpleado : listaHorasTotales) {
            Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("lEmployee") + " - " + horasTotalesEmpleado.getIdCiaEmpleado());
            int iRow = 0;
            // Fila para cabecera
            Row headerRow = sheet.createRow(iRow);
            iRow++;

            // Código empleado
            Cell cellId = headerRow.createCell(0);
            cellId.setCellValue(cTotal[0]);
            cellId.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(horasTotalesEmpleado.getIdCiaEmpleado());

            // Nombre y apellidos
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellN = headerRow.createCell(0);
            cellN.setCellValue(cTotal[1]);
            cellN.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(horasTotalesEmpleado.getNombreCompleto());

            // Fecha inicio
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellFi = headerRow.createCell(0);
            cellFi.setCellValue(cTotal[2]);
            cellFi.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(formatter.format(horasTotalesEmpleado.getFechaInicio()));

            //Fecha fin
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellFf = headerRow.createCell(0);
            cellFf.setCellValue(cTotal[3]);
            cellFf.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(formatter.format(horasTotalesEmpleado.getFechaFin()));

            // Horas totales
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellHt = headerRow.createCell(0);
            cellHt.setCellValue(cTotal[4]);
            cellHt.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(calculateHyM(horasTotalesEmpleado.getTiempoTotal()));

            iRow++;
            iRow++;
            Row row = sheet.createRow(iRow);
            iRow++;
            // Cabecera horas mes
            for (int col = 0; col < cMes.length; col++) {
                Cell cellM = row.createCell(col);
                cellM.setCellValue(cMes[col]);
                cellM.setCellStyle(headerCellStyle);
            }
            // Contenido horas mes
            for (Pair<String, Integer> mesHoras : horasTotalesEmpleado.getTiempoMes()) {
                row = sheet.createRow(iRow);
                iRow++;
                row.createCell(0).setCellValue(mesHoras.getKey());
                row.createCell(1).setCellValue(calculateHyM(mesHoras.getValue()));
            }

            iRow++;
            row = sheet.createRow(iRow);
            iRow++;
            if (horasTotalesEmpleado.getTiempoDia() != null) {
                // Cabecera horas dia
                for (int col = 0; col < cDia.length; col++) {
                    Cell cellD = row.createCell(col);
                    cellD.setCellValue(cDia[col]);
                    cellD.setCellStyle(headerCellStyle);
                }
                // Contenido horas dia
                for (Pair<AcFichajesHorasTotales, Integer> horasDia : horasTotalesEmpleado.getTiempoDia()) {
                    row = sheet.createRow(iRow);
                    iRow++;
                    int imputacion = horasDia.getValue();
                    String celdaImputacion;
                    row.createCell(0).setCellValue(formatter.format(horasDia.getKey().getFechaJornada()));
                    row.createCell(1).setCellValue(horasDia.getKey().getEstado());
                    row.createCell(2).setCellValue(calculateHyM(horasDia.getKey().getTiempoTotal()));
                    Cell fechaDia = row.createCell(3);
                    CellStyle dayCellStyle;
                    Font imputFont;

                    switch (imputacion) {
                        case DAY_FUTURE:
                            dayCellStyle = workbook.createCellStyle();
                            imputFont = workbook.createFont();
                            imputFont.setColor(IndexedColors.SKY_BLUE.getIndex());
                            dayCellStyle.setFont(imputFont);
                            celdaImputacion = LANGUAGE_FILE.getString("lDayFuture");
                            fechaDia.setCellValue(celdaImputacion);
                            fechaDia.setCellStyle(dayCellStyle);
                            break;
                        case DAY_FESTIVE:
                            dayCellStyle = workbook.createCellStyle();
                            imputFont = workbook.createFont();
                            imputFont.setColor(IndexedColors.CORAL.getIndex());
                            dayCellStyle.setFont(imputFont);
                            celdaImputacion = LANGUAGE_FILE.getString("lDayFestive");
                            fechaDia.setCellValue(celdaImputacion);
                            fechaDia.setCellStyle(dayCellStyle);
                            break;
                        case MARRIAGE:
                            dayCellStyle = workbook.createCellStyle();
                            imputFont = workbook.createFont();
                            imputFont.setColor(IndexedColors.LIGHT_ORANGE.getIndex());
                            dayCellStyle.setFont(imputFont);
                            celdaImputacion = LANGUAGE_FILE.getString("lMarriage");
                            fechaDia.setCellValue(celdaImputacion);
                            fechaDia.setCellStyle(dayCellStyle);
                            break;
                        case PATERNITY_MATERNITY:
                            dayCellStyle = workbook.createCellStyle();
                            imputFont = workbook.createFont();
                            imputFont.setColor(IndexedColors.PINK.getIndex());
                            dayCellStyle.setFont(imputFont);
                            celdaImputacion = LANGUAGE_FILE.getString("lPaternityMaternity");
                            fechaDia.setCellValue(celdaImputacion);
                            fechaDia.setCellStyle(dayCellStyle);
                            break;
                        case MEDICAL_DISCHARGE:
                            dayCellStyle = workbook.createCellStyle();
                            imputFont = workbook.createFont();
                            imputFont.setColor(IndexedColors.RED.getIndex());
                            dayCellStyle.setFont(imputFont);
                            celdaImputacion = LANGUAGE_FILE.getString("lMedicalDischarge");
                            fechaDia.setCellValue(celdaImputacion);
                            fechaDia.setCellStyle(dayCellStyle);
                            break;
                        case COMPENSATION_DAYS:
                            dayCellStyle = workbook.createCellStyle();
                            imputFont = workbook.createFont();
                            imputFont.setColor(IndexedColors.BRIGHT_GREEN.getIndex());
                            dayCellStyle.setFont(imputFont);
                            celdaImputacion = LANGUAGE_FILE.getString("lCompensationDays");
                            fechaDia.setCellValue(celdaImputacion);
                            fechaDia.setCellStyle(dayCellStyle);
                            break;
                        case REGULATORY_PERMITS:
                            dayCellStyle = workbook.createCellStyle();
                            imputFont = workbook.createFont();
                            imputFont.setColor(IndexedColors.YELLOW.getIndex());
                            dayCellStyle.setFont(imputFont);
                            celdaImputacion = LANGUAGE_FILE.getString("lRegulatoryPermits");
                            fechaDia.setCellValue(celdaImputacion);
                            fechaDia.setCellStyle(dayCellStyle);
                            break;
                        case DISEASE:
                            dayCellStyle = workbook.createCellStyle();
                            imputFont = workbook.createFont();
                            imputFont.setColor(IndexedColors.ROSE.getIndex());
                            dayCellStyle.setFont(imputFont);
                            celdaImputacion = LANGUAGE_FILE.getString("lDisease");
                            fechaDia.setCellValue(celdaImputacion);
                            fechaDia.setCellStyle(dayCellStyle);
                            break;
                        case HOLIDAYS:
                            dayCellStyle = workbook.createCellStyle();
                            imputFont = workbook.createFont();
                            imputFont.setColor(IndexedColors.LIGHT_BLUE.getIndex());
                            dayCellStyle.setFont(imputFont);
                            celdaImputacion = LANGUAGE_FILE.getString("tVacations");
                            fechaDia.setCellValue(celdaImputacion);
                            fechaDia.setCellStyle(dayCellStyle);
                            break;

                        default:
                            dayCellStyle = workbook.createCellStyle();
                            dayCellStyle.setFillPattern(FillPatternType.NO_FILL);
                            celdaImputacion = "";
                            fechaDia.setCellValue(celdaImputacion);
                            fechaDia.setCellStyle(dayCellStyle);
                            break;
                    }
                }
            }
        }
    }

    private String calculateHyM(Integer tiempo) {
        int h;
        int m;
        String horas;
        String minutos;
        h = tiempo / 3600;
        m = (tiempo % 3600) / 60;
        if (h < 10) horas = "0" + h;
        else horas = Integer.toString(h);
        if (m < 10) minutos = "0" + m;
        else minutos = Integer.toString(m);

        return horas + ":" + minutos;
    }
}

