<template>
  <div>
    
    <componente-cabecera
                  ref="componenteCabecera"
                  :pageTitle="this.pageTitle"
                  :viewIAsEmpleado="true"
                  :flagInitialDate="true"
                  :flagFinalDate="true"
                  :flagSelectorEmployee="true"
                  :flagSelectorProject="true"
                  :flagUE="true"
                  :searchFunction="searchIAs"
                  :exportFunction="confirmExport"
                  />
      
    <v-card
      class="ma-5 card-consultas class-tables"
      style="padding-bottom: 12px !important;"
      tile
      elevation="4"
      v-for="(value, key, index) in this.empleadosImputaciones"
      :key="value.index"
    >
      <v-card-title>
        {{ key }} - {{ value[0].nombreProyecto }} - Cliente:
        {{ value[0].cliente }}
      </v-card-title>
      <v-card-subtitle>
        <!-- Leyendas de tipos de estado de imputaciones -->
        <v-row>
          <v-col align="end">
            {{ $t("lDifferentCalculatedHours") }}
            <span
              style="background-color:#C44437; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lModificada") }}
            <span
              style="background-color:#AED6F1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lCompletada") }}
            <span
              style="background-color:#2874A6; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lRejected") }}
            <span
              style="background-color:#F5B7B1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lValidated") }}
            <span
              style="background-color:#7DCEA0;  padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
        </v-row>
      </v-card-subtitle>

        <v-data-table
          v-if="dateSelected"
          :headers="headersFinal"
          :disable-sort="false"
          :items="value"
           class="fluid-table"
          :class="{fluid_table_dark: isDark, fluid_table_light: !isDark, scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark}"
        >
          <template v-slot:body="{ items }">
            <tr v-for="item in items" :key="item.index">
              <td
                v-for="header in headersFinal"
                class=" headcol centrar_texto pt-3 pb-3"
                :key="header.index"
              >
                <div v-if="header.value === 'idCiaEmpleado'" class="pl-4">
                  {{ item.empleados.idCiaEmpleado }}
                </div>
                <div v-else-if="header.value === 'empleados'" class="pl-4">
                  {{
                    item.empleados.nombre +
                      " " +
                      item.empleados.primerApellido +
                      " " +
                      item.empleados.segundoApellido
                  }}
                </div>
                <div v-else-if="header.value === 'unidadEjecucion'" class="pl-4">
                  {{ item.unidadEjecucion }}
                </div>
                <div v-else-if="header.value === 'actividad'" class="pl-4">
                  {{ item.empleados.actividad }}
                </div>
                <div v-else-if="header.value === 'total'" class="pl-4">
                  {{ item.empleados.horasTotales }}
                </div>
                <div style="text-align: center"
                  v-else-if="
                    item.empleados.fechaImputacion.includes(header.value)
                  "
                  :class="
                    estadoImputaciones[
                      item.empleados.horasImputadas[
                        item.empleados.fechaImputacion.indexOf(header.value)
                      ].value
                    ]
                  "
                >
                  {{
                    item.empleados.horasImputadas[
                      item.empleados.fechaImputacion.indexOf(header.value)
                    ].key
                  }}
                </div>
                <div style="text-align: center" v-else>
                  0
                </div>
              </td>
            </tr>
            <tr class="text-center header totalcol">
              <td colspan="4">
                <b class="pl-4">{{ $t("lTotalHoursCalculated") }}</b>
              </td>
              <td
                v-for="(header, i) in headersFinal.slice(
                  4,
                  headersFinal.length
                )"
                :key="i"
                class="Diferencia pt-3 pb-3"
              >
                <div v-if="header.value === 'total'" class="pl-4 pt-3 pb-3">
                  {{ total[index]["total"] }}
                </div>
                <div style="text-align: center"
                  v-else-if="Object.keys(total[index]).includes(header.value)"
                >
                  {{ total[index][header.value] }}
                </div>
                <div style="text-align: center" v-else>
                  0
                </div>
              </td>
            </tr>
          </template>
        </v-data-table>

    </v-card>

    <v-card
        class="ma-5 class-tables-responsive"
        tile
        elevation="4"
        v-for="(value, key) in this.empleadosImputaciones"
        :key="value.index">

      <v-card-title>
        {{ key }} - {{ value[0].nombreProyecto }} - Cliente:
        {{ value[0].cliente }}
      </v-card-title>
      <v-card-subtitle>
        <!-- Leyendas de tipos de estado de imputaciones -->
        <v-row>
          <v-col align="end">
            {{ $t("lDifferentCalculatedHours") }}
            <span
                style="background-color:#C44437; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lModificada") }}
            <span
                style="background-color:#AED6F1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lCompletada") }}
            <span
                style="background-color:#2874A6; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lRejected") }}
            <span
                style="background-color:#F5B7B1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col align="end">
            {{ $t("lValidated") }}
            <span
                style="background-color:#7DCEA0;  padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
        </v-row>
      </v-card-subtitle>


    <v-container fluid>
      <v-data-table
          v-if="dateSelected"
          :headers="headers"
          :disable-sort="false"
          :items="itemsTable"
          :expanded="expanded"
          item-key="empleados"
          show-expand
          class="elevation-1"
          @click:row="clicked"
          mobile-breakpoint="830"
          @item-expanded="onExpand"
      >

        <template v-slot:expanded-item="{headers, item}" >

          <td :colspan="headers.length" style="max-width: 25px" class="pl-n6 pr-n6" >

            <v-simple-table class="mt-3 mb-3 class-table__inside" :class="{scrollBarHorizontal2_dark: isDark, scrollBarHorizontal2_light: !isDark}" >
              <v-data-table-header
                  class="header-size"
                  :class="{headerDark: isDark ,headerLight: !isDark}"
              :headers="headersFinal.slice(5)">
              </v-data-table-header>

              <td v-for="(i) in Object.values(item).slice(5)" :key="i.index" class="class-tables__cell"
                  :class="[estadoImputaciones[i.state], isDark? {row_dark} : {row_light}]">{{i.horas}}</td>
            </v-simple-table>

          </td>

        </template>

      </v-data-table>
<!--       <ComponenteTablaResponsivaConsultaIAs :headers="headersFinal.slice(5)" :itemsTable="itemsTable"></ComponenteTablaResponsivaConsultaIAs> -->
    </v-container>
    </v-card>
<!--     <ComponenteTablaConsultaIAs :headers="headersFinal" :itemsTable="item"></ComponenteTablaConsultaIAs> -->
  </div>
</template>
<script>

import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { unidadesEjecucionService } from "../../services/mantenimiento/unidadEjecucion.service";
import { gestionarErrores, mostrarSolicitudConfirmarOperacion, gestionarAvisos } from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';

export default {
  name: "ConsultaRC",
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
/*     ComponenteTablaConsultaIAs, */
/*     ComponenteTablaResponsivaConsultaIAs, */
  },
  data() {
    return {

      headers: [
        {
          text: 'Código',
          align: 'left',
          sortable: false,
          value: 'idProyecto',
        },
        { text: 'Empleado', value: 'empleados' , sortable: false},
        { text: 'Unidad de ejecución', value: 'unidadEjecucion', sortable: false },
        { text: 'Actividad', value: 'actividad', sortable: false },
        { text: 'Total', value: 'total',sortable: false },
        { text: '', value: 'data-table-expand', sortable: false, filterable: false }
      ],

      itemsTable: [],
      expanded: [],
      dataImputaciones:[],
      dataImputacionesAuxiliar:[],
      selected: false,

      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",

      total: {},
      // Variables para el selector de empleados
      selectedIdsEmployees: [],
      empleadosIdsYNombres: [],
      // Variables para el selector de proyecto
      selectedProjectsIds: [],
      projectsList: [],
      projectDisabled: false,

      // Variables para el selector de Unidad de Ejecución
      executionUnitSelectedIds: [],

      estadoImputaciones: [
        "background2",
        "blue-grey lighten-4",
        "blue darken-4",
        "green accent-2",
        "red lighten-4",
        "yellow lighten-1",
        "white",
      ],

      // Array que guarda la información con los empleados y sus imputaciones
      empleadosImputaciones: [],

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      dateSelected: false,

      // Reglas de validación
      rules: {
        val: validations,
      },

      // Modal para la carga de datos
      loading: false,

    };
  },
  methods: {
 
    searchIAs() {
      
        this.loading = true;
        this.message = this.$t("lPerformingSearch");
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.selectedIdsEmployees = this.$refs.componenteCabecera.selectedIdsEmployees
        this.fechaInicio =this.$refs.componenteCabecera.filterInitialDate
        this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
        this.selectedProjectsIds = this.$refs.componenteCabecera.selectedProyectoId
        this.executionUnitSelectedIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds

        imputacionesActividadService.getActivityAllocationRequestQueryRC( this.selectedIdsEmployees.toString(), this.fechaInicio, this.fechaFin, this.selectedProjectsIds.toString(), this.executionUnitSelectedIds.toString() )
          .then((response) => {
            this.empleadosImputaciones = []
            this.createObject(response.data)
            this.empleadosImputaciones = response.data

            if (Object.values(this.empleadosImputaciones).length === 0) {
              gestionarAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoIAs"));
            } else {
              this.dateSelected = true;
              this.horasTotales();
            }
            this.loading = false;
          });
      
    },

    horasTotales() {
      let pro = {};
      let header = this.headersFinal;
      header = header.slice(5, header.length);
      Object.values(this.empleadosImputaciones).forEach(function(emp, index) {
        if (emp.length !== 0) {
          let suma = [];
          emp.forEach(function(imp) {
            imp.empleados.fechaImputacion.forEach(function(fecha, indexFecha) {
              suma[fecha] = isNaN(suma[fecha])
                ? imp.empleados.horasImputadas[indexFecha].key
                : suma[fecha] + imp.empleados.horasImputadas[indexFecha].key;
            });
            suma["total"] = isNaN(suma["total"])
              ? imp.empleados.horasTotales
              : suma["total"] + imp.empleados.horasTotales;
          });
          pro[index] = suma;
        }
      });
      this.total = pro;

    },

    confirmExport() {
      
        mostrarSolicitudConfirmarOperacion(
          "question",
          this.$t("tExportIAs"),
          this.$t("lExportIAs"),
          this.$t("bCancel").toUpperCase(),
          this.$t("bExport").toUpperCase()
        ).then((result) => {
          if (result.isConfirmed) {
            this.exportConsulta();
          }
        });
      
    },

    exportConsulta() {
      
        this.dialogLoadSpinner = true;
        this.message = this.$t("lProcessingExcel");

        imputacionesActividadService.exportIAsConsultaRC(
            this.selectedIdsEmployees.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.selectedProjectsIds.toString(),
            this.executionUnitSelectedIds.toString()
          )
          .then((response) => {
            this.dialogLoadSpinner = false;
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement("a");
            link.href = url;
            link.setAttribute("download", "IAsConsultaRC" + this.fechaInicio +" "+ this.fechaFin +".xlsx"
            );
            document.body.appendChild(link);
            link.click();
          })
          .catch((error) => {
            gestionarErrores( error,"error", this.$t("tErrorAlert"), this.$t( "e" + error.response.headers["x-intranetbaseapp-errorkey"] ))
            this.dialogLoadSpinner = false;
          });
      
    },
    createObject(data){

      let array = Object.values(data)


      for(let i = 0; i < Object.keys(array).length; i++){
        for(let j =0; j< array[i].length; j++){

          const imputaciones=[]
          const imputacionesAuxiliar=[]

        let object = {
          idProyecto: array[i][j].idProyecto,
          empleados: array[i][j].empleados.nombre + " " +
              array[i][j].empleados.primerApellido + " " +
              array[i][j].empleados.segundoApellido,
          unidadEjecucion: array[i][j].unidadEjecucion,
          actividad: array[i][j].empleados.actividad,
          total: array[i][j].empleados.horasTotales,
        }

        let headerFechas = this.headersFinal.slice(5)


        headerFechas.forEach( function (fecha){

          //fecha.value = "day"+ headerFechas.indexOf(fecha).toString()

          if(array[i][j].empleados.fechaImputacion.includes(fecha.value)){

            const index = array[i][j].empleados.fechaImputacion.indexOf(fecha.value)

            const hora = array[i][j].empleados.horasImputadas[index].key
            const estado = array[i][j].empleados.horasImputadas[index].value
            const day = fecha.value

            const imputacion = {[day]: hora}
            const imputacionAuxiliar = {[day]: {horas: hora, state: estado}}

            object[[day]] = {horas: hora, state: estado}

            console.log(imputacionAuxiliar)
            imputacionesAuxiliar.push(imputacionAuxiliar)
            imputaciones.push(imputacion)

          }else{

            const day = fecha.value

            const imputacion = {[day]: 0}

            const imputacionAuxiliar = {[day]: {horas: 0, state: 0}}
            imputacionesAuxiliar.push(imputacionAuxiliar)
            object[[day]] = {horas: 0, state: 0}
            imputaciones.push(imputacion)

          }


        })
          this.dataImputaciones.push(imputaciones)
        this.itemsTable.push(object)
          this.dataImputacionesAuxiliar.push(imputacionesAuxiliar)
        }
      }

    },

    onExpand({ item, value }) {
      console.log(item, value);
    },
    clicked (value) {
      this.expanded.push(value)
    },
  },

  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },

    headersFinal() {

      let header = [];
      let p = {
        text: this.$t("lCode"),
        value: "idCiaEmpleado",
        width: "100",
        align: "left",
        class: [this.$vuetify.theme.dark ? 'background3' : 'white', "pt-3"]
      };
      header.push(p);
      let q = {
        text: this.$t("lEmployee"),
        value: "empleados",
        width: "220",
        align: "left",
        class: [this.$vuetify.theme.dark ? 'background3' : 'white', "pt-3"]
      };
      header.push(q);
      let r = {
        text: this.$t("lEU"),
        value: "unidadEjecucion",
        width: "220",
        align: "left",
        class: [this.$vuetify.theme.dark ? 'background3' : 'white', "pt-3"]
      };
      header.push(r);
      let a = {
        text: this.$t("lActivity"),
        value: "actividad",
        width: "220",
        align: "left",
        class: [this.$vuetify.theme.dark ? 'background3' : 'white', "pt-3"]
      };
      header.push(a);
      let s = {
        text: this.$t("hTotal"),
        value: "total",
        width: "80",
        class: [this.$vuetify.theme.dark ? 'background3' : 'white', "pt-3"],
      };
      header.push(s);
      // tengo que recorrer desde fecha inicio hasta fecha fin poniendo 1 y 0
      let inicio = new Date(this.fechaInicio);
      let fin = new Date(this.fechaFin);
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
          value: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          width: "100",
          align: "center",
        };
        inicio.setDate(inicio.getDate() + 1);
        header.push(o);
      }

      return header;
    },
  },


};
</script>
<style scoped>


.fluid-table table  thead tr th:nth-of-type(1) {
  background-color: white !important;
  position: sticky !important;
  left: 0;
}
.fluid-table table thead tr th:nth-of-type(2) {
  position: sticky !important;
  left: 100px;
}
.fluid-table table thead tr th:nth-of-type(3) {
  position: sticky !important;
  left: 320px;
}
.fluid-table table thead tr th:nth-of-type(4) {
  position: sticky !important;
  left: 540px;
}
.fluid-table table thead tr th:nth-of-type(5) {
  position: sticky !important;
  background-color: white !important;
  left: 760px;
}


.centrar_texto td.headcol{
  text-align: center !important;
}


.fluid_table_dark td.headcol:nth-of-type(1) {

  background-color: #204051;
  position: sticky;
  left: 0;
}

.fluid_table_dark td.headcol:nth-of-type(2) {
  background-color: #204051;
  position: sticky;
  left: 100px;
}

.fluid_table_dark td.headcol:nth-of-type(3) {
  background-color: #204051;
  position: sticky;
  left: 320px;

}

.fluid_table_dark td.headcol:nth-of-type(4) {
  background-color: #204051;
  position: sticky;
  left: 540px;
}

.fluid_table_dark td.headcol:nth-of-type(5) {
  background-color: #204051;
  position: sticky;
  left: 760px;
}

.fluid_table_dark tr:nth-of-type(odd) td {
  background-color: rgba(0, 0, 0, .03) ;
}
.fluid_table_light tr:nth-of-type(odd) td{
  background-color: rgba(0, 0, 0, .03) ;
}

.fluid_table_dark tr.totalcol td:nth-of-type(1) {
  background-color: #204051;
  position: sticky;
  left: 0px;
}

.fluid_table_dark tr.totalcol td:nth-of-type(2) {
  background-color: #204051;
  position: sticky;
  left: 760px;
}




.fluid_table_light td.headcol:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0;
}
.fluid_table_light td.headcol:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 100px;
}
.fluid_table_light td.headcol:nth-of-type(3) {
  background-color: white;
  position: sticky;
  left: 320px;
}
.fluid_table_light td.headcol:nth-of-type(4) {
  background-color: white;
  position: sticky;
  left: 540px;
}
.fluid_table_light td.headcol:nth-of-type(5) {
  background-color: white;
  position: sticky;
  left: 760px;
}
.fluid_table_light tr.totalcol td:nth-of-type(1) {
  background-color: white;
  position: sticky;
  left: 0px;
}
.fluid_table_light tr.totalcol td:nth-of-type(2) {
  background-color: white;
  position: sticky;
  left: 760px;
}





.set-scrollbar .v-data-table__wrapper{
  overflow-x: auto !important;
}


</style>
