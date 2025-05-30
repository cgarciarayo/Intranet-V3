package es.futurespace.intranet.entity.rentabilidad;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

@Entity
@Table(name = "RT_ESTADOS_RENTABILIDAD_RENT")
@Data
public class RtEstadosRentabilidadRent {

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

    @Column(name = "rentFechaFin", scale = 5, precision = 2)
    private BigDecimal rentabilidadFechaFin;

    @Column(name = "fechaAlta")
    private LocalDate fechaAlta;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private LocalDate fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @OneToOne
    @JoinColumn(name = "idProyecto", nullable = false,
            referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;
}