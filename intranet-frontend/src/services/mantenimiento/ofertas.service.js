import { AXIOS } from '@/plugins/axios'

export const ofertasService = {
    deleteOffers,
    createOffers,
    updateOffer,
    emptyOffer
}

function deleteOffers (idOffer) {
    return AXIOS({
        method: 'put',
        url: '/api/ofertas/bajaOferta',
        data: idOffer,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function createOffers (offers) {
    return AXIOS({
        method: 'post',
        url: '/api/ofertas/crearOferta',
        data: offers,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function updateOffer (offer) {
    return AXIOS({
        method: 'put',
        url: '/api/ofertas/editarOferta',
        data: offer,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function emptyOffer () {
    return AXIOS({
        method: 'get',
        url: '/api/ofertas/getOfertaVacia',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}