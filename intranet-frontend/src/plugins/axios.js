import axios from 'axios';
import store from '@/store';
import { EventBus } from '../eventBus';

export const AXIOS = axios.create();

AXIOS.interceptors.request.use((config) => {
    if (store.getters.token) {
        config.headers['x-auth-token'] = store.getters.token;
    }
    return config;
}, (error) => {
    return Promise.reject(error);
});

AXIOS.interceptors.response.use((response) => {
    return response;
}, async (error) => {
    if (!error.response) {
        return Promise.reject(error);
    }
    if ((error.response.status === 401 || error.response.status === 403) && !store.state.isLoggingOut) {
            store.commit('SET_LOGGING_OUT', true); // Establecer el estado de "cerrando sesión"
            // Emitir el evento para abrir el diálogo de sesión caducada
            EventBus.$emit('sessionExpired');
            await store.dispatch('AUTH_LOGOUT');
    }
    return Promise.reject(error);
});