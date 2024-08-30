<template>
  <div>
    <load-spinner 
            :dialogLoadSpinner="dialogLoadSpinner"
            :message="message"
            />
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
    <componente-cabecera ref="componenteCabecera"
                        :pageTitle="pageTitle"
                        :flagInitialMonth="true"
                        :flagFinalMonth="true"
                        :flagSelectorEmployee="true"
                        :flagAlign="true"
                        :flagEstadosVacaciones="true"
                        :flagManagers="this.$route.params.originView === 'administraciónRRHH'"
                        :flagSelectorProject="this.$route.params.originView === 'responsableTécnico' || this.$route.params.originView === 'validador'"
                        :flagExpandDateRange="true"
                        :itemsEstadoVacaciones="estadosArray"
                        :searchFunction="searchVacations"
                        :exportFunction="confirmExport"
                        :exportFunctionHolidays="confirmExportVacacionesRestantes"
                        :flagExport="getFlagExport"
                        :flagNotRequiredEmployee="true"
                        />
    <componente-tabla v-if="empleadosVacaciones && empleadosVacaciones.length > 0"
                      :elements="listaFinal"
                      :headers="headersFinal"
                      :flag-search="true"
                      :flag-validacion="true"
                      :class="{ status_holidays_table_dark: isDark, status_holidays_table_light: !isDark,
                              scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark,
                              status_holidays_header_dark: isDark, status_holidays_header_light: !isDark }"
                      :flag-abstract="true" :abstract="getAbstract"
                      class="class_tables_consultaIAs mt-10"
    />
    <componente-tabla-consulta-vacaciones v-if="empleadosVacaciones && empleadosVacaciones.length > 0"
                                          :headersFinal="headerFinalTabla" :data-table="listaFinal"
                                          :injected-items="listaVacaciones"
                                          class="mt-10">                                                                          
    </componente-tabla-consulta-vacaciones> 
   
    <componente-tabla-responsiva-consulta v-if="empleadosVacaciones && empleadosVacaciones.length > 0"
                                          :headers-final="headersFinal" :data-table="listaFinal"
                                          :flag-vacaciones="true" :flag-abstract="true" :abstract="getAbstract"
                                          class="class_tables_responsive mt-10" :flag-search="true">
    </componente-tabla-responsiva-consulta>
  </div>
</template>
<script>

import {vacacionesService} from "@/services/vacaciones/vacaciones.service";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import LoadSpinner from '../../components/LoadSpinner.vue'
import ComponenteTabla from "@/components/ComponenteTabla";
import componenteTablaResponsivaConsulta from "@/components/ComponenteTablaResponsivaConsulta";
import dialogAvisos from "@/components/Avisos/Dialog";
import ComponenteTablaConsultaVacaciones from "@/components/Vacaciones/ComponenteTablaConsultaVacaciones";

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"
const ESTADO_TODO = "Todos"


export default {
  name: "consultaVacaciones",
  mixins:[dateFormatting],

  components: {
    ComponenteCabecera,
    ComponenteTabla,
    ComponenteTablaConsultaVacaciones,
    LoadSpinner,
    componenteTablaResponsivaConsulta,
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
      fechaInicio: '',
      fechaFin: '',
      // Variables para el selector de empleados
      selectedIdsEmployees: [],
      // Variables para el selector de Manager
      managerSelectedIds: [],
      // Variables para el selector de Proyectos
      selectedProyectoId: [],
      selectedProjects: [],
      // Array que guarda la información con los empleados y sus vacaciones
      empleadosVacaciones: [],
      // String para filtro de búsqueda
      search: '',
      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,
      // Valor seleccionado del combobox de estado
      selectEstado: "",
      // Array de estados
      estadosArray: [
          ESTADO_PENDIENTE, ESTADO_CANCELADA, ESTADO_VALIDADA, ESTADO_RECHAZADA, ESTADO_DISFRUTADA, ESTADO_DISFRUTADA_PENDIENTE,ESTADO_TODO
      ],
      // Modal de la carga del excel
      dialogLoadSpinner: false,
      message: null,
    }
  },
  methods: {
    gestionAvisos(icon, title, message, persistent, buttons){
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp(): ''
    },
    searchVacations(){
      // Activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')
      this.getDatosFromCabecera()
      if(typeof this.selectEstado === "undefined") this.selectEstado = ""
      console.log("AAAAAAAAAAAAAAAAAAAAAAa")
      vacacionesService.getVacationRequestQuery(this.$route.params.originView, this.selectedIdsEmployees.toString(), this.selectedProyectoId.toString(), this.managerSelectedIds.toString(),
        this.fechaInicio +'-01', this.fechaFin +'-31', this.selectEstado)
          .then((response) => {
            this.empleadosVacaciones = []
            this.empleadosVacaciones = response.data
            if(this.empleadosVacaciones.length === 0){
              this.dialogLoadSpinner = false
              this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidays'), false, false)
            } else {
              this.employeesSelected = true
            }
            this.dialogLoadSpinner = false
          })
    },
    confirmExport(){
      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      if(this.selectedIds.length===0){
        this.gestionAvisos('question',this.$t('tExportHolidays'),this.$t('lExportHolidays'), true, true)
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              if (result.isConfirmed) {
                this.exportConsulta()
              }
            })
      } else {
        this.exportConsulta()
      }
    },

    /******************************************************************************************************************************
     * Modificación: La función "listaVacacionesExport" realiza una consulta que consigue los empleados con vacaciones. Se forma  *
     * una lista que se devuelve para posteriormente enviarla al back.                                                            *
     ******************************************************************************************************************************/

    listaVacacionesExport(){   
      
      let lista = [];
      
      for(let i=0; i < this.empleadosVacaciones.length; i++){

        let emp = this.empleadosVacaciones[i];
        
        if (emp !== "undefined" && emp.first !== "undefined" && emp.first.idCiaEmpleado !== "undefined"){          

            empleadosService.getEmployeesByIdCia(emp.first.idCiaEmpleado).then((response) => {        

              let ob = {
                "idCiaEmpleado": response.data.idCiaEmpleado,
                "nombreEmpleado": response.data.nombre + ' ' + response.data.primerApellido + ' ' + response.data.segundoApellido,
                "nombreManager": response.data.manager.nombre + ' ' + response.data.manager.primerApellido + ' ' + response.data.manager.segundoApellido,
                "diasVacacionesPasado": response.data.diasVacacionesPasado,
                "diasVacacionesPresente": response.data.diasVacacionesPresente,
                "diasVacacionesFuturo": response.data.diasVacacionesFuturo          
              }  

              lista.push(ob); 

          })                  
        }  
      }
      return lista;
    },

    confirmExportVacacionesRestantes(){

      this.selectedIds = this.$refs.componenteCabecera.selectedIdsEmployees
      if(this.selectedIds.length===0){
        this.gestionAvisos('question',this.$t('tExportHolidays'),this.$t('lExportHolidays'), true, true)
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              if (result.isConfirmed) {
                this.exportConsultaVacacionesRestantes()
              }
            })
          } else {
            this.exportConsultaVacacionesRestantes()
      }
    },

    /*************************************************************************************************************************************
     * Modificación: La función "exportConsultaVacacionesRestantes" recibe la lista de empleados con vacaciones que retorna              *
     * la función "listaVacacionesExport", y mediante un timer de 500 ms, se logra que la lista se complete sin que se                   *
     * acuda al back antes de tiempo (se probó a realizar la función "listaVacacionesExport" con "async-await", pero no dio resultado).  *
     * Una vez la lista se completa, el timer acaba y se realiza el envío al back de dicha lista.                                        *
     *************************************************************************************************************************************/
     
    exportConsultaVacacionesRestantes(){

      // Activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lProcessingExcel')
      this.getDatosFromCabecera()
      if(typeof this.selectEstado === "undefined") this.selectEstado = ""
   
        let vacacionesLista;
        vacacionesLista = this.listaVacacionesExport();

        this.timer = setTimeout(() => {

            vacacionesService.exportVacacionesRestantes(vacacionesLista, this.$route.params.originView)
            .then((response) => {

            this.dialogLoadSpinner = false
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', `ConsultaVacacionesRestantes.${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`);
            document.body.appendChild(link);
            link.click();

          }).catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
        }, 500)
    },

    exportConsulta(){
      // Activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lProcessingExcel')
      this.getDatosFromCabecera()
      if(typeof this.selectEstado === "undefined") this.selectEstado = ""
      vacacionesService.exportConsulta(this.$route.params.originView, this.selectedIds.toString(), this.selectedProyectoId.toString(), this.managerSelectedIds.toString(), this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado, this.selectedProjects.toString())
          .then((response) => {
            this.dialogLoadSpinner = false
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', `VacacionesConsultaAdmin.${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`);
            document.body.appendChild(link);
            link.click();

          }).catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
    },
    getDatosFromCabecera(){
      /**Para acceder a variables del hijo */
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectEstado = this.$refs.componenteCabecera.selectEstadoVacaciones
      this.managerSelectedIds = this.$refs.componenteCabecera.managerSelectedIds
      this.selectedIdsEmployees = this.$refs.componenteCabecera.selectedIdsEmployees
      this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
      this.selectedProjects = this.$refs.componenteCabecera.selectedProName
    },
    getId(){
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado
    },
  },
  computed: {
    getFlagExport(){
      return this.empleadosVacaciones.length > 0;
    },
    pageTitle() {
    switch(this.$route.params.originView){
      case "administraciónRRHH":
        return this.$t('tConsultAdminVacations')
      case "director":
        return this.$t('tConsultDirectorVacations')
      case "responsableTécnico":
        return this.$t('tConsultRtVacations')
      case "manager":
        return this.$t('tConsultManagerVacations')
      case "validador":
        return this.$t('tConsultValidadorVacations') 
      default: return ''
      }
    },
    isDark(){
      return this.$vuetify.theme.dark
    },

    headerFinalTabla(){
      let header = []
      let p = {
        text: this.$t('lCode'),
        value: 'codigo',
        width: '100',
        class: ['headerTableColor'],
        align: 'left',
        sortable: false,
      }
      header.push(p)
      let q = {
        text: this.$t('lEmployee'),
        value: 'nombreCompleto',
        width: '240',
        class: ['headerTableColor'],
        align: 'left',
        sortable: false,
      }
      header.push(q)
      let r = {
        text: this.$t('lManager'),
        value: 'manager',
        width: '240',
        class: ['headerTableColor'],
        align: 'left',
        sortable: false,
      }
      header.push(r)
      let s = {
        text: this.$t('lPastDays'),
        value: 'diasPasados',
        width: '100',
        class: ['headerTableColor'],
        align: 'left',
        sortable: false,
      }
      header.push(s)
      let t = {
        text: this.$t('lPresentDays'),
        value: 'diasPresentes',
        width: '100',
        class: ['headerTableColor'],
        align: 'left',
        sortable: false,
      }
      header.push(t)
      let u = {
        text: this.$t('lFutureDays'),
        value: 'diasFuturos',
        width: '100',
        class: ['headerTableColor'],
        align: 'left',
        sortable: false,
      }
      header.push(u)

      return header;
    },

    headersFinal() {
      let header = []
      let p = {
        text: this.$t('lCode'),
        value: 'codigo',
        width: '100',
        class: ['headerTableColor'],
        align: 'left',
        sortable: false,
      }
      header.push(p)
      let q = {
        text: this.$t('lEmployee'),
        value: 'nombreCompleto',
        width: '240',
        class: ['headerTableColor'],
        align: 'left',
        sortable: false,
      }
      header.push(q)
      let r = {
        text: this.$t('lManager'),
        value: 'manager',
        width: '240',
        class: ['headerTableColor'],
        align: 'left',
        sortable: false,
      }
      header.push(r)
      let s = {
        text: this.$t('hTotal'),
        value: 'total',
        width: '60',
        class: ['headerTableColor'],
        align: 'left',
        sortable: false,
      }
      header.push(s)
      // tengo que recorrer desde fecha inicio hasta fecha fin poniendo 1 y 0
      let inicio = new Date(this.fechaInicio + '-01')
      let fin = new Date(this.fechaFin + '-31')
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
          value: inicio.getFullYear() + '.' + (inicio.getMonth() + 1) + '.' + inicio.getDate(),
          width: "90",
          class: ['headerTableColor'],
          cellClass:'headerTableColor',
          align: "center",
          sortable: false,
        }
        header.push(o);
        inicio.setDate(inicio.getDate() + 1);
      }
      return header;
    },

    listaVacaciones(){

      let list = []         

      this.empleadosVacaciones.forEach(function (emp){
        if (typeof emp.first.idCiaEmpleado !== "undefined") {
        
          empleadosService.getEmployeesByIdCia(emp.first.idCiaEmpleado)          
            .then((response) => {   

                let ob = {
                  "codigo": response.data.idCiaEmpleado,
                  "nombreCompleto": response.data.nombre + ' ' + response.data.primerApellido + ' ' + response.data.segundoApellido,
                  "manager": emp.first.manager.nombre + ' ' + emp.first.manager.primerApellido + ' ' + emp.first.manager.segundoApellido,
                  "diasPasados": response.data.diasVacacionesPasado,
                  "diasPresentes": response.data.diasVacacionesPresente,
                  "diasFuturos": response.data.diasVacacionesFuturo          
                }           
                list.push(ob)      
          })          
        }        
      })

      return list;
  },

    listaFinal(){
      let lista = []
      let fInicio = new Date(this.fechaInicio + '-01')
      let fFin = new Date(this.fechaFin + '-31')
      this.empleadosVacaciones.forEach(function (emp){
        if(emp.second.length !== 0){
          let ob = {
            codigo: emp.first.idCiaEmpleado,
            nombreCompleto: emp.first.nombre + ' ' + emp.first.primerApellido + ' ' + emp.first.segundoApellido,
            manager: emp.first.manager.nombre + ' ' + emp.first.manager.primerApellido + ' ' + emp.first.manager.segundoApellido
          }
          let fechaPuntero = new Date(fInicio)
          while(fFin.getTime() > fechaPuntero.getTime()){
            if(fechaPuntero.getDay() == 6){
              ob[fechaPuntero.getFullYear() + '.' + (fechaPuntero.getMonth() + 1) + '.' + fechaPuntero.getDate()] = 'Sábado'
            }else if(fechaPuntero.getDay() == 0){
              ob[fechaPuntero.getFullYear() + '.' + (fechaPuntero.getMonth() + 1) + '.' + fechaPuntero.getDate()] = 'Domingo'
            }else{
              ob[fechaPuntero.getFullYear() + '.' + (fechaPuntero.getMonth() + 1) + '.' + fechaPuntero.getDate()] = 0
            }
            fechaPuntero.setDate(fechaPuntero.getDate() + 1)
          }
          let contadorTotal = 0;
          emp.second.forEach(function (validacionVacacionesDTO) {
            validacionVacacionesDTO.periodosVacaciones.forEach(function (per) {
              let fechaPuntero2 = new Date(per.fechaInicio)
              let finPer = new Date(per.fechaFin)
              while(finPer.getTime() >= fechaPuntero2.getTime()){
                ob[fechaPuntero2.getFullYear() + '.' + (fechaPuntero2.getMonth() + 1) + '.' + fechaPuntero2.getDate()] =
                    validacionVacacionesDTO.solicitudesVacaciones.estadoVacaciones.estado
                fechaPuntero2.setDate(fechaPuntero2.getDate() + 1)
              }
            })
          })
          Object.values(ob).forEach(function (elemento){
            if(elemento !== 0 && elemento !== 'Sábado' && elemento !== 'Domingo') contadorTotal = contadorTotal +1
          })
          // poner el total de 1s por persona
          ob["total"] = contadorTotal - 3
          lista.push(ob)
        }
      })
      return lista;
    },
    getAbstract(){
      let contadorValidadas = 0
      let contadorCanceladas = 0
      let contadorDisfrutadas = 0
      let contadorRechazadas = 0
      let contadorPendientes = 0
      let contadorDisfrutadaPendiente = 0
      if(this.empleadosVacaciones !== null){
        this.listaFinal.forEach(element => Object.values(element).forEach(function (e){
          e == 'Cancelada' ? contadorCanceladas = contadorCanceladas + 1 : ''
          e == 'Validada' ? contadorValidadas = contadorValidadas + 1 : ''
          e == 'Disfrutada' ? contadorDisfrutadas = contadorDisfrutadas + 1 : ''
          e == 'Rechazada' ? contadorRechazadas = contadorRechazadas + 1 : ''
          e == 'Pendiente' ? contadorPendientes = contadorPendientes + 1 : ''
          e == 'Disfrutada/Pendiente' ? contadorDisfrutadaPendiente = contadorDisfrutadaPendiente + 1 : ''
        }))
      }
      let object = {}
      object['Cancelada'] = contadorCanceladas
      object['Disfrutada'] = contadorDisfrutadas
      object['Validada'] = contadorValidadas
      object['Rechazada'] = contadorRechazadas
      object['Pendiente'] = contadorPendientes
      object['Disfrutada/Pendiente'] = contadorDisfrutadaPendiente
      return object
    }
  },
  created() {
    this.getId()
    this.$watch(
      () => this.$route.params.originView, (toParams, previousParam) => {
        this.empleadosVacaciones = []
        this.$refs.componenteCabecera.filterStartMonth = ''
        this.$refs.componenteCabecera.filterFinalMonth = ''
        this.$refs.componenteCabecera.selectEstadoVacaciones = []
        this.$refs.componenteCabecera.managerSelectedIds = []
        this.$refs.componenteCabecera.selectedIdsEmployees = []
        this.$refs.componenteCabecera.selectedProyectoId = []
      }
    )
  }
}
</script>
