<template>
  <v-container fluid class="pa-0">
    <v-app-bar fixed color="#001021" min-height="85px" class="pt-3">
      <v-navigation-drawer v-model="drawer" app temporary>
        <LateralMenu></LateralMenu>
      </v-navigation-drawer>
      <v-app-bar-nav-icon class="hidden-sm-and-up" @click.stop="drawer = !drawer"
                          style="color: white"></v-app-bar-nav-icon>
      <v-img
          id="go-home"
          :src="require('../assets/logo_fs_sinfondo_blanco.png')"
          alt="Left image"
          max-width="256"
          @click="toHome()"
      >
      </v-img>
      <Menu class="hidden-sm-and-down menu-div"></Menu>

      <v-spacer></v-spacer>

      <FichajesOnline></FichajesOnline>

      <span class="text-username-main-page" style="color:white">{{ this.user.nombre }} {{
          this.user.primerApellido
        }} {{ this.user.segundoApellido }} {{ this.ultimoInicio }}</span>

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
import {empleadosService} from '@/services/mantenimiento/empleados.service'
import {gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  name: 'dashboard',
  components: {
    LateralMenu,
    Menu,
    Footer,
    FichajesOnline
  },
  data() {
    return {
      drawer: false,
      user: [],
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
            //this.ultimoInicio = fecha.getDay()+"/"+(fecha.getMonth() + 1 )+"/"+ fecha.getFullYear()+"  "+fecha.getHours() + ':' + fecha.getMinutes() + ':' + fecha.getSeconds();
          })

          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    }
  },

}
</script>
<style>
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
</style>
