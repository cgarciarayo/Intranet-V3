<template>
  <div >
    <load-spinner
        :dialogLoadSpinner="dialogLoadSpinner"
        :message="message"/>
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
        :persistent="isPersistent">
    </dialog-avisos>
    <componente-cabecera :page-title="pageTitle"
                         @datosParaBuscar="buscarInformacion"
                         :flag-search-with-pagination-name="true"
                         :flag-with-cia-code="true">
    </componente-cabecera>
    <componente-dialogo ref="componenteDialogoAlta"
                        :ancho="ajusteDialog"
                        :cerrar="closeSave"
                        :dialogo="dialogAssignRoles"
                        :flagAltaRoles="true"
                        @guardarDatos="saveAssignRoles"
                        :headers="assignHeaders"
                        :itemKey="itemKey"
                        :roles="rolesEmpleados"
                        @guardarRolSelector="returnEmpleadosForSelected"
                        @guardarRolesEmpleado="saveRolesEmployee"
                        :singleSelection="singleSelection"
                        :titulo="this.$t('tAssignRoles')">
    </componente-dialogo>
    <componente-dialogo ref="componenteDialogoEditar"
                        :ancho="ajusteDialog"
                        :cerrar="closeEdit"
                        :dialogo="dialogEditRoles"
                        :flagEditarRoles="true"
                        @guardarDatos="saveChecksRoles"
                        @guardarRolSeleccionadoCheck="guardarRolSeleccionadoCheck"
                        :roles="rolesEmpleados"
                        :titulo="tituloEditar">
    </componente-dialogo>
    <componente-tabla-paginacion-back
        :elements="elements"
        :headers="headers"
        :call-edit="editItem"
        :page.sync="optionsTable.page"
        :total-pages="optionsTable.totalPages"
        :total-items="optionsTable.totalItems"
        @updateData="actualizarTablaRoles"
        :optionsTable="optionsTable"
    ></componente-tabla-paginacion-back>

  </div>
</template>

<script>
import {rolesService} from '@/services/mantenimiento/roles.service'
import ComponenteCabecera from "@/components/ComponenteCabecera"
import dialogAvisos from "@/components/Avisos/Dialog";
import LoadSpinner from '../../components/LoadSpinner.vue'
import ComponenteDialogo from '../../components/ComponenteDialogo.vue';
import ComponenteTablaPaginacionBack from "@/components/ComponenteTablaPaginacionBack";

export default {
  components: {
    ComponenteTablaPaginacionBack,
    ComponenteCabecera,
    ComponenteDialogo,
    dialogAvisos,
    LoadSpinner,
  },
  data() {
    return {
      itemsPage: 10,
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

      isResponsible: 0, //Valdrá 0 cuando no sea responsable, 1 - RT, 2 - RC, 3 - RT && RC
      elements: [],
      assignElements: [],
      userTextFilter: '',
      assignSearch: '',
      selectedRole: '',
      selectedEmployees: [],
      selectedCheckRoles: [],
      dialogAssignRoles: false,
      dialogEditRoles: false,
      itemKey: "idCiaEmpleado",
      singleSelection: false,
      rolesEmpleados: [
        {label: this.$t('lRoleAdmin'), idRol: 1},
        {label: this.$t('lRoleComunicacion'), idRol: 3},
        {label: this.$t('lRoleDirector'), idRol: 4},
        {label: this.$t('lRoleJefeProyecto'), idRol: 5},
        {label: this.$t('lRoleManager'), idRol: 6},
        {label: this.$t('lRoleRespComercial'), idRol: 7},
        {label: this.$t('lRoleValidador'), idRol: 9}
      ],
      editedIndex: -1,
      editedItem: {
        id: -1,
        nombre: null,
      },
      optionsTable: {
        page: 1,
        itemsPerPage: 10,
        totalItems: 0,
        totalPages: 0,
      },
      headers: [
        {
          text: this.$t('lCode'),
          value: 'idCiaEmpleado',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '10%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lName'),
          value: 'nombre',
          cellClass: 'text-truncate',
          align: 'left',
          width: 100,
          sortable: true,
          filterable: true,
          class: "headerTableColor"
        },
        {
          text: this.$t('lRoles'),
          value: 'roles',
          cellClass: 'text-truncate',
          align: 'left',
          width: '50%',
          sortable: false,
          filterable: false,
          class: "headerTableColor"
        },
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%', class: "headerTableColor"}
      ],
      assignHeaders: [
        {
          text: this.$t('lCode'),
          value: 'idCiaEmpleado',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '20%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lName'),
          value: 'nombre',
          cellClass: 'text-truncate truncate-config',
          align: 'left',
          width: '70%',
          sortable: true,
          filterable: true,
          class: "headerTableColor"
        },
      ],
      //Spinner
      dialogLoadSpinner: false,
      message: '',
    }
  },
  mounted() {
    this.getRoles();
  },
  methods: {
    activaSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivaSpinner() {
      this.dialogLoadSpinner = false
    },
    buscarInformacion(userTextFilter) {
      if (userTextFilter === null){
        userTextFilter = '';
      }
      this.userTextFilter = userTextFilter
      this.actualizarTablaRoles({itemsPerPage : this.optionsTable.itemsPerPage, page : 1})
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp() : ''
    },
    addItem() {
      this.editedIndex = -1
      this.editedItem = {}
      this.dialogAssignRoles = true
    },
    editItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEditRoles = true
      this.selectedCheckRoles = []
      let roles = item.roles
      for (let ctRoles of roles) {
        if (ctRoles.idRol !== 8) {
          this.selectedCheckRoles.push(ctRoles.idRol)
        }
      }
      this.$refs.componenteDialogoEditar.rolSeleccionadoCheck = this.selectedCheckRoles
    },
    saveAssignRoles() {
      let idCiasEmpleado = []
      for (let employee of this.selectedEmployees) {
        idCiasEmpleado.push(employee.idCiaEmpleado)
      }
      if (this.selectedRole && idCiasEmpleado.length > 0) {
        this.activaSpinner()
        this.message = this.$t('lSaving')
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        rolesService.assignRoleToEmployees(this.selectedRole, idCiasEmpleado,userLogged)
            .then(() => {
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivaSpinner()
              this.getRoles()
            })
        this.dialogAssignRoles = false
        this.selectedRole = ''
        this.selectedEmployees = []
        this.assignSearch = ''
      }
    },
    guardarRolSeleccionadoCheck(rolesCheck) {
      this.selectedCheckRoles = rolesCheck
    },
    saveChecksRoles() {
      let roles = []
      for (let ctRoles of this.editedItem.roles) {
        roles.push(ctRoles.idRol)
      }
      let insertRoles = []
      for (let idRole of this.selectedCheckRoles) {
        if (!roles.includes(idRole)) {
          insertRoles.push(idRole)
        }
      }
      let deleteRoles = []
      for (let ctRoles of roles) {
        if (!this.selectedCheckRoles.includes(ctRoles)) {
          deleteRoles.push(ctRoles)
        }
      }
      if (insertRoles.length > 0 || deleteRoles.length > 0) {
        //Roles que se han deseleccionado
        if (!deleteRoles.includes(7) && deleteRoles.includes(5)) {
          this.isResponsible = 1//RT
        } else if (deleteRoles.includes(7) && !deleteRoles.includes(5)) {
          this.isResponsible = 2//RC
        } else if (deleteRoles.includes(7) && deleteRoles.includes(5)) {
          this.isResponsible = 3//Es RT y RC
        } else {
          this.isResponsible = 0 //Valor por defecto si el empleado no es responsable de un proyecto
        }
        //Aviso de comprobacion de que el empleado está asignado a un proyecto como RT o RC
        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        rolesService.compruebaSiResponsable(this.editedItem.idCiaEmpleado,userLogged)
            .then((response) => {
              /**
               * En el caso de que se cumpla que los roles que se han borrado sean los mimos a los que está asignado
               * como responsable
               */
              if (this.proveRoles(response.data.idRoles) !== 0 && this.isResponsible !== 0) {
                this.gestionAvisos('warning', this.$t('tInfoAlert'), this.setMessageToDialog, false, true)
                this.$refs.modalDialog.popUpPromise()
                    .then((result) => {
                      if (result.isConfirmed) {
                        this.assignAndDeleteRoles(insertRoles, deleteRoles)
                      }
                      this.buttonYesOrNo = false
                    })
              } else {
                this.assignAndDeleteRoles(insertRoles, deleteRoles)
              }
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
      } else {
        this.gestionAvisos('warning', this.$t('tInfoAlert'), this.$t('lNoChangesAlert'), false, false)
      }
      this.dialogEditRoles = false

    },
    proveRoles(data) {
      if (!data.includes(7) && data.includes(5)) {
        return 1//RT
      } else if (data.includes(7) && !data.includes(5)) {
        return 2//RC
      } else if (data.includes(7) && data.includes(5)) {
        return 3//Es RT y RC
      } else {
        return 0 //Valor por defecto si el empleado no es responsable de un proyecto
      }
    },
    assignAndDeleteRoles(insertRoles, deleteRoles) {
      this.activaSpinner()
      this.$t('lOnlySaving')
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      //Asignación de roles
      rolesService.assignRolesToEmployee(this.editedItem.idCiaEmpleado, insertRoles,userLogged)
          .then(() => {
            //Borrado de roles
            rolesService.deleteRolesFromEmployee(this.editedItem.idCiaEmpleado, deleteRoles,userLogged)
                .then(() => {
                  this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'))
                  this.isResponsible = 0
                  this.getRoles()
                })
                .catch((error) => {
                  this.isResponsible = 0
                  this.gestionAvisos('error', this.$t('tErrorAlert'),
                      this.$t('e' + error.response.headers["errorKey"]), false, false)
                })
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivaSpinner()
            this.getRoles()
          })
    },

    /*************************************************************************************************
     * Modificación: para que se quede guardado el número de items por página seleccionado,          *
     * se ha optado por separar en dos métodos el antiguo "getRoles", que ahora solo                 *
     * estará operativo cuando se entre de primeras (mounted), mientras que para actualizar la tabla *
     * con los nuevos items por página seleccionados, se utilizará "atualizarTablaRoles",            *
     * que opera con un evento emitido desde "ComponenteTablaPaginacionBack".                        *
     *************************************************************************************************/

    actualizarTablaRoles(pageOptions,showSpinner = false) {
      if (showSpinner)
        this.activaSpinner()
      this.message = this.$t('lPerformingSearch')
      this.elements = []

      this.optionsTable.itemsPerPage = pageOptions.itemsPerPage //Mediante el evento definido en el hijo, se actualiza la tabla.
      this.optionsTable.page = pageOptions.page

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      rolesService.retrieveRoles(this.userTextFilter, 8, optionsAux,userLogged)
          .then((response) => {
            this.elements = this.transformData(response.data.content)
            this.optionsTable.totalItems = response.data.totalElements
            this.optionsTable.totalPages = response.data.totalPages
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            if (showSpinner)
              this.desactivaSpinner()
          })
    },

    getRoles(pageOptions) {
      //activamos el LoadSpinner
      this.activaSpinner()
      this.message = this.$t('lPerformingSearch')
      this.elements = []

      let optionsAux = JSON.parse(JSON.stringify(this.optionsTable))
      optionsAux.page = optionsAux.page - 1
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      rolesService.retrieveRoles(this.userTextFilter, 8, optionsAux,userLogged)
          .then((response) => {
            this.elements = this.transformData(response.data.content)
            this.optionsTable.totalItems = response.data.totalElements
            this.optionsTable.totalPages = response.data.totalPages
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
          .finally(() => {
            this.desactivaSpinner()
          })
    },
    returnEmpleadosForSelected(rol) {
      this.assignElements = []
      this.selectedRole = rol
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      rolesService.retrieveRolesExcept(this.selectedRole,userLogged)
          .then((response) => {
            this.assignElements = this.transformData(response.data)
            this.$refs.componenteDialogoAlta.elementos = this.assignElements
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    transformData(data) {
      let resultado = []
      for (let registro of data) {
        registro.nombre = registro.nombre + ' ' + registro.primerApellido + ' ' + registro.segundoApellido
        registro.roles = registro.roles.filter(ctRoles => ctRoles.idRol !== 8).sort(this.compare)
        resultado.push(registro)
      }
      return resultado
    },
    compare(a, b) {
      if (a.idRol < b.idRol) {
        return -1;
      }
      if (a.idRol > b.idRol) {
        return 1;
      }
      return 0;
    },
    saveRolesEmployee(empleados) {
      this.selectedEmployees = empleados
    },
    closeSave() {
      this.dialogAssignRoles = false
      this.selectedRole = ''
      this.selectedEmployees = []
      this.assignSearch = ''
    },
    closeEdit() {
      this.dialogEditRoles = false
      this.selectedCheckRoles = []
    }
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    ajusteDialog() {
      return this.selectedRole ? '60%' : '500px'
    },
    setMessageToDialog() {
      switch (this.isResponsible) {
        case 0:
          return this.$t('lEditAlert')
        case 1:
          return '¡Atención!, este empleado está asignado como responsable técnico al menos a un proyecto activo. ¿Desea continuar?'
        case 2:
          return '¡Atención!, este empleado está asignado como responsable comercial al menos a un proyecto activo. ¿Desea continuar?'
        case 3:
          return '¡Atención!, este empleado está asignado como responsable comercial y responsable técnico al menos a un proyecto activo. ¿Desea continuar?'
        default:
          return ''
      }
    },
    tituloEditar() {
      return this.$t('tEditRoles') + ' - ' + this.editedItem.nombre
    }
  }
}
</script>

<style scoped>

</style>
