<template>
  <div>
    <div>
      <div class="mt-5 pl-5" v-if=this.pageTitle>
        <h2>{{this.pageTitle}}</h2>
      </div>
      <v-form ref="form" lazy-validation>
        <v-card class="ma-5 card-consultas" tile elevation="4">
          <v-card-title class="pb-0">
            <v-row>
              <!-- Fecha inicio -->
              <v-col cols="6" md="3">
                <v-menu class="px-4 ma-4" v-model="modalInit" :close-on-content-click="false"
                        :nude-right="40" transition="scale-transition" offset-y min-width="auto">
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field class="text-field-class" outlined :value="parseDate(fechaInicio)"
                                  :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                                  append-icon="mdi-event" :label="$t('lStartDate')" readonly v-bind="attrs" v-on="on">
                    </v-text-field>
                  </template>
                  <v-date-picker @input="modalInit = false" v-model="fechaInicio"
                                 :max="fechaFin" width="300" locale="es-ES" :first-day-of-week="1">
                  </v-date-picker>
                </v-menu>
              </v-col>
              <!-- Fecha final -->
              <v-col cols="6" md="3">
                <v-menu class="px-4 ma-4" v-model="modalFin" :close-on-content-click="false"
                        :nude-right="40" transition="scale-transition" offset-y min-width="auto">
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field class="text-field-class" outlined :value="parseDate(fechaFin)"
                                  :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                                  append-icon="mdi-event" :label="$t('lEndDate')" readonly v-bind="attrs" v-on="on">
                    </v-text-field>
                  </template>
                  <v-date-picker @input="modalFin = false" v-model="fechaFin"
                                 :min="fechaInicio" width="300" locale="es-ES" :first-day-of-week="1">
                  </v-date-picker>
                </v-menu>
              </v-col>
              <!-- Campo de texto para buscar empleados -->
              <v-col cols="6" md="4">
                <v-text-field :value="selectedIds.join(', ')"  :label="$t('lEmployees')"
                              readonly append-icon="mdi-magnify" @click="openDialogEmpleados()"
                              class="text-field-class" outlined>
                </v-text-field>
                <!-- Dialog de seleccion de empleado-->
                <empleado-selector
                    :dialogEmpleadoSelector.sync="dialogEmpleadoSelector" :empleadoSelected.sync="selectedEmpleados"
                    :singleSelection="false" @cancel="dialogEmpleadoSelector = false;"
                    @save="saveEmpleadoSelector" class="elevation-2"/>
              </v-col>
            </v-row>
            <!-- Boton de buscar-->
            <v-btn
                class="mb-3 mr-4" right  @click="searchHorasTotales" color="primary" >
              {{$t('bSearch')}}
            </v-btn>
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-btn class=" mb-3" right  @click="confirmExport" v-bind="attrs" v-on="on" color="primary" >
                  {{$t('bExport')}}
                </v-btn>
              </template>
              <span>{{$t('ttExcelExport')}}</span>
            </v-tooltip>
          </v-card-title>
          <!--          termina el encabezado con los calendarios y los botones-->
          <v-card-text>
            <v-row>
              <v-col cols="12" sm="7">
              <v-text-field v-model="search" v-if="employeesSelected"
                            :loading="loading" :loading-text="$t('lLoading')"
                            class="mr-6 text-field-class" append-icon="mdi-magnify"
                            :label="$t('lFilterCiaCode')" outlined>
              </v-text-field>
              </v-col>
            </v-row>
              <v-data-table v-if="employeesSelected" :headers=headersFinal :items=listaFinal :search="search" sort-by=key>
                <!-- footer de la tabla-->
                <template v-slot:[`footer.page-text`]="props">
                  {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
                </template>
              </v-data-table>
          </v-card-text>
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
  name: "DesgloseMensual",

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

      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,

      //Employees selected
      selectedEmpleados: [],

      // Ids of selected employees
      selectedIds: [],

      // Rules of validation
      rules: {
        val: validations
      },

      // Map for signing of employees
      empleadosFichajesMap: [],

      // Boolean to model the v-card
      employeesSelected: false,

      // String for search
      search: '',

      // Properties for the footer of the data table
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: '-1'}]
      },

      loading: false,
      loadingExcel: false,
    }
  },
  methods: {

    parseDate (date) {
      if (date==null || date ==='') return null

      return date.split('-').reverse().join('/')
    },
    /**
     * Mét0do que envia una petición al back para recoger los mét0dos de un empleado
     */
    searchHorasTotales(){
      if(this.$refs.form.validate()) {

        this.loading = true
        consultasHorasTotales.getAllHorasTotalesByIdList(this.selectedIds.toString(), this.fechaInicio, this.fechaFin, false)
            .then((response) => {
              this.empleadosFichajesMap = [];
              this.empleadosFichajesMap = response.data
              console.log('empleadosFichajesMap1: ' + this.empleadosFichajesMap)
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
        consultasHorasTotales.exportHorasTotalesEmpleados(this.selectedIds.toString(), this.fechaInicio, this.fechaFin, false)
            .then((response) => {
              this.loadingExcel = false
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', 'DesgloseMensual.xlsx');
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
  },

  computed: {
    pageTitle () {
      return this.$route.meta.title
    },

    // cambiar para que se visualicen todos los meses de la consulta
    headersFinal() {
      let header = []
      let p = {
        text: 'Código',
        value: 'idCiaEmpleado',
        width: '150',
        align: 'left',
      }
      header.push(p)
      let n = {
        text: 'Nombre completo',
        value: 'nombreCompleto',
        width: '220',
        align: 'left',
      }
      header.push(n)
      this.empleadosFichajesMap[0].tiempoMes.forEach(function (x) {
        let o = {
          text: x.key,
          value: x.key,
          width: '145',
          align: 'center',
        }
        header.push(o)
      })

      return header;
    },
    listaFinal() {
      let lista = []
      let i = 0;
      console.log('empleadosFichajesMap: ' + this.empleadosFichajesMap)

      this.empleadosFichajesMap.forEach(function (emp){
        console.log('emp: ' + emp.nombreCompleto)
        let ob = {
          idCiaEmpleado: emp.idCiaEmpleado,
          nombreCompleto: emp.nombreCompleto
        };

        emp.tiempoMes.forEach(function (x){
          let t;
          let h = Math.floor(x.value / 3600)
          let m = Math.floor(x.value % 3600 / 60)
          if(h===0 && m === 0){
            t = '--'
          } else {
            if(h<10)
              h = "0" + h;
            if(m<10)
              m = "0" + m;
            t = h + ':' + m
          }
          ob[x.key] = t;
        })
        lista.push(ob);
        i++;
      })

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