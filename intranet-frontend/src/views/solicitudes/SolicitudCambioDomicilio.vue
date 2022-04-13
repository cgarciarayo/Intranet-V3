<template>
  <div>
    <div class="mt-5 pl-5" v-if="this.pageTitle">
      <h2>{{ this.pageTitle }}</h2>
    </div>

    <div class="ma-5">
      <v-card tile elevation="4">
        <!-- Form para mostrar y actualizar el domHabitual Habitual -->
        <template>
          <v-tabs v-model="tabs" centered>
            <v-tab @click="showDomHabitual">
              {{ $t("tCurrentAddress") }}
            </v-tab>
            <v-tab @click="showDomProvisional">
              {{ $t("tProvisionalAddress") }}
            </v-tab>
          </v-tabs>
        </template>

        <v-tabs-items v-model="tabs">
          <!-- FORMULARIO DOMICILIO PROVISIONAL -->
          <v-tab-item>
            <v-form ref="formDomHabitual" lazy-validation>
              <v-card flat>
                <v-card-text>
                  <v-container>
                    <v-row>
                      <!-- Direccion -->
                      <v-col cols="12" sm="9">
                        <v-text-field
                          outlined
                          class="text-field-class"
                          v-model.trim="editedHabitual.direccion"
                          :rules="[
                            rules.validations.required,
                            rules.length100ValidationMax,
                          ]"
                          :label="$t('lAddress')"
                          counter="100"
                          :maxlength="100"
                          append-icon="mdi-map-marker-outline"
                          type="text"
                        ></v-text-field>
                      </v-col>

                      <!-- Codigo Postal -->
                      <v-col cols="12" sm="3">
                        <v-text-field
                          outlined
                          class="text-field-class"
                          v-model.trim="editedHabitual.codigoPostal"
                          :rules="[rules.validations.required]"
                          :label="$t('lPostalCode')"
                          counter="32"
                          :maxlength="32"
                          append-icon="mdi-mailbox-up-outline"
                          type="text"
                        ></v-text-field>
                      </v-col>
                    </v-row>

                    <v-row>
                      <!-- Pais -->
                      <v-col cols="6" sm="4">
                        <v-autocomplete
                          outlined
                          class="text-field-class"
                          item-text="nombre"
                          item-value="idPais"
                          v-model="editedHabitual.idPais"
                          :items="paises"
                          :rules="[rules.validations.required]"
                          :label="$t('lCountry')"
                          append-icon="mdi-map-marker-outline"
                          @change="
                            editedHabitual.idPais !== 79
                              ? (editedHabitual.idProvincia = 1)
                              : editedHabitual.idProvincia
                          "
                        ></v-autocomplete>
                      </v-col>
                      <!-- Provincia -->
                      <v-col cols="6" sm="4">
                        <v-autocomplete
                          outlined
                          class="text-field-class"
                          item-text="nombre"
                          item-value="idProvincia"
                          v-model="editedHabitual.idProvincia"
                          :items="provincias"
                          :rules="[rules.validations.required]"
                          :label="$t('lProvince')"
                          append-icon="mdi-map-marker-outline"
                          :disabled="
                            editedHabitual.idPais == null ||
                              editedHabitual.idPais !== 79
                          "
                        ></v-autocomplete>
                      </v-col>
                      <!-- Localidad -->
                      <v-col cols="12" sm="4">
                        <v-text-field
                          outlined
                          class="text-field-class"
                          v-model.trim="editedHabitual.localidad"
                          :rules="[
                            rules.validations.required,
                            rules.length20ValidationMax,
                          ]"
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
              </v-card>
            </v-form>
          </v-tab-item>

          <!-- FORMULARIO DOMICILIO PROVISIONAL -->
          <v-tab-item>
            <v-form ref="formDomProvisional" lazy-validation>
              <v-card flat>
                <v-card-text>
                  <v-container>
                    <v-row>
                      <!-- Direccion -->
                      <v-col cols="12">
                        <v-text-field
                          outlined
                          class="text-field-class"
                          v-model.trim="editedProvisonal.direccion"
                          :rules="[
                            rules.validations.required,
                            rules.length100ValidationMax,
                          ]"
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
                      <v-col cols="12" sm="4">
                        <v-text-field
                          outlined
                          class="text-field-class"
                          v-model.trim="editedProvisonal.codigoPostal"
                          :rules="[rules.validations.required]"
                          :label="$t('lPostalCode')"
                          counter="32"
                          :maxlength="32"
                          append-icon="mdi-mailbox-up-outline"
                          type="text"
                        ></v-text-field>
                      </v-col>
                      <!-- Fecha Inicio Estancia -->
                      <v-col cols="6" sm="4">
                        <v-menu
                          class="px-4 ma-4"
                          ref="menuFechaInicio"
                          v-model="modalInit"
                          :close-on-content-click="false"
                          :return-value.sync="editedProvisonal.fechaInicio"
                          transition="scale-transition"
                          offset-y
                          full-width
                          max-width="300"
                        >
                          <template v-slot:activator="{ on, attrs }">
                            <v-text-field
                              outlined
                              class="text-field-class"
                              v-model="editedProvisonal.fechaInicio"
                              :rules="[rules.validations.required]"
                              append-icon="mdi-calendar-month"
                              :label="$t('lStartDate')"
                              readonly
                              v-bind="attrs"
                              v-on="on"
                            ></v-text-field>
                          </template>
                          <v-date-picker
                            v-if="modalInit"
                            v-model="editedProvisonal.fechaInicio"
                            :max="editedProvisonal.fechaFin"
                            full-width
                            locale="es-ES"
                          >
                            <v-spacer></v-spacer>
                            <v-btn
                              text
                              color="primary"
                              @click="modalInit = false"
                              >{{ $t("bCancel") }}</v-btn
                            >
                            <v-btn
                              text
                              color="primary"
                              @click="
                                $refs.menuFechaInicio.save(
                                  editedProvisonal.fechaInicio
                                )
                              "
                              >{{ $t("bSave") }}</v-btn
                            >
                          </v-date-picker>
                        </v-menu>
                      </v-col>
                      <!-- Fecha Fin Estancia -->
                      <v-col cols="6" sm="4">
                        <v-menu
                          class="px-4 ma-4"
                          ref="menuFechaFin"
                          v-model="modalFin"
                          :close-on-content-click="false"
                          :return-value.sync="editedProvisonal.fechaFin"
                          transition="scale-transition"
                          offset-y
                          full-width
                          max-width="300"
                        >
                          <template v-slot:activator="{ on, attrs }">
                            <v-text-field
                              outlined
                              class="text-field-class"
                              v-model="editedProvisonal.fechaFin"
                              append-icon="mdi-calendar-month"
                              :label="$t('lEndDate')"
                              :disabled="!editedProvisonal.fechaInicio"
                              readonly
                              v-bind="attrs"
                              v-on="on"
                            ></v-text-field>
                          </template>
                          <v-date-picker
                            v-if="modalFin"
                            v-model="editedProvisonal.fechaFin"
                            :min="editedProvisonal.fechaInicio"
                            full-width
                            locale="es-ES"
                          >
                            <v-spacer></v-spacer>
                            <v-btn
                              text
                              color="primary"
                              @click="modalFin = false"
                              >{{ $t("bCancel") }}</v-btn
                            >
                            <v-btn
                              text
                              color="primary"
                              @click="
                                $refs.menuFechaFin.save(
                                  editedProvisonal.fechaFin
                                )
                              "
                              >{{ $t("bSave") }}</v-btn
                            >
                          </v-date-picker>
                        </v-menu>
                      </v-col>
                    </v-row>

                    <v-row>
                      <!-- Pais -->
                      <v-col cols="6" sm="4">
                        <v-autocomplete
                          outlined
                          class="text-field-class "
                          item-text="nombre"
                          item-value="idPais"
                          v-model="editedProvisonal.idPais"
                          :items="paises"
                          :rules="[rules.validations.required]"
                          :label="$t('lCountry')"
                          append-icon="mdi-map-marker-outline"
                          @change="
                            editedProvisonal.idPais !== 79
                              ? (editedProvisonal.idProvincia = 1)
                              : editedProvisonal.idProvincia
                          "
                        ></v-autocomplete>
                      </v-col>
                      <!-- Provincia -->
                      <v-col cols="6" sm="4">
                        <v-autocomplete
                          outlined
                          class="text-field-class"
                          item-text="nombre"
                          item-value="idProvincia"
                          v-model="editedProvisonal.idProvincia"
                          :items="provincias"
                          :rules="[rules.validations.required]"
                          :label="$t('lProvince')"
                          append-icon="mdi-map-marker-outline"
                          :disabled="
                            editedProvisonal.idPais == null ||
                              editedProvisonal.idPais !== 79
                          "
                        ></v-autocomplete>
                      </v-col>
                      <!-- Localidad -->
                      <v-col cols="12" sm="4">
                        <v-text-field
                          outlined
                          class="text-field-class"
                          v-model.trim="editedProvisonal.localidad"
                          :rules="[
                            rules.validations.required,
                            rules.length20ValidationMax,
                          ]"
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
              </v-card>
            </v-form>
          </v-tab-item>
        </v-tabs-items>

        <v-card-actions>
          <v-spacer></v-spacer>
          <v-btn color="secondary" @click="cancelForm">{{
            $t("bCancel")
          }}</v-btn>
          <v-btn color="primary" @click="validateForm">{{ $t("bSave") }}</v-btn>
        </v-card-actions>
      </v-card>
    </div>
  </div>
</template>

<script>
import validations from "@/mixins/validations";
import { gestionarAvisos, gestionarErrores } from "@/mixins/gestionAvisos.js";
import { ubicacionesService } from "@/services/mantenimiento/ubicaciones.service";
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import { solicitudCambioDomicilio } from "@/services/solicitudes/solicitudCambioDomicilio";

const DOMICILIO_HABITUAL = 0;
const DOMICILIO_PROVISIONAL = 1;

export default {
  data() {
    return {
      modalInit: false,
      modalFin: false,

      tabs: null,
      tabItems: [this.$t("tCurrentAddress"), this.$t("tProvisionalAddress")],
      rules: {
        validations: validations,
        length20ValidationMax: (value) => {
          return (
            !value || (value && value.length <= 20) || this.$t("lMaxLength20")
          );
        },
        length100ValidationMax: (value) => {
          return (
            !value || (value && value.length <= 100) || this.$t("lMaxLength100")
          );
        },
      },
      idCiaEmpleado: -1,
      paises: [],
      provincias: [],

      editedHabitual: {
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

      editedProvisonal: {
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
    };
  },

  methods: {
    getUserLogged() {
      empleadosService.getUserLoggedIn().then((response) => {
        this.idCiaEmpleado = response.data.idCiaEmpleado;
        this.getDomicilios();
      });
    },

    retrieveUbicaciones() {
      ubicacionesService
        .getUbicaciones()
        .then((response) => {
          this.paises = response.data.paisesList;
          this.provincias = response.data.provinciasList;
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
        });
    },

    showDomHabitual() {
      Object.assign(this.editedHabitual, this.domHabitual);
      this.$refs.formDomHabitual.resetValidation();
    },

    showDomProvisional() {
      Object.assign(this.editedProvisonal, this.domProvisional);
      this.$refs.formDomHabitual.resetValidation();
    },

    cancelForm() {
      if (this.tabs === DOMICILIO_HABITUAL) this.showDomHabitual();
      else if (this.tabs === DOMICILIO_PROVISIONAL) this.showDomProvisional();
    },

    getDomicilios() {
      solicitudCambioDomicilio
        .retrieveDomicilioHabitual(this.idCiaEmpleado)
        .then((response) => {
          if (response.data !== "") {
            this.domHabitual = response.data;
          }
          if (this.tabs === DOMICILIO_HABITUAL) {
            this.$refs.formDomHabitual.resetValidation();
            Object.assign(this.editedHabitual, this.domHabitual);
          }
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
        });

      solicitudCambioDomicilio
        .retrieveDomicilioProvisional(this.idCiaEmpleado)
        .then((response) => {
          if (response.data !== "") {
            this.domProvisional = response.data;
          }
          if (this.tabs === DOMICILIO_PROVISIONAL) {
            this.$refs.formDomProvisional.resetValidation();
            Object.assign(this.editedProvisonal, this.domProvisional);
          }
        })
        .catch((error) => {
          gestionarErrores(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.headers["x-intranetbaseapp-errorkey"])
          );
        });
    },

    validateForm() {
      if (this.tabs == 0 && this.$refs.formDomHabitual.validate()) {
        this.saveDomicilio(this.editedHabitual);
      } else if (this.tabs == 1 && this.$refs.formDomProvisional.validate()) {
        this.saveDomicilio(this.editedProvisonal);
      }
    },

    saveDomicilio(domicilio) {
      if (domicilio.idCiaEmpleado === null) {
        domicilio.idCiaEmpleado = this.idCiaEmpleado;
        domicilio.idCiaUsuarioAlta = this.idCiaEmpleado;
        domicilio.fechaAlta = new Date();
        solicitudCambioDomicilio
          .createDomicilio(domicilio)
          .then(() => {
            this.getDomicilios();
            gestionarAvisos(
              "success",
              this.$t("tOkAlert"),
              this.$t("lRegisterAddress")
            );
          })
          .catch((error) => {
            gestionarErrores(
              error,
              "error",
              this.$t("tErrorAlert"),
              this.$t(
                "e" + error.response.headers["x-intranetbaseapp-errorkey"]
              )
            );
          });
      } else {
        domicilio.idCiaUsuarioModi = this.idCiaEmpleado;
        domicilio.fechaModi = new Date();
        solicitudCambioDomicilio
          .updateDomicilio(domicilio)
          .then(() => {
            this.getDomicilios();
            gestionarAvisos(
              "success",
              this.$t("tOkAlert"),
              this.$t("lRegisterAddress")
            );
          })
          .catch((error) => {
            gestionarErrores(
              error,
              "error",
              this.$t("tErrorAlert"),
              this.$t(
                "e" + error.response.headers["x-intranetbaseapp-errorkey"]
              )
            );
          });
      }
    },
  },

  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
  },

  mounted() {
    this.getUserLogged();
    this.retrieveUbicaciones();
  },
};
</script>
