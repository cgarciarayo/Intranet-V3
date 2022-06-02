<template>
  <div class="fill-height login-bg" style="overflow: hidden">
    <v-row class="my-10 mx-10">
          <v-img
              :src="require('../assets/logo_fs_sinfondo_blanco.png')" min-width="150px" max-width="180px"
              :aspect-ratio="27/9" class="logoFull">
          </v-img>
          <v-img
              :src="require('../assets/logo_fs_sinfondo_blanco-.png')" min-width="34px" max-width="41px"
              class="logoMini">
          </v-img>
    </v-row>
    <v-row align="center"  justify="center">
      <v-col cols="12" sm="10" md="8" lg="5" xl="4">
        <div class="justify-lg-start mt-10">
          <v-row  class="titleLogin mx-5" justify="center">
            <h2 style="color: white" class="mb-6">
              {{ $t('login.title') }}
            </h2>
            <p style="color: white" class="mb-10">
              {{ $t('login.subtitle') }}
            </p>
          </v-row>
        </div>
        <v-div class="justify-end">
          <v-form ref="form" v-model="formValid" @submit.prevent="executeLogin()" class="transparent flat" >
            <v-card class=" box mx-5 transparent" flat>
              <v-card-text class="box">
                <!-- login alerts/errors -->
                <v-alert :value="loginError === 'Unauthorized'" color="error" icon="warning" prominent
                         class="transition-swing" transition="scale-transition">
                  <span v-html="$t('lLoginError')"></span>
                </v-alert>
                <v-alert :value="!loginError && expired" color="warning" icon="watch_later" prominent
                         class="transition-swing" transition="scale-transition">
                  <span v-html="$t('messages.login.expired')"></span>
                </v-alert>
                <!-- login form -->
                <v-row  class="justify-center mx-15">
                  <v-text-field
                      :label="$t('lUser')"
                      v-model="username"
                      :disabled="loading"
                      solo
                      flat
                      outlined
                      :rules="[rules.required]">
                    <v-icon slot="prepend-inner" class="icon" color="white">mdi-account</v-icon>
                  </v-text-field>
                </v-row>
                <v-row class="justify-center mx-15">
                  <v-text-field
                      :label="$t('lPassword')"
                      solo
                      flat
                      outlined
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
                <v-row class="justify-center ma-0" >
                  <v-col cols="6">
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
                      <v-div style="color: white">{{$t("login.report")}}</v-div>
                    </v-col>
                  </v-row>
                </v-card-actions>
              </v-card> -->
            </v-card>
          </v-form>
        </v-div>
      </v-col>
    </v-row>
  </div>
</template>

<script>
  import { mapState } from 'vuex'
  import { AUTH_REQUEST, CLEAR_TOKEN } from '@/store/actions/auth'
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
      ...mapState({
        loginError: state => state.auth.loginError
      })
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
      document.getElementsByTagName('html')[0].classList.add('no-scroll')
    },
    beforeDestroy () {
      // remove the overflow property to allow scroll on other views
      document.getElementsByTagName('html')[0].classList.remove('no-scroll')
    }
  }
</script>

<style lang="scss">

  .login-bg {
    /* Location of the image */
    background-image:
        linear-gradient(106deg, rgba(114,206,242,0.75) 90%, rgba(255,255,255,1) 100%),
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
  .titleLogin{
    position: relative;
    top: 0;
    padding: 40px 0px 0px 0px;
  }
  .icon{
    background-color: #026fc1;
    border: #026fc1;
    padding: 8px;
    margin: 0px 10px 0px 0px;
  }
   .v-input__slot{
    min-height: 0 !important;
    padding: 0px !important;
    margin-bottom: 0px !important;
    display: flex !important;
    align-items: center !important;
    font-size: 13px;

    .v-input__append-inner {
      margin-top: 5px !important;
      margin-right: 5px !important;
    }
    label {
      margin-top: 0px !important;
    }
    label.v-label--active {
      margin: 0 0 0 5px !important;
    }
    .v-text-field__details {
      margin: 2px !important;
    }
  }

  box {
    position: relative;
    top: 0;
    opacity: 1;
    float: left;
    padding: 30px 20px 20px 20px;
    width: 95%;
    transform: scale(1);
    -webkit-transform: scale(1);
    -ms-transform: scale(1);
    z-index: 5;
  }
  .box_im {
    position: center;
    top: 0;
    opacity: 1;
    padding: 10px 10px 10px 10px;
    width: 75%;
    transform: scale(1);
    -webkit-transform: scale(1);
    -ms-transform: scale(1);
    z-index: 5;
  }
</style>
