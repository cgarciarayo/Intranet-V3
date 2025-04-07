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
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"/>
    <componente-cabecera  ref="componenteCabecera"
                          :pageTitle="pageTitle"
                          :viewIAsEmpleado="true"
                          :flagInitialDate="true"
                          :flag-expand-date-range="true"
                          :flagFinalDate="true"
                          :flagSelectorEmployee="true"
                          :flagSelectorProject="true"
                          :flagManagers="this.$route.params.originView === 'administraciónRRHH' || this.$route.params.originView === 'director'"
                          :flagUE="true"
                          :flagExport="getFlagExport"
                          :searchFunction="searchIAs"
                          :exportFunction="confirmExport"/>

    <v-col v-for="(value, index) in this.dataTable"  :key="value.index" class="my-5 class_tables_consultaIAs">
      <ComponenteTablaConsultaIAs  class="mt-10"
                                  :headersFinal="headersFinal" 
                                  :injected-items="value" 
                                  :total="imputacionesTotalesTodosLosProyectos[index]"
                                  :info-general="claves[index]">
      </ComponenteTablaConsultaIAs>

      <ComponenteTablaConsultaIAs  class="mt-10"
                                  :headersFinal="headersF" 
                                  :injected-items="value" 
                                  :total="imputacionesTotalesTodosLosProyectos[index]"
                                  :info-general="clavesTablaHorasTotales[index]">
      </ComponenteTablaConsultaIAs>

    </v-col>
    <v-col v-for="(value,index) in this.dataTable "  :key="value.index" class="my-5 class_tables_responsive">
      <ComponenteTablaResponsivaConsultaIAs :data-table="value" 
                                            :headers-final="headersFinal" 
                                            :info-general="claves[index]">
      </ComponenteTablaResponsivaConsultaIAs>
    </v-col>
  </div>
</template>
<script>

import ComponenteTablaConsultaIAs from "@/components/ComponenteTablaConsultaIAs"
import ComponenteTablaResponsivaConsultaIAs from "@/components/ComponenteTablaResponsivaConsulta"
import { imputacionesActividadService } from "@/services/ia/imputacionesActividad.service";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from '../../components/ComponenteCabecera.vue';
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";
export default {
  name: "consultaIAs",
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
      // Fechas de inicio y fin
      fechaInicio: "",
      fechaFin: "",
      // Variables para el selector de empleados
      selectedIdsEmployees: [],
      // Variables para el selector de proyecto
      selectedProjectsIds: [],
      // Variables para el selector de Unidad de Ejecución
      executionUnitSelectedIds: [],
      // Variables para el selector de Manager
      managerSelectedIds: [],
      managersIdsYNombres: [],
      // Variables para el selector de Responsable Técnico
      rTSelectedIds: [],
      rTsIdsYNombres: [],
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      // Array que guarda la información con los empleados y sus imputaciones
      itemsTable: [],
      empleadosImputaciones: [],
      dataTable: [],
      sumasTotales: 0,
      claves:[],
      clavesTablaHorasTotales: [],
      imputacionesTotalesTodosLosProyectos:[],
      total: {},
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
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.dialogLoadSpinner = true
      this.message = this.$t("lPerformingSearch")
      this.getDatosFromCabecera()
      imputacionesActividadService.getActivityAllocationRequestQuery(
        this.$route.params.originView,
        this.selectedIdsEmployees.toString(), 
        this.fechaInicio, 
        this.fechaFin,
        this.managerSelectedIds.toString(),
        this.rTSelectedIds.toString(),
        this.selectedProjectsIds.toString(),
        this.executionUnitSelectedIds.toString(),
        userLogged
        )
        .then((response) => {
          this.empleadosImputaciones = []
          this.createObject(response.data)
          this.empleadosImputaciones = response.data
          if (Object.values(this.empleadosImputaciones).length === 0) {
            this.dialogLoadSpinner = false
            this.gestionAvisos("warning", this.$t("tInfoAlert"), this.$t("lNoIAs"),false, false)
          } else {
            this.horasTotales()
          }
          this.dialogLoadSpinner = false
        })
    },
    horasTotales() {
      let pro = {}
      let header = this.headersFinal
      header = header.slice(6, header.length)
      Object.values(this.empleadosImputaciones).forEach(function(emp, index) {
        if (emp.length !== 0) {
          let suma = []
          emp.forEach(function(imp) {
            imp.empleados.fechaImputacion.forEach(function(fecha, indexFecha) {
              suma[fecha] = isNaN(suma[fecha])
                ? imp.empleados.horasImputadas[indexFecha].key
                : suma[fecha] + imp.empleados.horasImputadas[indexFecha].key
            });
            suma["total"] = isNaN(suma["total"])
              ? imp.empleados.horasTotales
              : suma["total"] + imp.empleados.horasTotales
          });
          pro[index] = suma
        }
      });
      this.total = pro
    },
    
    confirmExport() {
        this.gestionAvisos("question", this.$t("tExportIAs"), this.$t("lExportIAs"), true, true)
        this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed)  this.exportConsulta()
          })
    },
    exportConsulta() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        //activamos el LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t("lProcessingExcel")
        this.getDatosFromCabecera()
        imputacionesActividadService.exportIAsConsulta(
            this.$route.params.originView,
            this.selectedIdsEmployees.toString(), 
            this.fechaInicio, 
            this.fechaFin,
            this.managerSelectedIds.toString(),
            this.managersIdsYNombres.toString(),
            this.rTSelectedIds.toString(),
            this.rTsIdsYNombres.toString(), 
            this.selectedProjectsIds.toString(),
            this.executionUnitSelectedIds.toString(),
            userLogged
          )
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement("a")
            link.href = url;
            link.setAttribute("download", "IAsConsulta" + this.$route.params.originView + "." + this.fechaInicio + "_" + this.fechaFin + ".xlsx")
            document.body.appendChild(link)
            link.click()
            this.dialogLoadSpinner = false
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t( "e" + error.response.headers["errorKey"] ), false, false)
          })
    },
    getDatosFromCabecera(){
      // Establecemos el valor de las variables accediendo al valor del componente hijo
      this.selectedIdsEmployees = this.$refs.componenteCabecera.selectedIdsEmployees
      this.fechaInicio = this.$refs.componenteCabecera.filterInitialDate
      this.fechaFin = this.$refs.componenteCabecera.filterFinalDate
      this.selectedProjectsIds = this.$refs.componenteCabecera.selectedProyectoId
      this.executionUnitSelectedIds = this.$refs.componenteCabecera.unidadesEjecucionSelectedIds
      this.managerSelectedIds = this.$refs.componenteCabecera.managerSelectedIds
      this.rTSelectedIds = this.$refs.componenteCabecera.rtsSelectedIds
      this.rTsIdsYNombres = this.$refs.componenteCabecera.selectedRTname
      this.managersIdsYNombres = this.$refs.componenteCabecera.managersNames
    },

    createObject(data){
      this.dataTable = []
      this.imputacionesTotalesTodosLosProyectos = []
      
      // array --> Convierte el objeto data (recibido desde el backend) a un array para facilitar los bucles.
      let array = Object.values(data)

      this.claves=[]
      this.clavesTablaHorasTotales=[]

      for(let i = 0; i < Object.keys(array).length; i++){
     
        for(let j =0; j< array[i].length; j++){

          // Se extrae cada imputación (current) de un empleado del proyecto actual.
          const current = array[i][j]
          const actividad = current.empleados.actividad
          const idEmpleado = current.empleados.idCiaEmpleado

          let existing = null

          // Se busca si ya existe una fila en itemsTable para este mismo empleado y esta misma actividad
          existing = this.itemsTable.find(item => 
                      item.idCiaEmpleado === idEmpleado && item.actividad === actividad
                    )

          // Si ya existe, se suman las horas de todas las vacaciones del mismo empleado en una sola fila.
          if (existing) {
            current.empleados.fechaImputacion.forEach((fecha, indexFecha) => {
              const horas = current.empleados.horasImputadas[indexFecha].first
              const estado = current.empleados.horasImputadas[indexFecha].second

              if (!existing[fecha]) {
                existing[fecha] = { horas: 0, state: 0 }
              }

              existing[fecha].horas += horas
              existing[fecha].state = estado 
            })
            existing.total += current.empleados.horasTotales
          } else {
            const object = {
              idCiaEmpleado: idEmpleado,
              empleados: current.empleados.nombre + " " + current.empleados.primerApellido + " " + current.empleados.segundoApellido,
              puesto: current.empleados.puesto,
              actividad: actividad,
              total: current.empleados.horasTotales,
              key: j
            }

            let headerFechas = this.headersFinal.slice(5)
            headerFechas.forEach(function(fecha) {
              const index = current.empleados.fechaImputacion.indexOf(fecha.value)
              if (index !== -1) {
                const hora = current.empleados.horasImputadas[index].first
                const estado = current.empleados.horasImputadas[index].second
                object[fecha.value] = { horas: hora, state: estado }
              } else {
                object[fecha.value] = { horas: 0, state: 0 }
              }
            })

            this.itemsTable.push(object)
          }

          this.sumasTotales += current.empleados.horasTotales
        }

        // Se guarda información del proyecto y un título para la tabla de horas totales. 
        const infoGeneral = {
                              idProyecto: array[i][0].idProyecto,
                              nombreProyecto: array[i][0].nombreProyecto,
                              cliente: array[i][0].cliente
                            }
        const infoTablaHorasTotales = {
                                        titulo: "Horas Totales"
                                      }        

        this.claves.push(infoGeneral)
        this.clavesTablaHorasTotales.push(infoTablaHorasTotales)

        // Se agrega una fila al final de la tabla con el total de horas del proyecto. 
        const imputacionTotalProyecto = {
                                          actividad: this.$t('lTotalHoursCalculated'),
                                          total: this.sumasTotales
                                        }
        this.itemsTable.push(imputacionTotalProyecto)
        this.imputacionesTotalesTodosLosProyectos.push(imputacionTotalProyecto)

        // Se guarda la tabla del proyecto actual en dataTable y se reinician los valores para el próximo proyecto. 
        this.dataTable.push(this.itemsTable)
        this.itemsTable=[]
        this.sumasTotales = 0
      }
    },

  },
  computed: {
    getFlagExport(){
      return Object.values(this.empleadosImputaciones).length > 0;
    },
    pageTitle() {
      switch(this.$route.params.originView){
        case "administraciónRRHH":
          return this.$t('tConsultaAdmin')
        case "director":
          return this.$t('tConsultaDirector')
        case "manager":
          return this.$t('tConsultaManager')
        case "responsableTécnico":
          return this.$t('tConsultaPL')
        case "responsableComercial":
          return this.$t('tConsultaRC')
        case "validador":
          return this.$t('tConsultaValidador')
        default: return ''
      }
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
    headersFinal() {
      let header = []
      let p = {
        text: this.$t("lCode"),
        value: "idCiaEmpleado",
        width: "100",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(p)
      let q = {
        text: this.$t("lEmployee"),
        value: "empleados",
        width: "220",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(q)
      
      let x = {
        text: this.$t("lProfile"),
        value: "puesto",
        width: "220",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(x)

      let a = {
        text: this.$t("lActivity"),
        value: "actividad",
        width: "220",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(a)
      let s = {
        text: this.$t("hTotal"),
        value: "total",
        width: "80",
        class: ["headerTableColor", "pl-5"],
        sortable: false,
      };
      header.push(s)
      // Se recorre desde fecha inicio hasta fecha fin poniendo 1 y 0
      let inicio = new Date(this.fechaInicio)
      let fin = new Date(this.fechaFin)

      /*********
       * Se establecen las horas de inicio y fin a 0. Las que el sistema  
       * asigna por defecto generan problemas con el último día del filtro
       *********/
      inicio.setHours(0, 0, 0, 0);
      fin.setHours(0, 0, 0, 0);

      let currenDate = null
      let currentMonth = null
      while (fin.getTime() >= inicio.getTime()) {
        if(this.$route.params.originView === 'administraciónRRHH'){
          currentMonth = inicio.getMonth() < 9 ? "0" + (inicio.getMonth() + 1) : inicio.getMonth() + 1
          currenDate = inicio.getDate() < 10 ? "0" + inicio.getDate() : inicio.getDate()
        } else{
          currentMonth = inicio.getMonth() + 1
          if (currentMonth < 10) {
            currentMonth = "0" + currentMonth
          }
          currenDate = inicio.getDate()
          if (currenDate < 10) {
            currenDate = "0" + currenDate
          }
        }
        let o = {
          text: currenDate + "." + currentMonth + "." + inicio.getFullYear(),
          value: currenDate + "/" + currentMonth + "/" + inicio.getFullYear(),
          width: "100",
          align: "center",
          class: "headerTableColor",
          sortable: false,
        }
        inicio.setDate(inicio.getDate() + 1)
        header.push(o)
      }
      return header
    },

    headersF() {
      let header = []
      let p = {
        text: this.$t("lCode"),
        value: "idCiaEmpleado",
        width: "100",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(p)
      let q = {
        text: this.$t("lEmployee"),
        value: "empleados",
        width: "220",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(q)
      let x = {
        text: this.$t("lProfile"),
        value: "puesto",
        width: "220",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(x)
      let a = {
        text: this.$t("lActivity"),
        value: "actividad",
        width: "220",
        align: "left",
        class: "headerTableColor",
        sortable: false,
      };
      header.push(a)

      let s = {
        text: this.$t("hTotal"),
        value: "total",
        width: "80",
        class: ["headerTableColor", "pl-5"],
        sortable: false,
      };
      header.push(s)
      // Se recorre desde fecha inicio hasta fecha fin poniendo 1 y 0
      return header
    },

  },
  created() {
    this.$watch(
      () => this.$route.params.originView, (toParams, previousParam) => {
        this.dataTable = []
        this.itemsTable = []
        this.sumasTotales = 0
        this.claves = []
        this.clavesTablaHorasTotales = []
        this.imputacionesTotalesTodosLosProyectos = []
        this.total = {}
        this.$refs.componenteCabecera.selectedIdsEmployees = []
        this.$refs.componenteCabecera.filterInitialDate = ''
        this.$refs.componenteCabecera.filterFinalDate = ''
        this.$refs.componenteCabecera.selectedProyectoId = []
        this.$refs.componenteCabecera.unidadesEjecucionSelectedIds = []
        this.$refs.componenteCabecera.managerSelectedIds = []
        this.$refs.componenteCabecera.rtsSelectedIds = []
        this.$refs.componenteCabecera.selectedRTname = []
        this.$refs.componenteCabecera.managersNames = []
          this.$refs.componenteCabecera.selectedEmpleados = []
      }
    )
  }
};
</script>
