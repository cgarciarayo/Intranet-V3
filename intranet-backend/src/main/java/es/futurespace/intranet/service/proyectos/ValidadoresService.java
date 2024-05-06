package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.exception.IntranetException;

import jakarta.mail.MessagingException;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public interface ValidadoresService {

    List<PrValidadores> getValidadoresByIdProyecto(@NotNull Integer idProyecto, String userLogged) throws IntranetException;

    void saveValidadoresForNewProject(@NotNull List<EmEmpleados> empleadosList, @NotNull Integer idProyecto) throws IntranetException, MessagingException;

    void updateValidadoresProyecto(@NotNull List<EmEmpleados> empleadosList, @NotNull Integer idProyecto) throws IntranetException, MessagingException;

    void validateValidadores(@NotNull List<EmEmpleados> empleadosList, Integer idProyecto) throws IntranetException;
}
