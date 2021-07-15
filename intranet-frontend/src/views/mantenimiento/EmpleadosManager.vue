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
            :item-value="item => item.idCiaEmpleado"
            :label="$t('lManagers')"
            append-icon="mdi-magnify"
            dense clearable chips multiple
        >
          <template v-slot:selection="{item}">
            <span>{{item.idCiaEmpleado}} - {{ item.nombre }} {{item.primerApellido}} {{item.segundoApellido}}, </span>
          </template>
          <template v-slot:prepend-item>
            <v-list-item
            >
              <v-list-item-content>
                <v-list-item-title>
                  <v-row no-gutters align="center">
                    <v-col style="background-color:white; min-width:40%; max-width:80%;
                      margin-left: 70px;text-align: left">
                      <span style="color:gray"
                             >Nombre</span>
                    </v-col>
                    <v-col style="background-color:white; width: 10%">
                      <span style="color:gray"
                      >Empleados</span>
                    </v-col>
                  </v-row>
                </v-list-item-title>
              </v-list-item-content>

            </v-list-item>
          </template>
          <template v-slot:item="{ active, item, attrs, on }">
            <v-list-item v-on="on" v-bind="attrs" #default="{ active }">
              <v-list-item-action>
                <v-checkbox :input-value="active"></v-checkbox>
              </v-list-item-action>
              <!--This is the object that contain the information, it can be separated in to columns-->
              <v-tooltip top
              :disabled="determineTooltipTextForSelect(item)===''">
                <span>{{ determineTooltipTextForSelect(item) }}</span>
                <template v-slot:activator="{ on, attrs }">
                  <v-list-item-content>
                    <v-list-item-title>
                      <v-row>
                          <v-col style="min-width:40%; max-width:80%; margin-left: 20px;text-align: left">
                          <span :style=determineTextColor(item)

                                v-bind="attrs"
                                v-on="on"
                          >{{item.idCiaEmpleado}} - {{ item.nombre }} {{item.primerApellido}} {{item.segundoApellido}}
                          </span>
                          </v-col>
                        <v-col style="width: 10%; margin-left: 25px; background: white">
                          <span :style=determineTextColor(item)

                          >{{item.countEmpleado}}</span>
                        </v-col>
                      </v-row>
                    </v-list-item-title>
                  </v-list-item-content>
                </template>
              </v-tooltip>
            </v-list-item>
          </template>
        </v-select>

        <v-checkbox
            v-model="filterActive"
            class="ml-2"
            hide-details
            :label="$t('lSeeActives2')"
            style="margin: 1%"
            @change="toggleFilterCheckbox"
        ></v-checkbox>

        <v-spacer></v-spacer>
        <v-spacer></v-spacer>
        <v-btn
            class="ml-2"
            hide-details
            width="96px"
            color="primary"
            @click="searchEmployeesAssigned2Manager()"

        >{{$t('bSearch')}}
        </v-btn>

        <v-btn
            :loading="downloadLoading"
            append-icon="el-icon-document"
            hide-details
            width="96px"
            style="margin-left: 1%"
            color="primary"
            @click="Export()"
        >{{$t('bExport')}}
        </v-btn>


      </v-card-title>
      <v-card v-model="managerExist">
        <v-tabs v-model="tab">
          <v-tab
              v-for="n in menu"
              :key="n.tab"
              @change="idCiaSelectedManager=n.idCiaEmpleado;
                        checkIfCanAssignNewEmployee();"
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
            <!--Button for open de v-dialog EditManager to assign new employee to a manager-->
            <span v-if="getFechaBajaCiaManagerById(idCiaSelectedManager)!=null"
                  style="margin-left: 1%">
                  {{$t('lEmployeeLeavingDate')}}: {{ getFechaBajaCiaManagerById(idCiaSelectedManager).split('-').reverse().join('/') }}
            </span>

            <div class="ma-5" >
              <v-row>
                <v-text-field
                    v-model="empleadoSearch"
                    class="mr-6"
                    append-icon="mdi-magnify"
                    :label="$t('lFilterEUCode')"
                    single-line
                    hide-details
                ></v-text-field>
                <v-spacer></v-spacer>
                <v-spacer></v-spacer>
                <v-btn
                    :disabled="assignEmployeeButtonDisabled"
                    right
                    width="96px"
                    color="primary"
                    @click="getEmployeesCanBeAssigned2Manager(idCiaSelectedManager)"
                >{{ $t('bAssignNewEmployee2Manager') }}</v-btn>
              </v-row>
            </div>
            <v-data-table
                :headers="headers"
                :items="item"
                :search="empleadoSearch"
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
                <v-dialog v-model="dialogEditManager" persistent width="fit-content">
                  <v-form ref="form">
                    <v-card tile>
                      <v-card-title>
                        <v-row>
                        <span class="headline">{{ itemDialogTitle }}</span>
                        </v-row>
                      </v-card-title>

                      <v-card-text>
                        <v-container>
                          <v-row>
                            <v-col>
                              <v-select
                                  v-model="editedItem.idCiaManager"
                                  :items="allAssignableManagers"
                                  :item-text="item => item.idCiaEmpleado+' - '+item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                                  item-value="idCiaEmpleado"
                                  label="Manager"
                                  type="number"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  :rules="[rules.required]"
                              >
                              </v-select>
                            </v-col>
                            <v-spacer></v-spacer>
                          </v-row>
                        </v-container>
                      </v-card-text>

                      <v-card-actions>
                        <v-spacer></v-spacer>
                        <v-btn color="secondary"
                               @click="dialogEditManager = false">{{ $t('bCancel') }}</v-btn>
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

        <!-- Dialog to assign employees to a manager-->
        <v-dialog v-model="dialogAssignEmployee2ManagerActive" persistent max-width="80%">

          <v-card tile>
            <v-card-title>
              <span class="headline">{{$t('tAssignEmployees')}}</span>
            </v-card-title>
            <v-card-text>
              <v-row>
              <v-text-field
                  v-model="assignSearch"
                  class="mr-6"
                  style="margin-left: 1%"
                  append-icon="mdi-magnify"
                  :label="$t('lFilterEUCode')"
                  single-line
                  hide-details
              ></v-text-field>
              <v-spacer></v-spacer>
              <v-spacer></v-spacer>
              </v-row>
            </v-card-text>
            <v-card-text>
              <v-data-table
                  v-model="selectedEmployees"
                  class="elevation-1"
                  :headers="assignHeaders"
                  :items="assignEmpleados"
                  :search="assignSearch"
                  :loading="this.assignEmpleados.length === 0"
                  :loading-text="$t('lLoading')"
                  sort-by="idCiaEmpleado"
                  show-select
                  :single-select=false
                  item-key="idCiaEmpleado"
                  height="50%"
                  :footer-props="footerProps"
              >
              </v-data-table>
            </v-card-text>
            <v-card-actions>
              <v-spacer></v-spacer>
              <v-btn color="secondary" @click="dialogAssignEmployee2ManagerActive = false; selectedRole=''; selectedEmployees=[]; assignSearch=''">{{ $t('bCancel') }}</v-btn>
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
import {gestionarErrores} from '@/mixins/gestionAvisos.js'
import validations from '@/mixins/validations'


const originView = 'empleadosDeManager'
export default {
  name: 'empleadosDeManager',
  data() {
    return {
      downloadLoading: false,
      managerExist: false,
      tab: null,
      managersList:[],
      managerSelected:[],
      allAssignableManagers:[],
      menu:[],
      empleadosForEachManager:[],

      selectedEmployees:[],
      dialogEditManager: false,
      editedIndex: -1,
      editedItem: {},
      employees: [],
      idCiaEditable: true,
      managers2Export: [],
      rules: validations,
      filterActive: true,
      dialogAssignEmployee2ManagerActive: false,
      assignSearch: "",
      empleadoSearch:"",
      assignEmpleados:[],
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
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: '10%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '16%' },
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'start', filterable: true, width: '16%'},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'start', sortable: false, filterable: false, width: '16%'},
        {text: this.$t('lCodeManager'), value: 'manager.idCiaEmpleado', align: 'start', sortable: false, filterable: false, width: '10%'},
        {text: this.$t('lNameManager'), value: 'manager.nombre', align: 'start', sortable: false, filterable: false, width: '16%'},
        {text: this.$t('lSurnameManager'), value: 'manager.primerApellido', align: 'start', sortable: false, filterable: false, width: '16%'},
      ],
    }
  },
  methods: {
    getAllManagerList () {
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
                gestionarErrores(error,'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    searchEmployeesAssigned2Manager(){
      let managerSelectedAux = []
      this.managerExist = true
      this.empleadosForEachManager = []
      this.menu=[]
        if(this.managerSelected.length!==0){
          for(let todos of this.managersList){
            for(let manager of this.managerSelected){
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
        empleadosService.getAllEmpleadosByManager(managerSelectedAux)
            .then((response) => {
              this.empleadosForEachManager = response.data

              this.idCiaSelectedManager = managerSelectedAux[this.tab]
              this.checkIfCanAssignNewEmployee()
            })
            .catch((error) => {
              gestionarErrores(error,'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
    },

    async saveAssignEmployees(){
      for(let employee of this.selectedEmployees){
        console.log(this.idCiaSelectedManager)
        employee.idCiaManager = this.idCiaSelectedManager
        await empleadosService.updateEmployee(employee)
            .catch((error) => {
              gestionarErrores(error,'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))})
      }
      this.dialogAssignEmployee2ManagerActive = false
      this.selectedEmployees=[]
      this.assignSearch=''
      this.getAllManagerList()
      this.searchEmployeesAssigned2Manager()
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: this.$t('lEditAlert'),
      })
    },
    getEmployeesCanBeAssigned2Manager(idCiaManager){
      empleadosService.getEmpleadosCanBeAssigned2Manager(idCiaManager)
          .then((response) => {
            this.assignEmpleados = response.data
            this.dialogAssignEmployee2ManagerActive = true
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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
    Export(){
      if (this.managerSelected.length===0){
        this.managers2Export= []
        for(let manager of this.managersList){
          this.managers2Export.push(manager.idCiaEmpleado)
        }
      }else{
        this.managers2Export = this.managerSelected
      }

        empleadosService.exportEmpleadosManager(this.managers2Export)
            .then((response) => {
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', 'EmpleadosDeManager.xls');
              document.body.appendChild(link);
              link.click();
            })
            .catch((error) => {
              gestionarErrores(error,'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
    },

    actionSelection (editedItem) {
      if (this.$refs.form[0].validate()) {
        this.dialogEditManager = false
        if (editedItem.idEmpleado != null) {
          this.updateEmployee(editedItem)
        }
      }
    },
    toggle (isSelected, select, e) {
      select(!isSelected)
    },
    toggleFilterCheckbox () {
      let i = -1
      let selectedManagers = JSON.parse(JSON.stringify(this.managerSelected))
      if(this.managerSelected.length!==0){
        for(let idCiaEmpleado of selectedManagers){
          //Check if manager is active
          if(this.managersList.find(manager =>(manager.idCiaEmpleado === idCiaEmpleado)).fechaBajaCia != null) {
            if(Date.parse(this.managersList.find(manager =>(manager.idCiaEmpleado === idCiaEmpleado)).fechaBajaCia) < Date.now()) {
              i = this.managerSelected.indexOf(idCiaEmpleado);
              if ( i !== -1 ) {
                this.managerSelected.splice( i, 1 );
              }
            }
          }
        }
        if(this.managerSelected.length===0){
          this.empleadosForEachManager = []
          this.menu = []
        }else{
          this.searchEmployeesAssigned2Manager()
        }
      }
      this.getAllManagerList()
    },
    editItem (item) {
      this.setAssignableManagersForEmpleado(item)
      this.editedIndex = this.employees.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEditManager = true
    },
    updateEmployee (editedItem) {
      empleadosService.updateEmployee(editedItem)
          .then(() => {
            this.getAllManagerList()
            this.searchEmployeesAssigned2Manager()
            this.$swal({
              icon: 'success',
              title: this.$t('tOkAlert'),
              text: this.$t('lEditAlert'),
            })
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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
      this.assignEmployeeButtonDisabled = (managerSelected.authorities.find(role => role.idRol === 6) === undefined);
    },
    determineTextColor(manager){
      if(manager.authorities.find(role => role.idRol === 6)===undefined){
        return "color:red"
      }else{
        return "color:black"
      }
    },
    getFechaBajaCiaManagerById(idCiaManager){
      let empleado = this.managersList.find(manager => manager.idCiaEmpleado === idCiaManager)
      return empleado.fechaBajaCia
    },
    setAssignableManagersForEmpleado(empleado){
      //Copy the content of the array
      this.allAssignableManagers = JSON.parse(JSON.stringify(this.managersList))

      let i = this.allAssignableManagers.indexOf(this.allAssignableManagers
          .find(manager => manager.idCiaEmpleado === empleado.idCiaEmpleado));

      if ( i !== -1 ) {
        this.allAssignableManagers.splice( i, 1 );
      }

      for(let manager of this.allAssignableManagers){
        if(manager.authorities.find(role => role.idRol === 6)===undefined){
          i = this.allAssignableManagers.indexOf(manager)
          if ( i !== -1 ) {
            this.allAssignableManagers.splice( i, 1 );
          }
        }
      }
    },
    determineTooltipTextForSelect(empleado){
      let text = ''

      if(empleado.authorities.find(role => role.idRol === 6)===undefined) {
        text = text + this.$t('tManagerWithNoRoleTooltip')
      }

      if(empleado.fechaBajaCia != null) {
        if(Date.parse(empleado.fechaBajaCia) < Date.now()) {

          text = text + this.$t('tManagerLeaveTooltip')
        }else{
          text = text + 'Este empleado aun no se ha dado de baja pero tiene fecha de baja Cia asignada. Es recomendable' +
              ' revisar sus empleados asignados por si se les debe cambiar el manager antes de que este manager sea dado' +
              ' de baja. '
        }
      }
      return text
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

  },
}
</script>

