package es.futurespace.intranet.entity.fichajes;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

/**
 * Entidad de la tabla AC_FICHAJES_EXTERNOS con sus campos correspondientes (idFichajeExterno, idUsuario, tipoFichaje
 * idProcedencia, tarjeta, horaFichaje)
 */

@Entity
@Table(name ="AC_FICHAJES_EXTERNOS")
public class AcFichajesExternos {

    @Id
    @Column(name = "idFichajeExterno", nullable = false)
    @Type(type = "integer")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int idFichajeExterno;


    @Column(name = "idUsuario", nullable = false, length = 4)
    @Type(type = "integer")
    private int idUsuario;

    @OneToOne
    @JoinColumn(name= "tipoFichaje", nullable = false,
            referencedColumnName = "tipoFichaje")
    private AcTipoFichaje acTipoFichaje;

    @Column(name = "tarjeta", length = 45)
    @Type(type = "string")
    private String tarjeta;

    @OneToOne
    @JoinColumn(name= "idProcedencia", nullable = false,
            referencedColumnName = "idProcedencia")
    private AcTipoProcedencia acTipoProcedencia;

    @Column(name = "horaFichaje")
    private Date horaFichaje;

    public AcFichajesExternos() {
    }

    public int getIdFichajeExterno() {
        return idFichajeExterno;
    }

    public void setIdFichajeExterno(int idFichajeExterno) {
        this.idFichajeExterno = idFichajeExterno;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public AcTipoFichaje getAcTipoFichaje() {
        return acTipoFichaje;
    }

    public void setAcTipoFichaje(AcTipoFichaje acTipoFichaje) {
        this.acTipoFichaje = acTipoFichaje;
    }

    public String getTarjeta() {
        return tarjeta;
    }

    public void setTarjeta(String tarjeta) {
        this.tarjeta = tarjeta;
    }

    public AcTipoProcedencia getAcTipoProcedencia() {
        return acTipoProcedencia;
    }

    public void setAcTipoProcedencia(AcTipoProcedencia acTipoProcedencia) {
        this.acTipoProcedencia = acTipoProcedencia;
    }

    public Date getHoraFichaje() {
        return horaFichaje;
    }

    public void setHoraFichaje(Date horaFichaje) {
        this.horaFichaje = horaFichaje;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AcFichajesExternos that = (AcFichajesExternos) o;
        return idFichajeExterno == that.idFichajeExterno &&
                idUsuario == that.idUsuario &&
                Objects.equals(tarjeta, that.tarjeta) &&
                horaFichaje.equals(that.horaFichaje) &&
                acTipoProcedencia.equals(that.acTipoProcedencia) &&
                acTipoFichaje.equals(that.acTipoFichaje);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idFichajeExterno, idUsuario, tarjeta, horaFichaje, acTipoProcedencia, acTipoFichaje);
    }

    @Override
    public String toString() {
        return "AcFichajesExternos{" +
                "idFichajeExterno=" + idFichajeExterno +
                ", idUsuario=" + idUsuario +
                ", acTipoFichaje=" + acTipoFichaje +
                ", tarjeta='" + tarjeta + '\'' +
                ", acTipoProcedencia=" + acTipoProcedencia +
                ", horaFichaje=" + horaFichaje +
                '}';
    }
}
