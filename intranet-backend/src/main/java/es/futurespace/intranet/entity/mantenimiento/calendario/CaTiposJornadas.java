package es.futurespace.intranet.entity.mantenimiento.calendario;

import es.futurespace.intranet.entity.oficinas.CtOficinas;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name="CA_TIPOS_JORNADAS")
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
    @JoinColumn(name= "idOficina", referencedColumnName = "idOficina", insertable = false, updatable = false)
    private CtOficinas oficina;

    @Column(name = "fechaAlta")
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;


    public Integer getIdTipoJornada() {
        return idTipoJornada;
    }

    public void setIdTipoJornada(Integer idTipoJornada) {
        this.idTipoJornada = idTipoJornada;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getHoras() {
        return horas;
    }

    public void setHoras(BigDecimal horas) {
        this.horas = horas;
    }

    public Integer getPeriodoAplicacion() { return periodoAplicacion; }

    public void setPeriodoAplicacion(Integer periodoAplicacion) {
        this.periodoAplicacion = periodoAplicacion;
    }

    public Integer getIdOficina() {
        return idOficina;
    }

    public void setIdOficina(Integer idOficina) {
        this.idOficina = idOficina;
    }

    public CtOficinas getOficina() {
        return oficina;
    }

    public void setOficina(CtOficinas oficina) {
        this.oficina = oficina;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CaTiposJornadas that = (CaTiposJornadas) o;
        return idTipoJornada.equals(that.idTipoJornada) && nombre.equals(that.nombre) && horas.equals(that.horas) && periodoAplicacion.equals(that.periodoAplicacion) && idOficina.equals(that.idOficina) && oficina.equals(that.oficina) && fechaAlta.equals(that.fechaAlta) && idCiaUsuarioAlta.equals(that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTipoJornada, nombre, horas, periodoAplicacion, idOficina, oficina, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi);
    }

    @Override
    public String toString() {
        return "CaTiposJornadas{" +
                "idTipoJornada=" + idTipoJornada +
                ", nombre='" + nombre + '\'' +
                ", horas=" + horas +
                ", periodoAplicacion=" + periodoAplicacion +
                ", oficina=" + oficina +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }
}
