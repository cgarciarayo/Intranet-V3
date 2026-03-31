package es.futurespace.intranet.projection;

import java.math.BigDecimal;

public interface ReporteProyectoProjection {

    Integer getNumeroOP();
    String getNombreOP();
    String getCuenta();
    String getTipoProyecto();
    String getEstado();

    Integer getIdProyectoPadre();
    String getResponsableComercial();

    BigDecimal getImpTot();
    BigDecimal getIngrUE();

    BigDecimal getEnero();
    BigDecimal getFebrero();
    BigDecimal getMarzo();
    BigDecimal getAbril();
    BigDecimal getMayo();
    BigDecimal getJunio();
    BigDecimal getJulio();
    BigDecimal getAgosto();
    BigDecimal getSeptiembre();
    BigDecimal getOctubre();
    BigDecimal getNoviembre();
    BigDecimal getDiciembre();

    BigDecimal getQ1();
    BigDecimal getQ2();
    BigDecimal getQ3();
    BigDecimal getQ4();

    BigDecimal getAnioAnt();
    BigDecimal getAnioAct();
    BigDecimal getAnioSgte();
}