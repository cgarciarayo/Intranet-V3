<template>
  <div>

    <v-form ref="form" lazy-validation>
      <v-card  elevation="0" color="background3" class="rounded-xl card-formValidacionIA pa-5 mb-10">
        <v-row class="mt-5 ml-5" v-if="this.pageTitle">
            <h2>{{ this.pageTitle }}</h2>
          </v-row>
          <v-row class="mt-7 ml-3 mr-3 ">
            <!-- Fecha inicio -->
            <v-col
                cols="6"
                md="3">
              <v-menu
                  v-model="modalInit"
                  :close-on-content-click="false"
                  :nudge-right="40"
                  transition="scale-transition"
                  offset-y
                  min-width="auto"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field

                      :value="setSeparatorToDatePickerDays(fechaInicio)"
                      :label="$t('tImputationDate')"
                      append-icon="mdi-calendar"
                      class="text-field-class"
                      readonly
                      v-bind="attrs"
                      v-on="on"
                      outlined
                  ></v-text-field>
                </template>
                <v-date-picker
                    v-model="fechaInicio"
                    :max="fechaFin"
                    locale="es-ES"
                    :first-day-of-week="1"
                    @input="modalInit = false; dateSelection(fechaInicio)"
                ></v-date-picker>

              </v-menu>
            </v-col>
            <v-col cols="6"
                   md="6">

              <span>{{ $t('lPeriodAllocationIs') }}: </span>
              <label>
                {{ (this.fechas[0]).split('-')[2] + " " +
                this.monthNames[parseInt((this.fechas[0]).split('-')[1],10)-1] + " - " +
                (this.fechas[6]).split('-')[2] + " " +
                this.monthNames[parseInt((this.fechas[6]).split('-')[1],10)-1]}}
              </label>
            </v-col>
          </v-row>

        <v-row class="mt-7 ml-3 mr-3 ">
          <div >
            <h2>{{ $t('lValidatorProject') }}</h2>

        </v-card-title>

        <v-row>
            <v-btn
                class="class-button-equal ml-9"
                hide-details
                color="primary"
                :disabled="disableSearch"
                @click="getIAs"
            >{{ $t('bSearch') }}
            </v-btn>
        </v-row>

        <v-row>
          <div class="mb-5 mt-4 ml-4"
               v-if="mostrarIAs">
            <h2 v-show="showIAs">{{ $t('lValidatorProject') }}</h2>
          </div>
        </v-row>

        <v-card
            v-show="showIAs"
            class="ma-5 pb-2 card-formValidacionIA"
            tile elevation="4"
            v-for="(item,i) in iasItems" :key="i">

          <v-row class="d-flex flex-row justify-space-between">
            <h3 class="mt-2">
              {{ createStringProject(item,i) }}
            </h3>

            <div>
              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon
                      class="mr-4 mt-2"
                      v-bind="attrs"
                      v-on="on"
                      @click="getEmployeesWithoutIA(i, fechas[0], fechas[6])"
                  >
                    info
                  </v-icon>
                </template>
                <span>{{ $t('tEmployeesWithoutIA') }}</span>
              </v-tooltip>


              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon
                      class="mr-4 mt-2"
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

          <v-card
            v-for="(obj,e) in item" :key="e"
            v-show="obj[0].imputacionProyecto.idProyecto.toString() === idProjectSelected && isIAsLoaded">
            <h4>{{createStringEmployee(obj,e)}}</h4>

            <v-data-table
                class="pa-4 mb-7"
                v-if="mostrarIAs"
                :headers="imputacionHeaders"
                :items="loadData(obj)"
                hide-default-footer
                :loading-text="$t('lLoading')"
                :no-data-text="$t('tNoDataFound')"
                :loading="showLoading">
            </v-data-table>
            <v-row>
              <v-btn
                  class="ma-5"
                  color="secondary"
                  @click="rejectIA(obj, false, fechas[0], fechas[6])"
              >
                {{ $t('bReject') }}
              </v-btn>
              <v-btn
                  class="ma-5"
                  color="primary"
                  @click="validateIA(obj, true, '')"
              >
                {{ $t('bValidate') }}
              </v-btn>
            </v-row>

          </v-card>
        </v-card>



        <v-row>
          <div class="mb-5 mt-4 ml-4" v-if="mostrarIAsRechazadas">
            <h2 v-show="showIAs">{{ $t('lModifiedIAs') }}</h2>
          </div>
        </v-row>
        <v-card
            v-show="showIAs"
            class="ma-5 pb-2 card-formValidacionIA" tile elevation="4"
            v-for="(item,i) in iasRechazadasItems" :key="i"
        >
          <v-row class="d-flex flex-row justify-space-between">

          <h3 class="mt-2">
            {{ createStringProject(item,i) }}
          </h3>

            <div>
              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon
                      class="mr-4 mt-2"
                      v-bind="attrs"
                      v-on="on"
                      @click="getEmployeesWithoutIA(i, fechas[0], fechas[6])"
                  >
                    info
                  </v-icon>
                </template>
                <span>{{ $t('tEmployeesWithoutIA') }}</span>
              </v-tooltip>

              <v-tooltip top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon
                      class="mr-4 mt-2"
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
          <v-card
              v-for="(obj,e) in item" :key="e"
              v-show="obj[0].imputacionProyecto.idProyecto.toString() === idProjectSelected && isIAsLoaded"
          >
            <h4>{{createStringEmployee(obj,e)}}</h4>

            <v-data-table
                class="pa-4 mb-7"
                v-if="mostrarIAsRechazadas"
                :headers="imputacionHeaders"
                :items="loadData(obj)"
                hide-default-footer
                :loading-text="$t('lLoading')"
                :no-data-text="$t('tNoDataFound')"
                :loading="showLoading">
            </v-data-table>
            <v-row>
              <v-btn
                  class="ma-5"
                  color="secondary"
                  @click="rejectIA(obj, false, fechas[0], fechas[6])"
              >
                {{ $t('bReject') }}
              </v-btn>
              <v-btn
                  class="ma-5"
                  color="primary"
                  @click="validateIA(obj, true, '')"
              >
                {{ $t('bValidate') }}
              </v-btn>
            </v-row>

          </v-card>
        </v-card>

        <v-dialog v-model="dialogEmployeesIAs"
                  persistent
                  max-width="40%">
          <v-card tile>
            <v-card-title>
              <span class="headline">{{ $t('tEmployeesWithoutIA') }} </span>
            </v-card-title>
            <v-layout style="height: 70vh"> <!--vh is equivalent to %-->
              <v-flex style="overflow: auto">

                <v-col
                    cols="12"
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
                      <v-tooltip top>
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
              <v-btn color="secondary" @click="dialogEmployeesIAs = false; ">{{ $t('bClose') }}</v-btn>
              <v-spacer></v-spacer>
            </v-card-actions>
          </v-card>

        </v-dialog>


      </v-card>
    </v-form>
  </div>
</template>
<script>
import {imputacionesActividadService} from "@/services/ia/imputacionesActividad.service";
import LoadSpinner from "@/components/LoadSpinner"
import validations from "@/mixins/validations";
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacionConTextArea,
} from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";


export default{
  name: "ValidacionIAs",
  mixins:[dateFormatting],
  components: {
    LoadSpinner
  },
  data() {
    return {

      iasItems: [],
      iasRechazadasItems: [],
      idProyectoSeleccionado: null,
      imputacionProyecto: [],
      employeesForProject: [],
      employeesWithoutIAs: [],
      nombreProyectoCompleto: null,
      rows:[{
        nombreActividad: null,
        horasLunes: 0,
        horasMartes: 0,
        horasMiercoles: 0,
        horasJueves: 0,
        horasViernes: 0,
        horasSabado: 0,
        horasDomingo: 0,
        total: 0
      }],


      // Mes inicial y final
      fechaInicio: '',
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
      modalInit: false,
      modalFin: false,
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
        {
          text: this.$t('lCode'),
          value: 'idCiaEmpleado',
          align: 'center',
          value: 'item.idCiaEmpleado',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '15%'
        },
        {
          text: this.$t('lName'),
          value: 'nombre',
          align: 'start',
          value: 'item.nombre',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '15%'
        },
        {
          text: this.$t('lSurname'),
          value: 'item.primerApellido',
          align: 'left',
          value: 'primerApellido',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '15%'
        },
        {
          text: this.$t('lActivity'),
          value: 'item.nombre',
          align: 'left',
          text: this.$t('lSecondSurname'),
          value: 'segundoApellido',
          align: 'start',
          sortable: true,
          filterable: true,
          width: '15%'
        },
        {
          text: this.$t('lActions'),
          value: 'actions',
          align: 'center',
          sortable: false,
          filterable: false,
          width: '5%'
        }
      ],

      imputacionHeaders: [
        { text: this.$t('lActivity'), value: 'nombreActividad', align: 'left', sortable: false, width: '20%' },
        { text: 'L - ' , value: 'horasLunes', sortable: false, width: '%', align: 'left' },
        { text: 'M - ' , value: 'horasMartes', sortable: false, width: '%', align: 'left' },
        { text: 'X - ' , value: 'horasMiercoles', sortable: false, width: '%', align: 'left' },
        { text: 'J - ' , value: 'horasJueves', sortable: false, width: '%', align: 'left' },
        { text: 'V - ' , value: 'horasViernes', sortable: false, width: '%', align: 'left' },
        { text: 'S - ' , value: 'horasSabado', sortable: false, width: '%', align: 'left' },
        { text: 'D - ' , value: 'horasDomingo', sortable: false, width: '%', align: 'left' },
        { text: this.$t('hTotal'), value: 'total', sortable: false, width: '2%', align: 'left' },
        { text: '', value: 'actions', sortable: false, width: '6%', align: 'right' }
      ],
    }
  },
  methods: {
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
              gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lLimitDateValidateIA'))
              this.disableSearch = true
            } else {
              this.disableSearch = false
            }

          }).catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
        }
      }

    },

    getIAs(){
      this.showIAs = true
      this.showLoading = true
      this.isIAsLoaded = false
      imputacionesActividadService.getIAsByWeekForValidation(this.fechas[0], this.fechas[6], 2).then((response) => {
        imputacionesActividadService.getIAsByWeekForValidation(this.fechas[0], this.fechas[6], 5).then((responseRejectedIAs) => {
          this.iasItems = response.data
          this.iasRechazadasItems = responseRejectedIAs.data

          this.mostrarIAs = Object.values(this.iasItems).length !== 0;
          this.mostrarIAsRechazadas = Object.values(this.iasRechazadasItems).length !== 0;

          this.showLoading = false
          if (Object.values(this.iasItems).length === 0 && Object.values(this.iasRechazadasItems).length === 0) {
            gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoIAs'))
          }
        })
      }).catch((error) => {
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
      this.loadDaysOnTable()
    },

    loadData(object){
      let data = []
      let idList = []
      const myData = Object.keys(object).map(key => {
        return object[key];
      });
      console.log(myData)

      for (let myD of myData){
        if (!idList.includes(myD.imputacionProyecto.idTipoActividad)) {
          idList.push(myD.imputacionProyecto.idTipoActividad)
        }
      }

      data = this.loadIAs(myData, idList)
      return data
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
        let nombreActividad = null;
        let total = 0
        for (let j of data) {
          if (i === j.imputacionProyecto.idTipoActividad) {
            nombreActividad = j.imputacionProyecto.tipoActividad.nombre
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

      this.idProjectSelected = idProyecto
      this.isIAsLoaded = this.isIAsLoaded === false;
    },

    loadDaysOnTable(){
      this.imputacionHeaders[1].text = "L - " + this.fechas[0].split('-')[2]
      this.imputacionHeaders[2].text = "M - " + this.fechas[1].split('-')[2]
      this.imputacionHeaders[3].text = "X - " + this.fechas[2].split('-')[2]
      this.imputacionHeaders[4].text = "J - " + this.fechas[3].split('-')[2]
      this.imputacionHeaders[5].text = "V - " + this.fechas[4].split('-')[2]
      this.imputacionHeaders[6].text = "S - " + this.fechas[5].split('-')[2]
      this.imputacionHeaders[7].text = "D - " + this.fechas[6].split('-')[2]

    },
    validateIA(ia, estado, comentario){
      imputacionesActividadService.validateIA(ia, estado, comentario).then(() => {
        console.log("Imputación validada")
        this.getIAs()
        gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'))
      }).catch((error) => {
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
    },

    rejectIA(ia, estado, fechaInicio, fechaFin){
      mostrarSolicitudConfirmarOperacionConTextArea('question',this.$t('tImputationReject'),this.$t('lImputationValidationReject'),
          this.$t('lImputationRefuseTextAreaMessage'),this.$t('lImputationRefuseTextAreaMessageCanNotBeEmpty'),
          this.$t('bCancel').toUpperCase(),this.$t('bReject').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.validateIA(ia, estado, result.value)
          this.enviarCorreoRechazo(ia[0].imputacionProyecto.periodoImputacion.idCiaEmpleado, ia[0].imputacionProyecto.idProyecto, fechaInicio, fechaFin, result.value)
        }
      })

    },

    createStringProject(object, id){
      let data = Object.values(object)
      let imputacion= Object(data[0])
      return id + " - " + Object(imputacion[0]).imputacionProyecto.nombreProyecto
    },

    createStringEmployee(object, id){
      let data = Object.values(object)
      let imputacion = Object(data[0])
      let imputacionProyecto = Object(imputacion).imputacionProyecto
      let imputacionPeriodo = Object(imputacionProyecto).periodoImputacion
      return id + " - " + imputacionPeriodo.nombre + " " + imputacionPeriodo.primerApellido
    },


    getEmployeesWithoutIA(idProyecto, fechaInicio, fechaFin){
      this.dialogEmployeesIAs = true;
      this.idProyectoSeleccionado = idProyecto;
      imputacionesActividadService.getEmployeesWithoutIA(idProyecto, fechaInicio, fechaFin).then((response) => {
        this.employeesWithoutIAs = response.data
      }).catch((error) => {
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
    },

    enviarCorreoRecordatorio(idCiaEmpleado, idProyecto, fechaInicio, fechaFin){
      this.message = 'Enviando Email'
      this.dialogLoadSpinner = true
      imputacionesActividadService.sendReminderEmail(idCiaEmpleado, idProyecto, fechaInicio, fechaFin).then(() => {
        this.dialogLoadSpinner = false
        gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEmailSent'))
      }).catch((error) => {
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
    },

    enviarCorreoRechazo(idCiaEmpleado, idProyecto, fechaInicio, fechaFin, motivoRechazo){
      this.message = 'Enviando Email'
      this.dialogLoadSpinner = true
      imputacionesActividadService.sendRejectedWarningEmail(idCiaEmpleado, idProyecto, fechaInicio, fechaFin, motivoRechazo).then(() => {
        this.dialogLoadSpinner = false
      }).catch((error) => {
        gestionarErrores(error,'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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
  },
  mounted() {
    this.dateSelection(new Date())
    let today = new Date();
    this.fechaInicio = today.toISOString().split('T')[0]
    this.userRoles()

  }
}
</script>

<style>
.card-formValidacionIA{
  padding-right: 20px;
  padding-left: 20px;
}
</style>