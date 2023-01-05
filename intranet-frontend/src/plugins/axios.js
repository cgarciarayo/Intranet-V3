import { AUTH_LOGOUT, REFRESH_TOKEN } from '@/store/actions/auth'
import axios from 'axios'
import store from '@/store'

export const AXIOS = axios.create({})

AXIOS.interceptors.request.use((config) => {
  // if access token exists
  if (store.getters.token) {
    // add it to the header
    // eslint-disable-next-line
    config.headers['Authorization'] = store.getters.token
  }
  return config
}, (error) => {
  console.log("Este es el error!:",error)
  error.headers['errorKey'] = error.data.errorKey
  error.headers['httpStatus'] = error.data.httpStatus
  error.headers['message'] = error.data.message
  return Promise.reject(error)
})

AXIOS.interceptors.response.use((response) => {
  // if a new token is given
  // eslint-disable-next-line
  if (response.headers['Authorization']) {
    // update the token
    // eslint-disable-next-line
    store.commit(REFRESH_TOKEN, response.headers['Authorization'])
    state.sessionStorage.setItem('refreshToken', response.headers['refresh-token'])
  }
      console.log("ha entrado aqui 2")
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
  if (!error.config.url.includes('auth') && error.response.status === 401) {
    // execute the logout, marking it as expired
    //store.commit('activateSesionDialog')
    sessionStorage.setItem('token', store.getters.refreshToken)
    store.dispatch(REFRESH_TOKEN, store.getters.refreshToken).then()
    sessionStorage.removeItem('refreshToken')
  } else if (error.response.status === 403) {
    sessionStorage.removeItem('refreshToken')
    // is status is forbidden, redirect to 403 view    
    store.dispatch(AUTH_LOGOUT, true).then()
    store.commit('activateSesionDialog', true)
    //router.push('/').then()
  } else {
    // for other errors, reject the response
    return Promise.reject(error)
  }
})
