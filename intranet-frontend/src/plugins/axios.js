import axios from 'axios';
import store from '@/store';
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
}, (error) => {
    if (!error.response) {
        return Promise.reject(error);
    }
    if (error.response.status === 401 || error.response.status === 403) {
        store.dispatch('AUTH_LOGOUT');
        router.push('/');
    }
    return Promise.reject(error);
});