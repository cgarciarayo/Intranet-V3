package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDiasDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesMesesDTO;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

@Component
public class ConsultaHorasTotalesExcelView extends AbstractXlsView {

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {
        // Cabeceras
        String [] cTotal = {"Codigo Empleado", "Nombre y apellidos", "Fecha inicio", "Fecha fin", "Horas totales"};
        String [] cMes = {"Mes", "Horas"};
        String [] cDia = {"Día","Estado", "Horas", "Id imputación de actividad"};

        // Vista de datos
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLUE.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        //TODO cambiar el color según la imputación
        CellStyle dayCellStyle = workbook.createCellStyle();
        dayCellStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
        dayCellStyle.setFillBackgroundColor(IndexedColors.GREEN.getIndex());

        List<AcFichajesHorasTotalesDTO> listaHorasTotales = (List<AcFichajesHorasTotalesDTO>) mapAuxiliar.get("contenido");

        for(AcFichajesHorasTotalesDTO a : listaHorasTotales){
            Sheet sheet = workbook.createSheet("Empleado - " + a.getIdCiaEmpleado());
            int iRow = 0;
            // Fila para cabecera
            Row headerRow = sheet.createRow(iRow);
            iRow++;

            // Código empleado
            Cell cellId = headerRow.createCell(0);
            cellId.setCellValue(cTotal[0]);
            cellId.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(a.getIdCiaEmpleado());

            // Nombre y apellidos
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellN = headerRow.createCell(0);
            cellN.setCellValue(cTotal[1]);
            cellN.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(a.getNombreCompleto());

            // Fecha inicio
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellFi = headerRow.createCell(0);
            cellFi.setCellValue(cTotal[2]);
            cellFi.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(a.getFechaInicio().toString());

            //Fecha fin
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellFf = headerRow.createCell(0);
            cellFf.setCellValue(cTotal[3]);
            cellFf.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(a.getFechaFin().toString());

            // Horas totales
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellHt = headerRow.createCell(0);
            cellHt.setCellValue(cTotal[4]);
            cellHt.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(calculateHyM(a.getTiempoTotal()));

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
            for(AcFichajesHorasTotalesMesesDTO am : a.getTiempoMes()){
                row = sheet.createRow(iRow);
                iRow++;
                row.createCell(0).setCellValue(am.getMes());
                row.createCell(1).setCellValue(calculateHyM(am.getHoras()));
            }

            iRow++;
            row = sheet.createRow(iRow);
            iRow++;
            // Cabecera horas dia
            for (int col = 0; col < cMes.length; col++) {
                Cell cellD = row.createCell(col);
                cellD.setCellValue(cDia[col]);
                cellD.setCellStyle(headerCellStyle);
            }
            // Contenido horas dia
            for(AcFichajesHorasTotalesDiasDTO ad : a.getTiempoDia()){
                row = sheet.createRow(iRow);
                iRow++;
                row.setRowStyle(dayCellStyle);
                row.createCell(0).setCellValue(formatter.format(ad.getFechaJornada()));
                row.createCell(1).setCellValue(ad.getEstado());
                row.createCell(2).setCellValue(calculateHyM(ad.getTiempoTotal()));
                row.createCell(3).setCellValue(calculateHyM(ad.getIdImputacion()));
            }
        }
    }

    private String calculateHyM(Integer tiempo){
        int h, m;
        String horas, minutos;
        h = tiempo/3600;
        m = (tiempo%3600)/60;
        if(h < 10) horas = "0" + h;
        else horas = Integer.toString(h);
        if(m < 10) minutos = "0" + m;
        else minutos = Integer.toString(m);

        return horas + ":" + minutos;
    }
}

