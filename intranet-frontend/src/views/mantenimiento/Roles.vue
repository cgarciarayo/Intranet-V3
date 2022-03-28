<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h2>{{this.pageTitle}}</h2>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="4" color="background2">
        <v-card-title>
          <v-text-field
              outlined
              class="text-field-class mr-6"
            v-model="search"
            append-icon="mdi-magnify"
            :label="$t('lFilterEUCode')"
            single-line
            hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-btn
            right
            hide-details
            color="primary"
            @click="dialogAssignRoles = true"
          >{{ $t('bAdd') }}
          </v-btn>
        </v-card-title>
        <v-data-table
          :headers="headers"
          :items="elements"
          :search="search"
          :loading="this.elements.length === 0"
          :loading-text="$t('lLoading')"
          sort-by="idCiaEmpleado"
          :footer-props="footerProps"
        >

          <template v-slot:[`item.roles`]="{ item }">
            <span v-for="ctRoles in getAuthorities(item.roles)" :key="ctRoles.name">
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
              <span>{{ $t('ttEdit') }}</span>
            </v-tooltip>
          </template>

          <!-- Personalización de footer de tabla para locale -->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>

        <!-- Dialog de asignar los roles a uno o varios usuarios -->
        <v-dialog v-model="dialogAssignRoles"
                  persistent
                  max-width="55%">

          <v-card tile>
            <v-card-title>
              <span class="headline">{{$t('tAssignRoles')}}</span></v-card-title>
            <v-card-text>

              <v-row justify="space-between">
                  <v-col
                    cols="12"
                    md="6"
                  >
                    <v-autocomplete
                        outlined
                        class="text-field-class"
                      :items="rolesEmpleados"
                      v-model="selectedRole"
                      item-text="label"
                      item-value="idRol"
                      :label="$t('lSelectRol')"
                      v-on:change="returnEmpleadosForSelected"
                    ></v-autocomplete>
                  </v-col>
                  <v-col
                    cols="12"
                    md="6"
                  >
                  <span v-if="this.selectedRole">
                    <v-text-field
                        outlined
                        class="text-field-class"
                      v-model="assignSearch"
                      append-icon="mdi-magnify"
                      :label="$t('lFilterEUCode')"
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
                    <v-layout style="height: 55vh"> <!--vh is equivalent to %-->
                      <v-flex style="overflow: auto">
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
                          height="50%"
                          :hide-default-footer="true"
                          v-model="selectedEmployees"
                          disable-pagination
                        >
                        </v-data-table>
                      </v-flex>
                    </v-layout>
                  </span>
                 </v-col>
              </v-row>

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
        <v-dialog v-model="dialogEditRoles"
                  persistent
                  max-width="40%">
          <v-card tile>
            <v-card-title>
              <span class="headline">{{ $t('tEditRoles') }} - {{ editedItem.nombre }}</span>
            </v-card-title>
              <v-layout style="height: 70vh"> <!--vh is equivalent to %-->
                <v-flex style="overflow: auto">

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
                      >

                      </v-checkbox>

                      </span>
                    </v-col>

                </v-flex>
              </v-layout>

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
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  data () {
    return {
      elements: [],
      assignElements: [],
      search: '',
      assignSearch: '',
      selectedRole: '',
      selectedEmployees: [],
      selectedCheckRoles: [],
      dialogAssignRoles: false,
      dialogEditRoles: false,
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
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedItem: {
        id: -1,
        nombre: null,
      },
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start',  sortable: true, filterable: true, width: '40%' },
        { text: this.$t('lRoles'), value: 'roles', align: 'start', sortable: false, filterable: false, width: '35%' },
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, filterable: false, width: '5%' }
      ],
      assignHeaders: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lName'), value: 'nombre', align: 'start', sortable: true, filterable: true, width: '80%' },
      ]
    }
  },
  mounted () {
    this.getRoles()
  },
  methods: {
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
            gestionarAvisos()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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

        rolesService.assignRolesToEmployee(this.editedItem.idCiaEmpleado, insertRoles)
            .then(() => {

              rolesService.deleteRolesFromEmployee(this.editedItem.idCiaEmpleado, deleteRoles)
                .then(() => {
                  gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'))
                  this.getRoles()
                })
                .catch((error) => {
                  gestionarErrores(error,'error',this.$t('tErrorAlert'),
                      this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
                  this.getRoles()
                })

            })
            .catch((error) => {
              gestionarErrores(error,'error',this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })
      }else{
        gestionarAvisos('info', this.$t('tInfoAlert'), this.$t('lNoChangesAlert'))
      }
      this.dialogEditRoles = false

    },
    getRoles () {
      this.elements = []
      rolesService.retrieveRolesExcept(8)
        .then((response) => {
          this.elements = this.transformData(response.data)
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },
    returnEmpleadosForSelected(){
      this.assignElements = []
      rolesService.retrieveRolesExcept(this.selectedRole)
          .then((response) => {
          this.assignElements = this.transformData(response.data)
        })
        .catch((error) => {
          gestionarErrores(error,'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        }) 
    },
    getAuthorities(roles){
      let salida = [];
      for (let ctRoles of roles) {
        for (const item of this.rolesEmpleados) {
          let rol = item.idRol;
          if(rol === ctRoles.idRol){
            salida.push(item.label)
          }
        }
      }
      return salida;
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
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
  }
}
</script>

