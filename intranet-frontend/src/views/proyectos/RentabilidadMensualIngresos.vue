<template>
  <div>
    <div class="mt-5 ml-5">
      <h2>{{ this.pageTitle }}</h2>
    </div>

    <div>
      <v-card class="ma-5" title elevation="4">
        <v-row class="mx-2">
          <!-- Poner fecha de inicio -->
          <v-col cols="6" sm="3">
            <v-menu
                ref="menuMesInicio"
                v-model="modalFechaIni"
                :close-on-content-click="false"
                :return-value.sync="fechaInicio"
                transition="scale-transition"
                offset-y
            >
              <template v-slot:activator="{ on, attrs }">
                <v-text-field
                    class="text-field-class"
                    outlined
                    v-model="fechaInicio"
                    :rules="[rules.val.required]"
                    append-icon="mdi-calendar-month"
                    :label="$t('lInitialMonth')"
                    readonly
                    v-bind="attrs"
                    v-on="on"
                ></v-text-field>
              </template>
              <v-date-picker
                  @input="$refs.menuMesInicio.save(fechaInicio), modalFechaIni = false"
                  v-model="fechaInicio"
                  :max="fechaFin"
                  type="month"
                  locale="es-ES"
              >
              </v-date-picker>
            </v-menu>
          </v-col>
          <!-- Fecha final -->
          <v-col cols="6" sm="3">
            <v-menu
                ref="menuMesFin"
                v-model="modalFechaFin"
                :close-on-content-click="false"
                :return-value.sync="fechaFin"
                transition="scale-transition"
                offset-y
            >
              <template v-slot:activator="{ on, attrs }">
                <v-text-field
                    class="text-field-class"
                    outlined
                    v-model="fechaFin"
                    :rules="[rules.val.required]"
                    append-icon="mdi-calendar-month-outline"
                    :label="$t('lFinalMonth')"
                    :disabled="!fechaInicio"
                    readonly
                    v-bind="attrs"
                    v-on="on"
                ></v-text-field>
              </template>
              <v-date-picker
                  @input="$refs.menuMesFin.save(fechaFin), modalFechaFin=false"
                  v-model="fechaFin"
                  :min="fechaInicio"
                  type="month"
                  locale="es-ES"
              >
              </v-date-picker>
            </v-menu>
          </v-col>
        </v-row>
        <v-row class="mx-2">
          <!-- Text-field para buscar Unidad de Ejecución -->
          <v-col cols="12" sm="4">
            <v-text-field
                class="text-field-class"
                outlined
                :value="selectedUEId"
                :label="$t('lEU')"
                type="text"
                clearable
                append-icon="mdi-magnify"
                @click="dialogUESelector = true"
                @click:clear="selectedUEId=[], selectedUE=[]"

            >
            </v-text-field>
            <UnidadesEjecucionSelector
                :dialogUnidadesEjecucionSelector.sync="dialogUESelector"
                :unidadesSelected.sync="selectedUE"
                :unidadesEjecucionList.sync="unidadesEjecucion"
                :singleSelection="false"
                @cancel="dialogUESelector=false"
                @save="saveUESelector"
            >
            </UnidadesEjecucionSelector>
          </v-col>
          <!-- Text-field para buscar Proyecto -->
          <v-col cols="12" sm="4">
            <v-text-field
                class="text-field-class"
                outlined
                :value="selectedProyectoId.join(', ')"
                :label="$t('tGestionProyectosProyecto')"
                type="text" clearable
                readonly
                append-icon="search"
                @click="dialogProyectoSelector = true"
                @click:clear="selectedProyectoId=[], selectedProyecto=[]"
            >
            </v-text-field>
            <proyecto-selector
                :dialog-proyecto-selector.sync="dialogProyectoSelector"
                :proyecto-selected.sync="selectedProyecto"
                @cancel="dialogProyectoSelector=false"
                @save="saveProyectoSelector"
            />
          </v-col>
          <!-- Text-field para buscar Cliente -->
          <v-col cols="12" sm="4">
            <v-text-field
                class="text-field-class"
                outlined
                :value="selectedClienteId"
                :label="$t('lClient')"
                type="text"
                clearable
                readonly
                append-icon="mdi-magnify"
                @click="dialogClienteSelector = true"
                @click:clear="selectedCliente=[], selectedClienteId=[]"
            >
            </v-text-field>
            <cliente-selector
                :dialogListaClientes.sync="dialogClienteSelector"
                :clientSelected.sync="selectedCliente"
                @cancel="dialogClienteSelector = false;"
                @save="saveClienteSelector"
            />
          </v-col>
        </v-row>
        <v-card-actions>
          <!-- Botones de buscar y exportar-->
          <v-col>
            <v-btn
                color="primary"
                class="ma-4 btns-fichajes"
                @click="getRentabilidadProyectos"
                :disabled="!fechaInicio || !fechaFin"
            >
              {{ $t('bSearch') }}
            </v-btn>
            <v-btn
                color="primary"
                class="btns-fichajes"
                :loading="loadingExcel"
                :disabled="!fechaInicio || !fechaFin"
            >
              {{ $t('bExport') }}
            </v-btn>
          </v-col>
        </v-card-actions>
      </v-card>

      <!--TABLA PROYECTOS CON RENTABILIDAD-->
      <v-card class="mx-5 mt-10" tile elevation="4" v-if="showProyectosRentabilidad">
        <v-card-title style="font-size:3ex">
          <span> {{ $t('tProjectsWithProfitabilityData') }} </span>
          <v-spacer></v-spacer>
          <v-checkbox
              v-model="projectsFilterValueRentabilidad"
              :label="$t('lSeeActives2')"
          >
          </v-checkbox>
        </v-card-title>
        <v-card-subtitle>
          <v-card-subtitle>
            <v-row>
              <v-col class="text-center">
                {{  this.rent.baja }}
                <span style="background-color:#F44336; padding-left:19px; margin-left:5px"></span>
              </v-col>
              <v-col class="text-center">
                {{  this.rent.media }}
                <span style="background-color:#e8e40c; padding-left:19px; margin-left:5px"></span>
              </v-col>
              <v-col class="text-center">
                {{ this.rent.buena }}
                <span style="background-color:#4CAF50; padding-left:19px; margin-left:5px"></span>
              </v-col>
              <v-icon @click="dialogInfoLeyendaEstado=true">
                mdi-help
              </v-icon>
            </v-row>
          </v-card-subtitle>


        </v-card-subtitle>
        <v-data-table
            class="tabla"
            :headers="headersProyectoRentabilidad"
            :items="filteredProjectsRentabilidad"
            sort-by="proyecto.idProyecto"
            :footer-props="footerProps"
        >

          <template v-slot:[`item.estado`]="{ item }">
            <v-chip :color="getColor(item.estado)" dark>
              {{ item.estado }}
            </v-chip>
          </template>

          <template v-slot:[`item.actions`]="{item}">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    color="primary"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="editItem(item)"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('tEditProyect') }}</span>
            </v-tooltip>
          </template>
        </v-data-table>
      </v-card>

      <!--TABLA PROYECTOS SIN RENTABILIDAD-->
      <v-card class="mx-5 mt-10" tile elevation="4" v-if="showProyectosSinRentabilidad">
        <v-card-title style="font-size:3ex">
          <span> {{ $t('tProjectsWithoutProfitabilityData') }} </span>
          <v-spacer></v-spacer>
          <v-checkbox
              v-model="projectsFilterValueSinRentabilidad"
              :label="$t('lSeeActives2')"
          >
          </v-checkbox>
        </v-card-title>

        <v-data-table
            class="tabla"
            :headers="headersProyectoSinRentabilidad"
            :items="filteredProjectsSinRentabilidad"
            sort-by="proyecto.idProyecto"
            :footer-props="footerProps"
        >

          <template v-slot:[`item.actions`]="{item}">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    color="primary"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="editItem(item)"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('tEditProyect') }}</span>
            </v-tooltip>
          </template>
        </v-data-table>
      </v-card>
    </div>

    <!-- DIALOGO INFORMACION LEYENDA ESTADO RENTABILIDAD-->
    <v-dialog
        v-model="dialogInfoLeyendaEstado"
        max-width="1000px"
        overlay-opacity="0"
        transition="dialog-bottom-transition">
      <div>
        <v-card>
          <v-card-title>
          <div class="mt-5 pl-5">
            <h1>{{ $t('tLegendProfitabilityProject') }}</h1>
          </div>
          </v-card-title>
          <v-card-text>
            <v-data-table
                  :headers="headersLeyenda"
                  :items="itemsLeyenda"
                  disable-pagination
                  disable-filtering
                  disable-sort
                  hide-default-footer
                  class="elevation-1"
                  style="margin: 5px"
              >
                <template v-slot:[`item.estado`]="{ item }">
                  <v-chip :color="getColor(item.estado)" dark>
                    {{ item.estado }}
                  </v-chip>
                </template>
            </v-data-table>
          </v-card-text>
        </v-card>
      </div>
    </v-dialog>
  </div>


</template>

<script>
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos"
import UnidadesEjecucionSelector from "@/components/UnidadesEjecucionSelector"
import proyectoSelector from "@/components/ProyectoSelector"
import clienteSelector from "@/components/ClientsSelector"
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service"
import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";

export default {
  name: 'consultaRentabilidadMensualIngresos',
  components: {
    UnidadesEjecucionSelector,
    proyectoSelector,
    clienteSelector,
  },
  data() {
    return {
      // Rules of validation
      rules: {
        val: validations
      },

      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      // Validation variable
      validFechas: false,

      // Modals of time
      modalFechaIni: false,
      modalFechaFin: false,

      buscar: false,
      

      //Dialogs
      dialogUESelector: false,
      dialogProyectoSelector: false,
      dialogClienteSelector: false,

      //Selected Data in the dialogs
      selectedUE: null,
      selectedProyecto: null,
      selectedCliente: null,

      //Selected data in form
      selectedIds: [],
      selectedUEId: [],
      selectedProyectoId: [],
      selectedClienteId: [],

      //Data from back-end
      unidadesEjecucion: [],

      // Boolean para mostrar tablas
      showProyectosRentabilidad: false,
      showProyectosSinRentabilidad: false,

      // String for searching
      search: '',
      // Model of the excel loading
      loadingExcel: false,

      // Listas de proyectos
      itemsProyectoRentabilidad: [],
      itemsProyectoSinRentabilidad: [],

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
    }
  },
  methods: {

    editItem(item) {
      let idProyectoEdit = item.codigo.toString();
      this.$router.push('/intranet/gestionProyectos/proyecto/' + idProyectoEdit + '/rentabilidad');
    },

    searchConsultaAdmin() {
      this.buscar = true
    },

    saveUESelector(unidadesEjecucion){
      this.selectedUEId = []
      this.selectedUE = unidadesEjecucion
      for (let ue of unidadesEjecucion) {
        this.selectedUEId.push(ue.idUnidadEjecucion)
      }
      this.dialogUESelector = false
    },

    saveProyectoSelector(proyectos){
      this.selectedProyectoId = []
      this.selectedProyecto = proyectos
      for (let pr of proyectos) {
        this.selectedProyectoId.push(pr.idProyecto)
      }
      this.dialogProyectoSelector = false
    },

    saveRTSelector(responsablesTecnicos){
      this.selectedRTId = []
      this.selectedRT = responsablesTecnicos
      for (let rt of responsablesTecnicos) {
        this.selectedRTId.push(rt.idCiaEmpleado)
      }
      this.dialogRTSelector = false
    },

    saveRCSelector(responsablesComerciales){
      this.selectedRCId = []
      this.selectedRC = responsablesComerciales
      for (let rc of responsablesComerciales) {
        this.selectedRCId.push(rc.idCiaEmpleado)
      }
      this.dialogRCSelector = false
    },

    saveClienteSelector(clientes){
      this.selectedClienteId = []
      this.selectedCliente = clientes
      for (let cl of clientes) {
        this.selectedClienteId.push(cl.idCliente)
      }
      this.dialogClienteSelector = false
    },

    getEU() {
      this.unidadesEjecucion = []
      let filteredActive = true;
      unidadesEjecucionService.getEU(filteredActive)
          .then((response) => {
            this.unidadesEjecucion = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    getRentabilidadProyectos() {
      consultasRentabilidadService.getRentabilidadProyectos(this.fechaInicio + '-01', this.fechaFin + '-31', this.selectedProyectoId, this.selectedUEId, this.selectedRTId, this.selectedRCId, this.selectedClienteId)
          .then((response) => {
            this.itemsProyectoRentabilidad = response.data.key
            this.showProyectosRentabilidad = response.data.key.length != 0
            this.itemsProyectoSinRentabilidad = response.data.value
            this.showProyectosSinRentabilidad = response.data.value.length != 0
            if(!this.showProyectosRentabilidad && !this.showProyectosSinRentabilidad)
              gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoDataProfitability'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    getColor (estado) {
      if (estado === 'Baja') return 'red'
      else if (estado === 'Media') return 'yellow'
      else return 'green'
    },
  },
  computed: {

    pageTitle() {
      return this.$route.meta.title
    },
  },
  mounted() {
    this.getEU()
  },
}
</script>