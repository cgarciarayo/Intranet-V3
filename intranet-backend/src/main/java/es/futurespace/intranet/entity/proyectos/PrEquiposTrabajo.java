package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;
import org.hibernate.annotations.Type;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "PR_EQUIPOS_TRABAJO")
@Data
public class PrEquiposTrabajo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    
    @Column(name = "idEquipoTrabajo", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEquipoTrabajo;

    @Column(name = "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idProyecto",nullable = false)
    private Integer idProyecto;

    @ManyToOne
    @JoinColumn(name = "idProyecto", nullable = false, referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta", nullable = false)
    private Date fechaAlta;

    @NotNull
    @Column(name = "idCiaUsuarioAlta", length = 4, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 4)
    private Integer idCiaUsuarioModi;

    @Column(name = "dedicacion", length = 3,nullable = false)
    private Integer dedicacion;

    @Column(name = "fechaInicio")
    private java.sql.Date fechaInicio;

    @Column(name = "fechaFin")
    private java.sql.Date fechaFin;

    @Column(name = "estado", length = 3, nullable = false)
    private Integer estado;
}
