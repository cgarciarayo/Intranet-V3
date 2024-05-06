package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "AL_ALARMAS")
@Data
public class AlAlarmas {

    @Id
    @Column(name = "idAlarma", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idAlarma;

    @Column(name = "nombre", length = 45, nullable = false)
    private String nombre;

    @Column(name = "descripcion", length = 150, nullable = false)
    private String descripcion;

    @Column(name = "periodicidad")
    private Integer periodicidad;

    @Column(name = "tipoNotificacion", length = 30)
    private String tipoNotificacion;

    @Column(name = "consulta", length = 3000)
    private String consulta;

    @Column(name = "asunto", length = 100, nullable = false)
    private String asunto;

    @Column(name = "plantilla", length = 2000,nullable = false)
    private String plantilla;

    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja", length = 11)
    private Integer idCiaUsuarioBaja;

    @Column(name = "fechaAlta",nullable = false,updatable = false,insertable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", length = 11, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi",insertable = false,updatable = false)
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 11)
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaInicio",nullable = false)
    private Date fechaInicio;

    @Column(name = "columnasEmail")
    private Integer columnasEmail;

    @Column(name = "tipoAlarma", nullable = false)
    private Boolean tipoAlarma;

    @Column(name = "estado", nullable = false)
    private Boolean estado;
}
