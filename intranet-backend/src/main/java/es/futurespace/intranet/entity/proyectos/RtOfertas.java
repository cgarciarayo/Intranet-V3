package es.futurespace.intranet.entity.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;


@Entity
@Data
@Table(name="RT_OFERTAS")

public class RtOfertas {

    @EmbeddedId
    private RtOfertasPk rtOfertasPk;

    @Column(name = "valor",scale = 9, precision = 2)
    private BigDecimal valor;

    @Column(name = "fechaAlta")
    private Date fAlta;

    @Column(name = "idUsuarioAlta")
    private Integer idUsualta;

    @Column(name = "fechaModi")
    private Date fModi;

    @Column(name = "idUsuarioModi")
    private Integer idUsumodi;


    @ManyToOne
    @JoinColumn(name = "idProyecto", nullable = false,
            referencedColumnName = "idProyecto",insertable = false, updatable = false)
    private PrProyectos proyecto;

    @ManyToOne
    @JoinColumn(name= "idUsuarioAlta", nullable = false,
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoAlt;

    @ManyToOne
    @JoinColumn(name= "idUsuarioModi", nullable = false,
            referencedColumnName = "IdCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoMod;

    public RtOfertas(){}

    public RtOfertas(RtOfertasPk rtOfertasPk, BigDecimal valor,
                     Integer idUsualta, Integer idUsumodi){

        this.rtOfertasPk= rtOfertasPk;
        this.valor = valor;
        this.idUsualta = idUsualta;
        this.idUsumodi = idUsumodi;
    }
}
