package es.futurespace.intranet.entity.vacaciones;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;

@Entity
@Table(name = "VC_SOLICITUDES_VACACIONES_PROYECTO")
@Data
public class VcSolicitudesVacacionesProyecto {

    @Id
    @Column(name = "idSolicitudVacacionesProyecto", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idSolicitudVacacionesProyecto;

    @Column(name = "idSolicitudVacaciones")
    private Integer idSolicitudVacaciones;

    @ManyToOne
    @JoinColumn(name = "idSolicitudVacaciones",
            referencedColumnName = "idSolicitudVacaciones", insertable = false, updatable = false)
    private VcSolicitudesVacaciones solicitudVacaciones;

    @Column(name = "idProyecto")
    private Integer idProyecto;

    @ManyToOne
    @JoinColumn(name = "idProyecto",
            referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Column(name = "idEstadoVacaciones")
    private Integer idEstadoVacaciones;

    @ManyToOne
    @JoinColumn(name = "idEstadoVacaciones",
            referencedColumnName = "idEstadoVacaciones", insertable = false, updatable = false)
    private CtEstadosVacaciones estadoVacaciones;

    @Column(name = "fechaAlta", nullable = false, insertable = false,updatable = false)
    private java.util.Date fechaAlta;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;
}
