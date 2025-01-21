<template>
  <div>
    <componente-cabecera
      ref="componenteCabecera"
      :page-title="pageTitle"
      :flag-filter-active="true"
      @datosParaBuscar="buscarInformacion"
      :filter-active-function="getEmployees"
      :flag-search-with-pagination-cia-code="true"
      :add-function="addItem">
    </componente-cabecera>
    <dialog-avisos ref="modalDialog" :string="stringAviso" :title="titleAviso" :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon" :flag-button-cancel-or-reject="buttonAccpetOrReject" :flag-text-area="flagTextArea"
      :text-area-validation="textAreaValidation" :text-area-label="labelTextArea" :persistent="isPersistent">
    </dialog-avisos>
    <!--@update-fecha-alta-cia... Escucha el evento update-fecha-alta-cia emitido por el componente dialogo y llama al metodo handleFechaAltaCiaUpdate -->
    <componente-dialogo ref="componenteDialogo" :ancho="ancho" :cerrar="close" employees :dialogo="dialog"
      :dias-vacaciones-presente="diasVacacionesCalculadas" :flagEmpleado="true" :flagApellidos="true" :flagNombre="true"
      :flag-email-future="true"  @guardarDatos="actionSelection" :managers="managers"
      :oficinas="offices" :puestos="positions" :unidadesEjecucion="units" :titulo="itemDialogTitle"
      :decryptedActualBankAccount.sync="decryptedActualBankAccount"
      :fecha-alta-cia="editedItem.fechaAltaCia" @update-fecha-alta-cia="handleFechaAltaCiaUpdate" :key="componentKey"
      :is-editable="isEditable">
    </componente-dialogo>  
    <ComponenteTablaPaginacionBack :headers="headers" :elements="employees" :call-edit="editItem" 
      :optionsTable="optionsTable" :total-pages="optionsTable.totalPages" :total-items="optionsTable.totalItems" @updateData="actualizarTablaEmpleados">
    </ComponenteTablaPaginacionBack>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner" :message="message" />
  </div>
</template>

<script>
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import { solicitudCambioCuentaBancariaService } from '@/services/solicitudes/solicitudCambioCuentaBancaria.service'
import { calendarioService } from "@/services/mantenimiento/calendario.service";
import { ubicacionesService } from '@/services/mantenimiento/ubicaciones.service'
import { puestosService } from '@/services/mantenimiento/puestos.service'
import { oficinasService } from '@/services/oficinas/oficinas.service'
import {solicitudCambioDomicilio} from "@/services/solicitudes/solicitudCambioDomicilio";
import { unidadesEjecucionService } from '@/services/mantenimiento/unidadEjecucion.service'
import Vue from 'vue'
import VueClipboard from 'vue-clipboard2'
import { decrypt } from '@/mixins/cryptoUtilsAES'
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera"
import dialogAvisos from "@/components/Avisos/Dialog";
import LoadSpinner from '../../components/LoadSpinner.vue'
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';

Vue.use(VueClipboard)
VueClipboard.config.autoSetContainer = true
const originView = 'empleados'
const numDiasMedioPorMes = 30.436875
const numDiasMedioPorAnio = 365.2422
const numDiasVacacionesMedioPorMes = 1.83333333

export default {
  name: 'empleados',
  mixins: [dateFormatting],
  components: {
    ComponenteTablaPaginacionBack,
    ComponenteDialogo,
    ComponenteCabecera,
    dialogAvisos,
    LoadSpinner
  },
  data() {
    return {
      itemsPage: 10,
      componentKey: 0, //Variable utilizada para refrescar el formulario de dar de alta un nuevo empleado.

      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',

      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,

      nuevo: false,
      isAdmin: false,
      rolesEmployee: null,
      decryptedActualBankAccountSliced: '',
      diasVacacionesCalendario:0,
      defaultEmployee: {
        diasVacacionesPasado: 0,
        vacacionesPasadoNoCaducan: 0,
        diasVacacionesPresente: 0, diasVacacionesFuturo: 0
      },
      dialog: false,
      editedIndex: -1,
      editedItem: {},
      employeeAdressTemp:{},
      employeeAdressNormal:{},
      employeeAdressTempWithCountry:{},
      employeeAdressNormalWithCountry:{},
      employees: [],
      isEditable: true,
      encryptedActualBankAccount: '',
      decryptedActualBankAccount: '',
      filterActive: true,
      optionsTable: {
        page: 1,
        itemsPerPage: 10,
        totalItems: 0,
        totalPages: 0,
      },
      ancho: '70%',

      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '10%', class: "headerTableColor" },
        { text: this.$t('lName'), value: 'fullName', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true, class: "headerTableColor" },
        { text: this.$t('lManager'), value: 'manager', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: false, class: "headerTableColor" },
        { text: this.$t('lEmployeeJoiningDate'), value: 'fechaAltaCia', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, sortable: true, filterable: true, class: "headerTableColor" },
        { text: this.$t('lLeavingDate'), value: 'fechaBajaCia', sortable: false, align: 'left', width: '20%', class: "headerTableColor" },
        { value: 'actions', align: 'right', sortable: false, width: '10%', class: "headerTableColor" }
      ],
      managers: [],
      offices: [],
      positions: [],
      units: [],
      userTextFilter: '',
      diasAPagarAlEmpleadoDadoDeBaja: null,
      diasVacacionesCalculadas: null
    }
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tRegisterEmployee') : this.$t('tEditEmployee')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
  },
  methods: {
    /**
     * Incrementa la clave del componente (`componentKey`)  para reiniciar su estado o forzar una actualización.**/
    forceRerender() {
      this.componentKey += 1;
    },

    activarSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivarSpinner() {
      this.dialogLoadSpinner = false
    },
    buscarInformacion(userTextFilter) {
      this.userTextFilter = userTextFilter
      this.getEmployees()
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp()
      }
    },

    /*************************************************************************************************
     * Modificación: para que se quede guardado el número de items por página seleccionado,          *
     * se ha optado por separar en dos métodos el antiguo "getEmployees", que ahora solo             *
     * estará operativo cuando se entre de primeras (mounted), mientras que para actualizar la tabla *
     * con los nuevos items por página seleccionados, se utilizará "actualizarTablaEmpleados",       *
     * que opera con un evento emitido desde "ComponenteTablaPaginacionBack".                        *
     *************************************************************************************************/

    actualizarTablaEmpleados(pageOptions) {
      this.filterActive = this.$refs.componenteCabecera.filterActive
      this.message = this.$t('lPerformingSearch')
      this.activarSpinner()

      this.optionsTable.itemsPerPage = pageOptions.itemsPerPage //Mediante el evento definido en el hijo, se actualiza la tabla.
      this.optionsTable.page = pageOptions.page

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado

      empleadosService.getAllEmployees(this.filterActive, this.userTextFilter, optionsAux, userLogged)
        .then((response) => {
          this.desactivarSpinner()
          this.employees = response.data.content
          this.optionsTable.totalItems = response.data.totalElements
          this.optionsTable.totalPages = response.data.totalPages
        })
        .catch((error) => {
          this.desactivarSpinner()
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
        })
    },
    getEmployees(pageOptions, showSpinner = false) {
      this.filterActive = this.$refs.componenteCabecera.filterActive
      this.message = this.$t('lPerformingSearch')
      this.activarSpinner()
      /*****************************************************************************************
       * Modificación: para que se quede guardado el número de items por página seleccionado,  *
       * se guarda el último valor en "itemsPerPage", así se carga siempre el último valor.    *
       *****************************************************************************************/

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      empleadosService.getAllEmployees(this.filterActive, this.userTextFilter, optionsAux, userLogged)
        .then((response) => {
          this.desactivarSpinner()
          this.employees = response.data.content
          // Recorremos el array y agregamos la propiedad noMostrar si fechaBajaCia es null
          this.employees.forEach(employee => {
            if (employee.fechaBajaCia != null) {
                employee.noMostrar = true;
            }
          });
          this.optionsTable.totalItems = response.data.totalElements
          this.optionsTable.totalPages = response.data.totalPages
        })
        .catch((error) => {
          this.desactivarSpinner()
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false);
        })
    },
    getManagers() {
      let idRolManager = 6
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      empleadosService.getEmployeesByIdRol(idRolManager,userLogged)
        .then((response) => {
          this.managers = response.data
        })
    },
    getActualAccount(idCiaEmpleado) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      solicitudCambioCuentaBancariaService.retrieveActualAccount(idCiaEmpleado,userLogged)
        .then((response) => {
          if (response.data.encryptedAccount && response.data.encryptedAccount !== '') {
            this.encryptedActualBankAccount = response.data.encryptedAccount;
            this.decryptedActualBankAccount = decrypt(this.encryptedActualBankAccount);
            this.splitAccountParts(this.decryptedActualBankAccount);
          }
        })
        .catch(() => {
          this.gestionAvisos(error, 'error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        });
    },
    getPositions() {
      puestosService.retrievePositions(true)
        .then((response) => {
          this.positions = response.data
        })
    },
    getOffices() {
      oficinasService.getAllOffices(originView)
        .then((response) => {
          this.offices = response.data
        })
    },
    getUEs() {
      let filterActive = true;
      unidadesEjecucionService.getEU(filterActive)
        .then((response) => {
          this.units = response.data
        })
    },
    splitAccountParts(accountBank) {
      let countryCode = accountBank.slice(0, 2)
      let controlDigit = accountBank.slice(2, 4)
      let bankCode = accountBank.slice(4, 8)
      let bankOfficeCode = accountBank.slice(8, 12)
      let bankControlDigit = accountBank.slice(12, 14)
      let bankAccountNumber = accountBank.slice(14, 24)
      this.decryptedActualBankAccountSliced = (countryCode + ' ' + controlDigit + ' ' + bankCode + ' ' + bankOfficeCode + ' '
        + bankControlDigit + ' ' + bankAccountNumber)
      this.$refs.componenteDialogo.cuentaBancariaRealDescifrada = this.decryptedActualBankAccountSliced
    },
    actionSelection(editedItem) {
      if (editedItem.idEmpleado != null) {
        this.updateEmployee(editedItem)
      } else {
        this.newEmployee(editedItem)
      }
      this.close()
    },

    addItem() {
      this.forceRerender();
      this.nuevo = true;
      this.isEditable = true;
      this.editedItem = this.defaultEmployee;
      this.$refs.componenteDialogo.idCiaEditable = true;
      this.dialog = true;
      this.revisarCPDAlmacenDesactivado();

      this.decryptedActualBankAccount = '';
      this.encryptedActualBankAccount = '';
    },
    // Maneja el evento 'update-fecha-alta-cia' y actualiza la fecha en el estado, y llama al calculo de dias de vacaciones
    handleFechaAltaCiaUpdate(nuevaFechaAlta) {
      this.editedItem.fechaAltaCia = nuevaFechaAlta;
      this.calculaDiasVacaciones(nuevaFechaAlta);
      this.calculaDiasVacaciones(nuevaFechaAlta);

    },
    //Calcula el numero de dias de vacaciones que le correspondan 
    calculaDiasVacaciones(nuevaFechaAlta) {
      let fAlta = new Date(nuevaFechaAlta)
      //Numero de días medio por año menos el dia del año
      const diasRestantes = Math.trunc(numDiasMedioPorAnio - this.getDayOfYear(fAlta))
      //Numero de vacaciones medio por mes * díasRestantes / Número de días medio por mes
      if (fAlta.getFullYear() == new Date().getFullYear()){
        this.diasVacacionesCalculadas = Math.round((this.diasVacacionesCalendario * diasRestantes) / numDiasMedioPorAnio)
      }
    },

    /*Función que devuelve el día del año , por ejemplo en caso de que se le pase el 31 de Diciembre
     en caso de que el año tenga 365 días, devolverá 365 */
    getDayOfYear(date) {
      const startOfYear = new Date(date.getFullYear(), 0, 1);
      const diffInMilliseconds = date - startOfYear;
      const diffInDays = diffInMilliseconds / (1000 * 60 * 60 * 24);
      return Math.ceil(diffInDays);
    },
    /**
     * Determina si la fecha de alta es hoy o en el futuro 
     * para que la edición de la fecha de alta solo pueda ser para fechas posteriores o igual a la actual.
     */
    updateEditability(fechaAltaCia) {
      let fAlta = new Date(fechaAltaCia);
      let hoy = new Date();
      fAlta.setHours(0, 0, 0, 0);
      hoy.setHours(0, 0, 0, 0);
      if (fAlta >= hoy) {
        this.isEditable = true;
      } else {
        this.isEditable = false;
      }
    },
    
    editItem (item) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      if (!this.nuevo) {
        this.editedIndex = this.employees.indexOf(item);
        this.editedItem = Object.assign({}, item);
      }

      // Descifrar la cuenta bancaria
      if (this.editedItem.cuentaBancaria) {
        this.editedItem.cuentaBancaria = decrypt(this.editedItem.cuentaBancaria);
      }

      // Llama al método para actualizar la editabilidad
      this.updateEditability(this.editedItem.fechaAltaCia);
      this.nuevo = this.editedIndex === -1;
      this.$refs.componenteDialogo.editedItem = this.editedItem;
      this.$refs.componenteDialogo.editedIndex = this.editedIndex;

      solicitudCambioDomicilio.retrieveDomicilioHabitual(this.editedItem.idCiaEmpleado, userLogged).then((response) => {
          this.employeeAdressNormal = response.data
          ubicacionesService.getPaisAndProvincia(response.data.idPais,response.data.idProvincia).then((response) => {
          if (response.data[0] != null ){
            this.employeeAdressNormal.pais = response.data[0]
          }
          if(response.data[1]!= null){
            this.employeeAdressNormal.localidad = this.employeeAdressNormal.localidad + " (" + response.data[1] + ")"
          }
          if(this.employeeAdressNormal.nombreVia != null){
            this.employeeAdressNormal.direccion = this.employeeAdressNormal.tipoVia + " " + this.employeeAdressNormal.nombreVia
          }
          if(this.employeeAdressNormal.piso !=null && this.employeeAdressNormal.puerta !=null){
            this.employeeAdressNormal.pisoPuerta = this.employeeAdressNormal.piso + " " + this.employeeAdressNormal.puerta
          }  
      })
      .catch((error) => {
              console.log(error)
            })
      })
      .catch((error) => {
              console.log(error)
            })
      solicitudCambioDomicilio.retrieveDomicilioProvisional(this.editedItem.idCiaEmpleado, userLogged).then((response) => {
        this.employeeAdressTemp = response.data
        ubicacionesService.getPaisAndProvincia(response.data.idPais,response.data.idProvincia).then((response) => {
          if (response.data[0] != null ){
            this.employeeAdressTemp.pais = response.data[0]
          }
          if(response.data[1]!= null){
            this.employeeAdressTemp.localidad = this.employeeAdressTemp.localidad + " (" + response.data[1] + ")"
          }
          if(this.employeeAdressTemp.nombreVia != null){
            this.employeeAdressTemp.direccion = this.employeeAdressTemp.tipoVia + " " + this.employeeAdressTemp.nombreVia
          }
          if(this.employeeAdressTemp.piso !=null && this.employeeAdressTemp.puerta !=null){
            this.employeeAdressTemp.pisoPuerta = this.employeeAdressTemp.piso + " " + this.employeeAdressTemp.puerta
          }
        this.$refs.componenteDialogo.employeeAdressNormal = this.employeeAdressNormal
        this.$refs.componenteDialogo.employeeAdressTemp = this.employeeAdressTemp
      })
      .catch((error) => {
              console.log(error)
            })
      })
      .catch((error) => {
              console.log(error)
            })

      
      //this.dialog = true;
      this.revisarCPDAlmacenDesactivado();
      this.getActualAccount(item.idCiaEmpleado);
      this.$refs.componenteDialogo.idCiaEditable = false;
      this.dialog = true;
    },


    /****************************************************************************************
     * Modificación: cuando al dar de alta un nuevo empleado se reciba '' como respuesta,   *
     * es porque el código introducido ya existía para otro empleado, por lo que no se      *
     * guardará en BBDD y se mostrará el mensaje de error al usuario.                       *
     ****************************************************************************************/
    newEmployee(editedItem) {
      if (!editedItem.diasVacacionesPasado)
        editedItem.diasVacacionesPasado = "0";
      // Con esto se hace que solo la primera letra de cada uno sea mayuscula
      editedItem.nombre = editedItem.nombre.charAt(0).toUpperCase() + editedItem.nombre.slice(1).toLowerCase();
      editedItem.primerApellido = editedItem.primerApellido.charAt(0).toUpperCase() + editedItem.primerApellido.slice(1).toLowerCase();
      if (editedItem.segundoApellido)
        editedItem.segundoApellido = editedItem.segundoApellido.charAt(0).toUpperCase() + editedItem.segundoApellido.slice(1).toLowerCase();
      
      this.message = this.$t('lPerformingOperation');
      this.activarSpinner();
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      empleadosService.newEmployee(editedItem,userLogged)
        .then((response) => {
          if(response.data == '')
          {
            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lExistingEmployee'), false, false)
            this.$refs.componenteDialogo.limpiar = false
          }else if(response.data.email == null || response.data.email == ''){
            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lExistingEmployeeEmail'), false, false)
            this.$refs.componenteDialogo.limpiar = false
          }else{
            this.filterActive = this.$refs.componenteCabecera.filterActive
            this.getEmployees()
            this.resetearEditedItem()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            this.$refs.componenteDialogo.limpiar = true
          }
        })
        .catch((error) => {
          if(error.response.data.errorKey == "9999" && error.response.data.message == 'email already exists'){
                  this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e1791'), false, false)
            }else{
              this.gestionAvisos('error', this.$t('tErrorAlert'),this.$t('e' + error.response.data.errorKey), false, false)
            }
        })
        .finally(()=>{
          this.desactivarSpinner();
        })
    },
    updateEmployee(editedItem) {
      this.message = this.$t('lPerformingOperation');
      this.activarSpinner();
      if (editedItem.fechaBajaCia != "" && editedItem.fechaBajaCia != null) {
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        const getDiasAPagar = new Promise((resolve) => {
          empleadosService.calculaDiasAPagar(this.editedItem.idCiaEmpleado, this.editedItem.fechaBajaCia,userLogged)
          .then((response) => {
            resolve(response.data)
          })
          .catch((error) => {
              console.log(error)
            })
            .finally(()=>{
              this.desactivarSpinner();
            })
        })

        getDiasAPagar
          .then((response) => {
            if (response[0] === 0) {
              this.gestionAvisos('warning', this.$t('tInfoAlert'), ' El empleado ha gastado '
                + response[1].toString() + ' días de vacaciones de este año. ',
                false, false)
            }
            if (response[0] > 0) {
              this.gestionAvisos('warning', this.$t('tInfoAlert'), ' El empleado tiene '
                + response[0].toString() + ' días de vacaciones del año anterior. ',
                false, false)
            }
            let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
            empleadosService.updateEmployee(editedItem,userLogged)
            .then(() => {
              this.filterActive = this.$refs.componenteCabecera.filterActive
              this.getEmployees()
              this.resetearEditedItem()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            })
            .catch((error) => {
                if(error.response.data.errorKey == "1009" || error.response.data.message == 'email already exists'){
                  this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["e1009"]), false, false)
                }
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
              })

          })

      }
      else {
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        empleadosService.updateEmployee(editedItem,userLogged)
        .then(() => {
          this.filterActive = this.$refs.componenteCabecera.filterActive
          this.getEmployees()
          this.resetearEditedItem()
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
        })
        .catch((error) => {
            if(error.response.data.errorKey == "9999" && error.response.data.message == 'email already exists'){
                  this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e1791'), false, false)
                }
            else if (error.response.data.errorKey == "9999" && error.response.data.message == "Employee can't be the manager of his manager"){
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e1651'), false, false)
            }else{
              this.gestionAvisos('error', this.$t('tErrorAlert'),this.$t('e' + error.response.data.errorKey), false, false)
            }
              
          })
          .finally(()=>{
            this.desactivarSpinner();
          })
      }
    },

    //Este método deja de funcionar porque se elimina la posibilidad de activar o desactivar a un empleado
    // activateItem(editedItem) {
    //   empleadosService.activateEmployee(editedItem)
    //           .then(() => {
    //             this.filterActive = this.$refs.componenteCabecera.filterActive
    //             this.getEmployees()
    //             this.resetearEditedItem()
    //             this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
    //           })
    //           .catch((error) => {
    //             this.gestionAvisos('error', this.$t('tErrorAlert'),
    //               this.$t('e' + error.response.headers["errorKey"]), false, false)
    //           })
    // },

    deleteItem(item) {
      this.editedIndex = this.employees.indexOf(item)
      this.editedItem = Object.assign({}, item)

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      const getDiasAPagar = new Promise((resolve) => {
        empleadosService.calculaDiasAPagar(this.editedItem.idCiaEmpleado, this.editedItem.fechaBajaCia,userLogged)
          .then((response) => {
            resolve(response.data)
          })
          .catch((error) => {
            console.log(error)
          })
      })

      getDiasAPagar
        .then((response) => {
          if (response[0] === 0) {
            this.gestionAvisos('question', this.$t('tDeactivateItem'), '¿Desea dar de baja al empleado?' +
              ' El empleado ha gastado ' + response[1].toString() + ' días de vacaciones de este año. ',
              true, true)
          }
          if (response[0] > 0) {
            this.gestionAvisos('question', this.$t('tDeactivateItem'), '¿Desea dar de baja al empleado?' +
              ' El empleado tiene ' + response[0].toString() + ' días de vacaciones del año anterior. ',
              true, true)
          }
          this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              if (result.isConfirmed) {
                this.confirmarBajaEmpleado()
              } else if (result.isDismissed) {
                this.resetearEditedItem()
              }
            })
        })
    },
    confirmarBajaEmpleado() {
      this.bajaEmpleado()
      this.resetearEditedItem()
    },
    bajaEmpleado() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      empleadosService.bajaEmpleado(this.editedItem.idCiaEmpleado,userLogged)
        .then(() => {
          this.getEmployees()
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lDeactivateAlert'), false, false)
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["erroeKey"]), false, false)
        })
    },
    checkRolUser() {
      for (let i in this.rolesEmployee) {
        if (this.rolesEmployee[i].idRol === 1) { //rol de admin
          this.isAdmin = true
        }
      }
    },
    getUserLoggedRoles() {
      this.rolesEmployee = JSON.parse(this.$store.getters.user).roles
      this.checkRolUser()
    },
    close() {
      if (!this.nuevo) {
        this.editedIndex = -1
        this.editedItem = Object.assign({}, {})
      }

      this.decryptedActualBankAccount = '';
      this.encryptedActualBankAccount = '';

      this.nuevo = false
      this.dialog = false
      this.diasVacacionesCalculadas = null
    },
    revisarCPDAlmacenDesactivado() {
      this.$refs.componenteDialogo.revisarCPDAlmacenDesactivado = !(this.$refs.componenteDialogo.editedItem.idOficina === 1 || this.$refs.componenteDialogo.editedItem.idOficina === 0)
    },
    resetearEditedItem() {
      this.$refs.componenteDialogo.editedItem = this.editedItem = Object.assign({}, this.defaultEmployee)
      this.$refs.componenteDialogo.editedIndex = this.editedIndex = -1
    },
    
    getDiasDeVacacionesCalendario(){
      calendarioService.getVacationDataByIdOfficeAndYear(1, new Date().getFullYear())
        .then((response) => {
          this.diasVacacionesCalendario = response.data.diasVacaciones
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    }
  },
  mounted() {
    this.getEmployees()
    this.getManagers()
    this.getPositions()
    this.getOffices()
    this.getDiasDeVacacionesCalendario()
    this.getUEs()
    this.getUserLoggedRoles()
  }
}
</script>