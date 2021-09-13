package es.futurespace.intranet.excel;

import es.futurespace.intranet.entity.fichajes.AcFichajes;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

@Component
public class ConsultaFichajesExcelView extends AbstractXlsView {

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {
        String[] columns={"Codigo Empleado", "Tipo", "Fecha de Fichaje", "Procedencia", "Tarjeta"};

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy - hh:mm");
        Sheet sheet = workbook.createSheet("Fichajes de Empleado");
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLUE.getIndex());

        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        // Row for Header
        Row headerRow = sheet.createRow(0);

        // Header
        for (int col = 0; col < columns.length; col++) {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(columns[col]);
            cell.setCellStyle(headerCellStyle);
        }
        Map<Integer, List<AcFichajes>> map = (Map<Integer, List<AcFichajes>>) mapAuxiliar.get("contenido");
        int rowIdx = 1;
        for(Integer idCiaEmpleado : map.keySet()){
            List<AcFichajes> listaFichajes = map.get(idCiaEmpleado);
            for(AcFichajes fichaje : listaFichajes){
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(fichaje.getIdCiaEmpleado());
                row.createCell(1).setCellValue(fichaje.getAcTipoFichaje().getNombre());
                row.createCell(2).setCellValue(formatter.format(fichaje.getHoraFichaje()));
                row.createCell(3).setCellValue(fichaje.getAcTipoProcedencia().getNombre());
                row.createCell(4).setCellValue(fichaje.getTarjeta());
            }
        }

    }
}

