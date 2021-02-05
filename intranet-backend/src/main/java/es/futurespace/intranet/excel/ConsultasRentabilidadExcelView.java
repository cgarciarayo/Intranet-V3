package es.futurespace.intranet.excel;

import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

@Component
public class ConsultasRentabilidadExcelView extends AbstractXlsxView {

    private boolean borrarRentabilidadMinimaObjetivo = false;


    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {

        Sheet sheet = workbook.createSheet("Consulta Con Rentabilidad" );

        List<RtEstadosRentabilidad> listaRentabilidad = (List<RtEstadosRentabilidad>) map.get("proyectos");

        if(listaRentabilidad.isEmpty()){
            pintarExcelVacio(workbook,workbook.createSheet());
        }
        else{
            setExcelHeader(sheet, workbook);
            setExcelRowsPro(sheet, listaRentabilidad, workbook );
        }

        if(borrarRentabilidadMinimaObjetivo){
            deleteColumn(sheet,7);
        }

    }

    public void setExcelHeader(Sheet excelSheet, Workbook workbook) {

        CellStyle style = workbook.createCellStyle();
        Font fontValido = workbook.createFont();
        fontValido.setFontName(HSSFFont.FONT_ARIAL);
        fontValido.setFontHeightInPoints((short)10);
        fontValido.setBold(true);
        style.setFont(fontValido);

        workbook.setSheetName(0,"Con rentabilidad");
        Row excelHeader = excelSheet.createRow(0);

        excelHeader.createCell(0).setCellValue("Código");
        excelHeader.createCell(1).setCellValue("Nombre");
        excelHeader.createCell(2).setCellValue("Fecha Inicio");
        excelHeader.createCell(3).setCellValue("Fecha Fin");
        excelHeader.createCell(4).setCellValue("Código Padre");
        excelHeader.createCell(5).setCellValue("Cliente");
        excelHeader.createCell(6).setCellValue("Valor Oferta (Euros)");
        excelHeader.createCell(7).setCellValue("Rentabilidad mínima objetiva (%)");
        excelHeader.createCell(8).setCellValue("Rentabilidad Inicial (%)");
        excelHeader.createCell(9).setCellValue("Rentabilidad Actual-Final (%)");

        for(int j = 0; j<=9; j++)
            excelHeader.getCell(j).setCellStyle(style);
    }

    public void setExcelRowsPro(Sheet excelSheet,List<RtEstadosRentabilidad> listaEstados, Workbook workbook) {

        int fila = 0;
        borrarRentabilidadMinimaObjetivo = true;// Inicializamos a true, ya que si de la lista obtiene alguna rentabilidad minima objetivo no borrara la columna

        // Colores Excel
        CellStyle styleValido = workbook.createCellStyle();
        CellStyle styleNoValido = workbook.createCellStyle();
        CellStyle styleRegular = workbook.createCellStyle();
        CellStyle styleVacio = workbook.createCellStyle();


        Font fontVacio = workbook.createFont();
        fontVacio.setColor(IndexedColors.GREY_25_PERCENT.getIndex());

        styleVacio.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); /*para que el color de fondo sea solido */
        styleVacio.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());

        Font fontValido = workbook.createFont();
        fontValido.setColor(IndexedColors.LIGHT_GREEN.getIndex());

        styleValido.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); /*para que el color de fondo sea solido */
        styleValido.setFillForegroundColor(IndexedColors.BRIGHT_GREEN.getIndex());

        Font fontNoValido = workbook.createFont();
        fontNoValido.setColor(IndexedColors.RED.getIndex());

        styleNoValido.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); /*para que el color de fondo sea solido */
        styleNoValido.setFillForegroundColor(IndexedColors.RED.getIndex());

        Font fontRegular = workbook.createFont();
        fontRegular.setColor(IndexedColors.YELLOW.getIndex());

        styleRegular.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); /*para que el color de fondo sea solido */
        styleRegular.setFillForegroundColor(IndexedColors.YELLOW.getIndex());


        for(RtEstadosRentabilidad rent : listaEstados){
            Row excelRow = excelSheet.createRow(fila + 1);

            excelRow.createCell(0).setCellValue(rent.getIdProyecto()); /* Codigo Proyecto */
            excelRow.createCell(1).setCellValue(rent.getProyecto().getNombre()); /* Nombre Proyecto */
            excelRow.createCell(2).setCellValue(rent.getProyecto().getFechaInicio().toString()); /* Fecha Inicio*/
            excelRow.createCell(3).setCellValue(rent.getProyecto().getFechaFin().toString()); /* Fecha Fin */

            if(rent.getProyecto().getIdProyectoPadre().getIdProyecto()!= null){
                excelRow.createCell(4).setCellValue(rent.getProyecto().getIdProyectoPadre().getIdProyecto()); /* Proyecto padre */
            }
            if(rent.getProyecto().getCliente().getNombre()!= null){
                excelRow.createCell(5).setCellValue(rent.getProyecto().getCliente().getNombre()); /* Cliente */
            }
            if(rent.getValorOferta()!= null){
                excelRow.createCell(6).setCellValue(rent.getValorOferta().toString()); /* Valor Oferta */
            }
            if(rent.getRentabilidadMinimaObjetivo()!= null){ // La rentabilidad Minima Objetivo no es visible por la vista de  RT
                excelRow.createCell(7).setCellValue(rent.getRentabilidadMinimaObjetivo().toString()); /* Mínima objetiva */
                borrarRentabilidadMinimaObjetivo = false; // Si no entra aqui borra la columna al completo
            }
            if(rent.getRentabilidadInicial()!= null){
                excelRow.createCell(8).setCellValue(rent.getRentabilidadInicial().toString()); /* Inicial */
            }
            if(rent.getRentabilidadActualFinal()!= null){
                if(rent.getRentabilidadActualFinal().intValue()>=(rent.getRentabilidadInicial().intValue() - (rent.getRentabilidadInicial().intValue()*0.1))){
                    excelRow.createCell(9).setCellValue(rent.getRentabilidadActualFinal().toString()); /* Actual-Final */

                    excelRow.getCell(9).setCellStyle(styleValido);
                }
                else if((rent.getRentabilidadActualFinal().intValue()<=(rent.getRentabilidadInicial().intValue() - (rent.getRentabilidadInicial().intValue()*0.2)))){
                    excelRow.createCell(9).setCellValue(rent.getRentabilidadActualFinal().toString()); /* Actual-Final */

                    excelRow.getCell(9).setCellStyle(styleNoValido);
                }
                else if((rent.getRentabilidadActualFinal().intValue()<(rent.getRentabilidadInicial().intValue() - (rent.getRentabilidadInicial().intValue()*0.1)))){
                    excelRow.createCell(9).setCellValue(rent.getRentabilidadActualFinal().toString()); /* Actual-Final */

                    excelRow.getCell(9).setCellStyle(styleRegular);
                }
            }
            if(rent.getRentabilidadActualFinal()==null){
                excelRow.createCell(9).setCellValue("-"); /* Actual-Final */
                excelRow.getCell(9).setCellStyle(styleVacio);
            }

            fila++;
        }

    }

    private void pintarExcelVacio(Workbook workbook, Sheet hojaExcel) {
        workbook.setSheetName(0, "Consulta vacia");
        Row filaH = hojaExcel.createRow(0);
        filaH.createCell(0).setCellValue("No existen proyectos para la consulta seleccionada");
    }


    private static void deleteColumn( Sheet sheet, int columnToDelete ){
        int maxColumn = 0;
        for ( int r=0; r < sheet.getLastRowNum()+1; r++ ){
            Row row = sheet.getRow( r );

            // if no row exists here; then nothing to do; next!
            if ( row == null )
                continue;

            // if the row doesn't have this many columns then we are good; next!
            int lastColumn = row.getLastCellNum();
            if ( lastColumn > maxColumn )
                maxColumn = lastColumn;

            if ( lastColumn < columnToDelete )
                continue;

            for ( int x=columnToDelete+1; x < lastColumn + 1; x++ ){
                Cell oldCell    = row.getCell(x-1);
                if ( oldCell != null )
                    row.removeCell( oldCell );

                Cell nextCell   = row.getCell( x );
                if ( nextCell != null ){
                    Cell newCell    = row.createCell( x-1, nextCell.getCellType() );
                    cloneCell(newCell, nextCell);
                }
            }
        }


        // Adjust the column widths
        for ( int c=0; c < maxColumn; c++ ){
            sheet.setColumnWidth( c, sheet.getColumnWidth(c+1) );
        }
    }


    private static void cloneCell( Cell cNew, Cell cOld ){
        cNew.setCellComment( cOld.getCellComment() );
        cNew.setCellStyle( cOld.getCellStyle() );

        switch ( cNew.getCellType() ){
            case BOOLEAN:{
                cNew.setCellValue( cOld.getBooleanCellValue() );
                break;
            }
            case NUMERIC:{
                cNew.setCellValue( cOld.getNumericCellValue() );
                break;
            }
            case STRING:{
                cNew.setCellValue( cOld.getStringCellValue() );
                break;
            }
            case ERROR:{
                cNew.setCellValue( cOld.getErrorCellValue() );
                break;
            }
            case FORMULA:{
                cNew.setCellFormula( cOld.getCellFormula() );
                break;
            }
        }

    }


}
