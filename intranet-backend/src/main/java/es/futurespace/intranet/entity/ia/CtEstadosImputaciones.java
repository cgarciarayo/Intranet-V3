package es.futurespace.intranet.entity.ia;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "CT_ESTADOS_IMPUTACIONES")
public class CtEstadosImputaciones {

    @Id
    @Column(name = "idEstadoImputacion", nullable = false)
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idEstadoImputacion;

    @Column(name = "nombre")
    private String nombre;

    public CtEstadosImputaciones() {

    }
    public CtEstadosImputaciones(Integer idEstadoImputacion, String nombre) {
        this.idEstadoImputacion = idEstadoImputacion;
        this.nombre = nombre;

    }

    public Integer getIdEstadoImputacion() {
        return idEstadoImputacion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setIdEstadoImputacion(Integer idEstadoImputacion) {
        this.idEstadoImputacion = idEstadoImputacion;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }




    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CtEstadosImputaciones that = (CtEstadosImputaciones) o;
        return Objects.equals(idEstadoImputacion, that.idEstadoImputacion)
                && Objects.equals(nombre, that.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEstadoImputacion, nombre);
    }

    @Override
    public String toString() {
        return "CtEstadosImputaciones{" +
                "idEstadoImputacion=" + idEstadoImputacion +
                ", nombre='" + nombre + '\'' +
                '}';
    }



}
