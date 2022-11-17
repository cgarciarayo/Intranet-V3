package es.futurespace.intranet.entity.solicitudes;


import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Data
@Table(name = "CT_ESTADOS_SOLICITUD")
public class CtEstadosSolicitud implements Serializable {

    @Id
    @Column(name = "idEstado", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstado;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    public CtEstadosSolicitud() {}

    public CtEstadosSolicitud(Integer idEstado, String estado, String descripcion) {
        this.idEstado = idEstado;
        this.estado = estado;
        this.descripcion = descripcion;
    }
}
