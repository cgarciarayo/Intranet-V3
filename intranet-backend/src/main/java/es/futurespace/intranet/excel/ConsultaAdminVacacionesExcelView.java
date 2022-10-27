package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.vacaciones.SolicitudesVacacionesDTO;
import es.futurespace.intranet.dto.vacaciones.VacacionesEmpleadoDTO;
import es.futurespace.intranet.dto.vacaciones.ValidacionesVacacionesDTO;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import java.util.AbstractMap;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.Constants.LANGUAGE_FILE;

@Component
public class ConsultaAdminVacacionesExcelView extends AbstractXlsxView {

    private int iRow;
    private int iHeader;
    private Sheet sheet;
    private Row headerRow;
    private String[] cFechas;
    private String[] cEmpleado;

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook,
            HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        // Cabeceras
        cFechas = new String[] { LANGUAGE_FILE.getString("lStartDate"), LANGUAGE_FILE.getString("lEndDate") };
        cEmpleado = new String[] { LANGUAGE_FILE.getString("lCodeEmployee"), LANGUAGE_FILE.getString("lName"),
                LANGUAGE_FILE.getString("lSurnames"), LANGUAGE_FILE.getString("lManager"),
                LANGUAGE_FILE.getString("hTotal") };
        String noHolidays = LANGUAGE_FILE.getString("lNoHolidays");
        // Vista de datos
        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLUE.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<AbstractMap.SimpleEntry<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> listaSolicitudes = (List<AbstractMap.SimpleEntry<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>>) mapAuxiliar
                .get("contenido");

        sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaVacaciones"));
        if (listaSolicitudes.isEmpty()) {
            headerRow = sheet.createRow(0);
            Cell cell = headerRow.createCell(0);
            cell.setCellValue(noHolidays);
        } else {
            if (!mapAuxiliar.containsKey("proyectos")) {
                mapAuxiliar.put("proyectos", null);
            }
            crearCabeceras(sheet, headerCellStyle, listaSolicitudes, (String) mapAuxiliar.get("estado"),
                    (List<String>) mapAuxiliar.get("proyectos"));

            for (AbstractMap.SimpleEntry<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>> par : listaSolicitudes) {
                iHeader = 5;
                Date dateFechaPuntero = par.getValue().get(0).getFechaInicio();
                Date dateFechaFin = par.getValue().get(0).getFechaFin();
                LocalDate ldFechaPuntero = dateFechaPuntero.toLocalDate();
                LocalDate ldFechaFin = dateFechaFin.toLocalDate();

                iRow++;
                Row empleadoRow = sheet.createRow(iRow);
                empleadoRow.createCell(0).setCellValue(par.getKey().getIdCiaEmpleado());
                empleadoRow.createCell(1).setCellValue(par.getKey().getNombre());
                empleadoRow.createCell(2)
                        .setCellValue(par.getKey().getPrimerApellido() + " " + par.getKey().getSegundoApellido());
                empleadoRow.createCell(3)
                        .setCellValue(par.getKey().getManager().getNombre() + " "
                                + par.getKey().getManager().getPrimerApellido() + " "
                                + par.getKey().getManager().getSegundoApellido());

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

                    iCelda++;
                    // Celdas con 1 ó 0
                    for (ValidacionesVacacionesDTO dto : par.getValue()) {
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

    private void crearCabeceras(Sheet sheet, CellStyle headerCellStyle, List<AbstractMap.SimpleEntry<VacacionesEmpleadoDTO, List<ValidacionesVacacionesDTO>>> listaSolicitudes, String estado, List<String> proyectos) {
        iRow = 0;
        iHeader = 0;
        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");
        // Filas de la cabecera
        headerRow = sheet.createRow(iRow);
        // Fecha inicio
        Cell cellFi = headerRow.createCell(iHeader);
        cellFi.setCellValue(cFechas[0]);
        cellFi.setCellStyle(headerCellStyle);
        headerRow.createCell(1).setCellValue(formatter.format(listaSolicitudes.get(0).getValue().get(0).getFechaInicio()));

        // Fecha fin
        iRow++;
        headerRow = sheet.createRow(iRow);

        Cell cellFf = headerRow.createCell(iHeader);
        cellFf.setCellValue(cFechas[1]);
        cellFf.setCellStyle(headerCellStyle);
        headerRow.createCell(1).setCellValue(formatter.format(listaSolicitudes.get(0).getValue().get(0).getFechaFin()));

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

        switch (solicitud.getEstadoVacaciones().getEstado()) {
            case "Pendiente":
                imputFont.setColor(IndexedColors.BLACK.getIndex());
                backgroundStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
                backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND));
                break;
            case "Rechazada":
                imputFont.setColor(IndexedColors.BLACK.getIndex());
                backgroundStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
                backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND));
                break;
            case "Validada":
            case "Disfrutada":
                imputFont.setColor(IndexedColors.BLACK.getIndex());
                backgroundStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
                backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND));
                break;
            case "Cancelada":
                imputFont.setColor(IndexedColors.BLACK.getIndex());
                backgroundStyle.setFillForegroundColor(IndexedColors.LAVENDER.getIndex());
                backgroundStyle.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND));
                break;
            default:
                imputFont.setColor(IndexedColors.BLACK.getIndex());
                break;
        }
        backgroundStyle.setFont(imputFont);
        return backgroundStyle;
    }
}
