package es.futurespace.intranet.excel;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.RtEstadosRentabilidad;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;


@Component
public class EmpleadosPorManagerExcelView extends AbstractXlsxView {


    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook,
                                      HttpServletRequest httpServletRequest,
                                      HttpServletResponse httpServletResponse) throws Exception {

        Sheet sheet = workbook.createSheet("Consulta de empleados por Manager" );

        List<EmEmpleados> empleadosList = (List<EmEmpleados>) map.get("Empleados");

        if(empleadosList.isEmpty()){
            pintarExcelVacio(workbook,workbook.createSheet());
        }
        else{
            setExcelHeader(sheet, workbook);
            setExcelRowsPro(sheet, empleadosList, workbook );
        }

    }

    public void setExcelHeader(Sheet excelSheet, Workbook workbook) {

        CellStyle style = workbook.createCellStyle();
        Font fontValido = workbook.createFont();
        fontValido.setFontName(HSSFFont.FONT_ARIAL);
        fontValido.setFontHeightInPoints((short)10);
        fontValido.setBold(true);
        style.setFont(fontValido);

        workbook.setSheetName(0,"Empleados Con Manager");
        Row excelHeader = excelSheet.createRow(0);

        excelHeader.createCell(0).setCellValue("Manager");
        excelHeader.createCell(1).setCellValue("Codigo Empleado");
        excelHeader.createCell(2).setCellValue("Nombre");
        excelHeader.createCell(3).setCellValue("Primer Apellido");
        excelHeader.createCell(4).setCellValue("Segundo Apellido");
        excelHeader.createCell(5).setCellValue("Email");

        for(int j = 0; j<=9; j++)
            excelHeader.getCell(j).setCellStyle(style);
    }

    public void setExcelRowsPro(Sheet excelSheet,List<EmEmpleados> listaEmpleados, Workbook workbook) {

        int fila = 0;

        // Colores Excel
        CellStyle styleValido = workbook.createCellStyle();
        CellStyle styleNoValido = workbook.createCellStyle();
        CellStyle styleRegular = workbook.createCellStyle();
        CellStyle styleVacio = workbook.createCellStyle();


        Font fontVacio = workbook.createFont();
        fontVacio.setColor(IndexedColors.GREY_25_PERCENT.getIndex());

        styleVacio.setFillPattern(PatternFormatting.SOLID_FOREGROUND); /*para que el color de fondo sea solido */
        styleVacio.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());

        Font fontValido = workbook.createFont();
        fontValido.setColor(IndexedColors.LIGHT_GREEN.getIndex());

        styleValido.setFillPattern(PatternFormatting.SOLID_FOREGROUND); /*para que el color de fondo sea solido */
        styleValido.setFillForegroundColor(IndexedColors.BRIGHT_GREEN.getIndex());

        Font fontNoValido = workbook.createFont();
        fontNoValido.setColor(IndexedColors.RED.getIndex());

        styleNoValido.setFillPattern(PatternFormatting.SOLID_FOREGROUND); /*para que el color de fondo sea solido */
        styleNoValido.setFillForegroundColor(IndexedColors.RED.getIndex());

        Font fontRegular = workbook.createFont();
        fontRegular.setColor(IndexedColors.YELLOW.getIndex());

        styleRegular.setFillPattern(PatternFormatting.SOLID_FOREGROUND); /*para que el color de fondo sea solido */
        styleRegular.setFillForegroundColor(IndexedColors.YELLOW.getIndex());


        for(EmEmpleados em : listaEmpleados){
            Row excelRow = excelSheet.createRow(fila + 1);

            excelRow.createCell(0).setCellValue(em.getIdCiaManager()); /* idCiaManager*/
            excelRow.createCell(1).setCellValue(em.getIdCiaEmpleado()); /* Codigo Empleado */
            excelRow.createCell(2).setCellValue(em.getNombre()); /* Nombre*/
            excelRow.createCell(3).setCellValue(em.getPrimerApellido()); /* Nombre*/
            excelRow.createCell(4).setCellValue(em.getSegundoApellido()); /* Nombre*/
            excelRow.createCell(5).setCellValue(em.getEmail()); /* Email */

            fila++;
        }

    }

    private void pintarExcelVacio(Workbook workbook,Sheet hojaExcel) {
        workbook.setSheetName(0, "Consulta vacia");
        Row filaH = hojaExcel.createRow(0);
        filaH.createCell(0).setCellValue("El manager no tiene empleados a su cargo ");
    }

}
