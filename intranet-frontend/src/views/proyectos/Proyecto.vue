<template>
  <div>
    <div class="mt-5 ml-5">
      <h1>{{ this.pageTitle }} - {{editedItem.idProyecto}}</h1>
    </div>
    <v-card  class="ma-5" elevation="4" tile>
    <v-expansion-panels
        v-model="panel"
        multiple
    >
      <v-expansion-panel>
        <v-expansion-panel-header
            class="primary--text"
            style="font-size: x-large"
        >
          {{$t('tProyectData' )}}
        </v-expansion-panel-header>
        <v-expansion-panel-content>
          <v-container>
            <v-row>
              <v-col
                  cols="12"
                  md="2"
              >
                <v-text-field
                    v-model="element.idProyecto"
                    :rules="[rules.required, rules.noNegativeValue]"
                    :label="$t('lCode')"
                    type="number"
                    append-icon="mdi-numeric"
                    :disabled="!idProyectoEditable"
                    min="0"
                ></v-text-field>
              </v-col>

              <v-col
                  cols="12"
                  md="4"
              >
                <v-text-field
                    v-model="element.nombre"
                    :rules="[rules.required,rules.notEmptyText]"
                    :label="$t('lName')"
                    :placeholder="$t('lRequiredPlaceholder')"
                    append-icon="mdi-account-outline"
                ></v-text-field>
              </v-col>

              <v-col cols="12"
                     md="3">
                <v-select
                    v-model="element.cliente"
                    :items="clientes"
                    :item-text="item => item.idCliente+'- '+item.nombre "
                    item-value="idCliente"
                    :label="$t('lClient')"
                    :placeholder="$t('lRequiredPlaceholder')"
                    :rules="[rules.required]"
                >
                </v-select>
              </v-col>

              <v-col cols="12"
                     md="3">
                <v-select
                    v-model="element.estado"
                    :items="estados"
                    :item-text="item => item.nombre"
                    item-value="idEstadosProyecto"
                    append-icon="mdi-history"
                    :label="$t('lState')"
                    :placeholder="$t('lRequiredPlaceholder')"
                    :rules="[rules.required]"
                >
                </v-select>
              </v-col>

            </v-row>
            <v-row>
              <v-col cols="auto">
                <v-select
                    v-model="element.lugar"
                    :items="lugar"
                    append-icon="mdi-map"
                    :label="$t('lPlace')"
                    :placeholder="$t('lRequiredPlaceholder')"
                    :rules="[rules.required]"
                >
                </v-select>
              </v-col>
              <v-col>
                <v-select
                    v-model="element.tipoProyecto"
                    :items="proyectType"
                    :item-text="item => item.nombre"
                    item-value="proyectType"
                    :label="$t('lProyectType')"
                    :placeholder="$t('lRequiredPlaceholder')"
                    :rules="[rules.required]"
                >
                </v-select>
              </v-col>

              <v-col>
                <v-select
                    v-model="element.idTipoDesarrollo"
                    :items="developmentType"
                    :item-text="item=> item.nombre"
                    :item-value="idTipoDesarrollo"
                    :label="$t('DevelopmentType')"
                    :placeholder="$t('lRequiredPlaceholder')"
                    :rules="[rules.required]"
                >
                </v-select>
              </v-col>

              <v-col>
                <v-select
                    v-model="element.unidadEjecucion"
                    :items="unidadesEjecucion"
                    :item-text="item => item.nombre"
                    item-value="idUnidadEjecucion"
                    :label="$t('lEU')"
                    :placeholder="$t('lRequiredPlaceholder')"
                    :rules="[rules.required]"
                >
                </v-select>
              </v-col>
            </v-row>
            <v-row>
              <v-col
                  cols="12"
                  md="3"
              >
                <v-text-field
                    v-model="element.proyectoPadre"
                    :rules="[rules.required,rules.notEmptyText]"
                    :label="$t('lDadProyect')"
                    :placeholder="$t('lRequiredPlaceholder')"
                    append-icon="mdi-account-outline"
                ></v-text-field>
              </v-col>
              <v-col
                  cols="12"
                  md="3"
              >
                <v-menu
                    v-model="fechaInicioDialog"
                    :close-on-content-click="false"
                    transition="scale-transition"
                    offset-y
                    max-width="290px"
                    min-width="auto"
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field
                        v-model="computedDateFormatted"
                        :label="$t('lInitialDate')"
                        persistent-hint
                        prepend-icon="mdi-calendar"
                        readonly
                        v-bind="attrs"
                        v-on="on"
                    ></v-text-field>
                  </template>
                  <v-date-picker
                      v-model="element.fechaInicio"
                      no-title
                      @input="fechaInicioDialog = false"
                  ></v-date-picker>
                </v-menu>
              </v-col>

              <v-col cols="12" md="3">
                <v-menu
                    v-model="fechaFinDialog"
                    :close-on-content-click="false"
                    transition="scale-transition"
                    offset-y
                    max-width="290px"
                    min-width="auto"
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field
                        v-model="computedDateFormatted"
                        :label="$t('lFinalDate')"
                        persistent-hint
                        prepend-icon="mdi-calendar"
                        readonly
                        v-bind="attrs"
                        v-on="on"
                    ></v-text-field>
                  </template>
                  <v-date-picker
                      v-model="element.fechaFin"
                      no-title
                      @input="fechaFinDialog = false"
                  ></v-date-picker>
                </v-menu>
              </v-col>
              <v-col cols="12" md="3">
                <v-menu
                    v-model="fechaGarantiaDialog"
                    :close-on-content-click="false"
                    transition="scale-transition"
                    offset-y
                    max-width="290px"
                    min-width="auto"
                >
                  <template v-slot:activator="{ on, attrs }">
                    <v-text-field
                        v-model="computedDateFormatted"
                        :label="$t('lGaranteeDate')"
                        persistent-hint
                        prepend-icon="mdi-calendar"
                        readonly
                        v-bind="attrs"
                        v-on="on"
                    ></v-text-field>
                  </template>
                  <v-date-picker
                      v-model="element.fechaCaducidad"
                      no-title
                      @input="fechaGarantiaDialog = false"
                  ></v-date-picker>
                </v-menu>
              </v-col>
            </v-row>
            <v-row>
              <v-col cols="12" md="5">
                <v-select
                    v-model="element.documentation"
                    :items="documentation"
                    :item-text="item=>item.descripcion"
                    item-value="descripción"
                    :label="$t('Documentation')"
                    :placeholder="$t('lRequiredPlaceholder')"
                    :rules="[rules.required]"
                >
                </v-select>
              </v-col>
            </v-row>
            <v-row>
              <v-col>
                <v-textarea
                    v-model="element.observaciones"
                    :label="$t('lDescription')"
                    :counter="600"
                    rows="1"
                ></v-textarea>
              </v-col>
            </v-row>
          </v-container>
        </v-expansion-panel-content>
      </v-expansion-panel>

      <v-expansion-panel>
        <v-expansion-panel-header
            class="primary--text"
            style="font-size: x-large"
        >
          {{$t('tResponsible')}}
        </v-expansion-panel-header>
        <v-expansion-panel-content>
          <v-container>
            <v-row>
              <v-col
                cols="12"
                md="6"
              >
                <v-select
                    v-model="element.responsableComercial"
                    :items="responsableComercial"
                    :item-text="item => item.idCiaEmpleado+' - '+item.nombre+' '+item.primerApellido+' '+item.segundoApellido"
                    item-value="idProyecto"
                    :label="$t('ComercialResponsable')"
                    :placeholder="$t('lRequiredPlaceholder')"
                    :rules="[rules.required]"
                >
                </v-select>
              </v-col>
              <v-col
                  cols="12"
                  md="6"
              >
                <v-select
                    v-model="element.responsableTecnico"
                    :items="responsableTecnico"
                    :item-text="item => item.idCiaEmpleado+' - '+item.nombre+' '+item.primerApellido+' '+item.segundoApellido"
                    item-value="idProyecto"
                    :label="$t('TechnicalResponsable')"
                    :placeholder="$t('lRequiredPlaceholder')"
                    :rules="[rules.required]"
                >
                </v-select>
              </v-col>
            </v-row>
            <v-divider class="my-3"></v-divider>
            <v-row>
            <h3>{{ $t('tValidators') }}</h3>
              <v-spacer></v-spacer>
              <v-spacer></v-spacer>
              <v-btn
                  right
                  color="primary"
                  @click="validatorDialog=true;"
              >{{ $t('bAddValidators') }}</v-btn>
            </v-row>
            <v-row>
              <v-col cols="12" md="12">
              <v-data-table
                  :headers="ValidatorsHeaders"
                  :items="validators"
                  :footer-props="footerProps"
                  sort-by="idCiaEmpleado"
                  sort-desc
              >
                <template v-slot:[`item.actions`]="{ item }">
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-icon color="error" v-bind="attrs" v-on="on" @click="deleteItem(item)"
                      >mdi-delete</v-icon>
                    </template>
                    <span>{{ $t('ttDeactivate') }}</span>
                  </v-tooltip>
                </template>

                <template v-slot:top>
                  <v-dialog v-model="validatorDialog" persistent max-width="1130px">
                    <v-form ref="form">
                      <v-card tile>
                        <v-card-title>
                          <span class="headline ml-2 mt-2">{{ $t('tValidators') }}</span></v-card-title>
                        <v-card-text>
                          <v-container>
                            <v-col cols="12" md="5">
                              <v-text-field
                                  v-model="Validatorsearch"
                                  class="mr-4"
                                  append-icon="mdi-magnify"
                                  :label="$t('lFilterCiaCode')"
                                  single-line
                                  hide-details
                              ></v-text-field>
                            </v-col>
                            <v-data-table
                                v-model="validatorsSelected"
                                :headers="headers"
                                :items="allValidators"
                                :search="Validatorsearch"
                                :footer-props="footerProps"
                                item-key="idCiaEmpleado"
                                show-select
                                class="elevation-1"
                            >
                            </v-data-table>
                          </v-container>
                        </v-card-text>
                        <v-card-actions>
                          <v-btn color="secondary"
                                 @click="validatorDialog = false;
                         $refs.form.reset();">{{ $t('bCancel')}}</v-btn>
                          <v-spacer></v-spacer>
                          <v-spacer></v-spacer>
                          <v-btn color="primary" @click="getValidators(validatorsSelected)">{{ $t('bSave') }}</v-btn>
                        </v-card-actions>
                      </v-card>
                    </v-form>
                  </v-dialog>
                </template>
              </v-data-table>
              </v-col>
            </v-row>
            <v-row>
              <v-btn color="secondary">
                {{ $t('bCancel')}}
              </v-btn>
              <v-spacer></v-spacer>
              <v-spacer></v-spacer>
              <v-btn color="primary" >
                {{ $t('bSave') }}
              </v-btn>
            </v-row>
          </v-container>
        </v-expansion-panel-content>
      </v-expansion-panel>

      <v-expansion-panel>
        <v-expansion-panel-header
            class="primary--text"
            style="font-size: x-large"
        >
          {{$t('tProyectWorkTeam' )}}
        </v-expansion-panel-header>
        <v-expansion-panel-content>
          <v-container>
              <v-row>
                <h3>{{ $t('tProyectWorkTeam') }}</h3>
                <v-spacer></v-spacer>
                <v-spacer></v-spacer>
                <v-btn
                    right
                    color="primary"
                    @click="workTeamDialog=true;"
                >{{ $t('bAddWorkTeam') }}</v-btn>
              </v-row>
              <v-row>
                <v-col cols="12" md="12">
                  <v-data-table
                      :headers="ValidatorsHeaders"
                      :items="workTeam"
                      :footer-props="footerProps"
                      sort-by="idCiaEmpleado"
                      sort-desc
                  >
                    <template v-slot:[`item.actions`]="{ item }">
                      <v-tooltip top>
                        <template v-slot:activator="{ on, attrs }">
                          <v-icon color="error" v-bind="attrs" v-on="on" @click="deleteItem(item)"
                          >mdi-delete</v-icon>
                        </template>
                        <span>{{ $t('ttDeactivate') }}</span>
                      </v-tooltip>
                    </template>

                    <template v-slot:top>
                      <v-dialog v-model="workTeamDialog" persistent max-width="1130px">
                        <v-form ref="form">
                          <v-card tile>
                            <v-card-title>
                              <span class="headline ml-2 mt-2">{{ $t('tProyectWorkTeam') }}</span></v-card-title>
                            <v-card-text>
                              <v-container>
                                <v-col cols="12" md="5">
                                  <v-text-field
                                      v-model="WorkTeamSearch"
                                      class="mr-4"
                                      append-icon="mdi-magnify"
                                      :label="$t('lFilterCiaCode')"
                                      single-line
                                      hide-details
                                  ></v-text-field>
                                </v-col>
                                <v-data-table
                                    v-model="WorkTeamSelected"
                                    :headers="headers"
                                    :items="allWorkTeam"
                                    :search="WorkTeamSearch"
                                    :footer-props="footerProps"
                                    item-key="idCiaEmpleado"
                                    show-select
                                    class="elevation-1"
                                >
                                </v-data-table>
                              </v-container>
                            </v-card-text>
                            <v-card-actions>
                              <v-btn color="secondary"
                                     @click="workTeamDialog = false;
                                      $refs.form.reset();">{{ $t('bCancel')}}</v-btn>
                              <v-spacer></v-spacer>
                              <v-spacer></v-spacer>
                              <v-btn color="primary" @click="getWorkTeam(workTeamSelected)">{{ $t('bSave') }}</v-btn>
                            </v-card-actions>
                          </v-card>
                        </v-form>
                      </v-dialog>
                    </template>
                  </v-data-table>
                </v-col>
              </v-row>
              <v-row>
                <v-btn color="secondary">
                  {{ $t('bCancel')}}
                </v-btn>
                <v-spacer></v-spacer>
                <v-spacer></v-spacer>
                <v-btn color="primary" >
                  {{ $t('bSave') }}
                </v-btn>
              </v-row>
          </v-container>
        </v-expansion-panel-content>
      </v-expansion-panel>

      <v-expansion-panel>
      <v-expansion-panel-header
          class="primary--text"
          style="font-size: x-large"
      >
        {{$t('tProyectDocumentation' )}}
      </v-expansion-panel-header>
      <v-expansion-panel-content>
        <v-container>
          <v-row>
            <h3>{{ $t('tOffers') }}</h3>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
            <v-btn
                right
                color="primary"
                @click="OffersDialog=true"
            >{{ $t('bAddOffert') }}</v-btn>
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
                      <v-icon color="primary" v-bind="attrs" v-on="on" @click="deleteItem(item)"
                      >mdi-modify</v-icon>
                    </template>
                    <span>{{ $t('ttDeactivate') }}</span>
                  </v-tooltip>
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-icon color="error" v-bind="attrs" v-on="on" @click="deleteItem(item)"
                      >mdi-delete</v-icon>
                    </template>
                    <span>{{ $t('ttDeactivate') }}</span>
                  </v-tooltip>
                </template>

                <template v-slot:top>
                  <v-dialog v-model="OffersDialog" persistent max-width="1130px">
                    <v-form ref="form">
                      <v-card tile>
                        <v-card-title>
                          <span class="headline ml-2 mt-2">{{ $t('tOffers') }}</span></v-card-title>
                        <v-card-text>
                          <v-container>

                          </v-container>
                        </v-card-text>
                        <v-card-actions>
                          <v-btn color="secondary"
                                 @click="OffersDialog = false">{{ $t('bCancel')}}</v-btn>
                          <v-spacer></v-spacer>
                          <v-spacer></v-spacer>
                          <v-btn color="primary" >{{ $t('bSave') }}</v-btn>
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
            <h3>{{ $t('tValidators') }}</h3>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
            <v-btn
                right
                color="primary"
                @click="validatorDialog=true;"
            >{{ $t('bAddValidators') }}</v-btn>
          </v-row>
          <v-row>
            <v-col cols="12" md="12">
              <v-data-table
                  :headers="ValidatorsHeaders"
                  :items="validators"
                  :footer-props="footerProps"
                  sort-by="idCiaEmpleado"
                  sort-desc
              >
                <template v-slot:[`item.actions`]="{ item }">
                  <v-tooltip top>
                    <template v-slot:activator="{ on, attrs }">
                      <v-icon color="error" v-bind="attrs" v-on="on" @click="deleteItem(item)"
                      >mdi-delete</v-icon>
                    </template>
                    <span>{{ $t('ttDeactivate') }}</span>
                  </v-tooltip>
                </template>

                <template v-slot:top>
                  <v-dialog v-model="validatorDialog" persistent max-width="1130px">
                    <v-form ref="form">
                      <v-card tile>
                        <v-card-title>
                          <span class="headline ml-2 mt-2">{{ $t('tValidators') }}</span></v-card-title>
                        <v-card-text>
                          <v-container>
                            <v-col cols="12" md="5">
                              <v-text-field
                                  v-model="Validatorsearch"
                                  class="mr-4"
                                  append-icon="mdi-magnify"
                                  :label="$t('lFilterCiaCode')"
                                  single-line
                                  hide-details
                              ></v-text-field>
                            </v-col>
                            <v-data-table
                                v-model="validatorsSelected"
                                :headers="headers"
                                :items="allValidators"
                                :search="Validatorsearch"
                                :footer-props="footerProps"
                                item-key="idCiaEmpleado"
                                show-select
                                class="elevation-1"
                            >
                            </v-data-table>
                          </v-container>
                        </v-card-text>
                        <v-card-actions>
                          <v-btn color="secondary"
                                 @click="validatorDialog = false;
                         $refs.form.reset();">{{ $t('bCancel')}}</v-btn>
                          <v-spacer></v-spacer>
                          <v-spacer></v-spacer>
                          <v-btn color="primary" @click="getValidators(validatorsSelected)">{{ $t('bSave') }}</v-btn>
                        </v-card-actions>
                      </v-card>
                    </v-form>
                  </v-dialog>
                </template>
              </v-data-table>
            </v-col>
          </v-row>
          <v-row>
            <v-btn color="secondary">
              {{ $t('bCancel')}}
            </v-btn>
            <v-spacer></v-spacer>
            <v-spacer></v-spacer>
            <v-btn color="primary" >
              {{ $t('bSave') }}
            </v-btn>
          </v-row>
        </v-container>
      </v-expansion-panel-content>
      </v-expansion-panel>

    </v-expansion-panels>
    </v-card>
  </div>
</template>

<script>
import {ProyectoService} from '@/services/proyectos/proyecto.service'
import validations from '@/mixins/validations'
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service";
import {estadosProyectoService} from "@/services/mantenimiento/estadosProyecto.service";
import {empleadosService} from "@/services/mantenimiento/empleados.service";
import {clientesService} from "@/services/mantenimiento/clientes.service";
import {tiposProyectosService} from "@/services/mantenimiento/tipoProyectos.service";
import {tipoDesarrolloService} from "@/services/mantenimiento/tiposDesarrollo.service";
import {rolesService} from "@/services/mantenimiento/roles.service";

const originView = 'Proyecto'
export default {
  name: 'Proyecto',
  data () {
    return {
      panel: [0, 1],
      rules: validations,
      idProyectoEditable: false,
      nameEditable:false,
      element: [],
      lugar:['Oficina','Cliente'],
      estados:[],
      proyectType:[],
      developmentType:[],
      clientes:[],
      unidadesEjecucion:[],
      responsableComercial:[],
      responsableTecnico:[],
      fechaInicioDialog:false,
      WorkteamDialog:false,
      offers:[],
      offersHeader: [
        { text: this.$t('lOffer'), value: 'url', sortable: true, align: 'left', width: '5%' },
        { text: this.$t('lAuthor'), value: 'n', sortable: true, align: 'left', filterable: true, width: '15%' },
        { text: this.$t('lVersion'), value: 'nVersion', align: 'left', sortable: false, width: '10%' },
        { text: this.$t('lRevision'), value: 'nRevision', align: 'left', sortable: false, width: '10%' },
        { text: this.$t('lState'), value: 'id', align: 'left', sortable: false, width: '10%' },
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, width: '10%' }
      ],
      headers:[
        { text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '20%' },
        { text: this.$t('lName'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '30%' },
        { text: this.$t('lSurname'), value: 'primerApellido', align: 'left', sortable: false, width: '25%' },
        { text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'left', sortable: false, width: '25%' },
      ],
      ValidatorsHeaders:[
        { text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '20%' },
        { text: this.$t('lName'), value: 'nombre', sortable: true, align: 'left', filterable: true, width: '30%' },
        { text: this.$t('lSurname'), value: 'primerApellido', align: 'left', sortable: false, width: '25%' },
        { text: this.$t('lSecondSurname'), value: 'segundoApellido', align: 'left', sortable: false, width: '25%' },
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, width: '10%' }
      ],
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      validatorDialog:false,
      validators:[],
      validatorsSelected:[],
      allValidators:[],
      Validatorsearch:'',
      workTeamDialog:false,
      workTeam:[],
      workTeamSelected:[],
      allWorkTeam:[],
      WorkTeamSearch:'',
      offerDialog:false,
      editedItem: {
        idProyecto:-1
      },
      defaultProject: {
        idProyecto:-1
      }
    }
  },
  methods: {
    getProjectInfo () {
      this.element = []
      ProyectoService.retrieveProjectInfo(this.$route.params.id)
          .then((response) => {
            this.element = response.data
            console.log(this.element)
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    getEstadosProyecto () {
      let filteredActive=true;
      estadosProyectoService.retrieveEstadosProyecto( filteredActive )
          .then((response) => {
            this.estados = response.data
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    getEU() {
      this.unidadesEjecucion = []
      let filteredActive=true;
      unidadesEjecucionService.getEU(filteredActive)
          .then((response) => {
            console.log('Respuesta de getEU')
            console.log(response)
            this.unidadesEjecucion = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    getResponsableComercial(){
      let idRolResponsableComercial = 7
      empleadosService.getEmployeesByIdRol(idRolResponsableComercial)
          .then((response) => {
            this.responsableComercial = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },

    getResponsableTecnico(){
      let idRolResponsableTecnico = 5
      empleadosService.getEmployeesByIdRol(idRolResponsableTecnico)
          .then((response) => {
            this.responsableTecnico = response.data
          })
          .catch((error) => {
            console.log(error)
          })
    },
    retrieveClientes () {
      this.clientes = []
      clientesService.getAllClientes()
          .then((response) => {
            this.clientes = response.data
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    getProjectTypes () {
      this.proyectType = []
      let filterActive=true;
      tiposProyectosService.retrieveTiposProyectos(filterActive)
          .then((response) => {
            this.proyectType = response.data
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    getAllTiposDesarrollo () {
      let filterActive=true
      tipoDesarrolloService.getAllTiposDesarrollo(filterActive)
          .then((response) => {
            this.developmentType = response.data
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })
    },
    getAllValidators(){
      this.allValidators = []
      rolesService.retrieveRolesExcept(8)
          .then((response) => {
            this.allValidators =response.data
          })
          .catch((error) => {
            this.showErrorMessage()
          })
    },
    getValidators(validatorsSelected){
      this.validatorDialog=false
      this.validators=validatorsSelected
      console.log(this.validators)
    },
    getAllWorkTeam(){
      this.allValidators = []
      rolesService.retrieveRolesExcept(8)
          .then((response) => {
            this.allWorkTeam =response.data
          })
          .catch((error) => {
            this.showErrorMessage()
          })
    },
    getWorkTeam(workTeamSelected){
      this.workTeamDialog=false
      this.workTeam=workTeamSelected
    },
    formatDate (date) {
      if (!date) return null

      const [year, month, day] = date.split('-')
      return `${month}/${day}/${year}`
    },
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title
    },
    computedDateFormattedInitial () {
      return this.formatDate(this.element.fechaInicio)
    },
    computedDateFormattedFinal () {
      return this.formatDate(this.element.fechaFin)
    },
    computedDateFormattedGarantee () {
      return this.formatDate(this.element.fechaCaducidad)
    },
  },
  mounted () {
    this.getProjectInfo(this.$route.params.id)
    this.getEU()
    this.getEstadosProyecto()
    this.getResponsableComercial()
    this.getResponsableTecnico()
    this.retrieveClientes()
    this.getProjectTypes()
    this.getAllTiposDesarrollo()
    this.getAllValidators()
    this.getAllWorkTeam()
  }
}
</script>

