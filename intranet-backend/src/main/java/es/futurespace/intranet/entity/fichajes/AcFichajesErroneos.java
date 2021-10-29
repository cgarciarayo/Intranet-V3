package es.futurespace.intranet.entity.fichajes;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

/**
 * Entidad de la tabla ACCESS_FICHAJES_ERRONEOS con sus campos correspondientes
 */

@Entity
@Table(name ="AC_FICHAJES_ERRONEOS")
public class AcFichajesErroneos {

    @Id
    @Column(name = "idFichajeErroneo", nullable = false)
    @Type(type = "integer")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int idFichajeErroneo;


    @Column(name = "idUsuario", nullable = false, length = 11)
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


    public AcFichajesErroneos() {
    }

    public AcFichajesErroneos(int idFichajeErroneo, int idCiaEmpleado, String tarjeta, Date horaFichaje, AcTipoProcedencia acTipoProcedencia, AcTipoFichaje acTipoFichaje) {
        this.idFichajeErroneo = idFichajeErroneo;
        this.idUsuario = idCiaEmpleado;
        this.tarjeta = tarjeta;
        this.horaFichaje = horaFichaje;
        this.acTipoProcedencia = acTipoProcedencia;
        this.acTipoFichaje = acTipoFichaje;
    }


    public int getIdFichajeErroneo() {
        return idFichajeErroneo;
    }

    public void setIdFichajeErroneo(int idFichajeErroneo) {
        this.idFichajeErroneo = idFichajeErroneo;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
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
        if (o == null || getClass() != o.getClass()) return false;
        AcFichajesErroneos that = (AcFichajesErroneos) o;
        return idFichajeErroneo == that.idFichajeErroneo &&
                idUsuario == that.idUsuario &&
                Objects.equals(tarjeta, that.tarjeta) &&
                horaFichaje.equals(that.horaFichaje) &&
                acTipoProcedencia.equals(that.acTipoProcedencia) &&
                acTipoFichaje.equals(that.acTipoFichaje);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idFichajeErroneo, idUsuario, tarjeta, horaFichaje, acTipoProcedencia, acTipoFichaje);
    }
}