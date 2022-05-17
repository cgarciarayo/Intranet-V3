<template>
  <div>
    <v-card elevation="0" color="background3" class="rounded-xl  card-consultas">
      <v-row class=" px-5">
        <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
      </v-row>
    </v-card>
      <v-card tile elevation="4">
        <v-card>
          <v-tabs v-model="tab" show-arrows>
          <v-tabs-slider></v-tabs-slider>
          <v-tab>{{ $t('lEmployees') }}</v-tab>
          <v-tab>{{ $t('lGuests') }}</v-tab>

          <!-- Carga de dialog para alta de usuario externo-->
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
                          <v-autocomplete v-model="editedItem.tipoTarjeta" :items="tipoTarjeta" :item-text="item => item.nombre"
                              item-value="tipoTarjeta" :label="$t('lCardType')" :placeholder="$t('lRequiredPlaceholder')"
                              :rules="[rules.val.required]" append-icon="mdi-graph-outline"
                              :disabled="disableTipoTarjeta" outlined class="text-field-class" @change="tipoTarjetaChangeAdd()">
                          </v-autocomplete>
                        </v-col>
                        <v-col cols="6">
                          <v-text-field class="text-field-class" outlined v-model="editedItem.descripcion"
                              :rules="[rules.val.required,rules.notEmptyText,rules.maxLength100]"
                              :label="$t('lDescription')" :placeholder="$t('lRequiredPlaceholder')"
                              :disabled="disableDescripcion" append-icon="mdi-account-outline">
                          </v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col cols="6" class="">
                          <v-text-field class="text-field-class" outlined v-model="editedItem.tarjeta"
                              :label="$t('lCard')" :rules="[rules.val.required,rules.maxLength50]"
                              :placeholder="$t('lRequiredPlaceholder')" :disabled="disableTarjeta"
                              append-icon="mdi-smart-card-outline">
                          </v-text-field>
                        </v-col>
                        <v-col cols="6">
                          <v-autocomplete v-model="editedItem.procedencia" :items="offices"
                              :item-text="item => item.nombre" item-value="idOficina" :label="$t('lOffice')"
                              :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                              append-icon="mdi-office-building-marker-outline" class="text-field-class" outlined
                          ></v-autocomplete>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col cols="6" class="">
                          <v-dialog v-model="modalInicio" ref="dialogFechaInicio"
                                    :disabled="disablefechaAltaTarjeta"
                                    :return-value.sync="editedItem.fechaAltaTarjeta" persistent width="290px">
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field v-model="editedItem.fechaAltaTarjeta"
                                            :rules="[rules.val.required]" :label="$t('lEmployeeJoiningDate')"
                                            :disabled="disablefechaAltaTarjeta" append-icon="event" readonly
                                            v-bind="attrs" v-on="on" class="text-field-class" outlined>
                              </v-text-field>
                            </template>
                            <v-date-picker v-model="editedItem.fechaAltaTarjeta" @input="$refs.dialogFechaInicio.save(editedItem.fechaAltaTarjeta)"
                                           :max="editedItem.fechaBajaTarjeta" locale="es-ES">
                            </v-date-picker>
                          </v-dialog>
                        </v-col>

                        <v-col cols="6" class="">
                          <v-dialog v-model="modalFin" ref="dialogFechaFin"
                                    :disabled="disablefechaBajaTarjeta"
                                    :return-value.sync="editedItem.fechaBajaTarjeta" persistent width="290px">
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field v-model="editedItem.fechaBajaTarjeta"
                                            :rules="!disablefechaBajaTarjeta ? [rules.val.required]:[]" :label="$t('lEmployeeLeavingDate')"
                                            :disabled="disablefechaBajaTarjeta" append-icon="event" readonly
                                            v-bind="attrs" v-on="on" class="text-field-class" outlined>
                              </v-text-field>
                            </template>
                            <v-date-picker v-model="editedItem.fechaBajaTarjeta" @input="$refs.dialogFechaFin.save(editedItem.fechaBajaTarjeta)"
                                           :min="editedItem.fechaAltaTarjeta" locale="es-ES">
                            </v-date-picker>
                          </v-dialog>
                        </v-col>
                      </v-row>

                    </v-container>
                  </v-card-text>

                  <v-card-actions class="justify-center">
                    <v-btn color="secondary" @click="close">{{ $t('bCancel') }}</v-btn>
                    <v-btn color="primary" @click="saveItemConfirm">{{ $t('bSave') }}</v-btn>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>

          <!-- Carga de dialog para editar tarjeta invitado-->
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
                        <v-autocomplete v-model="editedItem.tipoTarjeta"
                            :items="tipoTarjeta" :item-text="item => item.nombre"
                            item-value="tipoTarjeta" :label="$t('lCardType')"
                            :placeholder="$t('lRequiredPlaceholder')" :rules="[rules.val.required]"
                            append-icon="mdi-graph-outline" :disabled="disableTipoTarjeta"
                            @change="tipoTarjetaChangeEdit()" class="text-field-class" outlined>
                        </v-autocomplete>
                      </v-col>
                      <v-col cols="6">
                        <v-text-field v-model="editedItem.descripcion" :label="$t('lDescription')"
                                      :placeholder="$t('lRequiredPlaceholder')" :disabled="disableDescripcion"
                                      :rules="[rules.val.required,rules.notEmptyText,rules.maxLength100]"
                                      append-icon="mdi-account-outline" class="text-field-class" outlined>
                        </v-text-field>
                      </v-col>
                    </v-row>
                    <v-row>
                      <v-col cols="6">
                        <v-text-field v-model="editedItem.tarjeta" class="text-field-class" outlined
                            :label="$t('lCard')" :placeholder="$t('lRequiredPlaceholder')"
                            :disabled="disableTarjeta" append-icon="mdi-smart-card-outline">
                        </v-text-field>
                      </v-col>
                      <v-col cols="6">
                        <v-autocomplete class="text-field-class" outlined v-model="editedItem.procedencia"
                            :items="offices" :item-text="item => item.nombre" item-value="idOficina"
                            :label="$t('lOffice')" :placeholder="$t('lRequiredPlaceholder')"
                            :disabled="disableProcedencia" append-icon="mdi-office-building-marker-outline">
                        </v-autocomplete>
                      </v-col>
                    </v-row>
                    <v-row>
                      <v-col cols="6">
                        <v-dialog v-model="modalInicio" ref="dialogFechaInicio"
                                  :disabled="disablefechaAltaTarjeta"
                                  :return-value.sync="editedItem.fechaAltaTarjeta" persistent width="290px">
                          <template v-slot:activator="{ on, attrs }">
                            <v-text-field v-model="editedItem.fechaAltaTarjeta"
                                          :rules="[rules.val.required]" :label="$t('lEmployeeJoiningDate')"
                                          :disabled="disablefechaAltaTarjeta" append-icon="event" readonly
                                          v-bind="attrs" v-on="on" class="text-field-class" outlined>
                            </v-text-field>
                          </template>
                          <v-date-picker v-model="editedItem.fechaAltaTarjeta" @input="$refs.dialogFechaInicio.save(editedItem.fechaAltaTarjeta)"
                                         :max="editedItem.fechaBajaTarjeta" locale="es-ES">
                          </v-date-picker>
                        </v-dialog>
                      </v-col>

                      <v-col cols="6" class="">
                        <v-dialog v-model="modalFin" ref="dialogFechaFin"
                                  :disabled="disablefechaBajaTarjeta"
                                  :return-value.sync="editedItem.fechaBajaTarjeta" persistent width="290px">
                          <template v-slot:activator="{ on, attrs }">
                            <v-text-field v-model="editedItem.fechaBajaTarjeta"
                                          :rules="!disablefechaBajaTarjeta ? [rules.val.required]:[]" :label="$t('lEmployeeLeavingDate')"
                                          :disabled="disablefechaBajaTarjeta" append-icon="event" readonly
                                          v-bind="attrs" v-on="on" class="text-field-class" outlined>
                            </v-text-field>
                          </template>
                          <v-date-picker v-model="editedItem.fechaBajaTarjeta" @input="$refs.dialogFechaFin.save(editedItem.fechaBajaTarjeta)"
                                         :min="editedItem.fechaAltaTarjeta" locale="es-ES">
                          </v-date-picker>
                        </v-dialog>
                      </v-col>
                    </v-row>
                  </v-container>
                </v-card-text>
                <v-card-actions class="justify-center">
                  <v-btn color="secondary" @click="close">{{ $t('bCancel') }}</v-btn>
                  <v-btn color="primary" @click="updateItemConfirm">{{ $t('bSave') }}</v-btn>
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
                      <v-col cols="6" md="6">
                        <v-text-field class="text-field-class" outlined :value="selectedId"
                                      :label="$t('lEmployee')" :rules="[rules.val.minLength1]"
                            readonly append-icon="mdi-magnify" @click="openDialogEmpleados()">
                        </v-text-field>

                      </v-col>

                      <v-col cols="6">
                        <v-autocomplete class="text-field-class" outlined
                            v-model="editedItem.procedencia" :items="offices"
                            :item-text="item => item.nombre" @change='changeOffice'
                            item-value="idOficina" :label="$t('lOffice')"
                            :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                            append-icon="mdi-office-building-marker-outline">
                        </v-autocomplete>
                      </v-col>

                    </v-row>
                    <v-row>
                      <v-col cols="6">
                        <v-text-field class="text-field-class" outlined v-model="editedItem.tarjeta"
                            :label="$t('lCard')" :rules="[rules.val.required,rules.maxLength50]"
                            :placeholder="$t('lRequiredPlaceholder')" append-icon="mdi-smart-card-outline">
                        </v-text-field>
                      </v-col>
                      <v-col>
                        <v-tooltip top :disabled="!checksCPDAlmacenDisabled">
                          <template v-slot:activator="{ on }">
                            <div v-on="on" align="center">
                              <v-checkbox class="mt-0" v-model="editedItem.accesoCPD"
                                  :label="$t('lAccessCPD')" :disabled="editedItem.procedencia === 'Cuenca'"
                                  append-icon="mdi-server-security" style="width: fit-content">
                              </v-checkbox>
                            </div>
                          </template>
                          <span>{{ $t('tAccessCPDOnlyMadrid')}}</span>
                        </v-tooltip>
                      </v-col>
                      <v-col>
                        <v-tooltip top :disabled="!checksCPDAlmacenDisabled">
                          <template v-slot:activator="{ on }">
                            <div v-on="on" align="center">
                              <v-checkbox class="mt-0 pt-0" v-model="editedItem.accesoAlmacen"
                                  :label="$t('lAccessAlmacen')" :disabled="editedItem.procedencia === 'Cuenca'"
                                  append-icon="mdi-warehouse"  style="width: fit-content">
                              </v-checkbox>
                            </div>
                          </template>
                          <span>{{ $t('tAccessAlmacenOnlyMadrid')}}</span>
                        </v-tooltip>
                      </v-col>
                    </v-row>
                    <v-row>
                      <v-col class= "text-center pa-3 e red--text" >
                        {{ $('tMessageCard') }}
                      </v-col>
                    </v-row>
                  </v-container>
                </v-card-text>
                <v-card-actions class="justify-center">
                  <v-btn color="secondary" @click="close">{{ $t('bCancel') }}</v-btn>
                  <v-btn color="primary" @click="saveTemporaryEmployeeCardsConfirm(editedItem)">{{ $t('bSave') }}</v-btn>
                  <v-spacer></v-spacer>
                </v-card-actions>
              </v-card>
            </v-form>

            <!-- Dialog de seleccion de empleado-->
            <empleado-selector
                :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                :singleSelection="true"
                @cancel="dialogEmpleadoSelector = false"
                @save="saveEmpleadoSelector"
                class="elevation-2"
            >
            </empleado-selector>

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
            :items="Cards"
            :item-class="itemTextColor"
            :search="search"
            :loading="this.Cards.length === 0"
            :loading-text="$t('lLoading')"
            sort-by="id"
            :footer-props="footerProps"
        >


            <!-- Carga de dialog para edición de tarjeta de empleado -->
          <template v-slot:top>
            <v-dialog v-model="dialogEdit" persistent max-width="50%">
              <v-form ref="form">
                <v-card tile>
                  <v-card-title>
                    <span class="headline ml-2 mt-2">{{ itemDialogTitleTarjetaTemporal }}</span></v-card-title>
                  <v-card-text>
                      <v-container class="mx-3">

                        <v-row>
                          <v-col>
                            <v-text-field
                                v-model="editedItem.idCiaEmpleado"
                                :label="$t('lCode')"
                                append-icon="mdi-numeric"
                                :disabled="true"
                            ></v-text-field>
                          </v-col>

                          <v-col class="">
                            <v-text-field
                                v-model="editedItem.fechaAltaTarjeta"
                                :label="$t('lEmployeeJoiningDate')"
                                type="date"
                            >
                            </v-text-field>
                          </v-col>

                        </v-row>

                        <v-row>
                          <v-col>
                            <v-text-field
                                v-model="editedItem.descripcion"
                                :label="$t('lDescription')"
                                append-icon="mdi-account-outline"
                                :disabled = "true"
                            ></v-text-field>
                          </v-col>
                          <v-col>
                            <v-select
                                v-model="editedItem.procedencia"
                                :items="offices"
                                :item-text="item => item.nombre"
                                @change='changeOffice'
                                item-value="idOficina"
                                :label="$t('lOffice')"
                                append-icon="mdi-office-building-marker-outline"
                            ></v-select>
                          </v-col>
                        </v-row>

                        <v-row>
                          <v-col cols="4" >
                            <v-text-field
                                v-model="editedItem.tarjeta"
                                :label="$t('lCard')"
                                :rules="[rules.val.required,rules.maxLength50]"
                                append-icon="mdi-smart-card-outline"
                            ></v-text-field>
                          </v-col>
                          <v-col>
                            <v-tooltip top :disabled="!checksCPDAlmacenDisabled">
                              <template v-slot:activator="{ on }">
                                <div v-on="on"
                                     align="center">
                                  <v-checkbox
                                      v-model="editedItem.accesoCPD"
                                      :label="$t('lAccessCPD')"
                                      append-icon="mdi-server-security"
                                      :disabled="editedItem.procedencia === 'Cuenca'"
                                      style="width: fit-content"
                                  >
                                  </v-checkbox>
                                </div>
                              </template>
                              <span>{{ $t('tAccessCPDOnlyMadrid')}}</span>
                            </v-tooltip>
                          </v-col>
                          <v-col>
                            <v-tooltip top :disabled="!checksCPDAlmacenDisabled">
                              <template v-slot:activator="{ on }">
                                <div v-on="on"
                                     align="center">
                                  <v-checkbox
                                      v-model="editedItem.accesoAlmacen"
                                      :label="$t('lAccessAlmacen')"
                                      :disabled="editedItem.procedencia === 'Cuenca'"
                                      append-icon="mdi-warehouse"
                                      style="width: fit-content"
                                  >
                                  </v-checkbox>
                                </div>
                              </template>
                              <span>{{ $t('tAccessAlmacenOnlyMadrid')}}</span>
                            </v-tooltip>
                          </v-col>
                        </v-row>

                      </v-container>
                  </v-card-text>

                  <v-card-actions>
                    <v-spacer></v-spacer>
                    <v-btn color="secondary"
                           @click="dialogEdit = false;
                         $refs.form.reset(); "
                    >{{ $t('bCancel') }}</v-btn>
                    <v-btn color="primary" @click="actionSelection(editedItem)">{{ $t('bSave') }}</v-btn>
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
                <v-icon color="primary" v-bind="attrs"
                        v-on="on" @click="editItemEmpleado(item)"
                        :disabled="item.tipoTarjeta === 'Temporal'"
                  >mdi-pencil</v-icon>
              </template>
              <span>{{ $t('ttEditEmployeeCard') }}</span>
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
</template>

<script>
import empleadoSelector from "@/components/EmpleadoSelector";
import validations from '@/mixins/validations';
import {gestionTarjetasService} from "@/services/fichaje/gestionTarjetas.service";
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
const originView = 'empleados';


export default {
  name: "GestionTarjetas.vue",

  components: {
    empleadoSelector
  },

  data(){
    return{
      employeeCards: {
        accesoAlmacen: false,
        accesoCPD: false,
        descripcion: null,
        fechaAlta: null,
        fechaAltaTarjeta: null,
        fechaBajaTarjeta: null,
        fechaModi: null,
        idCiaEmpleado: -1,
        idCiaUsuarioAlta: -1,
        idCiaUsuarioModi: -1,
        idTarjeta: -1,
        idUsuario: -1,
        procedencia: null,
        tarjeta: null,
        tarjetaControlAcceso: null,
        tipoTarjeta: null,
      },
      raspberryCards: [],
      filterActive: true,
      GuestCards: [],
      Cards: [],
      // Ids of selected employees
      selectedId: [],
      employees: [],
      employee: [],
      selectedEmpleados: [],
      disable:true,
      disableTipoTarjeta:false,
      disableTarjeta:false,
      disableDescripcion:false,
      disableProcedencia:false,
      disablefechaAltaTarjeta:true,
      disablefechaBajaTarjeta:true,
      disableCheckbox:false,
      tab: null,
      search: '',

      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,
      dialogEdit: false,
      futureHolidaysDaysTitle: '',
      holidaysDaysTitle: '',
      pastHolidaysDaysTitle: '',
      decryptedActualBankAccountSliced: '',
      isEditEmployee: true,
      idCiaEditable: true,
      managers: [],
      positions: [],
      headersEmployees: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'start', width: '10%' },
        { text: this.$t('lProcedence'), value: 'procedencia', align: 'start', sortable: true, filterable: true, width: '15%' },
        { text: this.$t('lCardAccessControl'), value: 'tarjetaControlAcceso', align: 'start', sortable: true, filterable: true, width: '20%' },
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
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
      dialogAltaTarjetaInvitado: false,
      dialogAltaTarjetaTemporal: false,
      dialogEditTarjetaInvitado: false,
      editedIndex: -1,
      editedItem: {},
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
      // Rules of validation
      rules: {
        val: validations,

        maxLength100: value => {
          return (!value || (value) && (value.trim().length <= 100)) || this.$t('lMaxLengthDefault')
        },

        maxLength50: value => {
          return (!value || (value) && (value.trim().length <= 50)) || this.$t('lMaxLengthDefault')
        },
      },
      checksCPDAlmacenDisabled: true,
    }
  },

 methods: {

   getEmployees (active) {
     empleadosService.getAllEmployees(active, originView)
         .then((response) => {
           this.employees = response.data
         })

   },

   getAllEmployeeCards () {
     gestionTarjetasService.retrieveEmployeeCards()
         .then((response) => {
           this.employeeCards = response.data

         })
         .catch((error) => {
           gestionarErrores(error, 'error', this.$t('tErrorAlert'),
               this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
         });

     gestionTarjetasService.retrieveRaspberryCards()
         .then((response) => {
           this.raspberryCards = response.data

           for(let row of this.employeeCards) {
             this.Cards.push({
               ...row,
               ...(this.raspberryCards.find((itmInner) => itmInner.idUsuario === row.idCiaEmpleado))}
             );
           }
         })
         .catch((error) => {
           gestionarErrores(error, 'error', this.$t('tErrorAlert'),
               this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
         });

   },

   saveEmpleadoSelector(empleados){
     this.selectedId = []

     if (typeof empleados.idCiaEmpleado !== "undefined") {

       empleadosService.getEmployeesByIdCia(empleados.idCiaEmpleado)
           .then((response) => {
             this.employee = response.data
             if (this.employee.tarjeta != null) {
               this.editedItem.descripcion = "Cesion Temporal. La tiene el empleado: " + this.employee.nombre + ' ' + this.employee.primerApellido + ' '
                   + this.employee.segundoApellido + " (" + this.employee.tarjeta + ")"
             } else {
               this.editedItem.descripcion = "Cesion Temporal. La tiene el empleado: " + this.employee.nombre + ' ' + this.employee.primerApellido + ' '
                   + this.employee.segundoApellido
             }

           })
       this.selectedId.push(empleados.idCiaEmpleado + ' - ' + empleados.nombre + ' ' + empleados.primerApellido + ' ' + empleados.segundoApellido)
       this.editedItem.idCiaEmpleado = empleados.idCiaEmpleado

     }

     this.dialogEmpleadoSelector = false
   },

   changeOffice(){
     if (this.editedItem.procedencia === 'Cuenca'){
       this.editedItem.accesoAlmacen = false
       this.editedItem.accesoCPD = false
     }
   },

   openDialogEmpleados(employees){
     this.selectedId = []
     this.dialogEmpleadoSelector = true
     this.empleadosFichajesMap = null
   },

    addItemTarjetaInvitado (item) {
      this.editedIndex = this.GuestCards.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogAltaTarjetaInvitado = true


    },
    addItemTarjetaTemporal (item) {
      this.selectedId = []
      this.editedIndex = this.Cards.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogAltaTarjetaTemporal = true
      this.checksCPDAlmacenDisabled = !(this.editedItem.idOficina === 1 || this.editedItem.idOficina === 0);
    },

    editItemTarjetaInvitado (item) {
      this.editedIndex = this.GuestCards.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.dialogEditTarjetaInvitado = true
      this.disableTarjeta=true
      this.disableProcedencia=true
      this.disablefechaBajaTarjeta = this.editedItem.fechaBajaTarjeta == null;
      this.disablefechaAltaTarjeta=true;
      this.editedItem.fechaAltaTarjeta=this.formatDate(this.editedItem.fechaAltaTarjeta);
      this.editedItem.fechaBajaTarjeta=this.formatDate(this.editedItem.fechaBajaTarjeta);
    },

   editItemEmpleado (item) {
     this.editedIndex = this.Cards.indexOf(item)
     this.editedItem = Object.assign({}, item)
     this.dialogEdit = true
     this.editedItem.fechaAltaTarjeta = this.formatDate(this.editedItem.fechaAltaTarjeta);
     this.checksCPDAlmacenDisabled = !(this.editedItem.idOficina === 1 || this.editedItem.idOficina === 0);

   },

   actionSelection () {
     if (this.validate()) {
       this.updateCard()
       this.close()
     }
   },


   updateCard () {

     gestionTarjetasService.updateEmployeeCard(this.editedItem)
         .then(() => {
           this.$refs.form.reset()
           this.dialogEdit = false
           gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
           this.updateView()
         })
         .catch((error) => {
           gestionarErrores(error,'error',this.$t('tErrorAlert'),
               this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
         })
   },

   updateView(){
     this.Cards = []
     this.getAllEmployeeCards()
   },

    close() {
      this.dialogAltaTarjetaTemporal = false
      this.dialogEditTarjetaInvitado = false
      this.dialogAltaTarjetaInvitado = false
      this.disablefechaAltaTarjeta=false
      this.disablefechaBajaTarjeta= false
      this.editedItem = Object.assign({}, this.defaultCard)
      this.editedIndex = -1
      this.clearValidations()

    },

    closeDelete () {
      this.editedItem = Object.assign({}, this.defaultCard)
      this.editedIndex = -1
    },

    itemTextColor: function (item) {

     if (item.tarjetaControlAcceso !== item.tarjeta) {
       return "textColor";
     }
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

    updateGuestCards(){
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

    saveTemporaryEmployeeCards(editedItem) {

      if (editedItem.accesoCPD == null){
        editedItem.accesoCPD = false
      }
      if (editedItem.accesoAlmacen == null){
        editedItem.accesoAlmacen = false
      }
      gestionTarjetasService.createTemporaryEmployeeCards(editedItem)
          .then(() => {
            this.updateView()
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
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeleteItem'),this.$t('lDeleteItem'),
          this.$t('bCancel').toUpperCase(),this.$t('bDelete').toUpperCase()).then((result) => {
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
      this.editedIndex = this.Cards.indexOf(item)
      this.editedItem = Object.assign({}, item)
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeleteItem'),this.$t('lDeleteItem'),
          this.$t('bCancel').toUpperCase(),this.$t('bDelete').toUpperCase()).then((result) => {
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
            this.updateView()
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
        this.disableDescripcion = false
        this.editedItem.fechaBajaTarjeta=null
      }
      else {
        this.disableDescripcion = false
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
      if (this.validate()) {
        this.saveGuestCards()
        this.close()
      }
    },

    updateItemConfirm(){
      if (this.validate()) {
        this.updateGuestCards()
        this.close()
      }
    },

    saveTemporaryEmployeeCardsConfirm(editedItem){
      if (this.validate()) {
        this.saveTemporaryEmployeeCards(editedItem)
        this.close()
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
    this.getAllEmployeeCards()
    this.getGuestCards()
    this.getEmployees(this.filterActive)

  }


}

</script>


<style>

.textColor {
  color: red;
}
</style>