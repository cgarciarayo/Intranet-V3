package es.futurespace.intranet.excel;

import es.futurespace.intranet.projection.ReporteProyectoProjection;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
public class InformeIngresosAnualesProyectosExcelView extends AbstractXlsxView {

        @Override
        protected void buildExcelDocument(Map<String, Object> map,
                                          Workbook workbook,
                                          HttpServletRequest request,
                                          HttpServletResponse response) throws Exception {

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition",
                    "attachment; filename=Ingresos_Anuales_" + LocalDate.now().getYear() + ".xlsx");

            List<ReporteProyectoProjection> lista =
                    (List<ReporteProyectoProjection>) map.get("reporte");

            Sheet sheet = workbook.createSheet("Ingresos_" + LocalDate.now().getYear());

        /* =========================
           ESTILOS
         ========================= */

            // Header
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            headerStyle.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // Formato numérico con 2 decimales
            CellStyle numberStyle = workbook.createCellStyle();
            numberStyle.setDataFormat(
                    workbook.createDataFormat().getFormat("[$-es-ES] #,##0.00")
            );

        /* =========================
           CABECERA
         ========================= */

            String[] columnas = {
                    "Nº OP", "Nombre OP", "Cuenta", "Tipo", "Estado", "Cod PR PPTO", "RC",
                    "Imp Tot", "Ingr UE",
                    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
                    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
                    "Año Ant", "Año Act", "Año Sgte",
                    "Q1", "Q2", "Q3", "Q4"
            };

            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < columnas.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columnas[i]);
                cell.setCellStyle(headerStyle);
            }

        /* =========================
           DATOS
         ========================= */

            int rowNum = 1;

            for (ReporteProyectoProjection r : lista) {

                Row row = sheet.createRow(rowNum++);

                int col = 0;

                row.createCell(col++).setCellValue(r.getNumeroOP());
                row.createCell(col++).setCellValue(r.getNombreOP());
                row.createCell(col++).setCellValue(r.getCuenta());
                row.createCell(col++).setCellValue(r.getTipoProyecto());
                row.createCell(col++).setCellValue(r.getEstado());
                row.createCell(col++).setCellValue(r.getIdProyectoPadre() != null ? r.getIdProyectoPadre() : 0);
                row.createCell(col++).setCellValue(r.getResponsableComercial());

                // ImpTot
                Cell impTotCell = row.createCell(col++);
                impTotCell.setCellValue(safe(r.getImpTot()));
                impTotCell.setCellStyle(numberStyle);

                // IngrUE
                Cell ingrUECell = row.createCell(col++);
                ingrUECell.setCellValue(safe(r.getIngrUE()));
                ingrUECell.setCellStyle(numberStyle);

                // Meses
                col = writeNumberCell(row, col, r.getEnero(), numberStyle);
                col = writeNumberCell(row, col, r.getFebrero(), numberStyle);
                col = writeNumberCell(row, col, r.getMarzo(), numberStyle);
                col = writeNumberCell(row, col, r.getAbril(), numberStyle);
                col = writeNumberCell(row, col, r.getMayo(), numberStyle);
                col = writeNumberCell(row, col, r.getJunio(), numberStyle);
                col = writeNumberCell(row, col, r.getJulio(), numberStyle);
                col = writeNumberCell(row, col, r.getAgosto(), numberStyle);
                col = writeNumberCell(row, col, r.getSeptiembre(), numberStyle);
                col = writeNumberCell(row, col, r.getOctubre(), numberStyle);
                col = writeNumberCell(row, col, r.getNoviembre(), numberStyle);
                col = writeNumberCell(row, col, r.getDiciembre(), numberStyle);

                // Agregados
                col = writeNumberCell(row, col, r.getAnioAnt(), numberStyle);
                col = writeNumberCell(row, col, r.getAnioAct(), numberStyle);
                col = writeNumberCell(row, col, r.getAnioSgte(), numberStyle);

                // Trimestres
                col = writeNumberCell(row, col, r.getQ1(), numberStyle);
                col = writeNumberCell(row, col, r.getQ2(), numberStyle);
                col = writeNumberCell(row, col, r.getQ3(), numberStyle);
                col = writeNumberCell(row, col, r.getQ4(), numberStyle);
            }

        /* =========================
           AJUSTE DE COLUMNAS
         ========================= */

            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
            }
        }

    /* =========================
       MÉTODOS AUXILIARES
     ========================= */

        private int writeNumberCell(Row row, int col, BigDecimal value, CellStyle style) {
            Cell cell = row.createCell(col);
            cell.setCellValue(safe(value));
            cell.setCellStyle(style);
            return col + 1;
        }

        private double safe(BigDecimal value) {
            return value != null ? value.doubleValue() : 0.0;
        }
}
