<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <v-card v-if="open"  class="py-0 flex flex-column overflow-y-auto" max-height="400px" max-width="350px" :class="{SigningScrollBarDark: isDark, SigningScrollBarLight: !isDark}">

        <v-list dense color="barTool">
          <!-- <v-list-item>
            <v-list-item-title>{{ $t('menu.signingMenu.status') }}</v-list-item-title>
            <v-switch color="green" input-value="false" inset dense class="pa-0" v-model="conectado" disabled>
            </v-switch>
          </v-list-item> -->
          <!-- <v-divider class="py-2"></v-divider> -->
          <v-list-item>
            <v-list-item-title>{{ $t('menu.signingMenu.status') }}</v-list-item-title>
              <v-avatar v-if="estadoFichaje === 0" size=20 color="green darken-2" ></v-avatar>
              <v-avatar v-if="estadoFichaje === 1" size=20 color="orange darken-2" ></v-avatar>
              <v-avatar v-if="estadoFichaje === 2" size=20 color=grey ></v-avatar>
          </v-list-item>
          <v-list-item style="left:10px">
            <v-list-item-icon>
              <v-icon v-if = "estadoFichaje === 2"  color="red darken-2">mdi-history </v-icon>
              <v-icon v-if = "estadoFichaje === 0"  color="green darken-2">mdi-history </v-icon>
              <v-icon v-if = "estadoFichaje === 1"  color="orange darken-2">mdi-history </v-icon>
            </v-list-item-icon>
            <v-list-item-title  class="font-weight-bold">{{ $t('menu.signingMenu.title') }}</v-list-item-title>
          </v-list-item>
          <v-list-item v-if="estadoFichaje === 0 || estadoFichaje === 1">
            <v-list-item-title>{{$t('menu.signingMenu.connectionHour')}}:</v-list-item-title>
            <v-list-item-title class="font-weight-bold" align="right">{{ horaConexionString  }}</v-list-item-title>
          </v-list-item>
          <v-list-item v-if="estadoFichaje === 0 || estadoFichaje === 1">
            <v-row>
              <v-col>
                <v-list-item-title>{{ $t('menu.signingMenu.connectionTime') }}: </v-list-item-title>
              </v-col>
              <v-col>
                <v-list-item-title v-if="estadoFichaje === 0" class="font-weight-bold" style="color:green" align="right">{{tiempoConexionString}}</v-list-item-title>
                <v-list-item-title v-else-if="estadoFichaje === 1" class="font-weight-bold mx-2" style="color:orange" align="right">{{tiempoConexionString}}</v-list-item-title>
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
         
          <v-list-item v-if="estadoFichaje === 2">
            <v-list-item-title>{{ $t('menu.signingMenu.lastConnectionDate') }}: </v-list-item-title>
            <v-list-item-title class="font-weight-bold" align="right">{{horaConexionString}}</v-list-item-title>
          </v-list-item>
          <v-divider  class="py-2 my-2"></v-divider>
          <v-list-item >
            <v-row >
              <v-col class='d-flex justify-space-between'>
                <v-list-item-title>{{ $t('menu.signingMenu.personalStatus') }}</v-list-item-title>
              </v-col>
              <v-col align="right">
                <v-btn-toggle v-model="estadoFichaje" rounded dense class="my-0">
                  <v-btn x-small @click="saveFichajeConexion" :disabled="disabledConnect">ON</v-btn>
                  <v-btn v-if="isPause" x-small @click="saveFichajePause" :disabled="disabledPause"><v-icon>mdi-pause</v-icon></v-btn>
                  <v-btn v-else x-small @click="saveFichajeConexion"><v-icon>mdi-play</v-icon></v-btn>
                  <v-btn x-small @click="saveFichajeDesconexion" :disabled="disabledDisconnect">OFF</v-btn>
                </v-btn-toggle>
              </v-col>
            </v-row>
          </v-list-item>
        </v-list>
      <v-overlay :value="overlay">
      </v-overlay>
    </v-card>
  </div>
</template>

<script>


import {fichajesOnlineService} from "@/services/fichaje/fichajesOnline.service";
import dialogAvisos from "@/components/Avisos/Dialog";
import dateFormatting from "@/mixins/dateFormatting";

export default {
  name: "FichajeMenu",
  mixins:[dateFormatting],
  components:{
    dialogAvisos
  },
  props:{
    user:{type:Object, required: true},
    open:{type:Boolean}
  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    },
    normalHours(){
      return this.getExtraHours
    }
  },
  data(){
    return{
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,
      isPause: true,
      isPaused: false,
      disabledConnect: false,
      disabledDisconnect: false,
      disabledPause: false,
      currentDateTime:'',
      conexion: '',
      pausa: '',
      conexionTimeCreated: false,
      connectionTime: '',
      justPaused: false,
      conectado: false,
      horaConexion:'',
      tiempoConexionString:'',
      tiempoPausaString:'',
      horaConexionString:'',
      estadoFichaje:2,
      horaPausaString:'',
      polling: null,
      horaPausa:null,
      overlay:false,
      extraHours:false,
      intervalosPausa:[],
      intervalosPausaInicio: [],
      intervalosPausaFin:[],
      headers:[
        { text: this.$t('lPauseHours'), value: 'fechaInicio', align: 'left',filterable: false, sortable:false},
        { text: this.$t('lEndPause'), value: 'fechaFin',filterable: false,sortable:false }
      ],
    }
  },
  methods:{
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      if (this.buttonYesOrNo)
         this.$refs.modalDialog.popUp()
    },
    getExtraHours(){
      this.extraHours = this.user.horasSemanales / 5 <= this.tiempoConexionString;
    },
    pollData(){
      this.polling = setInterval(()=>{
          this.getFormatTimeElapsedConnection()
          this.getFormatTimeElapsedPause()
          this.currentDateTime.setSeconds(this.currentDateTime.getSeconds()+1)
          this.conexion += 1000
          if(!this.justPaused){this.connectionTime.setSeconds(this.connectionTime.getSeconds()+1)}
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
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    /**
     * Obtiene la fecha del servidor
     */
    getDatabaseCurrentTimestamp(){
      fichajesOnlineService.getDatabaseCurrentTimestamp()
          .then((response) => {
            this.currentDateTime = new Date(response.data)
            if(!this.conexionTimeCreated){
              this.connectionTime = new Date(response.data)
            }
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    getTiempoConexion(){
      fichajesOnlineService.getConnectionTimestamp()
      .then((response) => {
        this.conexion = response.data //conexion
        this.pausa = response.data //pausa
        //console.log(response)
      })
      .catch((error) => console.log(error))
    },
    /**
     * Obtiene la fecha del último fichaje
     */
    getHoraFichaje(){
      fichajesOnlineService.lastConnection()
          .then((response) => {
            if (response.data != null) {
              const horaConexion = new Date(response.data)
              fichajesOnlineService.getDatabaseCurrentTimestamp()
                  .then((response) => {
                    if (response.data != null) {
                      const diferenciaHoraria = Math.abs(new Date() - new Date(response.data)) / 36e5
                      horaConexion.setHours(horaConexion.getHours() + diferenciaHoraria)
                      this.horaConexion = horaConexion
                    }
                  })
            }
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
      .finally(()=>{
        this.getFormatTimeElapsedConnection()
      })
    },
    getHoraPausa(){
      fichajesOnlineService.lastPausa()
          .then((response) => {
            if (response.data != null){
              const fechaServidor = new Date(response.data);
              const intervaloRestar = this.currentDateTime - this.connectionTime;
              this.horaPausa = new Date(fechaServidor.getTime() - intervaloRestar)
            }else{
              this.horaPausa = null
            }
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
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
        this.horaPausaString = this.setSeparatorToDatePickerDays(
            this.horaPausa.toLocaleDateString(this.$t('lDateStringFormat'))) + " " +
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

getFormatTimeElapsedConnection() {
  let tiempoAuxPausa = new Date();
  let tiempoAux = new Date();
  let tiempoAux2 = new Date();

  //Calcula el tiempo de conexion
  let diffDateTime = this.connectionTime - this.horaConexion;
  //Calcula en que momento del tiempo de conexion has pausado (si horaConexion = 8:00:00 y son las 9:00:00, horaPausa = 1h 00m 00s)
  let diffDateTimePausa = this.horaPausa - this.horaConexion;
  //El timepo que transcurre entre la ultima pausa y la hora actual
  let diff = this.connectionTime - this.horaPausa

  tiempoAux.setTime(0);
  tiempoAux.setHours(0);
  tiempoAux.setMinutes(0);
  tiempoAux.setSeconds(0);
  tiempoAux.setMilliseconds(this.conexion);

  tiempoAux2.setTime(0);
  tiempoAux2.setHours(0);
  tiempoAux2.setMinutes(0);
  tiempoAux2.setSeconds(0);
  tiempoAux2.setMilliseconds(diff);

  tiempoAuxPausa.setTime(0);
  tiempoAuxPausa.setHours(0);
  tiempoAuxPausa.setMinutes(0);
  tiempoAuxPausa.setSeconds(0);
  tiempoAuxPausa.setMilliseconds(this.pausa);

  let daysElapsed = Math.floor(diffDateTime / (1000 * 60 * 60 * 24));
  daysElapsed = parseInt(daysElapsed);

  if (daysElapsed >= 1) {
    this.tiempoConexionString = daysElapsed + "d " + tiempoAux.getHours() + "h " + tiempoAux.getMinutes() + "m " +
      tiempoAux.getSeconds() + "s";
    if(this.horaConexion){
      this.horaConexionString = this.setSeparatorToDatePickerDays(
        this.horaConexion.toLocaleDateString(this.$t('lDateStringFormat'))) + " " +
        this.horaConexion.toLocaleTimeString(this.$t('lTimeStringFormat'))
    }else{
      this.horaConexionString = this.horaConexion
    }
  }else {
    if (this.estadoFichaje === 1) {
      this.justPaused = true
      this.tiempoConexionString = tiempoAuxPausa.getHours() + "h " + tiempoAuxPausa.getMinutes() + "m " +
      tiempoAuxPausa.getSeconds() + "s";
      if(this.horaConexion){
        this.horaConexionString = this.horaConexion.toLocaleTimeString(this.$t('lTimeStringFormat'))
      }else{
        this.horaConexionString = this.horaConexion
      }
    }else {
      this.justPaused = false
      this.tiempoConexionString = tiempoAux.getHours() + "h " + tiempoAux.getMinutes() + "m " +
      tiempoAux.getSeconds() + "s";
      /*
      this.tiempoConexionString = (tiempoAux.getHours()-tiempoAux2.getHours()) + "h " + (tiempoAux.getMinutes()-tiempoAux2.getMinutes()) + "m " +
        (tiempoAux.getSeconds()-tiempoAux2.getSeconds()) + "s";
        */
      if(this.horaConexion){
        this.horaConexionString = this.horaConexion.toLocaleTimeString(this.$t('lTimeStringFormat'))
      }else{
        this.horaConexionString = this.horaConexion
      }
    }
  }
},
    togglePaused() {
  this.isPaused = !this.isPaused;
},
    getEstadoFichaje(){
      let fichaje=2
      fichajesOnlineService.statusEmpleado()
          .then((response) => {
            if (response.data == null){
              fichaje = 1
              this.conectado=true
            }else{
              fichaje = response.data.acTipoFichaje.tipoFichaje
              if (fichaje>2 || fichaje===1){ //estado 2 = OFF
                this.estadoFichaje=2
                this.conectado=false
                this.disabledConnect=false
                this.disabledPause=true
                this.disabledDisconnect=true
                this.isPause=true
              }
              else if(fichaje===2){
                this.isPause=true
                this.estadoFichaje=1 //estado 1 = pausa
                this.conectado=true
                this.disabledConnect=true
                this.disabledPause=false
                this.disabledDisconnect=false
                this.isPause=false
                }
              else{
                this.estadoFichaje=0 //estado 0 = ON
                this.conectado=true
                this.disabledConnect=true
                this.disabledPause=false
                this.disabledDisconnect=false
                this.isPause=true
                }
            }
          this.$emit('getStatusColor', this.estadoFichaje)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    /**
     * Realiza la conexión
     */
    saveFichajeConexion(){
      this.conectado=true
      this.overlay=true
      this.disabledConnect=true
      this.disabledPause=false
      this.disabledDisconnect=false
      fichajesOnlineService.newFichajeConexion()
          .then(() => {
            this.refresh()
            this.conexionTimeCreated = true
            this.gestionAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInConnectOk'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
      .finally(()=>{
        this.overlay=false
      })
    },
    /**
     * Realiza la desconexion
     */
    saveFichajeDesconexion(){
      this.conectado=false
      this.overlay=true
      this.disabledConnect=false
      this.disabledPause=false
      this.disabledDisconnect=true
      fichajesOnlineService.newFichajeDesconexion()
          .then(() => {
            this.connectionTime = this.currentDateTime
            this.refresh()
            this.gestionAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInDisconnectOk'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
      .finally(()=>{
        this.overlay=false
      })
    },
    /**
     * Realiza la pausa de conexión
     */
    saveFichajePause(){
      this.conectado=true
      this.overlay=true
      this.disabledConnect=true
      this.disabledPause=false
      this.disabledDisconnect=false
      fichajesOnlineService.newFichajePausa()
          .then(() => {
            this.refresh()
            this.getTiemposPausa()
            this.gestionAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInPauseOk'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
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
      this.getTiempoConexion()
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
    this.getTiempoConexion()
  },
  beforeDestroy() {
    clearInterval(this.polling)
  }
}
</script>