<template>
  <div>
    <v-form ref="form" lazy-validation>
      <v-card elevation="0" color="background3" class="rounded-xl  card-consultas px-10 py-5">
        <v-row>
          <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
        </v-row>
        <v-row>
          <v-text-field
              outlined
              class="text-field-class mr-6"
              v-model="search"
              :value="selectedEmpleadosNombres.join(',')"
              v-if="employeesSelected"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
          ></v-text-field>
        </v-row>
        <v-row >
          <!-- Fecha inicio -->
          <v-col cols="12" sm="2">
            <v-menu ref="menuMesInicio"
                    v-model="modalInit" :close-on-content-click="false"
                    :nude-right="40" transition="scale-transition" offset-y>
              <template v-slot:activator="{ on, attrs }">
                <v-text-field outlined class="text-field-class"
                              :value="setSeparatorToDatePickerMonths(fechaInicio)" :rules="[rules.val.required]" append-icon="mdi-calendar-month"
                              :label="$t('lInitialMonth')" :placeholder="$t('lRequiredPlaceholder')"
                              readonly v-bind="attrs" v-on="on">
                </v-text-field>
              </template>
              <v-date-picker @input="modalInit = false"
                             v-model="fechaInicio" :max="fechaFin" width="375"
                             type="month" locale="es-ES">
              </v-date-picker>
            </v-menu>
          </v-col>
          <!-- Fecha fin -->
          <v-col cols="12" sm="2">
            <v-menu ref="menuMesFin" v-model="modalFin"
                    :close-on-content-click="false" transition="scale-transition" offset-y>
              <template v-slot:activator="{ on, attrs }">
                <v-text-field
                    outlined class="text-field-class"
                    :value="setSeparatorToDatePickerMonths(fechaFin)" :rules="[rules.val.required]"
                    append-icon="mdi-calendar-month-outline"
                    :label="$t('lFinalMonth')" :disabled="!fechaInicio"
                    readonly v-bind="attrs" v-on="on" :placeholder="$t('lRequiredPlaceholder')">
                </v-text-field>
              </template>
              <v-date-picker @input="modalFin = false"
                             v-model="fechaFin" :min="fechaInicio" width="375" type="month" locale="es-ES">
              </v-date-picker>
            </v-menu>
          </v-col>
          <!-- Campo de texto para buscar empleados -->
          <v-col cols="12" sm="5">
            <v-text-field outlined class="text-field-class"
                          :value="selectedIds.join(', ')" :label="$t('lEmployees')"
                          type="text"  readonly append-icon="mdi-magnify"
                          @click="openDialogEmpleados()">
            </v-text-field>
            <!-- Dialog de seleccion de empleado-->
            <empleado-selector :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                               :empleadoSelected.sync="selectedEmpleados" :singleSelection="false"
                               @cancel="dialogEmpleadoSelector = false;" @save="saveEmpleadoSelector"
                               class="elevation-2"/>
          </v-col>
          <v-col cols="12" sm="3">
            <v-autocomplete outlined
                            class="text-field-class" v-model="selectEstado"
                            :items="estadosArray"
                            item-text="estado" :label="$t('lState')">
            </v-autocomplete>
          </v-col>
        </v-row>
        <v-row> <!-- Botones de buscar y exportar-->
          <v-btn @click="searchVacations" color="primary" :disabled="!fechaInicio || !fechaFin">
            {{$t('bSearch')}}
          </v-btn>
          <v-tooltip content-class="custom-tooltip" top>
            <template v-slot:activator="{ on, attrs }">
              <v-btn class="ml-3" @click="confirmExport"
                     v-bind="attrs" v-on="on" color="primary" :disabled="!fechaInicio || !fechaFin">
                {{$t('bExport')}}
              </v-btn>
            </template>
            <span>{{$t('ttExcelExport')}}</span>
          </v-tooltip>
        </v-row>
      </v-card>
      <v-card elevation="0" color="background3" class="rounded-xl  card-consultas mt-5"  v-if="employeesSelected">
        <v-card-subtitle>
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
          <v-col cols="12" sm="6">

          </v-col>
        </v-row>
        <v-row>
        <v-data-table v-if="employeesSelected" :headers=headersFinal
            :items=listaFinal :search="search" class="fluid-table"
            :footer-props="footerProps" sort-by=key>
          <template v-slot:body="{ items }">
            <tr v-for="item in items" :key="item.idCiaEmpleado">
              <td v-for="header in headersFinal" class="text-center headcol" :key="header.idCiaEmpleado">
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
            <tr>
              <td>

              </td>
            </tr>
          </template>
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
        </v-row>

      </v-card>
    </v-form>
  </div>
</template>


<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import validations from "@/mixins/validations";
import {gestionarErrores, mostrarSolicitudConfirmarOperacion, gestionarAvisos} from "@/mixins/gestionAvisos";
import {vacacionesService} from "@/services/vacaciones/vacaciones.service";
import dateFormatting from "../../mixins/dateFormatting";

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"

export default {
  name: "ConsultaVacacionesDirector",
  mixins:[dateFormatting],

  components: {
    empleadoSelector,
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
      selectedEmpleadosNombres: [],
      selectedIds: [],

      // Array que guarda la información con los empleados y sus vacaciones
      empleadosVacaciones: null,

      // String para filtro de búsqueda
      search: '',

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,


      // Reglas de validación
      rules: {val: validations},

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
    }
  },
  methods: {
    parseDate (date) {
      if (date==null || date ==='') return null

      return date.split('-').reverse().join('/')
    },
    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados){
      this.selectedIds = []
      this.selectedEmpleados = empleados
      this.selectedEmpleadosNombres = []
      for(let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado)
        this.selectedEmpleadosNombres.push(emp.nombre + " " + emp.primerApellido)
      }
      this.dialogEmpleadoSelector = false
    },

    openDialogEmpleados(){
      this.dialogEmpleadoSelector = true
    },

    searchVacations(){
      if(this.$refs.form.validate()) {
        if(typeof this.selectEstado === "undefined") this.selectEstado = ""
        vacacionesService.getVacationRequestQueryDirector(this.selectedIds.toString(),this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado)
            .then((response) => {
              this.empleadosVacaciones = [];
              this.empleadosVacaciones = response.data
              if(this.empleadosVacaciones.length === 0){
                gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidays'))
              } else {
                this.employeesSelected = true
              }
            })

      }
    },

    confirmExport(){
      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportHolidays'),this.$t('lExportHolidays'),
            this.$t('bCancel'),this.$t('bExport')).then((result) => {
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
        if(typeof this.selectEstado === "undefined") this.selectEstado = ""
        vacacionesService.exportConsultaDirector(this.selectedIds.toString(),this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado)
            .then((response) => {
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', `VacacionesConsultaDirector_${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`);
              document.body.appendChild(link);
              link.click();
            }).catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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
        align: 'left',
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
        align: 'left',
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