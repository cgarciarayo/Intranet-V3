package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.rentabilidad.DistribucionRentabilidadDTO;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

@Component
public class DistribucionMensualIngresosExcelView extends AbstractXlsxView {

    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        Font headerFont = workbook.createFont(); // Creación de fuente de cabecera
        headerFont.setBold(true); // Fuente de cabecera en Negrita
        headerFont.setColor(IndexedColors.BLUE.getIndex()); // Fuente de cabecera en azul
        CellStyle headerCellStyle = workbook.createCellStyle(); // Creación de estilo de celda de cabecera
        headerCellStyle.setFont(headerFont); // Estilo de celda de cabecera con fuente de cabecera

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

        List<DistribucionRentabilidadDTO> distribucionRentabilidadDTOList = (List<DistribucionRentabilidadDTO>) map.get("contenido");

        Sheet sheet = workbook.createSheet("Consulta de rentabilidad"); // hoja de Excel
        Row row; // fila

        Date dateFechaInicio = (Date) map.get("fechaInicio");
        Date dateFechaFin = (Date) map.get("fechaFin");
        if (distribucionRentabilidadDTOList.isEmpty()) {
            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue("Fecha inicio consulta");
            cellCFIni.setCellStyle(headerCellStyle);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue("Fecha fin consulta");
            cellCFFin.setCellStyle(headerCellStyle);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(formatter.format(dateFechaFin));

            // Sin datos de rentabilidad en el rango de fechas
            iRow++;
            row = sheet.createRow(iRow);
            Cell cell = row.createCell(iColumn);
            cell.setCellValue("No existen datos de rentabilidad para la consulta realizada");
        } else {
            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio consulta
            row = sheet.createRow(iRow);
            Cell cellCFIniCons = row.createCell(iColumn);
            cellCFIniCons.setCellValue("Fecha inicio consulta");
            cellCFIniCons.setCellStyle(headerCellStyle);

            Cell cellFIniCons = row.createCell(1);
            cellFIniCons.setCellValue(formatter.format(dateFechaInicio));

            // Fecha fin consulta
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFinCons = row.createCell(iColumn);
            cellCFFinCons.setCellValue("Fecha fin consulta");
            cellCFFinCons.setCellStyle(headerCellStyle);

            Cell cellFFinCons = row.createCell(1);
            cellFFinCons.setCellValue(formatter.format(dateFechaFin));

            // Cabeceras
            iRow = iRow + 3;
            row = sheet.createRow(iRow);
            iColumn = 0;

            // Código
            Cell cellCIdProyecto = row.createCell(iColumn);
            cellCIdProyecto.setCellValue("Código");
            cellCIdProyecto.setCellStyle(headerCellStyle);
            // Nombre Proyecto
            iColumn++;
            Cell cellCProyecto = row.createCell(iColumn);
            cellCProyecto.setCellValue("Nombre");
            cellCProyecto.setCellStyle(headerCellStyle);
            // Unidad de Ejecución
            iColumn++;
            Cell cellCUnidadEjecucion = row.createCell(iColumn);
            cellCUnidadEjecucion.setCellValue("Unidad de Ejecución");
            cellCUnidadEjecucion.setCellStyle(headerCellStyle);
            // Tipo de desarrollo
            iColumn++;
            Cell cellCDesarrollo = row.createCell(iColumn);
            cellCDesarrollo.setCellValue("Tipo de desarrollo");
            cellCDesarrollo.setCellStyle(headerCellStyle);
            // Cliente
            iColumn++;
            Cell cellCCliente = row.createCell(iColumn);
            cellCCliente.setCellValue("Cliente");
            cellCCliente.setCellStyle(headerCellStyle);
            // Fecha Inicio
            iColumn++;
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue("Fecha Inicio");
            cellCFIni.setCellStyle(headerCellStyle);
            // Fecha Fin
            iColumn++;
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue("Fecha Fin");
            cellCFFin.setCellStyle(headerCellStyle);
            // Fecha Garantía
            iColumn++;
            Cell cellCFGarant = row.createCell(iColumn);
            cellCFGarant.setCellValue("Fecha Garantía");
            cellCFGarant.setCellStyle(headerCellStyle);

            // Datos
            iRow++;
            int i = 0;
            do {
                row = sheet.createRow(iRow);
                // Cód. Proyecto
                iColumn = 0;
                Cell cellIdProyecto = row.createCell(iColumn);
                cellIdProyecto.setCellValue(distribucionRentabilidadDTOList.get(i).getCode().toString());
                // Nombre Proyecto
                iColumn++;
                Cell cellProyecto = row.createCell(iColumn);
                cellProyecto.setCellValue(distribucionRentabilidadDTOList.get(i).getName());
                // Unidad de Ejecución
                iColumn++;
                Cell cellUnidadEjecucion = row.createCell(iColumn);
                cellUnidadEjecucion.setCellValue(distribucionRentabilidadDTOList.get(i).getUnitExecution());
                // Tipo de desarrollo
                iColumn++;
                Cell cellDesarrollo = row.createCell(iColumn);
                cellDesarrollo.setCellValue(distribucionRentabilidadDTOList.get(i).getDevelopmentType());
                // Cliente
                iColumn++;
                Cell cellCliente = row.createCell(iColumn);
                cellCliente.setCellValue(distribucionRentabilidadDTOList.get(i).getClient());
                // Fecha Inicio
                iColumn++;
                Cell cellFIni = row.createCell(iColumn);
                cellFIni.setCellValue(distribucionRentabilidadDTOList.get(i).getFechaInicio());
                // Fecha Fin
                iColumn++;
                Cell cellFFin = row.createCell(iColumn);
                cellFFin.setCellValue(distribucionRentabilidadDTOList.get(i).getFechaFin());
                // Fecha Garantía
                iColumn++;
                Cell cellFGarant = row.createCell(iColumn);
                cellFGarant.setCellValue(distribucionRentabilidadDTOList.get(i).getFechaGarantia());
                // Cabeceras
                iRow++;
                row = sheet.createRow(iRow);
                // Mes
                iColumn = 0;
                Cell cellCMes = row.createCell(iColumn);
                cellCMes.setCellValue("Mes");
                cellCMes.setCellStyle(headerCellStyle);
                // Grado de Avance
                iColumn++;
                Cell cellCAvance = row.createCell(iColumn);
                cellCAvance.setCellValue("Grado de Avance");
                cellCAvance.setCellStyle(headerCellStyle);
                // Ingresos
                iColumn++;
                Cell cellCIngresos = row.createCell(iColumn);
                cellCIngresos.setCellValue("Ingresos");
                cellCIngresos.setCellStyle(headerCellStyle);
                // Datos
                iRow++;
                int j = 0;
                do {
                    if ((null != distribucionRentabilidadDTOList.get(i).getMonths().get(j).getProgress()) || (null != distribucionRentabilidadDTOList.get(i).getMonths().get(j).getEarnings())) {
                        row = sheet.createRow(iRow);
                        // Mes
                        Cell cellMes = row.createCell(0);
                        cellMes.setCellValue(distribucionRentabilidadDTOList.get(i).getMonths().get(j).getMonth());
                        // Grado de Avance
                        Cell cellAvance = row.createCell(1);
                        if (null != distribucionRentabilidadDTOList.get(i).getMonths().get(j).getProgress()) {
                            cellAvance.setCellValue(distribucionRentabilidadDTOList.get(i).getMonths().get(j).getProgress());
                        }
                        // Ingresos
                        Cell cellIngresos = row.createCell(2);
                        if (null != distribucionRentabilidadDTOList.get(i).getMonths().get(j).getEarnings()) {
                            cellIngresos.setCellValue(distribucionRentabilidadDTOList.get(i).getMonths().get(j).getEarnings());
                        }
                    }
                    iRow++;
                    j++;
                } while (j < distribucionRentabilidadDTOList.get(i).getMonths().size());

                iRow = iRow + 2;
                i++;
            } while (i < distribucionRentabilidadDTOList.size());
        }
    }
}
