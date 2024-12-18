import { AXIOS } from '@/plugins/axios'

export const calendarioService = {
    getCalendarByOfficeAndYear,
    getWorkdayHoursByIdOfficeAndYear,
    getVacationDataByIdOfficeAndYear,
    updateWorkdayTypesHours,
    updateVacationData,
    updateCalendar,
    deleteCalendar,
    deleteFechaCaducidad,
    updateWorkdayHoursAndVacationDays,
    getCalendarsByEmployeeAndDates,
    getMaxAplicacionPeriodo,
    activarCalendario,
    desactivarCalendario
}

function getCalendarsByEmployeeAndDates(idCiaEmpleado, fechaInicio, fechaFin){
  return AXIOS({
    method: 'get',
    url: 'api/calendario/empleadoYPeriodo',
    params: {
      idCiaEmpleado: idCiaEmpleado,
      fechaInicio: fechaInicio,
      fechaFin: fechaFin
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
  }
  })

}

function getCalendarByOfficeAndYear (idOficina, periodo) {
    return AXIOS({
        method: 'get',
        url: 'api/calendario',
        params: { idOficina: idOficina, periodo: periodo },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getWorkdayHoursByIdOfficeAndYear (idOficina, periodo) {
    return AXIOS({
        method: 'get',
        url: 'api/calendario/tipoJornada',
        params: { idOficina: idOficina, periodo: periodo },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getVacationDataByIdOfficeAndYear (idOficina, periodo) {
    return AXIOS({
        method: 'get',
        url: 'api/calendario/datosVacaciones',
        params: { idOficina: idOficina, periodo: periodo },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function activarCalendario(idOficina, periodo) {
    return AXIOS({
        method: 'put',
        url: 'api/calendario/activarCalendario',
        params: { idOficina: idOficina, periodoAplicacion: periodo },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function desactivarCalendario(idOficina, periodo) {
    return AXIOS({
        method: 'put',
        url: 'api/calendario/desactivarCalendario',
        params: { idOficina: idOficina, periodoAplicacion: periodo },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function updateWorkdayTypesHours (tiposJornadasList) {
    return AXIOS({
        method: 'put',
        url: '/api/calendario/tipoJornada',
        data: tiposJornadasList,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function updateWorkdayHoursAndVacationDays (tiposJornadasList, datosVacaciones) {
    return AXIOS({
        method: 'put',
        url: '/api/calendario/formulario',
        data: {tiposJornadasList: tiposJornadasList, datosVacaciones: datosVacaciones},
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function updateVacationData (datosVacaciones) {
    return AXIOS({
        method: 'put',
        url: '/api/calendario/datosVacaciones',
        data: datosVacaciones,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}


function updateCalendar (calendarioList) {
    return AXIOS({
        method: 'put',
        url: '/api/calendario',
        data: calendarioList,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function deleteCalendar (calendarioList) {
    return AXIOS({
        method: 'delete',
        url: '/api/calendario',
        data: calendarioList, 
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function deleteFechaCaducidad (year) {
    return AXIOS({
        method: 'delete',
        url: `/api/${year}`, 
        data: year,       
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getMaxAplicacionPeriodo (idOficina) {
    return AXIOS({
        method: 'get',
        url: `/api/calendario/getPeriodoAplicacion`, 
        params: {idOficina: idOficina,},       
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

