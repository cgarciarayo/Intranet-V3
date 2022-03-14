<template>
  <v-div>
    <v-toolbar app min-height="85px" class="pt-3">
      <v-app-bar-nav-icon></v-app-bar-nav-icon>
      <v-toolbar-title class="pt-0">
        <v-img id="go-home" :src="require('../assets/logo_fs_sinfondo.png')"
               alt="Left image" max-width="265" @click="toHome()" >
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
        <v-btn icon>
          <v-badge bordered color="green" dot
                   offset-x="10" offset-y="10">
            <v-icon>mdi-bell-outline</v-icon>
          </v-badge>
        </v-btn>
        <v-btn icon>
          <v-badge bordered color="green" dot
                   offset-x="10" offset-y="10">
            <v-icon>mdi-email-outline</v-icon>
          </v-badge>
        </v-btn>
        <v-divider class="mx-4" vertical></v-divider>
        <v-list max-height="64px" class="pa-0">
          <v-list-item>
            <v-list-item-avatar left>
              <v-badge bordered bottom color="green" dot
                       offset-x="10" offset-y="10">
                <v-icon large>mdi-account</v-icon>
              </v-badge>
            </v-list-item-avatar>
            <v-list-item-content>
              <v-list-item-title>{{user.nombre }} {{user.primerApellido}} {{user.segundoApellido }}</v-list-item-title>
              <v-list-item-subtitle>{{ user.email }}</v-list-item-subtitle>
            </v-list-item-content>
            <v-list-item-action>
              <v-btn icon @click="menu = false">
                <v-icon>mdi-menu-down</v-icon>
              </v-btn>
            </v-list-item-action>
          </v-list-item>
        </v-list>
        <v-btn icon @click="logout()"><v-icon>mdi-logout-variant</v-icon></v-btn>
      </v-toolbar-items>
    </v-toolbar>
  </v-div>
</template>

<script>
import {empleadosService} from '@/services/mantenimiento/empleados.service'
import {gestionarErrores} from "@/mixins/gestionAvisos";
import {menuService} from "@/services/menu.service";

export default {
  name: 'dashboard',
  data() {
    return {
      isNotification: false,
      isEmail:false,
      user: [],
      menu:[],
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