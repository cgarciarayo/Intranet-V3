<template>
  <div id="componente-tabla-informe-productividad" v-if="this.elements.length > 0">
    <v-card
        elevation="0" color="background3"
        v-for="(report, nReport) in elements"
        :key="report.empleado.idCiaEmpleado"
        class="rounded-xl mt-5 pb-6 mx-3 card-consultas">
        <v-card-title class="card-consultas">
          <h3 class="pl-3">
          {{ report.empleado.idCiaEmpleado }} - {{ report.empleado.nombre }}
          {{ getSurnames(report.empleado) }} </h3>
        </v-card-title>
      <v-card-subtitle>
        <v-card-subtitle class="pa-0 ma-0 mt-3 pb-5 pl-3">
          <v-row>
            <v-col cols="auto">
              <span class="Completada-fondo"></span>
              <label>{{$t('lCompletado')}}</label>
            </v-col>
            <v-col cols="auto">
              <span class="Validada-fondo"></span>
              <label>{{$t('lValidado')}}</label>
            </v-col>
            <v-col cols="auto">
              <span class="Rechazada-fondo"></span>
              <label>{{$t('lRechazado')}}</label>
            </v-col>
            <v-col cols="auto">
              <span class="Modificada-fondo"></span>
              <label>{{$t('lModificado')}}</label>
            </v-col>
            <v-col cols="auto">
              <span class="Pendiente-fondo"></span>
              <label>{{$t('lPending')}}</label>
            </v-col>
          </v-row>
        </v-card-subtitle>
      </v-card-subtitle>
      <v-card-text width="100" class="ma-0 pa-0 pl-7 pr-7">
        <v-container fluid
                     class="ma-0 pa-0"
                     :id="nReport.toString()"
                     :ref="nReport.toString()"
        >
          <v-simple-table width="100" :class="isDark? 'ma-0 pa-0 scrollBarHorizontal1_dark' : 'ma-0 pa-0 scrollBarHorizontal1_light'" >
            <thead>
            <tr>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t("lidCia") }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t("lNombreEmpleado") }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t() }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t() }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t() }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t("hFatherProjectCode") }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t("hCode") }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t("lProject") }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t() }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t() }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t("lType") }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t("lEU") }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t("lLN") }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-1 texto-total-dark-left headerTableColor' : 'tabla-th-1 texto-light headerTableColor'">{{ $t("lClient") }}</th>
              <th style="height: 60px" scope="col" rowspan="2" :class="isDark? 'tabla-th-2 texto-total-dark-left headerTableColor' : 'tabla-th-2 texto-light headerTableColor'">{{ $t("lActivity") }}</th>   
              <th
                  scope="col"
                  :class="isDark? 'texto-total-dark headerTableColor padding-mes' : 'texto-light text-center headerTableColor padding-mes'"
                  style="height: 30px"
                  :colspan="mes.imputaciones.length + 1"
                  v-for="mes in report.imputacionesSemanales[0]
                      .imputacionesMes"
                  :key="mes.month + mes.year"
              >
                {{ mes.month }} {{ mes.year }}
              </th>
              <th
                  scope="col"
                  style="height: 30px"
                  v-for="mes in report.imputacionesSemanales[0]
                      .imputacionesMes"
                  :key="mes + Math.random()"
              ></th>
            </tr>
            <tr>
              <template v-for="(estadosMes, keyMes) in report.estados">
                <th
                    v-for="(imputacion, indexHE) in estadosMes.estados"
                    :class="isDark? imputacion + ' font-weight-bold text-center headerTableColor vertical-align' : imputacion + ' font-weight-bold text-center headerTableColor vertical-align'"
                    :key="report.empleado.idCiaEmpleado + estadosMes.month + indexHE + estadosMes.year"
                    style="z-index: 1; width: 60px;height: 30px"
                >
                  {{ indexHE + 1 }}ª sem
                </th>
                <th :key="keyMes + estadosMes.month"
                    :class="isDark? 'font-weight-bold texto-total-dark headerTableColor vertical-align' : 'font-weight-bold texto-light text-center headerTableColor vertical-align'"
                    style="z-index: 1; height: 30px"
                >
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
              <td :class="isDark? 'tabla-tr-1 fondo-dark' : 'tabla-tr-1 fondo-light'" >
                <template  v-if=" report.empleado.idCiaEmpleado !== null &&  report.empleado.idCiaEmpleado > 35">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ report.empleado.idCiaEmpleado }}</span>
                    </template>
                    <span>{{ report.empleado.idCiaEmpleado}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{ report.empleado.idCiaEmpleado }}</template>
              </td>
              <td :class="isDark? 'tabla-tr-1 fondo-dark' : 'tabla-tr-1 fondo-light'" :colspan="3">
                <template  v-if="report.empleado.nombre !== null && report.empleado.nombre > 35">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ report.empleado.nombre + ' ' + getSurnames(report.empleado).substring(0,35) }}</span>
                    </template>
                    <span>{{report.empleado.nombre + ' '+ getSurnames(report.empleado).substring(0,35)}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{report.empleado.nombre + ' '+ getSurnames(report.empleado).substring(0,35)}}</template>
              </td>     
              <td :class="isDark? 'tabla-tr-1 fondo-dark' : 'tabla-tr-1 fondo-light'">
                <template>
                    <template>{{ }}</template>
                </template>
              </td>                                     
              <td :class="isDark? 'tabla-tr-1 fondo-dark' : 'tabla-tr-1 fondo-light'" >
                <template  v-if="imputacion.idProyectoPadre !== null && imputacion.idProyectoPadre > 35">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ imputacion.idProyectoPadre }}</span>
                    </template>
                    <span>{{imputacion.idProyectoPadre}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{imputacion.idProyectoPadre}}</template>
              </td>              
              <td :class="isDark? 'tabla-tr-1 fondo-dark' : 'tabla-tr-1 fondo-light'">
                <template  v-if="imputacion.idProyecto !== null && imputacion.idProyecto.length > 35">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ imputacion.idProyecto }}</span>
                    </template>
                    <span>{{iimputacion.idProyecto}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{imputacion.idProyecto}}</template>
              </td>
              <td :class="isDark? 'tabla-tr-1 fondo-dark' : 'tabla-tr-1 fondo-light'" :colspan="3">
                <template  v-if="imputacion.proyecto !== null && imputacion.proyecto.length > 35">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ imputacion.proyecto }}</span>
                    </template>
                    <span>{{imputacion.proyecto}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{imputacion.proyecto}}</template>
              </td>
              <td :class="isDark? 'tabla-tr-1 fondo-dark' : 'tabla-tr-1 fondo-light'">
                <template  v-if="imputacion.tipoProyecto!== null && imputacion.tipoProyecto.length > 35">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ imputacion.tipoProyecto }}</span>
                    </template>
                    <span>{{imputacion.tipoProyecto}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{imputacion.tipoProyecto}}</template>
              </td>
              <td :class="isDark? 'tabla-tr-1 fondo-dark' : 'tabla-tr-1 fondo-light'" >
                <template  v-if="imputacion.unidadEjecucion !== null && imputacion.unidadEjecucion.length > 35">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ imputacion.unidadEjecucion.substring(0,20) + "..." }}</span>
                    </template>
                    <span>{{imputacion.unidadEjecucion}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{imputacion.unidadEjecucion}}</template>
              </td>
              <td :class="isDark? 'tabla-tr-1 fondo-dark' : 'tabla-tr-1 fondo-light'" >
                <template  v-if="imputacion.lineaNegocio !== null && imputacion.lineaNegocio.length > 35">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ imputacion.lineaNegocio }}</span>
                    </template>
                    <span>{{imputacion.lineaNegocio}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{imputacion.lineaNegocio}}</template>
              </td>
              <td :class="isDark? 'tabla-tr-1 fondo-dark' : 'tabla-tr-1 fondo-light'">
                <template  v-if="imputacion.cliente !== null && imputacion.cliente.length > 35">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ imputacion.cliente }}</span>
                    </template>
                    <span>{{imputacion.cliente}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{imputacion.cliente}}</template>
              </td>
              <td :class="isDark? 'tabla-tr-2 fondo-dark' : 'tabla-tr-2 fondo-light'">
                <template  v-if="imputacion.actividad !== null && imputacion.actividad.length > 35">
                  <v-tooltip content-class="custom-tooltip" top>
                    <template v-slot:activator="{ on, attrs }">
                      <span v-bind="attrs" v-on="on">{{ imputacion.actividad }}</span>
                    </template>
                    <span>{{imputacion.actividad}}</span>
                  </v-tooltip>
                </template>
                <template v-else>{{imputacion.actividad}}</template>
              </td>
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
                <td :class="isDark? 'texto-total-dark font-weight-bold headerTableColor' : 'texto-total-light font-weight-bold headerTableColor'" :key="'total-' + indexMes">
                  {{
                      sumaFilaMes(imputacionMes.imputaciones)
                  }}
                </td>
              </template>
            </tr>
            <tr>
              <td :class="isDark? 'tabla-tr-10 fondo-dark text-right font-weight-bold' : 'tabla-tr-10 fondo-light text-right font-weight-bold'" :colspan="colspanTotal">
                {{ $t("lTotalHours") }}
              </td>
              <template v-for="(total, keyMes) in totalRow(report)">
                <td
                  v-if="isTotalIndex(keyMes)"
                  :key="keyMes"
                  :class="isDark? 'headerTableColor text-center font-weight-black':'headerTableColor texto-total-light font-weight-black'"
                  style="z-index: 1"
                >
                  {{
                    total
                  }}
                </td>
                <td
                    v-else
                    :key="keyMes"
                    class="text-center font-weight-black"
                    style="z-index: 1"
                >
                  {{
                    total
                  }}
                </td>
              </template>
            </tr>
            </tbody>
          </v-simple-table>
        </v-container>
      </v-card-text>
    </v-card>
  </div>
</template>

<script>
/***Modificacion: Esta variable sirve para guardar la posición en la que se encuentra la columna con el total,
 *  Se crea la variable con var ya que la hace global y nos permite acceder a ella desde cualquier método y
 *  evitamos que forme parte del componente y provoque el error al renderizar */
var indexTotalColumna;
import validations from "@/mixins/validations";
export default {
  name: "ComponenteTablaInformeProductividad",
  props:{
    elements:{type:Array, required: true},
    withActivity:{type:Boolean, required: true},
  },
  data() {
    return {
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
     
      
      colspanTotal: 15,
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
      headerTableDark: "headerTableColor text--white",
      headerTableLight: "headerTableColor text--black"
    }
  },
  methods:{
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
    
    sumaFilaMes(listaHoras) {
      let total = 0;
      listaHoras.forEach((horas) => {
        total += horas.totalHoras;
      });
      return total;
    },
    totalRow(report) {
      if (this.elements.length === 0) {return;}

      let totalColumnaAux = [];
      let totalMes;
      let indexAuxTotalColumna = [];
      let currentPosition = 0; 

      // Recorre por cada actividad
      for (let imputacionSemanal of report.imputacionesSemanales) {
          currentPosition = 0; // Reiniciamos al comienzo para sumar en el mismo array

        // Recorre por cada mes 
        for (let imputacionMes of imputacionSemanal.imputacionesMes) {
            totalMes = 0;
            
          // Recorre cada semana 
          for (let imputacion of imputacionMes.imputaciones) {
              
            if (!totalColumnaAux[currentPosition]) {
                totalColumnaAux[currentPosition] = 0;
            }
              
              totalColumnaAux[currentPosition] += imputacion.totalHoras;

              totalMes += imputacion.totalHoras;

              currentPosition++;
          }
         
          if (!totalColumnaAux[currentPosition]) {
               totalColumnaAux[currentPosition] = 0;
            }
          totalColumnaAux[currentPosition] += totalMes; // Almacena el total mensual justo después de las semanas del mes

          // Guarda la posición del total de este mes
          indexAuxTotalColumna.push(currentPosition);

          currentPosition++; 
        }
      }
      indexTotalColumna=indexAuxTotalColumna;

      return totalColumnaAux;
    },
    isTotalIndex(index){
      return indexTotalColumna.includes(index)
    }


  },
  computed:{
    isDark(){
      return this.$vuetify.theme.dark
    },
  },
  watch: {
    withActivity: function() {
      if (this.withActivity === false) {
        this.activitiesIdsSelected = [];
        this.colspanTotal = 15;//6;
      } else {
        this.colspanTotal = 15;//7;
      }
    }
  }
}
</script>

<style scoped>
.v-data-table  .v-data-table__wrapper table thead tr th{
  font-size: 14px!important;
}

</style>