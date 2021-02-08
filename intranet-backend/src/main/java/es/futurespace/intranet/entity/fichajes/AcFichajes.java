package es.futurespace.intranet.entity.fichajes;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

/**
 * Entidad de la tabla ACCESS_FICHAJES con sus campos correspondientes (AccessFichajePK (idFichaje, procedencia), idCiaUsuario
 * puerta, tarjeta, horaFichaje)
 */

@Entity
@Table(name ="AC_FICHAJES")
public class AcFichajes {

    @Id
    @Column(name = "idFichaje", nullable = false)
    @Type(type = "integer")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int idFichaje;

    @Column(name = "idProcedencia", nullable = false, length = 1)
    @Type(type = "integer")
    private int idProcedencia;

    @Column(name = "idCiaUsuario", nullable = false, length = 4)
    @Type(type = "integer")
    private int idCiaUsuario;

    @Column(name = "tipoFichaje", nullable = false, length = 1)
    @Type(type = "integer")
    private int tipoConexion;

    @Column(name = "tarjeta", length = 45)
    @Type(type = "string")
    private String tarjeta;

    @Column(name = "horaFichaje", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date horaFichaje;

    @ManyToOne
    @JoinColumn(name= "idProcedencia", nullable = false,
            referencedColumnName = "idProcedencia", insertable = false, updatable = false)
    private AcTipoProcedencia acTipoProcedencia;

    @ManyToOne
    @JoinColumn(name= "tipoFichaje", nullable = false,
            referencedColumnName = "tipoFichaje", insertable = false, updatable = false)
    private AcTipoFichaje acTipoFichaje;

    public AcFichajes() {
    }

    public AcFichajes(int idFichaje, int idProcedencia, int idCiaUsuario, int tipoConexion, String tarjeta, Date horaFichaje, AcTipoProcedencia acTipoProcedencia, AcTipoFichaje acTipoFichaje) {
        this.idFichaje = idFichaje;
        this.idProcedencia = idProcedencia;
        this.idCiaUsuario = idCiaUsuario;
        this.tipoConexion = tipoConexion;
        this.tarjeta = tarjeta;
        this.horaFichaje = horaFichaje;
        this.acTipoProcedencia = acTipoProcedencia;
        this.acTipoFichaje = acTipoFichaje;
    }

    public int getIdFichaje() {
        return idFichaje;
    }

    public void setIdFichaje(int idFichaje) {
        this.idFichaje = idFichaje;
    }

    public int getIdProcedencia() {
        return idProcedencia;
    }

    public void setIdProcedencia(int idProcedencia) {
        this.idProcedencia = idProcedencia;
    }

    public int getIdCiaUsuario() {
        return idCiaUsuario;
    }

    public void setIdCiaUsuario(int idCiaUsuario) {
        this.idCiaUsuario = idCiaUsuario;
    }

    public int getTipoConexion() {
        return tipoConexion;
    }

    public void setTipoConexion(int tipoConexion) {
        this.tipoConexion = tipoConexion;
    }

    public String getTarjeta() {
        return tarjeta;
    }

    public void setTarjeta(String tarjeta) {
        this.tarjeta = tarjeta;
    }

    public Date getHoraFichaje() {
        return horaFichaje;
    }

    public void setHoraFichaje(Date horaFichaje) {
        this.horaFichaje = horaFichaje;
    }


    public AcTipoProcedencia getAcTipoProcedencia() {
        return acTipoProcedencia;
    }

    public void setAcTipoProcedencia(AcTipoProcedencia acTipoProcedencia) {
        this.acTipoProcedencia = acTipoProcedencia;
    }

    public AcTipoFichaje getAcTipoFichaje() {
        return acTipoFichaje;
    }

    public void setAcTipoFichaje(AcTipoFichaje acTipoFichaje) {
        this.acTipoFichaje = acTipoFichaje;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AcFichajes)) return false;
        AcFichajes acFichajes = (AcFichajes) o;
        return getIdFichaje() == acFichajes.getIdFichaje() && getIdProcedencia() == acFichajes.getIdProcedencia() && getIdCiaUsuario() == acFichajes.getIdCiaUsuario() && getTipoConexion() == acFichajes.getTipoConexion() && getTarjeta().equals(acFichajes.getTarjeta()) && getHoraFichaje().equals(acFichajes.getHoraFichaje());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdFichaje(), getIdProcedencia(), getIdCiaUsuario(), getTipoConexion(), getTarjeta(), getHoraFichaje());
    }

    @Override
    public String toString() {
        return "AcFichaje{" +
                "idFichaje=" + idFichaje +
                ", idProcedencia=" + idProcedencia +
                ", idCiaUsuario=" + idCiaUsuario +
                ", tipoConexion=" + tipoConexion +
                ", tarjeta='" + tarjeta + '\'' +
                ", horaFichaje=" + horaFichaje +
                '}';
    }
}
