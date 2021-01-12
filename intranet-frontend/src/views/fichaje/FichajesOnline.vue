<template>
  <v-dialog
      v-model="dialogFichajeOnline"
      max-width="550px"
      hide-overlay
      >
    <div>
      <v-card>
        <div v-if=this.pageTitle>
          <h1>{{this.pageTitle}}</h1>
        </div>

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
            <h2> {{ $t('lConnectionTime') }}: {{getFormato(hora)}} <v-icon large color="blue darken-2">arrow_right_alt</v-icon> {{ secondsToString(tiempoConexion)}} </h2>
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
  },
  data () {
    return {
      hora: new Date(),
      tiempoConexion: new Date(),
      polling: null
    }
  },
  methods: {
    pollData(){
      this.polling = setInterval(()=>{
        this.horaConexion()
        this.tiempoTranscurrido()
        this.getFormato()
        this.getFormatoAux()
        this.secondsToString()
      },1000)
    },
    getFormato(hora){
      return moment(hora).format('h:mm:ss a')
    },
    getFormatoAux(tiempoConexion){
      return moment(tiempoConexion).format('h:mm:ss a')
    },
    closeFichajeSelection () {
      this.$emit('close')
    },
    saveFichaje(){
      fichajesOnlineService.newfichaje()
          .then(() => {
          this.$emit('close')
          })
            .catch(() => {
            })
    },
    horaConexion(){
      fichajesOnlineService.horaEmpleado()
          .then((response) => {
            this.hora = response.data
          })
          .catch(() => {
          })
    },
    tiempoTranscurrido(){
      fichajesOnlineService.tiempoConexion()
          .then((response) => {
            this.tiempoConexion = response.data
          })
          .catch(() => {
          })
    },
    secondsToString(tiempoConexion) {
      let hour;
      hour = Math.floor(tiempoConexion / 3600);
      hour = (hour < 10)? '0' + hour : hour;
      let minute;
      minute = Math.floor((tiempoConexion / 60) % 60);
      minute = (minute < 10)? '0' + minute : minute;
      second = tiempoConexion % 60;
      let second;
      second = (second < 10)? '0' + second : second;
      return hour + ':' + minute + ':' + second;
    },
  },

  computed:{
    pageTitle: function () {
      return this.$route.meta.title
    }
  },
  created() {
    this.pollData()
  },
  beforeDestroy() {
    clearInterval(this.polling)
  }
}
</script>