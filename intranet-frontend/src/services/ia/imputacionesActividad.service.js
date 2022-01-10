import {AXIOS} from '@/plugins/axios'

export const imputacionesActividadService = {
  getProductivityReports,
  getEmployeeIas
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

function getActivityAllocationRequestQueryManager(idEmpleadosList, fechaInicio, fechaFin, idProyecto, unidadesEjecucion){
    return AXIOS({
        method: 'get',
        url: '/api/ia/consultas/manager',
        params: {
            idEmpleadosList: idEmpleadosList,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
            idProyecto: idProyecto,
            unidadesEjecucion: unidadesEjecucion.toString(),
        },

        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function exportActivityAllocationConsultaManager(idEmpleadosList, fechaInicio, fechaFin, idProyecto, unidadesEjecucion){
    return AXIOS({
        method: 'post',
        url: '/api/ia/consultas/manager/exportarInforme',
        params: {
            idEmpleadosList: idEmpleadosList,
            fechaInicio: fechaInicio,
            fechaFin: fechaFin,
            idProyecto: idProyecto,
            unidadesEjecucion: unidadesEjecucion.toString(),
        },

        responseType: 'blob',
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
//método para devolver las IAs de un empleado
function getEmployeeIas(consult){
  return AXIOS({
    method: 'get',
    url: '/api/ia/informes-empleado',
    params: {
      idCiaEmpleado: consult.idCiaEmpleado,
      fechaInicio: consult.fechaInicio,
      fechaFin: consult.fechaFin,
      idsProyectos: consult.idsProyectos,
      idsUnidadesEjecucion: consult.idsUnidadesEjecucion
    },
    'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
  })
}