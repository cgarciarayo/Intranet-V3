package es.futurespace.intranet.entity.proyectos;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Objects;

@Entity
@Data
@Table(name="CT_TIPOS_GESTOR_DOCUMENTAL")
public class CtTiposGestorDocumental {
    @Id
    @Column(name="IdTipoGestorDocumental")
    private Integer id;

    @Column(name="descripcion", nullable = false)
    private String descripcion;

    public CtTiposGestorDocumental(Integer id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }

    public CtTiposGestorDocumental() {
    }

}
