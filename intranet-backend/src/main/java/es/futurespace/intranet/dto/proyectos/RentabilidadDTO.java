package es.futurespace.intranet.dto.proyectos;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.Objects;

public class RentabilidadDTO {

    private int idTipoCal;

    private Date mes;

    private BigDecimal valor;


    public RentabilidadDTO() {
    }

    public RentabilidadDTO(int idTipoCal, BigDecimal valor, Date mes) {
        this.idTipoCal = idTipoCal;
        this.valor = valor;
        this.mes = mes;
    }

    public int getIdTipocal() {
        return idTipoCal;
    }

    public void setIdTipocal(int idTipocal) {
        this.idTipoCal = idTipocal;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public Date getfMes() {
        return mes;
    }

    public void setfMes(Date mes) {
        this.mes = mes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RentabilidadDTO that = (RentabilidadDTO) o;
        return idTipoCal == that.idTipoCal &&
                Objects.equals(mes, that.mes) &&
                Objects.equals(valor, that.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTipoCal, mes, valor);
    }

    @Override
    public String toString() {
        return "RentabilidadOfertaDTO{" +
                "idTipoCal=" + idTipoCal +
                ", mes=" + mes +
                ", valor=" + valor +
                '}';
    }
}
