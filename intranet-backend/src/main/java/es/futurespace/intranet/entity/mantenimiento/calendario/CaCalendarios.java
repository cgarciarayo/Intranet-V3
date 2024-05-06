package es.futurespace.intranet.entity.mantenimiento.calendario;

import lombok.Data;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CA_CALENDARIOS")
@Data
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
    @JoinColumn(name = "idTipoJornada", referencedColumnName = "idTipoJornada", insertable = false, updatable = false)
    private CaTiposJornadas tipoJornada;

    @Column(name = "idTipoDia")
    private Integer idTipoDia;

    @ManyToOne
    @JoinColumn(name = "idTipoDia", referencedColumnName = "idTipoDia", insertable = false, updatable = false)
    private CtTiposDia tipoDia;

    @Column(name = "fechaAlta",nullable = false,insertable = false,updatable = false)
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;
}
