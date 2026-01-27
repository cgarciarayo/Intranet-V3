package es.futurespace.intranet.entity.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;

import jakarta.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

@Entity
@Table(name = "EM_DIAS_SOBREESFUERZO")
@Data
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

    @Column(name = "diasPorConsumir")
    private Integer diasPorConsumir;

    @Column(name = "justificacion", nullable = false)
    private String justificacion;

    @Column(name = "idEstado", nullable = false)
    private Integer idEstado;

    @ManyToOne
    @JoinColumn(name = "idEstado", referencedColumnName = "idEstado", insertable = false, updatable = false)
    private CtEstadosSolicitud estadoSolicitud;

    @Column(name = "fechaAlta")
    private Timestamp fechaAlta;

    @Column(name = "fechaModi")
    private Timestamp fechaModi;

    @Column(name = "fechaCaducidad")
    private Date fechaCaducidad;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "idProyecto", nullable = false)
    private Integer idProyecto;

    @Column (name = "observaciones")
    private String observaciones;

}
