package es.futurespace.intranet.entity.rentabilidad;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "RT_COSTES_HORA_RENT")
@Data
public class RtCostesHoraRent implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idCosteHora")
    private Integer idCosteHora;

    @Column(name = "idPuesto")
    private Integer idPuesto;

    @Column(name = "costeHora", precision = 12)
    private Double costeHora;

    @Column(name = "fechaInicio")
    private Date fechaInicio;

    @Column(name = "fechaFin")
    private Date fechaFin;
}
