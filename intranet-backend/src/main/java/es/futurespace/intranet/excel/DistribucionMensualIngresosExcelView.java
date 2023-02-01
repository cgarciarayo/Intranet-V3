package es.futurespace.intranet.excel;

import es.futurespace.intranet.dto.rentabilidad.DistribucionRentabilidadDTO;
import es.futurespace.intranet.dto.rentabilidad.MesEjecucionDTO;
import es.futurespace.intranet.utils.constants.Constants;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.Constants.LANGUAGE_FILE;

@Component
public class DistribucionMensualIngresosExcelView extends AbstractXlsxView {

    @Override
    protected void buildExcelDocument(Map<String, Object> map, Workbook workbook, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws ParseException {
        Font headerFont = workbook.createFont(); // Creación de fuente de cabecera
        headerFont.setBold(true); // Fuente de cabecera en Negrita
        headerFont.setColor(IndexedColors.BLUE.getIndex()); // Fuente de cabecera en azul
        CellStyle headerCellStyle = workbook.createCellStyle(); // Creación de estilo de celda de cabecera
        headerCellStyle.setFont(headerFont); // Estilo de celda de cabecera con fuente de cabecera

        SimpleDateFormat formatter = new SimpleDateFormat(Constants.DATE_FORMAT_DDMMYYYY);
        SimpleDateFormat dateFormatter = new SimpleDateFormat("dd.MM.yyyy");


        List<DistribucionRentabilidadDTO> distribucionRentabilidadDTOList = (List<DistribucionRentabilidadDTO>) map.get("contenido");

        Sheet sheet = workbook.createSheet(LANGUAGE_FILE.getString("tConsultaRentabilidad")); // hoja de Excel
        Row row; // fila

        Date dateFechaInicio = (Date) map.get("fechaInicio");
        Date dateFechaFin = (Date) map.get("fechaFin");

        CreationHelper createHelper = workbook.getCreationHelper();
        DataFormat format = workbook.createDataFormat();

        CellStyle cellStyleDate = workbook.createCellStyle();
        cellStyleDate.setDataFormat(format.getFormat("dd.MM.yyyy"));

        CellStyle cellStyleNumber = workbook.createCellStyle();
        cellStyleNumber.setDataFormat(format.getFormat("###,##0.0#"));

        CellStyle cellStyleMoney = workbook.createCellStyle();
        cellStyleMoney.setDataFormat(format.getFormat("###,##0.0# €"));


        if (distribucionRentabilidadDTOList.isEmpty()) {
            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio
            row = sheet.createRow(iRow);
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDateQuery"));
            cellCFIni.setCellStyle(headerCellStyle);

            Cell cellFIni = row.createCell(1);
            cellFIni.setCellValue(dateFormatter.format(dateFechaInicio));

            // Fecha fin
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDateQuery"));
            cellCFFin.setCellStyle(headerCellStyle);

            Cell cellFFin = row.createCell(1);
            cellFFin.setCellValue(dateFormatter.format(dateFechaFin));

            // Sin datos de rentabilidad en el rango de fechas
            iRow++;
            row = sheet.createRow(iRow);
            Cell cell = row.createCell(iColumn);
            cell.setCellValue(LANGUAGE_FILE.getString("lNoDataProfitability"));
        } else {
            int iRow = 0; // nº de fila
            int iColumn = 0;  // nº de columna

            // Fecha inicio consulta
            row = sheet.createRow(iRow);
            Cell cellCFIniCons = row.createCell(iColumn);
            cellCFIniCons.setCellValue(LANGUAGE_FILE.getString("lStartDateQuery"));
            cellCFIniCons.setCellStyle(headerCellStyle);

            Cell cellFIniCons = row.createCell(1);
            cellFIniCons.setCellValue(dateFormatter.format(dateFechaInicio));

            // Fecha fin consulta
            iRow++;
            row = sheet.createRow(iRow);
            Cell cellCFFinCons = row.createCell(iColumn);
            cellCFFinCons.setCellValue(LANGUAGE_FILE.getString("lEndDateQuery"));
            cellCFFinCons.setCellStyle(headerCellStyle);

            Cell cellFFinCons = row.createCell(1);
            cellFFinCons.setCellValue(dateFormatter.format(dateFechaFin));

            // Cabeceras
            iRow = iRow + 3;
            row = sheet.createRow(iRow);
            iColumn = 0;

            // Código
            Cell cellCIdProyecto = row.createCell(iColumn);
            cellCIdProyecto.setCellValue(LANGUAGE_FILE.getString("hCode"));
            cellCIdProyecto.setCellStyle(headerCellStyle);
            // Nombre Proyecto
            iColumn++;
            Cell cellCProyecto = row.createCell(iColumn);
            cellCProyecto.setCellValue(LANGUAGE_FILE.getString("lName"));
            cellCProyecto.setCellStyle(headerCellStyle);
            // Unidad de Ejecución
            iColumn++;
            Cell cellCUnidadEjecucion = row.createCell(iColumn);
            cellCUnidadEjecucion.setCellValue(LANGUAGE_FILE.getString("lEU"));
            cellCUnidadEjecucion.setCellStyle(headerCellStyle);
            // Tipo de desarrollo
            iColumn++;
            Cell cellCDesarrollo = row.createCell(iColumn);
            cellCDesarrollo.setCellValue(LANGUAGE_FILE.getString("lDevelopmentType"));
            cellCDesarrollo.setCellStyle(headerCellStyle);
            // Cliente
            iColumn++;
            Cell cellCCliente = row.createCell(iColumn);
            cellCCliente.setCellValue(LANGUAGE_FILE.getString("lClient"));
            cellCCliente.setCellStyle(headerCellStyle);
            // Fecha Inicio
            iColumn++;
            Cell cellCFIni = row.createCell(iColumn);
            cellCFIni.setCellValue(LANGUAGE_FILE.getString("lStartDate"));
            cellCFIni.setCellStyle(headerCellStyle);
            // Fecha Fin
            iColumn++;
            Cell cellCFFin = row.createCell(iColumn);
            cellCFFin.setCellValue(LANGUAGE_FILE.getString("lEndDate"));
            cellCFFin.setCellStyle(headerCellStyle);
            // Fecha Garantía
            iColumn++;
            Cell cellCFGarant = row.createCell(iColumn);
            cellCFGarant.setCellValue(LANGUAGE_FILE.getString("lWarrantyDate"));
            cellCFGarant.setCellStyle(headerCellStyle);
            // Mes
            iColumn++;
            Cell cellCMes = row.createCell(iColumn);
            cellCMes.setCellValue(LANGUAGE_FILE.getString("lMonth"));
            cellCMes.setCellStyle(headerCellStyle);
            // Grado de Avance
            iColumn++;
            Cell cellCAvance = row.createCell(iColumn);
            cellCAvance.setCellValue(LANGUAGE_FILE.getString("lDegreeOfProgress"));
            cellCAvance.setCellStyle(headerCellStyle);
            // Ingresos
            iColumn++;
            Cell cellCIngresos = row.createCell(iColumn);
            cellCIngresos.setCellValue(LANGUAGE_FILE.getString("lEarnings") + " (€)");
            cellCIngresos.setCellStyle(headerCellStyle);

            // Datos
            int i = 0;
            do {
                DistribucionRentabilidadDTO distribucionRentabilidadDTO = distribucionRentabilidadDTOList.get(i);

                iRow++;
                row = sheet.createRow(iRow);
                // Cód. Proyecto
                iColumn = 0;
                Cell cellIdProyecto = row.createCell(iColumn);
                cellIdProyecto.setCellValue(distribucionRentabilidadDTO.getCode().toString());
                // Nombre Proyecto
                iColumn++;
                Cell cellProyecto = row.createCell(iColumn);
                cellProyecto.setCellValue(distribucionRentabilidadDTO.getName());
                // Unidad de Ejecución
                iColumn++;
                Cell cellUnidadEjecucion = row.createCell(iColumn);
                cellUnidadEjecucion.setCellValue(distribucionRentabilidadDTO.getUnitExecution());
                // Tipo de desarrollo
                iColumn++;
                Cell cellDesarrollo = row.createCell(iColumn);
                cellDesarrollo.setCellValue(distribucionRentabilidadDTO.getDevelopmentType());
                // Cliente
                iColumn++;
                Cell cellCliente = row.createCell(iColumn);
                cellCliente.setCellValue(distribucionRentabilidadDTO.getClient());
                // Fecha Inicio
                iColumn++;
                Cell cellFIni = row.createCell(iColumn);
                java.util.Date dateFIni = formatter.parse(distribucionRentabilidadDTO.getFechaInicio());
                Date fechaIni = new Date(dateFIni.getTime());
                cellFIni.setCellValue(dateFormatter.format(fechaIni));
                cellFIni.setCellStyle(cellStyleDate);
                // Fecha Fin
                iColumn++;
                Cell cellFFin = row.createCell(iColumn);
                java.util.Date dateFFin = formatter.parse(distribucionRentabilidadDTO.getFechaFin());
                Date fechaFin = new Date(dateFFin.getTime());
                cellFFin.setCellValue(dateFormatter.format(fechaFin));
                cellFFin.setCellStyle(cellStyleDate);
                // Fecha Garantía
                iColumn++;
                Cell cellFGarant = row.createCell(iColumn);
                if (distribucionRentabilidadDTO.getFechaGarantia().isEmpty()) {
                    cellFGarant.setCellValue(distribucionRentabilidadDTO.getFechaGarantia());
                    cellFGarant.setCellStyle(cellStyleDate);
                } else {
                    java.util.Date dateFGarantia = formatter.parse(distribucionRentabilidadDTO.getFechaGarantia());
                    Date fechaGarantia = new Date(dateFGarantia.getTime());
                    cellFGarant.setCellValue(dateFormatter.format(fechaGarantia));
                    cellFGarant.setCellStyle(cellStyleDate);
                }

                List<MesEjecucionDTO> meses = distribucionRentabilidadDTO.getMonths();
                Collections.sort(meses, Comparator.comparing((MesEjecucionDTO mesEjecucionDTO) -> {
                    try {
                        return mesEjecucionDTO.getFecha();
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    return null;
                }));
                int j = 0;
                do {
                    MesEjecucionDTO mes = meses.get(j);
                    if (mes.getProgress() != null || mes.getEarnings() != null) {
                        if (mes.getMonth().equals(meses.get(j + 1).getMonth())) {
                            // Mes
                            iColumn++;
                            Cell cellMes = row.createCell(iColumn);
                            cellMes.setCellValue(mes.getMonth());
                            // Grado de Avance
                            iColumn++;
                            Cell cellAvance = row.createCell(iColumn);
                            if (null != mes.getProgress()) {
                                cellAvance.setCellValue(mes.getProgress() + "");
                            } else {
                                cellAvance.setCellValue(meses.get(j + 1).getProgress() + "");
                            }
                            // Ingresos
                            iColumn++;
                            Cell cellIngresos = row.createCell(iColumn);
                            if (mes.getEarnings() != null) {
                                cellIngresos.setCellValue(mes.getEarnings() + " €");
                                cellIngresos.setCellStyle(cellStyleMoney);
                            } else {
                                if (meses.get(j + 1).getEarnings() != null) {
                                    cellIngresos.setCellValue(meses.get(j + 1).getEarnings() + " €");
                                } else {
                                    cellIngresos.setCellValue("0,0 €");
                                }
                                cellIngresos.setCellStyle(cellStyleMoney);
                            }
                        }
                    }
                    j++;
                } while (j < meses.size() - 1);
                i++;
            } while (i < distribucionRentabilidadDTOList.size());
        }
    }
}
