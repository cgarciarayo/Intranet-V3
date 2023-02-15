<template>
    <div class="mt-3">
      <LoadSpinner
          :dialogLoadSpinner.sync="dialogLoadSpinner"
          :message.sync="message"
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
  
      <componente-cabecera
          ref="componenteCabecera"
          :pageTitle="this.pageTitle"
          :flagInitialMonth="true"
          :flagFinalMonth="true"
          :flagSelectorEmployee="true"
          :flagEstadosVacaciones="true"
          :flagExpandDateRange="true"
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
                                            :headers-final="headersFinal" 
                                            :data-table="listaFinal"
                                            :flag-search="true"
                                            :flag-vacaciones="true" 
                                            :flag-abstract="true" 
                                            :abstract="getAbstract"
                                            class="class_tables_responsive"
                                            />
    </div>
  </template>
  
  <script>
  
  import LoadSpinner from "@/components/LoadSpinner"
  import {vacacionesService} from "@/services/vacaciones/vacaciones.service";
  import dateFormatting from "../../mixins/dateFormatting";
  import ComponenteCabecera from "@/components/ComponenteCabecera";
  import componenteTabla from "@/components/ComponenteTabla";
  import componenteTablaResponsivaConsulta from "@/components/ComponenteTablaResponsivaConsulta";
  import dialogAvisos from "@/components/Avisos/Dialog";
  
  const ESTADO_PENDIENTE = "Pendiente"
  const ESTADO_RECHAZADA = "Rechazada"
  const ESTADO_VALIDADA = "Validada"
  const ESTADO_CANCELADA = "Cancelada"
  const ESTADO_DISFRUTADA = "Disfrutada"
  const ESTADO_DISFRUTADA_PENDIENTE = "Disfrutada/Pendiente"
  
  export default {
    name: "consultaVacacionesValidador",
    mixins:[dateFormatting],
    components: {
      LoadSpinner,
      ComponenteCabecera,
      componenteTabla,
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
        // Modales de tiempo
        modalInit: false,
        modalFin: false,
        // Variables para el selector de empleados
        selectedEmployeesIds: [],
        userLoggedIn: {},
        idUserLoggedIn: null,
        rolesEmployee:{},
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
      /**Para acceder a variables del hijo */
      this.fechaInicio = this.$refs.componenteCabecera.filterStartMonth
      this.fechaFin = this.$refs.componenteCabecera.filterFinalMonth
      this.selectEstado = this.$refs.componenteCabecera.selectEstadoVacaciones ?? ""
      this.selectedIdsEmployees = this.$refs.componenteCabecera.selectedIdsEmployees
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

        vacacionesService.getVacationRequestQueryValidador(this.selectedIdsEmployees.toString(),this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado)
            .then((response) => {
              this.empleadosVacaciones = [];
              this.empleadosVacaciones = response.data
              this.dialogLoadSpinner = false
              if(this.empleadosVacaciones.length === 0) this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoHolidays'), false, false)
               
            })
            .catch((error) => {
              this.dialogLoadSpinner = false
            })
    },
      confirmExport(){
        
          this.gestionAvisos('question',this.$t('tExportHolidays'),this.$t('lExportVacationsRT'),
              true, true)
              this.$refs.modalDialog.popUpPromise()
                  .then((result) =>
                  {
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
          this.selectEstado = this.$refs.componenteCabecera.selectEstadoVacaciones ?? ""
          this.selectedEmployeesIds = this.$refs.componenteCabecera.selectedIdsEmployees
          this.selectedProyectoId = this.$refs.componenteCabecera.selectedProyectoId
          this.selectedProjects = this.$refs.componenteCabecera.selectedProName
          //activamos LoadSpinner
          this.dialogLoadSpinner = true
          this.message = this.$t('lProcessingExcel')
  
          vacacionesService.exportConsultaValidador(this.selectedIdsEmployees.toString(),this.fechaInicio + '-01', this.fechaFin + '-31', this.selectEstado)
              .then((response) => {
                const url = window.URL.createObjectURL(new Blob([response.data]));
                const link = document.createElement('a');
                link.href = url;
                link.setAttribute('download',`VacacionesConsultaValidador.${this.fechaInicio}-01_${this.fechaFin}-31.xlsx`);
                document.body.appendChild(link);
                link.click();
                this.dialogLoadSpinner = false

              }).catch((error) => {
                this.dialogLoadSpinner = false
                this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]))

        })
      },
      getUserLogged(){
        let user = JSON.parse(this.$store.getters.user)
        this.userLoggedIn = user
        this.rolesEmployee = user.roles
        this.idUserLoggedIn = user.idCiaEmpleado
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
          class: [ 'headerTableColor'],
          sortable: false
        }
        header.push(p)
        let q = {
          text: this.$t('lEmployee'),
          value: 'nombreCompleto',
          width: '240',
          class: ['headerTableColor'],
          align: 'left',
          sortable: false
        }
        header.push(q)
        let r = {
          text: this.$t('lManager'),
          value: 'manager',
          width: '240',
          class: ['headerTableColor'],
          align: 'left',
          sortable: false
        }
        header.push(r)
        let s = {
          text: 'Total',
          value: 'total',
          width: '60',
          class: ['headerTableColor'],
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
            class: ['headerTableColor'],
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
      let fInicio = new Date(this.fechaInicio + '-01')
      let fFin = new Date(this.fechaFin + '-31')

      this.empleadosVacaciones.forEach(function (emp){
        if(emp.second.length !== 0){
          let ob = {
            codigo: emp.first.idCiaEmpleado,
            nombreCompleto: emp.first.nombre + ' ' + emp.first.primerApellido + ' ' + emp.first.segundoApellido,
            manager: emp.first.manager.nombre + ' ' + emp.first.manager.primerApellido + ' ' + emp.first.manager.segundoApellido
          };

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
                    validacionVacacionesDTO.solicitudesVacaciones.estadoVacaciones.estado,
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
  }
}
</script>
