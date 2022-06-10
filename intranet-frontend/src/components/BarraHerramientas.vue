<template>
  <div>
    <v-app-bar app clipped-left elevation="3" min-height="86px" class="pt-3 fill-height" color="barTool">
      <v-app-bar-nav-icon class="ml-n2 ms-n2" @click.stop="miniSwitch" >
        <v-icon color="iconColor">{{ !mini ? "mdi-backburger" : "mdi-forwardburger" }}</v-icon>
      </v-app-bar-nav-icon>
      <v-toolbar-title class="pt-0 px-3 mx-2" style="cursor: pointer">
        <v-img  v-if="!this.$vuetify.theme.dark" :src="require('../assets/logo_fs_sinfondo.png')"
                alt="Left image" min-width="150" max-width="180"  @click="toHome()" class="logoFull">
        </v-img>
        <v-img  v-if="!this.$vuetify.theme.dark" :src="require('../assets/logo_fs_sinfondo-.png')"
                alt="Left image" min-width="30px" max-width="30px" @click="toHome()" class="logoMini" >
        </v-img>
        <v-img  v-if="this.$vuetify.theme.dark" :src="require('../assets/logo_fs_sinfondo_blanco.png')"
                alt="Left image" min-width="150" max-width="180" @click="toHome()" class="logoFull">
        </v-img>
        <v-img  v-if="this.$vuetify.theme.dark" :src="require('../assets/logo_fs_sinfondo_blanco-.png')"
                alt="Left image" min-width="30px" max-width="30px" @click="toHome()" class="logoMini" >
        </v-img>
      </v-toolbar-title>
      <v-spacer></v-spacer>
      <!-- Barra de busqueda
      <v-text-field
          :label="$t('menu.search')"
          outlined
          type="text"
          append-icon="mdi-magnify"
          @click:append="toHome"
          class="text-field-class pt-7"
      ></v-text-field>
      -->
      <v-spacer></v-spacer>

      <v-toolbar-items class="mx-2">
        <!-- Aquí puedes escribir tu comentario
        <v-tooltip bottom>
          <template v-slot:activator="{ on, attrs }">
            <v-btn class="notifications_btn" icon v-bind="attrs"
                   v-on="on">
              <v-badge bordered color="green" dot
                       offset-x="10" offset-y="10">
                <v-icon>mdi-bell-outline</v-icon>
              </v-badge>
            </v-btn>
          </template>
          <span>{{$t('menu.tooltips.notifications')}}</span>
        </v-tooltip>
        -->
        <!--Botón de correos que tendrá funcionalidad más adelante - NO QUITAR
        <v-tooltip bottom>
          <template v-slot:activator="{ on, attrs }">
            <v-btn class="messages_btn" icon v-bind="attrs" v-on="on" @click="goTo('https://mail.google.com/mail/u/0/?hl=es')">
              <v-badge bordered color="green" dot
                       offset-x="10" offset-y="10">
                <v-icon>mdi-email-outline</v-icon>
              </v-badge>
            </v-btn>
          </template>
          <span>{{$t('menu.tooltips.messages')}}</span>
        </v-tooltip>-->
        <v-menu :close-on-content-click="false" origin="center center" transition="slide-y-transition" offset-y nudge-left="285px">
          <template v-slot:activator="{ on:menu, attrs }">
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on:tooltip }">
                <v-btn class="signing_btn" @click="openSigning" icon v-bind="attrs" v-on="{...tooltip,...menu}">
                  <v-icon>mdi-history</v-icon>
                </v-btn>
              </template>
              <span>{{$t('menu.tooltips.signing')}}</span>
            </v-tooltip>
          </template>
          <fichaje-menu  :open="isOpenSigning" :user="user" ></fichaje-menu>
        </v-menu>
        <v-divider  class="mx-4" vertical></v-divider>


        <div max-height="30px" class="px-0 justify-end avatar_icon" max-width="800px" style="margin-bottom: 10px">
          <v-menu v-model="isMyAccountOpened" :close-on-content-click="false"  transition="slide-y-transition" offset-y>
            <template v-slot:activator="{ on, attrs }">
              <v-list-item class="px-0 mx-0" v-bind="attrs" v-on="on" @click="openMyAccount">
                <v-list-item-avatar left class="mx-0 px-0">
                  <v-badge bordered bottom color="green" dot offset-x="10" offset-y="10">
                    <v-icon large @click="openMyAccount">mdi-account</v-icon>
                  </v-badge>
                </v-list-item-avatar>
                <v-list-item-content style="max-width:250px" class="userData">
                  <v-list-item-title class="mx-2 pa-0">{{user.nombre }} {{user.primerApellido}} {{user.segundoApellido }}</v-list-item-title>
                  <v-list-item-subtitle  class="mx-2 pa-0">{{ user.email }}</v-list-item-subtitle>
                </v-list-item-content>
              </v-list-item>
            </template>
            <perfil :open="isMyAccountOpened" @closeMyAccount="closeMyAccount" />
          </v-menu>
        </div>
        <v-tooltip content-class="custom-tooltip" bottom class="text-no-wrap">
          <template v-slot:activator="{ on, attrs }">
            <v-btn class="logOut" icon @click="logout()" v-bind="attrs" v-on="on">
              <v-icon>mdi-logout-variant</v-icon>
            </v-btn>
          </template>
          <span>{{$t('menu.tooltips.logOut')}}</span>
        </v-tooltip>



        <v-menu  :close-on-content-click="false" transition="slide-y-transition"  content-class="menu-barraSuperior" nudge-right >
          <template v-slot:activator="{ on: menu, attrs }">
            <v-btn v-bind="attrs" v-on="{ ...menu}" class="menuMovil" @click="closeComponentes" icon>
              <v-icon>mdi-dots-vertical</v-icon>
            </v-btn>
          </template>



          <v-list class="close_list" >
            <v-list-item v-for="(item, index) in menuMovil" :key="index" @click="openMyAccountMini(item.title)">
              <v-list-item-icon class="pl-1 pr-0" ><v-icon color="iconColor">{{item.icon}}</v-icon></v-list-item-icon>
              <v-list-item-title>{{item.title}}</v-list-item-title>
            </v-list-item>
          </v-list>



          <perfil :open="isMyAccountOpenedMini" />
          <fichaje-menu  :open="isOpenSigning" :user="user"></fichaje-menu>


        </v-menu>






      </v-toolbar-items>
    </v-app-bar>
    <v-toolbar-items bottom >
      <template v-slot:activator="{ on, attrs }">
        <v-btn icon class="menuMovil" v-bind="attrs" v-on="on">
          <v-icon>mdi-dots-vertical</v-icon>
        </v-btn>
      </template>
      <span>{{$t('menu.tooltips.logOut')}}</span>
    </v-toolbar-items>
  </div>
</template>

<script>

import Perfil from "@/components/Perfil";
import FichajeMenu from "@/components/FichajeMenu";
export default {
  components: {
    Perfil,
    FichajeMenu
  },
  props:{
    menu:{type: Array, required: true},
    mini: { type: Boolean },
    user:{type:Object, required: true}
  },
  data () {
    return {
      themeSwitch: false,

      isMyAccountOpened:false,
      isMyAccountOpenedMini:false,

      isOpenSigning:false,

      menuMovil: [
        {title: "Perfil", icon:'mdi-account' },
        {title: "Fichaje", icon:'mdi-history'},
       /* {title: "Notificaciones", icon:'mdi-bell-outline'},
        {title: "Mensajes",icon:'mdi-email-outline'},

        */
        {title: "Cerrar sesión", icon: "mdi-logout-variant"}
      ]
    }
  },
  computed:{
    isDarkTheme(){
      return this.$vuetify.theme.dark
    },
  },
  methods: {
    toHome() {
      this.$router.push('/intranet/inicio').catch(()=>{});
    },
    themeChange(){
      this.$vuetify.theme.dark = !this.$vuetify.theme.dark

    },
    logout() {
      this.$vuetify.theme.dark=false
      this.$router.push('/')
    },
    miniSwitch(){
      this.$emit('miniSwitch')
    },
    // My accounts Settings
    openMyAccount() {
      this.isMyAccountOpened = true

    },
    // Close my accounts Settings
    closeMyAccount() {
      this.isMyAccountOpened = false
    },
    openSigning(){
      this.isOpenSigning = true
    },
    // My accounts Settings
    openMyAccountMini(item) {
      if(item === 'Perfil'){
        this.isMyAccountOpenedMini = !this.isMyAccountOpenedMini
        this.isOpenSigning = false
      }else if(item === 'Fichaje'){
        this.isOpenSigning = !this.isOpenSigning
        this.isMyAccountOpenedMini = false
      }else if(item === 'Cerrar sesión'){
        this.logout()
      }
    },
    closeComponentes(){
      this.isMyAccountOpenedMini = false
      this.isOpenSigning = false
    },
    goTo (link) {
      window.open(link)
    },

  }
}
</script>

<style lang="scss">
.v-list-item__title {
  font-size: 15px !important;
}
.v-list-group__header__append-icon {
  min-width: 0 !important;
}
.v-list-item__icon i {
  color: white !important;
}
@media (min-width: 945px) {
  .v-image.v-responsive.logoMini {
    display : none
  }
}
@media (max-width: 945px) {
  .v-image.v-responsive.logoFull {
    display : none
  }
  .v-list-item__content.userData{
    display : none
  }
}
.v-list--dense .v-list-item .v-list-item__title{
  padding-left: 16px;
}
</style>