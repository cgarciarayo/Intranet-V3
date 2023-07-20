package es.futurespace.intranet.entity.vacaciones;

import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "VC_PERIODOS_VACACIONES")
@Data
public class VcPeriodosVacaciones implements Serializable {

    @Id
    @Column(name = "idPeriodoVacaciones", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPeriodoVacaciones;

    @Column(name = "idSolicitudVacaciones", nullable = false)
    private Integer idSolicitudVacaciones;


    @Column(name = "idCiaEmpleado")
    private Integer idCiaEmpleado;


    @Column(name = "fechaInicio")
    private java.sql.Date fechaInicio; //TODO: Not nullable en bbdd

    @Column(name = "fechaFin")
    private java.sql.Date fechaFin; ////TODO: Not nullable en bbdd, JAVA SQL DATE!

    @Column(name = "fechaAlta", insertable = false)
    private Date fechaAlta;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi",insertable = false)
    private Date fechaModi;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;
}
