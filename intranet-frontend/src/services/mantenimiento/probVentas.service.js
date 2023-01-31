import { AXIOS } from '@/plugins/axios'

export const probVentasService = {
    retrieveProbVentas,
    addProbVentas,
    deleteProbVentas,
    activateProbVentas,
    updateProbVentas
}

// executes the request to get all probabilidadesVenta
function retrieveProbVentas (filterActive) {
    return AXIOS({
        method: 'get',
        url: '/api/probabilidadesVenta',
        params: { filterActive: filterActive },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new probabilidadesVenta
function addProbVentas (probabilidadesVenta) {
    return AXIOS({
        method: 'post',
        url: '/api/probabilidadesVenta',
        data: JSON.stringify({ probabilidad: probabilidadesVenta.probabilidad }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new probabilidadesVenta
function deleteProbVentas (id) {
    return AXIOS({
        method: 'delete',
        url: '/api/probabilidadesVenta/' + id,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function activateProbVentas (probabilidadesVenta) {
  return AXIOS({
    method: 'put',
    url: '/api/activarProbabilidadesVenta',
    data: probabilidadesVenta,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
// executes the request to update a probabilidadesVenta
function updateProbVentas (probabilidadesVenta) {
    return AXIOS({
        method: 'put',
        url: '/api/probabilidadesVenta',
        data: JSON.stringify({ idProbabilidadesVenta: probabilidadesVenta.idProbabilidadesVenta, probabilidad: probabilidadesVenta.probabilidad, idCiaUsuarioAlta: probabilidadesVenta.idCiaUsuarioAlta, fechaAlta: probabilidadesVenta.fechaAlta}),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
