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
            <v-tabs-items v-model="tab">
              <!--relaciono el contenido de cada empleadosFichajeMap (items) con el data iterator-->
              <v-tab-item
                  v-for="items in empleadosFichajesMap"
                  :key="items.idCiaEmpleado"
              >
                <!-- Leyendas de días del calendario-->
                <v-row>
                  <v-col class="text-center pa-3" >
                    {{ $t('lDayFestive')+'/'+$t('lDayFuture') }}
                    <span style="background-color:#F8FB01; padding-left:19px; margin-left:5px"></span>
                  </v-col>
                  <v-col class="text-center pa-3">
                    {{  $t('lMarriage') }}
                    <span style="background-color:#FBA001; padding-left:19px; margin-left:5px"></span>
                  </v-col>
                  <v-col class="text-center pa-3">
                    {{  $t('lPaternityMaternity') }}
                    <span style="background-color:#ED01FB; padding-left:19px; margin-left:5px"></span>
                  </v-col>
                  <v-col class="text-center pr-0">
                    {{ $t('lMedicalDischarge') }}
                    <span style="background-color:#FB0101;  padding-left:19px; margin-left:5px"></span>
                  </v-col>
                </v-row>
                <v-row>
                  <v-col  class="text-center pl-0 pr-0">
                    {{ $t('lCompensationDays') }}
                    <span style="background-color:#72E733; padding-left:19px; margin-left:5px"></span>
                  </v-col>
                  <v-col class="text-center pl-0 pr-0">
                    {{ $t('lRegulatoryPermits') }}
                    <span style="background-color:#4AFEF7; padding-left:19px; margin-left:5px" ></span>
                  </v-col>
                  <v-col class="text-center pl-0 pr-0">
                    {{ $t('lDisease') }}
                    <span style="background-color:#FF96E2; padding-left:19px; margin-left:5px" ></span>
                  </v-col>
                  <v-col class="text-center pl-0 pr-0">
                    {{ $t('tHolidays') }}
                    <span style="background-color:#0064CB; padding-left:19px; margin-left:5px" ></span>
                  </v-col>
                </v-row>
<!--                Diálogo de ayuda con estados-->
                <v-card
                    elevation="0"
                    align="right">
                  <template>
                    <div class="text-right">
                      <v-dialog
                          v-model="dialogState"
                          width="500"
                      >
                        <template v-slot:activator="{ on, attrs }">
                          <v-btn
                              color="primary"
                              v-bind="attrs"
                              v-on="on"
                              class="px-3 ma-3"
                              right
                          >
                            Ayuda estados
                          </v-btn>
                        </template>

                        <v-card>
                          <v-card-title class="text-h6 white">
                            Descripción del estado
                          </v-card-title>
                          <v-card-text>
                            <v-spacer></v-spacer>
                            Estado CORRECTO:      El fichaje ha sido correcto.
                            El cálculo de horas se ha realizado correctamente.
                            <v-spacer></v-spacer>
                            Estado INCONGRUENTE:  El fichaje no es correcto, existen dos entradas seguidas sin una desconexión por parte del usuario en medio.
                            El cálculo de horas se realiza a partir de la segunda entrada sucesiva sin desconexión por parte del usuario.
                            <v-spacer></v-spacer>
                            Estado NO VÁLIDO:     El fichaje no es correcto, el empleado no tiene un último registro de desconexión.
                            El cálculo de horas no se realiza, el resultado es un registro nulo para esa jornada.

                          </v-card-text>

                          <v-divider></v-divider>

                          <v-card-actions>
                            <v-spacer></v-spacer>
                            <v-btn
                                color="primary"
                                text
                                @click="dialogState = false"
                            >
                              Aceptar
                            </v-btn>
                          </v-card-actions>
                        </v-card>
                      </v-dialog>
                    </div>
                  </template>

                </v-card>
                <!-- Horas totales -->
                <v-card
                  elevation="0">
                  <v-card-title>{{$t('lTotalTime')}}</v-card-title>
                  <v-card-text>{{parserToH(items.tiempoTotal)}}</v-card-text>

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
                      <template v-slot:[`item.estado`]="{item}">
                        {{item.estado}}
                      </template>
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

      // Dialogo de ayuda con estados
      dialogState: false,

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
        consultasHorasTotales.getAllHorasTotalesByIdList(this.selectedIds.toString(), this.fechaInicio, this.fechaFin, this.desglose)
            .then((response) => {
              this.empleadosFichajesMap = response.data
              if (this.empleadoSeleccionado === null){
                this.empleadoSeleccionado = this.selectedEmpleados[0]
              }
              if(this.desglose) this.showDes = true
              else this.showDes = false
              this.employeesSelected = true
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

    /**
     * Mét0do que convierte segundos a segundos, minutos y horas.
     * @param d segundos de un día
     * @returns {string} Cadena con horas, minutos y segundos
     */
    parserToH(d) {
      d = Number(d);
      let h = Math.floor(d / 3600)
      return h + ' ' + this.$t('lHours')
    },

  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },

    headersFinal() {
      let header = []
      let pos = this.selectedIds.indexOf( this.empleadoSeleccionado.idCiaEmpleado )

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

<style scoped>
.card-consultas{
  padding-right: 20px;
  padding-left: 20px;
}

/*Animation of loading excel*/
@-moz-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@-webkit-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@-o-keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
@keyframes loader {
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>