package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.dto.rentabilidad.CtTipoCalculoRentabilidadDTO;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoCalculoRentabilidadRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.utils.SecurityUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

@Service
@Log4j2
public class TipoCalculoRentabilidadServiceImpl implements TipoCalculoRentabilidadService {

    private final TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository;

    private final ProyectoService proyectoService;

    private final PuestosService puestosService;

    private final PuestosHistoricoService puestosHistoricoService;

    private final ProyectoRepository proyectoRepository;

    public TipoCalculoRentabilidadServiceImpl(TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository,
                                              ProyectoService proyectoService,
                                              PuestosService puestosService,PuestosHistoricoService puestosHistoricoService,
                                              ProyectoRepository proyectoRepository) {
        this.tipoCalculoRentabilidadRepository = tipoCalculoRentabilidadRepository;
        this.proyectoService = proyectoService;
        this.puestosService = puestosService;
        this.puestosHistoricoService = puestosHistoricoService;
        this.proyectoRepository = proyectoRepository;
    }

    @Override
    public List<CtTipoCalculoRentabilidadDTO> getAllTipoCalculoRentabilidad(Integer idProyecto) throws IntranetException {
        List<CtTipoCalculoRentabilidadDTO> result = new ArrayList<>();
        for(CtTipoCalculoRentabilidad tipo : tipoCalculoRentabilidadRepository.findAllExceptNone()) {
            result.add(mapToDto(tipo, idProyecto));
        }
        return result;
    }

    private CtTipoCalculoRentabilidadDTO mapToDto(CtTipoCalculoRentabilidad tipo, Integer idProyecto) throws IntranetException {
        CtTipoCalculoRentabilidadDTO tipoDto = new CtTipoCalculoRentabilidadDTO();
        tipoDto.setIdTipoCalculoRent(tipo.getIdTipoCalculoRent());
        tipoDto.setDescripcion(tipo.getDescripcion());
        tipoDto.setPrioridad(tipo.getPrioridad());
        tipoDto.setEditable(tipo.getEditable());

        if(tipo.getPuesto() != null){
            tipoDto.setIdPuesto(tipo.getPuesto().getIdPuesto());

            String userLoggedIn = SecurityUtils.getCurrentUserLogin();
            ProyectosDTO proyecto = proyectoService.getProyectoDTO(idProyecto, userLoggedIn);
            Date fecha = proyecto.getProyecto().getFechaArranqueProyecto() != null ? proyecto.getProyecto().getFechaArranqueProyecto() :
                    proyecto.getProyecto().getFechaInicio();
            tipoDto.setCosteHora(puestosHistoricoService.obtenerCosteHora(tipoDto.getIdPuesto(), fecha));
        }

        return tipoDto;
    }
}