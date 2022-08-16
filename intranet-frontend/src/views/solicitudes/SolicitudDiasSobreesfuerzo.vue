<template>
  <!--<div>
      <div class="mt-5 pl-5" v-if=this.pageTitle>
        <h1>{{ this.pageTitle }}</h1>
      </div>

      <div class="ma-5">
        <v-card tile elevation="4">
          <v-form lazy-validation v-model="isValid">
            <v-card flat>
              <v-card-text>
                <v-container>
                  <v-row>
                    <v-col
                        cols="12"
                        md="5">
                      <v-text-field
                          :value="selectedIds.join(', ')"
                          :label="$t('lEmployee')"
                          type="text" clearable
                          readonly
                          append-icon="mdi-magnify"
                          @click="openDialogEmpleados()"
                          @click:clear="selectedEmpleados=[]; selectedIds=[];"
                      >
                      </v-text-field>
                      &lt;!&ndash; Dialog de seleccion de empleado&ndash;&gt;
                      <empleado-selector
                          :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                          :empleadoSelected.sync="selectedEmpleados"
                          :singleSelection="false"
                          @cancel="dialogEmpleadoSelector = false;"
                          @save="saveEmpleadoSelector"
                          class="elevation-2"
                      />
                    </v-col>
                    &lt;!&ndash; Campo de texto para buscar proyecto &ndash;&gt;

                    <v-col cols="12" md="5" >
                      <v-text-field
                          :value="selectedProjectsIds"
                          type="text"
                          clearable
                          append-icon="mdi-magnify"
                          :label="$t('lProject')"
                          :disabled="false"
                          @click="dialogProyectoSelector = true"
                          @click:clear="
                            selectedProjects = [];
                            selectedProjectsIds = [];
                          "
                      >
                      </v-text-field>
                      <proyecto-selector
                          :dialog-proyecto-selector.sync="dialogProyectoSelector"
                          :proyecto-selected.sync="selectedProjects"
                          :page-title="this.$t('tSelectProject')"
                          @cancel="dialogProyectoSelector = false"
                          @save="saveProyectoSelector"
                          class="elevation-2"
                      >
                      </proyecto-selector>
                    </v-col>
                    <v-col
                        cols="12"
                        sm="2"
                    >
                          <v-text-field
                              type="number"
                              :label="$t('lNumberOfDays')"
                              step="any"
                              min="0"
                              ref="input"
                              :rules="[numberRule]"
                              v-model.number="sobreesfuerzo.numeroDias"
                          ></v-text-field>
                    </v-col>

                  </v-row>
                  <v-row>
                    <v-col cols="12">
                      <v-textarea
                          v-model="sobreesfuerzo.justificacion"
                          color="teal"
                      >
                        <template v-slot:label
                        >
                          <div>
                            {{ $t('hJustification') }} <small>(  {{ $t('hRequired') }}  )</small>
                          </div>
                        </template>
                      </v-textarea>
                    </v-col>
                  </v-row>

                </v-container>
              </v-card-text>
            </v-card>
          </v-form>
          <v-card tile>
            <v-container>
              <v-row justify="end">
                <v-btn color="primary" @click="saveSobreesfuerzo" :disabled="!isValid">{{ $t('bSave') }}</v-btn>
              </v-row>
            </v-container>

          </v-card>
        </v-card>

      </div>
    </div>-->
<div>
  <v-card elevation="0" color="background3" class="rounded-xl cabeceraStyle">
    <v-row class=" px-10 ">
      <div class="my-5" v-if=this.pageTitle><h2>{{this.pageTitle}}</h2></div>
    </v-row>

      <v-form ref="formNuevaCuenta" v-model="isValid">
        <v-row class="ml-3" >
          <v-col cols="12" md="3">
            <v-text-field
                class="text-field-class"
                outlined
                :value="empleadosIdsYNombres.join(', ')"
                :label="$t('lEmployees')"
                :disabled="false"
                type="text"
                readonly
                append-icon="mdi-magnify"
                @click="dialogEmpleadoSelector = true">
            </v-text-field>
            <!-- Dialog de seleccion de empleado -->
            <empleado-selector
                :dialogEmpleadoSelector.sync="dialogEmpleadoSelector"
                :empleadoSelected.sync="selectedEmpleados"
                :singleSelection="true"
                @cancel="dialogEmpleadoSelector = false"
                @save="saveEmpleadoSelector"
                class="elevation-2"
            >
            </empleado-selector>
          </v-col>
          <v-col cols="12" md="3">
            <v-text-field
                class="text-field-class"
                outlined
                :value="selectedProjectsIds"
                type="text"
                clearable
                append-icon="mdi-magnify"
                :label="$t('lProject')"
                :disabled="false"
                @click="dialogProyectoSelector = true"
                @click:clear="
                          selectedProjects = [];
                          selectedProjectsIds = [];
                        "
            ></v-text-field>
            <proyecto-selector
                :dialog-proyecto-selector.sync="dialogProyectoSelector"
                :proyecto-selected.sync="selectedProjects"
                :page-title="this.$t('tSelectProject')"
                @cancel="dialogProyectoSelector = false"
                @save="saveProyectoSelector"
                class="elevation-2"
            >
            </proyecto-selector>
          </v-col>
          <v-col cols="12" md="2">
            <v-text-field
                class="text-field-class"
                outlined
                type="number"
                :label="$t('lNumberOfDays')"
                step="any"
                min="0"
                ref="input"
                :rules="[rules.numberRule]"
                v-model.number.trim="sobreesfuerzo.numeroDias"
            ></v-text-field>
          </v-col>
        </v-row>
        <v-row class="ml-3 mr-5">
          <v-col cols="12">
            <v-textarea
                class="text-field-class"
                outlined
                v-model.trim="sobreesfuerzo.justificacion"
                color="white"
            >
              <template v-slot:label
              >
                <div>
                  {{ $t('hJustification') }} <small>( {{ $t('hRequired') }} )</small>
                </div>
              </template>
            </v-textarea>
          </v-col>
        </v-row>

      </v-form>


    <v-card-actions>
      <v-btn class=" ml-3 mb-2" right color="primary" @click="saveSobreesfuerzo" :disabled="!isValid">{{
          $t('bSave')
        }}
      </v-btn>
    </v-card-actions>

  </v-card>
</div>
</template>

<script>
import validations from '@/mixins/validations'
import {gestionarAvisos, gestionarErrores} from '@/mixins/gestionAvisos.js'
import proyectoSelector from "@/components/ProyectoSelector"
import empleadoSelector from "@/components/EmpleadoSelector";
import {solicitudesService} from "@/services/solicitudes/solicitudes.service";


export default {
  components: {
    empleadoSelector,
    proyectoSelector,
  },
  data() {

    return {
      vistaSolicitudes: true,
      rules: {
        val: validations,
        length100ValidationMax: (value) => {
          return ((value && value.trim().length <= 100) || this.$t('lMaxLength100'))
        },
        length20ValidationMax: (value) => {
          return ((value && value.trim().length <= 20) || this.$t('lMaxLength20'))
        },
        numberRule: (value) => {
          return ((!isNaN(parseFloat(value)) && value >= 1 && value <= 999) || this.$t('lOnlyNumbersBetween1And999'))
        },
      },
      
      timestamp: "",
      numeroDias: '',
      justificacion: '',
      fechaAlta: '',
      fechaModi: '',
      idCiaUsuarioModi: '',
      sobreesfuerzo: {
        idSolicitudSE: null,
        idCiaEmpleado: null,
        idCiaSolicitor: null,
        //idProyecto: null,
        numeroDias: null,
        justificacion: null,
        idEstado: null,
        fechaAlta: null,
        fechaModi: null,
        idCiaUsuarioModi: null,
      },
      // Variables para el selector de empleados
      dialogEmpleadoSelector: false,
      selectedEmpleados: [],
      selectedIds: [],
      isValid: true,
      empleadosIdsYNombres: [],
      // Variables para el selector de proyecto
      dialogProyectoSelector: false,
      selectedProjects: [],
      selectedProjectsIds: [],
      projectsList: [],
    }

  },
  methods: {
    saveSobreesfuerzo() {

      this.sobreesfuerzo.idCiaSolicitor = this.userLoggedInIdCia

      console.log(this.sobreesfuerzo)

      solicitudesService.solicitudDiasSobreesfuerzoSave(this.sobreesfuerzo, 1)
          .then((response) => {
            gestionarAvisos('success', this.$t('tOkAlert'), this.$t('tOkoverexertiondays'))
            this.selectedProjects = [];
            this.selectedProjectsIds = [];
            this.selectedEmpleados = [];
            this.selectedIds = [];
            this.sobreesfuerzo.numeroDias = ''
            this.sobreesfuerzo.justificacion = null
            this.sobreesfuerzo.idCiaSolicitor = null
            this.sobreesfuerzo.idCiaEmpleado = null
            this.empleadosIdsYNombres = []
          })
          .catch((error) => {
            //gestionarErrores(error, 'error', this.$t('tErrorAlert'),
            gestionarErrores(error, 'success', this.$t('tOkoverexertiondays'),
                this.$t('e' + error.response.headers["x-intranetbaseapp-errorkey"]))
          })

    },
    /**
     * Mét0do que es llamado cuando el selector de empleados devuelve una lista de empleados.
     * Mete la lista en una variable y sus ids en otra
     * @param empleados los empleados seleccionados
     */
    saveEmpleadoSelector(empleados) {
      this.selectedIds = [];
      this.empleadosIdsYNombres = [];
      this.selectedEmpleados = empleados;

      for (let emp of empleados) {
        this.selectedIds.push(emp.idCiaEmpleado);
        this.empleadosIdsYNombres.push(emp.nombre + " " + emp.primerApellido);
      }
      this.sobreesfuerzo.idCiaEmpleado = this.selectedIds[0];
      this.dialogEmpleadoSelector = false;
    },
    saveProyectoSelector(proyectos) {
      this.selectedProjectsIds = []
      this.selectedProjects = proyectos
      for (let pro of proyectos) {
        this.selectedProjectsIds.push(pro.idProyecto)
      }
      //this.sobreesfuerzo.idProyecto = this.selectedProjectsIds[0];
      this.dialogProyectoSelector = false
    },
    openDialogEmpleados() {
      this.dialogEmpleadoSelector = true
    },
    increment() {
      this.foo = parseInt(this.foo, 10) + 1
    },
    decrement() {
      this.foo = parseInt(this.foo, 10) - 1
    },
  },
  computed: {
    pageTitle: function () {
      return this.$route.meta.title
    },
    userLoggedInIdCia(){
      let user = JSON.parse(this.$store.getters.user)
      return user.idCiaEmpleado
    }
  },
  mounted() {
    //this.sobreesfuerzo.fechaAlta = new Date(Date.now())
    //this.timestamp = Date.now();
  }

}

</script>

