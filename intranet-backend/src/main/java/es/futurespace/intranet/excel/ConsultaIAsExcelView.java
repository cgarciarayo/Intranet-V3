package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.ia.EmpleadosIaDTO;
import es.futurespace.intranet.dto.ia.ImputacionesProyectoDTO;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.Map;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class ConsultaIAsExcelView extends AbstractXlsxView {

    // ===================== AUXILIARES PARA CONSOLIDADO =====================
    private static class EmployeeAgg {
        String idEmpleado;
        String nombreCompleto;
        String actividad;
        String unidadEjecucion;
        float totalHoras = 0f;
        Map<LocalDate, DayAgg> porDia = new HashMap<>();
    }

    private static class DayAgg {
        float horas;
        int estado; // 1..5
        DayAgg(float horas, int estado) { this.horas = horas; this.estado = estado; }
    }

    private static int prioridadEstado(int estado) {
        switch (estado) {
            case 4: return 5; // Rechazada
            case 5: return 4; // Modificada
            case 1: return 3; // Pendiente
            case 3: return 2; // Validada
            case 2: return 1; // Completada
            default: return 0;
        }
    }
    // ======================================================================

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        Font headerFont = workbook.createFont(); // Creación de fuente de cabecera
        headerFont.setBold(true); // Fuente de cabecera en Negrita
        headerFont.setColor(IndexedColors.BLACK.getIndex()); // Fuente de cabecera en negro

        CellStyle headerCellStyle = workbook.createCellStyle(); // Estilo de celda de cabecera
        headerCellStyle.setFont(headerFont);

        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");

        DataFormat format = workbook.createDataFormat();

        CellStyle cellStyleDate = workbook.createCellStyle();
        cellStyleDate.setDataFormat(format.getFormat("dd.MM.yyyy"));
        cellStyleDate.setFont(headerFont);

        CellStyle cellStyleNumber = workbook.createCellStyle();
        cellStyleNumber.setDataFormat(format.getFormat("###,##0.0#"));

        Map<String, List<ImputacionesProyectoDTO>> contenido = (Map<String, List<ImputacionesProyectoDTO>>) mapAuxiliar.get("contenido");

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaIAs")); // hoja de Excel
        Row row; // fila

        Date dateFechaInicio = (Date) mapAuxiliar.get("fechaInicio");
        Date dateFechaFin = (Date) mapAuxiliar.get("fechaFin");

        if (contenido.isEmpty()) {
            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDate"));

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellStyle(cellStyleDate);
            cellFIni.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellStyle(cellStyleDate);
            cellFFin.setCellValue(formatter.format(dateFechaFin));

            // Sin imputaciones en el rango de fechas
            iRow++;
            row = sheet.createRow(iRow);
            Cell cell = row.createCell(iColumn);
            cell.setCellValue(LANGUAGE_FILE.getString("lNoIAs"));
        } else {
            LocalDate ldFechaInicio = dateFechaInicio.toLocalDate();
            LocalDate ldFechaFin = dateFechaFin.toLocalDate();
            LocalDate ldFechaPuntero;

            String managers = (String) mapAuxiliar.get("managerNames");
            String rTs = (String) mapAuxiliar.get("rTNames");

            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDate"));
            cellCFIni.setCellStyle(cellStyleDate);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
            cellCFFin.setCellStyle(cellStyleDate);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(formatter.format(dateFechaFin));

            if (mapAuxiliar.get("admin") != null) {
                // Managers
                iRow++;
                row = sheet.createRow(iRow);
                Cell cellCManagers = row.createCell(iColumn);
                cellCManagers.setCellValue(LANGUAGE_FILE.getString("lManagers"));
                cellCManagers.setCellStyle(headerCellStyle);

                Cell cellManagers = row.createCell(1);
                cellManagers.setCellValue(managers);

                // Responsables Técnicos
                iRow++;
                row = sheet.createRow(iRow);
                Cell cellCRTs = row.createCell(iColumn);
                cellCRTs.setCellValue(LANGUAGE_FILE.getString("lRoleFilter1s"));
                cellCRTs.setCellStyle(headerCellStyle);

                Cell cellRTs = row.createCell(1);
                cellRTs.setCellValue(rTs);
            }

            // Estados (leyenda)
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCEstados = row.createCell(iColumn);
            cellCEstados.setCellValue(LANGUAGE_FILE.getString("tLegend"));
            cellCEstados.setCellStyle(headerCellStyle);

            Cell cellPendiente = row.createCell(1);
            cellPendiente.setCellValue(LANGUAGE_FILE.getString("lPending"));
            cellPendiente.setCellStyle(setBackgroundStyle(1, workbook));

            Cell cellCompletada = row.createCell(2);
            cellCompletada.setCellValue(LANGUAGE_FILE.getString("lCompletada"));
            cellCompletada.setCellStyle(setBackgroundStyle(2, workbook));

            Cell cellValidada = row.createCell(3);
            cellValidada.setCellValue(LANGUAGE_FILE.getString("lValidated"));
            cellValidada.setCellStyle(setBackgroundStyle(3, workbook));

            Cell cellRechazada = row.createCell(4);
            cellRechazada.setCellValue(LANGUAGE_FILE.getString("lRejected"));
            cellRechazada.setCellStyle(setBackgroundStyle(4, workbook));

            Cell cellModificada = row.createCell(5);
            cellModificada.setCellValue(LANGUAGE_FILE.getString("lModificada"));
            cellModificada.setCellStyle(setBackgroundStyle(5, workbook));

            List<List<ImputacionesProyectoDTO>> listaImputaciones = new ArrayList<>(contenido.values());
            listaImputaciones.sort(Comparator.comparing(
                    lista -> lista.get(0).getIdProyecto()
            ));

            // Imputaciones
            for (List<ImputacionesProyectoDTO> imp : listaImputaciones) {
                // Bloques de proyectos
                iRow = iRow + 3;
                row = sheet.createRow(iRow);
                iColumn = 0;

                Cell cellCProyecto = row.createCell(iColumn);
                cellCProyecto.setCellValue(imp.get(0).getIdProyecto().toString() + " - " + imp.get(0).getNombreProyecto() + " - " + LANGUAGE_FILE.getString("lClient") + ": " + imp.get(0).getCliente());
                cellCProyecto.setCellStyle(headerCellStyle);

                // Cabeceras de cada bloque de proyecto
                iRow++;
                row = sheet.createRow(iRow);
                // Cód. Empleado
                Cell cellCIdEmpleado = row.createCell(iColumn);
                cellCIdEmpleado.setCellValue(LANGUAGE_FILE.getString("lCode"));
                cellCIdEmpleado.setCellStyle(headerCellStyle);
                // Empleado
                iColumn++;
                Cell cellCEmp = row.createCell(iColumn);
                cellCEmp.setCellValue(LANGUAGE_FILE.getString("lEmployee"));
                cellCEmp.setCellStyle(headerCellStyle);
                // Unidad de Ejecución
                iColumn++;
                Cell cellCUnidadEjecucion = row.createCell(iColumn);
                cellCUnidadEjecucion.setCellValue(LANGUAGE_FILE.getString("lEU"));
                cellCUnidadEjecucion.setCellStyle(headerCellStyle);
                // Actividad
                iColumn++;
                Cell cellCActividad = row.createCell(iColumn);
                cellCActividad.setCellValue(LANGUAGE_FILE.getString("lActivity"));
                cellCActividad.setCellStyle(headerCellStyle);
                // Total
                iColumn++;
                Cell cellCTotal = row.createCell(iColumn);
                cellCTotal.setCellValue(LANGUAGE_FILE.getString("hTotal"));
                cellCTotal.setCellStyle(headerCellStyle);
                // Fechas (cabecera)
                iColumn++;
                ldFechaPuntero = ldFechaInicio;
                while (!ldFechaPuntero.isAfter(ldFechaFin)) {
                    Cell cellF = row.createCell(iColumn);
                    String fechaPuntero = formatter.format(java.sql.Date.valueOf(ldFechaPuntero));
                    cellF.setCellValue(fechaPuntero);
                    cellF.setCellStyle(headerCellStyle);
                    cellF.setCellStyle(cellStyleDate);
                    iColumn++;
                    ldFechaPuntero = ldFechaPuntero.plusDays(1);
                }

                // ===================== BEGIN CONSOLIDADO =====================
                // AGRUPAR POR EMPLEADO
                Map<String, EmployeeAgg> agg = new LinkedHashMap<>();
                DateTimeFormatter parserEntrada = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                for (ImputacionesProyectoDTO dto : imp) {
                    EmpleadosIaDTO emp = dto.getEmpleados();

                    String id = emp.getIdCiaEmpleado().toString();
                    String nombre = emp.getNombre() + " " + emp.getPrimerApellido() + " " + emp.getSegundoApellido();
                    String act = emp.getActividad();
                    String ue  = dto.getUnidadEjecucion();

                    //SE ESTABLECE COMO CLAVE DEL LINKEDHASHMAP UNA COMBINACIÓN DE EMPLEADO_ACTIVIDAD
                    String idKey = emp.getIdCiaEmpleado() + "_" + emp.getActividad();

                    EmployeeAgg ea = agg.computeIfAbsent(idKey, k -> {
                        EmployeeAgg x = new EmployeeAgg();
                        x.idEmpleado = id;
                        x.nombreCompleto = nombre;
                        x.actividad = act;
                        x.unidadEjecucion = ue;
                        return x;
                    });

                    Float horasTotales = emp.getHorasTotales();
                    if (horasTotales != null) ea.totalHoras += horasTotales;

                    List<String> fechas = emp.getFechaImputacion();             // "dd/MM/yyyy"
                    List<Pair<Float, Integer>> horas = emp.getHorasImputadas(); // Pair<horas, estado>
                    for (int i = 0; i < fechas.size(); i++) {
                        LocalDate dia = LocalDate.parse(fechas.get(i), parserEntrada);
                        Pair<Float, Integer> par = horas.get(i);
                        float h = par.getFirst();
                        int estado = par.getSecond();

                        DayAgg d = ea.porDia.get(dia);
                        if (d == null) {
                            ea.porDia.put(dia, new DayAgg(h, estado));
                        } else {
                            d.horas += h;
                            if (prioridadEstado(estado) > prioridadEstado(d.estado)) {
                                d.estado = estado;
                            }
                        }
                    }
                }

                // ESCRIBIR UNA FILA POR CADA COMBINACIÓN DE EMPLEADO_ACTIVIDAD
                List<Float> tiempoTotal = new ArrayList<>();
                Map<Integer, Float> tiempoTotalDias = new HashMap<>();

                for (EmployeeAgg ea : agg.values()) {
                    iRow++;
                    row = sheet.createRow(iRow);
                    iColumn = 0;

                    // Cód. Empleado
                    Cell cellEmpleado = row.createCell(iColumn++);
                    cellEmpleado.setCellValue(ea.idEmpleado);

                    // Empleado
                    Cell cellEmp = row.createCell(iColumn++);
                    cellEmp.setCellValue(ea.nombreCompleto);

                    // Unidad de Ejecución
                    Cell cellUnidadEjecucion = row.createCell(iColumn++);
                    cellUnidadEjecucion.setCellValue(ea.unidadEjecucion != null ? ea.unidadEjecucion : "");

                    // Actividad
                    Cell cellActividad = row.createCell(iColumn++);
                    cellActividad.setCellValue(ea.actividad != null ? ea.actividad : "");

                    // Total
                    Cell cellTotal = row.createCell(iColumn++);
                    cellTotal.setCellValue(ea.totalHoras);
                    cellTotal.setCellStyle(cellStyleNumber);
                    tiempoTotal.add(ea.totalHoras);

                    // Horas por día
                    ldFechaPuntero = ldFechaInicio;
                    int k = 0;
                    while (!ldFechaPuntero.isAfter(ldFechaFin)) {
                        Cell cellHoras = row.createCell(iColumn++);
                        cellHoras.setCellStyle(cellStyleNumber);

                        DayAgg d = ea.porDia.get(ldFechaPuntero);
                        float horasDia = (d != null ? d.horas : 0.0f);
                        cellHoras.setCellValue(horasDia);

                        if (d != null) {
                            // colorear según estado agregado del día
                            CellStyle bg = setBackgroundStyle(d.estado, workbook);
                            // Conservar el formato numérico además del fondo
                            bg.setDataFormat(cellStyleNumber.getDataFormat());
                            cellHoras.setCellStyle(bg);
                        }

                        Float sumaHorasDia = tiempoTotalDias.getOrDefault(k, 0.0f);
                        sumaHorasDia += horasDia;
                        tiempoTotalDias.put(k, sumaHorasDia);

                        ldFechaPuntero = ldFechaPuntero.plusDays(1);
                        k++;
                    }
                }

                // Fila de Tiempo total del bloque
                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 3;

                Cell cellCTiempoTotal = row.createCell(iColumn);
                cellCTiempoTotal.setCellValue(LANGUAGE_FILE.getString("lTotalTime"));
                cellCTiempoTotal.setCellStyle(headerCellStyle);
                Float sumaTiempoTotal = 0.0f;
                for (Float aFloat : tiempoTotal) {
                    sumaTiempoTotal += aFloat;
                }
                iColumn++;
                Cell cellTiempoTotal = row.createCell(iColumn);
                cellTiempoTotal.setCellStyle(cellStyleNumber);
                cellTiempoTotal.setCellValue(sumaTiempoTotal);
                iColumn++;
                ldFechaPuntero = ldFechaInicio;
                int k = 0;
                while (!ldFechaPuntero.isAfter(ldFechaFin)) {
                    Cell cellHorasTotalDia = row.createCell(iColumn);
                    cellHorasTotalDia.setCellValue(tiempoTotalDias.getOrDefault(k, 0.0f));
                    cellHorasTotalDia.setCellStyle(cellStyleNumber);
                    iColumn++;
                    ldFechaPuntero = ldFechaPuntero.plusDays(1);
                    k++;
                }
                // ===================== END CONSOLIDADO =====================
            }

            // Auto-size de columnas principales
            for (int c = 0; c < 6; c++) {
                sheet.autoSizeColumn(c);
            }
        }
    }

    // ======= FIX PARA COLORES EN XSSF (sin HSSF/HSSFPalette) =======
    private CellStyle setBackgroundStyle(int idEstadoImputacion, Workbook workbook) {
        CellStyle backgroundStyle = workbook.createCellStyle(); // Estilo de celda coloreada
        backgroundStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND); // Fondo sólido

        java.awt.Color awtColor;
        switch (idEstadoImputacion) {
            case 1: awtColor = new java.awt.Color(251, 187, 97);  break; // Pendiente
            case 2: awtColor = new java.awt.Color(81, 180, 78);   break; // Completada
            case 3: awtColor = new java.awt.Color(2, 111, 193);   break; // Validada
            case 4: awtColor = new java.awt.Color(193, 22, 32);   break; // Rechazada
            case 5: awtColor = new java.awt.Color(198, 201, 38);  break; // Modificada
            default: awtColor = java.awt.Color.WHITE;             break;
        }

        if (workbook instanceof XSSFWorkbook) {
            XSSFColor xssfColor = new XSSFColor(awtColor, new DefaultIndexedColorMap());
            ((XSSFCellStyle) backgroundStyle).setFillForegroundColor(xssfColor);
        } else {
            short idx;
            switch (idEstadoImputacion) {
                case 1: idx = IndexedColors.LIGHT_ORANGE.getIndex(); break;
                case 2: idx = IndexedColors.LIGHT_GREEN.getIndex();  break;
                case 3: idx = IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex(); break;
                case 4: idx = IndexedColors.RED.getIndex();          break;
                case 5: idx = IndexedColors.LIGHT_YELLOW.getIndex(); break;
                default: idx = IndexedColors.WHITE.getIndex();       break;
            }
            backgroundStyle.setFillForegroundColor(idx);
        }
        return backgroundStyle;
    }
}

