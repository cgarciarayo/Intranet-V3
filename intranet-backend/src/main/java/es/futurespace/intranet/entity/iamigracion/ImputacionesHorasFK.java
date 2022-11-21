package es.futurespace.intranet.entity.iamigracion;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.sql.Date;

@Embeddable
@Data
public class ImputacionesHorasFK implements Serializable {

    @Column(name = "ID_EMPLEADO")
    private Integer idEmpleado;

    @Column(name = "ID_PROYECTO")
    private Integer idProyecto;

    @Column(name = "F_INICIO")
    private Date fechaInicio;

    @Column(name = "F_FIN")
    private Date fechaFin;

    @Column(name = "ID_TIPOACT")
    private Integer idTipoActividad;

    @Column(name = "F_ACTIVIDAD")
    private Date fechaActividad;
}
