package es.futurespace.intranet.entity.rentabilidad;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "RT_ESTADOS_RENTABILIDAD")
@Data
public class RtEstadosRentabilidad {

    @Id
    @Column(name = "idProyecto")
    private Integer idProyecto;

    @Column(name = "valorOferta")
    private BigDecimal valorOferta;

    @Column(name = "rentMinObjetivo", scale = 5, precision = 2)
    private BigDecimal rentabilidadMinimaObjetivo;

    @Column(name = "rentInicial", scale = 5, precision = 2)
    private BigDecimal rentabilidadInicial;

    @Column(name = "rentActualFinal", scale = 5, precision = 2)
    private BigDecimal rentabilidadActualFinal;

    @Column(name = "fechaAlta")
    private Date fechaAlta; //TODO: Not nullable en bbdd

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta; //TODO: Not nullable en bbdd

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "rentFechaFin", scale = 5, precision = 2)
    private BigDecimal rentabilidadFechaFin;

    @OneToOne
    @JoinColumn(name = "idProyecto", nullable = false,
            referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;
}
