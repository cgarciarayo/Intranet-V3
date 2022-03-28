<template>
    <v-card  width="475px" class="py-0 flex flex-column overflow-y-auto mainMenuScrollBarSigning" max-height="400px" max-width="350px">
        <v-list dense color="barTool">
          <v-list-item>
            <v-list-item-title>{{ $t('menu.signingMenu.status') }}</v-list-item-title>
            <v-switch color="green" input-value="false" inset dense class="pa-0">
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
            <v-list-item-title>{{$t('menu.signingMenu.connectionHour')}}:</v-list-item-title>
            <v-list-item-title class="font-weight-bold" v-text="horaConexionString" align="right"></v-list-item-title>
          </v-list-item>
          <v-list-item v-if="estadoFichaje === 0 || estadoFichaje === 1">
            <v-row>
              <v-col>
                <v-list-item-title>{{ $t('menu.signingMenu.connectionTime') }}: </v-list-item-title>
              </v-col>
              <v-col>
                <v-list-item-title v-if="normalHours" class="font-weight-bold" style="color:green" align="right">{{tiempoConexionString}}</v-list-item-title>
                <v-list-item-title v-else class="font-weight-bold mx-2" style="color:red" align="right">{{tiempoConexionString}}</v-list-item-title>
              </v-col>
            </v-row>
          </v-list-item>
          <v-list-item v-if="estadoFichaje === 1">
            <v-row>
              <v-col>
                <v-list-item-title>{{ $t('menu.signingMenu.pauseConnectionHour') }}: </v-list-item-title>
              </v-col>
              <v-col>
                <v-list-item-title class="font-weight-bold" align="right">{{horaPausaString}}</v-list-item-title>
              </v-col>
            </v-row>

          </v-list-item>
          <v-list-item v-if="estadoFichaje === 1">
            <v-row>
              <v-col>
                <v-list-item-title>{{ $t('menu.signingMenu.pauseConnectionTime') }}: </v-list-item-title>
              </v-col>
              <v-col>
                <v-list-item-title class="font-weight-bold" style="color:orange" align="right">{{tiempoPausaString}}</v-list-item-title>
              </v-col>
            </v-row>
          </v-list-item>
          <v-list-item v-if="estadoFichaje === 2">
            <v-list-item-title>{{ $t('menu.signingMenu.lastConnectionDate') }}: </v-list-item-title>
            <v-list-item-title class="font-weight-bold" align="right">{{horaConexionString}}</v-list-item-title>
          </v-list-item>
          <v-list-item v-if="estadoFichaje === 1 && intervalosPausa.length !==0" >
            <v-tooltip  left color="barTool" max-width="250px" class="ma-0 pa-0">
           <template v-slot:activator="{ on, attrs }">
                <v-list-item-title v-bind="attrs" v-on="on">{{ $t('menu.signingMenu.listConnectionPaused') }} </v-list-item-title>
             </template>
            <span class="ma-0 pa-0">
              <v-data-table dense
                            class="elevation-1"
                            hide-default-footer
                            :headers="headers"
                            :items="intervalosPausa">
              </v-data-table></span>
            </v-tooltip>
          </v-list-item>
          <v-divider  class="py-2"></v-divider>
          <v-list-item>
            <v-row>
              <v-col>
                <v-list-item-title>{{ $t('menu.signingMenu.personalStatus') }}</v-list-item-title>
              </v-col>
              <v-col align="right">
                <v-btn-toggle v-model="estadoFichaje" rounded dense class="my-0">
                  <v-btn x-small @click="saveFichajeConexion"><v-text>ON</v-text></v-btn>
                  <v-btn x-small @click="saveFichajePause"><v-icon>mdi-pause</v-icon></v-btn>
                  <v-btn x-small @click="saveFichajeDesconexion"><v-text>OFF</v-text></v-btn>
                </v-btn-toggle>
              </v-col>
            </v-row>
          </v-list-item>
        </v-list>
      <v-overlay :value="overlay">
      </v-overlay>
    </v-card>
</template>

<script>


import {fichajesOnlineService} from "@/services/fichaje/fichajesOnline.service";
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  name: "FichajeMenu.vue",
  props:{
    user:{type:Object, required: true}
  },
  computed:{
    normalHours(){
      return this.getExtraHours
    }
  },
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
      horaPausa:null,
      overlay:false,
      extraHours:false,
      intervalosPausa:[],
      intervalosPausaInicio: [],
      intervalosPausaFin:[],
      headers:[
        { text: this.$t('lPauseHours'), value: 'fechaInicio', align: 'start', with:'45%' ,filterable: false, sortable:false},
        { text: this.$t('lEndPause'), value: 'fechaFin',with:'55%',filterable: false,sortable:false }
      ],
    }
  },
  methods:{
    getExtraHours(){
      if(this.user.horasSemanales/5 > this.tiempoConexionString){
        this.extraHours=false
      }
      else{
        this.extraHours=true
      }
    },
    pollData(){
      this.polling = setInterval(()=>{
          this.getFormatTimeElapsedConnection()
          this.getFormatTimeElapsedPause()
          this.currentDateTime.setSeconds(this.currentDateTime.getSeconds()+1)
      },1000)
    },
    getTiemposPausa(){
      fichajesOnlineService.tiemposPausa()
          .then((response) => {
            this.intervalosPausaInicio= []
            this.intervalosPausaFin = []
            for(let data of response.data){
              let date = new Date(data)
              if(!this.par){
                this.intervalosPausaInicio.push(date.toLocaleTimeString(this.$t('lTimeStringFormat')))
                this.par = true;
              }else{
                this.intervalosPausaFin.push(date.toLocaleTimeString(this.$t('lTimeStringFormat')))
                this.par = false;
              }
            }
            let longitud = this.intervalosPausaInicio.length
            this.intervalosPausa=[]
            for(let i = 0; i< longitud; i ++){
              this.intervalosPausa.push({fechaInicio: this.intervalosPausaInicio[i], fechaFin: this.intervalosPausaFin[i]})
            }
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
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
      this.overlay=true
      fichajesOnlineService.newFichajeConexion()
          .then(() => {
            this.refresh()
            gestionarAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInConnectOk'))
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      .finally(()=>{
        this.overlay=false
      })
    },
    /**
     * Realiza la desconexion
     */
    saveFichajeDesconexion(){
      this.overlay=true
      fichajesOnlineService.newFichajeDesconexion()
          .then(() => {
            this.refresh()
            gestionarAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInDisconnectOk'))
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      .finally(()=>{
        this.overlay=false
      })
    },
    /**
     * Realiza la pausa de conexión
     */
    saveFichajePause(){
      this.overlay=true
      fichajesOnlineService.newFichajePausa()
          .then(() => {
            this.refresh()
            this.getTiemposPausa()
            gestionarAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInPauseOk'))
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      .finally(()=>{
        this.overlay=false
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
    this.getExtraHours()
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

<style lang="scss">

.v-data-table .v-data-table-header tr th {
  font-size: 14px !important;
}
.v-tooltip__content {
  opacity: 1 !important;
  font-size: 14px !important;
}

</style>