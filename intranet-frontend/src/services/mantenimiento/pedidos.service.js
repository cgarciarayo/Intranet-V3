import { AXIOS } from '@/plugins/axios'

export const pedidosService = {
    deleteOrder,
    createOrder,
    uploadOrder,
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
function createOrder (pedido) {
    return AXIOS({
        method: 'post',
        url: '/api/pedido/crearPedido',
        data: pedido,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function uploadOrder (file) {
  let formData = new FormData();
  formData = new FormData();
  formData.append("file", file);

  return AXIOS({
      method: 'post',
      url: '/api/pedido/altaPedido',
      data: formData,
      //params: {file: formData},
      headers: {
          "Content-Type": "multipart/form-data",
          Authorization: sessionStorage.getItem('token')
      }
  })
}
function downloadOrder (urlFichero) {
  return AXIOS({
      method: 'get',
      url: '/api/pedido/descargarPedido',
      params: {urlFichero: urlFichero},
      responseType: 'blob',
      headers: {
        'Content-Type': 'application/json',
         Authorization: sessionStorage.getItem('token')
      }
  })
}
function updateOrder (order) {
    return AXIOS({
        method: 'put',
        url: '/api/pedido/editarPedido',
        data: order,
        headers: {
            'Content-Type': 'application/json',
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