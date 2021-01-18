<template>
  <v-container fluid class="pa-0">
    <v-app-bar fixed color="#001021" min-height="85px" class="pt-3">
      <v-navigation-drawer v-model="drawer" app temporary>
        <LateralMenu></LateralMenu>
      </v-navigation-drawer>
      <v-app-bar-nav-icon class="hidden-sm-and-up" @click.stop="drawer = !drawer"></v-app-bar-nav-icon>
      <v-img
          id="go-home"
          :src="require('../assets/logo_fs_sinfondo_blanco.png')"
          alt="Left image"
          max-width="256"
          @click="toHome()"
      >
      </v-img>
      <v-spacer></v-spacer>
      <Menu class="hidden-md-and-down"></Menu>
      <v-spacer></v-spacer>

      <FichajesOnline :dialog-fichaje-online.sync = "dialogFichajeOnline" @click="toogleFichajeOnline"
                      :estadoFichaje.sync = "estadoFichaje"
                      :horaFichaje.sync = "horaFichaje"
                      :horaPausa.sync = "horaPausa"
                      @close="refresh">
      </FichajesOnline>

      <v-btn icon @click="toogleFichajeOnline">
        <v-icon v-if = "estadoFichaje == 1" large color="red darken-2">mdi-history </v-icon>
        <v-icon v-if = "estadoFichaje == 0" large color="green darken-2">mdi-history </v-icon>
        <v-icon v-if = "estadoFichaje == 2"  large color="orange darken-2">mdi-history </v-icon>
      </v-btn>

      <v-spacer></v-spacer>

      <h4 class="hidden-sm-and-down" style="color:white">{{ this.user.nombre }} {{ this.user.primerApellido }} {{ this.user.segundoApellido }}</h4>
      <v-btn icon @click="logout()" style="color:white">
        <v-icon>mdi-logout</v-icon>
      </v-btn>
    </v-app-bar>
    <v-app-bar min-height="85px" class="pt-3" dark>
    </v-app-bar>
    <main>
      <!-- En este area se pintaran las redirecciones que lancemos-->
      <router-view></router-view>
    </main>
    <Footer id="ftr"></Footer>
  </v-container>
</template>

<script>
import LateralMenu from '@/components/LateralMenu.vue'
import Menu from '@/components/Menu.vue'
import Footer from '@/components/Footer.vue'
import FichajesOnline from "@/views/fichaje/FichajesOnline";
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import { fichajesOnlineService } from "@/services/fichaje/fichajesOnline.service";
import moment from 'moment';

export default {
  name: 'dashboard',
  components: {
    LateralMenu,
    Menu,
    Footer,
    FichajesOnline
  },
  data () {
    return {
      drawer: false,
      user: [],
      dialogFichajeOnline: false,
      estadoFichaje: 1,
      horaFichaje: null,
      horaPausa: null,
    }
  },
  props: {
    title: {
      type: String,
      default: ''
    },
  },
  created () {
    empleadosService.getUserLoggedIn()
      .then((response) => {
        this.user = response.data
      })
      .catch(() => {
      })
    this.getEstadoFichaje()
    this.getHoraFichaje()
    this.getHoraPausa()
    this.FichajesOnline.getTiemposPausa()
  },
  methods: {
    refresh(){
      this.dialogFichajeOnline = false
      this.getEstadoFichaje()
      this.getHoraFichaje()
      this.getHoraPausa()
      this.FichajesOnline.getTiemposPausa()
    },
    getEstadoFichaje(){
      fichajesOnlineService.statusEmpleado()
          .then((response) => {
            this.estadoFichaje = response.data
          })
          .catch(() => {
          })
    },
    getHoraFichaje(){
      fichajesOnlineService.horaEmpleado()
          .then((response) => {
            this.horaFichaje = moment(String(response.data)).format('MM/DD/YYYY hh:mm:ss a')
          })
          .catch(() => {
          })
    },
    getHoraPausa(){
      fichajesOnlineService.horaPausa()
          .then((response) => {
            this.horaPausa = moment(String(response.data)).format('MM/DD/YYYY hh:mm:ss a')
          })
          .catch(() => {
          })
    },
    toHome () {
      this.$router.push('/intranet/inicio')
    },
    logout () {
      this.$router.push('/')
    },
    toogleFichajeOnline () {
      if(this.dialogFichajeOnline == false){
        this.dialogFichajeOnline= true;
      }else{
        this.dialogFichajeOnline= false;
      }
    },
  },
}
</script>
<style>
main {
  padding-bottom: 270px;
}
#go-home :hover{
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
</style>
