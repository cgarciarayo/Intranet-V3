package es.futurespace.intranet.entity.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "VC_SOLICITUDES_VACACIONES")
@Data
public class VcSolicitudesVacaciones implements Serializable {

    @Id
    @Column(name = "idSolicitudVacaciones", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idSolicitudVacaciones;

    @Column(name = "idEstadoVacaciones")
    private Integer idEstadoVacaciones;

    @ManyToOne
    @JoinColumn(name = "idEstadoVacaciones",
            referencedColumnName = "idEstadoVacaciones", insertable = false, updatable = false)
    private CtEstadosVacaciones estadoVacaciones;

    @Column(name = "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Type(type = "string")
    @Column(name = "descripcion", length = 300)
    private String descripcion;

    @Column(name = "diasPasadoConsumidos")
    private Integer diasPasadoConsumidos;


    @Column(name = "diasPresenteConsumidos")
    private Integer diasPresenteConsumidos;

    @Column(name = "diasSobreEsfuerzoConsumidos")
    private Integer diasSobreEsfuerzoConsumidos;

    /*@Column(name = "diasFuturoConsumidos")
    private Integer diasFuturoConsumidos;*/

    @Column(name = "fechaAlta",updatable = false,nullable = false,insertable = false)
    private java.util.Date fechaAlta;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi",updatable = false,nullable = false,insertable = false)
    private java.util.Date fechaModi;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Type(type = "integer")
    @Column(name = "correoCodError")
    private Integer correoCodError;
}
