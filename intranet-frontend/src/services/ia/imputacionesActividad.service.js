import {AXIOS} from '@/plugins/axios'

export const imputacionesActividadService = {
  getProductivityReports,
  getEmployeeIas,
  getActivityAllocationRequestQueryManager,
  exportActivityAllocationConsultaManager,
    getEstadoIas,
    getIAsEmpleadosEstados,
    getAllIAsEmpleadosEstados
}


function getProductivityReports (consult){
  return AXIOS({
    method: 'get',
    url: '/api/ia/informes-productividad',
    params:{
      fechaInicio: consult.fechaInicio,
      fechaFin: consult.fechaFin,
      idsCiaEmpleados: consult.idsCiaEmpleados,
      idsProyectos: consult.idsProyectos,
      idsUnidadesEjecucion: consult.idsUnidadesEjecucion,
      conActividad: consult.conActividad,
      idsTiposActividad: consult.idsTiposActividad
    },
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getActivityAllocationRequestQueryManager(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList){
    return AXIOS({
        method: 'get',
        url: '/api/ia/consultas/manager',
        params: {
            idEmpleadoList: idEmpleadoList,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
            idProyectoList: idProyectoList,
            idUnidadEjecucionList: idUnidadEjecucionList,
        },

        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportActivityAllocationConsultaManager(idEmpleadoList, fechaInicio, fechaFin, idProyectoList, idUnidadEjecucionList){
    return AXIOS({
        method: 'post',
        url: '/api/ia/consultas/manager/exportarInforme',
        params: {
            idEmpleadoList: idEmpleadoList,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
            idProyectoList: idProyectoList,
            idUnidadEjecucionList: idUnidadEjecucionList,
        },

        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
//método para devolver las IAs de un empleado
function getEmployeeIas(idCiaEmpleado, fechaInicio, fechaFin, idsProyectos, idsUnidadesEjecucion ){
  return AXIOS({
    method: 'get',
    url: '/api/ia/informes-empleado',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
      idsProyectos: idsProyectos,
      idsUnidadesEjecucion: idsUnidadesEjecucion
    },
    'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
  })
}

function getEstadoIas(){
    return AXIOS({
        method: 'get',
        url: '/api/ia/getEstados',
        'Content-Type': 'application/json',
        Authorization: sessionStorage.getItem('token')
    })
}

function getIAsEmpleadosEstados(params){
    return AXIOS({
        method: 'get',
        url: '/api/ia/IAempleadosEstado',
        params: {
            fechaInicio: params.fechaInicio,
            fechaFin: params.fechaFin,
            estadosIAs: params.estadosIAs.toString(),
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}


function getAllIAsEmpleadosEstados(params){
    return AXIOS({
        method: 'get',
        url: '/api/ia/AllIAempleadosEstado',
        params: {
            estadosIAs: params.estadosIAs.toString(),
        },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
