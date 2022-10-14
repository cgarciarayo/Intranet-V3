import { AXIOS } from '@/plugins/axios'

export const ofertasService = {
    deleteOffers,
    createOffers,
    updateOffer,
    emptyOffer,
    uploadOffer,
    downloadOffer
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

function uploadOffer (file) {
  let formData = new FormData();
  formData = new FormData();
  formData.append("file", file);

  return AXIOS({
      method: 'post',
      url: '/api/ofertas/altaOferta',
      data: formData,
      //params: {file: formData},
      headers: {
          "Content-Type": "multipart/form-data",
          Authorization: sessionStorage.getItem('token')
      }
  })
}

function downloadOffer (urlFichero) {
  return AXIOS({
      method: 'get',
      url: '/api/ofertas/descargarOferta',
      params: {urlFichero: urlFichero},
      responseType: 'blob',
      headers: {
        'Content-Type': 'application/json',
         Authorization: sessionStorage.getItem('token')
      }
  })
}