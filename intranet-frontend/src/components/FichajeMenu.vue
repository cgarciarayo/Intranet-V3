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

    <v-card
      v-show="open"
      class="py-0 flex flex-column overflow-y-auto"
      max-height="400px"
      max-width="360px"
      :class="{ SigningScrollBarDark: isDark, SigningScrollBarLight: !isDark }"
    >
      <v-list dense color="barTool">
        <!-- Estado del fichaje -->
        <v-list-item>
          <v-row class="d-flex justify-space-between">
            <v-col>
              <v-list-item-title>{{ $t("menu.signingMenu.status") }}</v-list-item-title>
            </v-col>
            <v-col class="d-flex justify-end">
              <v-avatar :color="hasPrimerFichajeHoy ? getStatusColor(estadoFichaje) : 'red'" size="20"></v-avatar>
            </v-col>
          </v-row>
        </v-list-item>

        <!-- Título de Estado de Conexión -->
        <v-list-item style="left: 10px">
          <v-list-item-icon>
            <v-icon :color="hasPrimerFichajeHoy ? getStatusColor(estadoFichaje) : 'red'">mdi-history</v-icon>
          </v-list-item-icon>
          <v-list-item-title class="font-weight-bold">{{ $t("menu.signingMenu.title") }}</v-list-item-title>
        </v-list-item>

        <!-- Hora de conexión -->
        <v-list-item v-if="hasPrimerFichajeHoy && (estadoFichaje === 0 || estadoFichaje === 1 || estadoFichaje === 2)">
          <v-row class="d-flex align-center justify-space-between no-wrap">
            <v-col>
              <v-list-item-title>{{ $t("menu.signingMenu.connectionHour") }}:</v-list-item-title>
            </v-col>
            <v-col class="text-right">
              <v-list-item-title class="font-weight-bold">{{ horaEntradaConexionString }}</v-list-item-title>
            </v-col>
          </v-row>
        </v-list-item>

        <!-- Tiempo de conexión -->
        <v-list-item v-if="hasPrimerFichajeHoy && (estadoFichaje === 0 || estadoFichaje === 2)">
          <v-row>
            <v-col>
              <v-list-item-title>{{ $t("menu.signingMenu.connectionTime") }}:</v-list-item-title>
            </v-col>
            <v-col class="text-right">
              <v-list-item-title :color="getStatusColor(estadoFichaje)" class="font-weight-bold">
                {{ tiempoConexionString }}
              </v-list-item-title>
            </v-col>
          </v-row>
        </v-list-item>

        <!-- Última conexión -->
        <v-list-item v-if="estadoFichaje === 1">
          <v-row class="d-flex justify-space-between">
            <v-col>
              <v-list-item-title>{{ $t("menu.signingMenu.lastConnectionDate") }}:</v-list-item-title>
            </v-col>
            <v-col class="text-right">
              <v-list-item-title class="font-weight-bold">{{ horaSalidaConexionString }}</v-list-item-title>
            </v-col>
          </v-row>
        </v-list-item>

        <!-- Hora de pausa -->
        <v-list-item v-if="estadoFichaje === 2">
          <v-row>
            <v-col>
              <v-list-item-title>{{ $t("menu.signingMenu.pauseConnectionHour") }}:</v-list-item-title>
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
              <v-list-item-title style="padding-top: 5px">{{ $t("menu.signingMenu.personalStatus") }}</v-list-item-title>
            </v-col>
            <v-col class="text-right">
              <v-btn-toggle rounded dense class="my-0">
                <v-btn x-small @click="saveFichajeConexion" :disabled="disabledConnect">ON</v-btn>

                <v-btn v-if="isPause" x-small @click="saveFichajePause" :disabled="disabledPause">
                  <v-icon>mdi-pause</v-icon>
                </v-btn>
                <v-btn v-else x-small @click="resumeFromPause" :disabled="disabledPause">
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
import { consultasFichajes } from "@/services/fichaje/consultasFichajes.service";
import dialogAvisos from "@/components/Avisos/Dialog";
import dateFormatting from "@/mixins/dateFormatting";
import { EventBus } from "@/eventBus";

export default {
  name: "FichajeMenu",
  mixins: [dateFormatting],
  components: { dialogAvisos },
  props: {
    user: { type: Object, required: true },
    open: { type: Boolean },
  },
  computed: {
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  data() {
    return {
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      labelTextArea: "",
      flagTextArea: false,
      textAreaValidation: "",
      isPersistent: false,
      buttonAccpetOrReject: false,
      isPause: false,
      disabledConnect: true,
      disabledDisconnect: true,
      disabledPause: true,
      isRunning: false,
      tiempoConexionString: "",
      tiempoPausaString: "",
      horaEntradaConexionString: "",
      horaSalidaConexionString: "",
      estadoFichaje: 1,
      horaPausaString: "",
      polling: null,
      horaPausa: null,
      overlay: false,
      currentDateTime: new Date(),
      tiempoAcumuladoConexion: 0, 
      horaConexion: null, 
      scheduledTimeout: null,
      lastDaySync: null,
      lastAppliedFromTablaAt: 0,
      hasPrimerFichajeHoy: false,
    };
  },
  methods: {

    closeOnSegment() {
      if (this.horaConexion instanceof Date && !Number.isNaN(this.horaConexion.getTime())) {
        const tramo = Math.floor((Date.now() - this.horaConexion.getTime()) / 1000);
        this.tiempoAcumuladoConexion = (this.tiempoAcumuladoConexion || 0) + Math.max(0, tramo);
      }
      this.horaConexion = null;
      this.tiempoConexionString = this.convertirTiempo(this.tiempoAcumuladoConexion || 0);
    },


    async resumeFromPause() {
      this.overlay = true;

      // UI: pasamos a ON
      this.estadoFichaje = 0;
      this.actualizarBotonesSegunEstado();
      this.$emit("getStatusColor", this.estadoFichaje);

      this.clearPolling();

      try {
        const resp = await fichajesOnlineService.newFichajeConexion();

        const dt = resp?.data?.horaFichaje ? new Date(resp.data.horaFichaje) : new Date();

        // Abrimos nuevo tramo ON (NO tocamos el acumulado)
        this.horaConexion = dt;

        // Notifica a la tabla como haces en ON normal
        EventBus.$emit("fichaje:updated", {
          tipo: "entrada",
          fechaIso: dt.toISOString().slice(0, 10),
          hora: this.formatHHmmFromDate(dt),
        });
      } catch (error) {
        // Si falla, volvemos a estado pausa (opcional pero recomendable)
        this.estadoFichaje = 2;
        this.actualizarBotonesSegunEstado();
        this.$emit("getStatusColor", this.estadoFichaje);

        this.gestionAvisos(
          "error",
          this.$t("tErrorAlert"),
          this.$t("e" + (error.response?.headers?.errorKey || "UnknownError")),
          false,
          false
        );
        return;
      } finally {
        this.overlay = false;
      }

      // Arranca el contador
      this.pollData();
    },


    getTodayIsoLocal() {
      const d = new Date();
      return [
        d.getFullYear(),
        String(d.getMonth() + 1).padStart(2, "0"),
        String(d.getDate()).padStart(2, "0"),
      ].join("-");
    },
    parseLocalDateTime(fechaIso, horaHHmm) {
      if (!fechaIso || !horaHHmm) return null;
      const [y, m, d] = String(fechaIso).split("-").map(Number);
      const [hh, mm] = String(horaHHmm).split(":").map(Number);
      if (!y || !m || !d) return null;
      if (Number.isNaN(hh) || Number.isNaN(mm)) return null;
      return new Date(y, m - 1, d, hh, mm, 0, 0);
    },
    pad2(n) {
      return String(n).padStart(2, "0");
    },
    normalizeHHmm(h) {
      if (!h) return null;
      const s = String(h).trim();
      const m = s.match(/^(\d{1,2}):(\d{2})$/);
      if (!m) return null;
      const hh = Number(m[1]);
      const mm = Number(m[2]);
      if (hh < 0 || hh > 23 || mm < 0 || mm > 59) return null;
      return `${this.pad2(hh)}:${this.pad2(mm)}`;
    },
    hhmmToMinutes(h) {
      const v = this.normalizeHHmm(h);
      if (!v) return null;
      const [hh, mm] = v.split(":").map(Number);
      return hh * 60 + mm;
    },
    formatMenuDateTime(dt) {
      if (!(dt instanceof Date) || Number.isNaN(dt.getTime())) return "";
      const dd = dt.getDate();
      const mm = dt.getMonth() + 1;
      const yyyy = dt.getFullYear();
      return `${dd}/${mm}/${yyyy} ${this.pad2(dt.getHours())}:${this.pad2(dt.getMinutes())}:${this.pad2(dt.getSeconds())}`;
    },
    formatHHmmFromDate(d) {
      return `${this.pad2(d.getHours())}:${this.pad2(d.getMinutes())}`;
    },

    clearPolling() {
      if (this.polling) {
        clearInterval(this.polling);
        this.polling = null;
      }
    },
    clearScheduled() {
      if (this.scheduledTimeout) {
        clearTimeout(this.scheduledTimeout);
        this.scheduledTimeout = null;
      }
    },
    scheduleRecalcAt(targetDate) {
      this.clearScheduled();
      if (!(targetDate instanceof Date) || Number.isNaN(targetDate.getTime())) return;

      const delay = targetDate.getTime() - Date.now();
      if (delay <= 0) return;

      this.scheduledTimeout = setTimeout(() => {
        if (this.lastDaySync?.fechaIso === this.getTodayIsoLocal()) {
          this.applyDayStateFromFichajes(this.lastDaySync.horaEntrada, this.lastDaySync.horaSalida);
        }
      }, delay);
    },

    pollData() {
      this.clearPolling();

      this.polling = setInterval(() => {
        this.currentDateTime = new Date();

        if (this.estadoFichaje === 0 && this.horaConexion instanceof Date && !Number.isNaN(this.horaConexion.getTime())) {
          const tramo = Math.floor((Date.now() - this.horaConexion.getTime()) / 1000);
          const total = (this.tiempoAcumuladoConexion || 0) + tramo;
          this.tiempoConexionString = this.convertirTiempo(total);
        } else {
          // En pausa u OFF: muestra el acumulado del día (sin contar pausa/desconexión)
          this.tiempoConexionString = this.convertirTiempo(this.tiempoAcumuladoConexion || 0);
        }


        this.getFormatTimeElapsedPause();
      }, 1000);
    },

    getStatusColor(estadoFichaje) {
      switch (estadoFichaje) {
        case 0: return "green";
        case 1: return "red";
        case 2: return "yellow";
        default: return "red";
      }
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;
      if (this.buttonYesOrNo) this.$refs.modalDialog.popUp();
    },

    convertirTiempo(seconds) {
      if (isNaN(seconds) || seconds < 0) return "0h 0m 0s";
      const horas = Math.floor(seconds / 3600);
      const minutos = Math.floor((seconds % 3600) / 60);
      const segundosRestantes = seconds % 60;
      return `${horas}h ${minutos}m ${segundosRestantes}s`;
    },

    actualizarBotonesSegunEstado() {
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
          this.estadoFichaje = 1;
          this.isRunning = false;
          this.disabledConnect = false;
          this.disabledPause = true;
          this.disabledDisconnect = true;
          this.isPause = true;
          break;
      }
    },

    async onDaySavedFromTabla(payload) {
      const todayIso = this.getTodayIsoLocal();
      if (!payload?.fechaIso || payload.fechaIso !== todayIso) return;

      this.lastAppliedFromTablaAt = Date.now();

      const pEntrada = payload?.horaEntrada ? this.normalizeHHmm(payload.horaEntrada) : null;
      const pSalida  = payload?.horaSalida  ? this.normalizeHHmm(payload.horaSalida)  : null;

      // Si la tabla ha guardado algo hoy, ya existe primer fichaje
      this.hasPrimerFichajeHoy = !!(pEntrada || pSalida);

      // Aplica rápido con lo que venga
      if (pEntrada || pSalida) {
        this.lastDaySync = { fechaIso: todayIso, horaEntrada: pEntrada, horaSalida: pSalida };
        if (this.estadoFichaje !== 2) {
          this.applyDayStateFromFichajes(pEntrada, pSalida);
        }
      }

      // Refuerza SIEMPRE con backend (para no depender de payload parcial)
      const { horaEntrada, horaSalida } = await this.fetchPrimerEntradaUltimaSalidaDeHoy();

      this.hasPrimerFichajeHoy = !!(horaEntrada || horaSalida);
      this.lastDaySync = { fechaIso: todayIso, horaEntrada, horaSalida };

      if (this.estadoFichaje !== 2) {
        this.applyDayStateFromFichajes(horaEntrada, horaSalida);
      }

      // Refrescos “visuales” (opcionales pero ayudan a que cuadre todo)
      // await this.getFirstConnection();
      // this.obtenerTiempoConexion();
      // this.getLastConnection();
    },



    async fetchPrimerEntradaUltimaSalidaDeHoy() {
      const todayIso = this.getTodayIsoLocal();
      const idCiaEmpleado = this.user?.idCiaEmpleado || this.user?.uid || this.user?.id;
      if (!idCiaEmpleado) return { horaEntrada: null, horaSalida: null };

      try {
        const resp = await consultasFichajes.getFichajesSemana(idCiaEmpleado, todayIso, todayIso);
        const fichajes = resp?.data || [];

        const entradas = [];
        const salidas = [];

        fichajes.forEach((fila) => {
          if (!Array.isArray(fila) || fila.length < 3) return;
          const rawFecha = fila[0];
          const tipo = Number(fila[1]);
          const horaRaw = fila[2];
          const fecha = typeof rawFecha === "string"
            ? rawFecha.substring(0, 10)
            : new Date(rawFecha).toISOString().substring(0, 10);

          if (fecha !== todayIso) return;
          const hora = this.normalizeHHmm(horaRaw);
          if (!hora) return;
          const posibleProc = fila.find((x, idx) => idx >= 3 && Number.isInteger(Number(x)));
          const idProcedencia = posibleProc != null ? Number(posibleProc) : null;
          const esEntrada = (tipo === 6 || tipo === 0);
          const esSalida  = (tipo === 7 || tipo === 1);
          if (!esEntrada && !esSalida) return;
          const item = { hora, mins: this.hhmmToMinutes(hora), idProcedencia };
          if (item.mins == null) return;
          if (esEntrada) entradas.push(item);
          if (esSalida)  salidas.push(item);
        });

        const entradas5 = entradas.filter(e => e.idProcedencia === 5);
        const salidas5  = salidas.filter(s => s.idProcedencia === 5);

        const eList = entradas5.length ? entradas5 : entradas;
        const sList = salidas5.length ? salidas5 : salidas;

        const primerEntrada = eList.length
          ? eList.reduce((a, b) => (b.mins < a.mins ? b : a)).hora
          : null;

        const ultimaSalida = sList.length
          ? sList.reduce((a, b) => (b.mins > a.mins ? b : a)).hora
          : null;

        return { horaEntrada: primerEntrada, horaSalida: ultimaSalida };
      } catch (e) {
        return { horaEntrada: this.lastDaySync?.horaEntrada || null, horaSalida: this.lastDaySync?.horaSalida || null };
      }
    },

    applyDayStateFromFichajes(horaEntrada, horaSalida) {

      const todayIso = this.getTodayIsoLocal();
      const now = new Date();

      const dtEntrada = this.parseLocalDateTime(todayIso, this.normalizeHHmm(horaEntrada));
      const dtSalida = this.parseLocalDateTime(todayIso, this.normalizeHHmm(horaSalida));

      this.clearPolling();
      this.clearScheduled();

      this.tiempoConexionString = "";
      this.tiempoAcumuladoConexion = 0;
      this.horaConexion = null;
      this.isPause = false;
      this.horaPausa = null;
      this.horaPausaString = "";

      if (!dtEntrada || Number.isNaN(dtEntrada.getTime())) {
        this.estadoFichaje = 1; 
        this.horaEntradaConexionString = "";
        this.horaSalidaConexionString = "";
        this.actualizarBotonesSegunEstado();
        this.$emit("getStatusColor", this.estadoFichaje);
        return;
      }

      this.horaEntradaConexionString = this.formatMenuDateTime(dtEntrada);

      if (dtSalida && !Number.isNaN(dtSalida.getTime())) {
        this.horaSalidaConexionString = this.formatHHmmssFromDate(dtSalida);
      } else {
        this.horaSalidaConexionString = "";
      }

      const salidaValida = !!(dtSalida && !Number.isNaN(dtSalida.getTime()) && dtSalida >= dtEntrada);

      if (now < dtEntrada) {
        this.estadoFichaje = 1;
        this.actualizarBotonesSegunEstado();
        this.$emit("getStatusColor", this.estadoFichaje);

        this.scheduleRecalcAt(dtEntrada);
        return;
      }

      if (salidaValida) {
        if (now >= dtSalida) {
          this.estadoFichaje = 1;
          this.actualizarBotonesSegunEstado();
          this.$emit("getStatusColor", this.estadoFichaje);
          return;
        }

        this.estadoFichaje = 0;
        this.horaConexion = dtEntrada;
        this.tiempoAcumuladoConexion = 0;
        this.actualizarBotonesSegunEstado();
        this.$emit("getStatusColor", this.estadoFichaje);

        this.pollData();
        this.scheduleRecalcAt(dtSalida);
        return;
      }

      this.estadoFichaje = 0;
      this.horaConexion = dtEntrada;
      this.tiempoAcumuladoConexion = 0;
      this.actualizarBotonesSegunEstado();
      this.$emit("getStatusColor", this.estadoFichaje);
      this.pollData();
    },

    getEstadoFichaje() {
      return fichajesOnlineService
        .statusEmpleado()
        .then((response) => {
          if (Date.now() - (this.lastAppliedFromTablaAt || 0) < 1500) return;

          this.isRunning = false;

          if (!response || !response.data?.acTipoFichaje) {
            this.estadoFichaje = 1;
          } else {
            this.estadoFichaje = Number(response.data.acTipoFichaje.tipoFichaje);
            if (![0,1,2].includes(this.estadoFichaje)) this.estadoFichaje = 1;
          }

          this.actualizarBotonesSegunEstado();
          this.$emit("getStatusColor", this.estadoFichaje);

          if (this.estadoFichaje === 0) this.pollData();
          else this.clearPolling();
        })
        .catch((error) => {
          this.estadoFichaje = 1;
          this.actualizarBotonesSegunEstado();
          this.$emit("getStatusColor", this.estadoFichaje);

          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + (error.response?.headers?.errorKey || "UnknownError")),
            false,
            false
          );
        });
    },


    getFirstConnection() {
      return fichajesOnlineService
        .firstConnection()
        .then((response) => {
          if (response && response.data.horaFichaje) {
            this.hasPrimerFichajeHoy = true;
            const horaConexion = new Date(response.data.horaFichaje);
            this.horaEntradaConexionString = `${horaConexion.toLocaleDateString(
              this.$t("lDateStringFormat")
            )} ${horaConexion.toLocaleTimeString(this.$t("lTimeStringFormat"))}`;
          } else {
            this.hasPrimerFichajeHoy = false;
            this.horaEntradaConexionString = "";
          }
        })
        .catch((error) => {
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
        });
    },


    obtenerTiempoConexion() {
      return fichajesOnlineService
        .getConnectionTimestamp()
        .then((response) => {
          if (response && response.data != null) {
            this.tiempoAcumuladoConexion = Math.floor(response.data / 1000);

            if (this.estadoFichaje === 0 && this.horaConexion instanceof Date && !Number.isNaN(this.horaConexion.getTime())) {
              const secs = Math.floor((Date.now() - this.horaConexion.getTime()) / 1000) + (this.tiempoAcumuladoConexion || 0);
              this.tiempoConexionString = this.convertirTiempo(secs);
            } else {
              this.tiempoConexionString = this.convertirTiempo(this.tiempoAcumuladoConexion || 0);
            }
          }
        })
        .catch((error) => {
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
        });
    },

    formatHHmmssFromDate(d) {
      if (!(d instanceof Date) || Number.isNaN(d.getTime())) return "";
      return `${this.pad2(d.getHours())}:${this.pad2(d.getMinutes())}:${this.pad2(d.getSeconds())}`;
    },


    getLastConnection() {
      fichajesOnlineService
        .lastConnection()
        .then((response) => {
          if (response && response.data?.horaFichaje) {
            const horaSalida = new Date(response.data.horaFichaje);
            this.horaSalidaConexionString = this.formatHHmmssFromDate(horaSalida); 
          } else {
            this.horaSalidaConexionString = "";
          }
        })
        .catch((error) => {
          this.horaSalidaConexionString = "";
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["errorKey"]),
            false,
            false
          );
        });
    },


    getHoraPausa() {
      fichajesOnlineService
        .lastPausa()
        .then((response) => {
          if (response && response.data.horaFichaje) {
            const horaPausa = new Date(response.data.horaFichaje);
            if (!isNaN(horaPausa.getTime())) {
              this.horaPausa = horaPausa;
              this.horaPausaString = this.horaPausa.toLocaleTimeString(this.$t("lTimeStringFormat"));
            } else {
              this.horaPausaString = "Fecha inválida";
            }
          } else {
            this.estadoFichaje = 1;
            this.horaPausa = null;
            this.horaPausaString = "";

            this.actualizarBotonesSegunEstado();
            this.$emit("getStatusColor", this.estadoFichaje);
          }
        })
        .catch((error) => {
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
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
        this.tiempoPausaString =
          daysElapsed +
          "d " +
          tiempoAux.getHours() +
          "h " +
          tiempoAux.getMinutes() +
          "m " +
          tiempoAux.getSeconds() +
          "s";
        this.horaPausaString =
          this.setSeparatorToDatePickerDays(this.horaPausa.toLocaleDateString(this.$t("lDateStringFormat"))) +
          " " +
          this.horaPausa.toLocaleTimeString(this.$t("lTimeStringFormat"));
      } else {
        this.tiempoPausaString =
          tiempoAux.getHours() + "h " + tiempoAux.getMinutes() + "m " + tiempoAux.getSeconds() + "s";
        this.horaPausaString = this.horaPausa.toLocaleTimeString(this.$t("lTimeStringFormat"));
      }
    },

    saveFichajeConexion() {
      this.isRunning = true;
      this.overlay = true;
      this.disabledConnect = true;
      this.disabledPause = false;
      this.disabledDisconnect = false;

      fichajesOnlineService
        .newFichajeConexion()
        .then((resp) => {
          this.estadoFichaje = 0;
          const dt = resp?.data?.horaFichaje ? new Date(resp.data.horaFichaje) : new Date();
          this.horaConexion = dt;
          this.hasPrimerFichajeHoy = true;

          // if (!this.horaEntradaConexionString) {
          //   this.horaEntradaConexionString = this.formatMenuDateTime(dt);
          // }

          EventBus.$emit("fichaje:updated", {
            tipo: "entrada",
            fechaIso: dt.toISOString().slice(0, 10),
            hora: this.formatHHmmFromDate(dt),
          });
        })
        .catch((error) => {
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
        })
        .finally(() => {
          this.overlay = false;
          this.pollData();
          this.getEstadoFichaje();
          this.getLastConnection();
          this.getFirstConnection();
          this.gestionAvisos("success", this.$t("tSignInCompleted"), this.$t("tSignInConnectOk"), false, false);
        });
    },

    saveFichajeDesconexion() {

      let totalSegundos = this.tiempoAcumuladoConexion || 0;

      this.isRunning = false;
      this.overlay = true;
      this.disabledConnect = false;
      this.disabledPause = true;
      this.disabledDisconnect = true;

      if (this.estadoFichaje === 0 && this.horaConexion instanceof Date && !Number.isNaN(this.horaConexion.getTime())) {
        const tramo = Math.floor((Date.now() - this.horaConexion.getTime()) / 1000);
        this.tiempoAcumuladoConexion = (this.tiempoAcumuladoConexion || 0) + tramo;
        totalSegundos += Math.max(0, tramo);
      }
      console.log(
        "[FICHAJE] Tiempo total de conexión antes de OFF:",
        totalSegundos,
        "segundos →",
        this.convertirTiempo(totalSegundos)
      );

      this.horaConexion = null;

      // Mantén visible el acumulado
      this.tiempoConexionString = this.convertirTiempo(this.tiempoAcumuladoConexion || 0);

      if (this.estadoFichaje === 0) {
        this.closeOnSegment();
      }

      this.clearPolling();

      fichajesOnlineService
        .newFichajeDesconexion()
        .then((resp) => {
          // this.tiempoConexionString = "";
          this.getEstadoFichaje();
          this.getLastConnection();

          const dt = resp?.data?.horaFichaje ? new Date(resp.data.horaFichaje) : new Date();

          EventBus.$emit("fichaje:updated", {
            tipo: "salida",
            fechaIso: dt.toISOString().slice(0, 10),
            hora: this.formatHHmmFromDate(dt),
          });
        })
        .catch((error) => {
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
        })
        .finally(() => {
          this.overlay = false;
          this.gestionAvisos("success", this.$t("tSignInCompleted"), this.$t("tSignInConnectOk"), false, false);
        });
    },

    saveFichajePause() {
      this.isRunning = false;
      this.overlay = true;
      this.disabledConnect = true;
      this.disabledPause = false;
      this.disabledDisconnect = false;
      this.isPause = true;

      this.clearPolling();

      if (this.horaConexion instanceof Date && !Number.isNaN(this.horaConexion.getTime())) {
        const tramo = Math.floor((Date.now() - this.horaConexion.getTime()) / 1000);
        this.tiempoAcumuladoConexion = (this.tiempoAcumuladoConexion || 0) + tramo;
      }

      // Cierra tramo ON
      this.horaConexion = null;

      // Refresca string en el acto
      this.tiempoConexionString = this.convertirTiempo(this.tiempoAcumuladoConexion || 0);

      fichajesOnlineService
        .newFichajePausa()
        .then((response) => {
          this.estadoFichaje = 2;
          const dt = response?.data?.horaFichaje ? new Date(response.data.horaFichaje) : new Date();
          this.horaPausa = dt;
          this.horaPausaString = this.horaPausa.toLocaleTimeString(this.$t("lTimeStringFormat"));
        })
        .catch((error) => {
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
        })
        .finally(() => {
          this.overlay = false;
          this.getEstadoFichaje();
          this.getHoraPausa();
        });
    },
  },


  async created() {
    
    this.actualizarBotonesSegunEstado();
    this.$emit("getStatusColor", this.estadoFichaje);

    EventBus.$on("fichaje:day-saved", this.onDaySavedFromTabla);

    await this.getEstadoFichaje();

    const todayIso = this.getTodayIsoLocal();
    const { horaEntrada, horaSalida } = await this.fetchPrimerEntradaUltimaSalidaDeHoy();
    if (horaEntrada || horaSalida) {
      this.lastDaySync = { fechaIso: todayIso, horaEntrada, horaSalida };

      if (this.estadoFichaje !== 2) {
        this.applyDayStateFromFichajes(horaEntrada, horaSalida);
      }
    }

    if (!this.hasPrimerFichajeHoy) {
      await this.getFirstConnection();
      this.getLastConnection();
    }

    // Si está en pausa, sí tiene sentido consultar pausa online
    if (this.estadoFichaje === 2) {
      this.getHoraPausa();
    }
  },


  beforeDestroy() {
    EventBus.$off("fichaje:day-saved", this.onDaySavedFromTabla);
    this.clearPolling();
    this.clearScheduled();
  },

  watch: {
    estadoFichaje(newVal) {
      if (newVal === 0) {
        this.pollData();
      } else if (newVal === 2) {
        this.getHoraPausa();
      } else {
        this.clearPolling();
      }
    },
  },
};
</script> 
