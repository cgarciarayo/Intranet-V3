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
import java.util.*;

import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_JEFE_PROYECTO;
import static es.futurespace.intranet.utils.enums.RolesEnum.ROLE_MANAGER;

@Component
public class ConsultaIAsEstadoValidacionesExcelView extends AbstractXlsxView {

    private static final String PENDIENTE = "Pendiente";
    private static final String VALIDADA = "Validada";

    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {

        /** creamos los estilos **/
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

        List<EstadoValidacionManagerDTO> managerList = new ArrayList<>();
        if(map.containsKey("listaManagers")){
            managerList = (List<EstadoValidacionManagerDTO>) map.get("listaManagers");
        }

        List<EstadoValidacionRTDTO> rtList = new ArrayList<>();
        if(map.containsKey("listaRTs")){
            rtList = (List<EstadoValidacionRTDTO>) map.get("listaRTs");
        }


        String fechaInicio = (String) map.get("fechaInicio");
        String fechaFin = (String) map.get("fechaFin");

        Sheet sheet = workbook.createSheet("Consulta estado de validaciones"); // hoja de Excel
        Row row; // fila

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
        iRow++;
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


                ////////////////////// TABLA MANAGERS  /////////////////////////
        // título manager
        iRow = iRow + 2;
        row = sheet.createRow(iRow);
        Cell cellManagers = row.createCell(iColumn);
        cellManagers.setCellValue("MANAGERS");
        cellManagers.setCellStyle(headers);

        iRow++;
        /** comprobamos que la lista tenga datos antes de imprimirlos **/
        if(managerList.size() > 0){
            //cabeceras
            for(EstadoValidacionManagerDTO manager : managerList){
                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 0;
                // Código y nombre de manager
                Cell cellManager = row.createCell(iColumn);
                cellManager.setCellValue(manager.getIdCiaEmpleado()+" - "+manager.getNombre());
                cellManager.setCellStyle(headerCellStyle);
                //cabecera de la tabla empleados de manager
                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 0;
                Cell cellCodigoEmp = row.createCell(iColumn);
                cellCodigoEmp.setCellValue("Empleado(s)");
                cellCodigoEmp.setCellStyle(headers);

                List<EmpleadoPeriodoDTO> empleados = manager.getEmpleados();
                for(EmpleadoPeriodoDTO empleado : empleados){
                    iRow++;
                    row = sheet.createRow(iRow);
                    iColumn = 0;
                    //Código y nombre empleado
                    Cell cellEmpleado = row.createCell(iColumn);
                    cellEmpleado.setCellValue(empleado.getIdCiaEmpleado()+" - "+empleado.getNombre());
                    //rellenamos las  fechas
                    List<PeriodoDTO> periodos = empleado.getPeriodos();

                    for (PeriodoDTO periodo : periodos){
                        iColumn++;
                        Cell cellPeriodo = row.createCell(iColumn);
                        cellPeriodo.setCellValue(periodo.getPeriodo());
                        cellPeriodo.setCellStyle(headers);
                    }
                    //rellenamos los estados de los periodos
                    iRow++;
                    row = sheet.createRow(iRow);
                    iColumn = 1;
                    for (PeriodoDTO periodo : periodos){
                        Cell cellEstadoPeriodo = row.createCell(iColumn++);
                        cellEstadoPeriodo.setCellValue(periodo.getEstado().equals("Validada") ? periodo.getEstado() : "Pendiente");
                        cellEstadoPeriodo.setCellStyle(setBackgroundStyle(periodo.getEstado().equals("Validada") ? periodo.getEstado() : "Pendiente", workbook));
                    }
                }

                iRow++;
            }

        }else{
            /**Si está vacia la lista imprimimos un msj indicandolo **/
            iRow++;
            row = sheet.createRow(iRow);
            iColumn = 0;

            Cell cellListaVacia = row.createCell(iColumn);
            cellListaVacia.setCellValue("NO HA SELECCIONADO MANAGERS O NO HAY DATOS PARA MANAGERS EN EL PERIODO SELECCIONADO");
            cellListaVacia.setCellStyle(headers);
        }

        iRow = iRow+2;
                ////////////////////// TABLA RESPONSABLES TÉCNICOS  /////////////////////////
        iRow++;
        row = sheet.createRow(iRow);
        iColumn = 0;

        Cell cellRTs = row.createCell(iColumn);
        cellRTs.setCellValue("RESPONSABLES TÉCNICOS");
        cellRTs.setCellStyle(headers);

        iRow++;

        if(rtList.size() > 0){

            for(EstadoValidacionRTDTO rt : rtList){
                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 0;

                Cell cellRT = row.createCell(iColumn);
                cellRT.setCellValue(rt.getIdCiaEmpleado()+" - "+rt.getNombre());
                cellRT.setCellStyle(headerCellStyle);

                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 0;
                Cell cellCodigoEmp = row.createCell(iColumn);
                cellCodigoEmp.setCellValue("Proyecto(s)");
                cellCodigoEmp.setCellStyle(headers);

                List<ProyectoPeriodoDTO> proyectos = rt.getProyectos();
                for(ProyectoPeriodoDTO proyecto : proyectos ){
                    iRow++;
                    row = sheet.createRow(iRow);
                    iColumn = 0;

                    Cell cellPro = row.createCell(iColumn);
                    cellPro.setCellValue(proyecto.getCodigo()+" - "+proyecto.getNombre());

                    Set<PeriodoDTO> periodos = proyecto.getPeriodos();
                    for(PeriodoDTO periodo : periodos){
                        iColumn++;
                        Cell cellFechasPro = row.createCell(iColumn);
                        cellFechasPro.setCellValue(periodo.getPeriodo());
                        cellFechasPro.setCellStyle(headers);
                    }
                    iRow++;
                    row = sheet.createRow(iRow);
                    iColumn = 1;

                    for(PeriodoDTO periodo : periodos){
                        Cell cellEstadoPro = row.createCell(iColumn++);
                        cellEstadoPro.setCellValue(periodo.getEstado().equals("Validada") ? periodo.getEstado() : "Pendiente");
                        cellEstadoPro.setCellStyle(setBackgroundStyle(periodo.getEstado().equals("Validada") ? periodo.getEstado() : "Pendiente", workbook));

                    }

                }
                iRow++;
            }
        }else{
            /**Si está vacia la lista imprimimos un msj indicandolo **/
            iRow++;
            row = sheet.createRow(iRow);
            iColumn = 0;

            Cell cellListaVacia = row.createCell(iColumn);
            cellListaVacia.setCellValue("NO HA SELECCIONADO RESPONSABLES TÉCNICOS 0 NO HAY DATOS EN EL PERIODO SELECCIONADO");
            cellListaVacia.setCellStyle(headers);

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
    }
