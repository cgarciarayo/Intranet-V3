import { AXIOS } from '@/plugins/axios'
export const gestionTarjetasService = {
    retrieveCards,
    createExternalCard
}

// executes the request to get all contacts
function retrieveCards () {
    return AXIOS({
        method: 'get',
        url: '/api/gestionTarjetas/tarjetas',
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

