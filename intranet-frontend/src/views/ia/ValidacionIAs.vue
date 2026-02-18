<template>

  <div>
    <load-spinner
        :dialogLoadSpinner="dialogLoadSpinner"
        :message="message"
    />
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
    <!--El primer componente cabecera se ha comentado porque es el que permite traer cualquier periodo de validacion
    Se ha usado el segundo que solo permite validar en base al periodo de validación de V2-->
    <!--<componente-cabecera ref="componenteCabecera" :pageTitle="this.pageTitle" :flagInitialDate="true" :searchFunction="getIAs"/>-->
    <componente-cabecera
        ref="componenteCabecera"
        :pageTitle="this.pageTitle"
        :flag-week-date="true"
        :searchFunction="getIAs"/>
	  <v-card elevation="0" color="background3" class="rounded-xl card-formValidacionIA pa-5 mb-3 mx-3"
	          v-show="periodosIAsPendientes.length>0">
		  <v-row>
			  <v-col cols="12" md="12">
				  <span>{{ $t('lPeriodsPending2Validate') }}: </span>
				  <label>{{formatPendingPeriods(periodosIAsPendientes)}}</label>
			  </v-col>
		  </v-row>
	  </v-card>
    <v-card elevation="0" color="background3" class="rounded-xl card-formValidacionIA pa-5 mb-10 mx-3"
            v-show="!iasPendientesValidar">
      <v-row>
        <v-col cols="6" md="6">
          <span>{{ $t('lPeriodAllocationIs') }}: </span>
          <label>{{
              (this.fechas[0]).split('-')[2] + " " + this.monthNames[parseInt((this.fechas[0]).split('-')[1], 10) - 1] + " - " +
              (this.fechas[6]).split('-')[2] + " " + this.monthNames[parseInt((this.fechas[6]).split('-')[1], 10) - 1]
            }}
          </label>
        </v-col>
      </v-row>
    </v-card>

    <!-- Ias modificadas -->
    <v-row class="ma-5 pb-2" v-if="mostrarIAsRechazadas">
      <div><h2>{{ $t('lModifiedIAs') }}</h2></div>
    </v-row>
    <v-card elevation="0" color="background3" v-show="mostrarIAsRechazadas"
            class="rounded-xl ma-5 pb-2 card-formValidacionIA" tile v-for="(item, key) in iasRechazadasItems"
             :key="`${key}-modificadas`"> <!-- Se añade un sufijo a la key para que se diferencia de las pendientes -->
      <v-row class="d-flex flex-row justify-space-between">
        <h3 class="ma-5"> {{ createStringProject(item, key) }} </h3>
        <div>
          <v-tooltip v-if="!isProyect0(key)" content-class="custom-tooltip" top>
            <template v-slot:activator="{ on, attrs }">
              <v-icon
                  class="mr-4 mt-5"
                  v-bind="attrs"
                  v-on="on"
                  @click="getEmployeesWithoutIA(key, fechas[0], fechas[6])"
              >
                info
              </v-icon>
            </template>
            <span>{{ $t('tEmployeesWithoutIA') }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" top>
            <template v-if="logicaVShow(key, 0)" v-slot:activator="{ on, attrs }">
              <v-icon
                  class="mr-4 mt-5"
                  v-bind="attrs"
                  v-on="on"
                  @click="funcionamientoBtn(key,0)"
              >
                mdi-menu-up
              </v-icon>
            </template>
            <template v-else v-slot:activator="{ on, attrs }">
              <v-icon
                  class="mr-4 mt-5"
                  v-bind="attrs"
                  v-on="on"
                  @click="funcionamientoBtn(key,0)"
              >
                mdi-menu-down
              </v-icon>
            </template>
            <span>{{ $t('tSeeImputations') }}</span>
          </v-tooltip>
        </div>
      </v-row>
      <v-card elevation="0" color="background3" v-for="(obj,e) in item" :key="e"
              v-show="logicaVShow(obj[0].imputacionProyecto.idProyecto, 0)">
        <componente-tabla
            v-if="mostrarIAsRechazadas"
            :info-actividad="true"
            :headers="imputacionHeaders"
            :elements="loadData(obj)"
            :callReject="confirmRejectIA"
            :callAccept="confirmValidateIA"
            :loading-data="showLoading"
            :flag-validacion-ia-rt-val="true"
            :no-paginacion="true"
            :obj="obj"
        ></componente-tabla>
      </v-card>
      <v-card-actions v-if="mapProyectos.get([key, 0].toString())">
        <v-btn color="primary" @click="validateAllModificated(iasRechazadasItems,key)">Validar todas</v-btn>
      </v-card-actions>
    </v-card>

    <!-- IAs pendientes de validar incluida la del proy 0 cuando se es manager -->
    <v-row class="ma-5 pb-2" v-if="mostrarIAs">
      <div><h2>{{ $t('lValidatorProject') }}</h2></div>
    </v-row>
    <v-card elevation="0" color="background3" v-show="mostrarIAs" class="rounded-xl ma-5 pb-2 card-formValidacionIA"
            tile v-for="(item,key) in iasItems" 
            :key="`${key}-pendiente`"> <!-- Se añade un sufijo a la key para que se diferencia de las pendientes -->
      <v-row class="d-flex flex-row justify-space-between">
        <h3 class="ma-5"> {{ createStringProject(item, key) }} </h3>
        <div>
          <v-tooltip v-if="!isProyect0(key)" content-class="custom-tooltip" top>
            <template v-slot:activator="{ on, attrs }">
              <v-icon
                  class="mr-4 mt-5"
                  v-bind="attrs"
                  v-on="on"
                  @click="getEmployeesWithoutIA(key, fechas[0], fechas[6])"
              >
                info
              </v-icon>
            </template>
            <span>{{ $t('tEmployeesWithoutIA') }}</span>
          </v-tooltip>

          <v-tooltip content-class="custom-tooltip" top>
            <template v-if="logicaVShow(key, 1)" v-slot:activator="{ on, attrs }">
              <v-icon
                  class="mr-4 mt-5"
                  v-bind="attrs"
                  v-on="on"
                  @click="funcionamientoBtn(key,1)"
              >
                mdi-menu-up
              </v-icon>
            </template>
            <template v-else v-slot:activator="{ on, attrs }">
              <v-icon
                  class="mr-4 mt-5"
                  v-bind="attrs"
                  v-on="on"
                  @click="funcionamientoBtn(key,1)"
              >
                mdi-menu-down
              </v-icon>
            </template>
            <span>{{ $t('tSeeImputations') }}</span>
          </v-tooltip>
        </div>
      </v-row>
      <v-card elevation="0" color="background3" class="mb-5" v-for="(obj,e) in item" :key="e"
              v-show="logicaVShow(obj[0].imputacionProyecto.idProyecto, 1)">
        <componente-tabla
            v-if="mostrarIAs"
            :info-actividad="true"
            :headers="loadHeaders(obj)"
            :elements="loadData(obj)"
            :callReject="confirmRejectIA"
            :callAccept="confirmValidateIA"
            :loading-data="showLoading"
            :flag-validacion-ia-rt-val="true"
            :no-paginacion="true"
            :obj="obj"
        ></componente-tabla>
      </v-card>
      <v-card-actions v-if="mapProyectos.get([key, 1].toString())">
        <v-btn color="primary" @click="validateAll(item)">Validar todas</v-btn>
      </v-card-actions>
    </v-card>
    <v-dialog v-model="dialogEmployeesIAs"
              persistent
              max-width="60%"
              @click:outside="dialogEmployeesIAs = false"
    >
      <v-card tile class="rounded-xl pa-4" color="background1">
        <v-row><h2 class="mx-5 mt-5">{{ $t('tEmployeesWithoutIA') }} </h2></v-row>
        <v-row>
          <v-col cols="12">
            <componente-tabla
                class="mt-3"
                :headers="empleadosHeaders"
                :elements="employeesWithoutIAs"
                :call-email="confirmarEnviarRecordatorio"
                :flag-employee-without-ia="true"
                :loading-data="showLoading">
            </componente-tabla>
          </v-col>
        </v-row>
      </v-card>
    </v-dialog>

    <!-- Imputacion a otros proyectos, solo aparecerá en el caso de que se entre a la vista de Manager-->
    <v-row class="ma-5 pb-2" v-if="imputationsOtherProjects != null ">
      <div><h2>{{ $t('tImputationOtherProjects') }}</h2></div>
    </v-row>
    <v-card elevation="0" color="background3" v-show="Object.keys(imputationsOtherProjects) !== 0"
            class="rounded-xl ma-5 pb-2 card-formValidacionIA"
            tile v-for="(item,i) in imputationsOtherProjects" :key="i">
      <v-row class="d-flex flex-row justify-space-between">
        <h3 class="ma-5"> {{ createStringOtherProjects(item, i) }} </h3>
      </v-row>
      <v-card elevation="0" color="background3" class="mb-5" v-for="(obj,e) in item" :key="e">
        <componente-tabla
            :headers="loadHeadersOtherProjects(obj)"
            :elements="loadOtherProjectsData(obj)"
            :loading-data="showLoading"
            :no-paginacion="true"
            :obj="obj"
        ></componente-tabla>
      </v-card>
    </v-card>

    <!-- Pendiente de afinar. Sacar Ias pendientes de validar que están en estado modificadas-->
    <!-- Se ha eliminado la modal que aparece al pasar de un periodo con imputaciones pendientes de validar a otro porque ya se informa en la 
        vista del componente de los periodos pendientes de validar. El código se queda comentado por si hubiera que traerlo de nuevo, 
        está tabla pertence al código comentado 19/12/2024 -->
    <v-row class="ma-5 pb-2" v-show="iasPendientesValidar">
      <div><h2>{{ $t('lValidatorProject') }}</h2></div>
    </v-row>
    <v-row v-for="(item,i) in iasPendientes" :key="i">
      <v-col cols="12">
        <v-card elevation="0" color="background3" v-show="Object.keys(item).length !== 0"
                class="rounded-xl ma-5 pb-2 card-formValidacionIA"
                tile>

          <v-row class="d-flex flex-row justify-space-between">
            <!--Proyecto-->
            <h3 class="ma-5"> {{ i }} </h3>
          </v-row>
          <v-card elevation="0" color="background3" class="mb-5" v-for="(obj,e) in item" :key="e"
                  v-show="Object.values(obj).length !== 0">
            <!--Empleado-->
            <h3 class="ma-5"> {{ e }} </h3>
            <v-card elevation="0" color="background3" class="mb-5" v-for="(imp, periodo) in obj" :key="periodo">
              <v-row class="d-flex flex-row justify-space-between">
                <span class="ml-10 my-3"> {{ formateoFechasPeriodo(periodo) }} </span>
              </v-row>

              <componente-tabla
                  v-if="iasPendientesValidar"
                  :headers="getHeaders(imp)"
                  :elements="loadDataPendientes(imp, i, e, periodo)"
                  :callReject="confirmRejectIAPendiente"
                  :callAccept="confirmValidateIAPendiente"
                  :flag-validacion-ia-rt-val="true"
                  :no-paginacion="true"
                  :obj="imp"
              ></componente-tabla>
            </v-card>
          </v-card>
          <v-card-actions v-if="isOpen">
            <v-btn color="primary" @click="validateAllPendiente(i)">Validar todas</v-btn>
          </v-card-actions>
        </v-card>
      </v-col>
    </v-row>

    <!-- IAs de otros proyectos (NO PL) -->
    <v-row class="ma-5 pb-2" v-if="isPLView && empleadosNoPLItems && Object.keys(empleadosNoPLItems).length">
      <div><h2>IAs proyectos de otros responsables</h2></div>
    </v-row>
    <v-card elevation="0" color="background3"  v-show="isPLView && empleadosNoPLItems && Object.keys(empleadosNoPLItems).length"
            class="rounded-xl ma-5 pb-2 card-formValidacionIA"
            tile v-for="(item,key) in empleadosNoPLItems" :key="`${key}-noPL`">
      <v-row class="d-flex flex-row justify-space-between">
        <h3 class="ma-5"> {{ createStringProject(item, key) }} </h3>
        <div>
          <v-tooltip v-if="!isProyect0(key)" content-class="custom-tooltip" top>
            <template v-slot:activator="{ on, attrs }">
              <v-icon
                  class="mr-4 mt-5"
                  v-bind="attrs"
                  v-on="on"
                  @click="getEmployeesWithoutIA(key, fechas[0], fechas[6])"
              >
                info
              </v-icon>
            </template>
            <span>{{ $t('tEmployeesWithoutIA') }}</span>
          </v-tooltip>
          <v-tooltip content-class="custom-tooltip" top>
            <template v-if="logicaVShow(key, 2)" v-slot:activator="{ on, attrs }">
              <v-icon
                  class="mr-4 mt-5"
                  v-bind="attrs"
                  v-on="on"
                  @click="funcionamientoBtn(key,2)"
              >
                mdi-menu-up
              </v-icon>
            </template>
            <template v-else v-slot:activator="{ on, attrs }">
              <v-icon
                  class="mr-4 mt-5"
                  v-bind="attrs"
                  v-on="on"
                  @click="funcionamientoBtn(key,2)"
              >
                mdi-menu-down
              </v-icon>
            </template>
            <span>{{ $t('tSeeImputations') }}</span>
          </v-tooltip>
        </div>
      </v-row>
      <v-card
        elevation="0"
        color="background3"
        class="mb-5"
        v-for="(obj,e) in item"
        :key="e"
        v-show="logicaVShow(obj[0].imputacionProyecto.idProyecto, 2)"
      >
        <componente-tabla
            :info-actividad="true"
            :headers="loadHeaders(obj).filter(h => h.value !== 'actions')"
            :elements="loadData(obj)"
            :loading-data="showLoading"
            :no-paginacion="true"
            :obj="obj"
        ></componente-tabla>
      </v-card>
    </v-card>

  </div>
</template>
<script>
import {imputacionesActividadService} from "@/services/ia/imputacionesActividad.service"
import validations from "@/mixins/validations"
import dateFormatting from "../../mixins/dateFormatting"
import ComponenteCabecera from '../../components/ComponenteCabecera.vue'
import ComponenteTabla from '../../components/ComponenteTabla.vue'
import dialogAvisos from "@/components/Avisos/Dialog"
import LoadSpinner from '../../components/LoadSpinner.vue'

export default {
  name: "ValidacionIAs",
  mixins: [dateFormatting],

  components: {
    ComponenteCabecera,
    ComponenteTabla,
    dialogAvisos,
    LoadSpinner
  },

  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,
      // mostrarPopUpIAsPendientes: false,

      //current day
      today: new Date(),
      iasItems: [],
      iasRechazadasItems: [],
      idProyectoSeleccionado: null,
      imputacionProyecto: [],
      employeesWithoutIAs: [],
	    periodosIAsPendientes: [],
      // Mes inicial y final
      fechaFin: '',
      fechas: [],
      // Meses del año
      monthNames: ["enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto",
        "septiembre", "octubre", "noviembre", "diciembre"],

      //Modal de empleados sin imputación
      dialogEmployeesIAs: false,

      showLoading: false,

      // Modales de tiempo
      mostrarIAs: false,
      mostrarIAsRechazadas: false,

      disableSearch: false,
      showIAs: false,

      // Funcionamiento boton que muestra IAs sin validar
      mapProyectos: new Map(),


      user: {},
      roles: [],

      // Reglas de validación
      rules: {
        val: validations
      },
      empleadosHeaders: [
        {
          text: this.$t('lCode'),
          value: 'idCiaEmpleado',
          align: 'left',
          sortable: true,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lEmployee'),
          value: 'fullName',
          align: 'left',
          sortable: true,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lNotificationTypeEmailSent'),
          value: 'actions',
          align: 'center',
          sortable: false,
          filterable: false,
          class: "headerTableColor"
        }
      ],
      imputacionHeaders: [
        {
          text: this.$t('lCode'),
          value: 'idCiaEmpleado',
          align: 'left',
          sortable: false,
          width: '10%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lName'),
          value: 'nombre',
          align: 'left',
          sortable: false,
          width: '20%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lActivity'),
          value: 'nombreActividad',
          align: 'left',
          sortable: false,
          width: '20%',
          class: "headerTableColor"
        },
        {text: 'L - ', value: 'horasLunes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'M - ', value: 'horasMartes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'X - ', value: 'horasMiercoles', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'J - ', value: 'horasJueves', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'V - ', value: 'horasViernes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'S - ', value: 'horasSabado', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'D - ', value: 'horasDomingo', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {
          text: this.$t('hTotal'),
          value: 'total',
          sortable: false,
          width: '2%',
          align: 'left',
          class: "headerTableColor"
        },
        {text: '', value: 'actions', sortable: false, width: '4%', align: 'right', class: "headerTableColor"}
      ],
      imputacionHeadersOtherProjects: [
        {
          text: this.$t('lCode'),
          value: 'idProyecto',
          align: 'left',
          sortable: false,
          width: '10%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lName'),
          value: 'nombreProyecto',
          align: 'left',
          sortable: false,
          width: '20%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lActivity'),
          value: 'nombreActividad',
          align: 'left',
          sortable: false,
          width: '20%',
          class: "headerTableColor"
        },
        {text: 'L - ', value: 'horasLunes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'M - ', value: 'horasMartes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'X - ', value: 'horasMiercoles', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'J - ', value: 'horasJueves', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'V - ', value: 'horasViernes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'S - ', value: 'horasSabado', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'D - ', value: 'horasDomingo', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {
          text: this.$t('hTotal'),
          value: 'total',
          sortable: false,
          width: '2%',
          align: 'left',
          class: "headerTableColor"
        },
      ],

      iasPendientesValidar: false,
      iasPendientes: [],

      //Spinner
      dialogLoadSpinner: false,
      message: '',

      imputationsOtherProjects: null,
      isOpen: false,

      empleadosNoPLItems: {},
    }
  },
  methods: {
    formateoFechasPeriodo(datosImputacion) {
      let arrayImputacion = datosImputacion.split('/')
      let arrayPeriodo = arrayImputacion[0].split(' ')
      return "Periodo desde: " + dateFormatting.methods.setSeparatorToDatePickerDays(arrayPeriodo[0]) + " hasta: " +
          dateFormatting.methods.setSeparatorToDatePickerDays(arrayPeriodo[1])
    },
    activarSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivarSpinner() {
      this.dialogLoadSpinner = false
    },
    funcionamientoBtn(idProyecto, idTipoIAValidar) {
      let existe = false
      if (this.mapProyectos.size === 0) {
        this.mapProyectos.set([idProyecto, idTipoIAValidar].toString(), true)
      } else {
        for (let [key, value] of this.mapProyectos) {
          if (key === [idProyecto, idTipoIAValidar].toString()) {
            existe = true
            if (value === true) {
              this.mapProyectos.set([idProyecto, idTipoIAValidar].toString(), false)
            } else {
              this.mapProyectos.set([idProyecto, idTipoIAValidar].toString(), true)
            }
          }
        }
        if (!existe) {
          this.mapProyectos.set([idProyecto, idTipoIAValidar].toString(), true)
        }
      }
      this.$forceUpdate();
    },
    logicaVShow(idProyecto, idTipoIAValidar) {
      return !!this.mapProyectos.get([idProyecto, idTipoIAValidar].toString());
    },
    isProyect0(proyect) {
      return proyect === 0;
    },

    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp() : ''
    },
    confirmaOperacionConTextArea(icon, title, message, label, textAreaValidation, textArea, persistent, buttonAcceptOrReject) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.labelTextArea = label
      this.flagTextArea = textArea
      this.textAreaValidation = textAreaValidation
      this.isPersistent = persistent
      this.buttonAccpetOrReject = buttonAcceptOrReject
      this.buttonYesOrNo = false
    },
    //Método que se ejecuta inicialmente para cargar las fechas del período de validación
    inicializacionFechas() {
      let now = new Date();
      //Fecha dentro del periodo de validación
      let fecha = new Date(now.getFullYear(), now.getMonth(), now.getDate() - 7)

      let fechas = []

      fechas[0] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 1)).toISOString().substring(0, 10)
      fechas[1] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 2)).toISOString().substring(0, 10)
      fechas[2] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 3)).toISOString().substring(0, 10)
      fechas[3] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 4)).toISOString().substring(0, 10)
      fechas[4] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 5)).toISOString().substring(0, 10)
      fechas[5] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 6)).toISOString().substring(0, 10)
      fechas[6] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 7)).toISOString().substring(0, 10)

      this.fechas = fechas;
    },
    dateSelection(date) {
      let fecha = new Date(date)
      let fechas = []
      let laborablesEntreFechas = 0
      let hoy = new Date();
      hoy = hoy.toISOString().split('T')[0]
      let idOficina = JSON.parse(this.$store.getters.user).oficina.idOficina;

      fechas[0] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1))).toISOString().substring(0, 10)
      fechas[1] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 1)).toISOString().substring(0, 10)
      fechas[2] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 2)).toISOString().substring(0, 10)
      fechas[3] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 3)).toISOString().substring(0, 10)
      fechas[4] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 4)).toISOString().substring(0, 10)
      fechas[5] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 5)).toISOString().substring(0, 10)
      fechas[6] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 6)).toISOString().substring(0, 10)
      this.fechas = fechas
      this.showIAs = false

      if (!this.roles.includes("ROLE_ADMIN")) {

        if (fechas[6] < hoy) {
          imputacionesActividadService.findWorkingDaysBetweenDates(fechas[6], hoy, idOficina).then((response) => {
            laborablesEntreFechas = response.data
      
          }).catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
        }
      }
    },
    selectImputationPeriodByDateValidation(date) {
      let datePeriodoValidacion = new Date(date)
	    // Fecha de validacion inicial
	    let day = datePeriodoValidacion.getDay()
	    let diff = datePeriodoValidacion.getDate() - day + 1; // cambiar fecha al lunes de la semana actual
	    let firsDayOfWeek = new Date(datePeriodoValidacion.setDate(diff))

      return new Date(firsDayOfWeek).toISOString().substring(0, 10)
    },
    getIAs() {
      this.message = this.$t('lOnlyLoading');
      this.activarSpinner();

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      let idEstados = [2, 5];

      this.iasPendientesValidar = false;
      this.showIAs = true;
      this.showLoading = true;

      if (this.$refs.componenteCabecera.periodOfValidation.first.length === 0) {
          this.gestionAvisos('warning', 'Introduce una fecha', 'No ha introducido ninguna fecha para realizar la consulta', false, false);
          this.desactivarSpinner();  // Desactivar el spinner si no hay fecha
          return;
      }

      // Obtener las fechas de validación
      if (this.$refs.componenteCabecera.validationDate) {
          this.dateSelection(this.selectImputationPeriodByDateValidation(this.$refs.componenteCabecera.validationDate));
      } else {
          let now = new Date();
          let day = now.getDay();
          let diff = now.getDate() - day + 1 - 7;  // Obtener el lunes de la semana anterior
          let firstDayOfWeek = new Date(now.setDate(diff));
          this.dateSelection(this.selectImputationPeriodByDateValidation(firstDayOfWeek.toISOString().substring(0, 10)));
      }

      // Consultar periodos pendientes
      imputacionesActividadService.getPeriodosIAsPendientes(this.$refs.componenteCabecera.periodOfValidation.first, this.$refs.componenteCabecera.periodOfValidation.last, idEstados, this.$route.params.originView,userLogged)
          .then((response) => {
              this.periodosIAsPendientes = response.data;
          })
          .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
          });

      // Promesas para consultar IAs por semana
      let p1 = imputacionesActividadService.getIAsByWeekForValidation(this.fechas[0], this.fechas[6], idEstados[0], this.$route.params.originView,userLogged)
          .then((response) => {
            this.iasItems = response.data;
            this.mostrarIAs = Object.values(this.iasItems).length !== 0;
          })
          .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
          });

      let p2 = imputacionesActividadService.getIAsByWeekForValidation(this.fechas[0], this.fechas[6], idEstados[1], this.$route.params.originView,userLogged)
          .then((responseRejectedIAs) => {
            this.iasRechazadasItems = responseRejectedIAs.data;
            this.mostrarIAsRechazadas = Object.values(this.iasRechazadasItems).length !== 0;
          })
          .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
          });

      let p3 = Promise.resolve(); // por defecto no hace nada

      if (this.isPLView) {
        p3 = imputacionesActividadService.getIAsEmpleadosNoPL(this.fechas[0], this.fechas[6], userLogged)
          .then((response) => {
            this.empleadosNoPLItems = response.data;
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
          });
      } else {
        // Limpia por si vienes de PL y luego cambias a otra vista
        this.empleadosNoPLItems = {};
      }

      //Limpia las imputaciones a otros proyectos al cambiar de periodo en el calendario
      this.imputationsOtherProjects = null;

      // Esperar a ambas promesas
      Promise.all([p1, p2, p3]).then((values) => {
          if (!this.mostrarIAs && !this.mostrarIAsRechazadas) {
            // if(this.mostrarPopUpIAsPendientes) {
            //   this.IAsPendienteValidacion(this.$route.params.originView);
            // }
            this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoIAs'), false, false);
          // this.mostrarPopUpIAsPendientes = false;
          } else if (this.isManager && (this.mostrarIAs || this.mostrarIAsRechazadas)) {
              imputacionesActividadService.getImputationOtherProjects(this.fechas[0], this.fechas[6], this.$route.params.originView,userLogged)
                  .then((response) => {
                      if (Object.keys(response.data).length !== 0) {
                        this.imputationsOtherProjects = response.data;
                        // this.mostrarPopUpIAsPendientes = true;
                      }
                  })
                  .catch((error) => {
                      this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false);
                  });
          }
          this.showLoading = false;
          this.loadDaysOnTable();
      }).finally(() => {
          this.desactivarSpinner();
          // if (this.mostrarPopUpIAsPendientes) {
          //     this.IAsPendienteValidacion(this.$route.params.originView);
          // }
      });
    },
    loadHeaders(object) {
      const myData = Object.keys(object).map(key => {
        return object[key].fechaImputacion;
      });

      let imputacionHeaders = [
        {
          text: this.$t('lCode'),
          value: 'idCiaEmpleado',
          align: 'left',
          sortable: false,
          width: '10%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lName'),
          value: 'nombre',
          align: 'left',
          sortable: false,
          width: '20%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lActivity'),
          value: 'nombreActividad',
          align: 'left',
          sortable: false,
          width: '20%',
          class: "headerTableColor"
        },
        {text: 'L - ', value: 'horasLunes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'M - ', value: 'horasMartes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'X - ', value: 'horasMiercoles', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'J - ', value: 'horasJueves', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'V - ', value: 'horasViernes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'S - ', value: 'horasSabado', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'D - ', value: 'horasDomingo', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {
          text: this.$t('hTotal'),
          value: 'total',
          sortable: false,
          width: '2%',
          align: 'left',
          class: "headerTableColor"
        },
        {text: '', value: 'actions', sortable: false, width: '4%', align: 'right', class: "headerTableColor"}
      ]

      imputacionHeaders[3].text = "L - " + myData[0].split('-')[2]
      imputacionHeaders[4].text = "M - " + myData[1].split('-')[2]
      imputacionHeaders[5].text = "X - " + myData[2].split('-')[2]
      imputacionHeaders[6].text = "J - " + myData[3].split('-')[2]
      imputacionHeaders[7].text = "V - " + myData[4].split('-')[2]
      imputacionHeaders[8].text = "S - " + myData[5].split('-')[2]
      imputacionHeaders[9].text = "D - " + myData[6].split('-')[2]

      // Se comprueba si algún header es null
      if( myData[0].split('-')[2] == null || myData[1].split('-')[2] == null || myData[2].split('-')[2] == null
          || myData[3].split('-')[2] == null || myData[4].split('-')[2] == null || myData[5].split('-')[2] == null
          || myData[6].split('-')[2] == null){
        this.gestionAvisos('error', 'Error', 'Se ha producido un error', false, false)
        this.desactivarSpinner()
        return null
      }

      return imputacionHeaders
    },

    loadData(object) {
      let data = []
      let idList = []
      const myData = Object.keys(object).map(key => {
        return object[key];
      });

      const fechas = Object.keys(object).map(key => {
        return object[key].fechaImputacion;
      });

      for (let myD of myData) {
        if (!idList.includes(myD.imputacionProyecto.idTipoActividad)) {
          idList.push(myD.imputacionProyecto.idTipoActividad)
        }
      }
      data = this.loadIAs(myData, idList, fechas)
      return data
    },

    loadOtherProjectsData(object) {
      let data = []
      let idList = []
      const myData = Object.keys(object).map(key => {
        return object[key];
      });

      for (let myD of myData) {
        if (!idList.includes(myD.imputacionProyecto.idTipoActividad)) {
          idList.push(myD.imputacionProyecto.idTipoActividad)
        }
      }

      data = this.loadIAsOtherProjects(myData, idList)

      return data
    },

    //Métodos para mapear el objeto y representarlo en la tabla
    loadDataPendientes(object, proyecto, empleado, periodo) {


      let data = []
      let idList = []
      let imputacion = []

      const myData = Object.keys(object).map(key => {
        return object[key];
      });


      for (let myD of myData) {
        if (!idList.includes(myD[0].imputacionProyecto.idTipoActividad)) {
          idList.push(myD[0].imputacionProyecto.idTipoActividad)
          imputacion.push(myD)
        }
      }

      data = this.loadIAsPendientes(imputacion, idList, proyecto, empleado, periodo)
      return data
    },
    loadIAsPendientes(data, list, proyectoImputado, empleadoImputado, periodoImputacion) {


      let fecha = new Date(data[0][0].fechaImputacion)
      let fechas = []
      let proyecto = proyectoImputado
      let empleado = empleadoImputado
      let periodo = periodoImputacion
      let imputaciones = []

      fechas[0] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1))).toISOString().substring(0, 10)
      fechas[1] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 1)).toISOString().substring(0, 10)
      fechas[2] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 2)).toISOString().substring(0, 10)
      fechas[3] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 3)).toISOString().substring(0, 10)
      fechas[4] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 4)).toISOString().substring(0, 10)
      fechas[5] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 5)).toISOString().substring(0, 10)
      fechas[6] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 6)).toISOString().substring(0, 10)


      let newObject = {}

      for (let i of list) {
        newObject = {}
        let horasL = 0
        let horasM = 0
        let horasX = 0
        let horasJ = 0
        let horasV = 0
        let horasS = 0
        let horasD = 0
        let nombreActividad = null
        let idImputacionProyecto = null
        let idProyecto
        let total = 0
        let idCia = 0
        let nombre = null

        //j es la imputacion
        //data las imputaciones

        for (let j of data) {

          for (let dia of j) {
            if (i == dia.imputacionProyecto.idTipoActividad) {
              nombreActividad = dia.imputacionProyecto.tipoActividad.nombre
              idCia = dia.imputacionProyecto.periodoImputacion.idCiaEmpleado
              nombre = dia.imputacionProyecto.periodoImputacion.nombre + " " + dia.imputacionProyecto.periodoImputacion.primerApellido +
                  " " + dia.imputacionProyecto.periodoImputacion.segundoApellido
              idProyecto = dia.imputacionProyecto.idProyecto
              idImputacionProyecto = dia.idImputacionProyecto
              switch (dia.fechaImputacion.substring(0, 10)) {
                case fechas[0]:
                  horasL = dia.horasImputadas
                  break
                case fechas[1]:
                  horasM = dia.horasImputadas
                  break
                case fechas[2]:
                  horasX = dia.horasImputadas
                  break
                case fechas[3]:
                  horasJ = dia.horasImputadas
                  break
                case fechas[4]:
                  horasV = dia.horasImputadas
                  break
                case fechas[5]:
                  horasS = dia.horasImputadas
                  break
                case fechas[6]:
                  horasD = dia.horasImputadas
                  break
              }
            }
          }
        }
        total = (horasL + horasM + horasX + horasJ + horasV + horasS + horasD).toFixed(1)

        newObject = {
          idCiaEmpleado: idCia,
          idProyecto: idProyecto,
          nombre: nombre,
          proyecto: proyecto,
          empleado: empleado,
          periodo: periodo,
          nombreActividad: nombreActividad,
          idImputacionProyecto: idImputacionProyecto,
          horasLunes: horasL,
          horasMartes: horasM,
          horasMiercoles: horasX,
          horasJueves: horasJ,
          horasViernes: horasV,
          horasSabado: horasS,
          horasDomingo: horasD,
          total: total
        }
        imputaciones.push(newObject)
      }

      return imputaciones
    },

    validateAll(imputacionesProyectos) {
      //Valida todas las imputaciones de un proyecto
      let imputaciones = []
      for (let imputacionesEmpleado in imputacionesProyectos) {
         for(let imputacion in imputacionesProyectos[imputacionesEmpleado]){
          imputaciones.push(imputacionesProyectos[imputacionesEmpleado][imputacion])
        }
      }
      this.validateAllIAs(imputaciones)
      this.getIAs()
    },
    validateAllPendiente(proyectoKey) {


      let imputaciones = []
      Object.keys(this.iasPendientes[proyectoKey]).forEach((empleado) => {
        let empleadoKey = empleado
        Object.keys(this.iasPendientes[proyectoKey][empleadoKey]).forEach((periodo) => {
          let periodoKey = periodo
          if(this.iasPendientes[proyectoKey][empleadoKey][periodoKey].length > 1){
            this.iasPendientes[proyectoKey][empleadoKey][periodoKey].forEach((impu) => {
              imputaciones.push(impu)
            })
          }else if(this.iasPendientes[proyectoKey][empleadoKey][periodoKey].length === 1){
            imputaciones.push(this.iasPendientes[proyectoKey][empleadoKey][periodoKey][0])
          }
        })
      })

      
      this.validateAllIAs(imputaciones)
      this.iasPendientes = []
    },
    loadIAs(data, list, fechas) {

      let newArray = []
      newArray.length = list.length

      for (let i of list) {
        let horasL = 0
        let horasM = 0
        let horasX = 0
        let horasJ = 0
        let horasV = 0
        let horasS = 0
        let horasD = 0
        let nombreActividad = null
        let total = 0
        let idCia = 0
        let idProyecto = null
        let nombre = null
        for (let j of data) {
          if (i === j.imputacionProyecto.idTipoActividad) {
            nombreActividad = j.imputacionProyecto.tipoActividad.nombre
            idCia = j.imputacionProyecto.periodoImputacion.idCiaEmpleado
            idProyecto = j.imputacionProyecto.idProyecto
            nombre = j.imputacionProyecto.periodoImputacion.nombre + " " + j.imputacionProyecto.periodoImputacion.primerApellido +
                " " + j.imputacionProyecto.periodoImputacion.segundoApellido
            switch (j.fechaImputacion.substring(0, 10)) {
              case fechas[0]:
                horasL = j.horasImputadas
                break
              case fechas[1]:
                horasM = j.horasImputadas
                break
              case fechas[2]:
                horasX = j.horasImputadas
                break
              case fechas[3]:
                horasJ = j.horasImputadas
                break
              case fechas[4]:
                horasV = j.horasImputadas
                break
              case fechas[5]:
                horasS = j.horasImputadas
                break
              case fechas[6]:
                horasD = j.horasImputadas
                break
            }
          }
        }
        total = horasL + horasM + horasX + horasJ + horasV + horasS + horasD
        newArray.push({
          idCiaEmpleado: idCia,
          idProyecto: idProyecto,
          nombre: nombre,
          nombreActividad: nombreActividad,
          horasLunes: horasL,
          horasMartes: horasM,
          horasMiercoles: horasX,
          horasJueves: horasJ,
          horasViernes: horasV,
          horasSabado: horasS,
          horasDomingo: horasD,
          total: total
        })
      }
      return newArray
    },
    loadIAsOtherProjects(data, list) {

      let newArray = []
      newArray.length = list.length

      for (let i of list) {
        let horasL = 0
        let horasM = 0
        let horasX = 0
        let horasJ = 0
        let horasV = 0
        let horasS = 0
        let horasD = 0
        let nombreActividad = null
        let total = 0
        let idImputacionProyecto = 0
        let idProyecto = 0
        let nombreProyecto = null
        for (let j of data) {
          if (i === j.imputacionProyecto.idTipoActividad) {
            nombreActividad = j.imputacionProyecto.tipoActividad.nombre
            idImputacionProyecto = j.imputacionProyecto.idImputacionProyecto
            idProyecto = j.imputacionProyecto.idProyecto
            nombreProyecto = j.imputacionProyecto.nombreProyecto
            switch (j.fechaImputacion.substring(0, 10)) {
              case this.fechas[0]:
                horasL = j.horasImputadas
                break
              case this.fechas[1]:
                horasM = j.horasImputadas
                break
              case this.fechas[2]:
                horasX = j.horasImputadas
                break
              case this.fechas[3]:
                horasJ = j.horasImputadas
                break
              case this.fechas[4]:
                horasV = j.horasImputadas
                break
              case this.fechas[5]:
                horasS = j.horasImputadas
                break
              case this.fechas[6]:
                horasD = j.horasImputadas
                break
            }
          }
        }
        total = horasL + horasM + horasX + horasJ + horasV + horasS + horasD
        newArray.push({
          idImputacionProyecto: idImputacionProyecto,
          idProyecto: idProyecto,
          nombreProyecto: nombreProyecto,
          nombreActividad: nombreActividad,
          horasLunes: horasL,
          horasMartes: horasM,
          horasMiercoles: horasX,
          horasJueves: horasJ,
          horasViernes: horasV,
          horasSabado: horasS,
          horasDomingo: horasD,
          total: total
        })
      }
      return newArray
    },

    validateAllModificated(imputacionesProyectos,key) {
      //Valida todas las imputaciones modificadas de un proyecto
      let imputacionesProyectosList = []
      let imputaciones = []
      for (let imputacionesEmpleado in imputacionesProyectos) {
         for(let imputacion in imputacionesProyectos[imputacionesEmpleado]){
          imputaciones.push(imputacionesProyectos[imputacionesEmpleado][imputacion])
        } 
      }
      for (let i=0;i<imputaciones.length; i++) {
        for(let imputacion in imputaciones[i])
          if(imputaciones[i][imputacion].imputacionProyecto.idProyecto == key){
            imputacionesProyectosList.push(imputaciones[i][imputacion])
          }   
      }  
      this.validateAllIAs(imputacionesProyectosList)
      this.getIAs()
    },
    //Metodos para obtener los headers y representarlos en la tabla al proyecto 0
    getHeaders(object) {

      let data = []
      let idList = []
      let imputacionProyecto = []
      const myData = Object.keys(object).map(key => {
        return object[key];
      });

      for (let myD of myData) {

        if (!idList.includes(myD[0].imputacionProyecto.idTipoActividad)) {
          idList.push(myD[0].imputacionProyecto.idTipoActividad)
          imputacionProyecto.push(myD[0])
        }
      }
      data = this.loadHeadersPro0(imputacionProyecto[0])
      return data
    },
    loadHeadersPro0(data) {


      let fecha = new Date(data.fechaImputacion)
      let fechas = []


      fechas[0] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1))).toISOString().substring(0, 10)
      fechas[1] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 1)).toISOString().substring(0, 10)
      fechas[2] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 2)).toISOString().substring(0, 10)
      fechas[3] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 3)).toISOString().substring(0, 10)
      fechas[4] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 4)).toISOString().substring(0, 10)
      fechas[5] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 5)).toISOString().substring(0, 10)
      fechas[6] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 6)).toISOString().substring(0, 10)

      let imputacionHeaders = [
        {
          text: this.$t('lCode'),
          value: 'idCiaEmpleado',
          align: 'left',
          sortable: false,
          width: '10%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lName'),
          value: 'nombre',
          align: 'left',
          sortable: false,
          width: '20%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lActivity'),
          value: 'nombreActividad',
          align: 'left',
          sortable: false,
          width: '20%',
          class: "headerTableColor"
        },
        {text: 'L - ', value: 'horasLunes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'M - ', value: 'horasMartes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'X - ', value: 'horasMiercoles', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'J - ', value: 'horasJueves', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'V - ', value: 'horasViernes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'S - ', value: 'horasSabado', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'D - ', value: 'horasDomingo', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {
          text: this.$t('hTotal'),
          value: 'total',
          sortable: false,
          width: '2%',
          align: 'left',
          class: "headerTableColor"
        },
        {text: '', value: 'actions', sortable: false, width: '4%', align: 'right', class: "headerTableColor"}
      ]

      imputacionHeaders[3].text = "L - " + fechas[0].split('-')[2]
      imputacionHeaders[4].text = "M - " + fechas[1].split('-')[2]
      imputacionHeaders[5].text = "X - " + fechas[2].split('-')[2]
      imputacionHeaders[6].text = "J - " + fechas[3].split('-')[2]
      imputacionHeaders[7].text = "V - " + fechas[4].split('-')[2]
      imputacionHeaders[8].text = "S - " + fechas[5].split('-')[2]
      imputacionHeaders[9].text = "D - " + fechas[6].split('-')[2]


      return imputacionHeaders
    },
    loadHeadersOtherProjects(data) {

      let fecha = new Date(data[0].fechaImputacion)
      let fechas = []
      fechas[0] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1))).toISOString().substring(0, 10)
      fechas[1] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 1)).toISOString().substring(0, 10)
      fechas[2] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 2)).toISOString().substring(0, 10)
      fechas[3] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 3)).toISOString().substring(0, 10)
      fechas[4] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 4)).toISOString().substring(0, 10)
      fechas[5] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 5)).toISOString().substring(0, 10)
      fechas[6] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay() + (fecha.getDay() === 0 ? -6 : 1) + 6)).toISOString().substring(0, 10)

      let imputacionHeaders = [
        {
          text: this.$t('lCode'),
          value: 'idProyecto',
          align: 'left',
          sortable: false,
          width: '10%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lName'),
          value: 'nombreProyecto',
          align: 'left',
          sortable: false,
          width: '20%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lActivity'),
          value: 'nombreActividad',
          align: 'left',
          sortable: false,
          width: '20%',
          class: "headerTableColor"
        },
        {text: 'L - ', value: 'horasLunes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'M - ', value: 'horasMartes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'X - ', value: 'horasMiercoles', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'J - ', value: 'horasJueves', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'V - ', value: 'horasViernes', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'S - ', value: 'horasSabado', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {text: 'D - ', value: 'horasDomingo', sortable: false, width: '%', align: 'left', class: "headerTableColor"},
        {
          text: this.$t('hTotal'),
          value: 'total',
          sortable: false,
          width: '2%',
          align: 'left',
          class: "headerTableColor"
        },
      ]

      imputacionHeaders[3].text = "L - " + fechas[0].split('-')[2]
      imputacionHeaders[4].text = "M - " + fechas[1].split('-')[2]
      imputacionHeaders[5].text = "X - " + fechas[2].split('-')[2]
      imputacionHeaders[6].text = "J - " + fechas[3].split('-')[2]
      imputacionHeaders[7].text = "V - " + fechas[4].split('-')[2]
      imputacionHeaders[8].text = "S - " + fechas[5].split('-')[2]
      imputacionHeaders[9].text = "D - " + fechas[6].split('-')[2]


      return imputacionHeaders
    },

    //Método para cargar los dias de la consulta en los headers de la tabla
    loadDaysOnTable() {
      this.imputacionHeaders[3].text = "L - " + this.fechas[0].split('-')[2]
      this.imputacionHeaders[4].text = "M - " + this.fechas[1].split('-')[2]
      this.imputacionHeaders[5].text = "X - " + this.fechas[2].split('-')[2]
      this.imputacionHeaders[6].text = "J - " + this.fechas[3].split('-')[2]
      this.imputacionHeaders[7].text = "V - " + this.fechas[4].split('-')[2]
      this.imputacionHeaders[8].text = "S - " + this.fechas[5].split('-')[2]
      this.imputacionHeaders[9].text = "D - " + this.fechas[6].split('-')[2]
    },
    
    /**
     * El método busca y filtra las imputaciones (IAs) asociadas a un proyecto y empleado, para luego validarlas 
     * mediante validateIA().
     * @param {*} obj El periodo de imputación a proyecto del empleado seleccionado
     */
    confirmValidateIA(obj) {

      let imputacionIndividual = []

      // Si las IAs están en estado pendiente de validar
      if (
        Object.entries(this.iasItems).length !== 0 && // Nos aseguramos que iasItems no está vacío
        this.iasItems[obj.idProyecto] && // Se verifica que el id del proyecto existe en iasItems 
        this.iasItems[obj.idProyecto][obj.idCiaEmpleado] !== undefined // Se verifica que el id del empleado existe
      ) {
        imputacionIndividual = this.iasItems[obj.idProyecto][obj.idCiaEmpleado].filter(
          imputacion =>
            obj.nombreActividad === imputacion.imputacionProyecto.tipoActividad.nombre &&
            obj.idProyecto === imputacion.imputacionProyecto.idProyecto
        );
        // Si las IAs están en estado modificado
      } else if (
        this.iasRechazadasItems &&
        this.iasRechazadasItems[obj.idProyecto] &&
        this.iasRechazadasItems[obj.idProyecto][obj.idCiaEmpleado] !== undefined
      ) {
        imputacionIndividual = this.iasRechazadasItems[obj.idProyecto][obj.idCiaEmpleado].filter(
          imputacion =>
            obj.nombreActividad === imputacion.imputacionProyecto.tipoActividad.nombre &&
            obj.idProyecto === imputacion.imputacionProyecto.idProyecto
        );
      } else {
        // Aviso de Error si no se encuentran datos
        this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('tNoDataFoundProject', {id: obj.idProyecto}), false, false)
        return;
      }

      this.validateIA(imputacionIndividual, true, '')
    },

    //Método para confirmar validacion al proyecto 0
    confirmValidateIAPendiente(obj) {
      this.validateIA(obj, true, '', 1)
    },
    filtrarImputacionesPorId(imputaciones, idImputacionProyecto) {
      // Iteramos por cada sub-lista y verificamos si contiene el parámetro x.
      let imputacionSemanal = null
      imputaciones.forEach((imputacion) => {
        if (imputacion[0].idImputacionProyecto == idImputacionProyecto) {
          imputacionSemanal = imputacion
        }
      })
      return imputacionSemanal
    },
   
    validateAllIAs(imputaciones){
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      imputacionesActividadService.validateAllIAs(imputaciones,userLogged)
          .then(()=>{
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lQueryAlertOk'), false, false)
            // this.mostrarPopUpIAsPendientes = false;
	          this.getIAs()
          })
          .catch((error)=>{
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })

    },
    validateIA(ia, estado, comentario, comeFromIAsPasadas) {

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      let imputacion = null
      let periodo = ''
      let empleado = ''
      let proyecto = ''

      if (comeFromIAsPasadas) {

        imputacion = this.filtrarImputacionesPorId(this.iasPendientes[ia.proyecto][ia.empleado][ia.periodo], ia.idImputacionProyecto)

        periodo = ia.periodo
        empleado = ia.empleado
        proyecto = ia.proyecto
        if (imputacion !== null) {
          ia = imputacion
        }
      }


      this.message = this.$t('lPerformingOperation')
      this.activarSpinner()
      //Reseteo variables del dialog
      this.buttonAccpetOrReject = false
      this.flagTextArea = false

      imputacionesActividadService.validateIA(ia, estado, comentario,userLogged)
          .then(() => {
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lQueryAlertOk'), false, false)
            const p = new Promise(r => setTimeout(r, 2000));
            p.then(() => {
              //En el caso de que el método previa venga de rechazar o validar una imputacion pendiente
              //Al proeycto 0, comeFromIAsPasadas será 1. En caso contrario será 'undefined'
              if (comeFromIAsPasadas === undefined) {
                this.getIAs()
              } else {
                this.activarSpinner()
                this.ocultarCards()
                location.reload();
              }
            })
                .finally(() => {
                  this.desactivarSpinner()
                })

          }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
          .finally(() => {
            this.desactivarSpinner()
          })
    }
    ,
    ocultarCards() {
      if (Object.values(this.iasPendientes).length === 0) {
        this.iasPendientesValidar = false
      }
    }
    ,

/**
 * El método busca y filtra las imputaciones (IAs) asociadas a un proyecto y empleado, para luego rechazarlas 
 * mediante rejectIA().
 * @param {*} obj El periodo de imputación a proyecto del empleado seleccionado
 */
confirmRejectIA(obj) {

  let imputacionIndividual = [];

  // Si las IAs están en estado pendiente de validar
  if (
    Object.entries(this.iasItems).length !== 0 && // Nos aseguramos que iasItems no está vacío
    this.iasItems[obj.idProyecto] && // Se verifica que el id del proyecto existe en iasItems 
    this.iasItems[obj.idProyecto][obj.idCiaEmpleado] !== undefined // Se verifica que el id del empleado existe
  ) {
    imputacionIndividual = this.iasItems[obj.idProyecto][obj.idCiaEmpleado].filter(
      imputacion =>
        obj.nombreActividad === imputacion.imputacionProyecto.tipoActividad.nombre &&
        obj.idProyecto === imputacion.imputacionProyecto.idProyecto
    );
    // Si las IAs están en estado modificado
  } else if (
    this.iasRechazadasItems &&
    this.iasRechazadasItems[obj.idProyecto] &&
    this.iasRechazadasItems[obj.idProyecto][obj.idCiaEmpleado] !== undefined
  ) {
    imputacionIndividual = this.iasRechazadasItems[obj.idProyecto][obj.idCiaEmpleado].filter(
      imputacion =>
        obj.nombreActividad === imputacion.imputacionProyecto.tipoActividad.nombre &&
        obj.idProyecto === imputacion.imputacionProyecto.idProyecto
    );
  } else {
    // Aviso de Error si no se encuentran datos
    this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('tNoDataFoundProject', {id: obj.idProyecto}), false, false)
    return;
  }

  this.rejectIA(imputacionIndividual, false, this.fechas[0], this.fechas[6]);
},

//Método para confirmar rechazo de imp al proyecto 0
    confirmRejectIAPendiente(ia) {
      let periodo = this.getPeriodo(ia.periodo)

      this.confirmaOperacionConTextArea('question', this.$t('tImputationReject'), this.$t('lImputationValidationReject'), this.$t('lImputationRefuseTextAreaMessage'),
          this.$t('lImputationRefuseTextAreaMessageCanNotBeEmptyOrMoreLengthThan200'), true, true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.flagTextArea = false
              this.buttonAccpetOrReject = false
              this.textAreaValidation = ''

              this.validateIA(ia, false, result.value, 1)
            }
            this.message = this.$t('lPerformingOperation')
            this.enviarCorreoRechazo(ia.idCiaEmpleado, ia.idProyecto, periodo.fechaInicio, periodo.fechaFin, result.value)
          })
    }
    ,
    getPeriodo(periodo) {
      let array = periodo.split(' ')
      return {fechaInicio: array[0], fechaFin: array[1]}
    }
    ,
//Método de rechazo del IA
    rejectIA(ia, estado, fechaInicio, fechaFin, comeFromIAsPasadas) {

      this.confirmaOperacionConTextArea('question', this.$t('tImputationReject'), this.$t('lImputationValidationReject'), this.$t('lImputationRefuseTextAreaMessage'),
          this.$t('lImputationRefuseTextAreaMessageCanNotBeEmptyOrMoreLengthThan200'), true, true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.flagTextArea = false
              this.buttonAccpetOrReject = false
              this.textAreaValidation = ''
              this.validateIA(ia, estado, result.value, comeFromIAsPasadas)
            }
            this.message = this.$t('lPerformingOperation')
            this.enviarCorreoRechazo(ia[0].imputacionProyecto.periodoImputacion.idCiaEmpleado, ia[0].imputacionProyecto.idProyecto, fechaInicio, fechaFin, result.value)
          })
    }
    ,

    createStringProject(object, id) {

      let data = Object.values(object)
      let imputacion = Object(data[0])
      return id + " - " + Object(imputacion[0]).imputacionProyecto.nombreProyecto
    }
    ,
    createStringOtherProjects(object, id) {
      let data = Object.values(object)
      let imputacion = Object(data[0])
      return id + " - " + Object(imputacion[0]).imputacionProyecto.periodoImputacion.nombre + ' ' +
          Object(imputacion[0]).imputacionProyecto.periodoImputacion.primerApellido + ' ' +
          Object(imputacion[0]).imputacionProyecto.periodoImputacion.segundoApellido
    }
    ,

    getEmployeesWithoutIA(idProyecto, fechaInicio, fechaFin) {
      this.activarSpinner()
      this.idProyectoSeleccionado = idProyecto;
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      imputacionesActividadService.getEmployeesWithoutIA(idProyecto, fechaInicio, fechaFin,userLogged)
          .then((response) => {
            this.employeesWithoutIAs = response.data
            if (this.employeesWithoutIAs.length !== 0) {
              this.dialogEmployeesIAs = true
            }
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivarSpinner()
          })
    }
    ,

    confirmarEnviarRecordatorio(item) {
      this.enviarCorreoRecordatorio(item.idCiaEmpleado, this.idProyectoSeleccionado, this.fechas[0], this.fechas[6])
    }
    ,

    enviarCorreoRecordatorio(idCiaEmpleado, idProyecto, fechaInicio, fechaFin) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      imputacionesActividadService.sendReminderEmail(idCiaEmpleado, idProyecto, fechaInicio, fechaFin,userLogged).then(() => {
        this.flagTextArea = false
        this.buttonAccpetOrReject = false
        this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEmailSent'), false, false)
      }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
    }
    ,

    enviarCorreoRechazo(idCiaEmpleado, idProyecto, fechaInicio, fechaFin, motivoRechazo) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      imputacionesActividadService.sendRejectedWarningEmail(idCiaEmpleado, idProyecto, fechaInicio, fechaFin, motivoRechazo,userLogged)
          .then(() => {
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEmailSent'), false, false)
          }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
    }
    ,

    userRoles() {
      this.user = JSON.parse(this.$store.getters.user);
      this.user.roles.forEach((rol, index) => {
        this.roles[index] = rol.nombre
      });
    }
    ,
/*Se elimina la modal que aparece al pasar de un periodo con imputaciones pendientes de validar a otro porque ya se informa en la 
  vista del componente de los periodos pendientes de validar. El código se queda comentado por si hubiera que traerlo de nuevo 19/12/2024*/
//Método ejecutado en el caso de que se sea Mánager
    // IAsPendienteValidacion() {
    //   let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
    //   imputacionesActividadService.getIasPendientesValidacion(this.$route.params.originView,userLogged)

    //       .then((result) => {
    //         if (Object.values(result.data).length !== 0) {
    //           this.iasPendientesValidar = true
    //           this.gestionAvisos('warning', 'IAs pendientes de validar', 'Tiene imputaciones de periodos pasados pendientes de validar,' +
    //               '¿Desea validar ahora?', true, true)
    //           this.$refs.modalDialog.popUpPromise()
    //               .then((response) => {
    //                 if (response.isConfirmed) {
    //                   this.buttonYesOrNo = false
    //                   this.iasPendientesValidar = true
    //                   this.isOpen = true
    //                   //Acceso a la primera posición del objeto
    //                   this.iasPendientes = result.data
    //                 } else {
    //                   this.buttonYesOrNo = false
    //                   this.iasPendientesValidar = false
    //                 }
    //               })
    //         } else {
    //           this.iasPendientesValidar = false
    //         }
    //       })
    //       .catch((error) => {
    //         this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
    //       })
    //       .finally(() => {
    //         this.desactivarSpinner()
    //       })
    // },
	  
	  formatPendingPeriods(periods){
			let language
		  switch (this.$i18n.locale){
			  case 'es':
					language = 'es-ES'
				  break
			  case 'en':
				  language = 'en-EN'
				  break
			  default:
				  language = 'es-ES'
				  break
		  }
			let text = ''
			periods.forEach((fechas) => text = text + new Date(fechas[0]).toLocaleDateString(language, {day: '2-digit',month:"long"})
					+ ' - ' + new Date(fechas[1]).toLocaleDateString(language, {day: '2-digit',month:"long"}) + ', ')
		  
		  return text
			
	  },

//Método utilizado para borrar imputaciones pendientes del mánager (proyecto 0) una vez han salido validadas o rechazadas
    removeImputacion(proyecto, empleado, periodo, imputacion, estado) {


      if (imputacion === null) {
        delete this.iasPendientes[proyecto][empleado][periodo]
      } else {
        if (estado) {
          let indexImputacion = null
          this.iasPendientes[proyecto][empleado][periodo].forEach((imputacionProyecto, index) => {
            if (imputacionProyecto[0].idImputacionProyecto === imputacion[0].idImputacionProyecto) {
              indexImputacion = index
            }
          })
          if (this.iasPendientes[proyecto][empleado][periodo].length == 1) {
            delete this.iasPendientes[proyecto][empleado][periodo]
          } else {
            this.iasPendientes[proyecto][empleado][periodo].splice(indexImputacion, 1)
          }
        } else {
          delete this.iasPendientes[proyecto][empleado][periodo]
        }
      }

      //Borrado de las keys del objeto para que desaparezcan del mismo al darle a validar todas
      if (Object.keys(this.iasPendientes[proyecto][empleado]).length === 0) {
        delete this.iasPendientes[proyecto][empleado]
        if (Object.keys(this.iasPendientes[proyecto]).length === 0) {
          delete this.iasPendientes[proyecto]
        }
      }

      this.desactivarSpinner()
    }
    ,
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    }
    ,
    isDark() {
      return this.$vuetify.theme.dark;
    }
    ,
    isManager() {
      return this.$route.params.originView === 'Manager'
    }
    ,
    isPLView() {
      return this.$route.path.includes('/intranet/ia/validacion/responsableTécnico')
    }
  }
  ,
  created() {
    //this.dateSelection(new Date())
    this.inicializacionFechas()
    this.userRoles()
    this.$watch(
        () => this.$route.params.originView, () => {
          this.userRoles()
          this.iasItems = []
          this.iasRechazadasItems = []
          this.$refs.componenteCabecera.filterInitialDate = ''
        }
    )
  }
  ,
  mounted() {
    //Accederá a este método en el caso de que se entre desde la vista de manager
    this.getIAs()
  }
  ,
}
</script>
