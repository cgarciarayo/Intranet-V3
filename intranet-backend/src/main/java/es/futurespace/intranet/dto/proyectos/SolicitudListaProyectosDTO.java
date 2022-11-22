package es.futurespace.intranet.dto.proyectos;

import lombok.Data;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Data
public class SolicitudListaProyectosDTO {
    private Pageable pageable;
    private List<Integer> unidadesEjecucion;
    private boolean activos;
    private String searchByCode;
    private String searchByName;
    private String filterStartDateDesde;
    private String filterStartDateHasta;
    private String filterEndDateDesde;
    private String filterEndDateHasta;
    private String filterWarrantyDateDesde;
    private String filterWarrantyDateHasta;
    private String filterKickOffDate;
    private List<Integer> estados;
    private List<Integer> clientesSelectedIds;
    private List<Integer> rtsSelectedIds;
    private List<Integer> rcsSelectedIds;
    private List<Integer> proyectosPadreSelectedIds;
    private boolean filterEquipoTrabajo;
    private boolean filterOferta;
    private boolean filterPedido;
}
