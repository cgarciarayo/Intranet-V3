package es.futurespace.intranet.entity.solicitudes;

import lombok.Data;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "CT_ESTADOS_SOLICITUD")
@Data
public class CtEstadosSolicitud implements Serializable {

    @Id
    @Column(name = "idEstado", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstado;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;
}
