package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.vacaciones.VacacionesRestantesDTO;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class ConsultaVacacionesRestantesExcelView extends AbstractXlsxView {

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {

        //Cabecera
        String[] cTotal = {LANGUAGE_FILE.getString("lCodigoEmpleado"), LANGUAGE_FILE.getString("lName"), LANGUAGE_FILE.getString("lNombreManager"), LANGUAGE_FILE.getString("lPastDays"), LANGUAGE_FILE.getString("lPresentDays"), LANGUAGE_FILE.getString("lFutureDays")};

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaVacacionesRestantes"));

        // Vista de datos
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<VacacionesRestantesDTO> listaVacacionesRestantes = (List<VacacionesRestantesDTO>) mapAuxiliar.get("vacaciones");
        List<VacacionesRestantesDTO> sortedListaVacacionesRestantes = listaVacacionesRestantes.stream().sorted(Comparator.comparingInt(VacacionesRestantesDTO::getIdCiaEmpleado).reversed()).collect(Collectors.toList());

        // Row for Header
        Row headerRow = sheet.createRow(0);

        // Header
        for (int col = 0; col < cTotal.length; col++) {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(cTotal[col]);
            cell.setCellStyle(headerCellStyle);
        }

        int rowIdx = 1;
        for (VacacionesRestantesDTO p : sortedListaVacacionesRestantes) {
            Row row = sheet.createRow(rowIdx++);

            row.createCell(0).setCellValue(p.getIdCiaEmpleado());
            row.createCell(1).setCellValue(p.getNombreEmpleado());
            row.createCell(2).setCellValue(p.getNombreManager());
            row.createCell(3).setCellValue(p.getDiasVacacionesPasado());
            row.createCell(4).setCellValue(p.getDiasVacacionesPresente());
            row.createCell(5).setCellValue(p.getDiasVacacionesFuturo());
        }
    }
}
