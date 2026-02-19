package es.futurespace.intranet.service.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.solicitudes.SolicitudesSobreesfuerzoRepository;
import es.futurespace.intranet.service.email.EmailService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.mail.MessagingException;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static es.futurespace.intranet.utils.enums.ErroresEnum.*;

@Service
@Log4j2
public class SolicitudesServiceImpl implements SolicitudesService {

    private static final Integer ESTADO_PENDIENTE = 1;
    private static final Integer ESTADO_VALIDADA = 2;
    private static final Integer ESTADO_RECHAZADA = 3;

    private final SolicitudesSobreesfuerzoRepository solicitudesSobreesfuerzoRepository;
    private final EmpleadosRepository empleadosRepository;
    private final EmailService emailService;

    public SolicitudesServiceImpl(SolicitudesSobreesfuerzoRepository solicitudesSobreesfuerzoRepository,
                                  EmpleadosRepository empleadosRepository, EmailService emailService) {
        this.solicitudesSobreesfuerzoRepository = solicitudesSobreesfuerzoRepository;
        this.empleadosRepository = empleadosRepository;
        this.emailService = emailService;
    }

    /**
     * Este método devuelve una lista de solicitudes de sobreesfuerzo en estado validadas con datos del empleado que las
     * solicita y del empleado que posiblemente las disfrutará
     * @return Devuelve una lista de solicitudes de sobreesfuerzo en estado validadas
     * @throws IntranetException
     */
    @Override
    public List<EmDiasSobreesfuerzo> getSolicitudesSobreesfuerzoValidadas() throws IntranetException {
        List<EmDiasSobreesfuerzo> listSobreesfuerzoPendiente = solicitudesSobreesfuerzoRepository.getSolicitudesSobreesfuerzoByIdEstado(ESTADO_VALIDADA);

        for(EmDiasSobreesfuerzo solicitud : listSobreesfuerzoPendiente) {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaEmpleado())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            empleado.setManager(null);
            EmEmpleados emSolicitor = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaSolicitor())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            empleado.setManager(null);

            solicitud.setEmpleado(empleado);
            solicitud.setEmSolicitor(emSolicitor);
        }

        return listSobreesfuerzoPendiente;
    }

    /**
     * Este método devuelve todas las solicitudes de sobreesfuerzo pendientes de validar por RRHH, de tal forma que
     * las solicitudes más antiguas son las que llegan antes que las más nuevas.
     *
     * @return
     * @throws IntranetException
     */
    @Override
    public List<EmDiasSobreesfuerzo> getSolicitudesSobreesfuerzoPendienteValidar() throws IntranetException {

        List<EmDiasSobreesfuerzo> sobreEsfuerzoList = solicitudesSobreesfuerzoRepository.getSolicitudesSobreesfuerzoByIdEstado(ESTADO_PENDIENTE);

        for (EmDiasSobreesfuerzo solicitud : sobreEsfuerzoList) {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaEmpleado())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            empleado.setManager(null);
            EmEmpleados emSolitor = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaSolicitor())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            emSolitor.setManager(null);

            solicitud.setEmSolicitor(emSolitor);
            solicitud.setEmpleado(empleado);
        }
        return sobreEsfuerzoList;
    }

    @Override
    public Page<EmDiasSobreesfuerzo> getAllSolicitudesSobreesfuerzoByManager(Pageable pageable, String textFilter) throws IntranetException {
        Integer userUidCia = SecurityUtils.getCurrentUserUidCia();

        Page<EmDiasSobreesfuerzo> sobreEsfuerzoList = solicitudesSobreesfuerzoRepository
                .getAllSolicitudesByManagerOrderByFechaAlta(pageable.previousOrFirst(), userUidCia, textFilter);

        for (EmDiasSobreesfuerzo solicitud : sobreEsfuerzoList) {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaEmpleado())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            empleado.setManager(null);
            EmEmpleados emSolitor = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaSolicitor())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            emSolitor.setManager(null);
        }
        return sobreEsfuerzoList;
    }

    @Override
    public Page<EmDiasSobreesfuerzo> getAllSolicitudesSobreesfuerzoByAdmin(Pageable pageable,
                                                                           String textFilter
    ) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        if (pageable == null) {
            log.error(LogConstants.LOG_PAGEABLE_NULL,userLoggedIn);
            throw new IntranetException(ERROR_GETTING_PAGINATION_DATA);
        }
        Page<EmDiasSobreesfuerzo> sobreEsfuerzoList
                = solicitudesSobreesfuerzoRepository.getAllSolicitudesByAdminOrderByFechaAlta(pageable.previousOrFirst(),
                textFilter);
        for (EmDiasSobreesfuerzo solicitud : sobreEsfuerzoList) {
            EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaEmpleado())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            empleado.setManager(null);
            EmEmpleados emSolitor = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaSolicitor())
                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
            emSolitor.setManager(null);

            solicitud.setEmSolicitor(emSolitor);
            solicitud.setEmpleado(empleado);
        }
        return sobreEsfuerzoList;
    }

    @Override
    public void validarSolicitudSobreesfuerzo(EmDiasSobreesfuerzo solicitudSobreesfuerzo, String motivoRechazo) throws IntranetException, MessagingException {

        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmDiasSobreesfuerzo sobreesfuerzo =
                solicitudesSobreesfuerzoRepository.getSolicitudSobreesfuerzoById(solicitudSobreesfuerzo.getIdSolicitudSE());

        if (sobreesfuerzo == null)
            throw new IntranetException(ERROR_SOLICITUD_NOT_FOUND);

        solicitudSobreesfuerzo.setFechaModi(new Timestamp(System.currentTimeMillis())); // Cambiar new TimeStamp por new Date y probar de nuevo
        solicitudSobreesfuerzo.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

        if (solicitudesSobreesfuerzoRepository.updateSolicitudSobreesfuerzo(solicitudSobreesfuerzo.getIdEstado(), new Timestamp(System.currentTimeMillis()), SecurityUtils.getCurrentUserUidCia(), solicitudSobreesfuerzo.getIdSolicitudSE(), motivoRechazo) != 1)
            throw new IntranetException(ERROR_SOLICITUD_UPDATE_ESTADO);

        try {
            if (solicitudSobreesfuerzo.getIdEstado().equals(ESTADO_VALIDADA)) {
                // Si la solicitud es validada por RRHH, se añaden dias de sobreesfuerzo a las vacaciones del empleado adjunto a la solicitud
                EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(solicitudSobreesfuerzo.getIdCiaEmpleado())
                        .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

                if(emp.getDiasSobreesfuerzo()==null){
                    emp.setDiasSobreesfuerzo(0);
                }
                // Se calcula cuantos días hay de sobreesfuerzo
                int sumDiasSobreesfuerzo = emp.getDiasSobreesfuerzo() + solicitudSobreesfuerzo.getNumeroDias();
                // Se calcula el total días de vacaciones sumándole los días que se van a validar
                int sumDiasVacacionesTotal = emp.getDiasVacacionesTotal() + solicitudSobreesfuerzo.getNumeroDias();

                // Se actualizan los contadores de días de sobreesfuerzo y total de días de vacaciones
                empleadosRepository.updateDiasSobreesfuerzoEmpleado(sumDiasSobreesfuerzo,
                                                                    sumDiasVacacionesTotal,
                                                                    solicitudSobreesfuerzo.getIdCiaUsuarioModi(),
                                                                    emp.getIdCiaEmpleado());

                LocalDate hoy = LocalDate.now();
                LocalDate fechaCaducidad = hoy.plusMonths(4);
                Date fechaCaducidadDate = Date.valueOf(fechaCaducidad);
                solicitudesSobreesfuerzoRepository.updateFechaCaducidadSobreesfuerzo(solicitudSobreesfuerzo.getIdSolicitudSE(), fechaCaducidadDate);

                // Se envía email de validación al empleado y al mánager
                emailService.solicitudSobreesfuerzoValidada(SecurityUtils.getCurrentUserLogin(), solicitudSobreesfuerzo,
                                            empleadosRepository.getEmployeeByidCia(sobreesfuerzo.getIdCiaEmpleado()),
                                            empleadosRepository.getEmployeeByidCia(sobreesfuerzo.getIdCiaSolicitor()));

            //Si la solicitud es rechazada
            } else if (solicitudSobreesfuerzo.getIdEstado().equals(ESTADO_RECHAZADA)) {
                //Si la solicitud previamente ha sido validada
                if(sobreesfuerzo.getIdEstado().equals(ESTADO_VALIDADA)){
                    EmEmpleados emp = empleadosRepository.findByIdCiaEmpleado(solicitudSobreesfuerzo.getIdCiaEmpleado())
                            .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));

                    // Se calcula cuantos días hay de sobreesfuerzo
                    int restaDiasSobreesfuerzo = emp.getDiasSobreesfuerzo() - solicitudSobreesfuerzo.getNumeroDias();
                    // Se calcula el total días de vacaciones restándole los días que se van a validar
                    int restaDiasVacacionesTotal = emp.getDiasVacacionesTotal() - solicitudSobreesfuerzo.getNumeroDias();

                    // Actualizar los contadores de días de sobreesfuerzo y días de vacaciones totales
                    empleadosRepository.updateDiasSobreesfuerzoEmpleado(restaDiasSobreesfuerzo,
                                                                        restaDiasVacacionesTotal,
                                                                        solicitudSobreesfuerzo.getIdCiaUsuarioModi(),
                                                                        emp.getIdCiaEmpleado());
                }
                // Se envía email con el motivo del rechazo
                emailService.solicitudSobreesfuerzoRechazada(SecurityUtils.getCurrentUserLogin(), solicitudSobreesfuerzo,
                        empleadosRepository.getEmployeeByidCia(sobreesfuerzo.getIdCiaEmpleado()),
                        empleadosRepository.getEmployeeByidCia(sobreesfuerzo.getIdCiaSolicitor()), motivoRechazo);
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSolicitudSobreesfuerzo(EmDiasSobreesfuerzo emDiasSobreesfuerzo) throws IntranetException, MessagingException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(emDiasSobreesfuerzo.getIdCiaEmpleado())
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
        EmEmpleados manager = empleadosRepository.findByIdCiaEmpleado(emDiasSobreesfuerzo.getIdCiaSolicitor())
                .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
        EmDiasSobreesfuerzo emDiasSobreesfuerzo1 = new EmDiasSobreesfuerzo();
        emDiasSobreesfuerzo1.setIdCiaEmpleado(emDiasSobreesfuerzo.getIdCiaEmpleado());
        emDiasSobreesfuerzo1.setIdCiaSolicitor(emDiasSobreesfuerzo.getIdCiaSolicitor());
        emDiasSobreesfuerzo1.setNumeroDias(emDiasSobreesfuerzo.getNumeroDias());
        emDiasSobreesfuerzo1.setDiasPorConsumir(emDiasSobreesfuerzo.getNumeroDias());
        emDiasSobreesfuerzo1.setJustificacion(emDiasSobreesfuerzo.getJustificacion());
        emDiasSobreesfuerzo1.setIdEstado(emDiasSobreesfuerzo.getIdEstado());
        emDiasSobreesfuerzo1.setIdProyecto(emDiasSobreesfuerzo.getIdProyecto());
        solicitudesSobreesfuerzoRepository.save(emDiasSobreesfuerzo1);


        emailService.avisoSolicitudSobreesfuerzo(userLoggedIn, emDiasSobreesfuerzo, empleado, manager);

    }

    @Transactional
    @Scheduled(cron = "${comprobarCaducidadSobreesfuerzo}")
    public void calcularCaducidadDiasSobreesfuerzo() throws IntranetException, MessagingException {

        List<EmDiasSobreesfuerzo> listaDeSolicitudes = solicitudesSobreesfuerzoRepository.listaDiasSobreesfuerzoValidados();

        for(EmDiasSobreesfuerzo solicitud: listaDeSolicitudes){
            Date fechaCaducidad = solicitud.getFechaCaducidad();
            if(fechaCaducidad!=null){
                EmEmpleados empleado = empleadosRepository.findByIdCiaEmpleado(solicitud.getIdCiaEmpleado())
                        .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
                Date hoy = Date.valueOf(LocalDate.now());
                LocalDate hoyLocal = hoy.toLocalDate();
                LocalDate fechaCaducidadLocal = fechaCaducidad.toLocalDate();
                long diferenciaDeDias = ChronoUnit.DAYS.between(hoyLocal, fechaCaducidadLocal);

                if(hoy.after(fechaCaducidad)){
                    String hoyFormateado = hoyLocal.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                    empleado.setDiasSobreesfuerzo(empleado.getDiasSobreesfuerzo() - solicitud.getDiasPorConsumir());
                    solicitud.setIdEstado(5);
                    if(solicitud.getObservaciones() == null || solicitud.getObservaciones().isEmpty() || solicitud.getObservaciones().isBlank()){
                        solicitud.setObservaciones("Caducada el " + hoyFormateado);
                    }else{
                        solicitud.setObservaciones(solicitud.getObservaciones() + " - Caducada el " + hoyFormateado);
                    }
                    solicitud.setFechaModi(new Timestamp(System.currentTimeMillis()));

                }else if(diferenciaDeDias==15 && solicitud.getDiasPorConsumir()>0){
                    EmEmpleados manager = empleadosRepository.findByIdCiaEmpleado(empleado.getIdCiaManager())
                                    .orElseThrow(() -> new IntranetException(EMPLOYEE_NOT_FOUND));
                    emailService.avisoCaducidadSobreesfuerzo(empleado.getNombre(), solicitud, empleado, manager, fechaCaducidadLocal);
                }

            }
        }
    }


}
