package es.futurespace.intranet.entity.vacaciones;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

@Entity
@Data
@Table(name="VC_PERIODOS_VACACIONES")
public class VcPeriodosVacaciones implements Serializable {

    @Id
    @Column(name = "idPeriodoVacaciones", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idPeriodoVacaciones;

    @Column(name = "idSolicitudVacaciones", nullable = false)
    private Integer idSolicitudVacaciones;


    @Column(name= "idCiaEmpleado")
    private Integer idCiaEmpleado;


    @Column(name = "fechaInicio")
    private java.sql.Date fechaInicio;

    @Column(name = "fechaFin")
    private java.sql.Date fechaFin;

    @Column(name = "fechaAlta")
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
