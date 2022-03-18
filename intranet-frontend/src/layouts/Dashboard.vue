<template>
  <v-div class="fullHeigth">
    <v-container  fluid>
      <BarraHerramientas  :user="user" :menu="menu" :mini="mini"
                         :switch-mini="miniSwitch" :go-home="toHome" :log-out="logout">
      </BarraHerramientas>
    </v-container>
    <v-container fluid class="pa-0 ma-0 pt-4 mt-16 fullHeigth">
      <v-navigation-drawer 
        :class="{ 'mt-14': true, 'pt-8': true, 'rightShadow': elevatedMenuBar }" 
        v-model="drawer" 
        clipped 
        permanent 
        fixed
        width="320"
        color="#001021" 
        :mini-variant.sync="mini" 
        mini-variant-width="76"
      >
        <LateralMenuIcon class="mainMenuScrollBar" :menu="menu" :mini="mini" :user="user" :communications="documents"></LateralMenuIcon>
      </v-navigation-drawer>
      <main class="pl-3 fullHeigth d-flex flex-column justify-space-between" :style="{ marginLeft: responsiveMargin + 'px'}">
        <router-view></router-view>
        <Footer id="ftr" class="ma-0 pa-0 pt-6"></Footer>
      </main>
    </v-container>
  </v-div>
</template>

<script>
import {empleadosService} from '@/services/mantenimiento/empleados.service'
import {gestionarErrores} from "@/mixins/gestionAvisos";
import {menuService} from "@/services/menu.service";
import LateralMenuIcon from "@/components/LateralMenuIcons";
import Footer from "@/components/Footer";
import BarraHerramientas from "@/components/BarraHerramientas";
import { comunicacionService } from '@/services/comunicacion/comunicacion.service.js'

export default {
  name: 'dashboard',
  components: {
    LateralMenuIcon,
    Footer,
    BarraHerramientas
  },
  props: {
    title: {
      type: String,
      default: ''
    },
  },
  data() {
    return {
      isNotification: false,
      isEmail:false,
      drawer: true,
      mini: true,
      hoverableMenu: false,
      user: [],
      menu:[],
      documents:[]
    }
  },
  computed: {
    responsiveMargin() {
      return (this.mini || window.innerWidth < 1264) ? "76" : "320"
    },
    elevatedMenuBar() {
      return !this.mini && window.innerWidth < 1264
    }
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
    miniSwitch() {
      //this.hoverableMenu = !this.hoverableMenu
      this.mini = !this.mini
    },
    toHome() {
      this.$router.push('/intranet/inicio')
    },
    logout() {
      this.$router.push('/')
    },
    getMenu () {
      menuService.navBar()
          .then((response) => {
            this.menu = response.data
          })
          .catch(() => {
          })
    },
  },
  mounted () {
    const originView = 'home'
    comunicacionService.getDocuments(originView)
        .then((response) => {
          this.documents = response.data
          for (var i = 0; i < this.documents.length; i++) {
            this.documents[i].opened = false
            this.documents[i].closed = true
          }
          console.log(response)
        })
        .catch((error) => {
          console.log(error)
        })
  }

}
</script>
<style lang="scss">


#go-home :hover {
  cursor: pointer;
}

.my-fixed-item {
  position: fixed;
}

#ftr {
  width: 100%;
  position: relative;
  bottom: 0;
  left: 0;
}

</style>