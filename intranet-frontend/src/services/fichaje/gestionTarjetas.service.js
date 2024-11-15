import { AXIOS } from '@/plugins/axios'
export const gestionTarjetasService = {
    retrieveEmployeeCards,
    retrieveGestCards,
    createGuestCards,
    deleteExternalUserCards,
    deleteEmployeeCards,
    createTemporaryEmployeeCards,
    updateGuestCard,
    updateEmployeeCard,
    retrieveRaspberryCards
}

// executes the request to get all employee cards
function retrieveEmployeeCards () {
    return AXIOS({
        method: 'get',
        url: '/api/gestionTarjetas/tarjetasEmpleados'
    })
}

// executes the request to get all raspberry cards
function retrieveRaspberryCards () {
    return AXIOS({
        method: 'get',
        url: '/api/gestionTarjetas/tarjetasRaspberrys'
    })
}

function retrieveGestCards () {
    return AXIOS({
        method: 'get',
        url: '/api/gestionTarjetas/tarjetasInvitados'
    })
}

function createGuestCards (guestCard) {
    return AXIOS({
        method: 'post',
        url: '/api/tarjetasInvitados',
        data: JSON.stringify({
            idCiaEmpleado: guestCard.idCiaEmpleado,
            idUsuario: guestCard.idUsuario,
            descripcion: guestCard.descripcion,
            tarjeta: guestCard.tarjeta,
            tipoTarjeta: guestCard.tipoTarjeta,
            procedencia: guestCard.procedencia,
            fechaAltaTarjeta: guestCard.fechaAltaTarjeta,
            fechaBajaTarjeta: guestCard.fechaBajaTarjeta,
        })
    })
}
function createTemporaryEmployeeCards (temporaryEmployeeCards) {
    return AXIOS({
        method: 'post',
        url: '/api/tarjetasTemporalesEmpleados',
        data: JSON.stringify({
            idCiaEmpleado: temporaryEmployeeCards.idCiaEmpleado,
            idUsuario: temporaryEmployeeCards.idUsuario,
            descripcion: temporaryEmployeeCards.descripcion,
            tarjeta: temporaryEmployeeCards.tarjeta,
            tipoTarjeta: temporaryEmployeeCards.tipoTarjeta,
            procedencia: temporaryEmployeeCards.procedencia,
            accesoCPD: temporaryEmployeeCards.accesoCPD,
            accesoAlmacen: temporaryEmployeeCards.accesoAlmacen,
            fechaAltaTarjeta: temporaryEmployeeCards.fechaAltaTarjeta,
            fechaBajaTarjeta: temporaryEmployeeCards.fechaBajaTarjeta,
        })
    })
}

function updateGuestCard (guestCard) {
    return AXIOS({
        method: 'put',
        url: '/api/tarjetasInvitados',
        data: JSON.stringify(guestCard)
    })
}

function updateEmployeeCard (employeeCard) {
    return AXIOS({
        method: 'put',
        url: '/api/tarjetasEmpleados',
        data: JSON.stringify(employeeCard)
    })
}
// executes the request to remove an external card
function deleteExternalUserCards (idUsuario) {
    return AXIOS({
        method: 'delete',
        url: '/api/tarjetas/usuarioExterno/' + idUsuario
    })
}

// executes the request to remove an employee card
function deleteEmployeeCards (idCiaEmpleado) {
    return AXIOS({
        method: 'delete',
        url: '/api/tarjetas/empleado/' + idCiaEmpleado
    })
}

