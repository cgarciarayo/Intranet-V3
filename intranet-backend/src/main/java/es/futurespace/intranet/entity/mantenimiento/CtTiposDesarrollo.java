package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "CT_TIPOS_DESARROLLO")
@Data
public class CtTiposDesarrollo {

    @Id
    @Column(name = "idTipoDesarrollo", length = 2)
    
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoDesarrollo;

    @Column(name = "nombre", length = 50, nullable = false)
    
    private String nombre;

    @Column(name = "fechaAlta",nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime fechaAlta;

    @Column(name = "idCiaUsuarioAlta", length = 11, nullable = false)
    
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 11)
    
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja", length = 11)
    
    private Integer idCiaUsuarioBaja;
}