package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.utils.constants.Constants;
import org.apache.poi.ss.usermodel.*;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class DesgloseMensualExcelView extends AbstractXlsView {

    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        // Cabeceras
        String[] cTotal = {LANGUAGE_FILE.getString("lStartDate"), LANGUAGE_FILE.getString("lEndDate")};
        String[] cMes = {LANGUAGE_FILE.getString("lCode"), LANGUAGE_FILE.getString("hFullName")};

        // Vista de datos
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);

        List<AcFichajesHorasTotalesDTO> listaHorasTotales = (List<AcFichajesHorasTotalesDTO>) mapAuxiliar.get("contenido");

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("mensual"));
        int iRow = 0;
        // Fecha Inicio
        Row headerRow = sheet.createRow(iRow);

        Cell cellFi = headerRow.createCell(0);
        cellFi.setCellValue(cTotal[0]);
        cellFi.setCellStyle(headerCellStyle);
        headerRow.createCell(1).setCellValue(formatter.format(listaHorasTotales.get(0).getFechaInicio()));

        //Fecha fin
        iRow++;
        headerRow = sheet.createRow(iRow);

        Cell cellFf = headerRow.createCell(0);
        cellFf.setCellValue(cTotal[1]);
        cellFf.setCellStyle(headerCellStyle);
        headerRow.createCell(1).setCellValue(formatter.format(listaHorasTotales.get(0).getFechaFin()));

        iRow++;
        iRow++;
        Row row = sheet.createRow(iRow);
        iRow++;

        // Cabecera codigo y nombre
        for (int col = 0; col < cMes.length; col++) {
            Cell cellM = row.createCell(col);
            cellM.setCellValue(cMes[col]);
            cellM.setCellStyle(headerCellStyle);
        }

        int i = 2;
        // Cabecera meses
        for (Pair<String, Integer> mesHoras : listaHorasTotales.get(0).getTiempoMes()) {
            Cell cellM = row.createCell(i);
            cellM.setCellValue(mesHoras.getFirst());
            cellM.setCellStyle(headerCellStyle);
            i++;
        }
        // Contenido horas mes
        for (AcFichajesHorasTotalesDTO horasTotalesEmpleado : listaHorasTotales) {
            row = sheet.createRow(iRow);
            iRow++;
            row.createCell(0).setCellValue(horasTotalesEmpleado.getIdCiaEmpleado());
            row.createCell(1).setCellValue(horasTotalesEmpleado.getNombreCompleto());
            i = 2;
            for (Pair<String, Integer> horasMes : horasTotalesEmpleado.getTiempoMes()) {
                row.createCell(i).setCellValue(calculateHyM(horasMes.getSecond()));
                i++;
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
