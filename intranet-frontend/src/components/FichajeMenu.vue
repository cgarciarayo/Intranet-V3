//FichajeMenu.vue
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

        <!-- el tiempo de conexión -->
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
                <v-btn v-else x-small @click="saveFichajeConexion">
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
      disabledConnect: false,
      disabledDisconnect: false,
      disabledPause: false,
      currentDateTime:'',
      conexion: '',
      pausa: '',
      conectado: false,
      horaConexion:'',
      tiempoConexionString:'',
      tiempoPausaString:'',
      horaEntradaConexionString:'',
      horaSalidaConexionString: '',
      estadoFichaje: 3,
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
    getExtraHours(){
      this.extraHours = this.user.horasSemanales / 5 <= this.tiempoConexionString;
    },
    pollData() {
      this.polling = setInterval(() => {
        this.getFormatTimeElapsedConnection();
        this.getFormatTimeElapsedPause();
        this.conexion += 1000;
        this.currentDateTime.setSeconds(this.currentDateTime.getSeconds() + 1);
      }, 1000);
    },
    // Obtener la primera conexión (hora de entrada)
    getFirstConnection() {
      fichajesOnlineService.firstConnection()
        .then((response) => {
          if (response && response.data.horaFichaje) {
            const horaConexion = new Date(response.data.horaFichaje);
            this.horaConexion = horaConexion;

            // Formateamos la hora de conexión de entrada
            this.horaEntradaConexionString = `${horaConexion.toLocaleDateString(this.$t('lDateStringFormat'))} ${horaConexion.toLocaleTimeString(this.$t('lTimeStringFormat'))}`;

            // Calculamos el tiempo transcurrido desde la conexión
            fichajesOnlineService.getDatabaseCurrentTimestamp()
              .then((response) => {
                if (response && response.data) {
                  const databaseTimestamp = new Date(response.data);
                  const diferenciaHoraria = (databaseTimestamp - horaConexion) / 1000; // Diferencia en segundos
                  this.tiempoConexionString = this.calcularTiempoTranscurrido(diferenciaHoraria);
                }
              });
          } else {
            this.horaEntradaConexionString = 'No hay registros';
          }
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
        });
    },
    // Obtener la última conexión (hora de salida)
    getLastConnection() {
      fichajesOnlineService.lastConnection()
        .then((response) => {
          if (response && response.data.horaFichaje) {
            const horaSalida = new Date(response.data.horaFichaje);
            this.horaSalidaConexionString = `${horaSalida.toLocaleDateString(this.$t('lDateStringFormat'))} ${horaSalida.toLocaleTimeString(this.$t('lTimeStringFormat'))}`;
          } else {
            this.horaSalidaConexionString = 'No hay registros';
          }
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
        });
    },
    /**
     * Obtiene la fecha del servidor
     */
    getDatabaseCurrentTimestamp() {
      fichajesOnlineService.getDatabaseCurrentTimestamp()
        .then((response) => {
          if (response && response.data) {
            this.currentDateTime = new Date(response.data);
            if (isNaN(this.currentDateTime.getTime())) {
              this.currentDateTime = new Date(); // Fallback a la hora actual
            }
          } else {
            this.currentDateTime = new Date(); // Fallback a la hora actual
          }
        })
        .catch((error) => {
          console.error("Error al obtener el timestamp de la base de datos:", error);
          this.currentDateTime = new Date(); // Fallback a la hora actual
        });
    },
    calcularTiempoTranscurrido(segundos) {
      const horas = Math.floor(segundos / 3600);
      const minutos = Math.floor((segundos % 3600) / 60);
      const segundosRestantes = segundos % 60;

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
                this.horaPausaString = "Sin registros";
            }
        })
        .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false);
        });
    },
    getFormatTimeElapsedPause() {
      // Verificamos si la hora de pausa está definida
      if (!this.horaPausa || isNaN(this.horaPausa.getTime())) {
        // Si la hora de pausa no está definida o es inválida, simplemente salimos de la función sin mostrar advertencia.
        this.tiempoPausaString = "Sin pausa";
        this.horaPausaString = "Sin hora de pausa";
        return; // Salir de la función sin hacer nada más
      }

      // Si la hora de pausa está definida, procedemos a calcular el tiempo transcurrido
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

    /**
     * Calcula el tiempo trascurrido durante el fichaje
     */
    getFormatTimeElapsedConnection() {
      if (this.estadoFichaje === 1) {
        // Si el estado es desconexión, mostramos "Desconectado"
        this.tiempoConexionString = "Desconectado";
        clearInterval(this.polling); // Detenemos el temporizador
        return;
      }

      if (this.estadoFichaje === 2) {
        // Si el estado es pausa, mantenemos el tiempo actual hasta el momento de la pausa
        clearInterval(this.polling); // Detenemos el temporizador en pausa
        return;
      }

      // Si está en conexión, calculamos el tiempo transcurrido
      let tiempoAux = new Date();
      let diffDateTime = this.currentDateTime - this.horaConexion;

      tiempoAux.setTime(0);
      tiempoAux.setHours(0);
      tiempoAux.setMinutes(0);
      tiempoAux.setSeconds(0);
      tiempoAux.setMilliseconds(diffDateTime);

      let hours = Math.floor(diffDateTime / (1000 * 60 * 60));
      let minutes = Math.floor((diffDateTime % (1000 * 60 * 60)) / (1000 * 60));
      let seconds = Math.floor((diffDateTime % (1000 * 60)) / 1000);

      // Actualizamos el tiempo de conexión solo si está conectado
      this.tiempoConexionString = `${hours}h ${minutes}m ${seconds}s`;
    },
    getEstadoFichaje() {
      fichajesOnlineService.statusEmpleado()
        .then((response) => {
          this.conectado = false;

          if (!response || !response.data.acTipoFichaje) {
            this.estadoFichaje = 3;
          } else {
            let fichaje = response.data.acTipoFichaje.tipoFichaje;
            this.estadoFichaje = fichaje;
          }

            // Cambiar el estado según el valor de estadoFichaje para cambiar propiedades de botones ON/PAUSE/OFF
            switch (this.estadoFichaje) {
              case 0:
                this.conectado = true;
                this.disabledConnect = true;
                this.disabledPause = false;
                this.disabledDisconnect = false;
                this.isPause = true;
                break;
              case 1:
                this.conectado = false;
                this.disabledConnect = false;
                this.disabledPause = true;
                this.disabledDisconnect = true;
                this.isPause = true;
                break;
              case 2:
                this.conectado = false;
                this.disabledConnect = true;
                this.disabledPause = false;
                this.disabledDisconnect = true;
                this.isPause = false;
                break;
              default:
                this.conectado = false;
                this.disabledConnect = false;
                this.disabledPause = false;
                this.disabledDisconnect = false;
                this.isPause = false;
                break;
            }

            // Emitir el estado del fichaje al componente padre
            this.$emit('getStatusColor', this.estadoFichaje);
            
        })
        .catch((error) => {
          this.estadoFichaje = 3;
          this.gestionAvisos('error', this.$t('tErrorAlert'),
          this.$t('e' + (error.response?.headers?.errorKey || 'UnknownError')), false, false);
        });
    },
    /**
     * Realiza la conexión
     */
    saveFichajeConexion() {
      this.conectado = true;
      this.overlay = true;
      this.disabledConnect = true;
      this.disabledPause = false;
      this.disabledDisconnect = false;

      // Iniciar o reiniciar el temporizador cuando se realiza la conexión
      clearInterval(this.polling); // Asegúrate de limpiar cualquier intervalo previo
      this.pollData(); // Reinicia el temporizador llamando a pollData()

      fichajesOnlineService.newFichajeConexion()
          .then(() => {
            this.estadoFichaje = 0;
            this.refresh();
            this.gestionAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInConnectOk'), false, false);
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false);
          })
          .finally(() => {
            this.overlay = false;
          });
    },
    /**
     * Realiza la desconexion
     */
    saveFichajeDesconexion() {
      this.conectado = false;
      this.overlay = true;
      this.disabledConnect = false;
      this.disabledPause = true;
      this.disabledDisconnect = true;

      fichajesOnlineService.newFichajeDesconexion()
          .then(() => {
            this.refresh();
            this.gestionAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInDisconnectOk'), false, false);
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false);
          })
          .finally(() => {
            this.overlay = false;
          });
    },
    /**
     * Realiza la pausa de conexión
    */
    saveFichajePause() {
      this.conectado = false;
      this.overlay = true;
      this.disabledConnect = true;
      this.disabledPause = false;
      this.disabledDisconnect = false;

      // Detenemos el temporizador cuando el usuario entra en pausa
      clearInterval(this.polling);

      fichajesOnlineService.newFichajePausa()
        .then((response) => {
          this.estadoFichaje = 2; 
          this.refresh();
          this.gestionAvisos('success', this.$t('tSignInCompleted'), this.$t('tSignInPauseOk'), false, false);

          // Actualizar la hora de pausa con la respuesta del servidor (si viene en la respuesta)
          if (response && response.data) {
            this.horaPausa = new Date(response.data.horaFichaje); // Hora de pausa recibida del servidor
            this.horaPausaString = this.horaPausa.toLocaleTimeString(this.$t('lTimeStringFormat'));
          } else {
            // Si no hay respuesta, usamos la hora actual como hora de pausa
            this.horaPausa = new Date();
            this.horaPausaString = this.horaPausa.toLocaleTimeString(this.$t('lTimeStringFormat'));
          }
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false);
        })
        .finally(() => {
          this.overlay = false;
        });
    },
    refresh(){
      this.getEstadoFichaje();
      this.getHoraPausa();
      this.getDatabaseCurrentTimestamp();
      this.getFirstConnection();
      this.getLastConnection();
    },
  },
  mounted() {
    this.refresh();
    this.pollData();
    this.getExtraHours();
  }
}
</script>