<template>
  <div id="componenteCabecera">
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
    <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
      <v-row class="mt-5 mb-5 ml-0">
        <div v-if="pageTitle"><h2>{{ this.pageTitle }}</h2></div>
      </v-row>
      <v-row v-if="flagSearch">
        <v-text-field v-model="searchFinal" outlined class="text-field-class ml-3" clearable :append-icon="searchIcon"
                      :label="$t('lFilter')"
                      @input="filterSearchFunction"></v-text-field>
      </v-row>
      <v-row v-if="flagSearchWithPagination">
        <v-text-field v-model="searchComputed" outlined class="text-field-class ml-3" clearable :append-icon="searchIcon"
                      :label="$t('lFilterCompania')" 
                      @input="filterSearchFunction"></v-text-field>
      </v-row>
      <v-row v-if="flagSearchWithPaginationName">
              <v-text-field v-model="searchFinal" outlined class="text-field-class ml-3" clearable :append-icon="searchIcon"
                            :label="flagWithCiaCode ? $t('lFilterCiaCode') : $t('lFilter')"
                            @input="buscarInformacion(searchFinal)"></v-text-field>
      </v-row>

      <v-row v-if="flagSearchWithPaginationCiaCode">
              <v-text-field v-model="searchFinal" outlined class="text-field-class ml-3" clearable :append-icon="searchIcon"
                            :label="$t('lFilterCiaCode')"
                            @input="buscarInformacion(searchFinal)"></v-text-field>
      </v-row>
      <v-row v-if="flagValidacionVacacionesRRHH">
              <v-text-field v-model="searchComputed" outlined class="text-field-class ml-3" clearable :append-icon="searchIcon"
                            :label="$t('lFilter')"
                            @input="filterSearchFunction"></v-text-field>
      </v-row>
      <v-row v-if="flagValidacionDiasSobreesfuerzo">
              <v-text-field v-model="searchComputed" outlined class="text-field-class ml-3" clearable :append-icon="searchIcon"
                            :label="$t('lFilter')"
                            @input="filterSearchFunction"></v-text-field>
      </v-row>

      <v-row v-if="flagNameEmployee" class="pb-5">
        <v-card-title class="pb-0">
          <h3 style="font-weight: bold;" class="mr-2"
              :class="{codigoEmpleadoDark: isDark,codigoEmpleadoLight: !isDark}">
            {{ user.idCiaEmpleado }}
          </h3>
          <h3>
            {{ user.nombre }} {{ user.primerApellido }} {{ user.segundoApellido }}
          </h3>
        </v-card-title>
      </v-row>
      <v-row>
        <v-col cols="12" sm="3" v-if="flagCode">
          <!--          Filtro por Código-->
          <v-text-field v-model="searchVariableByCode" outlined class="text-field-class" type="text"
                        :rules="[rules.val.numeric]"
                        :label="headers[0].text" clearable :append-icon="codeIconAux !== '' ? codeIconAux : codeIcon"
                        @input="codeIconAux = ''" @change="codeIconAux = ''"
                        @keydown.enter="find"
                        @click:clear="codeIcon = 'mdi-magnify'; searchVariableByCode = ''" hide-details>
          </v-text-field>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagName">
          <!--          Filtros por Nombre-->
          <v-text-field v-model="searchVariableByName" outlined class="text-field-class" type="text"
                        :label="headers[1].text" clearable :append-icon="nameIconAux !== '' ? nameIconAux : nameIcon"
                        @click:clear="nameIcon = 'mdi-magnify'"
                        @keydown.enter="find"
                        @input="nameIconAux = ''" @change="nameIconAux = ''">
          </v-text-field>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagStatus">
          <!-- Filtro por Estado -->
          <v-select outlined class="text-field-class v-selector-class"
                    v-model="estadosSelected" :items="estados"
                    @keydown.enter="find"
                    multiple item-text="nombre" item-value="idEstadoProyecto" :label="$t('lState')"
                    clearable>
          </v-select>
        </v-col>

        <v-col cols="12" sm="3" v-if="flagIAsPasadas">
          <!-- Filtro por Estado -->
          <v-select outlined class="text-field-class v-selector-class"
                    v-model="estadosSelected" :items="estados"
                    multiple item-text="nombre" item-value="id" :label="$t('lState')"
                    clearable>
          </v-select>
        </v-col>
       
        <v-col cols="12" sm="3" v-if="flagOriginProject">
          <v-text-field v-model="proyectosPadreSelectedFilter" outlined class="text-field-class " type="text"
                        :rules="[rules.val.numeric]"
                        @keydown.enter="find"
                        :label="headers[2].text" clearable
                        :append-icon="originProjectIconAux !== '' ? originProjectIconAux : originProjectIcon"
                        @input="originProjectIconAux = ''" @change="originProjectIconAux = ''"
                        @click:clear="originProjectIcon = 'mdi-magnify'" hide-details>
          </v-text-field>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagCliente">
          <!--          Filtros por Cliente-->
          <v-text-field outlined class="text-field-class" :value="clientesSelectedFilter2" @click="openDialogCliente"
                        readonly
                        :label="headers[7].text" clearable
                        @keydown.enter="find"
                        :append-icon="clientIconAux !== '' ? clientIconAux : clientIcon"
                        @input="clientIconAux = ''" @change="clientIconAux = ''"
                        @click:clear="clientIcon = 'mdi-briefcase-search-outline'; clientesSelectedFilter = []">
          </v-text-field>
        </v-col>
        <v-col cols="12" sm="4" v-if="flagInitialMonth">
          <!--          Filtro por fecha inicio desde-->
          <v-menu
              class="px-4 ma-4"
              v-model="calendarInitialMonth"
              ref="menuStartDateEnd"
              :close-on-content-click="false"
              min-width="350px"
              transition="scale-transition"
              offset-y
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined readonly
                            class="text-field-class"
                            append-icon="mdi-calendar-month-outline"
                            @keydown.enter="find"
                            :value="setSeparatorToDatePickerDays(filterStartMonth)"
                            v-bind="attrs" v-on="on" @click:clear="filterStartMonth=''" @click:append="on.click">
                            <template v-slot:label>
                              <div>
                                {{ $t('lStartDateShort') }} 
                                <span class="red-text">*</span>
                              </div>
                            </template>
              </v-text-field>
            </template>
            <v-date-picker
                @input="calendarInitialMonth=false"
                v-if="calendarInitialMonth"
                v-model="filterStartMonth"
                :max="(flagExpandDateRange ? (filterFinalMonth || lastDayOfTheYear) : (filterFinalMonth || nowDate))"
                width="350px" type="month"
                locale="es-ES">
            </v-date-picker>
          </v-menu>
        </v-col>
        <!--          Filtro por fecha FIN desde-->
        <v-col cols="12" sm="4" v-if="flagFinalMonth">
          <v-menu
              class="px-4 ma-4"
              v-model="calendarFinalMonth"
              ref="menuEndDateEnd"
              :close-on-content-click="false"
              transition="scale-transition"
              offset-y 
              min-width="350px"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined readonly
                            class="text-field-class"
                            :disabled="filterStartMonth.length === 0"
                            append-icon="mdi-calendar-month-outline"
                            @keydown.enter="find"
                            :value="setSeparatorToDatePickerDays(filterFinalMonth)"
                            v-bind="attrs" v-on="on" @click:append="on.click">
                            <template v-slot:label>
                              <div>
                                {{ $t('lEndDateShort') }} 
                                <span class="red-text">*</span>
                              </div>
                            </template>
              </v-text-field>
            </template>
            <v-date-picker
                @input="calendarFinalMonth = false"
                v-if="calendarFinalMonth"
                v-model="filterFinalMonth"
                :min="filterStartMonth"
                :max="(flagExpandDateRange ? lastDayOfTheYear : nowDate )"
                width="350px"
                locale="es-ES" type="month">
            </v-date-picker>
          </v-menu>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagWeekDate">
          <!-- Date picker periodo de validacion de IAs-->
          <v-menu
              class="px-4 ma-4"
              v-model="calendarValidationDate"
              ref="validationDatePîcker"
              :close-on-content-click="false"
              transition="scale-transition"
              offset-y 
              min-width="350px"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined readonly
                            class="text-field-class"
                            append-icon="mdi-calendar-month-outline"
                            :value="setSeparatorToDatePickerDays(validationDate)"
                            :label="$t('lStartDateShort')" :placeholder="$t('lRequiredPlaceholder')"
                            v-bind="attrs" v-on="on" @click:append="on.click" @click:clear="validationDate = ''">
              </v-text-field>
            </template>
            <v-date-picker
                @input="calendarValidationDate = false"
                v-if="calendarValidationDate"
                v-model="validationDate"
                :max="periodOfValidation.last"
                :min="periodOfValidation.first"
                width="350px"
                locale="es-ES"
                first-day-of-week="1"
            >

            </v-date-picker>
          </v-menu>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagSelectorPLWorkteam">
          <!--    Filtros por jefes de proyecto para equipos de trabajo  -->
          <v-text-field outlined class="text-field-class" :value="employeesNames.join(', ')"
                        :placeholder="$t('lRequiredPlaceholder')" :disabled="empDisabled" type="text" clearable
                        readonly :append-icon="employeeIconAux !== '' ? employeeIconAux : employeeIcon"
                        @input="employeeIconAux = ''"
                        @change="employeeIconAux = ''"
                        @click="dialogEmpleadoSelector = true"
                        @click:clear="selectedEmpleados = [];selectedIdsEmployees = [];employeesNames = [];manDisabled = false; employeeIcon = 'mdi-account-multiple-plus-outline'
                clearEmployee()">
                <template v-slot:label>
                  <div>
                    {{ $t('lRoleJefeProyecto') }} 
                    <span class="red-text">*</span>
                  </div>
                </template>
          </v-text-field>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagSelectorEmployeeWorkteam">
          <!--    Filtros por empleados para equipos de trabajo  -->
          <v-text-field outlined class="text-field-class" :value="employeesNames.join(', ')"
                        :placeholder="$t('lRequiredPlaceholder')" :disabled="empDisabled" type="text" clearable
                        readonly :append-icon="employeeIconAux !== '' ? employeeIconAux : employeeIcon"
                        @input="employeeIconAux = ''"
                        @change="employeeIconAux = ''"
                        @click="dialogEmpleadoSelector = true"
                        @click:clear="selectedEmpleados = [];selectedIdsEmployees = [];employeesNames = [];manDisabled = false; employeeIcon = 'mdi-account-multiple-plus-outline'
                clearEmployee()">
                <template v-slot:label>
                  <div>
                    {{ $t('lEmployee') }} 
                    <span class="red-text">*</span>
                  </div>
                </template>
          </v-text-field>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagInitialDateWorkteam">
  <!--  Filtro por fecha de inicio para equipos de trabajo -->
  <v-menu
    class="px-4 ma-4"
    v-model="calendarStartDate"
    ref="menuWarrantyDateEnd"
    :close-on-content-click="false"
    transition="scale-transition"
    offset-y min-width="auto"
  >
    <template v-slot:activator="{ on, attrs }">
      <v-text-field
        outlined
        readonly
        clearable
        class="text-field-class"
        append-icon="mdi-calendar-month-outline"
        @keydown.enter="find"
        :value="setSeparatorToDatePickerDays(filterInitialDate)"
        v-bind="attrs"
        v-on="on"
        @click:append="on.click"
        @click:clear="clearDates"
      >
        <template v-slot:label>
          <div>{{ $t('lStartDateShort') }}</div>
        </template>
      </v-text-field>
    </template>
    <v-date-picker
      @input="calendarStartDate = false"
      v-if="calendarStartDate"
      v-model="filterInitialDate"
      :max="filterFinalDate"
      width="300"
      locale="es-ES"
      first-day-of-week="1"
    />
  </v-menu>
</v-col>

<v-col cols="12" sm="3" v-if="flagFinalDateWorkteam">
  <!-- Filtro por fecha de fin para equipos de trabajo-->
  <v-menu
    class="px-4 ma-4"
    v-model="calendarFinalDate"
    ref="menuWarrantyDateEnd"
    :close-on-content-click="false"
    transition="scale-transition"
    offset-y min-width="auto"
  >
    <template v-slot:activator="{ on, attrs }">
      <v-text-field
        outlined
        readonly
        clearable
        class="text-field-class"
        append-icon="mdi-calendar-month-outline"
        @keydown.enter="find"
        :value="setSeparatorToDatePickerDays(filterFinalDate)"
        v-bind="attrs"
        v-on="on"
        @click:append="on.click"
        @click:clear="filterFinalDate = ''"
        :disabled="filterInitialDate.length === 0"
      >
        <template v-slot:label>
          <div>{{ $t('lEndDate') }}</div>
        </template>
      </v-text-field>
    </template>
    <v-date-picker
      @input="calendarFinalDate = false"
      v-if="calendarFinalDate"
      v-model="filterFinalDate"
      :min="filterInitialDate"
      :max="(flagExpandDateRange ? lastDayOfTheYear : nowDate)"
      width="300"
      locale="es-ES"
      first-day-of-week="1"
    />
  </v-menu>
</v-col>

        <v-col cols="12" sm="3" v-if="flagInitialDate">
          <!--          Filtro por fecha Garantia desde-->
          <v-menu
              class="px-4 ma-4"
              v-model="calendarStartDate"
              ref="menuWarrantyDateEnd"
              :close-on-content-click="false"
              transition="scale-transition"
              offset-y 
              min-width="350px"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined readonly
                            class="text-field-class"
                            append-icon="mdi-calendar-month-outline"
                            @keydown.enter="find"
                            :value="setSeparatorToDatePickerDays(filterInitialDate)"                           
                            v-bind="attrs" v-on="on" @click:append="on.click" @click:clear="filterInitialDate = ''"
                            >
                            <template v-slot:label>
                              <div>
                                {{ $t('lStartDateShort') }} 
                                <span class="red-text">*</span>
                              </div>
                            </template>
              </v-text-field>
            </template>
            <v-date-picker
                @input="calendarStartDate = false"
                v-if="calendarStartDate"
                v-model="filterInitialDate"
                :max="filterFinalDate"
                width="350px"
                locale="es-ES"
                first-day-of-week="1"
            >

            </v-date-picker>
          </v-menu>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagFinalDate">
          <!--          Filtro por fecha Garantia desde-->
          <v-menu
              class="px-4 ma-4"
              v-model="calendarFinalDate"
              ref="menuWarrantyDateEnd"
              :close-on-content-click="false"
              transition="scale-transition"
              offset-y 
              min-width="350px"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined readonly
                            class="text-field-class"
                            :disabled="filterInitialDate.length === 0"
                            @keydown.enter="find"
                            append-icon="mdi-calendar-month-outline"
                            :value="setSeparatorToDatePickerDays(filterFinalDate)"
                            v-bind="attrs" v-on="on" @click:clear="filterFinalDate=''" @click:append="on.click">
                            <template v-slot:label>
                              <div>
                                {{ $t('lEndDate') }} 
                                <span class="red-text">*</span>
                              </div>
                            </template>
              </v-text-field>
            </template>
            <v-date-picker
                @input="calendarFinalDate = false"
                v-if="calendarFinalDate"
                v-model="filterFinalDate"
                :min="filterInitialDate"
                :max="(flagExpandDateRange ? lastDayOfTheYear : nowDate )"
                width="350px"
                locale="es-ES"
                first-day-of-week="1"
            >

            </v-date-picker>
          </v-menu>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagInitialLongTermDate">
          <!--          Filtro desde fecha (Largo Plazo)-->
          <v-menu
              class="px-4 ma-4"
              v-model="calendarStartDate"
              ref="menuWarrantyDateEnd"
              :close-on-content-click="false"
              transition="scale-transition"
              offset-y min-width="350px"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined readonly
                            class="text-field-class"
                            append-icon="mdi-calendar-month-outline"
                            :value="setSeparatorToDatePickerDays(filterInitialDate)"
                            :placeholder="$t('lRequiredPlaceholder')"
                            v-bind="attrs" v-on="on" @click:append="on.click" @click:clear="filterInitialDate = ''">
                            <template v-slot:label>
                              <div>
                                {{ $t('lStartDateShort') }} 
                                <span class="red-text">*</span>
                              </div>
                            </template>
              </v-text-field>
            </template>
            <v-date-picker
                @input="calendarStartDate = false"
                v-if="calendarStartDate"
                v-model="filterInitialDate"
                :max="filterFinalDate"
                :allowed-dates="maxInitialLongTermDate"
                width="350px"
                locale="es-ES"
                first-day-of-week="1"
            >

            </v-date-picker>
          </v-menu>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagFinalLongTermDate">
          <!--          Filtro hasta fecha (Largo Plazo)-->
          <v-menu
              class="px-4 ma-4"
              v-model="calendarFinalDate"
              ref="menuWarrantyDateEnd"
              :close-on-content-click="false"
              transition="scale-transition"
              offset-y min-width="350px"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined readonly
                            class="text-field-class"
                            :disabled="filterInitialDate.length === 0"
                            append-icon="mdi-calendar-month-outline"
                            :value="setSeparatorToDatePickerDays(filterFinalDate)"
                            :placeholder="$t('lRequiredPlaceholder')"
                            v-bind="attrs" v-on="on" @click:clear="filterFinalDate=''" @click:append="on.click">
                            <template v-slot:label>
                              <div>
                                {{ $t('lEndDateShort') }} 
                                <span class="red-text">*</span>
                              </div>
                            </template>
              </v-text-field>
            </template>
            <v-date-picker
                @input="calendarFinalDate = false"
                v-if="calendarFinalDate"
                v-model="filterFinalDate"
                :min="filterInitialDate"
                :allowed-dates="minFinalLongTermDate"
                width="350px"
                locale="es-ES"
                first-day-of-week="1"
            >

            </v-date-picker>
          </v-menu>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagInitalDateBetween" v-show="advSearchSelected">
          <!--          Filtro por fecha inicio desde-->
          <v-menu class="px-4 ma-4" v-model="calendarStartDateStartActive"
                  ref="menuStartDateStart" :close-on-content-click="false" transition="scale-transition" offset-y
                  min-width="350px">
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined class="text-field-class" append-icon="mdi-calendar-month-outline"
                            :value="setSeparatorToDatePickerDays(filterStartDateDesde)" readonly clearable
                            @keydown.enter="find"
                            :label="headers[3].text  + ' ' + $t('lFrom') " v-bind="attrs" v-on="on"
                            @click:clear="filterStartDateDesde=''"
                            @click:append="on.click">
              </v-text-field>
            </template>
            <v-date-picker @input="calendarStartDateStartActive = false" v-if="calendarStartDateStartActive"
                           v-model="filterStartDateDesde" :max="filterStartDateHasta" width="350px" locale="es-ES"
                           first-day-of-week="1">
            </v-date-picker>
          </v-menu>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagInitalDateBetween" v-show="advSearchSelected">
          <!--Filtro por fecha inicio hasta-->
          <v-menu
              class="px-4 ma-4"
              v-model="calendarStartDateEndActive"
              ref="menuStartDateEnd"
              :close-on-content-click="false"
              min-width="350px"
              transition="scale-transition"
              offset-y
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-calendar-month-outline"
                            @keydown.enter="find"
                            :value="setSeparatorToDatePickerDays(filterStartDateHasta)" readonly
                            :label="headers[3].text  + ' ' + $t('lTo') " clearable
                            v-bind="attrs" v-on="on" @click:clear="filterStartDateHasta=''" @click:append="on.click">
              </v-text-field>
            </template>
            <v-date-picker
                @input="calendarStartDateEndActive=false"
                v-if="calendarStartDateEndActive"
                v-model="filterStartDateHasta"
                :min="filterStartDateDesde"
                width="350px"
                locale="es-ES"
                first-day-of-week="1"
            >
            </v-date-picker>
          </v-menu>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagFinalDateBetween" v-show="advSearchSelected">
          <!--          Filtro por fecha FIN desde-->
          <v-menu
              class="px-4 ma-4"
              v-model="calendarEndDateStartActive"
              ref="menuEndDateStart"
              :close-on-content-click="false"
              transition="scale-transition"
              offset-y min-width="350px"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined
                            class="text-field-class"
                            append-icon="mdi-calendar-month-outline"
                            @keydown.enter="find"
                            :value="setSeparatorToDatePickerDays(filterEndDateDesde)" readonly
                            :label="headers[4].text  + ' ' + $t('lFrom') " clearable
                            v-bind="attrs" v-on="on" @click:clear="filterEndDateDesde=''" @click:append="on.click">

              </v-text-field>
            </template>
            <v-date-picker
                @input="calendarEndDateStartActive=false"
                v-if="calendarEndDateStartActive"
                v-model="filterEndDateDesde"
                :max="filterEndDateHasta"
                width="350px"
                locale="es-ES"
                first-day-of-week="1"
            >
            </v-date-picker>
          </v-menu>
        </v-col>
        <!--Modificación: Unidad de Ejecucion para Informe de Productividad-->
        <v-col cols="12" sm="4" v-if="flagUE_IP">
          <!--    Filtro por unidades de ejecución para Informe de Productividad-->
          <v-text-field outlined class="text-field-class v-selector-class"
                        :value="unidadEjecucionSelected" type="text"
                        :append-icon="ueIconAux !== '' ? ueIconAux : ueIcon"
                        :label="$t('lEU2')" @click="openDialogUE"
                        @keydown.enter="find"
                        @input="ueIconAux = ''"
                        @change="ueIconAux = ''"
                        clearable readonly
                        @click:clear="unidadesEjecucionList = []; unidadesEjecucionSelectedIds=[]; unidadesEjecucionSelected=[]; ueIcon ='mdi-account-cog-outline'">
          </v-text-field>
        </v-col>   
        <v-col cols="12" sm="4" v-if="flagSelectorEmployee">
          <!--    Filtros por empleados   -->
          <v-text-field outlined class="text-field-class" :value="employeesNames.join(', ')"
                        :label="$t('lEmployees')" :disabled="empDisabled" type="text" clearable
                        readonly :append-icon="employeeIconAux !== '' ? employeeIconAux : employeeIcon"
                        @input="employeeIconAux = ''"
                        @change="employeeIconAux = ''"
                        @click="dialogEmpleadoSelector = true"
                        @click:clear="selectedEmpleados = [];selectedIdsEmployees = [];employeesNames = [];manDisabled = false; employeeIcon = 'mdi-account-multiple-plus-outline'
                clearEmployee()">
                <template v-slot:label>
                  <div>
                    {{ $t('lEmployee') }} 
                    <span v-if="!flagNotRequiredEmployee && !pageTitle == $t('tProductivityReport')" class="red-text">*</span>
                  </div>
                </template>
          </v-text-field>
        </v-col>
        <v-col cols="12" sm="4" v-if="flagSelectorProject">        
          <!--    Filtro por proyectos-->
          <v-text-field class="text-field-class v-selector-class" outlined :value="selectedProyectoId.join(', ')"
                        :label="$t('tGestionProyectosProyecto')" type="text" readonly
                        :append-icon="projectIcon" clearable @click="dialogProyectoSelector = true"
                        :disabled="pageTitle === 'Solicitud días Sobreesfuerzo' && this.selectedEmpleados.length === 0"
                        @click:clear="selectedProyectoId=[], selectedProyecto = []">                
                <template v-slot:label>
                  <div>
                    {{ $t('tGestionProyectosProyecto') }} 
                    <span v-if="pageTitle === 'Solicitud días Sobreesfuerzo' " class="red-text">*</span>
                  </div>
                </template>
          </v-text-field>
        </v-col>

        <!-- Modificación: Línea de negocio Informe de Productividad-->
        <v-col cols="8" md="4" v-if="flagLN_IP">
          <v-tooltip v-if="unidadesEjecucionSelectedIds.length === 0" bottom>
            <template v-slot:activator="{ on, attrs }">
              <v-autocomplete
                outlined
                class="text-field-class"
                v-model="idLineaNegocio"
                :items="lineasNegocio"
                :item-text="(item) => item.lineaNegocio"
                item-value="idLineaNegocio"
                :disabled="unidadesEjecucionSelectedIds.length === 0"
                @click="openDialogLN"
                :label="$t('lBL')"
                auto-select-first
                v-bind="attrs"
                v-on="on"
              ></v-autocomplete>
            </template>
            <span>{{this.$t('lExecutionUnitRequired')  }}</span>
          </v-tooltip>

          <v-autocomplete
            v-else
            outlined
            class="text-field-class"
            v-model="idLineaNegocio"
            :items="lineasNegocio"
            :item-text="(item) => item.lineaNegocio"
            item-value="idLineaNegocio"
            :disabled="unidadesEjecucionSelectedIds.length === 0"
            @click="openDialogLN"
            :label="$t('lBL')"
            auto-select-first
            :no-data-text="$t('lNoBusinessLinesForUnit')"
          ></v-autocomplete>
        </v-col>
               
        <v-col cols="12" sm="3" v-if="flagWarantyDateBetween" v-show="advSearchSelected">
          <!--Filtro por fecha Garantia desde-->
          <v-menu
            class="px-4 ma-4"
            v-model="calendarWarrantyDateStartActive"
            ref="menuWarrantyDateStart"
            :close-on-content-click="false"
            transition="scale-transition"
            offset-y
            min-width="350px"
          >
            <template v-slot:activator="{ on, attrs }">
              <v-text-field
                outlined
                class="text-field-class"
                append-icon="mdi-calendar-month-outline"
                @keydown.enter="find"
                :value="setSeparatorToDatePickerDays(filterWarrantyDateDesde)"
                readonly
                :label="headers[5].text + ' ' + $t('lFrom')"
                clearable
                v-bind="attrs"
                v-on="on"
                @click:clear="filterWarrantyDateDesde=''"
                @click:append="on.click"
              ></v-text-field>
            </template>
            <v-date-picker
              @input="calendarWarrantyDateStartActive = false"
              v-if="calendarWarrantyDateStartActive"
              v-model="filterWarrantyDateDesde"
              :max="filterWarrantyDateHasta"
              width="350px"
              locale="es-ES"
              first-day-of-week="1"
            ></v-date-picker>
          </v-menu>
        </v-col>

        <v-col v-if="multipleRows() && !flagGestionProyectos && !flagUEGMI && !flagAlign" cols="6"></v-col>
        <v-col cols="12" sm="3" v-if="flagKickOffDate" v-show="advSearchSelected">
          <!-- Filtro por fecha Arranque Proyecto -->
          <v-menu class="px-4 ma-4" v-model="calendarKickOffDate"
                  ref="menuKickOffDate" :close-on-content-click="false" transition="scale-transition" offset-y
                  min-width="350px">
            <template v-slot:activator="{ on, attrs }">
              <v-text-field outlined class="text-field-class" append-icon="mdi-calendar-month-outline"
                            :value="setSeparatorToDatePickerDays(filterKickOffDate)" readonly clearable
                            :label="$t('lKickOffDate') + ' ' + $t('lFrom')" v-bind="attrs" v-on="on"
                            @click:clear="filterKickOffDate=''"
                            @keydown.enter="find"
                            @click:append="on.click">
              </v-text-field>
            </template>
            <v-date-picker @input="calendarKickOffDate = false" v-if="calendarKickOffDate"
                           v-model="filterKickOffDate" :max="filterEndDateDesde" :min="filterStartDateDesde" width="350px"
                           locale="es-ES" first-day-of-week="1">
            </v-date-picker>
          </v-menu>

       </v-col>
        <v-col cols="12" sm="3" v-if="flagUE" v-show="advSearchSelected">
          <!--    Filtro por unidades de ejecución-->
          <v-text-field outlined class="text-field-class v-selector-class"
                        :value="unidadEjecucionSelected" type="text"
                        :append-icon="ueIconAux !== '' ? ueIconAux : ueIcon"
                        :label="$t('lEU')" @click="openDialogUE"
                        @keydown.enter="find"
                        @input="ueIconAux = ''"
                        @change="ueIconAux = ''"
                        clearable readonly
                        @click:clear="unidadesEjecucionList = []; unidadesEjecucionSelectedIds=[]; unidadesEjecucionSelected=[]; ueIcon ='mdi-account-cog-outline'">
          </v-text-field>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagUEGMI">
          <!--    Filtro por unidades de ejecución SIN BOTÓN MÁS en Gestión Mensual Ingresos-->
          <v-text-field outlined class="text-field-class v-selector-class"
                        :value="unidadEjecucionSelected" type="text"
                        :append-icon="ueIconAux !== '' ? ueIconAux : ueIcon"
                        :label="$t('lEU')" @click="openDialogUE"
                        @keydown.enter="find"
                        @input="ueIconAux = ''"
                        @change="ueIconAux = ''"
                        clearable readonly
                        @click:clear="unidadesEjecucionList = []; unidadesEjecucionSelectedIds=[]; unidadesEjecucionSelected=[]; ueIcon ='mdi-account-cog-outline'">
          </v-text-field>
        </v-col>        
        <v-col cols="12" sm="2" v-if="flagNumDiasSobreesfuerzo">
          <!--    Numero de dias de sobreesfuerzo   -->
          <v-text-field outlined class="text-field-class"
                        type="number"
                        :label="$t('lNumberOfDays')"
                        step="any"
                        min="0"
                        ref="input"
                        validate-on-blur
                        :rules="[rules.numberRule]"
                        v-model.number.trim="numeroDiasSobreesfuerzoAct">  
              <template v-slot:label>
                <div>
                {{ $t('lNumberOfDays') }} <span class="red-text">*</span>
                </div>
            </template>
          </v-text-field>
        
        </v-col>

        <v-col cols="12" sm="3" v-if="flagRC" v-show="advSearchSelected">
          <!--          Filtros por responsables comerciales-->
          <v-text-field outlined class="text-field-class" :diabled="rcFilterActive" :value="rcsSelectedNames.join(', ')"
                        type="text"
                        :append-icon="rcIconAux !== '' ? rcIconAux : rcIcon" @input="rcIconAux = ''"
                        @keydown.enter="find"
                        @change="rcIconAux = ''" clearable
                        :label="$t('lRoleFilter2')" @click="openDialogRC"
                        @click:clear="rcIcon = 'mdi-briefcase-check-outline'; rcsSelectedNames = []; rcsSelectedIds=[]; rcsSelected=[]">
          </v-text-field>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagRT" v-show="advSearchSelected">
          <!--          Filtro por responsables técnico-->
          <v-text-field outlined class="text-field-class" :value="rtsSelectedNames.join(', ')"
                        type="text" :append-icon="rtIconAux !== '' ? rtIconAux : rtIcon" @input="rtIconAux = ''"
                        @change="rtIconAux = ''" clearable :disabled="rtDisabled"
                        @keydown.enter="find"
                        :label="$t('lRoleFilter1')" @click="openDialogRT"
                        @click:clear="rtIcon = 'mdi-xml'; rtsSelectedNames = [], rtsSelectedIds = [], rtsSelected = []">
          </v-text-field>
        </v-col>

        <v-row v-if="flagGestionProyectos" class="ml-1 mt-3">
          <div class="ml-2" @click="advSearch" v-show="!advSearchSelected">
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn tile fab small elevation="0" class="btn-cabecera-menu"
                       v-on="on" v-bind="attrs">
                  <v-icon small>mdi-plus</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t('lShowMoreFilters') }}</span>
            </v-tooltip>
          </div>
          <div class="ml-2" @click="advSearch" v-show="advSearchSelected">
            <v-tooltip content-class="custom-tooltip" bottom>
              <template v-slot:activator="{ on, attrs }">
                <v-btn tile fab small elevation="0" class="btn-cabecera-menu"
                       v-on="on" v-bind="attrs">
                  <v-icon small @click=clearFilter>mdi-minus</v-icon>
                </v-btn>
              </template>
              <span>{{ this.$t('lHideFilters') }}</span>
            </v-tooltip>
          </div>
        </v-row>
        <!--          Filtros por Manager-->
        <v-col cols="12" sm="3" v-if="flagManagers || flagEmployeesManagers">
          <v-text-field
              class="text-field-class"
              outlined
              readonly
              :value="managersNames.join(', ')"
              type="text"
              @keydown.enter="find"
              :append-icon="managerIconAux !== '' ? managerIconAux : managerIcon"
              @input="managerIconAux = ''"
              @change="managerIconAux = ''"
              :label="$t('lManagers')"
              :disabled="manDisabled"
              @click="openDialogSelectorManager"
              clearable
              @click:clear="managerSelected=[]; managerSelectedIds=[]; managersNames=[]; empDisabled=false; managerIcon = 'mdi-account-tie-outline'"
          >
          </v-text-field>
        </v-col>
        <v-col cols="12" sm="4" v-if="flagEstadosVacaciones">
          <v-autocomplete
              outlined
              class="text-field-class"
              v-model="selectEstadoVacaciones"
              :items="itemsEstadoVacaciones"
              item-text="estado"
              :label="$t('lState')"
              clearable
              @click:clear="selectEstadoVacaciones = ''"
          >
          </v-autocomplete>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagSelector">
          <v-text-field outlined class="text-field-class"
                        :value="list.join(', ')" :label="$t('tSelectManagers')" type="text"
                        readonly clearable
                        :append-icon="managerSelectorIconAux !== '' ? managerSelectorIconAux : managerSelectorIcon"
                        @click="openDialogManager"
                        @input="managerSelectorIconAux = ''" @change="managerSelectorIconAux = ''"
                        @click:clear="managerSelectorIcon = 'mdi-magnify'; list = []">
          </v-text-field>
        </v-col>
        <v-col cols="12" sm="3" v-if="flagEstadosImputaciones">
          <v-select
              class="text-field-class v-selector-class"
              outlined
              :items="estadosImputaciones"
              :disabled="manDisabled"
              v-model="estadoSelected"
              clearable
              @click:clear="estadoSelected = ''"
              :label="$t('lState')"
          ></v-select>
        </v-col>
      </v-row>
      <v-row>
          <v-col>            
            <span v-if="flagJustificacionSobreesfuerzo" style="color: red">{{$t('tRequestJustificationMessage')}}</span>          </v-col>
        <v-col cols="12" v-if="flagJustificacionSobreesfuerzo">
          <v-textarea
              class="text-field-class"
              outlined
              validate-on-blur
              :rules="[rules.notEmptyField]"
              v-model.trim="justificacionSobreesfuerzoAct"
              counter="350"
              :maxlength="350"
          >
            <template v-slot:label
            >

              <div>
                {{ $t('hJustification') }}  <span class="red-text">*</span>
              </div>
            </template>
          </v-textarea>
        </v-col>
      </v-row>
      <v-row class="pt-0">
        <!-- Checkbox para seleccionar actividad-->
        <v-col cols="12" sm="3" v-if="flagConActividad">
          <v-checkbox v-model="withActivity" :label="$t('lWithActivity')" @change="toggleFilterCheckbox"
                      :disabled="((flagFinalMonth && !filterFinalMonth) || (flagFinalDate && !filterFinalDate))"
                      class="pt-0 mt-0 ml-0">
          </v-checkbox>
        </v-col>
        <!-- Filtra por actividad -->
        <v-col cols="12" sm="3" v-if="flagSelectorActividad">
          <v-text-field
              outlined
              class="text-field-class"
              :label="$t('lActivity')"
              v-model="activitiesIdsSelected"
              clearable
              :append-icon="activitySelectorIconAux !== '' ? activitySelectorIconAux : activitySelectorIcon"
              @input="activitySelectorIconAux = ''"
              @change="activitySelectorIconAux = ''"
              @click="openActivitySelector()"
              @click:clear="activitySelectorIcon = 'mdi-magnify'"
              :disabled="!withActivity">
          </v-text-field>
        </v-col>
        <v-checkbox v-if="flagFilterActive" v-model="filterActive" hide-details :label="$t('lSeeActive')"
                    @change="toggleFilterCheckbox" class="mt-n1 mb-8 ml-2 mr-8">
        </v-checkbox>
        <v-checkbox v-if="flagWorkTeam" v-model="filterEquipoTrabajo" hide-details :label="$t('tWorkTeam')"
                    class="mt-n1 mb-8 mt-2 ml-2 mr-8">
        </v-checkbox>
        <v-checkbox v-if="flagOffer" v-model="filterOferta" hide-details :label="$t('lOffer')"
                    class="mt-n1 mb-8 mt-2 ml-2 mr-8">
        </v-checkbox>
        <v-checkbox v-if="flagPedido" v-model="filterPedido" hide-details :label="$t('lOrder')"
                    class="mt-n1 mb-8 mt-2 ml-2 mr-8">
        </v-checkbox>
        <v-checkbox v-if="flagFilterOnlyActive" v-model="filterOnlyActive" hide-details :label="$t('lSeeActives2')"
                    @change="toggleFilterCheckbox" class="mt-n1 mb-8 ml-2 mr-8">
        </v-checkbox>
        <v-checkbox v-if="flagDesglose" v-model="desglose" hide-details :label="$t('tDailyBreakdown')"
                    class="ml-3 mb-4 mt-n3">
        </v-checkbox>

        <v-checkbox v-if="flagEmpleadosVacacionesPasadas" v-model="filterEmpleadosVacacionesPasadas" @change="toggleFilterCheckbox" hide-details
                      :label="$t('lEmployeesPastDaysVacation')" class="mt-n5 ml-0 pb-6">
        </v-checkbox>
      </v-row>
      <v-row class="justificacion-botonera pr-3">
        <v-btn class="ml-3 mb-2" right color="primary" @click="saveSobreesfuerzoHijo"
               v-if="flagJustificacionSobreesfuerzo"
               :disabled="!(justificacionSobreesfuerzoAct && numeroDiasSobreesfuerzoAct && numeroDiasSobreesfuerzoAct>0 && numeroDiasSobreesfuerzoAct<=999 &&(selectedEmpleados.length !==0) && (selectedProyecto.length !==0))">
          {{$t('bSave') }}
        </v-btn>

        <v-btn v-if="consultFunction" 
              :disabled="(!filterFinalMonth || flagSelectorEmployee && !pageTitle == $t('tProductivityReport') && selectedIdsEmployees.length === 0)" 
              class="mb-4 ml-3" right
              color="primary" 
              @click="consult">{{ $t('bSearch') }}
        </v-btn>
        
        <v-btn v-if="searchFunction" :disabled="(flagFinalMonth && !filterFinalMonth
                                                || flagFinalDate && !filterFinalDate
                                                || flagInitialMonth && !filterStartMonth
                                                || flagInitialDate && !filterInitialDate
                                                || flagMonthlyBreakdown && selectedIdsEmployees.length === 0
                                                || (flagSelectorEmployee && !flagNotRequiredEmployee && selectedIdsEmployees.length === 0) && !pageTitle == $t('tConsultaAdmin'))"
               class="mb-4 ml-3" right
               color="primary"
               @click="find">{{ $t('bSearch') }}
        </v-btn>
        <v-btn v-if="searchFunctionWorkteam" :disabled="(selectedIdsEmployees.length === 0)"
               class="mb-4 ml-3" right
               color="primary"
               @click="findWorkteam">{{ $t('bSearch') }}
        </v-btn>
        <v-btn v-if="calculateFunction" :disabled="(flagFinalMonth && !filterFinalMonth
                                                || flagFinalDate && !filterFinalDate)"
               class="mb-4 ml-3" right
               color="primary"
               @click="calculate">{{ $t('bCalculate') }}
        </v-btn>
        <v-btn v-if="exportFunction" :disabled="(flagFinalMonth && !filterFinalMonth
                                                || flagFinalDate && !filterFinalDate
                                                || flagInitialMonth && !filterStartMonth
                                                || flagInitialDate && !filterInitialDate
                                                || flagMonthlyBreakdown && selectedIdsEmployees.length === 0
                                                || flagSelectorEmployeeWorkteam && selectedIdsEmployees.length === 0
                                                || flagSelectorEmployee && selectedIdsEmployees.length === 0 && !pageTitle == $t('tProductivityReport'))
                                                || !flagExport"
               data-test="header-export-button"
               class="mb-4 ml-3" right
               append-icon="el-icon-document"
               color="primary"
               @click="exportExcel">{{ $t('bExport') }}
        </v-btn> 

        <v-btn v-if="exportFunctionHolidays" :disabled="(flagFinalMonth && !filterFinalMonth
                                                || flagFinalDate && !filterFinalDate
                                                || flagInitialMonth && !filterStartMonth
                                                || flagInitialDate && !filterInitialDate
                                                || flagMonthlyBreakdown && selectedIdsEmployees.length === 0
                                                || flagSelectorEmployee && selectedIdsEmployees.length === 0)||!(flagExport)"
                                               
               class="mb-4 ml-3" right
               append-icon="el-icon-document"
               color="primary"
               @click="exportExcelHolidays">{{ $t('bExportHolidays') }}
        </v-btn>
        <v-btn v-if="addFunction" color="primary" @click="addItem" class="ml-3 mb-4">{{ $t('bAdd') }}</v-btn>
        <v-btn v-if="addTarjEmpFunction" color="primary" @click="addTarjEmp" class="ml-3 mb-4 long-button">
          {{ $t('bAddTemporaryCard') }}
        </v-btn>
        <v-btn v-if="addTarjInvFunction" color="primary" @click="addTarjInv" class="ml-3 mb-4 long-button">
          {{ $t('bAddGuestCard') }}
        </v-btn>
        <v-btn v-if="addRequestFunction" color="primary" @click="request" class="mb-4">{{ $t('bRequest') }}</v-btn>

        <slot name="extra-actions"></slot>
      </v-row>
    </v-card>
    <UnidadesEjecucionSelector v-if="flagUE || flagUEGMI" :dialogUnidadesEjecucionSelector.sync="dialogEUSelector"
                               :unidadesSelected.sync="unidadesEjecucionSelected"
                               :unidades-ejecucion-list.sync="unidadesEjecucionList"
                               :singleSelection="true" @cancel="dialogEUSelector=false" @save="saveEUSelector">
    </UnidadesEjecucionSelector>

    <empleado-selector v-if="flagRC" :flag-selector-r-c="true" :dialogEmpleadoSelector.sync="dialogRCsSelector"
                       :empleadoSelected.sync="rcsSelected"
                       :page-title="this.$t('tSelectRC')" :singleSelection="false" @save="saveRCsSelector"
                       @cancel="dialogRCsSelector = false;">
    </empleado-selector>


    <empleado-selector v-if="flagRT" :flag-selector-r-t="true" :dialogEmpleadoSelector.sync="dialogRTsSelector"
                       :empleadoSelected.sync="rtsSelected"
                       :page-title="this.$t('tSelectRT')" :singleSelection="false" @save="saveRTsSelector"
                       @cancel="dialogRTsSelector = false;">
    </empleado-selector>

    <empleado-selector v-if="flagSelectorEmployee" ref="employeesSelector"
                       :dialogEmpleadoSelector.sync="dialogEmpleadoSelector" :empleadoSelected.sync="selectedEmpleados"
                       :singleSelection="(flagSingleSelection)" @cancel="dialogEmpleadoSelector = false; selectorId += 1"
                       @save="saveEmpleadoSelector"
                       :key="selectorId"
                       class="elevation-2">
    </empleado-selector>
    <empleado-selector v-if="flagSelectorEmployeeWorkteam" ref="employeesSelector"
                       :dialogEmpleadoSelector.sync="dialogEmpleadoSelector" :empleadoSelected.sync="selectedEmpleados"
                       :singleSelection="true" @cancel="dialogEmpleadoSelector = false; selectorId += 1"
                       @save="saveEmpleadoSelector"
                       :key="selectorId"
                       class="elevation-2">
    </empleado-selector>
    <empleado-selector v-if="flagSelectorPLWorkteam" :flag-selector-r-t="true" :dialogEmpleadoSelector.sync="dialogRTsSelector"
                       :empleadoSelected.sync="rtsSelected"
                       :page-title="this.$t('tSelectRT')" :singleSelection="true" @save="saveRTsSelector"
                       @cancel="dialogRTsSelector = false;">
    </empleado-selector>
    <empleado-selector v-if="flagManagers || flagEmployeesManagers" :flag-managers="true"
                       :dialogEmpleadoSelector.sync="dialogManagerSelector" :empleadoSelected.sync="managerSelected"
                       :page-title="this.$t('tSelectManagers')"
                       :singleSelection="false" :disabled="!selectedIdsEmployees"
                       @cancel="dialogManagerSelector = false;" @save="saveManagerSelector">
    </empleado-selector>

    <ClientesSelectorWithFrontPagination v-if="flagCliente"
                                         :dialogListaClientes.sync="dialogListaClientes"
                                         :clientSelected.sync="clientesSelectedModal"
                                         :clientesList.sync="clientesAll"
                                         :singleSelect="false"
                                         :only-clients-of-active-projects="filterActive"
                                         @cancel="dialogListaClientes = false"
                                         @save="saveClienteSelector"
                                         class="elevation-2"
    />
    <proyecto-selector v-if="flagSelectorProject"
                       :empleado-seleccionado-solicitud-sobreesfuerzo="this.selectedEmpleados"
                       :solicitud-sobreesfuerzo="flagJustificacionSobreesfuerzo"
                       :dialog-proyecto-selector.sync="dialogProyectoSelector"
                       :proyecto-selected.sync="selectedProyecto"
                       :singleSelection="flagSingleSelection"
                       @cancel="dialogProyectoSelector = false"
                       @save="saveProyectoSelector"
    />
    <!-- Dialog selector de actividad-->
    <v-dialog v-model="activitiesFilterDialog" persistent max-width="75%">
      <v-card tile>
        <v-card-title>
          <h2>{{ $t("tSelectActivity") }}</h2>
        </v-card-title>
        <v-card-text>
          <v-container>
            <v-row justify="space-between">
              <v-col cols="12" md="6">
                <v-text-field
                    v-model="activitiesSearch"
                    outlined
                    class="text-field-class mr-6"
                    clearable
                    :append-icon="activityIconAux !== '' ? activityIconAux : activityIcon"
                    @input="activityIconAux = ''"
                    @change="activityIconAux = ''"
                    @click:clear="activityIcon = 'mdi-magnify'"
                    :label="$t('lFilterEUCode')"
                    single-line
                    hide-details
                ></v-text-field>
              </v-col>
            </v-row>
            <v-row justify="space-between">
              <v-col cols="12" md="12">
                <v-data-table
                    v-model="activitiesSelected"
                    fixed-header
                    disable-pagination
                    :headers="activitiesHeaders"
                    height="35vh"
                    :hide-default-footer="true"
                    :items="activities"
                    item-key="idTipoActividad"
                    :search="activitiesSearch"
                    :loading="this.activities.length === 0"
                    :loading-text="$t('lLoading')"
                    show-select
                    :single-select="false"
                    sort-by="idTipoActividad"
                ></v-data-table>
              </v-col>
            </v-row>
          </v-container>
        </v-card-text>

        <v-card-actions>
          <v-row>
            <v-col cols="auto">
              <v-btn color="primary" @click="saveActivitySelector(activitiesSelected)">{{
                  $t("bAddActivity")
                }}
              </v-btn>
            </v-col>
            <v-col cols="auto">
              <v-btn :class="{btn_selector_light: !isDark, btn_selector_dark: isDark}"
                     @click="activitiesFilterDialog = false">{{
                  $t("bCancel")
                }}
              </v-btn>
            </v-col>
          </v-row>
        </v-card-actions>
      </v-card>
    </v-dialog>

  </div>

</template>
<script>
import validations from '@/mixins/validations'
import {lineasNegocioService} from '@/services/mantenimiento/lineasNegocio.service'
import {unidadesEjecucionService} from "@/services/mantenimiento/unidadEjecucion.service"
import UnidadesEjecucionSelector from "@/components/Selectores/UnidadesEjecucionSelector"
import {tipoActividadService} from "@/services/mantenimiento/tipoActividades.service";
import empleadoSelector from "@/components/Selectores/EmpleadoSelector"
import ClientesSelectorWithFrontPagination from "@/components/Selectores/ClientesSelectorWithFrontPagination"
import {clientesService} from "@/services/mantenimiento/clientes.service"
import proyectoSelector from "@/components/Selectores/ProyectoSelector"
import dialogAvisos from "@/components/Avisos/Dialog";


export default {
  name: "ComponenteCabecera.vue",
  components: {
    UnidadesEjecucionSelector,
    empleadoSelector,
    ClientesSelectorWithFrontPagination,
    proyectoSelector,
    dialogAvisos
  },
  props: {
    flagAlign: {type: Boolean},
    pageTitle: {type: String, required: true},
    search: {type: String},
    filterSearchFunction: {type: Function},
    filterActiveFunction: {type: Function},
    addTarjInvFunction: {type: Function},
    addTarjEmpFunction: {type: Function},
    addRequestFunction: {type: Function},
    addFunction: {type: Function},
    searchFunction: {type: Function},
    searchFunctionWorkteam:{type: Function},
    calculateFunction: {type: Function},
    exportFunction: {type: Function},
    exportFunctionHolidays: {type: Function},
    consultFunction: {type: Function},
    flagSearch: {type: Boolean},
    flagSearchWithPagination: {type: Boolean},
    flagSearchWithPaginationName: {type: Boolean},
    flagSearchWithPaginationCiaCode: {type: Boolean},
    flagFilterActive: {type: Boolean},
    flagFilterOnlyActive: {type: Boolean},
    flagSelector: {type: Boolean},
    flagWorkTeam: {type: Boolean},
    flagOffer: {type: Boolean},
    flagPedido: {type: Boolean},
    flagUE: {type: Boolean},
    flagUE_IP: {type: Boolean},
    flagLN_IP: {type: Boolean},
    flagUEGMI: {type: Boolean},
    flagSelectorProject: {type: Boolean},
    flagSelectorEmployee: {type: Boolean, default: false},
    flagNumDiasSobreesfuerzo: {type: Boolean},
    flagJustificacionSobreesfuerzo: {type: Boolean},
    flagRC: {type: Boolean},
    flagRT: {type: Boolean},
    flagName: {type: Boolean},
    flagStatus: {type: Boolean},
    flagIAsPasadas: {type: Boolean},
    flagCode: {type: Boolean},
    flagOriginProject: {type: Boolean},
    flagCliente: {type: Boolean},
    flagInitalDateBetween: {type: Boolean},
    flagFinalDateBetween: {type: Boolean},
    flagInitialMonth: {type: Boolean},
    flagFinalMonth: {type: Boolean},
    flagFinalMonthBR: {type: Boolean},
    flagInitialDate: {type: Boolean},
    flagInitialDateWorkteam: {type: Boolean},
    flagSelectorEmployeeWorkteam:{type: Boolean},
    flagSelectorPLWorkteam:{type: Boolean},
    flagWeekDate: {type: Boolean},
    flagInitialLongTermDate: {type: Boolean},
    flagFinalDate: {type: Boolean},
    flagFinalDateWorkteam: {type: Boolean},
    flagFinalLongTermDate: {type: Boolean},
    flagWarantyDateBetween: {type: Boolean},
    flagEstadosVacaciones: {type: Boolean},
    flagManagers: {type: Boolean},
    flagEmployeesManagers: {type: Boolean},
    flagSelectorActividad: {type: Boolean},
    flagConActividad: {type: Boolean},
    flagValidacionDiasSobreesfuerzo: {type: Boolean},
    flagWithCiaCode: {type: Boolean},
    flagEmpleadosVacacionesPasadas: {type: Boolean},
    estados: {type: Array},
    list: {type: Array},
    itemsEstadoVacaciones: {type: Array},
    flagNameEmployee: {type: Boolean},
    user: {type: Object},
    flagSingleSelection: {type: Boolean},
    flagDesglose: {type: Boolean},
    flagMonthlyBreakdown: {type: Boolean},
    flagExpandDateRange: {type: Boolean},
    flagKickOffDate: {type: Boolean},
    //Estados imputaciones
    flagEstadosImputaciones: {type: Boolean},
    estadosImputaciones: {type: Array},
    //Gestión proyectos
    flagGestionProyectos: {type: Boolean},
    flagExport: {type: Boolean},
    //ValidaciónVacacionesRRHH
    flagValidacionVacacionesRRHH:{type: Boolean},
    flagNotRequiredEmployee:{type: Boolean}
  },
  data() {
    return {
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

      //fecha de hoy para limitar date-pikcers
      nowDate: new Date().toISOString().slice(0, 10),
      //lastDayOfTheYear: (new Date().getFullYear()+1) + "-12-31",
      filterActive: true,
      filterOnlyActive: true,
      filterEquipoTrabajo: false,
      filterOferta: false,
      filterPedido: false,
      desglose: false,
      searchFinal: this.search,
      //Empleados
      selectorId: 0,
      empDisabled: false,
      employeesNames: [],
      selectedIdsEmployees: [],
      selectedEmpleados: [],
      dialogEmpleadoSelector: false,
      //Unidades de ejecución
      unidadesEjecucionSelectedIds: [],
      ue: 0,
      dialogEUSelector: false,
      unidadesEjecucionSelected: [],
      unidadEjecucionSelected:[],
      unidadesEjecucionList: [],
      listaUE: [],
      idUE: 0,
      //Lineas de Negocio
      lineasNegocio: [],
      idLineaNegocio: 0,
      //Responsable comercial
      rcFilterActive: false,
      rcsSelectedIds: [],
      dialogRCsSelector: false,
      rcsSelected: [],
      rcsSelectedNames: [],
      rcsList: [],
      //Filtra por nombre y código y proyecto padre
      searchVariableByName: '',
      searchVariableByCode: '',
      proyectosPadreSelectedFilter: '',
      // Sobreesfuerzo
      numeroDiasSobreesfuerzoAct: null,
      justificacionSobreesfuerzoAct: null,
      headers: [
        {
          text: this.$t('lCode'),
          value: 'proyecto.idProyecto',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '5%'
        },
        {
          text: this.$t('lName'),
          value: 'proyecto.nombre',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '15%'
        },
        {
          text: this.$t('lCodeFather'),
          value: 'proyecto.proyectoPadre.idProyecto',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lStartDateShort'),
          value: 'proyecto.fechaInicio',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lEndDate'),
          value: 'proyecto.fechaFin',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lWarrantyDate'),
          value: 'proyecto.fechaGarantia',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lState'),
          value: 'proyecto.estadoProyecto.nombre',
          align: 'left',
          sortable: false,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lClient'),
          value: 'proyecto.cliente.nombre',
          align: 'left',
          sortable: true,
          filterable: true,
          width: '10%'
        },
        {
          text: this.$t('lTeam'),
          value: 'tieneEquipoTrabajo',
          align: 'left',
          sortable: false,
          filterable: false,
          width: '5%'
        },
        {text: this.$t('lOffer'), value: 'tieneOferta', align: 'left', sortable: false, filterable: false, width: '5%'},
        {text: this.$t('lOrder'), value: 'tienePedido', align: 'left', sortable: false, filterable: false, width: '5%'},
        {value: 'actions', align: 'right', sortable: false, filterable: false, width: '5%'}
      ],
      activitiesHeaders: [
        {
          text: this.$t("lCode"),
          value: "idTipoActividad",
          align: "start",
          sortable: true,
          filterable: true,
          width: "20%",
        },
        {
          text: this.$t("lName"),
          value: "nombre",
          align: "start",
          sortable: true,
          filterable: true,
          width: "80%",
        },
      ],
      //Filtra por proyectos
      dialogProyectoSelector: false,
      selectedProyectoId: [],
      selectedProyecto: null,
      //Filtra por estado
      estadosSelected: [],
      //Filtra por responsable técnico
      rtFilterActive: false,
      rtsSelectedIds: [],
      dialogRTsSelector: false,
      rtsSelected: [],
      rtsSelectedNames: [],
      rtsList: [],
      rtDisabled: false,
      //Filtra por cliente
      clientesSelectedFilter: [],
      clientesSelectedFilter2: [],
      dialogListaClientes: false,
      clientesSelectedModal: [],
      clientesAll: [],
      //Filtra por fecha Inicio Desde
      calendarStartDateStartActive: false,
      calendarStartDateEndActive: false,
      filterStartDateDesde: '',
      filterStartDateHasta: '',
      calendarEndDateStartActive: false,
      calendarEndDateEndActive: false,
      filterEndDateDesde: '',
      filterEndDateHasta: '',
      calendarWarrantyDateStartActive: false,
      calendarWarrantyDateEndActive: false,
      filterWarrantyDateDesde: '',
      filterWarrantyDateHasta: '',
      filterKickOffDate: '',

      //Filta por mes:
      filterStartMonth: '',
      filterFinalMonth: '',
      filterInitialDate: '',
      filterFinalDate: '',

      validationDate: '',
      calendarValidationDate: false,
      endValidationWeek: '',
      startValidationWeek: '',

      calendarInitialMonth: false,
      calendarFinalMonth: false,
      calendarStartDate: false,
      calendarFinalDate: false,
      calendarKickOffDate: false,
      //lista de nombres
      selectedRTname: [],
      selectedProName: [],
      //Filtrar por managers:
      dialogManagerSelector: false,
      managerSelected: [],
      managerSelectedIds: [],
      managersNames: [],
      managerList: [],
      manDisabled: false,
      //Estado de vacaciones:
      selectEstadoVacaciones: '',
      // Checkbox empleados vacaciones pasadas
      filterEmpleadosVacacionesPasadas: true,
      //Filtra por actividad
      activitiesFilterDialog: false,
      activities: [],
      activitiesSearch: "",
      activitiesSelected: [],
      activitiesIdsSelected: [],
      withActivity: false,
      //Estados de imputaciones
      estadoSelected: '',
      //Icons
      ueIconAux: '',
      employeeIconAux: '',
      nameIconAux: '',
      codeIconAux: '',
      rcIconAux: '',
      rtIconAux: '',
      searchIconAux: '',
      activityIconAux: '',
      activitySelectorIconAux: '',
      clientIconAux: '',
      projectIconAux: '',
      managerIconAux: '',
      managerSelectorIconAux: '',
      originProjectIconAux: '',
      rules: {
        val: validations,
        length100ValidationMax: (value) => {
          return ((value && value.trim().length <= 100) || this.$t('lMaxLength100'))
        },
        length20ValidationMax: (value) => {
          return ((value && value.trim().length <= 20) || this.$t('lMaxLength20'))
        },
        notEmptyField: (value) => {
          return (isNaN(value) || this.$t('hRequired'));
        },
        numberRule: (value) => {
          return ((!isNaN(parseFloat(value)) && parseFloat(value) >= 1 && parseFloat(value) <= 999) || this.$t('lOnlyNumbersBetween1And999'))
        },
        noSpecialCharacters: (value) => {
          value == null ? this.validName = false : this.validName = (/^[^\s\/\\?%*:|_"<>.,;=\xe5\xff\x00-\x1f\x7f][^\/\\?%*:|_"<>\x00-\x1f\x7f]*[^\s\/\\?%*:|"_<>.,;=\x00-\x1f\x7f]+$/gi).test(value);
          return (
              this.validName || this.$t("lNoSpecialCharacters")
          )
        },
      },
      advSearchSelected: false,
      vistaSelector: '',
    }
  },
  watch: {
    //En el caso en el que cambie la ruta, se resetean los parámetros
    '$route.params.originView': {
      handler: function (search) {
        if (this.vistaSelector !== search) {
          this.vistaSelector = search
          //Empleado
          this.selectedEmpleados = []
          this.employeesNames = []
          //Proyecto
          this.selectedProyecto = []
          //Cliente
          this.clientesSelectedFilter2 = []
          //Estados
          this.estadosSelected = []
          //Codigo
          this.searchVariableByCode = ''
          //Nombre proyecto
          this.searchVariableByName = ''
          // Proyecto Padre
          this.proyectosPadreSelectedFilter = ''
          // Fecha comienzo desde
          this.filterStartDateDesde = ''
          // Fecha Comienzo Hasta
          this.filterStartDateHasta = ''
          //Fecha Fin Desde
          this.filterEndDateDesde = ''
          //Fecha garantia desde
          this.filterWarrantyDateDesde = ''
          //Fecha Arranque Proyecto
          this.filterKickOffDate = ''
          //Unidades de Ejecuccion 
          this.unidadesEjecucionSelectedIds = []
          //Responsable tecnico 
          this.rtsSelectedNames = []
          //Responsable Comercial
          this.rcsSelectedNames = []
        }
      },
      deep: true,
      immediate: true
    }
  },
  methods: {
    clearDates() {
      this.filterInitialDate = '';
      this.filterFinalDate = '';
    },
    buscarInformacion(item) {
      clearTimeout(this.timer)
      this.timer = setTimeout(() => {
        this.mandarDatos(item)
      }, 500)
    },
    mandarDatos(item) {
      this.$emit('datosParaBuscar', item)
    },
    gestionAvisos(icon, title, message, persistent, buttons) {
      this.icon = icon
      this.titleAviso = title
      this.stringAviso = message
      this.isPersistent = persistent
      this.buttonYesOrNo = buttons
      this.flagTextArea = false
      if (!this.buttonYesOrNo) {
        this.$refs.modalDialog.popUp()
      }
    },
    clearEmployee() {
      this.$emit('clearEmployee', null)
    },
    saveSobreesfuerzoHijo() {
      this.$emit('save-solicitud-sobreesfuerzo', this.numeroDiasSobreesfuerzoAct, this.justificacionSobreesfuerzoAct, this.selectedEmpleados, this.selectedProyecto);
      this.justificacionSobreesfuerzoAct = null
      this.numeroDiasSobreesfuerzoAct = null
      this.employeesNames = []
      this.selectedIdsEmployees = []
      this.selectedEmpleados = []
      this.selectedProyecto = []
      this.selectedProyectoId = []
    },
    //Metodo que recibe el emit del hijo(cabecera) para actualizar el nombre de plantilla
    updateParent() {
      this.$emit("updateParent")
    },
    toggleFilterCheckbox() {
      this.filterActiveFunction()
    },
    addTarjEmp() {
      this.addTarjEmpFunction()
    },
    addTarjInv() {
      this.addTarjInvFunction()
    },
    addItem() {
      this.addFunction()
    },
    request() {
      this.addRequestFunction()
    },
    /**
     * Busca los proyectos con esos managers
     */
    find() {
      this.searchFunction()
    },
    /**
     * Busca los proyectos con esos managers
     */
     findWorkteam() {
      this.searchFunctionWorkteam()
    },
    /**
     * Calcula rentabilidad
     */
    calculate() {
      this.calculateFunction(this.filterStartMonth, this.filterFinalMonth, this.selectedProyectoId)
    },
    /**
     * Exporta a excel
     */
    exportExcel() {
      this.exportFunction()
    },
    /**
     * Exporta a excel
     */
     exportExcelHolidays() {
      this.exportFunctionHolidays()
    },
    /**
     *
     */
    consult() {
      this.consultFunction(this.filterStartMonth, this.filterFinalMonth, this.selectedIdsEmployees, this.selectedProyectoId, this.unidadesEjecucionSelectedIds, this.activitiesIdsSelected)
    },
    /**
     * Abrir el diálogo de manager
     */
    openDialogManager() {
      this.$emit('dialogSelector')
    },
    /**
     * Guarda los proyectos seleccionados
     * @param proyectos
     */
    saveProyectoSelector(proyectos) {
      this.selectedProyectoId = [];
      // Aplana y asigna el proyecto
      this.selectedProyecto = JSON.parse(JSON.stringify(proyectos));
      this.selectedProName = proyectos.map(function (pro) {
        return `${pro.idProyecto} - ${pro.nombre}`
      })

      for (let pr of proyectos) {
        this.selectedProyectoId.push(pr.idProyecto);
      }
      this.dialogProyectoSelector = false;
    },
    /***********************************************************************************
     * Modificación: Guarda las unidades de ejecución seleccionadas en el desplegable  *
     * @param unidades                                                                 *
     ***********************************************************************************/
    saveEUSelector(unidades) {
      this.unidadesEjecucionSelectedIds = []
      this.unidadEjecucionSelected=[]
     
      let eu = unidades
      this.unidadesEjecucionSelectedIds.push(eu.idUnidadEjecucion)
      this.unidadesEjecucionSelected.push(eu.idUnidadEjecucion)
      this.unidadEjecucionSelected.push(`${eu.idUnidadEjecucion}  ${eu.nombre}`)

      this.dialogEUSelector = false
    },

    /********************************************************************
     * Modificación: Abre el dialogo selector de unidades de ejecucion  *
     ********************************************************************/
    openDialogUE() {
      if (this.flagFilterActive) {
         this.getUnidadesEjecucion(this.filterActive)
      } else {
        this.getUnidadesEjecucion(false)
      }
      this.dialogEUSelector = true
    },

    /****************************************************************
     * Modificación: Abre el dialogo selector de lineas de negocio. *
     ****************************************************************/
     openDialogLN() {
      if(this.unidadesEjecucionSelectedIds.length == 1) //Solo se podrá seleccionar una UE.
      {
        for(let i=0; i<this.unidadesEjecucionSelectedIds.length; i++)
        {
          this.ue = this.unidadesEjecucionSelectedIds[i]
          this.getLineasNegocio(this.ue);
        }
      }
      else if (this.unidadesEjecucionSelectedIds.length > 1)
      {
          this.gestionAvisos("warning", this.$t('lErrorUE'),
          null, false, false)
      }
    },
    /**
     * Obtiene las unidades de ejecución
     */
    getUnidadesEjecucion() {
      unidadesEjecucionService.getAllUnits()
          .then((response) => {
            this.unidadesEjecucionList = response.data

            for(let i=0; i<this.unidadesEjecucionList.length; i++) //Se recorre la lista de UE para obtener los nombres.
            {
              this.listaUE[i] = this.unidadesEjecucionList[i].nombre
            }
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },

    /************************************************
     * Modificación: Obtiene las líneas de negocio. *
     ************************************************/
     getLineasNegocio(unidadEjecucion) {
        lineasNegocioService.getAllLineasNegocio(unidadEjecucion).then(response => {
        this.lineasNegocio = response.data
      })
    },
    /**
     * Guarda los repsonsables comerciales seleccionados
     */
    saveRCsSelector(empleados) {
      this.rcsSelectedIds = []
      this.rcsSelected = empleados
      this.rcsSelectedNames = []
      for (let emp of empleados) {
        this.rcsSelectedIds.push(emp.idCiaEmpleado)
        this.rcsSelectedNames.push(emp.nombre + " " + emp.primerApellido)
      }
      this.dialogRCsSelector = false
    },
    openDialogRC() {
      //this.getResponsablesComerciales()
      this.dialogRCsSelector = true
    },

    /**
     * Obtiene los responsables comerciales

     getResponsablesComerciales() {
      this.rcsList = []
      empleadosService.getRcs()
          .then((response) => {
            this.rcsList = response.data
            this.rcFilterActive = this.rcsList.length > 1;
          })
          .catch((error) => {
            this.gestionAvisos( 'error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },*/

    /**
     * Guarda los responsables técnicos
     * @param empleados
     */
    saveRTsSelector(empleados) {
      this.rtsSelectedIds = []
      this.rtsSelectedNames = []
      this.rtsSelected = empleados
      this.selectedRTname = this.rtsSelected.map(function (rt) {
        return rt.nombre + ' ' + rt.primerApellido + ' ' + rt.segundoApellido
      })

      for (let emp of empleados) {
        this.rtsSelectedIds.push(emp.idCiaEmpleado)
        this.rtsSelectedNames.push(emp.nombre + " " + emp.primerApellido)
      }
      this.dialogRTsSelector = false

      if ((this.flagInitialDate || this.flagInitialDateWorkteam) && (this.flagFinalDate || this.flagFinalDateWorkteam) && (this.flagSelectorEmployee || this.flagSelectorEmployeeWorkteam) && this.flagManagers && this.flagRT && this.flagEstadosImputaciones) {
        if (this.rtsSelectedIds.length !== 0) {
          this.$refs.employeesSelector.retrieveEmployeesByIdRTList(this.rtsSelectedIds)
          this.manDisabled = true
        } else {
          this.$refs.employeesSelector.retrieveEmpleados()
          this.manDisabled = false
        }
      }

    },
    openDialogRT() {
      //this.getResponsablesTecnicos()
      this.dialogRTsSelector = true
    },

    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados) {
      this.selectorId += 1;
      this.selectedIdsEmployees = [];
      this.employeesNames = [];
      this.selectedEmpleados = empleados;
      for (let emp of empleados) {
        this.selectedIdsEmployees.push(emp.idCiaEmpleado);
        this.employeesNames.push(emp.nombre + " " + emp.primerApellido);
      }
      this.dialogEmpleadoSelector = false;

      // La linea de abajo servia para deshabilitar manager y estado cuando seleccionabas un empleado
      // this.manDisabled = empleados.length !== 0;

      /**Para los casos en los que haya que retornar al padre los empleados seleccionados */
      this.$emit('saveEmpleados', this.selectedEmpleados)
    },

    saveClienteSelector(clienteList) {
      this.dialogListaClientes = false
      this.clientesSelectedFilter = []
      this.clientesSelectedFilter2 = []

      for (let cliente of clienteList) {
        this.clientesSelectedFilter.push(cliente.idCliente)
        this.clientesSelectedFilter2.push(cliente.nombre)
      }

    },
    openDialogCliente() {
      if (this.flagFilterActive) {
        this.getClientes(this.filterActive)
      } else {
        this.getClientes(false)
      }
      this.dialogListaClientes = true
    },
    getClientes(filterActive) {
      let userLogged = JSON.parse(this.$store.getters.user).idCiaEmpleado
      this.clientesAll = []
      clientesService.getClientesLimitedFromProjectsByUser(filterActive,userLogged)
          .then((response) => {
            this.clientesAll = response.data
          })
          .catch((error) => {
            this.gestionAvisos('error', this.$t('lErrorAlert'),
                this.$t('e' + error.response.headers["errorKey"]), false, false)
          })
    },
    saveManagerSelector(managers) {
      this.managerSelectedIds = []
      this.managerSelected = managers
      this.managersNames = []


      for (let mng of managers) {
        this.managerSelectedIds.push(mng.idCiaEmpleado)
        this.managersNames.push(mng.nombre + " " + mng.primerApellido)
      }

      this.dialogManagerSelector = false

      /********************************************************************************************
       * Modificación: se ha comentado la línea 1873 debido a que provoca que el combo "Empleado" *
       * se bloquee tras seleccionar mánager.                                                     *
       ********************************************************************************************/

      //this.empDisabled = managers.length !== 0;
      if ((this.flagInitialDate || this.flagInitialDateWorkteam) && (this.flagFinalDate || this.flagFinalDateWorkteam) && (this.flagSelectorEmployee || this.flagSelectorEmployeeWork) && this.flagManagers && this.flagRT && this.flagEstadosImputaciones) {
        if (this.managerSelectedIds.length !== 0) {
          this.rtDisabled = true
        } else {
          this.$refs.employeesSelector.retrieveEmpleados()
          this.rtDisabled = false
        }
        this.empDisabled = false
      }
    },
    openDialogSelectorManager() {
      this.dialogManagerSelector = true
    },
    getActivities(fechaInicio, fechaFin) {
      tipoActividadService
          .getAllActiveActivityTypesOnDateRange(fechaInicio + '-01', fechaFin + '-31')
          .then((response) => {
            this.activities = response.data;
          })
          .catch((error) => {
            console.log(error);
          });
    },
    openActivitySelector() {
      this.getActivities(this.filterStartMonth, this.filterFinalMonth)
      this.activitiesFilterDialog = true
    },
    saveActivitySelector(act) {
      this.activitiesIdsSelected = [];
      this.activitiesSelected = act;
      for (let activity of act) {
        this.activitiesIdsSelected.push(activity.idTipoActividad);
      }
      this.activitiesFilterDialog = false;
    },

    //Metodo para los date pickers en los que se selecciona el dia
    setSeparatorToDatePickerDays(date) {
      if (date == null || date === '') return null
      return date.split('-').reverse().join('.')
    },
    //Método para los date pickers en los que se selecciona el mes
    setSeparatorToDatePickerMonths(value) {
      if (value == null || value === '') return null
      let date = new Date(value);
      return (date.getDate() < 10 ? "0" + date.getDate() : date.getDate()) +
          "." +
          (date.getMonth() + 1 < 10
              ? "0" + (date.getMonth() + 1)
              : date.getMonth() + 1) +
          "." +
          date.getFullYear();
    },
    maxInitialLongTermDate(val) {
      if (this.filterFinalDate !== "") {
        let finalDayOfWeek = new Date(
            new Date(this.filterFinalDate).setDate(new Date(this.filterFinalDate).getDate())
        ).getDay();
        if (finalDayOfWeek === 0) {
          finalDayOfWeek = 7;
        }
        let maxInitialLongTermDate = new Date(
            new Date(this.filterFinalDate).setDate(
                new Date(this.filterFinalDate).getDate() - finalDayOfWeek
            )
        )
            .toISOString()
            .substring(0, 10);
        return val <= maxInitialLongTermDate;
      } else {
        return true;
      }
    },

    minFinalLongTermDate(val) {
      let initialDayOfWeek = new Date(
          new Date(this.filterInitialDate).setDate(new Date(this.filterInitialDate).getDate())
      ).getDay();
      if (initialDayOfWeek === 0) {
        initialDayOfWeek = 6;
      }
      let minFinalLongTermDate = new Date(
          new Date(this.filterInitialDate).setDate(
              new Date(this.filterInitialDate).getDate() + 7 - initialDayOfWeek
          )
      )
          .toISOString()
          .substring(0, 10);
      return val >= minFinalLongTermDate;
    },

  //   minFinalLongTermDate(val) {
  //     if (!this.filterInitialDate) return true; // Si no hay fecha inicial, todas las fechas son válidas
      
  //     // Convertir la fecha inicial a un objeto Date válido
  //     const initialDate = new Date(this.filterInitialDate);
  //     if (isNaN(initialDate)) return true; // Si la fecha inicial no es válida, permitir todas las fechas

  //     // Obtener el día de la semana (0 = domingo, 6 = sábado)
  //     let initialDayOfWeek = initialDate.getDay();
  //     if (initialDayOfWeek === 0) {
  //       initialDayOfWeek = 6; // Ajustar el domingo para tratarlo como el sexto día
  //     }

  //     // Calcular la fecha mínima para el filtro final
  //     const minFinalLongTermDate = new Date(
  //       initialDate.setDate(initialDate.getDate() + 7 - initialDayOfWeek)
  //     )
  //       .toISOString()
  //       .substring(0, 10); // Convertir al formato ISO (YYYY-MM-DD)

  //     // Comparar la fecha seleccionada con la fecha mínima
  //     return val >= minFinalLongTermDate;
  // },

    multipleRows() {
      let cont = 0
      let filters = [this.flagInitialMonth, this.flagFinalMonth, this.flagInitialDate, this.flagInitialDateWorkteam, this.flagFinalDate, this.flagFinalDateWorkteam,
        this.flagSelectorProject, this.flagUE, this.flagUEGMI, this.flagSelectorEmployee, this.flagSelectorEmployeeWorkteam, this.flagRC, this.flagRT, this.flagName,
        this.flagStatus, this.flagIAsPasadas, this.flagCode, this.flagOriginProject, this.flagCliente, this.flagManagers,
        this.flagEstadosVacaciones, this.flagSelector, this.flagInitalDateBetween, this.calendarStartDateStartActive,
        this.flagFinalDateBetween, this.flagWarantyDateBetween, this.flagInitalDateBetween, this.flagFinalDateBetween,
        this.flagWarantyDateBetween, this.filterKickOffDate]
      filters.forEach(filter => {
        if (filter) {
          cont++
        }
      })
      return cont > 4
    },
    advSearch() {
      this.advSearchSelected = !this.advSearchSelected;
    },
    clearFilter() {
      this.clientIcon = 'mdi-briefcase-search-outline'
      this.clientesSelectedFilter = []
      this.clientesSelectedFilter2 = []
      this.rcIcon = 'mdi-briefcase-check-outline'
      this.rcsSelectedNames = []
      this.rcsSelected = []
      this.rcsSelectedIds = []
      this.searchVariableByCode = ''
      this.codeIcon = 'mdi-magnify'
      this.originProjectIcon = 'mdi-magnify'
      this.filterStartMonth = ''
      this.filterEndDateDesde = ''
      this.filterEndDateHasta = ''
      this.filterStartDateDesde = ''
      this.filterStartDateHasta = ''
      this.filterFinalDate = ''
      this.filterKickOffDate = ''
      this.unidadesEjecucionList = []
      this.unidadesEjecucionSelectedIds = []
      this.unidadesEjecucionSelected = []
      this.ueIcon = 'mdi-account-cog-outline'
      this.rtIcon = 'mdi-xml';
      this.rtsSelectedNames = []
      this.rtsSelectedIds = []
      this.rtsSelected = []
      this.nameIcon = 'mdi-magnify'
      this.searchVariableByName = ''
      this.estadosSelected = []
      this.proyectosPadreSelectedFilter = ''
    }
  },

  computed: {
    //searchComputed devuelve el valor de la prop que le pasa el componente padre sin tener que crear una variable 
    //para igualar el valor de la variable del padre
    searchComputed:{
      get(){
        return this.search
      },
      set(){
        return
      }
    },
    lastDayOfTheYear() {
      console.log("PAGE TITLE:", this.pageTitle);
      if (this.pageTitle.includes("Consulta Vacaciones")
      ) {
         return (new Date().getFullYear() + 1) + "-12-31";
      } else {
        const now = new Date();
        return `${now.getFullYear()}-12-31`;
      }
    },

    periodOfValidation() {
      //Fecha actual
      let now = new Date()
	    // Fecha de validacion inicial
      //Fecha en periodo de validación
	    let day = now.getDay()
	    let diff = now.getDate() - day + 1 -28; // cambiar fecha al lunes de la semana actual y restarle 21 dias para ampliar el plazo de validacion
	    let firsDayOfWeek = new Date(now.setDate(diff))
	    now = new Date()
	    day = now.getDay()
	    diff = now.getDate() - day + 5 -5; // cambiar fecha al Domingo de la semana anterior
	    let lastDayOfWeek = new Date(now.setDate(diff))
	    
      return {first: firsDayOfWeek.toISOString().substring(0, 10), last: lastDayOfWeek.toISOString().substring(0, 10)}
    },
    isDark() {
      return this.$vuetify.theme.dark;
    },
    ueIcon: {
      get: function () {
        if (this.unidadesEjecucionSelectedIds ? this.unidadesEjecucionSelectedIds.length !== 0 : false) {
          return ""
        } else {
          return "mdi-account-cog-outline"
        }
      },
      set: function (value) {
        this.ueIconAux = value
      }
    },
    searchIcon: {
      get: function () {
        if (this.searchFinal ? this.searchFinal.length !== 0 : false) {
          return ""
        } else {
          return "mdi-magnify"
        }
      },
      set: function (value) {
        this.searchIconAux = value
      }
    },
    nameIcon: {
      get: function () {
        if (this.searchVariableByName ? this.searchVariableByName.length !== 0 : false) {
          return ""
        } else {
          return "mdi-magnify"
        }
      },
      set: function (value) {
        this.nameIconAux = value
      }
    },
    codeIcon: {
      get: function () {
        if (this.searchVariableByCode ? this.searchVariableByCode.length !== 0 : false) {
          return ""
        } else {
          return "mdi-magnify"
        }
      },
      set: function (value) {
        this.codeIconAux = value
      }
    },
    originProjectIcon: {
      get: function () {
        if (this.proyectosPadreSelectedFilter ? this.proyectosPadreSelectedFilter.length !== 0 : false) {
          return ""
        } else {
          return "mdi-magnify"
        }
      },
      set: function (value) {
        this.originProjectIconAux = value
      }
    },
    managerIcon: {
      get: function () {
        if (this.managersNames ? this.managersNames.length !== 0 : false) {
          return ""
        } else {
          return "mdi-account-tie-outline"
        }

      },
      set: function (value) {
        this.managerIconAux = value
      }
    },
    managerSelectorIcon: {
      get: function () {

        if (this.list ? this.list.length !== 0 : false) {
          return ""
        } else {
          return "mdi-magnify"
        }
      },
      set: function (value) {
        this.managerSelectorIconAux = value
      }
    },
    activitySelectorIcon: {
      get: function () {
        if (this.activitiesIdsSelected ? this.activitiesIdsSelected.length !== 0 : false) {
          return ""
        } else {
          return "mdi-magnify"
        }
      },
      set: function (value) {
        this.activitySelectorIconAux = value
      }
    },
    activityIcon: {
      get: function () {
        if (this.activitiesSearch ? this.activitiesSearch.length !== 0 : false) {
          return ""
        } else {
          return "mdi-magnify"
        }
      },
      set: function (value) {
        this.activityIconAux = value
      }
    },
    projectIcon: {
      get: function () {
        if (this.selectedProyectoId ? this.selectedProyectoId.length !== 0 : false) {
          return ""
        } else {
          return "mdi-sitemap-outline"
        }
      },
      set: function (value) {
        this.projectIconAux = value
      }
    },
    employeeIcon: {
      get: function () {
        if (this.employeesNames ? this.employeesNames.length !== 0 : false) {
          return ""
        } else {
          return "mdi-account-multiple-plus-outline"
        }
      },
      set: function (value) {
        this.employeeIconAux = value
      }
    },
    rcIcon: {
      get: function () {
        if (this.rcsSelectedNames ? this.rcsSelectedNames.length !== 0 : false) {
          return ""
        } else {
          return "mdi-briefcase-check-outline"
        }
      },
      set: function (value) {
        this.rcIconAux = value
      }
    },
    rtIcon: {
      get: function () {
        if (this.rtsSelectedNames ? this.rtsSelectedNames.length !== 0 : false) {
          return ""
        } else {
          return "mdi-xml"
        }
      },
      set: function (value) {
        this.rtIconAux = value
      }
    },
    clientIcon: {
      get: function () {
        if (this.clientesSelectedFilter ? this.clientesSelectedFilter.length !== 0 : false) {
          return ""
        } else {
          return "mdi-briefcase-search-outline"
        }
      },
      set: function (value) {
        this.clientIconAux = value
      }
    },
  }
}
</script>
<style>
.red-text {
    color: red;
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
