package es.futurespace.intranet.dto.proyectos;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
public class ApiPrPoyectosDTO {
    String nombre;
    Integer idProyectoPadre;
    Integer idUnidadEjecucion;
    Integer idLineasNegocio;
    Date fechaInicio;
    Date fechaFin;
    Date fechaGarantia;
    Integer idCiaRT;
    Integer idCiaSegundoRT;
    Integer idCiaRC;
    Integer idEstadoProyecto;
    Integer idTipoProyecto;
    Integer idTipoDesarrollo;
    Integer idCliente;
    String lugar;
    Integer idTipoGestorDocumental;
    String observaciones;
    Date fechaAlta;
    Integer idCiaUsuarioAlta;
    Date fechaModi;
    Integer idCiaUsuarioModi;
    Integer idCompania;
    Date fechaArranqueProyecto;
    Date fechaBaja;
}
