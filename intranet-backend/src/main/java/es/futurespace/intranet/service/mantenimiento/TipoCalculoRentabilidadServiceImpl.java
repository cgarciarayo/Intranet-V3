package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.proyectos.ProyectosDTO;
import es.futurespace.intranet.dto.rentabilidad.CtTipoCalculoRentabilidadDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesProyectosRepository;
import es.futurespace.intranet.repository.mantenimiento.TipoCalculoRentabilidadRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import es.futurespace.intranet.utils.SecurityUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Service
@Log4j2
public class TipoCalculoRentabilidadServiceImpl implements TipoCalculoRentabilidadService {

    private final TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository;

    private final ProyectoService proyectoService;

    private final PuestosService puestosService;

    private final PuestosHistoricoService puestosHistoricoService;

    private final ProyectoRepository proyectoRepository;

    private final IaImputacionesProyectosRepository iaImputacionesProyectosRepository;

    private final IaImputacionesHorasRepository iaImputacionesHorasRepository;

    public TipoCalculoRentabilidadServiceImpl(TipoCalculoRentabilidadRepository tipoCalculoRentabilidadRepository,
                                              ProyectoService proyectoService,
                                              PuestosService puestosService,PuestosHistoricoService puestosHistoricoService,
                                              ProyectoRepository proyectoRepository,
                                              IaImputacionesProyectosRepository iaImputacionesProyectosRepository,
                                              IaImputacionesHorasRepository iaImputacionesHorasRepository) {
        this.tipoCalculoRentabilidadRepository = tipoCalculoRentabilidadRepository;
        this.proyectoService = proyectoService;
        this.puestosService = puestosService;
        this.puestosHistoricoService = puestosHistoricoService;
        this.proyectoRepository = proyectoRepository;
        this.iaImputacionesProyectosRepository = iaImputacionesProyectosRepository;
        this.iaImputacionesHorasRepository = iaImputacionesHorasRepository;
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

            /************************************************************************************************
             * Modificación: antes de la fecha de arranque y de inicio, se debe comprobar                   *
             * si hay imputaciones de tipo 21 al proyecto, de ser así, la fecha a                           *
             * tener en cuenta será la de la primara imputación. De no ser así, se comprobará la fecha de   *
             * arranque, y si no, la fecha de inicio.                                                       *
             ************************************************************************************************/

            Date fecha = null;
            List<java.util.Date> fechasImputacion;
            List<Integer> iaImputacionesProyectos = iaImputacionesProyectosRepository.getImputacionesDesarolloProducto(idProyecto);

            if(iaImputacionesProyectos != null && !iaImputacionesProyectos.isEmpty()) //1- Primero se comprueba si hay fechas de "primera imputación".
            {
                fechasImputacion = iaImputacionesHorasRepository.findFechasImputacion(idProyecto); //...y mediante la nueva Query se consiguen las...
                fecha = Collections.min(fechasImputacion); //...fechas de imputacion.
            }
            else //2 - Si no hay fecha de primera imputación, se comprueba la fecha de arranque...
            {   //3 - ...y si no hay, la fecha de inicio.
                fecha = proyecto.getProyecto().getFechaArranqueProyecto() != null ? proyecto.getProyecto().getFechaArranqueProyecto() :
                        proyecto.getProyecto().getFechaInicio();
            }
            tipoDto.setCosteHora(puestosHistoricoService.obtenerCosteHora(tipoDto.getIdPuesto(), (java.sql.Date) fecha));
        }

        return tipoDto;
    }
}