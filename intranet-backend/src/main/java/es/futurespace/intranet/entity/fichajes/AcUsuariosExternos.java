package es.futurespace.intranet.entity.fichajes;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;



@Entity
@Table(name ="AC_USUARIOS_EXTERNOS")
public class AcUsuariosExternos {

    @Id
    @Column(name = "idUsuario", nullable = false)
    @Type(type = "integer")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int idUsuario;

    @Type(type = "string")
    @Column(name = "descripcion", length = 50, nullable = false)
    private String descripcion;

    @NotNull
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

    @NotNull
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

    public AcUsuariosExternos(){
    }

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
}
