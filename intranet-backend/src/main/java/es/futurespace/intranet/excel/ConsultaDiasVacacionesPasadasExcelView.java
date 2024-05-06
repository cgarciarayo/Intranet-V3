package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.vacaciones.VacacionesPasadasDTO;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class ConsultaDiasVacacionesPasadasExcelView extends AbstractXlsxView {

    private int iRow;
    private int iHeader;
    private Sheet sheet;
    private Row headerRow;
    private String[] cEmpleado;

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        // Cabecera
        cEmpleado = new String[]{LANGUAGE_FILE.getString("lCodeEmployee"), LANGUAGE_FILE.getString("lEmployee"), LANGUAGE_FILE.getString("lManager"), LANGUAGE_FILE.getString("lHolidayDaysPreviousYear"), LANGUAGE_FILE.getString("lHolidayDaysCurrentYear")};
        String noHolidays = LANGUAGE_FILE.getString("lNoDataInDatesRangeAndOrConsultParameters");
        // Vista de datos
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<VacacionesPasadasDTO> listaSolicitudes = (List<VacacionesPasadasDTO>) mapAuxiliar.get("contenido");

        if (listaSolicitudes.isEmpty()) {
            headerRow = sheet.createRow(0);
            Cell cell = headerRow.createCell(0);
            cell.setCellValue(noHolidays);
        } else {
            sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaVacaciones"));
            crearCabeceras(sheet, headerCellStyle);

            for (VacacionesPasadasDTO par : listaSolicitudes) {
                iHeader = 5;
                iRow++;
                Row empleadoRow = sheet.createRow(iRow);
                empleadoRow.createCell(0).setCellValue(par.getIdCiaEmpleado());
                empleadoRow.createCell(1).setCellValue(par.getEmpleado());
                empleadoRow.createCell(2).setCellValue((par.getManager() == null) ? "" : par.getManager());
                empleadoRow.createCell(3).setCellValue((par.getDiasVacacionesPasado() == null) ? -1 : par.getDiasVacacionesPasado());
                empleadoRow.createCell(4).setCellValue((par.getDiasVacacionesPasado() == null) ? -1 : par.getDiasVacacionesPresente());
            }
        }
    }

    private void crearCabeceras(Sheet sheet, CellStyle headerCellStyle) {
        iRow = 0;
        iHeader = 0;
        // Filas de la cabecera
        headerRow = sheet.createRow(iRow);

        // Código empleado
        Cell cellId = headerRow.createCell(iHeader);
        cellId.setCellValue(cEmpleado[0]);
        cellId.setCellStyle(headerCellStyle);
        iHeader++;

        // Empleado
        Cell cellN = headerRow.createCell(iHeader);
        cellN.setCellValue(cEmpleado[1]);
        cellN.setCellStyle(headerCellStyle);
        iHeader++;

        // Manager
        Cell cellMan = headerRow.createCell(iHeader);
        cellMan.setCellValue(cEmpleado[2]);
        cellMan.setCellStyle(headerCellStyle);
        iHeader++;

        // Dias vacaciones año anterior
        Cell cellT = headerRow.createCell(iHeader);
        cellT.setCellValue(cEmpleado[3]);
        cellT.setCellStyle(headerCellStyle);
        iHeader++;

        //Dias vacaciones año en curso
        Cell cellV = headerRow.createCell(iHeader);
        cellV.setCellValue(cEmpleado[4]);
        cellV.setCellStyle(headerCellStyle);
    }

}



