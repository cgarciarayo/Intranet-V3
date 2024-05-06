package es.futurespace.intranet.excel;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.utils.constants.Constants;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class ConsultaProyectosExcelView extends AbstractXlsxView {
    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {

        //Cabecera
        String[] cTotal = {LANGUAGE_FILE.getString("lCode"), LANGUAGE_FILE.getString("lName"), LANGUAGE_FILE.getString("lCodeFather"), LANGUAGE_FILE.getString("lStartDate"), LANGUAGE_FILE.getString("lEndDate"), LANGUAGE_FILE.getString("lWarrantyDate"), LANGUAGE_FILE.getString("lState"), LANGUAGE_FILE.getString("lClient")};

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaProyectos"));

        // Vista de datos
        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<PrProyectos> listaProyectos = (List<PrProyectos>) mapAuxiliar.get("contenido");
        List<PrProyectos> sortedListaProyectos = listaProyectos.stream().sorted(Comparator.comparingInt(PrProyectos::getIdProyecto).reversed()).collect(Collectors.toList());

        // Row for Header
        Row headerRow = sheet.createRow(0);

        // Header
        for (int col = 0; col < cTotal.length; col++) {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(cTotal[col]);
            cell.setCellStyle(headerCellStyle);
        }

        int rowIdx = 1;
        for (PrProyectos p : sortedListaProyectos) {
            Row row = sheet.createRow(rowIdx++);

            row.createCell(0).setCellValue(p.getIdProyecto());
            row.createCell(1).setCellValue(p.getNombre());
            row.createCell(2).setCellValue(String.valueOf(p.getIdProyectoPadre() == null ? "" : p.getIdProyectoPadre()));
            row.createCell(3).setCellValue(p.getFechaInicio() == null ? "" : formatter.format(p.getFechaInicio()));
            row.createCell(4).setCellValue(p.getFechaFin() == null ? "" : formatter.format(p.getFechaFin()));
            row.createCell(5).setCellValue(p.getFechaGarantia() == null ? "" : formatter.format(p.getFechaGarantia()));
            row.createCell(6).setCellValue(p.getEstadoProyecto().getNombre());
            row.createCell(7).setCellValue(p.getCliente().getNombre());
        }
    }
}
