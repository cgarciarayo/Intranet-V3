import { AXIOS } from '@/plugins/axios'

export const comunicacionService = {
  getDocuments,
  newDocument,
  updateDocument,
  deleteDocument,
  getVideos,
  newVideo,
  updateVideo,
  deleteVideo,
  getUrlByNameAndIdOficina,
  getTiposVideo,
  getTodayNotification,
  getNotificationsActive,
}

/* Executes the request to get all documents updloadeds
 in the cummunication modul */
function getDocuments (originView,userLogged) {
  return AXIOS({
    method: 'get',
    url: '/api/communication/documents',
    params: { 
      vistaOrigen: originView,
      userLogged: userLogged
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function newDocument (document) {
  return AXIOS({
    method: 'post',
    url: '/api/communication/documents/new',
    data: JSON.stringify({ nombre: document.nombre, idOficina: document.idOficina,
      fechaPublicacion: document.fechaPublicacion, url: document.url }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function updateDocument (document) {
  return AXIOS({
    method: 'post',
    url: '/api/communication/documents/update',
    data: JSON.stringify({ idDocumento: document.idDocumento, nombre: document.nombre, idOficina: document.idOficina,
      fechaPublicacion: document.fechaPublicacion, url: document.url }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function deleteDocument (idDocumento) {
  return AXIOS({
    method: 'delete',
    url: '/api/communication/documents/delete',
    params: { idDocumento: idDocumento },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getUrlByNameAndIdOficina (idOficina, tipoDocumento) {
  return AXIOS({
    method: 'get',
    url: '/api/communication/documents/getUrl',
    params: { idOficina: idOficina, tipoDocumento: tipoDocumento },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
/* Executes the request to get last announcement of
 Human Resources and Systems Department from Future Comunica */
function getVideos (originView, idTipoVideo) {
  return AXIOS({
    method: 'get',
    url: '/api/communication/videos',
    params: { vistaOrigen: originView, idTipoVideo: idTipoVideo },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function newVideo (video) {
  return AXIOS({
    method: 'post',
    url: '/api/communication/videos/new',
    data: JSON.stringify({ nombre: video.nombre, descripcion: video.descripcion,
      fechaPublicacion: video.fechaPublicacion, url: video.url, idTipoVideo: video.idTipoVideo }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function updateVideo (video) {
  return AXIOS({
    method: 'post',
    url: '/api/communication/videos/update',
    data: JSON.stringify({ idVideo: video.idVideo, nombre: video.nombre, descripcion: video.descripcion,
      fechaPublicacion: video.fechaPublicacion, url: video.url, idTipoVideo: video.idTipoVideo }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function deleteVideo (idVideo) {
  return AXIOS({
    method: 'delete',
    url: '/api/communication/videos/delete',
    params: { idVideo: idVideo },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getTiposVideo() {
  return AXIOS({
    method: 'get',
    url: '/api/communication/videos/tiposVideo',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

function getNotificationsActive() {
  return AXIOS({
    method: 'get',
    url: '/api/communication/banner/mensajesActivos',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}


function getTodayNotification() {
  return AXIOS({
    method: 'get',
    url: '/api/communication/banner/todayBanner',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}