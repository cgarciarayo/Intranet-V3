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
  }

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
</style>
