<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <load-spinner 
            :dialogLoadSpinner="dialogLoadSpinner"
            :message="message"
            />
    <componente-cabecera
                  ref="componenteCabecera"
                  :pageTitle="this.pageTitle"
                  :viewIAsEmpleado="true"
                  :flagInitialDate="true"
                  :flag-expand-date-range="true"
                  :flagFinalDate="true"
                  :flagSelectorEmployee="true"
                  :flagSelectorProject="true"
                  :flagUE="true"
                  :searchFunction="searchIAs"
                  :exportFunction="confirmExport"
                  />


    <v-col v-for="(value, index) in this.dataTable"  :key="value.index" class="class_tables_consultaIAs">
      <ComponenteTablaConsultaIAs :headersFinal="headersFinal" :injected-items="value" :total="imputacionesTotalesTodosLosProyectos[index]"
                                  :info-general="claves[index]"
      ></ComponenteTablaConsultaIAs>
    </v-col>

    <v-col v-for="(value,index) in this.dataTable "  :key="value.index" class="class_tables_responsive">
      <ComponenteTablaResponsivaConsultaIAs :data-table="value" :headers-final="headersFinal" :info-general="claves[index]"></ComponenteTablaResponsivaConsultaIAs>
    </v-col>

  </div>
</template>
<script>

import ComponenteTablaConsultaIAs from "@/components/ComponenteTablaConsultaIAs"
import ComponenteTablaResponsivaConsultaIAs from "@/components/ComponenteTablaResponsivaConsulta"
import validations from "@/mixins/validations";
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
export default {
  name: "ConsultaRC",
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
    ComponenteTablaConsultaIAs,
    ComponenteTablaResponsivaConsultaIAs,
    LoadSpinner,
    dialogAvisos
  },
  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea : '',
      flagTextArea : false,
      textAreaValidation:'',
      isPersistent : false,
      buttonAccpetOrReject: false,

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



      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      dateSelected: false,

      // Reglas de validación
      rules: {
        val: validations,
      },

      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',

      // Modal para la carga de datos
      loading: false,

      itemsTable: [],
      expanded: [],
      dataImputaciones:[],
      selected: false,


      // Array que guarda la información con los empleados y sus imputaciones
      empleadosImputaciones: [],
      dataTable: [],
      sumasTotales: 0,
      imputacionHorasProyectos:[],
      claves:[],

      imputacionesTotalesTodosLosProyectos:[],
    };
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
 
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
              this.gestionAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoIAs"),false, false)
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
          //console.log(suma.total)
          pro[index] = suma;

        }
      });
      this.total = pro;
    },
    confirmExport() {
        this.gestionAvisos("question", this.$t("tExportIAs"), this.$t("lExportIAs"), true, true)
        this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed)  this.exportConsulta()
          });
    },
    exportConsulta() {
        //activamos el LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t("lProcessingExcel")
        //establecemos el valor de las variables accediendo al valor del componente hijo
        this.selectedIdsEmployees = this.$refs.componenteCabecera.selectedIdsEmployees
        this.fechaInicio =this.$refs.componenteCabecera.filterInitialDate
        this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
        this.selectedProjectsIds = this.$refs.componenteCabecera.selectedProyectoId
        this.executionUnitSelectedIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
        
        imputacionesActividadService.exportIAsConsultaRC(
            this.selectedIdsEmployees.toString(),
            this.fechaInicio,
            this.fechaFin,
            this.selectedProjectsIds.toString(),
            this.executionUnitSelectedIds.toString()
          )
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement("a");
            link.href = url;
            link.setAttribute("download", "IAsConsultaRC." + this.fechaInicio +"_"+ this.fechaFin +".xlsx")
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false;
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t( "e" + error.response.headers["x-intranetbaseapp-errorkey"] ), false, false)
            console.log(error)
          });
      
    },
    createObject(data){

      this.dataTable = []
      this.imputacionesTotalesTodosLosProyectos = []
      this.imputacionHorasProyectos = []
      let array = Object.values(data)

      for(let i = 0; i < Object.keys(array).length; i++){
        for(let j =0; j< array[i].length; j++){

          const imputaciones=[]
          const imputacionesAuxiliar=[]

          let object = {
            idCiaEmpleado: array[i][j].empleados.idCiaEmpleado,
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
          actividad: this.$t('lTotalHoursCalculated'),
          total: this.sumasTotales}
        this.itemsTable.push(imputacionTotalProyecto)
        this.imputacionesTotalesTodosLosProyectos.push(imputacionTotalProyecto)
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
        class: "headerTableColor",
        sortable: false,
      };
      header.push(p);
      let q = {
        text: this.$t("lEmployee"),
        value: "empleados",
        width: "220",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(q);
      let r = {
        text: this.$t("lEU"),
        value: "unidadEjecucion",
        width: "220",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(r);
      let a = {
        text: this.$t("lActivity"),
        value: "actividad",
        width: "220",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(a);
      let s = {
        text: this.$t("hTotal"),
        value: "total",
        width: "80",
        class: ["headerTableColor", "pl-5"],
        sortable: false,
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
          class: "headerTableColor",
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
