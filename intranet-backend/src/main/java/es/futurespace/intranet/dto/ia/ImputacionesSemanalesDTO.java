package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.util.List;

@Data
public class ImputacionesSemanalesDTO {

    private String unidadEjecucion;

    private String lineaNegocio;

    private Integer idProyectoPadre;

    private Integer idProyecto;

    private String proyecto;

    private String tipoProyecto;

    private String cliente;

    private String actividad;

    private List<ImputacionesMesDTO> imputacionesMes;
}
