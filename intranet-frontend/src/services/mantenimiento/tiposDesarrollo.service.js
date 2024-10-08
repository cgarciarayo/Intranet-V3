import { AXIOS } from '@/plugins/axios';

export const tipoDesarrolloService = {
    getAllTiposDesarrollo,
    createTipoDesarrollo,
    updateTipoDesarrollo,
    dischargeTipoDesarrollo,
    activateTipoDesarrollo
};

/**
 * Obtiene todos los Tipos de Desarrollo, filtrando por activos si se indica.
 * @param {Boolean} filterActive - Si es verdadero, filtra solo los activos.
 * @returns {Promise} - Promesa con la respuesta de la API.
 */
function getAllTiposDesarrollo(filterActive) {
    return AXIOS.get('/api/tipoDesarrollo', {
        params: { filtroActivos: filterActive }
    });
}

/**
 * Crea un nuevo Tipo de Desarrollo.
 * @param {Object} tipoDesarrollo - Objeto con los datos del Tipo de Desarrollo.
 * @returns {Promise} - Promesa con la respuesta de la API.
 */
function createTipoDesarrollo(tipoDesarrollo) {
    return AXIOS({
        method: 'post',
        url: '/api/tipoDesarrollo',
        data: JSON.stringify(tipoDesarrollo),
        headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
        }
    });
}

/**
 * Actualiza un Tipo de Desarrollo existente.
 * @param {Object} tipoDesarrollo - Objeto con los datos actualizados del Tipo de Desarrollo.
 * @returns {Promise} - Promesa con la respuesta de la API.
 */
function updateTipoDesarrollo(tipoDesarrollo) {
    return AXIOS({
        method: 'put',
        url: '/api/tipoDesarrollo',
        data: JSON.stringify(tipoDesarrollo),
        headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
        }
    });
}

/**
 * Da de baja (desactiva) un Tipo de Desarrollo.
 * @param {Integer} idTipoDesarrollo - ID del Tipo de Desarrollo a desactivar.
 * @returns {Promise} - Promesa con la respuesta de la API.
 */
function dischargeTipoDesarrollo(idTipoDesarrollo) {
    return AXIOS({
        method: 'put',
        url: `/api/tipoDesarrollo/${idTipoDesarrollo}`,
        headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
        }
    });
}

/**
 * Activa un Tipo de Desarrollo previamente desactivado.
 * @param {Object} tipoDesarrollo - Objeto con los datos del Tipo de Desarrollo a activar.
 * @returns {Promise} - Promesa con la respuesta de la API.
 */
function activateTipoDesarrollo(tipoDesarrollo) {
    return AXIOS({
        method: 'put',
        url: '/api/tipoDesarrollo/activar',
        data: JSON.stringify(tipoDesarrollo),
        headers: {
          'Content-Type': 'application/json',
          Authorization: sessionStorage.getItem('token')
        }
    });
}