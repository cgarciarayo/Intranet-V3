<template>
    <v-card width="400px" class="py-0">
      <v-card-text>
        <v-list dense>
          <v-list-item>
            <v-list-item-title>{{ $t('menu.signingMenu.status') }}</v-list-item-title>
            <v-switch color="#51b44e" input-value="false" inset>
            </v-switch>
          </v-list-item>
          <v-divider class="py-2"></v-divider>
          <v-list-item>
            <v-list-item-icon>
              <v-icon v-if = "estadoFichaje === 2"  color="red darken-2">mdi-history </v-icon>
              <v-icon v-if = "estadoFichaje === 0"  color="green darken-2">mdi-history </v-icon>
              <v-icon v-if = "estadoFichaje === 1"  color="orange darken-2">mdi-history </v-icon>
            </v-list-item-icon>
            <v-list-item-title class="font-weight-bold">{{ $t('menu.signingMenu.title') }}</v-list-item-title>
          </v-list-item>
          <v-list-item v-if="estadoFichaje === 0 || estadoFichaje === 1">
            <v-list-item-title>{{ $t('menu.signingMenu.connectionHour') }}: </v-list-item-title>
            <v-list-item-title class="font-weight-bold">{{horaConexionString}}</v-list-item-title>
          </v-list-item>
          <v-list-item v-if="estadoFichaje === 0 || estadoFichaje === 1">
            <v-list-item-title>{{ $t('menu.signingMenu.connectionTime') }}: </v-list-item-title>
            <v-list-item-title class="font-weight-bold">{{tiempoConexionString}}</v-list-item-title>
          </v-list-item>
          <v-list-item v-if="estadoFichaje === 1">
            <v-list-item-title>{{ $t('menu.signingMenu.pauseConnectionHour') }}: </v-list-item-title>
            <v-list-item-title class="font-weight-bold">{{horaPausaString}}</v-list-item-title>
          </v-list-item>
          <v-list-item v-if="estadoFichaje === 1">
            <v-list-item-title>{{ $t('menu.signingMenu.pauseConnectionTime') }}: </v-list-item-title>
            <v-list-item-title class="font-weight-bold">{{tiempoPausaString}}</v-list-item-title>
          </v-list-item>
          <v-list-item v-if="estadoFichaje === 2">
            <v-list-item-title>{{ $t('menu.signingMenu.lastConnectionDate') }}: </v-list-item-title>
            <v-list-item-title class="font-weight-bold">{{horaConexionString}}</v-list-item-title>
          </v-list-item>
          <v-divider  class="py-2"></v-divider>
          <v-list-item>
            <v-row>
              <v-col>
                <v-list-item-title>{{ $t('menu.signingMenu.personalStatus') }}</v-list-item-title>
              </v-col>
              <v-col>
                <v-btn-toggle v-model="estadoFichaje" rounded dense>
                  <v-btn small @click="saveFichajeConexion"><v-text>ON</v-text></v-btn>
                  <v-btn small @click="saveFichajePause"><v-icon>mdi-pause</v-icon></v-btn>
                  <v-btn small @click="saveFichajeDesconexion"><v-text>OFF</v-text></v-btn>
                </v-btn-toggle>
              </v-col>
            </v-row>
          </v-list-item>
        </v-list>
      </v-card-text>
    </v-card>
</template>

<script>


import {fichajesOnlineService} from "@/services/fichaje/fichajesOnline.service";
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  name: "FichajeMenu.vue",
  data(){
    return{
      currentDateTime:'',
      horaConexion:'',
      tiempoConexionString:'',
      horaConexionString:'',
      estadoFichaje:1,
      tiempoPausaString:'',
      horaPausaString:'',
      polling: null,
      horaPausa:null
    }
  },
  methods:{
    pollData(){
      this.polling = setInterval(()=>{
          this.getFormatTimeElapsedConnection()
          this.getFormatTimeElapsedPause()
          this.currentDateTime.setSeconds(this.currentDateTime.getSeconds()+1)
      },1000)
    },
    /**
     * Obtiene la fecha del servidor
     */
    getDatabaseCurrentTimestamp(){
      fichajesOnlineService.getDatabaseCurrentTimestamp()
          .then((response) => {
            this.currentDateTime = new Date(response.data)
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    /**
     * Obtiene la fecha del último fichaje
     */
    getHoraFichaje(){
      fichajesOnlineService.lastConnection()
          .then((response) => {
            if (response.data != null){
              this.horaConexion = new Date(response.data)
            }else{
              this.horaConexion = null
            }
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      .finally(()=>{
        this.getFormatTimeElapsedConnection()
      })
    },
    getHoraPausa(){
      fichajesOnlineService.lastPausa()
          .then((response) => {
            if (response.data != null){
              this.horaPausa = new Date(response.data)
            }else{
              this.horaPausa = null
            }
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getFormatTimeElapsedPause(){
      let tiempoAux = new Date()
      let diffDateTime = this.currentDateTime - this.horaPausa
      tiempoAux.setTime(0)
      tiempoAux.setHours(0)
      tiempoAux.setMinutes(0)
      tiempoAux.setSeconds(0)
      tiempoAux.setMilliseconds(diffDateTime)

      let daysElapsed = Math.floor(diffDateTime / (1000 * 60 * 60 * 24))
      daysElapsed = parseInt(daysElapsed)

      if (daysElapsed >= 1){
        this.tiempoPausaString = daysElapsed + "d " + tiempoAux.getHours() +"h " + tiempoAux.getMinutes() + "m " +
            tiempoAux.getSeconds() + "s"
        this.horaPausaString = this.horaPausa.toLocaleDateString(this.$t('lDateStringFormat')) + " " +
            this.horaPausa.toLocaleTimeString(this.$t('lTimeStringFormat'))
      }else {
        this.tiempoPausaString = tiempoAux.getHours() +"h " + tiempoAux.getMinutes() + "m " +
            tiempoAux.getSeconds() + "s"
        this.horaPausaString = this.horaPausa.toLocaleTimeString(this.$t('lTimeStringFormat'))
      }
    },
    /**
     * Calcula el tiempo trascurrido durante el fichaje
     */
    getFormatTimeElapsedConnection(){
      let tiempoAux = new Date()
      let diffDateTime = this.currentDateTime - this.horaConexion
      tiempoAux.setTime(0)
      tiempoAux.setHours(0)
      tiempoAux.setMinutes(0)
      tiempoAux.setSeconds(0)
      tiempoAux.setMilliseconds(diffDateTime)

      let daysElapsed = Math.floor(diffDateTime / (1000 * 60 * 60 * 24))
      daysElapsed = parseInt(daysElapsed)

      if (daysElapsed >= 1){
        this.tiempoConexionString = daysElapsed + "d " + tiempoAux.getHours() +"h " + tiempoAux.getMinutes() + "m " +
            tiempoAux.getSeconds() + "s"
        this.horaConexionString = this.horaConexion.toLocaleDateString(this.$t('lDateStringFormat')) + " " +
            this.horaConexion.toLocaleTimeString(this.$t('lTimeStringFormat'))
      }else {
        this.tiempoConexionString = tiempoAux.getHours() +"h " + tiempoAux.getMinutes() + "m " +
            tiempoAux.getSeconds() + "s"
        this.horaConexionString = this.horaConexion.toLocaleTimeString(this.$t('lTimeStringFormat'))
      }
    },
    getEstadoFichaje(){
      let fichaje=2
      fichajesOnlineService.statusEmpleado()
          .then((response) => {
            if (response.data == null){
              fichaje = 1
            }else{
              fichaje = response.data.acTipoFichaje.tipoFichaje
              if (fichaje>2 || fichaje===1){
                this.estadoFichaje =2
              }
              else if(fichaje===2){
                this.estadoFichaje=1
              }
              else{
                this.estadoFichaje=0
              }
            }
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    /**
     * Realiza la conexión
     */
    saveFichajeConexion(){
      fichajesOnlineService.newFichajeConexion()
          .then(() => {
            this.refresh()
            gestionarAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInConnectOk'))
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    /**
     * Realiza la desconexion
     */
    saveFichajeDesconexion(){
      fichajesOnlineService.newFichajeDesconexion()
          .then(() => {
            this.refresh()
            gestionarAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInDisconnectOk'))
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    /**
     * Realiza la pausa de conexión
     */
    saveFichajePause(){
      fichajesOnlineService.newFichajePausa()
          .then(() => {
            this.refresh()
            gestionarAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInPauseOk'))
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    refresh(){
      this.getEstadoFichaje()
      this.getHoraFichaje()
      this.getHoraPausa()
      this.getDatabaseCurrentTimestamp()
    },
  },
  mounted() {
    this.pollData()
    this.getTiemposPausa()
    this.getEstadoFichaje()
    this.getHoraFichaje()
    this.getHoraPausa()
    this.getDatabaseCurrentTimestamp()
  },
  beforeDestroy() {
    clearInterval(this.polling)
  }
}
</script>

<style scoped>

</style>