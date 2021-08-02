package es.futurespace.intranet.entity.mantenimiento;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "CT_VALORES")
public class CtValores {


    @Id
    @Column(name = "idValor", nullable = false)
    @Type(type = "integer")
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idValor;


    @Column(name = "tipo", length = 3, nullable = false)
    @Type(type = "integer")
    private Integer tipo;

    @Column(name = "descripcion", length = 60, nullable = false)
    @Type(type = "string")
    private String descripcion;

    @Column(name = "clave", length = 60, nullable = false)
    @Type(type = "string")
    private String clave;

    @Column(name = "valor", length = 10, nullable = false)
    @Type(type = "integer")
    private Integer valor;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaAlta", nullable = false)
    private Date fechaAlta = new Date(System.currentTimeMillis());

    @Column(name="idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaModi")
    private Date fechaModi;

    @Column(name="idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="fechaBaja")
    private Date fechaBaja;

    @Column(name="idCiaUsuarioBaja")
    private Integer idCiaUsuarioBaja;

    public CtValores() {
    }

    public CtValores(Integer idValor, Integer tipo, String descripcion, String clave, Integer valor,
                     Date fechaAlta, Integer idCiaUsuarioAlta,
                     Date fechaModi, Integer idCiaUsuarioModi,
                     Date fechaBaja, Integer idCiaUsuarioBaja) {
        this.idValor = idValor;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.clave = clave;
        this.valor = valor;
        this.fechaAlta = fechaAlta;
        this.fechaModi=fechaModi;
        this.fechaBaja=fechaBaja;
        this.idCiaUsuarioAlta =idCiaUsuarioAlta;
        this.idCiaUsuarioModi =idCiaUsuarioModi;
        this.idCiaUsuarioBaja =idCiaUsuarioBaja;
    }

    public Integer getIdValores() {
        return idValor;
    }

    public void setIdValores(Integer idValores) {
        this.idValor = idValores;
    }

    public Integer getTipo() {
        return tipo;
    }

    public void setTipo(Integer tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public Integer getValor() {
        return valor;
    }

    public void setValor(Integer valor) {
        this.valor = valor;
    }

    /**
     * Devuelve la fecha de alta del tipo cliente
     * @return devuelve la fecha de alta de tipo cliente que se genera al dar de alta un tipo cliente en la base de datos
     */

    public Date getFechaAlta() {
        return fechaAlta;
    }

    /**
     * Modificar la fecha de alta
     * @param fechaAlta Date con la nueva fecha de alta que queremos generar
     */

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    /**
     * Devuelve el usuario de alta del tipo cleinte
     * @return Integer con el dientificador de usuario que da de alta un tipo cliente
     */

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    /**
     * Modifica el usuario que da de alta un tipo cliente
     * @param idCiaUsuarioAlta Integer con el idCia del usuario que queremos modificar
     */

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    /**
     * Devuelve la fecha de moficiación del tipo usuario
     * @return Date con la fecha de modificación de un tipo cliente que se genera en la BDD
     */

    public Date getFechaModi() {
        return fechaModi;
    }

    /**
     * Modifica la fecha de modificación de un tipo cliente
     * @param fechaModi Date con la nueva fecha de modificación
     */
    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    /**
     * Devuelve el usuario que ha realizado al modificación de un tipo cliente
     * @return Integer con el identificador del usuario que ha modificado un tipo cliente
     */
    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    /**
     * Modifica el usuario que ha modificado un tipo cliente
     * @param idCiaUsuarioModi Integer con el nuevo usuario que ha modificado un tipo cliente
     */
    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    /**
     * Devuelve la fecha de baja de un tipo cliente
     * @return Date generado en el back con la fecha de baja de un tipo cliente
     */

    public Date getFechaBaja() {
        return fechaBaja;
    }

    /**
     * Modifica la fehca de baja de un tipo cliente
     * @param fechaBaja Date con la nueva fecha de baja de un tipo cliente
     */

    public void setFechaBaja(Date fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    /**
     * Devuelve el usuario que da de baja un tipo cliente
     * @return integer con el identificador dle ususario que da de baja un tipo cliente.
     */

    public Integer getIdCiaUsuarioBaja() {
        return idCiaUsuarioBaja;
    }

    /**
     * Modifica el usuario que da de baja un tipo cliente
     * @param idCiaUsuarioBaja Integer con el usuario que da de baja un tipo cliente
     */

    public void setIdCiaUsuarioBaja(Integer idCiaUsuarioBaja) {
        this.idCiaUsuarioBaja = idCiaUsuarioBaja;
    }
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((descripcion == null) ? 0 : descripcion.hashCode());
        result = prime * result + ((tipo == null) ? 0 : tipo.hashCode());
        result = prime * result + ((clave == null) ? 0 : clave.hashCode());
        result = prime * result + ((valor == null) ? 0 : valor.hashCode());
        result = prime * result + ((fechaBaja == null) ? 0 : fechaBaja.hashCode());
        result = prime * result + ((fechaAlta == null) ? 0 : fechaAlta.hashCode());
        result = prime * result + ((fechaModi == null) ? 0 : fechaModi.hashCode());
        result = prime * result + ((idValor == null) ? 0 : idValor.hashCode());
        result = prime * result + ((idCiaUsuarioAlta== null) ? 0 : idCiaUsuarioAlta.hashCode());
        result = prime * result + ((idCiaUsuarioModi == null) ? 0 : idCiaUsuarioModi.hashCode());
        result = prime * result + ((idCiaUsuarioBaja == null) ? 0 : idCiaUsuarioBaja.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        CtValores other = (CtValores) obj;
        if (descripcion == null) {
            if (other.descripcion != null)
                return false;
        } else if (!descripcion.equals(other.descripcion))
            return false;
        if (tipo == null) {
            if (other.tipo != null)
                return false;
        } else if (!tipo.equals(other.tipo))
            return false;
        if (clave == null) {
            if (other.clave != null)
                return false;
        } else if (!clave.equals(other.clave))
            return false;
        if (valor == null) {
            if (other.valor != null)
                return false;
        } else if (!valor.equals(other.valor))
            return false;
        if (fechaBaja == null) {
            if (other.fechaBaja != null)
                return false;
        } else if (!fechaBaja.equals(other.fechaBaja))
            return false;
        if (fechaAlta == null) {
            if (other.fechaAlta != null)
                return false;
        } else if (!fechaAlta.equals(other.fechaAlta))
            return false;
        if (fechaModi == null) {
            if (other.fechaModi != null)
                return false;
        } else if (!fechaModi.equals(other.fechaModi))
            return false;
        if (idValor == null) {
            if (other.idValor != null)
                return false;
        } else if (!idValor.equals(other.idValor))
            return false;
        if (idCiaUsuarioAlta == null) {
            if (other.idCiaUsuarioAlta != null)
                return false;
        } else if (!idCiaUsuarioAlta.equals(other.idCiaUsuarioAlta))
            return false;
        if (idCiaUsuarioModi == null) {
            if (other.idCiaUsuarioModi != null)
                return false;
        } else if (!idCiaUsuarioModi.equals(other.idCiaUsuarioModi))
            return false;
        if(idCiaUsuarioBaja==null){
            if(other.idCiaUsuarioBaja !=null )
                return false;
        }else if(!idCiaUsuarioBaja.equals(other.idCiaUsuarioBaja))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "Valores [id=" + idValor + ", descripcion=" + descripcion + "clave=" + clave +
                ",tipo=" + tipo + "valor=" + valor + ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta + ", fechaModificacion=" + fechaModi +
                ", idCiaUsuarioModificacion=" + idCiaUsuarioModi + ", fechaBaja=" + fechaBaja +
                ",idCiaUsuarioBaja=" + idCiaUsuarioBaja+"]";
    }

}
