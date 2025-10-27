<template>
  <div id="consulta-horas-totales">
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner" :message="message" />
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
    />

    <v-form ref="form" lazy-validation>
      <componente-cabecera
        ref="componenteCabecera"
        :page-title="pageTitle"
        :flag-initial-date="true"
        :flag-final-date="true"
        :flag-selector-employee="true"
        :flag-desglose="true"
        :export-function="confirmExport"
        :search-function="searchHorasTotales"
        :flagExport="flagExport"
      >
        <template #extra-actions>
          <v-btn class="mb-4 ml-3 rounded-lg" color="primary" @click="dialogMes=true">
            Exportar desglose mensual
          </v-btn>
        </template>
      </componente-cabecera>

      <v-card v-if="employeesSelected" elevation="0" color="background3" class="rounded-xl mt-5 mx-3">
        <v-tabs-items v-model="tabDif">
          <v-card elevation="0" color="background3" class="pa-4 mx-2 rounded-xl" tile>
            <v-tabs
              v-model="tab"
              class="pb-2 mb-2 rounded-lg"
              hide-slider
              centered
              background-color="background1"
              active-class="active-tab"
            >
              <v-tab
                v-for="emp in empleadosFichajesMap"
                :key="emp.idCiaEmpleado"
                class="ml-3"
                @click="selEmpleado(emp)"
              >
                {{ emp.idCiaEmpleado }} - {{ emp.nombreCompleto }}
                <v-btn icon small plain @click.stop="removeEmpleado(emp)">
                  <v-icon>mdi-close</v-icon>
                </v-btn>
              </v-tab>
            </v-tabs>
          </v-card>
          <v-tabs-items v-model="tab">
            <v-tab-item v-for="items in empleadosFichajesMap" :key="items.idCiaEmpleado">
              <v-row class="mt-6 ml-6">
                <h3>{{ $t('lTotalTime') }} - {{ secondsToHms(items.tiempoTotal) }}</h3>
              </v-row>

              <componente-tabla v-if="!showDes" :elements="listaFinal" :headers="headersFinal" />
              <componente-tabla
                v-else
                :elements="items.tiempoDia"
                :headers="headers"
                :flag-tooltip-estado="true"
              />
            </v-tab-item>
          </v-tabs-items>
        </v-tabs-items>
      </v-card>
    </v-form>

    <!-- Modal: Desgloose mensual -->
    <v-dialog v-model="dialogMes" max-width="420px">
      <v-card>
        <v-date-picker
          v-model="selectedMonth"
          type="month"
          locale="es-es"
          full-width
          reactive
          :allowed-dates="isMonthAllowed"
          @input="onMonthInput"
        />
        <v-card-actions class="justify-end">
          <v-btn color="primary" class="rounded-lg" @click="confirmarMes">
            Exportar
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>
</template>

<script>
import validations from "@/mixins/validations";
import { consultasHorasTotales } from "@/services/fichaje/consultasHorasTotales.service";
import componenteTabla from "@/components/ComponenteTabla";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "../../components/ComponenteCabecera.vue";
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: "ConsultaHorasTotales",
  mixins: [dateFormatting],
  components: {
    componenteTabla,
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos
  },
  data() {
    return {
      flagExport: false,
      stringAviso: '',
      titleAviso: '',
      icon: '',
      show: false,
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,

      page: 1,
      pageCount: 0,
      itemsPerPage: 10,
      itemsPerPageList: [5, 10, 15, 20],

      dialogLoadSpinner: false,
      message: '',

      fechaInicio: '',
      fechaFin: '',
      desglose: false,
      showDes: false,

      dialogEmpleadoSelector: false,
      empleadoSeleccionado: null,
      selectedIds: [],
      rules: { val: validations },

      empleadosFichajesMap: [],
      employeesSelected: false,
      tab: null,
      tabDif: null,
      headers: [
        { text: this.$t('lSigningDate'), value: 'fechaJornada', sortable: true, width: 'auto', align: 'left' },
        { text: this.$t('lConnectionTime'), value: 'tiempoTotal', width: 'auto', align: 'left' },
        { text: this.$t('lState'), value: 'estado.nombre', width: 'auto', align: 'left' },
      ],
      loading: false,
      loadingExcel: false,

      dialogMes: false,
      selectedMonth: null,
      earliestYYYYMM: '2018-03', 
    }
  },
  created() {
    const now = new Date();
    const mm = String(now.getMonth() + 1).padStart(2, '0');
    const candidate = `${now.getFullYear()}-${mm}`;
    this.selectedMonth = (candidate < this.earliestYYYYMM) ? this.earliestYYYYMM : candidate;
    console.info("[LOG] Componente montado. Mes inicial:", this.selectedMonth);
  },
  computed: {
    pageTitle() { return this.$route.meta.title },

    headersFinal() {
      const header = []
      let pos = this.selectedIds.indexOf(this.empleadoSeleccionado?.idCiaEmpleado)
      if (this.empleadosFichajesMap[pos] === null || pos === -1) pos = 0
      this.empleadosFichajesMap[pos]?.tiempoMes.forEach((x) => {
        header.push({ text: x.first, value: x.first })
      })
      return header
    },

    listaFinal() {
      const ob = {}
      const lista = []
      let pos = this.selectedIds.indexOf(this.empleadoSeleccionado?.idCiaEmpleado)
      if (this.empleadosFichajesMap[pos] === null || pos === -1) pos = 0
      for (const x of (this.empleadosFichajesMap[pos]?.tiempoMes || [])) {
        ob[x.first] = this.secondsToHms(x.second)
      }
      lista.push(ob)
      return lista
    },

    now() { return new Date() },
    currentYYYYMM() {
      const y = this.now.getFullYear();
      const m = String(this.now.getMonth() + 1).padStart(2, '0');
      return `${y}-${m}`;
    },
  },

  watch: {
    selectedMonth(newVal, oldVal) {
      if (newVal !== oldVal) {
        console.info("[LOG] Mes seleccionado en modal:", newVal, "(antes:", oldVal, ")");
      }
    }
  },

  methods: {
    onMonthInput(val) {
      console.info("[LOG] v-date-picker @input:", val);
    },

    activarSpinner() { this.dialogLoadSpinner = true },
    desactivarSpinner() { this.dialogLoadSpinner = false },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo && this.$refs.modalDialog.popUp()
    },

    getArrayNumPages(value) {
      const range = (s, e, st) => Array.from({ length: (e - s) / st + 1 }, (_, i) => s + (i * st));
      return range(1, value, 1);
    },
    deshabilitarPaginacion(pageCount) { return pageCount !== 1; },

    searchHorasTotales() {
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      this.fechaInicio = this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
      this.desglose = this.$refs.componenteCabecera.desglose

      if (this.$refs.form.validate()) {
        this.activarSpinner()
        this.message = this.$t('lPerformingSearch')

        this.loading = true
        consultasHorasTotales.getAllHorasTotalesByIdList(
          this.selectedIds.toString(),
          this.fechaInicio,
          this.fechaFin,
          this.desglose
        )
        .then((response) => {
          this.empleadosFichajesMap = response.data || []

          if (this.selectedIds.length === 0)
            this.selectedIds = this.empleadosFichajesMap.map(x => x.idCiaEmpleado)

          if (this.empleadoSeleccionado === null)
            this.empleadoSeleccionado = this.selectedIds[0]

          this.showDes = this.desglose
          this.employeesSelected = true
          this.loading = false
          console.info("[LOG] Búsqueda OK. Registros:", this.empleadosFichajesMap.length);
        })
        .catch((error) => {
          console.error("[LOG] Error búsqueda:", error);
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + (error.response?.headers?.["errorKey"] || '')), false, false);
        })
        .finally(() => {
          this.flagExport = !!this.empleadosFichajesMap[0]?.tiempoTotal
          this.desactivarSpinner()
        })
      }
    },

    confirmExport() {
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      if (this.selectedIds.length === 0) {
        this.gestionAvisos('question', this.$t('tExportSigning'), this.$t('lExportSigning'), true, true)
        this.$refs.modalDialog.popUpPromise()
          .then((r) => { if (r.isConfirmed) this.exportHorasTotales() })
      } else {
        this.exportHorasTotales()
      }
    },

    exportHorasTotales() {
      this.fechaInicio = this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
      this.desglose = this.$refs.componenteCabecera.desglose

      if (this.$refs.form.validate()) {
        this.activarSpinner()
        this.message = this.$t('lProcessingExcel')
        console.info("[LOG] Export normal →", {
          selectedIds: this.selectedIds,
          fechaInicio: this.fechaInicio,
          fechaFin: this.fechaFin,
          desglose: this.desglose
        })
        console.time("[TIMER] exportHorasTotales")

        consultasHorasTotales.exportHorasTotalesEmpleados(
          this.selectedIds.toString(),
          this.fechaInicio,
          this.fechaFin,
          this.desglose
        )
        .then(({ data, headers }) => {
          console.info("[LOG] Export normal OK (blob recibido).")

          // nombre desde Content-Disposition si viene
          let filename = 'InformeHorasTotales.xlsx'
          const dispo = headers?.['content-disposition'] || headers?.['Content-Disposition']
          const m = dispo && /filename\*?=(?:UTF-8'')?["']?([^;"']+)/i.exec(dispo)
          if (m?.[1]) filename = decodeURIComponent(m[1])

          const type = headers?.['content-type'] ||
            'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'

          const blob = new Blob([data], { type })
          const url = URL.createObjectURL(blob)

          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', filename)   // ← imprescindible
          document.body.appendChild(link)
          link.click()
          link.remove()
          URL.revokeObjectURL(url)
        })
        .catch((error) => {
          console.error("[LOG] Export normal ERROR:", error)
          this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + (error.response?.headers?.["errorKey"] || '')), false, false)
        })
        .finally(() => {
          console.timeEnd("[TIMER] exportHorasTotales")
          this.desactivarSpinner()
        })
      }
    },

    confirmarMes() {
      const startDay = `${this.selectedMonth}-01`; 
      console.info("[LOG] Click en Exportar mensual (POST específico) →", { startDay });

      this.activarSpinner();
      this.message = this.$t('lProcessingExcel');
      console.time("[TIMER] exportInformeMesCompleto");

      consultasHorasTotales.exportInformeMesCompleto(startDay)
        .then((response) => {
          console.info("[LOG] Export informe mes completo OK (blob recibido).");

          const url = window.URL.createObjectURL(new Blob([response.data]));
          const link = document.createElement('a');
          
          const [year, month] = this.selectedMonth.split('-');
          const monthNames = [
            'ENERO', 'FEBRERO', 'MARZO', 'ABRIL', 'MAYO', 'JUNIO',
            'JULIO', 'AGOSTO', 'SEPTIEMBRE', 'OCTUBRE', 'NOVIEMBRE', 'DICIEMBRE'
          ];
          const mesMayus = monthNames[parseInt(month, 10) - 1];
          const fileName = `DesgloseMensualFichajes_${mesMayus}_${year}.xlsx`;

          link.href = url;
          link.setAttribute('download', fileName);
          document.body.appendChild(link);
          link.click();

          console.info(`[LOG] Archivo descargado correctamente como: ${fileName}`);
        })
        .catch((error) => {
          console.error("[LOG] Export informe mes completo ERROR:", error);
          const title = this.$te('tErrorAlert') ? this.$t('tErrorAlert') : 'Error';
          const msg = 'No se pudo exportar el informe mensual.';
          this.gestionAvisos('error', title, msg, false, false);
        })
        .finally(() => {
          console.timeEnd("[TIMER] exportInformeMesCompleto");
          this.desactivarSpinner();
          this.dialogMes = false;
        });
    },

    secondsToHms(d) {
      d = Number(d)
      let h = Math.floor(d / 3600)
      let m = Math.floor((d % 3600) / 60)
      if (h === 0 && m === 0) return '--'
      if (h < 10) h = '0' + h
      if (m < 10) m = '0' + m
      return h + ':' + m
    },

    isMonthAllowed(value) {
      let ym;
      if (typeof value === 'string') {
        ym = value.length >= 7 ? value.slice(0, 7) : value; 
      } else if (value instanceof Date) {
        ym = `${value.getFullYear()}-${String(value.getMonth() + 1).padStart(2, '0')}`;
      } else {
        return false;
      }
      return ym >= this.earliestYYYYMM && ym <= this.currentYYYYMM;
    },

    selEmpleado(emp) { this.empleadoSeleccionado = emp },

    removeEmpleado(empleado) {
      const idx = this.empleadosFichajesMap.indexOf(empleado)
      if (idx > -1) this.empleadosFichajesMap.splice(idx, 1)
      const i = this.selectedIds.indexOf(empleado.idCiaEmpleado)
      if (i > -1) this.selectedIds.splice(i, 1)
    },
  }
}
</script>
