<template>
  <v-app-bar app clipped-left elevation="3" min-height="86px" class="pt-3 fill-height">
      <v-app-bar-nav-icon class="ml-n2 ms-n2" @click.stop="miniSwitch" >
        <v-icon color="primary">{{ !mini ? "mdi-backburger" : "mdi-forwardburger" }}</v-icon>
      </v-app-bar-nav-icon>
      <v-toolbar-title class="pt-0 px-0 mx-5">
        <v-img  v-if=responsiveImage :src="require('../assets/logo_fs_sinfondo.png')"
               alt="Left image" max-width="180" @click="toHome()" >
        </v-img>
        <v-img  v-else :src="require('../assets/logo_fs_sinfondo-.png')"
                alt="Left image" min-width="20" @click="toHome()" class="mx-0" >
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
        <v-divider v-if="responsiveImage" class="mx-4" vertical></v-divider>
        <v-div max-height="30px" class="px-0 justify-end" max-width="800px">
          <v-list-item class="px-0 mx-0">
            <v-list-item-avatar left class="mx-0 px-0">
              <v-badge bordered bottom color="green" dot
                       offset-x="10" offset-y="10">
                <v-icon v-if="responsiveImage" large>mdi-account</v-icon>
                <v-icon v-else>mdi-account</v-icon>
              </v-badge>
            </v-list-item-avatar>
            <v-list-item-content style="max-width:250px" v-if="responsiveImage">
              <v-list-item-title class="mx-0 pa-0">{{user.nombre }} {{user.primerApellido}} {{user.segundoApellido }}</v-list-item-title>
              <v-list-item-subtitle style="margin-right: 2px">
                {{ user.email }}
                <v-icon>mdi-menu-down</v-icon>
              </v-list-item-subtitle>
            </v-list-item-content>
          </v-list-item>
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
</template>

<script>

import FichajesOnline from "@/views/fichaje/FichajesOnline";
import informationOfInterest from '@/components/home/internal_comunications/InformationOfInterest.vue';
import { imputacionesActividadService } from '@/services/ia/imputacionesActividad.service';
export default {
  components: {
    FichajesOnline
  },
  props:{
    menu:{type: Array, required: true},
    mini: { type: Boolean },
    switchMini:{type:Function},
    logOut:{type:Function},
    goHome:{type:Function},
    user:{type:Object, required: true}
  },
  data () {
<<<<<<< HEAD
    return {
      themeSwitch: false
=======
    return {}
  },
  computed:{
    responsiveImage(){
      return (window.innerWidth >= 1264)
>>>>>>> e3717b1767dcd1a13d3c6721975e5eb3f3758c73
    }
  },
  methods: {
    /**
     * Sale de la sesión del usuario
     */
    toHome () {
      this.goHome()
    },
    miniSwitch() {
      //this.hoverableMenu = !this.hoverableMenu
      this.mini = !this.mini
      this.switchMini()
    },
    // themeChange(){
    //   this.$vuetify.theme.dark = !this.$vuetify.theme.dark
    // },
    logout() {
      this.logOut()
    },
  },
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