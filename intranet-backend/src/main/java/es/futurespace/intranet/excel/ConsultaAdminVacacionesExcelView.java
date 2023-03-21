package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.vacaciones.SolicitudesVacacionesDTO;
import es.futurespace.intranet.dto.vacaciones.VacacionesEmpleadoDTO;
import es.futurespace.intranet.dto.vacaciones.ValidacionesVacacionesDTO;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class ConsultaAdminVacacionesExcelView extends AbstractXlsxView {

    /* Constantes de clase */
    private static final String PENDIENTE = "Pendiente";
    private static final String COMPLETADA = "Completada";
    private static final String VALIDADA = "Validada";
    private static final String RECHAZADA = "Rechazada";
    private static final String DISFRUTADA = "Disfrutada";
    private static final String CANCELADA = "Cancelada";

    private int iRow;
    private int iHeader;
    private Sheet sheet;
    private Row headerRow;
    private String[] cFechas;
    private String[] cEmpleado;

    private static final String PROYECTOS = "proyectos";

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook,
                                      HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        // Cabeceras
        Row row;
        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLUE.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);


        cFechas = new String[]{LANGUAGE_FILE.getString("lStartDate"), LANGUAGE_FILE.getString("lEndDate")};
        cEmpleado = new String[]{LANGUAGE_FILE.getString("lCodeEmployee"), LANGUAGE_FILE.getString("lName"),
                LANGUAGE_FILE.getString("lSurnames"), LANGUAGE_FILE.getString("lManager"),
                LANGUAGE_FILE.getString("hTotal")};
        String noHolidays = LANGUAGE_FILE.getString("lNoHolidays");
        // Vista de datos


        List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> listaSolicitudes = (List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>>) mapAuxiliar
                .get("contenido");

        sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaVacaciones"));
        if (listaSolicitudes.isEmpty()) {
            headerRow = sheet.createRow(0);
            Cell cell = headerRow.createCell(0);
            cell.setCellValue(noHolidays);
        } else {

            if (!mapAuxiliar.containsKey(PROYECTOS)) {
                mapAuxiliar.put(PROYECTOS, null);
            }

            crearCabeceras(sheet, headerCellStyle, listaSolicitudes, (String) mapAuxiliar.get("estado"),
                    (List<String>) mapAuxiliar.get(PROYECTOS));

            for (Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>> par : listaSolicitudes) {
                row = sheet.createRow(5);
                Cell cellCEstados = row.createCell(0);
                cellCEstados.setCellValue(LANGUAGE_FILE.getString("tLegend"));
                cellCEstados.setCellStyle(headerCellStyle);

                Cell cellPendiente = row.createCell(1);
                cellPendiente.setCellValue(LANGUAGE_FILE.getString("lPending"));
                cellPendiente.setCellStyle(setBackgroundStyle(PENDIENTE, workbook));

                Cell cellCompletada = row.createCell(2);
                cellCompletada.setCellValue(LANGUAGE_FILE.getString("lCompletada"));
                cellCompletada.setCellStyle(setBackgroundStyle(COMPLETADA, workbook));

                Cell cellValidada = row.createCell(3);
                cellValidada.setCellValue(LANGUAGE_FILE.getString("lValidated"));
                cellValidada.setCellStyle(setBackgroundStyle(VALIDADA, workbook));

                Cell cellRechazada = row.createCell(4);
                cellRechazada.setCellValue(LANGUAGE_FILE.getString("lRejected"));
                cellRechazada.setCellStyle(setBackgroundStyle(RECHAZADA, workbook));


                Cell cellCancelada = row.createCell(5);
                cellCancelada.setCellValue(LANGUAGE_FILE.getString("lCancelled"));
                cellCancelada.setCellStyle(setBackgroundStyle(CANCELADA, workbook));

                Cell cellDisfrutada = row.createCell(6);
                cellDisfrutada.setCellValue(LANGUAGE_FILE.getString("lEnjoyed"));
                cellDisfrutada.setCellStyle(setBackgroundStyle(DISFRUTADA, workbook));

                iHeader = 5;
                Date dateFechaPuntero = par.getSecond().get(0).getFechaInicio();
                Date dateFechaFin = par.getSecond().get(0).getFechaFin();
                LocalDate ldFechaPuntero = dateFechaPuntero.toLocalDate();
                LocalDate ldFechaFin = dateFechaFin.toLocalDate();

                iRow++;
                Row empleadoRow = sheet.createRow(iRow);
                empleadoRow.createCell(0).setCellValue(par.getFirst().getIdCiaEmpleado());
                empleadoRow.createCell(1).setCellValue(par.getFirst().getNombre());
                empleadoRow.createCell(2)
                        .setCellValue(par.getFirst().getPrimerApellido() + " " + par.getFirst().getSegundoApellido());
                empleadoRow.createCell(3)
                        .setCellValue(par.getFirst().getManager().getNombre() + " "
                                + par.getFirst().getManager().getPrimerApellido() + " "
                                + par.getFirst().getManager().getSegundoApellido());

                int iCelda = 5;
                int conTotal = 0;

                while (ldFechaPuntero.isBefore(ldFechaFin)) {

                    // Cabecera con la fecha
                    Cell cellF = headerRow.createCell(iHeader);
                    cellF.setCellValue(formatter.format(java.sql.Date.valueOf(ldFechaPuntero)));
                    cellF.setCellStyle(headerCellStyle);
                    Cell empleadoCell = empleadoRow.createCell(iCelda);
                    empleadoCell.setCellValue("0");
                    iHeader++;

                    // Crear una instancia de CellStyle
                    CellStyle estiloCelda = workbook.createCellStyle();

                    // Establecer el color de fondo gris para los fines de semana

                        if (ldFechaPuntero.getDayOfWeek() == DayOfWeek.SATURDAY || ldFechaPuntero.getDayOfWeek() == DayOfWeek.SUNDAY) {
                            estiloCelda.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                            estiloCelda.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                        }
                        else {
                            estiloCelda.setFillForegroundColor(IndexedColors.WHITE.getIndex());
                        }
                        empleadoCell.setCellStyle(estiloCelda);
                    iCelda++;
                    // Celdas con 1 ó 0
                    for (ValidacionesVacacionesDTO dto : par.getSecond()) {
                        for (VcPeriodosVacaciones per : dto.getPeriodosVacaciones()) {
                            if ((ldFechaPuntero.isAfter(per.getFechaInicio().toLocalDate()) ||
                                    ldFechaPuntero.isEqual(per.getFechaInicio().toLocalDate())) &&
                                    (ldFechaPuntero.isBefore(per.getFechaFin().toLocalDate()) ||
                                            ldFechaPuntero.isEqual(per.getFechaFin().toLocalDate()))) {
                                empleadoCell.setCellValue("1");
                                empleadoCell.setCellStyle(getBackgroundStyle(dto.getSolicitudesVacaciones(), workbook));
                            }
                        }
                    }
                    if (empleadoCell.getStringCellValue().equals("1"))
                        conTotal += 1;
                    ldFechaPuntero = ldFechaPuntero.plusDays(1);
                }
                // Total
                empleadoRow.createCell(4).setCellValue(conTotal);
            }
        }
    }

    private void crearCabeceras(Sheet sheet, CellStyle headerCellStyle, List<Pair<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> listaSolicitudes, String estado, List<String> proyectos) {
        iRow = 0;
        iHeader = 0;
        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");
        // Filas de la cabecera
        headerRow = sheet.createRow(iRow);
        // Fecha inicio
        Cell cellFi = headerRow.createCell(iHeader);
        cellFi.setCellValue(cFechas[0]);
        cellFi.setCellStyle(headerCellStyle);
        headerRow.createCell(1).setCellValue(formatter.format(listaSolicitudes.get(0).getSecond().get(0).getFechaInicio()));

        // Fecha fin
        iRow++;
        headerRow = sheet.createRow(iRow);

        Cell cellFf = headerRow.createCell(iHeader);
        cellFf.setCellValue(cFechas[1]);
        cellFf.setCellStyle(headerCellStyle);
        headerRow.createCell(1).setCellValue(formatter.format(listaSolicitudes.get(0).getSecond().get(0).getFechaFin()));

        // Estado
        iRow++;
        headerRow = sheet.createRow(iRow);

        Cell cellEstado = headerRow.createCell(iHeader);
        cellEstado.setCellValue(LANGUAGE_FILE.getString("lState"));
        cellEstado.setCellStyle(headerCellStyle);
        logger.debug(estado);
        headerRow.createCell(1).setCellValue(estado);

        // Proyectos
        if (proyectos != null) {
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellProyectos = headerRow.createCell(iHeader);
            cellProyectos.setCellValue(LANGUAGE_FILE.getString("lProjects"));
            cellProyectos.setCellStyle(headerCellStyle);
            int i = 1;
            for (String proyecto : proyectos) {
                headerRow.createCell(i).setCellValue(proyecto);
                i++;
            }
        }

        iRow++;
        headerRow = sheet.createRow(iRow);
        // Código empleado
        Cell cellId = headerRow.createCell(iHeader);
        cellId.setCellValue(cEmpleado[0]);
        cellId.setCellStyle(headerCellStyle);
        iHeader++;

        // Nombre
        Cell cellN = headerRow.createCell(iHeader);
        cellN.setCellValue(cEmpleado[1]);
        cellN.setCellStyle(headerCellStyle);
        iHeader++;

        // Apellidos
        Cell cellA = headerRow.createCell(iHeader);
        cellA.setCellValue(cEmpleado[2]);
        cellA.setCellStyle(headerCellStyle);
        iHeader++;

        // Manager
        Cell cellMan = headerRow.createCell(iHeader);
        cellMan.setCellValue(cEmpleado[3]);
        cellMan.setCellStyle(headerCellStyle);
        iHeader++;

        // Total
        Cell cellT = headerRow.createCell(iHeader);
        cellT.setCellValue(cEmpleado[4]);
        cellT.setCellStyle(headerCellStyle);
    }

    private CellStyle getBackgroundStyle(SolicitudesVacacionesDTO solicitud, Workbook workbook) {
        Font imputFont;
        CellStyle backgroundStyle = workbook.createCellStyle();
        imputFont = workbook.createFont();
        HSSFWorkbook hwb = new HSSFWorkbook();
        HSSFPalette palette = hwb.getCustomPalette();
        switch (solicitud.getEstadoVacaciones().getEstado()) {
            case PENDIENTE:
                imputFont.setColor(IndexedColors.BLACK.getIndex());
                HSSFColor pendiente = palette.findSimilarColor(251, 187, 97);
                short pendienteIndex = pendiente.getIndex();
                backgroundStyle.setFillForegroundColor(pendienteIndex);
                backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND));
                break;
            case DISFRUTADA:
            case COMPLETADA:
                imputFont.setColor(IndexedColors.BLACK.getIndex());
                HSSFColor completada = palette.findSimilarColor(81, 180, 78);
                short completadaIndex = completada.getIndex();
                backgroundStyle.setFillForegroundColor(completadaIndex);
                backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND));
                break;
            case VALIDADA:
                imputFont.setColor(IndexedColors.BLACK.getIndex());
                HSSFColor validada = palette.findSimilarColor(2, 111, 193);
                short validadaIndex = validada.getIndex();
                backgroundStyle.setFillForegroundColor(validadaIndex);
                backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND));
                break;
            case RECHAZADA:
                imputFont.setColor(IndexedColors.BLACK.getIndex());
                HSSFColor rechazada = palette.findSimilarColor(193, 22, 32);
                short rechazadaIndex = rechazada.getIndex();
                backgroundStyle.setFillForegroundColor(rechazadaIndex);
                backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND));
                break;
            case CANCELADA:
                imputFont.setColor(IndexedColors.BLACK.getIndex());
                HSSFColor modificada = palette.findSimilarColor(198, 201, 38);
                short modificadaIndex = modificada.getIndex();
                backgroundStyle.setFillForegroundColor(modificadaIndex);
                backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND));
                break;
            default:
                imputFont.setColor(IndexedColors.BLACK.getIndex());
                break;
        }
        backgroundStyle.setFont(imputFont);
        return backgroundStyle;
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
            case DISFRUTADA:
            case COMPLETADA:
                HSSFColor completada = palette.findSimilarColor(81, 180, 78);
                short completadaIndex = completada.getIndex();
                backgroundStyle.setFillForegroundColor(completadaIndex);
                break;
            case VALIDADA:
                HSSFColor validada = palette.findSimilarColor(2, 111, 193);
                short validadaIndex = validada.getIndex();
                backgroundStyle.setFillForegroundColor(validadaIndex);
                break;
            case RECHAZADA:
                HSSFColor rechazada = palette.findSimilarColor(193, 22, 32);
                short rechazadaIndex = rechazada.getIndex();
                backgroundStyle.setFillForegroundColor(rechazadaIndex);
                break;
            case CANCELADA:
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
