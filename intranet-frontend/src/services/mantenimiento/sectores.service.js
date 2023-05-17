import { AXIOS } from '@/plugins/axios'

export const sectoresService = {
  retrieveSectors,
  addSector,
  deleteSector,
  activateSector,
  updateSector
}

// executes the request to get all sectors
function retrieveSectors (filterActive) {
  return AXIOS({
    method: 'get',
    url: '/api/sectores',
    params: { filterActive: filterActive },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new Sector
function addSector (sector) {
  console.log(sector.nombre)
  return AXIOS({
    method: 'post',
    url: '/api/sectores',
    data: JSON.stringify({ nombre: sector.nombre }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new Sector
function deleteSector (idSector) {
  console.log(idSector)
  return AXIOS({
    method: 'put',
    url: '/api/sectores/' + idSector,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
function activateSector (sector) {

  return AXIOS({
    method: 'put',
    url: '/api/activarSectores',
    data: sector,
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
// executes the request to update a Sector
function updateSector (sector) {
  return AXIOS({
    method: 'put',
    url: '/api/sectores',
    data: JSON.stringify(sector), // JSON.stringify({ id: sector.id, descripcionSubsector: sector.descripcionSubsector, usuarioAlta: sector.usuarioAlta }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
