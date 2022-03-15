<template>
  <v-div fluid>
    <v-app-bar app clipped-left elevation="3" min-height="86px" class="pt-3" tile>
        <v-app-bar-nav-icon class="" @click.stop="miniSwitch" >
          <div class="burgerIconButton">
            <v-icon color="primary" v-if="!mini">mdi-backburger</v-icon>
            <v-icon color="primary" v-else>mdi-forwardburger</v-icon>
          </div>
        </v-app-bar-nav-icon>
        <v-toolbar-title class="pt-0">
          <v-img id="go-home" :src="require('../assets/logo_fs_sinfondo.png')"
                 alt="Left image" max-width="180" @click="toHome()" >
          </v-img>
        </v-toolbar-title>
        <v-spacer></v-spacer>
        <v-text-field
            :label="$t('menu.search')"
            clearable
            class="pt-7"
            dense
            flat
            outlined
            append-icon="mdi-magnify"
            @click:append="toHome"
        ></v-text-field>
        <v-spacer></v-spacer>
        <v-toolbar-items>
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn @click="darkThemeOn()" icon v-bind="attrs" v-on="on">
                <v-icon>mdi-compare</v-icon>
              </v-btn>
            </template>
            <span>{{$t('menu.tooltips.darkLight')}}</span>
          </v-tooltip>
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn icon v-bind="attrs"
                     v-on="on">
                <v-badge bordered color="green" dot
                         offset-x="10" offset-y="10">
                  <v-icon>mdi-bell-outline</v-icon>
                </v-badge>
              </v-btn>
            </template>
            <span>{{$t('menu.tooltips.notifications')}}</span>
          </v-tooltip>
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn icon v-bind="attrs" v-on="on">
                <v-badge bordered color="green" dot
                         offset-x="10" offset-y="10">
                  <v-icon>mdi-email-outline</v-icon>
                </v-badge>
              </v-btn>
            </template>
            <span>{{$t('menu.tooltips.messages')}}</span>
          </v-tooltip>
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn icon v-bind="attrs" v-on="on">
                <FichajesOnline></FichajesOnline>
              </v-btn>
            </template>
            <span>{{$t('menu.tooltips.signing')}}</span>
          </v-tooltip>
          <v-divider class="mx-4" vertical></v-divider>
            <v-div max-height="30px" class="pa-0" max-width="800px">
              <v-list-item>
                <v-list-item-avatar left>
                  <v-badge bordered bottom color="green" dot
                           offset-x="10" offset-y="10">
                    <v-icon large>mdi-account</v-icon>
                  </v-badge>
                </v-list-item-avatar>
                <v-list-item-content style="max-width:250px">
                  <v-list-item-title>{{user.nombre }} {{user.primerApellido}} {{user.segundoApellido }}</v-list-item-title>
                  <v-list-item-subtitle>
                    {{ user.email }}
                    <v-icon>mdi-menu-down</v-icon>
                  </v-list-item-subtitle>
                </v-list-item-content>
              </v-list-item>
            </v-div>
          <v-tooltip bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-btn icon @click="logout()" v-bind="attrs" v-on="on">
                <v-icon>mdi-logout-variant</v-icon>
              </v-btn>
            </template>
            <span>{{$t('menu.tooltips.signing')}}</span>
          </v-tooltip>
        </v-toolbar-items>
    </v-app-bar>
    <v-app-bar min-height="65px" class="pt-3" color="#001021"></v-app-bar>
    <v-container fluid class="pa-0">
      <v-row>
      <!-- <div @mouseenter="extendMenu" @mouseleave="collapseMenu"> -->
        <v-col>
          <v-navigation-drawer 
            class="mt-14 pt-8" 
            v-model="drawer" 
            clipped 
            permanent 
            fixed
            width="320"
            color="#001021" 
            :mini-variant.sync="mini" 
            mini-variant-width="76"
          >
            <LateralMenuIcon class="mainMenuBarColor" :menu="menu" :mini="mini" :user="user"></LateralMenuIcon>
          </v-navigation-drawer>
        <!-- </div> -->
            <main class="pl-3" :style="{ marginLeft: responsiveMargin + 'px' }">
              <router-view></router-view>
              <Footer id="ftr" class="ma-0"></Footer>
            </main>
        </v-col>  
      </v-row>
    </v-container>
  </v-div>
</template>

<script>
import {empleadosService} from '@/services/mantenimiento/empleados.service'
import {gestionarErrores} from "@/mixins/gestionAvisos";
import {menuService} from "@/services/menu.service";
import LateralMenuIcon from "@/components/LateralMenuIcons";
import Footer from "@/components/Footer";
import FichajesOnline from "@/views/fichaje/FichajesOnline";

export default {
  name: 'dashboard',
  components: {
    LateralMenuIcon,
    Footer,
    FichajesOnline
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
    }
  },
  computed: {
    responsiveMargin() {
      return this.mini ? "76" : "320"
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
    extendMenu() {
      if (this.hoverableMenu)
        setTimeout(() => { this.mini = false}, 200 )   
    },
    collapseMenu() {
      if (this.hoverableMenu)
        setTimeout(() => { this.mini = true}, 200 )
    },  
    miniSwitch() {
      //this.hoverableMenu = !this.hoverableMenu
      this.mini = !this.mini
    },
    darkThemeOn(){
      !this.$vuetify.theme.dark ? this.$vuetify.theme.dark = true : this.$vuetify.theme.dark = false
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
.burgerIconButton {
  //background-color: #001021;
  padding: 8px;
  border-radius: 20px;
  margin-left: 8px;
}

</style>