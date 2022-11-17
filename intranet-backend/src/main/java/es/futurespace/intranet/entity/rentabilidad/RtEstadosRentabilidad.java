package es.futurespace.intranet.entity.rentabilidad;


import es.futurespace.intranet.entity.proyectos.PrProyectos;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Entity
@Data
@Table(name = "RT_ESTADOS_RENTABILIDAD")
public class RtEstadosRentabilidad {

    @Id
    @Column(name = "idProyecto")
    private Integer idProyecto;

    @Column(name = "valorOferta")
    private BigDecimal valorOferta;

    @Column(name = "rentMinObjetivo",scale = 5,precision = 2)
    private BigDecimal rentabilidadMinimaObjetivo;

    @Column(name= "rentInicial",scale = 5,precision = 2)
    private BigDecimal rentabilidadInicial;

    @Column(name = "rentActualFinal",scale = 5,precision = 2)
    private BigDecimal rentabilidadActualFinal;

    @Column(name = "fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @OneToOne
    @JoinColumn(name = "idProyecto", nullable = false,
            referencedColumnName = "idProyecto",insertable = false, updatable = false)
    private PrProyectos proyecto;

    public RtEstadosRentabilidad(){}

    public RtEstadosRentabilidad(Integer idProyecto, BigDecimal valorOferta, BigDecimal rentabilidadMinimaObjetivo,
                                 BigDecimal rentabilidadInicial, BigDecimal rentabilidadActualFinal,
                                 Integer idCiaUsuarioAlta, Integer idCiaUsuarioModi) {
        this.idProyecto = idProyecto;
        this.valorOferta = valorOferta;
        this.rentabilidadMinimaObjetivo = rentabilidadMinimaObjetivo;
        this.rentabilidadInicial = rentabilidadInicial;
        this.rentabilidadActualFinal = rentabilidadActualFinal;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }
}
