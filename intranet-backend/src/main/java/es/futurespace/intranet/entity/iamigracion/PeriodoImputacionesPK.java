package es.futurespace.intranet.entity.iamigracion;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.sql.Date;

@Embeddable
@Data
public class PeriodoImputacionesPK implements Serializable {

    @Column(name = "ID_EMPLEADO", nullable = false)
    private Integer idEmpleado;

    @Column(name = "F_INICIO")
    private Date fechaInicio;

    @Column(name = "F_FIN")
    private Date fechaFin;
}
