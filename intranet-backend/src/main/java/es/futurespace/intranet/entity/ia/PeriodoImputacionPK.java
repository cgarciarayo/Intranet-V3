package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.mantenimiento.Empleado;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import java.io.Serializable;
import java.sql.Date;


@Embeddable
public class PeriodoImputacionPK implements Serializable {

    private static final long serialVersionUID = 1L;

    @ManyToOne
    @JoinColumn(name = "ID_EMPLEADO", nullable = false)
    private Empleado empleado;

    //@Temporal(TemporalType.DATE)
    @Column(name = "F_INICIO", nullable = false)
    private Date fInicio;

    //@Temporal(TemporalType.DATE)
    @Column(name = "F_FIN", nullable = false)
    private Date fFin;

    public PeriodoImputacionPK() {
    }

    public PeriodoImputacionPK(Empleado empleado, Date fInicio, Date fFin) {

        this.empleado = empleado;
        this.fInicio = fInicio;
        this.fFin = fFin;
    }

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    public Date getfInicio() {
        return fInicio;
    }

    public void setfInicio(Date fInicio) {
        this.fInicio = fInicio;
    }

    public Date getfFin() {
        return fFin;
    }

    public void setfFin(Date fFin) {
        this.fFin = fFin;
    }


    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;

        result = prime * result + ((empleado == null) ? 0 : empleado.hashCode());
        result = prime * result + ((fInicio == null) ? 0 : fInicio.hashCode());
        result = prime * result + ((fFin == null) ? 0 : fFin.hashCode());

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
        PeriodoImputacionPK other = (PeriodoImputacionPK) obj;

        if (empleado == null) {
            if (other.empleado != null)
                return false;
        } else if (!empleado.equals(other.empleado))
            return false;
        if (fInicio == null) {
            if (other.fInicio != null)
                return false;
        } else if (!fInicio.equals(other.fInicio))
            return false;
        if (fFin == null) {
            if (other.fFin != null)
                return false;
        } else if (!fFin.equals(other.fFin))
            return false;
        return true;
    }



    @Override
    public String toString() {
        return "PeriodoImputacionPK{ " +
                ", empleado=" + empleado +
                ", fInicio=" + fInicio +
                ", fFin=" + fFin +
                '}';
    }


    public String toStringFInicio() {
        return "" + fInicio;
    }


    public String toStringFfin() {
        return "" + fFin;
    }
}

