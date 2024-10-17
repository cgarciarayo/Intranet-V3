import axios from 'axios';
import store from '@/store';
import { EventBus } from '../eventBus';
import { CLEAR_TOKEN, CLEAR_USER } from '@/store/actions/auth';
import router from '@/router';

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

    if (error.response.status === 401) {
        const token = localStorage.getItem('token');
        const user = localStorage.getItem('user');

        if (token && user) {
            // Emitir el evento para abrir el diálogo de sesión caducada
            store.dispatch(CLEAR_TOKEN);
            store.dispatch(CLEAR_USER);
            EventBus.$emit('sessionExpired');
        }

        return null;
    } else if (error.response.status === 403) {
        await router.push('/error/403');
    }

    return Promise.reject(error);
});
