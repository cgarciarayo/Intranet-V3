<template>
  <v-app-bar app clipped-left elevation="3" min-height="86px" class="pt-3  " >
    <v-app-bar-nav-icon class="ml-n2 ms-n2" @click.stop="miniSwitch" >
      <v-icon color="primary">{{ !mini ? "mdi-backburger" : "mdi-forwardburger" }}</v-icon>
    </v-app-bar-nav-icon>
    <v-toolbar-title class="pt-0 px-0 mx-5">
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
    <v-toolbar-items class="mx-5 d-flex">
      <v-tooltip bottom>
        <template v-slot:activator="{ on, attrs }">
          <v-switch
            v-bind="attrs" 
            v-on="on"
            class="globalSwitch"
            v-model="themeSwitch"
            inset
            @change="this.$vuetify.theme.dark = !this.$vuetify.theme.dark"
          >   
          </v-switch>  
          <!-- <v-btn @click="darkThemeOn()" icon v-bind="attrs" v-on="on">
            <v-icon>mdi-compare</v-icon>
          </v-btn> -->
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
      <v-div max-height="30px" class="px-2 justify-end" max-width="800px">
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
    return {
      themeSwitch: false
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