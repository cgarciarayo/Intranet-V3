package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
import javafx.util.Pair;
import org.springframework.lang.NonNull;

import javax.mail.MessagingException;
import java.sql.Date;
import java.util.List;

public interface VacacionesService {

    //////////////////////////////////////////////// Solicitudes \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    //Metodo que almacena las solicitudes de vacaciones
    List<VcSolicitudesVacaciones> saveUserVacationRequests(@NonNull List<Date> diasSolicitados, Integer idCiaEmpleado) throws IntranetException, MessagingException;
    //Metodo que devuelve las todas solicitudes de vacaciones del empleado seleccionado por su idCia
    List<VcSolicitudesVacaciones> getUserVacationRequests(Integer idCiaEmpleado) throws IntranetException;
    // Metodo que devuelve los validadores pendientes correspondientes a la solicitud dada por su id
    List<EmEmpleados> getPendingValidatorsOfVacationRequest(Integer idSolicitudVacaciones);
    //Metodo que cancela una solicitud de vacaciones dada por su idPeticionesVacaciones
    VcSolicitudesVacaciones cancelVacationRequest(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException, MessagingException;
    //Gestor de envio de correos de vacaciones, envia correos de vacaciones para las operaicones de guardado, cancelacion, recordatorio y validacion
    void vacationRequestMailSender(VcSolicitudesVacaciones solicitudVacaciones, String tipoOperacion, Integer userUidCia) throws IntranetException, MessagingException;

    ////////////////////////////////////////////////// Validacion \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    //Metodo que cambia el estado de una solicitud a disfrutada
    void enjoyVacationRequest(Integer idSolicitudVacaciones, Integer userUidCia) throws IntranetException;
    //Método que devuelve una lista con los empleados y sus solicitudes sin validar por el RT
    List<Pair<PrProyectos,List<VcSolicitudesVacaciones>>> getVacations2ValidateByRT(Integer userUidCia);
    //Método que devuelve una lista de solicitudes de vacaciones pendientes de validar por el PL y el Manager
    List<VcSolicitudesVacaciones> getSolicitudesVacacionesPendienteValidarPLManager();
    //Método que devuelve una lista de solicitudes de vacaciones según el estado de la solicitud
    List<VcSolicitudesVacaciones> findByIdEstadoVacaciones(Integer idEstadoVacaciones);

}
