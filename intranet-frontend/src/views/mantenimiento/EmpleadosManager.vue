<template>
  <div>
    <componente-cabecera :page-title="pageTitle"></componente-cabecera>
    <v-card elevation="0" color="background3" class="rounded-xl pa-5">
      <v-row class=" px-5">
        <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
      <v-row class="px-5">
        <v-text-field
            outlined
            class="text-field-class"
            :value="idCiaSelectedManagersList.join(', ')"
            :label="$t('tSelectManagers')"
            type="text"
            readonly
            append-icon="mdi-magnify"
            single-line
            hide-details
            @click="dialogManagerSelector = true"
        >
        </v-text-field>
      </v-row>
      <v-row class="px-5">
        <v-checkbox v-model="filterActive" class="ml-3 mb-5" hide-details :label="$t('lSeeActives2')" @change="toggleFilterCheckbox">
        </v-checkbox>
      </v-row>
      <v-row>
        <v-col class="col-12">
        <v-btn class="mb-4 mr-3" right color="primary" @click="searchEmployeesAssigned2Manager()">{{$t('bSearch')}}</v-btn>
        <v-btn class="mb-4 ml-0" right append-icon="el-icon-document" color="primary" @click="Export()">{{$t('bExport')}}</v-btn>
        </v-col>
      </v-row>
    </v-card>
    <!-- Dialog for manager selection-->
    <v-dialog v-model="dialogManagerSelector" persistent max-width="80%">
      <v-card class="pa-5">
        <v-card-title>
          <span class="headline">{{ $t('tSelectManagers')}}</span>
        </v-card-title>
        <!-- Card with search filter -->
        <v-card-title>
          <v-text-field
              outlined
              class="text-field-class mr-6"
              v-model="managerSearch"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
        </v-card-title>
        <!-- Tabla -->
        <v-card-text>
          <v-layout style="max-height: 55vh"> <!--vh is equivalent to %-->
            <v-flex style="overflow: auto">
              <v-data-table
                  :page.sync="page"
                  hide-default-footer
                  @page-count="pageCount = $event" :items-per-page="itemsPerPage"
                  :loading="this.managersList.length === 0" class="elevation-0"
                  :loading-text="$t('lLoading')" :no-reults="this.managersList.length===0"
                  :no-data-text="this.$t('tNoDataAvailable')" v-model="managerSelected"
                  :headers="selectManagersHeaders" :items="managersList" show-select
                  :search="managerSearch" item-key="idCiaEmpleado" @toggle-select-all="toggleSelectAllItemsInManagerTable"
              >
                <!--Show Code column-->
                <template v-slot:[`item.idCiaEmpleado`]="{ item }">
                  <v-tooltip top :disabled="determineTooltipTextForSelect(item)===''">
                    <template v-slot:activator="{ on }">
                      <div :style="determineTextColor(item)" v-on="on">
                        {{item.idCiaEmpleado}}
                      </div>
                    </template>
                    <span>{{ determineTooltipTextForSelect(item) }}</span>
                  </v-tooltip>
                </template>
                <!--Show name column-->
                <template v-slot:[`item.nombre`]="{ item }">
                  <v-tooltip top :disabled="determineTooltipTextForSelect(item)===''">
                    <template v-slot:activator="{ on }">
                      <div :style="determineTextColor(item)" v-on="on">
                        {{item.nombre}}
                      </div>
                    </template>
                    <span>{{ determineTooltipTextForSelect(item) }}</span>
                  </v-tooltip>
                </template>
                <!--Show surname column-->
                <template v-slot:[`item.primerApellido`]="{ item }">
                  <v-tooltip top :disabled="determineTooltipTextForSelect(item)===''">
                    <template v-slot:activator="{ on }">
                      <div :style="determineTextColor(item)" v-on="on">
                        {{item.primerApellido}}
                      </div>
                    </template>
                    <span>{{ determineTooltipTextForSelect(item) }}</span>
                  </v-tooltip>
                </template>
                <!--Show second surname column-->
                <template v-slot:[`item.segundoApellido`]="{ item }">
                  <v-tooltip top :disabled="determineTooltipTextForSelect(item)===''">
                    <template v-slot:activator="{ on }">
                      <div :style="determineTextColor(item)" v-on="on">
                        {{item.segundoApellido}}
                      </div>
                    </template>
                    <span>{{ determineTooltipTextForSelect(item) }}</span>
                  </v-tooltip>
                </template>
                <!--Show number of employees assigned column-->
                <template v-slot:[`item.countEmpleado`]="{ item }">
                  <v-tooltip top :disabled="determineTooltipTextForSelect(item)===''">
                    <template v-slot:activator="{ on }">
                      <div :style="determineTextColor(item)" v-on="on">
                        {{item.countEmpleado}}
                      </div>
                    </template>
                    <span>{{ determineTooltipTextForSelect(item) }}</span>
                  </v-tooltip>
                </template>
                <!--Show leaving date column-->
                <template v-slot:[`item.fechaBajaCia`]="{ item }">
                  <v-tooltip top :disabled="determineTooltipTextForSelect(item)===''">
                    <template v-slot:activator="{ on }">
                      <div :style="determineTextColor(item)" v-on="on">
                        {{getDateInCorrectFormat(item.fechaBajaCia)}}
                      </div>
                    </template>
                    <span>{{ determineTooltipTextForSelect(item) }}</span>
                  </v-tooltip>
                </template>
              </v-data-table>
              <v-row class="pa-0 ma-2">
                <v-col cols="12" sm="4">
                  <v-row>
                    <v-subheader>Filas por página</v-subheader>
                    <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
                  </v-row>
                </v-col>
                <v-col cols="12" sm="4">
                  <v-pagination v-model="page" :length="pageCount"></v-pagination>
                </v-col>
                <v-spacer></v-spacer>
                <v-col cols="12" sm="4" align="right">
                  <v-row justify="end">
                    <v-subheader>{{managersList.length}} Elementos encontrados</v-subheader>
                    <p class="mb-0 mt-3 pr-3">Ir a la pagina</p>
                    <v-select v-model="itemsPerPage" :items="itemsPerPageList" class="py-0 selectSize"></v-select>
                  </v-row>
                </v-col>
              </v-row>
            </v-flex>
          </v-layout>

        </v-card-text>
        <v-card-actions>
          <!-- Button to cancel-->
          <v-btn
              color="secondary"
              @click="cancelSelectedManager"
          >
            {{ $t('bCancel') }}
          </v-btn>
          <!-- Button to confirm selection-->
          <v-btn
              color="primary"
              @click="confirmSelectedManagers"
          >
            {{ $t('bSave') }}
          </v-btn>
          <v-spacer></v-spacer>
        </v-card-actions>
      </v-card>

    </v-dialog>
    <v-dialog v-model="dialogEditManager" persistent width="fit-content">
      <v-form ref="form">
        <v-card tile>
          <v-card-title>
            <span class="headline">{{ itemDialogTitle }}</span>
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
                      required outlined
                      :rules="[rules.required]"
                  >
                  </v-select>
                </v-col>
              </v-row>
            </v-container>
          </v-card-text>

          <v-card-actions>
            <v-spacer></v-spacer>
            <v-btn color="secondary"
                   @click="dialogEditManager = false; $refs.form[0].resetValidation()"
            >{{ $t('bCancel') }}
            </v-btn>
            <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
            <v-spacer></v-spacer>
          </v-card-actions>
        </v-card>
      </v-form>
    </v-dialog>
    <v-card elevation="0" color="background3" class="rounded-xl mt-5" v-model="managerExist">
        <!--Tabs for each manager's table-->
        <v-tabs v-model="tab" v-if="show" show-arrows>
          <v-tabs-slider></v-tabs-slider>
          <v-tab v-for="n in menu" :key="n.tab"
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
                <v-row class="px-5 py-5">
                  <!--Search field for each manager's table-->
                  <v-text-field outlined class="text-field-class ml-3 mb-5" v-model="empleadoSearch" append-icon="mdi-magnify"
                      :label="$t('lFilterEUCode')">
                  </v-text-field>
                </v-row>
                <v-row>
                  <!--Button to open the employee assignment modal-->
                  <v-btn class="ml-10 mb-15" right :disabled="assignEmployeeButtonDisabled"
                      color="primary" @click="getEmployeesCanBeAssigned2Manager(idCiaSelectedManager)">
                    {{ $t('bAssignNewEmployee2Manager') }}
                  </v-btn>
                </v-row>
            </v-card>
            <componente-tabla :elements="item" :headers="headers" :call-edit="editItem"
                              :search="empleadoSearch"></componente-tabla>
          </v-tab-item>
        </v-tabs-items>
        <!-- Dialog to assign employees to a manager-->
        <v-dialog v-model="dialogAssignEmployee2ManagerActive"
                  persistent
                  max-width="80%">
          <v-card tile>
            <v-card-title>
              <span class="headline">{{$t('tAssignEmployees')}}</span>
            </v-card-title>
            <v-card-title>
              <v-col class="col-12">
                <v-text-field
                    outlined
                    class="text-field-class ml-0 mb-5"
                    v-model="assignSearch"
                    append-icon="mdi-magnify"
                    :label="$t('lFilterEUCode')"
                    single-line
                    hide-details
                ></v-text-field>
              </v-col>
            </v-card-title>
            <v-card-text>
              <v-layout style="height: 55vh"> <!--vh is equivalent to %-->
                <v-flex style="overflow: auto">
              <v-data-table
                  v-model="selectedEmployees"
                  class="elevation-1"
                  :headers="assignHeaders"
                  :items="assignEmpleados"
                  :search="assignSearch"
                  :loading="this.assignEmpleados.length === 0"
                  :loading-text="$t('lLoading')"
                  :no-data-text="$t('tNoDataAvailable')"
                  sort-by="idCiaEmpleado"
                  show-select
                  :single-select=false
                  item-key="idCiaEmpleado"
                  height="50%"
                  :footer-props="footerProps"
                  @toggle-select-all="toggleSelectAllItemsInAssignTable"

              >
                <template v-slot:[`footer.page-text`]="props">
                  {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
                </template>
              </v-data-table>
                  </v-flex>
              </v-layout>
            </v-card-text>
            <v-card-actions>
              <v-row>
                <v-col class="col-12">
                  <v-btn class="ml-5 mb-4 mr-3" right color="secondary" @click="dialogAssignEmployee2ManagerActive = false; selectedRole=''; selectedEmployees=[]; assignSearch=''">{{ $t('bCancel') }}</v-btn>
                  <v-btn class="mb-4" right color="primary" @click="saveAssignEmployees()">{{ $t('bSave') }}</v-btn>
                </v-col>
              </v-row>
            </v-card-actions>
          </v-card>
        </v-dialog>
    </v-card>
  </div>
</template>


<script>

import { empleadosService } from '@/services/mantenimiento/empleados.service'
import {gestionarErrores, gestionarAvisos} from '@/mixins/gestionAvisos.js'
import validations from "@/mixins/validations"
import componenteTabla from "@/components/ComponenteTabla"
import ComponenteCabecera from "@/components/ComponenteCabecera"

const originView = 'empleadosDeManager'
export default {
  name: 'empleadosDeManager',
  components:{
    componenteTabla,
    ComponenteCabecera
  },
  data() {
    return {
      page:1,
      pageCount:0,
      itemsPerPage:10,
      itemsPerPageList:[5,10,15,20],
      // To show the manager select dialog
      dialogManagerSelector: false,
      // To show the edit manager dialog
      dialogEditManager: false,
      // To show the dialog to assign employees t oa manager
      dialogAssignEmployee2ManagerActive: false,
      // To disable assign button
      assignEmployeeButtonDisabled: false,
      // List with all managers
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
      //Ids of selected managers
      idCiaSelectedManagersList:[],
      //Stores the object of the active tab
      tab: null,
      //Stores the object of all tabs
      menu:[],
      //Stores the idCia of selected managers to export
      managers2Export: [],
      //For search fields
      assignSearch: "",
      empleadoSearch:"",
      managerSearch:'',

      downloadLoading: false,
      managerExist: false,

      editedIndex: -1,
      editedItem: {},
      employees: [],
      idCiaEditable: true,

      //Properties of data tables footer's
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },

      //Headers of data table for employees assigned to a manager
      headers: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', width: '10%'},
        {text: this.$t('lName'), value: 'nombre', align: 'start', filterable: true, width: '20%'},
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'start', filterable: true, width: '20%'},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'start', sortable: false, filterable: false, width: '20%'},
        {text: this.$t('lEmail'), value: 'email', align: 'start', sortable: false, filterable: false, width: '25%'},
        {text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '5%'}
      ],
      //Headers of data table for assign employees to a manager
      assignHeaders: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: '10%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '16%' },
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'start', filterable: true, width: '16%'},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'start', sortable: false, filterable: false, width: '16%'},
        {text: this.$t('lCodeManager'), value: 'idCiaManager', align: 'start', sortable: false, filterable: false, width: '10%'},
        {text: this.$t('lNameManager'), value: 'manNombre', align: 'start', sortable: false, filterable: false, width: '16%'},
        {text: this.$t('lSurnameManager'), value: 'manPrimerApellido', align: 'start', sortable: false, filterable: false, width: '16%'},
      ],
      //Headers of data table for select managers to search
      selectManagersHeaders: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: '13%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '17%' },
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'start', filterable: true, width: '20%'},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'start', sortable: false, filterable: false, width: '20%'},
        {text: this.$t('lEmployees'), value: 'countEmpleado', align: 'start', sortable: false, filterable: false, width: '15%'},
        {text: this.$t('lEmployeeLeavingDate'), value: 'fechaBajaCia', align: 'start', sortable: false, filterable: false, width: '15%'},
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
          }).catch((error2) => {
            gestionarErrores(error2,'error',this.$t('tErrorAlert'),
                this.$t('e' + error2.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    searchEmployeesAssigned2Manager(){
      this.show=true
      let managerSelectedAux = []
      this.managerExist = true
      this.empleadosForEachManager = []
      this.menu=[]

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
        employee.idCiaManager = this.idCiaSelectedManager
        await empleadosService.assignManagerToEmployee(employee.idCiaEmpleado, this.idCiaSelectedManager)
            .catch((error) => {
              gestionarErrores(error,'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))})
      }
      this.dialogAssignEmployee2ManagerActive = false
      this.selectedEmployees=[]
      this.assignSearch=''
      this.getAllManagerList()
      this.searchEmployeesAssigned2Manager()
      gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lAssignAlert'))
    },
    getEmployeesCanBeAssigned2Manager(idCiaManager){
      this.dialogAssignEmployee2ManagerActive = true
      empleadosService.getEmpleadosCanBeAssigned2Manager(idCiaManager)
          .then((response) => {
            this.assignEmpleados = response.data

          })
          .catch((error) => {
            this.dialogAssignEmployee2ManagerActive = false
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    Export(){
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
          this.updateEmployee(editedItem.idCiaEmpleado, editedItem.idCiaManager)
        }
      }
    },
    toggle (isSelected, select, e) {
      select(!isSelected)
    },
    toggleFilterCheckbox () {
      let i = -1
      let selectedManagers = JSON.parse(JSON.stringify(this.idCiaSelectedManagersList))
      if(this.idCiaSelectedManager.length!==0){
        for(let idCiaEmpleado of selectedManagers){
          //Check if manager is active
          if(this.managersList.find(manager =>(manager.idCiaEmpleado === idCiaEmpleado)).fechaBajaCia != null) {
            if(Date.parse(this.managersList.find(manager =>(manager.idCiaEmpleado === idCiaEmpleado)).fechaBajaCia) < Date.now()) {
              i = this.idCiaSelectedManagersList.indexOf(idCiaEmpleado);
              if ( i !== -1 ) {
                this.idCiaSelectedManagersList.splice( i, 1 );
              }
            }
          }
        }
        if(this.idCiaSelectedManagersList.length===0){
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
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'))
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
      this.assignEmployeeButtonDisabled = (managerSelected.roles.find(role => role.idRol === 6) === undefined);
    },
    determineTextColor(manager){
      if(manager.roles.find(role => role.idRol === 6)===undefined){
        return "color:red"
      }else{
        return "color:black"
      }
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
            console.log(i)
            console.log(this.allAssignableManagers[i])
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
    determineTooltipTextForSelect(empleado){
      let text = ''

      if(empleado.roles.find(role => role.idRol === 6)===undefined) {
        text = text + this.$t('tManagerWithNoRoleTooltip')
      }

      if(empleado.fechaBajaCia != null) {
        if(Date.parse(empleado.fechaBajaCia) < Date.now()) {

          text = text + this.$t('tManagerLeaveTooltip')
        }else{
          text = text + this.$t('mEmployeeDischargeDate')
        }
      }
      return text
    },
    confirmSelectedManagers() {
      this.idCiaSelectedManagersList = []
      if (this.managerSelected.length !== 0) {
        for (let manager of this.managerSelected) {
          this.idCiaSelectedManagersList.push(manager.idCiaEmpleado)
        }
      }
      this.dialogManagerSelector = false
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
    getDateInCorrectFormat(fecha){
      if (fecha==null){
        return null
      }
      return fecha.split('-').reverse().join('/')
    },
    toggleSelectAllItemsInManagerTable(event){
      if (event.value) {
        this.managerSelected = this.managersList
      } else {
        this.managerSelected = []
      }
    },
    toggleSelectAllItemsInAssignTable(event){
      if (event.value) {
        this.selectedEmployees = this.assignEmpleados
      } else {
        this.selectedEmployees = []
      }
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
  },
  mounted () {
    this.getAllManagerList()

  },
}
</script>

<style scoped>
.selectSize {
  max-width: 75px;
}
</style>