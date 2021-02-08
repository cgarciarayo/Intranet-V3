package es.futurespace.intranet.entity.ia;


import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "EM_PROYECTOS_IMPUTADOS")
public class ProyectoImputado {

    @EmbeddedId
    private IaImputacionesActividad  iaImputacionesActividad;


    @Type(type = "long")
    @Column(name = "ID_EMPLEADO_VAL")
    private Long empleadoValidador;
    //private Empleado empleadoValidador;


    @Type(type = "character")
    @Column(name = "C_ESTADO", nullable = false)
    private Character estado;

    @Type(type = "string")
    @Column(name = "TX_OBSERVACIONES", length = 400)
    private String observaciones;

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

    public ProyectoImputado() {

    }

    public ProyectoImputado(IaImputacionesActividad iaImputacionesActividad, Long empleadoValidador, Character estado, String observaciones, Date fechaAlta, String usuarioAlta, Date fechaModificacion, String usuarioModificacion) {
        this.iaImputacionesActividad = iaImputacionesActividad;
        this.empleadoValidador = empleadoValidador;
        this.estado = estado;
        this.observaciones = observaciones;
        this.fechaAlta = fechaAlta;
        this.usuarioAlta = usuarioAlta;
        this.fechaModificacion = fechaModificacion;
        this.usuarioModificacion = usuarioModificacion;
    }

    public IaImputacionesActividad getProyectoImputadoPK() {
        return iaImputacionesActividad;
    }

    public void setProyectoImputadoPK(ProyectoImputadoPK proyectoImputadoPK) {
        this.iaImputacionesActividad = iaImputacionesActividad;
    }

    public Long getEmpleadoValidador() {
        return empleadoValidador;
    }

    public void setEmpleadoValidador(Long empleadoValidador) {
        this.empleadoValidador = empleadoValidador;
    }

    public Character getEstado() {
        return estado;
    }

    public void setEstado(Character estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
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


    public Boolean ComprobacionEstados (List<Character> EstadosIA ){
        boolean ComprobacionEstados = true;
        for (Character estado : EstadosIA){
            if (estado == 'C'){
                ComprobacionEstados = false;
            }
        }
        return ComprobacionEstados;

    }

    public Integer NumeroDeSemana (Date date){
        Calendar calendar = Calendar.getInstance();
        calendar.setFirstDayOfWeek( Calendar.MONDAY);
        calendar.setMinimalDaysInFirstWeek( 4 );
        calendar.setTime(date);
        int numberWeekOfYear = calendar.get(Calendar.WEEK_OF_YEAR);
        return numberWeekOfYear;
    }


    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;

        result = prime * result + ((iaImputacionesActividad == null) ? 0 : iaImputacionesActividad.hashCode());
        result = prime * result + ((empleadoValidador == null) ? 0 : empleadoValidador.hashCode());
        result = prime * result + ((observaciones == null) ? 0 : observaciones.hashCode());
        result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
        result = prime * result + ((estado == null) ? 0 : estado.hashCode());
        result = prime * result + ((usuarioAlta == null) ? 0 : usuarioAlta.hashCode());
        result = prime * result + ((fechaModificacion == null) ? 0 : fechaModificacion.hashCode());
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
        ProyectoImputado other = (ProyectoImputado) obj;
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

        if (observaciones == null) {
            if (other.observaciones != null)
                return false;
        } else if (!observaciones.equals(other.observaciones))
            return false;
        if (iaImputacionesActividad == null) {
            if (other.iaImputacionesActividad != null)
                return false;
        } else if (!iaImputacionesActividad.equals(other.iaImputacionesActividad))
            return false;
        if (usuarioAlta == null) {
            if (other.usuarioAlta != null)
                return false;
        } else if (!usuarioAlta.equals(other.usuarioAlta))
            return false;
        if (empleadoValidador == null) {
            if (other.empleadoValidador != null)
                return false;
        } else if (!empleadoValidador.equals(other.empleadoValidador))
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
        return "ProyectoImputado{" +
                "proyectoImputadoPK=" + iaImputacionesActividad +
                ", empleadoValidador=" + empleadoValidador +
                ", estado=" + estado +
                ", observaciones='" + observaciones + '\'' +
                ", fechaAlta=" + fechaAlta +
                ", usuarioAlta='" + usuarioAlta + '\'' +
                ", fechaModificacion=" + fechaModificacion +
                ", usuarioModificacion='" + usuarioModificacion + '\'' +
                '}';
    }
}
