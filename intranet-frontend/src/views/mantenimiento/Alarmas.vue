
<template>
  <div>
    <div class="mt-5 pl-5" v-if="this.pageTitle">
      <h2>{{ this.pageTitle }}</h2>
    </div>
    <div class="ma-5">
      <v-card tile elevation="4" color="background2">
        <!-- Card con el filtro de búsqueda y el botón de alta -->
        <v-card-title>
          <v-text-field
            class="text-field-class mr-6"
            outlined
            v-model="search"
            append-icon="mdi-magnify"
            :label="$t('lFilter')"
            single-line
            hide-details
          ></v-text-field>
          <v-checkbox
            class="mb-4"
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
                @click="
                  editedIndex = -1;
                  plantillaEvent = '';
                  plantillaPeriodic = '';
                  clearValidations();
                  dialogAdd = true;
                "
                >{{ $t("bAdd") }}
              </v-btn>
            </template>
          </v-tooltip>
        </v-card-title>

        <!-- Data table con configuración de cabeceras, elementos, filtro de búsqueda, loading y texto de carga y de footer personalizados-->
        <v-data-table
          color="background2"
          :headers="headers"
          :items="elements"
          :search="search"
          :loading="this.elements.length === 0"
          :loading-text="$t('lLoading')"
          sort-by="nombre"
          :footer-props="footerProps"
        >
          <!-- Carga de dialog para alta y edición, con texto para el nombre, descripcion, tipo notificacion, periodicidad, fecha inicio
            consulta, columnas mail y plantilla-->
          <!-- Dialog para alarmas periodicas-->
          <template v-slot:top>
            <v-dialog v-model="dialogAdd" persistent max-width="1200px">
              <v-tabs v-model="tab" grow>
                <v-tab>
                  {{ $t("lPeriodicAlarm") }}
                </v-tab>
                <v-tab>
                  {{ $t("lEventAlarm") }}
                </v-tab>
              </v-tabs>
              <v-tabs-items v-model="tab">
                <!-- Tabulacion de alarma Periodica -->
                <v-tab-item>
                  <v-form ref="formPeriodic" v-model="validFormPeriodic">
                    <v-card tile>
                      <v-card-title>
                        <span class="headline">{{
                          $t("tNewPeriodicAlarm")
                        }}</span></v-card-title
                      >
                      <v-card-text>
                        <v-layout style="height: 60vh" class="mx-3">
                          <!--vh is equivalent to %-->
                          <v-container class="mx-3">
                            <v-row justify="space-between">
                              <!-- Cuadro de texto de nombre-->
                              <!-- En caso de que sea periodica-->
                              <v-col cols="12" md="4">
                                <v-text-field
                                  class="text-field-class"
                                  outlined
                                  v-model.trim="editedAlarm.nombre"
                                  :rules="[
                                    rules.val.required,
                                    rules.val.notEmptyText,
                                    rules.maxLengthNombre,
                                  ]"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  :label="$t('lName')"
                                ></v-text-field>
                              </v-col>
                              <!-- Cuadro de texto de descripcion-->
                              <v-col cols="12" md="4">
                                <v-textarea
                                  class="text-field-class"
                                  outlined
                                  rows="1"
                                  :counter="150"
                                  v-model.trim="editedAlarm.descripcion"
                                  :rules="[
                                    rules.val.required,
                                    rules.val.notEmptyText,
                                    rules.maxLengthDescripcion,
                                  ]"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  :label="$t('lDescription')"
                                ></v-textarea>
                              </v-col>
                              <!-- Cuadro de texto de tipo de notificacion-->
                              <v-col cols="12" md="4">
                                <v-autocomplete
                                  class="text-field-class"
                                  outlined
                                  v-model="editedAlarm.tipoNotificacion"
                                  :rules="[rules.val.required]"
                                  :items="tiposNotificacion"
                                  item-text="tipo"
                                  item-value="valor"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  :label="$t('lNotificationType')"
                                ></v-autocomplete>
                              </v-col>
                            </v-row>
                            <v-row justify="space-between">
                              <!-- Campo de peiodicidad-->
                              <v-col cols="12" md="4">
                                <v-text-field
                                  class="text-field-class"
                                  outlined
                                  v-model.trim="editedAlarm.periodicidad"
                                  :rules="[
                                    rules.val.required,
                                    rules.val.numeric,
                                    rules.maxLengthNumero,
                                  ]"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  :label="$t('lPeriodicity')"
                                ></v-text-field>
                              </v-col>
                              <!-- Campo de fecha de inicio-->
                              <v-col cols="12" md="4">
                                <v-dialog
                                  ref="dialogFecha"
                                  v-model="modalDate"
                                  :return-value.sync="editedAlarm.fechaInicio"
                                  persistent
                                  width="290px"
                                >
                                  <template v-slot:activator="{ on, attrs }">
                                    <v-text-field
                                      class="text-field-class"
                                      outlined
                                      v-model="editedAlarm.fechaInicio"
                                      :rules="[
                                        rules.val.required,
                                        rules.val.notBeforeCurrentDate(
                                          editedAlarm.fechaInicio,
                                          true
                                        ),
                                      ]"
                                      :label="$t('lStartDate')"
                                      append-icon="event"
                                      readonly
                                      v-bind="attrs"
                                      v-on="on"
                                    ></v-text-field>
                                  </template>
                                  <v-date-picker
                                    v-model="editedAlarm.fechaInicio"
                                    scrollable
                                    show-current
                                  >
                                    <v-spacer></v-spacer>
                                    <v-btn
                                      text
                                      color="primary"
                                      @click="modalDate = false"
                                      >{{ $t("bCancel") }}</v-btn
                                    >
                                    <v-btn
                                      text
                                      color="#026fc1"
                                      @click="
                                        $refs.dialogFecha.save(
                                          editedAlarm.fechaInicio
                                        )
                                      "
                                      >{{ $t("bSave") }}</v-btn
                                    >
                                  </v-date-picker>
                                </v-dialog>
                              </v-col>
                              <!-- Campo de tiempo de inicio-->
                              <v-col cols="12" md="4">
                                <v-dialog
                                  ref="dialogTiempo"
                                  v-model="modalTime"
                                  :return-value.sync="editedAlarm.tiempoInicio"
                                  persistent
                                  width="290px"
                                >
                                  <template v-slot:activator="{ on, attrs }">
                                    <v-text-field
                                      class="text-field-class"
                                      outlined
                                      v-model="editedAlarm.tiempoInicio"
                                      :rules="[
                                        rules.val.required,
                                        rules.val.notBeforeCurrentTime(
                                          editedAlarm.tiempoInicio,
                                          editedAlarm.fechaInicio,
                                          true
                                        ),
                                      ]"
                                      append-icon="access_time"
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
                                    <v-btn
                                      text
                                      color="primary"
                                      @click="modalTime = false"
                                      >{{ $t("bCancel") }}</v-btn
                                    >
                                    <v-btn
                                      text
                                      color="#026fc1"
                                      @click="
                                        $refs.dialogTiempo.save(
                                          editedAlarm.tiempoInicio
                                        )
                                      "
                                      >{{ $t("bSave") }}</v-btn
                                    >
                                  </v-time-picker>
                                </v-dialog>
                              </v-col>
                            </v-row>
                            <v-row justify="space-between">
                              <!-- Campo de consulta SQL (Posiblemente se acabe cambiando)-->
                              <v-col cols="12" md="8">
                                <v-textarea
                                  :label="$t('lQuery')"
                                  :counter="3000"
                                  rows="1"
                                  v-model="editedAlarm.consulta"
                                  :rules="[
                                    rules.val.required,
                                    rules.val.notEmptyText,
                                    rules.maxLengthConsulta,
                                  ]"
                                ></v-textarea>
                              </v-col>
                              <v-col cols="12" md="4">
                                <v-tooltip max-width="600px" top>
                                  <template v-slot:activator="{ on, attrs }">
                                    <v-text-field
                                      class="text-field-class"
                                      outlined
                                      v-on="on"
                                      v-bind="attrs"
                                      :label="$t('lEmailColumn')"
                                      v-model="editedAlarm.columnasEmail"
                                      :rules="[
                                        rules.val.requiredNumeric,
                                        rules.val.numeric,
                                        rules.maxLengthNumero,
                                      ]"
                                    ></v-text-field>
                                  </template>
                                  <span>{{ $t("ttEmailColumn") }}</span>
                                </v-tooltip>
                              </v-col>
                            </v-row>
                            <v-divider></v-divider>
                            <v-row>
                              <h3 class="msg-divider">
                                {{ $t("tNotificationEmail") }}
                              </h3>
                            </v-row>
                            <v-row>
                              <v-col cols="12" md="12">
                                <v-text-field
                                  class="text-field-class"
                                  outlined
                                  :label="$t('lSubject')"
                                  :placeholder="$t('lRequiredPlaceholder')"
                                  v-model="editedAlarm.asunto"
                                  :rules="[
                                    rules.val.required,
                                    rules.val.notEmptyText,
                                    rules.maxLengthAsunto,
                                  ]"
                                ></v-text-field>
                              </v-col>
                            </v-row>
                            <v-row>
                              <v-col cols="12" md="12">
                                {{ $t("lEmailTemplate") }}
                                <div>
                                  <quill-editor
                                    :options="quillOptions"
                                    ref="textEditorPeriodicCreate"
                                    v-model="plantillaPeriodic"
                                  ></quill-editor>
                                </div>
                              </v-col>
                            </v-row>
                          </v-container>
                        </v-layout>
                      </v-card-text>
                      <v-card-actions
                        style="padding-bottom: 25px; padding-right: 28px;"
                      >
                        <v-spacer></v-spacer>
                        <v-btn
                          color="secondary"
                          @click="
                            editedAlarm = Object.assign({}, defaultAlarm);
                            dialogAdd = false;
                          "
                        >
                          {{ $t("bCancel") }}
                        </v-btn>
                        <v-btn
                          color="primary"
                          @click="
                            editedAlarm.plantilla = plantillaPeriodic;
                            editedAlarm.tipoAlarma = true;
                            saveItemConfirm();
                          "
                          >{{ $t("bSave") }}</v-btn
                        >
                        <v-spacer></v-spacer>
                      </v-card-actions>
                    </v-card>
                  </v-form>
                </v-tab-item>
                <!-- Tabulacion de alarma de evento -->
                <v-tab-item>
                  <v-form ref="formEvent" v-model="validFormEvent">
                    <v-card tile>
                      <v-card-title>
                        <span class="headline">{{
                          $t("tNewEventAlarm")
                        }}</span></v-card-title
                      >
                      <v-card-text>
                        <v-container>
                          <v-row justify="space-between">
                            <!-- Cuadro de texto de nombre-->
                            <v-col cols="12" md="4">
                              <v-autocomplete
                                class="text-field-class"
                                outlined
                                v-model="editedAlarm.nombre"
                                :rules="[rules.val.required]"
                                :items="nombresEventos"
                                :placeholder="$t('lRequiredPlaceholder')"
                                :label="$t('lName')"
                                @change="changeDescriptionEvent"
                              ></v-autocomplete>
                            </v-col>
                            <!-- Cuadro de texto de descripcion-->
                            <v-col cols="12" md="8">
                              <v-textarea
                                class="text-field-class"
                                outlined
                                rows="1"
                                :counter="150"
                                v-model="editedAlarm.descripcion"
                                :rules="[
                                  rules.val.required,
                                  rules.val.notEmptyText,
                                  rules.maxLengthDescripcion,
                                ]"
                                :label="$t('lDescription')"
                                readonly
                              ></v-textarea>
                            </v-col>
                          </v-row>
                          <v-divider></v-divider>
                          <v-row>
                            <h3 class="msg-divider">
                              {{ $t("tNotificationEmail") }}
                            </h3>
                          </v-row>
                          <v-row>
                            <v-col cols="12" md="12">
                              <v-text-field
                                class="text-field-class"
                                outlined
                                :label="$t('lSubject')"
                                :placeholder="$t('lRequiredPlaceholder')"
                                v-model="editedAlarm.asunto"
                                :rules="[
                                  rules.val.required,
                                  rules.val.notEmptyText,
                                  rules.maxLengthAsunto,
                                ]"
                              ></v-text-field>
                            </v-col>
                          </v-row>
                          <v-row>
                            <v-col cols="12" md="12">
                              {{ $t("lEmailTemplate") }}
                              <div>
                                <quill-editor
                                  :options="quillOptions"
                                  ref="textEditorEventCreate"
                                  v-model="plantillaEvent"
                                ></quill-editor>
                              </div>
                            </v-col>
                          </v-row>
                        </v-container>
                      </v-card-text>
                      <v-card-actions
                        style="padding-bottom: 25px; padding-right: 28px;"
                      >
                        <v-spacer></v-spacer>
                        <v-btn
                          color="secondary"
                          @click="
                            clearValidations();
                            editedAlarm = Object.assign({}, defaultAlarm);
                            dialogAdd = false;
                          "
                        >
                          {{ $t("bCancel") }}
                        </v-btn>
                        <v-btn
                          color="primary"
                          @click="
                            editedAlarm.plantilla = plantillaEvent;
                            editedAlarm.tipoAlarma = false;
                            saveItemConfirm();
                          "
                          >{{ $t("bSave") }}</v-btn
                        >
                        <v-spacer></v-spacer>
                      </v-card-actions>
                    </v-card>
                  </v-form>
                </v-tab-item>
              </v-tabs-items>
            </v-dialog>
            <!-- Mismos formularios porque el sistema de tabulacion de Vue es una autentica ******-->
            <!-- Dialogo de edicion de eventos -->
            <v-dialog v-model="dialogEventEdit" persistent max-width="1200px">
              <v-form ref="formEventEdit" v-model="validFormEventEdit">
                <v-card tile>
                  <v-card-title>
                    <span class="headline">{{
                      itemDialogTitle
                    }}</span></v-card-title
                  >
                  <v-card-text>
                    <v-layout style="height: 70vh" class="mx-3">
                      <!--vh is equivalent to %-->
                      <v-container class="mx-3">
                        <v-row justify="space-between">
                          <!-- Cuadro de texto de nombre -->
                          <v-col cols="12" md="4">
                            <v-autocomplete
                              class="text-field-class"
                              outlined
                              v-model="editedAlarm.nombre"
                              :rules="[rules.val.required]"
                              :items="nombresEventos"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lName')"
                              @change="changeDescriptionEvent"
                            ></v-autocomplete>
                          </v-col>
                          <!-- Cuadro de texto de descripcion-->
                          <v-col cols="12" md="8">
                            <v-textarea
                              :counter="150"
                              v-model="editedAlarm.descripcion"
                              rows="1"
                              :rules="[
                                rules.val.required,
                                rules.val.notEmptyText,
                                rules.maxLengthDescripcion,
                              ]"
                              :label="$t('lDescription')"
                              readonly
                            ></v-textarea>
                          </v-col>
                        </v-row>
                        <v-divider></v-divider>
                        <v-row>
                          <h3 class="msg-divider">
                            {{ $t("tNotificationEmail") }}
                          </h3>
                        </v-row>
                        <v-row>
                          <v-col cols="12" md="12">
                            <v-text-field
                              class="text-field-class"
                              outlined
                              :label="$t('lSubject')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              v-model="editedAlarm.asunto"
                              :rules="[
                                rules.val.required,
                                rules.val.notEmptyText,
                                rules.maxLengthAsunto,
                              ]"
                            ></v-text-field>
                          </v-col>
                        </v-row>
                        <v-row>
                          <v-col cols="12" md="12">
                            {{ $t("lEmailTemplate") }}
                            <div>
                              <quill-editor
                                :options="quillOptions"
                                ref="textEditorEventEdit"
                                v-model="plantillaEventEdit"
                              ></quill-editor>
                            </div>
                          </v-col>
                        </v-row>
                      </v-container>
                    </v-layout>
                  </v-card-text>
                  <v-card-actions
                    style="padding-bottom: 25px; padding-right: 28px;"
                  >
                    <v-spacer></v-spacer>
                    <v-btn
                      color="secondary"
                      @click="
                        clearValidations();
                        editedAlarm = Object.assign({}, defaultAlarm);
                        dialogEventEdit = false;
                      "
                    >
                      {{ $t("bCancel") }}
                    </v-btn>
                    <v-btn
                      color="primary"
                      @click="
                        editedAlarm.plantilla = plantillaEventEdit;
                        editItemConfirm();
                      "
                      >{{ $t("bSave") }}</v-btn
                    >
                    <v-spacer></v-spacer>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>
            <!-- Dialogo de edicion de alarmas periodicas-->
            <v-dialog
              v-model="dialogPeriodicEdit"
              persistent
              max-width="1200px"
            >
              <v-form ref="formPeriodicEdit" v-model="validFormPeriodicEdit">
                <v-card tile>
                  <v-card-title>
                    <span class="headline">{{
                      itemDialogTitle
                    }}</span></v-card-title
                  >
                  <v-card-text>
                    <v-layout style="height: 70vh" class="mx-3">
                      <!--vh is equivalent to %-->
                      <v-container class="mx-3">
                        <v-row justify="space-between">
                          <!-- Cuadro de texto de nombre-->
                          <!-- En caso de que sea periodica-->
                          <v-col cols="12" md="4">
                            <v-text-field
                              class="text-field-class"
                              outlined
                              v-model.trim="editedAlarm.nombre"
                              :rules="[
                                rules.val.required,
                                rules.val.notEmptyText,
                                rules.maxLengthNombre,
                              ]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lName')"
                            ></v-text-field>
                          </v-col>
                          <!-- Cuadro de texto de descripcion-->
                          <v-col cols="12" md="4">
                            <v-textarea
                              class="text-field-class"
                              outlined
                              rows="1"
                              :counter="150"
                              v-model.trim="editedAlarm.descripcion"
                              :rules="[
                                rules.val.required,
                                rules.val.notEmptyText,
                                rules.maxLengthDescripcion,
                              ]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lDescription')"
                            ></v-textarea>
                          </v-col>
                          <!-- Cuadro de texto de tipo de notificacion-->
                          <v-col cols="12" md="4">
                            <v-autocomplete
                              class="text-field-class"
                              outlined
                              v-model="editedAlarm.tipoNotificacion"
                              :rules="[rules.val.required]"
                              :items="tiposNotificacion"
                              item-text="tipo"
                              item-value="valor"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lNotificationType')"
                            ></v-autocomplete>
                          </v-col>
                        </v-row>
                        <v-row justify="space-between">
                          <!-- Campo de peiodicidad-->
                          <v-col cols="12" md="4">
                            <v-text-field
                              class="text-field-class"
                              outlined
                              v-model.trim="editedAlarm.periodicidad"
                              :rules="[
                                rules.val.required,
                                rules.val.numeric,
                                rules.maxLengthNumero,
                              ]"
                              :placeholder="$t('lRequiredPlaceholder')"
                              :label="$t('lPeriodicity')"
                            ></v-text-field>
                          </v-col>
                          <!-- Campo de fecha de inicio-->
                          <v-col cols="12" md="4">
                            <v-dialog
                              ref="dialogFecha"
                              v-model="modalDate"
                              :return-value.sync="editedAlarm.fechaInicio"
                              persistent
                              width="290px"
                            >
                              <template v-slot:activator="{ on, attrs }">
                                <v-text-field
                                  class="text-field-class"
                                  outlined
                                  v-model="editedAlarm.fechaInicio"
                                  :rules="[
                                    rules.val.required,
                                    rules.val.notBeforeCurrentDate(
                                      editedAlarm.fechaInicio,
                                      dirtyTextField
                                    ),
                                  ]"
                                  :label="$t('lStartDate')"
                                  append-icon="event"
                                  readonly
                                  v-bind="attrs"
                                  v-on="on"
                                ></v-text-field>
                              </template>
                              <v-date-picker
                                v-model="editedAlarm.fechaInicio"
                                scrollable
                                show-current
                              >
                                <v-spacer></v-spacer>
                                <v-btn
                                  text
                                  color="primary"
                                  @click="modalDate = false"
                                  >{{ $t("bCancel") }}</v-btn
                                >
                                <v-btn
                                  text
                                  color="primary"
                                  @click="
                                    dirtyTextField = true;
                                    $refs.dialogFecha.save(
                                      editedAlarm.fechaInicio
                                    );
                                  "
                                  >{{ $t("bSave") }}</v-btn
                                >
                              </v-date-picker>
                            </v-dialog>
                          </v-col>
                          <!-- Campo de tiempo de inicio-->
                          <v-col cols="12" md="4">
                            <v-dialog
                              ref="dialogTiempo"
                              v-model="modalTime"
                              :return-value.sync="editedAlarm.tiempoInicio"
                              persistent
                              width="290px"
                            >
                              <template v-slot:activator="{ on, attrs }">
                                <v-text-field
                                  class="text-field-class"
                                  outlined
                                  v-model="editedAlarm.tiempoInicio"
                                  :rules="[
                                    rules.val.required,
                                    rules.val.notBeforeCurrentTime(
                                      editedAlarm.tiempoInicio,
                                      editedAlarm.fechaInicio,
                                      dirtyTextField
                                    ),
                                  ]"
                                  append-icon="access_time"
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
                                <v-btn
                                  text
                                  color="primary"
                                  @click="modalTime = false"
                                  >{{ $t("bCancel") }}</v-btn
                                >
                                <v-btn
                                  text
                                  color="primary"
                                  @click="
                                    dirtyTextField = true;
                                    $refs.dialogTiempo.save(
                                      editedAlarm.tiempoInicio
                                    );
                                  "
                                  >{{ $t("bSave") }}</v-btn
                                >
                              </v-time-picker>
                            </v-dialog>
                          </v-col>
                        </v-row>
                        <v-row justify="space-between">
                          <!-- Campo de consulta SQL (Posiblemente se acabe cambiando)-->
                          <v-col cols="12" md="8">
                            <v-textarea
                              :label="$t('lQuery')"
                              :counter="3000"
                              rows="1"
                              v-model="editedAlarm.consulta"
                              :rules="[
                                rules.val.required,
                                rules.val.notEmptyText,
                                rules.maxLengthConsulta,
                              ]"
                            ></v-textarea>
                          </v-col>
                          <v-col cols="12" md="4">
                            <v-tooltip max-width="600px" top>
                              <template v-slot:activator="{ on, attrs }">
                                <v-text-field
                                  class="text-field-class"
                                  outlined
                                  v-on="on"
                                  v-bind="attrs"
                                  :label="$t('lEmailColumn')"
                                  v-model="editedAlarm.columnasEmail"
                                  :rules="[
                                    rules.val.requiredNumeric,
                                    rules.val.numeric,
                                    rules.maxLengthNumero,
                                  ]"
                                ></v-text-field>
                              </template>
                              <span>{{ $t("ttEmailColumn") }}</span>
                            </v-tooltip>
                          </v-col>
                        </v-row>
                        <v-divider></v-divider>
                        <v-row>
                          <h3 class="msg-divider">
                            {{ $t("tNotificationEmail") }}
                          </h3>
                        </v-row>
                        <v-row>
                          <v-col cols="12" md="12">
                            <v-text-field
                              class="text-field-class"
                              outlined
                              :label="$t('lSubject')"
                              :placeholder="$t('lRequiredPlaceholder')"
                              v-model="editedAlarm.asunto"
                              :rules="[
                                rules.val.required,
                                rules.val.notEmptyText,
                                rules.maxLengthAsunto,
                              ]"
                            ></v-text-field>
                          </v-col>
                        </v-row>
                        <v-row>
                          <v-col cols="12" md="12">
                            {{ $t("lEmailTemplate") }}
                            <div>
                              <quill-editor
                                :options="quillOptions"
                                ref="textEditorPeriodicEdit"
                                v-model="plantillaPeriodicEdit"
                              ></quill-editor>
                            </div>
                          </v-col>
                        </v-row>
                      </v-container>
                    </v-layout>
                  </v-card-text>
                  <v-card-actions
                    style="padding-bottom: 25px; padding-right: 28px;"
                  >
                    <v-spacer></v-spacer>
                    <v-btn
                      color="secondary"
                      @click="
                        clearValidations();
                        editedAlarm = Object.assign({}, defaultAlarm);
                        dialogPeriodicEdit = false;
                        dirtyTextField = false;
                      "
                    >
                      {{ $t("bCancel") }}</v-btn
                    >
                    <v-btn
                      color="primary"
                      class="white--text"
                      @click="
                        editedAlarm.plantilla = plantillaPeriodicEdit;
                        editItemConfirm();
                      "
                      >{{ $t("bSave") }}</v-btn
                    >
                    <v-spacer></v-spacer>
                  </v-card-actions>
                </v-card>
              </v-form>
            </v-dialog>
          </template>
          <!-- Dialog para alarmas evento-->
          <!-- Personalizacion columna tipo alarma-->
          <template v-slot:[`item.tipoAlarma`]="{ item }">
            <v-container>
              {{ item.tipoAlarma ? $t("lPeriodicAlarm") : $t("lEventAlarm") }}
            </v-container>
          </template>

          <!-- personalizacion de columna periodicidad-->
          <template v-slot:[`item.periodicidad`]="{ item }">
            <v-container>
              {{ item.tipoAlarma ? item.periodicidad : 0 }}
            </v-container>
          </template>
          <!-- personalizacion de columna tipo notificacion-->
          <template v-slot:[`item.tipoNotificacion`]="{ item }">
            <v-container>
              {{
                item.tipoAlarma
                  ? item.tipoNotificacion
                  : $t("lNotificationTypeEmailSent")
              }}
            </v-container>
          </template>
          <!--          &lt;!&ndash; Personalización de columna de boton de apagado y encendido &ndash;&gt;-->
          <template v-slot:[`item.estado`]="{ item }">
            <v-row>
              <v-col>
                <span class="switch-estado">OFF</span>
              </v-col>
              <v-switch
                :disabled="!!item.fechaBaja"
                v-model="item.estado"
                @change="changeEstado(item)"
              >
              </v-switch>
              <v-col>
                <span class="switch-estado">ON</span>
              </v-col>
            </v-row>
          </template>
          <!-- Personalización de columna de acciones con los botones de edición y baja -->
          <template v-slot:[`item.actions`]="{ item }">
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                  :color="item.fechaBaja ? 'secondary' : 'primary'"
                  :disabled="!!item.fechaBaja"
                  class="mr-2"
                  v-bind="attrs"
                  v-on="on"
                  @click="editItem(item)"
                >
                  mdi-pencil
                </v-icon>
              </template>
              <span>{{ $t("ttModify") }}</span>
            </v-tooltip>
            <v-tooltip top>
              <template v-slot:activator="{ on, attrs }">
                <v-icon
                  :color="item.fechaBaja ? 'secondary' : 'error'"
                  :disabled="!!item.fechaBaja"
                  class="mr-2"
                  v-bind="attrs"
                  v-on="on"
                  @click="deleteItem(item)"
                >
                  mdi-delete
                </v-icon>
              </template>
              <span>{{ $t("ttDeactivate") }}</span>
            </v-tooltip>
          </template>

          <!-- Personalización de footer de tabla para locale -->
          <template v-slot:[`footer.page-text`]="props">
            {{ props.pageStart }}-{{ props.pageStop }} {{ $t("lFooterOf") }}
            {{ props.itemsLength }}
          </template>
        </v-data-table>
      </v-card>
    </div>
  </div>
</template>

<script>
import "quill/dist/quill.core.css";
import "quill/dist/quill.snow.css";
import "quill/dist/quill.bubble.css";
import { alarmaService } from "@/services/mantenimiento/alarma.service.js";
import validations from "@/mixins/validations";
import { quillEditor } from "vue-quill-editor";
import {
  gestionarAvisos,
  gestionarErrores,
  mostrarSolicitudConfirmarOperacion,
} from "@/mixins/gestionAvisos";

export default {
  components: {
    quillEditor,
  },
  data() {
    return {
      tab: null,
      filterActive: true,
      dialogAdd: false,
      dialogEventEdit: false,
      dialogPeriodicEdit: false,

      //Validations of the 4 forms
      validFormEvent: false,
      validFormPeriodic: false,
      validFormPeriodicEdit: false,
      validFormEventEdit: false,

      // Templates of the 4 forms
      plantillaPeriodic: "",
      plantillaPeriodicEdit: "",
      plantillaEvent: "",
      plantillaEventEdit: "",

      // Variable dirty in text-field in date
      dirtyTextField: false,

      elements: [],
      modalTime: false,
      modalDate: false,
      search: "",
      rules: {
        val: validations,
        maxLengthDescripcion: (value) => {
          return (
            (value && value.trim().length <= 150) ||
            this.$t("lMaxLengthDefault")
          );
        },
        maxLengthNombre: (value) => {
          return (
            (value && value.trim().length <= 45) || this.$t("lMaxLengthDefault")
          );
        },
        maxLengthConsulta: (value) => {
          return (
            (value && value.trim().length <= 3000) ||
            this.$t("lMaxLengthDefault")
          );
        },
        maxLengthNumero: (value) => {
          return (value && value <= 2147483648) || this.$t("lMaxLengthDefault");
        },
        maxLengthAsunto: (value) => {
          return (
            (value && value.trim().length <= 100) ||
            this.$t("lMaxLengthDefault")
          );
        },
      },
      tiposNotificacion: [
        { tipo: this.$t("lNotificationTypeEmailSent"), valor: "Mail" },
      ],
      footerProps: {
        "items-per-page-text": this.$t("lRowsPerPage"),
        "items-per-page-options": [
          5,
          10,
          20,
          { text: this.$t("lAll"), value: -1 },
        ],
      },
      editedIndex: -1,
      editedAlarm: {
        idAlarma: -1,
        nombre: "",
        consulta: "",
        descripcion: "",
        tipoNotificacion: "",
        periodicidad: null,
        idCiaUsuarioAlta: 0,
        fechaAlta: "",
        idCiaUsuarioModi: 0,
        fechaModi: "",
        idCiaUsuarioBaja: 0,
        fechaBaja: null,
        fechaInicio: "",
        tiempoInicio: "",
        columnasEmail: null,
        asunto: "",
        plantilla: "",
        estado: false,
        tipoAlarma: true, //True es periodica, false es evento
      },
      headers: [
        {
          text: this.$t("lName"),
          value: "nombre",
          align: "start",
          width: "20%",
        },
        { text: this.$t("lDescription"), value: "descripcion", width: "30%" },
        {
          text: this.$t("lAlarmType"),
          value: "tipoAlarma",
          sortable: false,
          width: "10%",
        },
        { text: this.$t("lPeriodicity"), value: "periodicidad", width: "10%" },
        {
          text: this.$t("lNotificationType"),
          value: "tipoNotificacion",
          width: "12%",
        },
        {
          text: this.$t("lState"),
          value: "estado",
          align: "center",
          width: "15%",
        },
        {
          text: this.$t("lActions"),
          value: "actions",
          align: "right",
          sortable: false,
          filterable: false,
          width: "5%",
        },
      ],
      defaultAlarm: {
        idAlarma: -1,
        nombre: "",
        consulta: "",
        descripcion: "",
        tipoNotificacion: "",
        periodicidad: null,
        idCiaUsuarioAlta: 0,
        fechaAlta: "",
        idCiaUsuarioModi: 0,
        fechaModi: "",
        idCiaUsuarioBaja: 0,
        fechaBaja: null,
        fechaInicio: "",
        tiempoInicio: "",
        columnasEmail: null,
        asunto: "",
        plantilla: "",
        estado: false, //Si esta on o off
        tipoAlarma: true, //True es periodica, false es evento
      },
      nombresEventos: [
        this.$t("lModifiedProject"),
        this.$t("lCreatedProject"),
        this.$t("lModifiedIA"),
        this.$t("lRejectedIA"),
      ],

      // Custom toolbar for quilleditor
      quillOptions: {
        modules: {
          toolbar: [
            ["bold", "italic", "underline", "strike"],
            ["blockquote", "code-block"],
            [{ header: 1 }, { header: 2 }],
            [{ list: "ordered" }, { list: "bullet" }],
            [{ script: "sub" }, { script: "super" }],
            [{ indent: "-1" }, { indent: "+1" }],
            [{ direction: "rtl" }],
            [{ size: ["small", false, "large", "huge"] }],
            [{ header: [1, 2, 3, 4, 5, 6, false] }],
            [{ color: [] }, { background: [] }],
            [{ align: [] }],
            ["clean"],
            ["link"],
          ],
        },
        placeholder: "",
      },
    };
  },
  methods: {
    /**
     * Edita un registro de la tabla
     * @param item item de la tabla
     */
    editItem(item) {
      this.editedIndex = this.elements.indexOf(item);
      this.editedAlarm = Object.assign({}, item);
      let fechaAuxiliar = new Date(Date.parse(item.fechaInicio));
      this.editedAlarm.fechaInicio =
        fechaAuxiliar.getFullYear() +
        "-" +
        (fechaAuxiliar.getMonth() + 1) +
        "-" +
        fechaAuxiliar.getDate();
      this.editedAlarm.tiempoInicio =
        fechaAuxiliar.getHours() + ":" + fechaAuxiliar.getMinutes();
      if (this.editedAlarm.tipoAlarma) {
        this.plantillaPeriodicEdit = item.plantilla;
        this.dialogPeriodicEdit = true;
      } else {
        this.plantillaEventEdit = item.plantilla;
        this.dialogEventEdit = true;
      }
    },
    /**
     * Elimina un registro de la tabla y muestra un mensaje de error o de confirmacion de la eliminacion
     * @param item item que se pretende eliminar
     */
    deleteItem(item) {
      this.editedIndex = this.elements.indexOf(item);
      this.editedAlarm = Object.assign({}, item);
      mostrarSolicitudConfirmarOperacion(
        "question",
        this.$t("tDeactivateItem"),
        this.$t("lDeactivateItem"),
        this.$t("bCancel").toUpperCase(),
        this.$t("bDeactivate").toUpperCase()
      ).then((result) => {
        if (result.isConfirmed) {
          this.deleteItemConfirm();
        } else if (result.isDismissed) {
          this.closeDelete();
        }
      });
    },
    /**
     * Metodo que cambia la descripcion del evento, se triggerea cuando se cambia el selector del nombre
     */
    changeDescriptionEvent() {
      if (this.editedAlarm.nombre === this.$t("lModifiedProject"))
        this.editedAlarm.descripcion = this.$t(
          "lDescriptionEventModifiedProject"
        );
      else if (this.editedAlarm.nombre === this.$t("lCreatedProject"))
        this.editedAlarm.descripcion = this.$t(
          "lDescriptionEventCreatedProject"
        );
      else if (this.editedAlarm.nombre === this.$t("lModifiedIA"))
        this.editedAlarm.descripcion = this.$t("lDescriptionEventModifiedIA");
      else
        this.editedAlarm.descripcion = this.$t("lDescriptionEventRejectedIA");
    },
    /**
     * Metodo que cambia el estado de la alarma en la BBDD
     */
    changeEstado(item) {
      //console.log('Estado alarma', item.estado)
      alarmaService
        .updateAlarma(item)
        .then((response) => {
          //console.log(response)
          this.getAlarms(this.filterActive);
          gestionarAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lEditAlert")
          );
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
    /**
     * Cierra el dialogo de guardar/editar un registro
     */
    close() {
      this.tabs = null;
      this.editedAlarm = Object.assign({}, this.defaultAlarm);
      this.editedIndex = -1;
      this.clearValidations();
    },
    /**
     * Cierra el dialogo de eliminar un registro, y resetea las validaciones
     */
    closeDelete() {
      this.editedAlarm = Object.assign({}, this.defaultAlarm);
      this.editedIndex = -1;
      this.clearValidations();
    },
    /**
     * LLama al metodo de eliminar un registro y cierra ese dialogo
     */
    deleteItemConfirm() {
      //console.log(this.editedAlarm)
      this.deleteAlarm();
      this.closeDelete();
    },
    /**
     * Llama al metodo de guardar/editar un registro y cierra ese dialogo
     */
    saveItemConfirm() {
      if (this.validate()) {
        //console.log(this.editedAlarm)
        this.sendAlarm();
        this.close();
        this.closeDialogs();
      }
    },
    editItemConfirm() {
      if (this.validateEdit()) {
        this.sendAlarm();
        this.close();
        this.closeDialogs();
        this.dirtyTextField = false;
      }
    },
    /**
     * Metodo que cerrara todos
     */
    closeDialogs() {
      this.dialogAdd = false;
      this.dialogPeriodicEdit = false;
      this.dialogEventEdit = false;
    },
    /**
     * Llama  al servicio de recoger todos los tipos de proyecto pasandole el filtro correspondiente
     * @param filterActive determina si entran todos los tipos de proyecto o no
     */
    getAlarms(filterActive) {
      alarmaService
        .retrieveAlarmas(filterActive)
        .then((response) => {
          this.elements = response.data;
          //console.log(this.elements)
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

    /**
     * Metodo que llama al servicio de eliminar los tipos de proyecto, mostrando un mensaje si ha ido bien o mal
     */
    deleteAlarm() {
      alarmaService
        .deleteAlarma(this.editedAlarm.idAlarma)
        .then((response) => {
          //console.log(response)
          this.getAlarms(this.filterActive);
          gestionarAvisos(
            "success",
            this.$t("tOkAlert"),
            this.$t("lDeactivateAlert")
          );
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
    /**
     * Metodo que llama al servicio de guardar o ediatr un tipo de proyecto en funcion de si se esstá en la ventana de guardar o de editar
     */
    sendAlarm() {
      this.editedAlarm.fechaInicio = Date.parse(
        this.editedAlarm.fechaInicio + " " + this.editedAlarm.tiempoInicio
      );
      if (this.editedAlarm.idAlarma === -1) {
        alarmaService
          .addAlarma(this.editedAlarm)
          .then((response) => {
            //console.log(response)
            this.getAlarms(this.filterActive);
            gestionarAvisos(
              "success",
              this.$t("tOkAlert"),
              this.$t("lRegisterAlert")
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
        alarmaService
          .updateAlarma(this.editedAlarm)
          .then((response) => {
            //(response)
            this.getAlarms(this.filterActive);
            gestionarAvisos(
              "success",
              this.$t("tOkAlert"),
              this.$t("lEditAlert")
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
      this.close();
    },
    /**
     * Metodo que valida los requisitos al crear una alarma
     * @returns {*}
     */
    validate() {
      return this.editedAlarm.tipoAlarma
        ? this.$refs.formPeriodic.validate()
        : this.$refs.formEvent.validate();
    },
    /**
     * Metodo que valida los requisitos al editar una alarma
     * @return {*}
     */
    validateEdit() {
      return this.editedAlarm.tipoAlarma
        ? this.$refs.formPeriodicEdit.validate()
        : this.$refs.formEventEdit.validate();
    },
    /**
     * Metodo que resetea las validaciones
     * @returns {*}
     */
    clearValidations() {
      //If any of the forms is undefined (not written in yet) we reset it
      if (this.$refs.formPeriodic) this.$refs.formPeriodic.reset();
      if (this.$refs.formEvent) this.$refs.formEvent.reset();
      if (this.$refs.formEventEdit) this.$refs.formEventEdit.reset();
      if (this.$refs.formPeriodicEdit) this.$refs.formPeriodicEdit.reset();
    },
    /**
     * Metodo que si se actualiza el check del filtro se vuelve a llamar al metodo
     */
    toggleFilterCheckbox() {
      this.getAlarms(this.filterActive);
    },
  },
  computed: {
    itemDialogTitle() {
      return this.editedAlarm.tipoAlarma
        ? this.$t("tEditPeriodicAlarm")
        : this.$t("tEditEventAlarm");
    },
    pageTitle() {
      return this.$route.meta.title;
    },
  },
  mounted() {
    this.getAlarms(this.filterActive);
  },
};
</script>
<style>
.switch-estado {
  position: relative;
  top: 10px;
}

.msg-divider {
  padding-left: 12px;
  padding-top: 12px;
}

.mx-3 {
  overflow-x: hidden;
}

@media only screen and (min-width: 580px) and (max-width: 1527px) {
  .switch-estado {
    display: none;
  }
}
</style>
