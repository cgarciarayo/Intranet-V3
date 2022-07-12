<template>
  <div>
    <load-spinner
            :dialogLoadSpinner="dialogLoadSpinner"
            :message="message"
            />
    <componente-cabecera
                  ref="componenteCabecera"
                  :pageTitle="this.pageTitle"
                  :flagInitialMonth="true"
                  :flagFinalMonth="true"
                  :flagSelectorEmployee="true"
                  :flagUE="true"
                  :flagSelectorProject="true"
                  :flagSelectorActividad="false"
                  :flagConActividad="true"
                  :flagReset="false"
                  :filterActiveFunction="toggleCheckbox"
                  :consultFunction="getProductivityReport"
                  :exportFunction="confirmExport"
                  />
    <componente-tabla-informe-productividad
      v-if="productivityReports && productivityReports.length > 0"
      :elements="productivityReports"
      :with-activity="withActivity"
    />
     <div v-if="this.productivityReports.length > 0">
        <v-card
          elevation="0" color="background3"
          v-for="(report, nReport) in productivityReports"
          :key="report.empleado.idCiaEmpleado"
          class="rounded-xl mt-5 mx-3">
          <span xlass="card-consultas">
            <h3 class="pl-3 pt-3">
            {{ report.empleado.idCiaEmpleado }} - {{ report.empleado.nombre }}
            {{ getSurnames(report.empleado) }} </h3>
          </span>
          <v-card-subtitle class="pt-7">
            <v-row >
              <v-col cols="auto" class="ml-4 text-right">
                <span class="font-weight-bold">P</span> - {{ $t("lPending") }}
              </v-col>
              <v-col cols="auto" class="ml-4">
                <span class="green--text font-weight-bold">V</span> -
                {{ $t("lValidado") }}
              </v-col>
              <v-col cols="auto" class="ml-4">
                <span class="blue--text font-weight-bold">C</span> -
                {{ $t("lCompletado") }}
              </v-col>
              <v-col cols="auto" class="ml-4">
                <span class="red--text font-weight-bold">R</span> - {{
                $t('lRechazado')}}
              </v-col>
              <v-col cols="auto" class="ml-4">
                <span class="blue--text font-weight-bold">M</span> - {{
                $t('lModificado')}}
              </v-col>
            </v-row>
          </v-card-subtitle>
          <v-card-text width="100" class="ma-0 pa-0">
            <v-container fluid
              class="ma-0 pa-0"
              :id="nReport.toString()"
              :ref="nReport.toString()"
            >
              <v-simple-table width="100" class="ma-0 pa-0">
                <thead>
                  <tr>
                    <th rowspan="2">{{ $t("lEU") }}</th>
                    <th rowspan="2">{{ $t("lDadProyect") }}</th>
                    <th rowspan="2">{{ $t("hProjectCode") }}</th>
                    <th rowspan="2">{{ $t("lProject") }}</th>
                    <th rowspan="2">{{ $t("lTypeProject") }}</th>
                    <th rowspan="2">{{ $t("lClient") }}</th>
                    <th rowspan="2" v-show="withActivity">
                      {{ $t("lActivity") }}
                    </th>
                    <th
                      class="text-center"
                      :colspan="mes.imputaciones.length"
                      v-for="mes in report.imputacionesSemanales[0]
                        .imputacionesMes"
                      :key="mes.month + mes.year"
                    >
                      {{ mes.month }} {{ mes.year }}
                    </th>
                    <th
                      v-for="mes in report.imputacionesSemanales[0]
                        .imputacionesMes"
                      :key="mes + Math.random()"
                    ></th>
                  </tr>
                  <tr>
                    <template v-for="(estadosMes, keyMes) in report.estados">
                      <th
                        :class="getEstadoClass(imputacion)"
                        v-for="(imputacion, indexHE) in estadosMes.estados"
                        :key="
                          report.empleado.idCiaEmpleado +
                            estadosMes.month +
                            indexHE
                        "
                      >
                        <span style="color: rgba(0,0,0,.6)"
                          >{{ indexHE + 1 }}ª</span
                        >
                        <br />
                        {{ imputacion.charAt(0) }}
                      </th>
                      <th :key="keyMes + estadosMes.month">
                        {{ $t("hTotal") }}
                      </th>
                    </template>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="(imputacion, index) in report.imputacionesSemanales"
                    :key="index + imputacion.idProyecto + imputacion.actividad"
                  >
                    <td>{{ imputacion.unidadEjecucion }}</td>
                    <td>{{ imputacion.idProyectoPadre }}</td>
                    <td>{{ imputacion.idProyecto }}</td>
                    <td>{{ imputacion.proyecto }}</td>
                    <td>{{ imputacion.tipoProyecto }}</td>
                    <td>{{ imputacion.cliente }}</td>
                    <td v-show="withActivity">{{ imputacion.actividad }}</td>
                    <template
                      v-for="(imputacionMes,
                      indexMes) in imputacion.imputacionesMes"
                    >
                      <td
                        class="text-center"
                        v-for="(totalHoras,
                        indexH) in imputacionMes.imputaciones"
                        :key="indexH + Math.random() + totalHoras.totalHoras"
                      >
                        {{ totalHoras.totalHoras }}
                      </td>
                      <td class="columnaTotal" :key="'total-' + indexMes">
                        <v-chip color="primary">{{
                          sumaFilaMes(imputacionMes.imputaciones)
                        }}</v-chip>
                      </td>
                    </template>
                  </tr>
                  <tr>
                    <td class="text-right" :colspan="colspanTotal">
                      {{ $t("hTotal") }}
                    </td>
                    <template v-for="(estadosMes, keyMes) in report.estados">
                      <td
                        v-for="(imputacion, indexHE) in estadosMes.estados"
                        :key="
                          report.empleado.idCiaEmpleado +
                            estadosMes.month +
                            indexHE
                        "
                      >
                        <v-chip color="primary">
                          {{
                            totalColumna[nReport][
                              keyMes * estadosMes.estados.length +
                                indexHE +
                                keyMes
                            ]
                          }}
                        </v-chip>
                      </td>
                      <td
                        class="columnaTotal"
                        :key="
                          'total-' +
                            report.empleado.idCiaEmpleado +
                            estadosMes.month
                        "
                      >
                        <v-chip color="error">
                          {{
                            totalColumna[nReport][
                              (keyMes + 1) * estadosMes.estados.length + keyMes
                            ]
                          }}
                        </v-chip>
                      </td>
                    </template>
                  </tr>
                </tbody>
              </v-simple-table>
            </v-container>
          </v-card-text>
        </v-card>
      </div>
  </div>
</template>

<script>
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import validations from "@/mixins/validations";
import { gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion } from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import ComponenteTablaInformeProductividad from "@/components/ComponenteTablaInformeProductividad";

export default {
  mixins:[dateFormatting],
  components: {
    ComponenteTablaInformeProductividad,
    ComponenteCabecera,
    LoadSpinner,
  },
  name: "informeProductividad",

  data() {
    return {
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      activitiesIdsSelected: [],
      employeesIdsCiaSelected: [],
      executionUnitsIdsSelected: [],
      projectsIdsSelected: [],
      productivityReports: [],
      fechaInicioAux: "",
      fechaFinAux: "",
      rules: validations,
      withActivity: false,
      colspanTotal: 6,
      totalColumna: Array.from(Array(99), _ => Array(99).fill(0)),
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: -1 },
        ],
      },
      productivityReportsHeaders: [
        { text: this.$t("lCode"), value: "idProyecto", align: "start", width:'10%'},
        { text: this.$t("lProject"), value: "proyecto.nombre", align: "start", width:'25%' },
        { text: this.$t("lCode"), value: "idProyecto", align: "start", width:'35%' },
        { text: this.$t("lCode"), value: "idProyecto", align: "start" , width:'20%'},
      ],
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1
        ? this.$t("tNewDocument")
        : this.$t("tEditDocument");
    },
    pageTitle() {
      return this.$route.meta.title;
    },
  },
  methods: {
    getEstadoClass(estado) {
      let color;
      switch (estado) {
        case "Validada":
          color = "green--text";
          break;
        case "Rechazada":
          color = "red--text";
          break;
        case "Completada":
          color = "blue--text";
          break;
        default:
          color = "";
      }
      return "text-center " + color;
    },
    sumaFilaMes(listaHoras) {
      let total = 0;
      listaHoras.forEach((horas) => {
        total += horas.totalHoras;
      });
      return total;
    },
    sumaColumna(tableId, col) {
      if (this.productivityReports.length === 0) {
        return;
      }
      let div = this.$refs[tableId][0];
      let tab = div.getElementsByTagName("TABLE")[0];
      let n = tab.rows.length;
      let i,
        s = null,
        tr,
        td;

      if (col < 0) {
        return null;
      }

      s = 0;
      for (i = 2; i < n - 1; i++) {
        tr = tab.rows[i];
        if (tr.cells.length > col + 7) {
          td = tr.cells[col + 7];
          s += parseFloat(td.innerText);
        }
      }
      return s;
    },
    confirmExport() {
        mostrarSolicitudConfirmarOperacion(
          "question",
          this.$t("tExportIAs"),
          this.$t("lExportIAs"),
          this.$t("bCancel"),
          this.$t("bExport")
        ).then((result) => {
          if (result.isConfirmed) {
            this.exportConsulta();
          }
        });
    },
    exportConsulta() {
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t("lProcessingExcel");
      //establecemos el valor de las variables accediendo al valor del componente hijo
      this.fechaInicioAux = this.$refs.componenteCabecera.filterStartMonth + '-01'
      this.fechaFinAux = this.$refs.componenteCabecera.filterFinalMonth + '-31'
      this.employeesIdsCiaSelected = this.$refs.componenteCabecera.selectedIdsEmployees || [];
      this.projectsIdsSelected = this.$refs.componenteCabecera.selectedProyectoId || [];
      this.executionUnitsIdsSelected = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds || [];
      this.activitiesIdsSelected = this.$refs.componenteCabecera.activitiesIdsSelected || [];
      
      let consulta = {
        fechaInicio: this.fechaInicioAux,
        fechaFin: this.fechaFinAux,
        idsCiaEmpleados: this.employeesIdsCiaSelected.toString(),
        idsProyectos: this.projectsIdsSelected.toString(),
        idsUnidadesEjecucion: this.executionUnitsIdsSelected.toString(),
        conActividad: this.withActivity,
        idsTiposActividad: this.activitiesIdsSelected.toString(),
      };
      if (typeof this.selectEstado === "undefined") this.selectEstado = "";

      imputacionesActividadService.exportIAsInformeProductividad(consulta)
        .then((response) => {
          this.dialogLoadSpinner = false;
          const url = window.URL.createObjectURL(new Blob([response.data]))
          const link = document.createElement("a")
          link.href = url;
          link.setAttribute("download","IAsInformeProductividad" + this.fechaInicioAux +"-"+ this.fechaFinAux +".xlsx")
          document.body.appendChild(link)
          link.click()
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
          this.dialogLoadSpinner = false;
        });
    },
    getProductivityReport() {
        //activamos el LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t('lPerformingSearch')
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.employeesIdsCiaSelected = this.$refs.componenteCabecera.selectedIdsEmployees || [];
        this.projectsIdsSelected = this.$refs.componenteCabecera.selectedProyectoId || [];
        this.executionUnitsIdsSelected = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds || [];
        this.activitiesIdsSelected = this.$refs.componenteCabecera.activitiesIdsSelected || [];

        let consulta = {
          fechaInicio: this.$refs.componenteCabecera.filterStartMonth + '-01',
          fechaFin: this.$refs.componenteCabecera.filterFinalMonth +'-31',
          idsCiaEmpleados: this.employeesIdsCiaSelected.toString(),
          idsProyectos: this.projectsIdsSelected.toString(),
          idsUnidadesEjecucion: this.executionUnitsIdsSelected.toString(),
          conActividad: this.withActivity,
          idsTiposActividad: this.activitiesIdsSelected.toString(),
        };

        imputacionesActividadService.getProductivityReports(consulta)
          .then((response) => {
            this.productivityReports = response.data

            if (response.data.length === 0) {
              this.dialogLoadSpinner = false
              gestionarAvisos("warning", this.$t("tNoDataFound"))
              
            }else{
              this.dialogLoadSpinner = false
            }
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            gestionarAvisos("warning", this.$t("tNoDataFound"));
            console.log(error)
            
          });

    },
    toggleCheckbox () {
      this.withActivity=this.$refs.componenteCabecera.withActivity
    },
    getSurnames(empleado) {
      let apellidos = empleado.primerApellido;
      if (
        empleado.segundoApellido !== null &&
        empleado.segundoApellido !== ""
      ) {
        apellidos = empleado.primerApellido + " " + empleado.segundoApellido;
      }
      return apellidos;
    },
  },
  watch: {
    withActivity: function() {
      if (this.withActivity === false) {
        this.activitiesIdsSelected = [];
        this.colspanTotal = 6;
      } else {
        this.colspanTotal = 7;
      }
    },
    productivityReports: function() {
      this.$nextTick(function() {
        if (this.productivityReports.length === 0) {
          return;
        }
        let total = [];
        let totalColumnaAux = [];
        let nSemana = 0;
        this.totalColumna = [
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
          [0, 0, 0, 0, 0, 0],
        ];
        for (let i = 0; i < this.productivityReports.length; i++) {
          totalColumnaAux = [];
          nSemana = 0;
          for (let j = 0; j < this.productivityReports[i].estados.length; j++) {
            for (
              let k = 0;
              k < this.productivityReports[i].estados[j].estados.length;
              k++
            ) {
              totalColumnaAux.push(this.sumaColumna(i, nSemana));
              nSemana++;
            }
            totalColumnaAux.push(this.sumaColumna(i, nSemana));
            nSemana++;
          }
          total.push(totalColumnaAux);
        }
        this.totalColumna = total;
      });
    },
  },
};
</script>

<style scoped>
.columnaTotal {
  text-align: center;
}
.noMargin {
  max-width: 100%;
}
</style>
