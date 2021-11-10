package es.futurespace.intranet.service.proyectos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.Mail;

import javax.validation.constraints.NotNull;
import java.sql.Date;
import java.util.List;

public interface EquiposTrabajoService {

    List<Mail> saveEquipoTrabajo(List<EmEmpleados> empleadosList, Integer idProyecto) throws IntranetException;

    List<Mail> updateEquipoTrabajo(List<EmEmpleados> empleadosList, Integer idProyecto) throws IntranetException;

    List<PrEquiposTrabajo> findByIds(List<Integer> idsProyectos, String currentUserLogin) throws IntranetException;

    List<PrProyectos> getAllProjectsAssignedEmployeeSinceDate(Integer idCiaEmpleado, Date date) throws IntranetException;

    void validateEquiposTrabajo(List<EmEmpleados> empleadosList, @NotNull Integer idProyecto) throws IntranetException;
}
