package es.futurespace.intranet.service.vacaciones;

import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.vacaciones.EmPeticionesVacaciones;
import es.futurespace.intranet.exception.IntranetException;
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
                                                                 @RequestParam char estadoAbrev) throws IntranetException;
     List<EmPeticionesVacaciones> getPeticionesVacacionesPL(@RequestParam String periodo,
                                                                 @RequestParam List<Integer> idsEmpleados,
                                                                 @RequestParam List<Integer> idsProyectos,
                                                                 @RequestParam char estadoAbrev);

     List<EmPeticionesVacaciones> getPeticionesVacacionesManager(@RequestParam String periodo,
                                                                      @RequestParam List<Integer> idsEmpleados,
                                                                      @RequestParam char estadoAbrev) ;

    List<EmEmpleados> getEmpleadosManager(List<Integer> idsEmpleados, Date fIni, Date fFin);

    JSONObject serializaPeticionVacaciones(List<EmPeticionesVacaciones> peticiones, Date fInicio, Date fFin);

    ModelAndView RetornarModelAndView(String periodo, List<EmPeticionesVacaciones> peticiones, char estadoAbrev) ;

    JSONObject serializaDiasVacacionesManager(List<EmEmpleados> empleados) throws IntranetException;

    JSONObject serializaPeticionVacacionesPL(List<EmPeticionesVacaciones> peticiones, List<PrEquiposTrabajo> proyectosEmpleados, java.sql.Date fInicio, java.sql.Date fFin);

    JSONObject serializaPeticionVacacionesManager(List<EmPeticionesVacaciones> peticiones, java.sql.Date fInicio, java.sql.Date fFin);

    List<Long> getIdsEstadosDeVacaciones(char estadoDevacacionesAbreviado);
}
