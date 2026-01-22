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
    <v-card v-if="open" class="py-0 flex flex-column overflow-y-auto" max-height="400px" max-width="360px" :class="{SigningScrollBarDark: isDark, SigningScrollBarLight: !isDark}">
      <v-list dense color="barTool">
        <!-- Estado del fichaje -->
        <v-list-item>
          <v-row class="d-flex justify-space-between">
            <v-col>
              <v-list-item-title>{{ $t('menu.signingMenu.status') }}</v-list-item-title>
            </v-col>
            <v-col class="d-flex justify-end">
              <v-avatar :color="getStatusColor(this.estadoFichaje)" size="20"></v-avatar>
            </v-col>
          </v-row>
        </v-list-item>

        <!-- Título de Estado de Conexión -->
        <v-list-item style="left:10px">
          <v-list-item-icon>
            <v-icon :color="getStatusColor(this.estadoFichaje)">mdi-history </v-icon>
          </v-list-item-icon>
          <v-list-item-title  class="font-weight-bold">{{ $t('menu.signingMenu.title') }}</v-list-item-title>
        </v-list-item>

        <!-- Hora de conexión -->
        <v-list-item v-if="this.estadoFichaje === 0 || this.estadoFichaje === 1 || this.estadoFichaje === 2">
          <v-row class="d-flex align-center justify-space-between no-wrap">
            <v-col>
              <v-list-item-title>{{ $t('menu.signingMenu.connectionHour') }}:</v-list-item-title>
            </v-col>
            <v-col class="text-right">
              <v-list-item-title class="font-weight-bold">{{ horaEntradaConexionString }}</v-list-item-title>
            </v-col>
          </v-row>
        </v-list-item>

        <!-- Tiempo de conexión -->
        <v-list-item v-if="this.estadoFichaje === 0 || this.estadoFichaje === 2">
          <v-row>
            <v-col>
              <v-list-item-title>{{ $t('menu.signingMenu.connectionTime') }}:</v-list-item-title>
            </v-col>
            <v-col class="text-right">
              <v-list-item-title :color="getStatusColor(this.estadoFichaje)" class="font-weight-bold">{{ tiempoConexionString }}</v-list-item-title>
            </v-col>
          </v-row>
        </v-list-item>

        <!-- Última conexión -->
        <v-list-item v-if="this.estadoFichaje === 1">
          <v-row class="d-flex justify-space-between">
            <v-col>
              <v-list-item-title>{{ $t('menu.signingMenu.lastConnectionDate') }}:</v-list-item-title>
            </v-col>
            <v-col class="text-right">
              <v-list-item-title class="font-weight-bold">{{ horaSalidaConexionString }}</v-list-item-title>
            </v-col>
          </v-row>
        </v-list-item>

        <!-- Hora de pausa -->
        <v-list-item v-if="this.estadoFichaje === 2">
          <v-row>
            <v-col>
              <v-list-item-title>{{ $t('menu.signingMenu.pauseConnectionHour') }}:</v-list-item-title>
            </v-col>
            <v-col class="text-right">
              <v-list-item-title class="font-weight-bold">{{ horaPausaString }}</v-list-item-title>
            </v-col>
          </v-row>
        </v-list-item>

        <!-- Estado personal (botones de ON/OFF/PAUSA) -->
        <v-divider></v-divider>
        <v-list-item>
          <v-row class="d-flex justify-space-between">
            <v-col>
              <v-list-item-title style="padding-top: 5px">{{ $t('menu.signingMenu.personalStatus') }}</v-list-item-title>
            </v-col>
            <v-col class="text-right">
              <v-btn-toggle rounded dense class="my-0">
                <v-btn x-small @click="saveFichajeConexion" :disabled="disabledConnect">ON</v-btn>
                <v-btn v-if="isPause" x-small @click="saveFichajePause" :disabled="disabledPause">
                  <v-icon>mdi-pause</v-icon>
                </v-btn>
                <v-btn v-else x-small @click="saveFichajeConexion" :disabled="disabledPause">
                  <v-icon>mdi-play</v-icon>
                </v-btn>
                <v-btn x-small @click="saveFichajeDesconexion" :disabled="disabledDisconnect">OFF</v-btn>
              </v-btn-toggle>
            </v-col>
          </v-row>
        </v-list-item>
      </v-list>
      <v-overlay :value="overlay"></v-overlay>
    </v-card>
  </div>
</template>
<script>

import { fichajesOnlineService } from "@/services/fichaje/fichajesOnline.service";
import dialogAvisos from "@/components/Avisos/Dialog";
import dateFormatting from "@/mixins/dateFormatting";
import { EventBus } from "@/eventBus";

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
  },
  data(){
    return{
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,
      isPause: false,
      disabledConnect: true,
      disabledDisconnect: true,
      disabledPause: true,
      conexion: '',
      pausa: '',
      isRunning: false,
      tiempoConexionString:'',
      tiempoPausaString:'',
      horaEntradaConexionString:'',
      horaSalidaConexionString: '',
      estadoFichaje: 4,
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
      currentDateTime: new Date(),
      tiempoAcumuladoConexion: 0,
      horaConexion: null,
      traceId: Math.random().toString(16).slice(2),
      pollingSeq: 0,
      pollingCreatedAt: null,
      lastTiempoConexionString: null,
      accumulatedSec: 0,
      segmentStartMs: null,
      timeReqSeq: 0,
    }
  },
  methods:{

    recargarMenu() {
      this.getEstadoFichaje();
      this.getHoraPausa();
      this.getFirstConnection();
      this.getLastConnection();
      this.pollData();
      this.obtenerTiempoConexion();
    },

    getStatusColor(estadoFichaje) {
      switch (estadoFichaje) {
        case 0:
          return 'green'; // Conexión
        case 1:
          return 'red'; // Desconexión
        case 2:
          return 'yellow'; // Pausa
        default:
          return 'gray'; // Valor por defecto
      }
    },
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      if (this.buttonYesOrNo)
         this.$refs.modalDialog.popUp()
    },
    pollData() {
      if (this.polling) clearInterval(this.polling);

      this.polling = setInterval(() => {
        if (this.estadoFichaje === 0 && this.segmentStartMs != null) {
          const total =
            this.accumulatedSec +
            Math.floor((Date.now() - this.segmentStartMs) / 1000);

          this.tiempoConexionString = this.convertirTiempo(total);
        }

        this.currentDateTime = new Date();
        this.getFormatTimeElapsedPause();
      }, 1000);
    },


    // Obtener la primera conexión (hora de entrada)
    getFirstConnection() {
      fichajesOnlineService.firstConnection()
        .then((response) => {

          if (response && response.data.horaFichaje) {
            const horaConexion = new Date(response.data.horaFichaje);

            this.horaConexion = horaConexion;

            this.horaEntradaConexionString =
              `${horaConexion.toLocaleDateString(this.$t('lDateStringFormat'))} ` +
              `${horaConexion.toLocaleTimeString(this.$t('lTimeStringFormat'))}`;


            // OJO: aquí llamas otra vez a obtenerTiempoConexion(), loguea que viene desde aquí
            this.obtenerTiempoConexion("from getFirstConnection");
          } else {
            this.horaEntradaConexionString = '';
          }
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
        });
    },

    obtenerTiempoConexion() {
      const seq = ++this.timeReqSeq;

      return fichajesOnlineService.getConnectionTimestamp()
        .then((response) => {
          if (seq !== this.timeReqSeq) return;

          if (response && response.data != null) {
            const seconds = Math.floor(response.data / 1000);
            this.accumulatedSec = seconds;

            if (this.estadoFichaje === 0) {
              this.segmentStartMs = Date.now();
            } else {
              this.segmentStartMs = null;
            }

            const total =
              this.accumulatedSec +
              (this.estadoFichaje === 0 && this.segmentStartMs != null ? 0 : 0);

            this.tiempoConexionString = this.convertirTiempo(total);
          }
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false);
        });
    },

    // Obtener la última conexión (hora de salida)
    getLastConnection() {
      fichajesOnlineService.lastConnection()
        .then((response) => {
          if (response && response.data.horaFichaje) {
            const horaSalida = new Date(response.data.horaFichaje);
            this.horaSalidaConexionString = horaSalida.toLocaleTimeString(this.$t('lTimeStringFormat'));
          } else {
            this.horaSalidaConexionString = '';
          }
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false);
        });
    },
    /**
     * Para convertir milisegundos a horas, minutos y segundos
     */
    convertirTiempo(ms) {
      if (isNaN(ms) || ms < 0) {
        return "0h 0m 0s";
      }

      const horas = Math.floor(ms / 3600);
      const minutos = Math.floor((ms % 3600) / 60);
      const segundosRestantes = ms % 60;

      return `${horas}h ${minutos}m ${segundosRestantes}s`;
    },
    getHoraPausa() {
      fichajesOnlineService.lastPausa()
        .then((response) => {
            if (response && response.data.horaFichaje) {
                const horaPausa = new Date(response.data.horaFichaje);

                if (!isNaN(horaPausa.getTime())) {
                    // Si la fecha es válida, asigna el valor
                    this.horaPausa = horaPausa;
                    this.horaPausaString = this.horaPausa.toLocaleTimeString(this.$t('lTimeStringFormat'));
                } else {
                    this.horaPausaString = "Fecha inválida";
                }
            } else {
              this.estadoFichaje = 4;
              this.isRunning = false;
              this.disabledConnect = false;
              this.disabledPause = true;
              this.disabledDisconnect = true;
              this.isPause = false;

              this.$emit('getStatusColor', this.estadoFichaje);
            }
        })
        .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false);
        });
    },
    getFormatTimeElapsedPause() {
      if (!this.horaPausa || isNaN(this.horaPausa.getTime())) {
        this.tiempoPausaString = "Sin pausa";
        this.horaPausaString = "Sin hora de pausa";
        return;
      }

      let tiempoAux = new Date();
      let diffDateTime = this.currentDateTime - this.horaPausa;

      tiempoAux.setTime(0);
      tiempoAux.setMilliseconds(diffDateTime);

      let daysElapsed = Math.floor(diffDateTime / (1000 * 60 * 60 * 24));

      if (daysElapsed >= 1) {
        this.tiempoPausaString = daysElapsed + "d " + tiempoAux.getHours() + "h " + tiempoAux.getMinutes() + "m " +
          tiempoAux.getSeconds() + "s";
        this.horaPausaString = this.setSeparatorToDatePickerDays(
          this.horaPausa.toLocaleDateString(this.$t('lDateStringFormat'))) + " " +
          this.horaPausa.toLocaleTimeString(this.$t('lTimeStringFormat'));
      } else {
        this.tiempoPausaString = tiempoAux.getHours() + "h " + tiempoAux.getMinutes() + "m " +
          tiempoAux.getSeconds() + "s";
        this.horaPausaString = this.horaPausa.toLocaleTimeString(this.$t('lTimeStringFormat'));
      }
    },
    getEstadoFichaje() {
      fichajesOnlineService.statusEmpleado()
        .then((response) => {

          this.isRunning = false;
          if (!response || !response.data.acTipoFichaje) {
            this.estadoFichaje = 4;
          } else {
            this.estadoFichaje = response.data.acTipoFichaje.tipoFichaje;
          }


          this.actualizarBotonesSegunEstado();
          this.$emit('getStatusColor', this.estadoFichaje);
        })
        .catch((error) => {
          this.estadoFichaje = 4;
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + (error.response?.headers?.errorKey || 'UnknownError')), false, false);
        });
    },

    actualizarBotonesSegunEstado(){
      // Cambiar el estado según el valor de estadoFichaje para cambiar propiedades de botones ON/PAUSE/OFF
      switch (this.estadoFichaje) {
        case 0:
          this.isRunning = true;
          this.disabledConnect = true;
          this.disabledPause = false;
          this.disabledDisconnect = false;
          this.isPause = true;
          break;
        case 1:
          this.isRunning = false;
          this.disabledConnect = false;
          this.disabledPause = true;
          this.disabledDisconnect = true;
          this.isPause = true;
          break;
        case 2:
          this.isRunning = false;
          this.disabledConnect = true;
          this.disabledPause = false;
          this.disabledDisconnect = true;
          this.isPause = false;
          break;
        default:
          this.isRunning = false;
          this.disabledConnect = false;
          this.disabledPause = true;
          this.disabledDisconnect = true;
          this.isPause = false;
          break;
      }
    },

    /**
     * Realiza la conexión
     */
    saveFichajeConexion() {
      this.isRunning = true;
      this.overlay = true;
      this.disabledConnect = true;
      this.disabledPause = false;
      this.disabledDisconnect = false;

      fichajesOnlineService.newFichajeConexion()
        .then(() => {
          this.estadoFichaje = 0;
          this.segmentStartMs = Date.now();
          this.tiempoConexionString = this.convertirTiempo(this.accumulatedSec);

          EventBus.$emit("fichaje:changed");
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false);
        })
        .finally(() => {
          this.overlay = false;
          if (this.polling) clearInterval(this.polling);
          Promise.all([
            this.getEstadoFichaje(),
            this.getFirstConnection(),
            this.getLastConnection(),
            this.obtenerTiempoConexion(),
            this.getHoraPausa()
          ]).finally(() => {
            if (this.estadoFichaje === 0 && this.segmentStartMs == null) {
              this.segmentStartMs = Date.now();
            }
            this.pollData();
          });
        });
    },
    /**
     * Realiza la desconexion
     */
    saveFichajeDesconexion() {
      this.isRunning = false;
      this.overlay = true;
      this.disabledConnect = false;
      this.disabledPause = true;
      this.disabledDisconnect = true;

      if (this.polling) {
        clearInterval(this.polling);
      }

      fichajesOnlineService.newFichajeDesconexion()
          .then(() => {
            this.tiempoConexionString = '';
            this.getEstadoFichaje();
            this.getLastConnection();
            EventBus.$emit("fichaje:changed");
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false);
          })
          .finally(() => {
            this.overlay = false;
            this.gestionAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInConnectOk'), false, false);
          });
    },
    /**
     * Realiza la pausa de conexión
    */
    saveFichajePause() {
      this.isRunning = false;
      this.overlay = true;
      this.disabledConnect = true;
      this.disabledPause = false;
      this.disabledDisconnect = false;
      this.isPause = true;

      if (this.polling) {
        clearInterval(this.polling);
      }

      if (this.segmentStartMs != null) {
        this.accumulatedSec += Math.floor((Date.now() - this.segmentStartMs) / 1000);
        this.segmentStartMs = null;
        this.tiempoConexionString = this.convertirTiempo(this.accumulatedSec);
      }

      fichajesOnlineService.newFichajePausa()
        .then((response) => {
          this.estadoFichaje = 2;

          // Actualiza la hora de pausa
          if (response && response.data) {
            this.horaPausa = new Date(response.data.horaFichaje);
            this.horaPausaString = this.horaPausa.toLocaleTimeString(this.$t('lTimeStringFormat'));

          } else {
            this.horaPausa = new Date();
            this.horaPausaString = this.horaPausa.toLocaleTimeString(this.$t('lTimeStringFormat'));
          }
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
        })
        .finally(() => {
          this.overlay = false;
          this.getEstadoFichaje();
          this.getHoraPausa();
        });
    }
  },

  created() {
    this.getEstadoFichaje();
    this.getFirstConnection();
    this.getLastConnection();
  },

  watch: {
    $route(to, from) {},
    estadoFichaje(newVal, oldVal) {

      if (newVal === 0) {
        this.pollData();
      } else if (newVal === 2) {
        this.getHoraPausa();
      }
    }
  }
}
</script>