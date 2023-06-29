import { AXIOS } from '@/plugins/axios'

export const pedidosService = {
    deleteOrder,
    createOrder,
    updateOrder,
    downloadOrder,
    emptyOrder,
    activateOrder
}

function deleteOrder (idPedido) {
    return AXIOS({
        method: 'put',
        url: '/api/pedido/bajaPedido',
        params: {idPedido: idPedido},
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
// executes the request to activate an existing order
function activateOrder (idPedido) {

    return AXIOS({
      method: 'put',
      url: '/api/pedido/activarPedido',
      params: {idPedido: idPedido},
      headers: {
        'Content-Type': 'application/json',
        Authorization: sessionStorage.getItem('token')
      }
    })
  }
function createOrder (pedidoDTO, file) {
    let formData = new FormData()
    formData.append('pedidoDTO', JSON.stringify(pedidoDTO))
    formData.append('file', file)

    return AXIOS({
        method: 'post',
        url: '/api/pedido/crearPedido',
        data: formData,
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function downloadOrder (idPedido) {
  return AXIOS({
      method: 'get',
      url: '/api/pedido/descargarPedido',
      params: {idPedido: idPedido},
      responseType: 'blob',
      headers: {
        'Content-Type': 'application/json',
         Authorization: sessionStorage.getItem('token')
      }
  })
}
function updateOrder (pedidoDTO, file) {
    let formData = new FormData()
    formData.append('pedidoDTO', JSON.stringify(pedidoDTO))
    formData.append('file', file)
    return AXIOS({
        method: 'put',
        url: '/api/pedido/editarPedido',
        data: formData,
        headers: {
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function emptyOrder () {
    return AXIOS({
        method: 'get',
        url: '/api/pedido/getPedidoVacio',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
