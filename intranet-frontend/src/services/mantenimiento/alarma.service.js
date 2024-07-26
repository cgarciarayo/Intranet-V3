import { AXIOS } from '@/plugins/axios'

export const alarmaService = {
    retrieveAlarmas,
    addAlarma,
    deleteAlarma,
    updateAlarma,
    activateAlarma
}

// executes the request to get all Alarmas
function retrieveAlarmas (filterActive) {
    return AXIOS({
        method: 'get',
        url: '/api/alarmas',
        params: { filterActive: filterActive },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new Alarm
function addAlarma (alarma) {
    return AXIOS({
        method: 'post',
        url: '/api/alarmas',
        data: JSON.stringify({
            nombre: alarma.nombre,
            descripcion: alarma.descripcion,
            periodicidad: alarma.periodicidad,
            tipoNotificacion: alarma.tipoNotificacion,
            fechaInicio: alarma.fechaInicio,
            consulta: alarma.consulta,
            plantilla: alarma.plantilla,
            asunto: alarma.asunto,
            columnasEmail: alarma.columnasEmail,
            tipoAlarma: alarma.tipoAlarma,
            estado: false,
        }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to delete an existing alarm
function deleteAlarma (id) {
    return AXIOS({
        method: 'delete',
        url: '/api/alarmas/' + id,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to update a projectType
function updateAlarma (alarma) {
    return AXIOS({
        method: 'put',
        url: '/api/alarmas',
        data: JSON.stringify({ idAlarma: alarma.idAlarma,
            nombre: alarma.nombre,
            descripcion: alarma.descripcion,
            periodicidad: alarma.periodicidad,
            tipoNotificacion: alarma.tipoNotificacion,
            fechaInicio: alarma.fechaInicio,
            consulta: alarma.consulta,
            plantilla: alarma.plantilla,
            asunto: alarma.asunto,
            columnasEmail: alarma.columnasEmail,
            tipoAlarma: alarma.tipoAlarma,
            estado: alarma.estado}),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function activateAlarma (alarma) {
    return AXIOS({
        method: 'put',
        url: '/api/activarAlarma',
        data: alarma,
        headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
        }
      })
}
