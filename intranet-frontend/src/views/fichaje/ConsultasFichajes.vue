<template>
<div>
  <div class="mt-5 pl-5" v-if=this.pageTitle>
    <h1>{{this.pageTitle}}</h1>
  </div>
  <v-card class="ma-5 card-consultas" tile elevation="4">
    <v-row>
  <!-- Poner fecha de inicio -->
      <v-col
      cols="6"
      md="2">
    <v-dialog
        ref="dialogMesInicio"
        v-model="modalInit"
        :return-value.sync="fechaInicio"
        persistent
        width="290px"
    >
      <template v-slot:activator="{ on, attrs }">
        <v-text-field
            v-model="fechaInicio"
            :rules="[rules.val.required]"
            append-icon="mdi-calendar-month"
            :label="$t('lInitialMonth')"
            readonly
            v-bind="attrs"
            v-on="on"
        ></v-text-field>
      </template>
      <v-date-picker
          v-if="modalInit"
          v-model="fechaInicio"
          full-width
          type="month"
      >
        <v-spacer></v-spacer>
        <v-btn text color="primary" @click="modalTime = false">{{ $t('bCancel') }}</v-btn>
        <v-btn text color="primary" @click="$refs.dialogMesInicio.save(fechaInicio)">{{ $t('bSave') }}</v-btn>
      </v-date-picker>
    </v-dialog>
      </v-col>

      <!-- Fecha final -->
      <v-col
          cols="6"
          md="2">
        <v-dialog
            ref="dialogMesFin"
            v-model="modalFin"
            :return-value.sync="fechaFin"
            persistent
            width="290px"
        >
          <template v-slot:activator="{ on, attrs }">
            <v-text-field
                v-model="fechaFin"
                :rules="[rules.val.required]"
                append-icon="mdi-calendar-month-outline"
                :label="$t('lFinalMonth')"
                readonly
                v-bind="attrs"
                v-on="on"
            ></v-text-field>
          </template>
          <v-date-picker
              v-if="modalFin"
              v-model="fechaFin"
              full-width
              type="month"
          >
            <v-spacer></v-spacer>
            <v-btn text color="primary" @click="modalTime = false">{{ $t('bCancel') }}</v-btn>
            <v-btn text color="primary" @click="$refs.dialogMesFin.save(fechaFin)">{{ $t('bSave') }}</v-btn>
          </v-date-picker>
        </v-dialog>
      </v-col>

      <!-- Text-fild to search an employee -->
      <v-col
        cols="12"
        md="4"
        >
        <v-text-field
            :value="selectedIds.join(', ')"
            :label="$t('tSelectEmployee')"
            type="text"
            :rules="[rules.val.required]"
            readonly
            append-icon="mdi-briefcase-search"
            @click="dialogEmpleadoSelector = true"
        >
        </v-text-field>
        <empleado-selector
            :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
            :empleadoSelected.sync="selectedEmpleados"
            :singleSelection="false"
            @cancel="dialogEmpleadoSelector = false;"
            @save="saveEmpleadoSelector"
            class="elevation-2"
        />
      </v-col>
      <v-spacer></v-spacer>
      <!-- Botones de buscar y exportar-->
      <v-col
      cols="6"
      md="1">
        <v-btn
        @click="searchFichajes"
        color="primary"
        class="btns-fichajes"
        >{{$t('bSearch')}}</v-btn>
      </v-col>
      <v-col
          cols="6"
          md="1">
        <v-btn
            @click="exportFichajes"
            color="primary"
            class="btns-fichajes"
        >{{$t('bExport')}}</v-btn>
      </v-col>
    </v-row>
  </v-card>
</div>
</template>

<script>
import validations from '@/mixins/validations'
import empleadoSelector from "@/components/EmpleadoSelector";
export default {
  name: "ConsultasFichajes",
  components: {
    empleadoSelector
  },
  data(){
    return {
      // Initial and final Month
      fechaInicio: '',
      fechaFin: '',

      // Modals of time
      modalInit: false,
      modalFin: false,

      // Dialog of empleadoSelector
      dialogEmpleadoSelector: false,

      //Employees selected
      selectedEmpleados: null,

      // Ids of selected employees
      selectedIds: [],

      // Rules of validation
      rules:{
        val: validations
      }
    }
  },
  methods: {
    saveEmpleadoSelector(empleados){
      this.selectedIds = []
      this.selectedEmpleados = empleados
      for(let emp of empleados)
        this.selectedIds.push(emp.idCiaEmpleado)
      this.dialogEmpleadoSelector = false
    },
    searchFichajes(){

    },

    exportFichajes(){

    }

  },

  computed: {
    pageTitle () {
      return this.$route.meta.title
    },
  }
}
</script>

<style scoped>
.btns-fichajes{
  margin-top: 16px;
}

.card-consultas{
  padding-right: 20px;
  padding-left: 20px;
}
</style>