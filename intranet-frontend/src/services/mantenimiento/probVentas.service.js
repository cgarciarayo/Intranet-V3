import { AXIOS } from '@/plugins/axios'

export const probVentasService = {
    retrieveProbVentas,
    addProbVentas,
    deleteProbVentas,
    updateProbVentas
}

// executes the request to get all probabilidadVentas
function retrieveProbVentas (filterActive) {
    return AXIOS({
        method: 'get',
        url: '/api/probabilidadVentas',
        params: { filterActive: filterActive },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new probabilidadVenta
function addProbVentas (probabilidadVenta) {
    return AXIOS({
        method: 'post',
        url: '/api/probabilidadVentas',
        data: JSON.stringify({ probabilidad: probabilidadVenta.probabilidad }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new probabilidadVenta
function deleteProbVentas (id) {
    return AXIOS({
        method: 'delete',
        url: '/api/probabilidadVentas/' + id,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to update a probabilidadVenta
function updateProbVentas (probabilidadVenta) {
    return AXIOS({
        method: 'put',
        url: '/api/probabilidadVentas',
        data: JSON.stringify({ idProbabilidadVentas: probabilidadVenta.idProbabilidadVentas, probabilidad: probabilidadVenta.probabilidad, idCiaUsuarioAlta: probabilidadVenta.idCiaUsuarioAlta, fechaAlta: probabilidadVenta.fechaAlta}),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
