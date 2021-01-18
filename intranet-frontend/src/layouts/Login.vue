<template>
  <div id="principal" class="fill-height login-bg">
    <v-row align="center" justify="center" class="fill-height">
      <v-col cols="12" sm="10" md="8" lg="5" xl="4">
        <v-form ref="form" v-model="formValid" @submit.prevent="executeLogin()">
          <v-card class="elevation-1 box">
            <v-img
                    :src="require('../assets/logo_fs_01.jpg')"
                    alt="Left image">
            </v-img>
            <!-- <p class="text-center box-title login-bg text-uppercase">{{ $t("titles.login") }}</p> -->
            <v-card-text>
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
              <v-text-field
                  :label="$t('lUser')"
                  v-model="username"
                  prepend-inner-icon="person"
                  :disabled="loading"
                  :rules="[rules.required]">
              </v-text-field>
              <v-text-field
                  :label="$t('lPassword')"
                  v-model="password"
                  prepend-inner-icon="lock"
                  :disabled="loading"
                  :rules="[rules.required]"
                  :type="showPassword ? 'text' : 'password'"
                  :append-icon="showPassword ? 'mdi-eye' : 'mdi-eye-off'"
                  @click:append="showPassword = !showPassword">
              </v-text-field>
              <div>
                <v-row justify="center">
                  <H3>Cambiar fondo</H3>
                </v-row>
                <v-row justify="center">
                  <v-switch
                      class="ma-0"
                      v-model="switch1"
                      @change="changeBackground"
                  ></v-switch>
                </v-row>
              </div>
            </v-card-text>
            <v-card-actions>
              <!-- default button -->
              <v-row justify="center">
                <v-col cols="6">
                  <v-btn class="primary" block dark type="submit" :loading="loading" :disabled="loading">
                      {{ $t("bLogin") }}
                  </v-btn>
                </v-col>
              </v-row>
            </v-card-actions>
          </v-card>
        </v-form>
      </v-col>
    </v-row>
  </div>
</template>

<script>
  import { mapState } from 'vuex'
  import { AUTH_REQUEST, CLEAR_TOKEN } from '@/store/actions/auth'
  import validations from '@/mixins/validations'
  // import axios from 'axios'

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
        switch1: false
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
      },
      changeBackground () {
        if(this.switch1 === false){
          document.getElementById("principal").className = "fill-height login-bg";
          this.$forceUpdate()
        } else {
          document.getElementById("principal").className = "fill-height login-bg2";
          this.$forceUpdate()
        }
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

<style>
  .no-scroll {
    overflow: hidden;
  }

  .login-bg {
    /* Location of the image */
    background-image: url("../assets/login_backgrounds/Login.png");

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

    /*!* Set a background color that will be displayed*/
    /*   while the background image is loading *!*/
    /*background-color: #464646;*/
  }

  .login-bg2 {
    /* Location of the image */
    background-image: url("../assets/login_backgrounds/Login.jpg");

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

    /*!* Set a background color that will be displayed*/
    /*   while the background image is loading *!*/
    /*background-color: #464646;*/
  }

  /* .login-bg {
       background: #092756;
       background: -moz-radial-gradient(0% 100%, rgba(104, 128, 138, .4) 10%, rgba(138, 114, 76, 0) 40%), -moz-linear-gradient(top, rgba(57, 173, 219, .25) 0%, rgba(42, 60, 87, .4) 100%), -moz-linear-gradient(-45deg, #670d10 0%, #092756 100%);
       background: -webkit-radial-gradient(0% 100%, rgba(104, 128, 138, .4) 10%, rgba(138, 114, 76, 0) 40%), -webkit-linear-gradient(top, rgba(57, 173, 219, .25) 0%, rgba(42, 60, 87, .4) 100%), -webkit-linear-gradient(-45deg, #670d10 0%, #092756 100%);
       background: -o-radial-gradient(0% 100%, rgba(104, 128, 138, .4) 10%, rgba(138, 114, 76, 0) 40%), -o-linear-gradient(top, rgba(57, 173, 219, .25) 0%, rgba(42, 60, 87, .4) 100%), -o-linear-gradient(-45deg, #670d10 0%, #092756 100%);
       background: -ms-radial-gradient(0% 100%, rgba(104, 128, 138, .4) 10%, rgba(138, 114, 76, 0) 40%), -ms-linear-gradient(top, rgba(57, 173, 219, .25) 0%, rgba(42, 60, 87, .4) 100%), -ms-linear-gradient(-45deg, #670d10 0%, #092756 100%);
       background: -webkit-radial-gradient(0% 100%, rgba(104, 128, 138, .4) 10%, rgba(138, 114, 76, 0) 40%), linear-gradient(to bottom, rgba(57, 173, 219, .25) 0%, rgba(42, 60, 87, .4) 100%), linear-gradient(135deg, #1d1818 0%, #092756 100%); *//*@at-root background: -moz-linear-gradient(
       top, #3c8dbc 0%, #60abf8 50%, #9eceff 100%); FF3.6-15
      background: -webkit-linear-gradient(
              top, #3c8dbc 0%,#60abf8 50%,#9eceff 100%); /* Chrome10-25,Safari5.1-6
      background: linear-gradient(
              to bottom, #3c8dbc 0%,#60abf8 50%,#9eceff 100%);
    filter: progid:DXImageTransform.Microsoft.gradient(startColorstr='#3E1D6D', endColorstr='#092756', GradientType=1);
  }*/

  .box {
    position: relative;
    top: 0;
    opacity: 1;
    float: left;
    padding: 60px 50px 40px 50px;
    width: 100%;
    background: #fff;
    border-radius: 10px !important;
    transform: scale(1);
    -webkit-transform: scale(1);
    -ms-transform: scale(1);
    z-index: 5;
  }
  /*&:before {*/
  /*  content: "";*/
  /*  width: 100%;*/
  /*  height: 30px;*/
  /*  border-radius: 10px;*/
  /*  position: absolute;*/
  /*  top: -10px;*/
  /*  background: rgba(255, 255, 255, .6);*/
  /*  left: 0;*/
  /*  transform: scale(.95);*/
  /*  -webkit-transform: scale(.95);*/
  /*  -ms-transform: scale(.95);*/
  /*  z-index: -1;*/
  /*}*/

  /*.box-title {*/
  /*    line-height: 46px;*/
  /*    font-size: 22px;*/
  /*    font-weight: 700;*/
  /*    letter-spacing: 2px;*/
  /*    -webkit-background-clip: text;*/
  /*    -webkit-text-fill-color: transparent;*/

  /*&:before, &:after {*/
  /*               content: "";*/
  /*               width: 5px;*/
  /*               height: 50px;*/
  /*               top: 58px;*/
  /*               position: absolute;*/
  /*               background: linear-gradient(135deg, rgba(3, 14, 64, 1) 0%, rgba(50, 70, 103, 0.8) 100%);*/
  /*           }*/

  /*&:before {*/
  /*     border-bottom-right-radius: 5px;*/
  /*     border-top-right-radius: 5px;*/
  /*     left: -.5px;*/
  /* }*/

  /*&:after {*/
  /*     border-bottom-left-radius: 5px;*/
  /*     border-top-left-radius: 5px;*/
  /*     right: -.5px;*/
  /* }*/
  /*}*/
  /*}*/
</style>
