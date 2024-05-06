package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_ESTADOS_OFERTA")
@Data
public class CtEstadosOferta {

    @Id
    @Column(name = "idEstadoOferta")
    
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoOferta;

    @Column(name = "nombre", length = 50, nullable = false)
    
    private String nombre;

    @Column(name = "fechaAlta",nullable = false,insertable = false,updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", length = 11, nullable = false)
    
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi",insertable = false,updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi", length = 11)
    
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaBaja")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja", length = 11)
    
    private Integer idCiaUsuarioBaja;
}

