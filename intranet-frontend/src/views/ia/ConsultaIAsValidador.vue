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
      class="ma-5 card-consultas"
      tile
      elevation="4"
      v-for="(value, key, index) in this.empleadosImputaciones"
      :key="value.index"
    >
      <v-card-title>
        {{ key }} - {{ value[0].nombreProyecto }} - {{ $t('lClient') }}:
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
      <v-card-text>
        <v-data-table
          v-if="dateSelected"
          :headers="headersFinal"
          :items="value"
          class="fluid-table"
          :footer-props="footerProps"
          :hide-default-footer="(value.length < 10 ? true : false)"
        >
          <template v-slot:body="{ items }">
            <tr v-for="item in items" :key="item.index">
              <td
                v-for="header in headersFinal"
                class="text-center headcol"
                :key="header.index"
              >
                <div v-if="header.value === 'idProyecto'">
                  {{ item.empleados.idCiaEmpleado }}
                </div>
                <div v-else-if="header.value === 'empleados'">
                  {{ item.empleados.nombre +" "+item.empleados.primerApellido+" "+item.empleados.segundoApellido }}
                </div>
                <div v-else-if="header.value === 'unidadEjecucion'">
                  {{ item.unidadEjecucion }}
                </div>
                <div v-else-if="header.value === 'actividad'">
                  {{ item.empleados.actividad }}
                </div>
                <div v-else-if="header.value === 'total'">
                  {{ item.empleados.horasTotales }}
                </div>
                <div v-else-if="item.empleados.fechaImputacion.includes(header.value)"
                  :class="estadoImputaciones[item.empleados.horasImputadas[item.empleados.fechaImputacion.indexOf(header.value)].value]"
                >
                  {{ item.empleados.horasImputadas[item.empleados.fechaImputacion.indexOf(header.value)].key }}
                </div>
                <div v-else>
                  0
                </div>
              </td>
            </tr>
            <tr class="text-center header totalcol">
              <td colspan="4">
                <h3>{{ $t("lTotalHoursCalculated") }}</h3>
              </td>
              <td v-for="(header, i) in headersFinal.slice(4, headersFinal.length)"
                :key="i"
                class="Diferencia"
              >
                <div v-if="header.value === 'total'">
                  {{ total[index]["total"].toFixed(2) }}
                </div>
                <div
                  v-else-if="Object.keys(total[index]).includes(header.value)"
                >
                  {{ total[index][header.value] }}
                </div>
                <div v-else>
                  0
                </div>
              </td>
            </tr>
          </template>
        </v-data-table>
      </v-card-text>
    </v-card>
  </div>
</template>
<script>

import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { unidadesEjecucionService } from "../../services/mantenimiento/unidadEjecucion.service";
import { gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion } from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';

export default {
  name: "consultaValidador",
  mixins:[dateFormatting],
  components: {
    ComponenteCabecera,
  },
  data() {
    return {
      //fecha de hoy para limitar date-pikcers
      nowDate: new Date().toISOString().slice(0, 10),
      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",
      //footer
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [5,10,20,{ text: this.$t("lAll"), value: "-1" },],
        "page-text": "{0}-{1} " + this.$t("lFooterOf") + " {2}",
      },

      total: {},

      // Variables para el selector de empleados
      selectedIdsEmployees: [],
      empleadosIdsYNombres: [],
      // Variables para el selector de proyecto
      selectedProjectsIds: [],
      // Variables para el selector de Unidad de Ejecución
      executionUnitSelectedIds: [],

      estadoImputaciones: [
        "white",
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
      required: [v => !!v || $t('lRequired')],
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
        this.message = this.$t('lPerformingSearch')
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.selectedIdsEmployees = this.$refs.componenteCabecera.selectedIdsEmployees
        this.fechaInicio =this.$refs.componenteCabecera.filterInitialDate
        this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
        this.selectedProjectsIds = this.$refs.componenteCabecera.selectedProyectoId
        this.executionUnitSelectedIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds

        imputacionesActividadService.getActivityAllocationRequestQueryValidador( this.selectedIdsEmployees.toString(), this.fechaInicio, this.fechaFin, this.selectedProjectsIds.toString(), this.executionUnitSelectedIds.toString()
          )
          .then((response) => {
            this.empleadosImputaciones = [];
            this.empleadosImputaciones = response.data;

            if (Object.values(this.empleadosImputaciones).length === 0) {
              gestionarAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoIAs"))
            } else {
              this.dateSelected = true
              this.horasTotales()
            }
            this.loading = false
          })
      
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
      console.log(pro);
      console.log(this.total);
    },

    exportConsulta(){
      this.loading = true
        this.message = this.$t("lSearching");
        
        imputacionesActividadService.exportIAsConsultaValidador(this.selectedIdsEmployees, this.fechaInicio, this.fechaFin, this.selectedProjectsIds, this.executionUnitSelectedIds)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", "IAsConsultaValidador" + this.fechaInicio +"-" +this.fechaFin +".xlsx")
            document.body.appendChild(link)
            link.click()
          })
          .catch((error) => {
            console.log(error)
          })
    },

    confirmExport() {

        mostrarSolicitudConfirmarOperacion("question",this.$t("tExportIAs"),this.$t("lExportIAs"),this.$t("bCancel").toUpperCase(),this.$t("bExport").toUpperCase()).
        then((result) => {

          if (result.isConfirmed) {
            this.exportConsulta();
          }
        })
      
    },
  },

  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },

    headersFinal() {
      let header = []

      let p = { text: this.$t("lCode"), value: "idProyecto", width: "100", align: "left", sortable: false }
      header.push(p)

      let q = { text: this.$t("lEmployee"), value: "empleados", width: "220", align: "left", sortable: false }
      header.push(q)

      let r = { text: this.$t("lEU"), value: "unidadEjecucion", width: "220", align: "left", sortable: false }
      header.push(r)

      let a = { text: this.$t("lActivity"), value: "actividad", width: "220", align: "left", sortable: false }
      header.push(a)

      let s = { text: this.$t("hTotal"), value: "total", width: "80", align: "center", sortable: false }
      header.push(s);
      // tengo que recorrer desde fecha inicio hasta fecha fin poniendo 1 y 0
      let inicio = new Date(this.fechaInicio)
      let fin = new Date(this.fechaFin)

      while (fin.getTime() >= inicio.getTime()) {
        let currentMonth = inicio.getMonth() + 1

        if (currentMonth < 10)  currentMonth = "0" + currentMonth
        
        let currenDate = inicio.getDate();
        if (currenDate < 10) currenDate = "0" + currenDate
        
        let o = {
          text: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          value: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          width: "100",
          align: "center",
          sortable: false,
        }
        inicio.setDate(inicio.getDate() + 1);
        header.push(o);
      }

      return header;
    },
  },

};
</script>
<style scoped>
.fluid-table table thead tr th:nth-of-type(1) {
  position: sticky;
  left: 0;
}

.fluid-table table thead tr th:nth-of-type(2) {

  position: sticky;
  left: 100px;
}

.fluid-table table thead tr th:nth-of-type(3) {

  position: sticky;
  left: 320px;
}

.fluid-table table thead tr th:nth-of-type(4) {

  position: sticky;
  left: 540px;
}

.fluid-table table thead tr th:nth-of-type(5) {

  position: sticky;
  left: 760px;
}

td.headcol:nth-of-type(1) {

  position: sticky;
  left: 0;
}

td.headcol:nth-of-type(2) {

  position: sticky;
  left: 100px;
}

td.headcol:nth-of-type(3) {

  position: sticky;
  left: 320px;
}

td.headcol:nth-of-type(4) {

  position: sticky;
  left: 540px;
}

td.headcol:nth-of-type(5) {

  position: sticky;
  left: 760px;
}

tr.totalcol td:nth-of-type(1) {

  position: sticky;
  left: 0px;
}

tr.totalcol td:nth-of-type(2) {

  position: sticky;
  left: 760px;
}
</style>
