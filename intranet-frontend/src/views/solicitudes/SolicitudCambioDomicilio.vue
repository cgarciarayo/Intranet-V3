<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>

    <div class="ma-5" >
      <v-card tile elevation="4">
        <!-- Form para mostrar y actualizar el domHabitual Habitual -->
        <template>
          <v-tabs v-model="tabs" centered  >
            <v-tab @click="showDomHabitual">
              {{$t('tCurrentAddress')}}
            </v-tab>
            <v-tab @click="showDomProvisional">
              {{$t('tProvisionalAddress')}}
            </v-tab>
          </v-tabs>
        </template>


          <v-form ref="formDom" :disabled="!editForm" lazy-validation>
            <v-card flat>
              <v-card-text>
                <v-container>

                  <v-row >
                    <!-- Direccion -->
                    <v-col cols="12">
                      <v-text-field
                          v-model.trim="editedDomicilio.direccion"
                          :rules="[rules.validations.required, rules.length100ValidationMax]"
                          :label="$t('lAddress')"
                          counter="100"
                          :maxlength="100"
                          append-icon="mdi-map-marker-outline"
                          type="text"
                      ></v-text-field>
                    </v-col>
                  </v-row>

                  <v-row>
                    <!-- Codigo Postal -->
                    <v-col cols="4">
                      <v-text-field
                          v-model.trim="editedDomicilio.codigoPostal"
                          :rules="[rules.validations.required]"
                          :label="$t('lPostalCode')"
                          counter="32"
                          :maxlength="32"
                          append-icon="mdi-mailbox-up-outline"
                          type="text"
                      ></v-text-field>
                    </v-col>
                    <!-- Fecha Inicio Estancia -->
                    <v-col cols="4">
                      <v-menu
                          class="px-4 ma-4"
                          ref="menuFechaInicio"
                          v-model="modalInit"
                          :close-on-content-click="false"
                          :return-value.sync="editedDomicilio.fechaInicio"
                          transition="scale-transition"
                          offset-y
                      >
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field
                              v-model="editedDomicilio.fechaInicio"
                              :rules="[rules.validations.required]"
                              append-icon="mdi-calendar-month"
                              :label="$t('lInitialDate')"
                              readonly
                              v-bind="attrs"
                              v-on="on"
                          ></v-text-field>
                        </template>
                        <v-date-picker
                            v-if="modalInit"
                            v-model="editedDomicilio.fechaInicio"
                            :max="editedDomicilio.fechaFin"
                            width="300"
                            locale="es-ES"
                        >
                          <v-spacer></v-spacer>
                          <v-btn text color="primary" @click="modalInit = false">{{ $t('bCancel') }}</v-btn>
                          <v-btn text color="primary" @click="$refs.menuFechaInicio.save(editedDomicilio.fechaInicio)">{{ $t('bSave') }}</v-btn>
                        </v-date-picker>
                      </v-menu>
                    </v-col>
                    <!-- Fecha Fin Estancia -->
                    <v-col cols="4">
                      <v-menu
                          class="px-4 ma-4"
                          ref="menuFechaFin"
                          v-model="modalFin"
                          :close-on-content-click="false"
                          :return-value.sync="editedDomicilio.fechaFin"
                          transition="scale-transition"
                          offset-y
                      >
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field
                              v-model="editedDomicilio.fechaFin"
                              append-icon="mdi-calendar-month"
                              :label="$t('lEndDate')"
                              :disabled="!editedDomicilio.fechaInicio"
                              readonly
                              v-bind="attrs"
                              v-on="on"
                          ></v-text-field>
                        </template>
                        <v-date-picker
                            v-if="modalFin"
                            v-model="editedDomicilio.fechaFin"
                            :min="editedDomicilio.fechaInicio"
                            width="300"
                            locale="es-ES"
                        >
                          <v-spacer></v-spacer>
                          <v-btn text color="primary" @click="modalFin = false">{{ $t('bCancel') }}</v-btn>
                          <v-btn text color="primary" @click="$refs.menuFechaFin.save(editedDomicilio.fechaFin)">{{ $t('bSave') }}</v-btn>
                        </v-date-picker>
                      </v-menu>
                    </v-col>
                  </v-row>

                  <v-row>
                    <!-- Pais -->
                    <v-col cols="4">
                      <v-autocomplete
                          item-text="nombre"
                          item-value="idPais"
                          v-model="editedDomicilio.idPais"
                          :items="paises"
                          :rules="[rules.validations.required]"
                          :label="$t('lCountry')"
                          append-icon="mdi-map-marker-outline"
                          @change="editedDomicilio.idPais !== 79 ? editedDomicilio.idProvincia = 1: editedDomicilio.idProvincia"
                      ></v-autocomplete>
                    </v-col>
                    <!-- Provincia -->
                    <v-col cols="4">
                      <v-autocomplete
                          item-text="nombre"
                          item-value="idProvincia"
                          v-model="editedDomicilio.idProvincia"
                          :items="provincias"
                          :rules="[rules.validations.required]"
                          :label="$t('lProvince')"
                          append-icon="mdi-map-marker-outline"
                          :disabled="editedDomicilio.idPais == null || editedDomicilio.idPais !== 79"
                      ></v-autocomplete>
                    </v-col>
                    <!-- Localidad -->
                    <v-col cols="4">
                      <v-text-field
                          v-model.trim="editedDomicilio.localidad"
                          :rules="[rules.validations.required, rules.length20ValidationMax]"
                          :label="$t('lCity')"
                          counter="20"
                          :maxlength="20"
                          append-icon="mdi-map-marker-outline"
                          type="text"
                      ></v-text-field>
                    </v-col>
                  </v-row>
                </v-container>
              </v-card-text>

              <v-card-actions>
                <v-spacer></v-spacer>
                <v-btn v-show="!editForm" color="primary" @click="editForm = !editForm" >{{ $t('ttEdit') }}</v-btn>
                <v-btn v-show="editForm" color="secondary" @click="cancelForm" >{{ $t('bCancel') }}</v-btn>
                <v-btn v-show="editForm" color="primary" @click="saveDomicilio" >{{ $t('bSave') }}</v-btn>
              </v-card-actions>

            </v-card>
          </v-form>

      </v-card>

    </div>
  </div>
</template>

<script>
import validations from '@/mixins/validations'
import {gestionarAvisos,gestionarErrores} from '@/mixins/gestionAvisos.js'
import {ubicacionesService} from "@/services/mantenimiento/ubicaciones.service";
import { empleadosService } from '@/services/mantenimiento/empleados.service'
import {solicitudCambioDomicilio} from "@/services/solicitudes/solicitudCambioDomicilio";

const DOMICILIO_HABITUAL = 0
const DOMICILIO_PROVISIONAL = 1

export default {
  data () {
    return {
      modalInit: false,
      modalFin: false,

      editForm: false,
      tabs: null,
      tab: null,
      tabItems: [
        this.$t('tCurrentAddress'),
        this.$t('tProvisionalAddress'),
      ],
      rules: {
        validations: validations,
        length32ValidationMax: value => {
          return (!value || (value) && (value.length <= 32)) || this.$t('lMaxLength32')
        },
        length20ValidationMax: value => {
          return (!value || (value) && (value.length <= 20)) ||  this.$t('lMaxLength20')
        },
        length100ValidationMax: value => {
          return (!value || (value) && (value.length <= 100)) || this.$t('lMaxLength100')
        },
      },
      idCiaEmpleado: -1,
      paises: [],
      provincias: [],
      editedDomicilio: {
        idDomicilio: null,
        idCiaEmpleado: null,
        direccion: null,
        codigoPostal: null,
        localidad: null,
        idProvincia: null,
        idPais: null,
        fechaInicio: null,
        fechaFin: null,
        idTipoDomicilio: null,
        fechaAlta: null,
        idCiaUsuarioAlta: null,
        fechaModi: null,
        idCiaUsuarioModi: null,
      },
      domHabitual: {
        idDomicilio: null,
        idCiaEmpleado: null,
        direccion: null,
        codigoPostal: null,
        localidad: null,
        idProvincia: null,
        idPais: null,
        fechaInicio: null,
        fechaFin: null,
        idTipoDomicilio: 1,
        fechaAlta: null,
        idCiaUsuarioAlta: null,
        fechaModi: null,
        idCiaUsuarioModi: null,
      },
      domProvisional: {
        idDomicilio: null,
        idCiaEmpleado: null,
        direccion: null,
        codigoPostal: null,
        localidad: null,
        idProvincia: null,
        idPais: null,
        fechaInicio: null,
        fechaFin: null,
        idTipoDomicilio: 2,
        fechaAlta: null,
        idCiaUsuarioAlta: null,
        fechaModi: null,
        idCiaUsuarioModi: null,
      },
      isValid: true,
      overlay: false
    }
  },

  methods: {
    getUserLogged() {
      empleadosService.getUserLoggedIn()
          .then((response) => {
            this.idCiaEmpleado = response.data.idCiaEmpleado
            this.getDomicilios()

          })
    },

    retrieveUbicaciones() {
      ubicacionesService.getUbicaciones()
          .then((response) => {
            this.paises = response.data.paisesList
            this.provincias = response.data.provinciasList
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    showDomHabitual(){
      this.editForm = false
      this.$refs.formDom.resetValidation()
      Object.assign(this.editedDomicilio,this.domHabitual)
    },

    showDomProvisional(){
      this.editForm = false
      this.$refs.formDom.resetValidation()
      Object.assign(this.editedDomicilio,this.domProvisional)
    },

    cancelForm() {
      this.editForm = false
      this.$refs.formDom.resetValidation()
      if(this.tabs === DOMICILIO_HABITUAL)
        Object.assign(this.editedDomicilio,this.domHabitual)
      else if(this.tabs === DOMICILIO_PROVISIONAL)
        Object.assign(this.editedDomicilio,this.domProvisional)
    },

    getDomicilios() {
      solicitudCambioDomicilio.retrieveDomicilioHabitual(this.idCiaEmpleado)
        .then((response) => {
          if(response.data !== "") {
            this.domHabitual = response.data
            this.domHabitual.fechaInicio = new Date(this.domHabitual.fechaInicio).toISOString().substring(0,10)
            if(this.domHabitual.fechaFin !== null)
              this.domHabitual.fechaFin = new Date(this.domHabitual.fechaFin).toISOString().substring(0,10)
          }
          if(this.tabs === DOMICILIO_HABITUAL){
            this.$refs.formDom.resetValidation()
            Object.assign(this.editedDomicilio,this.domHabitual)
          }
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })

      solicitudCambioDomicilio.retrieveDomicilioProvisional(this.idCiaEmpleado)
        .then((response) => {
          if(response.data !== "") {
            this.domProvisional = response.data
            this.domProvisional.fechaInicio = new Date(this.domProvisional.fechaInicio).toISOString().substring(0,10)
            if(this.domProvisional.fechaFin !== null)
              this.domProvisional.fechaFin = new Date(this.domProvisional.fechaFin).toISOString().substring(0,10)
          }
          if(this.tabs === DOMICILIO_PROVISIONAL){
            this.$refs.formDom.resetValidation()
            Object.assign(this.editedDomicilio,this.domProvisional)
          }
        })
        .catch((error) => {
          gestionarErrores(error, 'error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },

    saveDomicilio() {
      if(this.$refs.formDom.validate()){
        if(this.editedDomicilio.idCiaEmpleado === null){
          this.editedDomicilio.idCiaEmpleado = this.idCiaEmpleado
          this.editedDomicilio.idCiaUsuarioAlta = this.idCiaEmpleado
          this.editedDomicilio.fechaAlta = new Date()
          solicitudCambioDomicilio.createDomicilio(this.editedDomicilio)
              .then(() => {
                this.getDomicilios()
                this.editForm = false
                gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAddress'))
              })
              .catch((error) => {
                gestionarErrores(error,'error',this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
              })
        } else {
          this.editedDomicilio.idCiaUsuarioModi = this.idCiaEmpleado
          this.editedDomicilio.fechaModi = new Date()
          solicitudCambioDomicilio.updateDomicilio(this.editedDomicilio)
              .then(() => {
                this.getDomicilios()
                this.editForm = false
                gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAddress'))
              })
              .catch((error) => {
                gestionarErrores(error,'error',this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
              })
        }
      }
    }
  },

  computed: {
    pageTitle () {
      return this.$route.meta.title
    }
  },

  mounted () {
    this.getUserLogged()
    this.retrieveUbicaciones()
  }
}
</script>
