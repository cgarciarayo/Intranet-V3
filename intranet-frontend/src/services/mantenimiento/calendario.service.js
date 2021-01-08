import { AXIOS } from '@/plugins/axios'

export const calendarioService = {
    retrieveCalendario,
    addDay,
    addJornada,
    addCaducidad,
    updateDay,
    deleteDay,
}

// executes the request to get all days
function retrieveCalendario (idOficina) {
    return AXIOS({
        method: 'get',
        url: 'api/calendario',
        params: { idOficina: idOficina },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new Day
function addDay (dias) {
    console.log(dias)
    return AXIOS({
        method: 'post',
        url: '/api/calendarioDia',
        // params: {}
        data: JSON.stringify( dias ),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new Jornada
function addJornada (dia) {
    console.log(dia)
    return AXIOS({
        method: 'post',
        url: '/api/calendarioJornada',
        // params: {}
        data: JSON.stringify({fechaInicio: dia.startDate, fechaFin: dia.endDate,
            nombre: dia.nombre, idOficina: dia.idOficina, numeroHoras: dia.numeroHoras }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function addCaducidad ( fechaCaducidad ) {
    console.log('fechaCaducidad',fechaCaducidad)
    return AXIOS({
        method: 'post',
        url: '/api/calendarioCaducidad',
        // params: {}
        data: JSON.stringify( {descripcion: fechaCaducidad.descripcion, fechaCaducidad: fechaCaducidad.fecha, numVacaciones: fechaCaducidad.numVacaciones} ),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new Day
function updateDay (calendario) {

}

// executes the request to delete a Day
function deleteDay (dias) {
    console.log(dias)
    return AXIOS({
        method: 'delete',
        url: '/api/calendarioDelete',
        data: JSON.stringify( dias ),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
