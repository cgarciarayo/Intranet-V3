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

function retrieveEmployeeCards () {
    return AXIOS({
        method: 'get',
        url: '/api/gestionTarjetas/tarjetasEmpleados',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        }
    })
}

function retrieveRaspberryCards () {
    return AXIOS({
        method: 'get',
        url: '/api/gestionTarjetas/tarjetasRaspberrys',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        }
    })
}

function retrieveGestCards () {
    return AXIOS({
        method: 'get',
        url: '/api/gestionTarjetas/tarjetasInvitados',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        }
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
            accesoCPD: false,
            accesoAlmacen: false,
        }),
        headers: {
            'Content-Type': 'application/json',
        }
    })
}

function createTemporaryEmployeeCards(temporaryEmployeeCards) {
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
        }),
        headers: {
            'Content-Type': 'application/json',
        }
    });
}

function updateGuestCard (guestCard) {
    return AXIOS({
        method: 'put',
        url: '/api/tarjetasInvitados',
        data: JSON.stringify(guestCard),
        headers: {
            'Content-Type': 'application/json',
        }
    })
}

function formatToISO(dateString) {
    if (!dateString) return null;
    const date = new Date(dateString);
    return date.toISOString();
}

function updateEmployeeCard(employeeCard) {
    const tipoTarjetaMapping = {
        Permanente: 1,
        Temporal: 0,
    };

    const EmployeeCard = {
        idTarjeta: employeeCard.idTarjeta,
        tarjeta: employeeCard.tarjeta || "",
        idCiaEmpleado: employeeCard.idCiaEmpleado,
        idUsuario: employeeCard.idUsuario,
        tipoTarjeta: tipoTarjetaMapping[employeeCard.tipoTarjeta] ?? employeeCard.tipoTarjeta,
        descripcion: employeeCard.descripcion || "",
        accesoCPD: employeeCard.accesoCPD !== undefined ? employeeCard.accesoCPD : false,
        accesoAlmacen: employeeCard.accesoAlmacen !== undefined ? employeeCard.accesoAlmacen : false,
        procedencia: employeeCard.procedencia || "",
        fechaAltaTarjeta: formatToISO(employeeCard.fechaAltaTarjeta),
        fechaBajaTarjeta: formatToISO(employeeCard.fechaBajaTarjeta),
    };

    return AXIOS({
        method: "put",
        url: "/api/tarjetasEmpleados",
        data: JSON.stringify(EmployeeCard),
        headers: {
            "Content-Type": "application/json",
        },
    });
}

function deleteExternalUserCards (idUsuario) {
    return AXIOS({
        method: 'delete',
        url: '/api/tarjetas/usuarioExterno/' + idUsuario,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        }
    })
}

function deleteEmployeeCards (idCiaEmpleado) {
    return AXIOS({
        method: 'delete',
        url: '/api/tarjetas/empleado/' + idCiaEmpleado,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        }
    })
}
