<template>
  <div class="mt-3">
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
    />

    <componente-cabecera
        ref="componenteCabecera"
        :pageTitle="this.pageTitle"
        :flagInitialMonth="true"
        :flagFinalMonth="true"
        :flagSelectorEmployee="true"
        :flagEstadosVacaciones="true"
        :flag-selector-project="true"
        :itemsEstadoVacaciones="estadosArray"
        :searchFunction="searchVacations"
        :exportFunction="confirmExport"
    />

    <componente-tabla v-if="this.empleadosVacaciones && this.empleadosVacaciones.length > 0"
                      :elements="listaFinal"  
                      :headers="headersFinal" 
                      :flag-search="true"
                      :flag-validacion="true" 
                      :class="{ status_holidays_table_dark: isDark, status_holidays_table_light: !isDark, 
                              scrollBarHorizontal1_dark: isDark, scrollBarHorizontal1_light: !isDark,
                              status_holidays_header_dark: isDark, status_holidays_header_light: !isDark }"
                      :flag-abstract="true" :abstract="getAbstract"
                      class="class_tables_consultaIAs"
                      />

    <componente-tabla-responsiva-consulta v-if="this.empleadosVacaciones && this.empleadosVacaciones.length > 0"
                                          :headers-final="headersFinal" :data-table="listaFinal"
                                          :flag-vacaciones="true" :flag-abstract="true" :abstract="getAbstract"
                                          class="class_tables_responsive">
    </componente-tabla-responsiva-consulta>

  </div>
</template>

<script>

import LoadSpinner from "@/components/LoadSpinner"
import {gestionarErrores, mostrarSolicitudConfirmarOperacion, gestionarAvisos} from "@/mixins/gestionAvisos";
import {vacacionesService} from "@/services/vacaciones/vacaciones.service";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera";
import componenteTabla from "@/components/ComponenteTabla";
import componenteTablaResponsivaConsulta from "@/components/ComponenteTablaResponsivaConsulta";

const ESTADO_PENDIENTE = "Pendiente"
const ESTADO_RECHAZADA = "Rechazada"
const ESTADO_VALIDADA = "Validada"
const ESTADO_CANCELADA = "Cancelada"
const ESTADO_DISFRUTADA = "Disfrutada"
const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"

export default {
  name: "consultaVacacionesRT",
  mixins:[dateFormatting],
  components: {
    LoadSpinner,
    ComponenteCabecera,
    componenteTabla,
    componenteTablaResponsivaConsulta
  },
  data() {
    return {
      // Fechas de inicio y fin
      fechaInicio: '',
      fechaFin: '',
      // Modales de tiempo
      modalInit: false,
      modalFin: false,
      // Variables para el selector de empleados
      selectedEmployeesIds: [],
      userLoggedIn: {},
      idUserLoggedIn: null,
      rolesEmployee:{},
      esAdmin: false,
      esRT: false,
      // Variables para el selector de proyectos
      selectedProyectoId: [],
      selectedProjects: [],
      // Array que guarda la información con los empleados y sus vacaciones
      empleadosVacaciones: null,
      // String para filtro de búsqueda
      search: '',
      // Boolean para saber si se ha realizado la búsqueda y mostrar la tabla
      employeesSelected: false,
      // Valor seleccionado del combobox de estado
      selectEstado: "",
      // Array de estados
      estadosArray: [
        ESTADO_PENDIENTE, ESTADO_CANCELADA, ESTADO_VALIDADA, ESTADO_RECHAZADA, ESTADO_DISFRUTADA, ESTADO_DISFRUTADA_PENDIENTE
      ],
      // Modal de la carga del excel
      dialogLoadSpinner: false,
      message: null,
    }
  },
  methods: {
    
    searchVacations(){
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectEstado = this.$refs.componenteCabecera.selectEstadoVacaciones
      this.selectedEmployeesIds = this.$refs.componenteCabecera.selectedIdsEmployees
      this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
      //activamos LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t('lPerformingSearch')

        if(typeof this.selectEstado === "undefined") this.selectEstado = ""
        vacacionesService.getVacationRequestQueryRT(this.selectedEmployeesIds.toString(),this.selectedProyectoId.toString(), this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado)
            .then((response) => {
              this.empleadosVacaciones = [];
              this.empleadosVacaciones = response.data
              this.dialogLoadSpinner = false
              if(this.empleadosVacaciones.length === 0){
                gestionarAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidays'))
              } else {
                this.employeesSelected = true
              }
            })
    },
    confirmExport(){
      
        mostrarSolicitudConfirmarOperacion('question',this.$t('tExportHolidays'),this.$t('lExportVacationsRT'),
            this.$t('bCancel'),this.$t('bExport')).then((result) => {
          if (result.isConfirmed) {
            this.exportConsulta()
          }
          this.clearLists()
        })
      
    },
    clearLists(){
      this.selectedEmployeesIds = []
      this.selectedProjectsIds = []
    },
     
    exportConsulta(){
        /**Para acceder a variables del hijo */
        this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
        this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
        this.selectEstado = this.$refs.componenteCabecera.selectEstadoVacaciones
        this.selectedEmployeesIds = this.$refs.componenteCabecera.selectedIdsEmployees
        this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
        this.selectedProjects = this.$refs.componenteCabecera.selectedProName
      
        //activamos LoadSpinner
        this.dialogLoadSpinner = true
        this.message = this.$t('lProcessingExcel')

        if(typeof this.selectEstado === "undefined") this.selectEstado = ""
        vacacionesService.exportConsultaRT(this.selectedEmployeesIds.toString(), this.selectedProyectoId.toString(), this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado, this.selectedProjects.toString())
            .then((response) => {
              this.dialogLoadSpinner = false
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download',`Vacaciones Consulta RT ${this.fechaInicio}-01 ${this.fechaFin}-31.xlsx`);
              document.body.appendChild(link);
              link.click();
            }).catch((error) => {
              this.dialogLoadSpinner = false
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
         
        })
    },
    getUserLogged(){
      let user = JSON.parse(this.$store.getters.user)
      this.userLoggedIn = user
      this.rolesEmployee = user.roles
      this.idUserLoggedIn = user.idCiaEmpleado
      this.checkRolUsser()
    },
    checkRolUsser(){
      for (let i =0; i<this.rolesEmployee.length; i++){
        if(this.rolesEmployee[i].idRol===1){ //rol de admin
          this.esAdmin=true
        }else if(this.rolesEmployee[i].idRol===5){ //rol de RT
          this.esRT=true
        }
      }
    },
  
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    isDark(){
      return this.$vuetify.theme.dark
    },
    headersFinal() {
      let header = []
      let p = {
        text: this.$t('lCode'),
        value: 'codigo',
        width: '100',
        align: 'left',
        class: [ 'headerTableColor', "pt-2"],
        sortable: false
      }
      header.push(p)
      let q = {
        text: this.$t('lEmployee'),
        value: 'nombreCompleto',
        width: '240',
        class: ['headerTableColor', "pt-2"],
        align: 'left',
        sortable: false
      }
      header.push(q)
      let r = {
        text: this.$t('lManager'),
        value: 'manager',
        width: '240',
        class: ['headerTableColor', "pt-2"],
        align: 'left',
        sortable: false
      }
      header.push(r)
      let s = {
        text: 'Total',
        value: 'total',
        width: '60',
        class: ['headerTableColor', "pt-2"],
        align: 'left',
        sortable: false
      }
      header.push(s)
      // tengo que recorrer desde fecha inicio hasta fecha fin poniendo 1 y 0

      let mesFinal = this.fechaFin.slice(-2)
      if(mesFinal.charAt(0) == '0') {mesFinal = mesFinal.charAt(1)}
      let inicio = new Date(this.fechaInicio + '-01')
      let fin = new Date(this.fechaFin.substr(0,4), mesFinal, 0);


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
          value: inicio.getFullYear() + ' ' + (inicio.getMonth() + 1) + '-' + inicio.getDate(),
          width: "90",
          class: ['headerTableColor', "pt-2"],
          cellClass:'headerTableColor',
          align: "center",
          sortable: false
        };

        header.push(o);
        inicio.setDate(inicio.getDate() + 1);
      }

      return header;
    },
    listaFinal(){
      let lista = []

      let mesFinal = this.fechaFin.slice(-2)
      if(mesFinal.charAt(0) == '0') {mesFinal = mesFinal.charAt(1)}
      let fInicio = new Date(this.fechaInicio + '-01')
      let fFin = new Date(this.fechaFin.substr(0,4), mesFinal, 0);

      this.empleadosVacaciones.forEach(function (emp){
        if(emp.value.length !== 0){
          let ob = {
            codigo: emp.key.idCiaEmpleado, // Se ha puesto codigo en lugar de idCiaEmpleado para reutilizar la key de la tabla consultaResponsiva
            nombreCompleto: emp.key.nombre + ' ' + emp.key.primerApellido + ' ' + emp.key.segundoApellido,
            manager: emp.key.manager.nombre + ' ' + emp.key.manager.primerApellido + ' ' + emp.key.manager.segundoApellido
          };

          let fechaPuntero = new Date(fInicio)
          while(fFin.getTime() > fechaPuntero.getTime()){

            if(fechaPuntero.getDay() == 6){
              ob[fechaPuntero.getFullYear() + ' ' + (fechaPuntero.getMonth() + 1) + '-' + fechaPuntero.getDate()] = 'Sábado'
            }else if(fechaPuntero.getDay() == 0){
              ob[fechaPuntero.getFullYear() + ' ' + (fechaPuntero.getMonth() + 1) + '-' + fechaPuntero.getDate()] = 'Domingo'
            }else{
              ob[fechaPuntero.getFullYear() + ' ' + (fechaPuntero.getMonth() + 1) + '-' + fechaPuntero.getDate()] = 0
            }
            fechaPuntero.setDate(fechaPuntero.getDate() + 1)
          }
          let contadorTotal = 0;
          emp.value.forEach(function (validacionVacacionesDTO) {

            validacionVacacionesDTO.periodosVacaciones.forEach(function (per) {
              let fechaPuntero2 = new Date(per.fechaInicio)
              let finPer = new Date(per.fechaFin)
              while(finPer.getTime() >= fechaPuntero2.getTime()){

                ob[fechaPuntero2.getFullYear() + ' ' + (fechaPuntero2.getMonth() + 1) + '-' + fechaPuntero2.getDate()] =
                   validacionVacacionesDTO.solicitudesVacaciones.estadoVacaciones.estado

                fechaPuntero2.setDate(fechaPuntero2.getDate() + 1)
              }
            })
          })
         // console.log(ob)

          Object.values(ob).forEach(function (elemento){
            if(elemento !== 0 && elemento !== 'Sábado' && elemento !== 'Domingo') contadorTotal = contadorTotal +1
          })
          // poner el total de 1s por persona
          ob["total"] = contadorTotal - 3 // se le resta 4 por las columnas fijas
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

      if(this.empleadosVacaciones !== null){
        this.listaFinal.forEach(element => Object.values(element).forEach(function (e){
          e == 'Cancelada' ? contadorCanceladas = contadorCanceladas + 1 : ''
          e == 'Validada' ? contadorValidadas = contadorValidadas + 1 : ''
          e == 'Disfrutada' ? contadorDisfrutadas = contadorDisfrutadas + 1 : ''
          e == 'Rechazada' ? contadorRechazadas = contadorRechazadas + 1 : ''
          e == 'Pendiente' ? contadorPendientes = contadorPendientes + 1 : ''
        }))
      }

      let object = {}
      object['Cancelada'] = contadorCanceladas
      object['Disfrutada'] = contadorDisfrutadas
      object['Validada'] = contadorValidadas
      object['Rechazada'] = contadorRechazadas
      object['Pendiente'] = contadorPendientes


      return object
    }
  },
  mounted() {
    this.getUserLogged()
  }
}
</script>
