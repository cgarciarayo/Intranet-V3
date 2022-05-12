<template>
  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />

    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h2>{{this.pageTitle}}</h2>
    </div>

    <v-form ref="form" lazy-validation>
      <v-card class="ma-5 card-consultas" tile elevation="4">

          <v-row class="d-flex flex-row justify-space-between">
            <v-col cols="12" md="6" lg="7">
            <!-- Fecha inicio -->
              <v-row>
            <v-col
              cols="12"
              sm="6"
              md="6"
              lg="2">
              <v-menu
                  class="px-4 ma-4"
                  v-model="modalInit"
                  :close-on-content-click="false"
                  :nude-right="40"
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
                   @input="modalInit = false"
                    v-model="fechaInicio"
                    :max="fechaFin"
                    width="300"
                    type="month"
                    locale="es-ES"
                >
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Fecha fin -->
            <v-col
                cols="12"
                sm="6"
                md="6"
                lg="2">
              <v-menu
                  v-model="modalFin"
                  :close-on-content-click="false"
                  :nude-right="40"
                  :disabled="!fechaInicio"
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
                    @input="modalFin = false"
                    v-model="fechaFin"
                    :min="fechaInicio"
                    width="300"
                    type="month"
                    locale="es-ES"
                >
                </v-date-picker>
              </v-menu>
            </v-col>

            <!-- Campo de texto para buscar empleados -->
            <v-col
                cols="12"
                sm="6"
                md="6"
                lg="3">
              <v-text-field
                  class="text-field-class"
                  outlined
                  :value="selectedIds.join(', ')"
                  :label="$t('lEmployees')"
                  :disabled="empDisabled"
                  type="text"
                  clearable
                  readonly
                  append-icon="mdi-magnify"
                  @click="openDialogEmpleados()"
                  @click:clear="selectedEmpleados=[]; selectedIds=[]; manDisabled=false"
              >
              </v-text-field>
              <!-- Dialog de seleccion de empleado-->
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                  :empleadoSelected.sync="selectedEmpleados"
                  :singleSelection="false"
                  @cancel="dialogEmpleadoSelector = false;"
                  @save="saveEmpleadoSelector"
                  class="elevation-2"
              />
            </v-col>
            <!-- Campo de texto para buscar manager -->
            <v-col
                cols="12"
                sm="6"
                md="6"
                lg="3">
              <v-text-field
                  class="text-field-class"
                  outlined
                  :value="managerSelectedIds"
                  type="text"
                  clearable
                  append-icon="mdi-magnify"
                  :label="$t('lManagers')"
                  :disabled="manDisabled"
                  @click="openDialogManager()"
                  @click:clear="managerSelected=[]; managerSelectedIds=[]; empDisabled=false"
              >
              </v-text-field>
              <empleado-selector
                  :dialogEmpleadoSelector.sync="dialogManagerSelector"
                  :empleadoSelected.sync="managerSelected"
                  :empleadosList.sync="managerList"
                  :page-title="this.$t('tSelectManagers')"
                  :singleSelection="false"
                  :disabled="!selectedIds"
                  @cancel="dialogManagerSelector = false;"
                  @save="saveManagerSelector"
              >
              </empleado-selector>
            </v-col>
            <v-col
                cols="12"
                sm="6"
                md="6"
                lg="2">
              <v-autocomplete
                  outlined
                  class="text-field-class"
                  v-model="selectEstado"
                  :items="estadosArray"
                  item-text="estado"
                  clearable
                  :label="$t('lState')"
                  append-icon="mdi-magnify"
              >
              </v-autocomplete>
            </v-col>
              </v-row>
            </v-col>

            <v-row class="d-flex flex-row justify-end">
            <v-col >
              <v-row class="d-flex flex-row justify-end">

                <!-- Botones de buscar y exportar-->
                <v-btn
                    class=" ma-3"
                    right
                    @click="searchVacations"
                    color="primary"
                    :disabled="!fechaFin || !fechaInicio"
                >{{$t('bSearch')}}</v-btn>

                <v-tooltip top>
                  <template v-slot:activator="{ on, attrs }">
                    <v-btn
                        class=" ma-3 mr-4"
                        right
                        :loading="dialogLoadSpinner"
                        @click="confirmExport"
                        v-bind="attrs"
                        v-on="on"
                        color="primary"
                        :disabled="!fechaFin || !fechaInicio"
                    >{{$t('bExport')}}</v-btn>
                  </template>
                  <span>{{$t('ttExcelExport')}}</span>
                </v-tooltip>
              </v-row>
            </v-col>
            </v-row>


          </v-row>



        <v-card-subtitle v-if="employeesSelected">
          <!-- Leyendas de tipos de estado de solicitudes -->
          <v-row>
            <v-col class="text-center">
              {{  $t('lPending') }}
              <span style="background-color:#AED6F1; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center">
              {{  $t('lCancelled') }}
              <span style="background-color:#C44437; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center">
              {{ $t('lValidated') }}
              <span style="background-color:#7DCEA0;  padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center">
              {{ $t('lRejected') }}
              <span style="background-color:#F5B7B1; padding-left:19px; margin-left:5px"></span>
            </v-col>
            <v-col class="text-center">
              {{ $t('lEnjoyed') }}
              <span style="background-color:#F0F081; padding-left:19px; margin-left:5px" ></span>
            </v-col>
            <v-col class="text-center">
              {{ $t('lEnjoyedPending') }}
              <span style="border:solid #000000; padding-left:19px; margin-left:5px" ></span>
            </v-col>
          </v-row>
        </v-card-subtitle>
        <v-row>
          <div class="col">
        <v-text-field
            class="text-field-class mr-6"
            outlined
            v-model="search"
            v-if="employeesSelected"
           
            append-icon="mdi-magnify"
            :label="$t('lFilterCiaCode')"
            single-line
            hide-details
           ></v-text-field>
          </div>
              <div class="col m1"></div>
             <div class="col m1"></div>
        </v-row>
        <v-row>
        <v-data-table
            v-if="employeesSelected"
            :headers=headersFinal
            :items=listaFinal
            :search="search"
            sort-by=key
        >
          <template v-slot:body="{ items }">
            <tr v-for="item in items" :key="item.idCiaEmpleado">
              <td v-for="header in headersFinal" class="text-center" :key="header.idCiaEmpleado">
                <div v-if="header.value==='idCiaEmpleado'">
                  {{ item.idCiaEmpleado }}
                </div>
                <div v-else-if="header.value==='nombreCompleto'">
                  {{ item.nombreCompleto }}
                </div>
                <div v-else-if="header.value==='total'">
                  {{ item.total }}
                </div>
                <div v-else-if="header.value==='manager'">
                  {{ item.manager }}
                </div>
                <div v-else :class="item[header.value] !== undefined ? item[header.value].color : 'Ninguno'">
                  {{ item[header.value] ? item[header.value].value : 0 }}
                </div>
              </td>
            </tr>
          </template>
        </v-data-table>
        <!-- footer de la tabla-->
        <template v-slot:[`footer.page-text`]="props">
          {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
        </template>
        </v-row>
      </v-card>
    </v-form>
  </div>
</template>


<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import LoadSpinner from "@/components/LoadSpinner"
import validations from "@/mixins/validations";
import {gestionarErrores, mostrarSolicitudConfirmarOperacion, gestionarAvisos} from "@/mixins/gestionAvisos";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {vacacionesService} from "@/services/vacaciones/vacaciones.service";

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"

export default {
  name: "ConsultaVacacionesAdmin",

  components: {
    empleadoSelector,
    LoadSpinner,
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: '',
      fechaFin: '',

      // Modales de tiempo
      modalInit: false,
      modalFin: false,

      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [],
      selectedIds: [],
      empDisabled: false,

      // Variables para el selector de Manager
      dialogManagerSelector: false,
      managerSelected: [],
      managerSelectedIds: [],
      managerList: [],
      manDisabled: false,

      // Array que guarda la información con los empleados y sus vacaciones
      empleadosVacaciones: null,

      // String para filtro de búsqueda
      search: '',

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,

      // Lista para la tabla
      listaEmpleadosVacaciones: null,

      // Reglas de validación
      rules: {
        val: validations
      },

      // Valor seleccionado del combobox de estado
      selectEstado: "",

      // Valores posibles de estado
      estadosVacaciones:{
        pendientePL:{
          id: 10,
          descripcion: "Pendiente Validacion Pl",
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        pendienteManager:{
          id: 11,
          descripcion: "Pendiente Validacion Manager",
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        pendienteRRHH:{
          id: 12,
          descripcion: "Pendiente Validacion RRHH",
          estado: ESTADO_PENDIENTE,
          color: '#AED6F1'
        },
        rechazadaPL:{
          id: 13,
          descripcion: "Rechazada por Pl",
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        rechazadaManager:{
          id: 14,
          descripcion: "Rechazada por Manager",
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        rechazadaRRHH:{
          id: 15,
          descripcion: "Rechazada por RRHH",
          estado: ESTADO_RECHAZADA,
          color: '#F5B7B1'
        },
        validada:{
          id: 16,
          descripcion: "Validada",
          estado: ESTADO_VALIDADA,
          color: '#7DCEA0'
        },
        cancelada:{
          id: 17,
          descripcion: "Cancelada por el usuario",
          estado: ESTADO_CANCELADA,
          color: '#C44437'
        },
        disfrutada:{
          id: 18,
          descripcion: "Disfrutada",
          estado: ESTADO_DISFRUTADA,
          color: '#F0F081'
        },
        disfrutadaPendiente:{
          id: 19,
          descripcion: "Disfrutada pendiente de validacion",
          estado: ESTADO_DISFRUTADA_PENDIENTE,
          color: '#A5CE53'
        },
      },

      // Array de estados
      estadosArray: [
          ESTADO_PENDIENTE, ESTADO_CANCELADA, ESTADO_VALIDADA, ESTADO_RECHAZADA, ESTADO_DISFRUTADA, ESTADO_DISFRUTADA_PENDIENTE
      ],

      // Propiedades para el pie de tabla
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: '-1'}]
      },

      // Modal para la carga de datos
      loading: false,

      // Modal de la carga del excel
      dialogLoadSpinner: false,
      message: null,
      progressColor: 'blue',
    }
  },
  methods: {
    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados){
      this.selectedIds = []
      this.selectedEmpleados = empleados
      for(let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
      }
      this.dialogEmpleadoSelector = false
      this.manDisabled = empleados.length !== 0;
    },

    openDialogEmpleados(){
      this.dialogEmpleadoSelector = true
    },

    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param managers los empleados seleccionados
     */
    saveManagerSelector(managers){
      this.managerSelectedIds = []
      this.managerSelected = managers
      for(let mng of managers) {
        this.managerSelectedIds.push(mng.idCiaEmpleado)
      }
      this.dialogManagerSelector = false
      this.empDisabled = managers.length !== 0;
    },

    getResponsablesTecnicos() {
      this.managerList = []
      empleadosService.getAllManagers(true)
          .then((response) => {
            this.managerList = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    openDialogManager(){
      this.dialogManagerSelector=true
    },

    searchVacations(){
      if(this.$refs.form.validate()) {
        this.loading = true
        if(typeof this.selectEstado === "undefined") this.selectEstado = ""
        vacacionesService.getVacationRequestQueryAdmin(this.selectedIds.toString(), this.managerSelectedIds.toString(), this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado)
            .then((response) => {
              this.empleadosVacaciones = [];
              this.empleadosVacaciones = response.data
              if(this.empleadosVacaciones.length === 0){
                gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidays'))
              } else {
                this.employeesSelected = true
              }
              this.loading = false
            })
      }
    },

    confirmExport(){
      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportHolyDays'),this.$t('lExportHolidays'),
            this.$t('bCancel').toUpperCase(),this.$t('bExport').toUpperCase()).then((result) => {
          if (result.isConfirmed) {
            this.exportConsulta()
          }
        })
      }else{
        this.exportConsulta()
      }
    },
    exportConsulta(){
      if(this.$refs.form.validate()) {
        this.dialogLoadSpinner = true
        this.message = this.$t('lProcessingExcel')
        if(typeof this.selectEstado === "undefined") this.selectEstado = ""
        vacacionesService.exportConsultaAdmin(this.selectedIds.toString(), this.managerSelectedIds.toString(), this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado)
            .then((response) => {
              this.dialogLoadSpinner = false
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', 'VacacionesConsultaAdmin.xlsx');
              document.body.appendChild(link);
              link.click();
            }).catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          this.dialogLoadSpinner = false
        })
      }
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    headersFinal() {
      let header = []
      let p = {
        text: this.$t('lCode'),
        value: 'idCiaEmpleado',
        width: '150',
        align: 'center',
      }
      header.push(p)
      let q = {
        text: this.$t('lEmployee'),
        value: 'nombreCompleto',
        width: '220',
        align: 'left',
        sortable: false,
      }
      header.push(q)
      let r = {
        text: this.$t('lManager'),
        value: 'manager',
        width: '220',
        align: 'left',
        sortable: false,
      }
      header.push(r)
      let s = {
        text: this.$t('hTotal'),
        value: 'total',
        width: '60',
        align: 'center',
        sortable: false,
      }
      header.push(s)
      // tengo que recorrer desde fecha inicio hasta fecha fin poniendo 1 y 0
      let inicio = new Date(this.fechaInicio + '-01')
      let fin = new Date(this.fechaFin + '-31')
      while (fin.getTime() >= inicio.getTime()) {
        let currentMonth = inicio.getMonth() + 1;
        if (currentMonth < 10) {
          currentMonth = "0" + currentMonth;
        }
        let currenDate = inicio.getDate();
        if (currenDate < 10) {
          currenDate = "0" + currenDate;
        }
        let o = {
          text: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          value: inicio.getFullYear() + ' ' + (inicio.getMonth() + 1) + '-' + inicio.getDate(),
          width: "90",
          align: "center",
          sortable: false,
        };
        header.push(o);
        inicio.setDate(inicio.getDate() + 1);
      }

      return header;
    },
    listaFinal(){
      let lista = []
      let fInicio = new Date(this.fechaInicio + '-01')
      let fFin = new Date(this.fechaFin + '-31')
      this.empleadosVacaciones.forEach(function (emp){
        if(emp.value.length !== 0){
          let ob = {
            idCiaEmpleado: emp.key.idCiaEmpleado,
            nombreCompleto: emp.key.nombre + ' ' + emp.key.primerApellido + ' ' + emp.key.segundoApellido,
            manager: emp.key.manager.nombre + ' ' + emp.key.manager.primerApellido + ' ' + emp.key.manager.segundoApellido
          };

          let fechaPuntero = new Date(fInicio)
          while(fFin.getTime() > fechaPuntero.getTime()){
            ob[fechaPuntero.getFullYear() + ' ' + (fechaPuntero.getMonth() + 1) + '-' + fechaPuntero.getDate()] = {
              value: 0,
              color: "Ninguno",
            };
            fechaPuntero.setDate(fechaPuntero.getDate() + 1)
          }
          let contadorTotal = 0;
          emp.value.forEach(function (validacionVacacionesDTO) {

            validacionVacacionesDTO.periodosVacaciones.forEach(function (per) {
              let fechaPuntero2 = new Date(per.fechaInicio)
              let finPer = new Date(per.fechaFin)
              while(finPer.getTime() >= fechaPuntero2.getTime()){

                ob[fechaPuntero2.getFullYear() + ' ' + (fechaPuntero2.getMonth() + 1) + '-' + fechaPuntero2.getDate()] = {
                  value: 1,
                  color: validacionVacacionesDTO.solicitudesVacaciones.estadoVacaciones.estado,
                };
                fechaPuntero2.setDate(fechaPuntero2.getDate() + 1)
              }
            })
          })

          Object.values(ob).forEach(function (elemento){
            if(elemento.value === 1) contadorTotal = contadorTotal +1
          })
          // poner el total de 1s por persona
          ob["total"] = contadorTotal
          lista.push(ob)
        }
      })
      
      return lista;
    }
  },
  mounted() {
    this.getResponsablesTecnicos()
  }
}
</script>

<style scoped>
  .Pendiente {
    background-color: #AED6F1;
  }

  .Cancelada {
    background-color: #C44437;
  }

  .Validada {
    background-color: #7DCEA0;
  }

  .Rechazada {
    background-color: #F5B7B1;
  }

  .Disfrutada {
    background-color: #F0F081;
  }

  </style>