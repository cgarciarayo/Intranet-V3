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
    
    <v-col v-for="(value, index) in Object.values(this.empleadosImputaciones) "  :key="value.index" class="class_tables_consultaIAs">

      <ComponenteTablaConsultaIAs :headersFinal="headersFinal" 
                                  :injected-items="value" 
                                  :total="imputacionesTotalesTodosLosProyectos[index]"
                                  />
    </v-col>

    <v-col v-for="(value,index) in this.dataTable "  :key="value.index" class="class_tables_responsive">
      
      <ComponenteTablaResponsivaConsultaIAs :data-table="value"  
                                            :headers-final="headersFinal" 
                                            :info-general="claves[index]"
                                            />
    </v-col>

  </div>
</template>

<script>

import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import { gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion } from "@/mixins/gestionAvisos";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'
import ComponenteTablaConsultaIAs from "@/components/ComponenteTablaConsultaIAs";
import ComponenteTablaResponsivaConsultaIAs from "@/components/ComponenteTablaResponsivaConsultaIAs";

export default {
  name: "ConsultaAdmin",
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
    LoadSpinner,
    ComponenteTablaConsultaIAs,
    ComponenteTablaResponsivaConsultaIAs,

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
      // Array de imputaciones
      empleadosImputaciones: [],
      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,
      // Reglas de validación
      rules: {
        val: validations,
      },
      // Modal para la carga de datos
      loading: false,
      // Array que guarda la información con los empleados y sus imputaciones
      dataTable: [],
      sumasTotales: 0,
      // Variables para el selector de empleados
      selectedIdsEmployees: [],
      // Variables para el selector de proyecto
      selectedProjectsIds: [],
      projectsList: [],
      projectDisabled: false,
      // Variables para el selector de Unidad de Ejecución
      executionUnitSelectedIds: [],
      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      dateSelected: false,
      itemsTable: [],
      expanded: [],
      dataImputaciones:[],
      selected: false,
      imputacionHorasProyectos:[],
      claves:[],
      imputacionesTotalesTodosLosProyectos:[],

    }
  },
  methods: {
   
    searchIAs() {
      //activamos el LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t('lPerformingSearch')
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.selectedEmpleadosIds = this.$refs.componenteCabecera.selectedIdsEmployees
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
            this.createObject(response.data)

            if (Object.values(this.empleadosImputaciones).length === 0) {
              this.dialogLoadSpinner = false
              gestionarAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoIAs") )
            } else {
              
              this.employeesSelected = true;
              this.horasTotales();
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
      console.log(pro);
      console.log(this.total);
    },

    confirmExport() {

      if (this.selectedEmpleadosIds.length === 0) {

        mostrarSolicitudConfirmarOperacion("question", this.$t("tExportIAs"), this.$t("lExportIAs"), this.$t("bCancel"), this.$t("bExport"))
        .then((result) => {

          if (result.isConfirmed)  this.exportConsulta();
          
        });
      } else {
        this.exportConsulta();
      }

    },

    exportConsulta() {

        this.dialogLoadSpinner = true
        this.message = this.$t('lProcessingExcel')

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
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement("a")
            link.href = url
            link.setAttribute("download","IAsConsultaAdmin" +this.fechaInicio+" " +this.fechaFin +".xlsx")
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            gestionarErrores(error,"error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"] ) )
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
            key: j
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
          this.dataImputaciones.push(imputaciones)
          this.itemsTable.push(object)

        }

        const infoGeneral ={
          idProyecto: array[i][0].idProyecto,
          nombreProyecto: array[i][0].nombreProyecto,
          cliente: array[i][0].cliente
        }
        this.claves.push(infoGeneral)


        const imputacionTotalProyecto = {
          actividad: "Hotas totales calculadas",
          total: this.sumasTotales}
        this.itemsTable.push(imputacionTotalProyecto)
        this.imputacionesTotalesTodosLosProyectos.push(imputacionTotalProyecto)
        this.imputacionHorasProyectos.push(imputacionTotalProyecto)
        this.dataTable.push(this.itemsTable)
        this.itemsTable=[]
        this.sumasTotales = 0
      }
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
        class: [this.$vuetify.theme.dark ? 'background3' : 'white', "pt-3"]
      };
      header.push(p);
      let q = {
        text: this.$t("lEmployee"),
        value: "empleados",
        width: "220",
        align: "center",
        sortable: false,
        class: [this.$vuetify.theme.dark ? 'background3' : 'white', "pt-3"]
      };
      header.push(q);
      let r = {
        text: this.$t("lEU"),
        value: "unidadEjecucion",
        width: "220",
        align: "center",
        sortable: false,
        class: [this.$vuetify.theme.dark ? 'background3' : 'white', "pt-3"]
      };
      header.push(r);
      let a = {
        text: this.$t("lActivity"),
        value: "actividad",
        width: "220",
        align: "center",
        sortable: false,
        class: [this.$vuetify.theme.dark ? 'background3' : 'white', "pt-3"]
      };
      header.push(a);
      let s = {
        text: this.$t("hTotal"),
        value: "total",
        width: "80",
        align: "center",
        sortable: false,
        class: [this.$vuetify.theme.dark ? 'background3' : 'white', "pt-3"]
      };
      header.push(s)

      let inicio = new Date(this.fechaInicio)
      let fin = new Date(this.fechaFin)
      while (fin.getTime() >= inicio.getTime()) {

        let currentMonth = inicio.getMonth() < 9 ? "0" + (inicio.getMonth() + 1) : inicio.getMonth() + 1
        let currenDate = inicio.getDate() < 10 ? "0" + inicio.getDate() : inicio.getDate()

        let o = {
          text: currenDate + "." + currentMonth + "." + inicio.getFullYear(),
          value: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          width: "100",
          align: "center",
          sortable: false,
          class: ["pt-3"]
        };
        inicio.setDate(inicio.getDate() + 1)
        header.push(o)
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
