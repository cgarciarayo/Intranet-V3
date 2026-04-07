<template>
  <div>
    <LoadSpinner :dialogLoadSpinner.sync="dialogLoadSpinner" :message.sync="message"
      :progressColor.sync="progressColor" />
    <dialog-avisos ref="modalDialog" :string="stringAviso" :title="titleAviso" :flag-button-yes-or-no="buttonYesOrNo"
      :icon="icon" :flag-button-cancel-or-reject="buttonAccpetOrReject" :flag-text-area="flagTextArea"
      :text-area-validation="textAreaValidation" :text-area-label="labelTextArea" :persistent="isPersistent" :outside="outside">
    </dialog-avisos>

      <v-card elevation="0" color="background3" class="rounded-xl card-formValidacionIA pa-5 mt-5 mb-10 mx-3">
        <div class="pa-3 pb-8">
          <h2>
            {{
              this.$route.params.id ? this.pageTitle + " " + this.$route.params.id + " - " +
            this.proyectoDTO.proyecto.nombre : "Nuevo Proyecto"
            }}</h2>
        </div>
        <template>
          <v-tabs class="px-16 rounded-lg" v-model="tabs" centered hide-slider background-color="background1" active-class="active-tab">
            <!-- todo: refactorizar, las pestañas se habilitan de forma dinámica y no es necesario un span -->
            <div v-for="(n, i) in tabItems" :key="n" style="height: 100%">
              <v-tooltip :disabled="(i === 0) || (i === 2) || ((i === 3 || i === 5) && disablePlanningAndRenting) || ((i === 1 || i === 4 ||i === 3 || i === 5) && !disablePlanningAndRenting && !isNewProject)"  content-class="custom-tooltip" top>
                <template v-slot:activator="{ on }">
                  <div v-if="!disabledTabs[i]" v-on="on" style="height: 100%">
                    <v-tab class="mr-8" style="height: 100%">
                      {{ n }}
                    </v-tab>
                  </div>
                  <div v-else-if="!nombreValido || rulesComputed || 
                    proyectoDTO.proyecto.nombre === null || !clienteSelected || proyectoDTO.proyecto.lugar === null ||
                    !changeCompany || proyectoDTO.proyecto.idTipoProyecto == null || proyectoDTO.proyecto.idTipoDesarrollo == null ||
                    proyectoDTO.proyecto.idUnidadEjecucion == null || proyectoDTO.proyecto.fechaInicio == null ||
                    proyectoDTO.proyecto.fechaFin == null || proyectoDTO.proyecto.idCiaRC === null || proyectoDTO.proyecto.idTipoGestorDocumental == null ||
                    proyectoDTO.proyecto.idCiaRT === null || proyectoDTO.proyecto.idCiaSegundoRT === null" v-on="on" style="height: 100%">
                    <v-tab class="mr-8" style="height: 100%" :disabled="((i == 1) || (i == 3) || (i == 4) || (i == 5))">
                      {{ n }}
                    </v-tab>
                  </div>
                  <div v-else v-on="on" style="height: 100%">
                    <v-tab class="mr-8" style="height: 100%" :disabled="((i == 1) || (i == 3) || (i == 5))">
                      {{ n }}
                    </v-tab>
                  </div>
                </template>
                <span v-if="((i == 1) || (i == 3) || (i == 5))">{{ $t('lDisabledProposedProjectState') }}</span>
                <span v-if="((i == 4))">{{ $t('lDisabledProposedProjectState2') }}</span>
              </v-tooltip>
            </div>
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
                    <v-col cols="12" md="1" v-if="this.$route.params.id !== undefined">
                      <v-text-field class="text-field-class" outlined v-model="proyectoDTO.proyecto.idProyecto"
                        :label="$t('hPCode')" :placeholder="$t('lRequiredPlaceholder')" append-icon="mdi-numeric"
                        :disabled="this.$route.params.id !== undefined"></v-text-field>
                    </v-col>
                    <!--nombre-->
                    <v-col cols="12" md="5" v-if="this.$route.params.id === undefined">
                      <v-text-field class="text-field-class" outlined v-model="proyectoDTO.proyecto.nombre" 
                        :rules="[rules.val.required, rules.val.notEmptyText, rules.notEndPoint,
                                rules.noSpecialCharacters, rules.reservedNames, rules.maxLength125]"
                        @input="comprobarNombreDebounce"
                        :error="!nombreValido"  
                        :error-messages="!nombreValido ? [$t('e1359')] : []" 
                        append-icon="mdi-account-outline" :disabled="this.$route.params.id !== undefined">
                        <template v-slot:label>
                          <div>
                            {{ $t('lName') }}
                            <span class="red-text">*</span>
                          </div>
                        </template>
                      </v-text-field>
                    </v-col>
                    <v-col cols="12" md="3" v-else>
                      <v-text-field outlined class="text-field-class" v-model="proyectoDTO.proyecto.nombre"
                        :rules="[rules.val.required, rules.val.notEmptyText, rules.noSpecialCharacters, rules.reservedNames, rules.maxLength125]"
                        :label="$t('lName')" :placeholder="$t('lRequiredPlaceholder')" append-icon="mdi-account-outline"
                        :disabled="this.$route.params.id !== undefined">
                      </v-text-field>
                    </v-col>

                    <!--cliente-->
                    <v-col cols="12" md="5" v-if="this.$route.params.id === undefined">
                      <v-text-field outlined class="text-field-class" :value="clienteSelected"
                        :rules="[rules.val.required]" append-icon="mdi-magnify" @click="dialogListaClientes = true"
                        readonly>
                        <template v-slot:label>
                          <div>
                            {{ $t('lClient') }}
                            <span class="red-text">*</span>
                          </div>
                        </template>
                      </v-text-field>
                      <ClientesSelectorWithFrontPagination :dialogListaClientes.sync="dialogListaClientes"
                        :clientSelected.sync="cliente" :singleSelect="true" @cancel="dialogListaClientes = false"
                        @save="saveClienteSelector" class="elevation-2" />
                    </v-col>
                    <v-col cols="12" md="3" v-else>
                      <v-text-field outlined class="text-field-class" :value="clienteSelected"
                        :rules="[rules.val.required]" :label="$t('lClient')" :placeholder="$t('lRequiredPlaceholder')"
                        append-icon="mdi-magnify" @click="dialogListaClientes = true" readonly>
                      </v-text-field>
                      <ClientesSelectorWithFrontPagination :dialogListaClientes.sync="dialogListaClientes"
                        :clientSelected.sync="cliente" :singleSelect="true" @cancel="dialogListaClientes = false"
                        @save="saveClienteSelector" class="elevation-2" />
                    </v-col>
                    <!--estado proyecto-->
                    <v-col cols="12" md="3" v-show="disableEstadoProyecto">
                      <v-autocomplete outlined class="text-field-class" 
                        v-model="proyectoDTO.proyecto.idEstadoProyecto"
                        :items="estadosFiltrados" 
                        :item-text="item => item.nombre"
                        item-value="idEstadoProyecto" 
                        append-icon="mdi-history" 
                        :label="$t('lState')"
                        :placeholder="$t('lRequiredPlaceholder')"
                        :rules="[rules.val.required]">
                      </v-autocomplete>
                    </v-col>
                    <!--Lugar-->
                    <v-col cols="12" md="2">
                      <v-autocomplete outlined class="text-field-class" v-model="proyectoDTO.proyecto.lugar"
                        :items="lugar" append-icon="mdi-map" :rules="[rules.val.required]">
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
                    <v-col cols="12" md="3">
                      <v-text-field outlined class="text-field-class" :value="changeCompany" :rules="[rules.val.required]"
                        append-icon="mdi-city" @click="dialogListaCompanias = true" readonly>
                        <template v-slot:label>
                          <div>
                            {{ $t('lCompany') }}
                            <span class="red-text">*</span>
                          </div>
                        </template>
                      </v-text-field>
                      <company-selector :dialog-lista-companies.sync="dialogListaCompanias"
                        :company-selected.sync="compania" :singleSelect="true" @cancel="dialogListaCompanias = false"
                        @save="saveCompaniaSelector" class="elevation-2">
                      </company-selector>
                    </v-col>
                    <!--Categoría de proyecto-->
                    <v-col cols="12" md="3">
                      <v-autocomplete outlined class="text-field-class" v-model="proyectoDTO.proyecto.idTipoProyecto"
                        :items="tiposProyecto" :item-text="(item) => item.nombre" item-value="idTipoProyecto"
                        :rules="[rules.val.required]">
                        <template v-slot:label>
                          <div>
                            {{ $t('lCategoryProject') }}
                            <span class="red-text">*</span>
                          </div>
                        </template>
                      </v-autocomplete>
                    </v-col>
                    <!--tipo proyecto-->
                    <v-col cols="12" md="3">
                      <v-autocomplete outlined class="text-field-class" v-model="proyectoDTO.proyecto.idTipoDesarrollo"
                        :items="tiposDesarrollo" :item-text="(item) => item.nombre" item-value="idTipoDesarrollo"
                        :rules="[rules.val.required]">
                        <template v-slot:label>
                          <div>
                            {{ $t('lProyectType') }}
                            <span class="red-text">*</span>
                          </div>
                        </template>
                      </v-autocomplete>
                    </v-col>
                    <!--unidad de ejecucion-->
                    <v-col cols="12" md="3">
                      <v-autocomplete outlined class="text-field-class" v-model="proyectoDTO.proyecto.idUnidadEjecucion"
                        :items="unidadesEjecucion" :item-text="(item) => item.nombre" item-value="idUnidadEjecucion"
                        :rules="[rules.val.required]" @change="(value) => getLineasNegocio(value)">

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
                      <v-autocomplete outlined class="text-field-class" v-model="proyectoDTO.proyecto.idLineaNegocio"
                        :items="lineasNegocio" :item-text="(item) => item.lineaNegocio" item-value="idLineaNegocio"
                        :disabled="proyectoDTO.proyecto.idUnidadEjecucion == null">
                        <template v-slot:label>
                          <div>
                            {{ $t('lBL') }}
                          </div>
                        </template>
                      </v-autocomplete>
                    </v-col>
                  </v-row>
                  <v-row>
                    <!--id padre-->
                    <v-col cols="12" md="3">
                      <v-text-field outlined class="text-field-class" :v-model="nombreProyectoPadreCompuesto" 
                        :value="nombreProyectoPadreCompuesto" append-icon="mdi-account-outline" 
                        @click="dialogProyectoSelector = true" readonly>  
                        <template v-slot:label>
                          <div>
                            {{ $t('lDadProyect') }}
                          </div>
                        </template>
                      </v-text-field>
                      <proyecto-selector :dialog-proyecto-selector.sync="dialogProyectoSelector"
                        :proyecto-selected.sync="selectedProyecto" @cancel="dialogProyectoSelector = false"
                        @save="saveProyectoSelector" class="elevation-2" :singleSelection="true" />
                    </v-col>
                    <!--fecha inicio-->
                    <v-col cols="12" md="3">
                      <v-menu class="px-4 ma-4" ref="fechaInicio" v-model="fechaInicioDialog"
                        :close-on-content-click="false" transition="scale-transition" offset-y 
                        min-width="350px">
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field outlined class="text-field-class"
                            :value="setSeparatorToDatePickerDays(proyectoDTO.proyecto.fechaInicio)" persistent-hint
                            append-icon="mdi-calendar-month-outline" @click:append="on.click"
                            :rules="[rules.val.required]" readonly v-bind="attrs" v-on="on">
                            <template v-slot:label>
                              <div>
                                {{ $t('lStartDateShort') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                          </v-text-field>
                        </template>
                        <v-date-picker v-model="proyectoDTO.proyecto.fechaInicio" :min="empleadoAdmin === null ? now : ''"
                          :max="proyectoDTO.proyecto.fechaFin" locale="es-ES" first-day-of-week="1"
                          @input="fechaInicioDialog = false" width="350px"></v-date-picker>
                      </v-menu>
                    </v-col>
                    <!--fecha fin-->
                    <v-col cols="12" md="3">
                      <v-menu class="px-4 ma-4" ref="fechaFin" v-model="fechaFinDialog" :close-on-content-click="false"
                        transition="scale-transition" min-width="350px" offset-y>
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field outlined class="text-field-class"
                            :value="setSeparatorToDatePickerDays(proyectoDTO.proyecto.fechaFin)" persistent-hint
                            append-icon="mdi-calendar-month-outline" @click:append="on.click" readonly 
                            :rules="[rules.val.required]" v-bind="attrs" v-on="on">
                            <template v-slot:label>
                              <div>
                                {{ $t('lEndDate') }}
                                <span class="red-text">*</span>
                              </div>
                            </template>
                          </v-text-field>
                        </template>
                        <v-date-picker v-model="proyectoDTO.proyecto.fechaFin" locale="es-ES"
                          :min="proyectoDTO.proyecto.fechaInicio === null ? now : proyectoDTO.proyecto.fechaInicio"
                          @input="fechaFinDialog = false" width="350px" first-day-of-week="1"></v-date-picker>
                      </v-menu>
                    </v-col>
                  </v-row>
                  <v-row>
                    <!--Checkbox fecha garantia-->
                    <v-col cols="12" md="3">
                      <v-checkbox v-model="enabledFechaGarantia" :label="$t('Existe Garantía')" @change="toggleFilterCheckbox"
                        :disabled="((flagFinalMonth && !filterFinalMonth) || (flagFinalDate && !filterFinalDate))"
                        class="pt-0 mt-0 ml-0">
                      </v-checkbox>
                    </v-col>
                    <!--fecha garantia-->
                    <v-col cols="12" md="3">
                      <v-menu class="px-4 ma-4" ref="fechaGarantia" v-model="fechaGarantiaDialog"
                        :close-on-content-click="false" :nude-right="40" transition="scale-transition" offset-y
                        min-width="350px">
                        <template v-slot:activator="{ on, attrs }">
                          <v-text-field outlined class="text-field-class"
                            :value="setSeparatorToDatePickerDays(proyectoDTO.proyecto.fechaGarantia)"
                            :label="$t('lWarrantyDate')" persistent-hint append-icon="mdi-calendar-month-outline"
                            @click:append="on.click" readonly clearable v-bind="attrs" v-on="on"
                            :rules="proyectoDTO.proyecto.idEstadoProyecto === 351 ? [rules.val.required] : []"
                            :disabled="!enabledFechaGarantia"
                            @click:clear="clearFechaGarantia"></v-text-field>
                        </template>
                        <v-date-picker v-model="proyectoDTO.proyecto.fechaGarantia" locale="es-ES"
                          :min="fechaMinima" @input="fechaGarantiaDialog = false" width="350px"
                          first-day-of-week="1"></v-date-picker>
                      </v-menu>
                    </v-col>
                  </v-row>
                  <v-row>
                    <!--fecha kick off -->
                    <v-col cols="12" md="3">
                      <v-row>
                        <v-col cols="12" md="10">
                          <v-menu class="px-4 ma-4" ref="fechaArranqueProyecto" v-model="fechaArranqueProyectoDialog"
                            :close-on-content-click="false" :nude-right="40" transition="scale-transition" offset-y
                            min-width="350px">
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field outlined class="text-field-class"
                                :value="setSeparatorToDatePickerDays(proyectoDTO.proyecto.fechaArranqueProyecto)"
                                :label="$t('lKickOffDate')" persistent-hint append-icon="mdi-calendar-month-outline"
                                @click:append="on.click" readonly clearable v-bind="attrs" v-on="on"
                                :rules="proyectoDTO.proyecto.idEstadoProyecto === 6 ? [rules.val.required] : []" 
                                @click:clear="clearFechaArranqueProyecto"></v-text-field>
                            </template>
                            <v-date-picker v-model="proyectoDTO.proyecto.fechaArranqueProyecto"
                              :min="nextDay(proyectoDTO.proyecto.fechaInicio)" :max="proyectoDTO.proyecto.fechaFin"
                              locale="es-ES" first-day-of-week="1" @input="fechaArranqueProyectoDialog = false"
                              width="350px"></v-date-picker>
                          </v-menu>
                        </v-col>
                        <v-col cols="12" md="1">
                          <v-tooltip bottom>
                            <template #activator="{ on, attrs }">
                              <v-btn icon x-small @click="confirmarValidate(item)" v-bind="attrs" v-on="on">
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
                      <v-autocomplete outlined class="text-field-class"
                        v-model="proyectoDTO.proyecto.idTipoGestorDocumental" :items="tiposGestionDocumental"
                        :item-text="(item) => item.descripcion" item-value="idTipoGestorDocumental"
                        :rules="[rules.val.required]">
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
                      <v-textarea outlined class="text-field-class" v-model="proyectoDTO.proyecto.observaciones"
                        :label="$t('lDescription')" :counter="300"
                        :rules="proyectoDTO.proyecto.idEstadoProyecto === 6 ? [rules.val.required] : []"
                        rows="1"></v-textarea>
                    </v-col>
                  </v-row>
                </div>
                <div v-if="sonProject.length !== 0">
                  <!-- Tabla informativa de proyectos hijos -->
                  <v-row class="mx-3 my-3">
                    <h3 class="ml-4">{{ $t('lSonProjects') }}</h3>
                  </v-row>

                  <v-row class="my-3 mx-3">
                    <componente-tabla :headers="headersSons" :elements="sonProject" style="width: 100% !important;">
                    </componente-tabla>
                  </v-row>
                </div>
              </v-card>
            </v-tab-item>
            <!-- Pestaña de Planning-->
            <v-tab-item v-if="showRent">
              <planning :key="rentabilidadKey" :masPresupuesto="masPresupuesto"
                @actualizarMasPresupuesto="actualizarMasPresupuesto" @showMoreBudget="showMoreBudget" ref="planning"
                class="rounded-xl" :tab-item-planning="true" :proyecto="proyectoDTO" @addPresupuesto="addPresupuesto"
                @avance-over-100="avanceOver100Local = $event"
              />
              <p>
                <v-row>
                  <v-col cols="auto" class="ml-4"><span class="font-weight-bold">{{ $t('tNote') }}: </span>{{
                    $t('lMessageRentabilidad') }}
                  </v-col>
                </v-row>
              </p>
            </v-tab-item>
            <!-- Pestaña de Responsables-->
            <v-tab-item>
              <v-card flat class="rounded-xl" color="background3">
                <v-row class="d-flex mx-3 my-3">
                  <!--Responsable Comercial-->
                  <v-col cols="12" md="4">
                    <v-autocomplete outlined class="text-field-class" v-model="proyectoDTO.proyecto.idCiaRC"
                      :items="responsablesComerciales"
                      :item-text="item => item.idCiaEmpleado + ' - ' + item.nombre + ' ' + item.primerApellido + ' ' + item.segundoApellido"
                      item-value="idCiaEmpleado" clearable :rules="[rules.val.required]"
                      :disabled="roleEmpleado === 'R' || (roleEmpleado === 'RP' && menuRC) || (roleEmpleado === 'AR' && menuRC)
                      || (roleEmpleado === 'ARP' && menuRC) || 
                      (roleEmpleado === 'P' && !creatingProject)|| (roleEmpleado === 'RP' && menuPL && !creatingProject) || (roleEmpleado === 'AP' && menuPL && !creatingProject)
                      || (roleEmpleado === 'ARP' && menuPL && !creatingProject)">                      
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
                    <v-autocomplete outlined class="text-field-class" v-model="proyectoDTO.proyecto.idCiaRT"
                      :items="responsablesTecnicos"
                      :item-text="item => item.idCiaEmpleado + ' - ' + item.nombre + ' ' + item.primerApellido + ' ' + item.segundoApellido"
                      item-value="idCiaEmpleado" clearable :rules="[rules.val.required]" @change="selectRT"
                      :disabled="roleEmpleado === 'P' || (roleEmpleado === 'RP' && menuPL) || (roleEmpleado === 'AP' && menuPL)
                      || (roleEmpleado === 'ARP' && menuPL)">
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
                    <v-autocomplete outlined class="text-field-class" v-model="proyectoDTO.proyecto.idCiaSegundoRT"
                      :items="proyectoDTO.empleadosEquipo"
                      :item-text="item => item.idCiaEmpleado + ' - ' + item.nombre + ' ' + item.primerApellido + ' ' + item.segundoApellido"
                      item-value="idCiaEmpleado" clearable :rules="[rules.val.required]" :label="$t('lRoleFilter1')"
                     >
                      <template v-slot:label>
                        <div>
                          {{ $t('lRoleFilter1') }}
                          <span class="red-text">*</span>
                        </div>
                      </template>        
                    </v-autocomplete>

                  </v-col>
                  <v-col cols="12" md="1">
                    <v-tooltip bottom>
                      <template #activator="{ on, attrs }">

                        <v-btn icon x-small @click="confirmarValidate(item)" v-bind="attrs" v-on="on">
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
                  <v-btn right color="primary" @click="validatorDialog = true" class="mr-3">
                    {{ $t("bAddValidators") }}
                  </v-btn>
                </v-row>

                <!--Tabla Validadores-->
                <v-dialog v-model="validatorDialog" persistent max-width="70%" hide-overlay
                  transition="dialog-bottom-transition" @click:outside="cancelValidators">
                  <v-card class="pa-10" color="background3">
                    <v-row class="pb-4">
                      <h2 class="ml-3">{{ $t("tValidators") }}</h2>
                    </v-row>
                    <v-row>
                      <v-col cols="12">
                        <v-text-field outlined class="text-field-class" v-model="validatorSearch"
                          append-icon="mdi-magnify" :label="$t('lFilterCiaCode')" single-line hide-details></v-text-field>
                      </v-col>
                    </v-row>
                    <componente-tabla-selecable ref="componenteTablaSelecable" :headers="headers" :elements="filteredValidators" :selection="false"
                      :item-key="itemKey" :selected-elements="validatorsSelected" @saveObjects="saveVal">
                    </componente-tabla-selecable>
                    <v-row class="mt-4 mr-1 justificacion-botonera">
                      <v-btn color="primary" class="mr-2" @click="saveValidators">
                        {{ $t("ttAdd") }}
                      </v-btn>
                      <v-btn :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }"
                        @click="cancelValidators">
                        {{ $t("bCancel") }}
                      </v-btn>
                    </v-row>
                  </v-card>
                </v-dialog>
                <v-row class="my-3">
                  <v-col cols="12">
                    <componente-tabla v-if="proyectoDTO.validadores.length !== 0" :headers="validatorsHeaders"
                      :elements="proyectoDTO.validadores" :no-data-text="$t('tNoValidatorsAssigned')"
                      :call-delete="deleteValidator" :flag-validadores-y-equipo="true">
                    </componente-tabla>
                  </v-col>
                </v-row>
              </v-card>
            </v-tab-item>
            <!--Pestaña de Equipo de Trabajo-->
            <v-tab-item>
              <v-card flat class="rounded-xl" color="background3">
                <v-row class="mx-3 mt-5 mb-3 d-flex justify-space-between">
                  <h3 class="ml-3">{{ $t("tWorkTeam") }}</h3>
                  <v-btn class="mr-3" right color="primary" @click="exportarEquipoTrabajo">{{ $t("bExportTeam") }}
                  </v-btn>
                  <v-btn class="mr-3" right color="primary" @click="workTeamDialog = true">{{ $t("bAddWorkTeam") }}
                  </v-btn>
                </v-row>
                <v-dialog v-model="workTeamDialog" persistent hide-overlay max-width="70%"
                  @click:outside="cancelWorkTeam">
                  <v-card class="pa-10" color="background3">
                    <v-row class="pb-6">
                      <h2 class="ml-3">{{ $t("tWorkTeam") }}</h2>
                    </v-row>
                    <v-form ref="formWorkTeam">
                      <v-row>
                        <v-col>
                          <v-text-field outlined class="text-field-class" v-model="workTeamSearch"
                            append-icon="mdi-magnify" :label="$t('lFilterCiaCode')" single-line
                            hide-details></v-text-field>
                        </v-col>
                        <!-- Porcentaje de dedicación del empleado al proyecto  -->
                        <v-col>
                          <v-text-field outlined class="text-field-class" v-model="dedicationPorcentage"
                            append-icon="mdi-percent" @keypress="onlyForCurrency($event, dedicationPorcentage)"
                            :rules="[rules.val.requiredAndLessThan101]">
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
                          <v-menu class="px-4 ma-4" ref="fechaInicio" v-model="fechaInicioEmDialog"
                            :close-on-content-click="false" :nude-right="40" transition="scale-transition" offset-y
                            min-width="350px">
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field outlined class="text-field-class"
                                :value="setSeparatorToDatePickerDays(fechaInicioEm)" append-icon="mdi-calendar"
                                @click:append="on.click" readonly clearable :rules="[rules.val.required]" v-bind="attrs" v-on="on">
                                <template v-slot:label>
                                  <div>
                                    {{ $t('lStartDateShort') }}
                                    <span class="red-text">*</span>
                                  </div>
                                </template>
                              </v-text-field>
                            </template>
                            <v-date-picker v-model="fechaInicioEm"
                              :min="minFechaInicioEmpleado"
                              :max="fechaFinEm && fechaFinEm < (proyectoDTO.proyecto.fechaGarantia || proyectoDTO.proyecto.fechaFin)
                                  ? fechaFinEm
                                  : (proyectoDTO.proyecto.fechaGarantia || proyectoDTO.proyecto.fechaFin)"
                              width="350px" locale="es-ES" first-day-of-week="1" @input="fechaInicioEmDialog = false"></v-date-picker>
                          </v-menu>
                        </v-col>
                        <!-- fecha fin empleado -->
                        <v-col cols="12" sm="3" md="3">
                          <v-menu ref="fechaFin" v-model="fechaFinEmDialog" :close-on-content-click="false"
                            :nude-right="40" transition="scale-transition" offset-y 
                            min-width="350px">
                            <template v-slot:activator="{ on, attrs }">
                              <v-text-field outlined class="text-field-class"
                                :value="setSeparatorToDatePickerDays(fechaFinEm)" append-icon="mdi-calendar"
                                @click:append="on.click" readonly :rules="[rules.val.required]" v-bind="attrs" v-on="on">
                                <template v-slot:label>
                                  <div>
                                    {{ $t('lEndDate') }}
                                    <span class="red-text">*</span>
                                  </div>
                                </template>
                              </v-text-field>
                            </template>
                            <v-date-picker v-model="fechaFinEm" locale="es-ES"
                              :min="fechaInicioEm !== null ? fechaInicioEm : now"
                              :max="proyectoDTO.proyecto.fechaGarantia !== null ? proyectoDTO.proyecto.fechaGarantia : proyectoDTO.proyecto.fechaFin"
                              width="350px" first-day-of-week="1" @input="fechaFinEmDialog = false"></v-date-picker>
                          </v-menu>
                        </v-col>
                      </v-row>
                    </v-form>
                    <componente-tabla-selecable ref="componenteTablaSelecableWorkTeam" :headers="headers"
                      :elements="filteredWorkTeam" :item-key="itemKey" :selection="false"
                      :selected-elements="listaEquipoSeleccionado" @saveObjects="saveEquipo">
                    </componente-tabla-selecable>
                    <v-row class="mt-4 mr-1 justificacion-botonera">
                      <v-btn color="primary" class="mr-2" @click="saveWorkTeam" :disabled="!this.dedicationPorcentage || !this.fechaInicioEm || !this.fechaFinEm">
                        {{ $t("ttAdd") }}
                      </v-btn>
                      <v-btn :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }" @click="cancelWorkTeam">
                        {{ $t("bCancel") }}
                      </v-btn>
                    </v-row>
                  </v-card>
                </v-dialog>
                <v-row class="my-3">
                  <v-col cols="12">
                    <componente-tabla v-if="proyectoDTO.empleadosEquipo.length !== 0" :headers="workTeamHeaders"
                      :elements="proyectoDTO.empleadosEquipo"
                      :call-edit="!this.empleadoPL && !this.empleadoAdmin && !this.empleadoRC ? null : editEmployeeWorkTeam" :call-delete="deleteWorkTeam"
                      :key="componentKey" :flag-validadores-y-equipo="true">
                    </componente-tabla>
                  </v-col>
                </v-row>
                <v-dialog content-class="rounded-xl" v-model="dialogEditEmployeeWorkTeam" persistent max-width="1000px"
                  @click:outside="cancelEditEmpleadoEquipo">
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
                              <v-text-field outlined class="text-field-class" v-model="dedicationPorcentageEdit"
                                :label="$t('lDedicationPercentage')"
                                :rules="[rules.val.required, rules.dedicationPorcentage, rules.val.numerico]"></v-text-field>
                            </v-col>
                            <!-- fecha inicio empleado -->
                            <v-col cols="12" sm="4" md="4">
                              <v-menu class="px-4 ma-4" v-model="fechaInicioEmDialogEdit" :close-on-content-click="false"
                                :nude-right="40" transition="scale-transition" offset-y 
                                min-width="350px">
                                <template v-slot:activator="{ on, attrs }">
                                  <v-text-field outlined class="text-field-class"
                                    :value="setSeparatorToDatePickerDays(fechaInicioEmEdit)" :label="$t('lStartDateShort')"
                                    append-icon="mdi-calendar" @click:append="on.click" readonly
                                    :rules="[rules.val.required]" v-bind="attrs" v-on="on"></v-text-field>
                                </template>
                                <v-date-picker v-model="fechaInicioEmEdit"
                                  :min="proyectoDTO.proyecto.fechaInicio === null ? now : proyectoDTO.proyecto.fechaInicio"
                                  :max="fechaFinEmEdit && fechaFinEmEdit < (proyectoDTO.proyecto.fechaGarantia || proyectoDTO.proyecto.fechaFin)
                                      ? fechaFinEmEdit
                                      : (proyectoDTO.proyecto.fechaGarantia || proyectoDTO.proyecto.fechaFin)"
                                  @input="fechaInicioEmDialogEdit = false"></v-date-picker>
                              </v-menu>
                            </v-col>
                            <!-- fecha fin empleado -->
                            <v-col cols="12" sm="4" md="4">
                              <v-menu v-model="fechaFinEmDialogEdit" :close-on-content-click="false" :nude-right="40"
                                transition="scale-transition" offset-y 
                                min-width="350px">
                                <template v-slot:activator="{ on, attrs }">
                                  <v-text-field outlined class="text-field-class"
                                    :value="setSeparatorToDatePickerDays(fechaFinEmEdit)" :label="$t('lEndDate')"
                                    append-icon="mdi-calendar" @click:append="on.click" readonly v-bind="attrs"
                                    v-on="on"></v-text-field>
                                </template>
                                <v-date-picker v-model="fechaFinEmEdit" locale="es-ES"
                                  :min="fechaInicioEmEdit !== null ? fechaInicioEmEdit : proyectoDTO.proyecto.fechaInicio"
                                  :max="proyectoDTO.proyecto.fechaGarantia !== null ? proyectoDTO.proyecto.fechaGarantia : proyectoDTO.proyecto.fechaFin"
                                  width="350px" @input="fechaFinEmDialogEdit = false"></v-date-picker>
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
                          <v-btn :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }"
                            @click="cancelEditEmpleadoEquipo">
                            {{ $t("bCancel") }}
                          </v-btn>
                        </v-row>
                      </v-card-actions>
                    </v-container>
                  </v-card>
                </v-dialog>
              </v-card>
            </v-tab-item>
            <!-- Pestaña de Rentabilidad-->
            <v-tab-item v-if="showRent">
              <rentabilidad :key="rentabilidadKey" :masPresupuesto="masPresupuesto"
                @actualizarMasPresupuesto="actualizarMasPresupuesto" @showMoreBudget="showMoreBudget" ref="rentabilidad"
                class="rounded-xl" :tab-item-rentabilidad="true" :proyecto="proyectoDTO"
                @addPresupuesto="addPresupuesto" />
              <p>
                <v-row>
                  <v-col cols="auto" class="ml-4"><span class="font-weight-bold">{{ $t('tNote') }}: </span>{{
                    $t('lMessageRentabilidad') }}
                  </v-col>
                </v-row>
              </p>
            </v-tab-item>
            <!-- Pestaña de Documentación-->
            <v-tab-item>
              <v-card flat class="rounded-xl" color="background3">
                <v-row class="mx-3 my-3 d-flex justify-space-between">
                  <h3 class="ml-3">{{ $t("tOffers") }}</h3>
                  <v-btn
                    :disabled="proyectoDTO.proyecto.idEstadoProyecto === 6 && getOffers().length > 0 && !masPresupuesto && !showMoreBudgetOptions"
                    class="mr-3" right color="primary" @click="altaOferta">{{ $t("bAddOffert") }}
                  </v-btn>
                </v-row>
                 <!--Dialogo Oferta-->
                <v-dialog v-model="offerDialog" ref="offerDialog" persistent max-width="1000px"
                  @click:outside="closeOffer()">
                  <v-form ref="formOffer">
                    <v-card tile color="background3" class="pa-3">
                      <h2 class="ml-6 pt-3">{{ $t("tOffers") }}</h2>
                      <v-card-text>
                        <v-container>
                          <v-row>
                            <v-col cols="12" md="4">
                              <v-text-field outlined class="text-field-class mr-4" v-model="numeroVersion
                                " :label="$t('lVersion')" @keypress="onlyForCurrencyMenos($event, numeroVersion)"
                                :placeholder="$t('lRequiredPlaceholder')"
                                :rules="[
                                  rules.val.required,
                                  rules.val.noNegativeValue,
                                ]" type="number" min="0">
                                <template v-slot:label>
                                  <div>
                                    {{ $t('lVersion') }}
                                    <span class="red-text">*</span>
                                  </div>
                                </template>
                              </v-text-field>
                            </v-col>
                            <v-col cols="12" md="4">
                              <v-text-field outlined class="text-field-class mr-4" v-model="numeroRevision
                                " :label="$t('lRevision')" @keypress="onlyForCurrencyMenos($event, numeroRevision)"
                                :placeholder="$t('lRequiredPlaceholder')"
                                :rules="[
                                  rules.val.required,
                                  rules.val.noNegativeValue,
                                ]" type="number" min="0">
                                <template v-slot:label>
                                  <div>
                                    {{ $t('lRevision') }}
                                    <span class="red-text">*</span>
                                  </div>
                                </template>

                              </v-text-field>
                            </v-col>
                            <v-col cols="12" md="4">
                              <v-autocomplete outlined class="text-field-class" v-model="estadoOferta" return-object
                                :items="offersStatus" :item-text="(item) => item.nombre.toString()" :label="$t('lState')"
                                :placeholder="$t('lRequiredPlaceholder')" :rules="[rules.val.required]">
                                <template v-slot:label>
                                  <div>
                                    {{ $t('lState') }}
                                    <span class="red-text">*</span>
                                  </div>
                                </template>
                              </v-autocomplete>
                            </v-col>
                          </v-row>
                          <v-row>
                            <v-col cols="12" md="6">
                              <v-file-input @change="getOfferFileName" outlined class="text-field-class adjuntar"
                                :value="currentOfferFile"
                                :placeholder="$t('lRequiredPlaceholder')"
                                :rules="[rules.val.required, rules.noSpecialCharactersFilename, rules.reservedFilenames, rules.maxLength100, rules.allowedOfferFileType]"
                                :label="$t('lFile')">
                                <template v-slot:label>
                                  <div>
                                    {{ $t('lFile') }}
                                    <span class="red-text">*</span>
                                  </div>
                                </template>
                              </v-file-input>
                            </v-col>
                            <v-col cols="12" md="6">
                              <v-text-field :value="autorOferta" class="text-field-class" outlined readonly
                                :label="$t('lAuthor')" clearable append-icon="mdi-magnify"
                                @click="dialogEmpleadoSelector = true" @click:clear="
                                  selectedEmpleado = null ,autorOferta=null;
                                ">
                              </v-text-field>
                            </v-col>
                          </v-row>
                          <empleado-selector ref="employeesSelector" :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                            :empleadoSelected.sync="selectedEmpleado" :singleSelection="true" :flag-all-employees="true"
                            @cancel="dialogEmpleadoSelector = false" @save="saveEmpleadoSelector" class="elevation-2">
                          </empleado-selector>
                        </v-container>
                      </v-card-text>
                      <v-card-actions class="mb-5">
                        <v-row class="d-flex justificacion-botonera mr-5">
                          <v-btn class="mr-2" color="primary" @click="selectedEmpleado = null; !setChanges ? saveOffer()
                            : createOffer()" :disabled="!this.numeroRevision || !this.numeroVersion || !this.estadoOferta ||
                            !this.urlOffer || !this.validFilename || !this.reservedFilename || !this.maxLength100 ||
                            this.numeroRevision > 100 || this.numeroVersion > 100 || !this.allowedOfferFileType">
                            {{ $t("bSave") }}
                          </v-btn>
                          <v-btn :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }"
                            @click="closeOffer()">
                            {{ $t("bCancel") }}
                          </v-btn>
                        </v-row>
                      </v-card-actions>
                    </v-card>
                  </v-form>
                </v-dialog>
                <v-row class="my-3">
                  <v-col cols="12">
                    <componente-tabla :headers="offersHeader" :elements="offers" :page.sync="page"
                      @page-count="pageCount = $event" @downloadOfferEvent="getOfferFromLocal"
                      :items-per-page="itemsPerPage" :call-edit="editOffer" :call-delete="confirmDeleteOffer"
                      :call-active-item="activateOffers" :flag-ofertas="true">
                    </componente-tabla>
                  </v-col>
                </v-row>

                <v-row class="mx-3 my-3 mt-5 d-flex justify-space-between">
                  <h3 class="ml-3">{{ $t("tOrders") }}</h3>
                  <v-btn class="mr-3" right color="primary" @click="altaPedido"
                    :disabled="proyectoDTO.proyecto.idEstadoProyecto === 6 && (this.orders != null && this.orders.length > 0) || getOffers() <= 0">
                    {{ $t("bAddOrder") }}
                  </v-btn>
                </v-row>
                <!--Dialogo Pedido-->
                <v-dialog v-model="ordersDialog" persistent max-width="1130px"
                  @click:outside="ordersDialog = false; $refs.formOrder.reset();">
                  <v-form ref="formOrder">
                    <v-card tile color="background3" class="pa-4">
                      <v-row class="mx-3 my-3">
                        <h3 class="ml-2 mb-3">{{
                          $t("tOrders")
                        }}</h3>
                      </v-row>
                      <v-container>
                        <v-file-input @change="getOrderFileName" outlined class="text-field-class"
                          :value="currentOrderFile"
                          :placeholder="$t('lRequiredPlaceholder')"
                          :rules="[rules.val.required, rules.noSpecialCharactersFilename, rules.reservedFilenames, rules.maxLength100, rules.allowedOfferFileType]"
                          :label="$t('lFile')">
                          <template v-slot:label>
                                  <div>
                                    {{ $t('lFile') }}
                                    <span class="red-text">*</span>
                                  </div>
                                </template>
                        
                        </v-file-input>
                      </v-container>
                      <v-row class="mr-3 mb-3 justificacion-botonera">
                        <v-btn class="mr-2" color="primary" @click="
                          !setChanges
                            ? saveOrder()
                            : createOrder()
                          "
                          :disabled="!this.uriOrder || !this.validFilename || !this.reservedFilename || !this.maxLength100 || !this.allowedOfferFileType">
                          {{ $t("bSave") }}
                        </v-btn>
                        <v-btn :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }" @click="
                          ordersDialog = false;
                        $refs.formOrder.reset();
                        ">
                          {{ $t("bCancel") }}
                        </v-btn>
                      </v-row>
                    </v-card>
                  </v-form>
                </v-dialog>
                <v-row class="full-width">
                  <v-col cols="12">
                    <componente-tabla :headers="ordersHeaders" :elements="orders" :page.sync="page"
                      @downloadOrderEvent="getOrderFromLocal" @page-count="pageCount = $event"
                      :items-per-page="itemsPerPage" :call-edit="editOrder" :call-delete="confirmDeleteOrder"
                      :call-active-item="activateItem" :flag-pedidos="true">
                    </componente-tabla>
                  </v-col>
                </v-row>
              </v-card>
            </v-tab-item>
          </v-form>
        </v-tabs-items>
        <v-row>
          <v-col class="my-3">
            <v-btn  :class="['ml-6', { btn_selector_light: !isDark, btn_selector_dark: isDark }]" @click="volver">
              {{ $t("bReturn") }}
            </v-btn>
          </v-col>
          <v-col class="justificacion-botonera mr-6 my-3">
              <v-btn 
                left 
                class="mr-3" 
                color="primary" 
                @click="saveCreateProyect"
                :disabled="
                  proyectoDTO.proyecto.nombre === null ||
                  !clienteSelected ||
                  proyectoDTO.proyecto.lugar === null ||
                  !changeCompany ||
                  proyectoDTO.proyecto.idTipoProyecto == null ||
                  proyectoDTO.proyecto.idTipoDesarrollo == null ||
                  proyectoDTO.proyecto.idUnidadEjecucion == null ||
                  proyectoDTO.proyecto.fechaInicio == null ||
                  proyectoDTO.proyecto.fechaFin == null ||
                  proyectoDTO.proyecto.idCiaRC === null ||
                  proyectoDTO.proyecto.idTipoGestorDocumental == null ||
                  proyectoDTO.proyecto.idCiaRT === null ||
                  proyectoDTO.proyecto.idCiaSegundoRT === null ||
                  (showMoreBudgetOptions && (disabledSaveOffer || disabledSaveOrder)) ||
                  !nombreValido ||
                  rulesComputed"
              >
                {{ $t("bSave") }}
              </v-btn>
            <v-btn right :class="{ btn_selector_light: !isDark, btn_selector_dark: isDark }" @click="cancel">
              {{ $t("bCancel") }}
            </v-btn>
          </v-col>
        </v-row>
        <v-row v-if="proyectoDTO.proyecto.nombre === null || !clienteSelected || proyectoDTO.proyecto.lugar === null ||
                !changeCompany || proyectoDTO.proyecto.idTipoProyecto == null || proyectoDTO.proyecto.idTipoDesarrollo == null ||
                proyectoDTO.proyecto.idUnidadEjecucion == null || proyectoDTO.proyecto.fechaInicio == null ||
                proyectoDTO.proyecto.fechaFin == null || proyectoDTO.proyecto.idCiaRC === null || proyectoDTO.proyecto.idTipoGestorDocumental == null ||
                proyectoDTO.proyecto.idCiaRT === null || proyectoDTO.proyecto.idCiaSegundoRT === null">
          <v-col cols="5"></v-col>
          <v-col>            
            <span style="color: red">Se deben de cumplimentar los campos de los apartados "Responsables" y "Datos del Proyecto" *</span>
          </v-col>
        </v-row>
      </v-card>
  </div>
</template>

<script>
import { proyectoService } from '@/services/proyectos/proyecto.service'
import dialogAvisos from "@/components/Avisos/Dialog";
import { lineasNegocioService } from '@/services/mantenimiento/lineasNegocio.service'
import { imputacionesHorasService } from '@/services/ia/imputacionesHoras.service'
import validations from '@/mixins/validations'
import companySelector from "@/components/Selectores/CompaniaSelector";
import { unidadesEjecucionService } from "@/services/mantenimiento/unidadEjecucion.service";
import { estadosProyectoService } from "@/services/mantenimiento/estadosProyecto.service";
import { empleadosService } from "@/services/mantenimiento/empleados.service";
import { tiposProyectosService } from "@/services/mantenimiento/tipoProyectos.service";
import { tipoDesarrolloService } from "@/services/mantenimiento/tiposDesarrollo.service";
import { rolesService } from "@/services/mantenimiento/roles.service";
import { estadosOfertaService } from "@/services/mantenimiento/estadosOferta.service";
import { ofertasService } from "@/services/mantenimiento/ofertas.service";
import { pedidosService } from "@/services/mantenimiento/pedidos.service";
import { tipoGestorDocumentacionService } from "@/services/mantenimiento/tiposGestorDocumentacion.service";
import rentabilidad from "@/components/Proyectos/RentabilidadTab";
import planning from "@/components/Proyectos/PlanningTab";
import EmpleadoSelector from "@/components/Selectores/EmpleadoSelector";
import ClientesSelectorWithFrontPagination from "@/components/Selectores/ClientesSelectorWithFrontPagination"
import proyectoSelector from "@/components/Selectores/ProyectoSelector";
import LoadSpinner from "@/components/LoadSpinner";
import { companiaService } from '@/services/mantenimiento/compania.service.js';
import dateFormatting from "../../mixins/dateFormatting";
import ComponenteTablaSelecable from '@/components/ComponenteTablaSelecable.vue';
import ComponenteTabla from '@/components/ComponenteTabla.vue';
import { consultasRentabilidadService } from "@/services/proyectos/consultasRentabilidad.service";
import numberHandlers from "@/mixins/numberHandlers";
import * as path from "path";

const PROPUESTA = 3;
const PEDIDO = 6;
const ACUERDO = 4;

const originView = "Proyecto";
export default {
  name: "Proyecto",
  mixins: [numberHandlers, dateFormatting],
  components: {
    EmpleadoSelector,
    rentabilidad,
    planning,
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
      allowedOfferFileType: false,
      avanceOver100Local: false,
      editedItemData: {},
      empleadoEditData: [],
      planningVacia:false,
      nombreValido: true,
      fechasImputacionesValidas: false, 
      sumaOfertaValida: true, 
      responseValores: false,
      responseValoresEjecuciones: false,
      editProyecto: false,
      tieneValorOferta: false,
      enabledFechaGarantia: false,
      estadoAnterior: '',
      accedePrimeraVez: true,
      seHaGuardado: false,
      margin_left: "ml-3",
      masPresupuesto: false,
      showMoreBudgetOptions: false,
      flagFinalMonth: false,
      flagFinalDate: false,
      filterFinalMonth: false,
      filterFinalDate: false,
      disabledSaveOffer: true,
      disabledSaveOrder: true,
      rentabilidadKey: 0,
      //Avisos
      stringAviso: '',
      titleAviso: '',
      icon: '',
      outside: false,
      buttonYesOrNo: false,
      labelTextArea: '',
      flagTextArea: false,
      textAreaValidation: '',
      isPersistent: false,
      buttonAccpetOrReject: false,
      numDaysTeamWork: null,
      //footer
      page: 1,
      pageCount: 0,
      itemsPerPage: 10,
      // Variables spinner
      dialogLoadSpinner: false,
      message: null,
      progressColor: "blue",

      fechaInicioOriginal: null,
      fechaFinOriginal: null,
      valorOferta: 0,
      rentabilidadInicial: 0,
      RC_inicial: null,
      itemKey: 'idCiaEmpleado',
      tabs: null,
      disabledTabs: [false, false, false, false, false],
      creatingProject: false,
      now: null,
      empleadoAdmin: null,
      empleadoPL: null,
      empleadoRC: null,
      menuRC: null,
      menuPL: null,
      menuAD: null,
      roleEmpleado: null,
      nombreEmpleadoLoggin: null,
      userLogging: null,
      editandoProyecto: false,
      tabItems: [
        this.$t("tProyectData"),
        this.$t("tPlanning"),
        this.$t("tResponsible"),
        this.$t("tProyectWorkTeam"),
        this.$t("tfollowUp"),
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

        /********************************************************************
         * Modificación: se comprueba que el número no empiece por cero y   *
         * que esté entre 0 y 100.                                          *
         ********************************************************************/
        dedicationPorcentage: (value) => {
          if(/^(0\d+\d)$/.test(value))
          {
            return (this.$t('lNumeroSinCeroIzquierda'));
          }  
          else
          {
            return (
              value >= 1 && value <= 100 || this.$t('lBiggerThan0LessThan100')
            )
          }
        },
        valorEntero: (value) => {
          if (/[.,]/.test(value)) {
            return this.$t('lNumeroEntero');
          }
        },

        //Valida que el texto no acabe en punto
        notEndPoint: (value) => {
          if (value == null || value.trim() === "") {
            this.validName = false;
          } else {
            // Comprobar que no termine con un punto
            this.validName = (!/\.$/.test(value.trim()));
          }
          return (
            this.validName || this.$t("lNotEndPoint")
          );
        },

        //Valida que no se inicie ni se finalice con un espacio
        noStartAndEndSpaces: (value) => {
          this.validName = value != null && (/^(?!\s).*(?<!\s)$/).test(value);
          return (
            this.validName || this.$t("lNoStartAndEndSpaces")
          );
        },

        //Valida que no se introduuzcan caracteres especiales
        /*noSpecialCharacters: (value) => {
          this.validName = value != null && (/^[a-zA-Z0-9\s.ñ]+$/i).test(value);
          return (
            this.validName || this.$t("lNoSpecialCharactersSimple")
          );
        },*/

        /***************************************************************************
         * Modificación: se ha editado la función para los caracteres especiales   *
         * para que permita tildes, guiones etc.                                   *
         ***************************************************************************/
        
        //Valida que no se introduzcan caracteres especiales
        noSpecialCharacters: (value) => {
          this.validName = value != null && (/^[a-zA-Z0-9\s.ñáéíóúüÁÉÍÓÚÜ&\-:]+$/i).test(value);
          return (
            this.validName || this.$t("lNoSpecialCharactersSimple")
          );
        },

        noSpecialCharactersFilename: (value) => {
          value == null ? this.validFilename = false : this.validFilename = (/^[\w\s-]+\.{1}[\w\s-]+$/).test(value.name);
          return (
            this.validFilename || this.$t("lNotEmptyNeitherSpecialCharacters")
          )
        },

        reservedNames: (value) => {
          if (value == null) {
            this.reservedName = false;
          } else {
            const trimValue = value.trim();
            this.reservedName = !(/^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)$|^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)\.+.*$/gi).test(trimValue);
          }
          
          return this.reservedName || this.$t("lNoReservedNames");
        },

        reservedFilenames: (value) => {
          value == null ? this.reservedFilename = false : this.reservedFilename = !(/^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)\s*$|^(?:CON|PRN|AUX|CLOCK\$|NUL|COM\d|LPT\d|LST|KEYBD\$|SCREEN\$|\$IDLE\$|CONFIG\$|\$Mft|\$MftMirr|\$LogFile|\$Volume|\$AttrDef|\$Bitmap|\$Boot|\$BadClus|\$Secure|\$Upcase|\$Extend|\$Quota|\$ObjId|\$Reparse|\$Config|\$Delete|\$Repair|\$Repair\.log|\$RmMetadata|\$Tops|\$Txf|\$TxfLog|pagefile\.sys|\$Recycle\.Bin)\s*\.+.*$/gi).test(value.name);
          return (
            this.reservedFilename || this.$t("lNoReservedNames")
          )
        },

        maxLength100: (value) => {
         
          // Comprobamos si 'value' es null o undefined
          if (value == null) {
            this.maxLength100 = false;
          } else {
            if (value.name == null) {
              this.maxLength100 = false;
            } else {
            // Finalmente, si 'value.name' existe, verificamos la longitud
              this.maxLength100 = (value.name.length <= 100);
            }
          }
        // Devolvemos el resultado de la validación o el mensaje de error
        return this.maxLength100 || this.$t("lMaxLength100");
        },
        allowedOfferFileType: (value) => {
          if (!value) {
            this.allowedOfferFileType = false;
            return true;
          }
          const allowedExtensions = ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'zip', 'txt'];
          const fileName = value.name || '';
          const ext = fileName.split('.').pop().toLowerCase();
          this.allowedOfferFileType = allowedExtensions.includes(ext);
          return this.allowedOfferFileType || 'Tipo de archivo no permitido';
        },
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
      numDedicacion: null,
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
      proyectoEditado: false,
      workTeamDialog: false,
      allWorkTeam: [],
      workTeamSelected: [],
      listaEquipoSeleccionado: [],
      listaVacia: [],
      tamañoEquipo: [],
      workTeamSelectedBackup: [], 
      valDelete: [],
      idPr: null,
      aux : null,
      componentKey: 0,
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
        dedicacion: 0,
        estado: 0,
        fechaModi: null,
        idEquipoTrabajo: null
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
        { text: this.$t('lOffer'), value: 'url', sortable: true, align: 'left', width: '30%', class: "headerTableColor" },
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
        { value: 'actions', align: 'right', sortable: false, width: '10%', class: "headerTableColor" }
      ],
      headers: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', width: '20%' },
        { text: this.$t('lName'), value: 'fullName', sortable: true, align: 'left', filterable: true, width: '80%' },
      ],
      headersSons: [
        { text: 'Código', value: 'idProyecto', sortable: false, align: 'left', width: '10%', class: "headerTableColor" },
        { text: 'Nombre', value: 'nombre', sortable: false, align: 'left', width: '12%', class: "headerTableColor" },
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
        { text: 'Fecha fin', value: 'fechaFin', sortable: true, align: 'left', width: '15%', class: "headerTableColor" },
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
        { value: 'actions', align: 'right', sortable: false, width: '10%', class: "headerTableColor" }
      ],
      workTeamHeaders: [
        { text: this.$t('lCode'), value: 'idCiaEmpleado', sortable: true, align: 'left', class: "headerTableColor" },
        {
          text: this.$t('lName'),
          value: 'fullName',
          sortable: true,
          align: 'left',
          filterable: true,
          class: "headerTableColor"
        },
        { text: this.$t('lOffice'), value: 'oficina.nombre', align: 'left', sortable: false, class: "headerTableColor" },
        {
          text: this.$t('lDedicationPercentage'),
          value: 'dedicacion',
          align: 'left',
          sortable: false,
          class: "headerTableColor"
        },
        { text: this.$t('lPosition'), value: 'puesto.nombre', align: 'left', sortable: false, class: "headerTableColor" },
        { text: this.$t('lStartDateShort'), value: 'fechaInicio', align: 'left', sortable: false, class: "headerTableColor" },
        { text: this.$t('lEndDate'), value: 'fechaFin', align: 'left', sortable: false, class: "headerTableColor" },
        { text: this.$t('lActions'), value: 'actions', align: 'center', sortable: false, class: "headerTableColor" },

      ],
      ordersHeaders: [
        { text: this.$t('lOrder'), value: 'uri', sortable: true, align: 'left', width: '45%', class: "headerTableColor" },
        {
          text: this.$t('lAuthor'),
          value: 'autor',
          sortable: true,
          align: 'left',
          filterable: true,
          width: '45%',
          class: "headerTableColor"
        },
        { value: 'actions', align: 'right', sortable: false, width: '10%', class: "headerTableColor" }
      ],
      footerProps: {
        'items-per-page-text': this.$t('lRowsPerPage'),
        'items-per-page-options': [5, 10, 20, { text: this.$t('lAll'), value: -1 }]
      },
      // employeeIsOnlyRT: false,
      employeeIsAdmin: false,
    }
  },
  async beforeRouteUpdate(to, from, next){
    try{
      const user = JSON.parse(this.$store.getters.user);
          const {idCiaEmpleado: userLogged, roles} = user; //Se declaran dos variables que extraen la propiedad con el mismo nombre en user. 
                                                          //A idCiaEmpleado le damos el alias userLogged                                          
          const idProyecto = to.params.id;
          const rolesSet = new Set(roles.map(rol => rol.nombre)); 

          //Primero comprobamos si el usuario es Admin o Director. En caso positivo, se ejecuta next() y se salta el resto de código
          if(rolesSet.has('ROLE_ADMIN') || rolesSet.has('ROLE_DIRECTOR')){
              return next();
          }
          //Si no es Admin o Director, recuperamos la información del Proyecto para comparar por Responsables asignados y Roles.
          const proyectoInfo = await proyectoService.retrieveProjectInfo(idProyecto,userLogged);
          const {idCiaRC, idCiaRT} = proyectoInfo.data.proyecto;
      
          if(userLogged==idCiaRC && rolesSet.has('ROLE_RESP_COMERCIAL')){
              return next();
          }
          
          if(userLogged==idCiaRT && rolesSet.has('ROLE_JEFE_PROYECTO')){
              return next();
          }

          const tam = await proyectoService.tamEntradaProyectos(proyectoInfo.data.proyecto.idCliente, userLogged);
          if(tam.data){
              return next();
          }

          return next('/error/403');
      }catch(error){
        return next('/error/403');
      }  
  },

  methods: {
    forceRerender() {
      this.componentKey += 1;  
    },
    showMoreBudget(valor) {
      this.showMoreBudgetOptions = valor;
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

    /************************************************
     * Modificación: si se introduce un número que  *
     * empiece por cero, no se permitirá escribir   *
     * hasta borrar dicho número. Se mostrará un    *
     * mensaje informativo en rojo.                 *
     ************************************************/

    onlyForCurrency($event, item) {
    
      if(/^(0\d+)$/.test(item + $event.key))
      {
        $event.preventDefault();
      }
      else if (((item + "").includes(",") || (item + "").includes(".")) && (item.toString().length > 4)) {
        $event.preventDefault();
      }
      else{
        if(item + $event.key > 100 || /^(100.)$/.test(item + $event.key)){
          $event.preventDefault();
        }
      }
    },
    onlyForCurrencyMenos($event, item) {
      if (((item + "").includes(",") || (item + "").includes(".")) && (item.toString().length > 3)) {
        $event.preventDefault();
      }
    },
    toggleFilterCheckbox() {
      if (!this.enabledFechaGarantia) {
        this.clearFechaGarantia();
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
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService.updateProject(this.proyectoDTO.proyecto.idProyecto, this.proyectoDTO,userLogged)
        .then(() => {
          console.log("PROYECTO DTO: ", this.proyectoDTO);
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
    gestionAvisos(icon, title, message, persistent, buttons, outside = false) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.outside = outside
      this.flagTextArea = false
      !this.buttonYesOrNo ?
        this.$refs.modalDialog.popUp() : ''
    },

    /**************************************************************************************************************************
     * Modificación: para solventar el bug encontrado en el Grado de Avance (aviso de mayor que 100% cuando no es así),       *
     * se detectó que el problema era debido a que cada tipo de cálculo estaba dos veces por mes, por lo que se ha            *
     * optado por un filtro para limpiar los repetidos y posteriormente, se busca el 1, que corresponde al Grado de Avance.   *
     **************************************************************************************************************************/

    proveProgressDegree(ejecuciones) {
      let sumGradoAvance = 0;
      let sumGradoAvanceRed = 0;
      let listaEjecuciones = [];

      //Eliminar duplicados de ejecuciones por mes, se utiliza un Set o un objeto para almacenar solo un valor único por mes y tipo.
      for (let month in ejecuciones) 
      {
        let monthData = ejecuciones[month];
        
        //Se filtran las celdas para evitar duplicados para el tipo de cálculo.
        let uniqueMonthData = monthData.filter((cell, index, self) => 
          index === self.findIndex((t) => (
            t.idTipoCalculoRentabilidad === cell.idTipoCalculoRentabilidad
          ))
        );

        //Reemplazar el duplicado.
        listaEjecuciones[month] = uniqueMonthData;
      }

      for (let month in listaEjecuciones) {
        for (let cell of listaEjecuciones[month]) {
          if (cell.idTipoCalculoRentabilidad === 1) {
            sumGradoAvance += +cell.valor;
          }
        }
      }
      /*let sumGradoAvance = 0
      let gradoAvance = 0
      //let totalEjecuciones = Object.keys(ejecuciones).length;
      for (let month in ejecuciones) {
        gradoAvance = 0
        for (let cell of ejecuciones[month]) {
          if (cell.idTipoCalculoRentabilidad === 1 && gradoAvance === 0) {
            sumGradoAvance += +cell.valor
            gradoAvance = 1
          }
        }
      }*/
      sumGradoAvanceRed = Math.round(sumGradoAvance) //Se realiza el redondeo para que aproxime a 100 % y no se muestre el error al sumar. 
      return sumGradoAvanceRed === 100
    },
    validatePlanningTotals() {
      const planningRef = this.$refs.planning;
      if (!planningRef || !Array.isArray(planningRef.itemsEjecucion)) return true;
      const normalizeNumber = (value) => {
        const parsed = Number(this.stringToNumber(value || 0));
        return Number.isNaN(parsed) ? 0 : Number(parsed.toFixed(2));
      };

      const gradoAvanceRow = planningRef.itemsEjecucion.find(
        (item) => item?.name?.cellValue === "Grado de avance"
      );
      const distribucionRow = planningRef.itemsEjecucion.find(
        (item) => item?.name?.cellValue === "Distribución de ingresos"
      );

      const totalGradoAvance = normalizeNumber(gradoAvanceRow?.total?.cellValue);
      if (totalGradoAvance !== 100) {
        this.gestionAvisos(
          "warning",
          this.$t("lAttention"),
          this.$t("La suma del Grado de Avance debe ser del 100%"),
          false,
          false
        );
        return false;
      }

      const totalDistribucion = normalizeNumber(distribucionRow?.total?.cellValue);
      const valorOferta = normalizeNumber(planningRef.estadoRentabilidad?.valorOferta);

      if (totalDistribucion !== valorOferta) {
        this.gestionAvisos(
          "warning",
          this.$t("lAttention"),
          this.$t("La suma del Grado de Avance debe ser del 100%"),
          false,
          false
        );
        return false;
      }

      return true;
    },
    deshabilitarPaginacion(pageCount) {
      return pageCount !== 1
    },
    getDefaultCompany() {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      companiaService.getCompaniaDefault(userLogged)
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

      /*********************************************************************************
       * Modificación: en "userLogging" se guarda el usuario que se ha conectado y se  *
       * añade a las comprobaciones el método "checkRC" para comprobar si es RC.       *
       *********************************************************************************/

      const user = JSON.parse(this.$store.getters.user);
      this.userLogging = user;
      this.userLoggedInRoles = user.roles;
      this.userLoggedInIdCia = user.idCiaEmpleado;
      this.getUserRoles();
      this.checkUserRoles();
      this.checkAdmin();
      this.checkRC();
      this.checkPL();
    },
    checkAdmin() {
      if (this.roles.includes('ROLE_ADMIN')) {
        this.empleadoAdmin = true
      }
      else {
        this.empleadoAdmin = false
      }
    },
    checkPL() {
      if (this.roles.includes('ROLE_JEFE_PROYECTO')) {
        this.empleadoPL = true
      }
      else {
        this.empleadoPL = false
      }
    },

    /*****************************************************************************
     * Modificación: método que comprueba si el usuario se ha conectado como RC  *
     *****************************************************************************/

    checkRC() {
      if (this.roles.includes('ROLE_RESP_COMERCIAL')) {
        this.empleadoRC = true
      }
      else {
        this.empleadoRC = false
      }
    },
    getUserRoles() {
      this.userLoggedInRoles.forEach((rol, index) => {
        this.roles[index] = this.userLoggedInRoles[index].nombre;
      });
    },
    // isOnlyRT() {
    //   if (this.roles !== undefined) {
    //     //En el caso de que sea PL y no sea los demás, se deahabilitarán las opciones de añadir pedido y cambiar el estado del proyecto
    //     this.employeeIsOnlyRT = this.roles.includes("ROLE_JEFE_PROYECTO") &&
    //       !this.roles.includes("ROLE_ADMIN") &&
    //       !this.roles.includes("ROLE_RESP_COMERCIAL") &&
    //       !this.roles.includes("ROLE_DIRECTOR");
    //   } else {
    //     this.employeeIsOnlyRT = false
    //   }
    // },
    checkUserRoles() {
      if (this.roles.includes("ROLE_ADMIN") || this.userLoggedInIdCia === this.proyectoDTO.proyecto.idCiaRT ||
        this.userLoggedInIdCia === this.proyectoDTO.proyecto.idCiaRC) {
        this.showRentabilidad = true
      }
    },

    //Método que muestra los estados de los proyectos según el rol de empleado y el estado actual del proyecto
    estadosProyectoRoles(estadoActual) {
      const estadosObject = Object.values(this.estadosProyecto).filter(estado => ![1, 8858, 8859].includes(estado.idEstadoProyecto))
                              .map(estado => estado.idEstadoProyecto);
      
      //const estadosPosibles = [1, 3, 4, 5, 6, 7, 351, 352, 8858, 8859];
      let estadosSiguientes = [];

      //Estados siguientes al actual que se pueden ver en el combo de estados
      if(this.roles.includes("ROLE_ADMIN")){ 
        estadosSiguientes = {};
        estadosObject.forEach(posible => {
          estadosSiguientes[posible] = estadosObject.filter(e => e !== posible)
        })
      }else{
        estadosSiguientes = {
          3: [4, 5, 6, 7],     // PROPUESTA -> ACUERDO, PÉRDIDA, PEDIDO, CIERRE
          4: [6],        // ACUERDO -> PEDIDO
          6: [352, 351],    // PEDIDO -> GARANTIA, FINALIZADO
          352: [3, 4, 6, 351]        // GARANTIA -> FINALIZADO
        };
      }

      //Verificar si el usuario es Administración y/o RRHH solo
      if(sessionStorage.getItem('admin') && !sessionStorage.getItem('director')){
        const estadoAnterior = this.getEstadoAnterior(estadoActual)
        if(estadoAnterior && estadosSiguientes[estadoActual]){
          //Devuelve el estado actual, los siguientes y anteriores
          return this.estadosProyecto.filter(estado => 
                [estadoActual, ...estadoAnterior, ...estadosSiguientes[estadoActual]].includes(estado.idEstadoProyecto));
        } else if(estadoAnterior == undefined && estadosSiguientes[estadoActual]){
          //Si no hay anteriores, devuelve el estado actual y siguientes
          return this.estadosProyecto.filter(estado => 
                                    [estadoActual, ...estadosSiguientes[estadoActual]].includes(estado.idEstadoProyecto));
        } else {
          //Si no hay siguientes, devuelve el estado actual y anteriores
          return this.estadosProyecto.filter(estado => [estadoActual, ...estadoAnterior].includes(estado.idEstadoProyecto));
        }
      } else if(sessionStorage.getItem('responsableTecnico') || sessionStorage.getItem('responsableComercial') 
              || sessionStorage.getItem('director')){
        //Si no es rol admin devuelve el estado actual y los siguientes
        if(estadosSiguientes[estadoActual]){
          return this.estadosProyecto.filter(estado => 
                [estadoActual, ...estadosSiguientes[estadoActual]].includes(estado.idEstadoProyecto));
        } else {
          //Si no hay estado siguientes devolvemos solo el estado actual
          return this.estadosProyecto.filter(estado => estado.idEstadoProyecto === estadoActual);
        }
      }
    },

    //Método que devuelve los estados anteriores dependiendo del estado actual en el cual se encuentra el proyecto
    getEstadoAnterior(estadoActual){
      const estadosInversos = {
        4: [3],         //ACUERDO -> PROPUESTA
        6: [4, 7],      //PEDIDO -> PROPUESTA, ACUERDO
        351: [352],     //FINALIZADO -> GARANTIA
        7: [3],         //CIERRE -> PROPUESTA
        5: [4],         //PERDIDA -> ACUERDO
        352: [6]        //GARANTIA -> PEDIDO
      };
      return estadosInversos[estadoActual];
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
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado

      //Se obtiene el Valor de Oferta y la Rent.Ini del Proyecto para comprobar en Documentación si se puede... 
     //...adjuntar un documento de Oferta en estado Aceptada.
      consultasRentabilidadService.getValorOferta(this.$route.params.id, userLogged).then((response) => {

        this.valorOferta = response.data.valorOferta;
        this.rentabilidadInicial = response.data.rentabilidadInicial
      })
      /*let responseEquipoDeTrabajo = [];
      try{
            responseEquipoDeTrabajo = await proyectoService.retrieveProjectWorkTeamInfo(this.$route.params.id, userLogged);
            console.log("RESPONSE EQUIPO DE TRABAJO: ", responseEquipoDeTrabajo.data);
            console.log("EMPLEADOS EQUIPO TRABAJO ASIGNADOS: ", this.proyectoDTO.empleadosEquipo);
          }catch(error){
            this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
          }*/
      proyectoService.retrieveProjectInfo(this.$route.params.id,userLogged)
        .then((response) => {

          this.fechaInicioOriginal = response.data.proyecto.fechaInicio
          this.fechaFinOriginal = response.data.proyecto.fechaFin
          this.editandoProyecto = true //Se activa el flag que identifica si se está editando el proyecto.
          this.creatingProject = false           
          this.getLineasNegocio(response.data.proyecto.idUnidadEjecucion)
          this.proyectoDTO = response.data
          this.verificarSiTieneRentabilidad(/*response.data.proyecto.idTipoProyecto, response.data.proyecto.idEstadoProyecto*/)

          let f //Variable que recogerá el valor para la fecha fin para el Jefe de Proyecto y el Responsable Técnico.

          if(this.proyectoDTO.proyecto.fechaGarantia == null)
          {
              f = this.proyectoDTO.proyecto.fechaFin
          }
          else
          {
              f = this.proyectoDTO.proyecto.fechaGarantia
          }

          //Se busca al RT y se le coloca en la primera posición del array porque en la tabla a mostrar, es el primer empleado.
          this.proyectoDTO.empleadosEquipo = this.mostrarPLPrimero(this.proyectoDTO.empleadosEquipo, this.proyectoDTO.proyecto.idCiaRT);

          //Si no hay RT, no es necesario asignar las fechas para dicho RT en el Equipo de Trabajo. Así... 
          //...se evita el error con el Proyecto Padre que no muestra su valor en el combo.
          //if(this.proyectoDTO.empleadosEquipo[0] != null)
          //{
          //  this.proyectoDTO.empleadosEquipo[0].fechaFin = f
          //  this.proyectoDTO.empleadosEquipo[0].fechaInicio = this.proyectoDTO.proyecto.fechaInicio
          //}

          /*******************************************************************************************************************************
           * Modificación: Puesta automática del estado de Garantía cuando la fecha actual ha superado a la fecha de fin del proyecto,   *
           * o, en el caso de tener fecha de garantía, que esta sea menor que la fecha actual --> SE HA OPTADO POR HACERLO POR SCRIPT    *
           *******************************************************************************************************************************/
          
          /*if(this.proyectoDTO.proyecto.idEstadoProyecto != 352)
          {
            const today = new Date();
            const currentDay = today.getDate();
            let diaActual;
            if(currentDay <= 9)
            {
              diaActual = '0' + currentDay;
            }
            else
            {
              diaActual = currentDay;
            }
            const currentMonth = today.getMonth() + 1; //Nota: enero es el mes cero.
            let mesActual;
            if(currentMonth >= 1 && currentMonth <= 9)
            {
              mesActual = '0' + currentMonth;
            }
            else
            {
              mesActual = currentMonth;
            }
            const currentYear = today.getFullYear();
            const currentDate = currentYear+ '-'+mesActual+'-'+ diaActual;

            if(currentDate > this.proyectoDTO.proyecto.fechaFin) //1- Caso de Fecha Actual > Fecha Fin.
            {
              this.proyectoDTO.proyecto.idEstadoProyecto = 352;
            }
            if(this.proyectoDTO.proyecto.fechaGarantia != null && //2- Caso de Fecha de Garantia < Fecha Actual.
                    this.proyectoDTO.proyecto.fechaGarantia < currentDate)
            {
              this.proyectoDTO.proyecto.idEstadoProyecto = 352;
            }
          }*/

          this.RC_inicial = this.proyectoDTO.empleadosEquipo[0]; //Se guarda aparte el RT de inicio para...
                                                                //...que se siga mostrando si se cambia el PL.
          this.workTeamSelected = this.proyectoDTO.empleadosEquipo

          // ---> Nota: para el equipo de trabajo se crea una copia de seguridad para el caso de cancelar edición, así 
          //se vuelve a guardar el equipo de trabajo original del proyecto.
          this.workTeamSelectedBackup = JSON.parse(JSON.stringify(this.proyectoDTO.empleadosEquipo))
          
          this.tamañoEquipo = this.workTeamSelected.length
          this.idPr = response.data.proyecto.idProyecto
          this.offers = this.proyectoDTO.ofertas
          console.log("PROYECTO DTO PEDIDOS: ", this.proyectoDTO.pedidos)
          this.orders = this.proyectoDTO.pedidos
          this.validatorsSelected = this.proyectoDTO.validadores
          this.lastRTidCiaBeforeChange = this.proyectoDTO.proyecto.idCiaRT
          this.nombreProyectoPadreCompuesto = ('{} - {}', this.proyectoDTO.proyecto.idProyectoPadre.toString(), this.proyectoDTO.proyecto.nombreProyectoPadre)
          this.clienteSelected = this.proyectoDTO.proyecto.nombreCliente
          this.companiaSelected = this.proyectoDTO.proyecto.nombreCompania
          console.log("WORK TEAM SELECTED AL FINAL: ", this.workTeamSelected)
          console.log("EMPLEADOS EQUIPO TRABAJO AL FINAL: ", this.proyectoDTO.empleadosEquipo)
        })
        .catch((error) => {
          //this.gestionAvisos('error', this.$t('tErrorAlert'),
          //this.$t('e' + error.response.headers["errorKey"]), false, false)
          if (error.response.data.errorKey == "9999") { 
            this.gestionAvisos('warning', "Error en la creación", error.response.data.message, false, false) 
          } 
        })
      },

      getEstadosProyecto() {
      let filteredActive = true;
      estadosProyectoService.retrieveEstadosProyectoList(filteredActive)
        .then((response) => {
          this.estadosProyecto = response.data
          // for (let i = 0; i < response.data.length; i++) {
          //   let estado = response.data[i].idEstadoProyecto
          //   if (estado == 3 || estado == 4 || estado == 6 || estado == 351 || estado == 5 || estado == 7 || estado == 352) {
          //     this.estadosProyecto.push(response.data[i])
          //   }
          // }

        })
        .catch((error) => {
          //this.gestionAvisos('error', this.$t('tErrorAlert'),
          //this.$t('e' + error.response.headers["errorKey"]), false, false)
          if (error.response.data.errorKey == "9999") { 
              this.gestionAvisos('warning', "Error en la creación", error.response.data.message, false, false) 
          } 
        })
    },

    /**************************** mostrarPLPrimero ****************************** 
     ****** Método para mostrar primero al PL, en distintos casos posibles ******/
    mostrarPLPrimero(empleadosEquipo, idCiaRT) {
      const fechaActualDate = new Date(new Date().toISOString().split('T')[0]);
      // Busca todos los registros del empleado RT
      const registrosRT = empleadosEquipo.filter(e => e.idCiaEmpleado === idCiaRT);

      // Si solo hay uno y es PL, lo pone primero
      if (
        registrosRT.length === 1 &&
        registrosRT[0].estado === 1
      ) {
        const index = empleadosEquipo.indexOf(registrosRT[0]);
        if (index > 0) {
          const empleado = empleadosEquipo.splice(index, 1)[0];
          empleadosEquipo.unshift(empleado);
        }
      } else {
        // Si hay varios, busca el que está en el periodo actual
        const indexPL = empleadosEquipo.findIndex(e => {
          if (!e.fechaInicio || !e.fechaFin) return false;
          const fechaInicioItem = new Date(e.fechaInicio.split('/').reverse().join('-'));
          const fechaFinItem = new Date(e.fechaFin.split('/').reverse().join('-'));
          return (
            e.idCiaEmpleado === idCiaRT &&
            e.estado === 1 &&
            fechaInicioItem <= fechaActualDate &&
            fechaFinItem >= fechaActualDate
          );
        });

        if (indexPL > 0) {
          const empleado = empleadosEquipo.splice(indexPL, 1)[0];
          empleadosEquipo.unshift(empleado);
        }else if (registrosRT.length > 1) {
      // Si ninguno está en periodo actual, muestra el más reciente (fechaFin más próxima a hoy)
      const indexMasReciente = empleadosEquipo.findIndex(e =>
        e.idCiaEmpleado === idCiaRT &&
        e.estado === 1
      );
      if (indexMasReciente > 0) {
        // Busca el de fechaFin más alta
        let maxFechaFin = null;
        let indexMax = -1;
        empleadosEquipo.forEach((e, idx) => {
          if (e.idCiaEmpleado === idCiaRT && e.estado === 1) {
            const fechaFin = new Date(e.fechaFin.split('/').reverse().join('-'));
            if (!maxFechaFin || fechaFin > maxFechaFin) {
              maxFechaFin = fechaFin;
              indexMax = idx;
            }
          }
        });
        if (indexMax > 0) {
          const empleado = empleadosEquipo.splice(indexMax, 1)[0];
          empleadosEquipo.unshift(empleado);
        }
      }
    }
      }
      // Devuelve el array modificado (opcional)
      return empleadosEquipo;
    },
    updateOfferList(){
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      return new Promise((resolve, reject) => {
        proyectoService.retrieveProjectInfo(this.proyectoDTO.proyecto.idProyecto,userLogged)
          .then((response) => {
          this.proyectoDTO.ofertas = response.data.ofertas
          this.proyectoDTO.pedidos = response.data.pedidos
          this.offers = this.proyectoDTO.ofertas
          this.orders = this.proyectoDTO.pedidos
          resolve(); // Resuelve la promesa cuando se haya completado la actualización
          })
          .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
          reject(error); // Rechaza la promesa en caso de error
          })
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
    async getAllResponsablesComerciales() {
      this.responsablesComerciales = []
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      
      try{
        const response = await empleadosService.getRcs(userLogged)
          //this.responsablesComerciales = response.data

          /************************************************************************
           * Modificación: para conseguir precargar el empleado en el combo de RC *
           * se comprueba si es RC, en caso contrario, el combo tendrá el         *
           * funcionamiento habitual de pulsar y desplegar la lista.              *
           ************************************************************************/

          if((this.menuRC) && (!this.editProyecto))
          {
            for(let i=0; i<response.data.length; i++)
            {
              if(response.data[i].nombre == this.userLogging.nombre
                 && response.data[i].primerApellido == this.userLogging.primerApellido
                 && response.data[i].segundoApellido == this.userLogging.segundoApellido)
              {
                this.responsablesComerciales = response.data[i]
                this.proyectoDTO.proyecto.idCiaRC = response.data[i].idCiaEmpleado //Se coge aquí el "idCiaRC" para que permita crear el proyecto,...
                                                                                  //...porque sino, avisa de que no hay RC.
              }
            }
          }
          else
          {
            const currentId = this.proyectoDTO.proyecto.idCiaRC
            const lista = response.data
            const existe = lista.some(rc => rc.idCiaEmpleado === currentId)

            if (!existe && currentId) { //Al poner currentId comprobamos si es truthy (que no sea 0, null, undefined, etc...)
              
              try{
                //Si el RC no existe en la lista (por tener fecha de baja), hacemos llamada para después incluirlo y que no aparezca el nombre vacío.
                const responseEmployee = await empleadosService.getEmployeesByIdCia(currentId, this.userLogging.idCiaEmpleado)

                const empleado = responseEmployee.data;
                  
                    lista.unshift({ //Lo añadimos a la lista, especificando los datos necesarios y dejándolo deshabilitado.
                      idCiaEmpleado: currentId,
                      nombre: empleado.nombre,
                      primerApellido: empleado.primerApellido,
                      segundoApellido: empleado.segundoApellido,
                      disabled: true
                    })
                    lista.sort((a, b) => a.idCiaEmpleado - b.idCiaEmpleado) //Lista ordenada por idCiaEmpleado
                    this.responsablesComerciales = lista
              }
              catch(error) {
                this.responsablesComerciales = lista
              }
            }else {
              this.responsablesComerciales = lista
            }
          }
        }
        catch(error) {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        }
    },
    async getAllResponsablesTecnicos() { 
      this.responsablesTecnicos = [];
      const userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;

      try{
        const response = await empleadosService.getRts(userLogged)
           /*******************************************************************
           * Modificación: se comprueba si el usuario es RT y se registra su *
           * fecha fin junto al objeto para guardarlo en la lista de equipos *
           * de trabajo. En caso contrario, al no ser RC, el combo tendrá su *
           * funcionamiento habitual de pulsar y desplegar la lista.         *
           *******************************************************************/
            if (this.menuPL) {
                for (let i = 0; i < response.data.length; i++) {
                    if (response.data[i].nombre === this.userLogging.nombre &&
                        response.data[i].primerApellido === this.userLogging.primerApellido &&
                        response.data[i].segundoApellido === this.userLogging.segundoApellido) {

                        if (this.creatingProject) {
                            this.responsablesTecnicos = response.data[i];
                            this.proyectoDTO.proyecto.idCiaRT = response.data[i].idCiaEmpleado;
                            this.proyectoDTO.proyecto.idCiaSegundoRT = response.data[i].idCiaEmpleado;
                        } else {
                            this.responsablesTecnicos = response.data;
                        }

                        const date = new Date();
                        const day = date.getDate();
                        const month = date.getMonth() + 1;
                        const year = date.getFullYear();

                        const fechaFin = this.proyectoDTO.proyecto.fechaGarantia || this.proyectoDTO.proyecto.fechaFin;

                        const empleadoEncontrado = {
                            idCiaEmpleado: response.data[i].idCiaEmpleado,
                            nombre: response.data[i].nombre,
                            primerApellido: response.data[i].primerApellido,
                            segundoApellido: response.data[i].segundoApellido,
                            oficina: null,
                            puesto: response.data[i].puesto,
                            dedicacion: 10,
                            fechaInicio: this.parseDate(`${year}-${month < 10 ? '0' : ''}${month}-${day < 10 ? '0' : ''}${day}`),
                            fechaFin: this.parseDate(fechaFin),
                            estado: 3
                        };

                        this.proyectoDTO.empleadosEquipo.push(empleadoEncontrado);
                    }
                }
            } else {
                this.responsablesTecnicos = response.data;
            }

            if (this.editandoProyecto) {
                const currentId = this.proyectoDTO.proyecto.idCiaRT
                const lista = response.data
                const existe = lista.some(rt => rt.idCiaEmpleado === currentId)

                if (!existe && currentId) { //Al poner currentId comprobamos si es truthy (que no sea 0, null, undefined, etc...)
                  
                  try{
                    //Si el RT no existe en la lista (por tener fecha de baja), hacemos llamada para después incluirlo y que no aparezca el nombre vacío.
                    const responseEmployee = await empleadosService.getEmployeesByIdCia(currentId, this.userLogging.idCiaEmpleado)

                    const empleado = responseEmployee.data;
                    
                      lista.unshift({ //Lo añadimos a la lista, especificando los datos necesarios y dejándolo deshabilitado.
                        idCiaEmpleado: currentId,
                        nombre: empleado.nombre,
                        primerApellido: empleado.primerApellido,
                        segundoApellido: empleado.segundoApellido,
                        disabled: true
                      })
                      lista.sort((a, b) => a.idCiaEmpleado - b.idCiaEmpleado) //Lista ordenada por idCiaEmpleado
                      this.responsablesTecnicos = lista
                  }
                  catch(error) {
                    this.responsablesTecnicos = lista
                  }
                }else {
                  this.responsablesTecnicos = lista
                }
              this.cancelWorkTeam();
            }

            this.forceRerender();
        }
        catch(error){
          this.gestionAvisos('error', this.$t('tErrorAlert'),
          this.$t('e' + error.response.headers["errorKey"]), false, false)
      };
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
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService.getEmpleadosCanBeValidators(userLogged).then((response) => {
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
    getOffersStatusAlta() {
      this.offersStatus = []
      estadosOfertaService.getAllEstadosOfertaAlta()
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
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService.getSonProjects(this.$route.params.id,userLogged)
        .then((response) => {
          this.sonProject = response.data
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    selectRT() {
      const idCiaRTNuevo = this.proyectoDTO.proyecto.idCiaRT;
      const fechaFinProyecto = this.proyectoDTO.proyecto.fechaGarantia || this.proyectoDTO.proyecto.fechaFin;
      const fechaInicioProyecto = this.proyectoDTO.proyecto.fechaInicio;
      const fechaActual = new Date().toISOString().split('T')[0];
      const fechaInicioProyectoDDMMYYYY = this.parseDate(fechaInicioProyecto);
      const fechaFinProyectoDDMMYYYY = this.parseDate(fechaFinProyecto);
      

      // 1. Elimina PLs añadidos en esta sesión que no sean el último seleccionado
      this.proyectoDTO.empleadosEquipo = this.proyectoDTO.empleadosEquipo.filter(e => {
        // Es original si tiene idEquipoTrabajo (viene de BBDD)
        const esOriginal = !!e.idEquipoTrabajo;
        // Solo filtra PLs provisionales (estado 1, no original, y no el nuevo PL)
        const esPLProvisional = e.estado === 1 && !esOriginal && e.idCiaEmpleado !== idCiaRTNuevo;
        // Elimina solo los PLs provisionales que no son el nuevo PL
        return !esPLProvisional;
      });

      // 2. Comprueba si el nuevo PL ya estaba en el equipo original (por id y fechas)
      const yaEstaba = this.workTeamSelectedBackup.some(orig =>
        orig.idCiaEmpleado === idCiaRTNuevo &&
        orig.fechaInicio === fechaInicioProyectoDDMMYYYY &&
        orig.fechaFin === fechaFinProyectoDDMMYYYY
      );

      // 3. Busca si ya hay un registro en el periodo actual
      const registrosPL = this.proyectoDTO.empleadosEquipo.filter(e => e.idCiaEmpleado === idCiaRTNuevo);
      if ((fechaActual < fechaInicioProyecto || fechaActual > fechaFinProyecto) 
        && registrosPL.length > 0){
        // Si ya existe, actualiza su estado a 1 y lo pone en primera posición
        registrosPL[0].estado = 1;
        const index = this.proyectoDTO.empleadosEquipo.indexOf(registrosPL[0]);
        if (index > 0) {
          this.proyectoDTO.empleadosEquipo.splice(index, 1);
          this.proyectoDTO.empleadosEquipo.unshift(registrosPL[0]);
        }
        this.forceRerender();
        return;
      }
      
      const registroEnPeriodoActual = registrosPL.find(e => {
        const inicio = e.fechaInicio.split('/').reverse().join('-');
        const fin = e.fechaFin.split('/').reverse().join('-');
        return fechaActual >= inicio && fechaActual <= fin;
      });

      if (registroEnPeriodoActual) {
        registroEnPeriodoActual.estado = 1;
        const index = this.proyectoDTO.empleadosEquipo.indexOf(registroEnPeriodoActual);
        if (index > 0) {
          this.proyectoDTO.empleadosEquipo.splice(index, 1);
          this.proyectoDTO.empleadosEquipo.unshift(registroEnPeriodoActual);
        }
        this.forceRerender();
      } else if (!yaEstaba) {
        // Si no estaba, añade el nuevo PL
        const empleado = this.responsablesTecnicos.find(e => e.idCiaEmpleado === idCiaRTNuevo);
        if (empleado) {
          const nuevoPL = {
            idCiaEmpleado: empleado.idCiaEmpleado,
            nombre: empleado.nombre,
            primerApellido: empleado.primerApellido,
            segundoApellido: empleado.segundoApellido,
            oficina: null,
            puesto: empleado.puesto,
            dedicacion: 10,
            fechaInicio: fechaInicioProyectoDDMMYYYY,
            fechaFin: fechaFinProyectoDDMMYYYY,
            estado: 1
          };
          this.proyectoDTO.empleadosEquipo.unshift(nuevoPL);
          this.workTeamSelected = this.proyectoDTO.empleadosEquipo;
          this.tamañoEquipo = this.workTeamSelected.length;
          this.forceRerender();
        }
      }

      this.getAllValidators();
      if (this.creatingProject === true) {
        this.proyectoDTO.proyecto.idCiaSegundoRT = idCiaRTNuevo;
      }
    },
    actualizarEstadosEquipoDeTrabajo() {
      const idCiaRT = this.proyectoDTO.proyecto.idCiaRT;
      const fechaActual = new Date().toISOString().split('T')[0];
      const fechaActualDate = new Date(fechaActual);
      const fechaInicioProyecto = this.proyectoDTO.proyecto.fechaInicio;
      const fechaFinProyecto = this.proyectoDTO.proyecto.fechaGarantia || this.proyectoDTO.proyecto.fechaFin;
      const fechaInicioProyectoDate = new Date(fechaInicioProyecto);
      const fechaFinProyectoDate = new Date(fechaFinProyecto);

      let plVigente = null;
      const registrosPL = this.proyectoDTO.empleadosEquipo.filter(e => e.idCiaEmpleado === idCiaRT);

      // 1. Busca PL vigente (periodo actual)
      plVigente = registrosPL.find(e => {
        const inicio = new Date(e.fechaInicio.split('/').reverse().join('-'));
        const fin = new Date(e.fechaFin.split('/').reverse().join('-'));
        return fechaActualDate >= inicio && fechaActualDate <= fin;
      });

      // 2. Si no hay PL vigente
      if (!plVigente) {
        if (fechaActualDate > fechaFinProyectoDate) {
          // Proyecto pasado: el de fecha fin más próxima a hoy
          let minDiff = null;
          registrosPL.forEach(e => {
            const fin = new Date(e.fechaFin.split('/').reverse().join('-'));
            const diff = Math.abs(fin - fechaActualDate);
            if (minDiff === null || diff < minDiff) {
              minDiff = diff;
              plVigente = e;
            }
          });
        } else if (fechaActualDate < fechaInicioProyectoDate) {
          // Proyecto futuro: el de fecha inicio más próxima a la fecha de inicio del proyecto
          let minDiff = null;
          registrosPL.forEach(e => {
            const inicio = new Date(e.fechaInicio.split('/').reverse().join('-'));
            const diff = Math.abs(inicio - fechaInicioProyectoDate);
            if (minDiff === null || diff < minDiff) {
              minDiff = diff;
              plVigente = e;
            }
          });
        } else {
          // Proyecto en curso pero sin PL vigente: busca uno cuyo rango comprenda la fecha actual, o el más cercano a la fecha actual
          let minDiff = null;
          registrosPL.forEach(e => {
            const inicio = new Date(e.fechaInicio.split('/').reverse().join('-'));
            const fin = new Date(e.fechaFin.split('/').reverse().join('-'));
            // Si la fecha actual está dentro del rango, lo selecciona
            if (fechaActualDate >= inicio && fechaActualDate <= fin) {
              plVigente = e;
              minDiff = 0;
            } else {
              // Si no, busca el más cercano a la fecha actual
              const diff = Math.min(Math.abs(inicio - fechaActualDate), Math.abs(fin - fechaActualDate));
              if (minDiff === null || diff < minDiff) {
                minDiff = diff;
                plVigente = e;
              }
            }
          });
        }
      }

      // Asigna estado 1 solo al registro seleccionado, el resto a 0
      this.proyectoDTO.empleadosEquipo.forEach(e => {
        if (e === plVigente && e.idCiaEmpleado === idCiaRT) {
          e.estado = 1;
        } else {
          e.estado = 0;
        }
      });
    },
    selectRT2() {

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

      /*************************************************************************************************************
       * Modificación: se guardan los validadores en una copia de seguridad para que cuando se de el caso de que   *
       * el usuario cancele los cambios, se vuelvan a guardar los originales que tenía el proyecto.                *
       *************************************************************************************************************/

      let validatorDelete = item
      this.valDelete.push(item.idCiaEmpleado) // ---> Nota: se crea una copia de seguridad con los validadores eliminados (por si el usuario cancela).
      let index = this.proyectoDTO.validadores.indexOf(item)
      this.proyectoDTO.validadores.splice(index, 1)
      this.validatorsSelected = this.proyectoDTO.validadores
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService.deleteValidator(validatorDelete.idCiaEmpleado, this.idPr,userLogged)
              .then((response) => {

              })
              .catch((error) => {
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
              })
    },

    /********************************** Método eliminarPlanningFueraFecha **********************************
    * Si se cumplen las condiciones para ello, se eliminarán las filas de RT_PLANNING, RT_EJECUCIONES y
    * RT_EJECUCIONES_RENT que queden fuera de las nuevas fechas, una vez se hayan corregido la planificación
    * y las imputaciones, si fuera necesario.
    ********************************************************************************************************/
    eliminarPlanningFueraFecha() {

      let fechaFinOGarantia = this.proyectoDTO.proyecto.fechaGarantia || this.proyectoDTO.proyecto.fechaFin;
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService.eliminarPlanningFueraFecha(this.proyectoDTO.proyecto.idProyecto, this.proyectoDTO.proyecto.fechaInicio, fechaFinOGarantia, userLogged)
              .then((response) => {

              })
              .catch((error) => {
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
              })
    },

    /*EQUIPO DE TRABAJO*/
    getAllWorkTeam() {
      this.allWorkTeam = []
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      rolesService.retrieveRolesExcept(8,userLogged)
        .then((response) => {
          this.allWorkTeam = response.data
        })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },
    saveEquipo(equipo) {

      if(this.aux == null)
      {
        /*****************************************************************************************
         * Modificación: el hijo (ComponenteTablaSelecable) envía los empleado/s                 *
         * seleccionados. Se realiza el guardado de estos en la lista "listaEquipoSeleccionado"  *
         *****************************************************************************************/

        this.listaEquipoSeleccionado = equipo // ---> Nota: que únicamente almacene todos los empleados para luego guardarlos en "saveWorkTeam()".
      }
      else
      {
        this.aux = null
      }    
    },
    saveWorkTeam() {
      if (this.$refs.formWorkTeam.validate()) {
    for (let i = 0; i < this.listaEquipoSeleccionado.length; i++) {
      let emAux = this.listaEquipoSeleccionado[i];

      // Buscar todos los registros previos del empleado
      const registrosPrevios = this.proyectoDTO.empleadosEquipo
        .filter(e => e.idCiaEmpleado === emAux.idCiaEmpleado)
        .sort((a, b) => {
          const fechaA = a.fechaFin ? a.fechaFin.split('/').reverse().join('-') : '';
          const fechaB = b.fechaFin ? b.fechaFin.split('/').reverse().join('-') : '';
          return new Date(fechaB) - new Date(fechaA);
        });

      // Validar fechas si existe algún registro previo
      if (registrosPrevios.length > 0 && registrosPrevios[0].fechaFin) {
        const fechaFinStr = registrosPrevios[0].fechaFin.split('/').reverse().join('-');
        const fechaFin = new Date(fechaFinStr);
        const fechaInicioNuevo = new Date(this.fechaInicioEm.split('/').reverse().join('-'));
        if (fechaInicioNuevo <= fechaFin) {
          this.gestionAvisos(
            'warning',
            this.$t('tWarning'),
            this.$t('lIncompatibleDatesWorkTeam'),
            false,
            false
          );
          continue; // No añadir este empleado
        }
      }

      let nuevoRegistro = { ...emAux }; // <-- Clona el objeto
      nuevoRegistro.fechaInicio = this.parseDate(this.fechaInicioEm);
      nuevoRegistro.fechaFin = this.parseDate(this.fechaFinEm);
      nuevoRegistro.dedicacion = this.dedicationPorcentage;
      nuevoRegistro.estado = 0;

      this.workTeamSelected.push(nuevoRegistro);
      this.proyectoDTO.empleadosEquipo = this.workTeamSelected;
      this.aux = 1;
    }
    this.workTeamSelectedBackup = this.workTeamSelected;
    this.tamañoEquipo = this.workTeamSelected.length;
    this.closeSaveEquipoTrabajo();
    this.forceRerender();
  }
    },

    //Editar Empleado del Equipo de Trabajo.
    saveEditEmpleadoEquipo() {
      const equipoAuxiliar = this.workTeamSelectedBackup;
      if (this.$refs.formEmpleadoEquipo.validate()) {
        // Encontrar el registro a editar
        let empleadoEditIndex = this.proyectoDTO.empleadosEquipo.findIndex(empleado =>
          empleado.idCiaEmpleado === this.editedItem.idCiaEmpleado &&
          empleado.idEquipoTrabajo === this.editedItem.idEquipoTrabajo
        );
        if (empleadoEditIndex !== -1) {
          let empleadoEdit = { ...this.proyectoDTO.empleadosEquipo[empleadoEditIndex] };

          // Fechas nuevas a editar
          const fechaInicioNuevo = new Date(this.fechaInicioEmEdit.split('/').reverse().join('-'));
          const fechaFinNuevo = new Date(this.fechaFinEmEdit.split('/').reverse().join('-'));

          // Filtra todos los registros del mismo empleado excepto el que se está editando
          const registrosOtros = this.proyectoDTO.empleadosEquipo.filter(e =>
            e.idCiaEmpleado === empleadoEdit.idCiaEmpleado &&
            e.idEquipoTrabajo !== empleadoEdit.idEquipoTrabajo
          );

          // Comprueba si el nuevo periodo solapa con algún otro registro
          const solapado = registrosOtros.some(e => {
            const inicio = new Date(e.fechaInicio.split('/').reverse().join('-'));
            const fin = new Date(e.fechaFin.split('/').reverse().join('-'));
            // El periodo nuevo solapa si empieza antes de que termine otro y termina después de que empiece otro
            return (fechaInicioNuevo <= fin && fechaFinNuevo >= inicio);
          });

          if (solapado) {
            this.gestionAvisos(
              'warning',
              this.$t('tWarning'),
              this.$t('lIncompatibleDatesWorkTeam'),
              false,
              false
            );
            return; // No continuar con la edición
          }

          // Asigna los datos editados
          empleadoEdit.fechaInicio = this.parseDate(this.fechaInicioEmEdit);
          empleadoEdit.fechaFin = this.parseDate(this.fechaFinEmEdit);
          empleadoEdit.dedicacion = this.dedicationPorcentageEdit;

          // Actualiza el registro en el array
          this.$set(this.proyectoDTO.empleadosEquipo, empleadoEditIndex, empleadoEdit);

          this.workTeamSelectedBackup = equipoAuxiliar;
          this.forceRerender();
          this.empleadoEditData = empleadoEdit;
          this.editedItemData = this.editedItem;
          this.closeEditEmpleadoEquipo();
        }
      }
    },
    cancelEditEmpleadoEquipo() {
      this.closeEditEmpleadoEquipo()
    },
    cancelWorkTeam() {
      this.workTeamSelected.splice(this.tamañoEquipo) // ---> Nota: A partir del índice pasado por parámetro, elimina lo restante. Así el equipo se mantiene.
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

    //Borrar Empleado del Equipo de Trabajo.
    deleteWorkTeam(item) {

      const fechaFinProyecto = this.proyectoDTO.proyecto.fechaGarantia || this.proyectoDTO.proyecto.fechaFin;
      const fechaInicioProyecto = this.proyectoDTO.proyecto.fechaInicio;
      const fechaActual = new Date().toISOString().split('T')[0];
      const idCiaRT = this.proyectoDTO.proyecto.idCiaRT;
      const registrosPL = this.proyectoDTO.empleadosEquipo.filter(e => e.idCiaEmpleado === idCiaRT);

      // Si el item es el PL actual y solo hay un registro, no se puede borrar
      if (item.idCiaEmpleado === idCiaRT && registrosPL.length === 1) {
        this.gestionAvisos('warning', this.$t('tWarning'), this.$t("lWarningDeletePL"));
        return;
      }

      if ((fechaActual < fechaInicioProyecto || fechaActual > fechaFinProyecto) &&
        item.idCiaEmpleado === idCiaRT){
          if (registrosPL.length === 1){
            this.gestionAvisos('warning', this.$t('tWarning'), this.$t("lWarningDeletePL"));
            return;
          }

          if(item.idCiaEmpleado === idCiaRT && item.estado === 1){
            this.gestionAvisos('warning', this.$t('tWarning'), this.$t("lWarningDeletePL"));
            return;
          }
      }
      // Project Leader actual: estado 1, idCiaEmpleado igual a idCiaRT, y fechaFin igual a la fecha fin del proyecto
      //const fechaActual = new Date().toISOString().split('T')[0];
      const fechaInicioItem = new Date(item.fechaInicio.split('/').reverse().join('-'));
      const fechaFinItem = new Date(item.fechaFin.split('/').reverse().join('-'));
      const fechaActualDate = new Date(fechaActual);

      const esPLActual =
        item.estado === 1 &&
        item.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT &&
        fechaInicioItem <= fechaActualDate &&
        fechaFinItem >= fechaActualDate;

      if (esPLActual) {
        this.gestionAvisos('warning', this.$t('tWarning'), this.$t("lWarningDeletePL"));
      } else {
        this.gestionAvisos('question', this.$t("tInfoAlert"), this.$t("lDeleteEmployeeWorkTeam"), true, true);
        this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {
              this.editedIndex = this.proyectoDTO.empleadosEquipo.indexOf(item);
              this.proyectoDTO.empleadosEquipo.splice(this.editedIndex, 1);
              this.workTeamSelected = this.proyectoDTO.empleadosEquipo;
              this.workTeamSelectedBackup = [...this.proyectoDTO.empleadosEquipo];
              this.forceRerender();
            }
          });
      }
    },
    closeSaveEquipoTrabajo() {
      this.workTeamDialog = false
      this.resetEditedItem()
      this.workTeamSearch = ''
      this.fechaInicioEm = ''
      this.fechaFinEm = ''
      this.dedicationPorcentage = ''
      this.$refs.formWorkTeam.reset();
      this.listaEquipoSeleccionado = []
    },
    closeEditEmpleadoEquipo() {
      this.dialogEditEmployeeWorkTeam = false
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
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService.getProjectIdByName(this.proyectoDTO.proyecto.nombre,userLogged).then((response) => {
          this.proyectoDTO.proyecto.idProyecto = response.data;
        }).catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.data.errorKey), false, false)
        })

      ofertasService.emptyOffer().then((response) => {
        this.offerSelected = response.data
        this.offerSelected.idOferta = -1
        this.offerSelected.idProyecto = this.proyectoDTO.proyecto.idProyecto
        this.offerSelected.proyecto = this.proyectoDTO.proyecto
      }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
          this.$t('e' + error.response.headers["errorKey"]), false, false)
      })
      this.masPresupuesto = false;
    },
    closeOffer() {
      this.offerDialog = false
      this.selectedEmpleado = null
      this.autorOferta = null
      this.$refs.formOffer.reset()
      this.offerSelected = Object.assign({}, [])
      this.numeroVersion = null
      this.desactivarSpinner()
      this.numeroRevision = null
      this.estadoOferta = null
    },

    async createOffer() {
      //Se obtiene el Valor de Oferta y la Rent.Ini del Proyecto.
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      const response = await consultasRentabilidadService.getValorOferta(this.proyectoDTO.proyecto.idProyecto, userLogged);

      this.valorOferta = response.data.valorOferta;
      this.rentabilidadInicial = response.data.rentabilidadInicial
      
      if (this.showMoreBudgetOptions == true && this.estadoOferta.idEstadoOferta == 1) {
        this.disabledSaveOffer = false;
      }

      if (this.$refs.formOffer.validate()) {
        this.offerSelected.numeroVersion = parseInt(this.numeroVersion);
        this.offerSelected.numeroRevision = parseInt(this.numeroRevision);
        this.offerSelected.url = this.urlOffer;
        this.offerSelected.autor = this.autorOferta;
        this.offerSelected.idProyecto = this.proyectoDTO.proyecto.idProyecto;
        this.offerSelected.numeroOferta = 1;
        this.offerSelected.idResponsableComercial = this.proyectoDTO.proyecto.idCiaRC;

        let offerDTO = {
          'numeroOferta': this.offerSelected.numeroOferta,
          'numeroVersion': this.offerSelected.numeroVersion,
          'numeroRevision': this.offerSelected.numeroRevision,
          'idEstadoOferta': this.estadoOferta.idEstadoOferta,
          'idResponsableComercial': this.offerSelected.idResponsableComercial,
          'idProyecto': this.offerSelected.idProyecto,
          'autor': this.offerSelected.autor
        };

      /**************************************************************************************
       * Modificación: Si se quiere crear una oferta con estado Aceptada, debe comprobarse  *
       * si existe Valor de Oferta y de Rent.Ini antes de poder crearla.                    *
       **************************************************************************************/
      
        if(this.valorOferta != 0 && response.data != '' &&
           this.rentabilidadInicial != 0 && response.data != '' &&
           this.estadoOferta.idEstadoOferta == 1)
        {
          this.message = this.$t("lOnlySaving");
          this.activarSpinner();
          // Creación de la oferta
          ofertasService.createOffers(offerDTO, this.offerFile)
          .then(() => {
            //this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lRegisterDocumentOfferOrder'), false, false);
            // Llamar a updateOfferList y esperar a que se resuelva
            return this.updateOfferList();
          })
          .then(() => {
            // Verificar si hay ofertas después de actualizar la lista
            if (this.getOffers().length > 0) {
              this.proyectoDTO.proyecto.idEstadoProyecto = 4;
            }
            this.setChanges = false;
            this.closeOffer();  // Cerrar la oferta solo después de que todo esté actualizado
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.data.errorKey), false, false);
            this.desactivarSpinner();
          });
        }
        else if(this.estadoOferta.idEstadoOferta != 1)
        {
          this.message = this.$t("lOnlySaving");
          this.activarSpinner();
          // Creación de la oferta
          ofertasService.createOffers(offerDTO, this.offerFile)
          .then(() => {
            //this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lRegisterDocumentOfferOrder'), false, false);
            // Llamar a updateOfferList y esperar a que se resuelva
            return this.updateOfferList();
          })
          .then(() => {
            // Verificar si hay ofertas después de actualizar la lista
            if (this.getOffers().length > 0) {
              this.proyectoDTO.proyecto.idEstadoProyecto = 4;
            }
            this.setChanges = false;
            this.closeOffer();  // Cerrar la oferta solo después de que todo esté actualizado
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.data.errorKey), false, false);
            this.desactivarSpinner();
          });
        }
        else
        {
          this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lRegisterDocumentOfferOrderAccept'), false, false);
        }
      }
    },

    async editOffer(item) {
      //this.getOffersStatus() //Línea para recuperar los estados de oferta antiguos en la edición de oferta(PENDIENTE, NO ENVIADA, ETC...)
      
      //Se obtiene el Valor de Oferta y la Rent.Ini del Proyecto.
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      const response = await consultasRentabilidadService.getValorOferta(this.proyectoDTO.proyecto.idProyecto, userLogged);

      this.valorOferta = response.data.valorOferta;
      this.rentabilidadInicial = response.data.rentabilidadInicial

      /**************************************************************************************
       * Modificación: Si se quiere crear una oferta con estado Aceptada, debe comprobarse  *
       * si existe Valor de Oferta y de Rent.Ini antes de poder crearla.                    *
       **************************************************************************************/

      if(this.valorOferta != 0 && response.data != '' &&
         this.rentabilidadInicial != 0 && response.data != '' &&
         this.offerSelected.estadoOferta == 1)
      {    
        this.setChanges = false
        this.offerSelected = Object.assign({}, item)
        this.autorOferta = this.offerSelected.autor
        this.numeroVersion = this.offerSelected.numeroVersion
        this.numeroRevision = this.offerSelected.numeroRevision
        this.estadoOferta = this.offerSelected.estadoOferta
        this.urlOffer = this.offerSelected.url

        this.proyectoDTO.proyecto.idEstadoProyecto = 4;

        let filename = path.normalize(this.urlOffer)
        filename = filename.replaceAll('\\', '/')
        filename = path.basename(filename)

        this.currentOfferFile = new File([""], filename, {
          type: 'application/*',
        });
        this.offerDialog = true
      }
      else if(this.offerSelected.estadoOferta != 1)
      {
        this.setChanges = false
        this.offerSelected = Object.assign({}, item)
        this.autorOferta = this.offerSelected.autor
        this.numeroVersion = this.offerSelected.numeroVersion
        this.numeroRevision = this.offerSelected.numeroRevision
        this.estadoOferta = this.offerSelected.estadoOferta
        this.urlOffer = this.offerSelected.url

        let filename = path.normalize(this.urlOffer)
        filename = filename.replaceAll('\\', '/')
        filename = path.basename(filename)

        this.currentOfferFile = new File([""], filename, {
          type: 'application/*',
        });
        this.offerDialog = true
      }
      else
      {
        this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lRegisterDocumentOfferOrderAccept'), false, false);
      }
    },
    clearFechaArranqueProyecto(){
      this.proyectoDTO.proyecto.fechaArranqueProyecto = null
    },
    clearFechaGarantia(){
      this.proyectoDTO.proyecto.fechaGarantia = null
    },
    getOfferFromLocal(idOferta) {
      ofertasService.downloadOffer(idOferta)
        .then((response) => {
          let blob = new Blob([response.data], { type: 'application/*' })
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
          if (error && error.response && error.response.header) {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
          }
        })
    },
    async saveOffer() {
      //Se obtiene el Valor de Oferta y la Rent.Ini del Proyecto.
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      const response = await consultasRentabilidadService.getValorOferta(this.proyectoDTO.proyecto.idProyecto, userLogged);

      this.valorOferta = response.data.valorOferta;
      this.rentabilidadInicial = response.data.rentabilidadInicial
      if (this.$refs.formOffer.validate()) {
        this.offerSelected.numeroVersion = parseInt(this.numeroVersion)
        this.offerSelected.numeroRevision = parseInt(this.numeroRevision)
        this.offerSelected.idResponsableComercial = this.proyectoDTO.proyecto.idCiaRC
        this.offerSelected.idProyecto = this.proyectoDTO.proyecto.idProyecto
        this.offerSelected.url = this.urlOffer
        this.offerSelected.autor = this.autorOferta

        let offerDTO = {
          'idOferta': this.offerSelected.idOferta,
          'numeroOferta': this.offerSelected.numeroOferta,
          'numeroVersion': this.offerSelected.numeroVersion,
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

        /**************************************************************************************
         * Modificación: Si se quiere crear una oferta con estado Aceptada, debe comprobarse  *
         * si existe Valor de Oferta y de Rent.Ini antes de poder crearla.                    *
         **************************************************************************************/
        
         if(this.valorOferta != 0 && response.data != '' &&
           this.rentabilidadInicial != 0 && response.data != '' &&
           this.estadoOferta.idEstadoOferta == 1)
         {
            this.$refs.modalDialog.popUpPromise().then((result) => {
            if (result.isConfirmed) {
              this.message = this.$t("lOnlySaving")
              this.activarSpinner()
              ofertasService.updateOffer(offerDTO, this.offerFile).then(() => {
                this.offerDialog = false;
                this.proyectoDTO.proyecto.idEstadoProyecto = 4
                this.updateOfferList()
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
        else if(this.estadoOferta.idEstadoOferta != 1)
        {
            this.$refs.modalDialog.popUpPromise().then((result) => {
            if (result.isConfirmed) {
              this.message = this.$t("lOnlySaving")
              this.activarSpinner()
              ofertasService.updateOffer(offerDTO, this.offerFile).then(() => {
                this.offerDialog = false;
                this.updateOfferList()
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
        else
        {
          this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lRegisterDocumentOfferOrderAccept'), false, false);
        }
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
                    this.updateOfferList()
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
              this.updateOfferList()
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
      let acceptedOffers = this.offers ? this.offers.filter(offer => offer.idEstadoOferta  === 1) : [];
      return acceptedOffers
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
      if (this.showMoreBudgetOptions == true) {
        this.disabledSaveOrder = false;
      }
      if (this.$refs.formOrder.validate()) {
        this.message = this.$t("lOnlySaving")
        this.activarSpinner()
        this.orderSelected.uri = this.uriOrder
        let pedidoDTO = {
          'idProyecto': this.orderSelected.idProyecto,
        }
        pedidosService.createOrder(pedidoDTO, this.orderFile)
          .then(() => {
            // Se llama al endpoint y guarda el archivo con el nombre del pedido
            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lRegisterDocumentOfferOrder'), false, false)
            return this.updateOfferList();
          })
          .then(() => {
            if(this.getOffers().length > 0){
              this.proyectoDTO.proyecto.idEstadoProyecto = 6;
            }
            this.closeOrder()        
          }).catch((error) => {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.data.errorKey), false, false)
          })
          .finally(()=>{
            this.$refs.formOrder.reset();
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
      filename = filename.replaceAll('\\', '/')
      filename = path.basename(filename)

      this.currentOrderFile = new File([""], filename, {
        type: 'application/*',
      });
      this.ordersDialog = true
    },
    getOrderFromLocal(idPedido) {
      pedidosService.downloadOrder(idPedido)
        .then((response) => {
          let blob = new Blob([response.data], { type: 'application/*' })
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
          if (error && error.response && error.response.header) {
            this.gestionAvisos('error', this.$t('tErrorAlert'),
              this.$t('e' + error.response.headers["errorKey"]), false, false)
          }
        })
    },
    saveOrder() {
      if (this.$refs.formOrder.validate()) {
        this.orderSelected.uri = this.uriOrder
        let pedidoDTO = {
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
          if (result.isConfirmed) {

            pedidosService.updateOrder(pedidoDTO, this.orderFile).then(() => {
              //pedidosService.createOrder(pedidoDTO,this.orderFile).then(() => {
              this.ordersDialog = false;
              this.updateOfferList()
              this.closeOrder()
              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
            }).catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
            })
            .finally(()=>{
              this.$refs.formOrder.reset();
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
                  this.updateOfferList()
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
              this.updateOfferList()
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
    async save() {
      try {
        const planningVaciaResponse = await consultasRentabilidadService.planningVacia(
          this.proyectoDTO.proyecto.idProyecto
        );
        this.planningVacia = planningVaciaResponse.data;
      } catch (error) {
        console.error("Error en planningVacia: ", error.response?.data || error.message);
      }


      await this.comprobarFechaImputaciones21(); 

      if (this.fechasImputacionesValidas == true) {
        if (typeof this.$refs.planning !== 'undefined') {
          if (typeof this.$refs.planning.updateTotals === 'function') {
            this.$refs.planning.updateTotals();
          }
          if (!this.validatePlanningTotals()) {
            this.desactivarSpinner();
            return;
          }
        }

        this.message = this.$t("lSavingProject");
        this.activarSpinner();

        await this.comprobarSumaOferta(); 

          const currentIdRC = this.proyectoDTO.proyecto.idCiaRC
          const currentIdRT = this.proyectoDTO.proyecto.idCiaRT
          let empleadoRC = null;
          let empleadoRT = null;
              
          try{

            //Llamadas asíncronas para conseguir la información del RC y el PL/RT, y poder usar la informacion en las comprobaciones de guardado
            const responseEmployeeRC = await empleadosService.getEmployeesByIdCia(currentIdRC, this.userLogging.idCiaEmpleado);
            empleadoRC = responseEmployeeRC.data;
            const responseEmployeeRT = await empleadosService.getEmployeesByIdCia(currentIdRT, this.userLogging.idCiaEmpleado);
            empleadoRT = responseEmployeeRT.data;

          }catch(error) {
            this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data["errorKey"]), false, false)
          }
          

        if (this.sumaOfertaValida == true) { 
          if(!this.$refs.rentabilidad) //Si no se está en la pestaña de Seguimiento...
          {
            if(this.$refs.planning)
            {
              this.$route.params.id = this.$refs.planning.devuelveIdProyecto()
            }
          }
          else //...se consigue el id del proyecto desde la pestaña actual.
          {  
            this.$route.params.id = this.$refs.rentabilidad.devuelveIdProyecto()
          }

          let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado

          if (this.$route.params.id !== undefined) {
            await this.comprobarValoresEjecuciones();
            this.proyectoDTO.proyecto.nombre = this.proyectoDTO.proyecto.nombre.trim();

            this.editProyecto = true;
            this.fecthTotalHorasIimputadasTipoActividad21(this.proyectoDTO.proyecto.idProyectoPadre, userLogged) 
              .then(totalHoras => { 
                if (totalHoras != '0' || totalHoras != 0) { 
                  if(this.proyectoDTO.proyecto.idProyectoPadre!=0){
                    this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lIasAvisoMigracion', { totalHoras: totalHoras }), false, false); 
                  }
                } 
              }) 

              /** Guardando datos de rentabilidad.. **/
            /**
             * En el caso de que se haya renderizado el componente de rentabilidad también guardo los datos y hago comprobaciones
             * Esto se ha añadido porque cuando se estaba usando el método save sin haber entrado a la pestaña de rentabilidad aparecían errores de consola
             * ya que se estaban usando datos de rentabilidad en el guardado que no habian sido renderizados
             */

            if (((typeof this.$refs.rentabilidad) != 'undefined') /*&& ((typeof this.$refs.planning) == 'undefined')*/) {

              //Se debe comprobar que exista un valor para el Valor de Oferta, si no, fallará el back. En el caso de que el usuario...
            //...no introduzca valores en las cajas de Seguimiento, estas se guardarán a cero en vez de "undefined", lo que... 
            //...consigue que se pueda guardar el proyecto tanto si se rellenan las cajas como si no.
              if(typeof this.$refs.rentabilidad._data.estadoRentabilidad.valorOferta == 'undefined')
              {
                this.$refs.rentabilidad.estadoRentabilidad.rentabilidadActualFinal = 0
                this.$refs.rentabilidad.estadoRentabilidad.rentabilidadFechaFin = 0
                this.$refs.rentabilidad.estadoRentabilidad.rentabilidadFechaFinGarantia = 0
                this.$refs.rentabilidad.estadoRentabilidad.rentabilidadInicial = 0
                this.$refs.rentabilidad.estadoRentabilidad.rentabilidadMinimaObjetivo = 0
                this.$refs.rentabilidad.estadoRentabilidad.valorOferta = 0
              }
              if (typeof this.$refs.rentabilidad._data.estadoRentabilidad.valorOferta != 'undefined') {
                this.message = this.$t("lSavingProfitability");

                //ACUERDO = 4, PEDIDO = 6, PROPUESTA = 3 
                if ((this.proyectoDTO.proyecto.idEstadoProyecto === ACUERDO || this.proyectoDTO.proyecto.idEstadoProyecto === PEDIDO || this.proyectoDTO.proyecto.idEstadoProyecto === PROPUESTA) &&
                  (this.roles.includes("ROLE_RESP_COMERCIAL") ||
                    this.roles.includes("ROLE_JEFE_PROYECTO") ||
                    this.roles.includes("ROLE_DIRECTOR") ||
                    this.roles.includes("ROLE_ADMIN"))) {

                  //Guardado de los grados de ejecución
                  //En el caso de que no se cumpla que la suma del grado de avance sea 100...
                  //if (this.$refs.rentabilidad.ejecuciones !== null && !this.proveProgressDegree(this.$refs.rentabilidad.ejecuciones)) {
                    //this.desactivarSpinner()
                    //this.gestionAvisos('warning', this.$t('lAttention'), this.$t('lProgressDegree'), false, false)
                    //return //Corto el método

                // } else {
                    this.message = this.$t("lSavingProfitability");
                    this.activarSpinner()
                    //this.$refs.rentabilidad.saveEjecuciones()

                    /*********************************************************
                     * Modificación: se realiza directamente la llamada sin  *
                     * utilizar this.$refs.rentabilidad.saveEjecuciones()    *
                     * debido a problemas con la llamada. También se han     *
                     * comentado las líneas 2938 a 2944 porque ahora en      *
                     * Seguimiento no es necesario que se compruebe el       *
                     * grado de avance, solo tiene sentido en Planning.      *
                     *********************************************************/

                    this.proyectoDTO.proyecto.idProyecto = this.$route.params.id 

                    /*********************************************************
                     * Modificación: para el dígito de Valor de Oferta se    *
                     * cambia la coma por el punto para el formato adecuado  *
                     * del Backend y se realiza la conversión a float.       *
                     *********************************************************/

                    /*if(this.$refs.rentabilidad.estadoRentabilidad.valorOferta != 0 || 
                        !Number.isInteger(this.$refs.rentabilidad.estadoRentabilidad.valorOferta))
                    {
                      let valOfSinComa = this.$refs.rentabilidad.estadoRentabilidad.valorOferta.replace(',', '.');
                      let valOf = parseFloat(valOfSinComa);
                      this.$refs.rentabilidad.estadoRentabilidad.valorOferta = valOf;
                    }*/

                    //Se convierte a número para que al Backend llegue un número sin el punto, que es el separador de miles.
                    this.$refs.rentabilidad.estadoRentabilidad.valorOferta = this.stringToNumber(this.$refs.rentabilidad.estadoRentabilidad.valorOferta)

                    
                    let ProyectoEstadoRentabilidadDTO = null;
                    
                    if(this.planningVacia){
                      ProyectoEstadoRentabilidadDTO = {
                        ejecuciones: this.$refs.rentabilidad.ejecuciones,
                        estadoRentabilidad: this.$refs.rentabilidad.estadoRentabilidad,                  
                      }
                      
                    }else{
                      ProyectoEstadoRentabilidadDTO = {
                        ejecuciones: {},
                        estadoRentabilidad: this.$refs.rentabilidad.estadoRentabilidad,                  
                      }
                    }
                    consultasRentabilidadService.saveEjecuciones(this.proyectoDTO.proyecto.idProyecto, ProyectoEstadoRentabilidadDTO, userLogged)
                    .then((data) => {})
                    .catch((error) => {
                      /*this.gestionAvisos(
                        "error",
                        this.$t("tErrorAlert"),
                        this.$t("e" + error.response.headers["errorKey"]),
                        false,
                        false
                      );*/
                    });
                      /*if(this.$refs.planning != undefined){
                        await this.$refs.planning.saveEjecuciones();
                      }*/
                }

              }
            }

            /***************************************************************************************
            * Modificacion: se ha añadido una nueva pestaña en proyectos para ver la planificación *
            * inicial de estos, una vez se guarda la planning, se actualizará la rentabilidad, si  *
            * se hacen cambios en rentabilidad, no se modificará la planning.                      *
            ****************************************************************************************/

            /** Guardando datos de planning.. **/

            if ((typeof this.$refs.planning) != 'undefined') {
              // Forzar actualización de totales y sincronización de datos recalculados
              if (typeof this.$refs.planning.updateTotals === 'function') {
                this.$refs.planning.updateTotals();
              }
              // Se debe comprobar que exista un valor del valor de oferta, si no, fallará el back
              if (typeof this.$refs.planning._data.estadoRentabilidad.valorOferta != 'undefined') {
                this.message = this.$t("lSavingProfitability");

                //ACUERDO = 4, PEDIDO = 6, PROPUESTA = 3 */
                if ((this.proyectoDTO.proyecto.idEstadoProyecto === ACUERDO || this.proyectoDTO.proyecto.idEstadoProyecto === PEDIDO || this.proyectoDTO.proyecto.idEstadoProyecto === PROPUESTA) &&
                  (this.roles.includes("ROLE_RESP_COMERCIAL") ||
                    this.roles.includes("ROLE_JEFE_PROYECTO") ||
                    this.roles.includes("ROLE_DIRECTOR") ||
                    this.roles.includes("ROLE_ADMIN"))) {

                  //Guardado de los grados de ejecución
                  // Se elimina el warning y la confirmación: se guarda directamente aunque el grado de avance no sea 100%
                  if (!this.validatePlanningTotals()) {
                    this.desactivarSpinner();
                    return;
                  }

                  this.message = this.$t("lSavingProfitability");
                  this.activarSpinner();
                  await this.$refs.planning.saveEjecuciones();
                }

              }
            }

            

            this.message = this.$t("lSavingProject");
            
            /**************************************************************
             * Modificación: antes de actualizar el proyecto en BBDD, se  *
             * actualiza la fecha de garantía para el PL del proyecto. 
             * Se ha cambiado el funcionamiento actual. Ahora no se valora el
             * puesto 13, sino que sea el RT actual del proyecto   *
             **************************************************************/

            /*for (let i = 0; i < this.proyectoDTO.empleadosEquipo.length; i++) {
              const empleado = this.proyectoDTO.empleadosEquipo[i];
              // Actualiza la fecha de fin solo para el Project Leader actual
              if (empleado.idCiaEmpleado === this.proyectoDTO.proyecto.idCiaRT && 
                  empleado.estado === 1) {
                    empleado.fechaFin = this.proyectoDTO.proyecto.fechaGarantia || this.proyectoDTO.proyecto.fechaFin;
              }
            }

            /*****************************************************
             * Modificación: se hace uso de un timer para evitar *
             * que se obtenta la información del proyeto antes   *
             * de haber guardado la información de Seguimiento   *
             * y de Planning, y que por tanto, de error.         *
             *****************************************************/

            this.timer = setTimeout(async () => { 

              /****************************************************************
               * Modificación: se comprueba si las fechas han cambiado, de    *
               * ser así, se comprueba primero si hay Planning y si alguna    *
               * de las fechas nuevas incumple el rango de esta, de no ser    *
               * así, se pasará a comprobar las imputaciones del proyecto,    *
               * para ver si la fecha de inicio es mayor que la de la primera *
               * imputación, y si la fecha fin, es menor que la de            *
               * la última imputación.                                        *
               ****************************************************************/

              let fechaInicioActual = this.proyectoDTO.proyecto.fechaInicio;
              let fechaFinActual = this.proyectoDTO.proyecto.fechaFin;

              let fechaInicioActualMes = null;
              let fechaFinActualMes = null;
              let fechaInicioOriginalMes = null;
              let fechaFinOriginalMes = null;

              if(this.fechaInicioOriginal!=null && this.fechaFinOriginal!=null){

                fechaInicioActualMes = fechaInicioActual.substring(0,7);
                fechaInicioOriginalMes = this.fechaInicioOriginal.substring(0,7)

                fechaFinActualMes = fechaFinActual.substring(0,7);
                fechaFinOriginalMes = this.fechaFinOriginal.substring(0,7)
              }

              let fechaInicioComprobar = null;
              let fechaFinComprobar = null;
              await this.comprobarValoresPlanning();
              
              
          

              if(this.editProyecto == true && (this.fechaInicioOriginal != null && this.fechaFinOriginal != null) 
                && (fechaInicioActual != this.fechaInicioOriginal || fechaFinActual != this.fechaFinOriginal)
                //&& (this.responseValores || this.responseValoresEjecuciones)
                ){

                    const fechaFinDiaUno = this.fechaFinOriginal.slice(0,8) + "01";

                    proyectoService.comprobarRangoMesesPlanning(this.proyectoDTO.proyecto.idProyecto, userLogged)
                    .then((response) => {

                    let mesesPlanning = response.data;
                    
                    //Se comprobarán las de Planning si ésta existe, y si además alguna de las fechas, o ambas, incumplen.
                    if(mesesPlanning != null && ((fechaInicioActual > mesesPlanning[0]) || (fechaFinActual < mesesPlanning[1])))
                    {  
                      fechaInicioComprobar = mesesPlanning[0];
                      fechaFinComprobar = mesesPlanning[1];
                    }                  
                  
                    proyectoService.comprobarImputacionesProyecto(this.proyectoDTO.proyecto.idProyecto, userLogged)
                    .then((response) => {

                    let fechasImputaciones = response.data;
                    
                    if(mesesPlanning == null) //Solo se cogeran las fechas de las imputaciones en el caso de no haber Planning.
                    {
                      fechaInicioComprobar = fechasImputaciones[0];
                      fechaFinComprobar = fechasImputaciones[1];
                    }
                    
                    
                    
                    //1- MODIFICACION AMBAS FECHAS
                    if((fechaInicioActual != this.fechaInicioOriginal) && (fechaFinActual != this.fechaFinOriginal) && 
                    (this.responseValores || this.responseValoresEjecuciones)){
                        //Se comprueba si ambas incumplen.
                        if(((fechaInicioActual > fechasImputaciones[0]) && (fechaFinActual < fechasImputaciones[1]))
                            || (fechaInicioActualMes != fechaInicioOriginalMes && fechaFinActualMes != fechaFinOriginalMes))
                        {        
                          if(mesesPlanning == null)
                          {
                            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraYSegundaImputacion',  
                            { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString(), 
                            fechaImputacionFin: new Date(fechaFinComprobar).toLocaleDateString() }), false, false)
                          }
                          else if(this.responseValores){
                            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraYSegundaImputacionPlanning',  
                              { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString(), 
                              fechaImputacionFin: new Date(fechaFinDiaUno).toLocaleDateString() }), false, false)
                          }
                          else if(this.responseValoresEjecuciones){
                            if(this.proyectoDTO.proyecto.fechaGarantia!=null){
                              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraImputacion',  
                              { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString() }), false, false)
                            }else{
                              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraYSegundaImputacion',  
                              { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString(), 
                              fechaImputacionFin: new Date(fechaFinDiaUno).toLocaleDateString() }), false, false)
                            }
                            
                          }                 

                          this.desactivarSpinner();
                        }
                        //Se comprueba si solo incumple la de inicio.
                        else if((fechaInicioActual > fechaInicioComprobar) && !(fechaFinActual < fechaFinComprobar))
                        {
                          if(mesesPlanning == null)
                          {
                            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraImputacion',  
                            { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString() }), false, false)
                          }
                          else if(this.responseValores)
                          {
                            //if(responseValores.data){
                              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraImputacionPlanning',  
                              { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString() }), false, false)
                          }
                          else if(this.responseValoresEjecuciones){
                            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraImputacion',  
                            { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString() }), false, false)
                          }                 
                          this.desactivarSpinner();
                        }
                        //Se comprueba si solo incumple la de fin.
                        else if(!(fechaInicioActual > fechaInicioComprobar) && (fechaFinActual < fechaFinComprobar))
                        {
                          if(mesesPlanning == null)
                          {
                            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertUltimaImputacion', 
                            { fechaImputacionFin: new Date(fechaFinComprobar).toLocaleDateString()}), false, false)
                          }
                          else if(this.responseValores)
                          {
                              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertUltimaImputacionPlanning', 
                              { fechaImputacionFin: new Date(fechaFinComprobar).toLocaleDateString()}), false, false)
                          }
                          else if(this.responseValoresEjecuciones){
                            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertUltimaImputacion', 
                            { fechaImputacionFin: new Date(fechaFinComprobar).toLocaleDateString()}), false, false)
                          }                 
                          this.desactivarSpinner();
                        }
                        //Se comprueba si ambas son correctas, entonces se actualizará el proyecto si no hay problemas con las fechas de 
                        //las imputaciones.
                        else
                        {
                          //COMPROBACION DE IMPUTACIONES TRAS HABER COMPROBADO FECHAS DE PLANNING.
                          if((mesesPlanning != null) && (fechasImputaciones != null))
                          {
                            fechaInicioComprobar = fechasImputaciones[0];
                            fechaFinComprobar = fechasImputaciones[1];

                            //Se comprueba si ambas incumplen.
                            if((fechaInicioActual > fechaInicioComprobar) && (fechaFinActual < fechaFinComprobar))
                            {      
                              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraYSegundaImputacion',  
                              { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString(), 
                              fechaImputacionFin: new Date(fechaFinComprobar).toLocaleDateString() }), false, false)
                              
                              this.desactivarSpinner();
                            }
                            //Se comprueba si solo incumple la de inicio.
                            else if((fechaInicioActual > fechaInicioComprobar) && !(fechaFinActual < fechaFinComprobar))
                            { 
                              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraImputacion',  
                              { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString() }), false, false)
  
                              this.desactivarSpinner();
                            }
                            //Se comprueba si solo incumple la de fin.
                            else if(!(fechaInicioActual > fechaInicioComprobar) && (fechaFinActual < fechaFinComprobar))
                            {
                              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertUltimaImputacion', 
                              { fechaImputacionFin: new Date(fechaFinComprobar).toLocaleDateString()}), false, false)

                              this.desactivarSpinner();
                            }
                            else
                            {
                              /** Actualizando los demás datos del proyecto.. **/
                              this.actualizarEstadosEquipoDeTrabajo()
                              proyectoService.updateProject(this.proyectoDTO.proyecto.idProyecto, this.proyectoDTO,userLogged)
                                .then((response) => {                       
                                  console.log("PROYECTO DTO: ", this.proyectoDTO);
                                  this.seHaGuardado = true;
                                  this.proyectoEditado = true
                                })
                                .catch((error) => {

                                  this.getProjectInfo()
                                  if (this.proyectoDTO.proyecto.idEstadoProyecto === 4) {

                                    this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1370'), false, false)
                                  }
                                  else if (this.proyectoDTO.proyecto.idEstadoProyecto === 6 &&
                                    ((this.proyectoDTO.ofertas != null && this.proyectoDTO.pedidos == null) ||
                                      (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos == null)|| 
                                      (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos != null)
                                    )) {
                                    this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1928'), false, false)
                                  }
                                  else if (this.proyectoDTO.proyecto.idEstadoProyecto === 4 && !this.roles.includes("ROLE_ADMIN")) {
                                    this.gestionAvisos('warning', this.$t('tLackOfData2FillIn'),
                                      this.$t('tLackOfData3CreateAProject'), false, false)
                                  }
                                  else if(this.proyectoDTO.proyecto.idEstadoProyecto === 3){
                                    this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                                  }
                                  else {
                                    this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data["errorKey"]), false, false)
                                  }
                                })
                                .finally(() => {
                                  this.rentabilidadKey++;
                                  this.disableEstadoProyecto = true
                                  this.proyectoDTO.proyecto.idEstadoProyecto = 3
                                  this.creatingProject = false
                                  this.disabledTabs = [false, false, false, false, false, false]
                                  this.desactivarSpinner()
                                  this.eliminarPlanningFueraFecha();
                                  this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                                  this.getProjectInfo() 
                                })
                            }
                          }
                          //SI NO HABIA PLANNING O NO HABIA PROBLEMAS CON SUS FECHAS, SE ACTUALIZA EL PROYECTO TRAS LAS COMPROBACIONES
                          //CON LAS FECHAS DE IMPUTACIONES.
                          else
                          {                          
                            /** Actualizando los demás datos del proyecto.. **/
                            this.actualizarEstadosEquipoDeTrabajo();
                            proyectoService.updateProject(this.proyectoDTO.proyecto.idProyecto, this.proyectoDTO,userLogged)
                              .then((response) => {                       
                                console.log("PROYECTO DTO: ", this.proyectoDTO);
                                this.seHaGuardado = true;
                                this.proyectoEditado = true
                              })
                              .catch((error) => {

                                this.getProjectInfo() 
                                if (this.proyectoDTO.proyecto.idEstadoProyecto === 4) {

                                  this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1370'), false, false)
                                }
                                else if (this.proyectoDTO.proyecto.idEstadoProyecto === 6 &&
                                  ((this.proyectoDTO.ofertas != null && this.proyectoDTO.pedidos == null) ||
                                    (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos == null)|| 
                                    (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos != null)
                                  )) {
                                  this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1928'), false, false)
                                }
                                else if (this.proyectoDTO.proyecto.idEstadoProyecto === 4 && !this.roles.includes("ROLE_ADMIN")) {
                                  this.gestionAvisos('warning', this.$t('tLackOfData2FillIn'),
                                    this.$t('tLackOfData3CreateAProject'), false, false)
                                }
                                else if(this.proyectoDTO.proyecto.idEstadoProyecto === 3){
                                  this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                                }
                                else {
                                  this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data["errorKey"]), false, false)
                                }
                              })
                              .finally(() => {
                                this.rentabilidadKey++;
                                this.disableEstadoProyecto = true
                                this.proyectoDTO.proyecto.idEstadoProyecto = 3
                                this.creatingProject = false
                                this.disabledTabs = [false, false, false, false, false, false]
                                let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
                                this.desactivarSpinner()
                                this.eliminarPlanningFueraFecha();
                                this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                                this.getProjectInfo() 
                              })
                          }
                        }
                    }
                    //2- MODIFICACION DE SOLO UNA DE LAS FECHAS
                    else
                    {
                      
                        //Se comprueba si la que se ha editado es la de inicio.
                        if((fechaInicioActualMes != fechaInicioOriginalMes) && (fechaInicioActual > fechaInicioComprobar)
                          && (this.responseValores || this.responseValoresEjecucion))
                        {
                          if(mesesPlanning == null)
                          {
                            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraImputacion',  
                            { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString() }), false, false)       
                          }
                          else if(this.responseValores){
                              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraImputacionPlanning',  
                              { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString() }), false, false)   
                          }
                          else if(this.responseValoresEjecuciones){
                            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraImputacion',  
                              { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString() }), false, false)
                          }                 
                          this.desactivarSpinner();
                        }
                        //Se comprueba si la que se ha editado es la de fin.
                        else if ((fechaFinActualMes != fechaFinOriginalMes) && (fechaFinActual < fechaFinComprobar)
                          && (this.responseValores || this.responseValoresEjecucion))
                        {
                          if(mesesPlanning == null)
                          {
                            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertUltimaImputacion',  
                            { fechaImputacionFin: new Date(fechaFinActual).toLocaleDateString() }), false, false)  
                          }
                          else if(this.responseValores){
                              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertUltimaImputacionPlanning',  
                              { fechaImputacionFin: new Date(fechaFinDiaUno).toLocaleDateString() }), false, false)  

                          }else if(this.responseValoresEjecuciones){
                            this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertUltimaImputacion',  
                              { fechaImputacionFin: new Date(fechaFinActual).toLocaleDateString() }), false, false)
                          }                 
                          
                          this.desactivarSpinner();
                        }
                        //Se comprueba si ambas son correctas, entonces se actualizará el proyecto si no hay problemas con las fechas de 
                        //las imputaciones.
                        else
                        {
                          //COMPROBACION DE IMPUTACIONES TRAS HABER COMPROBADO FECHAS DE PLANNING.
                          if((mesesPlanning != null) && (this.responseValoresEjecuciones))
                          {
                            fechaInicioComprobar = fechasImputaciones[0];
                            fechaFinComprobar = fechasImputaciones[1];              

                            //Se comprueba si la que se ha editado es la de inicio.
                            if((fechaInicioActual != this.fechaInicioOriginal) && (fechaInicioActual > fechaInicioComprobar))
                            {
                              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertPrimeraImputacion',  
                              { fechaImputacionInicio: new Date(fechaInicioComprobar).toLocaleDateString() }), false, false)       
                                             
                              this.desactivarSpinner();
                            }
                            //Se comprueba si la que se ha editado es la de fin.
                            else if ((fechaFinActual != this.fechaFinOriginal) && (fechaFinActual < fechaFinComprobar))
                            {      
                              this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lEditDatesAlertUltimaImputacion',  
                              { fechaImputacionFin: new Date(fechaFinComprobar).toLocaleDateString() }), false, false)  
                              
                              this.desactivarSpinner();
                            }

                            else
                            {
                              /** Actualizando los demás datos del proyecto.. **/
                              this.actualizarEstadosEquipoDeTrabajo();
                              proyectoService.updateProject(this.proyectoDTO.proyecto.idProyecto, this.proyectoDTO,userLogged)
                                .then((response) => {                       
                                  console.log("PROYECTO DTO: ", this.proyectoDTO);
                                  this.seHaGuardado = true;
                                  this.proyectoEditado = true
                                })
                                .catch((error) => {

                                  this.getProjectInfo() 
                                  if (this.proyectoDTO.proyecto.idEstadoProyecto === 4) {

                                    this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1370'), false, false)
                                  }
                                  else if (this.proyectoDTO.proyecto.idEstadoProyecto === 6 &&
                                    ((this.proyectoDTO.ofertas != null && this.proyectoDTO.pedidos == null) ||
                                      (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos == null)|| 
                                      (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos != null)
                                    )) {
                                    this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1928'), false, false)
                                  }
                                  else if (this.proyectoDTO.proyecto.idEstadoProyecto === 4 && !this.roles.includes("ROLE_ADMIN")) {
                                    this.gestionAvisos('warning', this.$t('tLackOfData2FillIn'),
                                      this.$t('tLackOfData3CreateAProject'), false, false)
                                  }
                                  else if(this.proyectoDTO.proyecto.idEstadoProyecto === 3){
                                    this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                                  }
                                  else {
                                    this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data["errorKey"]), false, false)
                                  }
                                })
                                .finally(() => {
                                  this.rentabilidadKey++;
                                  this.disableEstadoProyecto = true
                                  this.proyectoDTO.proyecto.idEstadoProyecto = 3
                                  this.creatingProject = false
                                  this.disabledTabs = [false, false, false, false, false, false]
                                  this.desactivarSpinner()
                                  this.eliminarPlanningFueraFecha();
                                  
                                  this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                                  this.getProjectInfo() 
                                })
                            }
                          }
                          //SI NO HABIA PLANNING O NO HABIA PROBLEMAS CON SUS FECHAS, SE ACTUALIZA EL PROYECTO TRAS LAS COMPROBACIONES
                          //CON LAS FECHAS DE IMPUTACIONES.
                          else
                          {
                            /** Actualizando los demás datos del proyecto.. **/
                            this.actualizarEstadosEquipoDeTrabajo();
                            proyectoService.updateProject(this.proyectoDTO.proyecto.idProyecto, this.proyectoDTO,userLogged)
                              .then((response) => {                       
                                this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                                console.log("PROYECTO DTO: ", this.proyectoDTO);
                                this.seHaGuardado = true;
                                this.proyectoEditado = true
                              })
                              .catch((error) => {

                                this.getProjectInfo()
                                if (this.proyectoDTO.proyecto.idEstadoProyecto === 4) {

                                  this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1370'), false, false)
                                }
                                else if (this.proyectoDTO.proyecto.idEstadoProyecto === 6 &&
                                  ((this.proyectoDTO.ofertas != null && this.proyectoDTO.pedidos == null) ||
                                    (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos == null)|| 
                                    (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos != null)
                                  )) {
                                  this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1928'), false, false)
                                }
                                else if (this.proyectoDTO.proyecto.idEstadoProyecto === 4 && !this.roles.includes("ROLE_ADMIN")) {
                                  this.gestionAvisos('warning', this.$t('tLackOfData2FillIn'),
                                    this.$t('tLackOfData3CreateAProject'), false, false)
                                }
                                /*else if(this.proyectoDTO.proyecto.idEstadoProyecto === 3){
                                  this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                                }*/
                                else {
                                  this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data["errorKey"]), false, false)
                                }
                              })
                              .finally(() => {
                                this.rentabilidadKey++;
                                this.disableEstadoProyecto = true
                                this.proyectoDTO.proyecto.idEstadoProyecto = 3
                                this.creatingProject = false
                                this.disabledTabs = [false, false, false, false, false, false]
                                this.desactivarSpinner()
                                this.eliminarPlanningFueraFecha();
                                //this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                                this.getProjectInfo();
                                
                              })
                          }
                        }
                    
                  }
                  })
                })
              }
              else
              {             
                /** Actualizando los demás datos del proyecto.. **/
                this.actualizarEstadosEquipoDeTrabajo();
                proyectoService.updateProject(this.proyectoDTO.proyecto.idProyecto, this.proyectoDTO,userLogged)
                  .then((response) => {
                    this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                    this.seHaGuardado = true;
                    this.proyectoEditado = true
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
                    if (this.proyectoDTO.proyecto.idEstadoProyecto === 4) {

                      this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1370'), false, false)
                    }
                    else if (this.proyectoDTO.proyecto.idEstadoProyecto === 6 &&
                      ((this.proyectoDTO.ofertas != null && this.proyectoDTO.pedidos == null) ||
                        (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos == null)|| 
                        (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos != null)
                      )) {
                      this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1928'), false, false)
                    }
                    else if (this.proyectoDTO.proyecto.idEstadoProyecto === 4 && !this.roles.includes("ROLE_ADMIN")) {
                      this.gestionAvisos('warning', this.$t('tLackOfData2FillIn'),
                        this.$t('tLackOfData3CreateAProject'), false, false)
                    } 
                    else if(this.proyectoDTO.proyecto.idEstadoProyecto === 3 && (empleadoRC.fechaBajaCia!=null || empleadoRT.fechaBajaCia!=null)){
                      this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data["errorKey"]), false, false)
                    }
                    //Si el usuario entra en Seguimiento, no introduce datos en las cajas e intenta guardar, se guardará con éxito y solo...
                  //...se mostrará un warning indicando que no se introdujeron valores en las cajas.
                    else if(this.proyectoDTO.proyecto.idEstadoProyecto === 3){
                      this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
                    }
                    else if(this.proyectoDTO.proyecto.idEstadoProyecto === 5){
                      this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t(error.response.data.message), false, false)
                    }
                    else {
                      this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data["errorKey"]), false, false)
                    }
                  })
                  .finally(() => {
                    /****************************************************************************************************
                     * Modificación: para el caso de dar de alta un nuevo proyecto, para cuando se recargue la página,  *
                     * se habilitan todas las pestañas y que se muestre el estado del proyecto (será Propuesta).        *
                     ****************************************************************************************************/
                    this.disableEstadoProyecto = true
                    this.proyectoDTO.proyecto.idEstadoProyecto = 3
                    this.creatingProject = false
                    this.disabledTabs = [false, false, false, false, false, false]
                    this.desactivarSpinner()
                    this.getProjectInfo() //Para evitar campos a null en el Eq.Trabajo (concretamente el RT) al recargar tras guardado.
                  })
              }

            }, 2000)
          } else {
            proyectoService.pasarActividad(this.proyectoDTO.proyecto.idProyectoPadre,userLogged)
              .then((result) => {
                if (result.data.length === 0) {
                  const idCiaRT = this.proyectoDTO.proyecto.idCiaRT;
                  this.proyectoDTO.empleadosEquipo = this.proyectoDTO.empleadosEquipo.filter(e => e.idCiaEmpleado === idCiaRT);

                  this.actualizarEstadosEquipoDeTrabajo()
                  proyectoService.saveNewProject(this.proyectoDTO, false,false,userLogged)
                    .then(() => {
                      this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
                      this.altaRedireccionEditar(this.proyectoDTO.proyecto.nombre);
                    })
                    .catch((error) => {
                      if (error.response.data.errorKey == "9999")
                        this.gestionAvisos('warning', "Error en la creación", error.response.data.message, false, false)
                      else
                        this.gestionAvisos('warning', this.$t('tErrorAlert'), this.$t('e' + error.response.data.errorKey), false, false)
                    })
                    .finally(() => {
                      this.desactivarSpinner()
                    })
                } else {

                  if (this.proyectoDTO.proyecto.idProyectoPadre == 0) {

                    /*********************************************************************
                     * Modificación: se controlan los envíos de las fechas de inicio y   *
                     * de fin con el formato DD/MM/AAAA, ya que el back así lo requiere. *
                     *********************************************************************/

                    let f //Variable que recogerá el valor para la fecha fin para el Jefe de Proyecto y el Responsable Técnico.
                    if(this.proyectoDTO.proyecto.fechaGarantia == null)
                    {
                        f = this.proyectoDTO.proyecto.fechaFin
                    }
                    else
                    {
                        f = this.proyectoDTO.proyecto.fechaGarantia
                    }
                    let fechaDeFin = f.split('-')
                    let fechaDeFinRT = fechaDeFin[2] + "/" + fechaDeFin[1] + "/" + fechaDeFin[0];
                    let fechaDeInicio = this.proyectoDTO.proyecto.fechaInicio.split('-')
                    let fechaDeInicioRT = fechaDeInicio[2] + "/" + fechaDeInicio[1] + "/" + fechaDeInicio[0];

                    this.proyectoDTO.empleadosEquipo[0].fechaInicio = fechaDeInicioRT
                    this.proyectoDTO.empleadosEquipo[0].fechaFin = fechaDeFinRT
                    const idCiaRT = this.proyectoDTO.proyecto.idCiaRT;
                    this.proyectoDTO.empleadosEquipo = this.proyectoDTO.empleadosEquipo.filter(e => e.idCiaEmpleado === idCiaRT);

                    this.actualizarEstadosEquipoDeTrabajo()
                    proyectoService.saveNewProject(this.proyectoDTO, false, false,userLogged)
                      .then(() => {
                        this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false)
                        this.timer = setTimeout(() => { 
                          this.altaRedireccionEditar(this.proyectoDTO.proyecto.nombre); 
                        }, 500) 
                      })
                      .catch((error) => {
                        if (error.response.data.errorKey == "9999")
                          this.gestionAvisos('warning', "Error en la creación", error.response.data.message, false, false)
                        else
                          this.gestionAvisos('warning', this.$t('tErrorAlert'), this.$t('e' + error.response.data.errorKey), false, false)
                      }).finally(() => {
                        this.desactivarSpinner()
                      })
                  } else {
                    this.migracionModule(this.proyectoDTO.proyecto.idProyectoPadre, userLogged);
                  }
                }
              })
          }

          if (this.sumaOfertaValida != false) { 
            this.rentabilidadKey++ //Para cargar automáticamente los datos de rentabilidad al Guardar el proyecto. 
          } 

        } else { 
          this.gestionAvisos('warning', this.$t('tErrorAlert'), this.$t('lIAsAvisoSumaOfertaNoValida'), false, false); 
          this.desactivarSpinner(); 
        } 
      } else { 
        this.gestionAvisos('warning', this.$t('tErrorAlert'), this.$t('lIAsAvisoFechasNoValidas'), false, false); 
      }
    },

    migracionModule(proyecto, user) { 
      // Obtiene el total de horas imputadas y luego muestra el diálogo de confirmación 
      this.fecthTotalHorasIimputadasTipoActividad21(proyecto, user) 
        .then(totalHoras => { 
          if (totalHoras == '0' || totalHoras == 0) { 
            this.activarSpinner() 

            /********************************************************************* 
            * Modificación: se controlan los envíos de las fechas de inicio y   * 
            * de fin con el formato DD/MM/AAAA, ya que el back así lo requiere. * 
            *********************************************************************/ 
            let f //Variable que recogerá el valor para la fecha fin para el Jefe de Proyecto y el Responsable Técnico. 
            if (this.proyectoDTO.proyecto.fechaGarantia == null) { 
              f = this.proyectoDTO.proyecto.fechaFin 
            } 
            else { 
              f = this.proyectoDTO.proyecto.fechaGarantia 
            } 
            let fechaDeFin = f.split('-') 
            let fechaDeFinRT = fechaDeFin[2] + "/" + fechaDeFin[1] + "/" + fechaDeFin[0]; 
            let fechaDeInicio = this.proyectoDTO.proyecto.fechaInicio.split('-') 
            let fechaDeInicioRT = fechaDeInicio[2] + "/" + fechaDeInicio[1] + "/" + fechaDeInicio[0]; 

            this.proyectoDTO.empleadosEquipo[0].fechaInicio = fechaDeInicioRT 
            this.proyectoDTO.empleadosEquipo[0].fechaFin = fechaDeFinRT 

            this.activarSpinner() 
            const idCiaRT = this.proyectoDTO.proyecto.idCiaRT;
            this.proyectoDTO.empleadosEquipo = this.proyectoDTO.empleadosEquipo.filter(e => e.idCiaEmpleado === idCiaRT);

            this.actualizarEstadosEquipoDeTrabajo();
            proyectoService.saveNewProject(this.proyectoDTO, false, false, user) 
              .then(() => { 
                this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false) 
                this.timer = setTimeout(() => { 
                  this.altaRedireccionEditar(this.proyectoDTO.proyecto.nombre); 
                }, 1000) 
              }) 
              .catch((error) => { 
                if (error.response.data.errorKey == "9999") 
                  this.gestionAvisos('warning', "Error en la creación", error.response.data.message, false, false) 
                else 
                  this.gestionAvisos('warning', this.$t('tErrorAlert'), this.$t('e' + error.response.data.errorKey), false, false) 
              }).finally(() => { 
                this.desactivarSpinner() 
              }) 
          } else { 
            /*********  
                * Funcionamiento del modal de migración sin confirmación de traspaso de horas.  
                * Las horas se pasarán automáticamente. En el modal se avisa que las horas de  
                * Desarrollo de Producto se pasarán al nuevo proyecto.  
                */ 
               if(this.proyectoDTO.proyecto.idProyectoPadre!=0){
                this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lIasAvisoMigracion', { totalHoras: totalHoras }), false, false); 
               }
            const idCiaRT = this.proyectoDTO.proyecto.idCiaRT;
            this.proyectoDTO.empleadosEquipo = this.proyectoDTO.empleadosEquipo.filter(e => e.idCiaEmpleado === idCiaRT);

            this.actualizarEstadosEquipoDeTrabajo();
            proyectoService.saveNewProject(this.proyectoDTO, true, true, user) 
              .then(() => { 
                this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false) 
                this.timer = setTimeout(() => { 
                  this.altaRedireccionEditar(this.proyectoDTO.proyecto.nombre); 
                }, 1000) 
              }) 
              .catch((error) => { 
                if (error.response.data.errorKey == "9999") { 
                  this.gestionAvisos('warning', "Error en la creación", error.response.data.message, false, false) 
                } else 
                  this.gestionAvisos('warning', this.$t('tErrorAlert'), this.$t('e' + error.response.data.errorKey), false, false) 
              }).finally(() => { 
                this.desactivarSpinner() 
              })  

            /*************************  
              * **********************
              * Funcionamiento del modal en el que se consulta al usuario si quiere  
              * migrar las horas de Desarrollo de Producto del Proyecto Padre al Proyecto Hijo.  
              * ***********************
            ***************************/ 

            /*this.gestionAvisos('question', this.$t('tConfirm'), this.$t('lIasProyectoPadre', { totalHoras: totalHoras }), false, true); 
            this.$refs.modalDialog.popUpPromise() 
              .then((result) => { 
                if (result.isConfirmed) { 
                  this.activarSpinner() 
                  proyectoService.saveNewProject(this.proyectoDTO, true, true,userLogged) 
                    .then(() => { 
                      this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false) 
                      this.altaRedireccionEditar(this.proyectoDTO.proyecto.nombre); 
                    }) 
                    .catch((error) => { 
                      if (error.response.data.errorKey == "9999") 
                        this.gestionAvisos('warning', "Error en la creación", "El padre del proyecto ya tiene un hijo, se debe asignar a éste o al proyecto 0", false, false) 
                      else 
                        this.gestionAvisos('warning', this.$t('tErrorAlert'), this.$t('e' + error.response.data.errorKey), false, false) 
                    }) 
                    .finally(() => { 
                      this.desactivarSpinner() 
                    }) 
                } else { 
                  this.activarSpinner() 
                  proyectoService.saveNewProject(this.proyectoDTO, false, false,userLogged) 
                    .then(() => { 
                      this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lRegisterAlert'), false, false) 
                      this.altaRedireccionEditar(this.proyectoDTO.proyecto.nombre); 
                    }) 
                    .catch((error) => { 
                      if (error.response.data.errorKey == "9999") 
                        this.gestionAvisos('warning', "Error en la creación", "El padre del proyecto ya tiene un hijo, se debe asignar a éste o al proyecto 0", false, false) 
                      else 
                        this.gestionAvisos('warning', this.$t('tErrorAlert'), this.$t('e' + error.response.data.errorKey), false, false) 
                    }).finally(() => { 
                      this.desactivarSpinner() 
                    }) 
                } 
              })*/ 
          } 
          //this.desactivarSpinner() 
        }) 
        .catch((error) => { 
          // Manejo del error, si la promesa es rechazada 
          this.gestionAvisos('warning', this.$t('tErrorAlert'), this.$t('e' + error.response.headers["errorKey"]), false, false) 
        }); 
    }, 

    /************************************* Método comprobarFechaImputaciones21() **********************************
    * Comprueba si las fechas de inicio y de fin del nuevo proyecto son compatibles
    * con las fechas de imputación que se van a migrar desde el proyecto padre.
    * 
    * Aquí se nos devuelve el valor true o false tras la comprobación
    * realizada en el BackEnd
    **************************************************************************************************************/
    async comprobarFechaImputaciones21() {
      this.message = this.$t("lSavingProject");
      this.activarSpinner();
      //let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;
      if (this.proyectoDTO.proyecto.idProyectoPadre == 0) {
        this.fechasImputacionesValidas = true;
        this.desactivarSpinner();
        return this.fechasImputacionesValidas;
      } else {

        const response = await proyectoService.comprobarFechaImputaciones21(this.proyectoDTO.proyecto.fechaInicio,
          this.proyectoDTO.proyecto.fechaFin,
          this.proyectoDTO.proyecto.idProyectoPadre,
        );

        this.fechasImputacionesValidas = response.data;
        this.desactivarSpinner();

        return this.fechasImputacionesValidas;
      }
    },

    comprobarNombreDebounce() {
      clearTimeout(this.timeout);
      this.timeout = setTimeout(async () => {
        this.comprobarNombre();
      }, 120);
    },

    /************************************* Método comprobarNombre() *******************************************
    * Comprueba si el nombre de proyecto introducido en el text-field ya existe en base de datos.
    ***********************************************************************************************************/
    async comprobarNombre(){
      clearTimeout(this.timeout);

      //this.timeout = setTimeout(async () => {
        const nombreTrim = this.proyectoDTO.proyecto.nombre.trim();
        const response = await proyectoService.comprobarNombre(nombreTrim)
        //this.$route.name hace referencia a la pantalla en la que te encuentras
        if(this.$route.name === "proyectoNew"){
          this.nombreValido = response.data;
        }
      //}, 100);

      return response.data;
    },

    /************************************* Método comprobarSumaOferta() *******************************************
    * Comprueba si la suma de Valores de Oferta de los proyectos hijo
    * es mayor que el valor de oferta del Proyecto Padre
    * 
    * Aquí se nos devuelve el valor true o false tras la comprobación
    * realizada en el BackEnd
    **************************************************************************************************************/

    async comprobarSumaOferta() {

      if (!this.$refs.rentabilidad){
        return this.sumaOfertaValida = true;
      }else{
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado;
      let valorOferta = this.stringToNumber(this.$refs.rentabilidad.estadoRentabilidad.valorOferta)

      //const response = await consultasRentabilidadService.getValorOferta(this.proyectoDTO.proyecto.idProyecto, userLogged);

      const responseSuma = await proyectoService.comprobarSumaOferta(this.proyectoDTO.proyecto.idProyectoPadre,
        this.proyectoDTO.proyecto.idProyecto,
        valorOferta);

      this.sumaOfertaValida = responseSuma.data;
      return this.sumaOfertaValida;
      }
    },

    async comprobarValoresPlanning(){
      const response =  await proyectoService.comprobarValoresPlanning(this.proyectoDTO.proyecto.idProyecto, 
                                  this.proyectoDTO.proyecto.fechaInicio, this.proyectoDTO.proyecto.fechaFin);
      this.responseValores = response.data;
      return this.responseValores;
    },

    async comprobarValoresEjecuciones(){
      let fechaFinOGarantia = this.proyectoDTO.proyecto.fechaGarantia || this.proyectoDTO.proyecto.fechaFin;
      const response =  await proyectoService.comprobarValoresEjecuciones(this.proyectoDTO.proyecto.idProyecto, 
                                  this.proyectoDTO.proyecto.fechaInicio, fechaFinOGarantia);
      this.responseValoresEjecuciones = response.data;
      return this.responseValoresEjecuciones;
    },

    async actualizarProyecto(){
      proyectoService.updateProject(this.proyectoDTO.proyecto.idProyecto, this.proyectoDTO,userLogged)
            .then((response) => {                       

              this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
              this.seHaGuardado = true;
              this.proyectoEditado = true
            })
            .catch((error) => {

              this.getProjectInfo() 
              if (this.proyectoDTO.proyecto.idEstadoProyecto === 4) {

                this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1370'), false, false)
              }
              else if (this.proyectoDTO.proyecto.idEstadoProyecto === 6 &&
                ((this.proyectoDTO.ofertas != null && this.proyectoDTO.pedidos == null) ||
                  (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos == null)|| 
                  (this.proyectoDTO.ofertas == null && this.proyectoDTO.pedidos != null)
                )) {
                this.gestionAvisos('error', this.$t('tErrorAlert'), this.$t('e1928'), false, false)
              }
              else if (this.proyectoDTO.proyecto.idEstadoProyecto === 4 && !this.roles.includes("ROLE_ADMIN")) {
                this.gestionAvisos('warning', this.$t('tLackOfData2FillIn'),
                  this.$t('tLackOfData3CreateAProject'), false, false)
              }
              else if(this.proyectoDTO.proyecto.idEstadoProyecto === 3){
                this.gestionAvisos('success', this.$t('tOkAlert'), this.$t('lEditAlert'), false, false)
              }
              else {
                this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.data["errorKey"]), false, false)
              }
            })
            .finally(() => {
              this.disableEstadoProyecto = true
              this.proyectoDTO.proyecto.idEstadoProyecto = 3
              this.creatingProject = false
              this.disabledTabs = [false, false, false, false, false, false]
              this.desactivarSpinner()
              this.getProjectInfo() 
            })
    },

    altaRedireccionEditar(nombreProyecto){
      let idProyecto = '';
      nombreProyecto = nombreProyecto.trim();
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService.getProjectIdByName(nombreProyecto,userLogged).then((response) => {
        idProyecto = response.data;
        if(sessionStorage.getItem('responsableTecnico')) { 
          this.$router.push('/intranet/gestionProyectos/proyecto/responsableTécnico/' + idProyecto);
        } else if (sessionStorage.getItem('responsableComercial')) { 
          this.$router.push('/intranet/gestionProyectos/proyecto/responsableComercial/' + idProyecto);
        } else if (sessionStorage.getItem('director')) { 
          this.$router.push('/intranet/gestionProyectos/proyecto/director/' + idProyecto);
        } else if (sessionStorage.getItem('admin')) { 
          this.$router.push('/intranet/gestionProyectos/proyecto/rrhh/' + idProyecto); 
        }
      }).catch((error) => {
        this.gestionAvisos('error', this.$t('tErrorAlert'),
        this.$t('e' + error.response.data.errorKey), false, false)
      })
    },

    /******************************************************************
     * Modificación: se ha diferenciado el funcionamiento del botón   *
     * Volver del botón Cancelar. Ahora se guardará lo editado si     *
     * se ha pulsado previamente en Guardar, en caso contrario,       *
     * su funcionamiento será como si se hubiera pulsado en           *
     * Cancelar, es decir, no se guarda lo editado.                   *
     ******************************************************************/

    volver() {

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado

      //Se comprueba la casuistica de que se está dando de alta un nuevo proyecto y además se ha entrado en Seguimiento...
      if(this.editProyecto == false && ((typeof this.$refs.rentabilidad) != 'undefined'))
      {
        this.$route.params.id = this.$refs.rentabilidad.devuelveIdProyecto() //...y por tanto se borrará el guardado realizado por "transparentSave".
        proyectoService.deleteProyectoVolverCancelar(this.$route.params.id, userLogged)        
      }

      if(this.proyectoEditado) //Si se ha editado el proyecto y se pulsa en Volver, se guarda todo y se vuelve a la página principal...
      {
        this.redirectGestionProyectosRol();        
        this.clearValidations()
      }
      else //...en caso de que no se hayan guardado los cambios, se hará como si se hubiera pulsado en Cancelar.
      {
        
        proyectoService.cancelWorkTeam(this.workTeamSelectedBackup, this.idPr,userLogged)
            .then((response) => {    

              proyectoService.addValidator(this.valDelete, this.idPr,userLogged) //"idCiaEmpleado" de cada validador junto al "idProyecto".
              .then((response) => {

              })
              .catch((error) => {
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
              })

            })
            .catch((error) => {
              this.gestionAvisos('error', this.$t('tErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
            })

            this.redirectGestionProyectosRol();        
            his.clearValidations()
      }

      this.proyectoEditado = false

    },

    cancel() {

      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado

      //Se comprueba la casuistica de que se está dando de alta un nuevo proyecto y además se ha entrado en Seguimiento...
      if(this.editProyecto == false && ((typeof this.$refs.rentabilidad) != 'undefined'))
      {
        this.$route.params.id = this.$refs.rentabilidad.devuelveIdProyecto() //...y por tanto se borrará el guardado realizado por "transparentSave".
        proyectoService.deleteProyectoVolverCancelar(this.$route.params.id, userLogged)        
      }

      /*************************************************************************************
       * Modificación: se ha realizado un nuevo endpoint para el caso de cancelar cambios  *
       * y por tanto, mantener el equipo de trabajo original del proyecto.                 *
       * Se ha realizado otro endpoint para el caso de cancelar cambios y mantener los     *
       * validadores originales del proyecto.                                              *
       *************************************************************************************/
      
      /*proyectoService.cancelWorkTeam(this.workTeamSelectedBackup, this.idPr,userLogged)
              .then((response) => {    

                proyectoService.addValidator(this.valDelete, this.idPr,userLogged) //"idCiaEmpleado" de cada validador junto al "idProyecto".
                .then((response) => {

                })
                .catch((error) => {
                  this.gestionAvisos('error', this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["errorKey"]), false, false)
                })

              })
              .catch((error) => {
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
              })*/
      this.redirectGestionProyectosRol();        
      this.clearValidations()
    },

    //Método que redirecciona a la ruta del rol con el que se ha entrado al dar al botón cancelar y/o volver
    redirectGestionProyectosRol(){
        if(sessionStorage.getItem('responsableTecnico')) { 
          this.$router.push('/intranet/gestionProyectos/responsableTécnico/proyectos');
        } else if (sessionStorage.getItem('responsableComercial')) { 
          this.$router.push('/intranet/gestionProyectos/responsableComercial/proyectos');
        } else if (sessionStorage.getItem('director')) { 
          this.$router.push('/intranet/gestionProyectos/director/proyectos');
        } else if (sessionStorage.getItem('admin')) { 
          this.$router.push('/intranet/gestionProyectos/rrhh/proyectos'); 
        }else{
          this.$router.go(-1)
        }    
    },

    //cancelBack() {

      /*************************************************************************************
       * Modificación: se ha realizado un nuevo endpoint para el caso de cancelar cambios  *
       * y por tanto, mantener el equipo de trabajo original del proyecto.                 *
       * Se ha realizado otro endpoint para el caso de cancelar cambios y mantener los     *
       * validadores originales del proyecto.                                              *
       *************************************************************************************/
      /*this.gestionAvisos('warning', this.$t('tWarning'), this.$t('lWarningGoingBack'), true, true)
        //this.$refs.modalDialog.popUpPromise()
          .then((result) => {
            if (result.isConfirmed) {

              this.$router.go(-1)
              this.clearValidations()

            } else {
              proyectoService.cancelWorkTeam(this.workTeamSelectedBackup, this.idPr)
              .then((response) => {    

                proyectoService.addValidator(this.valDelete, this.idPr) //"idCiaEmpleado" de cada validador junto al "idProyecto".
                .then((response) => {

                })
                .catch((error) => {
                  this.gestionAvisos('error', this.$t('tErrorAlert'),
                    this.$t('e' + error.response.headers["errorKey"]), false, false)
                })

              })
              .catch((error) => {
                this.gestionAvisos('error', this.$t('tErrorAlert'),
                  this.$t('e' + error.response.headers["errorKey"]), false, false)
              })
                  
              this.$router.go(-1)
              this.clearValidations()
            }
          })*/
    //},
    saveCreateProyect() {
      //if (this.validate()) {
      this.save()
      //}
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
        this.disabledTabs = [false, true, false, true, true, true]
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
    verificarSiTieneRentabilidad(/*idTipoProyecto, idEstadoProyecto*/) {
      //Proyectos sin rentabilidad -> Tipo proyecto != cliente
      //if (idTipoProyecto !== 3 && idTipoProyecto !== 1) {
        //Se inicializa aquí tab items porque en caso de que se llame a getProjectInfo se borrará siempre un item del tab
        /*this.tabItems = [
          this.$t("tProyectData"),
          this.$t("tPlanning"),
          this.$t("tResponsible"),
          this.$t("tProyectWorkTeam"),
          this.$t("tProyectCostEffectiveness"),
          this.$t("tProyectDocumentation")]*/
        //this.tabItems.splice(3, 1)

        /**********************************************************************************************************
         * Modificación: se ha realizado un nuevo endpoint para comprobar si el proyecto tiene Valor de Oferta,   *
         * de no ser así, se mantendrá deshabilitada la pestaña de Planning.                                      *
         **********************************************************************************************************/

        let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
        consultasRentabilidadService.getValorOferta(this.proyectoDTO.proyecto.idProyecto, userLogged).then((response) => {
          let valores = response.data;

          if(valores.valorOferta == 0 || valores.valorOferta == undefined)
          {
            this.disabledTabs = [false, true, false, false, false, false]
          }
        })
        //this.showRent = false

        //Proyectos con rentabilidad Tipo proyecto = cliente o inversión
      /*} else {
        this.showRent = true
      }*/
    },

    /*************************************************************************************************
     * Modificación: se ha realizado este método para exportar la información del equipo de trabajo  *
     * asignado a un proyecto a un archivo Excel.                                                    *
     * ***********************************************************************************************/

    exportarEquipoTrabajo() {
      let equipoTrabajo = [];

      for (let i = 0; i < this.proyectoDTO.empleadosEquipo.length; i++) {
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
          "dedicacion": this.proyectoDTO.empleadosEquipo[i].dedicacion, 
          "estado": this.proyectoDTO.empleadosEquipo[i].estado
        }

        equipoTrabajo.push(empleadoEquipoTrabajo);
      }
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      proyectoService.exportWorkteam(equipoTrabajo,userLogged).then((response) => {
        const url = window.URL.createObjectURL(new Blob([response.data]));
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute('download', 'EquipoTrabajo.xlsx');
        document.body.appendChild(link);
        link.click();
      })
        .catch((error) => {
          this.gestionAvisos('error', this.$t('tErrorAlert'),
            this.$t('e' + error.response.headers["errorKey"]), false, false)
        })
    },

    fetchTotalHorasImputadas(idProyectoPadre, userLogged) {
      return imputacionesHorasService.getTotalHorasImputadas(idProyectoPadre,userLogged)
        .then(response => {
          // Asume que la respuesta tiene el total directamente
          return response.data;
        })
        .catch(error => {
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false)
        });
    },

    fecthTotalHorasIimputadasTipoActividad21(idProyectoPadre, userLogged){
      return imputacionesHorasService.getTotalHorasImputadasActividad21(idProyectoPadre,userLogged)
        .then(response => {
          // Asume que la respuesta tiene el total directamente
          return response.data;
        })
        .catch(error => {
          this.gestionAvisos("error", this.$t("tErrorAlert"), this.$t("e" + error.response.headers["errorKey"]), false, false)
        });
    },

    modificarVariablesEstados(proyecto){
      this.seHaGuardado = false;
      this.estadoAnterior = proyecto.idEstadoProyecto;
      this.accedePrimeraVez = false;
    }

  },

  computed: {
    
    minFechaInicioEmpleado() {
      // Busca el empleado seleccionado en la lista
      const empleado = this.listaEquipoSeleccionado[0]; // O el que corresponda
      console.log("EMPLEADO: ", empleado);
      if (!empleado) return this.proyectoDTO.proyecto.fechaInicio;

      // Busca el último registro de ese empleado en empleadosEquipo
      const registros = this.proyectoDTO.empleadosEquipo
        .filter(e => e.idCiaEmpleado === empleado.idCiaEmpleado)
        .sort((a, b) => {
          const fechaA = a.fechaFin ? a.fechaFin.split('/').reverse().join('-') : '';
          const fechaB = b.fechaFin ? b.fechaFin.split('/').reverse().join('-') : '';
          return new Date(fechaB) - new Date(fechaA);
        });

      if (registros.length > 0 && registros[0].fechaFin) {
        // Convierte la fecha fin al formato correcto
      const fechaFinStr = registros[0].fechaFin.split('/').reverse().join('-');
      const fechaFin = new Date(fechaFinStr);
      fechaFin.setDate(fechaFin.getDate() + 1);
      return fechaFin.toISOString().split('T')[0];
      }
      // Si no hay registros previos, usa la fecha de inicio del proyecto
      return this.proyectoDTO.proyecto.fechaInicio;
    },

    nombreProyectoTrim:{
      get(){
        return this.proyectoDTO.proyecto.nombre
      },
      set(valor){
        this.proyectoDTO.proyecto.nombre = valor.trim();
      }
    },

    /*rulesComputed para que las restricciones al escribir en el campo Nombre tengan efecto
    sobre el botón Guardar y la pestaña Seguimiento*/

    rulesComputed() {

      const nombre = this.proyectoDTO?.proyecto?.nombre || '';
      const computedValidations = {
        computedMaxLength125: this.rules.maxLength125(nombre),
        computedNotEndPoint: this.rules.notEndPoint(nombre.trim()),
        computedNoSpecialCharacters: this.rules.noSpecialCharacters(nombre),
        computedReservedNames: this.rules.reservedNames(nombre),
        computedNotEmptyText: this.rules.val.notEmptyText(nombre)
      }

      const resultado = Object.values(computedValidations).every(value => value === true);

      return !resultado;
    },

    //Propiedad computada para que el calendario del combo de la fecha de garantía se muestre habilitado 
    //a partir de la fecha de fin del proyecto más uno.
    fechaMinima() {
      const fechaFin = new Date(this.proyectoDTO.proyecto.fechaFin);
      fechaFin.setDate(fechaFin.getDate() + 1); 
      return fechaFin.toISOString().split('T')[0];  // Se convierte la fecha a formato YYYY-MM-DD.
    },
    //Propiedad computada para asegurarse de tener un proyecto y un estado antes de obtener la lista de estado permitidos 
    // y así evitar realizar llamadas innecesarias al método.
    estadosFiltrados() {
      const currentProyecto = this.proyectoDTO.proyecto;
      // Evita recalcular si el proyecto no ha cambiado
      if (!currentProyecto || currentProyecto.idEstadoProyecto === undefined) {
        return [];
      } 

      if(this.seHaGuardado || this.accedePrimeraVez){
        this.modificarVariablesEstados(currentProyecto);
      }
      // Llama al método de filtrado solo si los datos son válidos
      return this.estadosProyectoRoles(this.estadoAnterior);
    },

    isNewProject() {
      return this.$route.params.id === undefined;
    },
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
        let toSearch = (element.idCiaEmpleado + element.nombre + element.primerApellido + element.segundoApellido)
        .toLowerCase()
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, ''); // Elimina los acentos

      return this.workTeamSearch ? !this.workTeamSearch.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').split(' ').some(
        p => !toSearch.includes(p)) : ' ';
      });
    },
    filteredValidators() {
      return this.allValidators.filter((element) => {
        let toSearch = (element.idCiaEmpleado + element.nombre + element.primerApellido + element.segundoApellido)
        .toLowerCase()
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, ''); // Elimina los acentos
        
        return (this.validatorSearch ? !this.validatorSearch.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').split(' ').some(
          p => !toSearch.toLowerCase().includes(p)) : ' ')

      })
    },

    disablePlanningAndRenting() {
      return this.idProyecto === null || this.proyectoDTO.proyecto.idEstadoProyecto === PROPUESTA
    },
  },

  watch: {
    ordersDialog(newValue) {
      if (!newValue) {
        this.$refs.formOrder.currentOrderFile = ""
      }
    },
    validatorDialog(newValue){
      if(!newValue){
        this.$refs.componenteTablaSelecable.page = 1
        this.$refs.componenteTablaSelecable.itemsPerPage = 5
      }
    },
    workTeamDialog(newValue){
      if(!newValue){
        this.$refs.componenteTablaSelecableWorkTeam.page = 1
        this.$refs.componenteTablaSelecableWorkTeam.itemsPerPage = 5
      }
    },
  },

  mounted() {
    if (this.$route.params.originView === 'rentabilidad')
      this.tabs = 3

    this.accedePrimeraVez = true;
    this.seHaGuardado = false;

    if (this.$route.params.id !== undefined) {
      this.editProyecto = true
      this.getProjectInfo(this.$route.params.id)
    } else {
      this.createProyectDefaultValue()
    }

    this.getAdminUser()
    this.getDefaultCompany()
    this.getEU()
    this.getEstadosProyecto()
    this.getProjectTypes()
    this.getAllTiposDesarrollo()
    this.getAllTiposGestorDocumentacion()
    this.getAllValidators()
    this.dateNow()
    //this.getOffersStatusAlta() // Sólo muestra ACEPTADA, RECHAZADA, EN REALIZACIÓN (desde la query)
    this.getOffersStatus()
    this.getSonsProjects()
    this.getUserLoggedInRolesAndIdCia()
    this.getAllResponsablesComerciales()
    this.getAllResponsablesTecnicos()
    this.getAllWorkTeam()
    // this.isOnlyRT()

    /******************************************************************************
     * Modificación: se han realizado las diferentes casuísticas para los combos  *
     * de Responsables.                                                           *
     ******************************************************************************/

  if(!this.roles.includes('ROLE_ADMIN') && !this.roles.includes('ROLE_RESP_COMERCIAL') && !this.roles.includes('ROLE_JEFE_PROYECTO')) {
        this.menuAD = false;
        this.menuRC = false;
        this.menuPL = false;
        this.roleEmpleado = '0';

        if(sessionStorage.getItem('admin'))
        {
          this.menuAD = true;
          this.roleEmpleado = 'A'
        }

    } else if (!this.roles.includes('ROLE_ADMIN') && !this.roles.includes('ROLE_RESP_COMERCIAL') && this.roles.includes('ROLE_JEFE_PROYECTO')) {
        this.menuAD = false;
        this.menuRC = false;
        this.menuPL = true;
        this.roleEmpleado = 'P';

        if(sessionStorage.getItem('admin'))
        {
          this.menuAD = true;
          this.roleEmpleado = 'AP'
          this.menuPL = false;
        }

    } else if (!this.roles.includes('ROLE_ADMIN') && this.roles.includes('ROLE_RESP_COMERCIAL') && !this.roles.includes('ROLE_JEFE_PROYECTO')) {
        this.menuAD = false;
        this.menuRC = true;
        this.menuPL = false;
        this.roleEmpleado = 'R';

        if(sessionStorage.getItem('admin'))
        {
          this.menuAD = true;
          this.roleEmpleado = 'AR';
          this.menuRC = false;
        }        

    } else if (!this.roles.includes('ROLE_ADMIN') && this.roles.includes('ROLE_RESP_COMERCIAL') && this.roles.includes('ROLE_JEFE_PROYECTO')) {
      this.menuAD = false;

        if(sessionStorage.getItem('responsableComercial')) 
        {       
            this.menuRC = true;
            this.menuPL = false;
        }else {
            this.menuPL = true;
            this.menuRC = false;
        } 
        this.roleEmpleado = 'RP';

        if(sessionStorage.getItem('admin')) 
        {
          this.roleEmpleado = 'ARP';
          this.menuAD = true;
          this.menuRC = false;
          this.menuPL = false;
        }

    } else if((this.roles.includes('ROLE_ADMIN') && !this.roles.includes('ROLE_RESP_COMERCIAL') && !this.roles.includes('ROLE_JEFE_PROYECTO')) 
               || (this.roles.includes('ROLE_DIRECTOR') && (this.roles.includes('ROLE_ADMIN') && !this.roles.includes('ROLE_RESP_COMERCIAL') && !this.roles.includes('ROLE_JEFE_PROYECTO')))) {
          this.menuAD = true;
          this.menuRC = false;
          this.menuPL = false;
          this.roleEmpleado = 'A';

    } else if (this.roles.includes('ROLE_ADMIN') && !this.roles.includes('ROLE_RESP_COMERCIAL') && this.roles.includes('ROLE_JEFE_PROYECTO')) {      
        this.menuRC = false;

        if(sessionStorage.getItem('admin')) 
        {       
            this.menuAD = true;
            this.menuPL = false;
        }else {
            this.menuPL = true;
            this.menuAD = false;
        } 

        this.roleEmpleado = 'AP';
        
    } else if (this.roles.includes('ROLE_ADMIN') && this.roles.includes('ROLE_RESP_COMERCIAL') && !this.roles.includes('ROLE_JEFE_PROYECTO')) {
        this.menuPL = false;

      if(sessionStorage.getItem('admin')) {       
        this.menuAD = true;
        this.menuRC = false;
      }else {
        this.menuRC = true;
        this.menuAD = false;
      } 
      
      this.roleEmpleado = 'AR';

    } else if (this.roles.includes('ROLE_ADMIN') && this.roles.includes('ROLE_RESP_COMERCIAL') && this.roles.includes('ROLE_JEFE_PROYECTO')) {

      if(sessionStorage.getItem('admin')) 
      {       
        this.menuAD = true
        this.menuRC = false;
        this.menuPL = false;  

      } else if(sessionStorage.getItem('responsableComercial')) { 
        this.menuAD = false;
        this.menuRC = true;
        this.menuPL = false;  
        
      } else {
        this.menuAD = false;
        this.menuRC = false;
        this.menuPL = true; 
      } 
      this.roleEmpleado = 'ARP';
    }
  }
}
</script>

<style scoped>
.full-width {
  display: block;
  width: 100%;
  text-align: left;
}
.v-date-picker-table .v-btn {
  padding: 4px 8px !important; /* Ajusta el padding para reducir el tamaño */
}

.v-date-picker-table .v-btn:hover {
  background-color: transparent !important; /* Elimina el fondo en hover */
  box-shadow: none !important; /* Evita que haya sombra en hover */
  padding: 4px 8px !important; /* Mantiene el padding reducido en hover */
}
</style>
