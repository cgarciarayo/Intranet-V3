package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.RequestParam;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Date;
import java.util.List;

public interface ConsultaVacacionesService {
     List<EmPeticionesVacaciones> getPeticionesVacaciones(@RequestParam String periodo,
                                                                 @RequestParam List<Integer> idsEmpleados,
                                                                 @RequestParam List<Integer> idsEmpleadosManager,
                                                                 @RequestParam char estadoAbrev);
     List<EmPeticionesVacaciones> getPeticionesVacacionesPL(@RequestParam String periodo,
                                                                 @RequestParam List<Integer> idsEmpleados,
                                                                 @RequestParam List<Long> idsProyectos,
                                                                 @RequestParam char estadoAbrev);

     List<EmPeticionesVacaciones> getPeticionesVacacionesManager(@RequestParam String periodo,
                                                                      @RequestParam List<Integer> idsEmpleados,
                                                                      @RequestParam char estadoAbrev);

    List<EmEmpleados> getEmpleadosManager(List<Long> idsEmpleados, Date fIni, Date fFin);

    JSONObject serializaPeticionVacaciones(List<EmPeticionesVacaciones> peticiones, Date fInicio, Date fFin);

    ModelAndView RetornarModelAndView(List<EmPeticionesVacaciones> peticiones);
}
