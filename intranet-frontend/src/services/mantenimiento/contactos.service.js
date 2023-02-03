import { AXIOS } from '@/plugins/axios'

export const contactosService = {
  retrieveContacts,
  addContact,
  deleteContact,
  updateContact
}

// executes the request to get all contacts
function retrieveContacts (userTextFilter,pageOptions) {
  return AXIOS({
    method: 'get',
    url: '/api/contactos',
    params: {
      page:pageOptions.page,
      size:pageOptions.itemsPerPage,
      sort:pageOptions.sorting,
      userTextFilter:userTextFilter,
    },
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to add a new Contact
function addContact (contact) {
  return AXIOS({
    method: 'post',
    url: '/api/contactos',
    data: JSON.stringify({
      idContacto: contact.idContacto,
      nombre: contact.nombre,
      primerApellido: contact.primerApellido,
      segundoApellido: contact.segundoApellido,
      email: contact.email,
      cargo: contact.cargo,
      departamento: contact.departamento,
      idCliente: contact.cliente.idCliente,
      idPais: contact.pais.idPais,
      direccion: contact.direccion,
      codigoPostal: contact.codigoPostal,
      localidad: contact.localidad,
      provincia: contact.provincia,
      telefono1: contact.telefono1,
      telefono2: contact.telefono2,
      fechaAlta: contact.fechaAlta,
      idCiaUsuarioAlta: contact.idCiaUsuarioAlta,
      fechaModi: contact.fechaModi,
      idCiaUsuarioModi: contact.idCiaUsuarioModi
    }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to delete an existing Contact
function deleteContact (idContacto,idCliente) {
  return AXIOS({
    method: 'delete',
    url: '/api/contactos/',
    params: { idContacto: idContacto, idCliente:idCliente},
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      Authorization: sessionStorage.getItem('token')
    }
  })
}

// executes the request to update an existing position
function updateContact (contact) {
  return AXIOS({
    method: 'put',
    url: '/api/contactos',
    data: JSON.stringify({
      idContacto: contact.idContacto,
      nombre: contact.nombre,
      primerApellido: contact.primerApellido,
      segundoApellido: contact.segundoApellido,
      email: contact.email,
      cargo: contact.cargo,
      departamento: contact.departamento,
      idCliente: contact.cliente.idCliente,
      idPais: contact.pais.idPais,
      direccion: contact.direccion,
      codigoPostal: contact.codigoPostal,
      localidad: contact.localidad,
      provincia: contact.provincia,
      telefono1: contact.telefono1,
      telefono2: contact.telefono2,
      fechaAlta: contact.fechaAlta,
      idCiaUsuarioAlta: contact.idCiaUsuarioAlta,
      fechaModi: contact.fechaModi,
      idCiaUsuarioModi: contact.idCiaUsuarioModi
    }),
    headers: {
      'Content-Type': 'application/json',
      Authorization: sessionStorage.getItem('token')
    }
  })
}
