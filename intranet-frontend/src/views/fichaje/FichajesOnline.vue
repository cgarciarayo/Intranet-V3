<template>
  <v-dialog
      v-model="dialogFichajeOnline"
      max-width="600px"
      hide-overlay
      >
    <div>
      <v-card>
        <v-card-title s>
            <h2> {{ $t('tTimeRegistration') }} </h2>
        </v-card-title>

        <v-card-actions v-if = estadoFichaje >
          <v-flex text-center>
            <v-btn style="margin: 10px" color="secondary" @click="closeFichajeSelection">{{ $t('bCancel')}}</v-btn>
            <v-btn style="margin: 10px" color="success" @click="saveFichaje">{{ $t('bConnect')}}</v-btn>
          </v-flex>
        </v-card-actions>

        <v-card-actions v-if = !estadoFichaje>
          <v-flex text-center>
            <h2> {{ $t('lConnectionTime') }}: {{getFormato()}} <v-icon large color="blue darken-2">arrow_right_alt</v-icon>{{this.tiempoConexion}}</h2>
            <v-btn style="margin: 10px" color="secondary" @click="closeFichajeSelection">{{ $t('bCancel') }}</v-btn>
            <v-btn style="margin: 10px" color="error" @click="saveFichaje">{{ $t('bDisconnect') }}</v-btn>
          </v-flex>
        </v-card-actions>
      </v-card>
    </div>
  </v-dialog>
</template>

<script>

import {fichajesOnlineService} from "@/services/fichaje/fichajesOnline.service";
import moment from 'moment';

export default {
  props: {
    dialogFichajeOnline: {
      type: Boolean,
      default: false
    },
    estadoFichaje:{
      type: Boolean,
      default: false
    },
    horaFichaje:{
      type: String,
      default: null
    },
  },
  data () {
    return {
      hora: new Date(),
      horaAux: new Date(),
      tiempoConexion: new Date(),
      polling: null,
      tiempo: new Date()
    }
  },
  methods: {
    pollData(){
      this.polling = setInterval(()=>{
        this.getFormatoAux()
      },1000)
    },
    getFormato(){
      return moment(this.horaFichaje).format('HH:mm:ss a')
    },
    getFormatoAux(tiempo){
      tiempo = moment(new Date ()).format('MM/DD/YYYY HH:mm:ss a')
      this.tiempoConexion = moment.utc(moment(tiempo,'MM/DD/YYYY HH:mm:ss a').diff(moment(this.horaFichaje,'MM/DD/YYYY HH:mm:ss a'))).format('HH:mm:ss ')
    },
    closeFichajeSelection () {
      this.$emit('close')
    },
    saveFichaje(){
      fichajesOnlineService.newFichaje()
          .then(() => {
          this.$emit('close')
          })
            .catch(() => {
            })
    },
  },
  mounted() {
    this.pollData()
  },
  beforeDestroy() {
    clearInterval(this.polling)
  }
}
</script>