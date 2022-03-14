<template>
  <v-container fluid class="wrapper">
    <v-app-bar app clipped-left  color="#001021" min-height="85px" class="pt-3">
      <v-app-bar-nav-icon  @click.stop="mini = !mini" dark >
        <v-icon v-if="!mini">mdi-backburger</v-icon> 
        <v-icon v-if="mini">mdi-forwardburger</v-icon>     
      </v-app-bar-nav-icon>
      <v-img id="go-home" :src="require('../assets/logo_fs_sinfondo_blanco.png')"
          alt="Left image" max-width="256" @click="toHome()">
      </v-img>
      <v-spacer></v-spacer>
      <v-btn
        @click="darkThemeOn()"
      >
        <v-icon>
          mdi-theme-light-dark
        </v-icon>
      </v-btn>
      <FichajesOnline></FichajesOnline>
      <span class="text-username-main-page" style="color:white">{{ this.user.nombre }}
      {{this.user.primerApellido}} {{ this.user.segundoApellido }} {{ this.ultimoInicio }}</span>
      <v-btn icon @click="logout()" style="color:white">
        <v-icon>mdi-logout</v-icon>
      </v-btn>
    </v-app-bar>
    <v-app-bar min-height="65px" class="pt-3" color="#001021">
    </v-app-bar>
    <div @mouseover="extendMenu" @mouseleave="colapseMenu">
      <v-navigation-drawer class="mt-4" v-model="drawer" app clipped permanent overlay-opacity="0" width="350" color="#001021" :mini-variant.sync="mini" mini-variant-width="76">
        <LateralMenuIcon class="mainMenuBarColor" :menu="menu" :mini="mini"></LateralMenuIcon>
      </v-navigation-drawer>
    </div>
    <v-container fluid class="pa-0 pl-16">
      <main>
          <router-view></router-view>
      </main>
    </v-container>
    <Footer id="ftr"></Footer>
  </v-container>
</template>

<script>
import LateralMenuIcon from '@/components/LateralMenuIcons.vue'
import Footer from '@/components/Footer.vue'
import FichajesOnline from "@/views/fichaje/FichajesOnline";
import {empleadosService} from '@/services/mantenimiento/empleados.service'
import {gestionarErrores} from "@/mixins/gestionAvisos";
import {menuService} from "@/services/menu.service";

export default {
  name: 'dashboard',
  components: {
    LateralMenuIcon,
    Footer,
    FichajesOnline
  },
  data() {
    return {
      drawer: true,
      mini: true,
      user: [],
      menu:[],
      ultimoInicio: null,
    }
  },
  props: {
    title: {
      type: String,
      default: ''
    },
  },
  created() {
    this.getMenu()
    empleadosService.getUserLoggedIn()
        .then((response) => {
          this.user = response.data
          this.lastSesion(this.user.idCiaEmpleado)

        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
  },
  methods: {
    extendMenu() {
      setTimeout(() => { this.mini = false}, 200 )   
    },
    colapseMenu() {
      setTimeout(() => { this.mini = true}, 200 )
    },
    toHome() {
      this.$router.push('/intranet/inicio')
    },
    logout() {
      this.$router.push('/')
    },
    lastSesion(id) {
      var fecha;
      empleadosService.getUltimoInicio(id)
          .then((response) => {
            fecha = new Date(response.data)
            this.ultimoInicio=fecha.toLocaleDateString(this.$t('lDateStringFormat').toString()) +"  "+fecha.toLocaleTimeString(this.$t('lDateStringFormat').toString())
          })

          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getMenu () {
      menuService.navBar()
          .then((response) => {
            this.menu = response.data
          })
          .catch(() => {
          })
    },
    darkThemeOn(){
      !this.$vuetify.theme.dark ? this.$vuetify.theme.dark = true : this.$vuetify.theme.dark = false
    },
  },

}
</script>
<style lang="scss">
main {
  padding-bottom: 270px;
}

#go-home :hover {
  cursor: pointer;
}

.my-fixed-item {
  position: fixed;
}

#ftr {
  width: 100%;
  position: absolute;
  bottom: 0;
  left: 0;
}

.barColor {
  height: 15vh;
  overflow-y: scroll;
  &::-webkit-scrollbar {
      background-color: lime;
      border-radius: 20px;
      width: 15px;
  }
  &::-webkit-scrollbar-thumb {
      background-color: blue;
      border-radius: 30px;
  }
}
</style>