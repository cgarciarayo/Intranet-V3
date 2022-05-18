package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.dto.proyectos.GestionProyectosDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

@Component
public class ConsultaProyectosExcelView extends AbstractXlsxView {
    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {

        //Cabecera
        String [] cTotal = {"Codigo", "Nombre", "Codigo padre", "Fecha inicio", "Fecha fin", "Fecha Garantia", "Estado", "Cliente"};

        Sheet sheet = workbook.createSheet("Consulta de Proyectos");

        // Vista de datos
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLUE.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<PrProyectos> listaProyectos =  (List<PrProyectos>) mapAuxiliar.get("contenido");

        // Row for Header
        Row headerRow = sheet.createRow(0);

        // Header
        for (int col = 0; col < cTotal.length; col++) {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(cTotal[col]);
            cell.setCellStyle(headerCellStyle);
        }

        int rowIdx = 1;
        for (PrProyectos p : listaProyectos) {
            Row row = sheet.createRow(rowIdx++);

            row.createCell(0).setCellValue(p.getIdProyecto());
            row.createCell(1).setCellValue(p.getNombre());
            row.createCell(2).setCellValue(p.getIdProyectoPadre()== null ? "" : formatter.format(p.getFechaInicio()));
            row.createCell(3).setCellValue(p.getFechaInicio() == null ? "" : formatter.format(p.getFechaInicio()));
            row.createCell(4).setCellValue(p.getFechaFin() == null ? "" : formatter.format(p.getFechaFin()));
            row.createCell(5).setCellValue(p.getFechaGarantia() == null ? "" : formatter.format(p.getFechaGarantia()));
            row.createCell(6).setCellValue(p.getEstadoProyecto().getNombre().toString());
            row.createCell(7).setCellValue(p.getCliente().getNombre().toString());
        }
    }
}
