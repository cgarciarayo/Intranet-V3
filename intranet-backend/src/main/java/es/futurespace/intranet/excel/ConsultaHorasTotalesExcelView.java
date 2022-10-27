package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import org.springframework.data.util.Pair;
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


    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        // Cabeceras
        String[] cTotal = {LANGUAGE_FILE.getString("lCodeEmployee"), LANGUAGE_FILE.getString("hFullName"), LANGUAGE_FILE.getString("lStartDate"), LANGUAGE_FILE.getString("lEndDate"), LANGUAGE_FILE.getString("lTotalHours")};
        String[] cMes = {LANGUAGE_FILE.getString("lMonth"), LANGUAGE_FILE.getString("lHours")};
        String[] cDia = {LANGUAGE_FILE.getString("lDay"), LANGUAGE_FILE.getString("lState"), LANGUAGE_FILE.getString("lHours")};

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
            if (horasTotalesEmpleado.getTiempoDia() != null) {
                // Cabecera horas dia
                for (int col = 0; col < cDia.length; col++) {
                    Cell cellD = row.createCell(col);
                    cellD.setCellValue(cDia[col]);
                    cellD.setCellStyle(headerCellStyle);
                }
                // Contenido horas dia
                for (AcFichajesHorasTotales horasDia : horasTotalesEmpleado.getTiempoDia()) {
                    row = sheet.createRow(iRow);
                    iRow++;
                    row.createCell(0).setCellValue(formatter.format(horasDia.getFechaJornada()));
                    row.createCell(1).setCellValue(horasDia.getEstado());
                    row.createCell(2).setCellValue(calculateHyM(horasDia.getTiempoTotal()));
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

