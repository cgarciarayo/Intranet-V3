package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.rentabilidad.CalidadDTO;
import es.futurespace.intranet.utils.constants.Constants;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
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
public class ConsultaCalidadExcelView extends AbstractXlsxView {

    private static final String SI = "Si";
    private static final String NO = "No";

    private static final String RT_NAMES = "rTNames";
    private static final String PRO_NAMES = "proNames";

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

        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");

        DataFormat format = workbook.createDataFormat();
        CellStyle cellStyleDate = workbook.createCellStyle();
        cellStyleDate.setDataFormat(format.getFormat("dd.MM.yyyy"));

        List<CalidadDTO> listaCalidad = (List<CalidadDTO>) map.get("contenido");

        String fechaInicio = (String) map.get("fechaInicio");
        String fechaFin = (String) map.get("fechaFin");

        // hoja de Excel
        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultQuality"));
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

        Date fechaInicioUtilConsulta = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(fechaInicio);
        java.sql.Date fechaIniC = new java.sql.Date(fechaInicioUtilConsulta.getTime());
        cellFIni.setCellValue(formatter.format(fechaIniC));
        cellFIni.setCellStyle(cellStyleDate);

        // Fecha fin
        iRow++;
        row = sheet.createRow(iRow);
        Cell cellCFFin = row.createCell(iColumn);
        cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
        cellCFFin.setCellStyle(headerCellStyle);

        Cell cellFFin = row.createCell(1);

        Date fechaFinalUtilConsulta = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(fechaFin);
        java.sql.Date fechaFinalC = new java.sql.Date(fechaFinalUtilConsulta.getTime());
        cellFFin.setCellValue(formatter.format(fechaFinalC));
        cellFFin.setCellStyle(cellStyleDate);

        ////////////////////// LEYENDA  /////////////////////////
        iRow++;
        row = sheet.createRow(iRow);
        Cell cellCEstados = row.createCell(iColumn);
        cellCEstados.setCellValue(LANGUAGE_FILE.getString("tLegend"));
        cellCEstados.setCellStyle(headerCellStyle);

        iRow++;
        row = sheet.createRow(iRow);
        Cell cellTienePuO = row.createCell(0);
        cellTienePuO.setCellValue(LANGUAGE_FILE.getString("lHasOffer"));
        cellTienePuO.setCellStyle(setBackgroundStyle(SI, workbook));

        iRow++;
        row = sheet.createRow(iRow);
        Cell cellNoTienePuO = row.createCell(0);
        cellNoTienePuO.setCellValue(LANGUAGE_FILE.getString("lHasNoOffer"));
        cellNoTienePuO.setCellStyle(setBackgroundStyle(NO, workbook));

        ////////////////////// PARÁMETROS  /////////////////////////

        // en caso de que se haya establecido más parámetros además de las fechas, los imprimimos.
        if (map.containsKey(RT_NAMES) || map.containsKey(PRO_NAMES)) {

            iRow += 2;
            iColumn = 0;
            row = sheet.createRow(iRow);
            Cell cellParametros = row.createCell(iColumn);
            cellParametros.setCellValue(LANGUAGE_FILE.getString("lConsultParameters"));
            cellParametros.setCellStyle(headers);

            if (map.containsKey(RT_NAMES)) {

                List<String> rts = (List<String>) map.get(RT_NAMES);

                iRow++;
                iColumn = 0;
                row = sheet.createRow(iRow);
                Cell cellRts = row.createCell(iColumn);
                cellRts.setCellValue(LANGUAGE_FILE.getString("lRoleFilter1s"));
                cellRts.setCellStyle(headerCellStyle);
                iColumn++;

                for (String rt : rts) {
                    Cell cellNombreRt = row.createCell(iColumn);
                    cellNombreRt.setCellValue(rt);
                    iColumn++;
                }
            }

            if (map.containsKey(PRO_NAMES)) {

                List<String> projects = (List<String>) map.get(PRO_NAMES);

                iRow++;
                iColumn = 0;
                row = sheet.createRow(iRow);
                Cell cellPros = row.createCell(iColumn);
                cellPros.setCellValue(LANGUAGE_FILE.getString("lProjects"));
                cellPros.setCellStyle(headerCellStyle);

                for (String pro : projects) {

                    iColumn++;
                    Cell cellName = row.createCell(iColumn);
                    cellName.setCellValue(pro);
                }
            }
        }

        ////////////////////// HEADERS DE TABLA CALIDAD PROYECTOS  /////////////////////////

        if (!listaCalidad.isEmpty()) {

            iRow = iRow + 2;
            iColumn = 0;
            row = sheet.createRow(iRow);

            Cell cellCodigo = row.createCell(iColumn);
            cellCodigo.setCellValue(LANGUAGE_FILE.getString("lCode"));
            cellCodigo.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellNombrePro = row.createCell(iColumn);
            cellNombrePro.setCellValue(LANGUAGE_FILE.getString("lName"));
            cellNombrePro.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellFechaInicio = row.createCell(iColumn);
            cellFechaInicio.setCellValue(LANGUAGE_FILE.getString("lStartDate"));
            cellFechaInicio.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellFechaFin = row.createCell(iColumn);
            cellFechaFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
            cellFechaFin.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellFechaGarantia = row.createCell(iColumn);
            cellFechaGarantia.setCellValue(LANGUAGE_FILE.getString("lWarrantyDate"));
            cellFechaGarantia.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellEstado = row.createCell(iColumn);
            cellEstado.setCellValue(LANGUAGE_FILE.getString("lState"));
            cellEstado.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellPedido = row.createCell(iColumn);
            cellPedido.setCellValue(LANGUAGE_FILE.getString("lOrder"));
            cellPedido.setCellStyle(headerCellStyle);
            iColumn++;

            Cell cellOferta = row.createCell(iColumn);
            cellOferta.setCellValue(LANGUAGE_FILE.getString("lOffer"));
            cellOferta.setCellStyle(headerCellStyle);

            for (CalidadDTO project : listaCalidad) {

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
                Date fechaInicioUtil = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(project.getFechaInicio());
                java.sql.Date fechaIni = new java.sql.Date(fechaInicioUtil.getTime());
                cellFechaIni.setCellValue(formatter.format(fechaIni));
                cellFechaIni.setCellStyle(cellStyleDate);
                iColumn++;

                Cell cellFechaFi = row.createCell(iColumn);
                Date fechaFinUtil = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(project.getFechaFin());
                java.sql.Date fechaFinal = new java.sql.Date(fechaFinUtil.getTime());
                cellFechaFi.setCellValue(formatter.format(fechaFinal));
                cellFechaFi.setCellStyle(cellStyleDate);
                iColumn++;

                Cell cellFechaGa = row.createCell(iColumn);
                if (project.getFechaGarantia() != null) {
                    Date fechaGarantiaUtil = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(project.getFechaGarantia());
                    java.sql.Date fechaGarantia = new java.sql.Date(fechaGarantiaUtil.getTime());
                    cellFechaGa.setCellValue(formatter.format(fechaGarantia));
                    cellFechaGa.setCellStyle(cellStyleDate);
                } else {
                    cellFechaGa.setCellValue("");
                    cellFechaGa.setCellStyle(cellStyleDate);
                }
                iColumn++;

                Cell cellEstad = row.createCell(iColumn);
                cellEstad.setCellValue(project.getEstado());
                iColumn++;

                Cell cellOfert = row.createCell(iColumn);
                cellOfert.setCellValue(Boolean.TRUE.equals(project.getOferta()) ? LANGUAGE_FILE.getString("bYes") : LANGUAGE_FILE.getString("bNo"));
                cellOfert.setCellStyle(setBackgroundStyle((Boolean.TRUE.equals(project.getOferta()) ? SI : NO), workbook));
                iColumn++;

                Cell cellPedi = row.createCell(iColumn);
                cellPedi.setCellValue(Boolean.TRUE.equals(project.getPedido()) ? LANGUAGE_FILE.getString("bYes") : LANGUAGE_FILE.getString("bNo"));
                cellPedi.setCellStyle(setBackgroundStyle((Boolean.TRUE.equals(project.getPedido()) ? SI : NO), workbook));

            }

        } else {
            // Si la lista no contiene iformación imprimimos un msj
            iRow += 2;
            iColumn = 0;
            row = sheet.createRow(iRow);
            row.createCell(iColumn);

            Cell cellMsj = row.createCell(iColumn);
            cellMsj.setCellValue(LANGUAGE_FILE.getString("lNoDataInDatesRangeAndOrConsultParameters"));
            cellMsj.setCellStyle(headers);
        }


    }

    /**
     * metodo para establecer fondo de la celda según estado
     **/
    private CellStyle setBackgroundStyle(String estadoImputacion, Workbook workbook) {
        CellStyle backgroundStyle = workbook.createCellStyle(); // Creación de estilo de celda coloreada
        backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); // Fondo de color sólido
        HSSFWorkbook hwb = new HSSFWorkbook();
        HSSFPalette palette = hwb.getCustomPalette();
        // Colores de fondo
        switch (estadoImputacion) {
            case SI:
                HSSFColor si = palette.findSimilarColor(6, 114, 62);
                short siIndex = si.getIndex();
                backgroundStyle.setFillForegroundColor(siIndex);
                break;
            case NO:
                HSSFColor no = palette.findSimilarColor(220, 129, 2);
                short noIndex = no.getIndex();
                backgroundStyle.setFillForegroundColor(noIndex);
                break;
            default:
                backgroundStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                break;
        }
        return backgroundStyle;
    }
}
