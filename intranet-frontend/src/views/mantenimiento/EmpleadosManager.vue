<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <v-card class="ma-5" tile elevation="4">
      <v-card-title>
        <v-select
            v-model="managerSelected"
            :items="managersList"
            :item-text="item => item.idCiaEmpleado+' - '+item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido +' - '+ $t('lEmployees') + ': '+ item.countEmpleado"
            :menu-props="{ maxHeight: '400' }"
            label="Selecione los managers que desee"
            item-value="idCiaEmpleado"
            multiple
            type="number"
        ></v-select>
        <v-btn
            class="ml-2"
            hide-details
            color="primary"
            @click="searchEmployeesManagerByMap()"
        >{{ $t('bSearch') }}
        </v-btn>

        <v-checkbox
            v-model="filterActive"
            class="ml-2"
            hide-details
            :label="$t('lSeeActiveManagers')"
            @change="toggleFilterCheckbox"
        ></v-checkbox>
        <v-spacer></v-spacer>
        <v-spacer></v-spacer>
        <v-btn
            :loading="downloadLoading"
            center
            append-icon="el-icon-document"
            hide-details
            color="primary"
            @click="Export()"
        >{{ $t('bExport') }}
        </v-btn>
      </v-card-title>
      <v-card v-model="managerExsist">
        <v-tabs v-model="tab">
          <v-tab
              v-for="n in menu"
              :key="n.tab"
              @change="idCiaSelectedManager=n.idCiaEmpleado;
                        checkIfCanAssingNewEmployee();"
          >
            {{ n.idCiaEmpleado}}- {{n.nombre}} {{n.primerApellido}} {{n.segundoApellido}}
          </v-tab>
        </v-tabs>
        <v-tabs-items v-model="tab">
          <v-tab-item
              v-for="item in empleadosForEachManager"
              :key="item.tab"
          >
            <p></p>
            <!--Button for open de v-dialog to assign new employee to a manager-->
            <div class="ma-5" >
              <v-btn
                  :disabled="assignEmployeeButtonDisabled"
                  right
                  color="primary"
                  @click="getEmployeesCanBeAssigned2Manager(idCiaSelectedManager)"
              >{{ $t('bAssignNewEmployee2Manager') }}</v-btn>
              <v-spacer></v-spacer>
            </div>
            <v-data-table
                :headers="headers"
                :items="item"
                sort-by="idCiaEmpleado"
                :footer-props="footerProps"
            >
              <template v-slot:[`item.fechaBajaCia`]="{ item }">
                <span v-if="item.fechaBajaCia != null">{{ item.fechaBajaCia.split('-').reverse().join('/') }}</span>
              </template>

              <template v-slot:[`item.actions`]="{ item }">
                <v-tooltip top>
                  <template v-slot:activator="{ on, attrs }">
                    <v-icon color="primary" v-bind="attrs" v-on="on" @click="editItem(item);
              idCiaEditable = false">mdi-pencil</v-icon>
                  </template>
                  <span>{{ $t('ttEdit') }}</span>
                </v-tooltip>
              </template>

              <template v-slot:top>
                <v-dialog v-model="dialog" persistent max-width="400px">
                  <v-form ref="form">
                    <v-card tile>
                      <v-card-title>
                        <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
                      <v-card-text>
                        <v-container>
                          <v-row>
                            <v-col>
                              <v-select
                                  v-model="editedItem.idCiaManager"
                                  :items="allActiveManagersWithRole"
                                  :item-text="item => item.idCiaEmpleado+' - '+item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido +' - '+$t('bEmployees')+': '+ item.countEmpleado"
                                  item-value="idCiaEmpleado"
                                  label="Manager"
                                  type="number"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  :rules="[rules.required]"
                              >
                              </v-select>
                            </v-col>
                            <v-spacer></v-spacer>
                            <v-spacer></v-spacer>
                          </v-row>
                        </v-container>
                      </v-card-text>

                      <v-card-actions>
                        <v-spacer></v-spacer>
                        <v-btn color="secondary"
                               @click="dialog = false;
                         $refs.form.reset(); bankAccountNumberIsEmpty = true; decryptedActualBankAccountSliced = ''">{{ $t('bCancel') }}</v-btn>
                        <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
                        <v-spacer></v-spacer>
                      </v-card-actions>
                    </v-card>
                  </v-form>
                </v-dialog>
              </template>

              <template v-slot:[`footer.page-text`]="props">
                {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
              </template>
            </v-data-table>
          </v-tab-item>
        </v-tabs-items>
        <!-- Dialog de editar los roles de un empleado-->
        <v-dialog v-model="dialogAssignEmployee2Manager" persistent max-width="900px">

          <v-card tile>
            <v-card-title>
              <span class="headline">{{$t('tAssignEmployees')}}</span></v-card-title>
            <v-card-text>
              <v-container>
                <v-row justify="space-between">
                  <v-text-field
                      v-model="assignSearch"
                      class="mr-6"
                      append-icon="mdi-magnify"
                      :label="$t('lFilterCiaCode')"
                      single-line
                      hide-details
                  ></v-text-field>
                </v-row>
                <v-row justify="space-between">
                  <v-col
                      cols="12"
                      md="12"
                  >
                    <v-data-table
                        :headers="assignHeaders"
                        :items="assignElements"
                        :search="assignSearch"
                        :loading="this.assignElements.length === 0"
                        :loading-text="$t('lLoading')"
                        sort-by="idCiaEmpleado"
                        show-select
                        :single-select=false
                        item-key="idCiaEmpleado"
                        fixed-header
                        height="400px"
                        :hide-default-footer="true"
                        v-model="selectedEmployees"
                        disable-pagination
                    ></v-data-table>
                  </v-col>
                </v-row>
              </v-container>
            </v-card-text>

            <v-card-actions>
              <v-spacer></v-spacer>
              <v-btn color="secondary" @click="dialogAssignEmployee2Manager = false; selectedRole=''; selectedEmployees=[]; assignSearch=''">{{ $t('bCancel') }}</v-btn>
              <v-btn color="primary" @click="saveAssignEmployees()">{{ $t('bSave') }}</v-btn>
              <v-spacer></v-spacer>
            </v-card-actions>
          </v-card>
        </v-dialog>
      </v-card>
    </v-card>
  </div>
</template>


<script>

import { empleadosService } from '@/services/mantenimiento/empleados.service'
import validations from '@/mixins/validations'


const originView = 'empleadosDeManager'
export default {
  name: 'empleadosDeManager',
  data() {
    return {
      downloadLoading: false,
      managerExsist: false,
      tab: null,
      tabItem:null,
      managersList:[],
      managerSelected:[],
      allActiveManagersWithRole:[],
      managersEdicion:[],
      menu:[],
      empleadosForEachManager:[],
      selectedManager:[],
      selectedEmployees:[],
      dialog: false,
      editedIndex: -1,
      editedItem: {},
      employees: [],
      idCiaEditable: true,
      managers: [],
      managersWithRol: [],
      rules: validations,
      search: '',
      selected: [],
      filterActive: true,
      dialogAssignEmployee2Manager: false,
      assignSearch: "",
      assignElements:[],
      idCiaSelectedManager:-1,
      assignEmployeeButtonDisabled: false,

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },

      headers: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', width: '10%'},
        {text: this.$t('lName'), value: 'nombre', align: 'start', filterable: true, width: '20%'},
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'start', filterable: true, width: '30%'},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'start', sortable: false, filterable: false, width: '30%'},
        {text: this.$t('lEmail'), value: 'email', align: 'start', sortable: false, filterable: false, width: '40%'},
        {text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%'}
      ],
      assignHeaders: [
        { text: this.$t('lCiaCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: '25%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '25%' },
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'start', filterable: true, width: '25%'},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'start', sortable: false, filterable: false, width: '25%'},

      ],
    }
  },
  methods: {
    getAllManagerList () {
      this.managerSelected=[]
      this.empleadosForEachManager=[]
      empleadosService.getAllManagers(this.filterActive, false)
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
              console.log(error)
            })
          })
          .catch(() => {
            this.showErrorMessage()
          })
    },
    searchEmployeesManagerByMap(){
      let managerSelectedAux = []
      this.managerExsist = true
      this.empleadosForEachManager = []
      this.menu=[]
        if(this.managerSelected.length!==0){
          for(let todos of this.managersList){
            for(let manager of this.managerSelected){
              if(todos.idCiaEmpleado===manager){
                this.menu.push(todos)
                managerSelectedAux = this.managerSelected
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
        empleadosService.getAllEmpleadosByManager(managerSelectedAux)
            .then((response) => {
              this.empleadosForEachManager = response.data
              this.managers=this.managerSelected
              this.managerSelected=[]
              this.idCiaSelectedManager = managerSelectedAux[this.tab]
              this.checkIfCanAssingNewEmployee()
            })
            .catch(() => {
              this.showErrorMessage()
            })
    },

    async saveAssignEmployees(){
      for(let employee of this.selectedEmployees){
        console.log(this.idCiaSelectedManager)
        employee.idCiaManager = this.idCiaSelectedManager
        await empleadosService.updateEmployee(employee)
            .catch((e)=>{console.log(e)})
      }
      this.dialogAssignEmployee2Manager = false
      this.selectedEmployees=[]
      this.assignSearch=''
      this.getAllManagerList()
      this.managerSelected=this.managers
      this.searchEmployeesManagerByMap()
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: this.$t('lEditAlert'),
      })
    },
    getEmployeesCanBeAssigned2Manager(idCiaManager){
      empleadosService.getEmpleadosCanBeAssigned2Manager(idCiaManager)
          .then((response) => {
            this.assignElements = response.data
            this.dialogAssignEmployee2Manager = true
          })
          .catch(() => {
            this.showErrorMessage()
          })
    },
    showErrorMessage() {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    showSuccessMessage(message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    },
    //Get only the active managers with manager role
    getAllActiveManagersWithRole(){
      empleadosService.getAllManagers(true,true)
          .then((response) => {
            this.allActiveManagersWithRole = response.data
            let idCiaArray = []
            for (const manager of this.allActiveManagersWithRole){
              idCiaArray.push(manager.idCiaEmpleado)
            }
            empleadosService.getCountEmpleadoAssigned2Manager(idCiaArray).then((response2)=>{
              let index = 0
              for(const value of response2.data){
                this.allActiveManagersWithRole[index].countEmpleado = value
                index = index+1
              }
            }).catch((error) => {
              console.log(error)
            })
          })
          .catch((error) => {
            console.log(error)
          })
    },
    Export(){
        empleadosService.exportEmpleadosManager(this.managers)
            .then((response) => {
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', 'EmpleadosDeManager.xls');
              document.body.appendChild(link);
              link.click();
            })
            .catch(() => {
              this.showErrorMessage()
            })
    },


    actionSelection (editedItem) {
      if (this.$refs.form[0].validate()) {
        this.dialog = false
        if (editedItem.idEmpleado != null) {
          this.updateEmployee(editedItem)
        }
      }
    },
    toggle (isSelected, select, e) {
      select(!isSelected)
    },
    toggleFilterCheckbox () {
      this.getAllManagerList()
    },
    editItem (item) {
      this.editedIndex = this.employees.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialog = true
    },
    updateEmployee (editedItem) {
      empleadosService.updateEmployee(editedItem)
          .then(() => {
            this.getAllActiveManagersWithRole()
            this.getAllManagerList()
            this.managerSelected=this.managers
            this.searchEmployeesManagerByMap()
            this.$swal({
              icon: 'success',
              title: this.$t('tOkAlert'),
              text: this.$t('lEditAlert'),
            })
          })
          .catch((error) => {
            console.log(error)
            this.$swal({
              icon: 'error',
              title: this.$t('tErrorAlert'),
              text: this.$t('lErrorAlert')
            })
          })
    },
    //Check if the manager has manager role and if is active and enable the button for assign new employees
    checkIfCanAssingNewEmployee(){
      let managerSelected = this.managersList.find(manager => manager.idCiaEmpleado === this.idCiaSelectedManager)

      //Check if manager is active
      if(managerSelected.fechaBajaCia != null) {
        if(new Date(managerSelected.fechaBajaCia).getDate() < new Date().getDate()) {
          this.assignEmployeeButtonDisabled = false
          return
        }
      }
      if((managerSelected.authorities.find(role => role.idRol === 6)===undefined)){
        this.assignEmployeeButtonDisabled=true
      }
      else{
        this.assignEmployeeButtonDisabled=false
      }
    },
  },
  computed: {
    itemDialogTitle () {
      return this.editedIndex !== -1 ? this.$t('tEditEmployee') : this.$t('tEditEmployee')
    },
    pageTitle() {
      return this.$route.meta.title
    },
  },
  mounted () {
    this.getAllManagerList()
    this.getAllActiveManagersWithRole()
  },
}
</script>

