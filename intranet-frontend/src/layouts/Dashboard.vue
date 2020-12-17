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
.my-fixed-item {
  position: fixed;
}

</style>
