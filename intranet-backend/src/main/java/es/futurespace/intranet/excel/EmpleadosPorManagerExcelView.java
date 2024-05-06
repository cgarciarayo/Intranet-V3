package es.futurespace.intranet.excel;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class EmpleadosPorManagerExcelView extends AbstractXlsxView {

    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {
        String[] columns = {LANGUAGE_FILE.getString("hManager"), LANGUAGE_FILE.getString("lCodeEmployee"),
                LANGUAGE_FILE.getString("lName"), LANGUAGE_FILE.getString("lSurname"),
                LANGUAGE_FILE.getString("lSecondSurname"), LANGUAGE_FILE.getString("lEmail")};

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("lEmployeesManager"));
        List<EmEmpleados> listaEmpleados = (List<EmEmpleados>) map.get("empleados");
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLACK.getIndex());

        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        // Row for Header
        Row headerRow = sheet.createRow(0);

        // Header
        for (int col = 0; col < columns.length; col++) {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(columns[col]);
            cell.setCellStyle(headerCellStyle);
        }

        int rowIdx = 1;
        for (EmEmpleados e : listaEmpleados) {
            Row row = sheet.createRow(rowIdx++);

            row.createCell(0).setCellValue(e.getManager().getNombre()+" "+e.getManager().getPrimerApellido() +" "+e.getManager().getSegundoApellido());
            row.createCell(1).setCellValue(e.getIdCiaEmpleado());
            row.createCell(2).setCellValue(e.getNombre());
            row.createCell(3).setCellValue(e.getPrimerApellido());
            row.createCell(4).setCellValue(e.getSegundoApellido());
            row.createCell(5).setCellValue(e.getEmail());

        }
    }
}