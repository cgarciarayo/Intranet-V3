<template>
  <div>
    <LoadSpinner
        :dialogLoadSpinner.sync="dialogLoadSpinner"
        :message.sync="message"
        :progressColor.sync="progressColor"
    />

    <template>
      <v-card elevation="0" color="background3" class="rounded-xl card-formValidacionIA pa-5 mb-10 mx-3">
        <div class="pa-3">
             <h2 >{{ this.$route.params.id ? this.pageTitle + " " + this.$route.params.id + " - " + this.proyectoDTO.proyecto.nombre : "Nuevo Proyecto"}}</h2>
        </div>
        <template class="rounded-xl">
          <v-tabs
              v-model="tabs"
              centered
          >
            <template v-for="(n,i) in tabItems">
              <div :key="n" style="height: 100%">
                <v-tooltip content-class="custom-tooltip" top>
                  <template v-slot:activator="{ on }">
                    <div v-if="!disabledTabs[i]" style="height: 100%">
                      <v-tab
                          style="height: 100%"
                          :disabled="disabledTabs[i]"
                      >
                        {{ n }}
                      </v-tab>
                    </div>
                    <div v-else v-on="on" style="height: 100%">
                      <v-tab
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

        <v-tabs-items v-model="tabs">
         <v-form ref="form" >
          <!--Pestaña de Datos del Proyecto-->
          <v-tab-item>

            <v-card flat class="rounded-xl" >
              <v-card-text>
                <v-container class="pb-0">
                  <v-row>
                    <!--nombre-->
                    <v-col
                        cols="12"
                        md="5"
                        v-if="this.$route.params.id === undefined"
                    >

                      <v-text-field
                          class="text-field-class" outlined
                          v-model="proyectoDTO.proyecto.nombre"
                          :rules="[rules.val.required,rules.notEmptyText, rules.maxLength125]"
                          :label="$t('lName')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          append-icon="mdi-account-outline"
                          :disabled="this.$route.params.id !== undefined"
                      ></v-text-field>
                    </v-col>

                      <v-col cols="12" md="4" v-else>
                        <v-text-field
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.nombre"
                          :rules="[rules.val.required,rules.notEmptyText, rules.maxLength125]"
                          :label="$t('lName')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          append-icon="mdi-account-outline"
                          :disabled="this.$route.params.id !== undefined"
                      ></v-text-field>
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
                          :label="$t('lClient')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          append-icon="mdi-magnify"
                          @click="dialogListaClientes=true"
                          readonly
                      >
                      </v-text-field>
                      <clientsSelector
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
                      <clientsSelector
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
                          :items="estadosProyecto"
                          :item-text="item => item.nombre"
                          item-value="idEstadoProyecto"
                          append-icon="mdi-history"
                          :label="$t('lState')"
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
                          :label="$t('lPlace')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :rules="[rules.val.required]"
                        >
                        </v-autocomplete>
                      </v-col>
                    </v-row>
                    <v-row>
                      <!--tipo proyecto-->
                      <v-col>
                        <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idTipoProyecto"
                          :items="tiposProyecto"
                          :item-text="(item) => item.nombre"
                          item-value="idTipoProyecto"
                          :label="$t('lProyectType')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :rules="[rules.val.required]"
                        >
                        </v-autocomplete>
                      </v-col>
                      <!--tipo desarrollo-->
                      <v-col>
                        <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idTipoDesarrollo"
                          :items="tiposDesarrollo"
                          :item-text="(item) => item.nombre"
                          item-value="idTipoDesarrollo"
                          :label="$t('lDevelopmentType')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :rules="[rules.val.required]"
                        >
                        </v-autocomplete>
                      </v-col>
                      <!--unidad de ejecucion-->
                      <v-col>
                        <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idUnidadEjecucion"
                          :items="unidadesEjecucion"
                          :item-text="(item) => item.nombre"
                          item-value="idUnidadEjecucion"
                          :label="$t('lEU')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :rules="[rules.val.required]"
                        >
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
                          :label="$t('lDadProyect')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          append-icon="mdi-account-outline"
                          @click="dialogProyectoSelector = true"
                          readonly
                          :rules="[rules.val.required]"
                      ></v-text-field>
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
                              :label="$t('lStartDate')"
                              persistent-hint
                              append-icon="mdi-calendar-month-outline"
                              @click:append="on.click"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :rules="[rules.val.required]"
                              readonly
                              v-bind="attrs"
                              v-on="on"
                            ></v-text-field>
                          </template>
                            <v-date-picker
                              v-model="proyectoDTO.proyecto.fechaInicio"
                              :min="empleadoAdmin === null? now:''"
                              :max ="proyectoDTO.proyecto.fechaFin"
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
                              :label="$t('lEndDate')"
                              persistent-hint
                              append-icon="mdi-calendar-month-outline"
                              @click:append="on.click"
                              :placeholder="$t('lRequiredPlaceholder')"
                              readonly
                              :rules="[rules.val.required]"
                              v-bind="attrs"
                              v-on="on"
                            ></v-text-field>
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
                          ></v-date-picker>
                      </v-menu>
                    </v-col>
                  </v-row>
                  <v-row>
                    <!--documentación-->
                    <v-col cols="12" md="3">
                      <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idTipoGestorDocumental"
                          :items="tiposGestionDocumental"
                          :item-text="(item) => item.descripcion"
                          item-value="idTipoGestorDocumental"
                          :label="$t('lProyectDocumentation')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :rules="[rules.val.required]"
                        >
                        </v-autocomplete>
                      </v-col>
                      <!--observaciones-->
                      <v-col cols="12" md="9">
                        <v-textarea
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.observaciones"
                          :label="$t('lDescription')"
                          :counter="300"
                          :rules="[rules.maxLength300]"
                          rows="1"
                        ></v-textarea>
                      </v-col>
                    </v-row>
                    <v-col v-if="sonProject.length !== 0">
                      <v-row align="center" justify="center">
                        <!-- Tabla informativa de proyectos hijos -->
                        <v-card-title>
                          <h3>Proyectos hijos</h3>
                        </v-card-title>
                      </v-row>
                      <v-row>
                        <v-data-table
                                  :headers="headersSons"
                                  :items="sonProject"
                                  style="width: 100%"
                                  :footer-props="{ 'items-per-page-text': 'filas por página' }"
                                  >
                          <template v-slot:[`item.full_nameRC`]="{ item }">
                            {{ item.responsableComercial.nombre }}
                            {{ item.responsableComercial.primerApellido }}
                            {{ item.responsableComercial.segundoApellido }}
                          </template>

                          <template v-slot:[`item.full_nameRT`]="{ item }">
                            {{ item.responsableTecnico.nombre }}
                            {{ item.responsableTecnico.primerApellido }}
                            {{ item.responsableTecnico.segundoApellido }}
                          </template>
                        </v-data-table>
                      <!-- finde tabla -->
                    </v-row>
                  </v-col>
                </v-container>

              </v-card-text>

            </v-card>
          </v-tab-item>
          <!--          Pestaña de Responsables-->
          <v-tab-item>
            <v-card flat class="rounded-xl">
              <v-card-text>
                <v-container>
                  <v-row>
                    <!--Responsable Comercial-->
                    <v-col
                        cols="12"
                        md="6"
                    >
                      <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idCiaRC"
                          :items="responsablesComerciales"
                          :item-text="item => item.idCiaEmpleado+' - '+item.nombre+' '+item.primerApellido+' '+item.segundoApellido"
                          item-value="idCiaEmpleado"
                          clearable
                          :label="$t('lRoleFilter2')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :rules="[rules.val.required]"
                        >
                        </v-autocomplete>
                      </v-col>
                      <!--Responsable Técnico-->
                      <v-col cols="12" md="6">
                        <v-autocomplete
                          outlined
                          class="text-field-class"
                          v-model="proyectoDTO.proyecto.idCiaRT"
                          :items="responsablesTecnicos"
                          :item-text="item => item.idCiaEmpleado+' - '+item.nombre+' '+item.primerApellido+' '+item.segundoApellido"
                          item-value="idCiaEmpleado"
                          clearable
                          :label="$t('lRoleFilter1')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :rules="[rules.val.required]"
                          @change="selectRT"
                        >
                        </v-autocomplete>
                      </v-col>
                    </v-row>
                    <v-divider class="my-3"></v-divider>
                    <!--Validadores-->
                    <v-row>
                      <h2>{{ $t("tValidators") }}</h2>
                      <v-spacer></v-spacer>
                      <v-btn
                        right
                        color="primary"
                        @click="validatorDialog = true;getAllValidators()"
                      >
                        {{ $t("bAddValidators") }}
                      </v-btn>
                    </v-row>
                    <!--Tabla Validadores-->
                    <v-row>
                      <v-data-table
                        :headers="validatorsHeaders"
                        :items="this.proyectoDTO.validadores"
                        sort-by="idCiaEmpleado"
                        class="elevation-1 rounded-xl"
                        :no-data-text="$t('tNoValidatorsAssigned')"
                        style="width: 100%; margin-top: 15px"
                        hide-default-footer
                      >
                     
                        <template v-slot:[`item.actions`]="{ item }">
                          <v-tooltip content-class="custom-tooltip" top>
                            <template v-slot:activator="{ on, attrs }">
                              <v-icon
                                color="error"
                                v-bind="attrs"
                                v-on="on"
                                @click="deleteValidator(item)"
                              >
                                mdi-delete
                              </v-icon>
                            </template>
                            <span>{{ $t("ttDeactivate") }}</span>
                          </v-tooltip>
                        </template>

                        <template v-slot:top >
                          <v-dialog
                            content-class="rounded-xl"
                            v-model="validatorDialog"
                            persistent
                            max-width="1000px"
                            hide-overlay
                            transition="dialog-bottom-transition"
                          >
                            <v-card class=" rounded-xl">
                              <h2 class="ml-5 pt-5 pb-5">{{ $t("tValidators") }}</h2>
                              <v-card-title>
                                <v-text-field
                                  outlined
                                  class="text-field-class"
                                  v-model="validatorSearch"
                                  append-icon="mdi-magnify"
                                  :label="$t('lFilterCiaCode')"
                                  single-line
                                  hide-details
                                ></v-text-field>
                                
                              </v-card-title>
                              <v-container>
                                <v-data-table                            
                                  v-model="validatorsSelected"
                                  :headers="headers"
                                  :items="allValidators"
                                  :search="validatorSearch"
                                  :footer-props="footerProps"
                                  item-key="idCiaEmpleado"
                                  show-select
                                  class="elevation-1 rounded-xl"
                                >
                                </v-data-table>
                                
                              </v-container>
                              <v-card-actions class="pa-4">
                                <v-btn color="primary" @click="saveValidators">
                                  {{ $t("bSave") }}
                                </v-btn>
                                <v-btn
                                  :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                                  @click="cancelValidators"
                                >
                                  {{ $t("bCancel") }}
                                </v-btn>
                              </v-card-actions>
                            </v-card>
                          </v-dialog>
                        </template>
                      </v-data-table>
                  
                    </v-row>
                     
                  </v-container>
                </v-card-text>
              </v-card>
            </v-tab-item>
            <!--          Pestaña de Equipo de Trabajo-->
            <v-tab-item>
              <v-card flat class="rounded-xl">
                <v-card-text>
                  <v-container>
                    <v-row class="ml-0 mr-0">
                      <h2>{{ $t("tWorkTeam") }}</h2>
                      <v-spacer></v-spacer>
                      <v-btn right color="primary" @click="showWorkTeamDialog"
                        >{{ $t("bAddWorkTeam") }}
                      </v-btn>
                    </v-row>
                    <v-row>
                      <v-col cols="12" md="12">
                        <v-data-table
                          :headers="workTeamHeaders"
                          :items="workTeam"
                           :page.sync="page"
                          hide-default-footer  
                          @page-count="pageCount = $event" 
                          :items-per-page="itemsPerPage"
                          sort-by="idCiaEmpleado"
                          sort-desc
                          class="rounded-xl"
                        >
                          <template v-slot:[`item.actions`]="{ item }">
                            <v-tooltip content-class="custom-tooltip" top>
                              <template v-slot:activator="{ on, attrs }">
                                <v-icon
                                  color="error"
                                  v-bind="attrs"
                                  v-on="on"
                                  :disabled="item.idCiaEmpleado === proyectoDTO.proyecto.idCiaRT"
                                  @click="deleteWorkTeam(item)">
                                mdi-delete
                              </v-icon>
                            </template>
                            <span>{{ $t('ttDeactivate') }}</span>
                          </v-tooltip>
                        </template>

                          <template v-slot:top>
                            <v-dialog
                              content-class="rounded-xl"
                              v-model="workTeamDialog"
                              persistent
                              max-width="1000px"
                            >
                              <v-card class="rounded-xl">
                                <h2 class="pt-5 pb-5 ml-5">{{ $t("tWorkTeam") }}</h2>
                                <v-card-title>
                                  <!--<v-form ref="formFechasEmpleado"> -->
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
                                   <!-- fecha inicio empleado -->
                                    <v-col cols="12" sm = "3" md="3">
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
                                            :value = "setSeparatorToDatePickerDays(fechaInicioEm)"
                                            :label="$t('lStartDate')"
                                            append-icon="mdi-calendar"
                                            @click:append="on.click"
                                            readonly
                                            v-bind="attrs"
                                            v-on="on"
                                          ></v-text-field>
                                        </template>
                                          <v-date-picker
                                            v-model="fechaInicioEm"
                                            :min="proyectoDTO.proyecto.fechaInicio === null? now:proyectoDTO.proyecto.fechaInicio"
                                            :max ="proyectoDTO.proyecto.fechaFin"
                                            width="350"
                                            locale="es-ES"
                                            @input="fechaInicioEmDialog = false"
                                        ></v-date-picker>
                                    </v-menu>
                                    </v-col>
                                     <!-- fecha fin empleado -->
                                    <v-col cols="12" sm = "3" md="3">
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
                                                :value = "setSeparatorToDatePickerDays(fechaFinEm)"
                                                :label="$t('lEndDate')"
                                                append-icon="mdi-calendar"
                                                @click:append="on.click"
                                                readonly
                                                v-bind="attrs"
                                                v-on="on"
                                              ></v-text-field>
                                            </template>
                                              <v-date-picker
                                                v-model="fechaFinEm"
                                                locale="es-ES"
                                                :min="proyectoDTO.proyecto.fechaInicio === null? now:proyectoDTO.proyecto.fechaInicio"
                                                :max ="proyectoDTO.proyecto.fechaFin"
                                                width="350"
                                                @input="fechaFinEmDialog = false"
                                            ></v-date-picker>
                                        </v-menu>
                                    </v-col>

                                  </v-row>
                                  <!--</v-form> -->
                                  <v-spacer></v-spacer>
                                  <v-spacer></v-spacer>
                                </v-card-title>
                                <v-container >
                                  <v-data-table
                                    v-model="workTeamSelected"
                                    :headers="headers"
                                    :items="allWorkTeam"
                                    :search="workTeamSearch"
                                    :footer-props="footerProps"
                                    item-key="idCiaEmpleado"
                                    show-select 
                                    class="elevation-1 rounded-xl"
                                  >
                                  </v-data-table>
                                </v-container>

                                <v-card-actions class="pa-3 pb-5">
                                  <v-btn color="primary" @click="saveWorkTeam">
                                    {{ $t("bSave") }}
                                  </v-btn>
                                  <v-btn  
                                    :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                                    @click="cancelWorkTeam"
                                  >
                                    {{ $t("bCancel") }}
                                  </v-btn>
                                </v-card-actions>

                              </v-card>
                            </v-dialog>
                          </template>
                        </v-data-table>
                        <template>
                          <div class="custom-pagination">
                            <v-pagination
                                 v-if="deshabilitarPaginacion(pageCount)"  
                                 v-model="page" 
                                 :length="pageCount"
                            ></v-pagination>
                          </div>
                        </template>
                      </v-col>
                    </v-row>
                  </v-container>
                </v-card-text>
              </v-card>
            </v-tab-item>
            <!--          Pestaña de Rentabilidad-->
            <v-tab-item>
              <rentabilidad
                class="rounded-xl"
                :tab-item-rentabilidad="true"
                :estadoProyecto="proyectoDTO"
              />
            </v-tab-item>
            <!--          Pestaña de Documentación-->
            <v-tab-item>
              <v-card flat class="rounded-xl">
                <v-card-text>
                  <v-container>
                    <v-row class="ml-0 mr-0">
                      <h3>{{ $t("tOffers") }}</h3>
                      <v-spacer></v-spacer>
                      <v-spacer></v-spacer>
                      <v-btn right color="primary" @click="altaOferta"
                        >{{ $t("bAddOffert") }}
                      </v-btn>
                    </v-row>
                    <v-row>
                      <v-col cols="12" md="12">
                        <v-data-table
                          class="rounded-xl"
                          :headers="offersHeader"
                          :items="offers"
                          :page.sync="page"
                          hide-default-footer  
                          @page-count="pageCount = $event" 
                          :items-per-page="itemsPerPage"
                          sort-desc
                        >
                          <template v-slot:[`item.url`]="{ item }">
                            <template>
                              {{ item.url.split("/")[7] }}
                              <!--                            {{item.url}}-->
                            </template>
                          </template>
                          <template v-slot:[`item.numeroVersion`]="{ item }">
                            <template>
                              {{ item.numeroVersion }}
                            </template>
                          </template>
                          <template v-slot:[`item.numeroRevision`]="{ item }">
                            <template>
                              {{ item.numeroRevision }}
                            </template>
                          </template>

                          <template v-slot:[`item.autor`]="{ item }">
                            <template>
                              {{ item.empleadoResponsableComercial.nombre }}
                              {{
                                item.empleadoResponsableComercial.primerApellido
                              }}
                            </template>
                          </template>
                          <template v-slot:[`item.nombre`]="{ item }">
                            <template>
                              {{ item.estadoOferta.nombre }}
                            </template>
                          </template>

                          <template v-slot:[`item.actions`]="{ item }">
                            <v-tooltip content-class="custom-tooltip" top>
                              <template v-slot:activator="{ on, attrs }">
                                <v-icon
                                  color="primary"
                                  v-bind="attrs"
                                  v-on="on"
                                  class="mr-2"
                                  @click="editOffer(item)"
                                >
                                  mdi-pencil
                                </v-icon>
                              </template>
                              <span>{{ $t("ttEdit") }}</span>
                            </v-tooltip>
                            <v-tooltip content-class="custom-tooltip" top>
                              <template v-slot:activator="{ on, attrs }">
                                <v-icon
                                  color="error"
                                  v-bind="attrs"
                                  v-on="on"
                                  @click="deleteOffer(item)"
                                >
                                  mdi-delete
                                </v-icon>
                              </template>
                              <span>{{ $t("ttDeactivate") }}</span>
                            </v-tooltip>
                          </template>

                          <template v-slot:top>
                            <v-dialog
                              v-model="offerDialog"
                              persistent
                              max-width="1000px"
                            >
                              <v-form ref="form">
                                <v-card tile>
                                  <v-card-title>
                                    <h2>{{ $t("tOffers") }}</h2>
                                  </v-card-title>
                                  <v-card-text>
                                    <v-container>
                                      <v-row>
                                        <v-col cols="12" md="4">
                                          <v-text-field
                                            outlined
                                            class="text-field-class mr-4"
                                            v-model="
                                              offerSelected.numeroVersion
                                            "
                                            :label="$t('lVersion')"
                                            :rules="[
                                              rules.val.required,
                                              rules.val.noNegativeValue,
                                              v => (v && v.length <= 2) || 'La versión debe de ser menor de 100'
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
                                              offerSelected.numeroRevision
                                            "
                                            :label="$t('lRevision')"
                                            :rules="[
                                              rules.val.required,
                                              rules.val.noNegativeValue,
                                              v => (v && v.length <= 2) || 'La revisión debe de ser menor de 100'
                                            ]"
                                            type="number"
                                            min="0"

                                          ></v-text-field>
                                        </v-col>
                                        <v-col cols="12" md="4">
                                          <v-autocomplete
                                            outlined
                                            class="text-field-class"
                                            v-model="offerSelected.idEstadoOferta"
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
                                            @change="getFileName"
                                            outlined
                                            class="text-field-class adjuntar"
                                            multiple
                                            :label="$t('lFile')"
                                        ></v-file-input>
                                      </v-col>
                                      <v-col cols="12" md="6">
                                        <v-text-field
                                            :value="nombreEmpleado"
                                            class="mr-4 text-field-class"
                                            outlined
                                            readonly
                                            :label="$t('lAuthor')"
                                            :rules="[rules.required]"
                                            append-icon="mdi-magnify"
                                            @click="dialogEmpleadoSelector = true"
                                            @click:clear="
                                              selectedEmpleado = null;

                                            "
                                          >
                                          </v-text-field>
                                          <empleado-selector
                                            :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                                            :empleadoSelected.sync="selectedEmpleado"
                                            :singleSelection="true"
                                            @cancel="dialogEmpleadoSelector = false"
                                            @save="saveEmpleadoSelector"
                                            class="elevation-2"
                                          >
                                          </empleado-selector>
                                        </v-col>
                                      </v-row>
                                    </v-container>
                                  </v-card-text>
                                  <v-card-actions>
                                    <v-row class="mx-2 mb-3 justify-start">
                                      <v-col cols="auto">
                                        <v-btn
                                          color="primary"
                                          @click="selectedEmpleado = null; !setChanges ? saveOffer(offerSelected.numeroVersion,offerSelected.numeroRevision,offerSelected.idEstadoOferta)
                                              : createOffer(offerSelected.numeroVersion,offerSelected.numeroRevision,offerSelected.idEstadoOferta)"
                                          :disabled="!offerSelected.numeroRevision || !offerSelected.numeroVersion || !offerSelected.idEstadoOferta || !nameUrl || !offerSelected.idEstadoOferta
                                                      || offerSelected.numeroRevision > 100 || offerSelected.numeroVersion > 100"
                                        >
                                          {{ $t("bSave") }}
                                        </v-btn>
                                      </v-col>
                                      <v-col cols="auto">
                                        <v-btn
                                          :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                                          @click="offerDialog = false;  selectedEmpleado = null; nombreEmpleado = null;"
                                        >
                                          {{ $t("bCancel") }}
                                        </v-btn>
                                      </v-col>
                                    </v-row>
                                  </v-card-actions>
                                </v-card>
                              </v-form>
                            </v-dialog>
                          </template>
                        </v-data-table>
                        <template>
                          <div class="custom-pagination">
                            <v-pagination
                                v-if="deshabilitarPaginacion(pageCount)" 
                                v-model="page" 
                                :length="pageCount"
                              ></v-pagination>
                          </div>
                        </template>
                      </v-col>
                    </v-row>
                    <v-spacer></v-spacer>
                    <v-divider class="my-3"></v-divider>
                    <v-row class="ml-0 mr-0">
                      <h3>{{ $t("tOrders") }}</h3>
                      <v-spacer></v-spacer>
                      <v-spacer></v-spacer>
                      <v-btn
                        right
                        color="primary"
                        @click="altaPedido"
                        :disabled="proyectoDTO.proyecto.idEstadoProyecto !== 6"
                        >{{ $t("bAddOrder") }}
                      </v-btn>
                    </v-row>
                    <v-row>
                      <v-col cols="12" md="12">
                        <v-data-table
                          class="rounded-xl"
                          :headers="ordersHeaders"
                          :items="orders" 
                          :page.sync="page"
                          hide-default-footer  
                          @page-count="pageCount = $event" 
                          :items-per-page="itemsPerPage"
                          sort-by="idCiaEmpleado"
                          sort-desc
                        >
                          <template v-slot:[`item.uri`]="{ item }">
                            <template>
                              {{ item.uri.split("/")[7] }}
                            </template>
                          </template>
                          <template v-slot:[`item.autor`]="{ item }">
                            <template>
                              {{ item.empleadoAlta.nombre }}
                              {{ item.empleadoAlta.primerApellido }}
                            </template>
                          </template>
                          <template v-slot:[`item.actions`]="{ item }">
                            <v-tooltip content-class="custom-tooltip" top>
                              <template v-slot:activator="{ on, attrs }">
                                <v-icon
                                  color="primary"
                                  v-bind="attrs"
                                  v-on="on"
                                  class="mr-2"
                                  @click="editOrder(item)"
                                >
                                  mdi-pencil
                                </v-icon>
                              </template>
                              <span>{{ $t("ttEdit") }}</span>
                            </v-tooltip>
                            <v-tooltip content-class="custom-tooltip" top>
                              <template v-slot:activator="{ on, attrs }">
                                <v-icon
                                  color="error"
                                  v-bind="attrs"
                                  v-on="on"
                                  @click="deleteOrder(item)"
                                >
                                  mdi-delete
                                </v-icon>
                              </template>
                              <span>{{ $t("ttDeactivate") }}</span>
                            </v-tooltip>
                          </template>
                          <template v-slot:top>
                            <v-dialog
                              v-model="ordersDialog"
                              persistent
                              max-width="1130px"
                            >
                              <v-form ref="form">
                                <v-card tile>
                                  <v-card-title>
                                    <span class="headline ml-2 mt-2">{{
                                      $t("tOrders")
                                    }}</span></v-card-title
                                  >
                                  <v-card-text>
                                    <v-container>
                                      <v-file-input
                                          outlined
                                          class="text-field-class"
                                        @change="getFileName"
                                        multiple
                                        :label="$t('lFile')"
                                      ></v-file-input>
                                    </v-container>
                                  </v-card-text>
                                  <v-card-actions>
                                    <v-row class="mx-2 mb-3 justify-start">
                                      <v-col cols="auto">
                                        <v-btn
                                          color="primary"
                                          @click="
                                            !setChanges
                                              ? saveOrder(orderSelected.url)
                                              : createOrder(orderSelected.url)
                                          "
                                        >
                                          {{ $t("bSave") }}
                                        </v-btn>
                                      </v-col>
                                      <v-col cols="auto">
                                        <v-btn
                                          :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                                          @click="
                                            ordersDialog = false;
                                            $refs.form.reset();
                                          "
                                        >
                                          {{ $t("bCancel") }}
                                        </v-btn>
                                      </v-col>
                                    </v-row>
                                  </v-card-actions>
                                </v-card>
                              </v-form>
                            </v-dialog>
                          </template>
                        </v-data-table>
                        <template>
                          <div class="custom-pagination">
                            <v-pagination
                               v-if="deshabilitarPaginacion(pageCount)" 
                                v-model="page" 
                                :length="pageCount"
                              ></v-pagination>
                          </div>
                        </template>
                      </v-col>
                    </v-row>
                  </v-container>
                </v-card-text>
              </v-card>
            </v-tab-item>
          </v-form>
        </v-tabs-items>
        <v-card-actions class="mt-5 ml-2">
         <v-row class="d-flex flex-row">
          <v-btn
            right
            class="mr-3" 
            color="primary"
            @click="saveCreateProyect"
            :disabled="
              (proyectoDTO.proyecto.idEstadoProyecto === 6 &&
                offers.length === 0) ||
                (proyectoDTO.proyecto.idEstadoProyecto === 5 &&
                  offers.length === 0)
            "
          >
            {{ $t("bSave") }}
          </v-btn>
          <v-btn right :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}" @click="cancel">
            {{ $t("bCancel") }}
          </v-btn>
         </v-row>
        </v-card-actions>

      </v-card>
    </template>
  </div>
</template>

<script>
import {proyectoService} from '@/services/proyectos/proyecto.service'
import validations from '@/mixins/validations'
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
import rentabilidad from "@/components/Proyectos/Rentabilidad";
import EmpleadoSelector from "@/components/EmpleadoSelector";
import {gestionarAvisos, gestionarErrores, mostrarSolicitudConfirmarOperacion} from "@/mixins/gestionAvisos";
import ClientsSelector from "@/components/ClientsSelector";
import proyectoSelector from "@/components/ProyectoSelector";
import LoadSpinner from "@/components/LoadSpinner";
import dateFormatting from "../../mixins/dateFormatting";

const originView = "Proyecto";
export default {
  name: "Proyecto",
  mixins:[dateFormatting],
  components: {
    EmpleadoSelector,
    rentabilidad,
    ClientsSelector,
    proyectoSelector,
    LoadSpinner,
  },
  data() {
    return {
      //footer
      page:1,
      pageCount:0,
      itemsPerPage:10,
      // Variables spinner
      dialogLoadSpinner: false,
      message: null,
      progressColor: "blue",

      tabs: null,
      disabledTabs: [false, false, false, false, false],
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
            this.$t("lMaxLengthDefault")
          );
        },

        maxLength300: (value) => {
          return (
            !value ||
            (value && value.trim().length <= 300) ||
            this.$t("lMaxLengthDefault")
          );
        },
      },

      proyectoDTO: {
        equiposTrabajo: [],
        empleadosEquipo:[],
        ofertas: null,
        pedidos: null,
        validadores: [],
        proyecto: {
          idProyecto: null,
          nombre: null,
          fechaInicio: null,
          fechaFin: null,
          lugar: null,
          idProyectoPadre: 0,
          idTipoGestorDocumental: null,
          fechaGarantia: null,
          observaciones: null,
          cliente: {
            nombre: null,
          },
          idCiaRC: null,
          idCiaRT: null,
          proyectoPadre:{
            nombre: null
          },
        },
      },

      //Variables de DATOS DEL PROYECTO
      dialogListaClientes: false,
      disableEstadoProyecto: true,
      dialogProyectoSelector: false,
      selectedProyecto: null,
      cliente: [],
      clienteSelected: "",
      estadosProyecto: [],
      lugar: ["Oficina", "Cliente"],
      tiposDesarrollo: [],
      tiposProyecto: [],
      tiposGestionDocumental: [],
      unidadesEjecucion: [],
      fechaFinDialog: false,
      fechaInicioDialog: false,
      fechaGarantiaDialog: false,
      nombreProyectoPadreCompuesto: null,

      //Variables de DATOS DE PROYECTOS HIJOS
      sonProject: [],

      //Variables del ususairo loggeado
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

      //Variables de EQUIPO DE TRABAJO
      workTeamDialog: false,
      allWorkTeam: [],
      workTeamSelected: [],
      workTeam: [],
      workTeamSearch: "",
      fechaInicioEmDialog : false,
      fechaFinEmDialog: false,
      fechaInicioEm: "",
      fechaFinEm:"",

      //Variables de DOCUMENTACIÓN
      offers: [],
      offersStatus: [],
      offerSelected: [],
      offerDialog: false,
      ordersDialog: false,
      orders: [],
      orderSelected: [],
      selectedIds: [],
      selectedEmpleado: null,
      nombreEmpleado: null,
      idCiaEmpleadoSelec: null,
      dialogEmpleadoSelector: false,
      setChanges: false,
      orderIsSelected: false,
      nameUrl: null,

      //Headers de las tablas
      offersHeader: [
        {text: this.$t('lOffer'), value: 'url', sortable: true, align: 'left', width: '30%',class: "headerTableColor"},
        {text: this.$t('lAuthor'), value: 'autor', sortable: true, align: 'left', filterable: true, width: '15%',class: "headerTableColor"},
        {text: this.$t('lVersion'), value: 'numeroVersion', align: 'left', sortable: false, width: '15%',class: "headerTableColor"},
        {text: this.$t('lRevision'), value: 'numeroRevision', align: 'left', sortable: false, width: '15%',class: "headerTableColor"},
        {text: this.$t('lState'), value: 'nombre', align: 'left', sortable: false, width: '15%',class: "headerTableColor"},
        {value: 'actions', align: 'right', sortable: false, width: '10%',class: "headerTableColor"}
      ],
      headers: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '20%',class: "headerTableColor"},
        {text: this.$t('lName'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '30%',class: "headerTableColor"},
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'left', sortable: false, width: '25%',class: "headerTableColor"},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'left', sortable: false, width: '25%',class: "headerTableColor"},
      ],
      headersSons: [
        {text: 'Código', value: 'idProyecto', sortable: false, align: 'left', width: '10%',class: "headerTableColor"},
        {text: 'Nombre', value: 'nombre', sortable: false, align: 'left', width: '12%',class: "headerTableColor"},
        {text: 'Estado', value: 'estadoProyecto.nombre', sortable: false, align: 'left', width: '15%',class: "headerTableColor"},
        {text: 'Cliente', value: 'cliente.nombre', sortable: true, align: 'left', width: '15%',class: "headerTableColor"},
        {text: 'Responsable Comercial', value: 'full_nameRC', sortable: false, align: 'left', width: '15%',class: "headerTableColor"},
        {text: 'Responsable Técnico', value: 'full_nameRT', sortable: false, align: 'left', width: '15%',class: "headerTableColor"},
        {text: 'Fecha inicio', value: 'fechaInicio', sortable: true, align: 'left', width: '15%',class: "headerTableColor"},
        {text: 'Fecha fin', value: 'fechaFin', sortable: true, align: 'left', width: '15%',class: "headerTableColor"},
        {text: 'Fecha Garantía', value: 'fechaGarantia', sortable: false, align: 'left', width: '15%',class: "headerTableColor"},

      ],
      validatorsHeaders: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '12%',class: "headerTableColor"},
        {text: this.$t('lName'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '12%',class: "headerTableColor"},
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'left', sortable: false, width: '12%',class: "headerTableColor"},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'left', sortable: false, width: '12%',class: "headerTableColor"},
        { value: 'actions', align: 'right', sortable: false, width: '10%',class: "headerTableColor"}
      ],
      workTeamHeaders: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '12%',class: "headerTableColor"},
        {text: this.$t('lName'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '12%',class: "headerTableColor"},
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'left', sortable: false, width: '12%',class: "headerTableColor"},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'left', sortable: false, width: '12%',class: "headerTableColor"},
        {text: this.$t('lOffice'), value: 'oficina.nombre', align: 'left', sortable: false, width: '12%',class: "headerTableColor"},
        {text: this.$t('lPosition'), value: 'puesto.nombre', align: 'left', sortable: false, width: '12%',class: "headerTableColor"},
        {text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: false, width: '12%',class: "headerTableColor"},
        {text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, width: '12%',class: "headerTableColor"},
        {text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, width: '10%',class: "headerTableColor"}
      ],
      ordersHeaders: [
        {text: this.$t('lOrder'), value: 'uri', sortable: true, align: 'left', width: '45%',class: "headerTableColor"},
        {text: this.$t('lAuthor'), value: 'autor', sortable: true, align: 'left', filterable: true, width: '45%',class: "headerTableColor"},
        {value: 'actions', align: 'right', sortable: false, width: '10%',class: "headerTableColor"}
      ],
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
    }
  },
  methods: {
    deshabilitarPaginacion(pageCount){
      if(pageCount==1){
        return false
      } else
      return true
    },

    getUserLoggedInRolesAndIdCia(){
      let user = JSON.parse(this.$store.getters.user)
      this.userLoggedInRoles = user.roles
      this.userLoggedInIdCia = user.idCiaEmpleado
      this.getUserRoles()
      this.checkUserRoles()
    },

    getUserRoles() {
      this.userLoggedInRoles.forEach((rol, index) => {
        this.roles[index] = this.userLoggedInRoles[index].nombre;
      });
    },

    checkUserRoles(){
      if (this.roles.includes("ROLE_ADMIN") || this.userLoggedInIdCia === this.proyectoDTO.proyecto.idCiaRT ||
          this.userLoggedInIdCia === this.proyectoDTO.proyecto.idCiaRC){
        this.showRentabilidad = true
      }
    },

    saveClienteSelector(cliente) {
      this.dialogListaClientes = false
      cliente != null ?
          this.proyectoDTO.proyecto.cliente = cliente :
          this.proyectoDTO.proyecto.cliente = null
      this.proyectoDTO.proyecto.idCliente = this.proyectoDTO.proyecto.cliente.idCliente
      this.clienteSelected = cliente.nombre
    },

    saveEmpleadoSelector(empleado) {

      if (empleado[0] !== null && empleado[0] !== undefined){
        this.selectedEmpleado = empleado[0]
        this.nombreEmpleado = empleado[0].idCiaEmpleado + ' - ' +
            empleado[0].nombre + ' ' +
            empleado[0].primerApellido + ' ' +
            empleado[0].segundoApellido
        this.idCiaEmpleadoSelec = empleado[0].idCiaEmpleado
      }
      else{
        this.selectedEmpleado = null
        this.nombreEmpleado = null
        this.idCiaEmpleadoSelec = null
      }

      this.dialogEmpleadoSelector = false
    },

    saveProyectoSelector(proyectoPadre){
      if(proyectoPadre[0].idProyecto != this.proyectoDTO.proyecto.idProyecto && proyectoPadre[0].idProyecto != undefined){
      this.dialogProyectoSelector = false
      this.selectProyectoPadre = proyectoPadre != null ? proyectoPadre[0] : null
      this.nombreProyectoPadreCompuesto = this.selectProyectoPadre.idProyecto + ' - ' + this.selectProyectoPadre.nombre
      this.proyectoDTO.proyecto.idProyectoPadre = this.selectProyectoPadre.idProyecto
      this.proyectoDTO.proyecto.nombreProyectoPadre = this.selectProyectoPadre.nombre

      this.dialogProyectoSelector = false
      }else{
        gestionarAvisos('warning',this.$t('tErrorAlert'),this.$t('tErrorFatherProject'))
        this.dialogProyectoSelector = false
        this.selectProyectoPadre = null
        this.nombreProyectoPadreCompuesto = ''

      }
    },

    getProjectInfo() {
      
      proyectoService.retrieveProjectInfo(this.$route.params.id)
          .then((response) => {
            this.proyectoDTO = response.data
            this.workTeam = this.proyectoDTO.empleadosEquipo
            this.workTeamSelected = this.workTeam
            this.offers = response.data.ofertas
            this.orders = this.proyectoDTO.pedidos
            this.validatorsSelected = this.proyectoDTO.validadores
            this.lastRTidCiaBeforeChange = this.proyectoDTO.proyecto.idCiaRT
            this.nombreProyectoPadreCompuesto=('{} - {}', this.proyectoDTO.proyecto.idProyectoPadre.toString(), this.proyectoDTO.proyecto.nombreProyectoPadre)
            this.clienteSelected = this.proyectoDTO.proyecto.nombreCliente
          })
          .catch((error) => {
            console.log(error)
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      this.idCiaEmpleadoSelec=this.offers.idResponsableComercial
    },

    getEstadosProyecto() {
      let filteredActive = true;
      estadosProyectoService.retrieveEstadosProyecto(filteredActive)
          .then((response) => {
            this.estadosProyecto = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getAllResponsablesComerciales() {
      this.responsablesComerciales = []
      empleadosService.getRcsFromProjectsByUser(true)
          .then((response) => {
            this.responsablesComerciales = response.data
            
          })
          .catch((error) => {
            gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    getAllResponsablesTecnicos() {
      this.responsablesTecnicos = []
      empleadosService.getRtsFromProjectsByUser(true)
            .then((response) => {
              this.responsablesTecnicos = response.data
              
            })
            .catch((error) => {
              gestionarErrores(error, 'error', this.$t('lErrorAlert'),
                  this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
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
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    getAllTiposDesarrollo() {
      let filterActive = true
      tipoDesarrolloService.getAllTiposDesarrollo(filterActive)
          .then((response) => {
            this.tiposDesarrollo = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    getAllTiposGestorDocumentacion() {
      tipoGestorDocumentacionService.getAllTiposGestorDocumentacion()
          .then((response) => {
            this.tiposGestionDocumental = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    getAllValidators() {
      this.allValidators = []
      proyectoService.getEmpleadosCanBeValidators().then((response) => {
        this.allValidators = response.data

        let indexRT = this.allValidators.findIndex(empleado => empleado.idCiaEmpleado ===
            this.proyectoDTO.proyecto.idCiaRT)
        if (indexRT!==-1){
          this.allValidators.splice(indexRT,1)
        }

      }).catch((error) => {
        gestionarErrores(error, 'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
    },

    getOffersStatus() {
      this.offersStatus = []
      estadosOfertaService.getAllEstadosOferta(true)
          .then((response) => {
            this.offersStatus = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
      
    },
    getSonsProjects(){
      if(this.$route.params.id===undefined){
        this.sonProject = []
        return
      }
      proyectoService.getSonProjects(this.$route.params.id)
        .then((response) => {
          this.sonProject =  response.data
        })
        .catch((error) => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
    },

    selectRT() {
      let indexRT = this.proyectoDTO.validadores.findIndex(empleado =>
          empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT)
      if (indexRT!==-1){
        this.proyectoDTO.validadores.splice(indexRT,1)
      }
      if (this.lastRTidCiaBeforeChange!==null && this.proyectoDTO.equiposTrabajo!==null){
        indexRT = this.proyectoDTO.equiposTrabajo.findIndex(empleado =>
            empleado.idCiaEmpleado === this.lastRTidCiaBeforeChange)
        if (indexRT!==-1){
          this.proyectoDTO.equiposTrabajo.splice(indexRT,1)
          this.proyectoDTO.empleadosEquipo.splice(indexRT,1)
        }
      }
      this.lastRTidCiaBeforeChange = this.proyectoDTO.proyecto.idCiaRT
      if (this.proyectoDTO.equiposTrabajo===null){
        this.proyectoDTO.equiposTrabajo = []
        this.proyectoDTO.empleadosEquipo = []
      }
      if (this.proyectoDTO.proyecto.idCiaRT!==undefined){
        indexRT = this.proyectoDTO.equiposTrabajo.findIndex(empleado =>
            empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT)
        if (indexRT===-1){
          this.proyectoDTO.equiposTrabajo.push(this.responsablesTecnicos.find(empleado =>
              empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT))
          this.proyectoDTO.empleadosEquipo.push(this.responsablesTecnicos.find(empleado =>
              empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT))
        }
      }

      this.getAllValidators()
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

    getAllWorkTeam() {
      this.allValidators = []
      rolesService.retrieveRolesExcept(8)
          .then((response) => {
            this.allWorkTeam = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })

    },
    getWorkTeamProyecto() {
      this.workTeam = []

    },

    showWorkTeamDialog() {
      this.getAllWorkTeam()
      this.workTeamDialog = true;
    },

    saveWorkTeam() {
      for(const empleado of this.workTeamSelected){
        let emAux = empleado
        let indexEmSelected = this.proyectoDTO.equiposTrabajo.findIndex(empleadoE =>
        empleadoE.idCiaEmpleado === emAux.idCiaEmpleado
        )
         if (indexEmSelected===-1){
        emAux.fechaInicio = this.parseDate(this.fechaInicioEm)
        emAux.fechaFin = this.parseDate(this.fechaFinEm)
        this.proyectoDTO.empleadosEquipo.push(emAux)
        this.proyectoDTO.equiposTrabajo.push(emAux)
        }
      }
      if(this.proyectoDTO.empleadosEquipo.length!=this.workTeamSelected){
        for(const empleado of this.proyectoDTO.empleadosEquipo){
        let emAux = empleado
        let indexEmSelected = this.workTeamSelected.findIndex(empleadoE =>
        empleadoE.idCiaEmpleado === emAux.idCiaEmpleado
        )
         if (indexEmSelected===-1){
           let indexE = this.proyectoDTO.equiposTrabajo.findIndex(e =>
                    e.idCiaEmpleado === emAux.idCiaEmpleado
           )
              this.proyectoDTO.empleadosEquipo.splice(indexE,1)
              this.proyectoDTO.equiposTrabajo.splice(indexE,1)
         }

        }
      }

      this.workTeam = this.proyectoDTO.empleadosEquipo

      if (this.proyectoDTO.proyecto.idCiaRT!==undefined && this.proyectoDTO.proyecto.idCiaRT !== null){
        let indexRT = this.proyectoDTO.equiposTrabajo.findIndex(empleado =>
            empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT)
        if (indexRT===-1){
          this.proyectoDTO.equiposTrabajo.push(this.responsablesTecnicos.find(empleado =>
              empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT))
        }
      }
      this.workTeamDialog = false
      this.workTeamSearch = ''
      this.fechaInicioEm = ''
      this.fechaFinEm=''
    },
    cancelWorkTeam() {
      this.workTeamDialog = false
      this.workTeamSearch = ''
      this.workTeamSelected = this.workTeam
    },
    deleteWorkTeam(item) {
      let index = this.workTeam.indexOf(item)
      this.workTeam.splice(index, 1)
      this.workTeamSelected = this.workTeam
    },
    altaOferta(){
      this.setChanges=true
      this.nameUrl=null
      this.offerDialog=true
      ofertasService.emptyOffer().then((response) =>{
        this.offerSelected=response.data
        this.offerSelected.idOferta=-1

        this.offerSelected.idProyecto=this.proyectoDTO.proyecto.idProyecto
        this.offerSelected.proyecto=this.proyectoDTO.proyecto
      }).catch((error) => {
        gestionarErrores(error, 'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
    },
    createOffer(numeroVersion, numeroRevision, idEstadoOferta){
      this.offerDialog = false
      this.offerSelected.numeroVersion = parseInt(numeroVersion)
      this.offerSelected.numeroRevision = parseInt(numeroRevision)
      this.offerSelected.numeroOferta = 1
      this.offerSelected.idResponsableComercial=this.proyectoDTO.proyecto.idCiaRC
      estadosOfertaService.getEstadoOfertaByName(idEstadoOferta.toString())
          .then((response) => {
            this.offerSelected.estadoOferta = response.data
            empleadosService.getEmployeesByIdCia(this.offerSelected.idResponsableComercial)
                .then((response) => {
                  this.offerSelected.empleadoResponsableComercial = response.data
                  this.offerSelected.idEstadoOferta=this.offerSelected.estadoOferta.idEstadoOferta
                  ofertasService.createOffers(this.offerSelected).then(() =>{
                    gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
                  }).catch((error) => {
                    gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                        this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
                  })
                  this.setChanges=false
                  this.getProjectInfo()
                })
                .catch((error) => {
                  gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                      this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
                })
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    editOffer(item) {
      this.nameUrl=null
      this.offerSelected = Object.assign({}, item)
      this.idCiaEmpleadoSelec=this.offerSelected.idResponsableComercial
      this.nombreEmpleado = this.offerSelected.empleadoResponsableComercial.idCiaEmpleado + ' - ' +
          this.offerSelected.empleadoResponsableComercial.nombre + ' ' +
          this.offerSelected.empleadoResponsableComercial.primerApellido + ' ' +
          this.offerSelected.empleadoResponsableComercial.segundoApellido
      this.offerDialog = true
    },
    saveOffer(numeroVersion, numeroRevision, idEstadoOferta) {
      this.offerSelected.numeroVersion = parseInt(numeroVersion)
      this.offerSelected.numeroRevision = parseInt(numeroRevision)
      this.offerSelected.idResponsableComercial=this.idCiaEmpleadoSelec
      estadosOfertaService.getEstadoOfertaByName(idEstadoOferta.toString())
          .then((response) => {
            this.offerSelected.estadoOferta = response.data
            empleadosService.getEmployeesByIdCia(this.idCiaEmpleadoSelec)
                .then((response) => {
                  this.offerSelected.empleadoResponsableComercial = response.data
                  this.offerSelected.idEstadoOferta = this.offerSelected.estadoOferta.idEstadoOferta
                  this.offerSelected.idProyecto=this.proyectoDTO.proyecto.idProyecto

                  ofertasService.updateOffer(this.offerSelected).then(() =>{
                    this.offerDialog = false;
                    this.getProjectInfo()
                    gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
                  }).catch((error) => {
                    gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                        this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
                  })
                })
                .catch((error) => {
                  gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                      this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
                })
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },
    deleteOffer(item) {
      for(let i=0; i< this.offers.length;i++){
        if(this.offers[i].idOferta === item.idOferta){


          mostrarSolicitudConfirmarOperacion('question',this.$t('tDeactivateItem'), this.$t('lDeactivateItem'),
              this.$t('bCancel'),this.$t('bDeactivate')).then((result) => {

            if (result.isConfirmed) {
              ofertasService.deleteOffers(this.offers[i].idOferta).then(() =>{
                gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
                this.offers.splice(i,1)
                this.offers.push()
              }).catch((error) => {
                gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
              })
              this.orders.splice(i,1)
              this.orders.push()
            }
          })
          this.offers.splice(i,1)
          this.offers.push()
        }
      }
      this.proyectoDTO.ofertas=this.offers
    },
    altaPedido(){
      this.setChanges=true
      this.nameUrl=null
      pedidosService.emptyOrder().then((response) =>{
        this.orderSelected=response.data
        this.ordersDialog=true
        this.orderSelected.idProyecto=this.proyectoDTO.proyecto.idProyecto
        this.orderSelected.proyecto=this.proyectoDTO.proyecto
      }).catch((error) => {
        gestionarErrores(error, 'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
    },
    createOrder(){
      pedidosService.createOrder(this.orderSelected).then(() =>{
        this.setChanges=false
        this.getProjectInfo()
        this.ordersDialog=false
        gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
      }).catch((error) => {
        gestionarErrores(error, 'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
    },
    editOrder(item) {
      this.nameUrl=null
      this.orderSelected = Object.assign({}, item)
      this.ordersDialog=true
    },
    saveOrder(){
      pedidosService.updateOrder(this.orderSelected).then(() =>{
        this.ordersDialog = false;
        this.getProjectInfo()
        gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
      }).catch((error) => {
        gestionarErrores(error, 'error',this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
      })
    },
    getFileName(event) {
      this.nameUrl = event[0].name
      this.offerSelected.url=this.nameUrl;
      this.orderSelected.uri=this.nameUrl;
    },
    deleteOrder(item) {
      for(let i=0; i< this.orders.length;i++){
        if(this.orders[i].id === item.id){
          let idToDelete = item.id

          mostrarSolicitudConfirmarOperacion('question',this.$t('tDeactivateItem'), this.$t('lDeactivateItem'),
              this.$t('bCancel'),this.$t('bDeactivate')).then((result) => {
            if (result.isConfirmed) {
              pedidosService.deleteOrder(idToDelete).then(() =>{
                gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
              }).catch((error) => {
                gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
              })
              this.orders.splice(i,1)
              this.orders.push()
            }
          })

        }
      }
      this.proyectoDTO.pedidos=this.orders
    },
    save() {
      this.message = this.$t("lSavingProject");
      this.dialogLoadSpinner = true;
      if(this.$route.params.id !== undefined){
        proyectoService.updateProject(this.proyectoDTO.proyecto.idProyecto,this.proyectoDTO)
            .then(() =>{
              this.$router.go(-1)
              this.dialogLoadSpinner = false;
              gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
            }).catch((error) => {
          this.dialogLoadSpinner = false
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      }else {
        proyectoService.saveNewProject(this.proyectoDTO)
            .then(() =>{
              this.$router.go(-1)
              this.dialogLoadSpinner = false;
              gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'))
            }).catch((error) => {
              this.dialogLoadSpinner = false
              gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      }

    },
    cancel() {
      this.$router.go(-1)
      this.clearValidations()
    },

    saveCreateProyect(){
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
    getAdminUser(){
      proyectoService.getAdminUser().then((response) => {
        this.empleadoAdmin=response.data
        if(this.empleadoAdmin === ''){
          this.empleadoAdmin = null
        }
      })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    createProyectDefaultValue(){
      if(this.$route.params.id === undefined){
        this.disableEstadoProyecto = false
        this.proyectoDTO.proyecto.idEstadoProyecto = 3
        this.disabledTabs = [false, false, false, true, true]
      }
    },
    dateNow(){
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
        this.now=[this.year, this.month, this.day].join('-')

    },
    parseDate (date) {
      if (date==null || date ==='') return null

      return date.split('-').reverse().join('/')
    },


  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    fechaIniProyectoFormatted(){
      return this.parseDate(this.proyectoDTO.proyecto.fechaInicio)
    },
    fechaFinProyectoFormatted(){
      return this.parseDate(this.proyectoDTO.proyecto.fechaFin)
    },
    fechaGarantiaProyectoFormatted(){
      return this.parseDate(this.proyectoDTO.proyecto.fechaGarantia)
    },
    isDark(){
      return this.$vuetify.theme.dark;
    }
  },
  mounted() {
    if(this.$route.params.rent === 'rentabilidad')
      this.tabs = 3

    if (this.$route.params.id !== undefined){
      this.getProjectInfo(this.$route.params.id)
    }
    else{
      this.createProyectDefaultValue()
    }
    this.getAdminUser()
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
  }
}
</script>

