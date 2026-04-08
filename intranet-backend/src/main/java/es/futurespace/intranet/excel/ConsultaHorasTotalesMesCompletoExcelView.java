package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import es.futurespace.intranet.utils.constants.Constants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import java.awt.*;
import java.awt.Color;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class ConsultaHorasTotalesMesCompletoExcelView extends AbstractXlsxView {
    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        httpServletResponse.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        // Vista de datos
        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        Font datosFont = workbook.createFont();
        datosFont.setBold(true);
        datosFont.setColor(IndexedColors.WHITE.getIndex());

        //Colores de fondo
        //Color Future
        XSSFCellStyle fondoCelda = (XSSFCellStyle) workbook.createCellStyle();
        XSSFColor colorCelda = new XSSFColor(new Color(0,108,183),null);
        fondoCelda.setFillForegroundColor(colorCelda);
        fondoCelda.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        fondoCelda.setFont(datosFont);

        //Color Fines de Semana
        CellStyle fondoFinSemana = workbook.createCellStyle();
        fondoFinSemana.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        fondoFinSemana.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        //Color Vacaciones
        XSSFCellStyle fondoVacaciones = (XSSFCellStyle) workbook.createCellStyle();
        XSSFColor colorFinSemana = new XSSFColor(new Color(250,124,115), null);
        fondoVacaciones.setFillForegroundColor(colorFinSemana);
        fondoVacaciones.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        //Color Festivo
        CellStyle fondoFestivo = workbook.createCellStyle();
        fondoFestivo.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        fondoFestivo.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        //Color Días Future
        XSSFCellStyle fondoDFuture = (XSSFCellStyle) workbook.createCellStyle();
        XSSFColor colorDFuture = new XSSFColor(new Color(110,192,250), null);
        fondoDFuture.setFillForegroundColor(colorDFuture);
        fondoDFuture.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        //Centrado
        CellStyle centrado = workbook.createCellStyle();
        centrado.setAlignment(HorizontalAlignment.CENTER);

        List<AcFichajesHorasTotalesDTO> listaHorasTotales = (List<AcFichajesHorasTotalesDTO>) mapAuxiliar.get("contenido");
        HashMap<Integer, List<Date>> vacacionesEmpleado = (HashMap<Integer, List<Date>>) mapAuxiliar.get("vacaciones");
        HashMap<Integer, Integer> empleadoYOficina = (HashMap<Integer, Integer>) mapAuxiliar.get("empleadoYOficina");
        Map<Integer, Map<LocalDate, Integer>> oficinaFechasPorId = (Map<Integer, Map<LocalDate, Integer>>) mapAuxiliar.get("oficinas");
        Map<Integer, Map<Date, String>> observacionesPorEmpleado = (Map<Integer, Map<Date, String>>) mapAuxiliar.get("observaciones");
        Map<Integer, Map<Date, Integer>> historicoPorEmpleado = (Map<Integer, Map<Date, Integer>>) mapAuxiliar.get("historico");
        Map<Integer, Map<Date, String>> descansoObservacionesPorEmpleado = (Map<Integer, Map<Date, String>>) mapAuxiliar.get("descansoObservaciones");

        java.util.Date fecha = listaHorasTotales.get(0).getFechaInicio();
        LocalDate localDate = null;

        if(fecha != null){
            localDate = ((Date) fecha).toLocalDate();
        }

        String month = localDate.getMonth().getDisplayName(TextStyle.FULL, new Locale("es"));
        String year = String.valueOf(localDate.getYear());
        int mes = localDate.getMonthValue();
        Sheet sheet = workbook.createSheet("Tiempo de conexión - " + mes + "-" + year);
        String monthMayus = month.substring(0,1).toUpperCase() + month.substring(1);

        YearMonth yearMonth = YearMonth.of(localDate.getYear(), mes);
        List<Date> diasDelMes = yearMonth.atDay(1)
                .datesUntil(yearMonth.atEndOfMonth().plusDays(1))
                .map(Date::valueOf)
                .toList();

        int iRow = 0;
        // Fila para cabecera
        Row headerRow = sheet.createRow(iRow);

        //Cabecera mes y año
        Cell cellMes = headerRow.createCell(0);
        cellMes.setCellValue(monthMayus + " " + year);
        cellMes.setCellStyle(headerCellStyle);

        Cell leyenda = headerRow.createCell(3);
        leyenda.setCellValue("Leyenda");
        leyenda.setCellStyle(headerCellStyle);

        Cell leyendaFinSemana = headerRow.createCell(4);
        leyendaFinSemana.setCellValue("Fin de Semana");
        leyendaFinSemana.setCellStyle(fondoFinSemana);

        Cell leyendaVacaciones = headerRow.createCell(5);
        leyendaVacaciones.setCellValue("Vacaciones");
        leyendaVacaciones.setCellStyle(fondoVacaciones);

        Cell leyendaFestivos = headerRow.createCell(6);
        leyendaFestivos.setCellValue("Festivos");
        leyendaFestivos.setCellStyle(fondoFestivo);

        Cell leyendaDFuture = headerRow.createCell(7);
        leyendaDFuture.setCellValue("Día Future");
        leyendaDFuture.setCellStyle(fondoDFuture);

        iRow+=2;

        // Cabeceras de Datos de Empleado
        Row datosRow = sheet.createRow(iRow);
        //idCia
        Cell cellId = datosRow.createCell(0);
        cellId.setCellValue("Código de Empleado");
        cellId.setCellStyle(fondoCelda);
        //Nombre
        Cell nombreEmpleado = datosRow.createCell(1);
        nombreEmpleado.setCellValue("Datos del Empleado");
        nombreEmpleado.setCellStyle(fondoCelda);

        //Ordenar por idCiaEmpleado
        listaHorasTotales.sort(Comparator.comparingInt(AcFichajesHorasTotalesDTO::getIdCiaEmpleado));


        for (AcFichajesHorasTotalesDTO horasTotalesEmpleado : listaHorasTotales) {

            Integer idOficinaEmpleado = empleadoYOficina.get(horasTotalesEmpleado.getIdCiaEmpleado());
            Map<LocalDate, Integer> oficinaFecha = oficinaFechasPorId.get(idOficinaEmpleado);


            iRow++;
            int numCell = 0;

            //Datos
            Row insercionDatos = sheet.createRow(iRow);
            iRow++;
            Row filaTiempoFichaje = sheet.createRow(iRow);
            iRow++;
            Row filaEstados = sheet.createRow(iRow);
            iRow++;
            Row filaTiempoHistorico = sheet.createRow(iRow);
            iRow++;
            Row filaObservaciones =  sheet.createRow(iRow);
            iRow++;
            Row filaObservacionesDescanso = sheet.createRow(iRow);

            Cell idCiaCell = insercionDatos.createCell(numCell);
            idCiaCell.setCellValue(horasTotalesEmpleado.getIdCiaEmpleado());
            numCell++;

            Cell nombreCell = insercionDatos.createCell(numCell);
            nombreCell.setCellValue(horasTotalesEmpleado.getNombreCompleto());
            numCell++;

            Cell tituloFecha = insercionDatos.createCell(numCell);
            tituloFecha.setCellValue("Fecha del fichaje");
            tituloFecha.setCellStyle(fondoCelda);
            Cell tiempoConexion = filaTiempoFichaje.createCell(numCell);
            tiempoConexion.setCellValue("Tiempo de conexión");
            Cell estados = filaEstados.createCell(numCell);
            estados.setCellValue("Estado");
            Cell tiempoConexionHistorico = filaTiempoHistorico.createCell(numCell);
            tiempoConexionHistorico.setCellValue("Tiempo de conexión Histórico");
            Cell tituloObservaciones = filaObservaciones.createCell(numCell);
            tituloObservaciones.setCellValue("Observaciones");
            Cell tituloObservacionesDescanso = filaObservacionesDescanso.createCell(numCell);
            tituloObservacionesDescanso.setCellValue("Observaciones descansos");

            numCell++;
            int iCellDias = numCell;

            // HashMap para realizar comprobación y que los días se coloquen bien para
            // los empleados que no lleven el mes completo en la empresa
            Map<LocalDate, AcFichajesHorasTotales> fichajesDia = new HashMap<>();

            if(horasTotalesEmpleado!=null){
                for (AcFichajesHorasTotales fichajesHoras : horasTotalesEmpleado.getTiempoDia()) {
                    LocalDate ld = fichajesHoras.getFechaJornada().toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate();
                    fichajesDia.put(ld, fichajesHoras);
                }
            }

            boolean esVacaciones = false;
            boolean esFestivo = false;
            boolean esDFuture = false;
            List<Date> listaHorasVacacionesEmpleado = vacacionesEmpleado.get(horasTotalesEmpleado.getIdCiaEmpleado());

            Map<Date, String> listaObservacionesMesEmpleado = new HashMap<>();
            if(observacionesPorEmpleado.containsKey(horasTotalesEmpleado.getIdCiaEmpleado())){
                listaObservacionesMesEmpleado = observacionesPorEmpleado.get(horasTotalesEmpleado.getIdCiaEmpleado());
            }

            Map<Date, Integer> listaFichajeHistoricoEmpleado = new HashMap<>();
            if(historicoPorEmpleado.containsKey(horasTotalesEmpleado.getIdCiaEmpleado())){
                listaFichajeHistoricoEmpleado = historicoPorEmpleado.get(horasTotalesEmpleado.getIdCiaEmpleado());
            }

            Map<Date, String> listaObservacionesDescansoEmpleado = new HashMap<>();
            if (descansoObservacionesPorEmpleado.containsKey(horasTotalesEmpleado.getIdCiaEmpleado())) {
                listaObservacionesDescansoEmpleado = descansoObservacionesPorEmpleado.get(horasTotalesEmpleado.getIdCiaEmpleado());
            }

            int totalSemanaSegundos = 0;
            int columnaExtra = 0;
            for (int i = 0; i < diasDelMes.size(); i++) {
                esVacaciones = false;
                esFestivo = false;
                esDFuture = false;

                LocalDate fechaIteracion = diasDelMes.get(i).toLocalDate();
                if(listaHorasVacacionesEmpleado != null && listaHorasVacacionesEmpleado.contains(Date.valueOf(fechaIteracion))){
                    esVacaciones = true;
                }

                if (oficinaFecha != null && oficinaFecha.containsKey(fechaIteracion)) {
                    Integer tipoDia = oficinaFecha.get(fechaIteracion);
                    if (tipoDia == 1) {
                        esDFuture = true;
                    } else if (tipoDia == 2) {
                        esFestivo = true;
                    }
                }

                int columna = iCellDias + i + columnaExtra;
                int diaDeLaSemana = diasDelMes.get(i).toLocalDate().getDayOfWeek().getValue();

                // Buscar si hay fichaje para ese día
                AcFichajesHorasTotales fichaje = fichajesDia.get(fechaIteracion);

                // Crear celda habiendo tenido en cuenta la posición del día.
                Cell fechaFichaje = insercionDatos.createCell(columna);
                Cell tiempoFichaje = filaTiempoFichaje.createCell(columna);
                Cell estadoFichaje = filaEstados.createCell(columna);
                Cell tiempoFichajeHistorico = filaTiempoHistorico.createCell(columna);
                Cell observacionesFichaje = filaObservaciones.createCell(columna);
                Cell observacionesDescansoFichaje = filaObservacionesDescanso.createCell(columna);

                fechaFichaje.setCellValue(formatter.format(diasDelMes.get(i)));
                if(esVacaciones){
                    fechaFichaje.setCellStyle(fondoVacaciones);
                }
                if(esFestivo){
                    fechaFichaje.setCellStyle(fondoFestivo);
                }
                if(esDFuture){
                    fechaFichaje.setCellStyle(fondoDFuture);
                }


                if (fichaje != null) {
                    totalSemanaSegundos += fichaje.getTiempoTotal();

                    //Observaciones
                    String observacion = listaObservacionesMesEmpleado.get(fechaIteracion);
                    if (observacion != null) {
                        observacionesFichaje.setCellValue(observacion);
                    }

                    //Observaciones descansos
                    String observacionDescanso = listaObservacionesDescansoEmpleado.get(fechaIteracion);
                    if (observacionDescanso != null) {
                        observacionesDescansoFichaje.setCellValue(observacionDescanso);
                    }

                    //Historico diario
                    Integer historico = listaFichajeHistoricoEmpleado.get(fechaIteracion);
                    if (historico != null) {
                        estadoFichaje.setCellValue("Corrección manual usuario");
                        tiempoFichajeHistorico.setCellValue(calculateHyM(historico));
                    }else{
                        if(fichaje.getEstado().getIdEstadoFichaje() == 4){
                            estadoFichaje.setCellValue("Alta manual usuario");
                        }else{
                            estadoFichaje.setCellValue("Sistema");
                        }
                    }

                    boolean esDiaEspecial = esVacaciones || esFestivo || esDFuture || diaDeLaSemana == 6 || diaDeLaSemana == 7;

                    if (esDiaEspecial && fichaje.getTiempoTotal() == 0) {
                        tiempoFichaje.setCellValue("-");
                        estadoFichaje.setCellValue("-");
                    }else{
                        tiempoFichaje.setCellValue(calculateHyM(fichaje.getTiempoTotal()));
                    }

                } else {
                    tiempoFichaje.setCellValue("-");
                    tiempoFichaje.setCellStyle(centrado);
                    estadoFichaje.setCellValue("-");
                    estadoFichaje.setCellStyle(centrado);
                }


                boolean finDeSemana = fechaIteracion.getDayOfWeek().getValue() == 7;
                boolean ultimoDiaMes = i == diasDelMes.size() - 1;

                if (finDeSemana || ultimoDiaMes) {

                    int columnaSemana = columna + 1;

                    Cell tituloSemana = insercionDatos.createCell(columnaSemana);
                    tituloSemana.setCellValue("Fichaje semanal");
                    tituloSemana.setCellStyle(fondoCelda);

                    Cell valorSemana = filaTiempoFichaje.createCell(columnaSemana);
                    valorSemana.setCellValue(calculateHyM(totalSemanaSegundos));
                    valorSemana.setCellStyle(centrado);

                    totalSemanaSegundos = 0;
                    columnaExtra++;

                }

                if( diaDeLaSemana == 6 || diaDeLaSemana == 7){
                    fechaFichaje.setCellStyle(fondoFinSemana);
                }
            }

            int columnaFinal = iCellDias + diasDelMes.size() + columnaExtra;
            Cell tituloTiempoTotal = insercionDatos.createCell(columnaFinal);
            tituloTiempoTotal.setCellValue("Tiempo total");
            tituloTiempoTotal.setCellStyle(fondoCelda);

            Cell tiempoTotal = filaTiempoFichaje.createCell(columnaFinal);
            tiempoTotal.setCellValue(calculateHyM(horasTotalesEmpleado.getTiempoTotal()));

            iRow++;
        }


        //Ajustar el ancho de la celda al texto más largo en la columna
        // Ajustar columnas iniciales
        sheet.autoSizeColumn(0);
        sheet.setColumnWidth(1, 8000);
        sheet.autoSizeColumn(2);

        // Ajustar todas las columnas con margen extra
        Row lastRow = sheet.getRow(sheet.getLastRowNum());
        int numCols = lastRow.getLastCellNum() + 1;

        for (int i = 3; i <= numCols; i++) {
            int currentWidth = 4000;
            sheet.setColumnWidth(i, currentWidth);
        }


    }

    private String calculateHyM(Integer tiempo) {
        int h;
        int m;
        String horas;
        String minutos;
        h = tiempo / 3600;
        m = (tiempo % 3600) / 60;
        if (h < 10) horas = "0" + h;
        else horas = Integer.toString(h);
        if (m < 10) minutos = "0" + m;
        else minutos = Integer.toString(m);

        return horas + ":" + minutos;
    }
}
