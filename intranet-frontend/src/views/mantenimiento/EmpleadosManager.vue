<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5">
      <v-card tile elevation="4">
        <v-card-title>
          <v-form>
            <v-container fluid>
              <v-row>
                <v-col cols="12" sm="12">
                  <v-text-field
                      v-model="manager"
                      append-icon="mdi-magnify"
                      :label="$t('lManager')"
                      hint="Código de Manager"
                      @click:append="getAllManager()"
                  ></v-text-field>
                </v-col>
              </v-row>
            </v-container>
          </v-form>

          <v-btn
              right
              hide-details
              color="primary"
              @click="searchEmployeesManager()"
          >{{ $t('bSearch') }}
          </v-btn>
          <v-spacer></v-spacer>
          <v-btn
              center
              hide-details
              color="primary"
              @click="Export()"
          >{{ $t('bExport') }}
          </v-btn>
        </v-card-title>
      </v-card>
    </div>
      <v-div>
        <v-card>
          <template>
            <v-tabs fixed-tabs>
              <v-tab
                  v-for="n in Managerselected.length"
                  :key="n"
              >
                {{ Managerselected.idCiaEmpleado }}
              </v-tab>

            </v-tabs>
          </template>
        <v-data-table
            v-show="managerExsist"
            :headers="headers"
            :items="elements"
            :loading="this.elements.length === 0?true:false"
            :loading-text="$t('lLoading')"
            sort-by="idEmpleadoCia"
            :footer-props="footerProps"
        >
          <template v-slot:top>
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
                            v-model="Managerselected"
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
              <span>{{ $t('ttModify') }}</span>
            </v-tooltip>
          </template>
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
      </v-card>
      </v-div>
  </div>
</template>


<script>

import validations from '@/mixins/validations'
import {empleadosManager} from "@/services/mantenimiento/empleadosManager.service"

export default {
  data() {
    return {
      managerExsist: false,
      elements: [],
      elementsManager:[],
      Managerselected:[],
      dialogSave: false,
      dialogManager: false,
      manager:'',
      search: '',
      searchManager: '',
      rules: {
        validations: validations,
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
      editedIndex: -1,
      editedItem: {
        idEmpleadoCia: -1,
        nombre: '',
        apellidos: '',
        email: '',
        idCiaUsuarioAlta: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioModi: ''
      },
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
      defaultValue: {
        idEmpleadoCia: -1,
        nombre: '',
        apellidos: '',
        email: '',
        idCiaUsuarioAlta: '',
        fechaAlta: 0,
        fechaBaja: null,
        fechaModi: 0,
        idCiaUsuarioModi: ''
      },

    }
  },
  methods: {
    editItem(item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogSave = true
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

    searchEmployeesManager(){
      console.log("mostramos los empleados por manager")
      console.log(" "+ this.Managerselected.length)
      console.log(""+ this.manager)
      if(this.manager !=null){
        this.managerExsist= true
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
      else if(this.Managerselected.length !=0){
       this.managerExsist = true
        empleadosManager.getAllEmpleadosManager(this.Managerselected)
            .then((response) => {
              this.elements = response.data
              console.log(this.Managerselected)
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
  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewValue') : this.$t('tEditValue')
    },
    pageTitle() {
      return this.$route.meta.title
    }
  },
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

