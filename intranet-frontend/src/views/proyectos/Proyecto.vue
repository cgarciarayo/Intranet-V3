<template>
  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />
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
        :persistent="isPersistent"
    >
    </dialog-avisos>

    <template>
      <v-card elevation="0" color="background3" class="rounded-xl card-formValidacionIA pa-5 mt-5 mb-10 mx-3">
        <div class="pa-3 pb-8">
          <h2>
            {{
              this.$route.params.id ? this.pageTitle + " " + this.$route.params.id + " - " + this.proyectoDTO.proyecto.nombre : "Nuevo Proyecto"
            }}</h2>
        </div>
        <template>
          <v-tabs
              class="px-16 rounded-lg"
              v-model="tabs"
              centered
              hide-slider
              background-color="background1"
              active-class="active-tab"
          >
            <template v-for="(n,i) in tabItems">
              <div :key="n" style="height: 100%">
                <v-tooltip content-class="custom-tooltip" top>
                  <template v-slot:activator="{ on }">
                    <div v-if="!disabledTabs[i]" style="height: 100%">
                      <v-tab
                          class="mr-8"
                          style="height: 100%"
                          :disabled="disabledTabs[i]"
                      >
                        {{ n }}
                      </v-tab>
                    </div>
                    <div v-else v-on="on" style="height: 100%">
                      <v-tab
                          class="mr-8"
                          style="height: 100%"
                          :disabled="disabledTabs[i]"
                      >
                        {{ n }}
                      </v-tab>
                    </div>
                  </template>
                  <span> {{ $t('lDisabledTabNewProyect') }} </span>
                </v-tooltip>
              </div>
            </template>
          </v-tabs>
        </template>

        <v-tabs-items v-model="tabs" class="mt-5">
          <v-form ref="form">
            <!--Pestaña de Datos del Proyecto-->
            <v-tab-item>
              <v-card flat class="rounded-xl" color="background3">
                <div class="mx-7 mt-5 mb-3">
                  <v-row>
                     <!--Cod.Proyecto-->
                    <v-col
                        cols="12"
                        md="1"
                        v-if="this.$route.params.id !== undefined"
                    >
                      <v-text-field
                          class="text-field-class" outlined
                          v-model="proyectoDTO.proyecto.idProyecto"
                          :label="$t('hPCode')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          append-icon="mdi-numeric"
                          :disabled="this.$route.params.id !== undefined"
                      ></v-text-field>
                    </v-col>
                    <!--nombre-->
                    <v-col
                        cols="12"
                        md="5"
                        v-if="this.$route.params.id === undefined"
                    >
                      <v-text-field
                          class="text-field-class" outlined
                          v-model="proyectoDTO.proyecto.nombre"
                          :rules="[rules.val.required, rules.val.notEmptyText, rules.noSpecialCharacters, rules.reservedNames, rules.maxLength125]"
                          append-icon="mdi-account-outline"
                          :disabled="this.$route.params.id !== undefined"
                      >
                      <template v-slot:label>
                              <div>
                                {{ $t('lName') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>

                      </v-text-field>
                    </v-col>
                    <v-col cols="12" md="3" v-else>
                      <v-text-field
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.nombre"
                          :rules="[rules.val.required,rules.val.notEmptyText, rules.noSpecialCharacters, rules.reservedNames, rules.maxLength125]"
                          :label="$t('lName')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          append-icon="mdi-account-outline"
                          :disabled="this.$route.params.id !== undefined"
                      >
                      </v-text-field>
                    </v-col>
                    
                    <!--cliente-->
                    <v-col
                        cols="12"
                        md="5"
                        v-if="this.$route.params.id === undefined"
                    >
                      <v-text-field
                          outlined
                          class="text-field-class"
                          :value="clienteSelected"
                          :rules="[rules.val.required]"
                          append-icon="mdi-magnify"
                          @click="dialogListaClientes=true"
                          readonly
                      >
                      <template v-slot:label>
                              <div>
                                {{ $t('lClient') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                      </v-text-field>
                      <ClientesSelectorWithFrontPagination
                          :dialogListaClientes.sync="dialogListaClientes"
                          :clientSelected.sync="cliente"
                          :singleSelect="true"
                          @cancel="dialogListaClientes = false"
                          @save="saveClienteSelector"
                          class="elevation-2"
                      />
                    </v-col>
                    <v-col cols="12" md="3" v-else>
                      <v-text-field
                          outlined
                          class="text-field-class"
                          :value="clienteSelected"
                          :rules="[rules.val.required]"
                          :label="$t('lClient')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          append-icon="mdi-magnify"
                          @click="dialogListaClientes=true"
                          readonly
                      >
                      </v-text-field>
                      <ClientesSelectorWithFrontPagination
                          :dialogListaClientes.sync="dialogListaClientes"
                          :clientSelected.sync="cliente"
                          :singleSelect="true"
                          @cancel="dialogListaClientes = false"
                          @save="saveClienteSelector"
                          class="elevation-2"
                      />
                    </v-col>
                    <!--estado proyecto-->
                    <v-col
                        cols="12"
                        md="3"
                        v-show="disableEstadoProyecto"
                    >
                      <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idEstadoProyecto"
                          :items="estadosProyectoSinRentabilidadRC(proyectoDTO.proyecto)"
                          :item-text="item => item.nombre"
                          item-value="idEstadoProyecto"
                          append-icon="mdi-history"
                          :label="$t('lState')"
                          :disabled="employeeIsOnlyRT"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :rules="[rules.val.required]"
                      >
                      </v-autocomplete>
                    </v-col>
                    <!--Lugar-->
                    <v-col
                        cols="12"
                        md="2"
                    >
                      <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.lugar"
                          :items="lugar"
                          append-icon="mdi-map"
                          :rules="[rules.val.required]"
                      >
                      <template v-slot:label>
                              <div>
                                {{ $t('lPlace') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                      </v-autocomplete>
                    </v-col>
                  </v-row>
                  <v-row>
                    <!--Compañia-->
                    <v-col cols="12" md="3"
                    >
                      <v-text-field
                          outlined
                          class="text-field-class"
                          :value="changeCompany"
                          :rules="[rules.val.required]"
                          append-icon="mdi-city"
                          @click="dialogListaCompanias=true"
                          readonly
                      >
                       <template v-slot:label>
                              <div>
                                {{ $t('lCompany') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                      </v-text-field>
                      <company-selector
                          :dialog-lista-companies.sync="dialogListaCompanias"
                          :company-selected.sync="compania"
                          :singleSelect="true"
                          @cancel="dialogListaCompanias = false"
                          @save="saveCompaniaSelector"
                          class="elevation-2">
                      </company-selector>
                    </v-col>
                    <!--tipo proyecto-->
                    <v-col cols="12" md="3">
                      <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idTipoProyecto"
                          :items="tiposProyecto"
                          :item-text="(item) => item.nombre"
                          item-value="idTipoProyecto"
                          :rules="[rules.val.required]"
                      >
                      <template v-slot:label>
                              <div>
                                {{ $t('lProyectType') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                      </v-autocomplete>
                    </v-col>
                    <!--tipo desarrollo-->
                    <v-col cols="12" md="3">
                      <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idTipoDesarrollo"
                          :items="tiposDesarrollo"
                          :item-text="(item) => item.nombre"
                          item-value="idTipoDesarrollo"
                          :rules="[rules.val.required]"
                      >
                      <template v-slot:label>
                              <div>
                                {{ $t('lDevelopmentType') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                      </v-autocomplete>
                    </v-col>
                    <!--unidad de ejecucion-->
                    <v-col cols="12" md="3">
                      <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idUnidadEjecucion"
                          :items="unidadesEjecucion"
                          :item-text="(item) => item.nombre"
                          item-value="idUnidadEjecucion"
                          :rules="[rules.val.required]"
                          @change="(value) => getLineasNegocio(value)"
                      >
                      <template v-slot:label>
                              <div>
                                {{ $t('lEU') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                      </v-autocomplete>
                    </v-col>
                    <!-- Línea de negocio -->
                    <v-col cols="12" md="3">
                      <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idLineaNegocio"
                          :items="lineasNegocio"
                          :item-text="(item) => item.lineaNegocio"
                          item-value="idLineaNegocio"
                          :rules="[rules.val.required]"
                          :disabled="proyectoDTO.proyecto.idUnidadEjecucion == null"
                      >
                        <template v-slot:label>
                          <div>
                            {{ $t('lBL') }}
                            <span class="red-text">*</span>
                          </div>
                        </template>
                      </v-autocomplete>
                    </v-col>
                  </v-row>
                  <v-row>
                    <!--id padre-->
                    <v-col cols="12" md="3">
                      <v-text-field
                          outlined
                          class="text-field-class"
                          :value="nombreProyectoPadreCompuesto"
                          append-icon="mdi-account-outline"
                          @click="dialogProyectoSelector = true"
                          readonly
                          :rules="[rules.val.required]"
                          :disabled="this.$route.params.id !== undefined"
                      >
                      <template v-slot:label>
                              <div>
                                {{ $t('lDadProyect') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                      </v-text-field>
                      <proyecto-selector
                          :dialog-proyecto-selector.sync="dialogProyectoSelector"
                          :proyecto-selected.sync="selectedProyecto"
                          @cancel="dialogProyectoSelector=false"
                          @save="saveProyectoSelector"
                          class="elevation-2"
                          :singleSelection="true"
                      />
                    </v-col>
                    <!--fecha inicio-->
                    <v-col cols="12" md="3">
                      <v-menu
                          class="px-4 ma-4"
                          ref="fechaInicio"
                          v-model="fechaInicioDialog"
                          :close-on-content-click="false"
                          transition="scale-transition"
                          offset-y
                          min-width="auto"
                      >
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field
                              outlined
                              class="text-field-class"
                              :value="setSeparatorToDatePickerDays(proyectoDTO.proyecto.fechaInicio)"
                              persistent-hint
                              append-icon="mdi-calendar-month-outline"
                              @click:append="on.click"
                              :rules="[rules.val.required]"
                              readonly
                              v-bind="attrs"
                              v-on="on"
                              :disabled = "proyectoDTO.fechaAlta>proyectoDTO.proyecto.fechaInicio && empleadoAdmin != true"
                          >
                          <template v-slot:label>
                              <div>
                                {{ $t('lStartDate') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                          </v-text-field>
                        </template>
                        <v-date-picker
                            v-model="proyectoDTO.proyecto.fechaInicio"
                            :min="empleadoAdmin === null? now:''"
                            :max="proyectoDTO.proyecto.fechaFin"
                            locale="es-ES" first-day-of-week="1"
                            @input="fechaInicioDialog = false"
                            width="300"
                        ></v-date-picker>
                      </v-menu>
                    </v-col>
                    <!--fecha fin-->
                    <v-col cols="12" md="3">
                      <v-menu
                          class="px-4 ma-4"
                          ref="fechaFin"
                          v-model="fechaFinDialog"
                          :close-on-content-click="false"
                          transition="scale-transition"
                          min-width="auto"
                          offset-y
                      >
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field
                              outlined
                              class="text-field-class"
                              :value="setSeparatorToDatePickerDays(proyectoDTO.proyecto.fechaFin)"
                              persistent-hint
                              append-icon="mdi-calendar-month-outline"
                              @click:append="on.click"
                              readonly
                              :rules="[rules.val.required]"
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
                            v-model="proyectoDTO.proyecto.fechaFin"
                            locale="es-ES"
                            :min="proyectoDTO.proyecto.fechaInicio === null? now:proyectoDTO.proyecto.fechaInicio"
                            @input="fechaFinDialog = false"
                            width="300"
                            first-day-of-week="1"
                        ></v-date-picker>
                      </v-menu>
                    </v-col>
                    <!--fecha garantia-->
                    <v-col cols="12" md="3">
                      <v-menu
                          class="px-4 ma-4"
                          ref="fechaGarantia"
                          v-model="fechaGarantiaDialog"
                          :close-on-content-click="false"
                          :nude-right="40"
                          transition="scale-transition"
                          offset-y
                          min-width="auto"
                      >
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field
                              outlined
                              class="text-field-class"
                              :value="setSeparatorToDatePickerDays(proyectoDTO.proyecto.fechaGarantia)"
                              :label="$t('lWarrantyDate')"
                              persistent-hint
                              append-icon="mdi-calendar-month-outline"
                              @click:append="on.click"
                              readonly
                              v-bind="attrs"
                              v-on="on"
                              :rules="proyectoDTO.proyecto.idEstadoProyecto === 351 ?  [rules.val.required]:[]"
                          ></v-text-field>
                        </template>
                        <v-date-picker
                            v-model="proyectoDTO.proyecto.fechaGarantia"
                            locale="es-ES"
                            :min="proyectoDTO.proyecto.fechaFin"
                            @input="fechaGarantiaDialog = false"
                            width="300"
                            first-day-of-week="1"
                        ></v-date-picker>
                      </v-menu>
                    </v-col>
                  </v-row>
                  <v-row>
                    <!--fecha kick off -->
                    <v-col cols="12" md="3">
                      <v-row>
                      <v-col cols="12" md="10" >
                      <v-menu
                          class="px-4 ma-4"
                          ref="fechaArranqueProyecto"
                          v-model="fechaArranqueProyectoDialog"
                          :close-on-content-click="false"
                          :nude-right="40"
                          transition="scale-transition"
                          offset-y
                          min-width="auto"
                      >
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field
                              outlined
                              class="text-field-class"
                              :value="setSeparatorToDatePickerDays(proyectoDTO.proyecto.fechaArranqueProyecto)"
                              :label="$t('lKickOffDate')"
                              persistent-hint
                              append-icon="mdi-calendar-month-outline"
                              @click:append="on.click"
                              readonly
                              v-bind="attrs"
                              v-on="on"
                              :rules="proyectoDTO.proyecto.idEstadoProyecto === 6 ?  [rules.val.required]:[]"
                          ></v-text-field>
                        </template>
                        <v-date-picker
                            v-model="proyectoDTO.proyecto.fechaArranqueProyecto"
                            :min="nextDay(proyectoDTO.proyecto.fechaInicio)"
                            :max="proyectoDTO.proyecto.fechaFin"
                            locale="es-ES" first-day-of-week="1"
                            @input="fechaArranqueProyectoDialog = false"
                            width="300"
                        ></v-date-picker>
                      </v-menu>
                    </v-col>
                    <v-col  cols="12" md="1">
                          <v-tooltip bottom >
                          <template #activator="{ on, attrs }">
                          <v-btn
                            icon
                            x-small
                            @click="confirmarValidate(item)"
                            v-bind="attrs"
                            v-on="on"
                          >
                            <v-icon>mdi-help</v-icon>
                          </v-btn>
                        </template>
                         <span>{{ $t("lKickOffDateInfo") }}</span>
                      </v-tooltip>

                        </v-col>
                        </v-row>
                      </v-col>

                    <!--documentación-->
                    <v-col cols="12" md="3">
                      <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idTipoGestorDocumental"
                          :items="tiposGestionDocumental"
                          :item-text="(item) => item.descripcion"
                          item-value="idTipoGestorDocumental"
                          :rules="[rules.val.required]"
                      >
                      <template v-slot:label>
                              <div>
                                {{ $t('lProyectDocumentation') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                      </v-autocomplete>
                    </v-col>
                    <!--observaciones-->
                    <v-col cols="12" md="6">
                      <v-textarea
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.observaciones"
                          :label="$t('lDescription')"
                          :counter="300"
                          :rules="proyectoDTO.proyecto.idEstadoProyecto === 6 ?  [rules.val.required]:[]"
                          rows="1"
                      ></v-textarea>
                    </v-col>
                  </v-row>
                </div>
                <div v-if="sonProject.length !== 0">
                  <!-- Tabla informativa de proyectos hijos -->
                  <v-row class="mx-3 my-3">
                    <h3 class="ml-4">{{ $t('lSonProjects') }}</h3>
                  </v-row>

                  <v-row class="my-3 mx-3">
                    <componente-tabla :headers="headersSons"
                                      :elements="sonProject"
                                      style="width: 100% !important;"
                    >
                    </componente-tabla>
                  </v-row>
                </div>
              </v-card>
            </v-tab-item>
            <!-- Pestaña de Responsables-->
            <v-tab-item>
            <v-card flat class="rounded-xl" color="background3">
              <v-row class="d-flex mx-3 my-3">
                  <!--Responsable Comercial-->
                  <v-col cols="12" md="4">
                    <v-autocomplete
                        outlined
                        class="text-field-class"
                        v-model="proyectoDTO.proyecto.idCiaRC"
                        :items="responsablesComerciales"
                        :item-text="item => item.idCiaEmpleado+' - '+item.nombre+' '+item.primerApellido+' '+item.segundoApellido"
                        item-value="idCiaEmpleado"
                        clearable
                        :rules="[rules.val.required]"
                        :disabled="empleadoAdmin != true && creatingProject == false || this.$route.params.originView === 'responsableTécnico' || this.$route.params.originView === 'responsableComercial'"
                    >
                    <template v-slot:label>
                              <div>
                                {{ $t('lRoleFilter2') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                    </v-autocomplete>
                  </v-col>
                  <!--Jefe de proyecto-->
                  <v-col cols="12" md="4">
                    <v-autocomplete
                        outlined
                        class="text-field-class"
                        v-model="proyectoDTO.proyecto.idCiaRT"
                        :items="responsablesTecnicos"
                        :item-text="item => item.idCiaEmpleado+' - '+item.nombre+' '+item.primerApellido+' '+item.segundoApellido"
                        item-value="idCiaEmpleado"
                        clearable
                        :rules="[rules.val.required]"
                        @change="selectRT"
                        :disabled="empleadoAdmin != true && creatingProject == false || this.$route.params.originView === 'responsableTécnico'"
                    >
                    <template v-slot:label>
                              <div>
                                {{ $t('lRoleJefeProyecto') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                    </v-autocomplete>
                  </v-col>
                  <!--Responsable técnico-->
                  
                  <v-col cols="12" md="3">
                    <v-autocomplete
                        outlined
                        class="text-field-class"
                        v-model="proyectoDTO.proyecto.idCiaSegundoRT"
                        :items="proyectoDTO.empleadosEquipo"
                        :item-text="item => item.idCiaEmpleado+' - '+item.nombre+' '+item.primerApellido+' '+item.segundoApellido"
                        item-value="idCiaEmpleado"
                        clearable
                        :label="$t('lRoleFilter1')"
                        :placeholder="$t('lRequiredPlaceholder')"
                        @change="selectRT2"
                        >
                    </v-autocomplete>
                   
                  </v-col>
                  <v-col  cols="12" md="1">
                          <v-tooltip bottom >
                          <template #activator="{ on, attrs }">
 
                          <v-btn
                            icon
                            x-small
                            @click="confirmarValidate(item)"
                            v-bind="attrs"
                            v-on="on"
                          >
                          <v-icon>mdi-information</v-icon>
                          </v-btn>

                        </template>
                         <span>{{ $t("lInfoRT") }}</span>
                      </v-tooltip>
                    </v-col>
                </v-row>

                <!--Validadores-->

                <v-row class="mx-3 my-3 d-flex justify-space-between">
                  <h3 class="ml-3">{{ $t("tValidators") }}</h3>
                  <v-btn
                      right
                      color="primary"
                      @click="validatorDialog = true"
                      class="mr-3"
                  >
                    {{ $t("bAddValidators") }}
                  </v-btn>
                </v-row>

                <!--Tabla Validadores-->
                <v-dialog
                    v-model="validatorDialog"
                    persistent
                    max-width="70%"
                    hide-overlay
                    transition="dialog-bottom-transition"
                    @click:outside="cancelValidators"
                >
                  <v-card class="pa-10" color="background3">
                    <v-row class="pb-4">
                      <h2 class="ml-3">{{ $t("tValidators") }}</h2>
                    </v-row>
                    <v-row>
                      <v-col cols="12">
                        <v-text-field
                            outlined
                            class="text-field-class"
                            v-model="validatorSearch"
                            append-icon="mdi-magnify"
                            :label="$t('lFilterCiaCode')"
                            single-line
                            hide-details
                        ></v-text-field>
                      </v-col>
                    </v-row>
                    <componente-tabla-selecable
                        :headers="headers"
                        :elements="filteredValidators"
                        :selection="false"
                        :item-key="itemKey"
                        :selected-elements="validatorsSelected"
                        @saveObjects="saveVal"
                    >
                    </componente-tabla-selecable>
                    <v-row class="mt-4 mr-1 justificacion-botonera">
                      <v-btn color="primary" class="mr-2" @click="saveValidators">
                        {{ $t("bSave") }}
                      </v-btn>
                      <v-btn
                          :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                          @click="cancelValidators"
                      >
                        {{ $t("bCancel") }}
                      </v-btn>
                    </v-row>
                  </v-card>
                </v-dialog>
                <v-row class="my-3">
                  <v-col cols="12">
                    <componente-tabla
                        v-if="proyectoDTO.validadores.length !== 0"
                        :headers="validatorsHeaders"
                        :elements="proyectoDTO.validadores"
                        :no-data-text="$t('tNoValidatorsAssigned')"
                        :call-delete="deleteValidator"
                        :flag-validadores-y-equipo="true">
                    </componente-tabla>
                  </v-col>
                </v-row>
              </v-card>
            </v-tab-item>
            <!--          Pestaña de Equipo de Trabajo-->
            <v-tab-item>
              <v-card flat class="rounded-xl" color="background3">
                <v-row class="mx-3 mt-5 mb-3 d-flex justify-space-between">
                  <h3 class="ml-3">{{ $t("tWorkTeam") }}</h3> 
                  <div>
                    <v-btn class="mr-3" right color="primary" @click="exportarEquipoTrabajo"
                      >{{ $t("bExport") }}
                    </v-btn>
                    <v-btn class="mr-3" right color="primary" @click="workTeamDialog = true"
                      >{{ $t("bAddWorkTeam") }}
                    </v-btn>
                  </div>  
                </v-row>
                
                <v-dialog
                    v-model="workTeamDialog"
                    persistent
                    hide-overlay
                    max-width="70%"
                    @click:outside="cancelWorkTeam"
                >
                  <v-card class="pa-10" color="background3">
                    <v-row class="pb-6">
                      <h2 class="ml-3">{{ $t("tWorkTeam") }}</h2>
                    </v-row>
                    <v-form ref="formWorkTeam">
                      <v-row>
                        <v-col>
                          <v-text-field
                              outlined
                              class="text-field-class"
                              v-model="workTeamSearch"
                              append-icon="mdi-magnify"
                              :label="$t('lFilterCiaCode')"
                              single-line
                              hide-details
                          ></v-text-field>
                        </v-col>
                        <!-- Porcentaje de dedicación del empleado al proyecto  -->
                        <v-col>
                          <v-text-field
                              outlined
                              class="text-field-class"
                              v-model="dedicationPorcentage"
                              append-icon="mdi-percent"
                              @keypress="onlyForCurrency($event, dedicationPorcentage)"
                              :rules="[rules.val.required, rules.dedicationPorcentage,rules.valorEntero]"
                          >
                          <template v-slot:label>
                                <div>
                                  {{ $t('lDedicationPercentage') }}
                                  <span class="red-text">*</span>
                                </div>
                          </template>
                          </v-text-field>
                        </v-col>
                        <!-- fecha inicio empleado -->
                        <v-col cols="12" sm="3" md="3">
                          <v-menu
                              class="px-4 ma-4"
                              ref="fechaInicio"
                              v-model="fechaInicioEmDialog"
                              :close-on-content-click="false"
                              :nude-right="40"
                              transition="scale-transition"
                              offset-y
                              min-width="auto"
                          >
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field
                                  outlined
                                  class="text-field-class"
                                  :value="setSeparatorToDatePickerDays(fechaInicioEm)"
                                  append-icon="mdi-calendar"
                                  @click:append="on.click"
                                  readonly
                                  :rules="[rules.val.required]"
                                  v-bind="attrs"
                                  v-on="on"
                              >
                              <template v-slot:label>
                                <div>
                                  {{ $t('lStartDate') }}
                                  <span class="red-text">*</span>
                                </div>
                              </template>
                              </v-text-field>
                            </template>
                            <v-date-picker
                                v-model="fechaInicioEm"
                                :min="proyectoDTO.proyecto.fechaInicio === null ? now : proyectoDTO.proyecto.fechaInicio"
                                :max="proyectoDTO.proyecto.fechaGarantia !== null ? proyectoDTO.proyecto.fechaGarantia: proyectoDTO.proyecto.fechaFin"
                                width="350"
                                locale="es-ES"
                                @input="fechaInicioEmDialog = false"
                            ></v-date-picker>
                          </v-menu>
                        </v-col>
                        <!-- fecha fin empleado -->
                        <v-col cols="12" sm="3" md="3">
                          <v-menu
                              ref="fechaFin"
                              v-model="fechaFinEmDialog"
                              :close-on-content-click="false"
                              :nude-right="40"
                              transition="scale-transition"
                              offset-y
                              min-width="auto"
                          >
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field
                                  outlined
                                  class="text-field-class"
                                  :value="setSeparatorToDatePickerDays(fechaFinEm)"
                                  append-icon="mdi-calendar"
                                  @click:append="on.click"
                                  readonly
                                  :rules="[rules.val.required]"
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
                                v-model="fechaFinEm"
                                locale="es-ES"
                                :min="fechaInicioEm !== null ? fechaInicioEm : now"
                                :max="proyectoDTO.proyecto.fechaGarantia !== null ? proyectoDTO.proyecto.fechaGarantia: proyectoDTO.proyecto.fechaFin"
                                width="350"
                                @input="fechaFinEmDialog = false"
                            ></v-date-picker>
                          </v-menu>
                        </v-col>
                      </v-row>
                    </v-form>
                    <componente-tabla-selecable
                        ref="componenteTablaSelecableWorkTeam"
                        :headers="headers"
                        :elements="filteredWorkTeam"
                        :item-key="itemKey"
                        :selection="false"
                        :selected-elements="workTeamSelected"
                        @saveObjects="saveEquipo"
                    >
                    </componente-tabla-selecable>
                    <v-row class="mt-4 mr-1 justificacion-botonera">
                      <v-btn color="primary" class="mr-2" @click="saveWorkTeam">
                        {{ $t("bSave") }}
                      </v-btn>
                      <v-btn
                          :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                          @click="cancelWorkTeam"
                      >
                        {{ $t("bCancel") }}
                      </v-btn>
                    </v-row>
                  </v-card>
                </v-dialog>
                <v-row class="my-3">
                  <v-col cols="12">
                    <componente-tabla
                        v-if="proyectoDTO.empleadosEquipo.length !== 0"
                        :headers="workTeamHeaders"
                        :elements="proyectoDTO.empleadosEquipo"
                        :call-edit="!this.empleadoAdmin ? null : editEmployeeWorkTeam"
                        :call-delete="deleteWorkTeam"
                        :call-add="!this.empleadoAdmin ? null : añadirNuevoPeriodoTrabajo"
                        :flag-validadores-y-equipo="true"
                    >
                    </componente-tabla>
                  </v-col>
                </v-row>
                <v-dialog
                    content-class="rounded-xl"
                    v-model="dialogEditEmployeeWorkTeam"
                    persistent
                    max-width="1000px"
                    @click:outside="cancelEditEmpleadoEquipo"
                >
                  <v-card class=" rounded-xl" color="background3">
                    <v-container>
                      <h2 class="ml-5 pt-5 pb-5">{{ $t("tEditParticipation") }}</h2>
                      <v-row class="ml-5 pt-5 pb-5">
                        <h3 class="text_light">{{ editedItem.idCiaEmpleado + ' ' }}</h3>
                        <h3 class="ml-3">{{
                            editedItem.nombre + ' ' + editedItem.primerApellido + ' ' + editedItem.segundoApellido
                          }}</h3>
                      </v-row>
                      <v-card-text>
                        <v-form ref="formEmpleadoEquipo">
                          <v-row>
                            <v-col cols="12" sm="4" md="4">
                              <v-text-field
                                  outlined
                                  class="text-field-class"
                                  v-model="dedicationPorcentageEdit"
                                  :label="$t('lDedicationPercentage')"
                                  :rules="[rules.val.required, rules.dedicationPorcentage, rules.val.numerico]"
                              ></v-text-field>
                            </v-col>
                            <!-- fecha inicio empleado -->
                            <v-col cols="12" sm="4" md="4">
                              <v-menu
                                  class="px-4 ma-4"
                                  v-model="fechaInicioEmDialogEdit"
                                  :close-on-content-click="false"
                                  :nude-right="40"
                                  transition="scale-transition"
                                  offset-y
                                  min-width="auto"
                              >
                                <template v-slot:activator="{ on, attrs }">
                                  <v-text-field
                                      outlined
                                      class="text-field-class"
                                      :value="setSeparatorToDatePickerDays(fechaInicioEmEdit)"
                                      :label="$t('lStartDate')"
                                      append-icon="mdi-calendar"
                                      @click:append="on.click"
                                      readonly
                                      :rules="[rules.val.required]"
                                      v-bind="attrs"
                                      v-on="on"
                                  ></v-text-field>
                                </template>
                                <v-date-picker
                                    v-model="fechaInicioEmEdit"
                                    :min="proyectoDTO.proyecto.fechaInicio === null ? now : proyectoDTO.proyecto.fechaInicio"
                                    :max="proyectoDTO.proyecto.fechaFin"
                                    width="350"
                                    locale="es-ES"
                                    @input="fechaInicioEmDialogEdit = false"
                                ></v-date-picker>
                              </v-menu>
                            </v-col>
                            <!-- fecha fin empleado -->
                            <v-col cols="12" sm="4" md="4">
                              <v-menu
                                  v-model="fechaFinEmDialogEdit"
                                  :close-on-content-click="false"
                                  :nude-right="40"
                                  transition="scale-transition"
                                  offset-y
                                  min-width="auto"
                              >
                                <template v-slot:activator="{ on, attrs }">
                                  <v-text-field
                                      outlined
                                      class="text-field-class"
                                      :value="setSeparatorToDatePickerDays(fechaFinEmEdit)"
                                      :label="$t('lEndDate')"
                                      append-icon="mdi-calendar"
                                      @click:append="on.click"
                                      readonly
                                      v-bind="attrs"
                                      v-on="on"
                                  ></v-text-field>
                                </template>
                                <v-date-picker
                                    v-model="fechaFinEmEdit"
                                    locale="es-ES"
                                    :min="fechaInicioEmEdit !== null ? fechaInicioEmEdit : proyectoDTO.proyecto.fechaInicio"
                                    :max="proyectoDTO.proyecto.fechaGarantia !== null ? proyectoDTO.proyecto.fechaGarantia: proyectoDTO.proyecto.fechaFin"
                                    width="350"
                                    @input="fechaFinEmDialogEdit = false"
                                ></v-date-picker>
                              </v-menu>
                            </v-col>
                          </v-row>
                        </v-form>
                      </v-card-text>
                      <v-card-actions class="pa-4">
                        <v-row class="d-flex justificacion-botonera mr-1">
                          <v-btn color="primary" class="mr-2" @click="saveEditEmpleadoEquipo">
                            {{ $t("bSave") }}
                          </v-btn>
                          <v-btn
                              :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                              @click="cancelEditEmpleadoEquipo"
                          >
                            {{ $t("bCancel") }}
                          </v-btn>
                        </v-row>
                      </v-card-actions>
                    </v-container>
                  </v-card>
                </v-dialog>
                <v-dialog
                content-class="rounded-xl"
                v-model="dialogEditEmployeeWorkTeam2"
                persistent
                max-width="1000px"
                @click:outside="cancelEditEmpleadoEquipo2"
            >
              <v-card class=" rounded-xl" color="background3">
                <v-container>
                  <h2 class="ml-5 pt-5 pb-5">{{ $t("tAddPeriod") }}</h2>
                  <v-row class="ml-5 pt-5 pb-5">
                    <h3 class="text_light">{{ editedItem.idCiaEmpleado + ' ' }}</h3>
                    <h3 class="ml-3">{{
                      editedItem.nombre + ' ' + editedItem.primerApellido + ' ' + editedItem.segundoApellido
                      }}</h3>
                  </v-row>
                  <v-card-text>
                    <v-form ref="formEmpleadoEquipo">
                      <v-row>
                        <v-col cols="12" sm="4" md="4">
                          <v-text-field
                              outlined
                              class="text-field-class"
                              v-model="dedicationPorcentageEdit"
                              :label="$t('lDedicationPercentage')"
                              :rules="[rules.val.required, rules.dedicationPorcentage, rules.val.numerico]"
                          ></v-text-field>
                        </v-col>
                        <!-- fecha inicio empleado -->
                        <v-col cols="12" sm="4" md="4">
                          <v-menu
                              class="px-4 ma-4"
                              v-model="fechaInicioEmDialogEdit"
                              :close-on-content-click="false"
                              :nude-right="40"
                              transition="scale-transition"
                              offset-y
                              min-width="auto"
                          >
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field
                                  outlined
                                  class="text-field-class"
                                  :value="setSeparatorToDatePickerDays(fechaInicioEmEdit)"
                                  :label="$t('lStartDate')"
                                  append-icon="mdi-calendar"
                                  @click:append="on.click"
                                  readonly
                                  :rules="[rules.val.required]"
                                  v-bind="attrs"
                                  v-on="on"
                              ></v-text-field>
                            </template>
                            <v-date-picker
                                v-model="fechaInicioEmEdit"
                                :min="proyectoDTO.proyecto.fechaInicio === null ? now : proyectoDTO.proyecto.fechaInicio"
                                :max="proyectoDTO.proyecto.fechaFin"
                                width="350"
                                locale="es-ES"
                                @input="fechaInicioEmDialogEdit = false"
                            ></v-date-picker>
                          </v-menu>
                        </v-col>
                        <!-- fecha fin empleado -->
                        <v-col cols="12" sm="4" md="4">
                          <v-menu
                              v-model="fechaFinEmDialogEdit"
                              :close-on-content-click="false"
                              :nude-right="40"
                              transition="scale-transition"
                              offset-y
                              min-width="auto"
                          >
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field
                                  outlined
                                  class="text-field-class"
                                  :value="setSeparatorToDatePickerDays(fechaFinEmEdit)"
                                  :label="$t('lEndDate')"
                                  append-icon="mdi-calendar"
                                  @click:append="on.click"
                                  readonly
                                  v-bind="attrs"
                                  v-on="on"
                              ></v-text-field>
                            </template>
                            <v-date-picker
                                v-model="fechaFinEmEdit"
                                locale="es-ES"
                                :min="fechaInicioEmEdit !== null ? fechaInicioEmEdit : proyectoDTO.proyecto.fechaInicio"
                                :max="proyectoDTO.proyecto.fechaGarantia !== null ? proyectoDTO.proyecto.fechaGarantia: proyectoDTO.proyecto.fechaFin"
                                width="350"
                                @input="fechaFinEmDialogEdit = false"
                            ></v-date-picker>
                          </v-menu>
                        </v-col>
                      </v-row>
                    </v-form>
                  </v-card-text>
                  <v-card-actions class="pa-4">
                    <v-row class="d-flex justificacion-botonera mr-1">
                      <v-btn color="primary" class="mr-2" @click="saveAddEmpleadoEquipo">
                        {{ $t("bSave") }}
                      </v-btn>
                      <v-btn
                          :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                          @click="cancelEditEmpleadoEquipo2"
                      >
                        {{ $t("bCancel") }}
                      </v-btn>
                    </v-row>
                  </v-card-actions>
                </v-container>
              </v-card>
            </v-dialog>
              </v-card>
            </v-tab-item>
            <!--          Pestaña de Rentabilidad-->
            <v-tab-item v-if="showRent">
              <rentabilidad
                  :key="rentabilidadKey"
                  :masPresupuesto="masPresupuesto"
                  @actualizarMasPresupuesto="actualizarMasPresupuesto"
                  @showMoreBudget="showMoreBudget"
                  ref="rentabilidad"
                  class="rounded-xl"
                  :tab-item-rentabilidad="true"
                  :proyecto="proyectoDTO"
                  @addPresupuesto="addPresupuesto"
              />
              <p>
              <v-row>
        <v-col cols="auto" class="ml-4"><span
            class="font-weight-bold">{{ $t('tNote') }}: </span>{{ $t('lMessageRentabilidad') }}
        </v-col>
      </v-row>
    </p>
            </v-tab-item>
            <!--          Pestaña de Documentación-->
            <v-tab-item>
              <v-card flat class="rounded-xl" color="background3">
                <v-row class="mx-3 my-3 d-flex justify-space-between">
                  <h3 class="ml-3">{{ $t("tOffers") }}</h3>
                  <v-btn :disabled="proyectoDTO.proyecto.idEstadoProyecto === 6 && !masPresupuesto && !showMoreBudgetOptions" class="mr-3" right color="primary"
                         @click="altaOferta"
                  >{{ $t("bAddOffert") }}
                  </v-btn>
                </v-row>
                <v-dialog
                    v-model="offerDialog"
                    ref="offerDialog"
                    persistent
                    max-width="1000px"
                    @click:outside="closeOffer()"
                >
                  <v-form ref="formOffer">
                    <v-card tile color="background3" class="pa-3">
                      <h2 class="ml-6 pt-3">{{ $t("tOffers") }}</h2>
                      <v-card-text>
                        <v-container>
                          <v-row>
                            <v-col cols="12" md="4">
                              <v-text-field
                                  outlined
                                  class="text-field-class mr-4"
                                  v-model="
                                          numeroVersion
                                        "
                                  :label="$t('lVersion')"
                                  @keypress="onlyForCurrencyMenos($event, numeroVersion)"

                                  :rules="[
                                          rules.val.required,
                                          rules.val.noNegativeValue,
                                        ]"
                                  type="number"
                                  min="0"
                              ></v-text-field>
                            </v-col>
                            <v-col cols="12" md="4">
                              <v-text-field
                                  outlined
                                  class="text-field-class mr-4"
                                  v-model="
                                          numeroRevision
                                        "
                                  :label="$t('lRevision')"
                                  @keypress="onlyForCurrencyMenos($event, numeroRevision)"
                                  :rules="[
                                          rules.val.required,
                                          rules.val.noNegativeValue,
                                        ]"
                                  type="number"
                                  min="0"

                              ></v-text-field>
                            </v-col>
                            <v-col cols="12" md="4">
                              <v-autocomplete
                                  outlined
                                  class="text-field-class"
                                  v-model="estadoOferta"
                                  return-object
                                  :items="offersStatus"
                                  :item-text="(item) => item.nombre.toString()"
                                  :label="$t('lState')"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  :rules="[rules.val.required]"
                              >
                              </v-autocomplete>
                            </v-col>
                          </v-row>
                          <v-row>
                            <v-col cols="12" md="6">
                              <v-file-input
                                  @change="getOfferFileName"
                                  outlined
                                  class="text-field-class adjuntar"
                                  :value="currentOfferFile"
                                  :rules="[rules.noSpecialCharactersFilename, rules.reservedFilenames, rules.maxLength100]"
                                  :label="$t('lFile')"
                              ></v-file-input>
                            </v-col>
                            <v-col cols="12" md="6">
                              <v-text-field
                                  :value="autorOferta"
                                  class="text-field-class"
                                  outlined
                                  readonly
                                  :label="$t('lAuthor')"
                                  clearable
                                  append-icon="mdi-magnify"
                                  @click="dialogEmpleadoSelector = true"
                                  @click:clear="
                                          selectedEmpleado = null;
                                        "
                              >
                              </v-text-field>
                            </v-col>
                          </v-row>
                          <empleado-selector
                              ref="employeesSelector"
                              :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                              :empleadoSelected.sync="selectedEmpleado"
                              :singleSelection="true"
                              @cancel="dialogEmpleadoSelector = false"
                              @save="saveEmpleadoSelector"
                              class="elevation-2"
                          >
                          </empleado-selector>
                        </v-container>
                      </v-card-text>
                      <v-card-actions class="mb-5">
                        <v-row class="d-flex justificacion-botonera mr-5">
                          <v-btn
                              class="mr-2"
                              color="primary"
                              @click="selectedEmpleado = null; !setChanges ? saveOffer()
                                          : createOffer()"
                              :disabled="!this.numeroRevision || !this.numeroVersion || !this.estadoOferta ||
                                                  !this.urlOffer || !this.validFilename || !this.reservedFilename || !this.maxLength100 ||
                                                   this.numeroRevision > 100 || this.numeroVersion > 100"
                          >
                            {{ $t("bSave") }}
                          </v-btn>
                          <v-btn
                              :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                              @click="closeOffer()"
                          >
                            {{ $t("bCancel") }}
                          </v-btn>
                        </v-row>
                      </v-card-actions>
                    </v-card>
                  </v-form>
                </v-dialog>
                <v-row class="my-3">
                  <v-col cols="12">
                    <componente-tabla
                        :headers="offersHeader"
                        :elements="offers"
                        :page.sync="page"
                        @page-count="pageCount = $event"
                        @downloadOfferEvent="getOfferFromLocal"
                        :items-per-page="itemsPerPage"
                        :call-edit="editOffer"
                        :call-delete="confirmDeleteOffer"
                        :call-active-item="activateOffers"
                        :flag-ofertas="true"
                    >
                    </componente-tabla>
                  </v-col>
                </v-row>

                <v-row class="mx-3 my-3 mt-5 d-flex justify-space-between">
                  <h3 class="ml-3">{{ $t("tOrders") }}</h3>
                  <v-btn
                      class="mr-3"
                      right
                      color="primary"
                      @click="altaPedido"
                      :disabled="proyectoDTO.proyecto.idEstadoProyecto === 6 || getOffers() <= 0 || employeeIsOnlyRT ? !showMoreBudgetOptions : false"
                  >{{ $t("bAddOrder") }}
                  </v-btn>
                </v-row>
                <v-dialog
                    v-model="ordersDialog"
                    persistent
                    max-width="1130px"
                    @click:outside="ordersDialog = false; $refs.formOrder.reset();"
                >
                  <v-form ref="formOrder">
                    <v-card tile color="background3" class="pa-4">
                      <v-row class="mx-3 my-3">
                        <h3 class="ml-2 mb-3">{{
                            $t("tOrders")
                          }}</h3>
                      </v-row>
                      <v-container>
                        <v-file-input
                            @change="getOrderFileName"
                            outlined
                            class="text-field-class"
                            :value="currentOrderFile"
                            :rules="[rules.noSpecialCharactersFilename, rules.reservedFilenames, rules.maxLength100]"
                            :label="$t('lFile')"
                        ></v-file-input>
                      </v-container>
                      <v-row class="mr-3 mb-3 justificacion-botonera">
                        <v-btn
                            class="mr-2"
                            color="primary"
                            @click="
                                            !setChanges
                                              ? saveOrder()
                                              : createOrder()
                                          "
                            :disabled="!this.uriOrder || !this.validFilename || !this.reservedFilename || !this.maxLength100"
                        >
                          {{ $t("bSave") }}
                        </v-btn>
                        <v-btn
                            :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                            @click="
                                            ordersDialog = false;
                                            $refs.formOrder.reset();
                                          "
                        >
                          {{ $t("bCancel") }}
                        </v-btn>
                      </v-row>
                    </v-card>
                  </v-form>
                </v-dialog>
                <v-row class="full-width">
                  <v-col cols="12">
                    <componente-tabla
                        :headers="ordersHeaders"
                        :elements="orders"
                        :page.sync="page"
                        @downloadOrderEvent="getOrderFromLocal"
                        @page-count="pageCount = $event"
                        :items-per-page="itemsPerPage"
                        :call-edit="editOrder"
                        :call-delete="confirmDeleteOrder"
                        :call-active-item="activateItem"
                        :flag-pedidos="true"
                    >
                    </componente-tabla>
                  </v-col>
                </v-row>
              </v-card>
            </v-tab-item>
          </v-form>
        </v-tabs-items>
        <v-row class="justificacion-botonera mr-6 my-3">
          <v-btn
              left
              class="mr-3"
              color="primary"
              @click="saveCreateProyect"
              :disabled="proyectoDTO.proyecto.idCiaRC === null || proyectoDTO.proyecto.idCiaRT === null || proyectoDTO.proyecto.idCiaSegundoRT === null || (showMoreBudgetOptions && (disabledSaveOffer || disabledSaveOrder))"
          >
            {{ $t("bSave") }}
          </v-btn>
          <v-btn right :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="cancel">
            {{ $t("bCancel") }}
          </v-btn>
        </v-row>
      </v-card>
    </template>
  </div>
</template>

<script>
import dialogAvisos from "@/components/Avisos/Dialog";
import {lineasNegocioService} from '@/services/mantenimiento/lineasNegocio.service'
import {proyectoService} from '@/services/proyectos/proyecto.service'
import validations from '@/mixins/validations'
import companySelector from "@/components/Selectores/CompaniaSelector";
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service";
import {estadosProyectoService} from "@/services/mantenimiento/estadosProyecto.service";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {tiposProyectosService} from "@/services/mantenimiento/tipoProyectos.service";
import {tipoDesarrolloService} from "@/services/mantenimiento/tiposDesarrollo.service";
import {rolesService} from "@/services/mantenimiento/roles.service";
import {estadosOfertaService} from "@/services/mantenimiento/estadosOferta.service";
import {ofertasService} from "@/services/mantenimiento/ofertas.service";
import {pedidosService} from "@/services/mantenimiento/pedidos.service";
import {tipoGestorDocumentacionService} from "@/services/mantenimiento/tiposGestorDocumentacion.service";
import rentabilidad from "@/components/Proyectos/RentabilidadTab";
import EmpleadoSelector from "@/components/Selectores/EmpleadoSelector";
import ClientesSelectorWithFrontPagination from "@/components/Selectores/ClientesSelectorWithFrontPagination"
import proyectoSelector from "@/components/Selectores/ProyectoSelector";
import LoadSpinner from "@/components/LoadSpinner";
import {companiaService} from '@/services/mantenimiento/compania.service.js';
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteTablaSelecable from '@/components/ComponenteTablaSelecable.vue';
import ComponenteTabla from '@/components/ComponenteTabla.vue';
import {consultasRentabilidadService} from "@/services/proyectos/consultasRentabilidad.service";
import * as path from "path";

const PROPUESTA = 3;
const PEDIDO = 6;
const ACUERDO = 4;

const originView = "Proyecto";
export default {
  name: "Proyecto",
  mixins: [dateFormatting],
  components: {
    EmpleadoSelector,
    rentabilidad,
    ClientesSelectorWithFrontPagination,
    proyectoSelector,
    LoadSpinner,
    ComponenteTablaSelecable,
    dialogAvisos,
    ComponenteTabla,
    companySelector
    },
  data() {
    return {
      masPresupuesto: false,
      showMoreBudgetOptions:false,
      disabledSaveOffer:true,
      disabledSaveOrder:true,
      rentabilidadKey: 0,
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
      numDaysTeamWork:null,
      //footer
      page: 1,
      pageCount: 0,
      itemsPerPage: 10,
      // Variables spinner
      dialogLoadSpinner: false,
      message: null,
      progressColor: "blue",

      
      itemKey: 'idCiaEmpleado',
      tabs: null,
      disabledTabs: [false, false, false, false, false],
      creatingProject: false,
      now: null,
      empleadoAdmin: null,
      tabItems: [  
        this.$t("tProyectData"),
        this.$t("tResponsible"),
        this.$t("tProyectWorkTeam"),
        this.$t("tProyectCostEffectiveness"),
        this.$t("tProyectDocumentation"),
      ],
      rules: {
        val: validations,
        maxLength125: (value) => {
          return (
              !value ||
              (value && value.trim().length <= 125) ||
              this.$t("lMaxLength125")
          );
        },

        maxLength300: (value) => {
          return (
              !value ||
              (value && value.trim().length <= 300) ||
              this.$t("lMaxLength300")
          );
        },

        dedicationPorcentage: (value) => {
          return (
             value >= 1 && value <= 100 || this.$t('lBiggerThan0LessThan100')
          )
        },
        valorEntero: (value) => {
          if (/[.,]/.test(value)) {
            return this.$t('lNumeroEntero');
            } 
    
},

        noSpecialCharacters: (value) => {
          value == null ? this.validName = false : this.validName = (/^[^\s\/\\?%*|"<>.,;=\xe5\xff\x00-\x1f\x7f][^\/\\?%*|"<>\x00-\x1f\x7f]*[^\s\/\\?%*|"<>.,;=\x00-\x1f\x7f]+$/gi).test(value);
          return (
              this.validName || this.$t("lNoSpecialCharacters")
          )
        },

        noSpecialCharactersFilename: (value) => {
          value == null ? this.validFilename = false : this.validFilename = (/^[\w\s-]+\.{1}[\w\s-]+$/).test(value.name);
          return (
              this.validFilename || this.$t("lNotEmptyNeitherSpecialCharacters")
          )
        },

        reservedNames: (value) => {
          value == null ? this.reservedName = false : this.reservedName = !(/^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)\s*$|^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)\s*\.+.*$/gi).test(value);
          return (
              this.reservedName || this.$t("lNoReservedNames")
          )
        },

        reservedFilenames: (value) => {
          value == null ? this.reservedFilename = false : this.reservedFilename = !(/^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)\s*$|^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)\s*\.+.*$/gi).test(value.name);
          return (
              this.reservedFilename || this.$t("lNoReservedNames")
          )
        },

        maxLength100: (value) => {
          value == null ? this.maxLength100 = false : this.maxLength100 = (value.name.length <= 100);
          return (
              this.maxLength100 || this.$t("lMaxLength100")
          )
        }


      },

      companiaDefault: {
        idCompania: null,
        nombre: null,
      },
      proyectoDTO: {
        equiposTrabajo: [],
        empleadosEquipo: [],
        ofertas: null,
        pedidos: null,
        validadores: [],
        proyecto: {
          idProyecto: null,
          idCliente: null,
          idCompania: null,
          nombre: null,
          fechaInicio: null,
          fechaFin: null,
          lugar: null,
          idProyectoPadre: 0,
          idTipoGestorDocumental: null,
          idLineaNegocio: null,
          fechaGarantia: null,
          fechaArranqueProyecto: null,
          observaciones: null,
          cliente: {
            nombre: null,
          },
          idCiaRC: null,
          idCiaRT: null,
          idCiaSegundoRT: null,
          proyectoPadre: {
            nombre: null
          },
        },
      },

      //Variables de DATOS DEL PROYECTO
      dialogListaClientes: false,
      dialogListaCompanias: false,
      disableEstadoProyecto: true,
      dialogProyectoSelector: false,
      selectedProyecto: null,
      cliente: [],
      clienteSelected: "",
      companiaSelected: null,
      compania: [],
      estadosProyecto: [],
      lugar: ["Oficina", "Cliente"],
      tiposDesarrollo: [],
      tiposProyecto: [],
      tiposGestionDocumental: [],
      unidadesEjecucion: [],
      lineasNegocio: [],
      fechaFinDialog: false,
      fechaInicioDialog: false,
      fechaGarantiaDialog: false,
      fechaArranqueProyectoDialog: false,
      nombreProyectoPadreCompuesto: null,

      //Variables de DATOS DE PROYECTOS HIJOS
      sonProject: [],

      //Variables del usuario loggeado
      userLoggedInRoles: null,
      userLoggedInIdCia: null,
      roles: [],
      showRentabilidad: false,

      //Variables de RESPONSABLES
      responsablesComerciales: [],
      responsablesTecnicos: [],
      validatorDialog: false,
      allValidators: [],
      validatorsSelected: [],
      validatorSearch: "",
      lastRTidCiaBeforeChange: null,
      RTDisabled: true,

      //Variables de EQUIPO DE TRABAJO
      workTeamDialog: false,
      allWorkTeam: [],
      workTeamSelected: [],
      workTeam: [],
      workTeamSearch: "",
      fechaInicioEmDialog: false,
      fechaInicioEmDialogEdit: false,
      fechaFinEmDialog: false,
      fechaFinEmDialogEdit: false,
      fechaInicioEm: "",
      fechaFinEm: "",
      fechaInicioEmEdit: "",
      fechaFinEmEdit: "",
      dialogEditEmployeeWorkTeam: false,
      dialogEditEmployeeWorkTeam2: false,
      editedIndex: -1,
      editedItem: {
        idCiaEmpleado: null,
        nombre: null,
        primerApellido: null,
        segundoApellido: null,
        oficina: null,
        puesto: null,
        fechaInicio: null,
        fechaFin: null,
        idPeriodo: 0,
        dedicacion: 0
      },
      defaultEditItem: {
        idCiaEmpleado: null,
        nombre: null,
        primerApellido: null,
        segundoApellido: null,
        oficina: null,
        puesto: null,
        fechaInicio: null,
        fechaFin: null,
      },

      //Variables de DOCUMENTACIÓN
      currentOfferFile: null,
      currentOrderFile: null,
      fileFromOffer: null,
      nombreFicheroOferta: null,
      offers: [],
      offersStatus: [],
      offerSelected: [],
      offerDialog: false,
      ordersDialog: false,
      orders: [],
      orderSelected: [],
      selectedEmpleado: null,
      autorOferta: null,
      dialogEmpleadoSelector: false,
      setChanges: false,
      numeroVersion: null,
      numeroRevision: null,
      estadoOferta: null,
      urlOffer: null,               // Nombre completo de la oferta subida cuando se adjunta
      uriOrder: null,
      offerFile: null,
      orderFile: null,
      validFilename: null,

      dedicationPorcentage: 0,
      dedicationPorcentageEdit: 0,

      showRent: true,
      //Headers de las tablas
      offersHeader: [
        {text: this.$t('lOffer'), value: 'url', sortable: true, align: 'left', width: '30%', class: "headerTableColor"},
        {
          text: this.$t('lAuthor'),
          value: 'autor',
          sortable: true,
          align: 'left',
          filterable: true,
          width: '15%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lVersion'),
          value: 'numeroVersion',
          align: 'left',
          sortable: false,
          width: '15%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lRevision'),
          value: 'numeroRevision',
          align: 'left',
          sortable: false,
          width: '15%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lState'),
          value: 'estadoOferta',
          align: 'left',
          sortable: false,
          width: '15%',
          class: "headerTableColor"
        },
        {value: 'actions', align: 'right', sortable: false, width: '10%', class: "headerTableColor"}
      ],
      headers: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '20%'},
        {text: this.$t('lName'), value: 'fullName', sortable: true, align: 'left', filterable: true, width: '80%'},
      ],
      headersSons: [
        {text: 'Código', value: 'idProyecto', sortable: false, align: 'left', width: '10%', class: "headerTableColor"},
        {text: 'Nombre', value: 'nombre', sortable: false, align: 'left', width: '12%', class: "headerTableColor"},
        {
          text: 'Estado',
          value: 'estadoProyecto.nombre',
          sortable: false,
          align: 'left',
          width: '15%',
          class: "headerTableColor"
        },
        {
          text: 'Cliente',
          value: 'cliente.nombre',
          sortable: true,
          align: 'left',
          width: '15%',
          class: "headerTableColor"
        },
        {
          text: 'Responsable Comercial',
          value: 'full_nameRC',
          sortable: false,
          align: 'left',
          width: '15%',
          class: "headerTableColor"
        },
        {
          text: 'Responsable Técnico',
          value: 'full_nameRT',
          sortable: false,
          align: 'left',
          width: '15%',
          class: "headerTableColor"
        },
        {
          text: 'Fecha inicio',
          value: 'fechaInicio',
          sortable: true,
          align: 'left',
          width: '15%',
          class: "headerTableColor"
        },
        {text: 'Fecha fin', value: 'fechaFin', sortable: true, align: 'left', width: '15%', class: "headerTableColor"},
        {
          text: 'Fecha Garantía',
          value: 'fechaGarantia',
          sortable: false,
          align: 'left',
          width: '15%',
          class: "headerTableColor"
        },

      ],
      validatorsHeaders: [
        {
          text: this.$t('lCode'),
          value: 'idCiaEmpleado',
          sortable: true,
          align: 'left',
          width: '12%',
          class: "headerTableColor"
        },
        {
          text: this.$t('lName'),
          value: 'fullName',
          sortable: true,
          align: 'left',
          filterable: true,
          width: '78%',
          class: "headerTableColor"
        },
        {value: 'actions', align: 'right', sortable: false, width: '10%', class: "headerTableColor"}
      ],
      workTeamHeaders: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', class: "headerTableColor"},
        {
          text: this.$t('lName'),
          value: 'fullName',
          sortable: true,
          align: 'left',
          filterable: true,
          class: "headerTableColor"
        },
        {text: this.$t('lOffice'), value: 'oficina.nombre', align: 'left', sortable: false, class: "headerTableColor"},
        {
          text: this.$t('lDedicationPercentage'),
          value: 'dedicacion',
          align: 'left',
          sortable: false,
          class: "headerTableColor"
        },
        {text: this.$t('lPosition'), value: 'puesto.nombre', align: 'left', sortable: false, class: "headerTableColor"},
        {text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: false, class: "headerTableColor"},
        {text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, class: "headerTableColor"},
        {text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, class: "headerTableColor"},

      ],
      ordersHeaders: [
        {text: this.$t('lOrder'), value: 'uri', sortable: true, align: 'left', width: '45%', class: "headerTableColor"},
        {
          text: this.$t('lAuthor'),
          value: 'autor',
          sortable: true,
          align: 'left',
          filterable: true,
          width: '45%',
          class: "headerTableColor"
        },
        {value: 'actions', align: 'right', sortable: false, width: '10%', class: "headerTableColor"}
      ],
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
      employeeIsOnlyRT: false,
      employeeIsAdmin : false, 
    }
  },
  watch: {
    ordersDialog(newValue) {
      if (!newValue) {
        this.$refs.formOrder.currentOrderFile = ""
      }
    }
  },
  methods: {
	  showMoreBudget(valor){
		  this.showMoreBudgetOptions=valor;
	  },
    getLineasNegocio(unidadEjecucion) {
      lineasNegocioService.getAllLineasNegocio(unidadEjecucion).then(response => {
        this.lineasNegocio = response.data
      })
    },
    actualizarMasPresupuesto(valor) {
      this.masPresupuesto = valor;
    },
    activarSpinner() {
      this.dialogLoadSpinner = true
    },
    desactivarSpinner() {
      this.dialogLoadSpinner = false
    },
    onlyForCurrency($event, item) {
        if (((item + "").includes(",") || (item + "").includes(".")) && (item.toString().length > 4)) {
            $event.preventDefault();
            }
    },
    onlyForCurrencyMenos($event, item) {
        if (((item + "").includes(",") || (item + "").includes(".")) && (item.toString().length > 3)) {
            $event.preventDefault();
            }
    },

    nextDay(date) {
    const nextDate = new Date(date);
    nextDate.setDate(nextDate.getDate() + 1);
    return nextDate.toISOString().split('T')[0];
  },
    addPresupuesto(plusBudget, newFinalDate) {
      if (newFinalDate !== undefined && plusBudget !== undefined) {
        if (newFinalDate < this.proyectoDTO.proyecto.fechaFin) {
          this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lWarningNewProjectEndDate'), true, true)
          this.$refs.modalDialog.popUpPromise()
              .then((result) => {
                if (result.isConfirmed) {
                  this.message = this.$t('lUpdatingProfitability')
                  this.activarSpinner()
                  //Obtengo la lista de fechas de los meses que se van a eliminar la rentabilidad
                  let monthsDeleted = this.getMonthsDeleted(newFinalDate, this.proyectoDTO.proyecto.fechaFin)
                  consultasRentabilidadService.deleteRentabilidadEjecucionMonth(monthsDeleted, this.proyectoDTO.proyecto.idProyecto)
                } else {
                  return
                }
                this.message = this.$t('lUpdatingProfitability')
                this.packedData(plusBudget, newFinalDate)
                this.rentabilidadKey++ //Esta key se ha usado para rerenderizar el componente rentabilidad
              })
        } else {
          this.activarSpinner()
          this.packedData(plusBudget, newFinalDate)
          this.rentabilidadKey++ //Esta key se ha usado para rerenderizar el componente rentabilidad
        }
      }
    },
    packedData(plusBudget, newFinalDate) {
      //Actualización del valor de la oferta
      this.$refs.rentabilidad.estadosOfertaProyecto.valorOferta =
          parseFloat(this.$refs.rentabilidad.estadosOfertaProyecto.valorOferta) + parseFloat(plusBudget)
      //Guardado de la oferta
      this.$refs.rentabilidad.saveEstadosOferta()

      //Actualización de la fecha fin
      this.proyectoDTO.proyecto.fechaFin = newFinalDate

      //Guardado de los datos de rentabilidad
      //this.$refs.rentabilidad.saveEjecuciones()


      //Actualización del proyecto
      proyectoService.updateProject(this.proyectoDTO.proyecto.idProyecto, this.proyectoDTO)
          .then(() => {
            this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
            this.$refs.rentabilidad.showEditPresupuesto = false
            this.$refs.rentabilidad.plusBudget = ''
            this.$refs.rentabilidad.newFinalDate = ''
            this.$refs.rentabilidad.resetData()
    

          }).catch((error) => {

        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
          .finally(() => {
            this.desactivarSpinner()
          })

    },
    getMonthsDeleted(newFinalDate, finalDate) {
      //newFinalDate es a la fecha a la que se ha acortado el proyecto
      //finalDate es la fecha final inicialmente del proyecto

      let newFinalDateFormat = new Date(newFinalDate)
      let finalDateFormat = new Date(finalDate)

      let newFinalDateMonth = newFinalDateFormat.getMonth() + 1
      let finalDateMonth = finalDateFormat.getMonth() + 1
      let diffMonths = 0
      //En el caso de que el mes actualizado Ej:  12 > 9
      if (finalDateMonth > newFinalDateMonth) {
        diffMonths = finalDateMonth - newFinalDateMonth
      } else { //En el caso de que el mes actualizado con cambio de año:  1 > 9
        diffMonths = 12 - newFinalDateMonth + finalDateMonth
      }
      // diffMonths será la diferencia de meses

      //A continuación se busca obtener tantas fechas como meses se haya recortado el proyecto
      //se buscará el dia uno de cada fecha porque en bbdd se guardan los datos como dia 1
      //Ire sumando tantos meses a la nueva fecha final como meses se haya retrasado el proyecto
      //de cara a obtener todos los meses recortados

      //Array donde guardaré los meses
      const dateList = []

      let counter = 1
      do {
        //Inicialización
        let mes = newFinalDateFormat.getMonth() + counter
        let year = newFinalDateFormat.getFullYear()
        //En el caso de que se sumen meses y pasen de diciembre se resetea la variable del mes y se suma un año
        if (mes === 12) {
          mes = 0
          year++
        }
        //Creación de la fecha
        let date = new Date(year, mes, 1)
        counter++
        dateList.push(date.getFullYear() + '-' + (date.getMonth() + 1) + '-' + '01')
        diffMonths--
      } while (diffMonths !== 0)

      return dateList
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
    proveProgressDegree(ejecuciones) {
     
      let sumGradoAvance = 0
      for (let month in ejecuciones) {
        for (let cell of ejecuciones[month]) {
          if (cell.idTipoCalculoRentabilidad === 1) {
            sumGradoAvance += +cell.valor
          }
        }
      }

      return sumGradoAvance === 100
    },
    deshabilitarPaginacion(pageCount) {
      return pageCount !== 1
    },
    getDefaultCompany() {
      companiaService.getCompaniaDefault()
          .then((response) => {
            this.companiaDefault.idCompania = response.data.idCompania
            this.companiaDefault.nombre = response.data.nombre
            this.proyectoDTO.proyecto.idCompania = response.data.idCompania     // Si no se selecciona ninguna compañia por defecto, es FUTURE SPACE.
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    getUserLoggedInRolesAndIdCia() {
      let user = JSON.parse(this.$store.getters.user)
      this.userLoggedInRoles = user.roles
      this.userLoggedInIdCia = user.idCiaEmpleado
      this.getUserRoles()
      this.checkUserRoles()
      this.checkAdmin()
    },
    checkAdmin(){
      if( this.roles.includes('ROLE_ADMIN') ){
        this.empleadoAdmin = true
      }
      else{
        this.empleadoAdmin = false
      }
    },
    getUserRoles() {
      this.userLoggedInRoles.forEach((rol, index) => {
        this.roles[index] = this.userLoggedInRoles[index].nombre;
      });
    },
    isOnlyRT() {
      if (this.roles !== undefined) {
        //En el caso de que sea PL y no sea los demás, se deahabilitarán las opciones de añadir pedido y cambiar el estado del proyecto
        this.employeeIsOnlyRT = this.roles.includes("ROLE_JEFE_PROYECTO") &&
            !this.roles.includes("ROLE_ADMIN") &&
            !this.roles.includes("ROLE_RESP_COMERCIAL") &&
            !this.roles.includes("ROLE_DIRECTOR");
      } else {
        this.employeeIsOnlyRT = false
      }
    },
    checkUserRoles() {
      if (this.roles.includes("ROLE_ADMIN") || this.userLoggedInIdCia === this.proyectoDTO.proyecto.idCiaRT ||
          this.userLoggedInIdCia === this.proyectoDTO.proyecto.idCiaRC) {
        this.showRentabilidad = true
      }
    },
    estadosProyectoSinRentabilidadRC(proyecto){

      /****************************************************************************************************************
       * En este método se encontró un error debido a que en el desplegable que muestra los estados de un proyecto    *
       * no se mostraba correctamente el estado "pedido", había que seleccionar otro cualquiera para que se mostrara, *
       * ahora al desplegar el combo se muestran todos los estados del diagrama de flujo correctamente.               *
       ****************************************************************************************************************/

      /*const valueToRemove = this.estadosProyecto[3]; 
      const estadosProyectoRcSinRentabilidad = this.estadosProyecto.filter(element => element !== valueToRemove);
      if( this.$route.params.originView === 'responsableComercial' && this.proyectoDTO.proyecto.idEstadoProyecto === 4 && proyecto.estadoRentabilidad === undefined){
          return estadosProyectoRcSinRentabilidad
      }
      else{*/
      return this.estadosProyecto /*Se devuelve directamente el array con todos los estados.*/
      //}
    },

    saveClienteSelector(cliente) {
      this.dialogListaClientes = false
      cliente != null ?
          this.proyectoDTO.proyecto.cliente = cliente :
          this.proyectoDTO.proyecto.cliente = null
      this.proyectoDTO.proyecto.idCliente = this.proyectoDTO.proyecto.cliente.idCliente
      this.clienteSelected = cliente.nombre
    },
    saveCompaniaSelector(compania) {
      this.dialogListaCompanias = false
      compania != null ?
          this.proyectoDTO.proyecto.compania = compania :
          this.proyectoDTO.proyecto.compania = this.companiaDefault
      if (compania == null) {
        this.proyectoDTO.proyecto.compania = this.companiaDefault
      }

      this.proyectoDTO.proyecto.idCompania = this.proyectoDTO.proyecto.compania.idCompania
      //this.companiaSelected = compania.nombre
      this.companiaSelected = this.companiaSelected == null ? this.companiaDefault.nombre : compania.nombre;
    },
    saveEmpleadoSelector(empleado) {
      if (empleado[0] !== null && empleado[0] !== undefined) {
        this.selectedEmpleado = empleado[0]
        this.autorOferta = empleado[0].idCiaEmpleado + ' - ' +
            empleado[0].nombre + ' ' +
            empleado[0].primerApellido + ' ' +
            empleado[0].segundoApellido
      } else {
        this.selectedEmpleado = null
        this.autorOferta = null
      }
      this.dialogEmpleadoSelector = false
    },
    saveProyectoSelector(proyectoPadre) {
      if (proyectoPadre[0].idProyecto !== this.proyectoDTO.proyecto.idProyecto && proyectoPadre[0].idProyecto !== undefined) {
        this.dialogProyectoSelector = false
        this.selectProyectoPadre = proyectoPadre != null ? proyectoPadre[0] : null
        this.nombreProyectoPadreCompuesto = this.selectProyectoPadre.idProyecto + ' - ' + this.selectProyectoPadre.nombre
        this.proyectoDTO.proyecto.idProyectoPadre = this.selectProyectoPadre.idProyecto
        this.proyectoDTO.proyecto.nombreProyectoPadre = this.selectProyectoPadre.nombre
        this.dialogProyectoSelector = false
      } else {
        this.gestionAvisos('warning', this.$t('tErrorAlert'), this.$t('tErrorFatherProject'), false, false)
        this.dialogProyectoSelector = false
        this.selectProyectoPadre = null
        this.nombreProyectoPadreCompuesto = ''
      }
    },
    getProjectInfo() {
      proyectoService.retrieveProjectInfo(this.$route.params.id)
          .then((response) => {
            this.verificarSiTieneRentabilidad(response.data.proyecto.idTipoProyecto,response.data.proyecto.idEstadoProyecto)
            this.getLineasNegocio(response.data.proyecto.idUnidadEjecucion)
            this.proyectoDTO = response.data
            this.workTeamSelected = this.proyectoDTO.empleadosEquipo
            this.offers = this.proyectoDTO.ofertas
            this.orders = this.proyectoDTO.pedidos
            this.validatorsSelected = this.proyectoDTO.validadores
            this.lastRTidCiaBeforeChange = this.proyectoDTO.proyecto.idCiaRT
            this.nombreProyectoPadreCompuesto = ('{} - {}', this.proyectoDTO.proyecto.idProyectoPadre.toString(), this.proyectoDTO.proyecto.nombreProyectoPadre)
            this.clienteSelected = this.proyectoDTO.proyecto.nombreCliente
            this.companiaSelected = this.proyectoDTO.proyecto.nombreCompania
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    getEstadosProyecto() {
      let filteredActive = true;
      estadosProyectoService.retrieveEstadosProyectoList(filteredActive)
          .then((response) => {

            for(let i=0; i<response.data.length; i++){
                let estado = response.data[i].idEstadoProyecto
                if( estado == 3 || estado == 4 || estado == 6 || estado == 351 || estado == 5 || estado == 7 || estado == 352){
                  this.estadosProyecto.push( response.data[i] )
                }
              }

          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    getEU() {
      this.unidadesEjecucion = [];
      let filteredActive = true;
      unidadesEjecucionService.getEU(filteredActive)
          .then((response) => {
            this.unidadesEjecucion = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    getAllResponsablesComerciales() {
      this.responsablesComerciales = []
      empleadosService.getRcs()
          .then((response) => {
            this.responsablesComerciales = response.data

          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    getAllResponsablesTecnicos() {
      this.responsablesTecnicos = []
      empleadosService.getRts()
          .then((response) => {
            this.responsablesTecnicos = response.data

          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
 
    getProjectTypes() {
      this.tiposProyecto = []
      let filterActive = true;
      tiposProyectosService.retrieveTiposProyectos(filterActive)
          .then((response) => {
            this.tiposProyecto = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    getAllTiposDesarrollo() {
      let filterActive = true
      tipoDesarrolloService.getAllTiposDesarrollo(filterActive)
          .then((response) => {
            this.tiposDesarrollo = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    getAllTiposGestorDocumentacion() {
      tipoGestorDocumentacionService.getAllTiposGestorDocumentacion()
          .then((response) => {
            this.tiposGestionDocumental = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    getAllValidators() {
      this.allValidators = []
      proyectoService.getEmpleadosCanBeValidators().then((response) => {
        this.allValidators = response.data
        let indexRT = this.allValidators.findIndex(empleado => empleado.idCiaEmpleado ===
            this.proyectoDTO.proyecto.idCiaRT)
        if (indexRT !== -1) {
          this.allValidators.splice(indexRT, 1)
        }

      }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
    },
    getOffersStatus() {
      this.offersStatus = []
      estadosOfertaService.getAllEstadosOferta(true)
          .then((response) => {
            this.offersStatus = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    getSonsProjects() {
      if (this.$route.params.id === undefined) {
        this.sonProject = []
        return
      }
      proyectoService.getSonProjects(this.$route.params.id)
          .then((response) => {
            this.sonProject = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    selectRT() {
        let indexRT = this.proyectoDTO.validadores.findIndex(empleado =>
            empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT)
            
        if (indexRT !== -1) {
          this.proyectoDTO.validadores.splice(indexRT, 1)
        }
        if (this.lastRTidCiaBeforeChange !== null && this.proyectoDTO.empleadosEquipo !== null) {
          
          indexRT = this.proyectoDTO.empleadosEquipo.findIndex(empleado =>
              empleado.idCiaEmpleado === this.lastRTidCiaBeforeChange)
              
          if (indexRT !== -1) {
            this.proyectoDTO.empleadosEquipo.splice(indexRT, 1)
          }

        }
        this.lastRTidCiaBeforeChange = this.proyectoDTO.proyecto.idCiaRT
        if (this.proyectoDTO.empleadosEquipo === null) {
          this.proyectoDTO.empleadosEquipo = []
        }
        if (this.proyectoDTO.proyecto.idCiaRT !== undefined && this.proyectoDTO.proyecto.idCiaRT !== null) {
          let date = new Date()
          let day = date.getDate()
          let month = date.getMonth() + 1
          let year = date.getFullYear()
          let indexRT = this.proyectoDTO.empleadosEquipo.findIndex(empleado =>
              empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT)
          if (indexRT === -1) {
            
            for (const empleado of this.responsablesTecnicos) {
              if (empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT) {
                let empleadoEncontrado = {
                  idCiaEmpleado: empleado.idCiaEmpleado,
                  nombre: empleado.nombre,
                  primerApellido: empleado.primerApellido,
                  segundoApellido: empleado.segundoApellido,
                  oficina: null,
                  puesto: empleado.puesto,
                  dedicacion: 0,
                  fechaInicio: this.parseDate(year + (month < 10 ? "-0" + month : "-" + month) + (day < 10 ? "-0" + day : "-" + day)),
                  fechaFin: null
                }
                
                this.proyectoDTO.empleadosEquipo.push(empleadoEncontrado)
                
                this.workTeamSelected = this.proyectoDTO.empleadosEquipo
              }
            }
          }
        }
        this.getAllValidators()
        if(this.creatingProject == true){
          this.proyectoDTO.proyecto.idCiaSegundoRT = this.proyectoDTO.proyecto.idCiaRT
        }
    },
    selectRT2(){

    },
    /*RESPONSABLES*/
    saveVal(val) {
      this.validatorsSelected = val
    },
    saveValidators() {
      this.proyectoDTO.validadores = this.validatorsSelected
      this.validatorDialog = false
      this.validatorSearch = ''
    },
    cancelValidators() {
      this.validatorDialog = false
      this.validatorSearch = ''
      this.validatorsSelected = this.proyectoDTO.validadores
    },
    deleteValidator(item) {
      let index = this.proyectoDTO.validadores.indexOf(item)
      this.proyectoDTO.validadores.splice(index, 1)
      this.validatorsSelected = this.proyectoDTO.validadores
    },

    /*EQUIPO DE TRABAJO*/
    getAllWorkTeam() {
      this.allWorkTeam = []
      rolesService.retrieveRolesExcept(8)
          .then((response) => {
            this.allWorkTeam = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    saveEquipo(equipo) {
      this.workTeamSelected = equipo
      
    },
    saveWorkTeam() {
      
      if (this.$refs.formWorkTeam.validate()) {
        for (const empleado of this.workTeamSelected) {
          let emAux = empleado
          let indexEmSelected = this.proyectoDTO.empleadosEquipo.findIndex(empleadoE =>
              empleadoE.idCiaEmpleado === emAux.idCiaEmpleado
          )
          if (indexEmSelected === -1) {
            emAux.fechaInicio = this.parseDate(this.fechaInicioEm)
            emAux.fechaFin = this.parseDate(this.fechaFinEm)
            emAux.dedicacion = this.dedicationPorcentage

            this.proyectoDTO.empleadosEquipo.push(emAux)
          }
        }
        this.proyectoDTO.empleadosEquipo = this.workTeamSelected
        this.$refs.componenteTablaSelecableWorkTeam.selectedObject = this.workTeamSelected
        this.closeSaveEquipoTrabajo()
      }
    },
    saveEditEmpleadoEquipo() {
      
      if (this.$refs.formEmpleadoEquipo.validate()) {
        let empleadoEdit = this.proyectoDTO.empleadosEquipo.find(empleado =>
            empleado.idCiaEmpleado === this.editedItem.idCiaEmpleado)
        if (empleadoEdit !== null) {
          empleadoEdit.fechaInicio = this.parseDate(this.fechaInicioEmEdit)
          empleadoEdit.fechaFin = this.parseDate(this.fechaFinEmEdit)
          empleadoEdit.dedicacion = this.dedicationPorcentageEdit
          this.proyectoDTO.empleadosEquipo.splice(this.editedIndex, 1)
          this.proyectoDTO.empleadosEquipo.push(empleadoEdit)
        }
        this.closeEditEmpleadoEquipo()
      }
    },
    cancelEditEmpleadoEquipo() {
      this.closeEditEmpleadoEquipo()
    },


    






    saveAddEmpleadoEquipo() {
      
      if (this.$refs.formEmpleadoEquipo.validate()) {

        let empleadoEdit = this.editedItem
        //let empleadoEdit = this.proyectoDTO.empleadosEquipo.find(empleado =>
            //empleado.idCiaEmpleado === this.editedItem.idCiaEmpleado)
        //if (empleadoEdit !== null) {
          empleadoEdit.fechaInicio = this.parseDate(this.fechaInicioEmEdit)
          empleadoEdit.fechaFin = this.parseDate(this.fechaFinEmEdit)
          empleadoEdit.dedicacion = this.dedicationPorcentageEdit
          empleadoEdit.idPeriodo = 1
          //this.proyectoDTO.empleadosEquipo.splice(0, 0)

          //this.proyectoDTO.empleadosEquipo.splice(this.editedIndex, 1)
          this.proyectoDTO.empleadosEquipo.push(empleadoEdit)          
        //}
        this.closeEditEmpleadoEquipo2()
      }
    },
    cancelEditEmpleadoEquipo2() {
      this.closeEditEmpleadoEquipo2()
    },











    cancelWorkTeam() {
      this.workTeamSelected = this.proyectoDTO.empleadosEquipo
      this.$refs.componenteTablaSelecableWorkTeam.selectedObject = this.workTeamSelected
      this.closeSaveEquipoTrabajo()
    },
    editEmployeeWorkTeam(item) {
      this.editedIndex = this.proyectoDTO.empleadosEquipo.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.fechaInicioEmEdit = (this.editedItem.fechaInicio !== null && this.editedItem.fechaInicio !== "") ? this.editedItem.fechaInicio.split('/').reverse().join('-') : null
      this.fechaFinEmEdit = (this.editedItem.fechaFin !== null && this.editedItem.fechaFin !== "") ? this.editedItem.fechaFin.split('/').reverse().join('-') : null
      this.dedicationPorcentageEdit = this.editedItem.dedicacion
      this.dialogEditEmployeeWorkTeam = true
    },
    deleteWorkTeam(item) {
      if(this.proyectoDTO.proyecto.idCiaRT===item.idCiaEmpleado){
        this.gestionAvisos('warning', this.$t('tWarning'),this.$t("lWarningDeletePL"))
      }else{
        this.gestionAvisos('question', this.$t("tInfoAlert"), this.$t("lDeleteEmployeeWorkTeam"), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.editedIndex = this.proyectoDTO.empleadosEquipo.indexOf(item)
              this.proyectoDTO.empleadosEquipo.splice(this.editedIndex, 1)
              this.workTeamSelected = this.proyectoDTO.empleadosEquipo
              this.resetEditedItem()
            }
          })

      }
      
    },





 
    añadirNuevoPeriodoTrabajo(item) {
      this.editedIndex = this.proyectoDTO.empleadosEquipo.indexOf(item)
      this.editedItem = Object.assign({}, item)
      this.fechaInicioEmEdit = (this.editedItem.fechaInicio !== null && this.editedItem.fechaInicio !== "") ? this.editedItem.fechaInicio.split('/').reverse().join('-') : null
      this.fechaFinEmEdit = (this.editedItem.fechaFin !== null && this.editedItem.fechaFin !== "") ? this.editedItem.fechaFin.split('/').reverse().join('-') : null
      this.dedicationPorcentageEdit = this.editedItem.dedicacion
      this.dialogEditEmployeeWorkTeam2 = true
    },







    closeSaveEquipoTrabajo() {
      this.workTeamDialog = false
      this.resetEditedItem()
      this.workTeamSearch = ''
      this.fechaInicioEm = ''
      this.fechaFinEm = ''
      this.dedicationPorcentage = ''
      this.$refs.formWorkTeam.reset()
    },
    closeEditEmpleadoEquipo() {
      this.dialogEditEmployeeWorkTeam = false
      this.resetEditedItem()
      this.fechaInicioEmEdit = ''
      this.fechaFinEmEdit = ''
      this.$refs.formEmpleadoEquipo.reset()
    },




    closeEditEmpleadoEquipo2() {
      this.dialogEditEmployeeWorkTeam2 = false
      this.resetEditedItem()
      this.fechaInicioEmEdit = ''
      this.fechaFinEmEdit = ''
      this.$refs.formEmpleadoEquipo.reset()
    },




    resetEditedItem() {
      this.editedItem = Object.assign({}, this.defaultEditItem)
      this.editedIndex = -1
    },
    /*DOCUMENTACIÓN*/
    altaOferta() {
      this.setChanges = true
      this.offerDialog = true
      ofertasService.emptyOffer().then((response) => {
        this.offerSelected = response.data
        this.offerSelected.idOferta = -1
        this.offerSelected.idProyecto = this.proyectoDTO.proyecto.idProyecto
        this.offerSelected.proyecto = this.proyectoDTO.proyecto
      }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
      this.masPresupuesto=false;
    },
    closeOffer() {
	    this.offerDialog=false
	    this.selectedEmpleado = null
			this.autorOferta = null
			this.$refs.formOffer.reset()
      this.offerSelected = Object.assign({}, [])
      this.numeroVersion = null
      this.desactivarSpinner()
      this.numeroRevision = null
      this.estadoOferta = null
      this.autorOferta = null
    },
    createOffer() {
      if(this.showMoreBudgetOptions==true && this.estadoOferta.idEstadoOferta==1){
        this.disabledSaveOffer = false
      }
      if (this.$refs.formOffer.validate()) {
        this.message = this.$t("lOnlySaving")
        this.activarSpinner()
        this.offerSelected.numeroVersion = parseInt(this.numeroVersion)
        this.offerSelected.numeroRevision = parseInt(this.numeroRevision)
        this.offerSelected.url = this.urlOffer
        this.offerSelected.autor = this.autorOferta

        this.offerSelected.numeroOferta = 1
        this.offerSelected.idResponsableComercial = this.proyectoDTO.proyecto.idCiaRC
	      
	      let offerDTO = {
		      'numeroOferta': this.offerSelected.numeroOferta,
		      'numeroVersion':  this.offerSelected.numeroVersion,
		      'numeroRevision': this.offerSelected.numeroRevision,
		      'idEstadoOferta': this.estadoOferta.idEstadoOferta,
		      'idResponsableComercial': this.offerSelected.idResponsableComercial,
		      'idProyecto': this.offerSelected.idProyecto,
		      'autor': this.offerSelected.autor
	      }
	      ofertasService.createOffers(offerDTO,this.offerFile).then(() => {
		      this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
		      this.closeOffer()
		      this.getProjectInfo()
           this.setChanges = false
		      
	      }).catch((error) => {
		      this.gestionAvisos('error', this.$t('tErrorAlert'),
				      this.$t('e' + error.response.headers["errorKey"]), false, false)
              this.desactivarSpinner()
	      })
	      
	     

      }
    },
    editOffer(item) {
      this.setChanges = false
      this.offerSelected = Object.assign({}, item)
      this.autorOferta = this.offerSelected.autor
      this.numeroVersion = this.offerSelected.numeroVersion
      this.numeroRevision = this.offerSelected.numeroRevision
      this.estadoOferta = this.offerSelected.estadoOferta
      this.urlOffer = this.offerSelected.url
	    
	    let filename = path.normalize(this.urlOffer)
	    filename = filename.replaceAll('\\','/')
	    filename = path.basename(filename)
	    
      this.currentOfferFile = new File([""], filename, {
        type: 'application/*',
      });
      this.offerDialog = true
    },
    getOfferFromLocal(idOferta) {
      ofertasService.downloadOffer(idOferta)
          .then((response) => {
            let blob = new Blob([response.data], {type: 'application/*'})
            let name = response.headers.downloadfilename
            // Se procesa la respuesta
            const url = window.URL.createObjectURL(blob)
            const link = document.createElement('a')
            link.href = url
            link.setAttribute('download', name)
            document.body.appendChild(link)
            link.click()
            document.parentNode.removeChild(link)

          }).catch((error) => {
            if(error&&error.response&&error.response.header){
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
            }
          })
    },
    saveOffer() {
      if (this.$refs.formOffer.validate()) {
        this.offerSelected.numeroVersion = parseInt(this.numeroVersion)
        this.offerSelected.numeroRevision = parseInt(this.numeroRevision)
        this.offerSelected.idResponsableComercial = this.proyectoDTO.proyecto.idCiaRC
        this.offerSelected.url = this.urlOffer
        this.offerSelected.autor = this.autorOferta
	      
	      let offerDTO = {
		      'idOferta': this.offerSelected.idOferta,
		      'numeroOferta': this.offerSelected.numeroOferta,
		      'numeroVersion':  this.offerSelected.numeroVersion,
		      'numeroRevision': this.offerSelected.numeroRevision,
		      'idEstadoOferta': this.estadoOferta.idEstadoOferta,
		      'idResponsableComercial': this.offerSelected.idResponsableComercial,
		      'idProyecto': this.offerSelected.idProyecto,
		      'autor': this.offerSelected.autor
	      }
         this.gestionAvisos(
        "question",
        this.$t("tEditOffert"),
        this.$t("lEditOffert"),
        true,
        true
      )
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if(result.isConfirmed){
          this.message = this.$t("lOnlySaving")
          this.activarSpinner()
          ofertasService.updateOffer(offerDTO, this.offerFile).then(() => {
		      this.offerDialog = false;
		      this.getProjectInfo()

		      this.closeOffer()
		      this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
		      
	      }).catch((error) => {
		      this.gestionAvisos('error', this.$t('tErrorAlert'),
				      this.$t('e' + error.response.headers["errorKey"]), false, false)
	      })
          this.desactivarSpinner()
        }
      })
	     
      }
    },
    confirmDeleteOffer(item) {
      this.deleteOffer(item)
    },
    deleteOffer(item) {
      for (let i = 0; i < this.offers.length; i++) {
        if (this.offers[i].idOferta === item.idOferta) {
          let idToDelete = item.idOferta          

          this.gestionAvisos('question', this.$t('tDeactivateItem'), this.$t('lDeactivateItem'),
              true, true)
          this.$refs.modalDialog.popUpPromise()
              .then((result) => {
                if (result.isConfirmed) {
                  this.message = this.$t("lOnlySaving")
                  this.activarSpinner()
                  ofertasService.deleteOffers(idToDelete)
                      .then(() => {
                        this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                        this.getProjectInfo()
                      }).catch((error) => {
                    this.gestionAvisos('error', this.$t('tErrorAlert'),
                        this.$t('e' + error.response.headers["errorKey"]), false, false)
                  })
                    this.desactivarSpinner()
                }
              })
        }
      }
    },
    activateOffers(item) {
      this.gestionAvisos('question', this.$t('tActivateItem'), this.$t('lActivateItem'), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.activateOffer(item)
            } else if (result.isDenied) {
              this.isPersistent = false
            }
          })
    },
    activateOffer(item) {
      for (let i = 0; i < this.offers.length; i++) {
        if (this.offers[i].idOferta === item.idOferta) {
          let idActive = item.idOferta

          this.message = this.$t('lActivatingItem')
          this.activarSpinner()
          ofertasService.activateOffer(idActive)
              .then(() => {
                this.getProjectInfo()
                this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
              })
              .catch((error) => {
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["errorKey"]), false, false)
              })
              .finally(() => {
                this.desactivarSpinner()
              })
        }
      }
    },
    getOffers() {
      return this.offers
    },
    altaPedido() {
      this.setChanges = true
      pedidosService.emptyOrder().then((response) => {
        this.orderSelected = response
        this.ordersDialog = true
        this.orderSelected.idProyecto = this.proyectoDTO.proyecto.idProyecto
        this.orderSelected.proyecto = this.proyectoDTO.proyecto
      }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
    },
    closeOrder() {
      this.orderSelected = Object.assign({}, [])
      this.ordersDialog = false
      this.uriOrder = null
    },
    createOrder() {
      if(this.showMoreBudgetOptions == true){
        this.disabledSaveOrder = false;
      }
      if (this.$refs.formOrder.validate()) {
        this.message = this.$t("lOnlySaving")
        this.activarSpinner()
        this.orderSelected.uri = this.uriOrder
        this.currentOrderFile = []
				let pedidoDTO ={
					'idProyecto': this.orderSelected.idProyecto,
				}
        pedidosService.createOrder(pedidoDTO,this.orderFile).then(() => {
          // Se llama al endpoint y guarda el archivo con el nombre del pedido
	        this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
	        this.getProjectInfo()
          this.closeOrder()
          
        }).catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
        })

        this.setChanges = false
        this.desactivarSpinner()
    
    
	      
      }
    },
    editOrder(item) {
      this.orderSelected = Object.assign({}, item)
      this.uriOrder = this.orderSelected.uri
      // Nombre adjunto al pedido
	    let filename = path.normalize(this.uriOrder)
	    filename = filename.replaceAll('\\','/')
	    filename = path.basename(filename)

      this.currentOrderFile = new File([""], filename, {
        type: 'application/*',
      });
      this.ordersDialog = true
    },
    getOrderFromLocal(idPedido) {
      pedidosService.downloadOrder(idPedido)
          .then((response) => {
            let blob = new Blob([response.data], {type: 'application/*'})
            let name = response.headers.downloadfilename
            // Se procesa la respuesta
            const uri = window.URL.createObjectURL(blob)
            const link = document.createElement('a')
            link.href = url
            link.setAttribute('download', name)
            document.body.appendChild(link)
            link.click()
            document.parentNode.removeChild(link)

          }).catch((error) => {
            if(error&&error.response&&error.response.header){
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
            }
          })
    },
    saveOrder() {
      if (this.$refs.formOrder.validate()) {
        this.orderSelected.uri = this.uriOrder
	      let pedidoDTO ={
					'idPedido': this.orderSelected.id,
		      'idProyecto': this.orderSelected.idProyecto
	      }
         this.gestionAvisos(
        "question",
        this.$t("tEditOrder"),
        this.$t("lEditOrder"),
        true,
        true
      )
      this.$refs.modalDialog.popUpPromise().then((result) => {
        if(result.isConfirmed){

           pedidosService.updateOrder(pedidoDTO,this.orderFile).then(() => { 
            //pedidosService.createOrder(pedidoDTO,this.orderFile).then(() => {
          this.ordersDialog = false;
          this.getProjectInfo()
          this.closeOrder()
          this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
        }).catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
        }
      })
       
      }

    },
    getOfferFileName(event) {
      this.offerFile = event ? event : null
      this.urlOffer = this.offerFile ? this.offerFile.name : null
      this.offerFile == null ? this.validFilename = false : this.validFilename = !(/[^\w.()-]/).test(this.offerFile.name);
      this.offerFile == null ? this.reservedFilename = false : this.reservedFilename = !(/^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)\s*$|^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)\s*\.+.*$/gi).test(this.offerFile.name);
      this.offerFile == null ? this.maxLength100 = false : this.maxLength100 = (this.offerFile.name.length <= 100);

    },
    getOrderFileName(event) {
      this.orderFile = event ? event : null
      this.uriOrder = this.orderFile ? this.orderFile.name : null
      this.orderFile == null ? this.validFilename = false : this.validFilename = !(/[^\w.()-]/).test(this.orderFile.name);
      this.orderFile == null ? this.reservedFilename = false : this.reservedFilename = !(/^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)\s*$|^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)\s*\.+.*$/gi).test(this.orderFile.name);
      this.orderFile == null ? this.maxLength100 = false : this.maxLength100 = (this.orderFile.name.length <= 100);
    },
    confirmDeleteOrder(item) {
      this.deleteOrder(item)
    },
    deleteOrder(item) {
      for (let i = 0; i < this.orders.length; i++) {
        if (this.orders[i].id === item.id) {
          let idToDelete = item.id

          this.gestionAvisos('question', this.$t('tDeactivateItem'), this.$t('lDeactivateItem'),
              true, true)
          this.$refs.modalDialog.popUpPromise()
              .then((result) => {
                if (result.isConfirmed) {
                  pedidosService.deleteOrder(idToDelete).then(() => {
                    this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                    this.getProjectInfo()
                  }).catch((error) => {
                    this.gestionAvisos('error', this.$t('tErrorAlert'),
                        this.$t('e' + error.response.headers["errorKey"]), false, false)
                  })
                }
              })
        }
      }
    },
    activateItem(item) {
      this.gestionAvisos('question', this.$t('tActivateItem'), this.$t('lActivateItem'), true, true)
      this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.activateOrder(item)
            } else if (result.isDenied) {
              this.isPersistent = false
            }
          })
    },
    activateOrder(item) {
      for (let i = 0; i < this.orders.length; i++) {
        if (this.orders[i].id === item.id) {
          let idActive = item.id

          this.message = this.$t('lActivatingItem')
          this.activarSpinner()
          pedidosService.activateOrder(idActive)
              .then(() => {
                this.getProjectInfo()
                this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lActivateAlert'), false, false)
              })
              .catch((error) => {
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["errorKey"]), false, false)
              })
              .finally(() => {
                this.desactivarSpinner()
              })
        }
      }
    },
    save() {
      this.message = this.$t("lSavingProject");
      this.activarSpinner()
      if (this.$route.params.id !== undefined) {

        /** Guardando datos de rentabilidad.. **/
        /**
         * En el caso de que se haya renderizado el componente de rentabilidad también guardo los datos y hago comprobaciones
         * Esto se ha añadido porque cuando se estaba usando el método save sin haber entrado a la pestaña de rentabilidad aparecían errores de consola
         * ya que se estaban usando datos de rentabilidad en el guardado que no habian sido renderizados
         */
        if ((typeof this.$refs.rentabilidad) != 'undefined') {
          // Se debe comprobar que exista un valor del valor de oferta, si no, fallará el back
          if(typeof this.$refs.rentabilidad._data.estadoRentabilidad.valorOferta != 'undefined'){            
            this.message = this.$t("lSavingProfitability");

            /** ACUERDO = 4, PEDIDO = 6, PROPUESTA = 3 */
            if ((this.proyectoDTO.proyecto.idEstadoProyecto === ACUERDO || this.proyectoDTO.proyecto.idEstadoProyecto === PEDIDO || this.proyectoDTO.proyecto.idEstadoProyecto === PROPUESTA) &&
                (this.roles.includes("ROLE_RESP_COMERCIAL") ||
                    this.roles.includes("ROLE_JEFE_PROYECTO") ||
                    this.roles.includes("ROLE_DIRECTOR") ||
                    this.roles.includes("ROLE_ADMIN"))) {

              //Guardado de los grados de ejecución
              //En el caso de que no se cumpla que la suma del grado de avance sea 100...
              if (this.$refs.rentabilidad.ejecuciones !== null && !this.proveProgressDegree(this.$refs.rentabilidad.ejecuciones)) {
                this.desactivarSpinner()
                this.gestionAvisos('warning', this.$t('lAttention'), this.$t('lProgressDegree'), false, false)
                return //Corto el método

              } else {estadosOfertaService
                this.message = this.$t("lSavingProfitability");
                this.activarSpinner()
                this.$refs.rentabilidad.saveEjecuciones()

              }
            }

          }
        }

        this.message = this.$t("lSavingProject");

        /** Actualizando los demás datos del proyecto.. **/
        proyectoService.updateProject(this.proyectoDTO.proyecto.idProyecto, this.proyectoDTO)
            .then(() => {        
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
              this.$router.go(-1)                
            })
            .catch((error) => {                  

              /***************************************************************************************************
               * En el tratamiento del error que surge al actualizar un proyecto, se ha modificado el mensaje    *
               * de error en el caso del estado "Pedido". Observando el diagrama de flujo, se puede llegar       *
               * a dicho estado por dos vías, pero independientemente del camino escogido, se debe llegar al     *
               * estado pedido con dos documentos, el de oferta y el de pedido. Si falta alguno o los dos,       *
               * se mostrará el nuevo mensaje de error que indica que se deben adjuntar los dos documentos.      *
               ***************************************************************************************************/

              this.getProjectInfo() /*Se obtiene la información del proyecto*/
              
              if(this.proyectoDTO.proyecto.idEstadoProyecto === 4){

                this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1370'), false, false)
              }
              else if(this.proyectoDTO.proyecto.idEstadoProyecto === 6 && 
                      ((this.proyectoDTO.proyecto.ofertas != null && this.proyectoDTO.pedidos == null) ||
                      (this.proyectoDTO.proyecto.ofertas == null && this.proyectoDTO.pedidos == null))){

                this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('1928'), false, false)
              }
              else if (this.proyectoDTO.proyecto.idEstadoProyecto === 4 && !this.roles.includes("ROLE_ADMIN")) {
                this.gestionAvisos('warning', this.$t('tLackOfData2FillIn'),
                    this.$t('tLackOfData3CreateAProject'), false, false)
              }
							else {
	              this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false)
	            }

            })
            .finally(() => {
              this.desactivarSpinner()
            })
      } else {
        proyectoService.pasarActividad(this.proyectoDTO.proyecto.idProyectoPadre)
        .then((result) => {
            if(result.data.length === 0){
            proyectoService.saveNewProject(this.proyectoDTO,false)
            .then(() => {
              this.$router.go(-1)
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)

              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch(() => {
              this.gestionAvisos('warning', this.$t('tLackOfData2FillIn'), this.$t('tLackOfData2CreateAProject'), false, false)
            })
            .finally(() => {
              this.desactivarSpinner()
            })
          }
          else {
            this.gestionAvisos('question', this.$t('tSaveChanges'), this.$t('lSavePasarActividad'), false, true)
        this.$refs.modalDialog.popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            proyectoService.saveNewProject(this.proyectoDTO,true)
            .then(() => {
              this.$router.go(-1)
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)

              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch(() => {
              this.gestionAvisos('warning', this.$t('tLackOfData2FillIn'), this.$t('tLackOfData2CreateAProject'), false, false)
            })
            .finally(() => {
              this.desactivarSpinner()
            })
          }
          else{
            proyectoService.saveNewProject(this.proyectoDTO,false)
            .then(() => {
              this.$router.go(-1)
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)

              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            })
            .catch(() => {
              this.gestionAvisos('warning', this.$t('tLackOfData2FillIn'), this.$t('tLackOfData2CreateAProject'), false, false)
            })
            .finally(() => {
              this.desactivarSpinner()
            })
          }
        })
          }
        })
      
      
      }
    },
    cancel() {
      this.$router.go(-1)
      this.clearValidations()
    },
    saveCreateProyect() {
      if (this.validate()) {
        this.save()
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
    getAdminUser() {
      this.empleadoAdmin = JSON.parse(this.$store.getters.user).roles.filter(role => role.nombre === "ROLE_ADMIN") ? true : null
    },
    createProyectDefaultValue() {
      if (this.$route.params.id === undefined) {
        this.disableEstadoProyecto = false
        this.proyectoDTO.proyecto.idEstadoProyecto = 3
        this.creatingProject = true
        this.disabledTabs = [false, false, true, true, true]
      }
    },
    dateNow() {
      this.now = new Date();
      this.month = '' + (this.now.getMonth() + 1);
      this.day = '' + this.now.getDate();
      this.year = this.now.getFullYear();

      if (this.month.length < 2) {
        this.month = '0' + this.month;
      }
      if (this.day.length < 2) {
        this.day = '0' + this.day;
      }
      this.now = [this.day, this.month, this.year].join('.')

    },
    parseDate(date) {
      if (date == null || date === '') return null

      return date.split('-').reverse().join('/')
    },
    verificarSiTieneRentabilidad(idTipoProyecto,idEstadoProyecto) {
      //Proyectos sin rentabilidad -> Tipo proyecto != cliente
      if (idTipoProyecto !== 1 || idEstadoProyecto !== 6  && idEstadoProyecto !==4 && idEstadoProyecto !== 351  && idEstadoProyecto !== 352) {
        //Se inicializa aquí tab items porque en caso de que se llame a getProjectInfo se borrará siempre un item del tab
        this.tabItems = [this.$t("tProyectData"),
          this.$t("tResponsible"),
          this.$t("tProyectWorkTeam"),
          this.$t("tProyectCostEffectiveness"),
          this.$t("tProyectDocumentation")]
        this.tabItems.splice(3, 1)
        this.showRent = false
        //Proyectos con rentabilidad Tipo proyecto = cliente
    
      } else{
        this.showRent = true
      }
    },

    /*************************************************************************************************
     * Modificación: se ha realizado este método para exportar la información del equipo de trabajo  *
     * asignado a un proyecto a un archivo Excel.                                                    *
     * ***********************************************************************************************/
    
    exportarEquipoTrabajo(){
      let equipoTrabajo = [];

        for(let i=0; i<this.proyectoDTO.empleadosEquipo.length; i++)
        {   
          let oficina = {
                "idOficina": this.proyectoDTO.empleadosEquipo[i].oficina.idOficina,
                "nombre": this.proyectoDTO.empleadosEquipo[i].oficina.nombre
          }
          let puesto = {
            "idPuesto": this.proyectoDTO.empleadosEquipo[i].puesto.idPuesto,
            "nombre": this.proyectoDTO.empleadosEquipo[i].puesto.nombre,
            "conRentabilidad": this.proyectoDTO.empleadosEquipo[i].puesto.conRentabilidad,
            "periodo": this.proyectoDTO.empleadosEquipo[i].puesto.periodo,
            "fechaAlta": this.proyectoDTO.empleadosEquipo[i].puesto.fechaAlta,
            "idCiaUsuarioAlta": this.proyectoDTO.empleadosEquipo[i].puesto.idCiaUsuarioAlta,
            "fechaModi": this.proyectoDTO.empleadosEquipo[i].puesto.fechaModi,
            "idCiaUsuarioModi": this.proyectoDTO.empleadosEquipo[i].puesto.idCiaUsuarioModi,
            "fechaBaja": this.proyectoDTO.empleadosEquipo[i].puesto.fechaBaja,
            "costeHora": this.proyectoDTO.empleadosEquipo[i].puesto.costeHora,
            "idCiaUsuarioBaja": this.proyectoDTO.empleadosEquipo[i].puesto.idCiaUsuarioBaja
          }
          let empleadoEquipoTrabajo = {
              "idEquipoTrabajo": null,
              "idCiaEmpleado": this.proyectoDTO.empleadosEquipo[i].idCiaEmpleado,
              "nombre": this.proyectoDTO.empleadosEquipo[i].nombre,
              "primerApellido": this.proyectoDTO.empleadosEquipo[i].primerApellido,
              "segundoApellido": this.proyectoDTO.empleadosEquipo[i].segundoApellido,
              "oficina": oficina,
              "puesto": puesto,
              "fechaInicio": this.proyectoDTO.empleadosEquipo[i].fechaInicio,
              "fechaFin": this.proyectoDTO.empleadosEquipo[i].fechaFin,
              "dedicacion": this.proyectoDTO.empleadosEquipo[i].dedicacion
            }

            equipoTrabajo.push(empleadoEquipoTrabajo);
        }

        proyectoService.exportWorkteam(equipoTrabajo).then((response) => {
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', 'EquipoTrabajo.xlsx');
            document.body.appendChild(link);
            link.click();
          })
          .catch((error) => {
            this.gestionAvisos('error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    }
  
  },
  computed: {

    pageTitle() {
      return this.$route.meta.title
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    changeCompany() {  // Evalua la compañia seleccionada y la compañia seleccionada por defecto
      let companiaSeleccionada = null;
      if (this.companiaSelected == null) {
        companiaSeleccionada = this.companiaDefault.nombre;
      } else {
        companiaSeleccionada = this.companiaSelected;
      }
      return companiaSeleccionada;
    },
    filteredWorkTeam() {
      return this.allWorkTeam.filter((element) => {
        let toSearch = element.idCiaEmpleado + element.nombre + element.primerApellido + element.segundoApellido

        return (this.workTeamSearch ? !this.workTeamSearch.toLowerCase().split(' ').some(
            p => !toSearch.toLowerCase().includes(p)) : ' ')

      })
    },
    filteredValidators() {
      return this.allValidators.filter((element) => {
        let toSearch = element.idCiaEmpleado + element.nombre + element.primerApellido + element.segundoApellidosave

        return (this.validatorSearch ? !this.validatorSearch.toLowerCase().split(' ').some(
            p => !toSearch.toLowerCase().includes(p)) : ' ')

      })
    }
  },
  mounted() {
    if (this.$route.params.originView === 'rentabilidad')
      this.tabs = 3

    if (this.$route.params.id !== undefined) {
      this.getProjectInfo(this.$route.params.id)
    } else {
      this.createProyectDefaultValue()
    }
    this.getAdminUser()
    this.getDefaultCompany()
    this.getEU()
    this.getEstadosProyecto()
    this.getAllResponsablesComerciales()
    this.getAllResponsablesTecnicos()
    this.getProjectTypes()
    this.getAllTiposDesarrollo()
    this.getAllTiposGestorDocumentacion()
    this.getAllValidators()
    this.dateNow()
    this.getOffersStatus()
    this.getSonsProjects()
    this.getUserLoggedInRolesAndIdCia()
    this.getAllWorkTeam()
    this.isOnlyRT()

  }
}
</script>

<style scoped>
.full-width {
  display: block;
  width: 100%;
  text-align: left;
}

</style>
