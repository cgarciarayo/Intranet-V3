package es.futurespace.intranet.entity.mantenimiento.calendario;

import es.futurespace.intranet.entity.oficinas.CtOficinas;
import lombok.Data;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "CA_TIPOS_JORNADAS")
@Data
public class CaTiposJornadas {

    @Id
    @Column(name = "idTipoJornada", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoJornada;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "horas", precision = 4, scale = 2, nullable = false)
    private BigDecimal horas;

    @Column(name = "periodoAplicacion", nullable = false)
    private Integer periodoAplicacion;

    @Column(name = "idOficina", nullable = false)
    private Integer idOficina;

    @ManyToOne
    @JoinColumn(name = "idOficina", referencedColumnName = "idOficina", insertable = false, updatable = false)
    private CtOficinas oficina;

    @Column(name = "fechaAlta",nullable = false,insertable = false,updatable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "activo")
    private Boolean activo;
}
