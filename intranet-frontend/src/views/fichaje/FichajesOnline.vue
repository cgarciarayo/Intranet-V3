<template>
  <v-dialog v-model="dialogFichajeOnline" persistent max-width="700px" hide-overlay>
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

            <v-data-table v-if = !listaVacia
                :headers="headers"
                :items="intervalosPausa"
                :footer-props="footerProps"
            >
            </v-data-table>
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
            this.getTiemposPausa()
          })
          .catch(() => {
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
            var longitud = this.intervalosPausaInicio.length
            this.intervalosPausa=[]
            for(var i = 0; i< longitud; i ++){
              this.intervalosPausa.push({fechaInicio: this.intervalosPausaInicio[i], fechaFin: this.intervalosPausaFin[i]})
            }
          })
          .catch(() => {
          })
    }
  },
  mounted() {
    this.pollData()
    this.getTiemposPausa()
  },
  beforeDestroy() {
    clearInterval(this.polling)
  }
}
</script>