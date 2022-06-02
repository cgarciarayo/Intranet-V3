<template>
  <div>
    <load-spinner 
            :dialogLoadSpinner="dialogLoadSpinner"
            :message="message"
            />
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

    <ComponenteTablaConsultaIAs :headersFinal="this.headersFinal" 
                                :injected-items="this.empleadosImputaciones" 
                                :total="this.total"
                                />

    <ComponenteTablaResponsivaConsultaIAs :headersFinal="this.headersFinal" 
                                          :injectedItems="this.empleadosImputaciones"
                                          :itemsMapped="this.dataTable" 
                                          :horasImputadas="this.imputacionHorasProyectos"
                                          />
  </div>
</template>
<script>

import ComponenteTablaConsultaIAs from "@/components/ComponenteTablaConsultaIAs"
import ComponenteTablaResponsivaConsultaIAs from "@/components/ComponenteTablaResponsivaConsultaIAs"
import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { gestionarErrores, mostrarSolicitudConfirmarOperacion, gestionarAvisos } from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'

export default {
  name: "ConsultaRC",
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
    ComponenteTablaConsultaIAs,
    ComponenteTablaResponsivaConsultaIAs,
    LoadSpinner,
  },
  data() {
    return {

      headers: [
        { text: 'Código', align: 'left', sortable: false, value: 'idProyecto'},
        { text: 'Empleado', value: 'empleados' , sortable: false},
        { text: 'Unidad de ejecución', value: 'unidadEjecucion', sortable: false },
        { text: 'Actividad', value: 'actividad', sortable: false },
        { text: 'Total', value: 'total',sortable: false },
        { text: '', value: 'data-table-expand', sortable: false, filterable: false }
      ],

      itemsTable: [],
      expanded: [],
      dataImputaciones:[],
      selected: false,
      //______________________XX____________________//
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

      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',

      dataTable: [],
      sumasTotales: 0,
      imputacionHorasProyectos:[]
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

        imputacionesActividadService.getActivityAllocationRequestQueryRC( this.selectedIdsEmployees.toString(), this.fechaInicio, this.fechaFin, this.selectedProjectsIds.toString(), this.executionUnitSelectedIds.toString() )
          .then((response) => {
            this.empleadosImputaciones = []
            this.createObject(response.data)
            this.empleadosImputaciones = response.data

            if (Object.values(this.empleadosImputaciones).length === 0) {
              this.dialogLoadSpinner = false
              gestionarAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoIAs"))

            } else {
              this.dateSelected = true;
              this.horasTotales();
            }
            this.dialogLoadSpinner = false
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
          console.log(suma.total)
          pro[index] = suma;

        }
      });
      this.total = pro;

    },

    confirmExport() {
      
        mostrarSolicitudConfirmarOperacion("question", this.$t("tExportIAs"), this.$t("lExportIAs"), this.$t("bCancel").toUpperCase(), this.$t("bExport").toUpperCase())
        .then((result) => {

          if (result.isConfirmed)  this.exportConsulta()
          
        });
      
    },

    exportConsulta() {
      
        this.dialogLoadSpinner = true
        this.message = this.$t("lProcessingExcel")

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
            link.setAttribute("download", "IAsConsultaRC" + this.fechaInicio +" "+ this.fechaFin +".xlsx")
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false;
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            gestionarErrores( error,"error", this.$t("tErrorAlert"), this.$t( "e" + error.response.headers["x-intranetbaseapp-errorkey"] ))
            console.log(error)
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
            const day =  fecha.value

            const imputacion = {[day]: hora}
            const imputacionAuxiliar = {[day]: {horas: hora, state: estado}}

            object[[day]] = {horas: hora, state: estado}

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
          this.sumasTotales = this.sumasTotales + object.total
          console.log(this.sumasTotales)
          this.dataImputaciones.push(imputaciones)
          this.itemsTable.push(object)

        }
        const imputacionTotalProyecto = {
          actividad: "Hotas totales calculadas",
          total: this.sumasTotales}
        this.itemsTable.push(imputacionTotalProyecto)
        this.imputacionHorasProyectos.push(imputacionTotalProyecto)
        this.dataTable.push(this.itemsTable)
        this.itemsTable=[]
        this.sumasTotales = 0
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
          text: currenDate + "." + currentMonth + "." + inicio.getFullYear(),
          value: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          width: "100",
          align: "center",
          class: ["pt-3"]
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
