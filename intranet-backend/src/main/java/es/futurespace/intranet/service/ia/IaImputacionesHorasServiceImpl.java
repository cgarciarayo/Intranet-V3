package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.ImputacionesHorasDTO;
import es.futurespace.intranet.dto.ia.FechasIAsDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static java.time.temporal.ChronoUnit.DAYS;


@Service
public class IaImputacionesHorasServiceImpl implements IaImputacionesHorasService{

    @Autowired
    private IaImputacionesHorasRepository IaImputacionesHorasRepository;

    /** método para devolver todas las IAs, sin implementar en el controller **/
    @Override
    public List<IaImputacionesHoras> getAllIas() {
        return IaImputacionesHorasRepository.findAll();
    }

                                    //////////////////// CONSULTA DINÁMICA ///////////////

    /** Método que devolvera una consulta u otra dependiendo de los parámetros que se le provean **/

    @Override
    public List<IaImputacionesHoras> searchIasEmployee(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto, List<Integer> idUnidadEjecucion) {

        List<IaImputacionesHoras> ias;

        if(idUnidadEjecucion == null && idProyecto == null){
            try{
                ias = IaImputacionesHorasRepository.getIAsEmployeeDate(idCiaEmpleado,fechaInicio,fechaFin);
                return ias;
            }catch (Exception e){
                throw e;
            }
        }else if(idUnidadEjecucion == null){

            try{
                ias = IaImputacionesHorasRepository.getIAsEmployeeDateAndProjects(idCiaEmpleado,fechaInicio,fechaFin, idProyecto);
                return ias;
            }catch (Exception e){
                throw e;
            }
        }else if(idProyecto == null){
            try{
                ias = IaImputacionesHorasRepository.getIAsDateAndUnit(idCiaEmpleado,fechaInicio,fechaFin,idUnidadEjecucion);
                return ias;
            }catch (Exception e){
                throw e;
            }
        }else{
            try{
                ias = IaImputacionesHorasRepository.getIAsEmployeeDateProjectAndUnit(idCiaEmpleado,fechaInicio,fechaFin,idProyecto,idUnidadEjecucion);
                return ias;
            }catch (Exception e){
                throw e;
            }
        }


    }

    /** prueba DTO **/
    @Override
    public List<ImputacionesHorasDTO> searchIAs(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> idProyecto, List<Integer> idUnidadEjecucion) throws ParseException {

        List<IaImputacionesHoras> ias;
        List<ImputacionesHorasDTO> listaFinal = new ArrayList<>();
        Date fInicio = fechaInicio;
        Date fFin =  fechaFin;


        if(idUnidadEjecucion == null && idProyecto == null){
            try{
                ias = IaImputacionesHorasRepository.getIAsEmployeeDate(idCiaEmpleado,fechaInicio,fechaFin);
                //hacemos un bulce para rellenar el DTO
                for(IaImputacionesHoras imputacion : ias){
                    ImputacionesHorasDTO impu = new ImputacionesHorasDTO();
                    impu.setCodigoPro(imputacion.getImputacionProyecto().getIdProyecto());
                    impu.setIdImputacion(imputacion.getIdImputacion());
                    impu.setNombrePro(imputacion.getImputacionProyecto().getProyecto().getNombre());
                    impu.setActividadNombre(imputacion.getImputacionProyecto().getProyecto().getNombre());
                    impu.setNombreUnidad(imputacion.getImputacionProyecto().getProyecto().getUnidadEjecucion().getNombre());
                    impu.setActividadNombre(imputacion.getImputacionProyecto().getTipoActividad().getNombre());
                    //hacemos otro bucle para rellenar la lista de fechas
                    Date fechaPuntero = fInicio;
                    List<FechasIAsDTO> listaFechas = new ArrayList<>();


                    SimpleDateFormat sf  =new SimpleDateFormat("yyyy-MM-dd");

                    LocalDate puntero = LocalDate.parse(fechaPuntero.toString());
                    LocalDate fin = LocalDate.parse(fFin.toString());

                    long numberOFDays = DAYS.between(puntero, fin);

                    for(int i = 0; i < numberOFDays; i++){
                        FechasIAsDTO iasDTO = new FechasIAsDTO();
                        iasDTO.setFecha(puntero.plusDays(i).toString());
                        iasDTO.setValue((float)0);
                        iasDTO.setColor("Ninguno");
                        listaFechas.add(iasDTO);
                    }

                    /**
                     * este es el bucle while
                    while(fFin.after(fechaPuntero)){

                        fechasIAsDTO iasDTO = new fechasIAsDTO();
                        iasDTO.setFecha(FechaPuntero);
                        iasDTO.setValue((float)0);
                        iasDTO.setColor("Ninguno");

                        listaFechas.add(iasDTO);
                        //se debe sumar las fechas
                        LocalDateTime currentlyDate = LocalDateTime.parse(FechaPuntero.toString());
                        LocalDateTime nextDay = currentlyDate.plusDays(1);
                        FechaPuntero = (Date) sf.parse(sf.format(nextDay));

                    } **/

                    Float contadorTotal = (float)0;

                    IaPeriodoImputaciones periodo = imputacion.getImputacionProyecto().getPeriodoImputacion();
                    //Date fechaPuntero2 = periodo.getFechaInicio();
                    //Date finPeriodo = periodo.getFechaFin();
                    LocalDate puntero2 = LocalDate.parse(periodo.getFechaInicio().toString());
                    LocalDate finPeriodo = LocalDate.parse(periodo.getFechaFin().toString());
                    long numberDays = DAYS.between(puntero2, finPeriodo);


                    for(int b = 0; b < numberDays; b++){
                        if(finPeriodo.isAfter(puntero2) || finPeriodo.isEqual(puntero2)){
                            FechasIAsDTO iasDTO = new FechasIAsDTO();
                            iasDTO.setFecha(puntero2.plusDays(b).toString());
                            iasDTO.setValue((imputacion.getHorasImputadas()).floatValue());
                            iasDTO.setColor(imputacion.getImputacionProyecto().getEstadoImputacion().getNombre());
                            listaFechas.add(iasDTO);
                        }
                    }

                    /**
                     * bucle while
                    while(finPeriodo.after(fechaPuntero2) || finPeriodo.equals(fechaPuntero2)){
                        FechasIAsDTO iasDTO = new FechasIAsDTO();
                        iasDTO.setFecha(fechaPuntero2);
                        iasDTO.setValue((imputacion.getHorasImputadas()).floatValue());
                        iasDTO.setColor(imputacion.getImputacionProyecto().getEstadoImputacion().getNombre());

                        listaFechas.add(iasDTO);
                        fechaPuntero2.setTime(fechaPuntero2.getTime() +1);
                    }
**/
                    impu.setFechas(listaFechas);

                    for(FechasIAsDTO valorFecha : listaFechas){
                        if(valorFecha.getValue() == 0.0 || valorFecha.getValue() > 0.0){
                            contadorTotal = contadorTotal + valorFecha.getValue();
                        }
                    }

                    impu.setTotal(contadorTotal);
                    listaFinal.add(impu);

                }
                return listaFinal;
            }catch (Exception e){
                throw e;
            }
        }else {
            return null;
        }
    }

}
