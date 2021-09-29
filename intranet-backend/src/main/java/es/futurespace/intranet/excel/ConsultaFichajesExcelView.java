package es.futurespace.intranet.excel;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
public class ConsultaFichajesExcelView extends AbstractXlsxView {

    private final EmpleadosService empleadosService;

    public ConsultaFichajesExcelView(EmpleadosService empleadosService) {
        this.empleadosService = empleadosService;
    }

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {
        String[] columns={"Codigo Empleado", "Nombre y apellido", "Tipo", "Fecha de Fichaje",
                "Procedencia", "Tarjeta", "Rango de fechas de búsqueda"};

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy - hh:mm");
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLUE.getIndex());

        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        Map<Integer, List<AcFichajes>> map = (Map<Integer, List<AcFichajes>>) mapAuxiliar.get("contenido");
        List<Date> listaFechas = (List<java.util.Date>) mapAuxiliar.get("fechas");

        for(Integer idCiaEmpleado : map.keySet()){
            int rowIdx = 1;
            List<AcFichajes> listaFichajes = map.get(idCiaEmpleado);
            EmEmpleados empleado = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);

            Sheet sheet = workbook.createSheet("Empleado - " + empleado.getIdCiaEmpleado());

            // Row for Header
            Row headerRow = sheet.createRow(0);

            // Header
            for (int col = 0; col < columns.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(columns[col]);
                cell.setCellStyle(headerCellStyle);
            }

            for(AcFichajes fichaje : listaFichajes){
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(fichaje.getIdCiaEmpleado());
                row.createCell(1).setCellValue(empleado.getNombre() +" "+ empleado.getPrimerApellido());
                row.createCell(2).setCellValue(fichaje.getAcTipoFichaje().getNombre());
                row.createCell(3).setCellValue(formatter.format(fichaje.getHoraFichaje()));
                row.createCell(4).setCellValue(fichaje.getAcTipoProcedencia().getNombre());
                row.createCell(5).setCellValue(fichaje.getTarjeta());
                row.createCell(6).setCellValue(listaFechas.get(0).toString() + " -> " + listaFechas.get(1).toString());
            }
        }

    }
}

