<template>
  <div  id="empleados-manager">
    <componente-cabecera class="mb-10" ref="componenteCabecera"
                         :page-title="pageTitle"
                         :export-function="exportResult"
                         :search-function="searchEmployeesAssigned2Manager"
                         @dialogSelector="dialogSelector"
                         :flag-employees-managers="true"
                         :flagExport="flagExport">
                    </componente-cabecera>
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
    <v-dialog v-model="dialogEditManager" @click:outside="dialogEditManager = false" persistent width="fit-content">
      <v-card class="pa-8" color="background3">
        <v-row class="pb-4"><h3 class="ml-3">{{ itemDialogTitle }}</h3></v-row>
        <v-row>
          <v-col cols="12">
            <v-select
                v-model="editedItem.idCiaManager"
                :items="allAssignableManagers"
                :item-text="item => item.idCiaEmpleado+' - '+item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                item-value="idCiaEmpleado"
                label="Manager"
                type="number"
                :placeholder="$t('lRequiredPlaceholder')"
                required
                outlined class="text-field-class"
                :rules="[rules.required]"
            >
            </v-select>
          </v-col>
        </v-row>
        <v-row class="justificacion-botonera">
            <v-btn class="mr-5 ml-3" color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
            <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                  @click="dialogEditManager = false"
            >{{ $t('bCancel') }}</v-btn>
        </v-row>
      </v-card>
    </v-dialog>
    <v-card elevation="0" class="rounded-xl mx-3" color="background3" >
      <v-tabs-items v-model="tabDif">
        <v-card color="background3" elevation="0" class="pa-3 rounded-xl" v-if="empleadosForEachManager.length !== 0">
          <v-tabs
                  class="rounded-lg"
                  v-model="tab"
                  hide-slider
                  centered
                  background-color="background1"
                  active-class="active-tab"
                  >
            <v-tab class="ml-3" v-for="n in menu" :key="n.tab" @click="setActiveTabIdCia(n.idCiaEmpleado)">
                {{ n.idCiaEmpleado}} - {{n.nombre}} {{n.primerApellido}} {{n.segundoApellido}}
                <v-divider></v-divider>
                <!--botón para eliminar el empleado de la selección-->
                <v-btn icon small plain @click="removeTab(n)">
                  <v-icon>mdi-close</v-icon>
                </v-btn>
            </v-tab>
          </v-tabs>
        </v-card>
          <v-tabs-items v-model="tab">
            <v-tab-item v-for="item in empleadosForEachManager" :key="item.tab">
              <v-card elevation="0" color="background3">
                <v-row class="mx-10 my-3 justificacion-botonera">
                    <!--Button to open the employee assignment modal-->
                    <v-btn right :disabled="assignEmployeeButtonDisabled"
                        color="primary" @click="getEmployeesCanBeAssigned2Manager(selectedManagerTab)">
                      {{ $t('bAssignNewEmployee2Manager') }}
                    </v-btn>
                  </v-row>
                <componente-tabla :elements="item" :headers="headers" :call-edit="editItem"> </componente-tabla>
              </v-card>
            </v-tab-item>
          </v-tabs-items>
      </v-tabs-items>
    </v-card>
    <!-- Dialog to assign employees to a manager-->
    <empleado-selector
       ref="selectorEmpleados"
      :page-title="$t('tAssignEmployees')"
      :dialogEmpleadoSelector.sync="dialogAssignEmployee2ManagerActive"
      :single-selection="false"
      :empleado-selected="selectedEmployees"
      :id-cia-empleado="idCiaManager"
      @save="saveAssignEmployees"
      @cancel="cancel"
      >
    </empleado-selector>
  </div>
</template>

<script>

import { empleadosService } from '@/services/mantenimiento/empleados.service'
import validations from "@/mixins/validations"
import componenteTabla from "@/components/ComponenteTabla"
import ComponenteCabecera from "@/components/ComponenteCabecera"
import EmpleadoSelector from '../../components/Selectores/EmpleadoSelector.vue'
import LoadSpinner from '../../components/LoadSpinner.vue'
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  name: 'empleadosDeManager',
  components:{
    componenteTabla,
    ComponenteCabecera,
    LoadSpinner,
    dialogAvisos,
    EmpleadoSelector
  },
  data() {
    return {
      flagExport:false,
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

      dialogManagerSelector:false,
      //LoadSpinner
      dialogLoadSpinner: false,
      message: '',
      // To show the edit manager dialog
      dialogEditManager: false,
      // To show the dialog to assign employees t oa manager
      dialogAssignEmployee2ManagerActive: false,
      // To disable assign button
      assignEmployeeButtonDisabled: false,
      managersList:[],
      //List with selected managers
      managerSelected:[],
      //List with managers that can be assigned to a employee
      allAssignableManagers:[],
      //List with list of employees assigned to a manager
      empleadosForEachManager:[],
      //List with selected employees in assign modal
      selectedEmployees:[],
      //To know the idCia of the selected manager tab
      idCiaSelectedManager:-1,
      //To active the only active managers filter
      filterActive: true,
      //Rules for select managers field
      rules: validations,
      //Stores the object of the active tab
      tab: null,
      tabDif: null,
      //Stores the object of all tabs
      menu:[],
      //Stores the idCia of selected managers to export
      managers2Export: [],
      //For search fields
      idCiaSelectedManagersList:[],
      selectedManagerTab: 0,
      editedIndex: -1,
      editedItem: {},
      employees: [],

      //Headers of data table for employees assigned to a manager
      headers: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', width: '10%',class: "headerTableColor"},
        {text: this.$t('lName'), value: 'nombre', cellClass: 'text-truncate truncate-config', align: 'left', width: 100, filterable: true,class: "headerTableColor"},
        {text: this.$t('lEmail'), value: 'email', cellClass: 'text-truncate truncate-config', align: 'left', width: 100,  sortable: false, filterable: false,class: "headerTableColor"},
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%',class: "headerTableColor"}
      ],

      dialogEmpleadoSelector: false,
      idCiaManager: null,
    }
  },
  watch: {
    tab(newValue, oldValue) {
      let aux
      if(newValue == undefined)
        aux = oldValue
      else
        aux = newValue


      if(this.idCiaSelectedManagersList.length != 0)
        this.idCiaSelectedManager = this.idCiaSelectedManagersList[aux]
      else
        this.idCiaSelectedManager = this.managersList[aux].idCiaEmpleado

      if (this.idCiaSelectedManager != undefined)
        this.checkIfCanAssignNewEmployee()
      
    }
  },

  methods: {
    activarSpinner(){
      this.dialogLoadSpinner = true
    },
    desactivarSpinner(){
      this.dialogLoadSpinner = false
    },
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
    dialogSelector(){
      this.activarSpinner()
      this.dialogManagerSelector= true
    },
    /**
     * Obtiene todos los managers para seleccionar
     **/
    getAllManagerList () {
      //this.filterActive = this.$refs.componenteCabecera.filterActive
      this.filterActive = false
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado

      empleadosService.getAllManagers(this.filterActive,userLogged)
          .then((response) => {
            this.managersList=response.data
            let idCiaArray = []
            for (const manager of this.managersList){
              idCiaArray.push(manager.idCiaEmpleado)
            }
            let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
            empleadosService.getCountEmpleadoAssigned2Manager(idCiaArray,userLogged).then((response2)=>{
              let index = 0
              for(const value of response2.data){
                this.managersList[index].countEmpleado = value
                index = index+1
              }
            }).catch((error) => {
                this.gestionAvisos('error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
          }).catch((error2) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error2.response.headers["errorKey"]), false, false)
          })
    },
    /**
     * Funcion para la busqueda de empleados por managers seleccionados
     */
    searchEmployeesAssigned2Manager(){
      //activamos el LoadSpinner
      this.message = this.$t('lPerformingSearch')
      this.activarSpinner()
      let managerSelectedAux = []
      this.empleadosForEachManager = []
      this.menu=[]
      this.idCiaSelectedManagersList = this.$refs.componenteCabecera.managerSelectedIds
      if(this.idCiaSelectedManagersList.length!==0){
        for(let todos of this.managersList){
          for(let manager of this.idCiaSelectedManagersList){
            if(todos.idCiaEmpleado===manager){
              this.menu.push(todos)
              managerSelectedAux.push(todos.idCiaEmpleado)
              this.selectedManagerTab = this.menu[0].idCiaEmpleado
            }
          }
        }
      } else{
        this.menu = this.managersList
        for(let manager of this.managersList){
          managerSelectedAux.push(manager.idCiaEmpleado)
          this.selectedManagerTab = this.menu[0].idCiaEmpleado
        }
      }
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      empleadosService.getAllEmpleadosByManager(managerSelectedAux,userLogged)
          .then((response) => {
            this.desactivarSpinner()
            this.empleadosForEachManager = response.data
            if (this.empleadosForEachManager[0].length > 0)
              this.flagExport = true;
            else
              this.flagExport = false;
            
            this.tab = 0
            /*this.idCiaSelectedManager = managerSelectedAux[this.tab]
            this.checkIfCanAssignNewEmployee()*/
          })
          .catch((error) => {
            this.desactivarSpinner()
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.data["errorKey"]), false, false)
          })
    },
    cancel(){
      this.dialogAssignEmployee2ManagerActive = false
      this.selectedRole=''
      this.selectedEmployees=[]
    },
    async saveAssignEmployees(empleados){
      this.activarSpinner()
      this.dialogAssignEmployee2ManagerActive = false
      this.selectedEmployees = empleados
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      for(let employee of this.selectedEmployees){
        employee.idCiaManager = this.idCiaSelectedManager
        await empleadosService.assignManagerToEmployee(employee.idCiaEmpleado, this.selectedManagerTab,userLogged)
            .catch((error) => {
              this.gestionAvisos('error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)})
      }
      this.dialogAssignEmployee2ManagerActive = false
      this.selectedEmployees=[]
      this.assignSearch=''
      this.getAllManagerList()
      this.searchEmployeesAssigned2Manager()
      this.desactivarSpinner()
      this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lAssignAlert'), false, false)
    },
    getEmployeesCanBeAssigned2Manager(idCiaManager){
      this.$refs.selectorEmpleados.idCiaEmpleado = idCiaManager
      this.$refs.selectorEmpleados.reset()
      this.dialogAssignEmployee2ManagerActive = true
    },
    exportResult(){
      //establecemos el valor de la variables accediendo al componente hijo
      this.idCiaSelectedManagersList = this.$refs.componenteCabecera.managerSelectedIds
      if (this.idCiaSelectedManagersList.length===0){
        this.managers2Export= []
        for(let manager of this.managersList){
          this.managers2Export.push(manager.idCiaEmpleado)
        }
      }else{
        this.managers2Export = this.idCiaSelectedManagersList
      }
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      empleadosService.exportEmpleadosManager(this.managers2Export,userLogged)
          .then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', 'EmpleadosDeManager.xlsx');
            document.body.appendChild(link);
            link.click();
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    actionSelection (editedItem) {
      this.dialogEditManager = false
      if (editedItem.idEmpleado != null) {
        this.updateEmployee(editedItem.idCiaEmpleado, editedItem.idCiaManager)
      }
    },
    editItem (item) {
      this.setAssignableManagersForEmpleado(item)
      this.editedIndex = this.employees.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEditManager = true
    },
    async updateEmployee (idCiaEmpleado, idCiaManager) {
      this.activarSpinner()
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      await empleadosService.assignManagerToEmployee(idCiaEmpleado, idCiaManager,userLogged)
          .then(() => {
            let manager = this.managersList.find(manager2 => manager2.idCiaEmpleado === idCiaManager)
            if (manager.countEmpleado === 1){
              if(manager.roles.find(role => role.idRol === 6) === undefined){

                this.idCiaSelectedManagersList.splice(this.idCiaSelectedManagersList.indexOf(idCiaManager),1)
                this.cancelSelectedManager()

              }else if(manager.fechaBajaCia != null){

                if(Date.parse(manager.fechaBajaCia) < Date.now()) {

                  this.idCiaSelectedManagersList.splice(this.idCiaSelectedManagersList.indexOf(idCiaManager),1)
                  this.cancelSelectedManager()

                }
              }
            }
            if (this.idCiaSelectedManagersList.length===0){
              this.empleadosForEachManager = []
              this.menu=[]
            }else{
              this.getAllManagerList()
              this.searchEmployeesAssigned2Manager()
            }
            this.desactivarSpinner()
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    checkIfCanAssignNewEmployee(){
      let managerSelected = this.managersList.find(manager => manager.idCiaEmpleado === this.idCiaSelectedManager)

      //Check if manager is active
      if(managerSelected.fechaBajaCia != null) {
        if(Date.parse(managerSelected.fechaBajaCia) < Date.now()) {
          this.assignEmployeeButtonDisabled = true
          return
        }
      }

      //Esto comprueba que son managers (lo cual creo que es redundante)
      this.assignEmployeeButtonDisabled = (managerSelected.roles.find(role => role.idRol === 6) === undefined);
    },
    setAssignableManagersForEmpleado(empleado){
      //Copy the content of the array
      this.allAssignableManagers = JSON.parse(JSON.stringify(this.managersList))
      let i = this.allAssignableManagers.indexOf(this.allAssignableManagers
          .find(manager => manager.idCiaEmpleado === empleado.idCiaEmpleado));
      if ( i !== -1 ) {
        this.allAssignableManagers.splice( i, 1 );
      }
      for(let manager of this.managersList){
        if(manager.roles.find(role => role.idRol === 6)===undefined){
          i = this.allAssignableManagers.indexOf(
              this.allAssignableManagers.find(manager3 => manager3.idCiaEmpleado === manager.idCiaEmpleado))
          if ( i !== -1 ) {
            this.allAssignableManagers.splice( i, 1 );
          }
        }else if(manager.fechaBajaCia !==null){
          if(Date.parse(manager.fechaBajaCia) < Date.now()){
            i = this.allAssignableManagers.indexOf(
                this.allAssignableManagers.find(manager4 => manager4.idCiaEmpleado === manager.idCiaEmpleado))
            if ( i !== -1 ) {
              this.allAssignableManagers.splice( i, 1 );
            }
          }
        }
      }
      if (empleado.roles.find(role => role.idRol === 6)!==undefined){
        let idCiaEmpleadoList = []
        let i2 = 0
        //Search idCiaEmpleado of all managers that can not be assigned to this employee to avoid that a manager can be manager of his manager
        i = this.allAssignableManagers.findIndex(empleadoInList => empleadoInList.idCiaManager === empleado.idCiaEmpleado)
        while (true){
          if(i!==-1){
            idCiaEmpleadoList.push(this.allAssignableManagers[i].idCiaEmpleado)
            this.allAssignableManagers.splice(i,1)
            i = this.allAssignableManagers.findIndex(empleadoInList => empleadoInList.idCiaManager === idCiaEmpleadoList[i2])

          }else {
            if (i2 === idCiaEmpleadoList.length){
              break
            }else {
              i2 = i2+1
              i = this.allAssignableManagers.findIndex(empleadoInList => empleadoInList.idCiaManager === idCiaEmpleadoList[i2])
            }
          }
        }
      }
      if (this.allAssignableManagers.find(manager2 => manager2.idCiaEmpleado === empleado.idCiaManager)===undefined){
        empleado.idCiaManager = null
      }
    },
    cancelSelectedManager(){
      this.managerSelected=[]
      if (this.idCiaSelectedManagersList.length !== 0) {
        for (let idCiaManager of this.idCiaSelectedManagersList) {
          this.managerSelected.push(this.managersList.find(manager => manager.idCiaEmpleado === idCiaManager))
        }
      }
      this.dialogManagerSelector = false
    },
    removeTab(manager){
      let iMenu = this.menu.indexOf(manager)
      let iSelectedIds = this.idCiaSelectedManagersList.indexOf(manager.idCiaEmpleado)
      let iManagerSelected = this.managerSelected.indexOf(manager)
      if(iMenu !== -1){
        this.menu.splice(iMenu,1);
        this.empleadosForEachManager.splice(iMenu,1);
      }
      if ( iSelectedIds !== -1 ) {
        this.idCiaSelectedManagersList.splice( iSelectedIds, 1 );
      }
      if ( iManagerSelected !== -1 ) {
        this.managerSelected.splice( iManagerSelected , 1 );
      }
    },
    setActiveTabIdCia(idCiaEmpleado){
      this.selectedManagerTab = idCiaEmpleado
    }
  },
  computed: {
    itemDialogTitle () {
      return this.$t('tEditEmployee')
    },
    pageTitle() {
      return this.$route.meta.title
    },
    isDark(){
      return this.$vuetify.theme.dark;
    },
  },
  mounted () {
    this.getAllManagerList()
  },
}
</script>

<style scoped>

</style>