package es.futurespace.intranet.dto.proyectos;

import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class PrEquiposTrabajoApiMapper implements Function<PrEquiposTrabajo, PrEquiposTrabajoApiDTO> {
    @Override
    public PrEquiposTrabajoApiDTO apply(PrEquiposTrabajo prEquiposTrabajo){
        return new PrEquiposTrabajoApiDTO(prEquiposTrabajo.getIdEquipoTrabajo(),
                                          prEquiposTrabajo.getIdCiaEmpleado(),
                                          prEquiposTrabajo.getIdProyecto(),
                                          prEquiposTrabajo.getFechaAlta(),
                                          prEquiposTrabajo.getIdCiaUsuarioAlta(),
                                          prEquiposTrabajo.getFechaModi(),
                                          prEquiposTrabajo.getIdCiaUsuarioModi(),
                                          prEquiposTrabajo.getDedicacion(),
                                          prEquiposTrabajo.getFechaInicio(),
                                          prEquiposTrabajo.getFechaFin(),
                                          prEquiposTrabajo.getEstado());
    }
}
