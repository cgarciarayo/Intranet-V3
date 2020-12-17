<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="4">
        <v-card-title>
          <v-text-field
            v-model="search"
            class="mr-6"
            append-icon="mdi-magnify"
            :label="$t('lFilterCiaCode')"
            single-line
            hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-btn
            right
            hide-details
            color="primary"
            @click="assignRoles()"
          >{{ $t('bAdd') }}
          </v-btn>
        </v-card-title>
        <v-data-table
          :headers="headers"
          :items="elements"
          :search="search"
          :loading="this.elements.length === 0?true:false"
          :loading-text="$t('lLoading')"
          sort-by="idCiaEmpleado"
          :footer-props="footerProps"
        >

          <template v-slot:[`item.authorities`]="{ item }">
            <span v-for="ctRoles in getAuthorities(item.authorities)" :key="ctRoles.name">
              {{ ctRoles }}
              <br>
            </span>
          </template>

          <!-- Personalización de columna de acciones con el botón de edición -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                  :color="'primary'"
                  class="mr-2"
                  v-bind="attrs"
                  v-on="on"
                  @click="editItem(item)"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('ttModify') }}</span>
            </v-tooltip>
          </template>

          <!-- Personalización de footer de tabla para locale -->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>

        <!-- Dialog de asignar los roles a uno o varios usuarios -->
        <v-dialog v-model="dialogAssignRoles" persistent max-width="900px">

          <v-card tile>
            <v-card-title>
              <span class="headline">{{$t('tAssignRoles')}}</span></v-card-title>
            <v-card-text>
              <v-container>
              <v-row justify="space-between">
                  <v-col
                    cols="12"
                    md="6"
                  >
                    <v-select
                      :items="rolesEmpleados"
                      v-model="selectedRole"
                      item-text="label"
                      item-value="idRol"
                      :label="$t('lSelectRol')"
                      v-on:change="returnEmpleadosForSelected"
                    ></v-select>
                  </v-col>
                  <v-col
                    cols="12"
                    md="6"
                  >
                  <span v-if="this.selectedRole">
                    <v-text-field
                      v-model="assignSearch"
                      class="mr-6"
                      append-icon="mdi-magnify"
                      :label="$t('lFilterCiaCode')"
                      single-line
                      hide-details
                    ></v-text-field>
                  </span>
                  </v-col>
              </v-row>
              <v-row justify="space-between">
                  <v-col
                    cols="12"
                    md="12"
                  >
                  <span v-if="this.selectedRole">
                    <v-data-table
                      :headers="assignHeaders"
                      :items="assignElements"
                      :search="assignSearch"
                      :loading="this.assignElements.length === 0?true:false"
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
                  </span>
                  </v-col>
              </v-row>
              </v-container>
            </v-card-text>

            <v-card-actions>
              <v-spacer></v-spacer>
                <v-btn color="secondary" @click="dialogAssignRoles = false; selectedRole=''; selectedEmployees=[]; assignSearch=''">{{ $t('bCancel') }}</v-btn>
                <v-btn color="primary" @click="saveAssignRoles">{{ $t('bSave') }}</v-btn>
              <v-spacer></v-spacer>
            </v-card-actions>
          </v-card>
        </v-dialog>

        <!-- Dialog de editar los roles de un empleado-->
        <v-dialog v-model="dialogEditRoles" persistent max-width="600px">
          <v-card tile>
            <v-card-title>
              <span class="headline">{{ $t('tEditRoles') }} - {{ editedItem.nombre }}</span>
            </v-card-title>
            <v-card-text>
              <v-container>
              <v-row justify="space-between">
                  <v-col
                    cols="12"
                    md="12"
                  >
                    <span v-for="rol in rolesEmpleados" v-bind:key="rol.idRol">
                    <v-checkbox
                      v-model="selectedCheckRoles"
                      :label="rol.label"
                      :value="rol.idRol"
                      :key="rol.idRol"
                    ></v-checkbox>
                    </span>
                  </v-col>
              </v-row>
              </v-container>
            </v-card-text>

            <v-card-actions>
              <v-spacer></v-spacer>
                <v-btn color="secondary" @click="dialogEditRoles = false; selectedCheckRoles=[]">{{ $t('bCancel') }}</v-btn>
                <v-btn color="primary" @click="saveChecksRoles">{{ $t('bSave') }}</v-btn>
              <v-spacer></v-spacer>
            </v-card-actions>
          </v-card>

        </v-dialog>
      </v-card>
    </div>
  </div>
</template>

<script>
import { rolesService } from '@/services/mantenimiento/roles.service'
import validations from '@/mixins/validations'

export default {
  data () {
    return {
      elements: [],
      assignElements: [],
      editRoles: [],
      assignSearch: '',
      search: '',
      selectedRole: '',
      selectedEmployees: [],
      selectedCheckRoles: [],
      dialogAssignRoles: false,
      dialogEditRoles: false,
      rolesEmpleados: [
        {label: 'ADMINISTRADOR', /*value: 'ROLE_ADMIN', */idRol:1},
        {label: 'ADMINISTRADOR DE IQA', /*value: 'ROLE_ADMINIQA', */idRol:2},
        {label: 'COMUNICACION', /*value: 'ROLE_COMUNICACION', */idRol:3},
        {label: 'DIRECTOR', /*value: 'ROLE_DIRECTOR', */idRol:4},
        {label: 'JEFE DE PROYECTO', /*value: 'ROLE_JEFE_PROYECTO', */idRol:5},
        {label: 'MANAGER', /*value: 'ROLE_MANAGER', */idRol:6},
        {label: 'RESPONSABLE COMERCIAL', /*value: 'ROLE_RESP_COMERCIAL', */idRol:7},
        {label: 'VALIDADOR', /*value: 'ROLE_VALIDADOR', */idRol:9}
      ],
      rules: {
        validations: validations,
        maxLengthName: value => {
          return ((value) && (value.trim().length <= 60)) || this.$t('lMaxLengthDefault')
        },
      },
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedItem: {
        id: -1,
        nombre: null,
      },
      // defaultUE: {
      //   id: -1,
      //   nombre: null,
      //   fechaBaja: null,
      // },
      headers: [
        { text: this.$t('lCiaCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start',  sortable: true, filterable: true, width: '35%' },
        { text: this.$t('lRoles'), value: 'authorities', align: 'start', sortable: false, filterable: false, width: '35%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ],
      assignHeaders: [
        { text: this.$t('lCiaCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '80%' },
      ]
    }
  },
  mounted () {
    this.getRoles()
    // this.getAllExistingRoles()
  },
  methods: {
    assignRoles () {
      this.dialogAssignRoles = true
    },
    editItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEditRoles = true
      this.selectedCheckRoles = []
      console.log(item)
      console.log(item)
      console.log(item.authorities)
      var authorities = item.authorities
      for (let authority of authorities){
        console.log(authority)
        console.log(authority.idRol)
        if(authority.idRol != 8){
          this.selectedCheckRoles.push(authority.idRol)
        }
      }

      // for (let value of item) {
      //   for (let i = 0; i < this.rolesEmpleados.length; i++) {
      //     var rol = this.rolesEmpleados[i].value;
      //     if(rol === value.nombre){
      //       salida.push(this.rolesEmpleados[i].label)
      //     }
      //   }
      // }


    },
    close () {
      this.dialogAssignRoles = false
      //this.editedItem = Object.assign({}, this.defaultUE)
      this.editedIndex = -1
    },
    saveAssignRoles () {
      console.log(this.selectedRole)
      // console.log(this.selectedEmployees)
      let idCiasEmpleado = []
      for(let employee of this.selectedEmployees){
        idCiasEmpleado.push(employee.idCiaEmpleado)
      }
      console.log(idCiasEmpleado)
      if(this.selectedRole && idCiasEmpleado.length > 0){
        console.log(this.selectedRole)
        console.log(idCiasEmpleado.length)
        rolesService.assignRoleToEmployees(this.selectedRole, idCiasEmpleado)
          .then((response) => {
            console.log('Respuesta de assignRoles')
            this.getRoles()
            this.showSuccessMessage(this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
        
        this.dialogAssignRoles = false
        this.selectedRole=''
        this.selectedEmployees=[] 
        this.assignSearch=''
      }
    },
    saveChecksRoles () {
      console.log('aaaa')
      console.log(this.selectedCheckRoles)
      console.log(this.editedItem)
      console.log('******************')
      console.log(this.editedItem.idCiaEmpleado)
      console.log('******************')
      let authorities = []
      for(let authority of this.editedItem.authorities){
        authorities.push(authority.idRol)
      }
      console.log('bbbb')
      console.log(this.selectedCheckRoles)
      console.log(authorities)
      let insertRoles = []
      for(let idRole of this.selectedCheckRoles){
        if(!authorities.includes(idRole)){
          insertRoles.push(idRole)
        }
      }

      console.log('cccc')
      console.log('Los roles a insertar son')
      console.log(insertRoles)
      let deleteRoles = []
      for(let authority of authorities){
        if(!this.selectedCheckRoles.includes(authority)){ //&& authority != 8){
          deleteRoles.push(authority)
        }
      }
      console.log('dddd')
      console.log('Los roles a borrar son')
      console.log(deleteRoles)

      var assignError = false
      var deleteError = false

      if(insertRoles.length > 0 || deleteRoles.length > 0){

        rolesService.assignRolesToEmployee(this.editedItem.idCiaEmpleado, insertRoles)
            .then((response) => {
              console.log('Respuesta de assignRolesToEmployee')
              // this.getRoles()
              // this.showSuccessMessage(this.$t('lEditAlert'))

              rolesService.deleteRolesFromEmployee(this.editedItem.idCiaEmpleado, deleteRoles)
                .then((response) => {
                  console.log('Respuesta de assignRolesToEmployee')
                  this.showSuccessMessage(this.$t('lEditAlert'))
                  this.getRoles()
                  // this.getRoles()
                  // this.showSuccessMessage(this.$t('lEditAlert'))
                })
                .catch((error) => {
                  console.log(error)
                  this.showErrorMessage()
                  this.getRoles()
                  // this.showErrorMessage()
                })

            })
            .catch((error) => {
              console.log(error)
              this.showErrorMessage()
              // this.showErrorMessage()
            })
      }else{
        this.showInfoMessage(this.$t('lNoChangesAlert'))
      }
      this.dialogEditRoles = false

    },
    getRoles () {
      console.log('Llamada a getRoles')
      this.elements = []
      rolesService.retrieveRolesExcept(8)
        .then((response) => {
          console.log('Respuesta de getRoles')
          console.log(response)
          this.elements = this.transformData(response.data)
          console.log(this.elements)
        })
        .catch((error) => {
          console.log(error)
        })
    },
    returnEmpleadosForSelected(){
      console.log('Llamada a returnEmpleadosForSelected para tener los empleados a los que aplicar el rol')
      console.log(this.selectedRole)
      this.assignElements = []
      rolesService.retrieveRolesExcept(this.selectedRole)
          .then((response) => {
          console.log('Respuesta de getRoles')
          console.log(response)
          this.assignElements = this.transformData(response.data)
          console.log(this.assignElements)
        })
        .catch((error) => {
          console.log(error)
        }) 
    },
    getAuthorities(authorities){
      let salida = [];
      // console.log(authorities)
      for (let authority of authorities) {
        // console.log(authority)
        for (let i = 0; i < this.rolesEmpleados.length; i++) {
          var rol = this.rolesEmpleados[i].idRol;
          if(rol === authority.idRol){
            salida.push(this.rolesEmpleados[i].label)
          }
        }
      }
      return salida;
    },
    transformData (resultados) {
      let resultado = [] 
      console.log(resultados)
      for (let registro of resultados) {
        registro.nombre = registro.nombre + ' ' + registro.primerApellido + ' ' + registro.segundoApellido
        registro.authorities = registro.authorities.filter(authority => authority.idRol != 8).sort(this.compare)       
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
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    showSuccessMessage (message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    },
    showInfoMessage (message) {
      this.$swal({
        icon: 'info',
        title: this.$t('tInfoAlert'),
        text: message
      })
    }
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
  }
}
</script>
