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

//    @Column(name = "idProcedencia", nullable = false, length = 1)
//    @Type(type = "integer")
//    private int idProcedencia;

    @Column(name = "idCiaUsuario", nullable = false, length = 4)
    @Type(type = "integer")
    private int idCiaUsuario;

//    @Column(name = "tipoFichaje", nullable = false, length = 1)
//    @Type(type = "integer")
//    private int tipoConexion;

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

    public AcFichajes(int idFichaje, int idCiaUsuario, String tarjeta, Date horaFichaje, AcTipoProcedencia acTipoProcedencia, AcTipoFichaje acTipoFichaje) {
        this.idFichaje = idFichaje;
        this.idCiaUsuario = idCiaUsuario;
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

    public int getIdCiaUsuario() {
        return idCiaUsuario;
    }

    public void setIdCiaUsuario(int idCiaUsuario) {
        this.idCiaUsuario = idCiaUsuario;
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
        AcFichajes that = (AcFichajes) o;
        return idFichaje == that.idFichaje &&
                idCiaUsuario == that.idCiaUsuario &&
                Objects.equals(tarjeta, that.tarjeta) &&
                horaFichaje.equals(that.horaFichaje) &&
                acTipoProcedencia.equals(that.acTipoProcedencia) &&
                acTipoFichaje.equals(that.acTipoFichaje);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idFichaje, idCiaUsuario, tarjeta, horaFichaje, acTipoProcedencia, acTipoFichaje);
    }
}
