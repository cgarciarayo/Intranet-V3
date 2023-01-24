package es.futurespace.intranet.entity.iamigracion;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Table(name = "EM_PERIODO_IMPUTACIONES")
@Data
public class EmPeriodoImputaciones {

    @EmbeddedId
    PeriodoImputacionesPK id;

    @Column(name = "C_ESTADO")
    private String estado;

    @Column(name = "F_ALTA")
    private Date fechaAlta;

    @Column(name = "TX_USUALTA")
    private String usuarioAlta;

    @Column(name = "F_MODI")
    private Date fechaModi;

    @Column(name = "TX_USUMODI")
    private String usuarioModi;
}
