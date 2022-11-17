package es.futurespace.intranet.entity.mantenimiento.calendario;

import lombok.Data;

import javax.persistence.*;
import java.sql.Date;
import java.util.Objects;

@Entity
@Data
@Table(name = "CA_CALENDARIOS_VACACIONES")
public class CaCalendariosVacaciones {

    @Id
    @Column(name = "idCalendarioVacaciones", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idCalendarioVacaciones;

    @Column(name = "periodoAplicacion", nullable = false)
    private Integer periodoAplicacion;

    @Column(name = "diasVacaciones")
    private Integer diasVacaciones;

    @Column(name = "fechaCaducidad")
    private java.sql.Date fechaCaducidad;

}
