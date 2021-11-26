package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.dto.vacaciones.ValidacionesVacacionesDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import javafx.util.Pair;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

@Component
public class ConsultaAdminVacacionesExcelView extends AbstractXlsView {

    @Override
    protected void buildExcelDocument(Map<String, Object> mapAuxiliar, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        // Cabeceras
        String [] cTotal = {"Codigo Empleado", "Nombre y apellidos", "Manager", "Total"};

        // Vista de datos
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLUE.getIndex());
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>> listaSolicitudes = (List<Pair<EmEmpleados, List<ValidacionesVacacionesDTO>>>) mapAuxiliar.get("contenido");

        // en la listaSolicitudes tengo lo mismo que en front
        for(Pair<EmEmpleados, List<ValidacionesVacacionesDTO>> par : listaSolicitudes){
            Sheet sheet = workbook.createSheet("Empleado - " + par.getKey().getIdCiaEmpleado());
            int iRow = 0;
            // Fila para cabecera
            Row headerRow = sheet.createRow(iRow);

            // Código empleado
            Cell cellId = headerRow.createCell(0);
            cellId.setCellValue(cTotal[0]);
            cellId.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(par.getKey().getIdCiaEmpleado());

            // Nombre y apellidos
            iRow++;
            headerRow = sheet.createRow(iRow);

            Cell cellN = headerRow.createCell(0);
            cellN.setCellValue(cTotal[1]);
            cellN.setCellStyle(headerCellStyle);
            headerRow.createCell(1).setCellValue(par.getKey().getNombre() + " " + par.getKey().getPrimerApellido() + " " + par.getKey().getSegundoApellido());


        }

    }
}

