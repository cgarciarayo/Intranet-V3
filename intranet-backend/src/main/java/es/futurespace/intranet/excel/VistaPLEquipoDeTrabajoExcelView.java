package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.mantenimiento.PLEquipoDeTrabajoDTO;
import es.futurespace.intranet.utils.constants.Constants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class VistaPLEquipoDeTrabajoExcelView extends AbstractXlsxView {
    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest request, HttpServletResponse response) throws Exception {

        //Cabecera
        String[] cTotal = {LANGUAGE_FILE.getString("hEmployeeCode"), LANGUAGE_FILE.getString("hEmployeeName"),LANGUAGE_FILE.getString("hProjectCode"), LANGUAGE_FILE.getString("hProjectName"), LANGUAGE_FILE.getString("lDedicacionEquipo"),LANGUAGE_FILE.getString("lFechaInicioEquipo"), LANGUAGE_FILE.getString("lFechaFinEquipo")};

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tTeamWorkExport"));

        // Vista de datos
        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<PLEquipoDeTrabajoDTO> listaEquipoTrabajo = (List<PLEquipoDeTrabajoDTO>) mapAuxiliar.get("contenido");

        // Row for Header
        Row headerRow = sheet.createRow(0);

        // Header
        for (int col = 0; col < cTotal.length; col++) {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(cTotal[col]);
            cell.setCellStyle(headerCellStyle);
        }

        int rowIdx = 1;
        for (PLEquipoDeTrabajoDTO p : listaEquipoTrabajo) {
            Row row = sheet.createRow(rowIdx++);

            row.createCell(0).setCellValue(p.getIdCiaEmpleado());
            row.createCell(1).setCellValue(p.getNombreEmpleado());
            row.createCell(2).setCellValue(p.getIdProyecto());
            row.createCell(3).setCellValue(p.getNombreProyecto());
            row.createCell(4).setCellValue(p.getDedicacion());
            row.createCell(5).setCellValue(formatter.format(p.getFechaInicio()));
            row.createCell(6).setCellValue(formatter.format(p.getFechaInicio()));
        }
    }
}