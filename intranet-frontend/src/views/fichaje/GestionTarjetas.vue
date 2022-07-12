<template>
  <div>
    <componente-cabecera  :page-title="this.pageTitle"
                          :search="search"
                          :add-tarj-emp-function="addTarjetaEmpleado"
                          :add-tarj-inv-function="addTarjetaInvitado"
                          :filter-search-function="filterSearchFunction"
                          :flag-search="true">
    </componente-cabecera>

    <!-- Carga de dialog para alta de usuario externo-->
    <v-dialog v-model="dialogAltaTarjetaInvitado" persistent max-width="40%">
      <v-form ref="formAltaInvitado">
        <v-card tile>
          <v-card-title>
            <span class="headline ml-2 mt-2">{{ itemDialogTitleTarjetaInvitado }}</span>
          </v-card-title>
          <v-card-text>
            <v-container>
              <v-row>
                <v-col cols="6">
                  <v-autocomplete v-model="newTarInv.tipoTarjeta" :items="tipoTarjeta" :item-text="item => item.nombre"
                                  item-value="tipoTarjeta" :label="$t('lCardType')" :placeholder="$t('lRequiredPlaceholder')"
                                  :rules="[rules.val.required]" append-icon="mdi-graph-outline"
                                  :disabled="disableTipoTarjeta" outlined class="text-field-class" @change="tipoTarjetaChangeAdd()">
                  </v-autocomplete>
                </v-col>
                <v-col cols="6">
                  <v-text-field class="text-field-class" outlined v-model="newTarInv.descripcion"
                                :rules="[rules.val.required,rules.notEmptyText,rules.maxLength100]"
                                :label="$t('lDescription')" :placeholder="$t('lRequiredPlaceholder')"
                                :disabled="disableDescripcion" append-icon="mdi-account-outline">
                  </v-text-field>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="6" class="">
                  <v-text-field class="text-field-class" outlined v-model="newTarInv.tarjeta"
                                :label="$t('lCard')" :rules="[rules.val.required,rules.maxLength50]"
                                :placeholder="$t('lRequiredPlaceholder')" :disabled="disableTarjeta"
                                append-icon="mdi-smart-card-outline">
                  </v-text-field>
                </v-col>
                <v-col cols="6">
                  <v-autocomplete v-model="newTarInv.procedencia" :items="offices"
                                  :item-text="item => item.nombre" item-value="idOficina" :label="$t('lOffice')"
                                  :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                                  append-icon="mdi-office-building-marker-outline" class="text-field-class" outlined
                  ></v-autocomplete>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="6" class="">
                  <v-menu
                      v-model="modalInicioAltaInvitado"
                      :close-on-content-click="false"
                      :nudge-right="40"
                      :disabled="disablefechaAltaTarjeta"
                      transition="scale-transition"
                      offset-y
                      min-width="auto"
                  >
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field
                          class="text-field-class"
                          outlined
                          :value="setSeparatorToDatePickerDays(newTarInv.fechaAltaTarjeta)"
                          :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                          :disabled="disablefechaAltaTarjeta"
                          append-icon="event"
                          @click:append="on.click"
                          :label="$t('lEmployeeJoiningDate')"
                          readonly
                          v-bind="attrs"
                          v-on="on"
                      ></v-text-field>
                    </template>
                    <v-date-picker
                        @input="modalInicioAltaInvitado = false"
                        v-model="newTarInv.fechaAltaTarjeta"
                        :max="newTarInv.fechaBajaTarjeta"
                        width="300"
                        locale="es-ES"
                        :first-day-of-week="1"
                    >
                    </v-date-picker>
                  </v-menu>
                </v-col>

                <v-col cols="6" class="">
                  <v-menu
                      v-model="modalFinAltaInvitado"
                      :close-on-content-click="false"
                      :nudge-right="40"
                      :disabled="disablefechaBajaTarjeta"
                      transition="scale-transition"
                      offset-y
                      min-width="auto"
                  >
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field
                          class="text-field-class"
                          outlined
                          :value="setSeparatorToDatePickerDays(newTarInv.fechaBajaTarjeta)"
                          :rules="!disablefechaBajaTarjeta ? [rules.val.required]:[]"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :disabled="disablefechaBajaTarjeta"
                          append-icon="event"
                          @click:append="on.click"
                          :label="$t('lEmployeeLeavingDate')"
                          readonly
                          v-bind="attrs"
                          v-on="on"
                      ></v-text-field>
                    </template>
                    <v-date-picker
                        @input="modalFinAltaInvitado = false"
                        v-model="newTarInv.fechaBajaTarjeta"
                        :min="newTarInv.fechaAltaTarjeta"
                        width="300"
                        locale="es-ES"
                        :first-day-of-week="1"
                    >
                    </v-date-picker>
                  </v-menu>
                </v-col>
              </v-row>
            </v-container>
          </v-card-text>
          <v-card-actions>
            <v-row class="ml-3 mx-2 mb-3 justify-left">
              <v-col cols="auto">
                <v-btn color="secondary" @click="closeTarjetaInvitado">{{ $t('bCancel') }}</v-btn>
              </v-col>
              <v-col cols="auto">
                <v-btn color="primary" @click="saveTarjetaInvitado">{{ $t('bSave') }}</v-btn>
              </v-col>
            </v-row>
          </v-card-actions>
        </v-card>
      </v-form>
    </v-dialog>

    <!-- Carga de dialog para editar tarjeta invitado-->
    <v-dialog v-model="dialogEditTarjetaInvitado" persistent max-width="40%">
      <v-form ref="formEditarInvitado">
        <v-card tile>
          <v-card-title>
            <span class="headline ml-2 mt-2">{{ itemDialogTitleTarjetaInvitado }}</span>
          </v-card-title>
          <v-card-text>
            <v-container>
              <v-row>
                <v-col cols="6">
                  <v-autocomplete v-model="editedTarInv.tipoTarjeta"
                                  :items="tipoTarjeta" :item-text="item => item.nombre"
                                  item-value="tipoTarjeta" :label="$t('lCardType')"
                                  :placeholder="$t('lRequiredPlaceholder')" :rules="[rules.val.required]"
                                  append-icon="mdi-graph-outline" :disabled="disableTipoTarjeta"
                                  @change="tipoTarjetaChangeEdit()" class="text-field-class" outlined>
                  </v-autocomplete>
                </v-col>
                <v-col cols="6">
                  <v-text-field v-model="editedTarInv.descripcion" :label="$t('lDescription')"
                                :placeholder="$t('lRequiredPlaceholder')" :disabled="disableDescripcion"
                                :rules="[rules.val.required,rules.notEmptyText,rules.maxLength100]"
                                append-icon="mdi-account-outline" class="text-field-class" outlined>
                  </v-text-field>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="6">
                  <v-text-field v-model="editedTarInv.tarjeta" class="text-field-class" outlined
                                :label="$t('lCard')" :placeholder="$t('lRequiredPlaceholder')"
                                :disabled="disableTarjeta" append-icon="mdi-smart-card-outline">
                  </v-text-field>
                </v-col>
                <v-col cols="6">
                  <v-autocomplete class="text-field-class" outlined v-model="editedTarInv.procedencia"
                                  :items="offices" :item-text="item => item.nombre" item-value="idOficina"
                                  :label="$t('lOffice')" :placeholder="$t('lRequiredPlaceholder')"
                                  :disabled="disableProcedencia" append-icon="mdi-office-building-marker-outline">
                  </v-autocomplete>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="6">
                  <v-menu
                      v-model="modalInicioEditInvitado"
                      :close-on-content-click="false"
                      :nudge-right="40"
                      :disabled="disablefechaAltaTarjeta"
                      transition="scale-transition"
                      offset-y
                      min-width="auto"
                  >
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field
                          class="text-field-class"
                          outlined
                          :value="setSeparatorToDatePickerDays(editedTarInv.fechaAltaTarjeta)"
                          :rules="[rules.val.required]"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :disabled="disablefechaAltaTarjeta"
                          append-icon="event"
                          @click:append="on.click"
                          :label="$t('lEmployeeJoiningDate')"
                          readonly
                          v-bind="attrs"
                          v-on="on"
                      ></v-text-field>
                    </template>
                    <v-date-picker
                        @input="modalInicioEditInvitado = false"
                        v-model="editedTarInv.fechaAltaTarjeta"
                        :max="editedTarInv.fechaBajaTarjeta"
                        width="300"
                        locale="es-ES"
                        :first-day-of-week="1"
                    >
                    </v-date-picker>
                  </v-menu>
                </v-col>

                <v-col cols="6" class="">
                  <v-menu
                      v-model="modalFinEditInvitado"
                      :close-on-content-click="false"
                      :nudge-right="40"
                      :disabled="disablefechaBajaTarjeta"
                      transition="scale-transition"
                      offset-y
                      min-width="auto"
                  >
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field
                          class="text-field-class"
                          outlined
                          :value="setSeparatorToDatePickerDays(editedTarInv.fechaBajaTarjeta)"
                          :rules="!disablefechaBajaTarjeta ? [rules.val.required]:[]"
                          :label="$t('lEmployeeLeavingDate')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :disabled="disablefechaBajaTarjeta"
                          append-icon="event"
                          @click:append="on.click"
                          readonly
                          v-bind="attrs"
                          v-on="on"
                      ></v-text-field>
                    </template>
                    <v-date-picker
                        @input="modalFinEditInvitado = false"
                        v-model="editedTarInv.fechaBajaTarjeta"
                        :min="editedTarInv.fechaAltaTarjeta"
                        width="300"
                        locale="es-ES"
                        :first-day-of-week="1"
                    >
                    </v-date-picker>
                  </v-menu>
                </v-col>
              </v-row>
            </v-container>
          </v-card-text>
          <v-card-actions>
            <v-row class="ml-3 mr-2 mb-3 justify-left">
              <v-col cols="auto">
                <v-btn color="secondary" @click="closeUpdateTarjetaInvitado">{{ $t('bCancel') }}</v-btn>
              </v-col>
              <v-col cols="auto">
                <v-btn color="primary" @click="updateTarjetaInvitado">{{ $t('bSave') }}</v-btn>
              </v-col>
            </v-row>
          </v-card-actions>
        </v-card>
      </v-form>
    </v-dialog>

    <!-- Carga de dialog para alta de tarjeta temporal para empleados-->
    <v-dialog v-model="dialogAltaTarjetaEmpleado" persistent max-width="50%">
      <v-form ref="formAltaEmpleado">
        <v-card>
          <v-card-title>
            <span class="headline ml-2 mt-2">{{ itemDialogTitleTarjetaTemporal }}</span>
          </v-card-title>
          <v-card-text>
            <v-container>
              <v-row>
                <v-col cols="6" md="6">
                  <v-text-field class="text-field-class" outlined :value="selectedId[0]"
                                :label="$t('lEmployee')" :rules="[rules.val.required]"
                                readonly append-icon="mdi-magnify" @click="openDialogEmpleados()"
                                :placeholder="$t('lRequiredPlaceholder')">
                  </v-text-field>
                </v-col>
                <v-col cols="6">
                  <v-autocomplete class="text-field-class" outlined
                                  v-model="newTarEmp.procedencia" :items="offices"
                                  :item-text="item => item.nombre" @change='changeOffice'
                                  item-value="idOficina" :label="$t('lOffice')"
                                  :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                                  append-icon="mdi-office-building-marker-outline">
                  </v-autocomplete>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="12">
                  <v-text-field class="text-field-class" outlined v-model="newTarEmp.tarjeta"
                                :label="$t('lCard')" :rules="[rules.val.required,rules.maxLength50]"
                                :placeholder="$t('lRequiredPlaceholder')" append-icon="mdi-smart-card-outline">
                  </v-text-field>
                </v-col>
              </v-row>
              <v-row>
                <v-tooltip content-class="custom-tooltip" top :disabled="!checksCPDAlmacenDisabled">
                  <template v-slot:activator="{ on }">
                    <div v-on="on">
                      <v-checkbox class="mt-0 ml-3" v-model="newTarEmp.accesoCPD"
                                  :label="$t('lAccessCPD')" :disabled="newTarEmp.procedencia === 'Cuenca'"
                                  append-icon="mdi-server-security" style="width: fit-content">
                      </v-checkbox>
                    </div>
                  </template>
                  <span>{{ $t('tAccessCPDOnlyMadrid')}}</span>
                </v-tooltip>
                <v-tooltip content-class="custom-tooltip" top :disabled="!checksCPDAlmacenDisabled">
                  <template v-slot:activator="{ on }">
                    <div v-on="on">
                      <v-checkbox class="mt-0 ml-5" v-model="newTarEmp.accesoAlmacen"
                                  :label="$t('lAccessAlmacen')" :disabled="newTarEmp.procedencia === 'Cuenca'"
                                  append-icon="mdi-warehouse"  style="width: fit-content">
                      </v-checkbox>
                    </div>
                  </template>
                  <span>{{ $t('tAccessAlmacenOnlyMadrid')}}</span>
                </v-tooltip>
              </v-row>
              <v-row>
                <v-col class= "text-center pa-3 e red--text" >
                  {{ $t('tMessageCard') }}
                </v-col>
              </v-row>
            </v-container>
          </v-card-text>
          <v-card-actions>
            <v-row class="ml-3 mr-2 mb-3 justify-left">
              <v-col cols="auto">
                <v-btn color="secondary" @click="closeTarjetaEmpleado">{{ $t('bCancel') }}</v-btn>
              </v-col>
              <v-col cols="auto">
                <v-btn color="primary" @click="saveTarjetaEmpleado(newTarEmp)">{{ $t('bSave') }}</v-btn>
              </v-col>
            </v-row>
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

    <!-- Carga de dialog para edición de tarjeta de empleado -->
    <v-dialog v-model="dialogEditTarjetaEmpleado" persistent max-width="50%">
      <v-form ref="formEditarEmpleado">
        <v-card tile>
          <v-card-title>
            <span class="headline ml-2 mt-2">{{ itemDialogTitleTarjetaTemporal }}</span></v-card-title>
          <v-card-text>
            <v-container class="mx-3">
              <v-row>
                <v-col>
                  <v-text-field
                      v-model="editedTarEmp.idCiaEmpleado"
                      outlined
                      class="text-field-class"
                      :label="$t('lCode')"
                      append-icon="mdi-numeric"
                      :disabled="true"
                  ></v-text-field>
                </v-col>
                <v-col >
                  <v-menu
                      v-model="modalInicioEditEmpleado"
                      :close-on-content-click="false"
                      :nudge-right="40"
                      :disabled="disablefechaBajaTarjeta"
                      transition="scale-transition"
                      offset-y
                      min-width="auto"
                  >
                    <template v-slot:activator="{ on, attrs }">
                      <v-text-field
                          class="text-field-class"
                          outlined
                          :value="setSeparatorToDatePickerDays(editedTarEmp.fechaAltaTarjeta)"
                          :rules="[rules.val.required]"
                          :label="$t('lEmployeeJoiningDate')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :disabled="disablefechaAltaTarjeta"
                          append-icon="event"
                          @click:append="on.click"
                          readonly
                          v-bind="attrs"
                          v-on="on"
                      ></v-text-field>
                    </template>
                    <v-date-picker
                        @input="modalInicioEditEmpleado = false"
                        v-model="editedTarEmp.fechaAltaTarjeta"
                        :max="editedTarEmp.fechaBajaTarjeta"
                        width="300"
                        locale="es-ES"
                        :first-day-of-week="1"
                    >
                    </v-date-picker>
                  </v-menu>
                </v-col>
              </v-row>
              <v-row>
                <v-col>
                  <v-text-field
                      v-model="editedTarEmp.descripcion"
                      outlined
                      class="text-field-class"
                      :label="$t('lDescription')"
                      append-icon="mdi-account-outline"
                      :disabled = "true"
                  ></v-text-field>
                </v-col>
                <v-col>
                  <v-autocomplete class="text-field-class" outlined
                                  v-model="editedTarEmp.procedencia" :items="offices"
                                  :item-text="item => item.nombre" @change='changeOffice'
                                  item-value="idOficina" :label="$t('lOffice')"
                                  :rules="[rules.val.required]" :placeholder="$t('lRequiredPlaceholder')"
                                  append-icon="mdi-office-building-marker-outline">
                  </v-autocomplete>
                </v-col>
              </v-row>
              <v-row>
                <v-col cols="12" >
                  <v-text-field
                      v-model="editedTarEmp.tarjeta"
                      outlined
                      class="text-field-class"
                      :label="$t('lCard')"
                      :rules="[rules.val.required,rules.maxLength50]"
                      append-icon="mdi-smart-card-outline"
                  ></v-text-field>
                </v-col>
              </v-row>
              <v-row>
                <v-tooltip content-class="custom-tooltip" top :disabled="!checksCPDAlmacenDisabled">
                  <template v-slot:activator="{ on }">
                    <div v-on="on">
                      <v-checkbox
                          v-model="editedTarEmp.accesoCPD"
                          class="mt-0 ml-3"
                          :label="$t('lAccessCPD')"
                          append-icon="mdi-server-security"
                          :disabled="editedTarEmp.procedencia === 'Cuenca'"
                          style="width: fit-content"
                      >
                      </v-checkbox>
                    </div>
                  </template>
                  <span>{{ $t('tAccessCPDOnlyMadrid')}}</span>
                </v-tooltip>
                <v-tooltip content-class="custom-tooltip" top :disabled="!checksCPDAlmacenDisabled">
                  <template v-slot:activator="{ on }">
                    <div v-on="on">
                      <v-checkbox class="mt-0 ml-5" v-model="editedTarEmp.accesoAlmacen"
                                  :label="$t('lAccessAlmacen')" :disabled="editedTarEmp.procedencia === 'Cuenca'"
                                  append-icon="mdi-warehouse" style="width: fit-content">
                      </v-checkbox>
                    </div>
                  </template>
                  <span>{{ $t('tAccessAlmacenOnlyMadrid')}}</span>
                </v-tooltip>
              </v-row>
            </v-container>
          </v-card-text>
          <v-card-actions>
            <v-row class="ml-3 mr-2 mb-3 justify-left">
              <v-col cols="auto">
                <v-btn color="secondary" @click="closeUpdateTarjetaEmpleado">{{ $t('bCancel') }}</v-btn>
              </v-col>
              <v-col cols="auto">
                <v-btn color="primary" @click="updateTarjetaEmpleado(editedTarEmp)">{{ $t('bSave') }}</v-btn>
              </v-col>
            </v-row>
          </v-card-actions>
        </v-card>
      </v-form>
    </v-dialog>

    <v-card elevation="0" color="background3" class="rounded-xl mt-5 mx-3">
      <v-tabs v-model="tab" show-arrows>
        <v-tabs-slider></v-tabs-slider>
        <v-tab>{{ $t('lEmployees') }}</v-tab>
        <v-tab>{{ $t('lGuests') }}</v-tab>
      </v-tabs>
      <v-tabs-items v-model="tab" >
        <v-tab-item>
          <componente-tabla :elements="filteredCards" :headers="headersEmployees" :call-edit="editItemEmpleado"
                            :call-delete="deleteEmployeeCardItem"
                            :item-class="itemTextColor"></componente-tabla>
        </v-tab-item>
        <v-tab-item>
          <componente-tabla :elements="filteredGuestCards" :headers="headersGuestCards" :call-edit="editItemTarjetaInvitado"
                            :call-delete="deleteExternalUserCardItem"></componente-tabla>
        </v-tab-item>
      </v-tabs-items>
    </v-card>
  </div>
</template>

<script>
import componenteTabla from "@/components/ComponenteTabla"
import empleadoSelector from "@/components/EmpleadoSelector";
import validations from '@/mixins/validations';
import {gestionTarjetasService} from "@/services/fichaje/gestionTarjetas.service";
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import dateFormatting from "@/mixins/dateFormatting";
import ComponenteCabecera from "@/components/ComponenteCabecera";

const originView = 'empleados';

export default {
  name: "GestionTarjetas",

  mixins:[dateFormatting],
  components: {
    empleadoSelector,
    componenteTabla,
    ComponenteCabecera,
  },

  data(){
    return{
      modalInicioAltaInvitado: false,
      modalFinAltaInvitado: false,
      modalInicioEditInvitado: false,
      modalFinEditInvitado: false,
      modalInicioEditEmpleado: false,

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
      GuestCards: [],
      Cards: [],
      // Ids of selected employees
      selectedId: [],
      employee: [],
      disableTipoTarjeta:false,
      disableTarjeta:false,
      disableDescripcion:false,
      disableProcedencia:false,
      disablefechaAltaTarjeta:true,
      disablefechaBajaTarjeta:true,
      tab: null,
      search: '',

      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,
      headersEmployees: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', align: 'left', width: 100 },
        { text: this.$t('lProcedence'), value: 'procedencia', align: 'left', sortable: true, filterable: true, width: 100 },
        { text: this.$t('lCardAccessControl'), value: 'tarjetaControlAcceso', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100 },
        { text: this.$t('lIntranetCard'), value: 'tarjeta', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100 },
        { text: this.$t('lName'), value: 'descripcion', cellClass: 'text-truncate truncate-config', align: 'left', sortable: false, filterable: true, width: 100 },
        { text: this.$t('lCardType'), value: 'tipoTarjeta', align: 'left', sortable: false, filterable: false, width: 100 },
        {  value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' }
      ],

      headersGuestCards: [
        { text: this.$t('lCode'), value: 'idUsuario', align: 'left', width: 100 },
        { text: this.$t('lProcedence'), value: 'procedencia', align: 'left', sortable: true, filterable: true, width: 100 },
        { text: this.$t('lCardAccessControl'), value: 'tarjeta', cellClass: 'text-truncate truncate-config', align: 'left', sortable: true, filterable: true, width: 100 },
        { text: this.$t('lDescription'), value: 'descripcion', cellClass: 'text-truncate truncate-config', align: 'left', sortable: false, filterable: true, width: 100 },
        { text: this.$t('lCardType'), value: 'tipoTarjeta', align: 'left', sortable: false, filterable: false, width: 100 },
        { text: this.$t(''), value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%' }
      ],

      dialogAltaTarjetaInvitado: false,
      dialogEditTarjetaInvitado: false,
      dialogAltaTarjetaEmpleado: false,
      dialogEditTarjetaEmpleado: false,

      editedIndex: -1,
      newTarInv: {},
      editedTarInv: {},
      newTarEmp: {},
      editedTarEmp: {},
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
    filterSearchFunction(search) {
      this.search = search
    },

    // FUNCIONES OBTENCION TARJETAS //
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

    // FUNCIONES SELECTOR EMPLEADOS //
    openDialogEmpleados(){
      this.selectedId = []
      this.dialogEmpleadoSelector = true
    },

    saveEmpleadoSelector(empleados){
      this.selectedId = []
      if (typeof empleados[0].idCiaEmpleado !== "undefined") {
        empleadosService.getEmployeesByIdCia(empleados[0].idCiaEmpleado)
            .then((response) => {
              this.employee = response.data
              if (this.employee.tarjeta != null) {
                this.newTarEmp.descripcion = "Cesion Temporal. La tiene el empleado: " + this.employee.nombre + ' ' + this.employee.primerApellido + ' '
                    + this.employee.segundoApellido + " (" + this.employee.tarjeta + ")"
              } else {
                this.newTarEmp.descripcion = "Cesion Temporal. La tiene el empleado: " + this.employee.nombre + ' ' + this.employee.primerApellido + ' '
                    + this.employee.segundoApellido
              }
            })
        this.selectedId.push(empleados[0].idCiaEmpleado + ' - ' + empleados[0].nombre + ' ' + empleados[0].primerApellido + ' ' + empleados[0].segundoApellido)
        this.newTarEmp.idCiaEmpleado = empleados[0].idCiaEmpleado
      }
      this.dialogEmpleadoSelector = false
    },

    // FUNCIONES NUEVA TARJETA INVITADO //
    addTarjetaInvitado (item) {
      this.editedIndex = this.GuestCards.indexOf(item)
      this.newTarInv = Object.assign({}, item)
      this.dialogAltaTarjetaInvitado = true
    },

    saveTarjetaInvitado(){
      if (this.$refs.formAltaInvitado.validate()) {
        this.saveGuestCards()
        this.closeTarjetaInvitado()
      }
    },

    closeTarjetaInvitado(){
      this.dialogAltaTarjetaInvitado = false
      this.disablefechaAltaTarjeta=true
      this.disablefechaBajaTarjeta= true
      this.newTarInv = Object.assign({}, {})
      this.editedIndex = -1
      this.$refs.formAltaInvitado.reset()
    },

    saveGuestCards() {
      gestionTarjetasService.createGuestCards(this.newTarInv)
          .then(() => {
            this.getGuestCards()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },


    // FUNCIONES EDITAR TARJETA INVITADO //
    editItemTarjetaInvitado (item) {
      this.editedIndex = this.GuestCards.indexOf(item)
      this.editedTarInv = Object.assign({}, item)
      this.dialogEditTarjetaInvitado = true
      this.disableTarjeta=true
      this.disableProcedencia=true
      this.disablefechaBajaTarjeta = this.editedTarInv.fechaBajaTarjeta == null;
      this.disablefechaAltaTarjeta=true;
      this.editedTarInv.fechaAltaTarjeta=this.formatDate(this.editedTarInv.fechaAltaTarjeta);
      this.editedTarInv.fechaBajaTarjeta=this.formatDate(this.editedTarInv.fechaBajaTarjeta);
    },

    updateTarjetaInvitado(){
      if (this.$refs.formEditarInvitado.validate()) {
        this.updateGuestCards()
        this.closeUpdateTarjetaInvitado()
      }
    },

    closeUpdateTarjetaInvitado(){
      this.dialogEditTarjetaInvitado = false
      this.disablefechaAltaTarjeta=true
      this.disablefechaBajaTarjeta= true
      this.editedTarInv = Object.assign({}, {})
      this.editedIndex = -1
      this.$refs.formEditarInvitado.reset()
    },

    updateGuestCards(){
      gestionTarjetasService.updateGuestCard(this.editedTarInv)
          .then(() => {
            this.getGuestCards()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },


    // FUNCIONES NUEVA TARJETA EMPLEADO //
    addTarjetaEmpleado (item) {
      this.selectedId = []
      this.dialogAltaTarjetaEmpleado = true
      this.checksCPDAlmacenDisabled = !(this.newTarEmp.idOficina === 1 || this.newTarEmp.idOficina === 0);
    },

    saveTarjetaEmpleado(editedItem){
      if (this.$refs.formAltaEmpleado.validate()) {
        this.saveTemporaryEmployeeCards(editedItem)
        this.closeTarjetaEmpleado()
      }
    },

    closeTarjetaEmpleado(){
      this.dialogAltaTarjetaEmpleado = false
      this.disablefechaAltaTarjeta=true
      this.disablefechaBajaTarjeta= true
      this.newTarEmp = Object.assign({}, {})
      this.editedIndex = -1
      this.$refs.formAltaEmpleado.reset()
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


    // FUNCIONES EDITAR TARJETA EMPLEADO //
    editItemEmpleado (item) {
      this.editedIndex = this.Cards.indexOf(item)
      this.editedTarEmp = Object.assign({}, item)
      this.dialogEditTarjetaEmpleado = true
      this.editedTarEmp.fechaAltaTarjeta = this.formatDate(this.editedTarEmp.fechaAltaTarjeta);
      this.checksCPDAlmacenDisabled = !(this.editedTarEmp.idOficina === 1 || this.editedTarEmp.idOficina === 0);
    },

    updateTarjetaEmpleado () {
      if (this.$refs.formEditarEmpleado.validate()) {
        this.updateCard()
        this.closeUpdateTarjetaEmpleado()
      }
    },

    closeUpdateTarjetaEmpleado(){
      this.dialogEditTarjetaEmpleado = false
      this.disablefechaAltaTarjeta=true
      this.disablefechaBajaTarjeta= true
      this.editedTarEmp = Object.assign({}, {})
      this.editedIndex = -1
      this.$refs.formEditarEmpleado.reset()
    },

    updateCard () {
      gestionTarjetasService.updateEmployeeCard(this.editedTarEmp)
          .then(() => {
            this.$refs.formEditarEmpleado.reset()
            this.dialogEditTarjetaEmpleado = false
            gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
            this.updateView()
          })
          .catch((error) => {
            gestionarErrores(error,'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },


    // FUNCIONES BORRADO TARJETA INVITADO //
    deleteExternalUserCardItem (item) {
      this.editedIndex = this.GuestCards.indexOf(item)
      this.editedTarInv = Object.assign({}, item)
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeleteItem'),this.$t('lDeleteItem'),
          this.$t('bCancel'),this.$t('bDelete')).then((result) => {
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
      gestionTarjetasService.deleteExternalUserCards(this.editedTarInv.idUsuario)
          .then(() => {
            this.getGuestCards()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    // FUNCIONES BORRADO TARJETA EMPLEADO //
    deleteEmployeeCardItem (item) {
      this.editedIndex = this.Cards.indexOf(item)
      this.editedTarEmp = Object.assign({}, item)
      mostrarSolicitudConfirmarOperacion('question',this.$t('tDeleteItem'),this.$t('lDeleteItem'),
          this.$t('bCancel'),this.$t('bDelete')).then((result) => {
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
      gestionTarjetasService.deleteEmployeeCards(this.editedTarEmp.idCiaEmpleado)
          .then(() => {
            this.updateView()
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'))
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    closeDelete () {
      this.editedTarEmp = Object.assign({}, {})
      this.editedIndex = -1
    },


    updateView(){
      this.Cards = []
      this.getAllEmployeeCards()
    },

    itemTextColor (item) {
      if (item.tarjetaControlAcceso !== item.tarjeta) {
        return "textColor";
      }
    },

    changeOffice(){
      if (this.editedTarEmp.procedencia === 'Cuenca'){
        this.editedTarEmp.accesoAlmacen = false
        this.editedTarEmp.accesoCPD = false
      }
      if (this.newTarEmp.procedencia === 'Cuenca'){
        this.newTarEmp.accesoAlmacen = false
        this.newTarEmp.accesoCPD = false
      }
    },

    tipoTarjetaChangeAdd(){
      if(this.newTarInv.tipoTarjeta === 'Permanente') {
        this.disablefechaAltaTarjeta = false
        this.disablefechaBajaTarjeta = true
        this.disableTarjeta= false
        this.disableDescripcion =false
        this.newTarInv.fechaBajaTarjeta=null
      }
      else {
        this.disablefechaBajaTarjeta = false
        this.disablefechaAltaTarjeta = false
        this.disableTarjeta= false
        this.disableDescripcion =false
      }
    },

    tipoTarjetaChangeEdit(){
      if(this.editedTarInv.tipoTarjeta === 'Permanente') {
        this.disablefechaAltaTarjeta = true
        this.disablefechaBajaTarjeta = true
        this.disableDescripcion = false
        this.editedTarInv.fechaBajaTarjeta=null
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
    },
    filteredCards(){
      return this.Cards.filter((element) => {
          let toSearch = element.descripcion

          return !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p))

        })
    },
    filteredGuestCards(){
      return this.GuestCards.filter((element) => {
          let toSearch = element.descripcion

          return !this.search.toLowerCase().split(' ').some(
          p => !toSearch.toLowerCase().includes(p))

        })
    }
  },

  created(){
    this.getAllEmployeeCards()
    this.getGuestCards()
  }
}

</script>
<style>
.textColor {
  color: red;
}
</style>