<template>
  <div>
    <load-spinner :dialogLoadSpinner="dialogLoadSpinner"
                  :message="message"
    />
    <dialog-avisos
        ref="modalDialog"
        :string="stringAviso"
        :title="titleAviso"
        :flag-button-yes-or-no="buttonYesOrNo"
        :icon="icon"
        :persistent="isPersistent"
    >
    </dialog-avisos>
    <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle"
            v-if="(domProvisional.nombreVia !== null && this.tabs === 1) || (domHabitual.nombreVia !== null && this.tabs !== 1)">
      <v-row class="mt-5 mb-5 ml-0">
        <div v-if="pageTitle"><h2>{{ this.tabs === 1 ? 'Domicilio Provisional' : 'Domicilio Habitual' }}</h2></div>
      </v-row>
      <v-row class="mt-5 mb-5 ml-0">
        <v-col cols="3">
          <span class="font-weight-bold mr-3">{{ $t('lAddressType') }}:</span>
          <span>{{ this.tabs === 1 ? domProvisional.tipoVia : domHabitual.tipoVia }}</span>
        </v-col>
        <v-col cols="3">
          <span class="font-weight-bold mr-3">{{ $t('lAddressName') }}:</span>
          <span>{{ this.tabs === 1 ? domProvisional.nombreVia : domHabitual.nombreVia }}</span>
        </v-col>
      </v-row>
      <v-row class="mt-5 mb-5 ml-0">
        <v-col cols="3">
          <span class="font-weight-bold mr-3">{{ $t('lAddressBlock') }}:</span>
          <span>{{ this.tabs === 1 ? domProvisional.bloque : domHabitual.bloque }}</span>
        </v-col>
        <v-col cols="3">
          <span class="font-weight-bold mr-3">{{ $t('lAddressStair') }}:</span>
          <span>{{ this.tabs === 1 ? domProvisional.escalera : domHabitual.escalera }}</span>
        </v-col>
        <v-col cols="3">
          <span class="font-weight-bold mr-3">{{ $t('lAddressFloor') }}:</span>
          <span>{{ this.tabs === 1 ? domProvisional.piso : domHabitual.piso }}</span>
        </v-col>
        <v-col cols="3">
          <span class="font-weight-bold mr-3">{{ $t('lAddressDoor') }}:</span>
          <span>{{ this.tabs === 1 ? domProvisional.puerta : domHabitual.puerta }}</span>
        </v-col>
      </v-row>
      <v-row class="mt-5" :class="this.tabs === 1 ? 'mb-5' : ''">
        <v-col cols="3">
          <span class="font-weight-bold mr-3">{{ $t('lCountryCode') }}:</span>
          <span>{{ this.tabs === 1 ? domProvisional.codigoPostal : domHabitual.codigoPostal }}</span>
        </v-col>
        <v-col cols="3">
          <span class="font-weight-bold mr-3">{{ $t('lCountry') }}:</span>
          <span>{{ this.tabs === 1 ? this.getPais(domProvisional.idPais) : this.getPais(domHabitual.idPais) }}</span>
        </v-col>
        <v-col cols="3">
          <span class="font-weight-bold mr-3">{{ $t('lProvince') }}:</span>
          <span>{{
              this.tabs === 1 ? this.getProvincia(domProvisional.idProvincia) : this.getProvincia(domHabitual.idProvincia)
            }}</span>
        </v-col>
        <v-col cols="3">
          <span class="font-weight-bold mr-3">{{ $t('lCity') }}:</span>
          <span>{{ this.tabs === 1 ? domProvisional.localidad : domHabitual.localidad }}</span>
        </v-col>
      </v-row>

      <v-row class="mt-5" v-if="this.tabs === 1">
        <v-col cols="3">
          <span class="font-weight-bold mr-3">Fecha Inicio:</span>
          <span>{{ cambiarFormatoFecha(domProvisional.fechaInicio) }}</span>
        </v-col>
        <v-col cols="3">
          <span class="font-weight-bold mr-3">Fecha Fin:</span>
          <span>{{ cambiarFormatoFecha(domProvisional.fechaFin) }}</span>
        </v-col>
      </v-row>

    </v-card>
    <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle pb-7">
      <v-row class="mt-5 mb-5 ml-0">
        <div v-if="pageTitle"><h2>{{ this.pageTitle }}</h2></div>
      </v-row>
      <!-- Form para mostrar y actualizar el domHabitual Habitual -->


      <v-tabs v-model="tabs"
              hide-slider
              background-color="background1"
              active-class="active-tab"
              class="rounded-lg"
              :centered="true"
              center-active
              
      >
        <v-tab @click="showDomHabitual">
          {{ $t("tCurrentAddress") }}
        </v-tab>
        <v-tab @click="showDomProvisional">
          {{ $t("tProvisionalAddress") }}
        </v-tab>

      </v-tabs>


      <v-tabs-items v-model="tabs">
        <!-- FORMULARIO DOMICILIO HABITUAL -->
        <v-tab-item>
          <v-form ref="formDomHabitual" lazy-validation>
            <v-card flat elevation="0" color="background3" class="rounded-xl">
              <v-card-text class="px-0 pb-0">
                <v-row class="mt-1">
                  <!-- Tipo via -->
                  <v-col cols="12" md="3" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedHabitual.tipoVia"
                        :rules="[rules.validations.required]"
                        :placeholder="$t('lRequiredPlaceholder')"
                        counter="20"
                        :maxlength="20"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressType') }}
                        <span class="red-text">*</span>
                      </div>
                    </template>
                  </v-text-field>
                  </v-col>
                  <!-- Nombre vía -->
                  <v-col cols="12" md="9" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedHabitual.nombreVia"
                        :rules="[rules.validations.required]"
                        :placeholder="$t('lRequiredPlaceholder')"
                        counter="70"
                        :maxlength="70"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressName') }}
                        <span class="red-text">*</span>
                      </div>
                    </template>
                  </v-text-field>
                  </v-col>
                </v-row>
                <v-row>
                  <!-- Bloque -->
                  <v-col cols="12" md="2" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedHabitual.bloque"
                        counter="10"
                        :maxlength="10"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressBlock') }}
                      </div>
                    </template>
                  </v-text-field>
                  </v-col>
                  <!-- Escalera -->
                  <v-col cols="12" md="2" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedHabitual.escalera"
                        counter="10"
                        :maxlength="10"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressStair') }}
                      </div>
                    </template>
                  </v-text-field>

                  </v-col>
                  <!-- Piso -->
                  <v-col cols="12" md="2" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedHabitual.piso"
                        :placeholder="$t('lAddressFloorNumber')"
                        counter="10"
                        :maxlength="10"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressFloor') }}
                      </div>
                    </template>
                  </v-text-field>
                  </v-col>
                  
                  <!-- Puerta -->
                  <v-col cols="12" md="2" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedHabitual.puerta"
                        :placeholder="$t('lAddressDoorLetter')"
                        counter="10"
                        :maxlength="10"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressDoor') }}
                      </div>
                    </template>
                  </v-text-field>
                  </v-col>
                
                  <!-- Codigo Postal -->
                  <v-col cols="12" md="4" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedHabitual.codigoPostal"
                        :rules="[rules.validations.required, rules.validations.numeric]"
                        :placeholder="$t('lRequiredPlaceholder')"
                        counter="32"
                        :maxlength="32"
                        append-icon="mdi-mailbox-up-outline"
                        type="text"
                    >
                      <template v-slot:label>
                        <div>
                          {{ $t('lPostalCode') }}
                          <span class="red-text">*</span>
                        </div>
                      </template>
                    </v-text-field>
                  </v-col>
                </v-row>
                
                <v-row>
                  <!-- Pais -->
                  <v-col cols="12" md="4" sm="6">
                    <v-autocomplete
                        outlined
                        class="text-field-class"
                        item-text="nombre"
                        item-value="idPais"
                        v-model="editedHabitual.idPais" :placeholder="$t('lRequiredPlaceholder')"
                        :items="paises"
                        :rules="[rules.validations.required]"
                        append-icon="mdi-map-marker-outline"
                        @change="editedHabitual.idPais !== 79 ? editedHabitual.idProvincia = 1: editedHabitual.idProvincia"
                    >
                      <template v-slot:label>
                        <div>
                          {{ $t('lCountry') }}
                          <span class="red-text">*</span>
                        </div>
                      </template>
                    </v-autocomplete>
                  </v-col>
                  <!-- Provincia -->
                  <v-col cols="12" md="4" sm="6">
                    <v-autocomplete
                        outlined
                        class="text-field-class"
                        item-text="nombre"
                        item-value="idProvincia"
                        v-model="editedHabitual.idProvincia"
                        :items="provincias"
                        :rules="[rules.validations.required]"
                        :placeholder="$t('lRequiredPlaceholder')"
                        append-icon="mdi-map-marker-outline"
                        :disabled="editedHabitual.idPais == null || editedHabitual.idPais !== 79"
                    >
                      <template v-slot:label>
                        <div>
                          {{ $t('lProvince') }}
                        </div>
                      </template>
                    </v-autocomplete>
                  </v-col>
                  <!-- Localidad -->
                  <v-col cols="12" md="4" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedHabitual.localidad"
                        :rules="[rules.validations.required, rules.validations.alphanumericPlus]"
                        :placeholder="$t('lRequiredPlaceholder')"
                        counter="50"
                        :maxlength="50"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                      <template v-slot:label>
                        <div>
                          {{ $t('lCity') }}
                          <span class="red-text">*</span>
                        </div>
                      </template>
                    </v-text-field>
                  </v-col>
                </v-row>
              </v-card-text>
            </v-card>
          </v-form>
        </v-tab-item>

        <!-- FORMULARIO DOMICILIO PROVISIONAL -->
        <v-tab-item>
          <v-form ref="formDomProvisional" lazy-validation>
            <v-card flat elevation="0" color="background3" class="rounded-xl">
              <v-card-text class="px-0 pb-0">
                <v-row class="mt-1">
                  <!-- Tipo via -->
                  <v-col cols="12" md="3" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedProvisonal.tipoVia"
                        :rules="[rules.validations.required]"
                        :placeholder="$t('lRequiredPlaceholder')"
                        counter="20"
                        :maxlength="20"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressType') }}
                        <span class="red-text">*</span>
                      </div>
                    </template>
                  </v-text-field>
                  </v-col>
                  <!-- Nombre vía -->
                  <v-col cols="12" md="9" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedProvisonal.nombreVia"
                        :rules="[rules.validations.required]"
                        :placeholder="$t('lRequiredPlaceholder')"
                        counter="70"
                        :maxlength="70"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressName') }}
                        <span class="red-text">*</span>
                      </div>
                    </template>
                  </v-text-field>
                  </v-col>
                </v-row>
                <v-row>
                  <!-- Bloque -->
                  <v-col cols="12" md="2" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedProvisonal.bloque"
                        counter="10"
                        :maxlength="10"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressBlock') }}
                      </div>
                    </template>
                  </v-text-field>
                  </v-col>
                  <!-- Escalera -->
                  <v-col cols="12" md="2" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedProvisonal.escalera"
                        counter="10"
                        :maxlength="10"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressStair') }}
                      </div>
                    </template>
                  </v-text-field>

                  </v-col>
                  <!-- Piso -->
                  <v-col cols="12" md="2" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedProvisonal.piso"
                        :placeholder="$t('lAddressFloorNumber')"
                        counter="10"
                        :maxlength="10"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressFloor') }}
                      </div>
                    </template>
                  </v-text-field>
                  </v-col>
                  
                  <!-- Puerta -->
                  <v-col cols="12" md="2" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedProvisonal.puerta"
                        :placeholder="$t('lAddressDoorLetter')"
                        counter="10"
                        :maxlength="10"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                    <template v-slot:label>
                      <div>
                        {{ $t('lAddressDoor') }}
                      </div>
                    </template>
                  </v-text-field>
                  </v-col>
                  <!-- Codigo Postal -->
                  <v-col cols="12" md="4" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedProvisonal.codigoPostal"
                        :rules="[rules.validations.required, rules.validations.numeric]"
                        counter="32"
                        :maxlength="32"
                        append-icon="mdi-mailbox-up-outline"
                        type="text"
                    >
                      <template v-slot:label>
                        <div>
                          {{ $t('lPostalCode') }}
                          <span class="red-text">*</span>
                        </div>
                      </template>
                    </v-text-field>
                  </v-col>
                </v-row>
                <v-row>
                  <!-- Pais -->
                  <v-col cols="12" md="4" sm="6">
                    <v-autocomplete
                        outlined
                        class="text-field-class "
                        item-text="nombre"
                        item-value="idPais"
                        v-model="editedProvisonal.idPais"
                        :items="paises"
                        :rules="[rules.validations.required]"
                        append-icon="mdi-map-marker-outline"
                        @change="editedProvisonal.idPais !== 79 ? editedProvisonal.idProvincia = 1: editedProvisonal.idProvincia"
                    >
                      <template v-slot:label>
                        <div>
                          {{ $t('lCountry') }}
                          <span class="red-text">*</span>
                        </div>
                      </template>
                    </v-autocomplete>
                  </v-col>
                  <!-- Provincia -->
                  <v-col cols="12" md="4" sm="6">
                    <v-autocomplete
                        outlined
                        class="text-field-class"
                        item-text="nombre"
                        item-value="idProvincia"
                        v-model="editedProvisonal.idProvincia"
                        :items="provincias"
                        :rules="[rules.validations.required]"
                        append-icon="mdi-map-marker-outline"
                        :disabled="editedProvisonal.idPais == null || editedProvisonal.idPais !== 79"
                    >
                      <template v-slot:label>
                        <div>
                          {{ $t('lProvince') }}
                        </div>
                      </template>
                    </v-autocomplete>
                  </v-col>
                  <!-- Localidad -->
                  <v-col cols="12" md="4" sm="6">
                    <v-text-field
                        outlined
                        class="text-field-class"
                        v-model.trim="editedProvisonal.localidad"
                        :rules="[rules.validations.required, rules.validations.alphanumericPlus]"
                        counter="50"
                        :maxlength="50"
                        append-icon="mdi-map-marker-outline"
                        type="text"
                    >
                      <template v-slot:label>
                        <div>
                          {{ $t('lCity') }}
                          <span class="red-text">*</span>
                        </div>
                      </template>
                    </v-text-field>
                  </v-col>
                </v-row>
                <v-row>
                  <!-- Fecha Inicio Estancia -->
                  <v-col cols="12" md="3" sm="6">
                    <v-menu
                        ref="menuFechaInicio"
                        v-model="modalInit"
                        :close-on-content-click="false"
                        transition="scale-transition"
                        offset-y
                        min-width="350px"
                    >
                      <template v-slot:activator="{ on, attrs }">
                        <v-text-field
                            outlined
                            class="text-field-class"
                            :value="setSeparatorToDatePickerDays(editedProvisonal.fechaInicio)"
                            :rules="[rules.validations.required]"
                            append-icon="mdi-calendar-month"
                            @click:append="on.click"
                            readonly
                            v-bind="attrs"
                            v-on="on"
                        >
                          <template v-slot:label>
                            <div>
                              {{ $t('lStartDateShort') }}
                              <span class="red-text">*</span>
                            </div>
                          </template>
                        </v-text-field>
                      </template>
                      <v-date-picker
                          @input="modalInit = false"
                          v-model="editedProvisonal.fechaInicio"
                          :max="editedProvisonal.fechaFin"
                          first-day-of-week="1"
                          width="350px"
                          locale="es-ES"
                          clearable=true
                      >
                      </v-date-picker>
                    </v-menu>
                  </v-col>
                  <!-- Fecha Fin Estancia -->
                  <v-col cols="12" md="3" sm="6">
                    <v-menu
                        ref="menuFechaFin"
                        v-model="modalFin"
                        :close-on-content-click="false"
                        transition="scale-transition"
                        offset-y
                        min-width="350px"
                    >
                      <template v-slot:activator="{ on, attrs }">
                        <v-text-field
                            outlined
                            class="text-field-class"
                            :value="setSeparatorToDatePickerDays(editedProvisonal.fechaFin)"
                            :rules="[rules.validations.required]"
                            append-icon="mdi-calendar-month"
                            @click:append="on.click"
                            clearable
                            :disabled="!editedProvisonal.fechaInicio"
                            readonly
                            v-bind="attrs"
                            v-on="on"    
                        >
                        <template v-slot:label>
                            <div>
                              {{ $t('lEndDate') }}
                              <span class="red-text">*</span>
                            </div>
                          </template>
                      </v-text-field>
                      </template>
                      <v-date-picker
                          @input="modalFin = false"
                          v-model="editedProvisonal.fechaFin"
                          :min="editedProvisonal.fechaInicio"
                          width="350px"
                          first-day-of-week="1"
                          locale="es-ES"
                          clearable=true
                      >  
                      </v-date-picker>
                    </v-menu>
                  </v-col>
                </v-row>
              </v-card-text>
            </v-card>
          </v-form>
        </v-tab-item>
      </v-tabs-items>

      <v-row class="mt-1 justificacion-botonera">
        <v-btn class="mr-2" color="primary" @click="resetAmbos">{{ $t('bReset') }}</v-btn>
        <v-btn class="mr-2" color="primary" :disabled="tabs == 1 ? !editedProvisonal.tipoVia || !editedProvisonal.nombreVia || !editedProvisonal.codigoPostal || 
        !editedProvisonal.idPais || !editedProvisonal.localidad || !editedProvisonal.fechaInicio || !editedProvisonal.fechaFin
        : !editedHabitual.tipoVia || !editedHabitual.nombreVia || !editedHabitual.codigoPostal || 
        !editedHabitual.idPais || !editedHabitual.localidad" @click="validateForm">{{ $t('bSave') }}</v-btn>
      </v-row>
    </v-card>
  </div>
</template>

<script>
import validations from "@/mixins/validations";
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service";
import {solicitudCambioDomicilio} from "@/services/solicitudes/solicitudCambioDomicilio";
import dateFormatting from "../../mixins/dateFormatting";
import dialogAvisos from "@/components/Avisos/Dialog";
import LoadSpinner from '../../components/LoadSpinner.vue'

const DOMICILIO_HABITUAL = 0
const DOMICILIO_PROVISIONAL = 1

export default {
  mixins: [dateFormatting],
  components: {
    LoadSpinner,
    dialogAvisos
  },
  data() {
    return {
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      buttonYesOrNo: false,
      isPersistent: false,

      modalInit: false,
      modalFin: false,

      tabs: null,
      tabItems: [
        this.$t('tCurrentAddress'),
        this.$t('tProvisionalAddress'),
      ],
      rules: {
        validations: validations,
        length20ValidationMax: value => {
          return (!value || (value) && (value.length <= 20)) || this.$t('lMaxLength20')
        },
        length100ValidationMax: value => {
          return (!value || (value) && (value.length <= 100)) || this.$t('lMaxLength100')
        },
      },
      idCiaEmpleado: -1,
      paises: [],
      provincias: [],

      editedHabitual: {
        idDomicilio: null,
        idCiaEmpleado: null,
        tipoVia:null,
        nombreVia:null,
        bloque:null,
        escalera:null,
        piso:null,
        puerta:null,
        codigoPostal: null,
        fechaInicio: null,
        fechaFin: null,
        idPais: null,
        idProvincia: null,
        idTipoDomicilio: 1,
        localidad: null,
      },
      domHabitual: {
        idDomicilio: null,
        idCiaEmpleado: null,
        tipoVia:null,
        nombreVia:null,
        bloque:null,
        escalera:null,
        piso:null,
        puerta:null,
        codigoPostal: null,
        fechaInicio: null,
        fechaFin: null,
        idPais: null,
        idProvincia: null,
        idTipoDomicilio: 1,
        localidad: null,
      },

      editedProvisonal: {
        idDomicilio: null,
        idCiaEmpleado: null,
        tipoVia:null,
        nombreVia:null,
        bloque:null,
        escalera:null,
        piso:null,
        puerta:null,
        codigoPostal: null,
        fechaInicio: null,
        fechaFin: null,
        idPais: null,
        idProvincia: null,
        idTipoDomicilio: 2,
        localidad: null,
      },
      domProvisional: {
        idDomicilio: null,
        idCiaEmpleado: null,
        tipoVia:null,
        nombreVia:null,
        bloque:null,
        escalera:null,
        piso:null,
        puerta:null,
        codigoPostal: null,
        fechaInicio: null,
        fechaFin: null,
        idPais: null,
        idProvincia: null,
        idTipoDomicilio: 2,
        localidad: null,
      },
      dialogLoadSpinner: false,
      message: '',
    }
  },

  methods: {
    cambiarFormatoFecha(fecha) {
      // Divide la fecha en partes (Año, Mes, Día)
      if(fecha != null){
        let partes = fecha.split("-");
      
      // Reorganiza las partes en el formato DD-MM-AAAA
      let nuevaFecha = `${partes[2]}-${partes[1]}-${partes[0]}`;
      
      return nuevaFecha;
      }
      
    },

    getPais(idPais) {
      if (this.paises.length === 0) return ''
      const pais = this.paises.find(element => element.idPais === idPais)
      return pais.nombre
    },
    getProvincia(idProvincia) {
      if (this.provincias.length === 0) return ''
      const provincia = this.provincias.find(element => element.idProvincia === idProvincia)
      return provincia.nombre
    },
    activaSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivaSpinner() {
      this.dialogLoadSpinner = false
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons

      !this.buttonYesOrNo ?
          this.$refs.modalDialog.popUp() : ''
    },
    getUserLogged() {
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.getDomicilios()
    },
    retrieveUbicaciones() {
      ubicacionesService.getUbicaciones()
          .then((response) => {
            this.paises = response.data.paisesList
            this.provincias = response.data.provinciasList
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    showDomHabitual() {
      this.resetDomProvisional()
      //this.$refs.formDomProvisional.reset()
      /*
      if (JSON.stringify(this.editedProvisonal) !== JSON.stringify(this.domProvisional)  && this.$refs.formDomProvisional.validate()) {
        this.gestionAvisos('question', this.$t('tSaveChanges'), this.$t('lSaveChanges'), true, true)
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              if (result.isConfirmed && this.$refs.formDomProvisional.validate()) {
                this.saveDomicilio(this.editedProvisonal)
              } else if (result.isDenied) {
                Object.assign(this.editedProvisonal, this.domProvisional)
              }
            })
        Object.assign(this.editedHabitual, this.domHabitual)
      }else{
        this.$refs.formDomProvisional.reset()
      }

       */
    },
    showDomProvisional() {
      this.resetDomHabitual()
      //this.$refs.formDomHabitual.reset()
      /*
      if (JSON.stringify(this.editedHabitual) !== JSON.stringify(this.domHabitual) && this.$refs.formDomHabitual.validate()) {
        this.gestionAvisos('question', this.$t('tSaveChanges'), this.$t('lSaveChanges'), true, true)
        this.$refs.modalDialog.popUpPromise()
            .then((result) => {
              if (result.isConfirmed && this.$refs.formDomHabitual.validate()) {
                this.$refs.formDomHabitual.reset()
                this.saveDomicilio(this.editedHabitual)
              } else if (result.isDenied) {
                Object.assign(this.editedHabitual, this.domHabitual)
              }
            })
        Object.assign(this.editedProvisonal, this.domProvisional)
      }else{
        this.$refs.formDomHabitual.reset()
      }

       */
    },
    getDomicilios() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      solicitudCambioDomicilio.retrieveDomicilioHabitual(this.idCiaEmpleado,userLogged)
          .then((response) => {
            if (response.data !== "") {
              this.domHabitual = response.data
              Object.assign(this.editedHabitual, this.domHabitual)
              this.resetDomHabitual()
            }
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })

      solicitudCambioDomicilio.retrieveDomicilioProvisional(this.idCiaEmpleado,userLogged)
          .then((response) => {
            if (response.data !== "") {
              this.domProvisional = response.data
              Object.assign(this.editedProvisonal, this.domProvisional)
              this.resetDomProvisional()
            }
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })

      this.dialogLoadSpinner = false
    },
    validateForm() {
      if (this.tabs === DOMICILIO_HABITUAL && this.$refs.formDomHabitual.validate()) {
        if (JSON.stringify(this.editedHabitual) === JSON.stringify(this.domHabitual)) {
          this.gestionAvisos('warning', this.$t("tInfoAlert"), this.$t("lNoChangesAlert"), false, false)
        } else {
          this.saveDomicilio(this.editedHabitual)
        }
      } else if (this.tabs === DOMICILIO_PROVISIONAL && this.$refs.formDomProvisional.validate()) {
        if (JSON.stringify(this.editedProvisonal) === JSON.stringify(this.domProvisional)) {
          this.gestionAvisos('warning', this.$t("tInfoAlert"), this.$t("lNoChangesAlert"), false, false)
        } else {
          this.saveDomicilio(this.editedProvisonal)
        }
      }
    },

    saveDomicilio(domicilio) {
      this.message = this.$t('lOnlySaving')
      this.activaSpinner()
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      if (domicilio.idCiaEmpleado === null) {
        domicilio.idCiaEmpleado = this.idCiaEmpleado
        domicilio.idCiaUsuarioAlta = this.idCiaEmpleado
        solicitudCambioDomicilio.createDomicilio(domicilio,userLogged)
            .then(() => {
              this.getDomicilios()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAddress'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivaSpinner()
            })
      } else {
        solicitudCambioDomicilio.updateDomicilio(domicilio,userLogged)
            .then(() => {
              this.getDomicilios()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAddress'), false, false)
            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(() => {
              this.desactivaSpinner()
            })
      }

      this.resetDomHabitual()
      this.resetDomProvisional()


    },
    resetAmbos(){
      this.resetDomHabitual()
      this.resetDomProvisional()
    },
    resetDomHabitual() {
      for (let i in this.editedHabitual) {
        delete this.editedHabitual[i]
      }
      this.editedHabitual.idDomicilio = this.domHabitual.idDomicilio
      this.editedHabitual.idTipoDomicilio = this.domHabitual.idTipoDomicilio
      
      if(this.domHabitual.nombreVia === null){
        this.editedHabitual.idCiaEmpleado = null
      }
      this.$refs.formDomHabitual.reset()
    },
    resetDomProvisional() {
      for (let i in this.editedProvisonal) {
        delete this.editedProvisonal[i]
      }
      this.editedProvisonal.idDomicilio = this.domProvisional.idDomicilio
      this.editedProvisonal.idTipoDomicilio = this.domProvisional.idTipoDomicilio
      
      if(this.domProvisional.nombreVia === null){
        this.editedProvisonal.idCiaEmpleado = null
      }

      if (this.$refs.formDomProvisional !== undefined) {
        this.$refs.formDomProvisional.reset()
      }
    }
  },

  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
  },

  mounted() {
    this.getUserLogged()
    this.retrieveUbicaciones()
  }
}
</script>

<style>

.v-date-picker-table .v-btn {
  padding: 4px 8px !important; /* Ajusta el padding para reducir el tamaño */
}

.v-date-picker-table .v-btn:hover {
  background-color: transparent !important; /* Elimina el fondo en hover */
  box-shadow: none !important; /* Evita que haya sombra en hover */
  padding: 4px 8px !important; /* Mantiene el padding reducido en hover */
}


</style>


