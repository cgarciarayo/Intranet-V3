package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;

@Embeddable
public class ImputacionHorasPK implements Serializable {

    @ManyToOne
    @JoinColumns({

            @JoinColumn(name="ID_EMPLEADO", insertable=false, updatable=false, referencedColumnName="ID_EMPLEADO"),
            @JoinColumn(name="F_INICIO", insertable=false, updatable=false, referencedColumnName="F_INICIO"),
            @JoinColumn(name="F_FIN", insertable=false, updatable=false, referencedColumnName="F_FIN"),
            @JoinColumn(name="ID_PROYECTO", insertable=false, updatable=false, referencedColumnName="ID_PROYECTO")
           /* @JoinColumn(name="ID_EMPLEADO",  insertable = false, nullable = false),
            @JoinColumn(name="F_FIN",  insertable = false, nullable = false),
            @JoinColumn(name="F_INICIO",  insertable = false, nullable = false),
            @JoinColumn(name="ID_PROYECTO",  insertable = false, nullable = false)*/
    })
    private ProyectoImputado proyectoImputado;

    @ManyToOne
    @JoinColumn(name="ID_TIPOACT",  insertable = false, nullable = false)
    private CtTiposActividad tipoActividad;

    //@Temporal(TemporalType.DATE)
    @Column(name = "F_ACTIVIDAD", nullable = false)
    private Date fActividad;

    public ImputacionHorasPK() {
    }

    public ImputacionHorasPK(ProyectoImputado proyectoImputado, CtTiposActividad tipoActividad, Date fActividad) {
        this.proyectoImputado = proyectoImputado;
        this.tipoActividad = tipoActividad;
        this.fActividad = fActividad;
    }


    public ProyectoImputado getProyectoImputado() {
        return proyectoImputado;
    }

    public void setProyectoImputado(ProyectoImputado proyectoImputado) {
        this.proyectoImputado = proyectoImputado;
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
                "proyectoImputado=" + proyectoImputado +
                ", tipoActividad=" + tipoActividad +
                ", fActividad=" + fActividad +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ImputacionHorasPK that = (ImputacionHorasPK) o;

        if (proyectoImputado != null ? !proyectoImputado.equals(that.proyectoImputado) : that.proyectoImputado != null)
            return false;
        if (tipoActividad != null ? !tipoActividad.equals(that.tipoActividad) : that.tipoActividad != null)
            return false;
        return fActividad != null ? fActividad.equals(that.fActividad) : that.fActividad == null;
    }

    @Override
    public int hashCode() {
        int result = proyectoImputado != null ? proyectoImputado.hashCode() : 0;
        result = 31 * result + (tipoActividad != null ? tipoActividad.hashCode() : 0);
        result = 31 * result + (fActividad != null ? fActividad.hashCode() : 0);
        return result;
    }
}
