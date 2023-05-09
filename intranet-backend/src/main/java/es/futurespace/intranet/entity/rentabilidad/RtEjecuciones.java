package es.futurespace.intranet.entity.rentabilidad;

import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "RT_EJECUCIONES")
@Data
public class RtEjecuciones {

    @Id
    @Column(name = "idEjecucion")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEjecucion;

    @Column(name = "idProyecto")
    private Integer idProyecto;

    @OneToOne
    @JoinColumn(name = "idProyecto", nullable = false,
            referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Column(name = "idTipoCalculoRentabilidad")
    private Integer idTipoCalculoRentabilidad;

    @ManyToOne
    @JoinColumn(name = "idTipoCalculoRentabilidad",
            referencedColumnName = "idTipoCalculoRentabilidad", insertable = false, updatable = false)
    private CtTipoCalculoRentabilidad tipoCalculoRentabilidad;

    @Column(name = "mes")
    private java.sql.Date mes; //TODO: SQL DATE!

    @Column(name = "valor", scale = 9, precision = 2)
    private Double valor;

    @Column(name = "fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta; //TODO: Not nullable en bbdd

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "esEditable")
    private Boolean editable; //TODO: Not nullable en bbdd

    /**
     * Metodo creado para que en caso de que sea nulo devuelva 0 el valor
     * @return valor
     */
    public Double getValor(){
        if(this.valor == null){
            return Double.valueOf(0);
        }
        return this.valor;
    }
}