<template>
  <div class="fullHeigth">
    <dialog-sesion-caducada :dialogActive.sync="sessionExpiredDialogActive"/>
    <v-container  fluid>
      <BarraHerramientas  :user="user" :mini="mini" @miniSwitch="miniSwitch">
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
        <LateralMenuIcon class="mainMenuScrollBar" :mini="mini" :user="user" :communications="documents"
        :class="{mainMenuScrollBarDark: isDark, mainMenuScrollBarLight: !isDark}"></LateralMenuIcon>
      </v-navigation-drawer>
      <main class="pl-3 fullHeigth d-flex flex-column justify-space-between" :style="{ marginLeft: responsiveMargin + 'px'}">
        <router-view>
        </router-view>
        <app-footer id="ftr" class="ma-0 pa-0 mt-16 ml-n5"></app-footer>
      </main>
    </v-container>
    <a href="https://webapp-rrhh.azurewebsites.net/" target="_blank" class="floating-ia-button">
      <img src="@/assets/chatbot.png" alt="Botón IA" width="45" height="45" class="floating-image"/>
    </a>
    <v-btn v-scroll="onScroll" small v-show="fab" fab bottom right color="primary" @click="toTop" fixed>
      <v-icon>keyboard_arrow_up</v-icon>
    </v-btn>
  </div>
</template>

<script>
import LateralMenuIcon from "@/components/LateralMenuIcons";
import AppFooter from "@/components/AppFooter";
import BarraHerramientas from "@/components/BarraHerramientas";
import { comunicacionService } from '@/services/comunicacion/comunicacion.service.js';
import { EventBus } from "../eventBus";
import DialogSesionCaducada from "../components/Avisos/DialogSesionCaducada.vue";

export default {
  name: 'dashboard',
  components: {
    LateralMenuIcon,
    AppFooter,
    BarraHerramientas,
    DialogSesionCaducada,
  },
  props: {
    title: {
      type: String,
      default: ''
    },
  },
  data() {
    return {
      sessionExpiredDialogActive: false,
      drawer: true,
      mini: false,
      user: [],
      documents:[],
      fab: false,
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
    this.user = JSON.parse(this.$store.getters.user);
    EventBus.$on('sessionExpired', this.openSessionExpiredDialog);
    EventBus.$on('sessionExpiredDialogClosed', this.closeSessionExpiredDialog);
  },
  methods: {
    miniSwitch() {
      this.mini = !this.mini
    },
    onScroll (e) {
      if (typeof window === 'undefined') return
      const top = window.pageYOffset || e.target.scrollTop || 0
      this.fab = top > 20
    },
    toTop () {
      this.$vuetify.goTo(0)
    },
    openSessionExpiredDialog() {
      this.sessionExpiredDialogActive = true;
    },
    closeSessionExpiredDialog() {
      this.sessionExpiredDialogActive = false;
    }
  },
  mounted () {
    const originView = 'home'
    let idCiaEmpleadoLogged=JSON.parse(this.$store.getters.user).idCiaEmpleado;
    comunicacionService.getDocuments(originView,idCiaEmpleadoLogged)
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

.floating-ia-button {
  position: fixed;
  bottom: 10px;      
  right: 80px;      
  z-index: 1000;
  border-radius: 50%;
  transition: transform 0.4s;
}

.floating-ia-button:hover {
  transform: scale(1.2);
}

.floating-image {
  border-radius: 50%;
}


</style>
