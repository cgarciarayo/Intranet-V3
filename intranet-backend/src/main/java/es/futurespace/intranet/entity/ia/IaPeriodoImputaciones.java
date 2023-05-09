package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "IA_PERIODO_IMPUTACIONES")
@Data
@NoArgsConstructor
public class IaPeriodoImputaciones implements Serializable {

    @Id
    @Column(name = "idPeriodoImputacion", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPeriodoImputacion;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @Column(name = "fechaInicio") //TODO: SQL DATES!, not nullables en BBDD
    private java.sql.Date fechaInicio;

    @Column(name = "fechaFin")
    private java.sql.Date fechaFin;//TODO: Not nullable en bbdd

    @ManyToOne
    @JoinColumn(name = "idEstadoImputacion", referencedColumnName = "idEstadoImputacion", insertable = false, updatable = false)
    private CtEstadosImputaciones estadoImputacion;

    @Column(name = "idEstadoImputacion")
    private Integer idEstadoImputacion;

    @Column(name = "observaciones")
    private String observaciones;

    @ManyToOne
    @JoinColumn(name = "idCiaValidador", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados validador;

    @Column(name = "idCiaValidador")
    private Integer idCiaValidador;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta; //TODO: Not nullable en bbdd

    @Column(name = "fechaAlta")
    private Date fechaAlta; //TODO: Not nullable en bbdd

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaModi")
    private Date fechaModi;

}
