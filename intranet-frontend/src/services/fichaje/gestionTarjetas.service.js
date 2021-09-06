import { AXIOS } from '@/plugins/axios'
export const gestionTarjetasService = {
    retrieveEmployeeCards,
    retrieveGestCards,
    createExternalCard,
    deleteExternalCard
}

// executes the request to get all contacts
function retrieveEmployeeCards () {
    return AXIOS({
        method: 'get',
        url: '/api/gestionTarjetas/tarjetasEmpleados',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function retrieveGestCards () {
    return AXIOS({
        method: 'get',
        url: '/api/gestionTarjetas/tarjetasInvitados',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function createExternalCard (externalCard) {
    return AXIOS({
        method: 'post',
        url: '/api/tarjetas',
        data: JSON.stringify({
            idUsuario: externalCard.idUsuario,
            descripcion: externalCard.descripcion,
            tarjeta: externalCard.tarjeta,
            tipo: externalCard.tipo,
            procedencia: externalCard.procedencia,
            fechaAlta: externalCard.fechaAlta,
            fechaBaja: externalCard.fechaBaja,
        }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to remove an external card
function deleteExternalCard (idUsuario) {
    return AXIOS({
        method: 'delete',
        url: '/api/tarjetas/' + idUsuario,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

