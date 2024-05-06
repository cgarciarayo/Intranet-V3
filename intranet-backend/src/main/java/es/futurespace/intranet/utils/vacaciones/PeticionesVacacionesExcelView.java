package es.futurespace.intranet.utils.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.vacaciones.SolicitudesVacacionesRepository;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.VacacionesConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;


@Component
public class PeticionesVacacionesExcelView extends AbstractXlsxView {

    @Inject
    private ProyectoRepository proyectoRepo;
    private final SolicitudesVacacionesRepository solicitudesVacacionesRepository;

    private final EmpleadosService empleadosService;

    private static final Logger log = LogManager.getLogger(PeticionesVacacionesExcelView.class);
    private float[] arrayTotalColumnas;


    public PeticionesVacacionesExcelView(SolicitudesVacacionesRepository solicitudesVacacionesRepository, EmpleadosService empleadosService) {
        this.solicitudesVacacionesRepository = solicitudesVacacionesRepository;
        this.empleadosService = empleadosService;
    }

    @Override
    protected void buildExcelDocument(Map<String, Object> mapa, Workbook workbook,
                                      HttpServletRequest request, HttpServletResponse response) throws IntranetException {

        log.debug(LogConstants.LOG_PETICIONESVACACIONES_BUILDEXCELINICIO);

        char estado = (char) mapa.get(Constants.ESTADO);

        Sheet sheet = workbook.createSheet(VacacionesConstants.PETICIONESVACACIONES_PETICIONES + getEstado(estado));
        Date fechaInicio = (Date) mapa.get(Constants.ESTADO_FECHA);
        Date fechaFin = (Date) mapa.get(Constants.ESTADO_FECHA2);

        List<VcPeriodosVacaciones> listaPeticiones = (List<VcPeriodosVacaciones>) mapa.get(VacacionesConstants.PETICIONESVACACIONES_VALORES);

        List<EmEmpleados> empleados = new ArrayList<>();
        if (mapa.containsKey(Constants.EMPLEADOS)) {
            empleados = (List<EmEmpleados>) mapa.get(Constants.EMPLEADOS);
        }

        if (listaPeticiones.isEmpty()) {
            pintarExcelVacio(sheet);
        } else {
            setExcelHeader(sheet, fechaInicio, fechaFin);
            setExcelRows(sheet, fechaInicio, fechaFin, listaPeticiones, workbook, empleados);
        }

        log.debug(LogConstants.LOG_PETICIONESVACACIONES_BUILDEXCELFINALIZADA);
    }

    private String getEstado(char estado) {
        switch (estado) {
            case 'V':
                return "Validadas";
            case 'D':
                return "Disfrutadas";
            case 'P':
                return "Pendientes";
            case 'R':
                return "Rechazadas";
            case 'C':
                return "Canceladas";
            default:
                return "Todas";
        }
    }

    private void setExcelHeader(Sheet excelSheet, Date fechaInicio, Date fechaFin) {
        int totalDias = 0;
        Row excelHeader = excelSheet.createRow(0);
        excelHeader.createCell(0).setCellValue(VacacionesConstants.PETICIONESVACACIONES_CODIGOEMPLEADO);
        excelHeader.createCell(1).setCellValue(VacacionesConstants.PETICIONESVACACIONES_NOMBRE);
        excelHeader.createCell(2).setCellValue(VacacionesConstants.PETICIONESVACACIONES_APELLIDOS);
        excelHeader.createCell(3).setCellValue(VacacionesConstants.PETICIONESVACACIONES_MANAGER);
        excelHeader.createCell(4).setCellValue(VacacionesConstants.PETICIONESVACACIONES_CODIGOPROYECTO);
        excelHeader.createCell(5).setCellValue(VacacionesConstants.PETICIONESVACACIONES_ACTIVIDAD);

        excelHeader.createCell(6).setCellValue(VacacionesConstants.TOTAL);
        LocalDate fInicioLocalD = fechaInicio.toLocalDate();
        LocalDate fFinLocalD = fechaFin.toLocalDate();
        int numCelda = 7;
        for (LocalDate dia = fInicioLocalD; dia.isBefore(fFinLocalD.plusDays(1)); dia = dia.plusDays(1)) {
            totalDias++;
            excelHeader.createCell(numCelda).setCellValue(dia.toString());
            numCelda++;
        }
        excelHeader.createCell(numCelda).setCellValue(VacacionesConstants.TOTAL);
        arrayTotalColumnas = new float[totalDias + 7];
    }

    private void setExcelRows(Sheet excelSheet, Date fechaInicio, Date fechaFin, List<VcPeriodosVacaciones> peticiones, Workbook workbook, List<EmEmpleados> empleados) throws IntranetException {

        ////// Esta lista se utiliza para evitar que se pisen los colores //////
        List<Long> idsRechazadoOCancelado = new ArrayList<>();
        idsRechazadoOCancelado.add(13L);
        idsRechazadoOCancelado.add(14L);
        idsRechazadoOCancelado.add(15L);
        idsRechazadoOCancelado.add(17L);

        Map<EmEmpleados, List<VcPeriodosVacaciones>> mapaEmpleadoPeticiones = new LinkedHashMap<>();
        PrProyectos proyecto0 = proyectoRepo.getProyecto0();

        if (!peticiones.isEmpty()) {
            LocalDate fInicioLocalD = fechaInicio.toLocalDate();
            LocalDate fFinLocalD = fechaFin.toLocalDate();

            for (VcPeriodosVacaciones peti : peticiones) {
                int idCiaEmpleado = peti.getIdCiaEmpleado();
                EmEmpleados idEmpleadoAux = empleadosService.findEmpleadoByIdCia(idCiaEmpleado);
                if (!mapaEmpleadoPeticiones.containsKey(idEmpleadoAux)) {
                    mapaEmpleadoPeticiones.put(idEmpleadoAux, new LinkedList<>());
                }
                mapaEmpleadoPeticiones.get(idEmpleadoAux).add(peti);
            }
            /* ************* pasarle directamente el mapa **************/

            /* Se define el estilo GRIS para pintas los findes.
             * Se pinta en 3 fases: tabla de IH, fila de total real y fila de total calculado */
            CellStyle styleFinde = workbook.createCellStyle();
            styleFinde.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            styleFinde.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND));

            int columna = 7;
            int fila = 0;

            for (Map.Entry<EmEmpleados, List<VcPeriodosVacaciones>> empleado : mapaEmpleadoPeticiones.entrySet()) {
                float sumaTotalFila = 0;
                Row excelRow = excelSheet.createRow(fila + 1);
                fila++;
                excelRow.createCell(0).setCellValue(empleado.getKey().getIdCiaEmpleado()); /* Codigo Empleado */
                excelRow.createCell(1).setCellValue(empleado.getKey().getNombre());        /* Nombre */
                excelRow.createCell(2).setCellValue(empleado.getKey().getPrimerApellido() + " " + empleado.getKey().getSegundoApellido()); /* Apellidos */

                /* Unidad de Ejecucion: si no tiene unidad y descripcion imprime "-", si tiene imprime descripcion */
                //Pendiente de desarrollo
                // excelRow.createCell(3).setCellValue(empleado.getKey().getEmpleadoResponsable().getNombre() + " " + empleado.getKey().getEmpleadoResponsable().getPrimerApellido());

                excelRow.createCell(4).setCellValue(proyecto0.getIdProyecto()); /* Codigo Proyecto */
                excelRow.createCell(5).setCellValue(VacacionesConstants.PETICIONESVACACIONES_VACACIONES); /* Actividad */

                int cont = 0;
                List<String> arrayAux = new ArrayList<>();
                for (LocalDate dia = fInicioLocalD; dia.isBefore(fFinLocalD.plusDays(1)); dia = dia.plusDays(1)) {
                    arrayAux.add("");
                    excelRow.createCell(columna).setCellValue(0);
                    if (dia.getDayOfWeek().name().equals(Constants.SABADO) || dia.getDayOfWeek().name().equals(Constants.DOMINGO)) {
                        excelRow.getCell(columna).setCellStyle(styleFinde);
                    }

                    for (VcPeriodosVacaciones p : empleado.getValue()) {
                        /* itero sobre las fechas de la peticion, ya que solo tiene f inicio y fin, y no del dia en si */
                        for (LocalDate diaVacac = p.getFechaInicio().toLocalDate(); diaVacac.isBefore(p.getFechaFin().toLocalDate().plusDays(1)); diaVacac = diaVacac.plusDays(1)) {
                            /* si es el mismo dia lo introduzco en el array */
                            VcSolicitudesVacaciones vcSolicitudesVacaciones;
                            vcSolicitudesVacaciones = solicitudesVacacionesRepository.findByIdSolicitudVacaciones(p.getIdSolicitudVacaciones());

                            if (diaVacac.equals(dia)) {

                                boolean check = false;
                                if (!arrayAux.get(cont).equals("")) {
                                    if (!idsRechazadoOCancelado.contains(vcSolicitudesVacaciones.getIdEstadoVacaciones())) {
                                        arrayAux.add(cont, vcSolicitudesVacaciones.getEstadoVacaciones().getEstado());
                                        check = true;
                                    }
                                } else {
                                    arrayAux.add(cont, vcSolicitudesVacaciones.getEstadoVacaciones().getEstado());
                                    check = true;
                                }

                                if (check) {
                                    /* Estilo para las filas de IH */
                                    CellStyle styleCeldas = workbook.createCellStyle();
                                    String estado = vcSolicitudesVacaciones.getEstadoVacaciones().getEstado();

                                    if (estado.equals("V")) {
                                        styleCeldas.setFillForegroundColor(IndexedColors.LIME.getIndex());
                                    } else if (estado.equals("D")) {
                                        styleCeldas.setFillForegroundColor(IndexedColors.GOLD.getIndex());
                                    } else if (estado.equals("RPL") || estado.equals("RM") || estado.equals("RRRHH")) {
                                        styleCeldas.setFillForegroundColor(IndexedColors.CORAL.getIndex());
                                    } else if (estado.equals("C")) {
                                        styleCeldas.setFillForegroundColor(IndexedColors.RED.getIndex());
                                    } else if (estado.equals("PPL") || estado.equals("PM") || estado.equals("PRRHH") || estado.equals("DPRRHH")) {
                                        styleCeldas.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
                                    }
                                    styleCeldas.setFillPattern(FillPatternType.forInt(PatternFormatting.SOLID_FOREGROUND)); //para que el color de fondo sea solido

                                    excelRow.getCell(columna).setCellValue(1f); //metemos a mano las horas ya que no estan definidas
                                    excelRow.getCell(columna).setCellStyle(styleCeldas);

                                    arrayTotalColumnas[columna] += 1f;
                                    sumaTotalFila += 1f;
                                    break;
                                }
                            }
                        }
                    }

                    cont++;
                    columna++;
                }

                /* pone los totales al inicio y al final */
                excelRow.createCell(6).setCellValue(sumaTotalFila); //fila inicio
                excelRow.createCell(columna).setCellValue(sumaTotalFila); //fila fin
                columna = 7;
            }
            if (!empleados.isEmpty()) {
                fila++;
                setDiasEmpleados(excelSheet, empleados, fila);
            }
        }
    }

    private void setDiasEmpleados(Sheet hojaExcel, List<EmEmpleados> empleados, int fila) {
        hojaExcel.createRow(fila);
        fila++;
        Row header = hojaExcel.createRow(fila);
        header.createCell(0).setCellValue(VacacionesConstants.PETICIONESVACACIONES_CODIGOEMPLEADO);
        header.createCell(1).setCellValue(VacacionesConstants.PETICIONESVACACIONES_NOMBRE);
        header.createCell(2).setCellValue(VacacionesConstants.PETICIONESVACACIONES_APELLIDOS);
        header.createCell(3).setCellValue(VacacionesConstants.PETICIONESVACACIONES_MANAGER);
        header.createCell(4).setCellValue(VacacionesConstants.PETICIONESVACACIONES_DIASPENDIENTESPASADO);
        header.createCell(5).setCellValue(VacacionesConstants.PETICIONESVACACIONES_DIASPENDIENTESPRESENTE);
        header.createCell(6).setCellValue(VacacionesConstants.PETICIONESVACACIONES_DIASPENDIENTESFUTURO);
        fila++;
        for (EmEmpleados empleado : empleados) {
            Row excelRow = hojaExcel.createRow(fila);
            //get manager pendiente de desarrollo
            // EmEmpleados empResponsable = empleado.getEmpleadoResponsable();
            excelRow.createCell(0).setCellValue(empleado.getIdCiaEmpleado());
            excelRow.createCell(1).setCellValue(empleado.getNombre());
            excelRow.createCell(2).setCellValue(empleado.getPrimerApellido() + " " + empleado.getSegundoApellido());
            //excelRow.createCell(3).setCellValue(empResponsable.getNombre() + " " + empResponsable.getPrimerApellido() + " " + empResponsable.getSegundoApellido());
            excelRow.createCell(4).setCellValue(empleado.getDiasVacacionesPasado());
            excelRow.createCell(5).setCellValue(empleado.getDiasVacacionesPresente());
            excelRow.createCell(6).setCellValue(empleado.getDiasVacacionesFuturo());
            fila++;
        }
    }

    private void pintarExcelVacio(Sheet hojaExcel) {
        Row filaH = hojaExcel.createRow(0);
        filaH.createCell(0).setCellValue(VacacionesConstants.CREAREXCELVACIO);
        log.debug(LogConstants.LOG_PETICIONESVACACIONESVACIO);
    }
}

