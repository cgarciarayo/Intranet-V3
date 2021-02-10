<template>
  <div>
<div>
  <div class="mt-5 pl-5" v-if=this.pageTitle>
    <h1>{{this.pageTitle}}</h1>
  </div>
  <v-form ref="form" lazy-validation v-model="validFechas">
  <v-card class="ma-5 card-consultas" tile elevation="4">
    <v-row>
  <!-- Poner fecha de inicio -->
      <v-col
      cols="6"
      md="2">
    <v-dialog
        ref="dialogMesInicio"
        v-model="modalInit"
        :return-value.sync="fechaInicio"
        persistent
        width="290px"
    >
      <template v-slot:activator="{ on, attrs }">
        <v-text-field
            v-model="fechaInicio"
            :rules="[rules.val.required, rules.val.notAfterCurrentDate, rules.val.notAfterOtherDate(fechaInicio + '-01', fechaFin + '-01')]"
            append-icon="mdi-calendar-month"
            :label="$t('lInitialMonth')"
            readonly
            v-bind="attrs"
            v-on="on"
        ></v-text-field>
      </template>
      <v-date-picker
          v-if="modalInit"
          v-model="fechaInicio"
          full-width
          type="month"
      >
        <v-spacer></v-spacer>
        <v-btn text color="primary" @click="modalInit = false">{{ $t('bCancel') }}</v-btn>
        <v-btn text color="primary" @click="$refs.dialogMesInicio.save(fechaInicio)">{{ $t('bSave') }}</v-btn>
      </v-date-picker>
    </v-dialog>
      </v-col>

      <!-- Fecha final -->
      <v-col
          cols="6"
          md="2">
        <v-dialog
            ref="dialogMesFin"
            v-model="modalFin"
            :return-value.sync="fechaFin"
            persistent
            width="290px"
        >
          <template v-slot:activator="{ on, attrs }">
            <v-text-field
                v-model="fechaFin"
                :rules="[rules.val.required]"
                append-icon="mdi-calendar-month-outline"
                :label="$t('lFinalMonth')"
                readonly
                v-bind="attrs"
                v-on="on"
            ></v-text-field>
          </template>
          <v-date-picker
              v-if="modalFin"
              v-model="fechaFin"
              full-width
              type="month"
          >
            <v-spacer></v-spacer>
            <v-btn text color="primary" @click="modalFin = false">{{ $t('bCancel') }}</v-btn>
            <v-btn text color="primary" @click="$refs.dialogMesFin.save(fechaFin)">{{ $t('bSave') }}</v-btn>
          </v-date-picker>
        </v-dialog>
      </v-col>

      <!-- Text-field to search an employee -->
      <v-col
        cols="12"
        md="4"
        >
        <v-text-field
            :value="selectedIds.join(', ')"
            :label="$t('tSelectEmployee')"
            type="text"
            :rules="[rules.val.required]"
            readonly
            append-icon="mdi-briefcase-search"
            @click="dialogEmpleadoSelector = true"
        >
        </v-text-field>
        <empleado-selector
            :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
            :empleadoSelected.sync="selectedEmpleados"
            :singleSelection="false"
            @cancel="dialogEmpleadoSelector = false;"
            @save="saveEmpleadoSelector"
            class="elevation-2"
        />
      </v-col>
      <v-spacer></v-spacer>
      <v-spacer></v-spacer>
      <!-- Botones de buscar y exportar-->
      <v-col
      cols="6"
      md="1">
          <v-btn
          @click="searchFichajes"
          color="primary"
          class="btns-fichajes"
          :disabled="selectedIds.length === 0 || !validFechas"
          >{{$t('bSearch')}}</v-btn>
      </v-col>
      <v-col
          cols="6"
          md="1">
        <v-tooltip top>
          <template v-slot:activator="{ on, attrs }">
        <v-btn
            :loading="loadingExcel"

            @click="exportFichajes"
            v-bind="attrs"
            v-on="on"
            color="success"
            class="btns-fichajes"
            :disabled="selectedIds.length === 0 || !validFechas"
        ><v-icon>mdi-microsoft-excel</v-icon></v-btn>
          </template>
          <span>{{$t('ttExcelExport')}}</span>
        </v-tooltip>
      </v-col>
    </v-row>
  </v-card>
  </v-form>
</div>

  <v-card v-model="employeesSelected" style="margin: 20px;">
    <!-- V-Tabs para mostrar las horas -->
    <v-tabs v-if="employeesSelected" v-model="tab">
      <v-tab
        v-for="emp in selectedEmpleados"
        :key="emp.idCiaEmpleado">
        {{emp.idCiaEmpleado}} - {{emp.nombre + ' ' + emp.primerApellido + ' ' + emp.segundoApellido}}
      </v-tab>
    </v-tabs>
    <v-tabs-items v-model="tab">
      <v-tab-item
      v-for="item in empleadosFichajesMap"
      :key="item.tab"
      >
        <v-card tile elevation="4">
          <v-card-title>
            <v-text-field
                v-model="search"
                class="mr-6"
                append-icon="mdi-magnify"
                :label="$t('lFilterHour')"
                single-line
                hide-details
            ></v-text-field>
          </v-card-title>

        <!-- Tabla que mostrara las horas-->
        <v-data-table
        :headers="headers"
        :items="item"
        :search="search"
        :footer-props="footerProps">

          <!-- Template of the date-->
          <template v-slot:[`item.horaFichaje`]="{ item }">
            <v-container>
              {{new Date(Date.parse(item.horaFichaje)).getDay() + '/' + (new Date(Date.parse(item.horaFichaje)).getMonth() + 1) + '/' + new Date(Date.parse(item.horaFichaje)).getFullYear() +
            ' - ' + new Date(Date.parse(item.horaFichaje)).getHours() + ':' + new Date(Date.parse(item.horaFichaje)).getMinutes()}}
            </v-container>
          </template>
          <!-- Template of the footer-->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
        </v-card>
      </v-tab-item>
    </v-tabs-items>
  </v-card>
  </div>
</template>

<script>
import validations from '@/mixins/validations'
import empleadoSelector from "@/components/EmpleadoSelector";
import {consultasFichajes} from '@/services/fichaje/consultasFichajes.service'
import {gestionarErrores} from "@/mixins/gestionAvisos";
export default {
  name: "ConsultasFichajes",
  components: {
    empleadoSelector
  },
  data(){
    return {
      // Validation variable
      validFechas: false,

      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      // Modals of time
      modalInit: false,
      modalFin: false,

      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,

      //Employees selected
      selectedEmpleados: null,

      // Ids of selected employees
      selectedIds: [],

      // Rules of validation
      rules:{
        val: validations
      },

      //Mapa que relaciona empleados on fichajes
      empleadosFichajesMap: null,

      // Boolean to model the v-card
      employeesSelected: false,

      // Objeto que modela las tabulaciones
      tab: null,

      //Headers of the data table
      headers: [
        {text: this.$t('lType'), value: 'acTipoFichaje.nombre', align: 'start'},
        {text: this.$t('lSigningDate'), value: 'horaFichaje', sortable: true},
        {text: this.$t('lOffice'), value: 'acTipoProcedencia.nombre'},
        {text: this.$t('lCard'), value: 'tarjeta'}
      ],

      // String for searching
      search: '',

      // Properties for the footer of the data table
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },

      // Model of the excel loading
      loadingExcel: false,
    }
  },
  methods: {
    searchFichajes(){
      if(this.$refs.form.validate()) {
        consultasFichajes.getAllFichajesByIdList(this.selectedIds, Date.parse(this.fechaInicio + '-01'), Date.parse(this.fechaFin + '-01'))
            .then((response) => {
              this.empleadosFichajesMap = response.data
              console.log(this.empleadosFichajesMap)
              this.employeesSelected = true
            })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      }
    },
    saveEmpleadoSelector(empleados){
      this.selectedIds = []
      this.selectedEmpleados = empleados
      for(let emp of empleados) {// Get all elements except the last
        this.selectedIds.push(emp.idCiaEmpleado)
      }
      console.log(this.selectedEmpleados)
      this.dialogEmpleadoSelector = false
      //debugger

    },

    exportFichajes(){
      if(this.$refs.form.validate()) {
        this.loadingExcel = true
        consultasFichajes.exportFichajesEmpleados(this.empleadosFichajesMap)
            .then((response) => {
              this.loadingExcel = false
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', 'FichajesPorEmpleado.xls');
              document.body.appendChild(link);
              link.click();
            }).catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          this.loadingExcel = false
        })
      }
    },

  },

  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
  }

}
</script>

<style scoped>
.btns-fichajes{
  margin-top: 16px;
}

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