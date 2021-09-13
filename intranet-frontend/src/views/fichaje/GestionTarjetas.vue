<template>
  <div>
    <div  class="titlefont mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="filtro ma-5" >

      <v-card tile elevation="4">
        <v-card>

        <v-tabs v-model="tab" show-arrows>

          <v-tabs-slider></v-tabs-slider>
          <v-tab>Empleados</v-tab>
          <v-tab>Invitados</v-tab>

          <!-- Carga de dialog para alta de tarjeta invitado-->


            <v-dialog v-model="dialogAltaTarjetaInvitado" persistent max-width="40%">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline ml-2 mt-2">{{ itemDialogTitleTarjetaInvitado }}</span>
                  </v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row>

                        <v-col cols="6">

                          <v-select
                              v-model="editedItem.tipoTarjeta"
                              :items="tipoTarjeta"
                              :item-text="item => item.nombre"
                              item-value="tipoTarjeta"
                              :label="$t('lCardType')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :rules="[rules.required]"
                              append-icon="mdi-graph-outline"
                              :disabled="disableTipoTarjeta"
                              @change="tipoTarjetaChangeAdd()"

                          ></v-select>
                        </v-col>
                        <v-col cols="6">
                          <v-text-field
                              v-model="editedItem.descripcion"
                              :rules="[rules.required,rules.notEmptyText]"
                              :label="$t('lName')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :disabled="disableDescripcion"
                              append-icon="mdi-account-outline"
                          ></v-text-field>
                        </v-col>
                      </v-row>

                      <v-row>


                        <v-col cols="6" class="">
                          <v-text-field
                              v-model="editedItem.tarjeta"
                              :label="$t('lCard')"
                              :rules="[rules.required]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :disabled="disableTarjeta"
                              append-icon="mdi-smart-card-outline"
                          ></v-text-field>
                        </v-col>
                        <v-col cols="6">
                          <v-select
                              v-model="editedItem.procedencia"
                              :items="offices"
                              :item-text="item => item.nombre"
                              item-value="idOficina"
                              :label="$t('lOffice')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-office-building-marker-outline"
                          ></v-select>
                        </v-col>
                      </v-row>

                      <v-row>


                        <v-col cols="6" class="">
                          <v-text-field
                              v-model="editedItem.fechaAltaTarjeta"
                              :rules="[rules.required]"
                              :label="$t('lEmployeeJoiningDate')"
                              type="date"
                              :disabled="disablefechaAltaTarjeta"
                              :max="editedItem.fechaBajaCia"
                          >
                          </v-text-field>
                        </v-col>

                        <v-col cols="6" class="">
                          <v-text-field
                              v-model="editedItem.fechaBajaTarjeta"
                              :label="$t('lEmployeeLeavingDate')"
                              type="date"
                              :disabled="disablefechaBajaTarjeta"
                              :min="editedItem.fechaAltaCia"
                          >
                          </v-text-field>
                        </v-col>
                      </v-row>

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

          <!-- Carga de dialog para editar  tarjeta invitado-->


          <v-dialog v-model="dialogEditTarjetaInvitado" persistent max-width="40%">
            <v-form ref="form">
              <v-card tile>
                <v-card-title>
                  <span class="headline ml-2 mt-2">{{ itemDialogTitleTarjetaInvitado }}</span>
                </v-card-title>
                <v-card-text>
                  <v-container>
                    <v-row>

                      <v-col cols="6">

                        <v-select
                            v-model="editedItem.tipoTarjeta"
                            :items="tipoTarjeta"
                            :item-text="item => item.nombre"
                            item-value="tipoTarjeta"
                            :label="$t('lCardType')"
                            :placeholder="$t('lRequiredPlaceholder')"
                            :rules="[rules.required]"
                            append-icon="mdi-graph-outline"
                            :disabled="disableTipoTarjeta"
                            @change="tipoTarjetaChangeEdit()"

                        ></v-select>
                      </v-col>
                      <v-col cols="6">
                        <v-text-field
                            v-model="editedItem.descripcion"
                            :rules="[rules.required,rules.notEmptyText]"
                            :label="$t('lName')"
                            :placeholder="$t('lRequiredPlaceholder')"
                            :disabled="disableDescripcion"
                            append-icon="mdi-account-outline"
                        ></v-text-field>
                      </v-col>
                    </v-row>
                    <v-row>
                      <v-col cols="6" class="">
                        <v-text-field
                            v-model="editedItem.tarjeta"
                            :label="$t('lCard')"
                            :rules="[rules.required]"
                            :placeholder="$t('lRequiredPlaceholder')"
                            :disabled="disableTarjeta"
                            append-icon="mdi-smart-card-outline"
                        ></v-text-field>
                      </v-col>
                      <v-col cols="6">
                        <v-select
                            v-model="editedItem.procedencia"
                            :items="offices"
                            :item-text="item => item.nombre"
                            item-value="idOficina"
                            :label="$t('lOffice')"
                            :placeholder="$t('lRequiredPlaceholder')"
                            :disabled="disableProcedencia"
                            append-icon="mdi-office-building-marker-outline"
                        ></v-select>
                      </v-col>
                    </v-row>

                    <v-row>


                      <v-col cols="6" class="">
                        <v-text-field
                            v-model="editedItem.fechaAltaTarjeta"
                            :rules="[rules.required]"
                            :label="$t('lEmployeeJoiningDate')"
                            type="date"
                            :disabled="disablefechaAltaTarjeta"
                            :max="editedItem.fechaBajaCia"
                        >
                        </v-text-field>
                      </v-col>

                      <v-col cols="6" class="">
                        <v-text-field
                            v-model="editedItem.fechaBajaTarjeta"
                            :label="$t('lEmployeeLeavingDate')"
                            type="date"
                            :disabled="disablefechaBajaTarjeta"
                            :min="editedItem.fechaAltaCia"
                        >
                        </v-text-field>
                      </v-col>
                    </v-row>

                  </v-container>
                </v-card-text>

                <v-card-actions>
                  <v-spacer></v-spacer>
                  <v-btn color="secondary" @click="close">{{ $t('bCancel') }}</v-btn>
                  <v-btn color="primary" @click="updateItemConfirm">{{ $t('bSave') }}</v-btn>
                  <v-spacer></v-spacer>
                </v-card-actions>
              </v-card>
            </v-form>
          </v-dialog>
          <!-- Carga de dialog para alta de tarjeta temporal para empleados-->


          <v-dialog v-model="dialogAltaTarjetaTemporal" persistent max-width="50%">
            <v-form ref="form">
              <v-card tile>
                <v-card-title>
                  <span class="headline ml-2 mt-2">{{ itemDialogTitleTarjetaTemporal }}</span>
                </v-card-title>
                <v-card-text>
                  <v-container>
                    <v-row>
                      <v-col cols="6">
                        <v-text-field
                            v-model="editedItem.idCiaEmpleado"
                            :rules="[rules.required, rules.noNegativeValue]"
                            :label="$t('lCode')"
                            :placeholder="$t('lRequiredPlaceholder')"
                            type="number"
                            append-icon="mdi-numeric"

                        ></v-text-field>
                      </v-col>

                      <v-col cols="6">
                        <v-text-field
                            v-model="editedItem.descripcion"
                            :rules="[rules.required,rules.notEmptyText]"
                            :label="$t('lName')"
                            :placeholder="$t('lRequiredPlaceholder')"
                            append-icon="mdi-account-outline"
                        ></v-text-field>
                      </v-col>
                    </v-row>
                    <v-row>

                      <v-col cols="6">
                        <v-select
                            v-model="editedItem.procedencia"
                            :items="offices"
                            :item-text="item => item.nombre"
                            item-value="idOficina"
                            :label="$t('lOffice')"
                            :placeholder="$t('lRequiredPlaceholder')"
                            append-icon="mdi-office-building-marker-outline"
                        ></v-select>
                      </v-col>
                      <v-col cols="6" class="">
                        <v-text-field
                            v-model="editedItem.tarjeta"
                            :label="$t('lCard')"
                            :rules="[rules.required]"
                            :placeholder="$t('lRequiredPlaceholder')"
                            append-icon="mdi-smart-card-outline"
                        ></v-text-field>
                      </v-col>

                    </v-row>

                  </v-container>
                </v-card-text>

                <v-card-actions>
                  <v-spacer></v-spacer>
                  <v-btn color="secondary" @click="close">{{ $t('bCancel') }}</v-btn>
                  <v-btn color="primary" @click="saveTemporaryEmployeeCardsConfirm">{{ $t('bSave') }}</v-btn>
                  <v-spacer></v-spacer>
                </v-card-actions>
              </v-card>
            </v-form>
          </v-dialog>

        </v-tabs>
        <v-tabs-items v-model="tab">
          <v-tab-item>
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
              color="primary"
              @click="addItemTarjetaTemporal()"
          >{{ $t('bAddTemporaryCard') }}
          </v-btn>


        </v-card-title>

        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table
            :headers="headersEmployees"
            :items="employeeCards"
            :search="search"
            :loading="this.employeeCards.length === 0"
            :loading-text="$t('lLoading')"
            sort-by="id"
            :footer-props="footerProps"
        >


            <!-- Carga de dialog para edición de empleado -->

            <v-dialog v-model="dialogEdit" persistent max-width="80%">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline ml-2 mt-2">{{ itemDialogTitleTarjetaTemporal }}</span></v-card-title>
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
                <v-icon color="error" v-bind="attrs" v-on="on" @click="deleteEmployeeCardItem(item)">mdi-delete</v-icon>
              </template>
              <span>{{ $t('ttDelete') }}</span>
            </v-tooltip>
          </template>

           </v-data-table>
          </v-tab-item>
          <v-tab-item>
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
                  color="primary"
                  @click="addItemTarjetaInvitado()"
              >{{ $t('bAddGuestCard') }}
              </v-btn>

            </v-card-title>

            <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
            <v-data-table
                :headers="headersGuestCards"
                :items="GuestCards"
                :search="search"
                :loading="this.GuestCards.length === 0"
                :loading-text="$t('lLoading')"
                sort-by="id"
                :footer-props="footerProps"
            >


              <!-- Personalización de columna de acciones con los botones de edición y baja de tarjeta invitados-->
              <template v-slot:[`item.actions`]="{ item }">
                <v-tooltip top>
                  <template v-slot:activator="{ on, attrs }">
                    <v-icon color="primary" v-bind="attrs" v-on="on" @click="editItemTarjetaInvitado(item)">mdi-pencil</v-icon>
                  </template>
                  <span>{{ $t('ttEditGuestCard') }}</span>
                </v-tooltip>
                <v-tooltip top>
                  <template v-slot:activator="{ on, attrs }">
                    <v-icon color="error" v-bind="attrs" v-on="on" @click="deleteExternalUserCardItem(item)">mdi-delete</v-icon>
                  </template>
                  <span>{{ $t('ttDelete') }}</span>
                </v-tooltip>
              </template>

            </v-data-table>
          </v-tab-item>

      </v-tabs-items>


        </v-card>

      </v-card>
    </div>
  </div>
</template>

<script>
import validations from '@/mixins/validations'
import {gestionTarjetasService} from "@/services/fichaje/gestionTarjetas.service";
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";


export default {
  name: "GestionTarjetas.vue",

  data(){
    return{
      employeeCards: [],
      GuestCards: [],
      disableTipoTarjeta:false,
      disableTarjeta:false,
      disableDescripcion:false,
      disableProcedencia:false,
      disablefechaAltaTarjeta:true,
      disablefechaBajaTarjeta:true,
      tab: null,
      search: '',
      headersEmployees: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', width: '10%' },
        { text: this.$t('lProcedence'), value: 'procedencia', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lCardAccessControl'), value: 'tarjetaControl', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lIntranetCard'), value: 'tarjeta', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lName'), value: 'descripcion', align: 'right', sortable: false, filterable: true, width: '15%' },
        { text: this.$t('lCardType'), value: 'tipoTarjeta', align: 'right', sortable: false, filterable: false, width: '15%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ],

      headersGuestCards: [
        { text: this.$t('lCode'), value: 'idUsuario', align: 'start', width: '10%' },
        { text: this.$t('lProcedence'), value: 'procedencia', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lCardAccessControl'), value: 'tarjeta', align: 'start', sortable: true, filterable: true, width: '20%' },
        { text: this.$t('lDescription'), value: 'descripcion', align: 'right', sortable: false, filterable: true, width: '15%' },
        { text: this.$t('lCardType'), value: 'tipoTarjeta', align: 'right', sortable: false, filterable: false, width: '15%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ],

      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: '-1' }]
      },
      dialogAltaTarjetaInvitado: false,
      dialogAltaTarjetaTemporal: false,
      dialogEditTarjetaInvitado: false,
      editedIndex: -1,
      editedItem: {
        idCiaEmpleado:-1,
        idUsuario: -1,
        descripcion: '',
        tarjeta: '',
        tipoTarjeta: null,
        procedencia: null,
        fechaAltaTarjeta: null,
        fechaBajaTarjeta: null
      },

      defaultCard: {
        idCiaEmpleado:-1,
        idUsuario: -1,
        descripcion: '',
        tarjeta: '',
        tipoTarjeta: null,
        procedencia: null,
        fechaAltaTarjeta: null,
        fechaBajaTarjeta: null

      },
      offices: ['Madrid', 'Cuenca'],
      tipoTarjeta: ['Temporal', 'Permanente'],
      rules: validations,

    }
  },

  deleteExternalUserCardItem (item) {
    this.editedIndex = this.GuestCards.indexOf(item)
    this.editedItem = Object.assign({}, item)
    mostrarSolicitudConfirmarOperacion('question',this.$t('tDeactivateItem'),this.$t('lDeactivateItem'),
        this.$t('bCancel').toUpperCase(),this.$t('bDeactivate').toUpperCase()).then((result) => {
      if (result.isConfirmed) {
        this.deleteExternalUserCardConfirm()
      } else if (result.isDismissed) {
        this.closeDelete()
      }
    })
  },
  deleteExternalUserCardConfirm () {
    this.deleteExternalUserCard()
    this.closeDelete()
  },
  deleteExternalUserCard(){
    gestionTarjetasService.deleteExternalUserCards(this.editedItem.idUsuario)
        .then(() => {
          this.getGuestCards()
          gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
  },

  deleteEmployeeCardItem (item) {
    this.editedIndex = this.employeeCards.indexOf(item)
    this.editedItem = Object.assign({}, item)
    mostrarSolicitudConfirmarOperacion('question',this.$t('tDeactivateItem'),this.$t('lDeactivateItem'),
        this.$t('bCancel').toUpperCase(),this.$t('bDeactivate').toUpperCase()).then((result) => {
      if (result.isConfirmed) {
        this.deleteEmployeeCardConfirm()
      } else if (result.isDismissed) {
        this.closeDelete()
      }
    })
  },
  deleteEmployeeCardConfirm () {
    this.deleteEmployeeCards()
    this.closeDelete()
  },
  deleteEmployeeCards(){
    gestionTarjetasService.deleteEmployeeCards(this.editedItem.idCiaEmpleado)
        .then(() => {
          this.getCards()
          gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
  },methods: {

    addItemTarjetaInvitado (item) {
      this.editedIndex = this.GuestCards.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogAltaTarjetaInvitado = true


    },
    addItemTarjetaTemporal (item) {
      this.editedIndex = this.employeeCards.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogAltaTarjetaTemporal = true


    },

    editItemTarjetaInvitado  (item) {
      this.editedIndex = this.GuestCards.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEditTarjetaInvitado = true
      this.disableTarjeta=true
      this.disableDescripcion=true
      this.disableProcedencia=true
      this.disablefechaBajaTarjeta = this.editedItem.fechaBajaTarjeta == null;
      this.disablefechaAltaTarjeta=true;
      this.editedItem.fechaAltaTarjeta=this.formatDate(this.editedItem.fechaAltaTarjeta);
      this.editedItem.fechaBajaTarjeta=this.formatDate(this.editedItem.fechaBajaTarjeta);
    },
    close() {
      this.dialogAltaTarjetaTemporal = false
      this.dialogEditTarjetaInvitado = false
      this.dialogAltaTarjetaInvitado = false
      this.disablefechaAltaTarjeta=false
      this.disablefechaBajaTarjeta= false
      this.editedItem = Object.assign({}, this.defaultCard)
      this.editedIndex = -1
    },
    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultCard)
      this.editedIndex = -1
    },

    getCards(){
      gestionTarjetasService.retrieveEmployeeCards()
          .then((response) => {
            this.employeeCards = response.data

          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    getGuestCards(){
      gestionTarjetasService.retrieveGestCards()
          .then((response) => {
            this.GuestCards = response.data

          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    saveGuestCards() {

      gestionTarjetasService.createGuestCards(this.editedItem)
          .then(() => {
            this.getGuestCards()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    updateGuestCards()
      {
        gestionTarjetasService.updateGuestCard(this.editedItem)
            .then(() => {
              this.getGuestCards()
              gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'))
            })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
            })

    },
    saveTemporaryEmployeeCards() {

      gestionTarjetasService.createTemporaryEmployeeCards(this.editedItem)
          .then(() => {
            this.getCards()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })

    },

    deleteExternalUserCardItem (item) {
      this.editedIndex = this.GuestCards.indexOf(item)
      this.editedItem = Object.assign({}, item)
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeactivateItem'),this.$t('lDeactivateItem'),
          this.$t('bCancel').toUpperCase(),this.$t('bDeactivate').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.deleteExternalUserCardConfirm()
        } else if (result.isDismissed) {
          this.closeDelete()
        }
      })
    },
    deleteExternalUserCardConfirm () {
      this.deleteExternalUserCard()
      this.closeDelete()
    },
    deleteExternalUserCard(){
      gestionTarjetasService.deleteExternalUserCards(this.editedItem.idUsuario)
          .then(() => {
            this.getGuestCards()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    deleteEmployeeCardItem (item) {
      this.editedIndex = this.employeeCards.indexOf(item)
      this.editedItem = Object.assign({}, item)
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeactivateItem'),this.$t('lDeactivateItem'),
          this.$t('bCancel').toUpperCase(),this.$t('bDeactivate').toUpperCase()).then((result) => {
        if (result.isConfirmed) {
          this.deleteEmployeeCardConfirm()
        } else if (result.isDismissed) {
          this.closeDelete()
        }
      })
    },
    deleteEmployeeCardConfirm () {
      this.deleteEmployeeCards()
      this.closeDelete()
    },
    deleteEmployeeCards(){
      gestionTarjetasService.deleteEmployeeCards(this.editedItem.idCiaEmpleado)
          .then(() => {
            this.getCards()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },



    tipoTarjetaChangeAdd(){
     if(this.editedItem.tipoTarjeta === 'Permanente') {
       this.disablefechaAltaTarjeta = false
       this.disablefechaBajaTarjeta = true
       this.disableTarjeta= false
       this.disableDescripcion =false
       this.editedItem.fechaBajaTarjeta=null
     }
     else {
       this.disablefechaBajaTarjeta = false
       this.disablefechaAltaTarjeta = false
       this.disableTarjeta= false
       this.disableDescripcion =false
     }
    },
    tipoTarjetaChangeEdit(){
      if(this.editedItem.tipoTarjeta === 'Permanente') {
        this.disablefechaAltaTarjeta = true
        this.disablefechaBajaTarjeta = true
        this.editedItem.fechaBajaTarjeta=null
      }
      else {

        this.disablefechaBajaTarjeta = false
        this.disablefechaAltaTarjeta = true
      }
    },


    formatDate(date){
      if(date != null) {
        this.d = new Date(date);
        this.month = '' + (this.d.getMonth() + 1);
        this.day = '' + this.d.getDate();
        this.year = this.d.getFullYear();

        if (this.month.length < 2) {
          this.month = '0' + this.month;
        }
        if (this.day.length < 2) {
          this.day = '0' + this.day;
        }
        return [this.year, this.month, this.day].join('-');
      }
      else{
        return null;
      }
    },




    saveItemConfirm(){
        this.saveGuestCards()
        this.close()
    },
    updateItemConfirm(){
      this.updateGuestCards()
      this.close()
    },
    saveTemporaryEmployeeCardsConfirm(){
      this.saveTemporaryEmployeeCards()
      this.close()
    },

    validate() {
      return this.$refs.form.validate()
    },

  },
  computed: {
    itemDialogTitleTarjetaInvitado() {
      return this.editedIndex === -1 ? this.$t('tNewGestCard') :  this.$t('ttEditGuestCard')
    },
    itemDialogTitleTarjetaTemporal(){
      return this.editedIndex === -1 ? this.$t('tNewTemporaryCard') :  this.$t('tEditEmployee')
    },

    pageTitle () {
      return this.$route.meta.title
    }
  },

  created(){
    this.getCards();
    this.getGuestCards();
  },
}

</script>

<style scoped>

</style>