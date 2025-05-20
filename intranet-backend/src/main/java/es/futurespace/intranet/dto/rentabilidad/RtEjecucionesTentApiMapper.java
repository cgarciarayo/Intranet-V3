package es.futurespace.intranet.dto.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class RtEjecucionesTentApiMapper implements Function<RtEjecucionesRent, RtEjecucionesRentApiDTO> {
    @Override
    public RtEjecucionesRentApiDTO apply (RtEjecucionesRent rtEjecuciones){
        return new RtEjecucionesRentApiDTO(
                rtEjecuciones.getIdEjecucion(),
                rtEjecuciones.getIdProyecto(),
                rtEjecuciones.getIdTipoCalculoRentabilidad(),
                rtEjecuciones.getMes(),
                rtEjecuciones.getValor(),
                rtEjecuciones.getFechaAlta(),
                rtEjecuciones.getIdCiaUsuarioAlta(),
                rtEjecuciones.getFechaModi(),
                rtEjecuciones.getIdCiaUsuarioModi(),
                rtEjecuciones.getEditable());
    }
}
