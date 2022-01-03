package es.futurespace.intranet.entity.mantenimiento;


import org.hibernate.annotations.Type;

import javax.persistence.*;

@Entity
@Table(name= "CT_TIPOS_DOMICILIO")
public class CtTiposDomicilio {

    @Id
    @Column(name = "idTipoDomicilio", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idTipoDomicilio;

    @Type(type = "string")
    @Column(name = "descripcion", length = 20, nullable = false)
    private String descripcion;

    /**
     * Constructor por defecto
     */
    public CtTiposDomicilio(){}

    /**
     * Getters y Setters
     */

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getIdTipoDomicilio() {
        return idTipoDomicilio;
    }

    public void setIdTipoDomicilio(Integer idTipoDomicilio) {
        this.idTipoDomicilio = idTipoDomicilio;
    }
}
