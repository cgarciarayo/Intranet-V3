package es.futurespace.intranet.dto.proyectos;

import lombok.Data;
import java.util.Date;

@Data
public class ProyectoDTO {
    private Integer idProyecto;
    private String nombre;
    private Date fechaInicio;
    private Date fechaFin;
    private Date fechaGarantia;
    private Date fechaArranqueProyecto;
    private String lugar;
    private String observaciones;
    private Integer idTipoProyecto;
    private Integer idProyectoPadre;
    private Integer idCliente;
    private Integer idCompania;
    private Integer idUnidadEjecucion;
    private Integer idCiaRT;
    private Integer idCiaSegundoRT;
    private Integer idCiaRC;
    private Integer idEstadoProyecto;
    private Integer idTipoDesarrollo;
    private Integer idTipoGestorDocumental;
    private String nombreProyectoPadre;


    // private ClienteDTO cliente;
    // private ProyectoDTO proyectoPadre;
}



