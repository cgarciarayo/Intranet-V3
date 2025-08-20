package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "CT_ESTADOS_PROYECTO")
@Data
public class CtEstadosProyecto {

    @Id
    
    @Column(name = "idEstadoProyecto", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoProyecto;

    
    @Column(name = "nombre", length = 50,nullable = false)
    private String nombre;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta",nullable = false,updatable = false,insertable = false)
    private LocalDateTime fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaModi",insertable = false,updatable = false)
    private LocalDateTime fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;
}
