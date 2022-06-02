<template>
  <div>
    <load-spinner 
            :dialogLoadSpinner="dialogLoadSpinner"
            :message="message"
            />
    <componente-cabecera
                  ref="componenteCabecera"
                  :pageTitle="this.pageTitle"
                  :flagInitialMonth="true"
                  :flagFinalMonth="true"
                  :flagSelectorEmployee="true"
                  :flagEstadosVacaciones="true"
                  :flagManagers="true"
                  :estados = "estadosVacaciones"
                  :itemsEstadoVacaciones="estadosArray"
                  :searchFunction="searchVacations"
                  :exportFunction="confirmExport"
                  />

    <v-card v-if="employeesSelected" elevation="0" color="background3" class="rounded-xl pa-5 ma-2">
      <v-card-subtitle >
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
        <v-text-field
            class="text-field-class mx-3"
            outlined
            v-model="search"
            v-if="employeesSelected"
            append-icon="mdi-magnify"
            :label="$t('lFilterCiaCode')"
            single-line
            hide-details>
        </v-text-field>
      </v-row>
      <v-row>
        <v-data-table
            v-if="employeesSelected"
            :headers=headersFinal
            :items=listaFinal
            :search="search"
            sort-by=key
            :footer-props="footerProps"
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
  </div>
</template>

<script>
import validations from "@/mixins/validations";
import {gestionarErrores, mostrarSolicitudConfirmarOperacion, gestionarAvisos} from "@/mixins/gestionAvisos";
import {vacacionesService} from "@/services/vacaciones/vacaciones.service";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"

export default {
  name: "ConsultaVacacionesAdmin",
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
    LoadSpinner
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: '',
      fechaFin: '',

      // Variables para el selector de empleados
      selectedIdsEmployees: [],

      // Variables para el selector de Manager
      managerSelectedIds: [],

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

      // Modal de la carga del excel
      dialogLoadSpinner: false,
      message: null,
      progressColor: 'blue',
    }
  },
  methods: {
    
    searchVacations(){

      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectEstado = this.$refs.componenteCabecera.selectEstadoVacaciones
      this.managerSelectedIds = this.$refs.componenteCabecera.managerSelectedIds
      this.selectedIdsEmployees = this.$refs.componenteCabecera.selectedIdsEmployees
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

      this.loading = true
        if(typeof this.$refs.componenteCabecera.selectEstadoVacaciones === "undefined") this.$refs.componenteCabecera.selectEstadoVacaciones = ""

        vacacionesService.getVacationRequestQueryAdmin(this.selectedIdsEmployees.toString(), this.managerSelectedIds.toString(),
          this.fechaInicio +'-01', this.fechaFin +'-31', this.selectEstado)
            .then((response) => {
              this.empleadosVacaciones = [];
              this.empleadosVacaciones = response.data
              if(this.empleadosVacaciones.length === 0){
                this.dialogLoadSpinner = false
                gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidays'))
              } else {
                this.employeesSelected = true
                this.dialogLoadSpinner = false
              }
              this.dialogLoadSpinner = false
            })
    },

    confirmExport(){
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees

      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportHolidays'),this.$t('lExportHolidays'),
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
      
      this.dialogLoadSpinner = true
      this.message = this.$t('lProcessingExcel')

      if(typeof this.selectEstado === "undefined") this.selectEstado = ""
      vacacionesService.exportConsultaAdmin(this.selectedIds.toString(), this.managerSelectedIds.toString(), this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado)
          .then((response) => {
            this.dialogLoadSpinner = false
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', `VacacionesConsultaAdmin_${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`);
            document.body.appendChild(link);
            link.click();
          }).catch((error) => {
        gestionarErrores(error, 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        this.dialogLoadSpinner = false
      })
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
  },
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