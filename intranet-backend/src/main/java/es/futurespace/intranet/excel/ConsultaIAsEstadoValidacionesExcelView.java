package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_JEFE_PROYECTO;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_MANAGER;

@Component
public class ConsultaIAsEstadoValidacionesExcelView extends AbstractXlsxView {

    private static final String PENDIENTE = "Pendiente";
    private static final String VALIDADA = "Validada";

    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {
    /**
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

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

        //Map<String, List<ValidadorDTO>> contenido = (Map<String, List<ValidadorDTO>>) map.get("contenido");

        //List<ValidadorDTO> validadoresList = (List<ValidadorDTO>) map.get("contenido");

        Sheet sheet = workbook.createSheet("Consulta estado de validaciones"); // hoja de Excel
        Row row; // fila

        String fechaInicio = (String) map.get("fechaInicio");
        String fechaFin = (String) map.get("fechaFin");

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

        // Leyenda
        iRow = iRow + 2;
        row = sheet.createRow(iRow);
        Cell cellCEstados = row.createCell(iColumn);
        cellCEstados.setCellValue("Leyenda");
        cellCEstados.setCellStyle(headerCellStyle);

        Cell cellPendiente = row.createCell(1);
        cellPendiente.setCellValue(PENDIENTE);
        cellPendiente.setCellStyle(setBackgroundStyle(PENDIENTE, workbook));

        Cell cellValidada = row.createCell(2);
        cellValidada.setCellValue(VALIDADA);
        cellValidada.setCellStyle(setBackgroundStyle(VALIDADA, workbook));



        // título manager
        iRow = iRow + 2;
        row = sheet.createRow(iRow);
        Cell cellManagers = row.createCell(iColumn);
        cellManagers.setCellValue("MANAGERS");
        cellManagers.setCellStyle(headers);

        ////////////////////////////// CABECERAS DE LA TABLA  DE MANAGERS /////////////////////
        iRow++;
        row = sheet.createRow(iRow);
        iColumn = 0;

        // Código empleado
        Cell cellCIdProyecto = row.createCell(iColumn);
        cellCIdProyecto.setCellValue("Código");
        cellCIdProyecto.setCellStyle(headerCellStyle);

        // Nombre empleado
        iColumn++;
        Cell cellCProyecto = row.createCell(iColumn);
        cellCProyecto.setCellValue("Empleado");
        cellCProyecto.setCellStyle(headerCellStyle);

        //Fechas
        iColumn++;
        for(ValidadorDTO validador : validadoresList){
            for(PeriodoDTO periodo : validador.getPeriodo()){
                Cell cellF = row.createCell(iColumn);
                //cellF.setCellValue(this.formatDate(periodo.getFechaInicio())+" - "+this.formatDate(periodo.getFechaFin()));
                cellF.setCellStyle(headerCellStyle);
                iColumn++;
            }
        }
        // ahora rellenamos las filas de managers
         for(ValidadorDTO validador : validadoresList){
            iRow++;
            row = sheet.createRow(iRow);
            iColumn = 0;
            //Código
            Cell cellCodigo = row.createCell(iColumn);
            cellCodigo.setCellValue(validador.getCodEmp());
            //Empleado
            iColumn++;
            Cell cellEmpleado = row.createCell(iColumn);
            cellEmpleado.setCellValue(validador.getNombre());

            for(PeriodoDTO periodo : validador.getPeriodo()){
                iColumn++;
                Cell cellEstado = row.createCell(iColumn);
                cellEstado.setCellValue(periodo.getEstado().equals("Validada") ? periodo.getEstado() : "Pendiente");
                cellEstado.setCellStyle(setBackgroundStyle(periodo.getEstado().equals("Validada") ? periodo.getEstado() : "Pendiente", workbook));
            }
        }

       // for(ValidadorDTO validador : validadoresList){
            //rol de RT
            CtRoles rt = new CtRoles();
            rt.setIdRol(5);
            rt.setNombre("ROLE_JEFE_PROYECTO");

            if(validador.getRol().contains(rt)){

                // título Responsables Técnicos
                iRow = iRow + 3;
                iColumn = 0;
                row = sheet.createRow(iRow);
                Cell cellRT = row.createCell(iColumn);
                cellRT.setCellValue("RESPONSABLES TÉNICOS");
                cellRT.setCellStyle(headers);

                ////////////////////////////// CABECERAS DE LA TABLA  DE RESPONSABLES TÉCNICOS /////////////////////
                //Periodos
                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 1;

                Cell cellPeriodo = row.createCell(iColumn);
                cellPeriodo.setCellValue("Periodos");
                cellPeriodo.setCellStyle(headerCellStyle);

                // Proyecto
                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 0;

                Cell cellProyecto = row.createCell(iColumn);
                cellProyecto.setCellValue("Proyecto");
                cellProyecto.setCellStyle(headerCellStyle);

                // Fechas
                iColumn++;
                for(ProjectValidationStatusDTO projectos : validador.getProjectsStatus()){

                    for(PeriodoDTO periodo : projectos.getPeriodos()){
                        Cell cellF = row.createCell(iColumn);
                        //cellF.setCellValue(this.formatDate(periodo.getFechaInicio())+" - "+this.formatDate(periodo.getFechaFin()));
                        cellF.setCellStyle(headerCellStyle);
                        iColumn++;
                    }

                }
                    // ahora rellenamos las filas de Responsable Técnico
                for(ProjectValidationStatusDTO projectos : validador.getProjectsStatus()) {
                    iRow++;
                    row = sheet.createRow(iRow);
                    iColumn = 0;

                    //Proyecto
                    Cell cellProject = row.createCell(iColumn);
                    cellProject.setCellValue(projectos.getCodigo() + " - " + projectos.getNombre());

                    //Estados de periodos
                    for (PeriodoDTO periodo : projectos.getPeriodos()) {
                        iColumn++;
                        Cell cellEstado = row.createCell(iColumn);
                        cellEstado.setCellValue(periodo.getEstado().equals("Validada") ? periodo.getEstado() : "Pendiente");
                        cellEstado.setCellStyle(setBackgroundStyle(periodo.getEstado().equals("Validada") ? periodo.getEstado() : "Pendiente", workbook));
                    }

                }

            }
        }




    }

    private CellStyle setBackgroundStyle(String estadoImputacion, Workbook workbook) {
        CellStyle backgroundStyle = workbook.createCellStyle(); // Creación de estilo de celda coloreada
        backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); // Fondo de color sólido
        // Colores de fondo
        switch (estadoImputacion) {
            case PENDIENTE:
                backgroundStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                break;
            case VALIDADA:
                backgroundStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
                break;
            default:
                backgroundStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                break;
        }
        return backgroundStyle;
    }

    //Método para formatear las fechas
    private String formatDate(Date fecha){
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        String result = formato.format(fecha);
        return result;
    }
     **/}
}