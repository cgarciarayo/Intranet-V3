<template>
  <div>
  <v-btn icon @click="toogleFichajeOnline">
    <v-icon v-if = "estadoFichaje === 1" large color="red darken-2">mdi-history </v-icon>
    <v-icon v-if = "estadoFichaje === 0" large color="green darken-2">mdi-history </v-icon>
    <v-icon v-if = "estadoFichaje === 2" large color="orange darken-2">mdi-history </v-icon>
  </v-btn>

  <v-dialog v-model="dialogFichajeOnline" persistent max-width="700px" hide-overlay>
      <v-card>
        <v-card-title>
          <h2> {{ $t('tTimeRegistration') }} </h2>
          <v-spacer></v-spacer>
          <v-btn
              class="button-close-dialog"
              icon
              small
              plain
              @click="closeFichajeSelection"
          >
            <v-icon>mdi-close</v-icon>
          </v-btn>
        </v-card-title>

        <v-card-actions v-if = "estadoFichaje === 1"  >
          <v-flex text-center>
            <v-btn style="margin: 10px" color="secondary" @click="closeFichajeSelection">{{ $t('bCancel')}}</v-btn>
            <v-btn style="margin: 10px" color="success" @click="saveFichajeConexion">{{ $t('bConnect')}}</v-btn>
          </v-flex>
        </v-card-actions>

        <v-card-actions v-if = "estadoFichaje === 0">
          <v-flex text-center>
            <h2> {{ $t('lConnectionTime') }}: {{getFormato()}} <v-icon large color="blue darken-2">arrow_right_alt</v-icon>{{this.tiempoConexion}}</h2>
            <v-btn style="margin: 10px" color="warning" @click="saveFichajePause">{{ $t('bPause') }}</v-btn>
            <v-btn style="margin: 10px" color="error" @click="saveFichajeDesconexion">{{ $t('bDisconnect') }}</v-btn>
          </v-flex>
        </v-card-actions>

        <v-card-actions v-if = "estadoFichaje === 2">
          <v-flex text-center>
            <h2> {{ $t('lPauseTime') }}: {{getFormatoPausa()}} <v-icon large color="blue darken-2">arrow_right_alt</v-icon>{{this.tiempoPausa}}</h2>
            <v-btn style="margin: 10px" color="success" @click="saveFichajeConexion">{{ $t('bConnect') }}</v-btn>

            <v-data-table v-if = !listaVacia
                :headers="headers"
                :items="intervalosPausa"
                :footer-props="footerProps"
                :no-data-text="$t('tNoDataAvailable')"
            >
              <template v-slot:[`footer.page-text`]="props">
                {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
              </template>
            </v-data-table>
          </v-flex>


        </v-card-actions>
      </v-card>
  </v-dialog>
  </div>
</template>

<script>

import {fichajesOnlineService} from "@/services/fichaje/fichajesOnline.service";
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  data () {
    return {
      dialogFichajeOnline:false,
      estadoFichaje: 1,
      hora: new Date(),
      horaAux: new Date(),
      horaFichaje:null,
      horaPausa:null,
      tiempoConexion: new Date(),
      polling: null,
      tiempoPausa: new Date(),
      intervalosPausa:[],
      intervalosPausaInicio: [],
      intervalosPausaFin:[],
      currentDateTime: new Date(),
      listaVacia: false,
      par: false,
      headers: [
        { text: this.$t('lPauseHours'), value: 'fechaInicio', align: 'start', width: '50%' },
        { text: this.$t('lEndPause'), value: 'fechaFin', width: '50%'  }
      ],
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, { text: this.$t('lAll'), value: -1 }]
      },
    }
  },
  methods: {
    pollData(){
      this.polling = setInterval(()=>{
        if (this.dialogFichajeOnline===true){
        this.getFormatoAux()
        this.getFormatoAuxPausa()
        this.currentDateTime.setSeconds(this.currentDateTime.getSeconds()+1)
        }
      },1000)
    },
    getFormato(){
      if(this.horaFichaje === null){
        return null
      }
      return this.horaFichaje.toLocaleTimeString(this.$t('lTimeStringFormat'))
    },
    getFormatoPausa(){
      if(this.horaPausa === null){
        return null
      }
      return this.horaPausa.toLocaleTimeString(this.$t('lTimeStringFormat'))
    },
    getFormatoAuxPausa(){{
      let tiempoAux = new Date()
      let diffAux = this.currentDateTime - this.horaPausa
      tiempoAux.setTime(0)
      tiempoAux.setHours(0)
      tiempoAux.setMinutes(0)
      tiempoAux.setSeconds(0)
      tiempoAux.setMilliseconds(diffAux)
      this.tiempoPausa = tiempoAux.toLocaleTimeString('es-ES')
    }},
    getFormatoAux(){
      let tiempoAux = new Date()
      let diffAux = this.currentDateTime - this.horaFichaje
      tiempoAux.setTime(0)
      tiempoAux.setHours(0)
      tiempoAux.setMinutes(0)
      tiempoAux.setSeconds(0)
      tiempoAux.setMilliseconds(diffAux)
      this.tiempoConexion = tiempoAux.toLocaleTimeString('es-ES')
    },
    closeFichajeSelection () {
      this.refresh()
    },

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
    saveFichajePause(){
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
    },
    getTiemposPausa(){
      fichajesOnlineService.tiemposPausa()
          .then((response) => {
            if(response.data == null){
              this.listaVacia = true;
            }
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
    getEstadoFichaje(){
      fichajesOnlineService.statusEmpleado()
          .then((response) => {
            if (response.data == null){
              this.estadoFichaje = 1
            }else{
              this.estadoFichaje = response.data.acTipoFichaje.tipoFichaje
            }
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getHoraFichaje(){
      fichajesOnlineService.lastConnection()
          .then((response) => {
            if (response.data != null){
              this.horaFichaje = new Date(response.data)
            }else{
              this.horaFichaje = null
            }
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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
    refresh(){
      this.dialogFichajeOnline = false
      this.getEstadoFichaje()
      this.getHoraFichaje()
      this.getHoraPausa()
      this.getDatabaseCurrentTimestamp()
    },
    toogleFichajeOnline () {
      this.dialogFichajeOnline = !this.dialogFichajeOnline;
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