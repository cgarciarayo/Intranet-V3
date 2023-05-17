package es.futurespace.intranet.entity.permisos;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "CT_TIPOS_PERMISO")
@Data
public class CtTipoPermiso implements Serializable {

    @Id
    @Column(name ="idTipoPermiso", length = 11,nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoPermiso;
    @Column(name = "nombre",length = 100,nullable = false)
    private String nombre;
    @Column(name = "dias",length = 2,nullable = false)
    private Integer dias;
    @Column(name="descripcion", length = 300)
    private String descripcion;
    @Column(name = "casoPorHoras",nullable = false)
    private Boolean casoPorHoras;
    @Column(name="condicionEspecial",nullable = false)
    private Boolean condicionEspecial;

    @Column(name = "descCondicionEspecial",length = 300)
    private String descCondicionEspecial;

    @Column(name = "diasExtra",length = 2)
    private Integer diasExtra;
    @Column(name="fechaBaja")
    private java.util.Date fechaBaja;

    public CtTipoPermiso(Integer idTipoPermiso, String nombre, Integer dias, String descripcion, Boolean casoPorHoras, Boolean condicionEspecial, String descCondicionEspecial, Integer diasExtra, Date fechaBaja) {
        this.idTipoPermiso = idTipoPermiso;
        this.nombre = nombre;
        this.dias = dias;
        this.descripcion = descripcion;
        this.casoPorHoras = casoPorHoras;
        this.condicionEspecial = condicionEspecial;
        this.descCondicionEspecial = descCondicionEspecial;
        this.diasExtra = diasExtra;
        this.fechaBaja = fechaBaja;
    }

    public CtTipoPermiso() {
    }
}
