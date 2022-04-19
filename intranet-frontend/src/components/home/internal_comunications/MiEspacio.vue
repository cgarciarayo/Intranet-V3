<template>
  <v-card class="mt-6 pt-2 pb-0 px-0"  elevation="1" color="background2">
    <v-row>
      <h2 class="pl-10 py-3 mx-5" ><span>Mi </span><span> Espacio </span></h2></v-row>
    <v-row>
      <p class="pl-10 mx-5">Empieza de manera rápida y sencilla</p>
    </v-row>
    <v-row no-gutters justify="center" class="pl-10 pr-10 mt-0 pb-10">
      <v-col cols="12" sm="3" class="my-5">
        <v-card class="my-0 px-0 mx-6 py-0 rounded-lg d-flex flex-column" color="background1" height="100%">
          <v-row class="justify-center">
            <v-sparkline auto-draw :value="value" :smooth="16" :line-width="3" stroke-linecap="round" :gradient="['#026FC1']"
                         class="px-5"></v-sparkline>
          </v-row>
          <v-row class="justify-center mt-n4" >
            <h3 class="pb-0 px-3" align="center">IA</h3>
          </v-row>
          <v-row class="justify-center">
            <p class="pt-0 mt-0 mb-2 px-3" align="center">Status sobre mi IA</p>
          </v-row>
          <v-spacer></v-spacer>
          <v-card-actions class="max-0 px-0 pb-0 justify-end">
            <v-row class="ma-0 pa-0 group">
              <v-col cols="12" sm="6" class="columnasIAs rounded-bl-lg px-2" @click="openIAMenu" align="center">
                <v-icon x-small class="px-2 pb-0" color="iconColor"> mdi-square</v-icon>
                <v-text>Mi IA</v-text>
                <v-icon class="px-2" small color="iconColor">mdi-chevron-down</v-icon>
              </v-col>
              <v-col cols="12" sm="6" class=" pb-0 px-0 rounded-br-lg columnasIAs" align="center">
                <v-icon x-small class="px-2" color="iconColor"> mdi-square</v-icon>
                <v-text>Pendiente</v-text>
              </v-col>
            </v-row>
          </v-card-actions>
        </v-card>
      </v-col>
      <v-col cols="12" sm="3" class="my-5">
        <v-card class="my-0 px-0 mx-6 py-0 rounded-lg d-flex flex-column" color="background1" height="100%">
          <v-spacer></v-spacer>
            <h3 class="py-2" align="center">{{$t("documents.title") }}</h3>
            <p class="pt-0 mt-0 mb-2" align="center">{{$t("documents.subtitle") }}</p>
          <v-spacer></v-spacer>
          <v-card-actions class="max-0 px-0 pb-0 justify-end">
          <v-row class="ma-0 pa-0 group">
            <v-col cols="12" sm="6" class="px-0 rounded-bl-lg columnasIAs" align="center" @click="goTo(conciliationMeasures)">
              <v-icon x-small class="px-2 pb-0" color="iconColor" > mdi-square</v-icon>
              <v-text>{{$t("documents.options.conciliationMeasures") }}</v-text>
            </v-col>
            <v-col cols="12" sm="6" class=" px-0 pb-0 rounded-br-lg columnasIAs"  align="center" @click="goTo(calendar)">
              <v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon>
              <v-text>{{$t("documents.options.calendar") }}</v-text>
            </v-col>
          </v-row>
          </v-card-actions>
        </v-card>
      </v-col>
      <v-col cols="12" sm="3" class="my-5">
        <v-card class="my-0 px-0 mx-6 py-0 rounded-lg d-flex flex-column" color="background1" height="100%">
          <v-spacer></v-spacer>
            <h3 class="py-2" align="center">Vacaciones</h3>
            <p class="pt-0 mt-0 mb-2" align="center">Solicita tus días libres</p>
          <v-spacer></v-spacer>
          <v-card-actions class="max-0 px-0 pb-0 justify-end">
          <v-row class="ma-0 pa-0 group">
            <v-col cols="12" sm="6" class="pb-0 px-2 rounded-bl-lg columnasIAs"  align="center">
              <v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon>
              <v-text>Pendientes</v-text>
            </v-col>
            <v-col cols="12" sm="6" class=" px-2 rounded-br-lg columnasIAs"  align="center">
              <v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon>
              <v-text>Próximos días</v-text>
            </v-col>
          </v-row>
          </v-card-actions>
        </v-card>
      </v-col>
      <v-col cols="12" sm="3" class="my-5">
        <v-card class="my-0 px-0 mx-6 py-0 rounded-lg d-flex flex-column" color="background1" height="100%">
          <v-spacer></v-spacer>
          <v-container class="justify-end">
            <h3 class="py-2 justify-end" align="center">Solicitudes</h3>
            <p class="pt-0 mt-0 mb-2 justify-end" align="center">Personaliza tu área</p>
          </v-container>
          <v-spacer></v-spacer>
          <v-card-actions class="max-0 px-0 pb-0 justify-end">
            <v-row class="ma-0 pa-0 group">
              <v-col cols="12" sm="6" class="pb-0 px-2 rounded-bl-lg columnasIAs"  align="center">
                <v-icon x-small class="px-1" color="iconColor" > mdi-square</v-icon>
                <v-text>Personales</v-text>
                <v-icon class="px-0" small color="iconColor">mdi-chevron-down</v-icon>
              </v-col>
              <v-col cols="12" sm="6" class=" px-2 rounded-br-lg columnasIAs"  align="center">
                <v-icon x-small class="px-2" color="iconColor" > mdi-square</v-icon>
                <v-text>Permisos FS</v-text>
              </v-col>
            </v-row>
          </v-card-actions>
        </v-card>
      </v-col>
    </v-row>
  </v-card>
</template>

<script>

import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {gestionarErrores} from "@/mixins/gestionAvisos";
import {comunicacionService} from "@/services/comunicacion/comunicacion.service";

export default {
  name: 'miEspacio',
  data () {
    return {
      value: [0,10,5,3, 10, 15, 5, 0, 9, 0],
      iAMenu:false,
      user:[],
      calendar:'',
      conciliationMeasures:'',
      documents:[],
    }
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    }
  },
  methods:{
    openIAMenu(){
      this.iAMenu =true
    },
    getDocuments(){
      const originView = 'home'
      comunicacionService.getDocuments(originView)
          .then((response) => {
            this.documents = response.data
          })
      .finally(()=>{
          this.calendar=this.documents[2].url
          this.conciliationMeasures=this.documents[6].url
      })
    },
    goTo (link) {
      window.open(link,'_blank')
    },
  },
  created() {
      empleadosService.getUserLoggedIn()
          .then((response) => {
            this.user = response.data

          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    this.getDocuments()
  }
}
</script>
<style lang="scss">
.columnasIAs{
  background-color: rgba(2, 111, 193, 0.1);
  border: solid 1px #C0BCBCBA !important;
}
</style>