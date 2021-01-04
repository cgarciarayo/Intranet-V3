package es.futurespace.intranet.excel;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsView;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
public class EmpleadosPorManagerExcelView extends AbstractXlsView{

    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {
        String[] columns={"Manager","Codigo Empleado","Nombre","Primer Apellido", "Segundo Apellido","Email" };


                    Sheet sheet = workbook.createSheet("Empleados de manager");
                    List<EmEmpleados> listaEmpleados = (List<EmEmpleados>) map.get("empleados");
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
                    for (EmEmpleados e : listaEmpleados) {
                        Row row = sheet.createRow(rowIdx++);

                        row.createCell(0).setCellValue(e.getIdCiaManager());
                        row.createCell(1).setCellValue(e.getIdCiaEmpleado());
                        row.createCell(2).setCellValue(e.getNombre());
                        row.createCell(3).setCellValue(e.getPrimerApellido());
                        row.createCell(4).setCellValue(e.getSegundoApellido());
                        row.createCell(5).setCellValue(e.getEmail());

                    }

                    //workbook.close();

                }
            }

