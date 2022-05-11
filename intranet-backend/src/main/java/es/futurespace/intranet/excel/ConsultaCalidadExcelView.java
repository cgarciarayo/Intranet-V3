package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.rentabilidad.CalidadDTO;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ConsultaCalidadExcelView extends AbstractXlsxView {

    private static final String SI = "Si";
    private static final String NO = "No";

    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {

        //creamos los estilos
        Font headerFont = workbook.createFont(); // Creación de fuente de cabecera
        headerFont.setBold(true); // Fuente de cabecera en Negrita
        headerFont.setColor(IndexedColors.BLUE.getIndex()); // Fuente de cabecera en azul
        CellStyle headerCellStyle = workbook.createCellStyle(); // Creación de estilo de celda de cabecera
        headerCellStyle.setFont(headerFont); // Estilo de celda de cabecera con fuente de cabecera
        //estilo para la negrita de los titulos
        Font headersBold = workbook.createFont();
        headersBold.setBold(true);
        CellStyle headers = workbook.createCellStyle();
        headers.setFont(headersBold);

        List<CalidadDTO> listaCalidad = (List<CalidadDTO>) map.get("contenido");

        String fechaInicio = (String) map.get("fechaInicio");
        String fechaFin = (String) map.get("fechaFin");

        // hoja de Excel
        Sheet sheet = workbook.createSheet("Consulta Calidad");
        // fila
        Row row;

        int iRow = 0; // nº de fila
        int iColumn = 0;  // nº de columna

        // Fecha inicio
        row = sheet.createRow(iRow);
        Cell cellCFIni = row.createCell(iColumn);
        cellCFIni.setCellValue("Fecha inicio consulta");
        cellCFIni.setCellStyle(headerCellStyle);

        Cell cellFIni = row.createCell(1);
        cellFIni.setCellValue(fechaInicio);

        // Fecha fin
        iRow++;
        row = sheet.createRow(iRow);
        Cell cellCFFin = row.createCell(iColumn);
        cellCFFin.setCellValue("Fecha fin consulta");
        cellCFFin.setCellStyle(headerCellStyle);

        Cell cellFFin = row.createCell(1);
        cellFFin.setCellValue(fechaFin);

                            ////////////////////// LEYENDA  /////////////////////////
        iRow++;
        row = sheet.createRow(iRow);
        Cell cellCEstados = row.createCell(iColumn);
        cellCEstados.setCellValue("Leyenda");
        cellCEstados.setCellStyle(headerCellStyle);

        iRow++;
        row = sheet.createRow(iRow);
        Cell cellTienePuO = row.createCell(0);
        cellTienePuO.setCellValue("SI tiene Pedido/Oferta");
        cellTienePuO.setCellStyle(setBackgroundStyle(SI, workbook));

        iRow++;
        row = sheet.createRow(iRow);
        Cell cellNoTienePuO = row.createCell(0);
        cellNoTienePuO.setCellValue("NO tiene Pedido/Oferta");
        cellNoTienePuO.setCellStyle(setBackgroundStyle(NO, workbook));

                         ////////////////////// PARÁMETROS  /////////////////////////

        // en caso de que se haya establecido más parámetros además de las fechas, los imprimimos.
        if(map.containsKey("rTNames") || map.containsKey("proNames")){

            iRow+= 2;
            iColumn = 0;
            row = sheet.createRow(iRow);
            Cell cellParametros = row.createCell(iColumn);
            cellParametros.setCellValue("PARÁMETROS DE LA BÚSQUEDA");
            cellParametros.setCellStyle(headers);

            if(map.containsKey("rTNames")) {

                List<String> rts = (List<String>) map.get("rTNames");

                iRow++;
                iColumn = 0;
                row = sheet.createRow(iRow);
                Cell cellRts = row.createCell(iColumn);
                cellRts.setCellValue("Responsables Técnicos");
                cellRts.setCellStyle(headerCellStyle);
                iColumn++;

                for(String rt : rts){
                    Cell cellNombreRt = row.createCell(iColumn);
                    cellNombreRt.setCellValue(rt);
                    iColumn++;
                }
            }

            if(map.containsKey("proNames")){

                List<String> projects = (List<String>) map.get("proNames");

                iRow++;
                iColumn = 0;
                row = sheet.createRow(iRow);
                Cell cellPros = row.createCell(iColumn);
                cellPros.setCellValue("Proyectos");
                cellPros.setCellStyle(headerCellStyle);

                for(String pro : projects){

                    iColumn++;
                    Cell cellName = row.createCell(iColumn);
                    cellName.setCellValue(pro);
                }
            }
        }

        ////////////////////// HEADERS DE TABLA CALIDAD PROYECTOS  /////////////////////////

        if(!listaCalidad.isEmpty()){

            iRow = iRow + 2;
            iColumn = 0;
            row = sheet.createRow(iRow);

            Cell cellCodigo = row.createCell(iColumn);
            cellCodigo.setCellValue("Código");
            cellCodigo.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellNombrePro = row.createCell(iColumn);
            cellNombrePro.setCellValue("Nombre");
            cellNombrePro.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellFechaInicio = row.createCell(iColumn);
            cellFechaInicio.setCellValue("Fecha Inicio");
            cellFechaInicio.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellFechaFin = row.createCell(iColumn);
            cellFechaFin.setCellValue("Fecha Fin");
            cellFechaFin.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellFechaGarantia = row.createCell(iColumn);
            cellFechaGarantia.setCellValue("Fecha Garantía");
            cellFechaGarantia.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellEstado = row.createCell(iColumn);
            cellEstado.setCellValue("Estado");
            cellEstado.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellPedido = row.createCell(iColumn);
            cellPedido.setCellValue("Pedido");
            cellPedido.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellOferta = row.createCell(iColumn);
            cellOferta.setCellValue("Oferta");
            cellOferta.setCellStyle(headerCellStyle);

            for(CalidadDTO project : listaCalidad){

                iRow++;
                iColumn = 0;
                row = sheet.createRow(iRow);
                row.createCell(iColumn);

                Cell cellCod = row.createCell(iColumn);
                cellCod.setCellValue(project.getCodigo());
                iColumn++;

                Cell cellNombre = row.createCell(iColumn);
                cellNombre.setCellValue(project.getNombre());
                iColumn++;

                Cell cellFechaIni = row.createCell(iColumn);
                cellFechaIni.setCellValue(project.getFechaInicio());
                iColumn++;

                Cell cellFechaFi = row.createCell(iColumn);
                cellFechaFi.setCellValue(project.getFechaFin());
                iColumn++;

                Cell cellFechaGa = row.createCell(iColumn);
                cellFechaGa.setCellValue(project.getFechaGarantia());
                iColumn++;

                Cell cellEstad = row.createCell(iColumn);
                cellEstad.setCellValue(project.getEstado());
                iColumn++;

                Cell cellOfert = row.createCell(iColumn);
                cellOfert.setCellValue(project.getOferta() == true ? "Si" : "No");
                cellOfert.setCellStyle(setBackgroundStyle((project.getOferta() == true ? SI : NO),workbook));
                iColumn++;

                Cell cellPedi = row.createCell(iColumn);
                cellPedi.setCellValue(project.getPedido() == true ? "Si" : "No");
                cellPedi.setCellStyle(setBackgroundStyle((project.getPedido() == true ? SI : NO),workbook));

            }

        }else{
            // Si la lista no contiene iformación imprimimos un msj
            iRow+=2;
            iColumn = 0;
            row = sheet.createRow(iRow);
            row.createCell(iColumn);

            Cell cellMsj = row.createCell(iColumn);
            cellMsj.setCellValue("NO EXISTEN DATOS DENTRO DEL RANGO DE FECHAS Y/O PARÁMETROS SELECCIONADOS");
            cellMsj.setCellStyle(headers);
        }


    }

    /** metodo para establecer fondo de la celda según estado **/
    private CellStyle setBackgroundStyle(String estadoImputacion, Workbook workbook) {
        CellStyle backgroundStyle = workbook.createCellStyle(); // Creación de estilo de celda coloreada
        backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); // Fondo de color sólido
        // Colores de fondo
        switch (estadoImputacion) {
            case SI:
                backgroundStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
                break;
            case NO:
                backgroundStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
                break;
            default:
                backgroundStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                break;
        }
        return backgroundStyle;
    }
}
