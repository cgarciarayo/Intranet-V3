<template>
  <div class="mt-3">
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />

    <v-form ref="form" lazy-validation>
      <v-card elevation="0" color="background3" class="rounded-xl card-consultas px-10 mx-3 ">
        <v-row class=" px-5">
          <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
        </v-row>
          <v-row class="ml-0">
            <!-- Fecha inicio -->
            <v-col
                cols="6"
                md="2">
              <v-menu
                  class="px-4 ma-4"
                  ref="menuMesInicio"
                  v-model="modalInit"
                  :close-on-content-click="false"
                  transition="scale-transition"
                  offset-y
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      outlined
                      class="text-field-class"
                      :value="setSeparatorToDatePickerMonths(fechaInicio)"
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
                    width="375"
                    type="month"
                    locale="es-ES"
                >

                </v-date-picker>
              </v-menu>
            </v-col>
            <!-- Fecha fin -->
            <v-col
                cols="6"
                md="2">
              <v-menu
                  ref="menuMesFin"
                  v-model="modalFin"
                  :close-on-content-click="false"
                  :disabled="!fechaInicio"
                  transition="scale-transition"
                  offset-y
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                      outlined
                      class="text-field-class"
                      :value="setSeparatorToDatePickerMonths(fechaFin)"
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
                    width="375"
                    type="month"
                    locale="es-ES"
                >
                </v-date-picker>
              </v-menu>
            </v-col>
            <!-- Campo de texto para buscar empleados -->
            <v-col
                cols="12"
                sm="4"
                md="3">
              <v-text-field
                  outlined
                  class="text-field-class"
                  :value="empleadosIdsYNombres.join(', ')"
                  :label="$t('lEmployees')"
                  type="text" clearable
                  readonly
                  append-icon="mdi-magnify"
                  @click="openDialogEmpleados()"
                  @click:clear="selectedEmpleados=[]; selectedEmployeesIds=[]; empleadosIdsYNombres=[];"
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
            <!-- Campo de texto para buscar proyectos -->
            <v-col
                cols="12"
                sm="4"
                md="3">
              <v-text-field
                  outlined
                  class="text-field-class"
                  :value="selectedProjectsIds.join(', ')"
                  :label="$t('lProjects')"
                  type="text" clearable
                  append-icon="mdi-magnify"
                  @click="dialogProyectoSelector = true"
                  @click:clear="selectedProjects=[]; proyectosIdsYNombres=[]; selectedProjectsIds=[];"
                  readonly
              ></v-text-field>
              <!-- Dialog de seleccion de proyecto-->
              <proyecto-selector
                  :dialogProyectoSelector.sync="dialogProyectoSelector"
                  :proyectoSelected.sync="selectedProjects"
                  @cancel="dialogProyectoSelector=false"
                  @save="saveProyectoSelector"
                  class="elevation-2"
                  :singleSelection="false"
              />
            </v-col>

            <v-col
                cols="12"
                sm="4"
                md="2"
                >
              <v-autocomplete
                  outlined
                  class="text-field-class"
                  v-model="selectEstado"
                  :items="estadosArray"
                  item-text="estado"
                  clearable
                  :label="$t('lState')"
              >
              </v-autocomplete>
            </v-col>





          </v-row>
        <v-card-actions>
          <!-- Botones de buscar y exportar-->

          <v-btn
              class="mx-1"
              right
              @click="searchVacations"
              color="primary"
              :disabled="!fechaFin || !fechaInicio"
          >{{$t('bSearch')}}</v-btn>
          <v-tooltip content-class="custom-tooltip" top>
            <template v-slot:activator="{ on, attrs }">
              <v-btn
                  class=" ma-3"
                  right
                  @click="confirmExport"
                  v-bind="attrs"
                  v-on="on"
                  color="primary"
                  :disabled="!fechaFin || !fechaInicio"
              >{{$t('bExport')}}</v-btn>
            </template>
            <span>{{$t('ttExcelExport')}}</span>
          </v-tooltip>

        </v-card-actions>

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
                outlined
                class="text-field-class mr-6"
                v-model="search"
                v-if="employeesSelected"
                append-icon="mdi-magnify"
                :label="$t('lFilter')"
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
              :footer-props="footerProps"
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
        </v-row>
      </v-card>
    </v-form>
  </div>
</template>

<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import proyectoSelector from "@/components/ProyectoSelector";
import LoadSpinner from "@/components/LoadSpinner"
import validations from "@/mixins/validations";
import {gestionarErrores, mostrarSolicitudConfirmarOperacion, gestionarAvisos} from "@/mixins/gestionAvisos";
import {vacacionesService} from "@/services/vacaciones/vacaciones.service";
import {empleadosService} from '@/services/mantenimiento/empleados.service.js'
import {gestionProyectosService} from "../../services/proyectos/gestionProyectos.service";
import dateFormatting from "../../mixins/dateFormatting";

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"

export default {
  name: "consultaVacacionesRT",
  mixins:[dateFormatting],
  components: {
    empleadoSelector,
    proyectoSelector,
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
      selectedEmployeesIds: [],
      empleadosIdsYNombres: [],
      userLoggedIn: {},
      idUserLoggedIn: null,
      rolesEmployee:{},
      esAdmin: false,
      esRT: false,

      // Variables para el selector de proyectos
      dialogProyectoSelector: false,
      selectedProjectsIds:[],
      selectedProjects: [],
      proyectosIdsYNombres: [],
      projectIdsForRT:  [],

      // Array que guarda la información con los empleados y sus vacaciones
      empleadosVacaciones: null,

      // String para filtro de búsqueda
      search: '',

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,
      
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
    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados){
      this.selectedEmployeesIds = []
      this.empleadosIdsYNombres= []
      this.selectedEmpleados = empleados
      for(let emp of empleados) {
        this.selectedEmployeesIds.push(emp.idCiaEmpleado)
        this.empleadosIdsYNombres.push(emp.nombre + " " + emp.primerApellido)
      }
      this.dialogEmpleadoSelector = false
    },
    saveProyectoSelector(proyectos){
      this.dialogProyectoSelector = false
      this.selectedProjectsIds =  []
      this.proyectosIdsYNombres =  []
      this.selectedProjects =  proyectos
      for(let pro of proyectos) {
        this.selectedProjectsIds.push(pro.idProyecto)
        this.proyectosIdsYNombres.push(pro.idProyecto + " - " + pro.nombre)
      }
      console.log(this.selectedProjectsIds)
    },
    openDialogEmpleados(){
        this.dialogEmpleadoSelector = true
    },
    searchVacations(){
      if(this.$refs.form.validate()) {
        this.dialogLoadSpinner = true
        this.message = 'Realizando busqueda'
        if(typeof this.selectEstado === "undefined") this.selectEstado = ""
        vacacionesService.getVacationRequestQueryRT(this.selectedEmployeesIds.toString(),this.selectedProjectsIds.toString(), this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado)
            .then((response) => {
              this.empleadosVacaciones = [];
              this.empleadosVacaciones = response.data
              this.dialogLoadSpinner = false
              if(this.empleadosVacaciones.length === 0){
                gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidays'))
              } else {
                this.employeesSelected = true
              }
            })
      }
    },
    confirmExport(){
      if(this.selectedEmployeesIds.length===0 && this.selectedProjectsIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportHolidays'),this.$t('lExportVacationsRT'),
            this.$t('bCancel'),this.$t('bExport')).then((result) => {
          if (result.isConfirmed) {
            this.exportConsulta()
          }
          this.clearLists()
        })
      }else{
        this.exportConsulta()
        this.clearLists()
      }
    },
    clearLists(){
      this.selectedEmployeesIds = []
      this.selectedProjectsIds = []
    },
    getNombreProyectos() {
      let proyectos = []
      console.log(this.selectedProjects)
      this.selectedProjects.forEach(proyecto => {
        proyectos.push(proyecto.nombre)
      })
      console.log(proyectos)
      return proyectos
    },
    exportConsulta(){
      if(this.$refs.form.validate()) {
        this.dialogLoadSpinner = true
        this.message = 'Procesando excel'
        if(typeof this.selectEstado === "undefined") this.selectEstado = ""
        vacacionesService.exportConsultaRT(this.selectedEmployeesIds.toString(), this.selectedProjectsIds.toString(),this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado, this.getNombreProyectos(this.selectedProjects).toString())
            .then((response) => {
              this.dialogLoadSpinner = false
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download',`VacacionesConsultaRT_${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`);
              document.body.appendChild(link);
              link.click();
            }).catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          this.dialogLoadSpinner = false
        })
      }
    },
    getUserLogged(){
      let user = JSON.parse(this.$store.getters.user)
      this.userLoggedIn = user
      this.rolesEmployee = user.roles
      this.idUserLoggedIn = user.idCiaEmpleado
      this.checkRolUsser()
    },
    checkRolUsser(){
      for (let i =0; i<this.rolesEmployee.length; i++){
        if(this.rolesEmployee[i].idRol===1){ //rol de admin
          this.esAdmin=true
        }else if(this.rolesEmployee[i].idRol===5){ //rol de RT
          this.esRT=true
        }
      }
    },
    formatterDate(value) {
      if (value==null || value ==='') return null
      let date = new Date(value);
      return (date.getDate() < 10 ? "0" + date.getDate() : date.getDate()) +
          "/" +
          (date.getMonth() + 1 < 10
              ? "0" + (date.getMonth() + 1)
              : date.getMonth() + 1) +
          "/" +
          date.getFullYear();

    },

  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    fechaInicioFormatted(){
      return this.formatterDate(this.fechaInicio)
    },
    fechaFinFormatted(){
      return this.formatterDate(this.fechaFin)
    },
    headersFinal() {
      let header = []
      let p = {
        text: this.$t('lCode'),
        value: 'idCiaEmpleado',
        width: '150',
        align: 'left',
        sortable: false
      }
      header.push(p)
      let q = {
        text: this.$t('lEmployee'),
        value: 'nombreCompleto',
        width: '220',
        align: 'left',
        sortable: false
      }
      header.push(q)
      let r = {
        text: this.$t('lManager'),
        value: 'manager',
        width: '220',
        align: 'left',
        sortable: false
      }
      header.push(r)
      let s = {
        text: 'Total',
        value: 'total',
        width: '60',
        align: 'left',
        sortable: false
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
          sortable: false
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
    this.getUserLogged()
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