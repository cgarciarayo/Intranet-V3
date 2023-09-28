package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;

@Data
public class RentabilidadProyectoDTO {

    private Integer codigo;

    private String nombre;

    private String unidadEjecucion;

    private String LineaNegocio;

    private String fechaInicio;

    private String fechaFin;

    private Boolean activo;

    private Integer codigoPadre;

    private String cliente;

    private Float valorOferta;

    private Float rentabilidadMinimaObjetivo;

    private Float rentabilidadInicial;

    private Float rentabilidadActualFinal;

    private Float rentabilidadFechaFin;

    private String rentabilidad;

    private String estado;
}
