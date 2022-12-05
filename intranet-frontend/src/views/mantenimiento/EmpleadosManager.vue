<template>
  <div>
    <componente-cabecera ref="componenteCabecera"
                         :page-title="pageTitle"
                         :export-function="exportResult"
                         :search-function="searchEmployeesAssigned2Manager"
                         :filter-active-function="toggleFilterCheckbox"
                         :flag-filter-active="true"
                         @dialogSelector="dialogSelector"
                         :flag-employees-managers="true">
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
    <v-dialog v-model="dialogEditManager" @click:outside="dialogEditManager = false; $refs.form[0].resetValidation()" persistent width="fit-content">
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
            <v-row class="justify-start">
                <v-btn class="mr-5 ml-3" color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
                <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" 
                      @click="dialogEditManager = false; $refs.form[0].resetValidation()"
                >{{ $t('bCancel') }}</v-btn>
            </v-row>
        </v-card>
    </v-dialog>
    <v-card elevation="0" color="background3" class="rounded-xl mt-5" v-model="managerExist" v-if="show">
        <!--Tabs for each manager's table-->
        <v-tabs v-model="tab"
                class="pa-4 rounded-lg"
                hide-slider
                background-color="background1"
                active-class="active-tab">
          <v-tab v-for="n in menu" :key="n.tab" class="tab-all mx-3"
              @change="idCiaSelectedManager=n.idCiaEmpleado;checkIfCanAssignNewEmployee();">
            {{ n.idCiaEmpleado}}- {{n.nombre}} {{n.primerApellido}} {{n.segundoApellido}}
            <v-divider></v-divider>
            <!--botón para eliminar el empleado de la selección-->
            <v-btn icon small plain @click="removeTab(n)">
              <v-icon>mdi-close</v-icon>
            </v-btn>
          </v-tab>
        </v-tabs>
        <v-tabs-items v-model="tab" class="rounded-xl mt-5">
          <v-tab-item v-for="item in empleadosForEachManager" :key="item.tab">
            <v-card elevation="0" color="background3">
                <v-row class="mx-5">
                  <v-col cols="12" sm="6">
                    <!--Search field for each manager's table-->
                    <v-text-field outlined class="text-field-class ml-3" v-model="empleadoSearch" append-icon="mdi-magnify"
                                  :label="$t('lFilterCiaCode')">
                    </v-text-field>
                  </v-col>
                </v-row>
                <v-row class="mx-10">
                  <!--Button to open the employee assignment modal-->
                  <v-btn right :disabled="assignEmployeeButtonDisabled"
                      color="primary" @click="getEmployeesCanBeAssigned2Manager(idCiaSelectedManager)">
                    {{ $t('bAssignNewEmployee2Manager') }}
                  </v-btn>
                </v-row>
            </v-card>
              <componente-tabla v-if="item && item.length > 0" :elements="item" :headers="headers" :call-edit="editItem"
                                :search="empleadoSearch"></componente-tabla>

          </v-tab-item>
        </v-tabs-items>
    </v-card>
    <!-- Dialog to assign employees to a manager-->
    <empleado-selector
      :page-title="$t('tAssignEmployees')"
      :dialogEmpleadoSelector.sync="dialogAssignEmployee2ManagerActive"
      :single-selection="false"
      :empleados-list="assignEmpleados"
      :empleado-selected="selectedEmployees"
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

      show:false,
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
      //List with employees that can be assigned to a manager
      assignEmpleados:[],
      //Rules for select managers field
      rules: validations,
      //Stores the object of the active tab
      tab: null,
      //Stores the object of all tabs
      menu:[],
      //Stores the idCia of selected managers to export
      managers2Export: [],
      //For search fields
      empleadoSearch:"",
      idCiaSelectedManagersList:[],
      nameSelectedManagersList: [],

      managerExist: false,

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
    dialogSelector(){
      this.dialogManagerSelector= true
    },
    /**
     * Obtiene todos los managers para seleccionar
     **/
    getAllManagerList () {
      empleadosService.getAllManagers(this.filterActive)
          .then((response) => {
            this.managersList=response.data
            let idCiaArray = []
            for (const manager of this.managersList){
              idCiaArray.push(manager.idCiaEmpleado)
            }
            empleadosService.getCountEmpleadoAssigned2Manager(idCiaArray).then((response2)=>{
              let index = 0
              for(const value of response2.data){
                this.managersList[index].countEmpleado = value
                index = index+1
              }
            }).catch((error) => {
                this.gestionAvisos('error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
          }).catch((error2) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error2.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
    },
    /**
     * Funcion para la busqueda de empleados por managers seleccionados
     */
    searchEmployeesAssigned2Manager(){
      //activamos el LoadSpinner
      this.dialogLoadSpinner = true
      this.message = this.$t('lPerformingSearch')

      this.show=true
      let managerSelectedAux = []
      this.managerExist = true
      this.empleadosForEachManager = []
      this.menu=[]
      
      this.idCiaSelectedManagersList = this.$refs.componenteCabecera.managerSelectedIds

      console.log(this.idCiaSelectedManagersList)
      console.log(this.managersList)
      if(this.idCiaSelectedManagersList.length!==0){
        for(let todos of this.managersList){
          for(let manager of this.idCiaSelectedManagersList){
            if(todos.idCiaEmpleado===manager){
              this.menu.push(todos)
              managerSelectedAux.push(todos.idCiaEmpleado)
            }
          }
        }
      }
        else{
          this.menu=this.managersList
          for(let manager of this.managersList){
            managerSelectedAux.push(manager.idCiaEmpleado)
          }
        }
        console.log(managerSelectedAux)
        empleadosService.getAllEmpleadosByManager(managerSelectedAux)
            .then((response) => {
              this.dialogLoadSpinner = false
              this.empleadosForEachManager = response.data

              this.idCiaSelectedManager = managerSelectedAux[this.tab]
              this.checkIfCanAssignNewEmployee()
            })
            .catch((error) => {
              this.dialogLoadSpinner = false
              this.gestionAvisos('error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
    },
    cancel(){
      this.dialogAssignEmployee2ManagerActive = false
      this.selectedRole=''
      this.selectedEmployees=[]
    },
    async saveAssignEmployees(empleados){
      this.selectedEmployees = empleados
      for(let employee of this.selectedEmployees){
        employee.idCiaManager = this.idCiaSelectedManager
        await empleadosService.assignManagerToEmployee(employee.idCiaEmpleado, this.idCiaSelectedManager)
            .catch((error) => {
              this.gestionAvisos('error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)})
      }
      this.dialogAssignEmployee2ManagerActive = false
      this.selectedEmployees=[]
      this.assignSearch=''
      this.getAllManagerList()
      this.searchEmployeesAssigned2Manager()
      this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lAssignAlert'), false, false)
    },
    getEmployeesCanBeAssigned2Manager(idCiaManager){
      this.dialogAssignEmployee2ManagerActive = true
      empleadosService.getEmpleadosCanBeAssigned2Manager(idCiaManager)
          .then((response) => {
            this.assignEmpleados = response.data

          })
          .catch((error) => {
            this.dialogAssignEmployee2ManagerActive = false
            this.gestionAvisos(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
          })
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

        empleadosService.exportEmpleadosManager(this.managers2Export)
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
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
            })
    },
    actionSelection (editedItem) {
      if (this.$refs.form.validate()) {
        this.dialogEditManager = false
        if (editedItem.idEmpleado != null) {
          this.updateEmployee(editedItem.idCiaEmpleado, editedItem.idCiaManager)
        }
      }
    },
     toggleFilterCheckbox () {
       this.filterActive=this.$refs.componenteCabecera.filterActive
       this.getAllManagerList()
     },
    editItem (item) {
      this.setAssignableManagersForEmpleado(item)
      this.editedIndex = this.employees.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEditManager = true
    },
    async updateEmployee (idCiaEmpleado, idCiaManager) {
      await empleadosService.assignManagerToEmployee(idCiaEmpleado, idCiaManager)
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
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]), false, false)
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
    //this.getAllManagerList()

  },
}
</script>

<style scoped>

</style>