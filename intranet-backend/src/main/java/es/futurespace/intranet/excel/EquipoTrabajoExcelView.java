package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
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
public class EquipoTrabajoExcelView extends AbstractXlsxView{

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {

        //Cabecera
        String[] cTotal = {LANGUAGE_FILE.getString("lCodigoEquipo"), LANGUAGE_FILE.getString("lNombreEquipo"), LANGUAGE_FILE.getString("lPuestoEquipo"), LANGUAGE_FILE.getString("lFechaInicioEquipo"), LANGUAGE_FILE.getString("lFechaFinEquipo"), LANGUAGE_FILE.getString("lDedicacionEquipo"), LANGUAGE_FILE.getString("lOficinaEquipo")};

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaEquipoTrabajo"));

        // Vista de datos
        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<EmpleadoEquipoDTO> listaEquipoTrabajo = (List<EmpleadoEquipoDTO>) mapAuxiliar.get("contenido");
        List<EmpleadoEquipoDTO> sortedListaEmpleados = listaEquipoTrabajo.stream().sorted(Comparator.comparingInt(EmpleadoEquipoDTO::getIdCiaEmpleado).reversed()).collect(Collectors.toList());

        // Row for Header
        Row headerRow = sheet.createRow(0);

        // Header
        for (int col = 0; col < cTotal.length; col++) {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(cTotal[col]);
            cell.setCellStyle(headerCellStyle);
        }

        int rowIdx = 1;
        for (EmpleadoEquipoDTO p : sortedListaEmpleados) {
            Row row = sheet.createRow(rowIdx++);

            row.createCell(0).setCellValue(p.getIdCiaEmpleado());
            row.createCell(1).setCellValue(p.getNombre() + " " + p.getPrimerApellido() + " " + p.getSegundoApellido());
            row.createCell(2).setCellValue(p.getPuesto().getNombre());
            row.createCell(3).setCellValue(p.getFechaInicio() == null ? "" : (p.getFechaInicio()));
            row.createCell(4).setCellValue(p.getFechaFin() == null ? "" :(p.getFechaFin()));
            row.createCell(5).setCellValue(p.getDedicacion());
            row.createCell(6).setCellValue(p.getOficina().getNombre());
        }
    }
}
