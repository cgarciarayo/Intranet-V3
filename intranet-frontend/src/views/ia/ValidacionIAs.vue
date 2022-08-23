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
      <componente-cabecera ref="componenteCabecera" :pageTitle="this.pageTitle" :flagInitialDate="true" :searchFunction="getIAs"/>
      <v-card  elevation="0" color="background3" class="rounded-xl card-formValidacionIA pa-5 mb-10 mx-3">
        <v-row>
          <v-col cols="6" md="6">
            <span>{{ $t('lPeriodAllocationIs') }}: </span>
            <label>{{ (this.fechas[0]).split('-')[2] + " " + this.monthNames[parseInt((this.fechas[0]).split('-')[1],10)-1] + " - " +
              (this.fechas[6]).split('-')[2] + " " + this.monthNames[parseInt((this.fechas[6]).split('-')[1],10)-1]}}
            </label>
          </v-col>
        </v-row>
      </v-card>
        <v-row class="ma-5 pb-2"
               v-if="mostrarIAsRechazadas"
               >
          <div><h2>{{ $t('lRejectedIAs') }}</h2></div>
        </v-row>
        <v-card  elevation="0" color="background3" v-show="mostrarIAsRechazadas"
            class="rounded-xl ma-5 pb-2 card-formValidacionIA" tile v-for="(item,i) in iasRechazadasItems" :key="i">
          <v-row class="d-flex flex-row justify-space-between">
          <h3 class="ma-5"> {{ createStringProject(item,i) }} </h3>
            <div>
              <v-tooltip content-class="custom-tooltip" top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon class="mr-4 mt-5" v-bind="attrs" v-on="on" @click="getEmployeesWithoutIA(i, fechas[0], fechas[6])">
                    info
                  </v-icon>
                </template>
                <span>{{ $t('tEmployeesWithoutIA') }}</span>
              </v-tooltip>
              <v-tooltip content-class="custom-tooltip" top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon class="mr-4 mt-5" v-bind="attrs" v-on="on" @click= "loadIAsCard(i)">
                    mdi-pencil
                  </v-icon>
                </template>
                <span>{{ $t('tSeeImputations') }}</span>
              </v-tooltip>
            </div>
          </v-row>
          <v-card elevation="0" color="background3" v-for="(obj,e) in item" :key="e"
              v-show="obj[0].imputacionProyecto.idProyecto.toString() === idProjectSelected && isIAsLoaded">
            <v-data-table class="pa-4 mb-7" v-if="mostrarIAsRechazadas"
                :headers="imputacionHeaders" :items="loadData(obj)" hide-default-footer :loading-text="$t('lLoading')"
                :no-data-text="$t('tNoDataFound')" :loading="showLoading">
              <!-- acciones de menu -->
              <template v-slot:[`item.actions`]>
                <v-menu offset-y transition="slide-y-transition">
                  <template v-slot:activator="{ on }">
                    <v-btn icon v-on="on">
                      <v-icon>mdi-dots-vertical</v-icon>
                    </v-btn>
                  </template>
                  <v-list>
                    <v-list-item  @click="rejectIA(obj, false, fechas[0], fechas[6])">
                      <v-list-item-content>
                        <v-list-item-title>{{ $t('bReject') }}</v-list-item-title>
                      </v-list-item-content>
                    </v-list-item>
                    <v-list-item @click="validateIA(obj, true, '')">
                      <v-list-item-content>
                        <v-list-item-title>{{ $t('bValidate') }}</v-list-item-title>
                      </v-list-item-content>
                    </v-list-item>
                  </v-list>
                </v-menu>
              </template>
            </v-data-table>
          </v-card>
          <v-card-actions v-if="isOpen">
            <v-btn color="primary" @click="validateAll(item)">Validar todas</v-btn>
          </v-card-actions>
        </v-card>

        <v-row class="ma-5 pb-2" v-if="mostrarIAs">
          <div><h2>{{ $t('lValidatorProject') }}</h2></div>
        </v-row>
        <v-card elevation="0" color="background3" v-show="mostrarIAs" class="rounded-xl ma-5 pb-2 card-formValidacionIA"
            tile v-for="(item,i) in iasItems" :key="i">
          <v-row class="d-flex flex-row justify-space-between">
            <h3 class="ma-5"> {{ createStringProject(item,i) }} </h3>
            <div>
              <v-tooltip content-class="custom-tooltip" top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon
                      class="mr-4 mt-5"
                      v-bind="attrs"
                      v-on="on"
                      @click="getEmployeesWithoutIA(i, fechas[0], fechas[6])"
                  >
                    info
                  </v-icon>
                </template>
                <span>{{ $t('tEmployeesWithoutIA') }}</span>
              </v-tooltip>
              <v-tooltip content-class="custom-tooltip" top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon
                      class="mr-4 mt-5"
                      v-bind="attrs"
                      v-on="on"
                      @click= "loadIAsCard(i)"
                  >
                    mdi-pencil
                  </v-icon>
                </template>
                <span>{{ $t('tSeeImputations') }}</span>
              </v-tooltip>
            </div>
          </v-row>
          <v-card elevation="0" color="background3" class="mb-5" v-for="(obj,e) in item" :key="e"
              v-show="obj[0].imputacionProyecto.idProyecto.toString() === idProjectSelected && isIAsLoaded">
            <v-data-table
                class="pa-4 mb-7"
                v-if="mostrarIAs"
                :headers="imputacionHeaders"
                :items="loadData(obj)"
                hide-default-footer
                :loading-text="$t('lLoading')"
                :no-data-text="$t('tNoDataFound')"
                :loading="showLoading">
              <!-- acciones de menu -->
              <template v-slot:[`item.actions`]>
                <v-menu offset-y transition="slide-y-transition">
                  <template v-slot:activator="{ on }">
                    <v-btn icon v-on="on">
                      <v-icon>mdi-dots-vertical</v-icon>
                    </v-btn>
                  </template>
                  <v-list>
                    <v-list-item  @click="rejectIA(obj, false, fechas[0], fechas[6])">
                      <v-list-item-content>
                        <v-list-item-title>{{ $t('bReject') }}</v-list-item-title>
                      </v-list-item-content>
                    </v-list-item>
                    <v-list-item @click="validateIA(obj, true, '')">
                      <v-list-item-content>
                        <v-list-item-title>{{ $t('bValidate') }}</v-list-item-title>
                      </v-list-item-content>
                    </v-list-item>
                  </v-list>
                </v-menu>
              </template>
            </v-data-table>
          </v-card>
          <v-card-actions v-if="isOpen">
            <v-btn color="primary" @click="validateAll(item)">Validar todas</v-btn>
          </v-card-actions>
        </v-card>

        <v-dialog v-model="dialogEmployeesIAs"
                  persistent
                  max-width="40%"
                  >
          <v-card tile class="rounded-xl">
            <v-card-title>
              <span class="headline">{{ $t('tEmployeesWithoutIA') }} </span>
            </v-card-title>
            <v-layout style="height: 70vh"> <!--vh is equivalent to %-->
              <v-flex style="overflow: auto">

                <v-col cols="12"
                       md="12"
                        >

                  <v-data-table
                      class="pa-4 mb-7"
                      :headers="empleadosHeaders"
                      :items="employeesWithoutIAs"
                      hide-default-footer
                      :loading-text="$t('lLoading')"
                      :no-data-text="$t('tNoDataFound')"
                      :loading="showLoading">
                    <!-- Accion edición -->
                    <template v-slot:[`item.actions`]="{ item }">
                      <v-tooltip content-class="custom-tooltip" top>
                        <template v-slot:activator="{ on, attrs }">
                          <v-icon
                              class="mr-2"
                              v-bind="attrs"
                              v-on="on"
                              @click="enviarCorreoRecordatorio(item.idCiaEmpleado, idProyectoSeleccionado, fechas[0], fechas[6])"
                          >
                            info
                          </v-icon>
                        </template>
                        <span>{{ $t('tLackOfIAWarning') }}</span>
                      </v-tooltip>
                    </template>
                  </v-data-table>

                </v-col>
              </v-flex>
            </v-layout>

            <v-card-actions>
              <v-spacer></v-spacer>
              <v-btn class="mb-5" :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="dialogEmployeesIAs = false; ">{{ $t('bClose') }}</v-btn>
              <v-spacer></v-spacer>
            </v-card-actions>
          </v-card>

        </v-dialog>

  </div>
</template>
<script>
import {imputacionesActividadService} from "@/services/ia/imputacionesActividad.service";
import validations from "@/mixins/validations";
import { gestionarAvisos,  gestionarErrores, mostrarSolicitudConfirmarOperacionConTextArea } from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import dialogAvisos from "@/components/Avisos/Dialog";


export default{
  name: "ValidacionIAs",
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
    dialogAvisos
  },

  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

      //current day
      today : new Date(),
      isOpen:false,
      iasItems: [],
      iasRechazadasItems: [],
      idProyectoSeleccionado: null,
      imputacionProyecto: [],
      employeesForProject: [],
      employeesWithoutIAs: [],
      nombreProyectoCompleto: null,
      // Mes inicial y final
      fechaFin: '',
      fechas: [],
      // Meses del año
      monthNames: ["enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto",
      "septiembre", "octubre", "noviembre", "diciembre"],

      //Modal de empleados sin imputación
      dialogEmployeesIAs: false,

      // Texto de la fecha seleccionada
      rangeText: '',

      showLoading:false,

      // Modales de tiempo
      mostrarIAs: false,
      mostrarIAsRechazadas: false,

      isIAsLoaded: false,
      idProjectSelected: null,
      disableSearch: false,
      showIAs: false,
      user: {},
      roles: [],

      // Spinner de carga
      dialogLoadSpinner: false,
      message: null,
      progressColor: 'blue',

      // Reglas de validación
      rules: {
        val: validations
      },
      empleadosHeaders:[
        {text: this.$t('lCode'), value: 'item.idCiaEmpleado', align: 'left', sortable: true, filterable: true, width: '15%',class: "headerTableColor"},
        {text: this.$t('lName'), value: 'item.nombre', align: 'left', sortable: true, filterable: true, width: '15%',class: "headerTableColor"},
        {text: this.$t('lSurname'), value: 'item.primerApellido', align: 'left', sortable: true, filterable: true, width: '15%',class: "headerTableColor"},
        {text: this.$t('lActivity'), value: 'item.nombre', align: 'left', sortable: true, filterable: true, width: '15%',class: "headerTableColor"},
        {text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '5%',class: "headerTableColor"}
      ],
      imputacionHeaders: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', sortable: false, width: '10%',class: "headerTableColor" },
        { text: this.$t('lName'), value: 'nombre', align: 'left', sortable: false, width: '20%',class: "headerTableColor" },
        { text: this.$t('lActivity'), value: 'nombreActividad', align: 'left', sortable: false, width: '20%' ,class: "headerTableColor"},
        { text: 'L - ' , value: 'horasLunes', sortable: false, width: '%', align: 'left' ,class: "headerTableColor"},
        { text: 'M - ' , value: 'horasMartes', sortable: false, width: '%', align: 'left' ,class: "headerTableColor"},
        { text: 'X - ' , value: 'horasMiercoles', sortable: false, width: '%', align: 'left' ,class: "headerTableColor"},
        { text: 'J - ' , value: 'horasJueves', sortable: false, width: '%', align: 'left' ,class: "headerTableColor"},
        { text: 'V - ' , value: 'horasViernes', sortable: false, width: '%', align: 'left',class: "headerTableColor" },
        { text: 'S - ' , value: 'horasSabado', sortable: false, width: '%', align: 'left',class: "headerTableColor" },
        { text: 'D - ' , value: 'horasDomingo', sortable: false, width: '%', align: 'left' ,class: "headerTableColor"},
        { text: this.$t('hTotal'), value: 'total', sortable: false, width: '2%', align: 'left' ,class: "headerTableColor"},
        { text: '', value: 'actions', sortable: false, width: '4%', align: 'right' ,class: "headerTableColor"}
      ],
    }
  },
  methods: {

    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    dateSelection(date){
      let fecha = new Date(date)
      let fechas = []
      let laborablesEntreFechas = 0
      let hoy = new Date();
      hoy = hoy.toISOString().split('T')[0]
      let idOficina = JSON.parse(this.$store.getters.user).oficina.idOficina;

      fechas[0] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() === 0 ? -6:1) )).toISOString().substring(0,10)
      fechas[1] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() === 0 ? -6:1) + 1)).toISOString().substring(0,10)
      fechas[2] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() === 0 ? -6:1) + 2)).toISOString().substring(0,10)
      fechas[3] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() === 0 ? -6:1) + 3)).toISOString().substring(0,10)
      fechas[4] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() === 0 ? -6:1) + 4)).toISOString().substring(0,10)
      fechas[5] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() === 0 ? -6:1) + 5)).toISOString().substring(0,10)
      fechas[6] = new Date(fecha.setDate(fecha.getDate() - fecha.getDay()+ (fecha.getDay() === 0 ? -6:1) + 6)).toISOString().substring(0,10)
      this.fechas = fechas

      this.showIAs = false

      if(!this.roles.includes("ROLE_ADMIN")) {

        if (fechas[6] < hoy) {
          imputacionesActividadService.findWorkingDaysBetweenDates(fechas[6], hoy, idOficina).then((response) => {
            laborablesEntreFechas = response.data
            if (laborablesEntreFechas > 4) {
              //gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lLimitDateValidateIA'))
              this.gestionAvisos('warning',this.$t('tInfoAlert'), this.$t('lLimitDateValidateIA'), false, false )
              this.disableSearch = true
            } else {
              this.disableSearch = false
            }

          }).catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
        }
      }

    },

    getIAs(){
      this.showIAs = true
      this.showLoading = true
      this.isIAsLoaded = false
      //obtenemos las fechas de las que queremos tener los proyectos
      this.dateSelection(this.$refs.componenteCabecera.filterInitialDate)
      let p1 = new Promise((resolve, reject) => {
        //las IAs con estado=2 son las que están completadas y pendientes de validar
        imputacionesActividadService.getIAsByWeekForValidation(this.fechas[0], this.fechas[6], 2, this.$route.params.originView)
            .then((response) => {
              this.iasItems = response.data
              this.mostrarIAs = Object.values(this.iasItems).length !== 0;
              resolve(this.mostrarIAs)
            }).catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          reject(this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      });
      let p2 = new Promise((resolve, reject) => {
        //las IAs rechazadas son las que se han rechazado previamente y ahora están modificadas por el empleado por eso se busca por el estado 5
        imputacionesActividadService.getIAsByWeekForValidation(this.fechas[0], this.fechas[6], 5, this.$route.params.originView)
            .then((responseRejectedIAs) => {
              this.iasRechazadasItems = responseRejectedIAs.data
              this.mostrarIAsRechazadas = Object.values(this.iasRechazadasItems).length !== 0;
              resolve(this.mostrarIAsRechazadas)
            }).catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          reject(this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      })
      Promise.all([p1, p2]).then(values => {
        if (!values[0] && !values[1]) {
          //gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoIAs'))
          this.gestionAvisos('warning',this.$t('tInfoAlert'), this.$t('lNoIAs'), false, false )
        }
        this.showLoading = false
        this.loadDaysOnTable()
      })
    },

    loadData(object){
      let data = []
      let idList = []
      const myData = Object.keys(object).map(key => {
        return object[key];
      });

      for (let myD of myData){
        if (!idList.includes(myD.imputacionProyecto.idTipoActividad)) {
          idList.push(myD.imputacionProyecto.idTipoActividad)
        }
      }

      data = this.loadIAs(myData, idList)
      return data
    },
    validateAll(item){
      for(let i in item){
        this.validateIA(item[i], true, '')
      }
    },
    loadIAs(data, list){

      let newArray = []
      newArray.length=list.length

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
        let nombre = null
        for (let j of data) {
          if (i === j.imputacionProyecto.idTipoActividad) {
            nombreActividad = j.imputacionProyecto.tipoActividad.nombre
            idCia= j.imputacionProyecto.periodoImputacion.idCiaEmpleado
            nombre = j.imputacionProyecto.periodoImputacion.nombre + " " +j.imputacionProyecto.periodoImputacion.primerApellido +
                " "+j.imputacionProyecto.periodoImputacion.segundoApellido
            switch (j.fechaImputacion.substring(0,10)) {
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
            idCiaEmpleado: idCia,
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

    loadIAsCard(idProyecto){
      this.isOpen=true
      this.idProjectSelected = idProyecto
      this.isIAsLoaded = this.isIAsLoaded === false;
    },

    loadDaysOnTable(){
      this.imputacionHeaders[3].text = "L - " + this.fechas[0].split('-')[2]
      this.imputacionHeaders[4].text = "M - " + this.fechas[1].split('-')[2]
      this.imputacionHeaders[5].text = "X - " + this.fechas[2].split('-')[2]
      this.imputacionHeaders[6].text = "J - " + this.fechas[3].split('-')[2]
      this.imputacionHeaders[7].text = "V - " + this.fechas[4].split('-')[2]
      this.imputacionHeaders[8].text = "S - " + this.fechas[5].split('-')[2]
      this.imputacionHeaders[9].text = "D - " + this.fechas[6].split('-')[2]

    },
    validateIA(ia, estado, comentario){

      imputacionesActividadService.validateIA(ia, estado, comentario).then(() => {
        //gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lQueryAlertOk'))
        this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lQueryAlertOk'), false, false)

      }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
      })

      this.getIAs()
    },

    rejectIA(ia, estado, fechaInicio, fechaFin){
      this.confirmaOperacionConTextArea('question',this.$t('tImputationReject'),this.$t('lImputationValidationReject'),this.$t('lImputationRefuseTextAreaMessage'),
          this.$t('lImputationRefuseTextAreaMessageCanNotBeEmpty'), true, true , true)
      this.$refs.modalDialog.popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            console.log(result)
            this.flagTextArea = false
            this.buttonAccpetOrReject = false
            this.textAreaValidation = ''
            this.validateIA(ia, estado, result.value)
            this.enviarCorreoRechazo(ia[0].imputacionProyecto.periodoImputacion.idCiaEmpleado, ia[0].imputacionProyecto.idProyecto, fechaInicio, fechaFin, result.value)
          }else{
            this.flagTextArea = false
            this.buttonAccpetOrReject = false
            this.textAreaValidation = ''
          }
      })
    },
    confirmaOperacionConTextArea(icon, title, message, label, textAreaValidation,textArea, persistent, buttonAcceptOrReject){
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

    createStringProject(object, id){
      let data = Object.values(object)
      let imputacion= Object(data[0])
      return id + " - " + Object(imputacion[0]).imputacionProyecto.nombreProyecto
    },
    getEmployeesWithoutIA(idProyecto, fechaInicio, fechaFin){
      this.dialogEmployeesIAs = true;
      this.idProyectoSeleccionado = idProyecto;
      imputacionesActividadService.getEmployeesWithoutIA(idProyecto, fechaInicio, fechaFin).then((response) => {
        this.employeesWithoutIAs = response.data
      }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
      })
    },

    enviarCorreoRecordatorio(idCiaEmpleado, idProyecto, fechaInicio, fechaFin){
      imputacionesActividadService.sendReminderEmail(idCiaEmpleado, idProyecto, fechaInicio, fechaFin).then(() => {
        //gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEmailSent'))
        this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEmailSent'), false, false)
      }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
      })
    },

    enviarCorreoRechazo(idCiaEmpleado, idProyecto, fechaInicio, fechaFin, motivoRechazo){
      imputacionesActividadService.sendRejectedWarningEmail(idCiaEmpleado, idProyecto, fechaInicio, fechaFin, motivoRechazo)
          .then(() => {
            //gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEmailSent'))
            this.gestionAvisos('success',this.$t('tOkAlert'),this.$t('lEmailSent'), false, false)
          }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },

    userRoles(){
      this.user = JSON.parse(this.$store.getters.user);
      this.user.roles.forEach((rol, index)=>{
        this.roles[index] = rol.nombre
      });
    }
  },


  computed: {
    pageTitle () {
      return this.$route.meta.title;
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  created(){
    this.dateSelection(new Date())
    this.userRoles()
    this.$watch(
      () => this.$route.params.originView, (toParams, previousParam) => {
        this.userRoles()
        this.iasItems = []
        this.iasRechazadasItems = []
        this.$refs.componenteCabecera.filterInitialDate = ''
      }
    )
  },
}
</script>

<style>
.card-formValidacionIA{
  padding-right: 20px;
  padding-left: 20px;
}
</style>