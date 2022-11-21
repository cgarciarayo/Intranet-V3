package es.futurespace.intranet.excel;

import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class ConsultasRentabilidadIngresosExcelView extends AbstractXlsxView {

    private static final Logger log = LogManager.getLogger(ConsultasRentabilidadIngresosExcelView.class);

    @Autowired
    private EjecucionesRepository ejecucionesRepository;

    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {


//        log.info("Excel Distribucion Mensual de Ingresos");
//
//        Sheet sheet = workbook.createSheet("Distribución Mensual de ingresos" );
//
//        List<RtEjecuciones>listaRentabilidadEjecucion = (List<RtEjecuciones>) map.get("rentabilidad");
//
//        List<RtEjecuciones> lista = listaRentabilidadEjecucion ;
//
//        List<Date> listaMesesAux = lista.stream().map(x -> x.getMes()).distinct().collect(Collectors.toList());
//        Collections.sort(listaMesesAux);
//
//        if(listaRentabilidadEjecucion.isEmpty()){
//            pintarExcelVacio(workbook,workbook.createSheet());
//        }
//        else{
//            setExcelHeader(sheet,workbook, listaMesesAux);
//            setExcelRows(sheet,workbook, listaRentabilidadEjecucion);
//        }

    }

    //Metodo para crear las cabeceras del Excel

    private void setExcelHeader(Sheet sheet, Workbook workbook, List<Date> listaMeses) throws ParseException {

        CellStyle style = workbook.createCellStyle();
        Font fontValido = workbook.createFont();
        fontValido.setFontName(HSSFFont.FONT_ARIAL);
        fontValido.setFontHeightInPoints((short)10);
        fontValido.setBold(true);
        style.setFont(fontValido);

        Row excelHeader = sheet.createRow(0);
        excelHeader.createCell(0).setCellValue(LANGUAGE_FILE.getString("lNoDataInDatesRangeAndOrConsultParameters"));
        excelHeader.createCell(1).setCellValue(LANGUAGE_FILE.getString("lName"));
        excelHeader.createCell(2).setCellValue(LANGUAGE_FILE.getString("lEU"));
        excelHeader.createCell(3).setCellValue(LANGUAGE_FILE.getString("lDevelopmentType"));
        excelHeader.createCell(4).setCellValue(LANGUAGE_FILE.getString("lClient"));
        excelHeader.createCell(5).setCellValue(LANGUAGE_FILE.getString("lCalculation"));

        //Metodo para implementar las cabeceras dinamicas de los meses

        String inicio;
        List<String> arrayMeses = new ArrayList<String>();

        for(Date meses : listaMeses){
            inicio = ""+meses;
            Calendar inicioCal = new GregorianCalendar();
            inicioCal.setTime(new SimpleDateFormat("yyyy-MM-dd").parse(inicio));
            String mes = null;
            int anio = inicioCal.get(Calendar.YEAR);
            if(inicioCal.get(Calendar.MONTH) == 0){
                mes = LANGUAGE_FILE.getString("lMonthJanuary");
            }
            else if(inicioCal.get(Calendar.MONTH) == 1){
                mes = LANGUAGE_FILE.getString("lMonthFebruary");
            }
            else if(inicioCal.get(Calendar.MONTH) == 2){
                mes = LANGUAGE_FILE.getString("lMonthMarch");
            }
            else if(inicioCal.get(Calendar.MONTH) == 3){
                mes = LANGUAGE_FILE.getString("lMonthApril");
            }
            else if(inicioCal.get(Calendar.MONTH) == 4){
                mes = LANGUAGE_FILE.getString("lMonthMay");
            }
            else if(inicioCal.get(Calendar.MONTH) == 5){
                mes = LANGUAGE_FILE.getString("lMonthJune");
            }
            else if(inicioCal.get(Calendar.MONTH) == 6){
                mes = LANGUAGE_FILE.getString("lMonthJuly");
            }
            else if(inicioCal.get(Calendar.MONTH) == 7){
                mes = LANGUAGE_FILE.getString("lMonthAugust");
            }
            else if(inicioCal.get(Calendar.MONTH) == 8){
                mes = LANGUAGE_FILE.getString("lMonthSeptember");
            }
            else if(inicioCal.get(Calendar.MONTH) == 9){
                mes = LANGUAGE_FILE.getString("lMonthOctober");
            }
            else if(inicioCal.get(Calendar.MONTH) == 10){
                mes = LANGUAGE_FILE.getString("lMonthNovember");
            }
            else{
                mes = LANGUAGE_FILE.getString("lMonthDecember");
            }
            String fecha = mes+" - "+anio;
            arrayMeses.add(fecha);
        }
        for(int j = 0; j< arrayMeses.size(); j++)
            excelHeader.createCell(6 + j).setCellValue(arrayMeses.get(j));

        for(int j = 0; j< 6 + arrayMeses.size(); j++)
            excelHeader.getCell(j).setCellStyle(style);

    }
//
//    private void setExcelRows(Sheet sheet, Workbook workbook, List<RtEjecuciones> listaRentabilidadEjecucion) {
//
//        int fila=1;
//
//        int indice =0;
//
//        // Colores Excel
//
//        CellStyle styleVacio = workbook.createCellStyle();
//        Font fontVacio = workbook.createFont();
//        fontVacio.setColor(IndexedColors.GREY_25_PERCENT.getIndex());
//
//        styleVacio.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); /*para que el color de fondo sea solido */
//        styleVacio.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
//
//        List<RtEjecuciones> lista = listaRentabilidadEjecucion ;
//
//        List<Date> listaMeses = lista.stream().map(x -> x.getMes()).distinct().collect(Collectors.toList());
//        Collections.sort(listaMeses);
//
//        listaMeses = listaMeses.stream().distinct().collect(Collectors.toList());
//
//        List<Integer> listaIdProyectos = lista.stream().map(rtEjecuciones -> rtEjecuciones.getIdProyecto())
//                                                    .distinct().collect(Collectors.toList());
//
//        for(Integer idProyecto: listaIdProyectos){
//
//            indice = 0;
//
//            List<RtEjecuciones> datosProyecto = lista.stream().filter(datos -> datos.getIdProyecto()==idProyecto).collect(Collectors.toList());
//            Row excelRow = sheet.createRow(fila++);
//            Row filasIngresos = sheet.createRow(fila ++);
//            Row filaSeparacion = sheet.createRow(fila ++);
//            excelRow.createCell(0).setCellValue(idProyecto); //* Código Proyecto *//*
//
//            excelRow.createCell(1).setCellValue(datosProyecto.get(0).getProy.getNombre()); //* Descripción Proyecto *//*
//            //excelRow.createCell(2).setCellValue(datosProyecto.get(0).getProyecto().getUnidadEjecucion().getNombre()); //* Unidad de ejecución *//*
//            //excelRow.createCell(3).setCellValue(datosProyecto.get(0).getProyecto().getTipodesarrollo().getNombre()); //* Tipo de Desarrollo *//*
//            //excelRow.createCell(4).setCellValue(datosProyecto.get(0).getProyecto().getCliente().getNombre()); //* Cliente *//*
//            excelRow.createCell(5).setCellValue(" Grado de avance (%) "); //* Grado de avance *//*
//
//            filasIngresos.createCell(5).setCellValue(" Ingresos (€) "); //* Ingresos *//*
//
//            filaSeparacion.createCell(0).setCellValue(""); //* Separacion *//*
//
//
//            for(Date mes: listaMeses) {
//                //Estilos
//                CellStyle style = workbook.createCellStyle();
//                DataFormat format = workbook.createDataFormat();
//                style.setDataFormat(HSSFDataFormat.getBuiltinFormat("#,##0.00"));
//
//                RtEjecuciones rtEjecucionesTipo1 = datosProyecto.stream().filter(x -> x.getIdTipoCalculoRentabilidad() == RentabilidadEnum.GRADO_AVANCE.getIdTipoCal() &&
//                        x.getMes().equals(mes)).findFirst().orElse(null);
//
//                RtEjecuciones rtEjecucionesTipo2 = datosProyecto.stream().filter(x -> x.getIdTipoCalculoRentabilidad() == RentabilidadEnum.DISTRIBUCION_INGRESOS.getIdTipoCal() &&
//                        x.getMes().equals(mes)).findFirst().orElse(null);
//
//                if (rtEjecucionesTipo1 !=null) {
//                    Cell cell1= excelRow.createCell(6 + indice);
//                    cell1.setCellStyle(style);
//                    cell1.setCellValue(rtEjecucionesTipo1.getValor().doubleValue());
//                }else{
//                    excelRow.createCell(6 + indice).setCellValue("-");
//                    excelRow.getCell(6 + indice).setCellStyle(styleVacio);
//                }
//
//                if (rtEjecucionesTipo2 !=null) {
//                    Cell cell2= filasIngresos.createCell(6+ indice);
//                    cell2.setCellStyle(style);
//                    cell2.setCellValue(rtEjecucionesTipo2.getValor().doubleValue());
//                }else{
//                    filasIngresos.createCell(6 + indice).setCellValue("-");
//                    filasIngresos.getCell(6 + indice).setCellStyle(styleVacio);
//                }
//
//                indice ++;
//            }
//        }
//    }

    private void pintarExcelVacio(Workbook workbook, Sheet hojaExcel) {
//        workbook.setSheetName(0, "Consulta vacia"); TODO: Borrar esta línea, ya que la hoja Excel no hace falta cambie de nombre
        Row filaH = hojaExcel.createRow(0);
        filaH.createCell(0).setCellValue(LANGUAGE_FILE.getString("lNoProjects"));
        log.debug("Generación vacia.");
    }

}
