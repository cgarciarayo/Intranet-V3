<template>
  <v-container fluid class="pa-0">
    <v-toolbar color="elevation-0">
      <v-spacer></v-spacer>
      <v-icon class="hidden-sm-and-down">mdi-account-circle</v-icon>
      <br>
      <h3 class="hidden-sm-and-down" style="color:grey">{{ this.user.nombre }} {{ this.user.primerApellido }} {{ this.user.segundoApellido }}</h3>
      <v-btn icon @click="logout()">
        <v-icon>mdi-logout</v-icon>
      </v-btn>
    </v-toolbar>
    <v-navigation-drawer v-model="drawer" app temporary>
      <LateralMenu></LateralMenu>
    </v-navigation-drawer>
    <v-toolbar color="#001021" min-height="85px" class="pt-3" dark>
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
      <v-btn icon @click="toHome()">
        <v-icon>home</v-icon>
      </v-btn>
    </v-toolbar>
    <main class="main">
      <!-- En este area se pintaran las redirecciones que lancemos-->
      <router-view></router-view>
    </main>
    <Footer></Footer>
  </v-container>
</template>

<script>
import LateralMenu from '@/components/LateralMenu.vue'
import Menu from '@/components/Menu.vue'
import Footer from '@/components/Footer.vue'
import { menuService } from '@/services/menu.service'

export default {
  name: 'dashboard',
  components: {
    LateralMenu,
    Menu,
    Footer
  },
  data () {
    return {
      drawer: false,
      user: []
    }
  },
  props: {
    title: {
      type: String,
      default: ''
    }
  },
  created () {
    menuService.userLogeado()
      .then((response) => {
        this.user = response.data
      })
      .catch(() => {
      })
  },
  methods: {
    toHome () {
      this.$router.push('/intranet/inicio')
    },
    logout () {
      this.$router.push('/')
    }
  }
}
</script>
<style>
#go-home :hover{
  cursor: pointer;
}

</style>
