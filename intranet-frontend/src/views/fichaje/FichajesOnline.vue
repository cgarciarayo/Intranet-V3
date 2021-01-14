<template>
  <v-dialog v-model="dialogFichajeOnline" max-width="600px" hide-overlay>
      <v-card>
        <v-card-title>
            <h2> {{ $t('tTimeRegistration') }} </h2>
        </v-card-title>

        <v-card-actions v-if = "estadoFichaje == 1"  >
          <v-flex text-center>
            <v-btn style="margin: 10px" color="secondary" @click="closeFichajeSelection">{{ $t('bCancel')}}</v-btn>
            <v-btn style="margin: 10px" color="success" @click="saveFichajeConexion">{{ $t('bConnect')}}</v-btn>
          </v-flex>
        </v-card-actions>

        <v-card-actions v-if = "estadoFichaje == 0">
          <v-flex text-center>
            <h2> {{ $t('lConnectionTime') }}: {{getFormato()}} <v-icon large color="blue darken-2">arrow_right_alt</v-icon>{{this.tiempoConexion}}</h2>
            <v-btn style="margin: 10px" color="warning" @click="saveFichajePause">{{ $t('bPause') }}</v-btn>
            <v-btn style="margin: 10px" color="error" @click="saveFichajeDesconexion">{{ $t('bDisconnect') }}</v-btn>
          </v-flex>
        </v-card-actions>

        <v-card-actions v-if = "estadoFichaje == 2">
          <v-flex text-center>
            <h2> {{ $t('lPauseTime') }}: {{getFormatoPausa()}} <v-icon large color="blue darken-2">arrow_right_alt</v-icon>{{this.tiempoPausa}}</h2>
            <v-btn style="margin: 10px" color="success" @click="saveFichajeConexion">{{ $t('bConnect') }}</v-btn>
            <v-btn style="margin: 10px" color="error" @click="saveFichajeDesconexion">{{ $t('bDisconnect') }}</v-btn>
          </v-flex>
        </v-card-actions>
      </v-card>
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
      type: Number,
      default: 0
    },
    horaFichaje:{
      type: String,
      default: null
    },
    horaPausa:{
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
      tiempo: new Date(),
      tiempoAux: new Date(),
      tiempoPausa: new Date(),
    }
  },
  methods: {
    pollData(){
      this.polling = setInterval(()=>{
        this.getFormatoAux()
        this.getFormatoAuxPausa()
      },1000)
    },
    getFormato(){
      return moment(this.horaFichaje).format('HH:mm:ss a')
    },
    getFormatoPausa(){
      return moment(this.horaPausa).format('HH:mm:ss a')
    },
    getFormatoAuxPausa(tiempoAux){{
      tiempoAux = moment(new Date ()).format('MM/DD/YYYY HH:mm:ss a')
      this.tiempoPausa = moment.utc(moment(tiempoAux,'MM/DD/YYYY HH:mm:ss a').diff(moment(this.horaPausa,'MM/DD/YYYY HH:mm:ss a'))).format('HH:mm:ss ')

    }},
    getFormatoAux(tiempo){
      tiempo = moment(new Date ()).format('MM/DD/YYYY HH:mm:ss a')
        this.tiempoConexion = moment.utc(moment(tiempo,'MM/DD/YYYY HH:mm:ss a').diff(moment(this.horaFichaje,'MM/DD/YYYY HH:mm:ss a'))).format('HH:mm:ss ')
    },
    closeFichajeSelection () {
      this.$emit('close')
    },
    closePause () {
      this.$emit('closePausa')
    },
    saveFichajeConexion(){
      fichajesOnlineService.newFichajeConexion()
          .then(() => {
          this.$emit('close')
          })
            .catch(() => {
            })
    },
    saveFichajeDesconexion(){
      fichajesOnlineService.newFichajeDesconexion()
          .then(() => {
            this.$emit('close')
          })
          .catch(() => {
          })
    },
    saveFichajePause(){
      fichajesOnlineService.newFichajePausa()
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