import {
    AUTH_ERROR,
    AUTH_LOGOUT,
    AUTH_REQUEST,
    AUTH_SUCCESS,
    CLEAR_ERRORS,
    CLEAR_TOKEN,
    CLEAR_USER,
    REFRESH_TOKEN,
    SET_ERROR
} from '@/store/actions/auth'
import {authService} from '@/services/auth.service'
import router from '@/router'
import {empleadosService} from "@/services/mantenimiento/empleados.service";


/**
 * States for auth
 */
const state = {
    token: sessionStorage.getItem('token'),
    refreshToken: sessionStorage.getItem('refreshToken'),
    username: sessionStorage.getItem('username'),
    loginError: null,
    user: sessionStorage.getItem('user'),
    expiredSessionDialog: false,
    idAdmin : false,
    justLoggedIn: false
}

/**
 * Getters for auth
 */
const getters = {
    token: state => state.token,
    refreshToken: state => state.refreshToken,
    username: state => state.username,
    user: state => state.user,
    getLoginError: state => state.loginError,
    expiredSessionDialog: state => state.expiredSessionDialog,
}


/**
 * Actions for auth
 */
const actions = {
    /**
     * Executes the login of an user
     */
    [AUTH_REQUEST]({commit, state, dispatch}, data) {
        return new Promise((resolve, reject) => {
            commit(AUTH_ERROR, null)
            authService.authenticate(data.username, data.password)
                .then(response => {
                    sessionStorage.setItem('token', response.data.token)
                    // sessionStorage.setItem('refreshToken', response.headers.refreshtoken)
                    // commit the success auth
                    commit(AUTH_SUCCESS, response.data)
                    empleadosService.getUserLoggedIn().then((user) => {
                        sessionStorage.setItem('user', JSON.stringify(user.data))
                        // commit the success auth
                        commit(AUTH_SUCCESS, response.data)
                        resolve(response)
                        // and move to the home view

                        if(sessionStorage.getItem('urlDestination') !== '/intranet/inicio' &&
                            sessionStorage.getItem('urlDestination') !== 'undefined'){
                            router.push(sessionStorage.getItem('urlDestination')).then()
                        }
                        else{
                            router.push('/intranet/inicio').then()
                        }
                    })
                    commit('setJustLoggedIn', true);
                })
                .catch(error => {
                    commit(AUTH_ERROR, error.response.data.error)
                    sessionStorage.removeItem('token')
                    reject(error)
                })
        })
    },

    /**
     * Executes the logout action
     */
    [AUTH_LOGOUT]({dispatch, commit, getters}, expired) {
        if(!state.justLoggedIn){
            commit('activateSesionDialog', expired)
        }
        dispatch(CLEAR_TOKEN)
        dispatch(CLEAR_USER)
        commit('setJustLoggedIn', false);
        //router.push({name: 'Login', params: {expired: expired}}).then()
        // invoke the user service to execute the logout
        /*    authService.logout()
              .then(() => {
                // clear the tokens
                dispatch(CLEAR_TOKEN)
                // Clear user
                dispatch(CLEAR_USER)
                // and move to the login view, marking the expired or not (the double !! is to force to be a boolean)
                router.push({ name: 'login', params: { expired: expired } }).then()
              })
              .catch(error => {
                console.error('An error occurs during logout', error)
              })*/
    },

    /**
     * Removes the access token
     */
    [CLEAR_TOKEN]({commit}) {
        // remove the item from the sessionStorage
        sessionStorage.removeItem('token')
        //sessionStorage.removeItem('refreshToken')
    },

    /**
     * Removes user
     */
    [CLEAR_USER]({commit}) {
        // remove the item from the sessionStorage
        sessionStorage.removeItem('user')
    },

    /**
     * Cleans the login errors
     */
    [CLEAR_ERRORS]({commit}) {
        commit(AUTH_ERROR, null)
    },

    // Set login error

    [SET_ERROR]({commit}, data) {
        commit(AUTH_ERROR, data)
    },
}

const mutations = {
    // updates the loginError state
    [AUTH_ERROR]: (state, errorType) => {
        state.loginError = errorType
    },
    // updates the token state
    [AUTH_SUCCESS]: (state, data) => {
        state.token = sessionStorage.getItem('token')
        state.username = data.username
        state.user = sessionStorage.getItem('user')
    },
    // refreshes the token with a new one
    [REFRESH_TOKEN]: (state, token) => {
        // update the token stored in the state
        state.token = token
        sessionStorage.setItem('token', token)
    },
    //updates the expiredSessionDialog
    activateSesionDialog(state, value){
        state.expiredSessionDialog = value
    },
    setJustLoggedIn(state, value) {
        state.justLoggedIn = value;
    }
}

export default {
    state,
    getters,
    actions,
    mutations
}
