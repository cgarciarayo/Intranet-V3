package es.futurespace.intranet.dto.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.Empleado;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;

public class EmpleadoDTO {

    private static final Logger log = LogManager.getLogger(EmpleadoDTO.class);

    private Long id;

    private Integer idEmpleadoCia;

    private Long empleadoResponsable;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String email;

    private Long fechaAltaCia;

    private Long fechaBajaCia;

    private BigDecimal horasContrato;

    private Integer puestos;

    private Long fechaAlta;

    private Long fechaModificacion;

    private Long fechaBaja;

    private String usuarioAlta;

    private String usuarioModificacion;

    private String numTarjeta;

    private Integer numVacacionesFuturas;

    private Integer numVacacionesPasadas;

    private Integer numVacacionesPresentes;

    private String nCuenta;

    private String txProcedencia;


    public EmpleadoDTO() {
    }


    public EmpleadoDTO(Empleado empleado) {
        this.id = empleado.getId();
        this.idEmpleadoCia = empleado.getIdEmpleadoCia();
        this.empleadoResponsable = empleado.getEmpleadoResponsable().getId();
        this.nombre = empleado.getNombre();
        this.primerApellido = empleado.getPrimerApellido();
        this.segundoApellido = empleado.getSegundoApellido();
        this.email = empleado.getEmail();
        try {
            this.fechaAltaCia = empleado.getFechaAltaCia().getTime();
        } catch (NullPointerException e) {
            log.error(e);
            this.fechaAltaCia = null;
        }
        try {
            this.fechaBajaCia = empleado.getFechaBajaCia().getTime();
        } catch (NullPointerException e) {
            this.fechaBajaCia = null;
        }
        this.horasContrato = empleado.getHorasContrato();
        try {
            this.puestos = empleado.getPuestos().getIdPuesto();
        } catch (NullPointerException e) {
            this.puestos = null;
        }
        try {
            this.fechaAlta = empleado.getFechaAlta().getTime();
        } catch (NullPointerException e) {
            log.error(e);
            this.fechaAlta = null;
        }
        try {
            this.fechaModificacion = empleado.getFechaModificacion().getTime();
        } catch (NullPointerException e) {
            this.fechaModificacion = null;
        }
        try {
            this.fechaBaja = empleado.getFechaBaja().getTime();
        } catch (NullPointerException e) {
            this.fechaBaja = null;
        }
        this.usuarioAlta = empleado.getUsuarioAlta();
        this.usuarioModificacion = empleado.getUsuarioModificacion();
        this.numTarjeta = empleado.getNumTarjeta();
        this.numVacacionesFuturas = empleado.getNumVacacionesFuturas();
        this.numVacacionesPasadas = empleado.getNumVacacionesPasadas();
        this.numVacacionesPresentes = empleado.getNumVacacionesPresentes();
        try {
            this.nCuenta = empleado.getNumeroCuentaBancaria();
        } catch (NullPointerException e) {
            this.nCuenta = null;
        }
        //En el futuro quitarle el try-catch ya que todos los empleados tendrán procedencia
        try {
            this.txProcedencia = empleado.getTxProcedencia();
        } catch (NullPointerException e){
            this.txProcedencia = null;
        }
    }

    public EmpleadoDTO(Long id, Integer idEmpleadoCia, Long empleadoResponsable, String nombre, String primerApellido,
                       String segundoApellido, String email, Long fechaAltaCia, Long fechaBajaCia,
                       BigDecimal horasContrato, Integer puestos, Long fechaAlta,
                       Long fechaModificacion, Long fechaBaja, String usuarioAlta, String usuarioModificacion,
                       String numTarjeta, Integer numVacacionesFuturas, Integer numVacacionesPasadas,
                       Integer numVacacionesPresentes, String nCuenta, String txProcedencia) {
        this.id = id;
        this.idEmpleadoCia = idEmpleadoCia;
        this.empleadoResponsable = empleadoResponsable;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.fechaAltaCia = fechaAltaCia;
        this.fechaBajaCia = fechaBajaCia;
        this.horasContrato = horasContrato;
        this.puestos = puestos;
        this.fechaAlta = fechaAlta;
        this.fechaModificacion = fechaModificacion;
        this.fechaBaja = fechaBaja;
        this.usuarioAlta = usuarioAlta;
        this.usuarioModificacion = usuarioModificacion;
        this.numTarjeta = numTarjeta;
        this.numVacacionesFuturas = numVacacionesFuturas;
        this.numVacacionesPasadas = numVacacionesPasadas;
        this.numVacacionesPresentes = numVacacionesPresentes;
        this.nCuenta = nCuenta;
        this.txProcedencia = txProcedencia;
    }

    public static Logger getLog() {
        return log;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getIdEmpleadoCia() {
        return idEmpleadoCia;
    }

    public void setIdEmpleadoCia(Integer idEmpleadoCia) {
        this.idEmpleadoCia = idEmpleadoCia;
    }

    public Long getEmpleadoResponsable() {
        return empleadoResponsable;
    }

    public void setEmpleadoResponsable(Long empleadoResponsable) {
        this.empleadoResponsable = empleadoResponsable;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getFechaAltaCia() {
        return fechaAltaCia;
    }

    public void setFechaAltaCia(Long fechaAltaCia) {
        this.fechaAltaCia = fechaAltaCia;
    }

    public Long getFechaBajaCia() {
        return fechaBajaCia;
    }

    public void setFechaBajaCia(Long fechaBajaCia) {
        this.fechaBajaCia = fechaBajaCia;
    }

    public BigDecimal getHorasContrato() {
        return horasContrato;
    }

    public void setHorasContrato(BigDecimal horasContrato) {
        this.horasContrato = horasContrato;
    }

    public Long getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Long fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Long getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(Long fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public Long getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(Long fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public String getUsuarioAlta() {
        return usuarioAlta;
    }

    public void setUsuarioAlta(String usuarioAlta) {
        this.usuarioAlta = usuarioAlta;
    }

    public String getUsuarioModificacion() {
        return usuarioModificacion;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public String getNumTarjeta() {
        return numTarjeta;
    }

    public void setNumTarjeta(String numTarjeta) {
        this.numTarjeta = numTarjeta;
    }

    public Integer getNumVacacionesFuturas() {
        return numVacacionesFuturas;
    }

    public void setNumVacacionesFuturas(Integer numVacacionesFuturas) {
        this.numVacacionesFuturas = numVacacionesFuturas;
    }

    public Integer getNumVacacionesPasadas() {
        return numVacacionesPasadas;
    }

    public void setNumVacacionesPasadas(Integer numVacacionesPasadas) {
        this.numVacacionesPasadas = numVacacionesPasadas;
    }

    public Integer getNumVacacionesPresentes() {
        return numVacacionesPresentes;
    }

    public void setNumVacacionesPresentes(Integer numVacacionesPresentes) {
        this.numVacacionesPresentes = numVacacionesPresentes;
    }

    public String getnCuenta(){
        return this.nCuenta;
    }

    public void setnCuenta(String nCuenta){
        this.nCuenta = nCuenta;
    }

    public String getTxProcedencia(){
        return this.txProcedencia;
    }

    public void setTxProcedencia(String txProcedencia){
        this.txProcedencia = txProcedencia;
    }

    @Override
    public String toString() {
        return "EmpleadoDTO{" +
                "id=" + id +
                ", idEmpleadoCia=" + idEmpleadoCia +
                ", empleadoResponsable=" + empleadoResponsable +
                ", nombre='" + nombre + '\'' +
                ", primerApellido='" + primerApellido + '\'' +
                ", segundoApellido='" + segundoApellido + '\'' +
                ", email='" + email + '\'' +
                ", fechaAltaCia=" + fechaAltaCia +
                ", fechaBajaCia=" + fechaBajaCia +
                ", horasContrato=" + horasContrato +
                ", puestos=" + puestos +
                ", fechaAlta=" + fechaAlta +
                ", fechaModificacion=" + fechaModificacion +
                ", fechaBaja=" + fechaBaja +
                ", usuarioAlta='" + usuarioAlta + '\'' +
                ", usuarioModificacion='" + usuarioModificacion + '\'' +
                ", numTarjeta='" + numTarjeta + '\'' +
                ", numVacacionesFuturas=" + numVacacionesFuturas +
                ", numVacacionesPasadas=" + numVacacionesPasadas +
                ", numVacacionesPresentes=" + numVacacionesPresentes +
                ", nCuenta='" + nCuenta + '\'' +
                ", txProcedencia='" + txProcedencia + '\'' +
                '}';
    }
}
