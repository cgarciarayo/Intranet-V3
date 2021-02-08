package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;

@Embeddable
public class ImputacionHorasPK implements Serializable {

    @ManyToOne
    @JoinColumns({

            @JoinColumn(name="ID_EMPLEADO", insertable=false, updatable=false, referencedColumnName="idCiaEmpleado"),
//            @JoinColumn(name="F_INICIO", insertable=false, updatable=false, referencedColumnName="fechaInicio"),
//            @JoinColumn(name="F_FIN", insertable=false, updatable=false, referencedColumnName="fechaFin"),
            @JoinColumn(name="ID_PROYECTO", insertable=false, updatable=false, referencedColumnName="idProyecto")
           /* @JoinColumn(name="ID_EMPLEADO",  insertable = false, nullable = false),
            @JoinColumn(name="F_FIN",  insertable = false, nullable = false),
            @JoinColumn(name="F_INICIO",  insertable = false, nullable = false),
            @JoinColumn(name="ID_PROYECTO",  insertable = false, nullable = false)*/
    })
    private IaImputacionesActividad iaImputacionesActividad;

    @ManyToOne
    @JoinColumn(name="ID_TIPOACT",  insertable = false, nullable = false)
    private CtTiposActividad tipoActividad;

    //@Temporal(TemporalType.DATE)
    @Column(name = "F_ACTIVIDAD", nullable = false)
    private Date fActividad;

    public ImputacionHorasPK() {
    }

    public ImputacionHorasPK(IaImputacionesActividad iaImputacionesActividad, CtTiposActividad tipoActividad, Date fActividad) {
        this.iaImputacionesActividad = iaImputacionesActividad;
        this.tipoActividad = tipoActividad;
        this.fActividad = fActividad;
    }


    public IaImputacionesActividad getIaImputacionesActividad() {
        return iaImputacionesActividad;
    }

    public void setProyectoImputado(IaImputacionesActividad iaImputacionesActividad) {
        this.iaImputacionesActividad = iaImputacionesActividad;
    }

    public CtTiposActividad getTipoActividad() {
        return tipoActividad;
    }

    public void setTipoActividad(CtTiposActividad tipoActividad) {
        this.tipoActividad = tipoActividad;
    }

    public Date getfActividad() {
        return fActividad;
    }

    public void setfActividad(Date fActividad) {
        this.fActividad = fActividad;
    }


    @Override
    public String toString() {
        return "ImputacionHorasPK{" +
                "proyectoImputado=" + iaImputacionesActividad +
                ", tipoActividad=" + tipoActividad +
                ", fActividad=" + fActividad +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ImputacionHorasPK that = (ImputacionHorasPK) o;

        if (iaImputacionesActividad != null ? !iaImputacionesActividad.equals(that.iaImputacionesActividad) : that.iaImputacionesActividad != null)
            return false;
        if (tipoActividad != null ? !tipoActividad.equals(that.tipoActividad) : that.tipoActividad != null)
            return false;
        return fActividad != null ? fActividad.equals(that.fActividad) : that.fActividad == null;
    }

    @Override
    public int hashCode() {
        int result = iaImputacionesActividad != null ? iaImputacionesActividad.hashCode() : 0;
        result = 31 * result + (tipoActividad != null ? tipoActividad.hashCode() : 0);
        result = 31 * result + (fActividad != null ? fActividad.hashCode() : 0);
        return result;
    }
}
