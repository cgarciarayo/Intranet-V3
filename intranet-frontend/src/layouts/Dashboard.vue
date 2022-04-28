<template>
  <v-div class="fullHeigth">
    <v-container  fluid>
      <BarraHerramientas  :user="user" :menu="menu" :mini="mini" @miniSwitch="miniSwitch">
      </BarraHerramientas>
    </v-container>
    <v-container fluid class="pa-0 ma-0 pt-4 mt-16 fullHeigth">
      <v-navigation-drawer 
        :class="{'pt-6': true, 'rightShadow': elevatedMenuBar }" 
        v-model="drawer" 
        clipped 
        permanent 
        app
        width="300"
        color="barColor"
        :mini-variant.sync="mini" 
        mini-variant-width="70"
      >
        <LateralMenuIcon class="mainMenuScrollBar" :menu="menu" :mini="mini" :user="user" :communications="documents"
        :class="{mainMenuScrollBarDark: isDark, mainMenuScrollBarLight: !isDark}"></LateralMenuIcon>
      </v-navigation-drawer>
      <main class="pl-3 fullHeigth d-flex flex-column justify-space-between" :style="{ marginLeft: responsiveMargin + 'px'}">
        <router-view></router-view>
        <Footer id="ftr" class="ma-0 pa-0"></Footer>
      </main>
    </v-container>
    <v-btn
        v-scroll="onScroll" small v-show="fab" fab bottom right color="primary" @click="toTop" fixed>
      <v-icon>keyboard_arrow_up</v-icon>
    </v-btn>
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
      documents:[],
      fab: false
    }
  },
  computed: {
    responsiveMargin() {
      return (this.mini || window.innerWidth < 1264) ? "70" : "300"
    },
    elevatedMenuBar() {
      return !this.mini && window.innerWidth < 1264
    },
    isDark(){
      return this.$vuetify.theme.dark
    }
  },
  created() {
    this.getMenu()
    empleadosService.getUserLoggedIn()
        .then((response) => {
          this.user = response.data

        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
  },
  methods: {
    miniSwitch() {
      this.mini = !this.mini
    },
    getMenu () {
      menuService.navBar()
          .then((response) => {
            this.menu = response.data
          })
          .catch(() => {
          })
    },
    onScroll (e) {
      if (typeof window === 'undefined') return
      const top = window.pageYOffset || e.target.scrollTop || 0
      this.fab = top > 20
    },
    toTop () {
      this.$vuetify.goTo(0)
    }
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