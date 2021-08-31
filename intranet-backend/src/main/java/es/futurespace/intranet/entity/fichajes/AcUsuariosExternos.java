package es.futurespace.intranet.entity.fichajes;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name ="AC_USUARIOS_EXTERNOS")
public class AcUsuariosExternos {

    @Id
    @Column(name = "idUsuario")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int idUsuario;

    @Type(type = "string")
    @Column(name = "descripcion", length = 50, nullable = false)
    private String descripcion;

    @Type(type = "string")
    @Column(name = "tarjeta", length = 45, nullable = false)
    private String tarjeta;

    @Type(type = "string")
    @Column(name = "tipo", length = 45, nullable = false)
    private String tipo;

    @Type(type = "string")
    @Column(name = "procedencia", length = 15, nullable = false)
    private String procedencia;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaAlta")
    private Date fechaAlta;

    @Type(type="integer")
    @Column(name="idCiaUsuarioAlta", length = 11, nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaModi")
    private Date fechaModi;

    @Type(type="integer")
    @Column(name="idCiaUsuarioModi", length = 11)
    private Integer idCiaUsuarioModi;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaBaja")
    private Date fechaBaja;

    @Type(type="integer")
    @Column(name="idCiaUsuarioBaja", length = 11)
    private Integer idCiaUsuarioBaja;


    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTarjeta() {
        return tarjeta;
    }

    public void setTarjeta(String tarjeta) {
        this.tarjeta = tarjeta;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getProcedencia() {
        return procedencia;
    }

    public void setProcedencia(String procedencia) {
        this.procedencia = procedencia;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Date getFechaModi() {
        return fechaModi;
    }

    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public Date getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(Date fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Integer getIdCiaUsuarioBaja() {
        return idCiaUsuarioBaja;
    }

    public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AcUsuariosExternos that = (AcUsuariosExternos) o;
        return Objects.equals(idUsuario, that.idUsuario) &&
                Objects.equals(descripcion, that.descripcion) &&
                Objects.equals(tarjeta, that.tarjeta) &&
                Objects.equals(tipo, that.tipo)&&
                Objects.equals(procedencia, that.procedencia) &&
                Objects.equals(fechaAlta, that.fechaAlta) &&
                Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) &&
                Objects.equals(fechaModi, that.fechaModi) &&
                Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) &&
                Objects.equals(fechaBaja, that.fechaBaja) &&
                Objects.equals(idCiaUsuarioBaja, that.idCiaUsuarioBaja);


    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario, descripcion, tarjeta, tipo, procedencia,
                fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, fechaBaja, idCiaUsuarioBaja);
    }

    @Override
    public String toString() {
        return "AcUsuariosExternos{" +
                "idUsuario=" + idUsuario +
                ", descripcion='" + descripcion + '\'' +
                ", tarjeta='" + tarjeta + '\'' +
                ", tipo='" + tipo + '\'' +
                ", procedencia='" + procedencia + '\'' +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", fechaBaja=" + fechaBaja +
                ", idCiaUsuarioBaja=" + idCiaUsuarioBaja +
                '}';
    }
}
