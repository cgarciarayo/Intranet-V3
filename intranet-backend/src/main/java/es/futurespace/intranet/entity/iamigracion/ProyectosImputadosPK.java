package es.futurespace.intranet.entity.iamigracion;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.sql.Date;

@Embeddable
@Data
public class ProyectosImputadosPK implements Serializable {

    @Column(name = "ID_EMPLEADO", nullable = false)
    private Integer idEmpleado;

    @Column(name = "ID_PROYECTO", nullable = false)
    private Integer idProyecto;

    @Column(name = "F_INICIO", nullable = false)
    private Date fechaInicio;

    @Column(name = "F_FIN", nullable = false)
    private Date fechaFin;
}
