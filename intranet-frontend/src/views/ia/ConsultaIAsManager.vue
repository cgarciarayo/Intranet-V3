<template>
  <div>
    <load-spinner 
            :dialogLoadSpinner="dialogLoadSpinner"
            :message="message"
            />
    
    <componente-cabecera
                  ref="componenteCabecera"
                  :pageTitle="this.pageTitle"
                  :flagInitialDate="true"
                  :flagFinalDate="true"
                  :flagSelectorEmployee="true"
                  :flagSelectorProject="true"
                  :flagUE="true"
                  :searchFunction="searchIAs"
                  :exportFunction="confirmExport"
                  />

    <v-card elevation="0" color="background3" class="rounded-xl ma-2 mt-5 card-consultas"
      v-for="(value, key, index) in this.empleadosImputaciones"
      :key="key"
    >
      <v-card-title>
        {{ key }} - {{ value[0].nombreProyecto }} - Cliente:
        {{ value[0].cliente }}
      </v-card-title>
      <v-card-subtitle v-if="dateSelected">
        <!-- Leyendas de tipos de estado de imputaciones -->
        <v-row>
          <v-col class="text-center">
            {{ $t("lPending") }}
            <span
              style="background-color:#cfd8dc; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col class="text-center">
            {{ $t("lCompletada") }}
            <span
              style="background-color:#0d47a1; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col class="text-center">
            {{ $t("lValidated") }}
            <span
              style="background-color:#69f0ae;  padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col class="text-center">
            {{ $t("lRejected") }}
            <span
              style="background-color:#ffcdd2; padding-left:19px; margin-left:5px"
            ></span>
          </v-col>
          <v-col class="text-center">
            {{ $t("lModificada") }}
            <span
              style="background-color:#ffee58; padding-left:19px; margin-left:5px"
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
        >
          <template v-slot:body="{ items }">
            <tr v-for="item in items" :key="item.index">
              <td
                v-for="header in headersFinal"
                class="text-center headcol"
                :key="header.index"
              >
                <div v-if="header.value === 'idProyecto'">
                  {{ item.idProyecto }}
                </div>
                <div v-else-if="header.value === 'empleados'">
                  {{ item.empleados.nombre }}
                  {{ item.empleados.primerApellido }}
                  {{ item.empleados.segundoApellido }}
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
                <div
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
                <div v-else>
                  0
                </div>
              </td>
            </tr>
            <tr class="text-center header totalcol">
              <td colspan="4">
                {{ $t("lTotalTime") }}
              </td>
              <td
                v-for="(header, i) in headersFinal.slice(
                  4,
                  headersFinal.length
                )"
                :key="i"
                class="Diferencia"
              >
                <div v-if="header.value === 'total'">
                  {{ total[index]["total"] }}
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
            <!-- Para horas calculadas-->
          </template>
        </v-data-table>
      </v-card-text>
    </v-card>
  </div>
</template>
<script>

import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { gestionarErrores, gestionarAvisos, mostrarSolicitudConfirmarOperacion } from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'

export default {
  name: "consultaManager",
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
    LoadSpinner,
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",

      total: [],

      // Variables para el selector de empleados
      selectedIdsEmployees: [],
      empleadosIdsYNombres: [],
      // Variables para el selector de proyecto
      selectedProjectsIds: [],
      // Variables para el selector de Unidad de Ejecución
      unidadesEjecucionSelectedIds: [],
      // Array que guarda la información con los empleados y sus imputaciones
      empleadosImputaciones: [],
      // Array con los colores de los estados de imputaciones
      estadoImputaciones: [
        "white",
        "blue-grey lighten-4",
        "blue darken-4",
        "green accent-2",
        "red lighten-4",
        "yellow lighten-1",
        "white",
      ],

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      dateSelected: false,

      // Reglas de validación
      rules: {
        val: validations,
      },
      
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',

    };
  },
  methods: {

    searchIAs() {

        this.dialogLoadSpinner = true
        this.message = this.$t("lPerformingSearch");
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.selectedIdsEmployees = this.$refs.componenteCabecera.selectedIdsEmployees
        this.fechaInicio =this.$refs.componenteCabecera.filterInitialDate
        this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
        this.selectedProjectsIds = this.$refs.componenteCabecera.selectedProyectoId
        this.executionUnitSelectedIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds

        imputacionesActividadService.getActivityAllocationRequestQueryManager(
            this.selectedIdsEmployees.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.selectedProjectsIds.toString(),
            this.unidadesEjecucionSelectedIds.toString()
          )
          .then((response) => {
            this.empleadosImputaciones = response.data

            if (Object.values(this.empleadosImputaciones).length === 0) {
             this.dialogLoadSpinner = false
             gestionarAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoIAs"))

            } else {
              this.dialogLoadSpinner = false
              this.dateSelected = true
              this.horasTotales()
            }
            this.dialogLoadSpinner = false
          });
      
    },

    horasTotales() {
      let pro = {};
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
      if (this.selectedIdsEmployees.length === 0) {
        
        mostrarSolicitudConfirmarOperacion("question", this.$t("tExportIAs"), this.$t("lExportIAs"), this.$t("bCancel").toUpperCase(), this.$t("bExport").toUpperCase())
        .then((result) => {

          if (result.isConfirmed) this.exportConsulta()
          
        });
      } else {
        this.exportConsulta();
      }
    },

    exportConsulta() {
      
        this.dialogLoadSpinner = true;
        this.message = this.$t("lProcessingExcel")

        imputacionesActividadService.exportIAsConsultaManager(
            this.selectedIdsEmployees.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.selectedProjectsIds.toString(),
            this.unidadesEjecucionSelectedIds.toString()
          )
          .then((response) => {
            this.dialogLoadSpinner = false
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download", "IAsConsultaManager" + this.fechaInicio +" "+this.fechaFin +".xlsx")
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            gestionarErrores(error,"error", this.$t("tErrorAlert"), this.$t( "e" + error.response.headers["x-intranetbaseapp-errorkey"]))
            console.log(error)
            
          })
      
    },
  },

  
  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    headersFinal() {
      let header = [];
      let p = {
        text: "Cód. Proy.",
        value: "idProyecto",
        width: "100",
        align: "center",
      };
      header.push(p);
      let q = {
        text: "Empleado",
        value: "empleados",
        width: "220",
        align: "center",
      };
      header.push(q);
      let r = {
        text: "Unidad de Ejecución",
        value: "unidadEjecucion",
        width: "220",
        align: "center",
      };
      header.push(r);
      let a = {
        text: "Actividad",
        value: "actividad",
        width: "220",
        align: "center",
      };
      header.push(a);
      let s = {
        text: "Total",
        value: "total",
        width: "80",
        align: "center",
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
