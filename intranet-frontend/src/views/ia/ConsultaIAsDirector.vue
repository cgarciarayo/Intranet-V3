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
                  :flagManagers="true"
                  :flagRT="true"
                  :flagSelectorEmployee="true"
                  :flagUE="true"
                  :searchFunction="searchIAs"
                  :exportFunction="confirmExport"
                  />

          <v-card elevation="0" color="background3" class="rounded-xl ma-2 mt-5 card-consultas"
                  v-for="(value, key, index) in this.empleadosImputaciones" :key="key">
            <v-card-title>
              {{ key }} - {{ value[0].nombreProyecto }} - Cliente: {{ value[0].cliente }}
            </v-card-title>
            <v-card-subtitle>
              <!-- Leyendas de tipos de estado de imputaciones -->
              <v-row>
                <v-col class="text-center">{{ $t("lPending") }}<span style="background-color:#cfd8dc; padding-left:19px; margin-left:5px"></span>
                </v-col>
                <v-col class="text-center">{{ $t("lCompletada") }}<span style="background-color:#0d47a1; padding-left:19px; margin-left:5px"></span>
                </v-col>
                <v-col class="text-center">{{ $t("lValidated") }}<span style="background-color:#69f0ae;  padding-left:19px; margin-left:5px"></span>
                </v-col>
                <v-col class="text-center">{{ $t("lRejected") }}<span style="background-color:#ffcdd2; padding-left:19px; margin-left:5px"></span>
                </v-col><v-col class="text-center">{{ $t("lModificada") }}<span style="background-color:#ffee58; padding-left:19px; margin-left:5px"></span></v-col>
              </v-row>
            </v-card-subtitle>
            <v-card-text>
              <v-data-table id="table" v-if="employeesSelected"
                                       :headers="headersFinal" 
                                       :items="value" class="fluid-table" 
                                       :footer-props="footerProps"
                                       >

                <template v-slot:body="{ items }">
                  <tr v-for="item in items" :key="item.index">
                    <td v-for="header in headersFinal" class="text-center headcol" :key="header.index">
                      <div v-if="header.value === 'idCiaEmpleado'">{{ item.empleados.idCiaEmpleado }}</div>
                      <div v-else-if="header.value === 'empleados'">
                        {{item.empleados.nombre + " " + item.empleados.primerApellido + " " + item.empleados.segundoApellido }}
                      </div>
                      <div v-else-if="header.value === 'unidadEjecucion'">{{ item.unidadEjecucion }}</div>
                      <div v-else-if="header.value === 'actividad'">{{ item.empleados.actividad }}</div>
                      <div v-else-if="header.value === 'total'">{{ item.empleados.horasTotales }}</div>
                      <div v-else-if=" item.empleados.fechaImputacion.includes(header.value)"
                          :class="estadoImputaciones[item.empleados.horasImputadas[item.empleados.fechaImputacion.indexOf(header.value)].value]">
                        {{item.empleados.horasImputadas[item.empleados.fechaImputacion.indexOf(header.value)].key }}
                      </div>
                      <div v-else>0</div>
                    </td>
                  </tr>
                  <tr class="text-center header totalcol">
                    <td colspan="4"><b>{{ $t("lTotalTime") }}</b></td>
                    <td v-for="(header, i) in headersFinal.slice(4,headersFinal.length)"
                        :key="i" class="Diferencia">
                      <div v-if="header.value === 'total'">{{ total[index]["total"] }}</div>
                      <div v-else-if="Object.keys(total[index]).includes(header.value)">
                        {{ total[index][header.value] }}
                      </div>
                      <div v-else>0</div>
                    </td>
                  </tr>
                </template>
                <!-- Personalización de footer de tabla para locale -->
                <template v-slot:[`footer.page-text`]="props">
                  {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
                </template>
              </v-data-table>
            </v-card-text>
          </v-card>
    
  </div>
</template>

<script>

import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion } from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'

export default {
  name: "ConsultaAdmin",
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

      total: {},
      // Variables para el selector de empleados
      selectedEmpleadosIds: [],
      empleadosIdsYNombres: [],
      // Variables para el selector de Manager
      managerSelectedIds: [],
      managersIdsYNombres: [],
      // Variables para el selector de Responsable Técnico
      rTSelectedIds: [],
      rTsIdsYNombres: [],

      // Variables para el selector de Unidad de Ejecución
      unidadesEjecucionSelected: [],
      unidadesEjecucionSelectedIds: [],

      estadoImputaciones: [
        "white",
        "blue-grey lighten-4",
        "blue darken-4",
        "green accent-2",
        "red lighten-4",
        "yellow lighten-1",
        "white",
      ],

      // Array de imputaciones
      empleadosImputaciones: [],

      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,

      // Reglas de validación
      rules: {
        val: validations,
      },

      // Propiedades para el pie de tabla
      footerProps: { "items-per-page-text": this.$t("lRowsPerPage"), "items-per-page-options": [ 5, 10, 20, { text: this.$t("lAll"), value: "-1" } ] },

      // Modal para la carga de datos
      loading: false,
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
    };
  },
  methods: {

    searchIAs() {
        //activamos el LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t('lPerformingSearch')
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.selectedIdsEmployees = this.$refs.componenteCabecera.selectedIdsEmployees
        this.fechaInicio =this.$refs.componenteCabecera.filterInitialDate
        this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
        this.managerSelectedIds = this.$refs.componenteCabecera.managerSelectedIds
        this.rTSelectedIds = this.$refs.componenteCabecera.rtsSelectedIds
        this.unidadesEjecucionSelectedIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds

        imputacionesActividadService.getActivityAllocationRequestQueryAdmin(
            this.selectedEmpleadosIds.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.managerSelectedIds.toString(),
            this.rTSelectedIds.toString(),
            this.unidadesEjecucionSelectedIds.toString()
          )
          .then((response) => {
            this.empleadosImputaciones = response.data
            
            if (Object.values(this.empleadosImputaciones).length === 0) {
              this.dialogLoadSpinner = false
              gestionarAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoIAs"))

            } else {
              this.employeesSelected = true;
              this.horasTotales();
            }
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            gestionarErrores(error,"error", this.$t("tErrorAlert"), this.$t( "e" + error.response.headers["x-intranetbaseapp-errorkey"]))
            console.log(error)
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
      console.log(pro);
      console.log(this.total);
    },

    confirmExport() {
      if (this.selectedEmpleadosIds.length === 0) {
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
      } else {
        this.exportConsulta();
      }
    },

    exportConsulta() {
        this.dialogLoadSpinner = true
        this.message = this.$t("lProcessingExcel")

        this.rTsIdsYNombres = this.$refs.componenteCabecera.selectedRTname
        this.managersIdsYNombres = this.$refs.componenteCabecera.managersNames

        imputacionesActividadService.exportIAsConsultaAdmin(
            this.selectedEmpleadosIds.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.managerSelectedIds.toString(),
            this.managersIdsYNombres.toString(),
            this.rTSelectedIds.toString(),
            this.rTsIdsYNombres.toString(),
            this.unidadesEjecucionSelectedIds.toString()
          )
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement("a");
            link.href = url;
            link.setAttribute("download", "IAsConsultaDirector" + this.fechaInicio +"-" +this.fechaFin +".xlsx")
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            gestionarErrores(error,"error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"]))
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
        text: this.$t("lCode"),
        value: "idCiaEmpleado",
        width: "100",
        align: "left",
        sortable: false,
      };
      header.push(p);
      let q = {
        text: this.$t("lEmployee"),
        value: "empleados",
        width: "220",
        align: "center",
        sortable: false,
      };
      header.push(q);
      let r = {
        text: this.$t("lEU"),
        value: "unidadEjecucion",
        width: "220",
        align: "center",
        sortable: false,
      };
      header.push(r);
      let a = {
        text: this.$t("lActivity"),
        value: "actividad",
        width: "220",
        align: "center",
        sortable: false,
      };
      header.push(a);
      let s = {
        text: this.$t("hTotal"),
        value: "total",
        width: "80",
        align: "center",
        sortable: false,
      };
      header.push(s);
      let inicio = new Date(this.fechaInicio);
      let fin = new Date(this.fechaFin);
      while (fin.getTime() >= inicio.getTime()) {
        let currentMonth =
          inicio.getMonth() < 9
            ? "0" + (inicio.getMonth() + 1)
            : inicio.getMonth() + 1;
        let currenDate =
          inicio.getDate() < 10 ? "0" + inicio.getDate() : inicio.getDate();
        let o = {
          text: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          value: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          width: "100",
          align: "center",
          sortable: false,
        };
        inicio.setDate(inicio.getDate() + 1);
        header.push(o);
      }

      return header;
    },
  },
};
</script>
<style>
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
