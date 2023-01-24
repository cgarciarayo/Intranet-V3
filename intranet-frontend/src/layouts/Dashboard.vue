<template>
  <div class="fullHeigth">
    <v-container  fluid>
      <BarraHerramientas  :user="user" :menu="menu" :mini="mini" @miniSwitch="miniSwitch">
      </BarraHerramientas>
    </v-container>
    <v-container fluid class="pa-1 ma-0 pt-16  fullHeigth">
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
        <router-view>
        </router-view>
        <dialog-sesion-caducada :dialog-active="expiredSessionDialog">

        </dialog-sesion-caducada>
        <app-footer id="ftr" class="ma-0 pa-0 mt-16 ml-n5"></app-footer>
      </main>
    </v-container>
    <v-btn v-scroll="onScroll" small v-show="fab" fab bottom right color="primary" @click="toTop" fixed>
      <v-icon>keyboard_arrow_up</v-icon>
    </v-btn>
  </div>
</template>

<script>
import {menuService} from "@/services/menu.service";
import LateralMenuIcon from "@/components/LateralMenuIcons";
import AppFooter from "@/components/AppFooter";
import BarraHerramientas from "@/components/BarraHerramientas";
import { comunicacionService } from '@/services/comunicacion/comunicacion.service.js'
import dialogSesionCaducada from "@/components/Avisos/DialogSesionCaducada";

export default {
  name: 'dashboard',
  components: {
    LateralMenuIcon,
    AppFooter,
    BarraHerramientas,
    dialogSesionCaducada
  },
  props: {
    title: {
      type: String,
      default: ''
    },
  },
  data() {
    return {
      drawer: true,
      mini: true,
      user: [],
      menu:[],
      documents:[],
      fab: false,
      expired: this.$store.getters.expiredSessionDialog
    }
  },
  computed: {
    expiredSessionDialog(){
      return this.$store.getters.expiredSessionDialog
    },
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
    this.user = JSON.parse(this.$store.getters.user)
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
        })
        .catch((error) => {
          console.log(error)
        })

    const theme = localStorage.getItem("theme");
    if (theme) {
      this.$vuetify.theme.dark = theme === "true";
    } else if (
        window.matchMedia &&
        window.matchMedia("(prefers-color-scheme: dark)").matches
    ) {
      this.$vuetify.theme.dark = true;
      localStorage.setItem(
          "theme",
          this.$vuetify.theme.dark.toString()
      );
    }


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
  width: 104%;
  position: relative;
  bottom: -3px;
  left: -20px;
  padding: 20px 20px 30px 20px !important;
}

</style>