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
import moment from "moment";
import {gestionarErrores} from "@/mixins/gestionAvisos";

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
    getFormatoAuxPausa(){{
      let tiempoAux = moment(new Date ()).format('MM/DD/YYYY HH:mm:ss a')
      this.tiempoPausa = moment.utc(moment(tiempoAux,'MM/DD/YYYY HH:mm:ss a').diff(moment(this.horaPausa,'MM/DD/YYYY HH:mm:ss a'))).format('HH:mm:ss ')

    }},
    getFormatoAux(){
      let tiempoAux = moment(new Date ()).format('MM/DD/YYYY HH:mm:ss a')
      this.tiempoConexion = moment.utc(moment(tiempoAux,'MM/DD/YYYY HH:mm:ss a').diff(moment(this.horaFichaje,'MM/DD/YYYY HH:mm:ss a'))).format('HH:mm:ss ')
    },
    closeFichajeSelection () {
      this.refresh()
    },

    saveFichajeConexion(){
      fichajesOnlineService.newFichajeConexion()
          .then(() => {
            this.refresh()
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
              if(!this.par){
                this.intervalosPausaInicio.push(moment(data).format('HH:mm:ss a'))
                this.par = true;
              }else{
                this.intervalosPausaFin.push(moment(data).format('HH:mm:ss a'))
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
      fichajesOnlineService.horaEmpleado()
          .then((response) => {
            this.horaFichaje = moment(String(response.data)).format('MM/DD/YYYY hh:mm:ss a')
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getHoraPausa(){
      fichajesOnlineService.horaPausa()
          .then((response) => {
            this.horaPausa = moment(String(response.data)).format('MM/DD/YYYY hh:mm:ss a')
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
    },
    toogleFichajeOnline () {
      this.dialogFichajeOnline = !this.dialogFichajeOnline;
    },
  },
  mounted() {
    this.pollData()
    this.getTiemposPausa()
    this.getEstadoFichaje()
    this.getHoraFichaje()
    this.getHoraPausa()
  },
  beforeDestroy() {
    clearInterval(this.polling)
  }
}
</script>