package es.futurespace.intranet.dto.proyectos;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoDTO;
import es.futurespace.intranet.entity.proyectos.Pedido;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.validation.constraints.Size;
import java.io.File;
import java.net.URISyntaxException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase que contine la información de los pedidos que se va a retornar al cliente
 */
public class PedidoDTO {

    private static final Logger log = LogManager.getLogger(PedidoDTO.class);
    private static final SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

    /**
     * Identificador único del pedido
     */
    private Long id;

    /**
     * EmmpleadoDTO
     */
    private EmpleadoDTO autor;

    /**
     * ProtectoDTO
     */
    private ProyectoDTO proyecto;

    /**
     * URL
     */
    private String url;

    /**
     * Comentario
     */
    @Size(max = 256)
    private String comentario;

    /**
     * fAlta
     */
    private Long fAlta;

    /**
     * UsuAlta
     */
    private Integer usuAlta;

    /**
     * fBaja
     */
    private Long fBaja;

    /**
     * UsuBaja
     */
    private Integer usuBaja;

    /**
     * fModi
     */
    private Long fModi;

    /**
     * UsuModi
     */
    private Integer usuModi;

    public PedidoDTO(Long id, EmpleadoDTO autor, ProyectoDTO proyecto, String url, @Size(max = 256) String comentario, Long fAlta, Integer usuAlta, Long fBaja, Integer usuBaja, Long fModi, Integer usuModi) {
        this.id = id;
        this.autor = autor;
        this.proyecto = proyecto;
        this.url = url;
        this.comentario = comentario;
        this.fAlta = fAlta;
        this.usuAlta = usuAlta;
        this.fBaja = fBaja;
        this.usuBaja = usuBaja;
        this.fModi = fModi;
        this.usuModi = usuModi;
    }

    public PedidoDTO(Pedido pedido) {
    }

    public PedidoDTO(EmpleadoDTO autor, ProyectoDTO proyecto, String url, String comentario, Long fAlta, Integer usuAlta, Long fBaja, Integer usuBaja, Long fModi, Integer usuModi) {
        this.autor = autor;
        this.proyecto = proyecto;
        this.url = url;
        this.comentario = comentario;
        this.fAlta = fAlta;
        this.usuAlta = usuAlta;
        this.fBaja = fBaja;
        this.usuBaja = usuBaja;
        this.fModi = fModi;
        this.usuModi = usuModi;
    }
    /**
     * <pre><b>getPedidoDTOList</b> Devuelve una lista de objetos PedidoDTO correspondiente a una lista de Pedido.
     * Si se encuentra algún error, devolverá la lista de los que son correctos</pre>
     *
     * @param listPedido obgeto a wrappear
     * @return new PedidoDTO(pedido);
     */
    public static List<PedidoDTO> getPedidoDTOList(List<Pedido> listPedido) {
        List<PedidoDTO> responsePedidoDTOList = new ArrayList<>();
        try {
            for (Pedido pedido :
                    listPedido) {
                responsePedidoDTOList.add(new PedidoDTO(pedido));
            }
        } catch (Exception ie) {
            log.warn("Se ha encontrado un Pedido que no cumplía los requisitos necesarios." +
                    "\n{}", ie.getMessage());
        }
        return responsePedidoDTOList;
    }

    /**
     * <pre><b>getPedidoDTO</b> Devuelve el objeto PedidoDTO correspondiente a un Pedido</pre>
     *
     * @param pedido obgeto a wrappear
     * @return new PedidoDTO(pedido);
     * @throws InstantiationException si el parámetro de entrada no está correctamente creado
     */
    public static PedidoDTO getPedidoDTO(Pedido pedido) throws InstantiationException {
        return new PedidoDTO(pedido);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getAutorId() {
        return autor.getId();
    }

    public EmpleadoDTO getAutor() {
        return autor;
    }

    public void setAutor(EmpleadoDTO autor) {
        this.autor = autor;
    }

    public ProyectoDTO getProyecto() {
        return proyecto;
    }

    public Integer getProyectoId() {
        return proyecto.getId();
    }

    public void setProyecto(ProyectoDTO proyecto) {
        this.proyecto = proyecto;
    }

    public String getUrl() {
        return url;
    }

    public void setUri(String url) {
        this.url = url;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public String getfAltaFormat() {
        return sdf.format(fAlta);
    }

    public Long getfAlta() {
        return fAlta;
    }

    public void setfAltaDate(Date fAlta) {
        this.fAlta = fAlta.getTime();
    }

    public void setfAlta(Long fAlta) {
        this.fAlta = fAlta;
    }

    public Integer getUsuAlta() {
        return usuAlta;
    }

    public void setUsuAlta(Integer usuAlta) {
        this.usuAlta = usuAlta;
    }

    public String getfBajaFormat() {
        return (fBaja != null) ? sdf.format(fBaja) : null;
    }

    public Long getfBaja() {
        return fBaja;
    }

    public void setfBajaDate(Date fBaja) {
        this.fBaja = fBaja.getTime();
    }

    public void setfBaja(Long fBaja) {
        this.fBaja = fBaja;
    }

    public Integer getUsuBaja() {
        return usuBaja;
    }

    public void setUsuBaja(Integer usuBaja) {
        this.usuBaja = usuBaja;
    }

    public String getfModiFormat() {
        return (fModi != null) ? sdf.format(fAlta) : null;
    }

    public Long getfModi() {
        return (fModi != null) ? fModi : null;
    }

    public void setfModiDate(Date fModi) {
        this.fModi = fModi.getTime();
    }

    public void setfModi(Long fModi) {
        this.fModi = fModi;
    }

    public Integer getUsuModi() {
        return usuModi;
    }

    public void setUsuModi(Integer usuModi) {
        this.usuModi = usuModi;
    }

    public String getNombreFichero() throws URISyntaxException {
        File pedido = new File(url);
        return pedido.getName();
    }

    @Override
    public String toString() {
        return "PedidoDTO{" +
                "id=" + id +
                ", autor=" + autor.getId() +
                ", proyecto=" + proyecto.getId() +
                ", uri=" + url +
                ", comentario='" + comentario + '\'' +
                ", fAlta=" + fAlta +
                ", usuAlta=" + usuAlta +
                ", fBaja=" + fBaja +
                ", usuBaja=" + usuBaja +
                ", fModi=" + fModi +
                ", usuModi=" + usuModi +
                '}';
    }
}
