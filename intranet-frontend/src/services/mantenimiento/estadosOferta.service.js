import { AXIOS } from '@/plugins/axios'

export const estadosOfertaService = {
    getAllEstadosOferta,
    createEstadoOferta,
    dischargeEstadoOferta,
    updateEstadoOferta,
    getEstadoOfertaByName,
    activateEstadoOferta
}

// executes the request to get all items
function getAllEstadosOferta (filtroActivos) {
    return AXIOS({
        method: 'get',
        url: '/api/estadoOferta',
        params: { filtroActivos: filtroActivos },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to add a new item
function createEstadoOferta (estadoOferta) {
    return AXIOS({
        method: 'post',
        url: '/api/estadoOferta',
        data: JSON.stringify({ nombre: estadoOferta.nombre }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function activateEstadoOferta (estadoOferta) {

    return AXIOS({
      method: 'put',
      url: '/api/activarEstadoOferta',
      data: estadoOferta,
      headers: {
        'Content-Type': 'application/json',
        Authorization: sessionStorage.getItem('token')
      }
    })
  }
// executes the request to delete an item
function dischargeEstadoOferta (idEstadoOferta) {
    return AXIOS({
        method: 'delete',
        url: '/api/estadoOferta/' + idEstadoOferta,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to update an item
function updateEstadoOferta (estadoOferta) {
    return AXIOS({
        method: 'put',
        url: '/api/estadoOferta',
        data: JSON.stringify({ idEstadoOferta: estadoOferta.idEstadoOferta, nombre: estadoOferta.nombre }),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function getEstadoOfertaByName (nombreOferta) {
    return AXIOS({
        method: 'get',
        url: '/api/estadoOferta/nombre',
        params:{nombreOferta : nombreOferta},
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

