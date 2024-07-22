package es.futurespace.intranet.entity.permisos;

import es.futurespace.intranet.dto.permisos.TipoPermisoDTO;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import lombok.Data;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "CT_TIPOS_PERMISO")
@Data
public class CtTipoPermiso implements Serializable {

    @Id
    @Column(name ="idTipoPermiso", length = 11,nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoPermiso;

    @Column(name = "idActividad",length = 5,nullable = false)
    private Integer idActividad;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "idActividad",referencedColumnName = "idTipoActividad", insertable = false, updatable = false)
    CtTiposActividad actividad;

    @Column(name = "nombre",length = 250,nullable = false)
    private String nombre;
    @Column(name = "dias",length = 2,nullable = false)
    private Integer dias;
    @Column(name="descripcion", length = 500)
    private String descripcion;
    @Column(name = "casoPorHoras",nullable = false)
    private Boolean casoPorHoras;

    @Column(name="fechaBaja")
    private java.util.Date fechaBaja;


    public CtTipoPermiso() {
    }
    
    public boolean equalsDTO(TipoPermisoDTO o) {
        if (o == null) return false;
        return Objects.equals(idActividad, o.getIdActividad()) && Objects.equals(nombre, o.getNombre()) && Objects.equals(dias, o.getDias()) && Objects.equals(descripcion, o.getDescripcion()) && Objects.equals(casoPorHoras, o.getCasoPorHoras());
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTipoPermiso, idActividad, actividad, nombre, dias, descripcion, casoPorHoras, fechaBaja);
    }
}
