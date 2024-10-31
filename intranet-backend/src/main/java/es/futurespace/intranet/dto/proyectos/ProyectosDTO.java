package es.futurespace.intranet.dto.proyectos;

import es.futurespace.intranet.dto.EmpleadoEquipoDTO;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.proyectos.PrPedidos;
import lombok.Data;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.validator.constraints.UniqueElements;

import java.sql.Date;
import java.util.List;

/**
 * Esta clase es un DTO para el modal de alta y edición de proyectos
 */
@Data
public class ProyectosDTO {

    private static final Logger log = LogManager.getLogger(ProyectosDTO.class);

    private FichaProyectoDTO proyecto;
    private Date fechaAlta;

    @UniqueElements
    private List<EmEmpleados> validadores;
    @UniqueElements
    private List<EmEmpleados> equiposTrabajo;

    private List<EmpleadoEquipoDTO> empleadosEquipo;

    private List<PrPedidos> pedidos;

    private List<PrOfertas> ofertas;



    public List<EmpleadoEquipoDTO> getEmpleadosEquipo(){
        return empleadosEquipo;
    }
}


