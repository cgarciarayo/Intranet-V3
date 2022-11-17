package es.futurespace.intranet.entity.solicitudes;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Objects;

@Entity
@Data
@Table(name = "EM_DIAS_SOBREESFUERZO")
public class EmDiasSobreesfuerzo implements Serializable {

    @Id
    @Column(name = "idSolicitudSE", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idSolicitudSE;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idCiaSolicitor", nullable = false)
    private Integer idCiaSolicitor;

    @ManyToOne
    @JoinColumn(name = "idCiaSolicitor", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados emSolicitor;

    @Column(name = "numeroDias", nullable = false)
    private Integer numeroDias;

    @Column(name = "justificacion", nullable = false)
    private String justificacion;

    @Column(name = "idEstado", nullable = false)
    private Integer idEstado;

    @ManyToOne
    @JoinColumn(name = "idEstado", referencedColumnName = "idEstado", insertable = false, updatable = false)
    private CtEstadosSolicitud estadoSolicitud;

    @Column(name = "fechaAlta", nullable = false)
    private Timestamp fechaAlta;

    @Column(name = "fechaModi", nullable = false)
    private Timestamp fechaModi;

    @Column(name = "idCiaUsuarioModi", nullable = false)
    private Integer idCiaUsuarioModi;

    @ManyToOne
    @JoinColumn(name = "idCiaUsuarioModi", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados usuarioModi;

    public EmDiasSobreesfuerzo() {}

    public EmDiasSobreesfuerzo(Integer idSolicitudSE, Integer idCiaEmpleado, Integer idCiaSolicitor,
                               Integer numeroDias, String justificacion, Integer idEstado,
                               Timestamp fechaAlta, Timestamp fechaModi,
                               Integer idCiaUsuarioModi) {

        this.idSolicitudSE = idSolicitudSE;
        this.idCiaEmpleado = idCiaEmpleado;
        this.idCiaSolicitor = idCiaSolicitor;
        this.numeroDias = numeroDias;
        this.justificacion = justificacion;
        this.idEstado = idEstado;
        this.fechaAlta = fechaAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }
}
