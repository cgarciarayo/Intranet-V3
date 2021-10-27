<template>
  <div>
    <div class="mt-5 ml-5">
      <h1>{{ this.$route.params.id? this.pageTitle + " " + proyectoDTO.proyecto.idProyecto: "Nuevo Proyecto"}}</h1>
    </div>
    <template>
      <v-card>
        <template>
          <v-tabs
              v-model="tabs"
              centered
          >
            <v-tab
                v-for="n in tabItems"
                :key="n"
            >
              {{ n }}
            </v-tab>
          </v-tabs>
        </template>

        <v-tabs-items v-model="tabs">
          <v-form ref="form" >
          <!--          Pestaña de Datos del Proyecto-->
          <v-tab-item>

            <v-card flat>
              <v-card-text>
                <v-container>
                  <v-row>
                    <!--nombre-->
                    <v-col
                        cols="12"
                        md="5"
                        v-if="this.$route.params.id === undefined"
                    >

                      <v-text-field
                          v-model="proyectoDTO.proyecto.nombre"
                          :rules="[rules.val.required,rules.notEmptyText, rules.maxLength125]"
                          :label="$t('lName')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          append-icon="mdi-account-outline"
                          :disabled="this.$route.params.id !== undefined"
                      ></v-text-field>
                    </v-col>

                    <v-col
                        cols="12"
                        md="4"
                        v-else
                    >
                      <v-text-field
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
                          :value="proyectoDTO.proyecto.cliente.nombre"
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
                          :singleSelection="true"
                          @cancel="dialogListaClientes = false"
                          @save="saveClienteSelector"
                          class="elevation-2"
                      />
                    </v-col>

                    <v-col
                        cols="12"
                        md="3"
                        v-else
                    >
                      <v-text-field
                          :value="proyectoDTO.proyecto.cliente.nombre"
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
                          :singleSelection="true"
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
                          v-model="proyectoDTO.proyecto.idTipoProyecto"
                          :items="tiposProyecto"
                          :item-text="item => item.nombre"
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
                          v-model="proyectoDTO.proyecto.idTipoDesarrollo"
                          :items="tiposDesarrollo"
                          :item-text="item=> item.nombre"
                          item-value="idTipoDesarrollo"
                          :label="$t('DevelopmentType')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :rules="[rules.val.required]"
                      >
                      </v-autocomplete>
                    </v-col>
                    <!--unidad de ejecuciçon-->
                    <v-col>
                      <v-autocomplete
                          v-model="proyectoDTO.proyecto.idUnidadEjecucion"
                          :items="unidadesEjecucion"
                          :item-text="item => item.nombre"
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
                    <v-col
                        cols="12"
                        md="3"
                    >
                      <v-text-field
                          :value="proyectoDTO.proyecto.idProyectoPadre"
                          :label="$t('lDadProyect')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          append-icon="mdi-account-outline"
                          @click="dialogProyectoSelector = true"
                          readonly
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
                    <v-col
                        cols="12"
                        md="3"
                    >
                      <v-menu
                          ref="fechaInicio"
                          v-model="fechaInicioDialog"
                          :close-on-content-click="false"
                          transition="scale-transition"
                          offset-y
                          max-width="290px"
                          min-width="auto"
                      >
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field
                              v-model="proyectoDTO.proyecto.fechaInicio"
                              :label="$t('lInitialDate')"
                              persistent-hint
                              prepend-icon="mdi-calendar"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :rules="[rules.val.required]"
                              readonly
                              v-bind="attrs"
                              v-on="on"
                          ></v-text-field>
                        </template>
                        <v-row justify="center">
                          <v-date-picker
                              v-model="proyectoDTO.proyecto.fechaInicio"
                              class="mt-4"
                              locale='es'
                              :max ="proyectoDTO.proyecto.fechaFin"


                          >
                            <v-spacer></v-spacer>
                            <v-btn
                                text
                                color="primary"
                                @click="fechaInicioDialog = false"
                            >
                              Cancel
                            </v-btn>
                            <v-btn
                                text
                                color="primary"
                                @click="$refs.fechaInicio.save(proyectoDTO.proyecto.fechaInicio)"
                            >
                              OK
                            </v-btn>
                          </v-date-picker>
                        </v-row>
                      </v-menu>
                    </v-col>
                    <!--fecha fin-->
                    <v-col cols="12" md="3">
                      <v-menu
                          ref="fechaFin"
                          v-model="fechaFinDialog"
                          :close-on-content-click="false"
                          transition="scale-transition"
                          offset-y
                          max-width="290px"
                          min-width="auto"
                      >
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field
                              v-model="proyectoDTO.proyecto.fechaFin"
                              :label="$t('lEndDate')"
                              persistent-hint
                              prepend-icon="mdi-calendar"
                              :placeholder="$t('lRequiredPlaceholder')"
                              readonly
                              :rules="[rules.val.required]"
                              v-bind="attrs"
                              v-on="on"

                          ></v-text-field>
                        </template>
                        <v-row justify="center">
                          <v-date-picker
                              v-model="proyectoDTO.proyecto.fechaFin"
                              class="mt-4"
                              locale='es'
                              :min="proyectoDTO.proyecto.fechaInicio === null? now:proyectoDTO.proyecto.fechaInicio"

                          >
                            <v-spacer></v-spacer>
                            <v-btn
                                text
                                color="primary"
                                @click="fechaFinDialog = false"
                            >
                              Cancel
                            </v-btn>
                            <v-btn
                                text
                                color="primary"
                                @click="$refs.fechaFin.save(proyectoDTO.proyecto.fechaFin)"
                            >
                              OK
                            </v-btn>
                          </v-date-picker>
                        </v-row>
                      </v-menu>
                    </v-col>
                    <!--fecha garantia-->
                    <v-col cols="12" md="3">
                      <v-menu
                          ref="fechaGarantia"
                          v-model="fechaGarantiaDialog"
                          :close-on-content-click="false"
                          transition="scale-transition"
                          offset-y
                          max-width="290px"
                          min-width="auto"
                      >
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field
                              v-model="proyectoDTO.proyecto.fechaGarantia"
                              :label="$t('lWarrantyDate')"
                              persistent-hint
                              prepend-icon="mdi-calendar"
                              readonly
                              v-bind="attrs"
                              v-on="on"
                              :rules="proyectoDTO.proyecto.idEstadoProyecto === 351 ?  [rules.val.required]:[]"
                          ></v-text-field>
                        </template>
                        <v-row justify="center">
                          <v-date-picker
                              v-model="proyectoDTO.proyecto.fechaGarantia"
                              locale='es'
                              class="mt-4"
                              :min="proyectoDTO.proyecto.fechaFin"
                          >
                            <v-spacer></v-spacer>
                            <v-btn
                                text
                                color="primary"
                                @click="fechaGarantiaDialog = false"
                            >
                              Cancel
                            </v-btn>
                            <v-btn
                                text
                                color="primary"
                                @click="$refs.fechaGarantia.save(proyectoDTO.proyecto.fechaGarantia)"
                            >
                              OK
                            </v-btn>
                          </v-date-picker>
                        </v-row>
                      </v-menu>
                    </v-col>
                  </v-row>
                  <v-row>
                    <!--documentación-->
                    <v-col cols="12" md="3">
                      <v-autocomplete
                          v-model="proyectoDTO.proyecto.tipoGestorDocumental.descripcion"
                          :items="tiposGestionDocumental"
                          :item-text="item => item.descripcion"
                          item-value="idTipoGestorDocumental"
                          :label="$t('lProyectDocumentation')"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :rules="[rules.val.required]"
                      >
                      </v-autocomplete>
                    </v-col>
                    <!--observaciones-->
                    <v-col
                        cols="12"
                        md="9"
                    >
                      <v-textarea
                          v-model="proyectoDTO.proyecto.observaciones"
                          :label="$t('lDescription')"
                          :counter="300"
                          :rules="[rules.maxLength300]"
                          rows="1"
                      ></v-textarea>
                    </v-col>
                  </v-row>

                </v-container>
                <!--                <v-card-actions>-->
                <!--                  <v-btn color="secondary">-->
                <!--                    {{ $t('bCancel') }}-->
                <!--                  </v-btn>-->
                <!--                  <v-spacer></v-spacer>-->
                <!--                  <v-spacer></v-spacer>-->
                <!--                  <v-btn color="primary">-->
                <!--                    {{ $t('bSave') }}-->
                <!--                  </v-btn>-->
                <!--                </v-card-actions>-->
              </v-card-text>
            </v-card>
          </v-tab-item>
          <!--          Pestaña de Responsables-->
          <v-tab-item>
            <v-card flat>
              <v-card-text>
                <v-container>
                  <v-row>
                    <!--Responsable Comercial-->
                    <v-col
                        cols="12"
                        md="6"
                    >
                      <v-autocomplete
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
                    <v-col
                        cols="12"
                        md="6"
                    >
                      <v-autocomplete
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
                    <h2>{{ $t('tValidators') }}</h2>
                    <v-spacer></v-spacer>
                    <v-btn
                        right
                        color="primary"
                        @click="validatorDialog=true;"
                    >
                      {{ $t('bAddValidators') }}
                    </v-btn>
                  </v-row>
                  <!--Tabla Validadores-->
                  <v-row>
                      <v-data-table
                          :headers="validatorsHeaders"
                          :items="this.proyectoDTO.validadores"
                          :footer-props="footerProps"
                          sort-by="idCiaEmpleado"
                          class="elevation-1"
                          :no-data-text="$t('tNoValidatorsAssigned')"
                          style="width: 100%; margin-top: 15px"
                      >
                        <template v-slot:[`item.actions`]="{ item }">
                          <v-tooltip top>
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
                            <span>{{ $t('ttDeactivate') }}</span>
                          </v-tooltip>
                        </template>

                        <template v-slot:top>
                          <v-dialog
                              v-model="validatorDialog"
                              persistent
                              max-width="1000px"
                              hide-overlay
                              transition="dialog-bottom-transition"
                          >
                            <v-card>
                              <h1 class="ml-5 pt-5">{{ $t('tValidators') }}</h1>
                              <v-card-title>
                                <v-text-field
                                    v-model="validatorSearch"
                                    append-icon="mdi-magnify"
                                    :label="$t('lFilterCiaCode')"
                                    single-line
                                    hide-details
                                ></v-text-field>
                                <v-spacer></v-spacer>
                                <v-spacer></v-spacer>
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
                                    class="elevation-1"
                                >
                                </v-data-table>
                              </v-container>
                              <v-card-actions>
                                <v-spacer></v-spacer>
                                <v-btn
                                    color="secondary"
                                    @click="cancelValidators"
                                >
                                  {{ $t('bCancel') }}
                                </v-btn>
                                <v-btn
                                    color="primary"
                                    @click="saveValidators"
                                >
                                  {{ $t('bSave') }}
                                </v-btn>
                                <v-spacer></v-spacer>
                              </v-card-actions>
                            </v-card>
                          </v-dialog>
                        </template>
                      </v-data-table>
                  </v-row>
                </v-container>
              </v-card-text>
              <!--              <v-card-actions>-->
              <!--                <v-btn color="secondary">-->
              <!--                  {{ $t('bCancel') }}-->
              <!--                </v-btn>-->
              <!--                <v-spacer></v-spacer>-->
              <!--                <v-spacer></v-spacer>-->
              <!--                <v-btn color="primary">-->
              <!--                  {{ $t('bSave') }}-->
              <!--                </v-btn>-->
              <!--              </v-card-actions>-->
            </v-card>
          </v-tab-item>
          <!--          Pestaña de Equipo de Trabajo-->
          <v-tab-item>
            <v-card flat>
              <v-card-text>
                <v-container>
                  <v-row>
                    <h2>{{ $t('tWorkTeam') }}</h2>
                    <v-spacer></v-spacer>
                    <v-spacer></v-spacer>
                    <v-btn
                        right
                        color="primary"
                        @click="workTeamDialog=true;"
                    >{{ $t('bAddWorkTeam') }}
                    </v-btn>
                  </v-row>
                  <v-row>
                    <v-col cols="12" md="12">
                      <v-data-table
                          :headers="workTeamHeaders"
                          :items="workTeam"
                          :footer-props="footerProps"
                          sort-by="idCiaEmpleado"
                          sort-desc
                      >
                        <template v-slot:[`item.actions`]="{ item }">
                          <v-tooltip top>
                            <template v-slot:activator="{ on, attrs }">
                              <v-icon
                                  color="error"
                                  v-bind="attrs"
                                  v-on="on"
                                  @click="deleteWorkTeam(item)">
                                mdi-delete
                              </v-icon>
                            </template>
                            <span>{{ $t('ttDeactivate') }}</span>
                          </v-tooltip>
                        </template>

                        <template v-slot:top>
                          <v-dialog
                              v-model="workTeamDialog"
                              persistent
                              max-width="1000px"
                          >
                            <v-card>
                              <h1 class="pt-5 ml-5">{{ $t('tWorkTeam') }}</h1>
                              <v-card-title>
                                <v-text-field
                                    v-model="workTeamSearch"
                                    append-icon="mdi-magnify"
                                    :label="$t('lFilterCiaCode')"
                                    single-line
                                    hide-details
                                ></v-text-field>
                                <v-spacer></v-spacer>
                                <v-spacer></v-spacer>
                              </v-card-title>
                              <v-container>
                                <v-data-table
                                    v-model="workTeamSelected"
                                    :headers="headers"
                                    :items="allWorkTeam"
                                    :search="workTeamSearch"
                                    :footer-props="footerProps"
                                    item-key="idCiaEmpleado"
                                    show-select
                                    class="elevation-1"
                                >
                                </v-data-table>
                              </v-container>
                              <v-card-actions>
                                <v-spacer></v-spacer>
                                <v-btn
                                    color="secondary"
                                    @click="cancelWorkTeam"
                                >
                                  {{ $t('bCancel') }}
                                </v-btn>
                                <v-btn
                                    color="primary"
                                    @click="saveWorkTeam"
                                >
                                  {{ $t('bSave') }}
                                </v-btn>
                                <v-spacer></v-spacer>
                              </v-card-actions>
                            </v-card>
                          </v-dialog>
                        </template>
                      </v-data-table>
                    </v-col>
                  </v-row>
                </v-container>
              </v-card-text>
              <!--              <v-card-actions>-->
              <!--                <v-btn color="secondary">-->
              <!--                  {{ $t('bCancel') }}-->
              <!--                </v-btn>-->
              <!--                <v-spacer></v-spacer>-->
              <!--                <v-spacer></v-spacer>-->
              <!--                <v-btn color="primary">-->
              <!--                  {{ $t('bSave') }}-->
              <!--                </v-btn>-->
              <!--              </v-card-actions>-->
            </v-card>
          </v-tab-item>
          <!--          Pestaña de Rentabilidad-->
          <v-tab-item>
            <rentabilidad
                :tab-item-rentabilidad="true"
                :estado-proyecto="proyectoDTO"
            />
          </v-tab-item>
          <!--          Pestaña de Documentación-->
          <v-tab-item>
            <v-card flat>
              <v-card-text>
                <v-container>
                  <v-row>
                    <h3>{{ $t('tOffers') }}</h3>
                    <v-spacer></v-spacer>
                    <v-spacer></v-spacer>
                    <v-btn
                        right
                        color="primary"
                        @click="offerDialog=true"
                    >{{ $t('bAddOffert') }}
                    </v-btn>
                  </v-row>
                  <v-row>
                    <v-col cols="12" md="12">
                      <v-data-table
                          :headers="offersHeader"
                          :items="offers"
                          :footer-props="footerProps"
                          sort-desc
                      >
                        <template v-slot:[`item.actions`]="{ item }">
                          <v-tooltip top>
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
                            <span>{{ $t('ttDeactivate') }}</span>
                          </v-tooltip>
                          <v-tooltip top>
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
                            <span>{{ $t('ttDeactivate') }}</span>
                          </v-tooltip>
                        </template>

                        <template v-slot:top>
                          <v-dialog v-model="offerDialog" persistent max-width="1000px">
                            <v-form ref="form">
                              <v-card tile>
                                <v-card-title>
                                  <h2>{{ $t('tOffers') }}</h2>
                                </v-card-title>
                                <v-card-text>
                                  <v-container>
                                    <v-row>
                                      <v-col cols="12" md="4">
                                        <v-text-field
                                            v-model="offerSelected.nversion"
                                            class="mr-4"
                                            :label="$t('lVersion')"
                                            :rules="[rules.required, rules.noNegativeValue]"
                                            type="number"
                                            min="0"
                                        ></v-text-field>
                                      </v-col>
                                      <v-col cols="12" md="4">
                                        <v-text-field
                                            v-model="offerSelected.nrevision"
                                            class="mr-4"
                                            :label="$t('lRevision')"
                                            :rules="[rules.required, rules.noNegativeValue]"
                                            type="number"
                                            min="0"
                                        ></v-text-field>
                                      </v-col>
                                      <v-col cols="12" md="4">
                                        <v-autocomplete
                                            v-model="offerSelected.idEstadoOferta"
                                            :items="allOffers"
                                            :item-text="item => item.nombre"
                                            item-value="idEstadoOferta"
                                            :label="$t('lState')"
                                            :placeholder="$t('lRequiredPlaceholder')"
                                            :rules="[rules.required]"
                                        >
                                        </v-autocomplete>
                                      </v-col>
                                    </v-row>
                                    <v-row>
                                      <v-col cols="12" md="6">
                                        <v-file-input
                                            v-model="offerSelected.estado"
                                            multiple
                                            label="Archivo"
                                        ></v-file-input>
                                      </v-col>
                                      <v-col cols="12" md="6">
                                        <v-text-field
                                            :value=" offerSelected.idResponsableComercial !== undefined ?
                                              offerSelected.idResponsableComercial.idCiaEmpleado + ' - ' +
                                              offerSelected.idResponsableComercial.nombre + ' ' +
                                              offerSelected.idResponsableComercial.primerApellido + ' ' +
                                              offerSelected.idResponsableComercial.segundoApellido
                                            : ''"
                                            class="mr-4"
                                            readonly
                                            :label="$t('lAuthor')"
                                            :rules="[rules.required]"
                                            append-icon="mdi-magnify"
                                            @click="dialogEmpleadoSelector = true"
                                        >
                                        </v-text-field>
                                        <empleado-selector
                                            :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                                            :empleadoSelected.sync="offerSelected.idResponsableComercial"
                                            :singleSelection="true"
                                            @cancel="dialogEmpleadoSelector = false;"
                                            @save="saveEmpleadoSelector"
                                            class="elevation-2"
                                        />
                                      </v-col>
                                    </v-row>
                                  </v-container>
                                </v-card-text>
                                <v-card-actions>
                                  <v-btn color="secondary"
                                         @click="offerDialog = false; $refs.form.reset();">
                                    {{ $t('bCancel') }}
                                  </v-btn>
                                  <v-spacer></v-spacer>
                                  <v-spacer></v-spacer>
                                  <v-btn color="primary" @click="saveOffer()">
                                    {{ $t('bSave') }}
                                  </v-btn>
                                </v-card-actions>
                              </v-card>
                            </v-form>
                          </v-dialog>
                        </template>
                      </v-data-table>
                    </v-col>
                  </v-row>
                  <v-spacer></v-spacer>
                  <v-divider class="my-3"></v-divider>
                  <v-row>
                    <h3>{{ $t('tOrders') }}</h3>
                    <v-spacer></v-spacer>
                    <v-spacer></v-spacer>
                    <v-btn
                        right
                        color="primary"
                        @click="ordersDialog=true;"
                    >{{ $t('bAddOrder') }}
                    </v-btn>
                  </v-row>
                  <v-row>
                    <v-col cols="12" md="12">
                      <v-data-table
                          :headers="OrdersHeaders"
                          :items="orders"
                          :footer-props="footerProps"
                          sort-by="idCiaEmpleado"
                          sort-desc
                      >
                        <template v-slot:top>
                          <v-dialog v-model="ordersDialog" persistent max-width="1130px">
                            <v-form ref="form">
                              <v-card tile>
                                <v-card-title>
                                  <span class="headline ml-2 mt-2">{{ $t('tOrders') }}</span></v-card-title>
                                <v-card-text>
                                  <v-container>
                                    <v-file-input
                                        v-model="offers.estado"
                                        multiple
                                        label="Archivo"
                                    ></v-file-input>
                                  </v-container>
                                </v-card-text>
                                <v-card-actions>
                                  <v-btn
                                      color="secondary"
                                      @click="ordersDialog = false;
                                      $refs.form.reset();"
                                  >
                                    {{ $t('bCancel') }}
                                  </v-btn>
                                  <v-spacer></v-spacer>
                                  <v-spacer></v-spacer>
                                  <v-btn
                                      color="primary"
                                      @click="saveOffers()"
                                  >
                                    {{ $t('bSave') }}
                                  </v-btn>
                                </v-card-actions>
                              </v-card>
                            </v-form>
                          </v-dialog>
                        </template>
                      </v-data-table>
                    </v-col>
                  </v-row>
                </v-container>
              </v-card-text>
              <!--              <v-card-actions>-->
              <!--                <v-btn color="secondary">-->
              <!--                  {{ $t('bCancel') }}-->
              <!--                </v-btn>-->
              <!--                <v-spacer></v-spacer>-->
              <!--                <v-spacer></v-spacer>-->
              <!--                <v-btn color="primary">-->
              <!--                  {{ $t('bSave') }}-->
              <!--                </v-btn>-->
              <!--              </v-card-actions>-->
            </v-card>
          </v-tab-item>
          </v-form>
        </v-tabs-items>
        <v-card-actions>

          <v-col cols="5" md="2">
          </v-col>
          <v-btn
              color="secondary"
              @click="cancel"
          >
            {{ $t('bCancel') }}
          </v-btn>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-btn
              color="primary"
              @click="saveCreateProyect"
          >
            {{ $t('bSave') }}
          </v-btn>
          <v-col cols="5" md="2">
          </v-col>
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
import {clientesService} from "@/services/mantenimiento/clientes.service";
import {tiposProyectosService} from "@/services/mantenimiento/tipoProyectos.service";
import {tipoDesarrolloService} from "@/services/mantenimiento/tiposDesarrollo.service";
import {rolesService} from "@/services/mantenimiento/roles.service";
import {estadosOfertaService} from "@/services/mantenimiento/estadosOferta.service";
import rentabilidad from "@/components/Proyectos/Rentabilidad";
import EmpleadoSelector from "@/components/EmpleadoSelector";
import {gestionarAvisos, gestionarErrores} from "@/mixins/gestionAvisos";
import ClientsSelector from "@/components/ClientsSelector";
import proyectoSelector from "@/components/ProyectoSelector";

const originView = 'Proyecto'
export default {
  name: 'Proyecto',
  components: {
    EmpleadoSelector,
    rentabilidad,
    ClientsSelector,
    proyectoSelector,
  },
  data() {
    return {
      tabs: null,
      now: null,
      tabItems: [
        this.$t('tProyectData'),
        this.$t('tResponsible'),
        this.$t('tProyectWorkTeam'),
        this.$t('tProyectCostEffectiveness'),
        this.$t('tProyectDocumentation'),
      ],
      rules:{
        val: validations,
        maxLength125: value => {
          return (!value || (value) && (value.trim().length <= 125)) || this.$t('lMaxLengthDefault')
        },

        maxLength300: value => {
          return (!value || (value) && (value.trim().length <= 300)) || this.$t('lMaxLengthDefault')
        },
      } ,

      proyectoDTO: {
        equiposTrabajo: [],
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
          tipoGestorDocumental:{
            id: null,
            descripcion : null
             },
          observaciones: null,
          cliente: {
            nombre: null,
          },
          idCiaRC: null,
          idCiaRT: null,
        },

      },

      //Variables de DATOS DEL PROYECTO
      dialogListaClientes: false,
      disableEstadoProyecto: true,
      dialogProyectoSelector: false,
      selectedProyecto: null,
      cliente: [],
      estadosProyecto: [],
      lugar: ['Oficina', 'Cliente'],
      tiposDesarrollo: [],
      tiposProyecto: [],
      tiposGestionDocumental: ['Drive','Otro' ],
      unidadesEjecucion: [],
      fechaFinDialog: false,
      fechaInicioDialog: false,
      fechaGarantiaDialog: false,

      //Variables de RESPONSABLES
      responsablesComerciales: [],
      responsablesTecnicos: [],
      validatorDialog: false,
      allValidators: [],
      validatorsSelected: [],
      validatorSearch: '',
      lastRTidCiaBeforeChange: null,

      //Variables de EQUIPO DE TRABAJO
      workTeamDialog: false,
      allWorkTeam: [],
      workTeamSelected: [],
      workTeam: [],
      workTeamSearch: '',

      //Variables de DOCUMENTACIÓN
      offers: [],
      allOffers: [],
      offerSelected: [],
      offerDialog: false,
      ordersDialog: false,
      orders: [],
      selectedIds: [],
      selectedEmpleados: [],
      dialogEmpleadoSelector: false,

      editedItem: {
        idProyecto: -1
      },
      defaultProject: {
        idProyecto: -1
      },

      //Headers de las tablas
      offersHeader: [
        {text: this.$t('lOffer'), value: 'url', sortable: true, align: 'left', width: '30%'},
        {
          text: this.$t('lAuthor'),
          value: 'idResponsableComercial.idCiaEmpleado',
          sortable: true,
          align: 'center',
          filterable: true,
          width: '15%'
        },
        {text: this.$t('lVersion'), value: 'nversion', align: 'center', sortable: false, width: '15%'},
        {text: this.$t('lRevision'), value: 'nvevision', align: 'center', sortable: false, width: '15%'},
        {text: this.$t('lState'), value: 'idEstadoOferta.nombre', align: 'center', sortable: false, width: '15%'},
        {text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, width: '10%'}
      ],
      headers: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '20%'},
        {text: this.$t('lName'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '30%'},
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'left', sortable: false, width: '25%'},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'left', sortable: false, width: '25%'},
      ],
      validatorsHeaders: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '12%'},
        {text: this.$t('lName'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '12%'},
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'left', sortable: false, width: '12%'},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'left', sortable: false, width: '12%'},
        // {text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: false, width: '12%'},
        // {text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, width: '10%'},
        // {text: this.$t('lDedicationPercentage'), value: 'porcentajeDedicacion', align: 'left', sortable: false, width: '15%'},
        {text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, width: '10%'}
      ],
      workTeamHeaders: [
        {text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '12%'},
        {text: this.$t('lName'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '12%'},
        {text: this.$t('lSurname'), value: 'primerApellido', align: 'left', sortable: false, width: '12%'},
        {text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'left', sortable: false, width: '12%'},
        // {text: this.$t('lStartDate'), value: 'fechaInicio', align: 'left', sortable: false, width: '12%'},
        // {text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, width: '10%'},
        // {text: this.$t('lDedicationPercentage'), value: 'dedicacion', align: 'left', sortable: false, width: '15%'},
        {text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, width: '10%'}
      ],
      OrdersHeaders: [
        {text: this.$t('lOrder'), value: 'pedido', sortable: true, align: 'left', width: '45%'},
        {text: this.$t('lAuthor'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '45%'},
        {text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, width: '10%'}
      ],
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, {text: this.$t('lAll'), value: -1}]
      },
    }
  },
  methods: {
    saveClienteSelector(cliente) {
      this.dialogListaClientes = false
      cliente != null ?
          this.proyectoDTO.proyecto.cliente = cliente :
          this.proyectoDTO.proyecto.cliente = null

    this.proyectoDTO.proyecto.idCliente = this.proyectoDTO.proyecto.cliente.idCliente
    },
    saveEmpleadoSelector(empleados) {
      debugger
      this.offerSelected = []
      this.selectedEmpleados = empleados
      this.offerSelected.idResponsableComercial = empleados
      // for(let emp of empleados) {
      // this.selectedIds.push(empleados.idCiaEmpleado)
      // }
      this.dialogEmpleadoSelector = false
    },

   saveProyectoSelector(ProyectoPadre){
      this.dialogProyectoSelector = false
     ProyectoPadre != null ?
          this.selectProyectoPadre = ProyectoPadre :
          this.selectProyectoPadre = null

     this.proyectoDTO.proyecto.idProyectoPadre = this.selectProyectoPadre[0].proyecto.idProyecto
    },

    getProjectInfo() {
      this.proyectoDTO = []
      proyectoService.retrieveProjectInfo(this.$route.params.id)
          .then((response) => {
            this.proyectoDTO = response.data
            this.workTeam = this.proyectoDTO.equiposTrabajo
            this.offers = this.proyectoDTO.numOfertas
            this.validatorsSelected = this.proyectoDTO.validadores
            this.lastRTidCiaBeforeChange = this.proyectoDTO.proyecto.idCiaRT

          })
          .catch((error) => {
            console.log(error)
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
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
      this.unidadesEjecucion = []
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
      let idRolResponsableComercial = 7
      empleadosService.getEmployeesByIdRol(idRolResponsableComercial)
          .then((response) => {
            this.responsablesComerciales = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })
    },

    getAllResponsablesTecnicos() {
      let idRolResponsableTecnico = 5
      empleadosService.getEmployeesByIdRol(idRolResponsableTecnico)
          .then((response) => {
            this.responsablesTecnicos = response.data
          })
          .catch((error) => {
            gestionarErrores(error, 'error',this.$t('tErrorAlert'),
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

    getOffers() {
      this.allOffers = []
      estadosOfertaService.getAllEstadosOferta(true)
          .then((response) => {
            this.allOffers = response.data
            // var currentDate = new Date().getTime()
            // if(this.proyectoDTO.fechaFin < currentDate) {
            this.allOffers.splice(1, 1)
            this.allOffers.splice(2, 3)
            // }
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
        }
      }
      this.lastRTidCiaBeforeChange = this.proyectoDTO.proyecto.idCiaRT
      if (this.proyectoDTO.equiposTrabajo===null){
        this.proyectoDTO.equiposTrabajo = []
      }
      this.proyectoDTO.equiposTrabajo.push(this.responsablesTecnicos.find(empleado =>
          empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT))
      this.workTeam.push(this.responsablesTecnicos.find(empleado =>
          empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT))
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
    saveWorkTeam() {
      for (let emp of this.workTeamSelected) {
        this.workTeam.push(emp)
        this.proyectoDTO.equiposTrabajo.push(emp)
      }

      this.workTeamDialog = false
      this.workTeamSearch = ''
      this.workTeamSelected = []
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

    saveOffer() {
      this.offerDialog = false;
    },
    editOffer(item) {
      this.offerDialog = true
      console.log(item)
      debugger
      this.offerSelected = Object.assign({}, item)
      this.offerSelected.idResponsableComercial
      console.log(this.offerSelected)
    },
    deleteOffer(item) {

    },

    save() {
      if(this.$route.params.id !== undefined){
        proyectoService.updateProject(this.proyectoDTO.proyecto.idProyecto,this.proyectoDTO)
            .then(() =>{
              gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lEditAlert'))
            }).catch((error) => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      }else {
        proyectoService.saveNewProject(this.proyectoDTO)
            .then(() =>{
              gestionarAvisos('success',this.$t('tOkAlert'),this.$t('lRegisterAlert'))
            }).catch((error) => {
          gestionarErrores(error, 'error',this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
        })
      }

    },
    cancel() {
      this.$router.push('/intranet/gestionProyectos/proyectos')
      this.clearValidations()
    },

    saveCreateProyect(){
      if (this.validate()) {
        this.save()
      //  this.cancel()
        this.$router.push('/intranet/gestionProyectos/proyectos')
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

    createProyectDefaultValue(){
      if(this.$route.params.id === undefined){
        this.disableEstadoProyecto = false
        this.proyectoDTO.proyecto.idEstadoProyecto = 3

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


  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    // computedDateFormattedInitial() {
    //   return this.formatDate(this.proyectoDTO.fechaInicio)
    // },
    // computedDateFormattedFinal() {
    //   return this.formatDate(this.proyectoDTO.fechaFin)
    // },
    // computedDateFormattedGarantee() {
    //   return this.formatDate(this.proyectoDTO.fechaCaducidad)
    // },
  },
  mounted() {
    if (this.$route.params.id !== undefined){
      this.getProjectInfo(this.$route.params.id)
    }
    else{
      this.createProyectDefaultValue()
    }
    this.getEU()
    this.getEstadosProyecto()
    this.getAllResponsablesComerciales()
    this.getAllResponsablesTecnicos()
    this.getProjectTypes()
    this.getAllTiposDesarrollo()
    this.getAllValidators()
    this.getAllWorkTeam()
    this.getOffers()
    this.dateNow()
  }
}
</script>

