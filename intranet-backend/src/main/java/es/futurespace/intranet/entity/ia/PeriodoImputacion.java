package es.futurespace.intranet.entity.ia;

/**
 * Created by laromera on 30/01/2017.
 */
import org.hibernate.annotations.Type;
import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "EM_PERIODO_IMPUTACIONES")
public class PeriodoImputacion {

    @EmbeddedId
    private PeriodoImputacionPK periodoImputacionPK;

    @Type(type = "character")
    @Column(name = "C_ESTADO", nullable = false)
    private Character estado;

    //@Temporal(TemporalType.TIMESTAMP)
    @Column(name = "F_ALTA", nullable = false)
    private Date fechaAlta;

    @Type(type = "string")
    @Column(name = "TX_USUALTA", length = 30, nullable = false)
    private String usuarioAlta;

    //@Temporal(TemporalType.TIMESTAMP)
    @Column(name = "F_MODI")
    private Date fechaModificacion;

    @Type(type = "string")
    @Column(name = "TX_USUMODI", length = 30)
    private String usuarioModificacion;

    /*
    //ATRIBUTOS PARA MANEJAR EL SUPERJSON DEL SUPERSERVICE
    @JsonDeserialize
    @Transient
    private List<ProyectoImputado> proyectosImputados;
    */


    public PeriodoImputacion() {
    }

    /**
     *
     * @param periodoImputacionPK
     * @param estado
     * @param fechaAlta
     * @param usuarioAlta
     * @param fechaModificacion
     * @param usuarioModificacion
     */
    public PeriodoImputacion(PeriodoImputacionPK periodoImputacionPK, Character estado, Date fechaAlta,
                             String usuarioAlta, Date fechaModificacion, String usuarioModificacion) {

        this.periodoImputacionPK = periodoImputacionPK;
        this.estado = estado;
        this.fechaAlta = fechaAlta;
        this.usuarioAlta = usuarioAlta;
        this.fechaModificacion = fechaModificacion;
        this.usuarioModificacion = usuarioModificacion;
    }

    public PeriodoImputacionPK getPeriodoImputacionPK() {
        return periodoImputacionPK;
    }

    public void setPeriodoImputacionPK(PeriodoImputacionPK periodoImputacionPK) {
        this.periodoImputacionPK = periodoImputacionPK;
    }


    public Character getEstado() {
        return estado;
    }

    public void setEstado(Character estado) {
        this.estado = estado;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public String getUsuarioAlta() {
        return usuarioAlta;
    }

    public void setUsuarioAlta(String usuarioAlta) {
        this.usuarioAlta = usuarioAlta;
    }

    public Date getFechaModificacion() {
        return fechaModificacion;
    }

    public String getUsuarioModificacion() {
        return usuarioModificacion;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    @PrePersist
    public void prePersist() {
        this.fechaAlta = new Date(System.currentTimeMillis());
        //this.usuarioAlta = "root";
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaModificacion = new Date(System.currentTimeMillis());
        //this.usuarioModificacion = "root";
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;

        result = prime * result + ((periodoImputacionPK == null) ? 0 : periodoImputacionPK.hashCode());
        result = prime * result + ((estado == null) ? 0 : estado.hashCode());
        result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
        result = prime * result + ((fechaModificacion == null) ? 0 : fechaModificacion.hashCode());
        result = prime * result + ((estado == null) ? 0 : estado.hashCode());
        result = prime * result + ((usuarioAlta == null) ? 0 : usuarioAlta.hashCode());
        result = prime * result + ((usuarioModificacion == null) ? 0 : usuarioModificacion.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        PeriodoImputacion other = (PeriodoImputacion) obj;

        if (periodoImputacionPK == null) {
            if (other.periodoImputacionPK != null)
                return false;
        } else if (!periodoImputacionPK.equals(other.periodoImputacionPK))
            return false;
        if (estado == null) {
            if (other.estado != null)
                return false;
        } else if (!estado.equals(other.estado))
            return false;
        if (fechaAlta == null) {
            if (other.fechaAlta != null)
                return false;
        } else if (!fechaAlta.equals(other.fechaAlta))
            return false;
        if (fechaModificacion == null) {
            if (other.fechaModificacion != null)
                return false;
        } else if (!fechaModificacion.equals(other.fechaModificacion))
            return false;
        if (usuarioAlta == null) {
            if (other.usuarioAlta != null)
                return false;
        } else if (!usuarioAlta.equals(other.usuarioAlta))
            return false;
        if (usuarioModificacion == null) {
            if (other.usuarioModificacion != null)
                return false;
        } else if (!usuarioModificacion.equals(other.usuarioModificacion))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "PeriodoImputacion{" +
                "periodoImputacionPK=" + periodoImputacionPK +
                ", estado=" + estado +
                ", fechaAlta=" + fechaAlta +
                ", usuarioAlta='" + usuarioAlta + '\'' +
                ", fechaModificacion=" + fechaModificacion +
                ", usuarioModificacion='" + usuarioModificacion + '\'' +
                '}';
    }
}
