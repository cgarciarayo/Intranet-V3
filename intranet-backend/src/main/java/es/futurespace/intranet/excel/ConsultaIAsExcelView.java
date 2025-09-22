package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.ia.EmpleadosIaDTO;
import es.futurespace.intranet.dto.ia.ImputacionesProyectoDTO;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class ConsultaIAsExcelView extends AbstractXlsxView {

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        Font headerFont = workbook.createFont(); // Creación de fuente de cabecera
        headerFont.setBold(true); // Fuente de cabecera en Negrita
        headerFont.setColor(IndexedColors.BLACK.getIndex()); // Fuente de cabecera en azul
        CellStyle headerCellStyle = workbook.createCellStyle(); // Creación de estilo de celda de cabecera
        headerCellStyle.setFont(headerFont); // Estilo de celda de cabecera con fuente de cabecera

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

            // Estados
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

            Collection<List<ImputacionesProyectoDTO>> listaImputaciones = contenido.values();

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
                // Datos
                iColumn++;
                List<Float> tiempoTotal = new ArrayList<>();
                Map<Integer, Float> tiempoTotalDias = new HashMap<>();
                // Fechas
                ldFechaPuntero = ldFechaInicio;
                while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {
                    Cell cellF = row.createCell(iColumn);
                    String fechaPuntero = formatter.format(java.sql.Date.valueOf(ldFechaPuntero.toString()));
                    cellF.setCellValue(fechaPuntero);
                    cellF.setCellStyle(headerCellStyle);
                    cellF.setCellStyle(cellStyleDate);
                    iColumn++;
                    ldFechaPuntero = ldFechaPuntero.plusDays(1);
                }
                for (ImputacionesProyectoDTO imputacionesProyectoDTO : imp) {
                    iRow++;
                    row = sheet.createRow(iRow);
                    iColumn = 0;
                    // Cód. Empleado
                    Cell cellEmpleado = row.createCell(iColumn);
                    cellEmpleado.setCellValue(imputacionesProyectoDTO.getEmpleados().getIdCiaEmpleado().toString());
                    // Empleado
                    iColumn++;
                    EmpleadosIaDTO empleado = imputacionesProyectoDTO.getEmpleados();
                    Cell cellEmp = row.createCell(iColumn);
                    cellEmp.setCellValue(empleado.getNombre() + " " +
                            empleado.getPrimerApellido() + " " +
                            empleado.getSegundoApellido());
                    // Unidad de Ejecución
                    iColumn++;
                    Cell cellUnidadEjecucion = row.createCell(iColumn);
                    cellUnidadEjecucion.setCellValue(imputacionesProyectoDTO.getUnidadEjecucion());
                    // Actividad
                    iColumn++;
                    Cell cellActividad = row.createCell(iColumn);
                    cellActividad.setCellValue(empleado.getActividad());
                    // Total
                    iColumn++;
                    Cell cellTotal = row.createCell(iColumn);
                    Float horasTotales = empleado.getHorasTotales();
                    cellTotal.setCellValue(horasTotales);
                    cellTotal.setCellStyle(cellStyleNumber);
                    tiempoTotal.add(horasTotales);
                    // Horas imputadas
                    iColumn++;
                    ldFechaPuntero = ldFechaInicio;

                    //Listas de fecha y horas, que posteriormente vamos a ordenar
                    List<String> fechaImputacion = empleado.getFechaImputacion();
                    List<Pair<Float, Integer>> horasImputadas = empleado.getHorasImputadas();

                    //Lista conjunta de fecha y horas para que la ordenación sea la misma en ambos casos
                    List<Map.Entry<String, Pair<Float,Integer>>> imputaciones = new ArrayList<>();
                    for(int i=0; i < fechaImputacion.size(); i++){
                        imputaciones.add(new AbstractMap.SimpleEntry<>(fechaImputacion.get(i), horasImputadas.get(i)));
                    }

                    // Ordenación del listado de fechas y horas, para que todas se inserten bien en el Excel
                    DateTimeFormatter formaFechas = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    imputaciones.sort(Comparator.comparing(fecha -> LocalDate.parse(fecha.getKey(), formaFechas)));

                    //Listas donde se añadirán los registros de fechas y horas ya ordenados.
                    List<String> fechasOrdenadas = new ArrayList<>();
                    List<Pair<Float, Integer>> horasOrdenadas = new ArrayList<>();

                    for (Map.Entry<String, Pair<Float,Integer>> entry : imputaciones) {
                        fechasOrdenadas.add(entry.getKey());
                        horasOrdenadas.add(entry.getValue());
                    }

                    // Formateo de fechas para la comparación con fechaPuntero (formato dd.MM.yyyy)
                    fechasOrdenadas.replaceAll(s -> s.replace("/", "."));

                    int j = 0;
                    int k = 0;
                    while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {
                        String fechaPuntero = formatter.format(Date.valueOf(ldFechaPuntero.toString()));
                        float horasDia;
                        Cell cellHoras = row.createCell(iColumn);
                        cellHoras.setCellStyle(cellStyleNumber);
                        if (j < fechasOrdenadas.size() && fechaPuntero.equals(fechasOrdenadas.get(j))) {
                            Pair<Float, Integer> horasImputadasDia = horasOrdenadas.get(j);
                            horasDia = horasImputadasDia.getFirst();
                            cellHoras.setCellValue(horasDia);
                            cellHoras.setCellStyle(setBackgroundStyle(horasImputadasDia.getSecond(), workbook));
                            j++;
                        } else {
                            horasDia = 0.0f;
                            cellHoras.setCellValue(horasDia);
                        }
                        Float sumaHorasDia = tiempoTotalDias.get(k);
                        if (null == sumaHorasDia) sumaHorasDia = 0.0f;
                        sumaHorasDia += horasDia;
                        tiempoTotalDias.put(k, sumaHorasDia);
                        iColumn++;
                        ldFechaPuntero = ldFechaPuntero.plusDays(1);
                        k++;
                    }
                }
                // Tiempo total
                iRow++;
                row = sheet.createRow(iRow);
                iColumn = 3;

                Cell cellCTiempoTotal = row.createCell(iColumn);
                cellCTiempoTotal.setCellValue(LANGUAGE_FILE.getString("lTotalTime"));
                cellCTiempoTotal.setCellStyle(headerCellStyle);
                // Suma de horas totales
                Float sumaTiempoTotal = 0.0f;
                for (Float aFloat : tiempoTotal) {
                    sumaTiempoTotal += aFloat;
                }
                iColumn++;
                Cell cellTiempoTotal = row.createCell(iColumn);
                cellTiempoTotal.setCellStyle(cellStyleNumber);
                cellTiempoTotal.setCellValue(sumaTiempoTotal);
                // Horas por día
                iColumn++;
                ldFechaPuntero = ldFechaInicio;
                int k = 0;
                while (ldFechaPuntero.isBefore(ldFechaFin.plusDays(1))) {
                    Cell cellHorasTotalDia = row.createCell(iColumn);
                    cellHorasTotalDia.setCellValue(tiempoTotalDias.get(k));
                    cellHorasTotalDia.setCellStyle(cellStyleNumber);
                    iColumn++;
                    ldFechaPuntero = ldFechaPuntero.plusDays(1);
                    k++;
                }
            }
        }
    }

    private CellStyle setBackgroundStyle(int idEstadoImputacion, Workbook workbook) {
        CellStyle backgroundStyle = workbook.createCellStyle(); // Creación de estilo de celda coloreada
        backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); // Fondo de color sólido
        HSSFWorkbook hwb = new HSSFWorkbook();
        HSSFPalette palette = hwb.getCustomPalette();
        // Colores de fondo
        switch (idEstadoImputacion) {
            case 1:
                HSSFColor pendiente = palette.findSimilarColor(251, 187, 97);
                short pendienteIndex = pendiente.getIndex();
                backgroundStyle.setFillForegroundColor(pendienteIndex);
                break;
            case 2:
                HSSFColor completada = palette.findSimilarColor(81, 180, 78);
                short completadaIndex = completada.getIndex();
                backgroundStyle.setFillForegroundColor(completadaIndex);
                break;
            case 3:
                HSSFColor validada = palette.findSimilarColor(2, 111, 193);
                short validadaIndex = validada.getIndex();
                backgroundStyle.setFillForegroundColor(validadaIndex);
                break;
            case 4:
                HSSFColor rechazada = palette.findSimilarColor(193, 22, 32);
                short rechazadaIndex = rechazada.getIndex();
                backgroundStyle.setFillForegroundColor(rechazadaIndex);
                break;
            case 5:
                HSSFColor modificada = palette.findSimilarColor(198, 201, 38);
                short modificadaIndex = modificada.getIndex();
                backgroundStyle.setFillForegroundColor(modificadaIndex);
                break;
            default:
                backgroundStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
                break;
        }
        return backgroundStyle;
    }
}
