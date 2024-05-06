package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.permisos.ValidacionPermisosDTO;
import es.futurespace.intranet.utils.constants.Constants;
import org.apache.poi.ss.usermodel.*;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

public class PermisosExcelView extends AbstractXlsxView {

    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook,
                                      HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {

        //Cabecera
        String[] cTotal = {LANGUAGE_FILE.getString("lidCia"), LANGUAGE_FILE.getString("lNombreEmpleado"),
                LANGUAGE_FILE.getString("lNombrePermiso"), LANGUAGE_FILE.getString("lFechaSolicitud"),
                LANGUAGE_FILE.getString("lFechaInicio"), LANGUAGE_FILE.getString("lFechaFin"),
                LANGUAGE_FILE.getString("lEstado")};

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaPermisos"));

        // Vista de datos
        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<ValidacionPermisosDTO> listaPermisos = (List<ValidacionPermisosDTO>) mapAuxiliar.get("contenido");
        List<ValidacionPermisosDTO> sortedListaPermisos = listaPermisos.stream().sorted(Comparator.comparingInt(ValidacionPermisosDTO::getIdCiaEmpleado).reversed()).collect(Collectors.toList());

        // Row for Header
        Row headerRow = sheet.createRow(0);

        // Header
        for (int col = 0; col < cTotal.length; col++)
        {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(cTotal[col]);
            cell.setCellStyle(headerCellStyle);
        }

        int rowIdx = 1;

        for (ValidacionPermisosDTO p : sortedListaPermisos)
        {
            Row row = sheet.createRow(rowIdx++);

            row.createCell(0).setCellValue(p.getIdCiaEmpleado());
            row.createCell(1).setCellValue(p.getNombreEmpleado());
            row.createCell(2).setCellValue(p.getNombre());
            row.createCell(3).setCellValue(p.getFechaSolicitud() == null ? "" : formatter.format(p.getFechaSolicitud()));
            row.createCell(4).setCellValue(p.getFechaInicio() == null ? "" : formatter.format(p.getFechaInicio()));
            row.createCell(5).setCellValue(p.getFechaFin() == null ? "" : formatter.format(p.getFechaFin()));
            row.createCell(6).setCellValue(p.getEstado());
        }
    }
}
