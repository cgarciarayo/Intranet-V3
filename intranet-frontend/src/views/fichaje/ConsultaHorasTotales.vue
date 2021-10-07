<template>
  <div>
    <div>
      <div class="mt-5 pl-5" v-if=this.pageTitle>
        <h1>{{this.pageTitle}}</h1>
      </div>
      <v-form ref="form" lazy-validation>
        <v-card class="ma-5 card-consultas" tile elevation="4">
          <v-card-title>
            <v-row>
              <!-- Fecha inicio -->
              <v-col
                  cols="6"
                  md="2">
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
                        v-model="fechaInicio"
                        :label="$t('lStartDate')"
                        append-icon="mdi-calendar"
                        readonly
                        v-bind="attrs"
                        v-on="on"
                    ></v-text-field>
                  </template>
                  <v-date-picker
                      v-model="fechaInicio"
                      @input="modalInit = false"
                      :max="fechaFin"
                      locale="es-ES"
                  ></v-date-picker>
                </v-menu>
              </v-col>
              <!-- Fecha final -->
              <v-col
                  cols="6"
                  md="2">
                <v-menu
                    v-model="modalFin"
                    :close-on-content-click="false"
                    :nudge-right="40"
                    :disabled="!fechaInicio"
                    transition="scale-transition"
                    offset-y
                    min-width="auto"
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field
                        v-model="fechaFin"
                        :rules="[rules.val.required]"
                        :label="$t('lEndDate')"
                        :disabled="!fechaInicio"
                        append-icon="mdi-calendar"
                        readonly
                        v-bind="attrs"
                        v-on="on"
                    ></v-text-field>
                  </template>
                  <v-date-picker
                      v-model="fechaFin"
                      @input="modalFin = false"
                      :min="fechaInicio"
                      locale="es-ES"
                  ></v-date-picker>
                </v-menu>
              </v-col>
              <!-- Campo de texto para buscar empleados -->
              <v-col
                  cols="6"
                  md="4">
                <v-text-field
                    :value="selectedIds.join(', ')"
                    :label="$t('tSelectEmployee')"
                    type="text"

                    readonly
                    append-icon="mdi-magnify"
                    @click="openDialogEmpleados()"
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
              <v-col>
                <template>
                  <v-container
                      class="px-0"
                      fluid
                  >
                    <v-checkbox
                        v-model="desglose"
                        :label="`Desglose de por días`"
                    ></v-checkbox>
                  </v-container>
                </template>
              </v-col>
            </v-row>
            <!-- Botones de buscar y exportar-->
            <v-btn
                class="px-3 ma-3"
                right
                @click="searchHorasTotales"
                color="primary"
                :disabled="selectedIds.length === 0 || selectedIds.length > 10 || !fechaFin || !fechaInicio"
            >{{$t('bSearch')}}</v-btn>

            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                    class="px-3 ma-3"
                    right
                    :loading="loadingExcel"
                    @click="confirmExport"
                    v-bind="attrs"
                    v-on="on"
                    color="primary"
                    :disabled="selectedIds.length >= 250 || !fechaFin || !fechaInicio"
                >{{$t('bExport')}}</v-btn>
              </template>
              <span>{{$t('ttExcelExport')}}</span>
            </v-tooltip>

          </v-card-title>
          <!--          termina el encabezado con los calendarios y los botones-->

          <v-card v-model="employeesSelected" style="margin: 20px;">
            <!--      V_Tab para mostrar cada empleado seleccionado-->
            <v-tabs v-if="employeesSelected" v-model="tab">
              <v-tab
                  v-for="emp in selectedEmpleados"
                  :key="emp.idCiaEmpleado"
                  @click="selEmpleado(emp)"
              >
                {{emp.idCiaEmpleado}} - {{emp.nombre + ' ' + emp.primerApellido + ' ' + emp.segundoApellido}}
                <v-divider></v-divider>
              <!--botón para eliminar el empleado de la selección-->
                <v-btn
                    icon
                    small
                    plain
                    @click="removeEmpleado(emp)"
                >
                  <v-icon>mdi-close</v-icon>
                </v-btn>
              </v-tab>
            </v-tabs>
            <v-tabs-items v-model="tab"
            >
              <!--relaciono el contenido de cada empleadosFichajeMap (items) con el data iterator-->
              <v-tab-item
                  v-for="items in empleadosFichajesMap"
                  :key="items.idCiaEmpleado"
              >
                <!-- Leyendas de días del calendario-->
                <v-row>
                  <v-col class="text-left pr-0" >
                    <span style="background-color:#F8FB01; padding-left:19px; margin-left:5px"></span>
                    {{ $t('lDayFestive')+'/'+$t('lDayFuture') }}
                  </v-col>
                  <v-col class="text-left pr-0">
                    <span style="background-color:#FBA001; padding-left:19px; margin-left:5px"></span>
                    {{  $t('lMarriage') }}
                  </v-col>
                  <v-col class="text-left pr-0">
                    <span style="background-color:#ED01FB; padding-left:19px; margin-left:5px"></span>
                    {{  $t('lPaternityMaternity') }}
                  </v-col>
                  <v-col class="text-left pr-0">
                    <span style="background-color:#FB0101;  padding-left:19px; margin-left:5px"></span>
                    {{ $t('lMedicalDischarge') }}
                  </v-col>
                </v-row>
                <v-row>
                  <v-col  class="text-left pr-0">
                    <span style="background-color:#72E733; padding-left:19px; margin-left:5px"></span>
                    {{ $t('lCompensationDays') }}
                  </v-col>
                  <v-col class="text-left pr-0">
                    <span style="background-color:#4AFEF7; padding-left:19px; margin-left:5px" ></span>
                    {{ $t('lRegulatoryPermits') }}
                  </v-col>
                  <v-col class="text-left pr-0">
                    <span style="background-color:#FF96E2; padding-left:19px; margin-left:5px" ></span>
                    {{ $t('lDisease') }}
                  </v-col>
                  <v-col class="text-left pr-0">
                    <span style="background-color:#0064CB; padding-left:19px; margin-left:5px" ></span>
                    {{  $t('tHolidays') }}
                  </v-col>
                </v-row>

                <!-- Horas totales -->
                <v-card
                  elevation="0">
                  <v-card-title>{{$t('lTotalTime')}}</v-card-title>
                  <v-card-text>{{secondsToHms(items.tiempoTotal)}}</v-card-text>

                  <!-- data table con meses de cada empleado-->
                  <v-card
                    elevation="0">
                    <v-card-title>{{'Horas trabajadas por mes'}}</v-card-title>
                    <v-data-table
                        :headers=headersFinal
                        :items=listaFinal
                        :loading="items.length === 0"
                        :loading-text="$t('lLoading')"
                        sort-by=key
                        :hide-default-footer="true"
                    >

                    </v-data-table>
                  </v-card>

                  <!-- data table con dias de cada empleado-->
                  <v-card
                      elevation="0"
                      v-if = showDes>
                    <v-card-title>{{'Horas trabajadas por día'}}</v-card-title>
                    <v-data-table
                        :headers="headers"
                        :items=items.tiempoDia
                        :item-class="itemBackColor"
                        :loading="items.length === 0"
                        :loading-text="$t('lLoading')"
                        sort-by="fechaJornada"
                        :footer-props="footerProps"
                    >
                      <!--       Fecha anterior new Date(Date.parse(item.fechaJornada)).toLocaleDateString()-->
                      <template v-slot:[`item.fechaJornada`]="{item}">
                        {{
                          new Date(Date.parse(item.fechaJornada)).toLocaleDateString()
                        }}
                      </template>
                      <!--                  Todo poner tooltip en cada item de estado explicando qué es-->
                      <v-tooltip top>
                        <template v-slot:[`item.estado`]="{item}">
                          {{item.estado}}
                          <span>{{setTooltip(item.estado)}}</span>
                        </template>
                      </v-tooltip>

                      <template v-slot:[`item.tiempoTotal`]="{item}">
                        {{secondsToHms(item.tiempoTotal)}}
                      </template>
                    </v-data-table>
                  </v-card>
                </v-card>
                </v-tab-item>
              </v-tabs-items>
            </v-card>

            <!-- footer de la tabla-->
            <template v-slot:[`footer.page-text`]="props">
              {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
            </template>
        </v-card>
      </v-form>
    </div>
  </div>
</template>

<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import validations from "@/mixins/validations";
import {consultasHorasTotales} from "@/services/fichaje/consultasHorasTotales.service";
import {gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";

export default {
  name: "ConsultaHorasTotales",

  components: {
    empleadoSelector
  },
  data() {
    return {
      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      // Modals of time
      modalInit: false,
      modalFin: false,

      // Checkbox desglose
      desglose: false,

      // Boolean representar desglose
      showDes: false,

      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,

      //Employees selected
      selectedEmpleados: [],

      // Empleado seleccionado
      empleadoSeleccionado: null,

      // Ids of selected employees
      selectedIds: [],

      // Rules of validation
      rules: {
        val: validations
      },

      //Mapa que relaciona empleados on fichajes
      empleadosFichajesMap: [],

      // Boolean to model the v-card
      employeesSelected: false,

      // Objeto que modela las tabulaciones
      tab: null,

      //Headers of the data table
      headers: [
        {text: this.$t('lSigningDate'), value: 'fechaJornada', sortable: true, width: 3, align: 'center'},
        {text: this.$t('lState'), value: 'estado', width: 6, align: 'center'},
        {text: this.$t('lConnectionTime'), value: 'tiempoTotal', width: 1, align: 'center'},
      ],

      // Properties for the footer of the data table
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: '-1'}]
      },

      // DataTable loading
      loading: false,

      // Model of the excel loading
      loadingExcel: false,

    }
  },
  methods: {
    /**
     * Mét0do que envia una petición al back para recoger los mét0dos de un empleado
     */
    searchHorasTotales(){
      if(this.$refs.form.validate()) {

        this.loading = true
        consultasHorasTotales.getAllHorasTotalesByIdList(this.selectedIds.toString(), this.fechaInicio, this.fechaFin, this.desglose)
            .then((response) => {
              this.empleadosFichajesMap = [];
              this.empleadosFichajesMap = response.data
              if (this.empleadoSeleccionado === null){
                this.empleadoSeleccionado = this.selectedEmpleados[0]
              }
              this.showDes = this.desglose;
              this.employeesSelected = true
              this.loading = false
            })
      }
    },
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
    },

    openDialogEmpleados(){
      this.dialogEmpleadoSelector = true
      this.empleadosFichajesMap = null
    },

    selEmpleado(emp){
      this.empleadoSeleccionado = emp
    },

    /**
     * Mét0do que elimina un empleado de la lista de empleados seleccionados
     * @param empleado empleado que se va a eliminar
     */
    removeEmpleado(empleado){
      let i = this.selectedIds.indexOf( empleado.idCiaEmpleado )
      let j = this.selectedEmpleados.indexOf( empleado );

      if ( i !== -1 ) {
        this.selectedIds.splice( i, 1 );
        this.searchHorasTotales();
      }
      if ( j !== -1 ) {
        if ( j === 0) {
          this.empleadoSeleccionado = this.selectedEmpleados[1]
        }
        this.selectedEmpleados.splice( j, 1 );
      }
    },

    confirmExport(){
      if(this.selectedIds.length===0){
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportSigning'),this.$t('lExportSigning'),
            this.$t('bCancel').toUpperCase(),this.$t('bExport').toUpperCase()).then((result) => {
          if (result.isConfirmed) {
            this.exportHorasTotales()
          }
        })
      }else{
        this.exportHorasTotales()
      }

    },

    /**
     * Mét0do que envía el mapa de fichajes por empleados que se esta manejando en el front para enviarlo al back
     * y que este devuelve la exportación a excel
     */
    exportHorasTotales(){
      if(this.$refs.form.validate()) {
        this.loadingExcel = true
        consultasHorasTotales.exportHorasTotalesEmpleados(this.selectedIds.toString(), this.fechaInicio, this.fechaFin)
            .then((response) => {
              this.loadingExcel = false
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', 'consultaHorasTotales.xlsx');
              document.body.appendChild(link);
              link.click();
            }).catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          this.loadingExcel = false
        })
      }
    },

    /**
     * Mét0do que convierte segundos a minutos y horas. Además incrementa una variable
     * con las horas totales
     * @param d segundos de un día
     * @returns {string} Cadena con horas y minutos
     */
    secondsToHms(d) {
      d = Number(d);
      let h = Math.floor(d / 3600)
      let m = Math.floor(d % 3600 / 60)
      if(h===0 && m === 0){
        return '--'
      } else {
        if(h<10)
          h = "0" + h;
        if(m<10)
          m = "0" + m;
        return h + ':' + m
      }

    },

    itemBackColor: function (item) {
      console.log('item: ' +item)
      switch(item.idImputacion){
        case 0: console.log('imp=0: ' +item.idImputacion)
          return "backDayFuture";
        case 1: console.log('imp=1: ' +item.idImputacion)
          return "backMarriage";
        case 2: console.log('imp=2: ' +item.idImputacion)
          return "backPaternityMaternity";
        case 3: console.log('imp=3: ' +item.idImputacion)
          return "backMedicalDischarge";
        case 4: console.log('imp=4: ' +item.idImputacion)
          return "backCompensationDays";
        case 5: console.log('imp=5: ' +item.idImputacion)
          return "backRegulatoryPermits";
        case 6: console.log('imp=6: ' +item.idImputacion)
          return "backDisease";
        case 7: console.log('imp=7: ' +item.idImputacion)
          return "backHolidays";
        default:
          return "backDefault";
      }
    },

    setTooltip(estado){
      switch(estado){
        case 'Válido': console.log('Válido')
              return "El fichaje se realizó correctamente";
        case 'No válido': console.log('No válido')
          return "El fichaje no es válido";
        case 'Incongruente': console.log('Incongruente')
          return "El empleado dejó la sesión conectada durante todo el día";
        default: console.log('default')
          return "El fichaje se realizó correctamente";
      }

    },

  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },

    headersFinal() {
      let header = []
      let pos = this.selectedIds.indexOf( this.empleadoSeleccionado.idCiaEmpleado )
      if(this.empleadosFichajesMap[pos] === null || pos === -1) {
        pos = 0
      }
      this.empleadosFichajesMap[pos].tiempoMes.forEach(function (x) {
        let o = {
          text: x.mes,
          value: x.mes
        }
        header.push(o)
      })

      return header;
    },
    listaFinal() {
      let ob = {};
      let lista = []
      let pos = this.selectedIds.indexOf( this.empleadoSeleccionado.idCiaEmpleado )

      if(this.empleadosFichajesMap[pos] === null || pos === -1) {
        pos = 0
      }
      this.empleadosFichajesMap[pos].tiempoMes.forEach(function (x) {
        let t;
        let h = Math.floor(x.horas / 3600)
        let m = Math.floor(x.horas % 3600 / 60)
        if(h===0 && m === 0){
          t = '--'
        } else {
          if(h<10)
            h = "0" + h;
          if(m<10)
            m = "0" + m;
          t = h + ':' + m
        }
        ob[x.mes] = t;
      })
      lista.push(ob);

      return lista;
    },

  }
}
</script>

<style>
.backDefault {
  background-color: white;
  color: black;
}
.backDayFuture {
  background-color: #F8FB01;
}
.backMarriage {
  background-color: #FBA001;
}
.backPaternityMaternity {
  background-color: #ED01FB;
  color: white;
}
.backMedicalDischarge {
  background-color: #FB0101;
  color: white;
}
.backCompensationDays {
  background-color: #72E733;
}
.backRegulatoryPermits {
  background-color: #4AFEF7;
}
.backDisease {
  background-color: #FF96E2;
}
.backHolidays {
  background-color: #0064CB;
}
.card-consultas{
  padding-right: 20px;
  padding-left: 20px;
}
</style>