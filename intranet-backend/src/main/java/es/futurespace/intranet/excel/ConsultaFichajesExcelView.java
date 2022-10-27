package es.futurespace.intranet.excel;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import java.util.AbstractMap;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.Constants.LANGUAGE_FILE;

@Component
public class ConsultaFichajesExcelView extends AbstractXlsxView {

    private final EmpleadosService empleadosService;

    public ConsultaFichajesExcelView(EmpleadosService empleadosService) {
        this.empleadosService = empleadosService;
    }

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook,
            HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {
        String[] columns = { LANGUAGE_FILE.getString("lCodeEmployee"), LANGUAGE_FILE.getString("lEmployeeCompleteName"),
                LANGUAGE_FILE.getString("lConsultDatesRange") };
        String[] fichajesCabecera = { LANGUAGE_FILE.getString("lType"), LANGUAGE_FILE.getString("lSigningDate"),
                LANGUAGE_FILE.getString("lProcedence"), LANGUAGE_FILE.getString("lCard") };

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy - hh:mm");
        SimpleDateFormat formatterNoHours = new SimpleDateFormat("dd/MM/yyyy");
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLUE.getIndex());

        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<AbstractMap.SimpleEntry<AbstractMap.SimpleEntry<Integer, String>, List<AcFichajes>>> map = (List<AbstractMap.SimpleEntry<AbstractMap.SimpleEntry<Integer, String>, List<AcFichajes>>>) mapAuxiliar
                .get("contenido");
        List<Date> listaFechas = (List<java.util.Date>) mapAuxiliar.get("fechas");

        for (AbstractMap.SimpleEntry<AbstractMap.SimpleEntry<Integer, String>, List<AcFichajes>> datos : map) {
            List<AcFichajes> listaFichajes = datos.getValue();
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(datos.getKey().getKey());

            Sheet sheet = workbook
                    .createSheet(LANGUAGE_FILE.getString("lEmployee") + " - " + empleado.getIdCiaEmpleado());

            int iRow = 0;

            // Fila para cabecera
            Row headerRow = sheet.createRow(iRow);
            iRow++;

            // Código empleado
            Cell cellId = headerRow.createCell(0);
            cellId.setCellValue(columns[0]);
            cellId.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(datos.getKey().getKey());

            // Rango de fechas
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellFi = headerRow.createCell(0);
            cellFi.setCellValue(columns[2]);
            cellFi.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(
                    formatterNoHours.format(listaFechas.get(0)) + " -> " + formatterNoHours.format(listaFechas.get(1)));

            // Nombre y apellidos
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellN = headerRow.createCell(0);
            cellN.setCellValue(columns[1]);
            cellN.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(empleado.getNombre() + " " + empleado.getPrimerApellido());

            iRow++;
            iRow++;

            headerRow = sheet.createRow(iRow);
            // Header
            for (int col = 0; col < fichajesCabecera.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(fichajesCabecera[col]);
                cell.setCellStyle(headerCellStyle);
            }

            iRow++;

            for (AcFichajes fichaje : listaFichajes) {
                Row row = sheet.createRow(iRow);
                iRow++;
                row.createCell(0).setCellValue(fichaje.getAcTipoFichaje().getNombre());
                row.createCell(1).setCellValue(formatter.format(fichaje.getHoraFichaje()));
                row.createCell(2).setCellValue(fichaje.getAcTipoProcedencia().getNombre());
                row.createCell(3).setCellValue(fichaje.getTarjeta());
            }
        }

    }
}
