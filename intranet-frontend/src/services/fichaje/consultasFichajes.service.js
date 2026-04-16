import { AXIOS } from '@/plugins/axios'

export const consultasFichajes = {
  getAllFichajesByIdList,
  exportFichajesEmpleados,
  getAllFichajesErroneos,
  getFichajesSemana,
  saveFichaje,
  getHorasTotalesSemana,
  getDescansosManualesSemana
}

function getAllFichajesByIdList(listaIds, fechaInicio, fechaFin) {
  return AXIOS({
    method: 'get',
    url: '/api/fichajes/ids/',
    params: {
      listaIds: listaIds,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function exportFichajesEmpleados(listaIds, fechaInicio, fechaFin) {
  return AXIOS({
    method: 'post',
    url: '/api/fichajes/exportarInforme/',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
    },
    data: listaIds,
    responseType: 'blob',
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getAllFichajesErroneos(fechaInicio, fechaFin) {
  return AXIOS({
    method: 'get',
    url: '/api/fichajesErroneos/',
    params: {
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

/**
 * Nuevo servicio: devuelve las horas de Entrada/Salida por día
 * para un empleado (idCiaEmpleado) entre fechaInicio y fechaFin.
 *
 * GET /api/fichajes/entradas-salidas-semana/
 * params: idCiaEmpleado, fechaInicio (yyyy-MM-dd), fechaFin (yyyy-MM-dd)
 */
function getFichajesSemana(idCiaEmpleado, fechaInicio, fechaFin) {
  return AXIOS({
    method: 'get',
    url: '/api/fichajes/fichajesSemana/',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

/**
 * Nuevo servicio: devuelve las horas totales fichadas por día
 * para un empleado (idCiaEmpleado) entre fechaInicio y fechaFin.
 *
 * GET
 * params: idCiaEmpleado, fechaInicio (yyyy-MM-dd), fechaFin (yyyy-MM-dd)
 */
function getHorasTotalesSemana(idCiaEmpleado, fechaInicio, fechaFin) {
  return AXIOS({
    method: 'get',
    url: '/api/fichajes/horasTotalesSemana/',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token'),
    },
  });
}

function saveFichaje(data) {
  return AXIOS({
    method: "post",
    url: "/api/fichajes/misFichajes/guardarSemana/",
    data: data,
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("token"),
    },
  });
}

function getDescansosManualesSemana(idCiaEmpleado, fechaInicio, fechaFin) {
  return AXIOS({
    method: 'get',
    url: '/api/fichajes/descansosManualesSemana/',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token'),
    },
  })
}


