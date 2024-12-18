package es.futurespace.intranet.entity.mantenimiento.calendario;

import lombok.Data;

import jakarta.persistence.*;
import java.sql.Date;

@Entity
@Table(name = "CA_CALENDARIOS_VACACIONES")
@Data
public class CaCalendariosVacaciones {

    @Id
    @Column(name = "idCalendarioVacaciones", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCalendarioVacaciones;

    @Column(name = "periodoAplicacion", nullable = false)
    private Integer periodoAplicacion;

    @Column(name = "diasVacaciones")
    private Integer diasVacaciones;

    @Column(name = "fechaCaducidad")
    private Date fechaCaducidad;

    @Column(name = "activo")
    private Boolean activo;
}
