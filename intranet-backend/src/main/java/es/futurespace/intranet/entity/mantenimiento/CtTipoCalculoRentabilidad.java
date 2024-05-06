package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;

import jakarta.persistence.*;

@Entity
@Table(name = "CT_TIPOS_CALCULO_RENTABILIDAD")
@Data
public class CtTipoCalculoRentabilidad {

    @Id
    @Column(name = "idTipoCalculoRentabilidad")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoCalculoRent;

    @ManyToOne
    @JoinColumn(name = "idPuesto")
    private CtPuestos puesto;

    @Column(name = "descripcion", length = 45,nullable = false)
    private String descripcion;

    @Column(name = "prioridad")
    private Integer prioridad;

    @Column(name = "editable")
    private Boolean editable;
}