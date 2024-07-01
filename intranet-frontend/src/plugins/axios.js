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
        console.error('Error: ', error.message);
        return Promise.reject(error);
    }
    if (error.response.status === 401 || error.response.status === 403) {
        store.dispatch('AUTH_LOGOUT');
        router.push('/');
    }
    return Promise.reject(error);
});



/*AXIOS.interceptors.response.use((response) => {
    console.log(response);
    if (response.headers['x-auth-token-renewed']) {
        store.commit(REFRESH_TOKEN, response.headers['x-auth-token-renewed']);

    }
    console.log(response);
    return response;
}, (error) => {
    if (!error.response) {
        console.error('Error: ', error.message);
        return Promise.reject(error);
    }
    console.error('Error Status: ', error.response.status);
    if (!error.config.url.includes('auth') && (error.response.status === 401 || error.response.status === 403)) {
        store.dispatch(AUTH_LOGOUT, true);
        router.push('/');
    }
    return Promise.reject(error);
});*/