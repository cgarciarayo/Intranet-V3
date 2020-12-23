
<template>
  <div>
    <div class="mt-5 pl-5" v-if=this.pageTitle>
      <h1>{{this.pageTitle}}</h1>
    </div>
    <div class="ma-5" >
      <v-card tile elevation="4">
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
          <v-checkbox
              v-model="filterActive"
              hide-details
              :label="$t('lSeeActive')"
              @change="toggleFilterCheckbox"
          ></v-checkbox>
          <v-spacer></v-spacer>
          <v-spacer></v-spacer>
          <v-tooltip top>
            <template v-slot:activator="{ attrs }">
              <v-btn
                  right
                  hide-details
                  color="primary"
                  v-bind="attrs"
                  @click="editedIndex = -1; clearValidations(); dialogAdd = true; "
              >{{ $t('bAdd') }}
              </v-btn>
            </template>
          </v-tooltip>
        </v-card-title>

        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table
            :headers="headers"
            :items="elements"
            :search="search"
            :loading="this.elements.length === 0?true:false"
            :loading-text="$t('lLoading')"
            sort-by="nombre"
            :footer-props="footerProps"
        >
          <!-- Carga de dialog para alta y edición, con texto para el nombre, descripcion, tipo notificacion, periodicidad, fecha inicio
            consulta, columnas mail y plantilla-->
          <!-- Dialog para alarmas periodicas-->
          <template v-slot:top>
            <v-dialog v-model="dialogAdd" persistent max-width="1500px">
              <v-tabs
                v-model="tab"
                grow
                background-color="primary">
                <v-tab>
                  {{ $t('lPeriodicAlarm')}}
                </v-tab>
                <v-tab>
                  {{ $t('lEventAlarm') }}
                </v-tab>
              </v-tabs>
              <v-tabs-items
                v-model="tab">
                <!-- Tabulacion de alarma Periodica -->
                <v-tab-item>
              <v-form ref="formPeriodic">
                <v-card tile>
                  <v-card-title>
                    <span class="headline">{{ $t('tNewPeriodicAlarm') }}</span></v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row justify="space-between">
                        <!-- Cuadro de texto de nombre-->
                        <!-- En caso de que sea periodica-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-text-field
                              v-model.trim="editedAlarm.nombre"
                              :rules="[rules.required,rules.notEmptyText]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lName')"
                          ></v-text-field>
                        </v-col>
                        <!-- Cuadro de texto de descripcion-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-text-field
                              v-model.trim="editedAlarm.descripcion"
                              :rules="[rules.required,rules.notEmptyText]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lDescription')"
                          ></v-text-field>
                        </v-col>
                        <!-- Cuadro de texto de tipo de notificacion-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-select
                              v-model="editedAlarm.tipoNotificacion"
                              :rules="[rules.required]"
                              :items="tiposNotificacion"
                              item-text="tipo"
                              item-value="valor"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lNotificationType')"
                          ></v-select>
                        </v-col>
                      </v-row>
                      <v-row
                          justify="space-between"
                      >
                        <!-- Campo de peiodicidad-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-text-field
                              v-model.trim="editedAlarm.periodicidad"
                              :rules="[rules.required,rules.numeric]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lPeriodicity')"
                          ></v-text-field>
                        </v-col>
                        <!-- Campo de fecha de inicio-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-dialog
                              ref="dialogFecha"
                              v-model="modalDate"
                              :return-value.sync="editedAlarm.fechaInicio"
                              persistent
                              width="290px"
                          >
                          <template v-slot:activator="{ on, attrs }">
                            <v-text-field
                                v-model="editedAlarm.fechaInicio"
                                :rules="[rules.required, rules.notBeforeCurrentDate]"
                                :label="$t('lInitialDate')"
                                prepend-icon="event"
                                readonly
                                v-bind="attrs"
                                v-on="on"
                            ></v-text-field>
                          </template>
                            <v-date-picker v-model="editedAlarm.fechaInicio" scrollable show-current>
                              <v-spacer></v-spacer>
                              <v-btn text color="primary" @click="modalDate = false">{{ $t('bCancel') }}</v-btn>
                              <v-btn text color="primary" @click="$refs.dialogFecha.save(editedAlarm.fechaInicio)">{{ $t('bSave') }}</v-btn>
                            </v-date-picker>
                          </v-dialog>
                        </v-col>
                        <!-- Campo de tiempo de inicio-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                        <v-dialog
                            ref="dialogTiempo"
                            v-model="modalTime"
                            :return-value.sync="editedAlarm.tiempoInicio"
                            persistent
                            width="290px"
                        >
                          <template v-slot:activator="{ on, attrs }">
                            <v-text-field
                                v-model="editedAlarm.tiempoInicio"
                                :rules="[rules.required, rules.notBeforeCurrentTime(editedAlarm.tiempoInicio, editedAlarm.fechaInicio)]"
                                prepend-icon="access_time"
                                :label="$t('lInitialHour')"
                                readonly
                                v-bind="attrs"
                                v-on="on"
                            ></v-text-field>
                          </template>
                          <v-time-picker
                              v-if="modalTime"
                              v-model="editedAlarm.tiempoInicio"
                              full-width
                          >
                            <v-spacer></v-spacer>
                            <v-btn text color="primary" @click="modalTime = false">{{ $t('bCancel') }}</v-btn>
                            <v-btn text color="primary" @click="$refs.dialogTiempo.save(editedAlarm.tiempoInicio)">{{ $t('bSave') }}</v-btn>
                          </v-time-picker>
                        </v-dialog>
                        </v-col>
                      </v-row>
                      <v-row
                          justify="space-between"
                      >
                        <!-- Campo de consulta SQL (Posiblemente se acabe cambiando)-->
                        <v-col
                            cols="12"
                            md="8"
                        >
                          <v-textarea
                              :label="$t('lQuery')"
                              v-model="editedAlarm.consulta"
                              :rules="[rules.required,rules.notEmptyText]"
                          ></v-textarea>
                        </v-col>
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-text-field
                              :label="$t('lEmailColumns')"
                              v-model="editedAlarm.columnasEmail"
                              :rules="[rules.required,rules.numeric]"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col
                            cols="12"
                            md="12"
                        >
                          <v-text-field
                              :label="$t('lSubject')"
                              :placeholder="$t('lSubjectPlaceholder')"
                              v-model="editedAlarm.asunto"
                              :rules="[rules.required,rules.notEmptyText]"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col
                            cols="12"
                            md="12"
                        >
                          <VueTrix
                              :label="$t('lTemplate')"
                              v-model="editedAlarm.plantilla"
                              :placeholder="$t('lTemplatePlaceholder')"
                          ></VueTrix>
                        </v-col>
                      </v-row>
                    </v-container>
                  </v-card-text>
                  <v-card-actions>
                    <v-spacer></v-spacer>
                    <v-btn color="secondary" @click="
                      editedAlarm = Object.assign({}, defaultAlarm)
                      dialogAdd = false"
                    >
                      {{ $t('bCancel') }}
                    </v-btn>
                    <v-btn color="primary" @click=" editedAlarm.tipoAlarma = false; saveItemConfirm; dialogAdd = false;">{{ $t('bSave') }}</v-btn>
                  </v-card-actions>
                </v-card>
              </v-form>
                </v-tab-item>
                <!-- Tabulacion de alarma de evento -->
                <v-tab-item>
                  <v-form ref="formEvent">
                    <v-card tile>
                      <v-card-title>
                        <span class="headline">{{ $t('tNewEventAlarm') }}</span></v-card-title>
                      <v-card-text>
                        <v-container>
                          <v-row justify="space-between">
                            <!-- Cuadro de texto de nombre-->
                            <v-col
                                cols="12"
                                md="4"
                            >
                              <v-select
                                  v-model="editedAlarm.nombre"
                                  :rules="[rules.required]"
                                  :items="nombresEventos"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  :label="$t('lName')"
                                  @change="changeDescriptionEvent"
                              ></v-select>
                            </v-col>
                            <!-- Cuadro de texto de descripcion-->
                            <v-col
                                cols="12"
                                md="8"
                            >
                              <v-text-field
                                  v-model="editedAlarm.descripcion"
                                  :rules="[rules.required,rules.notEmptyText]"
                                  :label="$t('lDescription')"
                                  readonly
                              ></v-text-field>
                            </v-col>
                          </v-row>
                          <v-row>
                            <v-col
                                cols="12"
                                md="12"
                            >
                              <v-text-field
                                  :label="$t('lSubject')"
                                  :placeholder="$t('lSubjectPlaceholder')"
                                  v-model="editedAlarm.asunto"
                                  :rules="[rules.required,rules.notEmptyText]"
                              ></v-text-field>
                            </v-col>
                          </v-row>
                          <v-row>
                            <v-col
                                cols="12"
                                md="12"
                            >
                              <VueTrix
                                  :label="$t('lTemplate')"
                                  v-model="editedAlarm.plantilla"
                                  :placeholder="$t('lTemplatePlaceholder')"
                              ></VueTrix>
                            </v-col>
                          </v-row>
                        </v-container>
                      </v-card-text>
                      <v-card-actions>
                        <v-spacer></v-spacer>
                        <v-btn color="secondary" @click="
                          clearValidations()
                          editedAlarm = Object.assign({}, defaultAlarm)
                           dialogAdd = false"
                        >
                          {{ $t('bCancel') }}
                        </v-btn>
                        <v-btn color="primary" @click="editedAlarm.tipoAlarma = false; saveItemConfirm(); dialogAdd = false;">{{ $t('bSave') }}</v-btn>
                      </v-card-actions>
                    </v-card>
                  </v-form>
                </v-tab-item>
              </v-tabs-items>
            </v-dialog>
          <!-- Mismos formularios porque el sistema de tabulacion de Vue es una autentica ******-->
          <!-- Dialogo de edicion de eventos -->
            <v-dialog v-model="dialogEventEdit" persistent max-width="1500px">
              <v-form ref="formEventEdit">
                <v-card tile>
                  <v-card-title>
                    <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row justify="space-between">
                        <!-- Cuadro de texto de nombre -->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-select
                              v-model="editedAlarm.nombre"
                              :rules="[rules.required]"
                              :items="nombresEventos"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lName')"
                              @change="changeDescriptionEvent"
                          ></v-select>
                        </v-col>
                        <!-- Cuadro de texto de descripcion-->
                        <v-col
                            cols="12"
                            md="8"
                        >
                          <v-text-field
                              v-model="editedAlarm.descripcion"
                              :rules="[rules.required,rules.notEmptyText]"
                              :label="$t('lDescription')"
                              readonly
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col
                            cols="12"
                            md="12"
                        >
                          <v-text-field
                              :label="$t('lSubject')"
                              :placeholder="$t('lSubjectPlaceholder')"
                              v-model="editedAlarm.asunto"
                              :rules="[rules.required,rules.notEmptyText]"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col
                            cols="12"
                            md="12"
                        >
                          <VueTrix
                              :label="$t('lTemplate')"
                              v-model="editedAlarm.plantilla"
                              :placeholder="$t('lTemplatePlaceholder')"
                          ></VueTrix>
                        </v-col>
                      </v-row>
                    </v-container>
                  </v-card-text>
                  <v-card-actions>
                    <v-spacer></v-spacer>
                    <v-btn color="secondary" @click="
                    clearValidations();
                      editedAlarm = Object.assign({}, defaultAlarm)
                      dialogEventEdit = false"
                    >
                      {{ $t('bCancel') }}
                    </v-btn>
                    <v-btn color="primary" @click="saveItemConfirm(); dialogEventEdit = false;">{{ $t('bSave') }}</v-btn>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>
          <!-- Dialogo de edicion de alarmas periodicas-->
            <v-dialog v-model="dialogPeriodicEdit" persistent max-width="1500px">
              <v-form ref="formPeriodicEdit">
                <v-card tile>
                  <v-card-title>
                    <span class="headline">{{ itemDialogTitle }}</span></v-card-title>
                  <v-card-text>
                    <v-container>
                      <v-row justify="space-between">
                        <!-- Cuadro de texto de nombre-->
                        <!-- En caso de que sea periodica-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-text-field
                              v-model.trim="editedAlarm.nombre"
                              :rules="[rules.required,rules.notEmptyText]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lName')"
                          ></v-text-field>
                        </v-col>
                        <!-- Cuadro de texto de descripcion-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-text-field
                              v-model.trim="editedAlarm.descripcion"
                              :rules="[rules.required,rules.notEmptyText]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lDescription')"
                          ></v-text-field>
                        </v-col>
                        <!-- Cuadro de texto de tipo de notificacion-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-select
                              v-model="editedAlarm.tipoNotificacion"
                              :rules="[rules.required]"
                              :items="tiposNotificacion"
                              item-text="tipo"
                              item-value="valor"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lNotificationType')"
                          ></v-select>
                        </v-col>
                      </v-row>
                      <v-row
                          justify="space-between"
                      >
                        <!-- Campo de peiodicidad-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-text-field
                              v-model.trim="editedAlarm.periodicidad"
                              :rules="[rules.required,rules.numeric]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lPeriodicity')"
                          ></v-text-field>
                        </v-col>
                        <!-- Campo de fecha de inicio-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-dialog
                              ref="dialogFecha"
                              v-model="modalDate"
                              :return-value.sync="editedAlarm.fechaInicio"
                              persistent
                              width="290px"
                          >
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field
                                  v-model="editedAlarm.fechaInicio"
                                  :rules="[rules.required, rules.notBeforeCurrentDate]"
                                  :label="$t('lInitialDate')"
                                  prepend-icon="event"
                                  readonly
                                  v-bind="attrs"
                                  v-on="on"
                              ></v-text-field>
                            </template>
                            <v-date-picker v-model="editedAlarm.fechaInicio" scrollable show-current>
                              <v-spacer></v-spacer>
                              <v-btn text color="primary" @click="modalDate = false">{{ $t('bCancel') }}</v-btn>
                              <v-btn text color="primary" @click="$refs.dialogFecha.save(editedAlarm.fechaInicio)">{{ $t('bSave') }}</v-btn>
                            </v-date-picker>
                          </v-dialog>
                        </v-col>
                        <!-- Campo de tiempo de inicio-->
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-dialog
                              ref="dialogTiempo"
                              v-model="modalTime"
                              :return-value.sync="editedAlarm.tiempoInicio"
                              persistent
                              width="290px"
                          >
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field
                                  v-model="editedAlarm.tiempoInicio"
                                  :rules="[rules.required, rules.notBeforeCurrentTime(editedAlarm.tiempoInicio, editedAlarm.fechaInicio)]"
                                  prepend-icon="access_time"
                                  :label="$t('lInitialHour')"
                                  readonly
                                  v-bind="attrs"
                                  v-on="on"
                              ></v-text-field>
                            </template>
                            <v-time-picker
                                v-if="modalTime"
                                v-model="editedAlarm.tiempoInicio"
                                full-width
                            >
                              <v-spacer></v-spacer>
                              <v-btn text color="primary" @click="modalTime = false">{{ $t('bCancel') }}</v-btn>
                              <v-btn text color="primary" @click="$refs.dialogTiempo.save(editedAlarm.tiempoInicio)">{{ $t('bSave') }}</v-btn>
                            </v-time-picker>
                          </v-dialog>
                        </v-col>
                      </v-row>
                      <v-row
                          justify="space-between"
                      >
                        <!-- Campo de consulta SQL (Posiblemente se acabe cambiando)-->
                        <v-col
                            cols="12"
                            md="8"
                        >
                          <v-textarea
                              :label="$t('lQuery')"
                              v-model="editedAlarm.consulta"
                              :rules="[rules.required,rules.notEmptyText]"
                          ></v-textarea>
                        </v-col>
                        <v-col
                            cols="12"
                            md="4"
                        >
                          <v-text-field
                              :label="$t('lEmailColumns')"
                              v-model="editedAlarm.columnasEmail"
                              :rules="[rules.required,rules.numeric]"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col
                            cols="12"
                            md="12"
                        >
                          <v-text-field
                              :label="$t('lSubject')"
                              :placeholder="$t('lSubjectPlaceholder')"
                              v-model="editedAlarm.asunto"
                              :rules="[rules.required,rules.notEmptyText]"
                          ></v-text-field>
                        </v-col>
                      </v-row>
                      <v-row>
                        <v-col
                            cols="12"
                            md="12"
                        >
                          <VueTrix
                              :label="$t('lTemplate')"
                              v-model="editedAlarm.plantilla"
                              :placeholder="$t('lTemplatePlaceholder')"
                          ></VueTrix>
                        </v-col>
                      </v-row>
                    </v-container>
                  </v-card-text>
                  <v-card-actions>
                    <v-spacer></v-spacer>
                    <v-btn color="secondary" @click="
                      clearValidations()
                      editedAlarm = Object.assign({}, defaultAlarm)
                      dialogPeriodicEdit = false"
                    >
                      {{ $t('bCancel') }}</v-btn>
                    <v-btn color="primary" @click="editItemConfirm(); dialogPeriodicEdit = false;">{{ $t('bSave') }}</v-btn>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>
          </template>
          <!-- Dialog para alarmas evento-->
<!--          <template v-slot:top>-->
<!--            <v-dialog v-model="dialogAddEvent" persistent max-width="1500px">-->

<!--            </v-dialog>-->
<!--          </template>-->
          <!-- Personalizacion columna tipo alarma-->
          <template v-slot:[`item.tipoAlarma`]="{ item }">
            <v-container>
            {{ item.tipoAlarma? $t('lPeriodicAlarm'): $t('lEventAlarm')}}
            </v-container>
          </template>

          <!-- personalizacion de columna periodicidad-->
          <template v-slot:[`item.periodicidad`]="{ item }">
            <v-container>
              {{ item.tipoAlarma? item.periodicidad : 0}}
            </v-container>
          </template>
          <!-- personalizacion de columna tipo notificacion-->
          <template v-slot:[`item.tipoNotificacion`]="{ item }">
            <v-container>
              {{ item.tipoAlarma? item.tipoNotificacion : $t('lNotificationTypeEmailSent')}}
            </v-container>
          </template>
<!--          &lt;!&ndash; Personalización de columna de boton de apagado y encendido &ndash;&gt;-->
          <template v-slot:[`item.estado`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-btn
                    :color="item.estado? 'primary':'error'"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="item.estado = !item.estado"
                >
                  {{ item.estado? 'ON':'OFF' }}
                </v-btn>
              </template>
              <span>{{ $t('ttAlarmSwitch') }}</span>
            </v-tooltip>
          </template>
          <!-- Personalización de columna de acciones con los botones de edición y baja -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    :color="item.fechaBaja? 'secondary':'primary'"
                    :disabled="item.fechaBaja?true:false"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="editItem(item);"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t('ttModify') }}</span>
            </v-tooltip>
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                    :color="item.fechaBaja? 'secondary':'error'"
                    :disabled="item.fechaBaja?true:false"
                    class="mr-2"
                    v-bind="attrs"
                    v-on="on"
                    @click="deleteItem(item);"
                >
                  mdi-delete
                </v-icon>
              </template>
              <span>{{ $t('ttDeactivate') }}</span>
            </v-tooltip>
          </template>

          <!-- Personalización de footer de tabla para locale -->
          <template v-slot:[`footer.page-text`]="props">
            {{props.pageStart}}-{{props.pageStop}} {{$t('lFooterOf')}} {{props.itemsLength}}
          </template>
        </v-data-table>
      </v-card>
    </div>
  </div>
</template>

<script>
import { tiposProyectosService } from '@/services/mantenimiento/tipoProyectos.service.js'
import validations from '@/mixins/validations'
import VueTrix from 'vue-trix'

export default {
  components: {
    VueTrix
  },
  data () {
    return {
      tab: null,
      filterActive: true,
      dialogAdd: false,
      dialogEventEdit: false,
      dialogPeriodicEdit: false,
      elements: [],
      modalTime: false,
      modalDate: false,
      search: '',
      rules: validations,
      tiposNotificacion: [
        {tipo: this.$t('lNotificationTypeEmailSent'), valor: 'Mail'}
      ],
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      editedIndex: -1,
      editedAlarm: {
        idAlarma: -1,
        nombre: '',
        consulta: '',
        descripcion: '',
        tipoNotificacion: '',
        periodicidad: 0,
        idCiaUsuarioAlta: 0,
        fechaAlta: '',
        idCiaUsuarioModi: 0,
        fechaModi: '',
        idCiaUsuarioBaja: 0,
        fechaBaja: null,
        fechaInicio: '',
        tiempoInicio: '',
        columnasEmail: 0,
        asunto: '',
        plantilla: '',
        estado: false,
        tipoAlarma: true, //True es periodica, false es evento
      },
      headers: [
        { text: this.$t('lName'), value: 'nombre', align: 'start', width: '20%' },
        { text: this.$t('lDescription'), value: 'descripcion',  width: '30%' },
        { text: this.$t('lAlarmType'), value: 'tipoAlarma', sortable: false, width: '10%' },
        { text: this.$t('lPeriodicity'), value: 'periodicidad', width: '10%' },
        { text: this.$t('lNotificationType'), value: 'tipoNotificacion', width: '15%' },
        { text: this.$t('lState'), value: 'estado', width: '10%' },
        { text: this.$t('lActions'), value: 'actions', align: 'right', sortable: false, filterable: false, width: '10%' }
      ],
      defaultAlarm: {
        idAlarma: -1,
        nombre: '',
        consulta: '',
        descripcion: '',
        tipoNotificacion: '',
        periodicidad: 0,
        idCiaUsuarioAlta: 0,
        fechaAlta: '',
        idCiaUsuarioModi: 0,
        fechaModi: '',
        idCiaUsuarioBaja: 0,
        fechaBaja: null,
        fechaInicio: '',
        tiempoInicio: '',
        columnasEmail: 0,
        asunto: '',
        plantilla: '',
        estado: false, //Si esta on o off
        tipoAlarma: true, //True es periodica, false es evento
      },
      nombresEventos: [
        this.$t('lModifiedProject'),
        this.$t('lCreatedProject'),
        this.$t('lModifiedIA'),
        this.$t('lRejectedIA'),
      ]
    }
  },
  methods: {
    /**
     * Edita un registro de la tabla
     * @param item item de la tabla
     */
    editItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedAlarm = Object.assign({}, item)
      if(this.editedAlarm.tipoAlarma)
        this.dialogPeriodicEdit = true
      else
        this.dialogEventEdit = true
    },
    /**
     * Elimina un registro de la tabla y muestra un mensaje de error o de confirmacion de la eliminacion
     * @param item item que se pretende eliminar
     */
    deleteItem (item) {
      this.editedIndex = this.elements.indexOf(item)
      this.editedAlarm = Object.assign({}, item)
      this.$swal({
        title: this.$t('tDeleteItem'),
        text: this.$t('lDeleteItem'),
        icon: 'question',
        showCancelButton: true,
        cancelButtonText: this.$t('bCancel').toUpperCase(),
        confirmButtonText: this.$t('bAccept').toUpperCase(),
        buttonsStyling: false,
        reverseButtons: true,
        focusCancel: false,
        focusConfirm: false,
        allowEscapeKey: false,
        allowOutsideClick: false
      }).then((result) => {
        if (result.isConfirmed) {
          this.deleteItemConfirm()
        } else if (result.isDismissed) {
          this.closeDelete()
        }
      })
    },
    /**
     * Metodo que cambia la descripcion del evento, se triggerea cuando se cambia el selector del nombre
     */
    changeDescriptionEvent(){
      if(this.editedAlarm.nombre === this.$t('lModifiedProject'))
        this.editedAlarm.descripcion = this.$t('lDescriptionEventModifiedProject')
      else if(this.editedAlarm.nombre === this.$t('lCreatedProject'))
        this.editedAlarm.descripcion = this.$t('lDescriptionEventCreatedProject')
      else if(this.editedAlarm.nombre === this.$t('lModifiedIA'))
        this.editedAlarm.descripcion = this.$t('lDescriptionEventModifiedIA')
      else
        this.editedAlarm.descripcion = this.$t('lDescriptionEventRejectedIA')
    },
    /**
     * Cierra el dialogo de guardar/editar un registro
     */
    close () {
      this.tabs = null
      this.editedAlarm = Object.assign({}, this.defaultAlarm)
      this.editedIndex = -1
      this.clearValidations()
    },
    /**
     * Cierra el dialogo de eliminar un registro, y resetea las validaciones
     */
    closeDelete () {
      this.editedAlarm = Object.assign({}, this.defaultAlarm)
      this.editedIndex = -1
      this.clearValidations()
    },
    /**
     * LLama al metodo de eliminar un registro y cierra ese dialogo
     */
    deleteItemConfirm () {
      console.log(this.editedAlarm)
      this.deleteAlarm()
      this.closeDelete()
    },
    /**
     * Llama al metodo de guardar/editar un registro y cierra ese dialogo
     */
    saveItemConfirm () {
      if (this.validate()) {
        console.log(this.editedAlarm)
        this.sendAlarm()
        this.close()
      }
    },
    editItemConfirm() {
      if(this.validateEdit()){
        this.sendAlarm()
        this.close()
      }
    },
    /**
     * Llama  al servicio de recoger todos los tipos de proyecto pasandole el filtro correspondiente
     * @param filterActive determina si entran todos los tipos de proyecto o no
     */
    getAlarms (filterActive) {
      this.elements = [
        {
          idAlarma: 1,
          nombre: 'Alarma 1',
          consulta: 'Consulta 1',
          descripcion: 'Descripcion 1',
          tipoNotificacion: 'Mail',
          periodicidad: 28,
          idCiaUsuarioAlta: 1,
          fechaAlta: new Date(),
          idCiaUsuarioModi: 1,
          fechaModi: 0,
          idCiaUsuarioBaja: 0,
          fechaBaja: null,
          fechaInicio: '2020-01-01',
          tiempoInicio: '21:00',
          columnasEmail: 1,
          asunto: 'Asunto 1',
          plantilla: 'Plantilla 1',
          estado: true, //Si esta on o off
          tipoAlarma: true, //True es periodica, false es evento
        },
        {
          idAlarma: 2,
          nombre: this.$t('lModifiedProject'),
          consulta: 'Consulta 2',
          descripcion: this.$t('lDescriptionEventModifiedProject'),
          tipoNotificacion: 'Mailmail',
          periodicidad: 28,
          idCiaUsuarioAlta: 1,
          fechaAlta: '',
          idCiaUsuarioModi: 1,
          fechaModi: 0,
          idCiaUsuarioBaja: 0,
          fechaBaja: null,
          fechaInicio: '2020-01-01',
          tiempoInicio: '22:00',
          columnasEmail: 1,
          asunto: 'Asunto 2',
          plantilla: 'Plantilla 2',
          estado: true, //Si esta on o off
          tipoAlarma: false, //True es periodica, false es evento
        }
      ]
      /*
      tiposProyectosService.retrieveTiposProyectos(filterActive)
          .then((response) => {
            this.elements = response.data
            console.log(this.elements)
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })*/
    },

    /**
     * Metodo que llama al servicio de eliminar los tipos de proyecto, mostrando un mensaje si ha ido bien o mal
     */
    deleteAlarm () {
      this.elements.splice(this.editedIndex, 1)
      /*
      tiposProyectosService.deleteTipoProyecto(this.editedAlarm.idTipoProyecto)
          .then((response) => {
            console.log(response)
            this.getAlarms(this.filterActive)
            this.showSuccessMessage(this.$t('lDeactivateAlert'))
          })
          .catch((error) => {
            console.log(error)
            this.showErrorMessage()
          })*/
    },
    /**
     * Metodo que llama al servicio de guardar o ediatr un tipo de proyecto en funcion de si se esstá en la ventana de guardar o de editar
     */
    sendAlarm () {
      if (this.editedAlarm.idAlarma === -1) {
        this.editedAlarm.idAlarma = this.elements + 1
        this.elements.push(this.editedAlarm)
        /*
        tiposProyectosService.addTipoProyecto(this.editedAlarm)
            .then((response) => {
              console.log(response)
              this.getAlarms(this.filterActive)
              this.showSuccessMessage(this.$t('lRegisterAlert'))
            })
            .catch((error) => {
              console.log(error)
              this.showErrorMessage()
            })*/
      } else {
        Object.assign(this.elements[this.editedIndex], this.editedAlarm)
        /*
        tiposProyectosService.updateTipoProyecto(this.editedAlarm)
            .then((response) => {
              console.log(response)
              this.getAlarms(this.filterActive)
              this.showSuccessMessage(this.$t('lEditAlert'))
            })
            .catch((error) => {
              console.log(error)
              this.showErrorMessage()
            })*/
      }
      this.close()
    },
    /**
     * Metodo que valida los requisitos al crear una alarma
     * @returns {*}
     */
    validate () {
      return this.editedAlarm.tipoAlarma? this.$refs.formPeriodic.validate() : this.$refs.formEvent.validate()
    },
    /**
     * Metodo que valida los requisitos al editar una alarma
     * @return {*}
     */
    validateEdit() {
      return this.editedAlarm.tipoAlarma? this.$refs.formPeriodicEdit.validate() : this.$refs.formEventEdit.validate()
    },
    /**
     * Metodo que resetea las validaciones
     * @returns {*}
     */
    clearValidations () {
      if (this.$refs.formPeriodic) {
        return this.$refs.formPeriodic.reset()
      }
      if(this.$refs.formEvent) {
        return this.$refs.formEvent.reset()
      }
      if(this.$refs.formEventEdit){
        return this.$refs.formEventEdit.reset();
      }
      if(this.$refs.formPeriodicEdit){
        return this.$refs.formPeriodicEdit.reset();
      }
    },
    /**
     * Metodo que si se actualiza el check del filtro se vuelve a llamar al metodo
     */
    toggleFilterCheckbox () {/*
      this.getAlarms(this.filterActive)*/
    },

    /**
     * Metodo que muestra una alerta de error
     */
    showErrorMessage () {
      this.$swal({
        icon: 'error',
        title: this.$t('tErrorAlert'),
        text: this.$t('lErrorAlert')
      })
    },
    /**
     * Metodo que muestra una alerta de exito
     */
    showSuccessMessage (message) {
      this.$swal({
        icon: 'success',
        title: this.$t('tOkAlert'),
        text: message
      })
    }
  },
  computed: {
    itemDialogTitle () {
        return this.editedAlarm.tipoAlarma? this.$t('tEditPeriodicAlarm') : this.$t('tEditEventAlarm')
    },
    pageTitle () {
      return this.$route.meta.title
    },
  },
  mounted () {
    this.getAlarms(this.filterActive)
  }
}
</script>
