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
          sort-by="idEmpleadoCia"
          :footer-props="footerProps"
        >
          <template v-slot:[`item.fullName`]="{ item }">
            {{item.nombre}} {{item.primerApellido}} {{item.segundoApellido}}
          </template>

          <template v-slot:[`item.authorities`]="{ item }">
            {{item.authorities}}
            <!-- {{getAuthorities(item.authorities)}} -->
            <!--<span v-for="ctRoles in item.authorities" :key="ctRoles.name">
              {{ ctRoles.name }}
            </span> -->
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
          <!-- <v-form ref="form"> -->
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
                        item-value="value"
                        :label="$t('lSelectRol')"
                      ></v-select>
                    </v-col>
                    <v-col
                      cols="12"
                      md="6"
                    >
                      <v-text-field
                        v-model="assignSearch"
                        class="mr-6"
                        append-icon="mdi-magnify"
                        :label="$t('lFilterCiaCode')"
                        single-line
                        hide-details
                      ></v-text-field>
                    </v-col>
                </v-row>
                <v-row justify="space-between">
                    <v-col
                      cols="12"
                      md="12"
                    >
                    <span v-if="this.assignElements>0">
                      <v-data-table
                        :headers="assignHeaders"
                        :items="assignElements"
                        :search="assignSearch"
                        sort-by="idEmpleadoCia"
                        show-select
                        :single-select=false
                        item-key="idEmpleadoCia"
                        fixed-header
                        height="400px"
                        v-model="selected"
                        :hide-default-footer="true"
                      ></v-data-table>
                    </span>
                    </v-col>
                </v-row>
                </v-container>
              </v-card-text>

              <v-card-actions>
                <v-spacer></v-spacer>
                  <v-btn color="secondary" @click="dialogAssignRoles = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
                <v-spacer></v-spacer>
              </v-card-actions>
            </v-card>
          <!-- </v-form> -->

        </v-dialog>

        <!-- Dialog de editar los roles de un empleado-->
        <v-dialog v-model="dialogEditRoles" persistent max-width="500px">
          <!-- <v-form ref="form"> -->
            <v-card tile>
              <v-card-title>
                <span class="headline">{{ $t('tEditRoles') }}</span></v-card-title>
              <v-card-text>
                <v-container>
                <v-row justify="space-between">
                    <v-col
                      cols="12"
                      md="12"
                    >
                      <v-text-field
                        v-model.trim="editedItem.nombre"
                        :rules="[rules.validations.required, rules.validations.notEmptyText, rules.maxLengthName]"
                        :placeholder="$t('lRequiredPlaceholder')"
                      ></v-text-field>
                    </v-col>
                </v-row>
                <v-row justify="space-between">
                    <v-col
                      cols="12"
                      md="12"
                    >
                      <v-text-field
                        v-model.trim="editedItem.nombre"
                        :rules="[rules.validations.required, rules.validations.notEmptyText, rules.maxLengthName]"
                        :placeholder="$t('lRequiredPlaceholder')"
                      ></v-text-field>
                    </v-col>
                </v-row>
                </v-container>
              </v-card-text>

              <v-card-actions>
                <v-spacer></v-spacer>
                  <v-btn color="secondary" @click="dialogEditRoles = false">{{ $t('bCancel') }}</v-btn>
                  <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
                <v-spacer></v-spacer>
              </v-card-actions>
            </v-card>
          <!-- </v-form> -->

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
      selected: [],
      dialogAssignRoles: false,
      dialogEditRoles: false,
      rolesEmpleados: [
        {label: 'MANAGER', value: 'ROLE_MANAGER'},
        {label: 'VALIDADOR', value: 'ROLE_VALIDADOR'},
        {label: 'RESPONSABLE COMERCIAL', value: 'ROLE_RESP_COMERCIAL'},
        {label: 'JEFE DE PROYECTO', value: 'ROLE_JEFE_PROYECTO'},
        {label: 'DIRECTOR', value: 'ROLE_DIRECTOR'},
        {label: 'ADMINISTRADOR', value: 'ROLE_ADMIN'},
        {label: 'ADMINISTRADOR DE IQA', value: 'ROLE_ADMINIQA'},
        {label: 'COMUNICACION', value: 'ROLE_COMUNICACION'}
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
        idCiaDirector: null,
        idCiaPM: null
      },
      defaultUE: {
        id: -1,
        nombre: null,
        fechaBaja: null,
        idCiaDirector: null,
        idCiaPM: null
      },
      headers: [
        { text: this.$t('lCiaCode'), value: 'idEmpleadoCia', align: 'start', width: '20%' },
        { text: this.$t('lName'), value: 'fullName', align: 'start',  sortable: false, filterable: true, width: '35%' },
        { text: this.$t('lRoles'), value: 'authorities', align: 'start', sortable: false, filterable: false, width: '35%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ],
      assignHeaders: [
        { text: this.$t('lCiaCode'), value: 'idEmpleadoCia', align: 'start', width: '20%' },
        { text: this.$t('lName'), value: 'fullName', align: 'start',  sortable: false, filterable: true, width: '40%' },
        { text: this.$t('lApellidos'), value: 'fullName', align: 'start',  sortable: false, filterable: true, width: '40%' },
      ]
    }
  },
  mounted () {
    this.getRoles()
    this.getAllExistingRoles()
  },
  methods: {
    assignRoles () {
      // this.editItem(this.editedItem)
      this.dialogAssignRoles = true
    },
    editItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEditRoles = true
    },
    close () {
      this.dialogAssignRoles = false
      this.editedItem = Object.assign({}, this.defaultUE)
      this.editedIndex = -1
      // this.clearValidations()
    },
    saveItemConfirm () {
      // if (this.validate()) {
      //   console.log(this.editedItem)
        console.log(this.selected)
      //   //this.saveEU()
      //   this.close()
      // }
    },
    // validate () {
    //   return this.$refs.form.validate()
    // },
    // clearValidations () {
    //   if (this.$refs.form) {
    //     return this.$refs.form.reset()
    //   }
    // },
    getRoles () {
      console.log('Llamada a getRoles')
      this.elements = []
      rolesService.retrieveRoles()
        .then((response) => {
          console.log('Respuesta de getRoles')
          console.log(response)
          this.elements = response.data
          console.log(this.elements)
        })
        .catch((error) => {
          console.log(error)
        })
    },
    getAuthorities(item){
      let salida = [];
      console.log('Valor de salida')
      for (let value of item) {
        console.log(value.nombre);
        console.log('hola')
        console.log(this.rolesEmpleados)
        //console.log(this.rolesEmpleados[value.nombre])
        for (let i = 0; i < this.rolesEmpleados.length; i++) {
          var raceName = this.rolesEmpleados[i].value;
          console.log(raceName)
          console.log(value.nombre)
          if(raceName === value.nombre){
            console.log (this.rolesEmpleados[i].label);
            salida.push(this.rolesEmpleados[i].label)
          }
        }
      }
      return salida;
    },
    getAllExistingRoles () {
      rolesService.retrieveExistingRoles()
        .then((response) => {
          console.log('Respuesta de getAllExistingRoles')
          console.log(response)
          //this.elements = response.data
          console.log(response.data)//this.elements)
        })
        .catch((error) => {
          console.log(error)
        })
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
    }
  },
  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
  }
}
</script>
