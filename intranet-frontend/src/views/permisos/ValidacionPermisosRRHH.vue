<template>
  <div>
    <!--Spinner-->
    <load-spinner
      :dialogLoadSpinner="dialogLoadSpinner"
      :message="message"
    ></load-spinner>
    <!--Dialogo de avisos-->
    <dialog-avisos
      ref="modalDialog"
      :string="stringAviso"
      :title="titleAviso"
      :flag-button-yes-or-no="buttonYesOrNo"
      :flag-button-yes-or-no-permiso="buttonYesOrNoPermiso"
      :icon="icon"
      :flag-button-cancel-or-reject="buttonAccpetOrReject"
      :flag-text-area="flagTextArea"
      :text-area-validation="textAreaValidation"
      :text-area-label="labelTextArea"
      :persistent="isPersistent"
    >
    </dialog-avisos>
    <empleado-selector
      ref="employeesSelector"
      :dialogEmpleadoSelector.sync="selectorEmployee"
      :empleadoSelected.sync="employeeSearched"
      @cancel="selectorEmployee = false"
      class="elevation-2"
      @save="saveEmpleadoSelector"
      :singleSelection="true"
    >
    </empleado-selector>
    <div id="componenteCabecera">
      <v-form ref="form">
        <v-card
          elevation="0"
          color="background3"
          class="rounded-xl cabeceraStyle"
        >
          <v-row class="pt-5 ml-3 pb-5">
            <h2 class="font-weight-bold mt-1">{{ this.pageTitle }}</h2>
          </v-row>
          <v-row>
            <v-text-field
              v-model="searchRequest"
              outlined
              class="text-field-class ml-3"
              clearable
              append-icon="mdi-text"
              :label="$t('lFilterPermissionsOrEmployee')"
            ></v-text-field>
            <v-btn
              @click="exportar"
              color="primary"
              class="ml-3 mb-4"
              :disabled="isDisabled"
            >
              {{ this.$t("bExport") }}
            </v-btn>
          </v-row>
          <v-row
            v-if="this.selectedTab === tabs.JUSTIFIED"
            class="pt-5 ml-3 pb-5"
          >
            <h2 class="font-weight-bold mt-1">
              {{ this.tituloBloqueConsulta }}
            </h2>
          </v-row>
          <v-row v-if="this.selectedTab === tabs.JUSTIFIED">
            <v-col cols="12" sm="3">
              <v-text-field
                v-model="employeeName"
                outlined
                class="text-field-class"
                :label="$t('lEmployee')"
                type="text"
                clearable
                readonly
                @click="selectorEmployee = true"
              ></v-text-field>
            </v-col>
            <v-col cols="12" sm="3">
              <v-autocomplete
                clearable
                outlined
                :label="$t('lYear')"
                class="v-selector-class"
                :items="years"
                v-model="selectedYear"
              ></v-autocomplete>
            </v-col>
            <v-col cols="12" sm="3">
              <v-autocomplete
                clearable
                outlined
                :label="$t('lPermissionType')"
                class="v-selector-class"
                :items="permissions"
                v-model="selectedPermission"
                item-text="nombre"
                return-object
              >
                <!--Personaliza como se muestran los permisos de la lista (en gris lo que esten dados de baja en este momento)-->
                <template v-slot:item="data">
                  <div :style="{ color: data.item.isActive ? '' : '#b3b3b3' }">
                    {{ data.item.nombre }}
                  </div>
                </template>
                <!--Muestra el nombre del permiso seleccionado-->
                <template v-slot:selection="data">
                  <div>
                    {{ data.item.nombre }}
                  </div>
                </template>
              </v-autocomplete>
            </v-col>
            <v-col cols="12" sm="3">
              <v-btn
                class="mr-2"
                @click="getRequestJustified(true)"
                color="primary"
                >{{ this.$t("ttSearch") }}</v-btn
              >
            </v-col>
          </v-row>
        </v-card>
      </v-form>
    </div>
    <v-card
      elevation="0"
      color="background3"
      class=" pa-4 mx-3 mb-n12 rounded-xl"
      tile
    >
      <v-tabs
        v-model="tab"
        show-arrows
        hide-slider
        class="pb-5 mb-2 rounded-lg"
        background-color="background1"
        active-class="active-tab"
        centered
      >
        <v-tabs-slider></v-tabs-slider>
        <v-tab @change="selectedTab = tabs.HOLIDAYS_VALIDATION_PENDING_RRHH">
          {{ tabs.HOLIDAYS_VALIDATION_PENDING_RRHH }}
        </v-tab>
        <v-tab @change="selectedTab = tabs.HOLIDAYS_PENDING_VALIDATION">
          {{ tabs.HOLIDAYS_PENDING_VALIDATION }}
        </v-tab>
        <v-tab @change="selectedTab = tabs.VALIDATE_JUSTIFICATION">
          {{ tabs.VALIDATE_JUSTIFICATION }}
        </v-tab>
        <v-tab @change="selectedTab = tabs.JUSTIFIED">
          {{ tabs.JUSTIFIED }}
        </v-tab>
      </v-tabs>
    </v-card>

    <v-tabs-items class="transparent" v-model="tab">
      <v-tab-item class="mb-3">
        <v-card
          elevation="0"
          class="rounded-xl mt-5 mr-3 ml-3 px-3"
          tile
          color="background3"
        >
          <v-row class="d-flex flex-row justify-space-between mb-8">
            <v-col cols="auto" class="d-flex align-center">
              <v-row class="ml-3 mt-3">
                <v-subheader class="pr-0 hide_element1000px">{{
                  this.$t("lRowsPerPage")
                }}</v-subheader>
                <v-select
                  v-model="pageOptions1.itemsPerPage"
                  :items="itemsPerPageList"
                  class="px-3 mx-3 mt-2 py-0"
                  style="max-width: 90px"
                ></v-select>
              </v-row>
            </v-col>
            <v-col cols="auto" class="d-flex justify-end">
              <v-row class="mr-0 d-flex flex-row mt-3">
                <v-subheader class="pr-5 d-md-flex">
                  {{ this.requestRRHH.length }} {{ $t("lElementsFounded") }}
                </v-subheader>
                <p class="mb-0 mt-3 pr-0">{{ this.$t("lGoToPage") }}</p>
                <v-select
                  v-model="pageOptions1.page"
                  :items="getArrayNumPages(pageOptions1.pageCount)"
                  class="px-3 mr-1 mt-2 py-0"
                  style="max-width: 90px"
                ></v-select>
              </v-row>
            </v-col>
          </v-row>

          <v-data-table
            :search="searchRequest"
            :items="requestRRHH"
            :headers="headers"
            :disable-sort="true"
            :header-props="{ sortIcon: null }"
            :options.sync="pageOptions1"
            :items-per-page="pageOptions1.itemsPerPage"
            @page-count="pageOptions1.pageCount = $event"
            :page.sync="pageOptions1.page"
            class="elevation-0 table mt-3 mb-3"
            hide-default-footer
            fixed-header
            :loading-text="$t('lLoading')"
            :no-data-text="this.$t('tNoDataAvailable')"
            :class="{
              headerTablaDark: isDark,
              headerTablaLight: !isDark,
              scrollBarHorizontal1_dark: isDark,
              scrollBarHorizontal1_light: !isDark,
            }"
          >
            <template #[`item.validacion`]="{ item }">
              <v-tooltip bottom>
                <template #activator="{ on, attrs }">
                  <v-btn
                    icon
                    small
                    color="green"
                    @click="confirmarValidate(item)"
                    v-bind="attrs"
                    v-on="on"
                  >
                    <v-icon>mdi-check-circle-outline</v-icon>
                  </v-btn>
                </template>
                <span>{{ $t("tValidate") }}</span>
              </v-tooltip>
              <v-tooltip bottom>
                <template #activator="{ on, attrs }">
                  <v-btn
                    icon
                    small
                    color="red"
                    @click="confirmarRechazo(item)"
                    v-bind="attrs"
                    v-on="on"
                  >
                    <v-icon>mdi-close-circle-outline</v-icon>
                  </v-btn>
                </template>
                <span>{{ $t("bReject") }}</span>
              </v-tooltip>
            </template>
            <template v-slot:[`item.empleado.idCiaEmpleado`]="{ item }">
              <span
                style="font-weight: bold"
                :class="{
                  codigoEmpleadoDark: isDark,
                  codigoEmpleadoLight: !isDark,
                }"
                >{{ item.empleado.idCiaEmpleado }}</span
              >
            </template>
            <template v-slot:[`item.fechaSolicitud`]="{ item }">
              {{ formateDatePeriodo(item.fechaSolicitud) }}
            </template>
            <template #[`item.periodoPermiso`]="{ item }">
              <div class="justify-center my-4">
                <v-row>
                  <div style="width: 110px">
                    <span>{{ formateDatePeriodo(item.fechaInicio) }}</span>
                  </div>
                  <div class="mr-2">
                    <v-icon
                      class="mx-2"
                      :class="{
                        flecha_icon_dark: isDark,
                        flecha_icon_light: !isDark,
                      }"
                      small
                    >
                      mdi-arrow-right-box
                    </v-icon>
                  </div>
                  <div>
                    <span>{{ formateDatePeriodo(item.fechaFin) }}</span>
                  </div>
                </v-row>
              </div>
            </template>
          </v-data-table>
        </v-card>
        <v-row class="ml-3 mt-3 custom-pagination">
          <v-col cols="auto" class="d-flex align-center">
            <v-row justify="end">
              <v-subheader class="pr-0 hide_element1000px">{{
                this.$t("lRowsPerPage")
              }}</v-subheader>
              <v-select
                v-model="pageOptions1.itemsPerPage"
                :items="itemsPerPageList"
                class="px-3 mx-3 mt-2 py-0 "
                style="max-width: 90px"
              ></v-select>
            </v-row>
          </v-col>
          <v-col class="d-flex justify-center">
            <v-pagination
              v-model="pageOptions1.page"
              :length="pageOptions1.pageCount"
              :total-visible="5"
              class="mx-3 py-0"
            ></v-pagination>
          </v-col>
          <v-col cols="auto" class="mr-0" md="auto">
            <v-row justify="end">
              <p class="mb-0 mt-3 pr-0">{{ this.$t("lGoToPage") }}</p>
              <v-select
                v-model="pageOptions1.page"
                :items="getArrayNumPages(pageOptions1.pageCount)"
                class="px-3 mr-1 mt-2 py-0"
                style="max-width: 90px"
              ></v-select>
            </v-row>
          </v-col>
        </v-row>
      </v-tab-item>
      <v-tab-item class="mb-3">
        <v-card
          elevation="0"
          class="rounded-xl mt-5 mr-3 ml-3 px-3"
          tile
          color="background3"
        >
          <v-row class="d-flex flex-row justify-space-between mb-8">
            <v-col cols="auto" class="d-flex align-center">
              <v-row class="ml-3 mt-3">
                <v-subheader class="pr-0 hide_element1000px">{{
                  this.$t("lRowsPerPage")
                }}</v-subheader>
                <v-select
                  v-model="pageOptions2.itemsPerPage"
                  :items="itemsPerPageList"
                  class="px-3 mx-3 mt-2 py-0"
                  style="max-width: 90px"
                ></v-select>
              </v-row>
            </v-col>
            <v-col cols="auto" class="d-flex justify-end">
              <v-row class="mr-0 d-flex flex-row mt-3">
                <v-subheader class="pr-5 d-md-flex">
                  {{ this.requestGeneral.length }} {{ $t("lElementsFounded") }}
                </v-subheader>
                <p class="mb-0 mt-3 pr-0">{{ this.$t("lGoToPage") }}</p>
                <v-select
                  v-model="pageOptions2.page"
                  :items="getArrayNumPages(pageOptions2.pageCount)"
                  class="px-3 mr-1 mt-2 py-0"
                  style="max-width: 90px"
                ></v-select>
              </v-row>
            </v-col>
          </v-row>

          <v-data-table
            :items="requestGeneral"
            :headers="headers"
            @page-count="pageOptions2.pageCount = $event"
            :options.sync="pageOptions2"
            :header-props="{ sortIcon: null }"
            :items-per-page="pageOptions2.itemsPerPage"
            fixed-header
            :disable-sort="true"
            :search="searchRequest"
            class="elevation-0 table mt-3 mb-3"
            hide-default-footer
            :loading-text="$t('lLoading')"
            :no-data-text="this.$t('tNoDataAvailable')"
            :class="{
              headerTablaDark: isDark,
              headerTablaLight: !isDark,
              scrollBarHorizontal1_dark: isDark,
              scrollBarHorizontal1_light: !isDark,
            }"
          >
            <template #[`item.validacion`]="{ item }">
              <v-tooltip bottom>
                <template #activator="{ on, attrs }">
                  <v-btn
                    icon
                    small
                    color="green"
                    @click="confirmarValidate(item)"
                    v-bind="attrs"
                    v-on="on"
                  >
                    <v-icon>mdi-check-circle-outline</v-icon>
                  </v-btn>
                </template>
                <span>{{ $t("tValidate") }}</span>
              </v-tooltip>
              <v-tooltip bottom>
                <template #activator="{ on, attrs }">
                  <v-btn
                    icon
                    small
                    color="red"
                    @click="confirmarRechazo(item)"
                    v-bind="attrs"
                    v-on="on"
                  >
                    <v-icon>mdi-close-circle-outline</v-icon>
                  </v-btn>
                </template>
                <span>{{ $t("bReject") }}</span>
              </v-tooltip>
            </template>

            <template #[`item.estado.estado`]="{item}">
              <tooltip-generico
                :descriptionText="item.estado.estado"
                :tooltipText="
                  item.estado.estado === 'Pendiente Validación Manager'
                    ? item.empleado.manager.nombre +
                      ' ' +
                      item.empleado.manager.primerApellido +
                      ' ' +
                      item.empleado.manager.segundoApellido
                    : user.nombre +
                      ' ' +
                      user.primerApellido +
                      ' ' +
                      user.segundoApellido
                "
              >
              </tooltip-generico>
            </template>

            <template v-slot:[`item.empleado.idCiaEmpleado`]="{ item }">
              <span
                style="font-weight: bold"
                :class="{
                  codigoEmpleadoDark: isDark,
                  codigoEmpleadoLight: !isDark,
                }"
                >{{ item.empleado.idCiaEmpleado }}</span
              >
            </template>
            <template v-slot:[`item.fechaSolicitud`]="{ item }">
              {{ formateDatePeriodo(item.fechaSolicitud) }}
            </template>
            <template #[`item.periodoPermiso`]="{ item }">
              <div class="justify-center my-4">
                <v-row>
                  <div style="width: 110px">
                    <span>{{ formateDatePeriodo(item.fechaInicio) }}</span>
                  </div>
                  <div class="mr-2">
                    <v-icon
                      class="mx-2"
                      :class="{
                        flecha_icon_dark: isDark,
                        flecha_icon_light: !isDark,
                      }"
                      small
                    >
                      mdi-arrow-right-box
                    </v-icon>
                  </div>
                  <div>
                    <span>{{ formateDatePeriodo(item.fechaFin) }}</span>
                  </div>
                </v-row>
              </div>
            </template>
          </v-data-table>
        </v-card>
        <v-row class="ml-3 mt-3 custom-pagination">
          <v-col cols="auto" class="d-flex align-center">
            <v-row justify="end">
              <v-subheader class="pr-0 hide_element1000px">{{
                this.$t("lRowsPerPage")
              }}</v-subheader>
              <v-select
                v-model="pageOptions2.itemsPerPage"
                :items="itemsPerPageList"
                class="px-3 mx-3 mt-2 py-0 "
                style="max-width: 90px"
              ></v-select>
            </v-row>
          </v-col>
          <v-col class="d-flex justify-center">
            <v-pagination
              v-model="pageOptions2.page"
              :length="pageOptions2.pageCount"
              :total-visible="5"
              class="mx-3 py-0"
            ></v-pagination>
          </v-col>
          <v-col cols="auto" class="mr-0" md="auto">
            <v-row justify="end">
              <p class="mb-0 mt-3 pr-0">{{ this.$t("lGoToPage") }}</p>
              <v-select
                v-model="pageOptions2.page"
                :items="getArrayNumPages(pageOptions2.pageCount)"
                class="px-3 mr-1 mt-2 py-0"
                style="max-width: 90px"
              ></v-select>
            </v-row>
          </v-col>
        </v-row>
      </v-tab-item>
      <v-tab-item class="mb-3">
        <v-card
          elevation="0"
          class="rounded-xl mt-5 mr-3 ml-3 px-3"
          tile
          color="background3"
        >
          <v-row class="d-flex flex-row justify-space-between mb-8">
            <v-col cols="auto" class="d-flex align-center">
              <v-row class="ml-3 mt-3">
                <v-subheader class="pr-0 hide_element1000px">{{
                  this.$t("lRowsPerPage")
                }}</v-subheader>
                <v-select
                  v-model="pageOptions3.itemsPerPage"
                  :items="itemsPerPageList"
                  class="px-3 mx-3 mt-2 py-0"
                  style="max-width: 90px"
                ></v-select>
              </v-row>
            </v-col>
            <v-col cols="auto" class="d-flex justify-end">
              <v-row class="mr-0 d-flex flex-row mt-3">
                <v-subheader class="pr-5 d-md-flex">
                  {{ this.requestPendienteJust.length }}
                  {{ $t("lElementsFounded") }}
                </v-subheader>
                <p class="mb-0 mt-3 pr-0">{{ this.$t("lGoToPage") }}</p>
                <v-select
                  v-model="pageOptions3.page"
                  :items="getArrayNumPages(pageOptions3.pageCount)"
                  class="px-3 mr-1 mt-2 py-0"
                  style="max-width: 90px"
                ></v-select>
              </v-row>
            </v-col>
          </v-row>

          <v-data-table
            :items="requestPendienteJust"
            :headers="headers"
            fixed-header
            :header-props="{ sortIcon: null }"
            :items-per-page="pageOptions3.itemsPerPage"
            :disable-sort="true"
            :search="searchRequest"
            :options.sync="pageOptions3"
            class="elevation-0 table mt-3 mb-3"
            hide-default-footer
            :loading-text="$t('lLoading')"
            :no-data-text="this.$t('tNoDataAvailable')"
            :class="{
              headerTablaDark: isDark,
              headerTablaLight: !isDark,
              scrollBarHorizontal1_dark: isDark,
              scrollBarHorizontal1_light: !isDark,
            }"
          >
            <template #[`item.validacion`]="{ item }">
              <v-menu offset-y transition="slide-y-transition">
                <template v-slot:activator="{ on }">
                  <v-btn
                    icon
                    v-on="on"
                    :disabled="item.estado.estado == 'Justificante pendiente'"
                    @click="downloadJustificante(item.idSolicitudPermiso)"
                  >
                    <v-icon dense style="color: #026FC1">
                      mdi-file-download
                    </v-icon>
                  </v-btn>
                </template>
              </v-menu>
              <v-tooltip bottom>
                <template #activator="{ on, attrs }">
                  <v-btn
                    icon
                    small
                    :disabled="item.estado.estado == 'Justificante pendiente'"
                    color="green"
                    @click="confirmarValidate(item)"
                    v-bind="attrs"
                    v-on="on"
                  >
                    <v-icon>mdi-check-circle-outline</v-icon>
                  </v-btn>
                </template>
                <span>{{ $t("tValidate") }}</span>
              </v-tooltip>
              <v-tooltip bottom>
                <template #activator="{ on, attrs }">
                  <v-btn
                    icon
                    small
                    color="red"
                    @click="confirmarRechazo(item)"
                    v-bind="attrs"
                    v-on="on"
                  >
                    <v-icon>mdi-close-circle-outline</v-icon>
                  </v-btn>
                </template>
                <span>{{ $t("bReject") }}</span>
              </v-tooltip>
            </template>

            <template v-slot:[`item.empleado.idCiaEmpleado`]="{ item }">
              <span
                style="font-weight: bold"
                :class="{
                  codigoEmpleadoDark: isDark,
                  codigoEmpleadoLight: !isDark,
                }"
                >{{ item.empleado.idCiaEmpleado }}</span
              >
            </template>
            <template v-slot:[`item.fechaSolicitud`]="{ item }">
              {{ formateDatePeriodo(item.fechaSolicitud) }}
            </template>
            <template #[`item.periodoPermiso`]="{ item }">
              <div class="justify-center my-4">
                <v-row>
                  <div style="width: 110px">
                    <span>{{ formateDatePeriodo(item.fechaInicio) }}</span>
                  </div>
                  <div class="mr-2">
                    <v-icon
                      class="mx-2"
                      :class="{
                        flecha_icon_dark: isDark,
                        flecha_icon_light: !isDark,
                      }"
                      small
                    >
                      mdi-arrow-right-box
                    </v-icon>
                  </div>
                  <div>
                    <span>{{ formateDatePeriodo(item.fechaFin) }}</span>
                  </div>
                </v-row>
              </div>
            </template>
          </v-data-table>
        </v-card>
        <v-row class="ml-3 mt-3 custom-pagination">
          <v-col cols="auto" class="d-flex align-center">
            <v-row justify="end">
              <v-subheader class="pr-0 hide_element1000px">{{
                this.$t("lRowsPerPage")
              }}</v-subheader>
              <v-select
                v-model="pageOptions3.itemsPerPage"
                :items="itemsPerPageList"
                class="px-3 mx-3 mt-2 py-0 "
                style="max-width: 90px"
              ></v-select>
            </v-row>
          </v-col>
          <v-col class="d-flex justify-center">
            <v-pagination
              v-model="pageOptions3.page"
              :length="pageOptions3.pageCount"
              :total-visible="5"
              class="mx-3 py-0"
            ></v-pagination>
          </v-col>
          <v-col cols="auto" class="mr-0" md="auto">
            <v-row justify="end">
              <p class="mb-0 mt-3 pr-0">{{ this.$t("lGoToPage") }}</p>
              <v-select
                v-model="pageOptions3.page"
                :items="getArrayNumPages(pageOptions3.pageCount)"
                class="px-3 mr-1 mt-2 py-0"
                style="max-width: 90px"
              ></v-select>
            </v-row>
          </v-col>
        </v-row>
      </v-tab-item>
      <v-tab-item class="mb-3">
        <v-card
          elevation="0"
          class="rounded-xl mt-5 mr-3 ml-3 px-3"
          tile
          color="background3"
          v-if="buscado"
        >
          <v-row class="d-flex flex-row justify-space-between mb-8">
            <v-col cols="auto" class="d-flex align-center">
              <v-row class="ml-3 mt-3">
                <v-subheader class="pr-0 hide_element1000px">{{
                  this.$t("lRowsPerPage")
                }}</v-subheader>
                <v-select
                  v-model="pageOptions4.itemsPerPage"
                  :items="itemsPerPageList"
                  class="px-3 mx-3 mt-2 py-0"
                  style="max-width: 90px"
                ></v-select>
              </v-row>
            </v-col>
            <v-col cols="auto" class="d-flex justify-end">
              <v-row class="mr-0 d-flex flex-row mt-3">
                <v-subheader class="pr-5 d-md-flex">
                  {{ this.requestJustified.length }}
                  {{ $t("lElementsFounded") }}
                </v-subheader>
                <p class="mb-0 mt-3 pr-0">{{ this.$t("lGoToPage") }}</p>
                <v-select
                  v-model="pageOptions4.page"
                  :items="getArrayNumPages(pageOptions4.pageCount)"
                  class="px-3 mr-1 mt-2 py-0"
                  style="max-width: 90px"
                ></v-select>
              </v-row>
            </v-col>
          </v-row>

          <v-data-table
            :items="requestJustified"
            :headers="headersDisfrutada"
            @page-count="pageOptions4.pageCount = $event"
            :disable-sort="true"
            fixed-header
            :search="searchRequest"
            :options.sync="pageOptions4"
            class="elevation-0 table mt-3 mb-3"
            hide-default-footer
            :loading-text="$t('lLoading')"
            :no-data-text="this.$t('tNoDataAvailable')"
            :class="{
              headerTablaDark: isDark,
              headerTablaLight: !isDark,
              scrollBarHorizontal1_dark: isDark,
              scrollBarHorizontal1_light: !isDark,
            }"
          >
            <template #[`item.validacion`]="{ item }">
              <v-tooltip bottom>
                <template #activator="{ on, attrs }">
                  <v-btn
                    icon
                    small
                    color="green"
                    @click="confirmarValidate(item)"
                    v-bind="attrs"
                    v-on="on"
                  >
                    <v-icon>mdi-check-circle-outline</v-icon>
                  </v-btn>
                </template>
                <span>{{ $t("tValidate") }}</span>
              </v-tooltip>
              <v-tooltip bottom>
                <template #activator="{ on, attrs }">
                  <v-btn
                    icon
                    small
                    color="red"
                    @click="confirmarRechazo(item)"
                    v-bind="attrs"
                    v-on="on"
                  >
                    <v-icon>mdi-close-circle-outline</v-icon>
                  </v-btn>
                </template>
                <span>{{ $t("bReject") }}</span>
              </v-tooltip>
            </template>
            <template #[`item.justificante`]="{ item }">
              <v-menu offset-y transition="slide-y-transition">
                <template v-slot:activator="{ on }">
                  <v-btn
                    icon
                    v-on="on"
                    @click="downloadJustificante(item.idSolicitudPermiso)"
                  >
                    <v-icon dense style="color: #026FC1">
                      mdi-file-download
                    </v-icon>
                  </v-btn>
                </template>
              </v-menu>
            </template>
            <template v-slot:[`item.empleado.idCiaEmpleado`]="{ item }">
              <span
                style="font-weight: bold"
                :class="{
                  codigoEmpleadoDark: isDark,
                  codigoEmpleadoLight: !isDark,
                }"
                >{{ item.empleado.idCiaEmpleado }}</span
              >
            </template>
            <template v-slot:[`item.fechaSolicitud`]="{ item }">
              {{ formateDatePeriodo(item.fechaSolicitud) }}
            </template>
            <template #[`item.periodoPermiso`]="{ item }">
              <div class="justify-center my-4">
                <v-row>
                  <div style="width: 110px">
                    <span>{{ formateDatePeriodo(item.fechaInicio) }}</span>
                  </div>
                  <div class="mr-2">
                    <v-icon
                      class="mx-2"
                      :class="{
                        flecha_icon_dark: isDark,
                        flecha_icon_light: !isDark,
                      }"
                      small
                    >
                      mdi-arrow-right-box
                    </v-icon>
                  </div>
                  <div>
                    <span>{{ formateDatePeriodo(item.fechaFin) }}</span>
                  </div>
                </v-row>
              </div>
            </template>
          </v-data-table>
        </v-card>

        <v-row class="ml-3 mt-3 custom-pagination">
          <v-col cols="auto" class="d-flex align-center">
            <v-row justify="end">
              <v-subheader class="pr-0 hide_element1000px">{{
                this.$t("lRowsPerPage")
              }}</v-subheader>
              <v-select
                v-model="pageOptions4.itemsPerPage"
                :items="itemsPerPageList"
                class="px-3 mx-3 mt-2 py-0 "
                style="max-width: 90px"
              ></v-select>
            </v-row>
          </v-col>
          <v-col class="d-flex justify-center">
            <v-pagination
              v-model="pageOptions4.page"
              :length="pageOptions4.pageCount"
              :total-visible="5"
              class="mx-3 py-0"
            ></v-pagination>
          </v-col>
          <v-col cols="auto" class="mr-0" md="auto">
            <v-row justify="end">
              <p class="mb-0 mt-3 pr-0">{{ this.$t("lGoToPage") }}</p>
              <v-select
                v-model="pageOptions4.page"
                :items="getArrayNumPages(pageOptions4.pageCount)"
                class="px-3 mr-1 mt-2 py-0"
                style="max-width: 90px"
              ></v-select>
            </v-row>
          </v-col>
        </v-row>
      </v-tab-item>
    </v-tabs-items>
  </div>
</template>
<script>
import LoadSpinner from "../../components/LoadSpinner.vue";
import validations from "@/mixins/validations";
import DialogAvisos from "@/components/Avisos/Dialog";
import empleadoSelector from "@/components/Selectores/EmpleadoSelector";
import TooltipGenerico from "@/components/ui/TooltipGenerico.vue";
import { solicitudesPermisosService } from "@/services/permisos/solicitudesPermisos.service";
import { permisosService } from "@/services/permisos/permisos.service";

export default {
  name: "validacionPermisosRRHH",
  components: {
    LoadSpinner,
    DialogAvisos,
    TooltipGenerico,
    empleadoSelector,
  },
  data() {
    return {
      tab: null,
      //Cabeceras Tabla
      itemsPerPageList: [5, 10, 15, 20],
      pageOptions1: {
        page: 1,
        itemsPerPage: 5,
        totalPages: 0,
        pageCount: 0,
      },
      pageOptions2: {
        page: 1,
        itemsPerPage: 5,
        totalPages: 0,
        pageCount: 0,
      },
      pageOptions3: {
        page: 1,
        itemsPerPage: 5,
        totalPages: 0,
        pageCount: 0,
      },
      pageOptions4: {
        page: 1,
        itemsPerPage: 5,
        totalPages: 0,
        pageCount: 0,
      },
      tituloBloqueConsulta: "Consulta Permisos",
      buscado: false,
      selectorEmployee: false,
      selectedTab: "",
      tabs: {
        HOLIDAYS_VALIDATION_PENDING_RRHH: this.$t(
          "tHolidaysValidationPendingRRHH"
        ),
        HOLIDAYS_PENDING_VALIDATION: this.$t("tHolidaysPendingValidation"),
        VALIDATE_JUSTIFICATION: this.$t("lValidateJustification"),
        JUSTIFIED: this.$t("lJustified"),
      },
      selectedYear: null,
      //Selector años
      years: [],
      //Selector Permisos
      permissions: [],
      selectedPermission: null,
      //Busqueda Empleados
      employeeSearched: null,
      selectedIdEmployee: "",
      employeeName: null,
      dialogEmployee: false,
      //Dialogos
      dialogLoadSpinner: false,
      message: null,
      searchRequest: "",
      //Avisos
      stringAviso: "",
      titleAviso: "",
      icon: "",
      buttonYesOrNo: false,
      buttonYesOrNoPermiso: false,
      labelTextArea: "",
      flagTextArea: false,
      textAreaValidation: "",
      isPersistent: false,
      buttonAccpetOrReject: false,
      user: {},
      requestRRHH: [],
      requestGeneral: [],
      requestPendienteJust: [],
      requestJustified: [],
      datosExportacionExcel: [] /*Se ha creado para la exportacion del Excel.*/,
      rules: {
        val: validations,
      },
      headers: [
        {
          text: this.$t("lCode"),
          value: "empleado.idCiaEmpleado",
          align: "left",
          class: "headerTableColor",
          filterable: false,
        },
        {
          text: this.$t("lEmployee"),
          value: "nombreEmpleado",
          align: "left",
          class: "headerTableColor",
        },
        {
          text: this.$t("lPermissionType"),
          value: "permiso.nombre",
          class: "headerTableColor",
        },
        {
          text: this.$t("lDateRequest"),
          value: "fechaSolicitud",
          class: "headerTableColor",
          filterable: false,
        },
        {
          text: this.$t("lNumPermissionPeriod"),
          value: "periodoPermiso",
          class: "headerTableColor",
          filterable: false,
        },
        {
          text: this.$t("lState"),
          value: "estado.estado",
          class: "headerTableColor",
          filterable: false,
        },
        {
          text: this.$t("tValidate"),
          value: "validacion",
          align: "center",
          class: "headerTableColor",
          filterable: false,
        },
      ],
      headersDisfrutada: [
        {
          text: this.$t("lCode"),
          value: "empleado.idCiaEmpleado",
          align: "left",
          sortable: false,
          class: "headerTableColor",
          filterable: false,
        },
        {
          text: this.$t("lEmployee"),
          value: "nombreEmpleado",
          align: "left",
          sortable: false,
          class: "headerTableColor",
        },
        {
          text: this.$t("lPermissionType"),
          value: "permiso.nombre",
          class: "headerTableColor",
          align: "left",
        },
        {
          text: this.$t("lDateRequest"),
          value: "fechaSolicitud",
          class: "headerTableColor",
          align: "left",
          filterable: false,
        },
        {
          text: this.$t("lState"),
          value: "estado.estado",
          class: "headerTableColor",
          align: "left",
          filterable: false,
        },
        {
          text: this.$t("lNunPermissionPeriod"),
          value: "periodoPermiso",
          class: "headerTableColor",
          align: "left",
          filterable: false,
        },
        {
          text: this.$t("lProof"),
          value: "justificante",
          align: "center",
          class: "headerTableColor",
          filterable: false,
        },
      ],
    };
  },
  methods: {
    activeSpinner() {
      this.dialogLoadSpinner = true;
    },
    desactiveSpinner() {
      this.dialogLoadSpinner = false;
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.isPersistent = persistent;
      this.buttonYesOrNo = buttons;
      this.flagTextArea = false;
      this.buttonAccpetOrReject = false;
      this.buttonYesOrNoPermiso = false;
      !this.buttonYesOrNo ? this.$refs.modalDialog.popUp() : "";
    },
    confirmaOperacionConTextArea(
      icon,
      title,
      message,
      label,
      textAreaValidation,
      textArea,
      persistent,
      buttonAcceptOrReject,
      buttonYesOrNoPermiso
    ) {
      this.icon = icon;
      this.titleAviso = title;
      this.stringAviso = message;
      this.labelTextArea = label;
      this.flagTextArea = textArea;
      this.textAreaValidation = textAreaValidation;
      this.isPersistent = persistent;
      this.buttonAccpetOrReject = buttonAcceptOrReject;
      this.buttonYesOrNo = false;
      this.buttonYesOrNoPermiso = buttonYesOrNoPermiso;
    },

    yearsSelector() {
      this.now = new Date();
      this.month = "" + (this.now.getMonth() + 1);
      this.day = "" + this.now.getDate();
      this.year = this.now.getFullYear();
      this.years.push(this.year - 1);
      this.years.push(this.year);
      this.years.push(this.year + 1);
    },
    async permissionSelector() {
      try {
        const response = await permisosService.getPermissions();
        response.data.forEach((element) => {
          let permiso = {
            idTipoPermiso: element.idTipoPermiso,
            nombre: element.nombre,
            isActive: element.fechaBaja === null,
          };
          this.permissions.push(permiso);
        });
      } catch (error) {
        this.gestionAvisos(
          error,
          "error",
          this.$t("tErrorAlert"),
          this.$t("e" + error.response.data.errorKey),
          false,
          false
        );
      }
    },

    validar() {
      return this.$refs.form.validate();
    },
    getRequestValidationRRHH() {
      this.message = this.$t("lPerformingSearch");
      this.requestRRHH = [];
      this.activeSpinner();
      solicitudesPermisosService
        .getRequestsValidaciones(3, 0)
        .then((response) => {
          this.requestRRHH = response.data;
        })
        .catch((error) => {
          this.gestionAvisos(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
        });
    },

    formateDatePeriodo(date) {
      let fecha = new Date(date);
      let numMonth = fecha.getMonth();
      let year = fecha.getFullYear();
      let month = null;
      let day = fecha.getDate();
      switch (numMonth) {
        case 0:
          month = "Ene";
          break;
        case 1:
          month = "Feb";
          break;
        case 2:
          month = "Mar";
          break;
        case 3:
          month = "Abr";
          break;
        case 4:
          month = "May";
          break;
        case 5:
          month = "Jun";
          break;
        case 6:
          month = "Jul";
          break;
        case 7:
          month = "Ago";
          break;
        case 8:
          month = "Sep";
          break;
        case 9:
          month = "Oct";
          break;
        case 10:
          month = "Nov";
          break;
        case 11:
          month = "Dic";
          break;
      }
      fecha = day + " de " + month + " " + year;
      return fecha;
    },
    saveEmpleadoSelector(empleado) {
      this.selectedIdEmployee = "";
      this.employeeName = "";
      this.employeeSearched = "";
      if (empleado !== null && empleado !== undefined) {
        this.employeeName =
          empleado[0].nombre +
          " " +
          empleado[0].primerApellido +
          " " +
          empleado[0].segundoApellido;
        this.selectedIdEmployee = empleado[0].idCiaEmpleado;
        this.selectorEmployee = false;
      }
    },
    confirmarRechazo(item) {
      let rechazoPeticion = false;
      let rechazoGeneral = true;
      //Estado pendiente de validar justificante  debe existir la opcion de rechazar peticion aparte de la de rechazar justificante
      if (item.estado.idEstado == 8) {
        rechazoPeticion = true;
        rechazoGeneral = false;
      }
      this.confirmaOperacionConTextArea(
        "question",
        this.$t(
          item.estado.idEstado == 8
            ? "tPermissionRejectJutificante"
            : "tPermissionReject"
        ),
        this.$t("lPermissionValidationReject"),
        this.$t("lVacationRefuseTextAreaMessage"),
        this.$t("lVacationRefuseTextAreaMessageCanNotBeEmpty"),
        true,
        true,
        rechazoGeneral,
        rechazoPeticion
      );
      this.$refs.modalDialog
        .popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            this.message = this.$t("lPerformingSearch");
            this.activeSpinner();
            item.isValidada = false;
            solicitudesPermisosService
              .updateEstadoSolicitudValidacionRRHH(
                item,
                result.value,
                result.rechazoPermiso
              )
              .then(() => {
                this.getRequestValidationRRHH();
                this.getRequestPendingJustify();
                this.getRequestValidationGeneral();
                this.getRequestJustified(true);
                this.gestionAvisos(
                  "success",
                  this.$t("tOkAlert"),
                  this.$t("lPermissionValidationRejectAlert"),
                  false,
                  false
                );
              });
          }
        })
        .catch((error) => {
          this.gestionAvisos(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
        });
    },
    confirmarValidate(item) {
      this.gestionAvisos(
        "question",
        this.$t("tPermissionAccept"),
        this.$t("lPermissionValidationAccept"),
        true,
        true
      );
      this.$refs.modalDialog
        .popUpPromise()
        .then((result) => {
          if (result.isConfirmed) {
            this.message = this.$t("lPerformingSearch");
            this.activeSpinner();
            item.isValidada = true;
            solicitudesPermisosService
              .updateEstadoSolicitudValidacionRRHH(item, "")
              .then(() => {
                this.gestionAvisos(
                  "success",
                  this.$t("tOkAlert"),
                  this.$t("lPermissionValidacionAcceptAlert"),
                  false,
                  false
                );
                this.getRequestValidationRRHH();
                this.getRequestPendingJustify();
                this.getRequestValidationGeneral();
                this.getRequestJustified(true);
              });
          }
        })
        .catch((error) => {
          this.gestionAvisos(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
        });
    },

    getRequestValidationGeneral() {
      this.message = this.$t("lPerformingSearch");
      this.activeSpinner();
      solicitudesPermisosService
        .getAllRequest()
        .then((response) => {
          this.requestGeneral = response.data;
        })
        .catch((error) => {
          this.gestionAvisos(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
        });
    },
    downloadJustificante(idSolicitudPermiso) {
      solicitudesPermisosService
        .downloadJustificante(idSolicitudPermiso)
        .then((response) => {
          let blob = new Blob([response.data], { type: "application/*" });
          let name = response.headers.downloadfilename;
          // Se procesa la respuesta
          const url = window.URL.createObjectURL(blob);
          const link = document.createElement("a");
          link.href = url;
          link.setAttribute("download", name);
          document.body.appendChild(link);
          link.click();
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        });
    },
    getRequestPendingJustify() {
      this.message = this.$t("lPerformingSearch");
      this.activeSpinner();
      this.requestPendienteJust = [];
      solicitudesPermisosService
        .getRequestsValidaciones(5, 8)
        .then((response) => {
          this.requestPendienteJust = response.data;
        })
        .catch((error) => {
          this.gestionAvisos(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
        });
    },
    getRequestJustified(mostrarMensaje) {
      /************************************************************************************
       * Modificación: se ha sustituido por cero el valor del Id , del Año seleccionado y tipoPermiso  *
       * cuando los desplegables se dejan vacíos.                                         *
       ************************************************************************************/
      let idTipoPermiso = 0; // Por defecto, se inicializa en 0

      // Verifica si `this.selectedPermission` no es `null` antes de acceder a `idTipoPermiso`
      if (
        this.selectedPermission &&
        this.selectedPermission.idTipoPermiso !== null
      ) {
        idTipoPermiso = this.selectedPermission.idTipoPermiso;
      }
      if (this.employeeName === null) {
        this.selectedIdEmployee = 0;
      }
      if (this.selectedYear === null) {
        this.selectedYear = 0;
      }

      this.message = this.$t("lPerformingSearch");
      this.activeSpinner();
      this.requestJustified = [];
      solicitudesPermisosService
        .getAllFilteredByNameAndYearAndTypePermission(
          this.selectedIdEmployee,
          this.selectedYear,
          idTipoPermiso
        )
        .then((response) => {
          this.requestJustified = response.data;
          if (this.requestJustified.length === 0) {
            if (mostrarMensaje) {
              this.gestionAvisos(
                "warning",
                this.$t("tInfoAlert"),
                this.$t("lNoPermission"),
                false,
                false
              );
            }
          } else {
            this.buscado = true;
          }
        })
        .catch((error) => {
          this.gestionAvisos(
            error,
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        })
        .finally(() => {
          this.desactiveSpinner();
        });
    },
    getUserLoggedIn() {
      this.idCiaEmpleado = JSON.parse(this.$store.getters.user).idCiaEmpleado;
      this.user = JSON.parse(this.$store.getters.user);
    },
    getArrayNumPages(value) {
      if (value <= 1){
        return [1];
      }
      let range = (start, stop, step) =>
        Array.from(
          { length: (stop - start) / step + 1 },
          (_, i) => start + i * step
        );
      return range(1, value, 1);
    },

    //Metodo para evaluar la pestaña en la que se encuentra y cargar los datos correspondientes para exportar
    selectDataToExport() {
      switch (this.selectedTab) {
        case this.tabs.HOLIDAYS_VALIDATION_PENDING_RRHH:
          this.datosExportacionExcel = this.requestRRHH;
          return;
        case this.tabs.HOLIDAYS_PENDING_VALIDATION:
          this.datosExportacionExcel = this.requestGeneral;
          return;
        case this.tabs.VALIDATE_JUSTIFICATION:
          this.datosExportacionExcel = this.requestPendienteJust;
          return;
        case this.tabs.JUSTIFIED:
          this.datosExportacionExcel = this.requestJustified;
          return;
      }
    },
    /**********************************************************************************
     * Modificación: se ha creado este método para exportar la información de         *
     * las tablas de cada pestaña de Validación de Permisos a un Excel. Se recorre    *
     * la información que proporciona el GET para coger solo los datos que se         *
     * muestran en la tabla y se forma una lista de objetos. Cada objeto estará       *
     * formado por siete campos. Cada objeto será un permiso de la tabla. Una vez     *
     * realizado esto, se hace un POST que será recogido en el back.                  *
     * ********************************************************************************/
    exportar() {
      //-----------PESTAÑAS-------------
      //Pendientes de validar por RRHH
      //Pendiente de validar
      //Pendientes de justificar
      //Justificado
      //--------------------------------

      this.selectDataToExport();
      let permisos = [];

      for (let i = 0; i < this.datosExportacionExcel.length; i++) {
        let permiso = {
          idCiaEmpleado: this.datosExportacionExcel[i].empleado.idCiaEmpleado,
          nombreEmpleado: this.datosExportacionExcel[i].nombreEmpleado,
          nombre: this.datosExportacionExcel[i].permiso.nombre,
          fechaSolicitud: this.datosExportacionExcel[i].fechaSolicitud,
          fechaInicio: this.datosExportacionExcel[i].fechaInicio,
          fechaFin: this.datosExportacionExcel[i].fechaFin,
          estado: this.datosExportacionExcel[i].estado.estado,
        };

        permisos.push(permiso);
      }

      solicitudesPermisosService
        .exportarPermisos(permisos)
        .then((response) => {
          const url = window.URL.createObjectURL(new Blob([response.data]));
          const link = document.createElement("a");
          link.href = url;
          link.setAttribute("download", "ValidacionPermisos.xlsx");
          document.body.appendChild(link);
          link.click();
        })
        .catch((error) => {
          this.gestionAvisos(
            "error",
            this.$t("tErrorAlert"),
            this.$t("e" + error.response.data.errorKey),
            false,
            false
          );
        });
    },
  },

  watch:{
    //Se añade el watch para que al cambiar de pestaña se limpie el filtro de búsqueda
    selectedTab(newTab, oldTab){
        this.searchRequest = ""     
    }
  },

  computed: {
    pageTitle() {
      return this.$route.meta.title;
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    //Metodo que comprueba que hay datos para habilitar o deshabilitar el botón de exportar
    isDisabled() {
      switch (this.selectedTab) {
        case this.tabs.HOLIDAYS_VALIDATION_PENDING_RRHH:
          return this.requestRRHH.length === 0;
        case this.tabs.HOLIDAYS_PENDING_VALIDATION:
          return this.requestGeneral.length === 0;
        case this.tabs.VALIDATE_JUSTIFICATION:
          return this.requestPendienteJust.length === 0;
        case this.tabs.JUSTIFIED:
          return this.requestJustified.length === 0;
        default:
          return false;
      }
    },
  },
  created() {
    this.yearsSelector();
    this.permissionSelector();
    this.getUserLoggedIn();
    this.getRequestValidationRRHH();
    this.getRequestPendingJustify();
    this.getRequestValidationGeneral();
    this.getRequestJustified(false);
    //Damos valor a la propiedad selectedTab con la pestaña que se encuentra inicialmente
    this.selectedTab = this.tabs.HOLIDAYS_VALIDATION_PENDING_RRHH;
  },
};
</script>
