package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.ia.*;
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
import java.util.*;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class ConsultaIAsEstadoValidacionesExcelView extends AbstractXlsxView {

    private static final String PENDIENTE = "Pendiente";
    private static final String VALIDADA = "Validada";

    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {

        /** creamos los estilos **/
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


        List<EstadoValidacionManagerDTO> managerList = new ArrayList<>();
        if (map.containsKey("listaManagers")) {
            managerList = (List<EstadoValidacionManagerDTO>) map.get("listaManagers");
        }

        List<EstadoValidacionRTDTO> rtList = new ArrayList<>();
        if (map.containsKey("listaRTs")) {
            rtList = (List<EstadoValidacionRTDTO>) map.get("listaRTs");
        }


        String fechaInicio = (String) map.get("fechaInicio");

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaEstadoValidacion")); // hoja de Excel
        Row row; // fila

        int iRow = 0; // nº de fila
        int iColumn = 0;  // nº de columna

        // Fecha inicio
        row = sheet.createRow(iRow);
        Cell cellCFIni = row.createCell(iColumn);
        cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDate"));
        cellCFIni.setCellStyle(headerCellStyle);

        Date fechaInicioConsulta = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(fechaInicio);
        java.sql.Date fInicioConsulta = new java.sql.Date(fechaInicioConsulta.getTime());

        Date fechaFinalConuslta = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(fechaInicio);
        java.sql.Date fFinalConsulta = new java.sql.Date(fechaFinalConuslta.getTime());


        Cell cellFIni = row.createCell(1);
        cellFIni.setCellValue(formatter.format(fInicioConsulta));

        // Fecha fin
        iRow++;
        row = sheet.createRow(iRow);
        Cell cellCFFin = row.createCell(iColumn);
        cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
        cellCFFin.setCellStyle(headerCellStyle);

        Cell cellFFin = row.createCell(1);
        cellFFin.setCellValue(formatter.format(fFinalConsulta));

        // Leyenda
        iRow++;
        row = sheet.createRow(iRow);
        Cell cellCEstados = row.createCell(iColumn);
        cellCEstados.setCellValue(LANGUAGE_FILE.getString("tLegend"));
        cellCEstados.setCellStyle(headerCellStyle);

        Cell cellPendiente = row.createCell(1);
        cellPendiente.setCellValue(LANGUAGE_FILE.getString("lPending"));
        cellPendiente.setCellStyle(setBackgroundStyle(PENDIENTE, workbook));

        Cell cellValidada = row.createCell(2);
        cellValidada.setCellValue(LANGUAGE_FILE.getString("lValidated"));
        cellValidada.setCellStyle(setBackgroundStyle(VALIDADA, workbook));


        ////////////////////// TABLA MANAGERS  /////////////////////////
        // título manager
        iRow = iRow + 2;
        row = sheet.createRow(iRow);
        Cell cellManagers = row.createCell(iColumn);
        cellManagers.setCellValue(LANGUAGE_FILE.getString("lManagers"));
        cellManagers.setCellStyle(headers);

        iRow++;
        /** comprobamos que la lista tenga datos antes de imprimirlos **/
        if (!managerList.isEmpty()) {
            //cabeceras
            for (EstadoValidacionManagerDTO manager : managerList) {
                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 0;
                // Código y nombre de manager
                Cell cellManager = row.createCell(iColumn);
                cellManager.setCellValue(manager.getIdCiaEmpleado() + " - " + manager.getNombre());
                cellManager.setCellStyle(headerCellStyle);
                //cabecera de la tabla empleados de manager
                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 0;
                Cell cellCodigoEmp = row.createCell(iColumn);
                cellCodigoEmp.setCellValue(LANGUAGE_FILE.getString("lEmployees"));
                cellCodigoEmp.setCellStyle(headers);

                List<EmpleadoPeriodoDTO> empleados = manager.getEmpleados();
                for (EmpleadoPeriodoDTO empleado : empleados) {
                    iRow++;
                    row = sheet.createRow(iRow);
                    iColumn = 0;
                    //Código y nombre empleado
                    Cell cellEmpleado = row.createCell(iColumn);
                    cellEmpleado.setCellValue(empleado.getIdCiaEmpleado() + " - " + empleado.getNombre());
                    //rellenamos las  fechas
                    List<PeriodoDTO> periodos = empleado.getPeriodos();

                    for (PeriodoDTO periodo : periodos) {
                        iColumn++;
                        String fIni = periodo.getPeriodo().substring(0, 10);
                        String fFin = periodo.getPeriodo().substring(13, 23);
                        Date fInicioUtil = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(fIni);
                        Date fFinUtil = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(fFin);
                        java.sql.Date fInicioManager = new java.sql.Date(fInicioUtil.getTime());
                        java.sql.Date fFinalManager = new java.sql.Date(fFinUtil.getTime());
                        Cell cellPeriodo = row.createCell(iColumn);
                        cellPeriodo.setCellValue(formatter.format(fInicioManager) + " - " + formatter.format(fFinalManager));
                        cellPeriodo.setCellStyle(headers);
                    }
                    //rellenamos los estados de los periodos
                    iRow++;
                    row = sheet.createRow(iRow);
                    iColumn = 1;
                    for (PeriodoDTO periodo : periodos) {
                        Cell cellEstadoPeriodo = row.createCell(iColumn++);
                        cellEstadoPeriodo.setCellValue(periodo.getEstado().equals(Constants.VALIDADA_STR) ? periodo.getEstado() : LANGUAGE_FILE.getString("lPending"));
                        cellEstadoPeriodo.setCellStyle(setBackgroundStyle(periodo.getEstado().equals(Constants.VALIDADA_STR) ? periodo.getEstado() : PENDIENTE, workbook));
                    }
                }

                iRow++;
            }

        } else {
            /**Si está vacia la lista imprimimos un msj indicandolo **/
            iRow++;
            row = sheet.createRow(iRow);
            iColumn = 0;

            Cell cellListaVacia = row.createCell(iColumn);
            cellListaVacia.setCellValue(LANGUAGE_FILE.getString("lNoManagers"));
            cellListaVacia.setCellStyle(headers);
        }

        iRow = iRow + 2;
        ////////////////////// TABLA RESPONSABLES TÉCNICOS  /////////////////////////
        iRow++;
        row = sheet.createRow(iRow);
        iColumn = 0;

        Cell cellRTs = row.createCell(iColumn);
        cellRTs.setCellValue(LANGUAGE_FILE.getString("lRoleFilter1s"));
        cellRTs.setCellStyle(headers);

        iRow++;

        if (!rtList.isEmpty()) {

            for (EstadoValidacionRTDTO rt : rtList) {
                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 0;

                Cell cellRT = row.createCell(iColumn);
                cellRT.setCellValue(rt.getIdCiaEmpleado() + " - " + rt.getNombre());
                cellRT.setCellStyle(headerCellStyle);

                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 0;
                Cell cellCodigoEmp = row.createCell(iColumn);
                cellCodigoEmp.setCellValue(LANGUAGE_FILE.getString("tProjects"));
                cellCodigoEmp.setCellStyle(headers);

                List<ProyectoPeriodoDTO> proyectos = rt.getProyectos();
                for (ProyectoPeriodoDTO proyecto : proyectos) {
                    iRow++;
                    row = sheet.createRow(iRow);
                    iColumn = 0;

                    Cell cellPro = row.createCell(iColumn);
                    cellPro.setCellValue(proyecto.getCodigo() + " - " + proyecto.getNombre());

                    Set<PeriodoDTO> periodos = proyecto.getPeriodos();
                    for (PeriodoDTO periodo : periodos) {
                        iColumn++;
                        Cell cellFechasPro = row.createCell(iColumn);

                        String fIni = periodo.getPeriodo().substring(0, 10);
                        String fFin = periodo.getPeriodo().substring(13, 23);
                        Date fInicioUtil = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(fIni);
                        Date fFinUtil = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY).parse(fFin);
                        java.sql.Date fInicioManager = new java.sql.Date(fInicioUtil.getTime());
                        java.sql.Date fFinalManager = new java.sql.Date(fFinUtil.getTime());
                        row.createCell(iColumn);
                        cellFechasPro.setCellValue(formatter.format(fInicioManager) + " - " + formatter.format(fFinalManager));
                        cellFechasPro.setCellStyle(headers);

                    }
                    iRow++;
                    row = sheet.createRow(iRow);
                    iColumn = 1;

                    for (PeriodoDTO periodo : periodos) {
                        Cell cellEstadoPro = row.createCell(iColumn++);
                        cellEstadoPro.setCellValue(periodo.getEstado().equals(Constants.VALIDADA_STR) ? periodo.getEstado() : LANGUAGE_FILE.getString("lPending"));
                        cellEstadoPro.setCellStyle(setBackgroundStyle(periodo.getEstado().equals(Constants.VALIDADA_STR) ? periodo.getEstado() : PENDIENTE, workbook));

                    }

                }
                iRow++;
            }
        } else {
            /**Si está vacia la lista imprimimos un msj indicandolo **/
            iRow++;
            row = sheet.createRow(iRow);
            iColumn = 0;

            Cell cellListaVacia = row.createCell(iColumn);
            cellListaVacia.setCellValue(LANGUAGE_FILE.getString("lNoRTs"));
            cellListaVacia.setCellStyle(headers);

        }


    }

    private CellStyle setBackgroundStyle(String estadoImputacion, Workbook workbook) {
        CellStyle backgroundStyle = workbook.createCellStyle(); // Creación de estilo de celda coloreada
        backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); // Fondo de color sólido
        HSSFWorkbook hwb = new HSSFWorkbook();
        HSSFPalette palette = hwb.getCustomPalette();
        // Colores de fondo
        switch (estadoImputacion) {
            case PENDIENTE:
                HSSFColor pendiente = palette.findSimilarColor(251, 187, 97);
                short pendienteIndex = pendiente.getIndex();
                backgroundStyle.setFillForegroundColor(pendienteIndex);
                break;
            case VALIDADA:
                HSSFColor validada = palette.findSimilarColor(2, 111, 193);
                short validadaIndex = validada.getIndex();
                backgroundStyle.setFillForegroundColor(validadaIndex);
                break;
            default:
                backgroundStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                break;
        }
        return backgroundStyle;
    }
}
