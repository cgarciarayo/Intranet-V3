package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.rentabilidad.RentabilidadProyectoDTO;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import javafx.util.Pair;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ConsultasRentabilidadExcelView extends AbstractXlsxView {

    private static final String BUENA = "Buena";
    private static final String MEDIA = "Media";
    private static  final String BAJA = "Baja";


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

        Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> listaProyectos = (Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>) map.get("contenido");

        List<RentabilidadProyectoDTO> proyectosConRentabilidad = listaProyectos.getKey();
        List<RentabilidadProyectoDTO> proyectosSinRentabilidad = listaProyectos.getValue();

        String fechaInicio = (String) map.get("fechaInicio");
        String fechaFin = (String) map.get("fechaFin");

        // hoja de Excel
        Sheet sheet = workbook.createSheet("Consulta estado de validaciones");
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
        Cell cellBuena = row.createCell(0);
        cellBuena.setCellValue(BUENA);
        cellBuena.setCellStyle(setBackgroundStyle(BUENA, workbook));

        Cell cellSignificadoBuena = row.createCell(1);
        cellSignificadoBuena.setCellValue("Rentabilidad Actual - Final >= %Rentabilidad Inicial Oferta - %Rentabilidad Inicial Oferta*10%");

        iRow++;
        row = sheet.createRow(iRow);
        Cell cellMedia = row.createCell(0);
        cellMedia.setCellValue(MEDIA);
        cellMedia.setCellStyle(setBackgroundStyle(MEDIA, workbook));

        Cell cellSignificadoMedia = row.createCell(1);
        cellSignificadoMedia.setCellValue("Rentabilidad Actual - Final < %Rentabilidad Inicial Oferta - %Rentabilidad Inicial Oferta*10%");

        iRow++;
        row = sheet.createRow(iRow);
        Cell cellBaja = row.createCell(0);
        cellBaja.setCellValue(BAJA);
        cellBaja.setCellStyle(setBackgroundStyle(BAJA, workbook));

        Cell cellSignificadoBaja = row.createCell(1);
        cellSignificadoBaja.setCellValue("Rentabilidad Actual - Final <= %Rentabilidad Inicial Oferta - %Rentabilidad Inicial Oferta*20%");

        ////////////////////// HEADERS DE TABLA PROYECTOS CON RENTABILIDAD  /////////////////////////

        iRow = iRow + 2;
        iColumn = 0;
        row = sheet.createRow(iRow);

        Cell cellWithRent = row.createCell(iColumn);
        cellWithRent.setCellValue("PROYECTOS CON DATOS DE RENTABILIDAD");
        cellWithRent.setCellStyle(headers);

        if(!proyectosConRentabilidad.isEmpty()){

            //creamos los headers
            iRow++;
            row = sheet.createRow(iRow);
            //código
            Cell cellCodigoPro = row.createCell(iColumn);
            cellCodigoPro.setCellValue("Código");
            cellCodigoPro.setCellStyle(headerCellStyle);
            iColumn++;
            //nombre
            Cell cellNombre = row.createCell(iColumn);
            cellNombre.setCellValue("Nombre");
            cellNombre.setCellStyle(headerCellStyle);
            iColumn++;
            //Unidad de ejecución
            Cell cellUnidadEjecucion = row.createCell(iColumn);
            cellUnidadEjecucion.setCellValue("Unidad Ejecución");
            cellUnidadEjecucion.setCellStyle(headerCellStyle);
            iColumn++;
            //fecha inicio
            Cell cellFechaInicio = row.createCell(iColumn);
            cellFechaInicio.setCellValue("Fecha Inicio");
            cellFechaInicio.setCellStyle(headerCellStyle);
            iColumn++;
            //fecha fin
            Cell cellFechaFin = row.createCell(iColumn);
            cellFechaFin.setCellValue("Fecha Fin");
            cellFechaFin.setCellStyle(headerCellStyle);
            iColumn++;
            //Código
            Cell cellCodigoPadre = row.createCell(iColumn);
            cellCodigoPadre.setCellValue("Código Padre");
            cellCodigoPadre.setCellStyle(headerCellStyle);
            iColumn++;
            //Cliente
            Cell cellCliente = row.createCell(iColumn);
            cellCliente.setCellValue("Cliente");
            cellCliente.setCellStyle(headerCellStyle);
            iColumn++;
            //Valor Oferta
            Cell cellValorOferta = row.createCell(iColumn);
            cellValorOferta.setCellValue("Valor Oferta (Euros)");
            cellValorOferta.setCellStyle(headerCellStyle);
            iColumn++;
            //Rentabilidad Mínima Objetivo
            Cell cellRentMinOb = row.createCell(iColumn);
            cellRentMinOb.setCellValue("Rent. Min. Objetivo (%)");
            cellRentMinOb.setCellStyle(headerCellStyle);
            iColumn++;
            //Rentabilidad Actual Final
            Cell cellRentActFinal = row.createCell(iColumn);
            cellRentActFinal.setCellValue("Rent. Actual-Final (%)");
            cellRentActFinal.setCellStyle(headerCellStyle);
            iColumn++;
            //Rentabilidad Inicial
            Cell cellRentInicial = row.createCell(iColumn);
            cellRentInicial.setCellValue("Rentabilidad Inicial (%)");
            cellRentInicial.setCellStyle(headerCellStyle);
            iColumn++;
            //Estado
            Cell cellEstado = row.createCell(iColumn);
            cellEstado.setCellValue("Estado");
            cellEstado.setCellStyle(headerCellStyle);

            //Rellenamos las celdas
            for (RentabilidadProyectoDTO projecto : proyectosConRentabilidad){

                iRow++;
                iColumn = 0;
                row = sheet.createRow(iRow);

                Cell cellCodigo = row.createCell(iColumn);
                cellCodigo.setCellValue(projecto.getCodigo());
                iColumn++;

                Cell cellNombrePro = row.createCell(iColumn);
                cellNombrePro.setCellValue(projecto.getNombre());
                iColumn++;

                Cell cellUnidad = row.createCell(iColumn);
                cellUnidad.setCellValue(projecto.getUnidadEjecucion());
                iColumn++;

                Cell cellFechaIni = row.createCell(iColumn);
                cellFechaIni.setCellValue(projecto.getFechaInicio());
                iColumn++;

                Cell cellFechaF = row.createCell(iColumn);
                cellFechaF.setCellValue(projecto.getFechaFin());
                iColumn++;

                Cell cellCodigoP = row.createCell(iColumn);
                cellCodigoP.setCellValue(projecto.getCodigoPadre());
                iColumn++;

                Cell cellClient = row.createCell(iColumn);
                cellClient.setCellValue(projecto.getCliente());
                iColumn++;

                Cell cellValorO = row.createCell(iColumn);
                cellValorO.setCellValue(projecto.getValorOferta());
                iColumn++;

                Cell cellRentMinO = row.createCell(iColumn);
                cellRentMinO.setCellValue(projecto.getRentabilidadMinimaObjetivo());
                iColumn++;

                Cell cellRentAF = row.createCell(iColumn);
                cellRentAF.setCellValue(projecto.getRentabilidadActualFinal());
                cellRentAF.setCellStyle(setBackgroundStyle(projecto.getRentabilidad(), workbook));
                iColumn++;

                Cell cellRentIni = row.createCell(iColumn);
                cellRentIni.setCellValue(projecto.getRentabilidadInicial());
                iColumn++;

                Cell cellEstad = row.createCell(iColumn);
                cellEstad.setCellValue(projecto.getEstado());
            }
        }else{
            iRow = iRow + 2;
            iColumn = 0;
            row = sheet.createRow(iRow);

            Cell cellNothing = row.createCell(iColumn);
            cellNothing.setCellValue("No existen datos para esta tabla dentro del rango de fechas consultado");
            cellNothing.setCellStyle(headers);
        }

        ////////////////////// HEADERS DE TABLA PROYECTOS SIN DATOS DE RENTABILIDAD  /////////////////////////

        iRow = iRow + 2;
        iColumn = 0;
        row = sheet.createRow(iRow);

        Cell cellWithOutRent = row.createCell(iColumn);
        cellWithOutRent.setCellValue("PROYECTOS SIN DATOS DE RENTABILIDAD");
        cellWithOutRent.setCellStyle(headers);

        if(!proyectosSinRentabilidad.isEmpty()){

            //creamos los headers
            iRow++;
            row = sheet.createRow(iRow);
            //código
            Cell cellCodPro = row.createCell(iColumn);
            cellCodPro.setCellValue("Código");
            cellCodPro.setCellStyle(headerCellStyle);
            iColumn++;
            //nombre
            Cell cellNombrePro = row.createCell(iColumn);
            cellNombrePro.setCellValue("Nombre");
            cellNombrePro.setCellStyle(headerCellStyle);
            iColumn++;
            //Unidad de ejecución
            Cell cellUnidadE = row.createCell(iColumn);
            cellUnidadE.setCellValue("Unidad Ejecución");
            cellUnidadE.setCellStyle(headerCellStyle);
            iColumn++;
            //fecha inicio
            Cell cellFechaI = row.createCell(iColumn);
            cellFechaI.setCellValue("Fecha Inicio");
            cellFechaI.setCellStyle(headerCellStyle);
            iColumn++;
            //fecha fin
            Cell cellFechaF = row.createCell(iColumn);
            cellFechaF.setCellValue("Fecha Fin");
            cellFechaF.setCellStyle(headerCellStyle);
            iColumn++;
            //Código Padre
            Cell cellCodPadre = row.createCell(iColumn);
            cellCodPadre.setCellValue("Código Padre");
            cellCodPadre.setCellStyle(headerCellStyle);
            iColumn++;
            //Cliente
            Cell cellClient = row.createCell(iColumn);
            cellClient.setCellValue("Cliente");
            cellClient.setCellStyle(headerCellStyle);
            iColumn++;
            //Estado
            Cell cellSatate = row.createCell(iColumn);
            cellSatate.setCellValue("Estado");
            cellSatate.setCellStyle(headerCellStyle);

            //rellenamos las celdas
            for(RentabilidadProyectoDTO projecto : proyectosSinRentabilidad){
                iRow++;
                iColumn = 0;
                row = sheet.createRow(iRow);

                Cell cellCod = row.createCell(iColumn);
                cellCod.setCellValue(projecto.getCodigo());
                iColumn++;

                Cell cellNom = row.createCell(iColumn);
                cellNom.setCellValue(projecto.getNombre());
                iColumn++;

                Cell cellUniE = row.createCell(iColumn);
                cellUniE.setCellValue(projecto.getUnidadEjecucion());
                iColumn++;

                Cell cellFechaInic = row.createCell(iColumn);
                cellFechaInic.setCellValue(projecto.getFechaInicio());
                iColumn++;

                Cell cellFechaFi = row.createCell(iColumn);
                cellFechaFi.setCellValue(projecto.getFechaFin());
                iColumn++;

                Cell cellCodiPadre = row.createCell(iColumn);
                cellCodiPadre.setCellValue(projecto.getCodigoPadre());
                iColumn++;

                Cell cellClientes = row.createCell(iColumn);
                cellClientes.setCellValue(projecto.getCliente());
                iColumn++;


                Cell cellEstados = row.createCell(iColumn);
                cellEstados.setCellValue(projecto.getEstado());
            }
        }else{
            iRow = iRow + 2;
            iColumn = 0;
            row = sheet.createRow(iRow);

            Cell cellWithOut = row.createCell(iColumn);
            cellWithOut.setCellValue("No existen datos para esta tabla dentro del rango de fechas consultado");
            cellWithOut.setCellStyle(headers);
        }
    }

    /** mñetodo para establecer fondo de la celda según estado **/
    private CellStyle setBackgroundStyle(String estadoImputacion, Workbook workbook) {
        CellStyle backgroundStyle = workbook.createCellStyle(); // Creación de estilo de celda coloreada
        backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); // Fondo de color sólido
        // Colores de fondo
        switch (estadoImputacion) {
            case BUENA:
                backgroundStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
                break;
            case MEDIA:
                backgroundStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
                break;
            case BAJA:
                backgroundStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
                break;
            default:
                backgroundStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                break;
        }
        return backgroundStyle;
    }


}
