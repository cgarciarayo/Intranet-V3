<template>
  <div>
    <dialog-avisos
      ref="modalDialog"
      :string="stringAviso"
      :title="titleAviso"
      :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon"
      :flag-button-cancel-or-reject="buttonAccpetOrReject"
      :flag-text-area="flagTextArea"
      :text-area-validation="textAreaValidation"
      :text-area-label="labelTextArea"
      :persistent="isPersistent"
    >
    </dialog-avisos>
    <v-app-bar app clipped-left elevation="3" min-height="86px" class="pt-3 fill-height" color="barTool">
      <v-app-bar-nav-icon class="ml-n2 ms-n2" @click.stop="miniSwitch" >
        <v-icon color="iconColor">{{ !mini ? "mdi-backburger" : "mdi-forwardburger" }}</v-icon>
      </v-app-bar-nav-icon>
      <v-toolbar-title class="pt-0 px-3 mx-2 logo-future" style="cursor: pointer">
        <v-img  v-if="!this.$vuetify.theme.dark" :src="require('../assets/logo_fs_sinfondo.png')"
                alt="Left image" min-width="150px" max-width="180px"  @click="toHome()" class="logoFull">
        </v-img>
        <v-img  v-if="!this.$vuetify.theme.dark" :src="require('../assets/logo_fs_sinfondo-.png')"
                alt="Left image" min-width="30px" max-width="30px" @click="toHome()" class="logoMini" >
        </v-img>
        <v-img  v-if="this.$vuetify.theme.dark" :src="require('../assets/logo_fs_sinfondo_blanco.png')"
                alt="Left image" min-width="150px" max-width="180px" @click="toHome()" class="logoFull" style="padding-bottom: 1%;">
        </v-img>
        <v-img  v-if="this.$vuetify.theme.dark" :src="require('../assets/logo_fs_sinfondo_blanco-.png')"
                alt="Left image" min-width="30px" max-width="30px" @click="toHome()" class="logoMini" >
        </v-img>
      </v-toolbar-title>
      <v-spacer></v-spacer>
      <v-spacer></v-spacer>

      <v-toolbar-items class="mx-2">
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
          <fichaje-menu ref="fichajeMenu" @getStatusColor="changeStatusColor" :open="isOpenSigning" :user="user" ></fichaje-menu>
        </v-menu>
        <v-divider  class="mx-4" vertical></v-divider>


        <div max-height="30px" class="px-0 justify-end avatar_icon" max-width="800px" style="margin-bottom: 10px">
          <v-menu v-model="isMyAccountOpened" :close-on-content-click="false"  transition="slide-y-transition" offset-y>
            <template v-slot:activator="{ on, attrs }">
              <v-list-item class="px-0 mx-0" v-bind="attrs" v-on="on" @click="openMyAccount">
                <v-list-item-avatar left class="mx-0 px-0">
                  <v-badge bordered bottom :color="statusColor" dot offset-x="10" offset-y="10">
                    <v-icon large @click="openMyAccount">mdi-account</v-icon>
                  </v-badge>
                </v-list-item-avatar>
                <v-list-item-content style="max-width:250px" class="userData">
                  <v-list-item-title class="mx-2 pa-0">{{user.nombre }} {{user.primerApellido}} {{user.segundoApellido }}</v-list-item-title>
                  <v-list-item-subtitle  class="mx-2 pa-0">{{ user.email }}</v-list-item-subtitle>
                </v-list-item-content>
              </v-list-item>
            </template>
            <perfil  :open="isMyAccountOpened" @closeMyAccount="closeMyAccount" />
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
          <fichaje-menu ref="fichajeMenu" @getStatusColor="changeStatusColor" :open="isOpenSigning" :user="user"></fichaje-menu>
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

import {fichajesOnlineService} from "@/services/fichaje/fichajesOnline.service";
import Perfil from "@/components/Perfil";
import FichajeMenu from "@/components/FichajeMenu";
import dialogAvisos from "@/components/Avisos/Dialog";
import { AUTH_LOGOUT } from '@/store/actions/auth';

export default {
  components: {
    Perfil,
    FichajeMenu,
    dialogAvisos 
  },
  props:{
    mini: { type: Boolean },
    user:{type:Object, required: true}
  },
  data () {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,
      
      themeSwitch: false,
      isMyAccountOpened:false,
      isMyAccountOpenedMini:false,
      statusColor: null,
      isOpenSigning:false,
      menuMovil: [
        {title: "Perfil", icon:'mdi-account' },
        {title: "Fichaje", icon:'mdi-history'},
        {title: "Cerrar sesión", icon: "mdi-logout-variant"}
      ]
    }
  },
  computed:{
    isDarkTheme(){
      document.documentElement.style.setProperty('--list-item-icon-color', this.$vuetify.theme.dark? 'white' : 'black');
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
      // execute the logout
      this.$store.dispatch(AUTH_LOGOUT, true)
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
    changeStatusColor(estadoFichaje){
      switch(estadoFichaje){
        case 0: 
          this.statusColor = 'green'
          break
        case 1:
          this.statusColor = 'yellow'
          break
        case 2:
          this.statusColor = 'red'
          break
        default:
          break
      }
    },
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      if (this.buttonYesOrNo) this.$refs.modalDialog.popUp()
    },
    getEstadoFichaje(){
      let fichaje=2
      fichajesOnlineService.statusEmpleado()
          .then((response) => {
            if (response.data == null){
              fichaje = 1
            }else{
              fichaje = response.data.acTipoFichaje.tipoFichaje
              if (fichaje>2 || fichaje===1){ //estado 2 = OFF
                this.changeStatusColor(2)
              }
              else if(fichaje===2){
                this.changeStatusColor(1) //estado 1 = pausa 
              }
              else{
                this.changeStatusColor(0)//estado 0 = ON
              }
            }
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
  },
  mounted(){
    this.getEstadoFichaje()
  }
}
</script>

<style lang="scss">
  .logo-future{
    @media (min-width: 945px) {
    .v-image.v-responsive.logoMini {
      display : none
    }
    .v-responsive__sizer{
    padding-bottom: 31.6% !important;
  }
  }
    @media (max-width: 945px) {
    .v-image.v-responsive.logoFull {
      display : none
    }
    .v-list-item__content.userData{
      display : none
    }
    .v-responsive__sizer{
    padding-bottom: 144.29% !important;
  }
  }
}

.v-list-item__title {
  font-size: 15px !important;
}
.v-list-group__header__append-icon {
  min-width: 0 !important;
}
.v-list-item__icon i {
  //color: white !important;
  color: var(--list-item-icon-color)!important;
}

.v-list--dense .v-list-item .v-list-item__title{
  padding-left: 16px;
}
</style>