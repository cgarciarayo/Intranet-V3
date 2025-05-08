<template>
  <div>
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :flag-button-cancel-or-reject="buttonAccpetOrReject"
        :flag-text-area="flagTextArea"
        :text-area-validation="textAreaValidation"
        :text-area-label="labelTextArea"
        :persistent="isPersistent">
    </dialog-avisos>
    <v-dialog
      v-model="dialogo"
      persistent
      :max-width="ancho"
      :key="componentKey"
      @click:outside="cerrarDialogo"
    >
      <v-form ref="form">
        <v-card tile color="background3" class="pa-8">
          <v-row class="pb-4">
            <h3 class="ml-3">{{ titulo }}</h3>
          </v-row>
          <v-row>
            <v-col v-if="flagVideo" cols="12" sm="6">
              <v-menu
                v-model="modalDate"
                ref="dialogFecha"
                :close-on-content-click="false"
                transition="scale-transition"
                offset-y
                max-width="350px">
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    outlined
                    class="text-field-class"
                    append-icon="mdi-calendar"
                    @click:append="on.click"
                    readonly
                    v-model="fechaPublicacionFormateada"
                    v-bind="attrs"
                    v-on="on"
                    :rules="[rules.validations.required]"
                  >
                  <template v-slot:label>
                    <div>
                      {{ $t('lPublicationDate') }} 
                      <span v-if="pageTitle==='Vídeos'" class="red-text">*</span>
                    </div>
                 </template>
                  </v-text-field>
                </template>
                <v-date-picker
                  v-model="editedItem.fechaPublicacion"
                  locale="es-ES"
                  :first-day-of-week="1"
                  width="350px"
                  show-current
                  @input="
                    modalDate = false;
                    fechaPublicacionFormateada = setSeparatorToDatePickerDays(
                      editedItem.fechaPublicacion
                    );
                  ">
                </v-date-picker>
              </v-menu>
            </v-col>
            <v-col v-if="flagVideo" cols="12" sm="6">
              <v-autocomplete
                outlined
                class="text-field-class"
                append-icon="mdi-menu"
                v-model="editedItem.idTipoVideo"
                :items="tiposVideo"
                :item-text="(item) => item.nombre"
                item-value="idTipoVideo"
                :rules="[rules.validations.requiredNumeric]">
              <template v-slot:label>
                                <div>
                                  {{ $t('lVideoType') }} 
                                  <span v-if="pageTitle==='Vídeos'" class="red-text">*</span>
                                </div>
                      </template>
              </v-autocomplete>
            </v-col>
            <v-col v-if="flagNombre" :cols="colsNombre">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="editedItem.nombre"
                :rules="[
                  rules.validations.required,
                  rules.validations.notEmptyText,
                  rules.maxLength50,
                  //flagNoSpecialChar ? rules.noSpecialCharacters : null,
                ].filter(Boolean)"
                :append-icon="iconNombre">
                <template v-slot:label>
                  <div>
                    {{ labelNombre }} 
                    <span v-if="pageTitle==='Vídeos'||'Clientes'" class="red-text">*</span>
                  </div>
                </template>
              </v-text-field>
            </v-col>
            <v-col v-if="flagApellidos" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-account-outline"
                v-model.trim="editedItem.primerApellido"
                type="text"
                :rules="[rules.validations.required, rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lSurname') }}
                  <span class="red-text">*</span>
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagApellidos" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-account-outline"
                v-model.trim="editedItem.segundoApellido"
                :label="$t('lSecondSurname')"
                type="text"
                :rules="
                  !flagContacto && !flagEmpleado
                    ? [rules.validations.required, rules.maxLength60]
                    : []
                ">
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmailGenerico" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-email-outline"
                v-model.trim="editedItem.email"
                type="text"
                :rules="[
                  rules.maxLength40,
                ]" >
                <template v-slot:label>
                  <div>
                    {{ $t('lEmail') }} 
                  </div>
                </template>
              </v-text-field>
            </v-col>
            <v-col v-else-if="!flagEmailGenerico && flagEmailFuture" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-email-outline"
                v-model.trim="editedItem.email"
                type="text"
                :rules="[rules.maxLength40, rules.validations.email, rules.validations.emailFuture]"
                @blur="verificarEmail(editedItem.email)">
              <template v-slot:label>
                <div>{{ $t('lEmail') }}<span class="red-text">*</span></div>
              </template>
            </v-text-field>
            <span class="red-text email-status" v-if="existeEmail == 1">Email Existente</span>
            <span class="green-text email-status" v-if="existeEmail == 2">Email válido</span>
            </v-col>
            <v-col v-if="flagCompania || flagCliente" :cols="colsCif">
              <v-text-field
                class="text-field-class"
                outlined
                v-model.trim="editedItem.cif"
                :rules="
                    [rules.validations.cif,  
                    pageTitle === 'Compañías' ? rules.validations.required : null].filter(Boolean)"
                append-icon="mdi-smart-card-outline"
                type="text">
                <template v-slot:label>
                  <div > {{ $t('lCif') }} <span v-if="pageTitle == 'Compañías'" class="red-text">*</span> </div>
                </template>
              </v-text-field>
            </v-col>
            <v-col v-if="flagCliente" cols="3">
              <v-checkbox
                v-model.trim="editedItem.exCliente"
                :label="$t('lExClient')"
                class="my-0">
              </v-checkbox>
            </v-col>
            <v-col
              v-if="flagCompania || flagContacto || flagCliente" :cols="colsDireccion">
              <v-text-field
                class="text-field-class"
                outlined
                v-model.trim="editedItem.direccion"
                :rules="[rules.maxLength100]"
                counter="100"
                :label="$t('lAddress')"
                append-icon="mdi-map-marker-outline"
                type="text"
              >
              </v-text-field>
            </v-col>
            <v-col v-if="flagCompania || flagContacto || flagCliente" :cols="colsPais">
              <v-autocomplete
                class="text-field-class"
                outlined
                item-text="nombre"
                v-model="editedItem.pais"
                :items="paises"
                append-icon="mdi-map-marker-outline"
                @change="
                  editedItem.pais.idPais !== 79
                    ? (editedItem.provincia = null)
                    : editedItem.provincia
                "
                return-object>
                <template v-slot:label>
                                <div>
                                  {{ $t('lCountry') }} 
                                  <span v-if="flagCliente" class="red-text">*</span>
                                </div>
                </template>
              </v-autocomplete>
            </v-col>
            <v-col
              v-if="flagCompania || flagContacto || flagCliente"
              :cols="colsProvincia"
            >
              <v-autocomplete
                class="text-field-class"
                outlined
                item-text="nombre"
                v-model="editedItem.provincia"
                :items="provincias"
                :rules="editedItem.pais == null || editedItem.pais.idPais !== 79 ? [] : []"
                append-icon="mdi-map-marker-outline"
                :disabled="
                  editedItem.pais == null || editedItem.pais.idPais !== 79
                "
                :required="
                  editedItem.pais == null || editedItem.pais.idPais !== 79
                "
                return-object
              >
                <template v-slot:label>
                                <div>
                                  {{ $t('lProvince') }} 
                                </div>
                </template>   
              </v-autocomplete>
            </v-col>
            <v-col
              v-if="flagCompania || flagContacto || flagCliente"
              :cols="colsCodigoPostal"
            >
              <v-text-field
                class="text-field-class"
                outlined
                v-model.trim="editedItem.codigoPostal"
                :rules="
                  !flagCompania && !flagContacto
                    ? [
                        rules.validations.numeric,
                        rules.maxLength5,
                      ]
                    : [rules.validations.numeric, rules.maxLength5]
                "
                append-icon="mdi-mailbox-up-outline"
                type="text"
              >
                <template v-slot:label>
                  <div>{{ $t('lPostalCode') }}</div>
                </template>
              </v-text-field>
            </v-col>
            <v-col v-if="flagCompania || flagContacto || flagCliente" :cols="colsLocalidad">
              <v-text-field
                class="text-field-class"
                outlined
                v-model.trim="editedItem.localidad"
                :rules="
                  !flagCompania && !flagContacto
                    ? []
                    : [rules.maxLength30]
                "
                append-icon="mdi-map-marker-outline"
                type="text">
                <template v-slot:label>
                  <div>{{ $t('lCity') }}</div>
                </template>
              </v-text-field>
            </v-col>
            <v-col v-if="flagCompania || flagContacto || flagCliente" :cols="colsTelefono">
              <v-text-field
                class="text-field-class"
                outlined
                v-model.trim="editedItem.telefono1"
                :rules="
                  flagContacto
                    ? [
                        rules.validations.phoneNumber,
                        rules.validations.required,
                      ]
                    : [rules.validations.phoneNumber]
                "
                :label="$t('lPhoneNumber1')"
                append-icon="mdi-phone-outline"
                type="text"
              >
              </v-text-field>
            </v-col>
            <v-col
              v-if="flagCompania || flagContacto || flagCliente"
              :cols="colsTelefono"
            >
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-phone-outline"
                v-model.trim="editedItem.telefono2"
                :rules="[rules.validations.phoneNumber]"
                :label="$t('lPhoneNumber2')"
                type="text"
              ></v-text-field>
            </v-col>
            <v-col v-if="flagContacto" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-office-building-outline"
                v-model.trim="editedItem.departamento"
                :label="$t('lDepartment')"
                type="text"
                :rules="[rules.validations.required, rules.maxLength25]"
              ></v-text-field>
            </v-col>
            <v-col v-if="flagContacto" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-graph-outline"
                v-model.trim="editedItem.cargo"
                :label="$t('lPosition')"
                type="text"
                :rules="[rules.validations.required, rules.maxLength100]"
              ></v-text-field>
            </v-col>
            <v-col v-if="flagContacto" cols="6">
              <v-text-field
                outlined
                class="text-field-class"
                :value="editedItem.cliente ? editedItem.cliente.nombre : ''"
                :rules="[rules.validations.required]"
                :label="$t('lClient')"
                :placeholder="$t('lRequired')"
                type="text"
                readonly
                append-icon="mdi-briefcase-search"
                @click="abrirSelectorCliente"
              ></v-text-field>
            </v-col>
            <v-col v-if="flagCliente" cols="6">
              <v-autocomplete
                class="text-field-class"
                outlined
                item-text="nombre"
                v-model="editedItem.tipoCliente"
                :items="tiposCliente"
                :label="$t('lType') + ' ' + $t('lClient')"
                return-object
              ></v-autocomplete>
            </v-col>
            <v-col v-if="flagCliente" cols="3">
              <v-autocomplete
                class="text-field-class"
                outlined
                item-text="nombre"
                append-icon="mdi-text"
                v-model="editedItem.sector"
                :items="sectores"
                :label="$t('lSector')"
                return-object
              >
              </v-autocomplete>
            </v-col>
            <v-col v-if="flagCliente" cols="3">
              <v-text-field
                class="text-field-class"
                outlined
                :value="
                  editedItem.empleadoTAM
                    ? editedItem.empleadoTAM.idCiaEmpleado +
                      ' - ' +
                      editedItem.empleadoTAM.nombre +
                      ' ' +
                      editedItem.empleadoTAM.primerApellido +
                      ' ' +
                      editedItem.empleadoTAM.segundoApellido
                    : ''
                "
                :label="$t('lEmployeeTamSdm')"
                type="text"
                readonly
                append-icon="mdi-account-outline"
                @click="dialogEmpleadoByPuestoSelector = true">
              </v-text-field>
            </v-col>
            <v-col v-if="flagCompania || flagCliente" cols="12">
              <v-text-field
                class="text-field-class"
                outlined
                v-model.trim="editedItem.web"
                :rules="[rules.validations.web]"
                :label="$t('lWeb')"
                append-icon="mdi-web"
                type="text"
              >
              </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="6" md="3">
                <v-text-field
                  outlined
                  class="text-field-class"
                  v-model="editedItem.idCiaEmpleado"
                  :rules="[
                    rules.validations.required,
                    rules.validations.noNegativeValue,
                  ]"
                  type="number"
                  append-icon="mdi-numeric"
                  :disabled="!idCiaEditable"
                  min="0"
                >
                <template v-slot:label>
                  <div>
                    {{ $t('lCode') }}
                    <span class="red-text">*</span>
                  </div>
                </template>
              </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="6" md="3">
              <v-select
                outlined
                class="v-selector-class"
                v-model="editedItem.idOficina"
                :items="oficinas"
                :item-text="(item) => item.nombre"
                item-value="idOficina"
                :placeholder="$t('lRequiredPlaceholder')"
                :rules="[rules.validations.required]"
                append-icon="mdi-office-building-marker-outline"
                @change="cambioOficina()"
              >
              <template v-slot:label>
                <div>
                  {{ $t('lOffice') }}
                  <span class="red-text">*</span>
                </div>
              </template>
              </v-select>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="6" md="3">
              <v-autocomplete
                  outlined
                  class="text-field-class"
                  v-model="editedItem.idUnidadEjecucion"
                  :items="unidadesEjecucion"
                  :item-text="(item) => item.nombre"
                  item-value="idUnidadEjecucion"
                  :placeholder="$t('lRequiredPlaceholder')"
                  :rules="[rules.validations.required]">
                  <template v-slot:label>
                    <div>
                      {{ $t('lEU') }} 
                      <span class="red-text">*</span>
                    </div>
                  </template>
              </v-autocomplete>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="6" md="3">
              <v-select
                outlined
                class="v-selector-class"
                v-model="editedItem.idPuesto"
                :items="puestos"
                :item-text="(item) => item.nombre"
                item-value="idPuesto"
                :placeholder="$t('lRequiredPlaceholder')"
                :rules="[rules.validations.required]"
                append-icon="mdi-graph-outline"
              >
              <template v-slot:label>
                <div>
                  {{ $t('lPosition') }}
                  <span class="red-text">*</span>
                </div>
              </template>
              </v-select>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="6" md="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model="editedItem.tarjeta"
                :label="$t('lCard')"
                append-icon="mdi-smart-card-outline"
              >
              </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="6" md="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model="editedItem.horasSemanales"
                :rules="[
                  rules.validations.required,
                  rules.validations.noNegativeValue,
                ]"
                @keypress="onlyForCurrency($event, editedItem.horasSemanales)"
                type="number"
                append-icon="mdi-calendar-clock"
                min="0"
                max="40"
                oninput="if(Number(this.value) > Number(this.max)) this.value = this.max;">

                <template v-slot:label>
                  <div>
                    {{ $t('lHoursPerWeek') }} 
                    <span class="red-text">*</span>
                  </div>
                </template>
              </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="6" md="3">
              <v-menu
                class="px-4 ma-4"
                v-model="calendarioFechaInicio"
                :close-on-content-click="false"
                transition="scale-transition"
                offset-y
                min-width="350px"
               
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    outlined
                    class="text-field-class"
                    append-icon="mdi-calendar-month-outline"
                    @click:append="on.click"
                    :value="
                      setSeparatorToDatePickerDays(editedItem.fechaAltaCia)
                    "
                    readonly
                    :rules="[rules.validations.required]"
                    v-bind="attrs"
                    v-on="on"
                    @click:clear="editedItem.fechaAltaCia = ''"
                  >
                  <template v-slot:label>
                    <div>
                      {{ $t('lEmployeeJoiningDate') }} 
                      <span class="red-text">*</span>
                    </div>
                  </template>
                  </v-text-field>
                </template>
                <v-date-picker
                  @input="calendarioFechaInicio = false"
                  v-if="calendarioFechaInicio"
                  v-model="editedItem.fechaAltaCia"
                  :max="editedItem.fechaBajaCia"
                  width="350px"
                  locale="es-ES"
                  first-day-of-week="1"
                  @change="emitFechaAltaCia"
                >
                </v-date-picker>
              </v-menu>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="6" md="3">
              <v-menu
                class="px-4 ma-4"
                v-model="calendarioFechaFin"
                :close-on-content-click="false"
                transition="scale-transition"
                offset-y
                min-width="350px"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    outlined
                    class="text-field-class"
                    append-icon="mdi-calendar-month-outline"
                    :value="
                      setSeparatorToDatePickerDays(editedItem.fechaBajaCia)
                    "
                    @click:append="on.click"
                    readonly
                    :label="$t('lEmployeeLeavingDate')"
                    v-bind="attrs"
                    v-on="on"
                    @click:clear="editedItem.fechaBajaCia = ''"
                    clearable
                  >
                  </v-text-field>
                </template>
                <v-date-picker
                  @input="calendarioFechaFin = false"
                  v-if="calendarioFechaFin"
                  v-model="editedItem.fechaBajaCia"
                  :min="editedItem.fechaAltaCia"
                  width="350px"
                  locale="es-ES"
                  first-day-of-week="1"
                >
                </v-date-picker>
              </v-menu>
            </v-col>

            <v-col v-if="flagEmpleado" cols="12">
              <h3>{{ $t("tAddress") }}</h3>
            </v-col>

            <v-col v-if="flagEmpleado" cols="12">
              <h4>Habitual</h4>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-map-marker-radius"
                v-model.trim="employeeAdressNormal.tipoVia"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressType') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-map-marker-radius"
                v-model.trim="employeeAdressNormal.nombreVia"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressNameNumber') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressNormal.bloque"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressBlock') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressNormal.escalera"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressStair') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressNormal.piso"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressFloor') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressNormal.puerta"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressDoor') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressNormal.localidad"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lCityLocalidad') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressNormal.provincia"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lProvince') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressNormal.pais"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lEmployeeNormalAdressCountry') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressNormal.codigoPostal"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lEmployeeNormalAdressCP') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12">
              <h4>Provisional</h4>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-map-marker-radius"
                v-model.trim="employeeAdressTemp.tipoVia"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressType') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-map-marker-radius"
                v-model.trim="employeeAdressTemp.nombreVia"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressNameNumber') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressTemp.bloque"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressBlock') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressTemp.escalera"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressStair') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressTemp.piso"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressFloor') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressTemp.puerta"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lAddressDoor') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressTemp.localidad"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lCityLocalidad') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressTemp.provincia"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lProvince') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressTemp.pais"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lEmployeeNormalAdressCountry') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model.trim="employeeAdressTemp.codigoPostal"
                type="text"
                :disabled = true
                :rules="[rules.maxLength60]">
              <template v-slot:label>
                <div>
                  {{ $t('lEmployeeNormalAdressCP') }}
                </div>
              </template>
            </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="6" md="3">
              <v-menu
                class="px-4 ma-4"
                v-model="calendarioFechaInicioDomicilio"
                :close-on-content-click="false"
                transition="scale-transition"
                offset-y
                min-width="350px"
               
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    outlined
                    class="text-field-class"
                    append-icon="mdi-calendar-multiselect"
                    @click:append="on.click"
                    :disabled = true
                    :value="
                      setSeparatorToDatePickerDays(employeeAdressTemp.fechaInicio)
                    "
                    readonly
                    v-bind="attrs"
                    v-on="on"
                  >
                  <template v-slot:label>
                    <div>
                      {{ $t('lEmployeeTempAdressInitialDate') }} 
                    </div>
                  </template>
                  </v-text-field>
                </template>
                <v-date-picker
                  @input="calendarioFechaInicioDomicilio = false"
                  v-if="calendarioFechaInicioDomicilio"
                  v-model="employeeAdressTemp.fechaInicio"
                  :disabled = true
                  :max="employeeAdressTemp.fechaFin"
                  width="350px"
                  locale="es-ES"
                  first-day-of-week="1"
                  @change="emitFechaAltaCia"
                >
                </v-date-picker>
              </v-menu>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="6" md="3">
              <v-menu
                class="px-4 ma-4"
                v-model="calendarioFechaFinDomicilio"
                :close-on-content-click="false"
                transition="scale-transition"
                offset-y
                min-width="350px"
              >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    outlined
                    class="text-field-class"
                    append-icon="mdi-calendar-remove"
                    :value="
                      setSeparatorToDatePickerDays(employeeAdressTemp.fechaFin)
                    "
                    @click:append="on.click"
                    :disabled = true
                    readonly
                    :label="$t('lEmployeeTempAdressEndDate')"
                    v-bind="attrs"
                    v-on="on"
                    clearable
                  >
                  </v-text-field>
                </template>
                <v-date-picker
                  @input="calendarioFechaFinDomicilio = false"
                  v-if="calendarioFechaFinDomicilio"
                  v-model="employeeAdressTemp.fechaFin"
                  :disabled = true
                  :min="employeeAdressTemp.fechaInicio"
                  width="350px"
                  locale="es-ES"
                  first-day-of-week="1"
                >
                </v-date-picker>
              </v-menu>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12">
              <h3>Número de cuenta</h3>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="4" md="3">
              <v-text-field
                outlined
                class="text-field-class"
                v-model="editedItem.cuentaBancaria"
                :label="$t('lBankAccountNumber')"
                readonly
                append-icon="mdi-bank-outline"
              />
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="2" md="1">
              <v-tooltip content-class="custom-tooltip" top>
                <template v-slot:activator="{ on, attrs }">
                  <v-icon
                    v-bind="attrs"
                    v-on="on"
                    type="button"
                    @click="copiarCuentaAlPortapapeles"
                    style="margin-top: 4px"
                  >
                    mdi-content-copy
                  </v-icon>
                </template>
                <span>{{ $t("ttCopyBankAccountNumber") }}</span>
              </v-tooltip>
              <v-snackbar v-model="mensajeCopiado" timeout="2000">
                Número de cuenta copiado
              </v-snackbar>
            </v-col>
            
            <v-row class="pl-2">
              <v-checkbox
                v-if="flagEmpleado"
                v-model="editedItem.excluidoNotificaciones"
                :label="$t('lExcludeNotifications')"
                style="width: fit-content"
                class="mr-8 ml-3"
              >
              </v-checkbox>
              <v-tooltip
                content-class="custom-tooltip"
                top
                :disabled="!revisarCPDAlmacenDesactivado"
              >
                <template v-slot:activator="{ on }">
                  <div v-if="flagEmpleado" v-on="on" class="my-0">
                    <v-checkbox
                      v-model="editedItem.accesoAlmacen"
                      :label="$t('lAccessAlmacen')"
                      :disabled="revisarCPDAlmacenDesactivado"
                      style="width: fit-content"
                      class="mr-8"
                    >
                    </v-checkbox>
                  </div>
                </template>
                <span>{{ $t("tAccessAlmacenOnlyMadrid") }}</span>
              </v-tooltip>
              <v-tooltip
                content-class="custom-tooltip"
                top
                :disabled="!revisarCPDAlmacenDesactivado"
              >
                <template v-slot:activator="{ on }">
                  <div v-if="flagEmpleado" v-on="on">
                    <v-checkbox
                      v-model="editedItem.accesoCPD"
                      :label="$t('lAccessCPD')"
                      :disabled="revisarCPDAlmacenDesactivado"
                      style="width: fit-content"
                      class="ml-3 mr-8"
                    >
                    </v-checkbox>
                  </div>
                </template>
                <span>{{ $t("tAccessCPDOnlyMadrid") }}</span>
              </v-tooltip>
  
              <!-- checkbox "es Manager" -->
              <v-checkbox
                v-if="flagEmpleado"
                v-model="editedItem.esManager"
                :label="$t('lIsManager')"
                style="width: fit-content"
                class="mr-8 ml-3"
              >
              </v-checkbox>
            </v-row>

            <v-col v-if="flagEmpleado" cols="12">
              <h3>{{ $t("tVacations") }}</h3>
            </v-col>
            
            <v-col v-if="flagEmpleado" cols="12" sm="2" md="4">
              <v-text-field
                outlined
                class="text-field-class"
                v-model="editedItem.diasVacacionesPasado"
                @keypress="onlyForCurrency($event, editedItem.diasVacacionesPasado)"
                :label="tituloDiasVacacionesPasadas"
                type="number"
                min="0"
                item-value="diasVacacionesPasadas"
              >
              </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="2" md="4" class="d-flex align-center">
              <v-checkbox
                class="text-field-class mt-n3"
                v-show="editedItem.diasVacacionesPasado > 0"
                v-model="editedItem.vacacionesPasadoNoCaducan"
                label="No caducan"
              >
              </v-checkbox>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="2" md="4">
              <v-text-field
                outlined
                class="text-field-class"
                v-model="editedItem.diasSobreesfuerzo"
                @keypress="onlyForCurrency($event, editedItem.diasSobreesfuerzo)"
                :label="tituloDiasVacacionesSobreesfuerzo"
                type="number"
                min="0"
                item-value="diasSobreesfuerzo"
              >
              </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="2" md="4">
              <v-text-field
                outlined
                class="text-field-class"
                v-model="editedItem.diasVacacionesPresente"
                @keypress="onlyForCurrency($event, editedItem.diasVacacionesPresente)"
                :label="tituloDiasVacacionesPresente"
                type="number"
                min="0"
                item-value="diasVacacionesPresente"
              >
              </v-text-field>
            </v-col>
            <v-col v-if="flagEmpleado" cols="12" sm="2" md="4">
              <v-text-field
                outlined
                class="text-field-class"
                v-model="editedItem.diasVacacionesFuturo"
                @keypress="onlyForCurrency($event, editedItem.diasVacacionesFuturo)"
                :label="tituloDiasVacacionesFuturas"
                type="number"
                min="0"
                item-value="diasVacacionesFuturo"
              >
              </v-text-field>
            </v-col>
              <v-col v-if="flagEmpleado" cols="12" sm="2" md="4">
                <v-autocomplete
                  outlined
                  class="text-field-class"
                  v-model="editedItem.idCiaManager"
                  :items="managers"
                  :item-text="
                    (item) =>
                      item.idCiaEmpleado +
                      ' - ' +
                      item.nombre +
                      ' ' +
                      item.primerApellido +
                      ' ' +
                      item.segundoApellido
                  "
                  :item-disabled="
                    (item) => editedItem.idCiaEmpleado === item.idCiaEmpleado
                  "
                  item-value="idCiaEmpleado"
                  type="String"
                  :placeholder="$t('lRequiredPlaceholder')"
                  :rules="[rules.validations.required]"
                >
                <template v-slot:label>
                    <div>
                      {{ $t('lManager') }} 
                      <span class="red-text">*</span>
                    </div>
                  </template>
                </v-autocomplete>
              </v-col>
            
            <v-col v-if="flagProbabilidad" cols="12" md="12">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-percent"
                v-model.trim="editedItem.probabilidad"
                :rules="[
                  rules.validations.required,
                  rules.validations.probability,
                ]"
                :placeholder="$t('lRequiredPlaceholder')"
                :label="$t('lProbability')"
              >
              </v-text-field>
            </v-col>

            <v-col v-if="flagPuestos" cols="12" sm="6">
              <v-text-field
                outlined
                append-icon="mdi-currency-eur"
                class="text-field-class"
                v-model.number="editedItem.costeHora"
                @keypress="onlyForCurrency($event, editedItem.costeHora)"
                :rules="[
                  editedItem.conRentabilidad === false ||
                  rules.validations.required,
                  rules.checkComma,
                  rules.numPositivo,
                ]"               
              >
              <template v-slot:label>
                <div>
                  {{ $t('lCostpHour') }} 
                  <span class="red-text">*</span>
                </div>
              </template>
              </v-text-field>
            </v-col>
            
            <v-col v-if="flagPuestos" cols="12" sm="6">
              <!-- Desplegable fechaInicioAplicacion -->
              <v-menu
                class="px-4 ma-4"
                v-model="calendarioPuestos"
                :close-on-content-click="false"
                transition="scale-transition"
                offset-y
                :nudge-right="80"
                min-width="350px"
                >
                <template v-slot:activator="{ on, attrs }">
                  <v-text-field
                    outlined
                    class="text-field-class"
                    append-icon="mdi-calendar-month-outline"
                    :value="
                      setSeparatorToDatePickerDays(editedItem.fechaInicioAplicacion)
                    "
                    @click:append="on.click"
                    :rules="[rules.validations.required]"
                    readonly
                    v-bind="attrs"
                    v-on="on"
                  >
                    <template v-slot:label>
                      <div>
                        {{ $t('lApplicationDate') }} 
                        <span class="red-text">*</span>
                      </div>
                    </template>
                  </v-text-field>
                </template>
                <v-date-picker
                  v-model="editedItem.fechaInicioAplicacion"
                  @input="calendarioPuestos = false"
                  width="350px"
                  locale="es-ES"
                  first-day-of-week="1"
                ></v-date-picker>
              </v-menu>
            </v-col>

            <div v-if="flagPuestos" class="ml-3">
              <v-checkbox
                class="mb-3 mt-n4 pt-8"
                v-model="editedItem.conRentabilidad"
                :label="$t('lWithProfitability')"
              >
              </v-checkbox>
            </div>
            <v-col v-if="flagAltaRoles" cols="12" md="6" sm="6">
              <v-autocomplete
                outlined
                class="text-field-class"
                append-icon="mdi-account-tie-outline"
                :items="roles"
                v-model="rolSeleccionado"
                item-text="label"
                item-value="idRol"
                :label="$t('lSelectRol')"
                v-on:change="guardarRolSelector"
              >
              </v-autocomplete>
            </v-col>
            <v-col cols="12" md="6" v-if="rolSeleccionado">
              <v-text-field
                outlined
                class="text-field-class"
                v-model="search"
                append-icon="mdi-magnify"
                :label="$t('lFilterEUCode')"
                single-line
                hide-details
              >
              </v-text-field>
            </v-col>
            <v-col v-if="rolSeleccionado" cols="12" md="12">
              <componente-tabla-selecable
                :headers="headers"
                :elements="elementos"
                :search="search"
                :item-key="itemKey"
                :selection="singleSelection"
                @saveObjects="guardarRolesEmpleado"
              >
              </componente-tabla-selecable>
            </v-col>
            <div v-if="flagEditarRoles" class="mt-4">
              <v-col
                v-for="rol in roles"
                v-bind:key="rol.idRol"
                class="mt-n12"
                cols="12"
                md="12"
              >
                <span>
                  <v-checkbox
                    v-model="rolSeleccionadoCheck"
                    :label="rol.label"
                    :value="rol.idRol"
                    :key="rol.idRol"
                    @change="guardarRolSeleccionadoCheck"
                  >
                  </v-checkbox>
                </span>
              </v-col>
            </div>
            <v-col v-if="flagUE" cols="12" md="12">
              <v-autocomplete
                outlined
                class="text-field-class"
                :items="directores"
                :rules="[rules.validations.required]"
                item-value="idCiaEmpleado"
                append-icon="mdi-account-tie-outline"
                v-model.number="editedItem.idCiaDirector"
                :item-text="
                  (item) =>
                    item.idCiaEmpleado +
                    ' - ' +
                    item.nombre +
                    ' ' +
                    item.primerApellido +
                    ' ' +
                    item.segundoApellido
                "
                :label="$t('lDirector')"
                :placeholder="directorPlaceholder"
              >
                  <template v-slot:label>
                                <div>
                                  {{ $t('lDirector') }} 
                                  <span v-if="pageTitle === 'Unidades de ejecución'" class="red-text">*</span>
                                </div>
                  </template>
              </v-autocomplete>
            </v-col>
            <v-col v-if="flagUE" cols="12" md="12">
              <v-autocomplete
                outlined
                class="text-field-class"
                :items="productManagers"
                item-value="idCiaEmpleado"
                append-icon="mdi-account-tie-outline"
                v-model.number="editedItem.idCiaPM"
                :item-text="
                  (item) =>
                    item.idCiaEmpleado +
                    ' - ' +
                    item.nombre +
                    ' ' +
                    item.primerApellido +
                    ' ' +
                    item.segundoApellido
                "
                :label="$t('lProductManager')"
                :placeholder="pmPlaceholder"
              >
              </v-autocomplete>
            </v-col>
            <v-col v-if="flagLN" cols="12">
              <v-text-field
                  outlined
                  class="text-field-class"
                  v-model.trim="editedItem.lineaNegocio"
                  :rules="[
                  rules.validations.required,
                  rules.validations.notEmptyText,
                  rules.maxLength50,
                  flagNoSpecialChar ? rules.noSpecialCharacters : null,
                ].filter(Boolean)"
                  :append-icon="iconNombre"
              >
                <template v-slot:label>
                  <div>
                    {{ titulo }}
                  </div>
                </template>
              </v-text-field>
            </v-col>
            <v-col v-if="flagLN" cols="12">
              <v-autocomplete
                  outlined
                  class="text-field-class"
                  v-model="editedItem.idUnidadEjecucion"
                  :items="unidadesEjecucion"
                  :item-text="(item) => item.nombre"
                  item-value="idUnidadEjecucion"
                  :label="$t('lEU')"
                  :placeholder="$t('lRequiredPlaceholder')"
                  :rules="[rules.validations.required]"
              >
                <template v-slot:label>
                  <div>
                    {{ $t('lEU') }}
                    <span v-if="pageTitle === 'Unidades de ejecución'" class="red-text">*</span>
                  </div>
                </template>
              </v-autocomplete>
            </v-col>

            <v-col v-if="flagVideo" cols="12">
              <v-textarea
                outlined
                class="text-field-class"
                v-model="editedItem.descripcion"
                :rules="[rules.validations.required]"
                :counter="600"
                rows="1"
              >
               <template v-slot:label>
                                <div>
                                  {{ $t('lDescription') }} 
                                  <span v-if="pageTitle==='Vídeos'||'Valores'" class="red-text">*</span>
                                </div>
                 </template>
              </v-textarea>
            </v-col>
            <v-col v-if="flagVideo || flagDocumento" cols="12">
              <v-text-field
                outlined
                class="text-field-class"
                clearable
                append-icon="mdi-web"
                v-model="editedItem.url"
                :rules="[
                  rules.validations.required,
                  rules.validations.notEmptyText,
                  rules.validations.web,
                ]"
                :label="$t('lUrl')"
                :placeholder="$t('lRequiredPlaceholder')"
              >
                <template v-slot:label>
                                <div>
                                  {{ $t('lUrl') }} 
                                  <span v-if="pageTitle==='Vídeos'||'Documentos'" class="red-text">*</span>
                                </div>
                 </template>
              </v-text-field>
            </v-col>
            <v-col v-if="flagValor" :cols="colsDescripcion">
              <v-text-field
                class="text-field-class"
                outlined
                v-model.trim="editedItem.descripcion"
                :rules="[rules.validations.required, rules.maxLength500]"
                :placeholder="$t('lRequiredPlaceholder')"
                :label="$t('lDescription')"
                append-icon="mdi-text"
                type="text"
              >
              <template v-slot:label>
                                <div>
                                  {{ $t('lDescription') }} 
                                  <span v-if="pageTitle==='Vídeos'||'Documentos'||'Valores'" class="red-text">*</span>
                                </div>
                 </template>
              </v-text-field>
            </v-col>
            <v-col v-if="flagValor" :cols="colsType">
              <v-text-field
                class="text-field-class"
                outlined
                v-model.trim="editedItem.tipo"
                :rules="[rules.validations.required, rules.validations.numeric]"
                append-icon="mdi-numeric"
                type="text"
              >
                  <template v-slot:label>
                                <div>
                                  {{ $t('lType') }} 
                                  <span v-if="pageTitle==='Valores'" class="red-text">*</span>
                                </div>
                  </template>
              </v-text-field>
            </v-col>
            <v-col v-if="flagValor" :cols="colsKey">
              <v-text-field
                class="text-field-class"
                outlined
                v-model.trim="editedItem.clave"
                :rules="[rules.validations.required]"
                append-icon="mdi-text"
                type="text"
              >
                <template v-slot:label>
                                <div>
                                  {{ $t('lKey') }} 
                                  <span v-if="pageTitle==='Valores'" class="red-text">*</span>
                                </div>
                 </template>
              </v-text-field>
            </v-col>
            <v-col v-if="flagValor" :cols="colsValue">
              <v-text-field
                class="text-field-class"
                outlined
                v-model.trim="editedItem.valor"
                :rules="[rules.validations.required, rules.validations.numeric]"
                append-icon="mdi-numeric"
                type="text"
              >
              <template v-slot:label>
                                <div>
                                  {{ $t('lValue') }} 
                                  <span v-if="pageTitle==='Valores'" class="red-text">*</span>
                                </div>
                  </template>
              </v-text-field>
            </v-col>
          </v-row>
          <v-row class="justificacion-botonera mr-1">
            <v-btn class="mr-5 ml-3" color="primary" @click="guardarDatos()" :disabled="isValidForm">{{
              $t("bSave")
            }}</v-btn>
            <v-btn
              :class="{
                btn_selector_light: !isDark,
                btn_selector_dark: isDark,
              }"
              @click="cerrarDialogo()"
            >
              {{ $t("bCancel") }}
            </v-btn>
          </v-row>
        </v-card>
      </v-form>
    </v-dialog>
    <ClientesSelectorWithFrontPagination
      ref="selectorClientes"
      :dialogListaClientes.sync="dialogListaClientes"
      :clientSelectedObject.sync="editedItem.cliente"
      :single-select="true"
      @cancel="cerrarSelectorCliente"
      @save="guardarSelectorCliente"
      class="elevation-2"
    />
    <empleado-by-puesto-selector
      :dialogEmpleadoByPuestoSelector.sync="dialogEmpleadoByPuestoSelector"
      :empleadoSelected.sync="editedItem.empleadoTAM"
      :singleSelection="true"
      @cancel="cerrarSelectorEmpleado"
      @save="guardarSelectorEmpleado"
      class="elevation-2"
    />

  </div>
</template>
<script>
import validations from "@/mixins/validations";
import componenteTablaSelecable from "@/components/ComponenteTablaSelecable";
import ClientesSelectorWithFrontPagination from "./Selectores/ClientesSelectorWithFrontPagination.vue";
import empleadoByPuestoSelector from "./Selectores/EmpleadoByPuestoSelector.vue";
import dateFormatting from "../mixins/dateFormatting";
import dialogAvisos from "@/components/Avisos/Dialog";

export default {
  components: {
    componenteTablaSelecable,
    ClientesSelectorWithFrontPagination,
    empleadoByPuestoSelector,
    dialogAvisos
  },
  mixins: [dateFormatting],
  props: {
    ancho: { type: String },
    cerrar: { type: Function },
    dialogo: { type: Boolean },
    directores: { type: Array },
    directorPlaceholder: { type: String },
    headers: { type: Array },
    itemKey: { type: String },
    guardar: { type: Function },
    managers: { type: Array },
    oficinas: { type: Array },
    unidadesEjecucion: { type: Array},
    paises: { type: Array },
    puestos: { type: Array },
    productManagers: { type: Array },
    provincias: { type: Array },
    pmPlaceholder: { type: String },
    roles: { type: Array },
    sectores: { type: Array },
    singleSelection: { type: Boolean },
    tiposCliente: { type: Array },
    tiposVideo: { type: Array },
    titulo: { type: String },
    diasVacacionesPresente: { type: Number, default: null },
    diasVacacionesPasadas: {type: Number, default: null},
    diasSobreesfuerzo: {type: Number, default: null},
    diasVacacionesFuturo: {type: Number, default: null},
    isEditable: {type: Boolean,default: true},
    years: {type:Array},
    decryptedActualBankAccount: String, 

    // Flags
    flagAltaRoles: { type: Boolean },
    flagApellidos: { type: Boolean },
    flagCliente: { type: Boolean },
    flagCompania: { type: Boolean },
    flagCompromiso: { type: Boolean },
    flagContacto: { type: Boolean },
    flagDocumento: { type: Boolean },
    flagEmailGenerico: { type: Boolean },
    flagEmailFuture: { type: Boolean },
    flagEmpleado: { type: Boolean },
    flagEditarRoles: { type: Boolean },
    flagNombre: { type: Boolean },
    flagProbabilidad: { type: Boolean },
    flagPuestos: { type: Boolean },
    flagUE: { type: Boolean },
    flagLN: { type: Boolean },
    flagVideo: { type: Boolean },
    flagValor: { type: Boolean },
    flagNoSpecialChar: {type: Boolean},
  },
  data() {
    return {
      mensajeCopiado: false,
      componentKey: 0,
      existeEmail:0,
      // Fechas
      calendarioFechaInicio: false,
      calendarioFechaFin: false,
      calendarioPuestos:false,
      dialogListaClientes: false,
      dialogEmpleadoByPuestoSelector: false,
      editedItem: this.flagPuestos ? {conRentabilidad: false} : {},
      employeeAdressTemp:{},
      employeeAdressNormal:{},
      editedIndex: -1,
      elementos: [],
      fechaPublicacionFormateada: "",
      idCiaEditable: true,
      modalDate: false,
      revisarCPDAlmacenDesactivado: true,
      rolSeleccionado: "",
      rolSeleccionadoCheck: [],
      selectedYear: "",
      rules: {
        validations: validations,
        maxLength100: (value) => {
          return (
            !value ||
            (value && value.length <= 100) ||
            this.$t("lMaxLengthDefault")
          );
        },
        maxLength60: (value) => {
          return (
            !value ||
            (value && value.length <= 60) ||
            this.$t("lMaxLengthDefault")
          );
        },
        maxLength50: (value) => {
          return (
            !value ||
            (value && value.length <= 50) ||
            this.$t("lMaxLengthDefault")
          );
        },
        maxLength40: (value) => {
          return (
            !value ||
            (value && value.length <= 40) ||
            this.$t("lMaxLengthDefault")
          );
        },
        maxLength30: (value) => {
          return (
            !value ||
            (value && value.length <= 30) ||
            this.$t("lMaxLengthDefault")
          );
        },
        maxLength25: (value) => {
          return (
            !value ||
            (value && value.length <= 25) ||
            this.$t("lMaxLengthDefault")
          );
        },
        maxLength5: (value) => {
          return (
            !value ||
            (value && value.length <= 5) ||
            this.$t("lMaxLengthDefault")
          );
        },
        maxLength500: (value) => {
          return (
            !value ||
            (value && value.length <= 500) ||
            this.$t("lMaxLengthDefault")
          );
        },
        checkComma: (value) => {
          return (
            !value ||
            (value && !/,/.test(value)) ||
            this.$t("lCommaNotAllowed")
          );
        },
        numPositivo: value => {
          if (isNaN(value)) {
            return this.$t('lNumeric');
          }
          if (Number(value) < 0) {
            return this.$t('lNoNegativeValue');
          }
          return(true)
        },
          //Valida que no se introduuzcan caracteres especiales
          noSpecialCharacters: (value) => {
            this.validName = value != null && (/^[a-zA-Z0-9\s.ñáéíóúüÁÉÍÓÚÜÑ_/<>\-]+$/i).test(value);
            return (
              this.validName || this.$t("lNoSpecialCharactersSimple")
            );
        },
      },
      search: "",
      tituloDiasVacacionesPresente: "",
      tituloDiasVacacionesPasadas: "",
      tituloDiasVacacionesFuturas: "",
      tituloDiasVacacionesSobreesfuerzo:"",
      tituloDomicilioHabitual:"Domicilio Habitual",
      tituloDomicilioProvisional:"Domicilio Provisional",
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,
      
    };
  },
  methods: {
    copiarCuentaAlPortapapeles() {
      navigator.clipboard.writeText(this.editedItem.cuentaBancaria)
        .then(() => {
          this.mensajeCopiado = true;
        })
        .catch(err => {
          console.error('Error al copiar el número de cuenta: ', err);
        });
    },
    forceRerender() {
      this.componentKey += 1;  
    },
    guardarDatos() {
      if (this.validar()) {
        this.$emit("guardarDatos", this.editedItem);
      } else {
        this.gestionAvisos(
                "error",
                this.$t("tErrorAlert"),
                this.$t("tErrorCamposFormulario"),
                false,
                false
            );
      }
    },
    onlyForCurrency($event, item) {
      if (((item + "").includes(",") || (item + "").includes(".")) && (item.toString().length > 4)) {
          $event.preventDefault();
      }
    },
    cerrarDialogo() {
      this.dialogSave = false;
      this.elementos = [];
      this.rolSeleccionado = "";
      this.rolSeleccionadoCheck = [];
      this.search = "";
      this.$refs.form.reset();
      this.cerrar();
      this.forceRerender();
    },
    /**
     * Metodo que valida los requisitos
     */
    validar() {
      return this.$refs.form.validate();
    },
    guardarRolSelector() {
      this.$emit("guardarRolSelector", this.rolSeleccionado);
    },
    guardarRolesEmpleado(empleados) {
      this.$emit("guardarRolesEmpleado", empleados);
    },
    guardarRolSeleccionadoCheck() {
      this.$emit("guardarRolSeleccionadoCheck", this.rolSeleccionadoCheck);
    },
    /*Abrir el modal para seleccionar un cliente*/
    abrirSelectorCliente() {
      this.dialogListaClientes = true;
    },
    /*Cuando se cierra el dialogo de elegir un asignamos el cliente al ctContactos*/
    cerrarSelectorCliente() {
      this.dialogListaClientes = false;
    },
    verificarEmail(email){
      this.$emit("verificarEmailEmpleado", email);
    },
    guardarSelectorCliente(cliente) {
      this.dialogListaClientes = false;
      if (cliente != null) {
        this.editedItem.cliente = cliente;
        this.editedItem.idCliente = cliente.idCliente;
      } else {
        this.editedItem.cliente = null;
      }
      this.$refs.selectorClientes.selectedClient = [];
    },
    cerrarSelectorEmpleado() {
      this.dialogEmpleadoByPuestoSelector = false;
    },
    guardarSelectorEmpleado(empleado) {
      this.dialogEmpleadoByPuestoSelector = false;
      this.editedItem.empleadoTAM = empleado != null ? empleado : null;
    },
    cambioOficina() {
      this.revisarCPDAlmacenDesactivado = !(
        this.editedItem.idOficina === 1 || this.editedItem.idOficina === 0
      );
      if (this.editedItem.idOficina === 2) {
        this.editedItem.accesoCPD = false;
        this.editedItem.accesoAlmacen = false;
      }
    },
    onCopy: function (e) {
      alert(this.$t("mAccountNumberCopied") + ": " + e.text);
    },
    onError: function (e) {
      alert(this.$t("mFailCopyAccountNumber") + ": " + e.text);
    },
    getTitulosVacaciones() {
      let date = new Date();
      let year = date.getFullYear();
      let pastYear = year - 1;
      let nextYear = year + 1;
      this.tituloDiasVacacionesPresente = this.$t("lPendingDays") + " " + year;
      this.tituloDiasVacacionesPasadas = this.$t("lPendingDays") + " " + pastYear;
      this.tituloDiasVacacionesSobreesfuerzo= this.$t("lPendingOverexertionDays")+ " " + year;
      this.tituloDiasVacacionesFuturas = this.$t("lPendingDays") + " " + nextYear;
    },
    // Emite el evento  'update-fecha-alta-cia' cuando el usuario selecciona una fecha  con el valor de la fecha actualizada
    emitFechaAltaCia() {
      this.$emit('update-fecha-alta-cia', this.editedItem.fechaAltaCia);
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp() : ''
    },
  },
  watch: {
    diasVacacionesPresente(newValue) {
      if (newValue !== null) {
        this.editedItem.diasVacacionesPresente = newValue;
      }
    },
    //Observa cualquier cambio y actualiza editedItem.fechaAltaCia 
    'editedItem.fechaAltaCia': function(newVal) {
      this.editedItem.fechaAltaCia = newVal;
    }
  },
  computed: {
    isValidForm(){
      if (this.flagCliente){
          return !this.editedItem.nombre || !this.editedItem.pais
          /*|| !this.editedItem.email || !this.editedItem.codigoPostal || !this.editedItem.localidad || !this.editedItem.cif*/;
        }
      else if(this.flagCompania || this.flagContacto /*|| this.flagCliente*/){
        if (!this.flagCompania && !this.flagContacto){
          return !this.editedItem.pais || !this.editedItem.codigoPostal || !this.editedItem.localidad || !this.editedItem.cif;
        }
        else if (this.flagContacto){
          return !this.editedItem.telefono1 || !this.editedItem.departamento || !this.editedItem.cargo
        }
        return (!this.editedItem.cif || !this.editedItem.nombre);
      }
      else if (this.flagEmpleado){
          return !this.editedItem.nombre || !this.editedItem.primerApellido || !this.editedItem.idCiaEmpleado || !this.editedItem.idOficina || !this.editedItem.idUnidadEjecucion || !this.editedItem.idPuesto
        || !this.editedItem.horasSemanales || !this.editedItem.idCiaManager || !this.editedItem.email
        
      }
      else if (this.flagApellidos){
        if (!this.flagContacto && !this.flagEmpleado){
          return !this.editedItem.primerApellido || !this.editedItem.segundoApellido
        }
        return !this.editedItem.primerApellido
      }
      else if (this.flagVideo || this.flagDocumento){
        if (this.flagDocumento){
          return !this.editedItem.nombre || !this.editedItem.url
        }
        return !this.editedItem.nombre || !this.fechaPublicacionFormateada || !this.editedItem.idTipoVideo || !this.editedItem.descripcion || !this.editedItem.url
      }
      else if (this.flagEmailGenerico){
        return !this.editedItem.email
      }
      // else if (this.flagEmailFuture){
      //   return !this.editedItem.email
      // }
      else if (this.flagPuestos && this.flagNombre){
        return !this.editedItem.costeHora || !this.editedItem.fechaInicioAplicacion ||!this.editedItem.nombre
      }
      else if (this.flagUE && this.flagNombre){
        return !this.editedItem.idCiaDirector || !this.editedItem.nombre
      }
      else if (this.flagLN){
        return !this.editedItem.lineaNegocio || !this.editedItem.idUnidadEjecucion
      }
      else if (this.flagValor){
        return !this.editedItem.descripcion || !this.editedItem.tipo || !this.editedItem.clave || !this.editedItem.valor
      }
      else if(this.flagNombre){
        return !this.editedItem.nombre
      }
      else if (this.flagProbabilidad){
        return !this.editedItem.probabilidad
      }
      return false;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    pageTitle() {
      return this.$route.meta.title
    },
    iconNombre() {
      if (this.flagVideo) {
        return "mdi-video-outline";
      } else if (this.flagDocumento) {
        return "mdi-file-document-outline";
      } else return "mdi-text";
    },
    labelNombre() {
      if (this.flagCompromiso) {
        return this.$t("lCommitment");
      } else if (this.flagPuestos) {
        return this.$t("lPosition");
      } /*else if (this.flagLN) {
        return this.$t("tEditLineasNegocio");
      }*/ else return this.$t("lName");
    },
    colsNombre() {
      if (this.flagCliente || this.flagCompania || this.flagPuestos) {
        return "6";
      } else if (this.flagContacto || this.flagEmpleado) {
        return "3";
      } else return "12";
    },
    colsCif() {
      if (this.flagCliente) {
        return "3";
      } else if (this.flagCompania) {
        return "6";
      } else return "";
    },
    colsDireccion() {
      if (this.flagCliente || this.flagContacto) {
        return "6";
      } else if (this.flagCompania) {
        return "4";
      } else return "";
    },
    colsPais() {
      if (this.flagCliente || this.flagContacto) {
        return "3";
      } else if (this.flagCompania) {
        return "4";
      } else return "";
    },
    colsProvincia() {
      if (this.flagCliente || this.flagContacto) {
        return "3";
      } else if (this.flagCompania) {
        return "4";
      } else return "";
    },
    colsLocalidad() {
      if (this.flagCliente || this.flagContacto) {
        return "3";
      } else if (this.flagCompania) {
        return "4";
      } else return "";
    },
    colsCodigoPostal() {
      if (this.flagCliente || this.flagContacto) {
        return "3";
      } else if (this.flagCompania) {
        return "4";
      } else return "";
    },
    colsTelefono() {
      if (this.flagCliente || this.flagContacto) {
        return "3";
      } else if (this.flagCompania) {
        return "4";
      } else return "";
    },
    colsDescripcion() {
      if (this.flagValor) {
        return "6";
      } else return "";
    },
    colsType() {
      if (this.flagValor) {
        return "6";
      } else return "";
    },
    colsKey() {
      if (this.flagValor) {
        return "6";
      } else return "";
    },
    colsValue() {
      if (this.flagValor) {
        return "6";
      } else return "";
    },
  },
  mounted() {
    this.getTitulosVacaciones();
  },
};
</script>
<style>
  .v-date-picker-table .v-btn {
    padding: 4px 8px !important;
  }
  .green-text{
    color:greenyellow
  }
  .email-status {
    margin-top: -20px;
    display: block;
    font-size: 0.75rem; 
  }
  .v-date-picker-table .v-btn:hover {
    background-color: transparent !important;
    box-shadow: none !important;
    padding: 4px 8px !important;
  }
</style>