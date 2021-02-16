import {AXIOS} from '@/plugins/axios'

export const imputacionesActividadService = {
  getProductivityReports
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