<template>
  <v-dialog
      v-model="dialogFichajeOnline"
      max-width="1500px"
      hide-overlay
      transition="dialog-bottom-transition">
    <div>
      <v-card>
        <div class="mt-5 pl-5" v-if=this.pageTitle>
          <h1>{{this.pageTitle}}</h1>
        </div>

        <v-card-title>
            <h3> {{ $t('tTimeRegistration') }} </h3>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>

        <v-card-actions v-if = estadoFichaje >

          <v-spacer></v-spacer>
          <v-btn color="secondary" @click="closeFichajeSelection">{{ $t('bCancel') }}</v-btn>
          <v-btn color="success" @click="saveFichaje">{{ $t('bConnect') }}</v-btn>
          <v-spacer></v-spacer>
        </v-card-actions>

        <v-card-actions v-if = !estadoFichaje>

          <v-card-title>
            <br>
            <v-spacer></v-spacer>
            <h3> {{ $t('lConnectionTime') }}: {{getFormato(hora)}} <v-icon large color="blue darken-2">arrow_right_alt</v-icon> {{ secondsToString(tiempoConexion)}} </h3>
          </v-card-title>

          <v-spacer></v-spacer>
          <v-btn color="secondary" @click="closeFichajeSelection">{{ $t('bCancel') }}</v-btn>
          <v-btn color="error" @click="saveFichaje">{{ $t('bDisconnect') }}</v-btn>

          <v-spacer></v-spacer>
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
      tiempoConexion: new Date()
    }
  },
  methods: {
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
  beforeUpdate () {
    this.horaConexion()
    this.tiempoTranscurrido()
    this.getFormato()
    this.getFormatoAux()
    this.secondsToString()
  }
}
</script>