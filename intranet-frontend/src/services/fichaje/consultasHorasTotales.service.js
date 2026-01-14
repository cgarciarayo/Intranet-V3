import { AXIOS } from '@/plugins/axios'

export const consultasHorasTotales = {
  getAllHorasTotalesByIdList,
  exportHorasTotalesEmpleados,
  exportInformeMesCompleto, 
}

function getAllHorasTotalesByIdList (listaIds, fechaInicio, fechaFin, desglose) {
  return AXIOS({
    method: 'get',
    url: '/api/fichajes/horasTotales',
    params: { listaIds, fechaInicio, fechaFin, desglose },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function exportHorasTotalesEmpleados(listaIds, fechaInicio, fechaFin, desglose){
  return AXIOS({
    method: 'post',
    url: '/api/fichajes/horasTotales/exportarInforme',
    params: { listaIds, fechaInicio, fechaFin, desglose },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

/**
 * GET /api/fichajes/horasTotales/exportarInformeMesCompleto/?fechaInicio=YYYY-MM-01
 */
function exportInformeMesCompleto (fechaInicio, ambito) {
  return AXIOS({
    method: 'post',
    url: '/api/fichajes/horasTotales/exportarInformeMesCompleto/',
    params: { fechaInicio, ambito },
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token'),
    },
  })
}


