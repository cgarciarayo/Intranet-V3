<template>
  <div class="fill-height login-bg" style="overflow: hidden">
    <v-row class="my-10 mx-10">
      <v-img
          :src="require('../assets/logo_fs_sinfondo_blanco.png')" min-width="150px" max-width="180px"
          :aspect-ratio="27/9" class="logoFull">
      </v-img>
    </v-row>
    <v-row align="center" justify="center">
      <v-col cols="12" sm="10" md="10" lg="10" xl="12">
        <div class="justify-lg-start">
          <v-row class="mx-5" align="center" justify="center">
            <v-col class= "my-0 py-0" justify="center" align="center">
              <h2 style="color: white" class="mb-6 title-login">
                {{ $t('login.title') }}
              </h2>
              <p style="color: white" class="mb-8 subtitle-login">
                {{ $t('login.subtitle') }}
              </p>
            </v-col>
          </v-row>
        </div>
        <div class="justify-center">
          <v-form ref="form" v-model="formValid" @submit.prevent="executeLogin()" class="transparent flat p-0 m-0" >
            <v-card class="login-area box mx-5 transparent" flat>
              <v-card-text class="box">
                <!-- login alerts/errors -->
                <div class="mt-10 mb-8">
                    <v-row class="justify-center px-6">
                    <v-alert :value="loginError === 'unauthorized'" color="error" icon="warning" prominent
                            class="transition-swing" transition="scale-transition">
                      <span>{{ $t('lLoginError') }}</span>
                    </v-alert>
                    <v-alert :value="!loginError && expired" color="warning" icon="watch_later" prominent
                            class="transition-swing justify-center" transition="scale-transition">
                      <span>{{ $t('login.expired') }}</span>
                    </v-alert>
                  </v-row>
                </div>  
                <!-- login form -->
                <v-row class="justify-center px-6">
                  <v-text-field
                      autofocus
                      :placeholder="$t('lUser')"
                      v-model="username"
                      :disabled="loading"
                      solo
                      flat
                      :rules="[rules.required]">
                    <v-icon slot="prepend-inner" class="icon" color="white">mdi-account</v-icon>
                  </v-text-field>
                </v-row>
                <v-row class="justify-center px-6">
                  <v-text-field
                      :placeholder="$t('lPassword')"
                      solo
                      flat
                      v-model="password"
                      :disabled="loading"
                      :rules="[rules.required]"
                      :type="showPassword ? 'text' : 'password'"
                      :append-icon="showPassword ? 'mdi-eye' : 'mdi-eye-off'"
                      @click:append="showPassword = !showPassword">
                    <v-icon slot="prepend-inner" class="icon" color="white">mdi-lock</v-icon>
                  </v-text-field>
                </v-row>
              </v-card-text>
              <v-card-actions>
                <!-- default button -->
                <v-row class="justify-center ma-0">
                  <v-col cols="auto">
                    <v-btn class="primary" block dark type="submit" :loading="loading" :disabled="loading" rounded>
                      {{ $t("bLogin") }}
                    </v-btn>
                  </v-col>
                </v-row>
              </v-card-actions>
              <!-- <v-card class="ma-0 pa-0 transparent" flat>
                <v-card-actions class="px-0">
                  <v-row justify="center" class="px-3">
                    <v-col cols="12" sm="5" class="px-3">
                      <div style="color: white">{{$t("login.report")}}</div>
                    </v-col>
                  </v-row>
                </v-card-actions>
              </v-card> -->
            </v-card>
          </v-form>
        </div>
      </v-col>
    </v-row>
  </div>
</template>

<script>
  import { mapGetters } from 'vuex'
  import { AUTH_REQUEST, AUTH_LOGOUT, CLEAR_TOKEN, SET_ERROR } from '@/store/actions/auth'
  import validations from '@/mixins/validations'

  export default {
    data () {
      return {
        // indicates where the session was expired
        expired: false,
        // indicates where the auth is taking place
        loading: false,
        // indicates whether the form is valid or not
        formValid: false,
        // the username (form field)
        username: null,
        // the password (form field)
        password: null,
        // rules for the form
        rules: validations,
        // indicates whether show the pass or not
        showPassword: false,
      }
    },
    computed: {
      // ...mapState({
      //   loginError: state => state.auth.loginError
      // }),
      ...mapGetters(["getLoginError"]),
      loginError: {
        get() {
          return this.getLoginError
        },
        set(error) {
          return this.$store.dispatch(SET_ERROR, error)
        }
      }
    },
    methods: {
      /**
       * Executes the login
       */
      executeLogin () {
        // validate the form
        if (!this.$refs.form.validate()) {
          return
        }
        // update the expired flag
        this.expired = false
        // mark the flag as loading
        this.loading = true
        // execute the login
        this.$store.dispatch(AUTH_REQUEST, {
          username: this.username,
           password: this.password
        }).catch(() => {
          // NOTE: then function is not required because the redirection to the home is done on store auth
          // remove the loading flag, and check if the error is a take over
          this.loading = false
          this.loginError = 'unauthorized'
        })
      }
    },

    logout(){
      this.$vuetify.theme.dark=false
      // execute logout
      this.$store.dispatch(AUTH_LOGOUT,true)
      this.$router.push('/')      
    },

    procesarURL(cadena) {
    // Obtener la parte después de "?redirect="
    const subcadena = cadena.split('?redirect=')[1];

    // Decodificar la URL y reemplazar %2F con /
    const ruta = decodeURIComponent(subcadena).replace(/%2F/g, '/');

    // Devolver la ruta resultante
    return ruta;
  },

    created () {
      // when entering the login, remove previous
      this.$store.dispatch(CLEAR_TOKEN)
        .then(() => {
          // if the session was expired
          if (this.$route.params.expired) {
              // update the flag
              this.expired = this.$route.params.expired
          }
        })
    },

    mounted () {

      // Obtener la parte después de "?redirect="
      const subcadena =  window.location.href.split('?redirect=')[1];

      // Decodificar la URL y reemplazar %2F con /
      const ruta = decodeURIComponent(subcadena).replace(/%2F/g, '/');

      sessionStorage.setItem('urlDestination', ruta)
      document.getElementsByTagName('html')[0].classList.add('no-scroll')
      
    },

    beforeDestroy () {
      // remove the overflow property to allow scroll on other views
      document.getElementsByTagName('html')[0].classList.remove('no-scroll')
    }
  }
</script>

<style lang="scss" >

  .v-text-field__details{
    margin-top: 6px !important;
  }

  .login-bg {
    /* Location of the image */
    background-image:
        linear-gradient(106deg, rgba(100,211,255,0.75) 90%, #fff),
        url("../assets/login_backgrounds/Login.png");
    /* Background image is centered vertically and horizontally at all times */
    background-position: center center;

    /* Background image doesn't tile */
    background-repeat: no-repeat;

    /* Background image is fixed in the viewport so that it doesn't move when
       the content's height is greater than the image's height */
    background-attachment: fixed;

    /* This is what makes the background image rescale based
       on the container's size */
    background-size: cover;
  }
  .title-login{
    position: relative;
    top: 0;
    padding: 40px 0px 0px 0px;
    font-size: 45px !important;
  }
  .subtitle-login{
    font-size: 20px !important;
  }
  .button-rounded{
    border-radius: 60px !important;
    text-transform: uppercase !important;
    font-weight: 900 !important;
  }
</style>
