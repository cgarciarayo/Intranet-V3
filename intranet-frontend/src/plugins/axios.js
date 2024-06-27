import {AUTH_LOGOUT, REFRESH_TOKEN} from '@/store/actions/auth'
import axios from 'axios'
import store from '@/store'

export const AXIOS = axios.create({
    baseURL: 'http://localhost:8080',
    headers: {
        'Content-Type': 'application/json'
    }
});

AXIOS.interceptors.request.use((config) => {
    // if access token exists
    if (store.getters.token) {
        // add it to the header
        // eslint-disable-next-line
        config.headers['x-auth-token'] = store.getters.token
    }
    return config
}, (error) => {
    error.headers['errorKey'] = error.data.errorKey
    error.headers['httpStatus'] = error.data.httpStatus
    error.headers['message'] = error.data.message
    return Promise.reject(error)
});

AXIOS.interceptors.response.use((response) => {
    // Si se proporciona un nuevo token, actualizar el token en Vuex
    if (response.headers['x-auth-token-renewed']) {
        store.commit(REFRESH_TOKEN, response.headers['x-auth-token-renewed']);
    }
    return response;
}, (error) => {
    if (!error.response) {
        console.error('Error: ', error.message);
        return Promise.reject(error);
    }
    console.error('Error Status: ', error.response.status);

    // Si el error es de autenticación y no es una solicitud de autenticación, cerrar sesión
    if (!error.config.url.includes('auth') && (error.response.status === 401 || error.response.status === 403)) {
        store.dispatch(AUTH_LOGOUT, true);
    }

    return Promise.reject(error);
});


/*AXIOS.interceptors.response.use((response) => {
        // if a new token is given
        if (response.headers['x-auth-token-renewed']) {
            // update the token
            store.commit(REFRESH_TOKEN, response.headers['x-auth-token-renewed'])
        }

        // return the response
        return response
    },
    async (error) => {


        //Se ha introducido los datos de la excepción en el header porque en el front de la intranet se cogen del front
        // y tras el cambio de estructura al mandar las expce
        error.response.headers.errorKey = error.response.data.errorKey
        error.response.headers.httpStatus = error.response.data.httpStatus
        error.response.headers.message = error.response.data.message

        // if the error hasn't defined the response
        if (!error.response) {
            // trace the message and reject it
            console.error('Something went wrong. Message: ', error.message)
            return Promise.reject(error)
        }
        // otherwise, trace the status of the response, and process the error
        console.error('Something went wrong. Status: ', error.response.status)
        // if the url path doesn't include auth and the error is a 401 (unauthorized), redirect to the login
        if (!error.config.url.includes('auth') && (error.response.status === 401 || error.response.status === 403 )) {
            // execute the logout, marking it as expired
            store.dispatch(AUTH_LOGOUT, true)
        } else {
            // for other errors, reject the response
            return Promise.reject(error)
        }
    })*/
