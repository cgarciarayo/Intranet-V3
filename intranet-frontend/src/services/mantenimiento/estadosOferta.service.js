import { AXIOS } from '@/plugins/axios'

export const estadosOfertaService = {
    getAllEstadosOferta,
    getAllEstadosOfertaAlta,
    createEstadoOferta,
    dischargeEstadoOferta,
    updateEstadoOferta,
    getEstadoOfertaByName,
    activateEstadoOferta
}

function getAllEstadosOferta(filtroActivos) {
    return AXIOS({
        method: 'get',
        url: '/api/estadoOferta',
        params: { filtroActivos: filtroActivos },
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getAllEstadosOfertaAlta() {
    return AXIOS({
        method: 'get',
        url: '/api/estadoOfertaAlta',
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function createEstadoOferta(estadoOferta) {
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

function activateEstadoOferta(estadoOferta) {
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

function dischargeEstadoOferta(idEstadoOferta) {
    return AXIOS({
        method: 'put',
        url: '/api/estadoOferta/baja/' + idEstadoOferta,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function updateEstadoOferta(estadoOferta) {
    return AXIOS({
        method: 'put',
        url: `/api/estadoOferta/${estadoOferta.idEstadoOferta}`,
        data: JSON.stringify(estadoOferta),
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    });
}

function getEstadoOfertaByName(nombreOferta) {
    return AXIOS({
        method: 'get',
        url: '/api/estadoOferta/nombre',
        params: { nombreOferta: nombreOferta },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    });
}