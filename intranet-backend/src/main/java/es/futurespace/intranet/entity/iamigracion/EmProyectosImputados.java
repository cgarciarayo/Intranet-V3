package es.futurespace.intranet.entity.iamigracion;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Table(name = "EM_PROYECTOS_IMPUTADOS")
@Data
public class EmProyectosImputados {

    @EmbeddedId
    private ProyectosImputadosPK id;

    @Column(name = "ID_EMPLEADO_VAL")
    private Integer idEmpleadoValidador;

    @Column(name = "C_ESTADO")
    private String estado;

    @Column(name = "TX_OBSERVACIONES")
    private String observaciones;

    @Column(name = "F_ALTA")
    private Date fechaAlta;

    @Column(name = "TX_USUALTA")
    private String usuarioAlta;

    @Column(name = "F_MODI")
    private Date fechaModi;

    @Column(name = "TX_USUMODI")
    private String usuarioModi;
}
