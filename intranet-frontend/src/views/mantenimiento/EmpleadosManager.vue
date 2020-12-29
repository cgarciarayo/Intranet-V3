<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
      <v-card class="ma-5" tile elevation="4">
        <v-card-title>
          <v-text-field
              v-model="manager"
              append-icon="mdi-magnify"
              :label="$t('lManager')"
              single-line
              hide-details
              hint="Código de Manager"
              @click:append="getAllManager()"
          ></v-text-field>
          <v-btn
              right
              hide-details
              color="primary"
              @click="searchEmployeesManager()"
          >{{ $t('bSearch') }}
          </v-btn>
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
        <template>
          <v-card v-model="managerExsist">
            <v-tabs v-model="tab">
              <v-tab
                  v-for="n in managerSelected"
                  :key="n.tab"
              >
                 {{ n.idCiaEmpleado}}- {{n.nombre}} {{n.primerApellido}} {{n.segundoApellido}}

              </v-tab>
            </v-tabs>
            <v-tabs-items v-model="tab">
              <v-tab-item
                  v-for="item in elementsMap"
                  :key="item.tab"
              >
                <v-card flat>
                  <v-card-text>
                    <v-data-table
                        :headers="headers"
                        :v-loading="listLoading"
                        :items="item"
                        :loading="item.length === 0"
                        :loading-text="$t('lLoading')"
                        sort-by="idCiaEmpleado"
                        :footer-props="footerProps"
                    >
                      <template v-slot:[`item.actions`]="{ item }">
                        <v-tooltip top>
                          <template v-slot:activator="{ on, attrs }">
                            <v-icon
                                class="mr-2"
                                v-bind="attrs"
                                v-on="on"
                                color="primary"
                                @click="editItem(item)"
                            >
                              mdi-pencil
                            </v-icon>
                          </template>
                          <span>{{ $t('ttEdit') }}</span>
                        </v-tooltip>
                      </template>
                    </v-data-table>
                  </v-card-text>
                </v-card>
              </v-tab-item>
            </v-tabs-items>
          </v-card>
        </template>
        <v-data-table
            v-show="dialogManagerUno"
            :headers="headers"
            :v-loading="listLoading"
            :items="elements"
            :loading="this.elements.length === 0"
            :loading-text="$t('lLoading')"
            sort-by="idCiaEmpleado"
            :footer-props="footerProps"
        >
          <!-- Personalización de columna de acciones con los botones de edición y baja -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    color="primary"
                    @click="editItem(item)"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('ttEdit') }}</span>
            </v-tooltip>
          </template>
          <template v-slot:top>
            <v-dialog v-model="dialog" persistent>
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row>
                        <v-col cols="auto" class="">
                          <v-text-field
                              v-model="editedItem.idCiaEmpleado"
                              :rules="[rules.required]"
                              :label="$t('lCode')"
                              type="number"
                              append-icon="mdi-numeric"
                          ></v-text-field>
                        </v-col>

                        <v-col cols="auto" class="">
                          <v-text-field
                              v-model="editedItem.tarjeta"
                              :rules="[rules.required]"
                              label="Núm. Tarjeta"
                              append-icon="mdi-smart-card-outline"
                          ></v-text-field>
                        </v-col>

                        <v-col cols="auto" class="">
                          <v-text-field
                              v-model="editedItem.horasSemanales"
                              :rules="[rules.required]"
                              label="Núm. Horas Semales"
                              type="number"
                              append-icon="mdi-calendar-clock"
                          ></v-text-field>
                        </v-col>

                        <v-col cols="auto" class="">
                          <v-text-field
                              v-model="editedItem.fechaAltaCia"
                              :rules="[rules.required]"
                              label="Fecha de Alta"
                              type="date"
                          >
                          </v-text-field>
                        </v-col>

                        <v-col cols="auto" class="">
                          <v-text-field
                              v-model="editedItem.fechaBajaCia"
                              :label="$t('lLeavingDate')"
                              type="date"
                          >
                          </v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col>
                          <v-text-field
                              v-model="editedItem.nombre"
                              :rules="[rules.required,rules.notEmptyText]"
                              :label="$t('lName')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-account-outline"
                          ></v-text-field>
                        </v-col>

                        <v-col>
                          <v-text-field
                              v-model="editedItem.primerApellido"
                              :rules="[rules.required,rules.notEmptyText]"
                              label="Primer Apellido"
                              :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-account-outline"
                          ></v-text-field>
                        </v-col>

                        <v-col>
                          <v-text-field
                              v-model="editedItem.segundoApellido"
                              label="Segundo Apellido"
                              append-icon="mdi-account-outline"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col>
                          <v-text-field
                              v-model="editedItem.email"
                              :rules="[rules.required]"
                              :label="$t('lEmail')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              type="Email"
                              append-icon="mdi-email-outline"
                          ></v-text-field>
                        </v-col>

                        <v-col>
                          <v-select
                              v-model="editedItem.idPuesto"
                              :items="positions"
                              :label="$t('lPosition')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-graph-outline"
                          ></v-select>
                        </v-col>

                        <v-col>
                          <v-select
                              v-model="editedItem.idOficina"
                              :items="offices"
                              :label="$t('lOffice')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-office-building-marker-outline"
                          ></v-select>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col>
                          <v-text-field
                              v-model="editedItem.cuentaBancaria"
                              label="Núm. Cuenta Bancaria"
                              append-icon="mdi-bank-outline"
                          ></v-text-field>
                        </v-col>

                        <v-col cols="auto" class="ml-10">
                          <v-checkbox
                              v-model="editedItem.excluirNotificaciones"
                              label="Excluir de Notificaciones"
                              append-icon="mdi-bell-remove-outline"
                          >
                          </v-checkbox>
                        </v-col>
                      </v-row>
                      <v-divider class="my-3"></v-divider>
                      <v-row>
                        <v-col cols="auto" class="">
                          <v-select
                              :rules="[rules.required]"
                              v-model="editedItem.idCiaManager"
                              :item-text="item => item.idCiaEmpleado+'-'+item.nombre +' '+ item.primerApellido +' '+ item.segundoApellido"
                              label="Manager"
                              type="number"
                              :items="managers"
                              :placeholder="$t('lRequiredPlaceholder')"
                          >
                          </v-select>
                        </v-col>
                      </v-row>
                    </v-container>
                  </v-card-text>

                  <v-card-actions>
                    <v-spacer></v-spacer>
                    <v-btn color="secondary" @click="dialog = false; $refs.form.reset()">{{ $t('bCancel') }}</v-btn>
                    <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
                    <v-spacer></v-spacer>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>
          </template>
        </v-data-table>
          <template>
            <v-dialog v-model="dialogManager" persistent max-width="1000px">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    Manager
                    <v-spacer></v-spacer>
                    <v-text-field
                        v-model="searchManager"
                        class="mr-16"
                        append-icon="mdi-magnify"
                        :label="$t('lEmployeesforManagerFilter')"
                        single-line
                        hide-details
                    ></v-text-field>
                  </v-card-title>
                  <v-card-text>
                    <v-container>
                        <v-data-table
                            v-model="managerSelected"
                            :headers="headersManager"
                            :items="elementsManager"
                            :search="searchManager"
                            item-key="idCiaEmpleado"
                            show-select
                            class="elevation-1"
                            :footer-props="footerProps"
                        >
                        </v-data-table>
                    </v-container>
                  </v-card-text>

                  <v-card-actions>
                    <v-spacer></v-spacer>
                    <v-btn color="secondary" @click="close">{{ $t('bCancel') }}</v-btn>
                    <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
                    <v-spacer></v-spacer>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>
          </template>
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
      </v-card>
  </div>
</template>


<script>

import validations from '@/mixins/validations'
import {empleadosManager} from "@/services/mantenimiento/empleadosManager.service"
import { empleadosService } from '@/services/mantenimiento/empleados.service'


export default {
  data() {
    return {
      dialogManagerUno: false,
      name: 'ExportExcel',
      listLoading: true,
      downloadLoading: false,
      filename: '',
      autoWidth: true,
      bookType: 'xlsx',
      managerExsist: false,
      model: 'tab-2',
      tab: null,
      elements: [],
      elementsManager:[],
      managerSelected:[],
      positions: [],
      i:0,
      idManager:[],
      offices: [],
      employees: [],
      managers: [],
      elementsMap:new Map(),
      elementsExcel: new Map(),
      dialogSave: false,
      dialog:false,
      dialog2: false,
      dialogManager: false,
      manager:'',
      search: '',
      searchManager: '',
      rules: validations,
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
      editedIndex: -1,
      editedItem: {},
      headersManager: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', filterable: true, width: '20%'},
        {text: this.$t('lName'), value: 'nombre', align: 'start', filterable: true, width: '20%'},
        {text: this.$t('lLastName1'), value: 'primerApellido', align: 'start', filterable: false, width: '30%'},
        {text: this.$t('lLastName2'), value: 'segundoApellido', align: 'start', filterable: false, width: '30%'},
      ],
      headers: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', width: '10%'},
        {text: this.$t('lName'), value: 'nombre', align: 'start', filterable: true, width: '20%'},
        {text: this.$t('lLastName'), value: 'primerApellido', align: 'start', filterable: true, width: '30%'},
        {text: this.$t('lLastName2'), value: 'segundoApellido', align: 'start', sortable: false, filterable: false, width: '30%'},
        {text: this.$t('lEmail'), value: 'email', align: 'start', sortable: false, filterable: false, width: '40%'},
        {text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%'}
      ],
    }
  },
  methods: {
    editItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialog = true
    },
    editItem2 (item) {
      this.selected.push({ idCiaEmpleado: item })
      console.log(this.selected)
      this.dialog2 = true
    },
    close() {
      if(this.dialogManager){
        this.dialogManager = false
      }else{
        this.dialogSave = false
      }
      this.editedItem = Object.assign({}, this.defaultValue)
      this.editedIndex = -1
      this.clearValidations()
    },
    saveItemConfirm() {
      if (this.validate()) {
        this.close()
        this.searchEmployeesManagerByMap()
      }
    },
    getAllManager (){
      this.dialogManager=true
      this.getAllManagerList()
    },
    getAllManagerList () {
      empleadosManager.getAllManager()
          .then((response) => {
            this.elementsManager = response.data
            console.log(this.elementsManager)
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    searchEmployeesManagerByMap(){
      if(this.managerSelected.size !=0){
        this.managerExsist = true
        this.manager = ''
        for(let manager of this.managerSelected){
          this.idManager.push(manager.idCiaEmpleado)
        }
        console.log(this.idManager)
        empleadosManager.getAllEmpleadosManager(this.idManager)
            .then((response) => {
              console.log(response.data)
              this.elementsMap = response.data
              console.log(this.elementsMap)
            })
            .catch((error) => {
              console.log(error)
              this.showErrorMessage()
            })
      }
    },
    searchEmployeesManager(){
      console.log(this.manager)
      if(this.manager !=null){
        this.dialogManagerUno = true
        this.managerExsist=true
        this.idManager = this.manager.idCiaEmpleado
        this.managerSelected =[]
        empleadosManager.getAllEmpleadosManagerById(this.manager)
            .then((response) => {
              this.elements = response.data
              console.log(this.elements)
            })
            .catch((error) => {
              console.log(error)
              this.showErrorMessage()
            })
      }
    },
    validate() {
      return this.$refs.form.validate()
    },
    clearValidations() {
      if (this.$refs.form) {
        return this.$refs.form.reset()
      }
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
      //if(this.manager != null){
        //empleadosManager.exportEmpleadosManager(this.elements);
      //}
      if(this.elementsMap.size !=0){
        console.log(this.elementsMap)
        empleadosManager.exportEmpleadosManager(this.elementsMap)
            .then((response) => {
              const url = window.URL.createObjectURL(new Blob([response.data]));
              const link = document.createElement('a');
              link.href = url;
              link.setAttribute('download', 'EmpleadosDeManager.xlsx');
              document.body.appendChild(link);
              link.click();
            })
            .catch((error) => {
              console.log(error)
              this.showErrorMessage()
            })
      }
    },
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewValue') : this.$t('tEditValue')
    },
    pageTitle() {
      return this.$route.meta.title
    }
  },
  mounted () {
    this.getAllManagerList()
  }
}
</script>
<style>
tbody tr:nth-of-type(odd) {
  background-color: rgba(0, 0, 0, .03) !important;
}

.v-data-table > .v-data-table__wrapper > table > thead > tr > th
{
  font-size: 18px !important;
}

#swal2-title {
  font-family: 'Roboto', sans-serif !important;
  font-size: 24px !important;
  font-weight: 400;
}

#swal2-content{
  font-family: 'Roboto', sans-serif !important;
  font-size: 14px !important;
}

.swal2-cancel{
  border-radius: 2px;
  font-size: 14px;
  padding: 7px 19px;
  text-shadow: 0px -1px 0px rgba(0, 0, 0, .03);
}

.swal2-confirm{
  border-radius: 2px;
  font-size: 14px;
  padding: 7px 19px;
  text-shadow: 0px -1px 0px rgba(0, 0, 0, .03);
}

button.swal2-confirm{
  color: #FFFFFF;
  font-family: 'Roboto', sans-serif !important;
  background-color: #dc3545;
  border-color: #dc3545 !important;
  margin: 0px 0px 0px 8px;
}

button.swal2-cancel{
  color: #FFFFFF;
  font-family: 'Roboto', sans-serif !important;
  background-color: #424242;
  border-color: #424242 !important;
}

:focus {
  outline: none;
}

</style>

