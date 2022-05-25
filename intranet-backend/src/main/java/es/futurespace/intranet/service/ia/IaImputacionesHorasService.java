package es.futurespace.intranet.service.ia;


import es.futurespace.intranet.dto.ia.ImputacionesEmpleadoDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletResponse;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public interface IaImputacionesHorasService {

    List<IaImputacionesHoras> getAllIas();

    List<ImputacionesEmpleadoDTO> searchIasEmployee(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto, List<Integer> idUnidadEjecucion);

    ModelAndView getIAConsultaEmpleadoExcel(Integer idCiaEmpleado,
                                            Date fechaInicio,
                                            Date fechaFin,
                                            List<Integer> idProyecto,
                                            List<Integer> idUnidadEjecucion,
                                            HttpServletResponse response,
                                            String userLogged)
            throws IntranetException;

    List<EmEmpleados> getEmpleadosSinImputacion(Integer idProyecto, String fechaInicio, String fechaFin);

}
