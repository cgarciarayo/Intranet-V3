package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;
import org.hibernate.annotations.Type;

import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "CT_VALORES")
@Data
public class CtValores {

    @Id
    @Column(name = "idValor", nullable = false)

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idValor;


    @Column(name = "tipo", length = 3, nullable = false)

    private Integer tipo;

    @Column(name = "descripcion", length = 60, nullable = false)

    private String descripcion;

    @Column(name = "clave", length = 60, nullable = false)

    private String clave;

    @Column(name = "valor", length = 10, nullable = false)

    private Integer valor;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaAlta", nullable = false)
    private Date fechaAlta = new Date(System.currentTimeMillis());

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fechaBaja")
    private Date fechaBaja;

    @Column(name = "idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;
}
