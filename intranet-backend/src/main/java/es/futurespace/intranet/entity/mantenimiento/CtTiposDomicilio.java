package es.futurespace.intranet.entity.mantenimiento;


import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.*;

@Entity
@Data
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

}
