<template>
  <v-div>
    <v-app-bar app clipped-left elevation="3" min-height="86px" class="pt-3 fill-height" color="barTool">
      <v-app-bar-nav-icon class="ml-n2 ms-n2" @click.stop="miniSwitch" >
        <v-icon color="iconColor">{{ !mini ? "mdi-backburger" : "mdi-forwardburger" }}</v-icon>
      </v-app-bar-nav-icon>
      <v-toolbar-title class="pt-0 px-0 mx-5">
        <v-img  v-if="responsiveImage && !isDarkTheme" :src="require('../assets/logo_fs_sinfondo.png')"
                alt="Left image" max-width="180" @click="toHome()" >
        </v-img>
        <v-img  v-else-if="!responsiveImage && !isDarkTheme" :src="require('../assets/logo_fs_sinfondo-.png')"
                alt="Left image" width="20px" @click="toHome()" class="mx-0" >
        </v-img>
        <v-img  v-if="responsiveImage && isDarkTheme" :src="require('../assets/logo_fs_sinfondo_blanco.png')"
                alt="Left image" max-width="180" @click="toHome()" >
        </v-img>
        <v-img  v-else-if="!responsiveImage && isDarkTheme" :src="require('../assets/logo_fs_sinfondo_blanco-.png')"
                alt="Left image" width="20px" @click="toHome()" class="mx-0" >
        </v-img>
      </v-toolbar-title>
      <v-spacer></v-spacer>
      <v-text-field
          v-if="responsiveImage"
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
      <v-toolbar-items class="mx-2">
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
          <v-menu :close-on-content-click="false" origin="center center" transition="slide-y-transition" offset-y>
            <template v-slot:activator="{ on:menu, attrs }">
              <v-tooltip bottom>
                <template v-slot:activator="{ on:tooltip }">
                  <v-btn icon v-bind="attrs" v-on="{...tooltip,...menu}">
                    <v-icon>mdi-history</v-icon>
                  </v-btn>
                </template>
                <span>{{$t('menu.tooltips.signing')}}</span>
              </v-tooltip>
            </template>
            <fichaje-menu :user="user"></fichaje-menu>
          </v-menu>
        <v-divider v-if="responsiveImage" class="mx-4" vertical></v-divider>
        <v-div max-height="30px" class="px-0 justify-end" max-width="800px">
          <v-menu v-model="isMyAccountOpened" :close-on-content-click="false"
                   transition="slide-y-transition" origin="center center">
            <template v-slot:activator="{ on, attrs }">
              <v-list-item class="px-0 mx-0" v-bind="attrs" v-on="on">
                <v-list-item-avatar left class="mx-0 px-0">
                  <v-badge bordered bottom color="green" dot
                           offset-x="10" offset-y="10">
                    <v-icon v-if="responsiveImage" large @click="openMyAccount">mdi-account</v-icon>
                    <v-icon v-else>mdi-account</v-icon>
                  </v-badge>
                </v-list-item-avatar>
                <v-list-item-content style="max-width:250px" v-if="responsiveImage">
                  <v-list-item-title class="mx-0 pa-0">{{user.nombre }} {{user.primerApellido}} {{user.segundoApellido }}</v-list-item-title>
                  <v-list-item-subtitle style="margin-right: 2px">
                    {{ user.email }}
                    <v-icon  @click="openMyAccount">mdi-menu-down</v-icon>
                  </v-list-item-subtitle>
                </v-list-item-content>
              </v-list-item>
            </template>
            <perfil :open="isMyAccountOpened" @closeMyAccount="closeMyAccount" :user="user"/>
          </v-menu>
        </v-div>
        <v-tooltip bottom class="text-no-wrap">
          <template v-slot:activator="{ on, attrs }">
            <v-btn icon @click="logout()" v-bind="attrs" v-on="on">
              <v-icon>mdi-logout-variant</v-icon>
            </v-btn>
          </template>
          <span>{{$t('menu.tooltips.logOut')}}</span>
        </v-tooltip>
      </v-toolbar-items>
    </v-app-bar>
  </v-div>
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
      isOpenSigning:false
    }
  },
  computed:{
    responsiveImage(){
      return (window.innerWidth >= 1264)
    },
    isDarkTheme(){
      return this.$vuetify.theme.dark
    }
  },
  methods: {
    toHome() {
      this.$router.push('/intranet/inicio')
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
</style>