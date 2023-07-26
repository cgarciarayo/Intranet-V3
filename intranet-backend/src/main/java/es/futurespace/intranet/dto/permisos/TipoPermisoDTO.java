package es.futurespace.intranet.dto.permisos;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TipoPermisoDTO {

    private Integer idTipoPermiso;
    private String nombre;
    private Integer idActividad;
    private CtTiposActividad actividad;
    private Integer dias;
    private String descripcion;
    private Boolean casoPorHoras;

    private Boolean condicionEspecial;
    private String descCondicionEspecial;
    private Integer diasExtra;

    private java.util.Date fechaBaja;
    private Boolean enUso;

    public TipoPermisoDTO(CtTipoPermiso tipoPermiso,Boolean enUso){
        this.idTipoPermiso=tipoPermiso.getIdTipoPermiso();
        this.nombre=tipoPermiso.getNombre();
        this.dias=tipoPermiso.getDias();
        this.descripcion=tipoPermiso.getDescripcion();
        this.casoPorHoras=tipoPermiso.getCasoPorHoras();
        this.condicionEspecial=tipoPermiso.getCondicionEspecial();
        this.descCondicionEspecial=tipoPermiso.getDescCondicionEspecial();
        this.diasExtra=tipoPermiso.getDiasExtra();
        this.fechaBaja=tipoPermiso.getFechaBaja();
        this.idActividad=tipoPermiso.getIdActividad();
        this.actividad=tipoPermiso.getActividad();
        this.enUso=enUso;
    }


}
