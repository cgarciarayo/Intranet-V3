<template>

  <div>
    <div class="mt-5 ml-5">
      <h2>{{ this.pageTitle }}</h2>
    </div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />
    <div>
      <v-card class="ma-5" title elevation="4">
        <v-row class="mx-2">
          <!-- Poner fecha de inicio -->
          <v-col cols="6" md="2">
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
                    :value="formatearFechaMes(fechaInicio)"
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
                  :max="nowDate"
                  type="month"
                  locale="es-ES"
              >
              </v-date-picker>
            </v-menu>
          </v-col>
          <!-- Fecha final -->
          <v-col cols="6" md="2">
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
                    :value="formatearFechaMes(fechaFin)"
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
                  :max="nowDate"
                  type="month"
                  locale="es-ES"
              >
              </v-date-picker>
            </v-menu>
          </v-col>
          <!-- Text-field para buscar Proyecto -->
          <v-col cols="12" sm="6" md="3">
            <v-text-field
                class="text-field-class"
                outlined
                :value="selectedProyectoId.join(', ')"
                :label="$t('tGestionProyectosProyecto')"
                type="text" clearable
                readonly
                append-icon="search"
                :disabled="!fechaFin"
                @click="dialogProyectoSelector = true"
                @click:clear="selectedProyectoId=[], selectedProyecto=[], selectedProName=[]"
            >
            </v-text-field>
            <proyecto-selector
                :dialog-proyecto-selector.sync="dialogProyectoSelector"
                :proyecto-selected.sync="selectedProyecto"
                @cancel="dialogProyectoSelector=false"
                @save="saveProyectoSelector"
            />
          </v-col>
           <!-- Text-field para buscar RT -->
          <v-col  cols="12" sm="6" md="3">
            <v-text-field
                class="text-field-class"
                outlined
                :value="selectedRTId.join(', ')"
                type="text" clearable
                append-icon="mdi-magnify"
                :label="$t('lRoleFilter1')"
                :disabled="!fechaFin"
                @click="dialogRTSelector = true"
                @click:clear="selectedRTId=[], selectedRT=[], selectedRTname=[]"
            >
            </v-text-field>
            <empleado-selector
                :dialogEmpleadoSelector.sync="dialogRTSelector"
                :empleadoSelected.sync="selectedRT"
                :empleadosList.sync="responsableTecnico"
                :page-title="this.$t('tSelectRT')"
                :singleSelection="false"
                @cancel="dialogRTSelector = false;"
                @save="saveRTSelector"
            >
            </empleado-selector>
          </v-col>
        </v-row>
        <v-card-actions>
          <!-- Botones de buscar y exportar-->
          <v-col class="text-right">
            <v-btn
                color="primary"
                :loading="dialogLoadSpinner"
                class="ma-4 btns-fichajes"
                @click="getCalidadProyectos"
                :disabled="!fechaInicio || !fechaFin"
            >
              {{ $t('bSearch') }}
            </v-btn>
            <v-btn
                color="primary"
                class="btns-fichajes"
                :loading="dialogLoadSpinner"
                :disabled="!fechaInicio || !fechaFin"
                @click="confirmExport"
            >
              {{ $t('bExport') }}
            </v-btn>
          </v-col>
        </v-card-actions>
      </v-card>
      <!--TABLA CON LOS DATOS DE CALIDAD-->
      <v-container fluid v-if="showDataTableProjects">
       
         <v-card-title>
            <v-text-field
                class="text-field-class"
                outlined
                  v-model="search"
                  append-icon="mdi-magnify"
                  :label="$t('ttSearchByNameOrCode')"
                  single-line
                  hide-details
                ></v-text-field>
                <v-spacer></v-spacer>
          </v-card-title>
        <v-data-table
                  :headers="headers"
                  :items="itemsProjects"
                  item-key="code"
                  :footer-props="footerProps"
                  :search="search"
                  class="elevation-1"
              >

              <template v-slot:[`item.oferta`]="{ item }">
                          <v-icon v-if="item.oferta" color="green">
                            {{item.oferta}}
                            mdi-checkbox-marked-circle
                          </v-icon>
                          <v-icon v-else color="orange">
                            mdi-minus-circle
                          </v-icon>
              </template>
              <template v-slot:[`item.pedido`]="{ item }">
                          <v-icon v-if="item.pedido" color="green">
                            {{item.pedido}}
                            mdi-checkbox-marked-circle
                          </v-icon>
                          <v-icon v-else color="orange">
                            mdi-minus-circle
                          </v-icon>
              </template>
              </v-data-table>
          
      </v-container>
    </div>
  </div>

</template>

<script>
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos"
import proyectoSelector from "@/components/ProyectoSelector"
import empleadoSelector from "@/components/EmpleadoSelector"
import LoadSpinner from "@/components/LoadSpinner"
import {consultasRentabilidadService} from "../../services/proyectos/consultasRentabilidad.service"
import {empleadosService} from "@/services/mantenimiento/empleados.service"

export default {

  name: 'consultasProyectosCalidad',
  components: {
    empleadoSelector,
    proyectoSelector,
    LoadSpinner
  },
  data() {
    return {
      //fecha de hoy para limitar date-pikcers
      nowDate: new Date().toISOString().slice(0, 10),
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
    
      //Dialogs
      dialogProyectoSelector: false,
      dialogRTSelector: false,

      //Selected Data in the dialogs
      selectedProyecto: null,
      selectedRT: null,

      //Selected data in form
      selectedRTId: [],
      selectedRTname: [],
      selectedProyectoId: [],
      selectedProName: [],
    
      // Boolean para mostrar la tabla
      showDataTableProjects: false,

      // String for searching
      search: '',
      // Model of the excel loading
      loadingExcel: false,
      // Modal loading
      dialogLoadSpinner: false,
      message: null,
      progressColor: 'blue',

      // Listas de proyectos
      itemsProjects: [],
      //lista de responsables técnicos
      responsableTecnico : [],

      //headers
      headers: [
        { text: this.$t('lCode'), value: 'codigo', align: 'left', sortable: true, filterable: true, width: '10%'},
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: true, filterable: true, width: '20%'},
        { text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: true, filterable: true, width: '15%'},
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: true, filterable: true, width: '15%'},
        { text: this.$t('lWarrantyDate'), value: 'fechaGarantia', align: 'left', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lState'), value: 'estado', align: 'left', sortable: true, filterable: true, width: '11%' },
        { text: this.$t('lOffer'), value: 'oferta', align: 'left', sortable: false, filterable: true, width: '7%' },
        { text: this.$t('lOrder'), value: 'pedido', align: 'left', sortable: false, filterable: true, width: '7%' },
        

      ],

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      
    }
  },
  methods: {

    formatearFechaMes(date) {
      if (date) {
        let fecha = date.toString().split("-")
        return fecha[1] + "/" + fecha[0]
      }
      else {
        return ""
      }
    },

    getCalidadProyectos(){
        this.dialogLoadSpinner = true
        this.message = this.$t('lSearching')
      consultasRentabilidadService.getCalidadProyectos(this.fechaInicio + '-01', this.fechaFin + '-31', this.selectedProyectoId, this.selectedRTId)
        .then( response => {
          this.itemsProjects = []
          this.itemsProjects = response.data
          if(this.itemsProjects.length != 0){
            this.dialogLoadSpinner = false
            this.showDataTableProjects = true
          }else{
            gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoDataProfitability'))
            this.dialogLoadSpinner = false
            this.showDataTableProjects = false
          }

        })
        .catch(error => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },

    clicked(value) {
      this.expanded.push(value)
    },

    confirmExport() {

      if (this.fechaInicio && this.fechaFin) {

        mostrarSolicitudConfirmarOperacion("question",this.$t("tExport"),this.$t("lExportGeneral"),this.$t("bCancel").toUpperCase(),this.$t("bExport").toUpperCase()).
        then((result) => {

          if (result.isConfirmed) {
            this.exportConsulta();
          }
        })
      } else {
        this.exportConsulta()
      }
    },

    exportConsulta(){
      this.dialogLoadSpinner = true
        this.message = this.$t("lProcessingExcel");
        
        consultasRentabilidadService.exportCalidadExcel(this.fechaInicio + '-01', this.fechaFin + '-31', this.selectedProyectoId, this.selectedRTId, this.selectedRTname, this.selectedProName)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", `Calidad Proyecto ${this.fechaInicio}-01 ${this.fechaFin}-31.xlsx`)
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            console.log(error)
          })
    },

    saveProyectoSelector(proyectos){
      this.selectedProyectoId = []
      this.selectedProName = []
      this.selectedProyecto = proyectos

      this.selectedProName = proyectos.map(function(pro) {
        return `${pro.idProyecto} - ${pro.nombre}`
      })

      for (let
       pr of proyectos) {
        this.selectedProyectoId.push(pr.idProyecto)
      }
      this.dialogProyectoSelector = false
    },

    getResponsableTecnico() {
      let idRolRT = 5
      empleadosService.getEmployeesByIdRol(idRolRT)
          .then((response) => {
            this.responsableTecnico = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })

          },
    
    saveRTSelector(responsablesTecnicos){
      this.selectedRTId = []
      this.selectedRTname = []
      this.selectedRT = responsablesTecnicos
      this.selectedRTname = responsablesTecnicos.map(function(rt) {
        return rt.nombre+' '+rt.primerApellido+' '+rt.segundoApellido
      } )
      for (let rt of responsablesTecnicos) {
        this.selectedRTId.push(rt.idCiaEmpleado)
      }
      this.dialogRTSelector = false
    },

    

  },
  computed: {

    pageTitle() {
      return this.$route.meta.title
    },
  },
  mounted() {
    this.getResponsableTecnico()
  },
}
</script>