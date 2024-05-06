package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.rentabilidad.RentabilidadProyectoDTO;
import es.futurespace.intranet.utils.constants.Constants;
import org.apache.poi.ss.usermodel.*;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class ConsultasRentabilidadExcelView extends AbstractXlsxView {

    private static final String BUENA = "Buena";
    private static final String MEDIA = "Media";
    private static final String BAJA = "Baja";


    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {

        //creamos los estilos
        Font headerFont = workbook.createFont(); // Creación de fuente de cabecera
        headerFont.setBold(true); // Fuente de cabecera en Negrita
        headerFont.setColor(IndexedColors.BLACK.getIndex()); // Fuente de cabecera en azul
        CellStyle headerCellStyle = workbook.createCellStyle(); // Creación de estilo de celda de cabecera
        headerCellStyle.setFont(headerFont); // Estilo de celda de cabecera con fuente de cabecera
        //estilo para la negrita de los titulos
        Font headersBold = workbook.createFont();
        headersBold.setBold(true);
        CellStyle headers = workbook.createCellStyle();
        headers.setFont(headersBold);

        Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>> listaProyectos = (Pair<List<RentabilidadProyectoDTO>, List<RentabilidadProyectoDTO>>) map.get("contenido");

        List<RentabilidadProyectoDTO> proyectosConRentabilidad = listaProyectos.getFirst();
        List<RentabilidadProyectoDTO> proyectosSinRentabilidad = listaProyectos.getSecond();

        String fechaInicioConsulta = (String) map.get("fechaInicio");
        Date fechaInicioUtil = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(fechaInicioConsulta);
        java.sql.Date fechaInicio = new java.sql.Date(fechaInicioUtil.getTime());


        String fechaFinConsulta = (String) map.get("fechaFin");
        Date fechaFinalUtil = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(fechaFinConsulta);
        java.sql.Date fechaFin = new java.sql.Date(fechaFinalUtil.getTime());

        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");

        DataFormat format = workbook.createDataFormat();
        CellStyle cellStyleDate = workbook.createCellStyle();
        cellStyleDate.setDataFormat(format.getFormat("dd.MM.yyyy"));


        // hoja de Excel
        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaRentabilidad"));
        // fila
        Row row;

        int iRow = 0; // nº de fila
        int iColumn = 0;  // nº de columna

        // Fecha inicio
        row = sheet.createRow(iRow);
        Cell cellCFIni = row.createCell(iColumn);
        cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDate"));
        cellCFIni.setCellStyle(headerCellStyle);

        Cell cellFIni = row.createCell(1);
        cellFIni.setCellValue(formatter.format(fechaInicio));

        // Fecha fin
        iRow++;
        row = sheet.createRow(iRow);
        Cell cellCFFin = row.createCell(iColumn);
        cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
        cellCFFin.setCellStyle(headerCellStyle);

        Cell cellFFin = row.createCell(1);
        cellFFin.setCellValue(formatter.format(fechaFin));

        ////////////////////// LEYENDA  /////////////////////////
        iRow++;
        row = sheet.createRow(iRow);
        Cell cellCEstados = row.createCell(iColumn);
        cellCEstados.setCellValue(LANGUAGE_FILE.getString("tLegend"));
        cellCEstados.setCellStyle(headerCellStyle);

        iRow++;
        row = sheet.createRow(iRow);
        Cell cellBuena = row.createCell(0);
        cellBuena.setCellValue(BUENA);
        cellBuena.setCellStyle(setBackgroundStyle(BUENA, workbook));

        Cell cellSignificadoBuena = row.createCell(1);
        cellSignificadoBuena.setCellValue(LANGUAGE_FILE.getString("lGoodRent"));

        iRow++;
        row = sheet.createRow(iRow);
        Cell cellMedia = row.createCell(0);
        cellMedia.setCellValue(MEDIA);
        cellMedia.setCellStyle(setBackgroundStyle(MEDIA, workbook));

        Cell cellSignificadoMedia = row.createCell(1);
        cellSignificadoMedia.setCellValue(LANGUAGE_FILE.getString("lMediumRent"));

        iRow++;
        row = sheet.createRow(iRow);
        Cell cellBaja = row.createCell(0);
        cellBaja.setCellValue(BAJA);
        cellBaja.setCellStyle(setBackgroundStyle(BAJA, workbook));

        Cell cellSignificadoBaja = row.createCell(1);
        cellSignificadoBaja.setCellValue(LANGUAGE_FILE.getString("lLowRent"));

        ////////////////////// HEADERS DE TABLA PROYECTOS CON RENTABILIDAD  /////////////////////////

        iRow = iRow + 2;
        iColumn = 0;
        row = sheet.createRow(iRow);

        Cell cellWithRent = row.createCell(iColumn);
        cellWithRent.setCellValue(LANGUAGE_FILE.getString("tProjectsWithProfitabilityData"));
        cellWithRent.setCellStyle(headers);

        if (!proyectosConRentabilidad.isEmpty()) {

            //creamos los headers
            iRow++;
            row = sheet.createRow(iRow);
            //código
            Cell cellCodigoPro = row.createCell(iColumn);
            cellCodigoPro.setCellValue(LANGUAGE_FILE.getString("lCode"));
            cellCodigoPro.setCellStyle(headerCellStyle);
            iColumn++;
            //nombre
            Cell cellNombre = row.createCell(iColumn);
            cellNombre.setCellValue(LANGUAGE_FILE.getString("lName"));
            cellNombre.setCellStyle(headerCellStyle);
            iColumn++;
            //Unidad de ejecución
            Cell cellUnidadEjecucion = row.createCell(iColumn);
            cellUnidadEjecucion.setCellValue(LANGUAGE_FILE.getString("lEU"));
            cellUnidadEjecucion.setCellStyle(headerCellStyle);
            iColumn++;
            //fecha inicio
            Cell cellFechaInicio = row.createCell(iColumn);
            cellFechaInicio.setCellValue(LANGUAGE_FILE.getString("lStartDate"));
            cellFechaInicio.setCellStyle(headerCellStyle);
            iColumn++;
            //fecha fin
            Cell cellFechaFin = row.createCell(iColumn);
            cellFechaFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
            cellFechaFin.setCellStyle(headerCellStyle);
            iColumn++;
            //Código
            Cell cellCodigoPadre = row.createCell(iColumn);
            cellCodigoPadre.setCellValue(LANGUAGE_FILE.getString("lCodeFather"));
            cellCodigoPadre.setCellStyle(headerCellStyle);
            iColumn++;
            //Cliente
            Cell cellCliente = row.createCell(iColumn);
            cellCliente.setCellValue(LANGUAGE_FILE.getString("lClient"));
            cellCliente.setCellStyle(headerCellStyle);
            iColumn++;
            //Valor Oferta
            Cell cellValorOferta = row.createCell(iColumn);
            cellValorOferta.setCellValue(LANGUAGE_FILE.getString("lOfferValue") + " (€)");
            cellValorOferta.setCellStyle(headerCellStyle);
            iColumn++;
            //Rentabilidad Mínima Objetivo
            Cell cellRentMinOb = row.createCell(iColumn);
            cellRentMinOb.setCellValue(LANGUAGE_FILE.getString("lCostEffectivenessMinimumTarget") + " (%)");
            cellRentMinOb.setCellStyle(headerCellStyle);
            iColumn++;
            //Rentabilidad Actual Final
            Cell cellRentActFinal = row.createCell(iColumn);
            cellRentActFinal.setCellValue(LANGUAGE_FILE.getString("lCostEffectivenessActual") + " (%)");
            cellRentActFinal.setCellStyle(headerCellStyle);
            iColumn++;
            //Rentabilidad Inicial
            Cell cellRentInicial = row.createCell(iColumn);
            cellRentInicial.setCellValue(LANGUAGE_FILE.getString("lCostEffectivenessInitial") + " (%)");
            cellRentInicial.setCellStyle(headerCellStyle);
            iColumn++;
            //Estado
            Cell cellEstado = row.createCell(iColumn);
            cellEstado.setCellValue(LANGUAGE_FILE.getString("lState"));
            cellEstado.setCellStyle(headerCellStyle);

            //Rellenamos las celdas
            for (RentabilidadProyectoDTO projecto : proyectosConRentabilidad) {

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
                Date fechaInicioUtilProyecto = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(projecto.getFechaInicio());
                java.sql.Date fechaInicioProyecto = new java.sql.Date(fechaInicioUtilProyecto.getTime());
                cellFechaIni.setCellValue(formatter.format(fechaInicioProyecto));
                cellFechaIni.setCellStyle(cellStyleDate);
                iColumn++;

                Cell cellFechaF = row.createCell(iColumn);
                Date fechaFinalUtilProyecto = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(projecto.getFechaFin());
                java.sql.Date fechaFinalProyecto = new java.sql.Date(fechaFinalUtilProyecto.getTime());
                cellFechaF.setCellValue(formatter.format(fechaFinalProyecto));
                cellFechaF.setCellStyle(cellStyleDate);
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
        } else {
            iRow = iRow + 2;
            iColumn = 0;
            row = sheet.createRow(iRow);

            Cell cellNothing = row.createCell(iColumn);
            cellNothing.setCellValue(LANGUAGE_FILE.getString("lNoDataInDatesRangeAndOrConsultParameters"));
            cellNothing.setCellStyle(headers);
        }

        ////////////////////// HEADERS DE TABLA PROYECTOS SIN DATOS DE RENTABILIDAD  /////////////////////////

        iRow = iRow + 2;
        iColumn = 0;
        row = sheet.createRow(iRow);

        Cell cellWithOutRent = row.createCell(iColumn);
        cellWithOutRent.setCellValue(LANGUAGE_FILE.getString("tProjectsWithoutProfitabilityData"));
        cellWithOutRent.setCellStyle(headers);

        if (!proyectosSinRentabilidad.isEmpty()) {

            //creamos los headers
            iRow++;
            row = sheet.createRow(iRow);
            //código
            Cell cellCodPro = row.createCell(iColumn);
            cellCodPro.setCellValue(LANGUAGE_FILE.getString("lCode"));
            cellCodPro.setCellStyle(headerCellStyle);
            iColumn++;
            //nombre
            Cell cellNombrePro = row.createCell(iColumn);
            cellNombrePro.setCellValue(LANGUAGE_FILE.getString("lName"));
            cellNombrePro.setCellStyle(headerCellStyle);
            iColumn++;
            //Unidad de ejecución
            Cell cellUnidadE = row.createCell(iColumn);
            cellUnidadE.setCellValue(LANGUAGE_FILE.getString("lEU"));
            cellUnidadE.setCellStyle(headerCellStyle);
            iColumn++;
            //fecha inicio
            Cell cellFechaI = row.createCell(iColumn);
            cellFechaI.setCellValue(LANGUAGE_FILE.getString("lStartDate"));
            cellFechaI.setCellStyle(headerCellStyle);
            iColumn++;
            //fecha fin
            Cell cellFechaF = row.createCell(iColumn);
            cellFechaF.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
            cellFechaF.setCellStyle(headerCellStyle);
            iColumn++;
            //Código Padre
            Cell cellCodPadre = row.createCell(iColumn);
            cellCodPadre.setCellValue(LANGUAGE_FILE.getString("lCodeFather"));
            cellCodPadre.setCellStyle(headerCellStyle);
            iColumn++;
            //Cliente
            Cell cellClient = row.createCell(iColumn);
            cellClient.setCellValue(LANGUAGE_FILE.getString("lClient"));
            cellClient.setCellStyle(headerCellStyle);
            iColumn++;
            //Estado
            Cell cellSatate = row.createCell(iColumn);
            cellSatate.setCellValue(LANGUAGE_FILE.getString("lState"));
            cellSatate.setCellStyle(headerCellStyle);

            //rellenamos las celdas
            for (RentabilidadProyectoDTO projecto : proyectosSinRentabilidad) {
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
        } else {
            iRow = iRow + 2;
            iColumn = 0;
            row = sheet.createRow(iRow);

            Cell cellWithOut = row.createCell(iColumn);
            cellWithOut.setCellValue(LANGUAGE_FILE.getString("lNoDataInDatesRangeAndOrConsultParameters"));
            cellWithOut.setCellStyle(headers);
        }
    }

    /**
     * metodo para establecer fondo de la celda según estado
     **/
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
