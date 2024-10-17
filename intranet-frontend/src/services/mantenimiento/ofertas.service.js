import { AXIOS } from '@/plugins/axios'

export const ofertasService = {
    deleteOffers,
    createOffers,
    updateOffer,
    emptyOffer,
    downloadOffer,
    activateOffer
}

function deleteOffers (idOferta) {
    return AXIOS({
        method: 'put',
        url: '/api/ofertas/bajaOferta',
        params: { idOferta: idOferta },
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

// executes the request to activate an existing offer
function activateOffer (idOferta) {

    return AXIOS({
      method: 'put',
      url: '/api/ofertas/activarOferta',
      params: { idOferta: idOferta },
      headers: {
        'Content-Type': 'application/json',
        Authorization: sessionStorage.getItem('token')
      }
    })
  }
function createOffers (offerDTO,file) {
    let formData = new FormData()
    formData.append('ofertaDTO', JSON.stringify(offerDTO))
    formData.append('file', file)
    return AXIOS({
        method: 'post',
        url: '/api/ofertas/crearOferta',
        data: formData,
        headers: {
            'Content-Type': 'application/json',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
function updateOffer (offerDTO,file) {
    let formData = new FormData()
    formData.append('ofertaDTO', JSON.stringify(offerDTO))
    formData.append('file', file)
    return AXIOS({
        method: 'put',
        url: '/api/ofertas/editarOferta',
        data: formData,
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


function downloadOffer (idOferta) {

  return AXIOS({
      method: 'get',
      url: '/api/ofertas/descargarOferta',
      params: {idOferta: idOferta},
      responseType: 'blob',
      headers: {
        'Content-Type': 'application/json',
         Authorization: sessionStorage.getItem('token')
      }
  })
}
