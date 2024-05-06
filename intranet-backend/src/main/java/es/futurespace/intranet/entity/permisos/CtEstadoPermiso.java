package es.futurespace.intranet.entity.permisos;

import lombok.Data;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name="CT_ESTADOS_PERMISOS")
@Data
public class CtEstadoPermiso implements Serializable {
    @Id
    @Column(name="idEstado",length = 11,nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstado;
    @Column(name="estado",length = 100,nullable = false)
    private String estado;

    public CtEstadoPermiso(Integer idEstado, String estado) {
        this.idEstado = idEstado;
        this.estado = estado;
    }

    public CtEstadoPermiso() {
    }
}
