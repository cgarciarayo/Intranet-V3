package es.futurespace.intranet.excel;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsView;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
@Component
public class EmpleadosPorManagerExcelView {


    public static ByteArrayInputStream buildExcelDocument(List<EmEmpleados> empleados) throws IOException{
        String[] columns={"Manager","Codigo Empleado","Nombre","Primer Apellido", "Segundo Apellido","Email" };
                try(
                        Workbook workbook = new HSSFWorkbook() ;
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                ){
                    CreationHelper createHelper = workbook.getCreationHelper();

                    Sheet sheet = workbook.createSheet("Empleados de manager");

                    Font headerFont = workbook.createFont();
                    headerFont.setBold(true);
                    headerFont.setColor(IndexedColors.BLUE.getIndex());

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
                    for (EmEmpleados e : empleados) {
                        Row row = sheet.createRow(rowIdx++);

                        row.createCell(0).setCellValue(e.getIdCiaManager());
                        row.createCell(1).setCellValue(e.getNombre());
                        row.createCell(2).setCellValue(e.getPrimerApellido());
                        row.createCell(3).setCellValue(e.getSegundoApellido());
                        row.createCell(4).setCellValue(e.getEmail());

                    }

                    workbook.write(out);
                    workbook.close();
                    return new ByteArrayInputStream(out.toByteArray());
                }
            }
        }
