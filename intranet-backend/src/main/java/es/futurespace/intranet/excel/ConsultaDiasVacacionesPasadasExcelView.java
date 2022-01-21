package es.futurespace.intranet.excel;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

@Component
public class ConsultaDiasVacacionesPasadasExcelView extends AbstractXlsxView {

    private int iRow;
    private int iHeader;
    private Sheet sheet;
    private Row headerRow;
    private String [] cEmpleado;

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        // Cabecera
        cEmpleado = new String[]{"Codigo Empleado", "Nombre", "Apellidos", "Manager", "Dias Vacaciones Año Pasado", "Dias Vacaciones Año en Curso"};
        String noHolidays = "No existen registros para la consulta llevada a cabo";
        // Vista de datos
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLUE.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<EmEmpleados> listaSolicitudes = (List<EmEmpleados>) mapAuxiliar.get("contenido");

        if(listaSolicitudes.isEmpty()){
            headerRow = sheet.createRow(0);
            Cell cell = headerRow.createCell(0);
            cell.setCellValue(noHolidays);
        } else {
            sheet = workbook.createSheet("Consulta de vacaciones");
            crearCabeceras(sheet, headerCellStyle);

            for(EmEmpleados par : listaSolicitudes){
                iHeader = 5;
                iRow++;
                Row empleadoRow = sheet.createRow(iRow);
                empleadoRow.createCell(0).setCellValue(par.getIdCiaEmpleado());
                empleadoRow.createCell(1).setCellValue(par.getNombre());
                empleadoRow.createCell(2).setCellValue(par.getPrimerApellido() + " " + par.getSegundoApellido());
                empleadoRow.createCell(3).setCellValue((par.getManager() == null) ? "" : par.getManager().getNombre() + " " + par.getManager().getPrimerApellido() + " " + par.getManager().getSegundoApellido());
                empleadoRow.createCell(4).setCellValue((par.getDiasVacacionesPasado()== null) ? -1 : par.getDiasVacacionesPasado());
                empleadoRow.createCell(5).setCellValue((par.getDiasVacacionesPasado()== null) ? -1 : par.getDiasVacacionesPresente());
            }
        }
    }

    private void crearCabeceras(Sheet sheet, CellStyle headerCellStyle){
        iRow = 0;
        iHeader = 0;
        // Filas de la cabecera
        headerRow = sheet.createRow(iRow);

        // Código empleado
        Cell cellId = headerRow.createCell(iHeader);
        cellId.setCellValue(cEmpleado[0]);
        cellId.setCellStyle(headerCellStyle);
        iHeader++;

        // Nombre
        Cell cellN = headerRow.createCell(iHeader);
        cellN.setCellValue(cEmpleado[1]);
        cellN.setCellStyle(headerCellStyle);
        iHeader++;

        // Apellidos
        Cell cellA = headerRow.createCell(iHeader);
        cellA.setCellValue(cEmpleado[2]);
        cellA.setCellStyle(headerCellStyle);
        iHeader++;

        // Manager
        Cell cellMan = headerRow.createCell(iHeader);
        cellMan.setCellValue(cEmpleado[3]);
        cellMan.setCellStyle(headerCellStyle);
        iHeader++;

        // Dias vacaciones año anterior
        Cell cellT = headerRow.createCell(iHeader);
        cellT.setCellValue(cEmpleado[4]);
        cellT.setCellStyle(headerCellStyle);
        iHeader++;

        //Dias vacaciones año en curso
        Cell cellV = headerRow.createCell(iHeader);
        cellV.setCellValue(cEmpleado[5]);
        cellV.setCellStyle(headerCellStyle);
    }

}



