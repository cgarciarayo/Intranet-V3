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
    <componente-cabecera  :page-title="pageTitle" 
                          :search="search" 
                          :filter-search-function="filterSearchFunction"
                          :add-function="addItem"
                          :flag-search="true">
    </componente-cabecera>
    <!-- Dialog de asignar los roles a uno o varios usuarios -->
    <v-dialog v-model="dialogAssignRoles" @click:outside="closeSave" persistent :max-width="ajusteDialog">
      <v-card tile color="background3" class="pa-8">
        <v-row>
          <h3 class="ml-6 mb-4 mt-2">{{$t('tAssignRoles')}}</h3>
        </v-row>
        <div class="py-4">
          <v-container>
            <v-row justify="space-between">
              <v-col cols="12" md="6" sm="6">
                <v-autocomplete outlined class="text-field-class"
                                :items="rolesEmpleados" v-model="selectedRole"
                                item-text="label" item-value="idRol"
                                :label="$t('lSelectRol')" v-on:change="returnEmpleadosForSelected">
                </v-autocomplete>
              </v-col>
              <v-col cols="12" md="6" v-if="selectedRole">
                <v-text-field
                    outlined
                    class="text-field-class"
                    v-model="assignSearch"
                    append-icon="mdi-magnify"
                    :label="$t('lFilterEUCode')"
                    single-line
                    hide-details
                ></v-text-field>
              </v-col>
            </v-row>
            <v-row class="mb-4" v-if="selectedRole">
              <v-col cols="12" md="12">
                <componente-tabla-selecable
                  :headers="assignHeaders"
                  :elements="assignElements"
                  :search="assignSearch"
                  :item-key="itemKey"
                  :selection="singleSelection"
                  @saveObjects="saveRolesEmployee">
                </componente-tabla-selecable>
              </v-col>
            </v-row>
          </v-container>
        </div>
        <v-row class="justify-start">
          <v-col cols="12" md="6" sm="6">
            <v-btn color="primary" @click="saveAssignRoles">{{ $t('bSave') }}</v-btn>
          </v-col>
          <v-col cols="12" md="6" sm="6">
            <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"  @click="closeSave">{{ $t('bCancel') }}</v-btn>
          </v-col>
        </v-row>
      </v-card>
    </v-dialog>
    <!-- Dialog de editar los roles de un empleado-->
    <v-dialog v-model="dialogEditRoles"
              persistent
              max-width="40%"
              @click:outside="closeEdit">
      <v-card tile color="background3" class="pa-3">
        <v-row class="mt-5 ml-8">
          <h3>{{ $t('tEditRoles') }} - {{ editedItem.nombre }}</h3>
        </v-row>
        <v-card-text class="pb-0 pt-4">
          <v-col cols="12" md="12">
            <span v-for="rol in rolesEmpleados" v-bind:key="rol.idRol">
              <v-checkbox v-model="selectedCheckRoles" :label="rol.label"
                          :value="rol.idRol" :key="rol.idRol">
              </v-checkbox>
            </span>
          </v-col>
        </v-card-text>
        <v-card-actions>
          <v-row class="mx-2 mb-3 justify-start">
            <v-col cols="auto">
              <v-btn color="primary" @click="saveChecksRoles">{{ $t('bSave') }}</v-btn>
            </v-col>
            <v-col cols="auto">
              <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"  @click="closeEdit">{{ $t('bCancel') }}</v-btn>
            </v-col>
          </v-row>
        </v-card-actions>
      </v-card>

    </v-dialog>
    <componente-tabla :elements="filteredElements" :headers="headers" :call-edit="editItem"
                      :flagRoles="true"></componente-tabla>
  </div>
</template>

<script>
import { rolesService } from '@/services/mantenimiento/roles.service'
import componenteTabla from "@/components/ComponenteTabla"
import ComponenteCabecera from "@/components/ComponenteCabecera"
import dialogAvisos from "@/components/Avisos/Dialog";
import componenteTablaSelecable from "@/components/componenteTablaSelecable"
import LoadSpinner from '../../components/LoadSpinner.vue'


export default {
  components:{
    componenteTabla,
    ComponenteCabecera,
    dialogAvisos,
    LoadSpinner,
    componenteTablaSelecable
  },
  data () {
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

      isResponsible: 0, //Valdrá 0 cuando no sea responsable, 1 - RT, 2 - RC, 3 - RT && RC
      elements: [],
      assignElements: [],
      search: '',
      assignSearch: '',
      selectedRole: '',
      selectedEmployees: [],
      selectedCheckRoles: [],
      dialogAssignRoles: false,
      dialogEditRoles: false,
      itemKey: "idCiaEmpleado",
      singleSelection: false,
      rolesEmpleados: [
        {label: this.$t('lRoleAdmin'), idRol:1},
        {label: this.$t('lRoleAdminIQA'), idRol:2},
        {label: this.$t('lRoleComunicacion'), idRol:3},
        {label: this.$t('lRoleDirector'), idRol:4},
        {label: this.$t('lRoleJefeProyecto'), idRol:5},
        {label: this.$t('lRoleManager'), idRol:6},
        {label: this.$t('lRoleRespComercial'), idRol:7},
        {label: this.$t('lRoleValidador'), idRol:9}
      ],
      editedIndex: -1,
      editedItem: {
        id: -1,
        nombre: null,
      },
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', sortable: true, filterable: true, width: '10%' ,class: "headerTableColor"},
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate', align: 'left', width: 100, sortable: true, filterable: true ,class: "headerTableColor"},
        { text: this.$t('lRoles'), value: 'roles', cellClass: 'text-truncate', align: 'left', width: '50%', sortable: false, filterable: false ,class: "headerTableColor"},
        { value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' ,class: "headerTableColor"}
      ],
      assignHeaders: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', sortable: true, filterable: true, width: '20%' ,class: "headerTableColor"},
        { text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: '70%', sortable: true, filterable: true ,class: "headerTableColor"},
      ],

      //Spinner
      dialogLoadSpinner: false,
      message: '',

    }
  },
  mounted () {
    this.getRoles()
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
    filterSearchFunction(search) {
      this.search = search
    },
    addItem (){
      this.dialogAssignRoles = true
    },
    editItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEditRoles = true
      this.selectedCheckRoles = []
      let roles = item.roles
      for (let ctRoles of roles){
        if(ctRoles.idRol !== 8){
          this.selectedCheckRoles.push(ctRoles.idRol)
        }
      }
    },
    saveAssignRoles () {
      let idCiasEmpleado = []
      for(let employee of this.selectedEmployees){
        idCiasEmpleado.push(employee.idCiaEmpleado)
      }
      if(this.selectedRole && idCiasEmpleado.length > 0){
        rolesService.assignRoleToEmployees(this.selectedRole, idCiasEmpleado)
          .then(() => {
            this.getRoles()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
        
        this.dialogAssignRoles = false
        this.selectedRole=''
        this.selectedEmployees=[] 
        this.assignSearch=''
      }
    },

    saveChecksRoles () {
      let roles = []
      for(let ctRoles of this.editedItem.roles){
        roles.push(ctRoles.idRol)
      }
      let insertRoles = []
      for(let idRole of this.selectedCheckRoles){
        if(!roles.includes(idRole)){
          insertRoles.push(idRole)
        }
      }
      let deleteRoles = []
      for(let ctRoles of roles){
        if(!this.selectedCheckRoles.includes(ctRoles)) {
          deleteRoles.push(ctRoles)
        }
      }
      if(insertRoles.length > 0 || deleteRoles.length > 0){

        //Roles que se han deseleccionado
        if(!deleteRoles.includes(7) && deleteRoles.includes(5)){
          this.isResponsible = 1//RT
        }
        else if(deleteRoles.includes(7) && !deleteRoles.includes(5)){
          this.isResponsible = 2//RC
        }else if(deleteRoles.includes(7) && deleteRoles.includes(5)){
          this.isResponsible = 3//Es RT y RC
        }else{
          this.isResponsible =  0 //Valor por defecto si el empleado no es responsable de un proyecto
        }

        //Aviso de comprobacion de que el empleado está asignado a un proyecto como RT o RC

        rolesService.compruebaSiResponsable(this.editedItem.idCiaEmpleado)
            .then((response)=>{
              /**
               * En el caso de que se cumpla que los roles que se han borrado sean los mimos a los que está asignado
               * como responsable
               */
              console.log(this.proveRoles(response.data.idRoles))
              if(this.proveRoles(response.data.idRoles) != 0 && this.isResponsible != 0){
                this.gestionAvisos('warning', 'Info', this.setMessageToDialog, false, true)
                this.$refs.modalDialog.popUpPromise()
                    .then((result) => {
                      if (result.isConfirmed) {
                          this.dialogLoadSpinner = true
                          this.assignAndDeleteRoles(insertRoles, deleteRoles)
                      }
                      this.buttonYesOrNo = false
                    })
              }else{
                  this.assignAndDeleteRoles(insertRoles, deleteRoles)
              }
              })
              .catch((error) => {
                this.gestionAvisos('error',this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
              })

      }else{
        this.gestionAvisos('info', this.$t('tInfoAlert'), this.$t('lNoChangesAlert'), false, false)
      }
      this.dialogEditRoles = false

    },
    proveRoles(data){
      console.log(data)
      if(!data.includes(7) && data.includes(5)){
        return 1//RT
      }
      else if(data.includes(7) && !data.includes(5)){
        return 2//RC
      }else if(data.includes(7) && data.includes(5)){
        return 3//Es RT y RC
      }else{
        return  0 //Valor por defecto si el empleado no es responsable de un proyecto
      }
    },
    assignAndDeleteRoles(insertRoles, deleteRoles){
      //Asignación de roles
      rolesService.assignRolesToEmployee(this.editedItem.idCiaEmpleado, insertRoles)
          .then(() => {
            //Borrado de roles
            rolesService.deleteRolesFromEmployee(this.editedItem.idCiaEmpleado, deleteRoles)
                .then(() => {
                  this.dialogLoadSpinner = false
                  this.gestionAvisos('success', this.$t('tOkAlert'),this.$t('lEditAlert'))
                  this.isResponsible = 0
                  this.getRoles()
                })
                .catch((error) => {
                  this.isResponsible = 0
                  this.dialogLoadSpinner = false
                  this.gestionAvisos('error',this.$t('tErrorAlert'),
                      this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
                  this.getRoles()
                })
          })
          .catch((error) => {
            this.dialogLoadSpinner = false
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    getRoles () {
      this.elements = []
      rolesService.retrieveRoles(8)
        .then((response) => {
          this.elements = this.transformData(response.data)
        })
        .catch((error) => {
          this.gestionAvisos('error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        })
    },
    returnEmpleadosForSelected(){
      this.assignElements = []
      rolesService.retrieveRolesExcept(this.selectedRole)
          .then((response) => {
          this.assignElements = this.transformData(response.data)
        })
        .catch((error) => {
          this.gestionAvisos('error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
        }) 
    },
    transformData (data) {
      let resultado = [] 
      for (let registro of data) {
        registro.nombre = registro.nombre + ' ' + registro.primerApellido + ' ' + registro.segundoApellido
        registro.roles = registro.roles.filter(ctRoles => ctRoles.idRol !== 8).sort(this.compare)
        resultado.push(registro)
      }
      return resultado
    },
    compare( a, b ) {
      if ( a.idRol < b.idRol ){
        return -1;
      }
      if ( a.idRol > b.idRol ){
        return 1;
      }
      return 0;
    },
    saveRolesEmployee(empleados) {
      this.selectedEmployees = empleados
    },
    closeSave(){
      this.dialogAssignRoles = false
      this.selectedRole=''
      this.selectedEmployees=[]
      this.assignSearch=''
    },
    closeEdit(){
      this.dialogEditRoles = false
      this.selectedCheckRoles=[]
    }
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
    filteredElements(){
      return this.elements.filter((element) => {
          let toSearch = element.nombre

          return (this.search ? !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

        })
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
    ajusteDialog(){
      return this.selectedRole ? '55%' : '500px'
    },
    setMessageToDialog(){
      switch (this.isResponsible){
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
    }
  }
}
</script>

<style scoped>

</style>
