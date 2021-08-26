<template>
  <div>
    <div  class="titlefont mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="filtro ma-5" >
      <v-card tile elevation="4">
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
              v-model="search"
              class="mr-6"
              append-icon="mdi-magnify"
              :label="$t('lFilter')"
              single-line
              hide-details
          ></v-text-field>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-btn
              right
              hide-details
              color="primary"
              @click="addItem()"
          >{{ $t('bAdd') }}
          </v-btn>
        </v-card-title>

        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table
            :headers="headers"
            :items="elements"
            :search="search"
            :loading="this.elements.length === 0"
            :loading-text="$t('lLoading')"
            sort-by="id"
            :footer-props="footerProps"
        >

          <!-- Carga de dialog para alta de tarjeta-->

          <template v-slot:top>
            <v-dialog v-model="dialogAlta" persistent max-width="50%">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline ml-2 mt-2">{{ itemDialogTitle }}</span>
                  </v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row>
                        <v-col cols="4">
                          <v-text-field
                              v-model="editedItem.idCiaEmpleado"
                              :rules="[rules.required, rules.noNegativeValue]"
                              :label="$t('lCode')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              type="number"
                              append-icon="mdi-numeric"
                              :disabled="!editedItem.empleadoCia"
                              min="0"
                          ></v-text-field>
                        </v-col>

                        <v-col cols="4">
                          <v-checkbox
                              v-model="editedItem.empleadoCia"
                              :label="'¿Es empleado?'"
                          ></v-checkbox>
                        </v-col>

                        <v-col cols="4">
                          <v-text-field
                              v-model="editedItem.nombre"
                              :rules="[rules.required,rules.notEmptyText]"
                              :label="$t('lName')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-account-outline"
                          ></v-text-field>
                        </v-col>
                      </v-row>

                      <v-row>
                        <v-col cols="4">
                          <v-select
                              v-model="editedItem.tipoTarjeta"
                              :items="offices"
                              :item-text="item => item.nombre"
                              item-value="tipoTarjeta"
                              :label="$t('lCardType')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :rules="[rules.required]"
                              append-icon="mdi-graph-outline"
                          ></v-select>
                        </v-col>

                        <v-col cols="4" class="">
                          <v-text-field
                              v-model="editedItem.tarjeta"
                              :label="$t('lCard')"
                              :rules="[rules.required]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-smart-card-outline"
                          ></v-text-field>
                        </v-col>

                        <v-col cols="4" class="">
                          <v-text-field
                              v-model="editedItem.tarjetaControl"
                              :label="$t('lCardAccessControl')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-smart-card-outline"
                          ></v-text-field>
                        </v-col>
                      </v-row>

                      <v-row>
                        <v-col cols="4">
                          <v-select
                              v-model="editedItem.idOficina"
                              :items="offices"
                              :item-text="item => item.nombre"
                              item-value="idOficina"
                              :label="$t('lOffice')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-office-building-marker-outline"
                          ></v-select>
                        </v-col>

                        <v-col cols="4" class="">
                          <v-text-field
                              v-model="editedItem.fechaAlta"
                              :rules="[rules.required]"
                              :label="$t('lEmployeeJoiningDate')"
                              type="date"
                              :max="editedItem.fechaBajaCia"
                          >
                          </v-text-field>
                        </v-col>

                        <v-col cols="4" class="">
                          <v-text-field
                              v-model="editedItem.fechaBaja"
                              :label="$t('lEmployeeLeavingDate')"
                              type="date"
                              :min="editedItem.fechaAltaCia"
                          >
                          </v-text-field>
                        </v-col>
                      </v-row>

                    </v-container>
                  </v-card-text>

                  <v-card-actions>
                    <v-spacer></v-spacer>
                    <v-btn color="secondary" @click="dialogAlta = false; $refs.form.reset()">{{ $t('bCancel') }}</v-btn>
                    <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
                    <v-spacer></v-spacer>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>


            <!-- Carga de dialog para edición de empleado -->

            <v-dialog v-model="dialogEdit" persistent max-width="80%">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline ml-2 mt-2">{{ itemDialogTitle }}</span></v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row>
                        <v-col cols="auto">
                          <v-text-field
                              v-model="editedItem.idCiaEmpleado"
                              :rules="[rules.required, rules.noNegativeValue]"
                              :label="$t('lCode')"
                              type="number"
                              append-icon="mdi-numeric"
                              :disabled="!idCiaEditable"
                              min="0"
                          ></v-text-field>
                        </v-col>

                        <v-col cols="auto" class="">
                          <v-text-field
                              v-model="editedItem.tarjeta"
                              :label="$t('lCard')"
                              append-icon="mdi-smart-card-outline"
                          ></v-text-field>
                        </v-col>

                        <v-col cols="auto" class="">
                          <v-text-field
                              v-model="editedItem.horasSemanales"
                              :rules="[rules.required, rules.noNegativeValue]"
                              :label="$t('lHoursPerWeek')"
                              type="number"
                              append-icon="mdi-calendar-clock"
                              min="0"
                          ></v-text-field>
                        </v-col>

                        <v-col cols="auto" class="">
                          <v-text-field
                              v-model="editedItem.fechaAltaCia"
                              :rules="[rules.required]"
                              :label="$t('lEmployeeJoiningDate')"
                              type="date"
                              :max="editedItem.fechaBajaCia"
                          >
                          </v-text-field>
                        </v-col>

                        <v-col cols="auto" class="">
                          <v-text-field
                              v-model="editedItem.fechaBajaCia"
                              :label="$t('lEmployeeLeavingDate')"
                              type="date"
                              :min="editedItem.fechaAltaCia"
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
                              :label="$t('lSurname')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-account-outline"
                          ></v-text-field>
                        </v-col>

                        <v-col>
                          <v-text-field
                              v-model="editedItem.segundoApellido"
                              :label="$t('lSecondSurname')"
                              append-icon="mdi-account-outline"
                          ></v-text-field>
                        </v-col>
                      </v-row>

                      <v-row>
                        <v-col>
                          <v-text-field
                              v-model="editedItem.email"
                              :rules="[rules.required,rules.email]"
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
                              :item-text="item => item.nombre"
                              item-value="idPuesto"
                              :label="$t('lPosition')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :rules="[rules.required]"
                              append-icon="mdi-graph-outline"
                          ></v-select>
                        </v-col>

                        <v-col>
                          <v-select
                              v-model="editedItem.idOficina"
                              :items="offices"
                              :item-text="item => item.nombre"
                              item-value="idOficina"
                              :label="$t('lOffice')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :rules="[rules.required]"
                              append-icon="mdi-office-building-marker-outline"
                          ></v-select>
                        </v-col>
                      </v-row>

                      <v-row>
                        <v-col cols="4">
                          <v-text-field
                              v-model="decryptedActualBankAccountSliced"
                              :label="$t('lBankAccountNumber')"
                              append-icon="mdi-bank-outline"
                              disabled
                          ></v-text-field>
                        </v-col>

                        <v-tooltip top>
                          <template v-slot:activator="{ on, attrs }">
                            <v-icon
                                v-bind="attrs"
                                v-on="on"
                                type="button"
                                v-clipboard:copy="decryptedActualBankAccountSliced"
                                v-clipboard:success="onCopy"
                                v-clipboard:error="onError"
                                :disabled="bankAccountNumberIsEmpty"
                            >mdi-content-copy</v-icon>
                          </template>
                          <span>{{ $t('ttCopyBankAccountNumber') }}</span>
                        </v-tooltip>

                        <v-col cols="auto" class="ml-5">
                          <v-checkbox
                              v-model="editedItem.excluidoNotificaciones"
                              :label="$t('lExcludeNotifications')"
                              append-icon="mdi-bell-remove-outline"
                          >
                          </v-checkbox>
                        </v-col>
                        <v-spacer></v-spacer>
                      </v-row>
                      <v-divider class="my-3"></v-divider>

                      <v-row>
                        <v-col>
                          <h3>{{ $t('tVacations') }}</h3>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col v-show="isEditEmployee === true">
                          <v-text-field
                              v-model="editedItem.diasVacacionesPasado"
                              :label="pastHolidaysDaysTitle"
                              type="number"
                              min="0"
                          >
                          </v-text-field>
                        </v-col>

                        <v-col
                            v-show="editedItem.diasVacacionesPasado > 0
                           || editedItem.vacacionesPasadoNoCaducan === true">
                          <v-checkbox
                              v-model="editedItem.vacacionesPasadoNoCaducan"
                              label="No caducan"
                          >
                          </v-checkbox>
                        </v-col>

                        <v-col>
                          <v-text-field
                              v-model="editedItem.diasVacacionesPresente"
                              :label="holidaysDaysTitle"
                              type="number"
                              min="0"
                              item-value="diasVacacionesPresente"
                          >
                          </v-text-field>
                        </v-col>

                        <v-col v-show="isEditEmployee === true">
                          <v-text-field
                              v-model="editedItem.diasVacacionesFuturo"
                              :label="futureHolidaysDaysTitle"
                              type="number"
                              min="0"
                          >
                          </v-text-field>
                        </v-col>
                        <v-spacer></v-spacer>
                        <v-spacer></v-spacer>
                      </v-row>
                      <v-divider class="my-3"></v-divider>

                      <v-row>
                        <v-col>
                          <v-autocomplete
                              v-model="editedItem.idCiaManager"
                              :items="managers"
                              :item-text="item => item.idCiaEmpleado+' - '+item.nombre +' '+item.primerApellido +' '+item.segundoApellido"
                              item-value="idCiaEmpleado"
                              :label="$t('lManager')"
                              type="String"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :rules="[rules.required]"
                          >
                          </v-autocomplete>
                        </v-col>
                        <v-spacer></v-spacer>
                        <v-spacer></v-spacer>
                      </v-row>
                    </v-container>
                  </v-card-text>

                  <v-card-actions>
                    <v-spacer></v-spacer>
                    <v-btn color="secondary"
                           @click="dialogEdit = false;
                           $refs.form.reset(); bankAccountNumberIsEmpty = true;
                           decryptedActualBankAccountSliced = ''"
                    >{{ $t('bCancel') }}</v-btn>
                    <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
                    <v-spacer></v-spacer>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>
          </template>

          <!-- template para mostrar empleado con formato [nombre] [primerApellido] [segundoApellido]-->
          <template v-slot:[`item.nombreCompleto`]="{ item }">
            {{ item.nombre }} {{ item.primerApellido }} {{ item.segundoApellido }}
          </template>

          <!-- Personalización de columna de acciones con los botones de edición y baja -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon color="primary" v-bind="attrs" v-on="on" @click="editItem(item)">mdi-pencil</v-icon>
              </template>
              <span>{{ $t('ttModifyEmployee') }}</span>
            </v-tooltip>
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon color="error" v-bind="attrs" v-on="on" @click="deleteItem(item)">mdi-delete</v-icon>
              </template>
              <span>{{ $t('ttDelete') }}</span>
            </v-tooltip>
          </template>

        </v-data-table>


      </v-card>
    </div>
  </div>
</template>

<script>
import validations from '@/mixins/validations'
import {gestionTarjetasService} from "@/services/fichaje/gestionTarjetas.service";
import {gestionarErrores} from "@/mixins/gestionAvisos";

export default {
  name: "GestionTarjetas.vue",

  data(){
    return{
      elements: [],
      search: '',
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', width: '10%' },
        { text: this.$t('lProcedence'), value: 'oficina.nombre', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lCardAccessControl'), value: 'tarjetaControl', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lIntranetCard'), value: 'tarjeta', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lName'), value: 'nombreCompleto', align: 'right', sortable: false, filterable: true, width: '15%' },
        { text: this.$t('lCardType'), value: 'tipoTarjeta', align: 'right', sortable: false, filterable: false, width: '15%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ],

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      dialogAlta: false,
      dialogEdit: false,
      editedIndex: -1,
      editedItem: {},

      defaultCard: {
        idTarjeta: -1,
        tarjeta: '',
        tarjetaControl:'',
        empleadoCia: null,
        oficina: null,
        tipoTarjeta: null,
        descripcion: '',
        fechaAltaCia: null,
        fechaBajaCia: null

      },
      offices: [],
      rules: validations,

    }
  },


  created(){
    this.getCards();
  },


  methods: {

    addItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogAlta = true
      //this.editItem(this.editedItem)
    },

    editItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEdit = true
    },

    getCards(){
      gestionTarjetasService.retrieveCards()
          .then((response) => {
            this.elements = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    newCard(){

    },

    deleteCard(){

    },

    updateCard(){

    },

    actionSelection(editedItem){
      if (this.$refs.form.validate()) {
        if (editedItem.idCiaEmpleado != null) {
          this.updateCard(editedItem)
        } else {
          this.newCard(editedItem)
        }
      }
    }

  },
  computed: {
    itemDialogTitle() {
      return this.editedIndex === -1 ? this.$t('tNewCard') : this.$t('tEditEmployee')
    },

    pageTitle () {
      return this.$route.meta.title
    }
  }
}

</script>

<style scoped>

</style>