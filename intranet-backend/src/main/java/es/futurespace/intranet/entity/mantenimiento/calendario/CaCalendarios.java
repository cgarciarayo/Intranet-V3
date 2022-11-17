package es.futurespace.intranet.entity.mantenimiento.calendario;


import lombok.Data;

import javax.persistence.*;
import java.sql.Date;
import java.util.Objects;


@Entity
@Data
@Table(name="CA_CALENDARIOS")
public class CaCalendarios {

    @Id
    @Column(name = "idCalendario", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCalendario;

    @Column(name = "fechaCalendario", nullable = false)
    private java.sql.Date fechaCalendario;

    @Column(name = "idTipoJornada", nullable = false)
    private Integer idTipoJornada;

    @ManyToOne
    @JoinColumn(name= "idTipoJornada", referencedColumnName = "idTipoJornada", insertable = false, updatable = false)
    private CaTiposJornadas tipoJornada;

    @Column(name = "idTipoDia")
    private Integer idTipoDia;

    @ManyToOne
    @JoinColumn(name= "idTipoDia", referencedColumnName = "idTipoDia", insertable = false, updatable = false)
    private CtTiposDia tipoDia;

    @Column(name = "fechaAlta")
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

}
