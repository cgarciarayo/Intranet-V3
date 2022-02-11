package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.EmpleadosIaDTO;
import es.futurespace.intranet.dto.ia.ImputacionesProyectoDTO;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.ia.*;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import javafx.util.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
@Service
public class IaPeriodoImputacionesServiceImpl implements IaPeriodoImputacionesService {

    @Autowired
    IaPeriodoImputacionesRepository iaPeriodoImputacionesRepository;
    @Autowired
    PeriodoImputacionesRepository periodoImputacionesRepository;
    @Autowired
    EmpleadosRepository empleadosRepository;
    @Autowired
    ImputacionesActividadRepository imputacionesActividadRepository;
    @Autowired
    IaImputacionesHorasRepository imputacionesHorasRepository;
    @Autowired
    ImputacionesProyectosRepository imputacionesProyectosRepository;

    private List<IaPeriodoImputaciones> ias;

    @Override
    public List<IaPeriodoImputaciones> getData(Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, List<Integer> estadosIAs) throws IntranetException {

        try{
            if(estadosIAs.isEmpty()){
                ias  = iaPeriodoImputacionesRepository.getIAsEmployeeBetween(idCiaEmpleado, fechaInicio, fechaFin);
            }else{
                ias  = iaPeriodoImputacionesRepository.getIAsEmployeeDateState(idCiaEmpleado, fechaInicio, fechaFin, estadosIAs);
            }

            return ias;
        }catch(Exception e){
            throw e;
        }

    }

    @Override
    public List<IaPeriodoImputaciones> getAll() {
        return iaPeriodoImputacionesRepository.findAll();
    }

    @Override
    public List<IaPeriodoImputaciones> getDataWithOutDates(Integer idCiaEmpleado, List<Integer> estadosIAs) {
        try{
            if(estadosIAs.isEmpty()){
                ias  = iaPeriodoImputacionesRepository.findAllIasEmployee(idCiaEmpleado);
            }else{
                ias  = iaPeriodoImputacionesRepository.getDataWithOutDates(idCiaEmpleado, estadosIAs);
            }

            return ias;
        }catch(Exception e){
            throw e;
        }
    }

    @Override
    public List<ImputacionesProyectoDTO> getIaAdmin(Date fechaInicio, Date fechaFin, List<Integer> idEstadoImputacion) {

            try {
                if(idEstadoImputacion == null){
                    ias = periodoImputacionesRepository.getAllIaPeriodoImputacionesFromAdmin(fechaInicio, fechaFin);
                }else if(idEstadoImputacion.get(0) == 7) {
                    ias = periodoImputacionesRepository.getAllIaPeriodoImputacionesFromAdmin(fechaInicio, fechaFin);
                }else{
                    ias = periodoImputacionesRepository.getAllIaPeriodoImputacionesEstadosFromAdmin(fechaInicio, fechaFin, idEstadoImputacion.get(0));
                }

                //Lista sobre la que se iran añadiendo los objetos del DTO que se retornará
                List<ImputacionesProyectoDTO> imputacionesSemanalesDTOList = new ArrayList<ImputacionesProyectoDTO>();

                //Bucle para recorrer la lista obtenida de IA periodo imputaciones
                for (int i = 0; i < ias.size(); i++) {
                    //Cada vez que se reproduzca el bucle crearé objetos discretos para ir añadiendo datos a las listas
                    ImputacionesProyectoDTO imputacionesProyectoDTO = new ImputacionesProyectoDTO();

                    EmEmpleados empleado = new EmEmpleados();
                    empleado = empleadosRepository.findByIdCiaEmpleado(ias.get(i).getIdCiaEmpleado());


                    if(ias.get(i).getIdEstadoImputacion() == null){
                        imputacionesProyectoDTO.setIdEstadoImputacion(6);
                    }else{
                        imputacionesProyectoDTO.setIdEstadoImputacion(ias.get(i).getIdEstadoImputacion());
                    }


                    //Objeto EmpleadoDTO que generare a raíz de un empleado, para insertarlo en ImputacionPryectosDTO
                    EmpleadosIaDTO empleadosIaDTO = new EmpleadosIaDTO();
                    empleadosIaDTO.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
                    empleadosIaDTO.setNombre(empleado.getNombre());
                    empleadosIaDTO.setPrimerApellido(empleado.getPrimerApellido());
                    empleadosIaDTO.setSegundoApellido(empleado.getSegundoApellido());

                    List<IaImputacionesProyectos> imputacionesProyectos = imputacionesProyectosRepository.getImputedProjectsByPeriodoImputaciones(ias.get(i).getIdPeriodoImputacion());
                    List<Float> arrayList = new ArrayList<Float>();
                    for (int j = 0; j < imputacionesProyectos.size(); j++) {
                        List<Float> horasProyecto = imputacionesActividadRepository.getHorasImputadasByIdImputacionProyecto(fechaInicio, fechaFin, imputacionesProyectos.get(j).getIdImputacionProyecto());
                        arrayList.addAll(horasProyecto);
                    }

                    List<Pair<Float,Integer>> horasImputadas = new ArrayList<>();

                    for(Float ih : arrayList){
                        horasImputadas.add(new Pair(ih,0));
                    }

                    empleadosIaDTO.setHorasImputadas(horasImputadas);

                    imputacionesProyectoDTO.setEmpleados(empleadosIaDTO);
                    imputacionesSemanalesDTOList.add(imputacionesProyectoDTO);
                }

                return imputacionesSemanalesDTOList;

            }catch (Exception e) {
                throw e;
            }
    }
}
