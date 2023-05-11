

CREATE USER 'future'@'localhost' IDENTIFIED BY '9QcjYz!81cY0';
GRANT SELECT ON * . * TO 'future'@'localhost';
-- TODO: define networks in docker-copmose with a explicit subnet and only allow that conexions
CREATE USER 'sync-ad'@'%' IDENTIFIED BY 'RyBy2016#EclipsePro';
GRANT SELECT ON * . * TO 'sync-ad'@'%';

-- create database for application
drop schema if exists INTRANET_V3;
create database INTRANET_V3;
use INTRANET_V3;

GRANT ALL PRIVILEGES ON `INTRANET_V3` . * TO 'future'@'localhost';
GRANT ALL PRIVILEGES ON `INTRANET_V3` . * TO 'sync-ad'@'%';

create table AC_FICHAJES_EXTERNOS_HORAS_TOTALES
(
    idFichajeExternoHorasTotales int auto_increment
        primary key,
    idUsuario                    int         not null,
    fecha                        date        not null,
    tiempoTotal                  int         null,
    estado                       varchar(30) null
)
    comment 'Tabla que almacena el tiempo en segundos de los fichajes correspondientes a usuarios externos a la compaÃ±Ã­a';

create table AC_FICHAJES_HORAS_TOTALES
(
    idFichajeHorasTotales int auto_increment
        primary key,
    idCiaEmpleado         int         not null,
    fechaJornada          date        not null,
    tiempoTotal           int         null,
    estado                varchar(15) null
)
    comment 'Tabla que almacena el calculo del tiempo en segundos segun el registro de fichajes del empleado para una jornada.'
    charset = utf8;

create table AC_MANTENIMIENTO_FICHAJES
(
    idMantenimientoFichajes int                                 not null comment 'Id auto-incremental de la tabla mantenimiento fichajes'
        primary key,
    fechaRegistro           timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'Fecha en la que se realizÃ³ el Ãºltimo mantenimiento',
    descripcion             varchar(30)                         not null comment 'DescripciÃ³n del tipo de volcado que se ha realizado (fichajes | horas)'
)
    comment 'Tabla que almacena los volcados a base de datos del mÃ³dulo fichajes.
Pueden ser volcado de fichajes o cÃ¡lculos de horas totales';

create table AC_TARJETAS_H
(
    idTarjetaH       int(4) auto_increment comment 'id de la tabla'
        primary key,
    tarjeta          varchar(50)                         not null comment 'codigo de la tarjeta',
    idCiaEmpleado    int(4)                              null comment 'id cia del usuario al que pertenece la tarjeta',
    idUsuario        int(4)                              null comment 'id  del usuario externo al que pertenece la tarjeta',
    descripcion      varchar(100)                        not null comment 'descripcion de la tarjeta',
    tipoTarjeta      tinyint                             not null comment 'tipo de la tarjeta',
    procedencia      varchar(15)                         not null comment 'procedencia de la tarjeta',
    accesoCPD        tinyint                             not null comment 'tipo de la tarjeta',
    accesoAlmacen    tinyint                             not null comment 'tipo de la tarjeta',
    fechaAltaTarjeta timestamp                           null comment 'fecha de alta de la tarjeta',
    fechaBajaTarjeta timestamp                           null comment 'fecha de baja de la tarjeta',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'fecha de alta de la tarjeta',
    idCiaUsuarioAlta int(4)                              not null comment 'id cia del usuario que da alta la tarjeta',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'fecha en modificacion de la tarjeta',
    idCiaUsuarioModi int(4)                              null comment 'id cia del usuario que modifico la tarjeta',
    fechaBorrado     timestamp                           null comment 'fecha en la que se ha borrado un registro de la tabla'
);

create table AC_TIPO_FICHAJE
(
    tipoFichaje int auto_increment comment 'Tipo del fichaje '
        primary key,
    nombre      varchar(25) not null comment 'Nombre del tipo de Fichaje '
)
    comment 'Tabla que almacena el tipo de Fichaje ';

create table AC_TIPO_PROCEDENCIA
(
    idProcedencia int auto_increment comment 'id del tipo de procedencia '
        primary key,
    nombre        varchar(15) not null comment 'Nombre de la procedencia '
)
    comment 'Tabla que almacena la procedencia del fichaje ';

create table AC_FICHAJES_ERRONEOS
(
    idFichajeErroneo int auto_increment comment 'Id auto-incremental de la tabla fichaje errÃ³neo'
        primary key,
    idUsuario        int         not null comment 'Id del usuario',
    tipoFichaje      int(2)      not null comment 'Tipo de fichaje que ha realizado (0 - CONEXIÃ“N | 1 - DESCONEXIÃ“N | 2 - PAUSA)',
    tarjeta          varchar(20) null comment 'NÃºmero de la tarjeta del fichaje errÃ³neo',
    idProcedencia    int(2)      not null comment 'Procedencia del fichaje (0 - ONLINE | 1 - MADRID | 2 - CUENCA | 3 - ALMACEN | 4 - CPD)',
    horaFichaje      timestamp   null comment 'Hora del fichaje errÃ³neo',
    constraint fk_ac_fichajes_err_ac_tipo_fichaje_tipoFichaje
        foreign key (tipoFichaje) references AC_TIPO_FICHAJE (tipoFichaje),
    constraint fk_ac_fichajes_err_ac_tipo_procedencia_idProcedencia
        foreign key (idProcedencia) references AC_TIPO_PROCEDENCIA (idProcedencia)
)
    comment 'Tabla que almacena los fichajes en los que se ha producido un error';

create index idx_idProcedencia
    on AC_FICHAJES_ERRONEOS (idProcedencia);

create index idx_tipoFichaje
    on AC_FICHAJES_ERRONEOS (tipoFichaje);

create table AC_USUARIOS_EXTERNOS_H
(
    idUsuariosExternosH int auto_increment
        primary key,
    idUsuario           int                                   not null comment 'CÃ³digo del usuario',
    descripcion         varchar(50)                           null comment 'DescripciÃ³n',
    tarjeta             varchar(45)                           not null comment 'Numero de Tarjeta',
    tipo                varchar(45)                           null comment 'Tipo de Tarjeta',
    procedencia         varchar(15) default 'Madrid'          null comment 'Lugar de procedencia de la tarjeta',
    fechaAlta           timestamp   default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta    int                                   not null comment 'Usuario Alta',
    fechaModi           timestamp                             null comment 'Fecha de la Ãºltima modificaciÃ³n del registro',
    idCiaUsuarioModi    int                                   null comment 'idCia del Ãºltimo usuario que modificÃ³ el registro',
    fechaBaja           timestamp                             null comment 'Fecha de baja',
    idCiaUsuarioBaja    int                                   null comment 'idCia del usuario que dio de baja el registro',
    fechaBorrado        timestamp                             null
)
    comment 'Tabla historica para llevar un registro de los usuarios externos' collate = utf8_bin;

create table AL_ALARMAS_H
(
    idAlarmaH        int auto_increment comment 'Id autoincremental del historico'
        primary key,
    idAlarma         int                                 not null comment 'Id autoincremental de la alarma',
    nombre           varchar(45) charset utf8            not null comment 'Nombre de la alarma',
    descripcion      varchar(150) charset utf8           not null comment 'Descripcion del evento',
    tipoAlarma       tinyint(1)                          not null comment 'Si la alarma es periodica o de evento',
    tipoNotificacion varchar(30) charset utf8            null comment 'Tipo de Notificacion de la alarma',
    periodicidad     int                                 null comment 'Periodicidad de las alarmas periodicas',
    fechaInicio      timestamp                           null comment 'Fecha de Incio de las alarmas periÃ³dicas',
    consulta         varchar(3000) charset utf8          null comment 'Consulta de busqueda de emepleados en la BBDD',
    columnasEmail    int                                 null comment 'Columnas del email',
    asunto           varchar(100) charset utf8           not null comment 'Asunto del correo que se envÃ­a',
    plantilla        varchar(2000) charset utf8          not null comment 'Plantilla del email de la alarma',
    estado           tinyint(1)                          not null comment 'Estado de la alarma',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta de la alrma',
    idCiaUsuarioAlta int                                 not null comment 'Id cia del usuario que dio de alta la alarma',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion de la alarma',
    idCiaUsuarioModi int                                 null comment 'Id cia del usuario que modifico la alarma',
    fechaBaja        timestamp                           null comment 'Fecha de baja de la alarma',
    idCiaUsuarioBaja int                                 null comment 'Id cia del usuario que dio de baja la alarma',
    fechaBorrado     timestamp                           null comment 'Fecha en la que se elimino de forma fÃ­sica el registro'
);

create table CA_CALENDARIOS_H
(
    idCalendarioH    int auto_increment comment 'Identificador unico del registro historico de calendario'
        primary key,
    idCalendario     int                                 not null comment 'Identificador del registro de calendario',
    fechaCalendario  date                                not null comment 'Fecha del calendario',
    idTipoJornada    int                                 not null comment 'Tipo de jornada a aplicar asociada a los dias comprendidos entre fechaInicio y fechaFin',
    idTipoDia        int                                 null comment 'Tipo de dia a aplicar a los dias comprendidos entre fechaInicio y fechaFin',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta del registro en formato TIMESTAMP',
    idCiaUsuarioAlta int                                 not null comment 'IdCia del usuario que dio de alta el registro',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Ultima fecha de modificacion del registro en formato TIMESTAMP',
    idCiaUsuarioModi int                                 null comment 'IdCia del usuario que modifico el registro',
    fechaBorrado     timestamp                           null comment 'Fecha de borrado del registro en formato TIMESTAMP'
)
    comment 'Tabla que contiene el historico de modificacion, alta y borrado de los registros de la tabla CA_CALENDARIOS';

create table CA_CALENDARIOS_VACACIONES
(
    idCalendarioVacaciones int auto_increment comment 'Identificador unico del registro de calendario vacaciones'
        primary key,
    periodoAplicacion      year   not null comment 'AÃ±o de aplicacion de los dias de vacaciones y la fecha de caducidad',
    diasVacaciones         int(2) null comment 'Dias de vacaciones que se cargaran a los empleados al empezar el aÃ±o del periodoAplicacion',
    fechaCaducidad         date   null comment 'Fecha en la que caducan los dias de vacaciones que no hayan gastado los empleados'
)
    comment 'Tabla que almacena los datos de vacaciones del calendario, asi como los dias de vacaciones correspondientes a un aÃ±o y su fecha de caducidad';

create table CA_TIPOS_JORNADAS_H
(
    idTipoJornadaH    int auto_increment comment 'Identificado unico del registro historico de tipo de jornada'
        primary key,
    idTipoJornada     int                                 not null comment 'Identificador del registro de tipo de jornada',
    nombre            varchar(30)                         not null comment 'Nombre del tipo de jornada',
    horas             decimal(4, 2)                       not null comment 'Numero de horas correspondientes a la jornada',
    periodoAplicacion year                                not null comment 'AÃ±o del calendario en el que se aplica esta jornada',
    idOficina         int                                 not null comment 'Oficina a la cual se le aplica este tipo de jornada',
    fechaAlta         timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta del registro en formato TIMESTAMP',
    idCiaUsuarioAlta  int                                 not null comment 'IdCia del usuario que dio de alta el registro',
    fechaModi         timestamp                           null on update CURRENT_TIMESTAMP comment 'Ultima fecha de modificacion del registro en formato TIMESTAMP',
    idCiaUsuarioModi  int                                 null comment 'IdCia del usuario que modifico el registro',
    fechaBorrado      timestamp                           null comment 'Fecha de borrado del registro en formato TIMESTAMP'
)
    comment 'Tabla que contiene el historico de modificacion, alta y borrado de los registros de la tabla CA_TIPOS_JORNADAS';

create table CL_CLIENTES_H
(
    idClienteH          int auto_increment comment 'Identificador unico del historico del cliente'
        primary key,
    idCliente           int                                 not null comment 'Identificador del Cliente',
    nombre              varchar(100)                        not null comment 'Nombre del Ciente',
    cif                 varchar(9)                          null comment 'CIF (Codigo de Identificacion Fiscal)',
    direccion           varchar(100)                        null comment 'DirecciÃ³n donde se localiza el cliente',
    localidad           varchar(30)                         null comment 'Nombre de la localidad donde se ubica el cliente',
    codigoPostal        varchar(5)                          null comment 'CÃ³digo postal  del cliente compuesto normalmente por caracteres numericos, el formato y la longitud del codigo postal varia en cada pais',
    provincia           int                                 null comment 'Provincia donde se ubica el cliente',
    pais                int                                 null comment 'PaÃ­s donde se ubica el cliente',
    telefono1           varchar(13)                         null comment 'Primer telÃ©fono de contacto compuesto por carateres numericos, puede ir precedido por un ''+''',
    telefono2           varchar(13)                         null comment 'Segundo telÃ©fono de contacto compuesto por carateres numericos, puede ir precedido por un ''+''',
    web                 varchar(100)                        null comment 'Pagina web del cliente',
    exCliente           tinyint(1)                          null comment 'Indica si el cliente es(true) o no es(false) un excliente',
    idTipoCliente       int                                 null comment 'Identificador del tipo de empresa',
    idSector            int                                 null comment 'Identificador del sector',
    idCiaEmpleadoTamSdm int                                 null comment 'idCia del empleado que esta asignado a este cliente como TAM (Tecnical Account Manager) y SDM (Service Delivery Manager)',
    fechaAlta           timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta el cliente',
    idCiaUsuarioAlta    int                                 not null comment 'idCia el usuario que dio de alta este cliente',
    fechaModi           timestamp                           null comment 'Fecha de la ultima modificacion del registro del cliente',
    idCiaUsuarioModi    int                                 null comment 'idCia del ultimo usuario que modifico el registro del cliente',
    fechaBorrado        timestamp                           null comment 'Fecha en la que se borra un registro de la tabla CT_CLIENTES'
)
    comment 'Tabla histÃ³rica para llevar un registro de las altas, modificaciones y bajas';

create table CM_OFERTAS_REVISION
(
    ID_OFERTA bigint auto_increment
        primary key,
    URL       varchar(500) null
);

create table CT_COMPROMISOS_H
(
    idCompromisoH    int auto_increment comment 'ID del histÃ³rico de CT_COMPROMISOS_H'
        primary key,
    idCompromiso     int(5)                              not null comment 'ID asociado al compromiso',
    nombre           varchar(30)                         not null comment 'Nombre del compromiso',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int                                 not null comment 'idEmpleadoCia del usuario que realiza el alta',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int                                 null comment 'idEmpleadoCia del usuario que realiza la modificaciÃ³n',
    fechaBaja        timestamp                           null comment 'Fecha de baja',
    idCiaUsuarioBaja int                                 null comment 'idEmpleadoCia del usuario que realiza la baja',
    fechaBorrado     timestamp                           null comment 'fecha en la que se ha borrado un registro de la tabla'
)
    comment 'Tabla que almacena el histÃ³rico de compromisos';

create table CT_CONTACTOS_H
(
    idContactoH      int auto_increment comment 'ID del histÃ³rico de CT_CONTACTOS_H'
        primary key,
    idContacto       int                                 not null comment 'ID asociado al contacto',
    nombre           varchar(30)                         null comment 'Nombre',
    primerApellido   varchar(40)                         null comment 'Primer apellido',
    segundoApellido  varchar(40)                         null comment 'Segundo apellido',
    email            varchar(40)                         null comment 'email de contacto',
    departamento     varchar(25)                         null comment 'Departamento al que pertenece en la empresa o instituciÃ³n',
    telefono1        varchar(13)                         null comment 'Primer telÃ©fono de contacto',
    telefono2        varchar(13)                         null comment 'Segundo telÃ©fono de contacto',
    cargo            varchar(100)                        null comment 'Cargo o puesto que ocupa en la empresa o instituciÃ³n',
    direccion        varchar(40)                         null comment 'DirecciÃ³n',
    localidad        varchar(30)                         null comment 'Localidad',
    idProvincia      int                                 null comment 'ID de la provincia registrada en CT_PROVINCIAS',
    idPais           int                                 null comment 'ID del pais registrado en CT_PAISES',
    codigoPostal     varchar(5)                          null comment 'CÃ³digo postal',
    idCliente        int                                 not null comment 'Identificador de la empresa o cliente registrado en la tabla de clientes',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que da de alta el registro',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int                                 null comment 'idCia del usuario que ha hecho la Ãºltima modificaciÃ³n'
)
    comment 'tabla para almacenar un historico de los movimientos en los contactos de la compaÃ±ia';

create table CT_ESTADOS_IMPUTACIONES
(
    idEstadoImputacion int auto_increment comment 'ID asociado el estado de la imputaciÃ³n'
        primary key,
    nombre             varchar(20) not null comment 'nombre del estado de la imputaciÃ³n'
)
    comment 'Tabla catÃ¡logo que almacena los distintos estados de una imputaciÃ³n';

create table CT_ESTADOS_OFERTA_H
(
    idEstadoOfertaH  int auto_increment comment 'Identificador unico del historico del estado de la oferta'
        primary key,
    idEstadoOferta   int                                 not null comment 'Identificador unico del estado de la oferta',
    nombre           varchar(18)                         not null comment 'Nombre del estado de la oferta',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se dio de alta este estado de oferta',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que dio de alta este estado de oferta',
    fechaModi        timestamp                           null comment 'Fecha de modificacion del estado de oferta',
    idCiaUsuarioModi int                                 null comment 'idCia del ultimo usuario que modifico este estado de oferta',
    fechaBaja        timestamp                           null comment 'Fecha de baja del estado de oferta',
    idCiaUsuarioBaja int                                 null comment 'idCia del usuario que dio de baja este estado de oferta',
    fechaBorrado     timestamp                           null comment 'Fecha en la que se ha borrado un registro de la tabla CM_ESTADOS_OFERTA'
)
    comment 'Tabla que contiene los estados de una oferta';

create table CT_ESTADOS_PROYECTO_H
(
    idEstadoProyectoH int(4) auto_increment comment 'id de la tabla histÃ³rico'
        primary key,
    idEstadoProyecto  int(4)                              not null comment 'Identificador del estado del proyecto',
    nombre            varchar(50)                         not null comment 'Nombre del estado del proyecto',
    fechaAlta         timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta  int                                 not null comment 'id del usuario que da de alta un estado',
    fechaModi         timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi  int                                 null comment 'id del usuario que modifica un estado',
    fechaBaja         timestamp                           null comment 'Fecha de baja',
    idCiaUsuarioBaja  int                                 null comment 'id del usuario que da de baja un estado',
    fechaBorrado      timestamp                           null comment 'fecha en la que se borra un registro'
)
    comment 'Tabla que contiene el historico de las modificaciones llevadas a cabo en la tabla CT_ESTADOS_PROYECTO';

create table CT_ESTADOS_SOLICITUD
(
    idEstado    int          not null comment 'id de la tabla'
        primary key,
    estado      varchar(30)  not null comment 'Nombre del estado',
    descripcion varchar(300) not null comment 'DescripciÃ³n informativa del estado',
    constraint idEstado
        unique (idEstado)
)
    comment 'Tabla que almacena los estados de las solicitudes de dÃ­as por sobreesfuerzo';

create table CT_ESTADOS_VACACIONES
(
    idEstadoVacaciones int(5) auto_increment comment 'ID asociado al estado de las vacaciones'
        primary key,
    estado             varchar(20) null comment 'estado de las vacaciones',
    descripcion        varchar(60) null comment 'descripciÃ³n del estado de las vacaciones'
)
    comment 'Tabla para saber el estado de las validaciones de las vacaciones';

create table CT_OFICINAS
(
    idOficina int(2)      not null comment 'Id de la oficina'
        primary key,
    nombre    varchar(20) not null comment 'Nombre de la oficina'
)
    comment 'Tabla que almacena la oficina de visualizaciÃ³n de un documento';

create table CT_PAISES
(
    idPais      int auto_increment comment 'Identificador unico del Pais'
        primary key,
    nombre      varchar(100) not null comment 'Nombre del pais',
    abreviatura varchar(3)   not null comment 'Abreviatura identificativa del pais'
)
    comment 'Tabla que contiene nombres de distintos paises del mundo';

create table CT_PROBABILIDADES_VENTA_H
(
    idProbabilidadesVentaH int(5) auto_increment comment 'Id autoincremental del histÃ³rico de probabilidades de venta'
        primary key,
    idProbabilidadesVenta  tinyint(2)                          not null comment 'id de la probabilidad de ventas',
    probabilidad           int                                 not null comment 'probabilidad de la venta',
    fechaAlta              timestamp default CURRENT_TIMESTAMP not null comment 'fecha de alta del tipo de proyecto',
    idCiaUsuarioAlta       int                                 not null comment 'id cia del usuario que da alta al la probabilidad de ventas',
    fechaModi              timestamp                           null on update CURRENT_TIMESTAMP comment 'fecha en modificaciÃ³n de la probabilidad de venta',
    idCiaUsuarioModi       int                                 null comment 'id cia del usuario que modifico la probabilidad de ventas',
    fechaBaja              timestamp                           null comment 'fecha de baja de la probabilidad de venta',
    idCiaUsuarioBaja       int                                 null comment 'id cia del usuario que da baja a la probabilidad',
    fechaBorrado           timestamp                           null comment 'Fecha en la que se borrÃ³ el registro de CT_PROBABILIDADES_VENTA'
)
    comment 'Tabla histÃ³rico de las probabilidades de venta';

create table CT_PROVINCIAS
(
    idProvincia int auto_increment comment 'Identificador unico de la provincia'
        primary key,
    nombre      varchar(100) not null comment 'Nombre de la provincia'
)
    comment 'Tabla que contiene nombres de las distintas provincias de espaÃ±a';

create table CT_PUESTOS
(
    idPuesto         int(3) auto_increment
        primary key,
    nombre           varchar(60)                          not null comment 'Nombre del puesto',
    conRentabilidad  tinyint(1) default 0                 not null comment 'Indica si un puesto se tiene en cuenta para los cÃ¡lculos de rentabilidad',
    costeHora        decimal(11, 2)                       null comment 'Campo destinado a almacenar el coste hora por puesto.',
    fechaAlta        timestamp  default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int(4)                               not null,
    fechaModi        timestamp                            null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int(4)                               null,
    fechaBaja        timestamp                            null comment 'Fecha de baja',
    idCiaUsuarioBaja int(4)                               null comment 'idEmpleadoCia del usuario que realiza la baja'
)
    comment 'Maestro de tipos de categorÃ­a del empleado';

create index idx_idCiaUsuarioAlta
    on CT_PUESTOS (idCiaUsuarioAlta);

create index idx_idCiaUsuarioBaja
    on CT_PUESTOS (idCiaUsuarioBaja);

create index idx_idCiaUsuarioModi
    on CT_PUESTOS (idCiaUsuarioModi);

create index idx_idPuesto
    on CT_PUESTOS (idPuesto);

create definer = intranet@`%` trigger ct_puestos_after_delete
    after delete
    on CT_PUESTOS
    for each row
BEGIN
    INSERT INTO `CT_PUESTOS_H`
    SET idPuesto         = OLD.idPuesto,
        nombre           = OLD.nombre,
        conRentabilidad  = OLD.conRentabilidad,
        costeHora        = OLD.costeHora,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBaja        = OLD.fechaBaja,
        idCiaUsuarioBaja = OLD.idCiaUsuarioBaja,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger ct_puestos_after_insert
    after insert
    on CT_PUESTOS
    for each row
BEGIN
    INSERT INTO `CT_PUESTOS_H`
    SET idPuesto         = NEW.idPuesto,
        nombre           = NEW.nombre,
        conRentabilidad  = NEW.conRentabilidad,
        costeHora        = NEW.costeHora,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;

END;

create definer = intranet@`%` trigger ct_puestos_before_update
    before update
    on CT_PUESTOS
    for each row
BEGIN
    BEGIN
        IF NEW.idCiaUsuarioBaja is not null AND NEW.fechaBaja is null then
            SET NEW.fechaBaja = CURRENT_TIMESTAMP();
        END IF;
    END;
    BEGIN
        SET NEW.fechaModi = CURRENT_TIMESTAMP();
        INSERT INTO `CT_PUESTOS_H`
        SET idPuesto         = OLD.idPuesto,
            nombre           = OLD.nombre,
            conRentabilidad  = OLD.conRentabilidad,
            costeHora        = OLD.costeHora,
            fechaAlta        = OLD.fechaAlta,
            idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
            fechaModi        = CURRENT_TIMESTAMP(),
            idCiaUsuarioModi = NEW.idCiaUsuarioModi,
            fechaBaja        = NEW.fechaBaja,
            idCiaUsuarioBaja = NEW.idCiaUsuarioBaja;
    END;
END;

create table CT_PUESTOS_H
(
    idPuestoH        int auto_increment comment 'Id autoincremental para la tabla histÃ³rico'
        primary key,
    idPuesto         int(3)                               not null comment 'Identificador del tipo de categorÃ­a',
    nombre           varchar(60)                          not null comment 'Nombre del puesto',
    conRentabilidad  tinyint(1) default 0                 not null comment 'Indica si un puesto se tiene en cuenta para los cÃ¡lculos de rentabilidad',
    costeHora        decimal(11, 2)                       null comment 'Campo destinado a almacenar el coste hora por puesto.',
    fechaAlta        timestamp  default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int(4)                               not null,
    fechaModi        timestamp                            null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int(4)                               null,
    fechaBaja        timestamp                            null comment 'Fecha de baja',
    idCiaUsuarioBaja int(4)                               null comment 'idEmpleadoCia del usuario que realiza la baja',
    fechaBorrado     timestamp                            null
)
    comment 'Tabla histÃ³rica para llevar un registro de las altas, modificaciones y bajas';

create index idx_costeHora
    on CT_PUESTOS_H (costeHora);

create index idx_idCiaUsuarioAlta
    on CT_PUESTOS_H (idCiaUsuarioAlta);

create index idx_idCiaUsuarioModi
    on CT_PUESTOS_H (idCiaUsuarioModi);

create table CT_ROLES
(
    idRol  int auto_increment comment 'ID del rol'
        primary key,
    nombre varchar(30) not null comment 'Nombre del rol'
)
    comment 'Tabla que almacena el listado de roles existentes';

create table CT_SECTORES_H
(
    idSectorH        int(5) auto_increment comment 'id de la tabla historico'
        primary key,
    idSector         int(5)                              not null comment 'Identificador del subsector',
    nombre           varchar(50)                         not null comment 'Nombre del sector',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int                                 not null,
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int                                 null,
    fechaBaja        timestamp                           null comment 'Fecha de baja',
    idCiaUsuarioBaja int                                 null,
    fechaBorrado     timestamp                           null
)
    comment 'Tabla que contiene el historico de las modificaciones llevadas a cabo en la tabla CT_SECTORES';

create table CT_TIPOS_ACTIVIDAD
(
    idTipoActividad  int(5) auto_increment comment 'ID asociado al tipo de actividad'
        primary key,
    nombre           varchar(100)                        not null comment 'nombre del tipo de actividad',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta el registro',
    idCiaUsuarioAlta int(4)                              not null comment 'idEmpleadoCia del usuario que da de alta el registro ',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se hace alguna modificaciÃ³n',
    idCiaUsuarioModi int(4)                              null comment 'idEmpleadoCia del usuario que realiza la modificaciÃ³n',
    fechaBaja        timestamp                           null comment 'Fecha en la que se da de baja el registro',
    idCiaUsuarioBaja int(4)                              null comment 'idEmpleadoCia del usuario que realiza la baja'
)
    comment 'Maestro de tipos de actividad';

create definer = root@`%` trigger ct_tipos_actividad_after_delete
    after delete
    on CT_TIPOS_ACTIVIDAD
    for each row
BEGIN
    INSERT INTO CT_TIPOS_ACTIVIDAD_H
    SET idTipoActividad  = OLD.idTipoActividad,
        nombre           = OLD.nombre,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBaja        = OLD.fechaBaja,
        idCiaUsuarioBaja = OLD.idCiaUsuarioBaja,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = root@`%` trigger ct_tipos_actividad_after_insert
    after insert
    on CT_TIPOS_ACTIVIDAD
    for each row
BEGIN
    INSERT INTO CT_TIPOS_ACTIVIDAD_H
    SET idTipoActividad  = NEW.idTipoActividad,
        nombre           = NEW.nombre,
        fechaAlta        = NEW.fechaAlta,
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = root@`%` trigger ct_tipos_actividad_before_update
    before update
    on CT_TIPOS_ACTIVIDAD
    for each row
BEGIN
    INSERT INTO CT_TIPOS_ACTIVIDAD_H
    SET idTipoActividad  = OLD.idTipoActividad,
        nombre           = OLD.nombre,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi = NEW.idCiaUsuarioModi,
        fechaBaja        = NEW.fechaBaja,
        idCiaUsuarioBaja = NEW.idCiaUsuarioBaja;
END;

create table CT_TIPOS_ACTIVIDAD_H
(
    idTipoActividadH int auto_increment comment 'ID del histÃ³rico de CT_TIPOS_ACTIVIDAD_H'
        primary key,
    idTipoActividad  int(5)                              not null comment 'ID asociado al tipo de actividad',
    nombre           varchar(100)                        not null comment 'nombre del tipo de actividad',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta el registro',
    idCiaUsuarioAlta int(4)                              not null comment 'idEmpleadoCia del usuario que da de alta el registro ',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se hace alguna modificaciÃ³n',
    idCiaUsuarioModi int(4)                              null comment 'idEmpleadoCia del usuario que realiza la modificaciÃ³n',
    fechaBaja        timestamp                           null comment 'Fecha en la que se da de baja el registro',
    idCiaUsuarioBaja int(4)                              null comment 'idEmpleadoCia del usuario que realiza la baja',
    fechaBorrado     timestamp                           null comment 'fecha en la que se ha borrado un registro de la tabla'
)
    comment 'Tabla histÃ³rica para llevar un registro de las altas, modificaciones y bajas';

create table CT_TIPOS_CALCULO_RENTABILIDAD
(
    idTipoCalculoRentabilidad int auto_increment comment 'Id asociado al tipo de cÃ¡lculo de rentabilidad'
        primary key,
    descripcion               varchar(45) not null comment 'DescripciÃ³n del tipo de cÃ¡lculo de rentabilidad'
);

create table CT_TIPOS_CLIENTE_H
(
    idTiposClienteH  int(5) auto_increment comment 'id de la tabla historico'
        primary key,
    idTipoCliente    int(5)                              not null comment 'Identificador del tipo de cliente',
    nombre           varchar(50)                         not null comment 'Nombre del  tipo de cliente',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int(4)                              not null,
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int(4)                              null,
    fechaBaja        timestamp                           null comment 'Fecha de baja',
    fechaBorrado     timestamp                           null,
    idCiaUsuarioBaja int(4)                              null
)
    comment 'Tabla que contiene el historico de las modificaciones llevadas a cabo en la tabla CT_TIPOS_CLIENTE';

create table CT_TIPOS_DESARROLLO_H
(
    idTipoDesarrolloH int auto_increment comment 'Identificador unico historico del tipo de desarrollo'
        primary key,
    idTipoDesarrollo  int(2)                              not null comment 'Identificador unico del tipo de desarrollo',
    nombre            varchar(50)                         not null comment 'Nombre del tipo de desarrollo',
    fechaAlta         timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta un tipo desarrollo',
    idCiaUsuarioAlta  int                                 not null comment 'idCia del usuario que da de alta el tipo de darrollo',
    fechaModi         timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se modifica un tipo de desarrollo',
    idCiaUsuarioModi  int                                 null comment 'idCia del usuario que modifica un tipo de darrollo',
    fechaBaja         timestamp                           null comment 'Fecha en la que se da de baja un tipo de desarrollo',
    idCiaUsuarioBaja  int                                 null comment 'idCia del usuario que da de baja un tipo de darrollo',
    fechaBorrado      timestamp                           null comment 'Fecha en la que se ha borrado un registro de la tabla CT_TIPOS_DESARROLLO'
)
    comment 'Tabla que almacena el historico de CT_TIPOS_DESARROLLO';

create table CT_TIPOS_DIA
(
    idTipoDia int auto_increment comment 'Identificado unico del registro de tipo de dia'
        primary key,
    nombre    varchar(20) not null comment 'Nombre del tipo de dia'
)
    comment 'Tabla que contiene los diferentes tipos de dia que hay disponibles para guardar en calendario';

create table CT_TIPOS_DOMICILIO
(
    idTipoDomicilio tinyint     not null comment 'id de la tabla'
        primary key,
    descripcion     varchar(20) not null comment 'descripcion del id'
);

create table CT_TIPOS_GESTOR_DOCUMENTAL
(
    idTipoGestorDocumental int         not null comment 'Id relativo al tipo de gestor documental.'
        primary key,
    descripcion            varchar(20) not null comment 'DescripciÃ³n del tipo de gestor documental asociado al id.'
)
    comment 'Tabla CatÃ¡logo que almacena los distintos tipos de gestor documental que se pueden utilizar en los proyectos.';

create table CT_TIPOS_PROYECTO
(
    idTipoProyecto   int(2) auto_increment comment 'id del tipo de proyecto'
        primary key,
    nombre           varchar(50)                         not null comment 'nombre del tipo de proyecto',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'fecha de alta del tipo de proyecto',
    idCiaUsuarioAlta int                                 not null comment 'id cia del usuario que da alta al tipo de proyecto',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'fecha en modificacion del tipo de proyecto',
    idCiaUsuarioModi int                                 null comment 'id cia del usuario que modifico el tipo de proyecto',
    fechaBaja        timestamp                           null comment 'facha de baja del tipo de proyecto',
    idCiaUsuarioBaja int                                 null comment 'id cia del usuario que da baja'
)
    comment 'Tabla que contiene los distintos tipos de proyecto';

create definer = root@`%` trigger CT_TIPOS_PROYECTO_AFTER_DELETE
    after delete
    on CT_TIPOS_PROYECTO
    for each row
BEGIN
    INSERT INTO CT_TIPOS_RPOYECTO_H
    SET idTipoProyecto   = OLD.idTipoProyecto,
        nombre           = OLD.nombre,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBaja        = OLD.fechaBaja,
        idCiaUsuarioBaja = OLD.idCiaUsuarioBaja,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = root@`%` trigger CT_TIPOS_PROYECTO_BEFORE_INSERT
    after insert
    on CT_TIPOS_PROYECTO
    for each row
BEGIN
    INSERT INTO CT_TIPOS_PROYECTO_H
    SET idTipoProyecto   = NEW.idTipoProyecto,
        nombre           = NEW.nombre,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = root@`%` trigger CT_TIPOS_PROYECTO_BEFORE_UPDATE
    before update
    on CT_TIPOS_PROYECTO
    for each row
BEGIN
    BEGIN
        IF NEW.idCiaUsuarioBaja is not null AND NEW.fechaBaja is null then
            SET NEW.fechaBaja = CURRENT_TIMESTAMP();
        END IF;
    END;
    BEGIN
        SET NEW.fechaModi = CURRENT_TIMESTAMP();
        INSERT INTO CT_TIPOS_PROYECTO_H
        SET idTipoProyecto   = OLD.idTipoProyecto,
            nombre           = OLD.nombre,
            fechaAlta        = OLD.fechaAlta,
            idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
            fechaModi        = CURRENT_TIMESTAMP(),
            idCiaUsuarioModi = NEW.idCiaUsuarioModi,
            idCiaUsuarioBaja = NEW.idCiaUsuarioBaja,
            fechaBaja        = NEW.fechaBaja;
    END;
END;

create table CT_TIPOS_PROYECTO_H
(
    idTipoProyectoH  int auto_increment comment 'Id autoincremental del historico'
        primary key,
    idTipoProyecto   int(2)                              not null comment 'id del tipo de proyecto',
    nombre           varchar(50)                         null comment 'nombre del tipo de proyecto',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'fecha de alta del tipo de proyecto',
    idCiaUsuarioAlta int(4)                              not null comment 'id cia del usuario que da alta al tipo de proyecto',
    fechaModi        timestamp                           null comment 'fecha en modificacion del tipo de proyecto',
    idCiaUsuarioModi int(4)                              null comment 'id cia del usuario que modifico el tipo de proyecto',
    fechaBaja        timestamp                           null comment 'fecha de baja del tipo de proyecto',
    idCiaUsuarioBaja int(4)                              null comment 'id cia del usuario que da baja',
    fechaBorrado     timestamp                           null comment 'fecha borrado del tipo proyecto'
)
    comment 'Tabla histÃ³rica para llevar un registro de las altas, modificaciones y bajas';

create table CT_TIPOS_VIDEO
(
    idTipoVideo int(2)      not null comment 'Identificador unico del tipo de video'
        primary key,
    nombre      varchar(50) not null comment 'Nombre del tipo de video',
    constraint idx_idTipoVideo_unique
        unique (idTipoVideo)
)
    comment 'Tabla que almacena los distintos tipos de video';

create table CT_UNIDADES_EJECUCION_H
(
    idUnidadEjecucionH int auto_increment comment 'ID del histÃ³rico de CT_UNIDADES_EJECUCION_H'
        primary key,
    idUnidadEjecucion  int(5)                              not null comment 'ID asociado a la unidad de ejecuciÃ³n',
    nombre             varchar(60)                         not null comment 'Nombre de la unidad de ejecuciÃ³n',
    idCiaDirector      int                                 not null comment 'idEmpleadoCia del director de la unidad de ejecuciÃ³n',
    idCiaPM            int                                 null comment 'idEmpleadoCia asociado al product manager de la unidad de ejecuciÃ³n',
    fechaAlta          timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta el registro',
    idCiaUsuarioAlta   int                                 not null comment 'idEmpleadoCia del usuario que da de alta el registro ',
    fechaModi          timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se hace alguna modificaciÃ³n',
    idCiaUsuarioModi   int                                 null comment 'idEmpleadoCia del usuario que realiza la modificaciÃ³n',
    fechaBaja          timestamp                           null comment 'Fecha en la que se da de baja el registro',
    idCiaUsuarioBaja   int                                 null comment 'idEmpleadoCia del usuario que realiza la baja',
    fechaBorrado       timestamp                           null comment 'fecha en la que se ha borrado un registro de la tabla'
)
    comment 'Tabla que almacena el histÃ³rico de CT_UNIDADES_EJECUCION';

create table CT_VALORES_H
(
    idValorH         int auto_increment comment 'Id autoincremental para la tabla histÃ³rico'
        primary key,
    idValor          int(3)                              not null comment 'Identificador del valor',
    tipo             int(4)                              not null comment 'Tipo del valor, establece el tipo de dato que se almacena y para el mismo tipo tendremos una posible lista clave -valor',
    descripcion      varchar(60)                         not null comment 'DescripciÃ³n del valor',
    clave            varchar(60)                         not null comment 'Clave del rol de valores',
    valor            int(10)                             not null comment 'Pendiente por confirmar la descripcion de valor',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que ha dado de alta el registro',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioModi int                                 null comment 'Id CIA del usuario que modifica el valor',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    fechaBorrado     timestamp                           null comment 'Fecha en la que se borra fÃ­sicamente un registro'
)
    comment 'Tabla que contiene el historico de las modificaciones llevadas a cabo en la tabla CT_VALORES';

create table EM_ACCESS_EVENTS
(
    ID_ACCESS      int(10) auto_increment
        primary key,
    INT_TERMINAL   int(10)                  not null,
    F_TIMESTAMP    bigint                   null,
    TX_NUM_TARJETA varchar(45) charset utf8 null,
    INT_ZONA       int(10)                  not null,
    INT_ACTION     int(10)                  not null,
    ID_EMPLEADO    int(7)                   not null
);

create table EM_ACCESS_EVENTS_H
(
    ID_ACCESS      int(10)     not null,
    INT_TERMINAL   int(10)     not null,
    F_TIMESTAMP    bigint      null,
    TX_NUM_TARJETA varchar(45) null,
    INT_ZONA       int(10)     not null,
    INT_ACTION     int(10)     not null
)
    charset = utf8;

create table EM_DATOS_SESION_H
(
    idInicioSesionH      int auto_increment comment 'id de la tabla'
        primary key,
    idInicioSesion       int                                 null comment 'id del inicio de sesiÃ³n',
    idCiaEmpleado        int                                 null comment 'id cia del usuario ',
    ultimoInicioSesion   timestamp                           null comment 'fecha de Ãºltimo inicio de sesion',
    anteriorInicioSesion timestamp                           null comment 'fecha de anterior al Ãºltimo incio de sesion',
    fechaDesbloqueo      timestamp default CURRENT_TIMESTAMP not null
)
    comment 'Tabla que recoge los historicos de inicios de sesiÃ³n de los usuarios de la empresa.';

create table EM_DIAS_SOBREESFUERZO_H
(
    idSolicitudSEH   int auto_increment comment 'id de la tabla del histÃ³rico'
        primary key,
    idSolicitudSE    int                                 null comment 'id de la tabla',
    idCiaEmpleado    int                                 null comment 'id cia del empleado al que se le van a aplicar lso dÃ­as de sobreesfuerzo',
    idCiaSolicitor   int                                 null comment 'id cia del manager que genera la solicitud',
    numeroDias       int(2)                              null comment 'nÃºmero de dÃ­as de la solicitud',
    justificacion    varchar(300)                        null comment 'Motivo por el cual se justifica la solicitud',
    idEstado         int                                 null comment 'id del estado de validaciÃ³n en el que se encuentra la solicitud',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'fecha en la que se da de alta la solicitud',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int                                 null comment 'idCia del usuario que ha modificado el registro'
)
    comment 'Tabla que almacena el histÃ³rico de las solicitudes de dÃ­as por sobreesfuerzo';

create table EM_DOMICILIOS_EMPLEADO_H
(
    idDomicilioH     int auto_increment comment 'id de la tabla'
        primary key,
    idDomicilio      int                                 null comment 'id del domicilio',
    idCiaEmpleado    int                                 null comment 'id cia del usuario al que pertenece el domicilio',
    idPais           int                                 null comment 'Id con relacion a CT_PAISES con el paÃ­s en el que se encuentra el domicilio',
    idProvincia      int                                 null comment 'Id con relaciÃ³n a la tabla CT_PROVINCIAS con la provincia especificada',
    localidad        varchar(50)                         null comment 'localidad en la que se encuentra el domicilio',
    codigoPostal     varchar(32)                         null comment 'cÃ³digo postal del domicilio',
    direccion        varchar(100)                        null comment 'direcciÃ³n del domicilio',
    fechaInicio      date                                null comment 'fecha de inicio de la estancia',
    fechaFin         date                                null comment 'fecha de fin de la estancia',
    idTipoDomicilio  tinyint                             null comment 'id del tipo de domicilio',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'fecha de alta del registro',
    idCiaUsuarioAlta int                                 not null comment 'id cia del usuario que da alta la tarjeta',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'fecha en modificaciÃ³n del registro',
    idCiaUsuarioModi int                                 null comment 'id cia del usuario que modifico la tarjeta'
);

create table EM_EMPLEADOS
(
    idEmpleado                int auto_increment comment 'id de la tabla'
        primary key,
    idCiaEmpleado             int                                  not null comment 'id del empleado en la compaÃ±Ã­a',
    idCiaManager              int                                  null comment 'idCia de su manager',
    nombre                    varchar(30)                          not null comment 'nombre del empleado',
    primerApellido            varchar(40)                          not null comment 'primer apellido del empleado',
    segundoApellido           varchar(40)                          null comment 'segundo apellido del empleado (opcional)',
    email                     varchar(40)                          null comment 'e-mail del empleado',
    idPuesto                  int                                  null comment 'id del puesto en la compaÃ±Ã­a',
    horasSemanales            decimal(5, 2)                        null comment 'Horas del contrato',
    fechaAltaCia              date                                 null comment 'Fecha de alta en la compaÃ±Ã­a',
    fechaBajaCia              date                                 null comment 'Fecha de baja en la compaÃ±Ã­a',
    diasVacacionesPasado      int(2)                               null comment 'dÃ­as de vacaciones a pasado que te quedan del aÃ±o anterior',
    vacacionesPasadoNoCaducan tinyint(1) default 0                 null comment 'indica si los dÃ­as de vacaciones del aÃ±o anterior pendientes de disfrutar no caducan en la fecha establecida por defecto. El valor "0"  indica que caducarÃ¡n en la fecha establecida; y el valor "1" indica que caducarÃ¡n al final del aÃ±o actual.',
    diasVacacionesPresente    int(2)                               null comment 'dÃ­as de vacaciones que te quedan en al aÃ±o en curso',
    diasVacacionesFuturo      int(2)                               null comment 'DÃ­as de vacaciones a futuro',
    diasSobreesfuerzo         int(2)     default 0                 null comment 'Dias de vacaciones obtenidos por medio de una solicitud de dÃ­as por sobreesfuerzo',
    diasVacacionesTotales     int(2)                               null comment 'DÃ­as de vacaciones totales en el aÃ±o en curso. ',
    cuentaBancaria            varchar(50)                          null comment 'NÃºmero de cuenta bancaria codificada del empleado',
    idOficina                 int                                  null comment 'id de la oficina a la que pertenece el empleado',
    tarjeta                   varchar(45)                          null comment 'cÃ³digo alfanumÃ©rico de la tarjeta asociada al empleado',
    accesoCPD                 tinyint(1) default 0                 not null comment 'Indica si el empleado tiene acceso al CPD, si esta a 0 no tiene acceso y si esta a 1 si',
    accesoAlmacen             tinyint(1) default 0                 not null comment 'Indica si el empleado tiene acceso al almacen, si esta a 0 no tiene acceso y si esta a 1 si',
    excluidoNotificaciones    tinyint(1) default 0                 null comment 'indica si el empleado estÃ¡ excluÃ­do de las notificaciones de la intranet, guardando un 1 en caso afirmativo; de lo contrario, guardarÃ¡ un 0.',
    fechaAlta                 timestamp  default CURRENT_TIMESTAMP not null comment 'fecha de alta del registro',
    idCiaUsuarioAlta          int                                  not null comment 'idCia del usuario que realiza el alta',
    fechaModi                 timestamp                            null on update CURRENT_TIMESTAMP comment 'fecha de modificaciÃ³n del registro',
    idCiaUsuarioModi          int                                  null comment 'idCia del usuario que modifica el registro',
    fechaBaja                 timestamp                            null comment 'fecha de baja del registro',
    idCiaUsuarioBaja          int                                  null comment 'idCia del usuario que da de baja el registro',
    constraint idx_idCiaEmpleado
        unique (idCiaEmpleado),
    constraint fk_em_empleados_ct_oficinas_idOficina
        foreign key (idOficina) references CT_OFICINAS (idOficina),
    constraint fk_em_empleados_ct_puestos_idPuesto
        foreign key (idPuesto) references CT_PUESTOS (idPuesto),
    constraint fk_em_empleados_em_empleados_idCiaManager
        foreign key (idCiaManager) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que contiene la informaciÃ³n de los empleados de la compaÃ±Ã­a';

create table AC_FICHAJES
(
    idFichaje     int auto_increment comment 'id auto-incremental de la tabla fichaje'
        primary key,
    idCiaEmpleado int                                 not null comment 'idCia del Empleado que realiza el fichaje',
    tipoFichaje   int(2)                              not null comment 'Tipo de fichaje que ha realizado (0 - CONEXIÃ“N | 1 - DESCONEXIÃ“N | 2 - PAUSA)',
    tarjeta       varchar(20)                         null comment 'Tarjeta de fichaje asociada',
    idProcedencia int(2)                              not null comment 'Procedencia del fichaje (0 - ONLINE | 1 - MADRID | 2 - CUENCA | 3 - ALMACEN | 4 - CPD)',
    horaFichaje   timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    constraint fk_ac_fichajes_ac_tipo_fichaje_tipoFichaje
        foreign key (tipoFichaje) references AC_TIPO_FICHAJE (tipoFichaje),
    constraint fk_ac_fichajes_ac_tipo_procedencia_idProcedencia
        foreign key (idProcedencia) references AC_TIPO_PROCEDENCIA (idProcedencia),
    constraint fk_ac_fichajes_em_empleados_idCiaEmpleado
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que almacena los registros de fichaje del empleado';

create index fk_ac_fichajes_em_empleados_idCiaEmpleado_idx
    on AC_FICHAJES (idCiaEmpleado);

create index idx_idProcedencia
    on AC_FICHAJES (idProcedencia);

create index idx_tipoFichaje
    on AC_FICHAJES (tipoFichaje);

create table AC_TARJETAS
(
    idTarjeta        int(4) auto_increment comment 'id de la tabla'
        primary key,
    tarjeta          varchar(50)                         not null comment 'codigo de la tarjeta',
    idCiaEmpleado    int(4)                              null comment 'id cia del usuario al que pertenece la tarjeta',
    idUsuario        int(4)                              null comment 'id  del usuario externo al que pertenece la tarjeta',
    descripcion      varchar(100)                        not null comment 'descripcion de la tarjeta',
    tipoTarjeta      tinyint                             not null comment 'tipo de la tarjeta',
    procedencia      varchar(15)                         not null comment 'procedencia de la tarjeta',
    accesoCPD        tinyint                             not null comment 'tipo de la tarjeta',
    accesoAlmacen    tinyint                             not null comment 'tipo de la tarjeta',
    fechaAltaTarjeta timestamp                           null comment 'fecha de alta de la tarjeta',
    fechaBajaTarjeta timestamp                           null comment 'fecha de baja de la tarjeta',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'fecha de alta del registro',
    idCiaUsuarioAlta int(4)                              not null comment 'id cia del usuario que da alta la tarjeta',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'fecha en modificaciÃ³n del registro',
    idCiaUsuarioModi int(4)                              null comment 'id cia del usuario que modifico la tarjeta',
    constraint idCiaEmpleado
        unique (idCiaEmpleado),
    constraint idUsuario
        unique (idUsuario),
    constraint fk_ac_tarjetas_em_empleados_usuario
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ac_tarjetas_em_empleados_usuario_alta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ac_tarjetas_em_empleados_usuario_modi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
);

create definer = intranet@`%` trigger ac_tarjetas_after_delete
    after delete
    on AC_TARJETAS
    for each row
BEGIN
    INSERT INTO AC_TARJETAS_H
    SET tarjeta=OLD.tarjeta,
        idCiaEmpleado = OLD.idCiaEmpleado,
        idUsuario = OLD.idUsuario,
        tipoTarjeta = OLD.tipoTarjeta,
        descripcion=OLD.descripcion,
        procedencia=OLD.procedencia,
        accesoCPD=OLD.accesoCPD,
        accesoAlmacen=OLD.accesoAlmacen,
        fechaAltaTarjeta=OLD.fechaAltaTarjeta,
        fechaBajaTarjeta=OLD.fechaBajaTarjeta,
        fechaAlta = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBorrado = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger ac_tarjetas_after_insert
    after insert
    on AC_TARJETAS
    for each row
BEGIN
    INSERT INTO AC_TARJETAS_H
    SET tarjeta=NEW.tarjeta,
        idCiaEmpleado = NEW.idCiaEmpleado,
        idUsuario = NEW.idUsuario,
        tipoTarjeta = NEW.tipoTarjeta,
        descripcion=NEW.descripcion,
        procedencia=NEW.procedencia,
        accesoCPD=NEW.accesoCPD,
        accesoAlmacen=NEW.accesoAlmacen,
        fechaAltaTarjeta=NEW.fechaAltaTarjeta,
        fechaBajaTarjeta=NEW.fechaBajaTarjeta,
        fechaAlta = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger ac_tarjetas_before_insert
    before insert
    on AC_TARJETAS
    for each row
BEGIN
    DECLARE id int;
    SELECT MAX(idUsuario)
    FROM `AC_TARJETAS`
    INTO id;

    IF NEW.idCiaEmpleado IS NULL AND NEW.idUsuario IS NULL THEN
        SET NEW.idUsuario = (id + 1);
    END IF;
END;

create definer = intranet@`%` trigger ac_tarjetas_before_update
    before update
    on AC_TARJETAS
    for each row
BEGIN

    BEGIN
        SET NEW.fechaModi = CURRENT_TIMESTAMP();
        INSERT INTO AC_TARJETAS_H
        SET tarjeta=OLD.tarjeta,
            idCiaEmpleado = OLD.idCiaEmpleado,
            idUsuario = OLD.idUsuario,
            tipoTarjeta = OLD.tipoTarjeta,
            descripcion=OLD.descripcion,
            procedencia=OLD.procedencia,
            accesoCPD=OLD.accesoCPD,
            accesoAlmacen=OLD.accesoAlmacen,
            fechaAltaTarjeta=OLD.fechaAltaTarjeta,
            fechaBajaTarjeta=OLD.fechaBajaTarjeta,
            fechaAlta = OLD.fechaAlta,
            idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
            fechaModi= CURRENT_TIMESTAMP(),
            idCiaUsuarioModi = NEW.idCiaUsuarioModi;
    END;
END;

create table AC_USUARIOS_EXTERNOS
(
    idUsuario        int auto_increment comment 'CÃ³digo del usuario'
        primary key,
    descripcion      varchar(50)                           null comment 'DescripciÃ³n',
    tarjeta          varchar(45)                           not null comment 'NÃºmero de Tarjeta',
    tipo             varchar(45)                           null comment 'Tipo de Tarjeta',
    procedencia      varchar(15) default 'Madrid'          null,
    fechaAlta        timestamp   default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int                                   not null comment 'Usuario Alta',
    fechaModi        timestamp                             null comment 'Fecha de la Ãºltima modificaciÃ³n del registro',
    idCiaUsuarioModi int                                   null comment 'idCia del Ãºltimo usuario que modificÃ³ el registro',
    fechaBaja        timestamp                             null comment 'Fecha de baja',
    idCiaUsuarioBaja int                                   null comment 'idCia del usuario que dio de baja el registro',
    constraint unique_tarjeta
        unique (tarjeta),
    constraint fk_ac_usuarios_externos_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ac_usuarios_externos_em_empleados_idCiaUsuarioBaja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ac_usuarios_externos_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que contiene la informaciÃ³n de los usuarios externos' collate = utf8_bin;

create table AC_FICHAJES_EXTERNOS
(
    idFichajeExterno int auto_increment comment 'Id auto-incremental de la tabla fichaje externo'
        primary key,
    idUsuario        int                                 not null comment 'Id del usuario externo',
    tipoFichaje      int(2)                              not null comment 'Tipo de fichaje que ha realizado (0 - CONEXIÃ“N | 1 - DESCONEXIÃ“N | 2 - PAUSA)',
    tarjeta          varchar(20)                         not null comment 'Tarjeta de fichaje asociada',
    idProcedencia    int(2)                              not null comment 'Procedencia del fichaje (0 - ONLINE | 1 - MADRID | 2 - CUENCA | 3 - ALMACEN | 4 - CPD)',
    horaFichaje      timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'Hora del fichaje externo',
    constraint fk_ac_fichajes_ext_ac_tipo_fichaje_tipoFichaje
        foreign key (tipoFichaje) references AC_TIPO_FICHAJE (tipoFichaje),
    constraint fk_ac_fichajes_ext_ac_tipo_procedencia_idProcedencia
        foreign key (idProcedencia) references AC_TIPO_PROCEDENCIA (idProcedencia),
    constraint fk_ac_fichajes_ext_ac_usuarios_externos_idUsuario
        foreign key (idUsuario) references AC_USUARIOS_EXTERNOS (idUsuario)
)
    comment 'Tabla que almacena los registros de fichaje de personas externas';

create index idx_idProcedencia
    on AC_FICHAJES_EXTERNOS (idProcedencia);

create index idx_idUsuario
    on AC_FICHAJES_EXTERNOS (idUsuario);

create index idx_tipoFichaje
    on AC_FICHAJES_EXTERNOS (tipoFichaje);

create index idx_idCiaUsuarioAlta
    on AC_USUARIOS_EXTERNOS (idCiaUsuarioAlta);

create index idx_idCiaUsuarioBaja
    on AC_USUARIOS_EXTERNOS (idCiaUsuarioBaja);

create index idx_idCiaUsuarioModi
    on AC_USUARIOS_EXTERNOS (idCiaUsuarioModi);

create definer = intranet@`%` trigger ac_usuarios_externos_after_delete
    after delete
    on AC_USUARIOS_EXTERNOS
    for each row
BEGIN
    INSERT INTO AC_USUARIOS_EXTERNOS_H
    SET idUsuario        = OLD.idUsuario,
        descripcion      = OLD.descripcion,
        tarjeta          = OLD.tarjeta,
        tipo             = OLD.tipo,
        procedencia      = OLD.procedencia,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger ac_usuarios_externos_after_insert
    after insert
    on AC_USUARIOS_EXTERNOS
    for each row
BEGIN
    INSERT INTO AC_USUARIOS_EXTERNOS_H
    SET idUsuario        = NEW.idUsuario,
        descripcion      = NEW.descripcion,
        tarjeta          = NEW.tarjeta,
        tipo             = NEW.tipo,
        procedencia      = NEW.procedencia,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger ac_usuarios_externos_before_update
    before update
    on AC_USUARIOS_EXTERNOS
    for each row
BEGIN
    IF NEW.idCiaUsuarioBaja is not null AND NEW.fechaBaja is null then
        SET NEW.fechaBaja = current_timestamp();
    END IF;

    INSERT INTO AC_USUARIOS_EXTERNOS_H
    SET idUsuario        = OLD.idUsuario,
        descripcion      = OLD.descripcion,
        tarjeta          = OLD.tarjeta,
        tipo             = OLD.tipo,
        procedencia      = OLD.procedencia,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi = NEW.idCiaUsuarioModi,
        fechaBaja        = NEW.fechaBaja,
        idCiaUsuarioBaja = NEW.idCiaUsuarioBaja;
END;

create table AL_ALARMAS
(
    idAlarma         int auto_increment comment 'Id autoincremental de la alarma'
        primary key,
    nombre           varchar(45) charset utf8            not null comment 'Nombre de la alarma',
    descripcion      varchar(150) charset utf8           not null comment 'Descripcion del evento',
    tipoAlarma       tinyint(1)                          not null comment 'Si la alarma es periodica o de evento',
    periodicidad     int                                 null comment 'Periodicidad de las alarmas periodicas',
    tipoNotificacion varchar(30) charset utf8            null comment 'Tipo de Notificacion de la alarma',
    fechaInicio      timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment 'Fecha de Incio de las alarmas periÃ³dicas',
    consulta         varchar(3000) charset utf8          null comment 'Consulta de busqueda de emepleados en la BBDD',
    columnasEmail    int                                 null comment 'Columnas del email',
    asunto           varchar(100) charset utf8           not null comment 'Asunto del correo que se envÃ­a',
    plantilla        varchar(2000) charset utf8          not null comment 'Plantilla del email de la alarma',
    estado           tinyint(1)                          not null comment 'Estado de la alarma',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta de la alrma',
    idCiaUsuarioAlta int                                 not null comment 'Id cia del usuario que dio de alta la alarma',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion de la alarma',
    idCiaUsuarioModi int                                 null comment 'Id cia del usuario que modifico la alarma',
    fechaBaja        timestamp                           null comment 'Fecha de baja de la alarma',
    idCiaUsuarioBaja int                                 null comment 'Id cia del usuario que dio de baja la alarma',
    constraint fk_al_alarmas_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_al_alarmas_em_empleados_idCiaUsuarioBaja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_al_alarmas_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
);

create index fk_al_alarmas_em_empleados_idCiaUsuarioAlta_idx
    on AL_ALARMAS (idCiaUsuarioAlta);

create index fk_al_alarmas_em_empleados_idCiaUsuarioBaja_idx
    on AL_ALARMAS (idCiaUsuarioBaja);

create index fk_al_alarmas_em_empleados_idCiaUsuarioModi_idx
    on AL_ALARMAS (idCiaUsuarioModi);

create definer = intranet@`%` trigger AL_ALARMAS_AFTER_DELETE
    after delete
    on AL_ALARMAS
    for each row
BEGIN
    INSERT INTO AL_ALARMAS_H
    SET idAlarma         = OLD.idAlarma,
        asunto           = OLD.asunto,
        columnasEmail    = OLD.columnasEmail,
        consulta         = OLD.consulta,
        descripcion      = OLD.descripcion,
        estado           = OLD.estado,
        fechaInicio      = OLD.fechaInicio,
        nombre           = OLD.nombre,
        plantilla        = OLD.plantilla,
        tipoNotificacion = OLD.tipoNotificacion,
        tipoAlarma       = OLD.tipoAlarma,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBaja        = OLD.fechaBaja,
        idCiaUsuarioBaja = OLD.idCiaUsuarioBaja,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger AL_ALARMAS_AFTER_UPDATE
    before update
    on AL_ALARMAS
    for each row
BEGIN
    BEGIN
        IF NEW.idCiaUsuarioBaja is not null AND NEW.fechaBaja is null then
            SET NEW.fechaBaja = current_timestamp();
        END IF;
    END;
    BEGIN
        INSERT INTO AL_ALARMAS_H
        SET idAlarma         = OLD.idAlarma,
            asunto           = OLD.asunto,
            columnasEmail    = OLD.columnasEmail,
            consulta         = OLD.consulta,
            descripcion      = OLD.descripcion,
            estado           = OLD.estado,
            fechaInicio      = OLD.fechaInicio,
            nombre           = OLD.nombre,
            plantilla        = OLD.plantilla,
            periodicidad     = OLD.periodicidad,
            tipoNotificacion = OLD.tipoNotificacion,
            tipoAlarma       = OLD.tipoAlarma,
            fechaAlta        = OLD.fechaAlta,
            idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
            fechaModi        = CURRENT_TIMESTAMP(),
            idCiaUsuarioModi = NEW.idCiaUsuarioModi,
            fechaBaja        = NEW.fechaBaja,
            idCiaUsuarioBaja = NEW.idCiaUsuarioBaja;
    END;
END;

create definer = intranet@`%` trigger al_alarmas_after_insert
    after insert
    on AL_ALARMAS
    for each row
BEGIN
    INSERT INTO AL_ALARMAS_H
    SET idAlarma         = NEW.idAlarma,
        asunto           = NEW.asunto,
        columnasEmail    = NEW.columnasEmail,
        consulta         = NEW.consulta,
        descripcion      = NEW.descripcion,
        estado           = NEW.estado,
        periodicidad     = NEW.periodicidad,
        fechaInicio      = NEW.fechaInicio,
        nombre           = NEW.nombre,
        plantilla        = NEW.plantilla,
        tipoNotificacion = NEW.tipoNotificacion,
        tipoAlarma       = NEW.tipoAlarma,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create table CA_TIPOS_JORNADAS
(
    idTipoJornada     int auto_increment comment 'Identificado unico del registro de tipo de jornada'
        primary key,
    nombre            varchar(30)                         not null comment 'Nombre del tipo de jornada',
    horas             decimal(4, 2)                       not null comment 'Numero de horas correspondientes a la jornada',
    periodoAplicacion year                                not null comment 'AÃ±o del calendario en el que se aplica esta jornada',
    idOficina         int                                 not null comment 'Oficina a la cual se le aplica este tipo de jornada',
    fechaAlta         timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta del registro en formato TIMESTAMP',
    idCiaUsuarioAlta  int                                 not null comment 'IdCia del usuario que dio de alta el registro',
    fechaModi         timestamp                           null on update CURRENT_TIMESTAMP comment 'Ultima fecha de modificacion del registro en formato TIMESTAMP',
    idCiaUsuarioModi  int                                 null comment 'IdCia del usuario que modifico el registro',
    constraint fk_ca_tipos_jornadas_ct_oficinas_idOficina
        foreign key (idOficina) references CT_OFICINAS (idOficina),
    constraint fk_ca_tipos_jornadas_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ca_tipos_jornadas_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que contiene los distintos tipos de jornada correspondientes a cada aÃ±o y oficina del calendario de empresa';

create table CA_CALENDARIOS
(
    idCalendario     int auto_increment comment 'Identificador unico del registro de calendario'
        primary key,
    fechaCalendario  date                                not null comment 'Fecha del calendario',
    idTipoJornada    int                                 not null comment 'Tipo de jornada a aplicar asociado al dia descrito por fechaCalendario',
    idTipoDia        int                                 null comment 'Tipo de dia a aplicar a los dias asociado al dia descrito por fechaCalendario',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta del registro en formato TIMESTAMP',
    idCiaUsuarioAlta int                                 not null comment 'IdCia del usuario que dio de alta el registro',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Ultima fecha de modificacion del registro en formato TIMESTAMP',
    idCiaUsuarioModi int                                 null comment 'IdCia del usuario que modifico el registro',
    constraint fk_ca_calendarios_ca_tipos_jornada_idTipoJornada
        foreign key (idTipoJornada) references CA_TIPOS_JORNADAS (idTipoJornada),
    constraint fk_ca_calendarios_ct_tipos_dia_idTipoDia
        foreign key (idTipoDia) references CT_TIPOS_DIA (idTipoDia),
    constraint fk_ca_calendarios_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ca_calendarios_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que almacena las fechas del calendario de empresa junto con sus diferentes tipos';

create index fk_ca_calendarios_em_empleados_idCiaUsuarioAlta_idx
    on CA_CALENDARIOS (idCiaUsuarioAlta);

create index fk_ca_calendarios_em_empleados_idCiaUsuarioModi_idx
    on CA_CALENDARIOS (idCiaUsuarioModi);

create index idx_idTipoDia
    on CA_CALENDARIOS (idTipoDia);

create index idx_idTipoJornada
    on CA_CALENDARIOS (idTipoJornada);

create definer = intranet@`%` trigger ca_calendarios_after_delete
    after delete
    on CA_CALENDARIOS
    for each row
BEGIN
    INSERT INTO `CA_CALENDARIOS_H`
    SET
        idCalendario = OLD.idCalendario,
        fechaCalendario = OLD.fechaCalendario,
        idTipoJornada = OLD.idTipoJornada,
        idTipoDia = OLD.idTipoDia,
        fechaAlta = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBorrado = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger ca_calendarios_after_insert
    after insert
    on CA_CALENDARIOS
    for each row
BEGIN
    INSERT INTO `CA_CALENDARIOS_H`
    SET
        idCalendario = NEW.idCalendario,
        fechaCalendario = NEW.fechaCalendario,
        idTipoJornada = NEW.idTipoJornada,
        idTipoDia = NEW.idTipoDia,
        fechaAlta = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger ca_calendarios_before_update
    before update
    on CA_CALENDARIOS
    for each row
BEGIN
    INSERT INTO `CA_CALENDARIOS_H`
    SET
        idCalendario = OLD.idCalendario,
        fechaCalendario = OLD.fechaCalendario,
        idTipoJornada = OLD.idTipoJornada,
        idTipoDia = OLD.idTipoDia,
        fechaAlta = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi = NEW.idCiaUsuarioModi;
END;

create index fk_ca_tipos_jornadas_em_empleados_idCiaUsuarioAlta_idx
    on CA_TIPOS_JORNADAS (idCiaUsuarioAlta);

create index fk_ca_tipos_jornadas_em_empleados_idCiaUsuarioModi_idx
    on CA_TIPOS_JORNADAS (idCiaUsuarioModi);

create index idx_idOficina
    on CA_TIPOS_JORNADAS (idOficina);

create definer = intranet@`%` trigger ca_tipos_jornadas_after_delete
    after delete
    on CA_TIPOS_JORNADAS
    for each row
BEGIN
    INSERT INTO `CA_TIPOS_JORNADAS_H`
    SET
        idTipoJornada = OLD.idTipoJornada,
        nombre = OLD.nombre,
        horas = OLD.horas,
        periodoAplicacion = OLD.periodoAplicacion,
        idOficina = OLD.idOficina,
        fechaAlta = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBorrado = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger ca_tipos_jornadas_after_insert
    after insert
    on CA_TIPOS_JORNADAS
    for each row
BEGIN
    INSERT INTO `CA_TIPOS_JORNADAS_H`
    SET
        idTipoJornada = NEW.idTipoJornada,
        nombre = NEW.nombre,
        horas = NEW.horas,
        periodoAplicacion = NEW.periodoAplicacion,
        idOficina = NEW.idOficina,
        fechaAlta = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger ca_tipos_jornadas_before_update
    before update
    on CA_TIPOS_JORNADAS
    for each row
BEGIN
    INSERT INTO `CA_TIPOS_JORNADAS_H`
    SET
        idTipoJornada = OLD.idTipoJornada,
        nombre = OLD.nombre,
        horas = OLD.horas,
        periodoAplicacion = OLD.periodoAplicacion,
        idOficina = OLD.idOficina,
        fechaAlta = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi = NEW.idCiaUsuarioModi;
END;

create table CM_DOCUMENTOS
(
    idDocumento      int(5) auto_increment comment 'Id del documento'
        primary key,
    nombre           varchar(100)                        not null comment 'Nombre del documento',
    idOficina        int(2)                              not null comment 'Id que indica la oficina en la que se puede visualizar el documento',
    url              varchar(200)                        not null comment 'url del documento',
    fechaPublicacion date                                not null comment 'fecha de publicaciÃ³n del documento',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta del registro',
    idCiaUsuarioAlta int       default 0                 not null comment 'idEmpleadoCia del usuario de alta',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificaciÃ³n del registro',
    idCiaUsuarioModi int                                 null comment 'idEmpleadoCia del usuario de modificaciÃ³n',
    constraint fk_cm_documentos_ct_oficinas_idOficina
        foreign key (idOficina) references CT_OFICINAS (idOficina),
    constraint fk_cm_documentos_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_cm_documentos_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que almacena los enlaces a los documentos que comparte RRHH';

create index idx_idCiaUsuarioAlta
    on CM_DOCUMENTOS (idCiaUsuarioAlta);

create index idx_idCiaUsuarioModi
    on CM_DOCUMENTOS (idCiaUsuarioModi);

create index idx_idOficina
    on CM_DOCUMENTOS (idOficina);

create table CM_VIDEOS
(
    idVideo          int(5) auto_increment comment 'Id del vÃ­deo'
        primary key,
    nombre           varchar(100)                        not null comment 'Nombre del vÃ­deo',
    descripcion      varchar(600)                        null comment 'DescripciÃ³n del contenido del vÃ­deo',
    url              varchar(200)                        not null comment 'url del vÃ­deo',
    fechaPublicacion date                                not null comment 'fecha de publicaciÃ³n el vÃ­deo',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta del registro',
    idCiaUsuarioAlta int       default 0                 not null comment 'idEmpleadoCia del usuario de alta',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificaciÃ³n del registro',
    idCiaUsuarioModi int                                 null comment 'idEmpleadoCia del usuario de modificaciÃ³n',
    idTipoVideo      int(2)                              null,
    constraint fk_cm_videos_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_cm_videos_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que almacena los enlaces a los vÃ­deos que comparte Comunicaciones';

create index idx_idCiaUsuarioAlta
    on CM_VIDEOS (idCiaUsuarioAlta);

create index idx_idCiaUsuarioModi
    on CM_VIDEOS (idCiaUsuarioModi);

create table CT_COMPROMISOS
(
    idCompromiso     int(5) auto_increment comment 'ID asociado al compromiso'
        primary key,
    nombre           varchar(30)                         not null comment 'Nombre del compromiso',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int                                 not null comment 'idEmpleadoCia del usuario que realiza el alta',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int                                 null comment 'idEmpleadoCia del usuario que realiza la modificaciÃ³n',
    fechaBaja        timestamp                           null comment 'Fecha de baja',
    idCiaUsuarioBaja int                                 null comment 'idEmpleadoCia del usuario que realiza la baja',
    constraint fk_ct_compromisos_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_compromisos_em_empleados_idCiaUsuarioBaja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_compromisos_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que almacena el listado de compromisos';

create index idx_idCiaUsuarioAlta
    on CT_COMPROMISOS (idCiaUsuarioAlta);

create index idx_idCiaUsuarioBaja
    on CT_COMPROMISOS (idCiaUsuarioBaja);

create index idx_idCiaUsuarioModi
    on CT_COMPROMISOS (idCiaUsuarioModi);

create definer = root@`%` trigger ct_compromisos_after_delete
    after delete
    on CT_COMPROMISOS
    for each row
BEGIN
    INSERT INTO CT_COMPROMISOS_H
    SET idCompromiso     = OLD.idCompromiso,
        nombre           = OLD.nombre,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        idCiaUsuarioBaja=OLD.idCiaUsuarioBaja,
        fechaBaja        = OLD.fechaBaja,
        fechaBorrado     = CURRENT_TIMESTAMP();

END;

create definer = root@`%` trigger ct_compromisos_after_insert
    after insert
    on CT_COMPROMISOS
    for each row
BEGIN
    INSERT INTO CT_COMPROMISOS_H
    SET idCompromiso     = NEW.idCompromiso,
        nombre           = NEW.nombre,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = root@`%` trigger ct_compromisos_before_update
    before update
    on CT_COMPROMISOS
    for each row
BEGIN
    IF NEW.idCiaUsuarioBaja is not null AND NEW.fechaBaja is null then
        SET NEW.fechaBaja = CURRENT_TIMESTAMP();
    END IF;
END;

create table CT_ESTADOS_OFERTA
(
    idEstadoOferta   int auto_increment comment 'Identificador unico del estado de la oferta'
        primary key,
    nombre           varchar(18)                         not null comment 'Nombre del estado de la oferta',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se dio de alta este estado de oferta',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que dio de alta este estado de oferta',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion del estado de oferta',
    idCiaUsuarioModi int                                 null comment 'idCia del ultimo usuario que modifico este estado de oferta',
    fechaBaja        timestamp                           null comment 'Fecha de baja del estado de oferta',
    idCiaUsuarioBaja int                                 null comment 'idCia del usuario que dio de baja este estado de oferta',
    constraint fk_ct_estados_oferta_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_estados_oferta_em_empleados_idCiaUsuarioBaja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_estados_oferta_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que contiene los estados de un proyecto';

create definer = intranet@`%` trigger ct_estados_oferta_after_delete
    after delete
    on CT_ESTADOS_OFERTA
    for each row
BEGIN
    INSERT INTO CT_ESTADOS_OFERTA_H
    SET idEstadoOferta   = OLD.idEstadoOferta,
        nombre           = OLD.nombre,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBaja        = OLD.fechaBaja,
        idCiaUsuarioBaja = OLD.idCiaUsuarioBaja,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger ct_estados_oferta_after_insert
    after insert
    on CT_ESTADOS_OFERTA
    for each row
BEGIN
    INSERT INTO CT_ESTADOS_OFERTA_H
    SET idEstadoOferta   = NEW.idEstadoOferta,
        nombre           = NEW.nombre,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger ct_estados_oferta_before_update
    before update
    on CT_ESTADOS_OFERTA
    for each row
BEGIN
    BEGIN
        IF NEW.idCiaUsuarioBaja is not null AND NEW.fechaBaja is null then
            SET NEW.fechaBaja = CURRENT_TIMESTAMP();
        END IF;
    END;
    BEGIN
        SET NEW.fechaModi = CURRENT_TIMESTAMP();
        INSERT INTO CT_ESTADOS_OFERTA_H
        SET idEstadoOferta   = OLD.idEstadoOferta,
            nombre           = OLD.nombre,
            fechaAlta        = OLD.fechaAlta,
            idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
            fechaModi= CURRENT_TIMESTAMP(),
            idCiaUsuarioModi = NEW.idCiaUsuarioModi,
            fechaBaja        = NEW.fechaBaja,
            idCiaUsuarioBaja = NEW.idCiaUsuarioBaja;
    END;
END;

create table CT_ESTADOS_PROYECTO
(
    idEstadoProyecto int(4) auto_increment comment 'Identificador del estado del proyecto'
        primary key,
    nombre           varchar(50)                         not null comment 'Nombre del estado del proyecto',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int                                 not null comment 'id del usuario que diÃ³ de alta el estado',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int                                 null comment 'id del usuario que modifica un estado',
    fechaBaja        timestamp                           null comment 'Fecha de baja',
    idCiaUsuarioBaja int                                 null comment 'id del usuario que da de baja un estado',
    constraint fk_ct_estados_proyecto_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_estados_proyecto_em_empleados_idCiaUsuarioBaja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_estados_proyecto_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que contiene los distintos estados en los que puede estar un proyecto.';

create index idx_idCiaUsuarioAlta
    on CT_ESTADOS_PROYECTO (idCiaUsuarioAlta);

create index idx_idCiaUsuarioBaja
    on CT_ESTADOS_PROYECTO (idCiaUsuarioBaja);

create index idx_idCiaUsuarioModi
    on CT_ESTADOS_PROYECTO (idCiaUsuarioModi);

create index idx_idEstadoProyecto
    on CT_ESTADOS_PROYECTO (idEstadoProyecto);

create definer = root@`%` trigger ct_estadosProyecto_after_delete
    after delete
    on CT_ESTADOS_PROYECTO
    for each row
BEGIN

    INSERT INTO CT_ESTADOS_PROYECTO_H
    SET idEstadoProyecto = OLD.idEstadoProyecto,
        nombre           = OLD.nombre,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi= OLD.idCiaUsuarioModi,
        fechaBaja        = OLD.fechaBaja,
        idCiaUsuarioBaja = OLD.idCiaUsuarioBaja,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = root@`%` trigger ct_estadosProyecto_before_update
    before update
    on CT_ESTADOS_PROYECTO
    for each row
BEGIN
    BEGIN
        IF NEW.idCiaUsuarioBaja is not null AND NEW.fechaBaja is null then
            SET NEW.fechaBaja = CURRENT_TIMESTAMP();
        END IF;
    END;
    BEGIN
        INSERT INTO CT_ESTADOS_PROYECTO_H
        SET idEstadoProyecto = OLD.idEstadoProyecto,
            nombre           = OLD.nombre,
            fechaAlta        = OLD.fechaAlta,
            idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
            fechaModi        = CURRENT_TIMESTAMP(),
            idCiaUsuarioModi = NEW.idCiaUsuarioModi,
            fechaBaja        = NEW.fechaBaja,
            idCiaUsuarioBaja = NEW.idCiaUsuarioBaja;
    END;
END;

create definer = intranet@`%` trigger ct_estados_proyecto_after_insert
    after insert
    on CT_ESTADOS_PROYECTO
    for each row
BEGIN
    INSERT INTO CT_ESTADOS_PROYECTO_H
    SET idEstadoProyecto = NEW.idEstadoProyecto,
        nombre           = NEW.nombre,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create table CT_PROBABILIDADES_VENTA
(
    idProbabilidadesVenta tinyint(2) auto_increment comment 'id de la probabilidad de ventas'
        primary key,
    probabilidad          int                                 not null comment 'probabilidad de la venta',
    fechaAlta             timestamp default CURRENT_TIMESTAMP not null comment 'fecha de alta de la probabilidad de ventas',
    idCiaUsuarioAlta      int       default 0                 not null comment 'id cia del usuario que da alta al la probabilidad de ventas',
    fechaModi             timestamp                           null on update CURRENT_TIMESTAMP comment 'fecha en modificacion de la probabilidad de venta',
    idCiaUsuarioModi      int                                 null comment 'id cia del usuario que modifico la probabilidad de ventas',
    fechaBaja             timestamp                           null comment 'facha de baja de la probabilidad de venta',
    idCiaUsuarioBaja      int                                 null comment 'id cia del usuario que da baja a la probabilidad',
    constraint fk_ct_probabilidades_venta_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_probabilidades_venta_em_empleados_idCiaUsuarioBaja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_probabilidades_venta_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
);

create index idx_idCiaUsuarioAlta
    on CT_PROBABILIDADES_VENTA (idCiaUsuarioAlta);

create index idx_idCiaUsuarioBaja
    on CT_PROBABILIDADES_VENTA (idCiaUsuarioBaja);

create index idx_idCiaUsuarioModi
    on CT_PROBABILIDADES_VENTA (idCiaUsuarioModi);

create definer = intranet@`%` trigger ct_probabilidades_venta_after_delete
    after delete
    on CT_PROBABILIDADES_VENTA
    for each row
BEGIN
    INSERT INTO CT_PROBABILIDADES_VENTA_H
    SET idProbabilidadesVenta = OLD.idProbabilidadesVenta,
        probabilidad          = OLD.probabilidad,
        fechaAlta             = OLD.fechaAlta,
        idCiaUsuarioAlta      = OLD.idCiaUsuarioAlta,
        fechaModi             = OLD.fechaModi,
        idCiaUsuarioModi      = OLD.idCiaUsuarioModi,
        fechaBaja             = OLD.fechaBaja,
        idCiaUsuarioBaja      = OLD.idCiaUsuarioBaja,
        fechaBorrado          = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger ct_probabilidades_venta_after_insert
    after insert
    on CT_PROBABILIDADES_VENTA
    for each row
BEGIN
    INSERT INTO CT_PROBABILIDADES_VENTA_H
    SET idProbabilidadesVenta = NEW.idProbabilidadesVenta,
        probabilidad          = NEW.probabilidad,
        fechaAlta             = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta      = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger ct_probabilidades_venta_before_update
    before update
    on CT_PROBABILIDADES_VENTA
    for each row
BEGIN
    IF NEW.idCiaUsuarioBaja is not null AND NEW.fechaBaja is null then
        SET NEW.fechaBaja = current_timestamp();
    END IF;

    INSERT INTO CT_PROBABILIDADES_VENTA_H
    SET idProbabilidadesVenta = OLD.idProbabilidadesVenta,
        probabilidad          = OLD.probabilidad,
        fechaAlta             = OLD.fechaAlta,
        idCiaUsuarioAlta      = OLD.idCiaUsuarioAlta,
        fechaModi             = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi      = NEW.idCiaUsuarioModi,
        fechaBaja             = NEW.fechaBaja,
        idCiaUsuarioBaja      = NEW.idCiaUsuarioBaja;
END;

alter table CT_PUESTOS
    add constraint fk_ct_puestos_em_empleados_idCiaEmpleadoModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado);

alter table CT_PUESTOS
    add constraint fk_ct_puestos_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado);

alter table CT_PUESTOS
    add constraint fk_ct_puestos_em_empleados_idCiaUsuarioBaja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado);

create table CT_SECTORES
(
    idSector         int(5) auto_increment comment 'id del sector'
        primary key,
    nombre           varchar(50)                         null comment 'Nombre del sector',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que ha dado de alta el sector',
    fechaModi        timestamp                           null comment 'Fecha de modificacion',
    idCiaUsuarioModi int                                 null comment 'idCia del usuario que ha modificado el sector',
    fechaBaja        timestamp                           null comment 'Fecha de baja',
    idCiaUsuarioBaja int                                 null,
    constraint fk_ct_sectores_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_sectores_em_empleados_idCiaUsuarioBaja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_sectores_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que contiene los distintos tipos de sectores a los que puede pertenecer una empresa';

create table CO_COMPANIA
(
    idCompania       int auto_increment
        primary key,
    nombre           varchar(100)                        not null,
    cif              varchar(9)                          null,
    direccion        varchar(100)                        null,
    localidad        varchar(30)                         null,
    codigoPostal     varchar(5)                          null,
    provincia        int                                 null,
    pais             int                                 null,
    telefono1        varchar(12)                         null,
    telefono2        varchar(12)                         null,
    fax              varchar(12)                         null,
    web              varchar(100)                        null,
    idSector         int                                 null,
    idCiaUsuarioAlta int                                 not null,
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null,
    fechaModi        timestamp                           null,
    idCiaUsuarioModi int                                 null,
    fechaBaja        timestamp                           null,
    idCiaUsuarioBaja int                                 null,
    constraint fk_co_compania_ct_sectores_idSector
        foreign key (idSector) references CT_SECTORES (idSector)
);

create index idx_idCiaUsuarioAlta
    on CT_SECTORES (idCiaUsuarioAlta);

create index idx_idCiaUsuarioBaja
    on CT_SECTORES (idCiaUsuarioBaja);

create index idx_idCiaUsuarioModi
    on CT_SECTORES (idCiaUsuarioModi);

create definer = root@`%` trigger ct_sectores_after_delete
    after delete
    on CT_SECTORES
    for each row
BEGIN
    INSERT INTO CT_SECTORES_H
    SET idSector         = OLD.idSector,
        nombre           = OLD.nombre,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBaja        = OLD.fechaBaja,
        idCiaUsuarioBaja = OLD.idCiaUsuarioBaja,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = root@`%` trigger ct_sectores_after_insert
    after insert
    on CT_SECTORES
    for each row
BEGIN
    INSERT INTO CT_SECTORES_H
    SET idSector         = NEW.idSector,
        nombre           = NEW.nombre,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = root@`%` trigger ct_sectores_before_update
    before update
    on CT_SECTORES
    for each row
BEGIN
    SET NEW.fechaModi = CURRENT_TIMESTAMP();
    INSERT INTO CT_SECTORES_H
    SET idSector         = OLD.idSector,
        nombre           = OLD.nombre,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi = NEW.idCiaUsuarioModi,
        fechaBaja        = NEW.fechaBaja,
        idCiaUsuarioBaja = NEW.idCiaUsuarioBaja;
END;

create table CT_TIPOS_CLIENTE
(
    idTipoCliente    int(5) auto_increment
        primary key,
    nombre           varchar(50)                         not null comment 'DescripciÃ³n del tipo de empresa',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int(5)                              not null,
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int(5)                              null,
    fechaBaja        timestamp                           null comment 'Fecha de baja',
    idCiaUsuarioBaja int(5)                              null,
    constraint fk_ct_tipos_cliente_em_empleados_alta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_tipos_cliente_em_empleados_baja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_tipos_cliente_em_empleados_modi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que contiene los distintos tipos de cliente';

create table CL_CLIENTES
(
    idCliente           int auto_increment comment 'Identificador del Cliente'
        primary key,
    nombre              varchar(100)                        not null comment 'Nombre del Ciente',
    cif                 varchar(9)                          null comment 'CIF (Codigo de Identificacion Fiscal)',
    direccion           varchar(100)                        null comment 'DirecciÃ³n donde se localiza el cliente',
    localidad           varchar(30)                         null comment 'Nombre de la localidad donde se ubica el cliente',
    codigoPostal        varchar(5)                          null comment 'CÃ³digo postal  del cliente compuesto normalmente por caracteres numericos, el formato y la longitud del codigo postal varia en cada pais',
    provincia           int                                 null comment 'Provincia donde se ubica el cliente',
    pais                int                                 null comment 'PaÃ­s donde se ubica el cliente',
    telefono1           varchar(13)                         null comment 'Primer telÃ©fono de contacto compuesto por carateres numericos, puede ir precedido por un ''+''',
    telefono2           varchar(13)                         null comment 'Segundo telÃ©fono de contacto compuesto por carateres numericos, puede ir precedido por un ''+''',
    web                 varchar(100)                        null comment 'Pagina web del cliente',
    idTipoCliente       int                                 null comment 'Identificador del tipo de empresa',
    idSector            int                                 null comment 'Identificador del sector',
    idCiaEmpleadoTamSdm int                                 null comment 'idCia del empleado que esta asignado a este cliente como TAM (Tecnical Account Manager) y SDM (Service Delivery Manager)',
    exCliente           tinyint(1)                          null comment 'Indica si el cliente es(true) o no es(false) un excliente',
    fechaAlta           timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta el cliente',
    idCiaUsuarioAlta    int       default 0                 not null comment 'idCia el usuario que dio de alta este cliente',
    fechaModi           timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de la ultima modificacion del registro del cliente',
    idCiaUsuarioModi    int                                 null comment 'idCia del ultimo usuario que modifico el registro del cliente',
    constraint fk_cl_clientes_ct_sectores_idSector
        foreign key (idSector) references CT_SECTORES (idSector),
    constraint fk_cl_clientes_ct_tipos_cliente_idTipoCliente
        foreign key (idTipoCliente) references CT_TIPOS_CLIENTE (idTipoCliente),
    constraint fk_cl_clientes_em_empleados_idCiaEmpleadoTamSdm
        foreign key (idCiaEmpleadoTamSdm) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_cl_clientes_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_cl_clientes_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_clt_clientes_pais
        foreign key (pais) references CT_PAISES (idPais),
    constraint fk_clt_clientes_provincia
        foreign key (provincia) references CT_PROVINCIAS (idProvincia)
)
    comment 'Tabla que contiene el directorio de empresas de la compaÃ±Ã­a';

create index fk_cl_clientes_em_empleados_idCiaEmpleadoTamSdm_idx
    on CL_CLIENTES (idCiaEmpleadoTamSdm);

create index fk_cl_clientes_em_empleados_idCiaUsuarioAlta_idx
    on CL_CLIENTES (idCiaUsuarioAlta);

create index fk_cl_clientes_em_empleados_idCiaUsuarioModi_idx
    on CL_CLIENTES (idCiaUsuarioModi);

create index idx_ct_provincias
    on CL_CLIENTES (provincia);

create index idx_idSector
    on CL_CLIENTES (idSector);

create index idx_idTipoCliente
    on CL_CLIENTES (idTipoCliente);

create index idx_pais
    on CL_CLIENTES (pais);

create definer = root@`%` trigger cl_clientes_after_delete
    after delete
    on CL_CLIENTES
    for each row
BEGIN
    INSERT INTO CL_CLIENTES_H
    SET idCliente           = OLD.idCliente,
        nombre              = OLD.nombre,
        cif                 = OLD.cif,
        direccion           = OLD.direccion,
        localidad           = OLD.localidad,
        codigoPostal        = OLD.codigoPostal,
        provincia           = OLD.provincia,
        pais                = OLD.pais,
        telefono1           = OLD.telefono1,
        telefono2           = OLD.telefono2,
        web                 = OLD.web,
        idTipoCliente       = OLD.idTipoCliente,
        idSector            = OLD.idSector,
        idCiaEmpleadoTamSdm = OLD.idCiaEmpleadoTamSdm,
        exCliente           = OLD.exCliente,
        fechaAlta           = OLD.fechaAlta,
        idCiaUsuarioAlta    = OLD.idCiaUsuarioAlta,
        fechaModi           = OLD.fechaModi,
        idCiaUsuarioModi    = OLD.idCiaUsuarioModi,
        fechaBorrado        = CURRENT_TIMESTAMP();
END;

create definer = root@`%` trigger cl_clientes_after_insert
    after insert
    on CL_CLIENTES
    for each row
BEGIN
    INSERT INTO CL_CLIENTES_H
    SET idCliente           = NEW.idCliente,
        nombre              = NEW.nombre,
        cif                 = NEW.cif,
        direccion           = NEW.direccion,
        localidad           = NEW.localidad,
        codigoPostal        = NEW.codigoPostal,
        provincia           = NEW.provincia,
        pais                = NEW.pais,
        telefono1           = NEW.telefono1,
        telefono2           = NEW.telefono2,
        web                 = NEW.web,
        idTipoCliente       = NEW.idTipoCliente,
        idSector            = NEW.idSector,
        idCiaEmpleadoTamSdm = NEW.idCiaEmpleadoTamSdm,
        exCliente           = NEW.exCliente,
        fechaAlta           = NEW.fechaAlta,
        idCiaUsuarioAlta    = NEW.idCiaUsuarioAlta;
END;

create definer = root@`%` trigger cl_clientes_before_update
    before update
    on CL_CLIENTES
    for each row
BEGIN

    INSERT INTO CL_CLIENTES_H
    SET idCliente           = OLD.idCliente,
        nombre              = OLD.nombre,
        cif                 = OLD.cif,
        direccion           = OLD.direccion,
        localidad           = OLD.localidad,
        codigoPostal        = OLD.codigoPostal,
        provincia           = OLD.provincia,
        pais                = OLD.pais,
        telefono1           = OLD.telefono1,
        telefono2           = OLD.telefono2,
        web                 = OLD.web,
        idTipoCliente       = OLD.idTipoCliente,
        idSector            = OLD.idSector,
        idCiaEmpleadoTamSdm = OLD.idCiaEmpleadoTamSdm,
        exCliente           = OLD.exCliente,
        fechaAlta           = OLD.fechaAlta,
        idCiaUsuarioAlta    = OLD.idCiaUsuarioAlta,
        fechaModi           = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi    = NEW.idCiaUsuarioModi;
END;

create table CT_CONTACTOS
(
    idContacto       int auto_increment comment 'ID asociado al contacto'
        primary key,
    nombre           varchar(30)                         not null comment 'Nombre',
    primerApellido   varchar(40)                         null comment 'Primer apellido',
    segundoApellido  varchar(40)                         null comment 'Segundo apellido',
    email            varchar(40)                         null comment 'email de contacto',
    departamento     varchar(25)                         null comment 'Departamento al que pertenece en la empresa o instituciÃ³n',
    telefono1        varchar(12)                         null comment 'Primer telÃ©fono de contacto',
    telefono2        varchar(12)                         null comment 'Segundo telÃ©fono de contacto',
    cargo            varchar(100)                        null comment 'Cargo o puesto que ocupa en la empresa o instituciÃ³n',
    direccion        varchar(40)                         null comment 'DirecciÃ³n',
    localidad        varchar(30)                         null comment 'Localidad',
    idProvincia      int                                 null comment 'Provincia donde se ubica el cliente',
    idPais           int                                 null comment 'PaÃ­s donde se ubica el cliente',
    codigoPostal     varchar(5)                          null comment 'CÃ³digo postal',
    idCliente        int(5)                              null comment 'Identificador de la empresa',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que da de alta el registro',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int                                 null comment 'idCia del usuario que ha hecho la Ãºltima modificaciÃ³n',
    constraint fk_ct_contactos_clt_clientes
        foreign key (idCliente) references CL_CLIENTES (idCliente),
    constraint fk_ct_contactos_ct_paises
        foreign key (idPais) references CT_PAISES (idPais),
    constraint fk_ct_contactos_ct_provincias
        foreign key (idProvincia) references CT_PROVINCIAS (idProvincia),
    constraint fk_ct_contactos_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_contactos_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que contiene informaciÃ³n de personas de contacto asociadas a los proyectos';

create index fk_ct_contactos_em_empleados_idCiaUsuarioAlta_idx
    on CT_CONTACTOS (idCiaUsuarioAlta);

create index fk_ct_contactos_em_empleados_idCiaUsuarioModi_idx
    on CT_CONTACTOS (idCiaUsuarioModi);

create index idx_idCliente
    on CT_CONTACTOS (idCliente);

create index idx_idPais
    on CT_CONTACTOS (idPais);

create index idx_idProvincia
    on CT_CONTACTOS (idProvincia);

create index fk_ct_tipos_cliente_em_empleados_alta_idx
    on CT_TIPOS_CLIENTE (idCiaUsuarioAlta);

create index fk_ct_tipos_cliente_em_empleados_baja_idx
    on CT_TIPOS_CLIENTE (idCiaUsuarioBaja);

create index fk_ct_tipos_cliente_em_empleados_modi_idx
    on CT_TIPOS_CLIENTE (idCiaUsuarioModi);

create definer = root@`%` trigger ct_tipos_cliente_after_delete
    after delete
    on CT_TIPOS_CLIENTE
    for each row
BEGIN
    INSERT INTO CT_TIPOS_CLIENTE_H
    SET idTipoCliente    = OLD.idTipoCliente,
        nombre           = OLD.nombre,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        idCiaUsuarioBaja=OLD.idCiaUsuarioBaja,
        fechaBaja        = OLD.fechaBaja,
        fechaBorrado     = CURRENT_TIMESTAMP();

END;

create definer = root@`%` trigger ct_tipos_cliente_after_insert
    after insert
    on CT_TIPOS_CLIENTE
    for each row
BEGIN
    INSERT INTO CT_TIPOS_CLIENTE_H
    SET idTipoCliente    = NEW.idTipoCliente,
        nombre           = NEW.nombre,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = root@`%` trigger ct_tipos_cliente_before_update
    before update
    on CT_TIPOS_CLIENTE
    for each row
BEGIN
    BEGIN
        IF NEW.idCiaUsuarioBaja is not null AND NEW.fechaBaja is null then
            SET NEW.fechaBaja = current_timestamp();
        END IF;
    END;
    BEGIN
        INSERT INTO CT_TIPOS_CLIENTE_H
        SET idTipoCliente    = OLD.idTipoCliente,
            nombre           = OLD.nombre,
            fechaAlta        = OLD.fechaAlta,
            idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
            fechaModi        = CURRENT_TIMESTAMP(),
            idCiaUsuarioModi = NEW.idCiaUsuarioModi,
            fechaBaja        = NEW.fechaBaja,
            idCiaUsuarioBaja = NEW.idCiaUsuarioBaja;
    END;
END;

create table CT_TIPOS_DESARROLLO
(
    idTipoDesarrollo int(2) auto_increment comment 'Identificador unico del tipo de desarrollo'
        primary key,
    nombre           varchar(50)                         not null comment 'Nombre del tipo de desarrollo',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta un tipo desarrollo',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que da de alta el tipo de darrollo',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se modifica un tipo de desarrollo',
    idCiaUsuarioModi int                                 null comment 'idCia del usuario que modifica un tipo de darrollo',
    fechaBaja        timestamp                           null comment 'Fecha en la que se da de baja un tipo de desarrollo',
    idCiaUsuarioBaja int                                 null comment 'idCia del usuario que da de baja un tipo de darrollo',
    constraint fk_ct_tipos_desarrollo_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_tipos_desarrollo_em_empleados_idCiaUsuarioBaja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_tipos_desarrollo_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que almacena los tipos de desarrollo de un proyecto';

create index idx_idCiaUsuarioAlta
    on CT_TIPOS_DESARROLLO (idCiaUsuarioAlta);

create index idx_idCiaUsuarioBaja
    on CT_TIPOS_DESARROLLO (idCiaUsuarioBaja);

create index idx_idCiaUsuarioModi
    on CT_TIPOS_DESARROLLO (idCiaUsuarioModi);

create definer = intranet@`%` trigger ct_tipos_desarrollo_after_delete
    after delete
    on CT_TIPOS_DESARROLLO
    for each row
BEGIN
    INSERT INTO CT_TIPOS_DESARROLLO_H
    SET idTipoDesarrollo = OLD.idTipoDesarrollo,
        nombre           = OLD.nombre,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBaja        = OLD.fechaBaja,
        idCiaUsuarioBaja = OLD.idCiaUsuarioBaja,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger ct_tipos_desarrollo_after_insert
    after insert
    on CT_TIPOS_DESARROLLO
    for each row
BEGIN
    INSERT INTO CT_TIPOS_DESARROLLO_H
    SET idTipoDesarrollo = NEW.idTipoDesarrollo,
        nombre           = NEW.nombre,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger ct_tipos_desarrollo_before_update
    before update
    on CT_TIPOS_DESARROLLO
    for each row
BEGIN

    BEGIN
        IF NEW.idCiaUsuarioBaja is not null AND NEW.fechaBaja is null then
            SET NEW.fechaBaja = CURRENT_TIMESTAMP();
        END IF;
    END;
    BEGIN
        SET NEW.fechaModi = CURRENT_TIMESTAMP();
        INSERT INTO CT_TIPOS_DESARROLLO_H
        SET idTipoDesarrollo = OLD.idTipoDesarrollo,
            nombre           = OLD.nombre,
            fechaAlta        = OLD.fechaAlta,
            idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
            fechaModi= CURRENT_TIMESTAMP(),
            idCiaUsuarioModi = NEW.idCiaUsuarioModi,
            fechaBaja        = NEW.fechaBaja,
            idCiaUsuarioBaja = NEW.idCiaUsuarioBaja;
    END;
END;

create table CT_TRANSICION_ESTADOS_PROYECTO
(
    idEstadoProyecto          int(2) not null comment 'id del estado actual del proyecto',
    idSiguienteEstadoProyecto int(2) not null comment 'id correspondiente al siguiente estado al que puede pasar el proyecto',
    primary key (idEstadoProyecto, idSiguienteEstadoProyecto),
    constraint fk_pr_transicion_estados_proyecto_ct_estados_proyecto
        foreign key (idSiguienteEstadoProyecto) references CT_ESTADOS_PROYECTO (idEstadoProyecto),
    constraint fk_pr_transicion_estados_proyecto_siguiente_ct_estados_proyecto
        foreign key (idEstadoProyecto) references CT_ESTADOS_PROYECTO (idEstadoProyecto)
)
    comment 'Tabla que almacena la trasicion de los estados de los proyectos, indicando para cada caso el siguiente estado correspondiente';

create index fk_pr_transicion_estados_proyecto_ct_estados_proyecto_idx
    on CT_TRANSICION_ESTADOS_PROYECTO (idSiguienteEstadoProyecto);

create table CT_UNIDADES_EJECUCION
(
    idUnidadEjecucion int(5) auto_increment comment 'ID asociado a la unidad de ejecuciÃ³n'
        primary key,
    nombre            varchar(60)                         not null comment 'Nombre de la unidad de ejecuciÃ³n',
    idCiaDirector     int                                 not null comment 'idEmpleadoCia del director de la unidad de ejecuciÃ³n',
    idCiaPM           int                                 null comment 'idEmpleadoCia asociado al product manager de la unidad de ejecuciÃ³n',
    fechaAlta         timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta el registro',
    idCiaUsuarioAlta  int                                 not null comment 'idEmpleadoCia del usuario que da de alta el registro ',
    fechaModi         timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se hace alguna modificaciÃ³n',
    idCiaUsuarioModi  int                                 null comment 'idEmpleadoCia del usuario que realiza la modificaciÃ³n',
    fechaBaja         timestamp                           null comment 'Fecha en la que se da de baja el registro',
    idCiaUsuarioBaja  int                                 null comment 'idEmpleadoCia del usuario que realiza la baja',
    constraint fk_ct_unidades_ejecucion_em_empleados_idCiaDirector
        foreign key (idCiaDirector) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_unidades_ejecucion_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_unidades_ejecucion_em_empleados_idCiaUsuarioBaja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_unidades_ejecucion_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que almacena las unidades de ejecuciÃ³n de un proyecto y su director/PM responsable';

create definer = intranet@`%` trigger ct_unidades_ejecucion_after_delete
    after delete
    on CT_UNIDADES_EJECUCION
    for each row
BEGIN
    INSERT INTO `CT_UNIDADES_EJECUCION_H`
    SET idUnidadEjecucion = OLD.idUnidadEjecucion,
        nombre            = OLD.nombre,
        idCiaDirector     = OLD.idCiaDirector,
        idCiaPM           = OLD.idCiaPM,
        fechaAlta         = OLD.fechaAlta,
        idCiaUsuarioAlta  = OLD.idCiaUsuarioAlta,
        fechaModi         = OLD.fechaModi,
        idCiaUsuarioModi  = OLD.idCiaUsuarioModi,
        fechaBaja         = OLD.fechaBaja,
        idCiaUsuarioBaja  = OLD.idCiaUsuarioBaja,
        fechaBorrado      = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger ct_unidades_ejecucion_after_insert
    after insert
    on CT_UNIDADES_EJECUCION
    for each row
BEGIN
    INSERT INTO `CT_UNIDADES_EJECUCION_H`
    SET idUnidadEjecucion = NEW.idUnidadEjecucion,
        nombre            = NEW.nombre,
        idCiaDirector     = NEW.idCiaDirector,
        idCiaPM           = NEW.idCiaPM,
        fechaAlta         = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta  = NEW.idCiaUsuarioAlta,
        fechaModi         = NEW.fechaModi,
        idCiaUsuarioModi  = NEW.idCiaUsuarioModi,
        fechaBaja         = NEW.fechaBaja,
        idCiaUsuarioBaja  = NEW.idCiaUsuarioBaja;
END;

create definer = intranet@`%` trigger ct_unidades_ejecucion_before_update
    before update
    on CT_UNIDADES_EJECUCION
    for each row
BEGIN
    BEGIN
        IF NEW.idCiaUsuarioBaja is not null AND NEW.fechaBaja is null then
            SET NEW.fechaBaja = current_timestamp();
        END IF;
    END;
    BEGIN
        INSERT INTO `CT_UNIDADES_EJECUCION_H`
        SET idUnidadEjecucion = OLD.idUnidadEjecucion,
            nombre            = OLD.nombre,
            idCiaDirector     = OLD.idCiaDirector,
            idCiaPM           = OLD.idCiaPM,
            fechaAlta         = OLD.fechaAlta,
            idCiaUsuarioAlta  = OLD.idCiaUsuarioAlta,
            fechaModi         = CURRENT_TIMESTAMP(),
            idCiaUsuarioModi  = NEW.idCiaUsuarioModi,
            fechaBaja         = NEW.fechaBaja,
            idCiaUsuarioBaja  = NEW.idCiaUsuarioBaja;
    END;
END;

create table CT_VALORES
(
    idValor          int(3) auto_increment comment 'Identificador del valor'
        primary key,
    tipo             int(4)                              not null comment 'Tipo del valor, establece el tipo de dato que se almacena y para el mismo tipo tendremos una posible lista clave -valor',
    descripcion      varchar(60)                         not null comment 'DescripciÃ³n que nos indica lo que se estÃ¡ guardando en el campo valor',
    clave            varchar(60)                         not null comment 'Clave sobre la que se aplica el valor segÃºn la descripciÃ³n',
    valor            int(10)                             not null comment 'Valor que toma dicho registro en base a la descripciÃ³n y su clave',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que ha dado de alta el registro',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioModi int                                 null comment 'Id CIA del usuario que modifica el valor',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion del registro',
    constraint fk_ct_valores_em_empleados_idCiaEmpleadoModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ct_valores_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que contiene los distintos tipos de valores de la empresa';

create index idx_idCiaUsuarioAlta
    on CT_VALORES (idCiaUsuarioAlta);

create index idx_idCiaUsuarioModi
    on CT_VALORES (idCiaUsuarioModi);

create index idx_idValor
    on CT_VALORES (idValor);

create definer = intranet@`%` trigger ct_valores_after_delete
    after delete
    on CT_VALORES
    for each row
BEGIN
    INSERT INTO `CT_VALORES_H`
    SET idValor          = OLD.idValor,
        descripcion      = OLD.descripcion,
        tipo             = OLD.tipo,
        clave            = OLD.clave,
        valor            = OLD.valor,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger ct_valores_after_insert
    after insert
    on CT_VALORES
    for each row
BEGIN
    INSERT INTO `CT_VALORES_H`
    SET idValor          = NEW.idValor,
        descripcion      = NEW.descripcion,
        tipo             = NEW.tipo,
        clave            = NEW.clave,
        valor            = NEW.valor,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger ct_valores_before_update
    before update
    on CT_VALORES
    for each row
BEGIN
    BEGIN
        INSERT INTO `CT_VALORES_H`
        SET idValor          = OLD.idValor,
            descripcion      = OLD.descripcion,
            tipo             = OLD.tipo,
            clave            = OLD.clave,
            valor            = OLD.valor,
            fechaAlta        = OLD.fechaAlta,
            idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
            fechaModi        = CURRENT_TIMESTAMP(),
            idCiaUsuarioModi = NEW.idCiaUsuarioModi;
    END;
END;

create table EM_DATOS_SESION
(
    idInicioSesion        int auto_increment comment 'id de la tabla'
        primary key,
    idCiaEmpleado         int                                 not null comment 'id cia del usuario',
    ultimoInicioSesion    timestamp default CURRENT_TIMESTAMP not null comment 'fecha de Ãºltimo inicio de sesion',
    anteriorInicioSesion  timestamp                           null comment 'fecha de anterior al Ãºltimo incio de sesion',
    habilitada            int(1)    default 1                 null,
    iniciosSesionFallidos int(2)    default 0                 null,
    fechaDesbloqueo       timestamp default CURRENT_TIMESTAMP not null,
    constraint idCiaEmpleado
        unique (idCiaEmpleado),
    constraint fk_em_datos_sesion_em_empleados_usuario
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que recoge los inicios de sesiÃ³n de los usuarios de la empresa.';

create index idx_idCiaEmpleado
    on EM_DATOS_SESION (idCiaEmpleado);

create table EM_DOMICILIOS_EMPLEADO
(
    idDomicilio      int auto_increment comment 'id de la tabla'
        primary key,
    idCiaEmpleado    int                                 null comment 'id cia del usuario al que pertenece el domicilio',
    idPais           int                                 not null comment 'Id con relacion a CT_PAISES con el paÃ­s en el que se encuentra el domicilio',
    idProvincia      int                                 null comment 'Id con relaciÃ³n a la tabla CT_PROVINCIAS con la provincia especificada',
    localidad        varchar(50)                         not null comment 'localidad en la que se encuentra el domicilio',
    codigoPostal     varchar(32)                         not null comment 'cÃ³digo postal del domicilio',
    direccion        varchar(100)                        not null comment 'direcciÃ³n del domicilio',
    fechaInicio      date                                null comment 'fecha de inicio de la estancia',
    fechaFin         date                                null comment 'fecha de fin de la estancia',
    idTipoDomicilio  tinyint                             not null comment 'id del tipo de domicilio',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'fecha de alta del registro',
    idCiaUsuarioAlta int                                 not null comment 'id cia del usuario que da alta el registro',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'fecha en modificaciÃ³n del registro',
    idCiaUsuarioModi int                                 null comment 'id cia del usuario que modifico el registro',
    constraint fk_em_domicilios_empleado_ct_paises_pais
        foreign key (idPais) references CT_PAISES (idPais),
    constraint fk_em_domicilios_empleado_ct_provincias_provincia
        foreign key (idProvincia) references CT_PROVINCIAS (idProvincia),
    constraint fk_em_domicilios_empleado_ct_tipos_domicilio
        foreign key (idTipoDomicilio) references CT_TIPOS_DOMICILIO (idTipoDomicilio),
    constraint fk_em_domicilios_empleado_em_empleados_usuario
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_em_domicilios_empleado_em_empleados_usuario_alta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_em_domicilios_empleado_em_empleados_usuario_modi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
);

create index idCiaEmpleado_idx
    on EM_DOMICILIOS_EMPLEADO (idCiaEmpleado);

create index idCiaUsuarioAlta_idx
    on EM_DOMICILIOS_EMPLEADO (idCiaUsuarioAlta);

create index idCiaUsuarioModi_idx
    on EM_DOMICILIOS_EMPLEADO (idCiaUsuarioModi);

create index idPais_idx
    on EM_DOMICILIOS_EMPLEADO (idPais);

create index idProvincia_idx
    on EM_DOMICILIOS_EMPLEADO (idProvincia);

create index idTipoDomicilio_idx
    on EM_DOMICILIOS_EMPLEADO (idTipoDomicilio);

create definer = intranet@`%` trigger em_domicilios_empleado_after_insert
    after insert
    on EM_DOMICILIOS_EMPLEADO
    for each row
BEGIN
    INSERT INTO EM_DOMICILIOS_EMPLEADO_H
    SET idDomicilio      = NEW.idDomicilio,
        idCiaEmpleado    = NEW.idCiaEmpleado,
        idPais           = NEW.idPais,
        idProvincia=NEW.idProvincia,
        localidad=NEW.localidad,
        codigoPostal=NEW.codigoPostal,
        direccion=NEW.direccion,
        fechaInicio=NEW.fechaInicio,
        fechaFin=NEW.fechaFin,
        idTipoDomicilio=NEW.idTipoDomicilio,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger em_domicilios_empleado_before_update
    before update
    on EM_DOMICILIOS_EMPLEADO
    for each row
BEGIN

    BEGIN
        SET NEW.fechaModi = CURRENT_TIMESTAMP();
        INSERT INTO EM_DOMICILIOS_EMPLEADO_H
        SET idDomicilio      = OLD.idDomicilio,
            idCiaEmpleado    = OLD.idCiaEmpleado,
            idPais           = OLD.idPais,
            idProvincia=OLD.idProvincia,
            localidad=OLD.localidad,
            codigoPostal=OLD.codigoPostal,
            direccion=OLD.direccion,
            fechaInicio=OLD.fechaInicio,
            fechaFin=OLD.fechaFin,
            idTipoDomicilio=OLD.idTipoDomicilio,
            fechaAlta        = OLD.fechaAlta,
            idCiaUsuarioAlta = NEW.idCiaUsuarioAlta,
            fechaModi= CURRENT_TIMESTAMP(),
            idCiaUsuarioModi = NEW.idCiaUsuarioModi;
    END;
END;

create index fk_em_empleados_em_empleados_idCiaManager_idx
    on EM_EMPLEADOS (idCiaManager);

create index idx_idPuesto
    on EM_EMPLEADOS (idPuesto);

create definer = intranet@`%` trigger em_empleados_after_delete
    after delete
    on EM_EMPLEADOS
    for each row
BEGIN
    INSERT INTO EM_EMPLEADOS_H
    SET idCiaEmpleado             = OLD.idCiaEmpleado,
        idCiaManager              = OLD.idCiaManager,
        nombre                    = OLD.nombre,
        primerApellido            = OLD.primerApellido,
        segundoApellido           = OLD.segundoApellido,
        email                     = OLD.email,
        idPuesto                  = OLD.idPuesto,
        horasSemanales            = OLD.horasSemanales,
        fechaAltaCia              = OLD.fechaAltaCia,
        fechaBajaCia              = OLD.fechaBajaCia,
        diasVacacionesPasado      = OLD.diasVacacionesPasado,
        vacacionesPasadoNoCaducan = OLD.vacacionesPasadoNoCaducan,
        diasVacacionesPresente    = OLD.diasVacacionesPresente,
        diasVacacionesFuturo      = OLD.diasVacacionesFuturo,
        diasVacacionesTotales     = OLD.diasVacacionesTotales,
        cuentaBancaria            = OLD.cuentaBancaria,
        idOficina                 = OLD.idOficina,
        tarjeta                   = OLD.tarjeta,
        accesoCPD=OLD.accesoCPD,
        accesoAlmacen=OLD.accesoAlmacen,
        excluidoNotificaciones    = OLD.excluidoNotificaciones,
        fechaAlta                 = OLD.fechaAlta,
        idCiaUsuarioAlta          = OLD.idCiaUsuarioAlta,
        fechaModi                 = OLD.fechaModi,
        idCiaUsuarioModi          = OLD.idCiaUsuarioModi,
        fechaBaja                 = OLD.fechaBaja,
        idCiaUsuarioBaja          = OLD.idCiaUsuarioBaja,
        fechaBorrado              = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger em_empleados_after_insert
    after insert
    on EM_EMPLEADOS
    for each row
BEGIN
    INSERT INTO EM_EMPLEADOS_H
    SET idCiaEmpleado             = NEW.idCiaEmpleado,
        idCiaManager              = NEW.idCiaManager,
        nombre                    = NEW.nombre,
        primerApellido            = NEW.primerApellido,
        segundoApellido           = NEW.segundoApellido,
        email                     = NEW.email,
        idPuesto                  = NEW.idPuesto,
        horasSemanales            = NEW.horasSemanales,
        fechaAltaCia              = NEW.fechaAltaCia,
        fechaBajaCia              = NEW.fechaBajaCia,
        diasVacacionesPasado      = NEW.diasVacacionesPasado,
        vacacionesPasadoNoCaducan = NEW.vacacionesPasadoNoCaducan,
        diasVacacionesPresente    = NEW.diasVacacionesPresente,
        diasVacacionesFuturo      = NEW.diasVacacionesFuturo,
        diasVacacionesTotales     = NEW.diasVacacionesTotales,
        cuentaBancaria            = NEW.cuentaBancaria,
        idOficina                 = NEW.idOficina,
        tarjeta                   = NEW.tarjeta,
        accesoCPD=NEW.accesoCPD,
        accesoAlmacen=NEW.accesoAlmacen,
        excluidoNotificaciones    = NEW.excluidoNotificaciones,
        fechaAlta                 = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta          = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger em_empleados_before_update
    before update
    on EM_EMPLEADOS
    for each row
BEGIN
    SET NEW.fechaModi = CURRENT_TIMESTAMP();
    INSERT INTO EM_EMPLEADOS_H
    SET idCiaEmpleado             = OLD.idCiaEmpleado,
        idCiaManager              = OLD.idCiaManager,
        nombre                    = OLD.nombre,
        primerApellido            = OLD.primerApellido,
        segundoApellido           = OLD.segundoApellido,
        email                     = OLD.email,
        idPuesto                  = OLD.idPuesto,
        horasSemanales            = OLD.horasSemanales,
        fechaAltaCia              = OLD.fechaAltaCia,
        fechaBajaCia              = OLD.fechaBajaCia,
        diasVacacionesPasado      = OLD.diasVacacionesPasado,
        vacacionesPasadoNoCaducan = OLD.vacacionesPasadoNoCaducan,
        diasVacacionesPresente    = OLD.diasVacacionesPresente,
        diasVacacionesFuturo      = OLD.diasVacacionesFuturo,
        diasVacacionesTotales     = OLD.diasVacacionesTotales,
        cuentaBancaria            = OLD.cuentaBancaria,
        idOficina                 = OLD.idOficina,
        tarjeta                   = OLD.tarjeta,
        accesoCPD=OLD.accesoCPD,
        accesoAlmacen=OLD.accesoAlmacen,
        excluidoNotificaciones    = OLD.excluidoNotificaciones,
        fechaAlta                 = OLD.fechaAlta,
        idCiaUsuarioAlta          = OLD.idCiaUsuarioAlta,
        fechaModi                 = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi          = NEW.idCiaUsuarioModi,
        fechaBaja                 = NEW.fechaBaja,
        idCiaUsuarioBaja          = NEW.idCiaUsuarioBaja;
END;

create table EM_EMPLEADOS_H
(
    idEmpleadoH               int auto_increment comment 'id de la tabla histÃ³rico de empleados'
        primary key,
    idCiaEmpleado             int                                  not null comment 'id de empleado en la compaÃ±Ã­a',
    idCiaManager              int                                  null comment 'idCia de su manager',
    nombre                    varchar(30)                          not null comment 'nombre del empleado',
    primerApellido            varchar(40)                          not null comment 'primer apellido del empleado',
    segundoApellido           varchar(40)                          null comment 'segundo apellido del empleado (opcional)',
    email                     varchar(40)                          null comment 'e-mail del empleado',
    idPuesto                  int                                  null comment 'id del puesto en la compaÃ±Ã­a',
    horasSemanales            decimal(5, 2)                        null comment 'Horas del contrato',
    fechaAltaCia              date                                 null comment 'Fecha de alta en la compaÃ±Ã­a',
    fechaBajaCia              date                                 null comment 'Fecha de baja en la compaÃ±Ã­a',
    diasVacacionesPasado      int(2)                               null comment 'dÃ­as de vacaciones a pasado que te quedan del aÃ±o anterior',
    vacacionesPasadoNoCaducan tinyint(1) default 0                 null comment 'indica si los dÃ­as de vacaciones del aÃ±o anterior pendientes de disfrutar no caducan en la fecha establecida por defecto. El valor "0"  indica que caducarÃ¡n en la fecha establecida; y el valor "1" indica que caducarÃ¡n al final del aÃ±o actual.',
    diasVacacionesPresente    int(2)                               null comment 'dÃ­as de vacaciones que te quedan en al aÃ±o en curso',
    diasVacacionesFuturo      int(2)                               null comment 'DÃ­as de vacaciones a futuro',
    diasSobreesfuerzo         int(2)     default 0                 null comment 'Dias de vacaciones obtenidos por medio de una solicitud de dÃ­as por sobreesfuerzo',
    diasVacacionesTotales     int(2)                               null comment 'DÃ­as de vacaciones totales en el aÃ±o en curso. ',
    cuentaBancaria            varchar(50)                          null comment 'NÃºmero de cuenta bancaria codificada del empleado',
    idOficina                 int                                  null comment 'id de la oficina a la que pertenece el empleado',
    excluidoNotificaciones    tinyint(1) default 0                 null comment 'indica si el empleado estÃ¡ excluÃ­do de las notificaciones de la intranet, guardando un 1 en caso afirmativo; de lo contrario, guardarÃ¡ un 0.',
    tarjeta                   varchar(45)                          null comment 'cÃ³digo alfanumÃ©rico de la tarjeta asociada al empleado',
    accesoCPD                 tinyint(1) default 0                 null comment 'Indica si el empleado tiene acceso al CPD, si esta a 0 no tiene acceso y si esta a 1 si',
    accesoAlmacen             tinyint(1) default 0                 null comment 'Indica si el empleado tiene acceso al almacen, si esta a 0 no tiene acceso y si esta a 1 si',
    fechaAlta                 timestamp  default CURRENT_TIMESTAMP not null comment 'fecha de alta del registro',
    idCiaUsuarioAlta          int                                  not null comment 'idCia del usuario que realiza el alta',
    fechaModi                 timestamp                            null on update CURRENT_TIMESTAMP comment 'fecha de modificaciÃ³n del registro',
    idCiaUsuarioModi          int                                  null comment 'idCia del usuario que modifica el registro',
    fechaBaja                 timestamp                            null comment 'fecha de baja del registro',
    idCiaUsuarioBaja          int                                  null comment 'idCia del usuario que da de baja el registro',
    fechaBorrado              timestamp                            null comment 'fecha en la que se ha borrado el registro de la tabla'
)
    comment 'Tabla histÃ³rica para llevar un registro de las altas, modificaciones y bajas';

create table EM_ROLES_EMPLEADO
(
    idRolEmpleado    int auto_increment comment 'ID del rol del empleado'
        primary key,
    idCiaEmpleado    int                                 not null comment 'idCia del empleado',
    idRol            int                                 not null comment 'id del rol',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'fecha en la que se da de alta el registro en la tabla',
    idCiaUsuarioAlta int       default 0                 not null comment 'idEmpleadoCia del usuario que realiza la baja',
    constraint fk_em_roles_empleado_ct_roles
        foreign key (idRol) references CT_ROLES (idRol),
    constraint fk_em_roles_empleado_em_empleado_idCiaEmpleado
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_em_roles_empleado_em_empleado_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que almacena los roles de los diferentes usuarios';

create index fk_em_roles_empleado_em_empleado_idCiaEmpleado_idx
    on EM_ROLES_EMPLEADO (idCiaEmpleado);

create index fk_em_roles_empleado_em_empleado_idCiaUsuarioAlta_idx
    on EM_ROLES_EMPLEADO (idCiaUsuarioAlta);

create index idx_rol
    on EM_ROLES_EMPLEADO (idRol);

create definer = intranet@`%` trigger EM_ROLES_EMPLEADO_AFTER_DELETE
    after delete
    on EM_ROLES_EMPLEADO
    for each row
BEGIN
    INSERT INTO EM_ROLES_EMPLEADO_H
    SET idCiaEmpleado    = OLD.idCiaEmpleado,
        idRol            = OLD.idRol,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = root@`%` trigger em_roles_empleado_after_insert
    after insert
    on EM_ROLES_EMPLEADO
    for each row
BEGIN
    INSERT INTO EM_ROLES_EMPLEADO_H
    SET idCiaEmpleado    = NEW.idCiaEmpleado,
        idRol            = NEW.idRol,
        fechaAlta        = NEW.fechaAlta,
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create table EM_ROLES_EMPLEADO_H
(
    idRolEmpleadoH      int auto_increment comment 'ID del rol del empleado'
        primary key,
    idCiaEmpleado       int                                 not null comment 'idCia del empleado',
    idRol               int                                 not null comment 'id del rol',
    fechaAlta           timestamp default CURRENT_TIMESTAMP not null comment 'fecha en la que se da de alta el registro en la tabla',
    idCiaUsuarioAlta    int       default 0                 not null comment 'idEmpleadoCia del usuario que realiza el alta',
    fechaBorrado        timestamp                           null comment 'fecha en la que se borra el registro en la tabla',
    idCiaUsuarioBorrado int                                 null comment 'idEmpleadoCia del usuario que borra el registro'
)
    comment 'Tabla que almacena el histÃ³rico de los roles de los diferentes usuarios';

create table EM_TIPOS_CONTRATO
(
    ID_TIPOCON     int(3) auto_increment
        primary key,
    TX_DESCRIPCION varchar(50)                         not null comment 'DescripciÃ³n del tipo de contrato',
    N_DURACION     int(5)                              not null comment 'DuraciÃ³n del tipo de contrato',
    F_ALTA         timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    TX_USUALTA     varchar(30)                         not null,
    F_MODI         timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    TX_USUMODI     varchar(30)                         null,
    F_BAJA         timestamp                           null comment 'Fecha de baja'
)
    comment 'Maestro de tipos de contrato';

create definer = root@`%` trigger EM_TIPOS_CONTRATO_AINS
    after insert
    on EM_TIPOS_CONTRATO
    for each row
begin
    insert into EM_TIPOS_CONTRATO_H(ID_TIPOCON, TX_DESCRIPCION, N_DURACION, F_ALTA, TX_USUALTA, F_MODI, TX_USUMODI,
                                    F_BAJA)
    values (new.ID_TIPOCON,
            new.TX_DESCRIPCION,
            new.N_DURACION,
            new.F_ALTA,
            new.TX_USUALTA,
            new.F_MODI,
            new.TX_USUMODI,
            new.F_BAJA);
end;

create definer = root@`%` trigger EM_TIPOS_CONTRATO_AUPD
    after update
    on EM_TIPOS_CONTRATO
    for each row
begin
    if (new.F_MODI <> old.F_MODI || new.TX_DESCRIPCION <> old.TX_DESCRIPCION || new.N_DURACION <> old.N_DURACION ||
        new.TX_USUMODI <> old.TX_USUMODI || new.F_BAJA <> old.F_BAJA) then
        insert into EM_TIPOS_CONTRATO_H(ID_TIPOCON, TX_DESCRIPCION, N_DURACION, F_ALTA, TX_USUALTA, F_MODI, TX_USUMODI,
                                        F_BAJA)
        values (old.ID_TIPOCON,
                old.TX_DESCRIPCION,
                old.N_DURACION,
                old.F_ALTA,
                old.TX_USUALTA,
                new.F_MODI,
                new.TX_USUMODI,
                new.F_BAJA);
    end if;
end;

create table EM_TIPOS_CONTRATO_H
(
    ID_TIPOCON     int(3)                              not null comment 'Identificador del tipo de contrato',
    TX_DESCRIPCION varchar(50)                         not null comment 'DescripciÃ³n del tipo de contrato',
    N_DURACION     int(5)                              not null comment 'DuraciÃ³n del tipo de contrato',
    F_ALTA         timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    TX_USUALTA     varchar(30)                         not null,
    F_MODI         timestamp default CURRENT_TIMESTAMP null comment 'Fecha de modificacion',
    TX_USUMODI     varchar(30)                         null,
    F_BAJA         timestamp                           null comment 'Fecha de baja'
)
    comment 'Tabla histÃ³rica para llevar un registro de las altas, modificaciones y bajas';

create table IA_IMPUTACIONES_HORAS_H
(
    idImputacionH        int auto_increment comment 'id de la tabla'
        primary key,
    idImputacion         int                                 null comment 'id de la tabla',
    idImputacionProyecto int                                 null comment 'id del periodo de imputaciÃ³n al que pertenecen los registros',
    fechaImputacion      date                                null comment 'fecha de imputaciÃ³n',
    horasImputadas       decimal(4, 2)                       null comment 'horas imputadas',
    fechaAlta            timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta     int                                 not null comment 'idCia del usuario que ha dado de alta el registro',
    fechaModi            timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificaciÃ³n',
    idCiaUsuarioModi     int                                 null comment 'idCia del usuario que ha modificado el registro'
)
    comment 'Tabla que almacena el histÃ³rico de las horas imputasdas por dÃ­a de un periodo de imputaciÃ³n';

create table IA_IMPUTACIONES_PROYECTO_H
(
    idImputacionProyectoH int auto_increment comment 'id de la tabla'
        primary key,
    idImputacionProyecto  int          null comment 'id de la tabla',
    idPeriodoImputacion   int          null comment 'id del periodo de imputaciÃ³n al que corresponde el registro',
    idProyecto            int          null comment 'id del proyecto',
    idTipoActividad       int(5)       null comment 'id del tipo de actividad al que corresponde',
    idEstadoImputacion    int(4)       null comment 'id del estado de imputaciÃ³n en el que se encuentra',
    observaciones         text         null comment 'Campo descriptivo que se utiliza sÃ³lo en caso de que se rechace la imputaciÃ³n, para describir el motivo',
    idCiaValidador        int          null comment 'id cia del empleado que validÃ³ la imputaciÃ³n',
    fechaAlta             timestamp    null comment 'Fecha de alta',
    idCiaUsuarioAlta      int          null comment 'idCia del usuario que ha dado de alta el registro',
    fechaModi             timestamp    null on update CURRENT_TIMESTAMP comment 'Fecha de modificaciÃ³n',
    idCiaUsuarioModi      int          null comment 'idCia del usuario que ha modificado el registro'
)
    comment 'Tabla que almacena el histÃ³rico de las imputaciones a proyectos determinados por su id';

create table IA_PERIODO_IMPUTACIONES
(
    idPeriodoImputacion int auto_increment comment 'id autogenerado'
        primary key,
    idCiaEmpleado       int                                 not null comment 'id del empelado que imputa',
    fechaInicio         date                                not null comment 'fecha inicio de la semana a la que corresponde el periodo',
    fechaFin            date                                not null comment 'fecha fin de la semana a la que corresponde el periodo',
    idEstadoImputacion  int                                 null comment 'Id del estado en el que estÃ¡ la imputacion en global',
    observaciones       text                                null comment 'Observaciones globales, estas las pone el manager o rrhh',
    idCiaValidador      int                                 null comment 'Id del ultimo empleado que hizo una validacion, ya sea PL, manager o RRHH',
    idCiaUsuarioAlta    int                                 not null comment 'fecha de alta del registro',
    fechaAlta           timestamp default CURRENT_TIMESTAMP not null comment 'id cia del usuario que da alta el registro',
    idCiaUsuarioModi    int                                 null comment 'fecha en modificaciÃ³n del registro',
    fechaModi           timestamp                           null on update CURRENT_TIMESTAMP comment 'id cia del usuario que modifico el registro',
    constraint fk_ia_periodo_imputaciones_em_empleados_idCiaEmpleado
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ia_periodo_imputaciones_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ia_periodo_imputaciones_em_empleados_idCiaValidador
        foreign key (idCiaValidador) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ia_periodo_imputaciones_em_empleados_idEstadoImputacion
        foreign key (idEstadoImputacion) references CT_ESTADOS_IMPUTACIONES (idEstadoImputacion)
)
    comment 'Tabla que engloba los periodos de imputaciones para cada empleado. Los periodos son por semanas.';

create index idx_idCiaEmpleado
    on IA_PERIODO_IMPUTACIONES (idCiaEmpleado);

create index idx_idCiaUsuarioAlta
    on IA_PERIODO_IMPUTACIONES (idCiaUsuarioAlta);

create index idx_idCiaUsuarioModi
    on IA_PERIODO_IMPUTACIONES (idCiaUsuarioModi);

create index idx_idCiaValidador
    on IA_PERIODO_IMPUTACIONES (idCiaValidador);

create index idx_idEstadoImputacion
    on IA_PERIODO_IMPUTACIONES (idEstadoImputacion);

create table IA_PERIODO_IMPUTACIONES_H
(
    idPeriodoImputacionH int auto_increment comment 'id autogenerado de la tabla histÃ³rico'
        primary key,
    idPeriodoImputacion  int                                 null comment 'id autogenerado de la tabla normal',
    idCiaEmpleado        int                                 null comment 'id del empelado que imputa',
    fechaInicio          date                                null comment 'fecha inicio de la semana a la que corresponde el periodo',
    fechaFin             date                                null comment 'fecha fin de la semana a la que corresponde el periodo',
    idEstadoImputacion   int                                 null comment 'Id del estado en el que estÃ¡ la imputacion en global',
    observaciones        text                                null comment 'Observaciones globales, estas las pone el manager o rrhh',
    idCiaValidador       int                                 null comment 'Id del ultimo empleado que hizo una validacion, ya sea PL, manager o RRHH',
    idCiaUsuarioAlta     int                                 null comment 'fecha de alta del registro',
    fechaAlta            timestamp default CURRENT_TIMESTAMP not null comment 'id cia del usuario que da alta el registro',
    idCiaUsuarioModi     int                                 null comment 'fecha en modificaciÃ³n del registro',
    fechaModi            timestamp                           null on update CURRENT_TIMESTAMP comment 'id cia del usuario que modifico el registro'
)
    comment 'Tabla histÃ³rico para IA_PERIODO_IMPUTACIONES';

create table PR_EQUIPOS_TRABAJO_H
(
    idEquipotrabajoH int auto_increment comment 'id de la tabla historico'
        primary key,
    idEquipoTrabajo  int                                 not null comment 'id de empleadoproyecto',
    idCiaEmpleado    int                                 not null comment 'id del empleado',
    idProyecto       int                                 not null comment 'id del proyecto',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que ha dado de alta el sector',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioModi int                                 null comment 'idCia del usuario que ha modificado el sector',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    dedicacion       int(3)                              not null comment 'porcentaje del trbajo del empelado en el proyecto',
    fechaBorrado     timestamp default CURRENT_TIMESTAMP not null,
    fechaInicio      date                                null comment 'Fecha de inicio del empleado en el proyecto',
    fechaFin         date                                null comment 'Fecha de fin del empleado en el proyecto'
)
    comment 'Tabla que contiene el historico de las modificaciones llevadas a cabo en la tabla CT_PROYECTO_EMPLEADO';

create table PR_OFERTAS_H
(
    idOfertaH              int auto_increment comment 'Identificador autoincremental de cada registro'
        primary key,
    idOferta               int                                 not null comment 'Identificador de la oferta',
    idResponsableComercial int                                 not null comment 'Identificador del empleado responsable comercial',
    idProyecto             int                                 not null comment 'Identificador del proyecto',
    numeroOferta           int(5)                              not null comment 'NÂº de la oferta',
    numeroVersion          int(2)                              not null comment 'NÂº de la versiÃ³n',
    numeroRevision         int(2)                              not null comment 'NÂº de la revisiÃ³n',
    url                    varchar(500)                        null comment 'Ruta del documento en la estructura de directorios',
    idEstadoOferta         int(2)                              not null comment 'Identificador del estado de la oferta',
    importe                decimal(12, 3)                      null comment 'Importe de la oferta',
    fechaAlta              timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta       int                                 not null comment 'Id Cia del usuario que da de alta una oferta',
    fechaModi              timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi       int                                 null comment 'Id Cia del usuario que modifica una oferta',
    fechaBaja              timestamp                           null comment 'Fecha de baja',
    fechaBorrado           timestamp                           null comment 'Fecha en la que se borra fÃ­sicamente una oferta'
)
    comment 'Tabla histÃ³rico que almacena las ofertas relativas a cada proyecto';

create table PR_PEDIDOS_H
(
    idPedidoH        int auto_increment comment 'Id autoincremental para la tabla histÃ³rico'
        primary key,
    idPedido         int                                 not null comment 'Identificador de un pedido correspondiente a un proyecto',
    uri              varchar(256)                        not null comment 'DirecciÃ³n uri en la que se almacena el fichero asociado al pedido',
    idProyecto       int                                 not null comment 'Identificado del proyecto al que hace referencia el pedido',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta del pedido',
    idCiaUsuarioAlta int                                 not null comment 'Identificador CIA del usuario que da de alta el pedido',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificaciÃ³n del pedido',
    idCiaUsuarioModi int                                 null comment 'Identificador CIA del usuario que modifica el pedido',
    fechaBaja        timestamp                           null comment 'Fecha de baja del pedido',
    idCiaUsuarioBaja int                                 null comment 'Identificador CIA del usuario que da de baja el pedido',
    fechaBorrado     timestamp                           null comment 'Fecha en la que se borra fÃ­sicamente un pedido'
)
    comment 'Tabla histÃ³rica para llevar un registro de las altas, modificaciones y bajas';

create table PR_PROYECTOS
(
    idProyecto             int auto_increment comment 'id del proyecto'
        primary key,
    nombre                 varchar(125)                        not null comment 'Nombre del proyecto',
    idProyectoPadre        int                                 null comment 'id del proyecto padre',
    idUnidadEjecucion      int                                 null comment 'id del sector del proyecto',
    fechaInicio            date                                null comment 'Fecha de inicio del proyecto',
    fechaFin               date                                null comment 'Fecha de finalizaciÃ³n del proyecto',
    fechaGarantia          date                                null comment 'Fecha de gatrantÃ­a',
    idCiaRT                int                                 not null comment 'id del responsable tÃ©cnico',
    idCiaRC                int                                 not null comment 'id del responsable comercial',
    idEstadoProyecto       int                                 not null comment 'id del responsable tÃ©cnico',
    idTipoProyecto         int                                 not null comment 'id del tipo de proyecto',
    idTipoDesarrollo       int                                 not null comment 'id del tipo de cliente',
    idCliente              int                                 not null comment 'id del cliente del proyecto',
    lugar                  varchar(30)                         null comment 'Lugar de realizaciÃ³n del proyecto',
    idTipoGestorDocumental int                                 null comment 'Campo destinado a almacenar el id del tipo de gestor documental del proyecto.',
    observaciones          text                                null comment 'Observaciones del proyecto',
    fechaAlta              timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta       int                                 not null comment 'idCia del usuario que ha dado de alta el sector',
    fechaModi              timestamp                           null comment 'Fecha de modificacion',
    idCiaUsuarioModi       int                                 null comment 'idCia del usuario que ha modificado el sector',
    idCompania             int                                 null,
    fechaKickOff           date                                null,
    constraint fk_pr_proyectos_co_compania_idCompania
        foreign key (idCompania) references CO_COMPANIA (idCompania),
    constraint fk_pr_proyectos_ct_estados_proyecto_idEstadoProyecto
        foreign key (idEstadoProyecto) references CT_ESTADOS_PROYECTO (idEstadoProyecto),
    constraint fk_pr_proyectos_ct_tgd_idTipoGestorDocumental
        foreign key (idTipoGestorDocumental) references CT_TIPOS_GESTOR_DOCUMENTAL (idTipoGestorDocumental),
    constraint fk_pr_proyectos_ct_tipos_desarrollo_idTipoDesarrollo
        foreign key (idTipoDesarrollo) references CT_TIPOS_DESARROLLO (idTipoDesarrollo),
    constraint fk_pr_proyectos_ct_tipos_proyecto_idTipoProyecto
        foreign key (idTipoProyecto) references CT_TIPOS_PROYECTO (idTipoProyecto),
    constraint fk_pr_proyectos_ct_unidades_ejecucion_idUnidadEjecucion
        foreign key (idUnidadEjecucion) references CT_UNIDADES_EJECUCION (idUnidadEjecucion),
    constraint fk_pr_proyectos_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_pr_proyectos_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_pr_proyectos_pr_proyectos_idProyectoPadre
        foreign key (idProyectoPadre) references PR_PROYECTOS (idProyecto)
)
    comment 'Tabla que contiene los proyectos de la empresa';

create table EM_DIAS_SOBREESFUERZO
(
    idSolicitudSE    int auto_increment comment 'id de la tabla'
        primary key,
    idCiaEmpleado    int                                 not null comment 'id cia del empleado al que se le van a aplicar lso dÃ­as de sobreesfuerzo',
    idCiaSolicitor   int                                 not null comment 'id cia del manager que genera la solicitud',
    numeroDias       int(2)                              not null comment 'nÃºmero de dÃ­as de la solicitud',
    justificacion    varchar(300)                        not null comment 'Motivo por el cual se justifica la solicitud',
    idEstado         int                                 not null comment 'id del estado de validaciÃ³n en el que se encuentra la solicitud',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'fecha en la que se da de alta la solicitud',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int                                 null comment 'idCia del usuario que ha modificado el registro',
    idProyecto       int                                 null,
    constraint EM_DIAS_SOBREESFUERZO_ibfk_1
        foreign key (idProyecto) references PR_PROYECTOS (idProyecto),
    constraint fk_em_dias_sobreesfuerzo_ct_estados_solicitud
        foreign key (idEstado) references CT_ESTADOS_SOLICITUD (idEstado),
    constraint fk_em_dias_sobreesfuerzo_em_empleados_empleado
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_em_dias_sobreesfuerzo_em_empleados_solicitor
        foreign key (idCiaSolicitor) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_em_dias_sobreesfuerzo_em_empleados_usuModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla que almacena las solicitudes de dÃ­as por sobreesfuerzo';

create index idProyecto
    on EM_DIAS_SOBREESFUERZO (idProyecto);

create index idx_idCiaEmpleado
    on EM_DIAS_SOBREESFUERZO (idCiaEmpleado);

create index idx_idCiaSolicitor
    on EM_DIAS_SOBREESFUERZO (idCiaSolicitor);

create index idx_idCiaUsuarioModi
    on EM_DIAS_SOBREESFUERZO (idCiaUsuarioModi);

create index idx_idEstado
    on EM_DIAS_SOBREESFUERZO (idEstado);

create definer = intranet@`%` trigger em_dias_sobreesfuerzo_after_insert
    after insert
    on EM_DIAS_SOBREESFUERZO
    for each row
BEGIN
    INSERT INTO EM_DIAS_SOBREESFUERZO_H
    SET idSolicitudSE  = NEW.idSolicitudSE,
        idCiaEmpleado  = NEW.idCiaEmpleado,
        idCiaSolicitor = NEW.idCiaSolicitor,
        numeroDias     = NEW.numeroDias,
        justificacion  = NEW.justificacion,
        idEstado       = NEW.idEstado,
        fechaAlta      = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger em_dias_sobreesfuerzo_before_update
    before update
    on EM_DIAS_SOBREESFUERZO
    for each row
BEGIN
    INSERT INTO EM_DIAS_SOBREESFUERZO_H
    SET idSolicitudSE    = OLD.idSolicitudSE,
        idCiaEmpleado    = OLD.idCiaEmpleado,
        idCiaSolicitor   = OLD.idCiaSolicitor,
        numeroDias       = OLD.numeroDias,
        justificacion    = OLD.justificacion,
        idEstado         = OLD.idEstado,
        fechaAlta        = OLD.fechaAlta,
        fechaModi= CURRENT_TIMESTAMP(),
        idCiaUsuarioModi = NEW.idCiaUsuarioModi;
END;

create table IA_IMPUTACIONES_PROYECTO
(
    idImputacionProyecto int auto_increment comment 'id de la tabla'
        primary key,
    idPeriodoImputacion  int                                 not null comment 'id del periodo de imputaciÃ³n al que corresponde el registro',
    idProyecto           int                                 not null comment 'id del proyecto',
    idTipoActividad      int(5)                              not null comment 'id del tipo de actividad al que corresponde',
    idEstadoImputacion   int(4)                              not null comment 'id del estado de imputaciÃ³n en el que se encuentra',
    observaciones        text                                null comment 'Campo descriptivo que se utiliza sÃ³lo en caso de que se rechace la imputaciÃ³n, para describir el motivo',
    idCiaValidador       int                                 null comment 'id cia del empleado que validÃ³ la imputaciÃ³n',
    fechaAlta            timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta     int                                 not null comment 'idCia del usuario que ha dado de alta el registro',
    fechaModi            timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificaciÃ³n',
    idCiaUsuarioModi     int                                 null comment 'idCia del usuario que ha modificado el registro',
    constraint fk_ia_imputaciones_proyecto_ct_estados_imputaciones
        foreign key (idEstadoImputacion) references CT_ESTADOS_IMPUTACIONES (idEstadoImputacion),
    constraint fk_ia_imputaciones_proyecto_ct_tipos_actividad
        foreign key (idTipoActividad) references CT_TIPOS_ACTIVIDAD (idTipoActividad),
    constraint fk_ia_imputaciones_proyecto_em_empleados
        foreign key (idCiaValidador) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_ia_imputaciones_proyecto_ia_periodo_imputaciones
        foreign key (idPeriodoImputacion) references IA_PERIODO_IMPUTACIONES (idPeriodoImputacion)
            on update cascade on delete cascade,
    constraint fk_ia_imputaciones_proyecto_pr_proyectos
        foreign key (idProyecto) references PR_PROYECTOS (idProyecto)
)
    comment 'Tabla que almacena las imputaciones a proyectos determinados por su id';

create table IA_IMPUTACIONES_HORAS
(
    idImputacion         int auto_increment comment 'id de la tabla'
        primary key,
    idImputacionProyecto int                                 not null comment 'id del periodo de imputaciÃ³n al que pertenecen los registros',
    fechaImputacion      date                                not null comment 'fecha de imputaciÃ³n',
    horasImputadas       decimal(4, 2)                       not null comment 'horas imputadas',
    fechaAlta            timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta     int                                 not null comment 'idCia del usuario que ha dado de alta el registro',
    fechaModi            timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificaciÃ³n',
    idCiaUsuarioModi     int                                 null comment 'idCia del usuario que ha modificado el registro',
    constraint fk_ia_imputaciones_dia_ia_imputaciones_proyecto
        foreign key (idImputacionProyecto) references IA_IMPUTACIONES_PROYECTO (idImputacionProyecto)
            on update cascade on delete cascade
)
    comment 'Tabla que almacena las horas imputasdas por dÃ­a de un periodo de imputaciÃ³n';

create definer = intranet@`%` trigger IA_IMPUTACIONES_PROYECTO_AFTER_INSERT
    after insert
    on IA_IMPUTACIONES_PROYECTO
    for each row
BEGIN
    INSERT INTO IA_IMPUTACIONES_PROYECTO_H
    SET idImputacionProyecto = NEW.idImputacionProyecto,
        idPeriodoImputacion  = NEW.idPeriodoImputacion,
        idProyecto           = NEW.idProyecto,
        idTipoActividad      = NEW.idTipoActividad,
        idEstadoImputacion   = NEW.idEstadoImputacion,
        observaciones        = NEW.observaciones,
        idCiaValidador       = NEW.idCiaValidador,
        fechaAlta            = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta     = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger IA_IMPUTACIONES_PROYECTO_BEFORE_UPDATE
    before update
    on IA_IMPUTACIONES_PROYECTO
    for each row
BEGIN
    INSERT INTO IA_IMPUTACIONES_PROYECTO_H
    SET idImputacionProyecto = OLD.idImputacionProyecto,
        idPeriodoImputacion  = OLD.idPeriodoImputacion,
        idProyecto           = OLD.idProyecto,
        idTipoActividad      = OLD.idTipoActividad,
        idEstadoImputacion   = OLD.idEstadoImputacion,
        observaciones        = OLD.observaciones,
        idCiaValidador       = OLD.idCiaValidador,
        fechaModi            = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi     = NEW.idCiaUsuarioModi,
        fechaAlta            = OLD.fechaAlta,
        idCiaUsuarioAlta     = OLD.idCiaUsuarioAlta;
END;

create table PR_EQUIPOS_TRABAJO
(
    idEquipoTrabajo  int auto_increment comment 'id de empleadoproyecto'
        primary key,
    idCiaEmpleado    int                                 not null comment 'id del empleado',
    idProyecto       int                                 not null comment 'id del proyecto',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que ha dado de alta el sector',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioModi int                                 null comment 'idCia del usuario que ha modificado el sector',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    dedicacion       int(3)                              not null comment 'porcentaje del trbajo del empelado en el proyecto',
    fechaInicio      date                                null comment 'Fecha de inicio del empleado en el proyecto',
    fechaFin         date                                null comment 'Fecha de fin del empleado en el proyecto',
    constraint fk_pr_equipos_trabajo_em_empleados_idCiaEmpleado
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_pr_equipos_trabajo_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_pr_equipos_trabajo_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_pr_equipos_trabajo_pr_proyectos_idProyecto
        foreign key (idProyecto) references PR_PROYECTOS (idProyecto)
)
    comment 'Tabla que contiene los empleados asociados a un proyecto';

create index fk_pr_equipos_trabajo_em_empleados_idCiaEmpleado_idx
    on PR_EQUIPOS_TRABAJO (idCiaEmpleado);

create index fk_pr_equipos_trabajo_em_empleados_idCiaUsuarioAlta_idx
    on PR_EQUIPOS_TRABAJO (idCiaUsuarioAlta);

create index fk_pr_equipos_trabajo_em_empleados_idCiaUsuarioModi_idx
    on PR_EQUIPOS_TRABAJO (idCiaUsuarioModi);

create index idx_idProyecto
    on PR_EQUIPOS_TRABAJO (idProyecto);

create definer = intranet@`%` trigger pr_equipos_trabajo_after_delete
    after delete
    on PR_EQUIPOS_TRABAJO
    for each row
BEGIN
    INSERT INTO PR_EQUIPOS_TRABAJO_H
    SET idEquipoTrabajo  = OLD.idEquipoTrabajo,
        idCiaEmpleado    = OLD.idCiaEmpleado,
        idProyecto       = OLD.idProyecto,
        fechaInicio=OLD.fechaInicio,
        fechaFin=OLD.fechaFin,
        dedicacion=OLD.dedicacion,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger pr_equipos_trabajo_after_insert
    after insert
    on PR_EQUIPOS_TRABAJO
    for each row
BEGIN
    INSERT INTO PR_EQUIPOS_TRABAJO_H
    SET idEquipoTrabajo  = NEW.idEquipoTrabajo,
        idCiaEmpleado=NEW.idCiaEmpleado,
        idProyecto=NEW.idProyecto,
        fechaInicio=NEW.fechaInicio,
        fechaFin=NEW.fechaFin,
        dedicacion=NEW.dedicacion,
        fechaAlta        = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger pr_equipos_trabajo_before_update
    before update
    on PR_EQUIPOS_TRABAJO
    for each row
BEGIN
    INSERT INTO PR_EQUIPOS_TRABAJO_H
    SET idEquipoTrabajo  = OLD.idEquipoTrabajo,
        idCiaEmpleado    = OLD.idCiaEmpleado,
        idProyecto       = OLD.idProyecto,
        fechaInicio=OLD.fechaInicio,
        fechaFin=OLD.fechaFin,
        dedicacion=OLD.dedicacion,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi = NEW.idCiaUsuarioModi;
END;

create table PR_OFERTAS
(
    idOferta               int auto_increment comment 'Identificador de la oferta'
        primary key,
    idResponsableComercial int                                 not null comment 'Identificador del empleado responsable comercial',
    idProyecto             int                                 not null comment 'Identificador del proyecto',
    numeroOferta           int(5)                              not null comment 'NÂº de la oferta',
    numeroVersion          int(2)                              not null comment 'NÂº de la versiÃ³n',
    numeroRevision         int(2)                              not null comment 'NÂº de la revisiÃ³n',
    url                    varchar(500)                        null comment 'Ruta del documento en la estructura de directorios',
    idEstadoOferta         int(2)                              not null comment 'Identificador del estado de la oferta',
    importe                decimal(12, 3)                      null comment 'Importe de la oferta',
    fechaAlta              timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta       int                                 not null comment 'Id Cia del usuario que da de alta una oferta',
    fechaModi              timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi       int                                 null comment 'Id Cia del usuario que modifica una oferta',
    fechaBaja              timestamp                           null comment 'Fecha de baja',
    autor                  varchar(50)                         null,
    constraint fk_pr_ofertas_ct_estados_oferta_idEstadoOferta
        foreign key (idEstadoOferta) references CT_ESTADOS_OFERTA (idEstadoOferta),
    constraint fk_pr_ofertas_pr_proyectos_idProyecto
        foreign key (idProyecto) references PR_PROYECTOS (idProyecto)
)
    comment 'Tabla que almacena las ofertas relativas a cada proyecto';

create index idx_idEstadoOferta
    on PR_OFERTAS (idEstadoOferta);

create index idx_idProyecto
    on PR_OFERTAS (idProyecto);

create definer = root@`%` trigger pr_ofertas_after_delete
    after delete
    on PR_OFERTAS
    for each row
BEGIN
    INSERT INTO PR_OFERTAS_H
    SET idOferta               = OLD.idOferta,
        idResponsableComercial = OLD.idResponsableComercial,
        idProyecto             = OLD.idProyecto,
        numeroOferta           = OLD.numeroOferta,
        numeroVersion          = OLD.numeroVersion,
        numeroRevision         = OLD.numeroRevision,
        url                    = OLD.url,
        idEstadoOferta         = OLD.idEstadoOferta,
        importe                = OLD.importe,
        fechaAlta              = OLD.fechaAlta,
        idCiaUsuarioAlta       = OLD.idCiaUsuarioAlta,
        fechaModi              = OLD.fechaModi,
        idCiaUsuarioModi       = OLD.idCiaUsuarioModi,
        fechaBaja              = OLD.fechaBaja,
        fechaBorrado           = CURRENT_TIMESTAMP();
END;

create definer = root@`%` trigger pr_ofertas_after_insert
    after insert
    on PR_OFERTAS
    for each row
BEGIN
    INSERT INTO PR_OFERTAS_H
    SET idOferta               = NEW.idOferta,
        idResponsableComercial = NEW.idResponsableComercial,
        idProyecto             = NEW.idProyecto,
        numeroOferta           = NEW.numeroOferta,
        numeroVersion          = NEW.numeroVersion,
        numeroRevision         = NEW.numeroRevision,
        url                    = NEW.url,
        idEstadoOferta         = NEW.idEstadoOferta,
        importe                = NEW.importe,
        fechaAlta              = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta       = NEW.idCiaUsuarioAlta;
END;

create definer = root@`%` trigger pr_ofertas_before_update
    before update
    on PR_OFERTAS
    for each row
BEGIN
    INSERT INTO PR_OFERTAS_H
    SET idOferta               = OLD.idOferta,
        idResponsableComercial = OLD.idResponsableComercial,
        idProyecto             = OLD.idProyecto,
        numeroOferta           = OLD.numeroOferta,
        numeroVersion          = OLD.numeroVersion,
        numeroRevision         = OLD.numeroRevision,
        url                    = OLD.url,
        idEstadoOferta         = OLD.idEstadoOferta,
        importe                = OLD.importe,
        fechaAlta              = OLD.fechaAlta,
        idCiaUsuarioAlta       = OLD.idCiaUsuarioAlta,
        fechaModi              = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi       = NEW.idCiaUsuarioModi,
        fechaBaja              = NEW.fechaBaja;
END;

create table PR_PEDIDOS
(
    idPedido         int auto_increment comment 'Identificador de un pedido correspondiente a un proyecto'
        primary key,
    uri              varchar(256)                        not null comment 'DirecciÃ³n uri en la que se almacena el fichero asociado al pedido',
    idProyecto       int                                 not null comment 'Identificado del proyecto al que hace referencia el pedido',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta del pedido',
    idCiaUsuarioAlta int                                 not null comment 'Identificador CIA del usuario que da de alta el pedido',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificaciÃ³n del pedido',
    idCiaUsuarioModi int                                 null comment 'Identificador CIA del usuario que modifica el pedido',
    fechaBaja        timestamp                           null comment 'Fecha de baja del pedido',
    idCiaUsuarioBaja int                                 null comment 'Identificador CIA del usuario que da de baja el pedido',
    constraint fk_pr_pedidos_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_pr_pedidos_em_empleados_idCiaUsuarioBaja
        foreign key (idCiaUsuarioBaja) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_pr_pedidos_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_pr_pedidos_pr_proyectos_idProyecto
        foreign key (idProyecto) references PR_PROYECTOS (idProyecto)
)
    charset = utf8;

create index idx_idCiaUsuarioAlta
    on PR_PEDIDOS (idCiaUsuarioAlta);

create index idx_idCiaUsuarioBaja
    on PR_PEDIDOS (idCiaUsuarioBaja);

create index idx_idCiaUsuarioModi
    on PR_PEDIDOS (idCiaUsuarioModi);

create index idx_idProyecto
    on PR_PEDIDOS (idProyecto);

create definer = root@`%` trigger pr_pedidos_after_delete
    after delete
    on PR_PEDIDOS
    for each row
BEGIN
    INSERT INTO PR_PEDIDOS_H
    SET idPedido         = OLD.idPedido,
        uri              = OLD.uri,
        idProyecto       = OLD.idProyecto,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBaja        = OLD.fechaBaja,
        idCiaUsuarioBaja = OLD.idCiaUsuarioBaja,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = root@`%` trigger pr_pedidos_after_insert
    after insert
    on PR_PEDIDOS
    for each row
BEGIN
    INSERT INTO PR_PEDIDOS_H
    SET idPedido         = NEW.idPedido,
        uri              = NEW.uri,
        idProyecto       = NEW.idProyecto,
        fechaAlta        = NEW.fechaAlta,
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = root@`%` trigger pr_pedidos_before_update
    before update
    on PR_PEDIDOS
    for each row
BEGIN
    INSERT INTO PR_PEDIDOS_H
    SET idPedido         = OLD.idPedido,
        uri              = OLD.uri,
        idProyecto       = OLD.idProyecto,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi = NEW.idCiaUsuarioModi,
        fechaBaja        = NEW.fechaBaja,
        idCiaUsuarioBaja = NEW.idCiaUsuarioBaja;
END;

create index fk_pr_proyectos_pr_proyectos_idProyectoPadre_idx
    on PR_PROYECTOS (idProyectoPadre);

create index idx_idCiaRC
    on PR_PROYECTOS (idCiaRC);

create index idx_idCiaRT
    on PR_PROYECTOS (idCiaRT);

create index idx_idCiaUsuarioAlta
    on PR_PROYECTOS (idCiaUsuarioAlta);

create index idx_idCiaUsuarioModi
    on PR_PROYECTOS (idCiaUsuarioModi);

create index idx_idCliente
    on PR_PROYECTOS (idCliente);

create index idx_idEstadoProyecto
    on PR_PROYECTOS (idEstadoProyecto);

create index idx_idProyecto
    on PR_PROYECTOS (idProyecto);

create index idx_idTipoDesarrollo
    on PR_PROYECTOS (idTipoDesarrollo);

create index idx_idTipoGestorDocumental
    on PR_PROYECTOS (idTipoGestorDocumental);

create index idx_idTipoProyecto
    on PR_PROYECTOS (idTipoProyecto);

create index idx_idUnidadEjecucion
    on PR_PROYECTOS (idUnidadEjecucion);

create definer = intranet@`%` trigger pr_proyectos_after_delete
    after delete
    on PR_PROYECTOS
    for each row
BEGIN
    INSERT INTO PR_PROYECTOS_H
    SET idProyecto            = OLD.idProyecto,
        nombre                = OLD.nombre,
        fechaInicio=OLD.fechaInicio,
        fechaFin=OLD.fechaFin,
        fechaGarantia=OLD.fechaGarantia,
        lugar=OLD.lugar,
        observaciones=OLD.observaciones,
        idTipoProyecto=OLD.idTipoProyecto,
        idUnidadEjecucion=OLD.idUnidadEjecucion,
        idProyectoPadre=OLD.idProyectoPadre,
        idCliente=OLD.idCliente,
        idCiaRT=OLD.idCiaRT,
        idCiaRC=OLD.idCiaRC,
        idEstadoProyecto=OLD.idEstadoProyecto,
        idTipoDesarrollo=OLD.idTipoDesarrollo,
        idTipoGestorDocumental= OLD.idTipoGestorDocumental,
        fechaAlta             = OLD.fechaAlta,
        idCiaUsuarioAlta      = OLD.idCiaUsuarioAlta,
        fechaModi             = OLD.fechaModi,
        idCiaUsuarioModi      = OLD.idCiaUsuarioModi,
        fechaBorrado          = CURRENT_TIMESTAMP();
END;

create definer = intranet@`%` trigger pr_proyectos_after_insert
    after insert
    on PR_PROYECTOS
    for each row
BEGIN
    INSERT INTO PR_PROYECTOS_H
    SET idProyecto            = NEW.idProyecto,
        nombre                = NEW.nombre,
        fechaInicio=NEW.fechaInicio,
        fechaFin=NEW.fechaFin,
        fechaGarantia=NEW.fechaGarantia,
        lugar=NEW.lugar,
        observaciones=NEW.observaciones,
        idTipoProyecto=NEW.idTipoProyecto,
        idUnidadEjecucion=NEW.idUnidadEjecucion,
        idProyectoPadre=NEW.idProyectoPadre,
        idCliente=NEW.idCliente,
        idCiaRT=NEW.idCiaRT,
        idCiaRC=NEW.idCiaRC,
        idEstadoProyecto=NEW.idEstadoProyecto,
        idTipoDesarrollo=NEW.idTipoDesarrollo,
        idTipoGestorDocumental= NEW.idTipoGestorDocumental,
        fechaAlta             = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta      = NEW.idCiaUsuarioAlta;
END;

create definer = intranet@`%` trigger pr_proyectos_before_update
    before update
    on PR_PROYECTOS
    for each row
BEGIN
    INSERT INTO PR_PROYECTOS_H
    SET idProyecto            = OLD.idProyecto,
        nombre                = OLD.nombre,
        fechaInicio=OLD.fechaInicio,
        fechaFin=OLD.fechaFin,
        fechaGarantia=OLD.fechaGarantia,
        lugar=OLD.lugar,
        observaciones=OLD.observaciones,
        idTipoProyecto=OLD.idTipoProyecto,
        idUnidadEjecucion=OLD.idUnidadEjecucion,
        idProyectoPadre=OLD.idProyectoPadre,
        idCliente=OLD.idCliente,
        idCiaRT=OLD.idCiaRT,
        idCiaRC=OLD.idCiaRC,
        idEstadoProyecto=OLD.idEstadoProyecto,
        idTipoDesarrollo=OLD.idTipoDesarrollo,
        idTipoGestorDocumental= OLD.idTipoGestorDocumental,
        fechaAlta             = OLD.fechaAlta,
        idCiaUsuarioAlta      = OLD.idCiaUsuarioAlta,
        fechaModi             = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi      = NEW.idCiaUsuarioModi;
END;

create table PR_PROYECTOS_H
(
    idProyectoH            int auto_increment comment 'id de la tabla historico'
        primary key,
    idProyecto             int                                 not null comment 'id del proyecto',
    nombre                 varchar(125)                        not null comment 'Nombre del proyecto',
    idProyectoPadre        int                                 null comment 'id del proyecto padre',
    idUnidadEjecucion      int                                 null comment 'id del sector del proyecto',
    fechaInicio            date                                null comment 'Fecha de inicio del proyecto',
    fechaFin               date                                null comment 'Fecha de finalizaciÃ³n del proyecto',
    fechaGarantia          date                                null comment 'Fecha de gatrantÃ­a',
    idCiaRT                int                                 not null comment 'id del responsable tÃ©cnico',
    idCiaRC                int                                 not null comment 'id del responsable comercial',
    idEstadoProyecto       int                                 not null comment 'id del responsable tÃ©cnico',
    idTipoProyecto         int                                 not null comment 'id del tipo de proyecto',
    idTipoDesarrollo       int                                 not null comment 'id del tipo de cliente',
    idCliente              int                                 not null comment 'id del cliente del proyecto',
    lugar                  varchar(30)                         null comment 'Lugar de realizaciÃ³n del proyecto',
    idTipoGestorDocumental int                                 null comment 'Campo destinado a almacenar el id del tipo de gestor documental del proyecto.',
    observaciones          text                                null comment 'Observaciones del proyecto',
    fechaAlta              timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta       int                                 not null comment 'idCia del usuario que ha dado de alta el sector',
    fechaModi              timestamp                           null comment 'Fecha de modificacion',
    idCiaUsuarioModi       int                                 null comment 'idCia del usuario que ha modificado el sector',
    fechaBorrado           timestamp                           null
)
    comment 'Tabla que contiene el historico de las modificaciones llevadas a cabo en la tabla PR_PROYECTOS';

create table PR_VALIDADORES
(
    idValidador      int auto_increment comment 'Id autoincremental de validador'
        primary key,
    idProyecto       int                                 not null comment 'id del proyecto',
    idCiaEmpleado    int                                 not null comment 'id del empleado',
    fechaInicio      date                                null comment 'fecha de inicio del empleado como validador en el proyecto',
    fechaFin         date                                null comment 'fecha de fin del empleado como validador en el proyecto',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que ha dado de alta el sector',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int                                 null comment 'idCia del usuario que ha modificado el sector',
    constraint fk_pr_validadores_em_empleados_idCiaEmpleado
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_pr_validadores_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_pr_validadores_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_pr_validadores_pr_proyectos_idProyecto
        foreign key (idProyecto) references PR_PROYECTOS (idProyecto)
)
    comment 'Tabla que contiene los empleados asociados a un proyecto';

create index idx_idCiaEmpleado
    on PR_VALIDADORES (idCiaEmpleado);

create index idx_idCiaUsuarioAlta
    on PR_VALIDADORES (idCiaUsuarioAlta);

create index idx_idCiaUsuarioModi
    on PR_VALIDADORES (idCiaUsuarioModi);

create index idx_idProyecto
    on PR_VALIDADORES (idProyecto);

create definer = root@`%` trigger pr_validadores_after_delete
    after delete
    on PR_VALIDADORES
    for each row
BEGIN
    INSERT INTO PR_VALIDADORES_H
    SET idValidador=OLD.idValidador,
        idCiaEmpleado = OLD.idCiaEmpleado,
        idProyecto = OLD.idProyecto,
        fechaInicio=OLD.fechaInicio,
        fechaFin=OLD.fechaFin,
        fechaAlta=OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBorrado = CURRENT_TIMESTAMP();
END;

create definer = root@`%` trigger pr_validadores_after_insert
    after insert
    on PR_VALIDADORES
    for each row
BEGIN
    INSERT INTO PR_VALIDADORES_H
    SET idValidador=NEW.idValidador,
        idCiaEmpleado=NEW.idCiaEmpleado,
        idProyecto=NEW.idProyecto,
        fechaInicio=NEW.fechaInicio,
        fechaFin=NEW.fechaFin,
        fechaAlta = CURRENT_TIMESTAMP(),
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = root@`%` trigger pr_validadores_before_update
    before update
    on PR_VALIDADORES
    for each row
BEGIN
    INSERT INTO PR_VALIDADORES_H
    SET idValidador=OLD.idValidador,
        idCiaEmpleado = OLD.idCiaEmpleado,
        idProyecto = OLD.idProyecto,
        fechaInicio=OLD.fechaInicio,
        fechaFin=OLD.fechaFin,
        fechaAlta=OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi = NEW.idCiaUsuarioModi;
END;

create table PR_VALIDADORES_H
(
    idValidadorH     int auto_increment comment 'Id autoincremental de validador en la tabla historico'
        primary key,
    idValidador      int                                 not null comment 'Id de validador',
    idProyecto       int                                 not null comment 'id del proyecto',
    idCiaEmpleado    int                                 not null comment 'id del empleado',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha de alta',
    idCiaUsuarioAlta int                                 not null comment 'idCia del usuario que ha dado de alta el sector',
    fechaInicio      date                                null comment 'fecha de inicio del empleado como validador en el proyecto',
    fechaFin         date                                null comment 'fecha de fin del empleado como validador en el proyecto',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha de modificacion',
    idCiaUsuarioModi int                                 null comment 'idCia del usuario que ha modificado el sector',
    fechaBorrado     timestamp default CURRENT_TIMESTAMP not null
)
    comment 'Tabla que contiene el historico de las modificaciones llevadas a cabo en la tabla CT_PROYECTO_EMPLEADO';

create table RT_EJECUCIONES
(
    idEjecucion               int auto_increment comment 'Id de tabla RtEjecuciones'
        primary key,
    idProyecto                int(5)                               not null comment 'ID del proyecto asociado',
    idTipoCalculoRentabilidad int                                  not null comment 'Tipo de cÃ¡lculo que se aplica al valor de valor (Ver documentaciÃ³n)',
    mes                       date                                 not null comment 'Mes para el que se introducen los valores de valor',
    valor                     decimal(11, 2)                       null comment 'Valor asociado al mes segÃºn su idTipoCal',
    fechaAlta                 timestamp  default CURRENT_TIMESTAMP not null comment 'fecha en la que se da de alta el registro',
    idCiaUsuarioAlta          int                                  not null comment 'idCiaEmpleado del usuario que da de alta el registro ',
    fechaModi                 timestamp                            null on update CURRENT_TIMESTAMP comment 'fecha en la que se hace alguna modificaciÃ³n',
    idCiaUsuarioModi          int                                  null comment 'idCiaEmpleado del usuario que realiza la modificaciÃ³n',
    esEditable                tinyint(1) default 1                 not null comment 'Booleano para indicar si el registro se puede editar o no, independientemente del valor, un admin siempre podra editar el valor',
    constraint fk_rt_ejecuciones_ct_tipos_calculo_rentabilidad
        foreign key (idTipoCalculoRentabilidad) references CT_TIPOS_CALCULO_RENTABILIDAD (idTipoCalculoRentabilidad),
    constraint fk_rt_ejecuciones_pr_proyectos
        foreign key (idProyecto) references PR_PROYECTOS (idProyecto)
)
    comment 'Almacena los datos de rentabilidad de un proyecto, cuando este ha entrado en curso (en estado acuerdo y pedido)';

create index rt_ejecuciones_pr_proyectos
    on RT_EJECUCIONES (idProyecto);

create definer = root@`%` trigger rt_ejecuciones_after_delete
    after delete
    on RT_EJECUCIONES
    for each row
BEGIN
    INSERT INTO RT_EJECUCIONES_H
    SET idProyecto= OLD.idProyecto,
        idTipoCalculoRentabilidad = OLD.idTipoCalculoRentabilidad,
        mes = OLD.mes,
        valor= OLD.valor,
        fechaAlta= OLD.fechaAlta,
        idCiaUsuarioAlta= OLD.idCiaUsuarioAlta,
        fechaModi= OLD.fechaModi,
        idCiaUsuarioModi= OLD.idCiaUsuarioModi,
        fechaBorrado= CURRENT_TIMESTAMP();
END;

create definer = root@`%` trigger rt_ejecuciones_after_insert
    after insert
    on RT_EJECUCIONES
    for each row
BEGIN
    INSERT INTO RT_EJECUCIONES_H
    SET idProyecto= NEW.idProyecto,
        idTipoCalculoRentabilidad = NEW.idTipoCalculoRentabilidad,
        mes = NEW.mes,
        valor= NEW.valor,
        fechaAlta= NEW.fechaAlta,
        idCiaUsuarioAlta= NEW.idCiaUsuarioAlta;
END;

create definer = root@`%` trigger rt_ejecuciones_after_update
    after update
    on RT_EJECUCIONES
    for each row
BEGIN
    INSERT INTO RT_EJECUCIONES_H
    SET idProyecto= OLD.idProyecto,
        idTipoCalculoRentabilidad = OLD.idTipoCalculoRentabilidad,
        mes = OLD.mes,
        valor= OLD.valor,
        fechaAlta= OLD.fechaAlta,
        idCiaUsuarioAlta= OLD.idCiaUsuarioAlta,
        fechaModi= CURRENT_TIMESTAMP(),
        idCiaUsuarioModi= NEW.idCiaUsuarioModi;
END;

create table RT_EJECUCIONES_H
(
    idEjecucionH              int auto_increment comment 'ID autoincremental para la tabla histÃ³rico'
        primary key,
    idProyecto                int(5)                              not null comment 'ID del proyecto asociado',
    idTipoCalculoRentabilidad int                                 not null comment 'Tipo de cÃ¡lculo que se aplica al valor de valor (Ver documentaciÃ³n)',
    mes                       date                                not null comment 'Mes para el que se introducen los valores de valor',
    valor                     decimal(11, 2)                      null comment 'Valor asociado al mes segÃºn su idTipoCal',
    fechaAlta                 timestamp default CURRENT_TIMESTAMP not null comment 'fecha en la que se da de alta el registro',
    idCiaUsuarioAlta          int                                 not null comment 'idCiaEmpleado del usuario que da de alta el registro ',
    fechaModi                 timestamp                           null on update CURRENT_TIMESTAMP comment 'fecha en la que se hace alguna modificaciÃ³n',
    idCiaUsuarioModi          int                                 null comment 'idCiaEmpleado del usuario que realiza la modificaciÃ³n',
    fechaBorrado              timestamp                           null comment 'fecha en la que se ha borrado un registro de la tabla'
)
    comment 'Tabla que almacena el histÃ³rico de RT_EJECUCIONES';

create table RT_ESTADOS_RENTABILIDAD
(
    idProyecto       int(5)                              not null comment 'ID del proyecto asociado'
        primary key,
    valorOferta      decimal(11, 2)                      null comment 'Valor de la oferta',
    rentMinObjetivo  decimal(5, 2)                       null comment '% Rentabilidad Minima Objetivo',
    rentInicial      decimal(5, 2)                       null comment '% Rentabilidad Inicial del Proyecto',
    rentActualFinal  decimal(5, 2)                       null comment '% Rentabilidad Actual-Final',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta el registro',
    idCiaUsuarioAlta int                                 not null comment 'idCiaEmpleado del usuario que da de alta el registro ',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se hace alguna modificaciÃ³n',
    idCiaUsuarioModi int                                 null comment 'idCiaEmpleado del usuario que realiza la modificaciÃ³n',
    constraint rt_estados_rentabilidad_pr_proyectos
        foreign key (idProyecto) references PR_PROYECTOS (idProyecto)
)
    comment 'Tabla de que contiene la informaciÃ³n general de rentabilidad de los proyectos de la compaÃ±Ã­a';

create definer = root@`%` trigger rt_estados_rentabilidad_after_delete
    after delete
    on RT_ESTADOS_RENTABILIDAD
    for each row
BEGIN
    INSERT INTO RT_ESTADOS_RENTABILIDAD_H
    SET idProyecto       = OLD.idProyecto,
        valorOferta      = OLD.valorOferta,
        rentMinObjetivo  = OLD.rentMinObjetivo,
        rentInicial      = OLD.rentInicial,
        rentActualFinal  = OLD.rentActualFinal,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = OLD.fechaModi,
        idCiaUsuarioModi = OLD.idCiaUsuarioModi,
        fechaBorrado     = CURRENT_TIMESTAMP();
END;

create definer = root@`%` trigger rt_estados_rentabilidad_after_insert
    after insert
    on RT_ESTADOS_RENTABILIDAD
    for each row
BEGIN
    INSERT INTO RT_ESTADOS_RENTABILIDAD_H
    SET idProyecto       = NEW.idProyecto,
        valorOferta      = NEW.valorOferta,
        rentMinObjetivo  = NEW.rentMinObjetivo,
        rentInicial      = NEW.rentInicial,
        rentActualFinal  = NEW.rentActualFinal,
        fechaAlta        = NEW.fechaAlta,
        idCiaUsuarioAlta = NEW.idCiaUsuarioAlta;
END;

create definer = root@`%` trigger rt_estados_rentabilidad_after_update
    after update
    on RT_ESTADOS_RENTABILIDAD
    for each row
BEGIN
    INSERT INTO RT_ESTADOS_RENTABILIDAD_H
    SET idProyecto       = OLD.idProyecto,
        valorOferta      = OLD.valorOferta,
        rentMinObjetivo  = OLD.rentMinObjetivo,
        rentInicial      = OLD.rentInicial,
        rentActualFinal  = OLD.rentActualFinal,
        fechaAlta        = OLD.fechaAlta,
        idCiaUsuarioAlta = OLD.idCiaUsuarioAlta,
        fechaModi        = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi = NEW.idCiaUsuarioModi;
END;

create table RT_ESTADOS_RENTABILIDAD_H
(
    idEstadoRentH    int auto_increment comment 'ID autoincremental para la tabla histÃ³rico'
        primary key,
    idProyecto       int(5)                              not null comment 'ID del proyecto asociado',
    valorOferta      decimal(11, 2)                      null comment 'Valor de la oferta',
    rentMinObjetivo  decimal(5, 2)                       null comment '% Rentabilidad Minima Objetivo',
    rentInicial      decimal(5, 2)                       null comment '% Rentabilidad Inicial del Proyecto',
    rentActualFinal  decimal(5, 2)                       null comment '% Rentabilidad Actual-Final',
    fechaAlta        timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta el registro',
    idCiaUsuarioAlta int                                 not null comment 'idCiaEmpleado del usuario que da de alta el registro ',
    fechaModi        timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se hace alguna modificaciÃ³n',
    idCiaUsuarioModi int                                 null comment 'idCiaEmpleado del usuario que realiza la modificaciÃ³n',
    fechaBorrado     timestamp                           null comment 'fecha en la que se  ha borrado un registro de la tabla'
)
    comment 'Tabla que almacena el histÃ³rico de RT_ESTADOS_RENTABILIDAD';

create table VC_PERIODOS_VACACIONES
(
    idPeriodoVacaciones   int(5) auto_increment comment 'Identificador unico del periodo de vacaciones'
        primary key,
    idSolicitudVacaciones int(5)                              not null comment 'Identificador unico de la solicitud de vacaciones',
    idCiaEmpleado         int(5)                              not null comment 'IdCia del empleado asociado a la solicitud de vacaciones',
    fechaInicio           date                                not null comment 'Fecha de inicio de los dias de vacaciones solicitados',
    fechaFin              date                                not null comment 'Fecha de finalizacion de los dias de vacaciones solicitados',
    fechaAlta             timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta el registro',
    idCiaUsuarioAlta      int(5)                              not null comment 'IdCia del empleado que ha dado de alta el registro',
    fechaModi             timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se ha modificado el registro',
    idCiaUsuarioModi      int(5)                              null comment 'IdCia del empleado que ha modificado el registro',
    constraint fk_vc_periodos_vacaciones_em_empleados
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_vc_solicitudes_vacaciones_em_empleados_idCiaEmpleado
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_vc_solicitudes_vacaciones_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_vc_solicitudes_vacaciones_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado)
)
    comment 'Tabla para insertar las solicitudes de vacaciones de los empleados';

create index fk_vc_solicitudes_vacaciones_em_empleados_idCiaUsuarioAlta_idx
    on VC_PERIODOS_VACACIONES (idCiaUsuarioAlta);

create index fk_vc_solicitudes_vacaciones_em_empleados_idCiaUsuarioModi_idx
    on VC_PERIODOS_VACACIONES (idCiaUsuarioModi);

create index fk_vc_solicitudes_vacaciones_em_empleados_idx
    on VC_PERIODOS_VACACIONES (idCiaEmpleado);

create table VC_SOLICITUDES_VACACIONES
(
    idSolicitudVacaciones       int(5) auto_increment comment 'Identificador unico de la solicitud de vacaciones'
        primary key,
    idCiaEmpleado               int(5)                              not null comment 'IdCia del empleado asociado a la solicitud de vacaciones',
    idEstadoVacaciones          int(5)                              not null comment 'Id asociado al estado actual en el que se encuentra la solicitud de vacaciones',
    descripcion                 varchar(300)                        null comment 'Descripcion o mensaje breve a cerca de la solicitud',
    fechaAlta                   timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta el registro',
    idCiaUsuarioAlta            int(5)                              not null comment 'IdCia del empleado que ha dado de alta el registro',
    fechaModi                   timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se ha modificado el registro',
    idCiaUsuarioModi            int(5)                              null comment 'IdCia del empleado que ha modificado el registro',
    diasPasadoConsumidos        int                                 null comment 'Dias de vacaciones pendientes del aÃ±o pasado consumidos en la solicitud',
    diasPresenteConsumidos      int                                 null comment 'Dias de vacaciones del aÃ±o en curso consumidos en la solicitud',
    diasSobreEsfuerzoConsumidos int(4)                              null comment 'Dias de vacaciones por sobreesfuerzo consumidos',
    constraint fk_vc_solicitudes_vacaciones_ct_estados_vacaciones
        foreign key (idEstadoVacaciones) references CT_ESTADOS_VACACIONES (idEstadoVacaciones),
    constraint fk_vc_solicitudes_vacaciones_em_empleados
        foreign key (idCiaEmpleado) references EM_EMPLEADOS (idCiaEmpleado)
);

create definer = intranet@`%` trigger vc_solicitudes_vacaciones_after_insert
    after insert
    on VC_SOLICITUDES_VACACIONES
    for each row
BEGIN
    INSERT INTO VC_SOLICITUDES_VACACIONES_H
    SET idSolicitudVacaciones  = NEW.idSolicitudVacaciones,
        idCiaEmpleado          = NEW.idCiaEmpleado,
        idEstadoVacaciones     = NEW.idEstadoVacaciones,
        descripcion            = NEW.descripcion,
        diasPasadoConsumidos   = NEW.diasPasadoConsumidos,
        diasPresenteConsumidos = NEW.diasPresenteConsumidos,
        fechaAlta              = NEW.fechaAlta,
        idCiaUsuarioAlta       = NEW.idCiaUsuarioAlta,
        fechaModi              = NEW.fechaModi,
        idCiaUsuarioModi       = NEW.idCiaUsuarioModi;
END;

create definer = intranet@`%` trigger vc_solicitudes_vacaciones_before_update
    before update
    on VC_SOLICITUDES_VACACIONES
    for each row
BEGIN
    INSERT INTO VC_SOLICITUDES_VACACIONES_H
    SET idSolicitudVacaciones  = OLD.idSolicitudVacaciones,
        idCiaEmpleado          = OLD.idCiaEmpleado,
        idEstadoVacaciones     = NEW.idEstadoVacaciones,
        descripcion            = NEW.descripcion,
        diasPasadoConsumidos   = OLD.diasPasadoConsumidos,
        diasPresenteConsumidos = OLD.diasPresenteConsumidos,
        fechaAlta              = OLD.fechaAlta,
        idCiaUsuarioAlta       = OLD.idCiaUsuarioAlta,
        fechaModi              = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi       = NEW.idCiaUsuarioModi;
END;

create table VC_SOLICITUDES_VACACIONES_H
(
    idSolicitudVacacionesH      int(5) auto_increment comment 'Identificador unico de la solicitud de vacaciones'
        primary key,
    idSolicitudVacaciones       int(5)                              not null comment 'Identificador unico de la solicitud de vacaciones',
    idCiaEmpleado               int(5)                              not null comment 'IdCia del empleado asociado a la solicitud de vacaciones',
    idEstadoVacaciones          int(5)                              not null comment 'Id asociado al estado actual en el que se encuentra la solicitud de vacaciones',
    descripcion                 varchar(300)                        null comment 'Descripcion o mensaje breve a cerca de la solicitud',
    fechaAlta                   timestamp default CURRENT_TIMESTAMP not null comment 'Fecha en la que se da de alta el registro',
    idCiaUsuarioAlta            int(5)                              not null comment 'IdCia del empleado que ha dado de alta el registro',
    fechaModi                   timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se ha modificado el registro',
    idCiaUsuarioModi            int(5)                              null comment 'IdCia del empleado que ha modificado el registro',
    diasPasadoConsumidos        int                                 null comment 'Dias de vacaciones pendientes del aÃ±o pasado consumidos en la solicitud',
    diasPresenteConsumidos      int                                 null comment 'Dias de vacaciones del aÃ±o en curso consumidos en la solicitud',
    diasSobreEsfuerzoConsumidos int(4)                              null comment 'Dias de vacaciones por sobreesfuerzo consumidos'
);

create table VC_SOLICITUDES_VACACIONES_PROYECTO
(
    idSolicitudVacacionesProyecto int auto_increment comment 'Identificador unico para el registro en esta tabla'
        primary key,
    idSolicitudVacaciones         int                                 not null comment 'Identificador unico de la solicitud de vacaciones con el proyecto que tiene relaciÃ³n, esta columna tiene FK a la tabla VC_SOLICITUDES_VACACIONES',
    idProyecto                    int                                 not null comment 'Id del proyecto al que afecta la solicitud de vacaciones. Con FK a PR_PROYECTOS',
    idEstadoVacaciones            int                                 null comment 'Id del estado de la solicitud. Cuando un PL valida una solicitud se cambia el estado solo en los registros en los que el id del proyecto corresponde al de los proyectos de los que el PL es RT. Asi se puede hacer un seguimiento de que PL han validado y cuales faltan por validar.',
    fechaAlta                     timestamp default CURRENT_TIMESTAMP not null,
    idCiaUsuarioAlta              int                                 not null comment 'IdCia del empleado que ha dado de alta el registro',
    fechaModi                     timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se ha modificado el registro',
    idCiaUsuarioModi              int                                 null comment 'IdCia del empleado que ha modificado el registro',
    constraint fk_vc_sol_vacaciones_pr_ct_estados_vacaciones_idEstadoVacaciones
        foreign key (idEstadoVacaciones) references CT_ESTADOS_VACACIONES (idEstadoVacaciones),
    constraint fk_vc_sol_vacaciones_pr_em_empleados_idCiaUsuarioAlta
        foreign key (idCiaUsuarioAlta) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_vc_sol_vacaciones_pr_em_empleados_idCiaUsuarioModi
        foreign key (idCiaUsuarioModi) references EM_EMPLEADOS (idCiaEmpleado),
    constraint fk_vc_sol_vacaciones_pr_pr_proyectos_idProyecto
        foreign key (idProyecto) references PR_PROYECTOS (idProyecto),
    constraint fk_vc_sol_vacaciones_pr_vc_sol_vacaciones_idSolicitudVacaciones
        foreign key (idSolicitudVacaciones) references VC_SOLICITUDES_VACACIONES (idSolicitudVacaciones)
)
    comment 'Tabla que almacena registros para relacionar las solicitudes de vacaciones realizadas con los proyectos en los que participa el empleado y asi saber que PLs tienen que validar las vacaciones'
    collate = utf8_bin;

create index idx_idCiaUsuarioAlta
    on VC_SOLICITUDES_VACACIONES_PROYECTO (idCiaUsuarioAlta);

create index idx_idCiaUsuarioModi
    on VC_SOLICITUDES_VACACIONES_PROYECTO (idCiaUsuarioModi);

create index idx_idEstadoVacaciones
    on VC_SOLICITUDES_VACACIONES_PROYECTO (idEstadoVacaciones);

create index idx_idProyecto
    on VC_SOLICITUDES_VACACIONES_PROYECTO (idProyecto);

create index idx_idSolicitudVacaciones
    on VC_SOLICITUDES_VACACIONES_PROYECTO (idSolicitudVacaciones);

create definer = intranet@`%` trigger vc_solicitudes_vacaciones_proyecto_after_insert
    after insert
    on VC_SOLICITUDES_VACACIONES_PROYECTO
    for each row
BEGIN
    INSERT INTO VC_SOLICITUDES_VACACIONES_PROYECTO_H
    SET idSolicitudVacacionesProyecto = NEW.idSolicitudVacacionesProyecto,
        idSolicitudVacaciones         = NEW.idSolicitudVacaciones,
        idProyecto                    = NEW.idProyecto,
        idEstadoVacaciones            = NEW.idEstadoVacaciones,
        fechaAlta                     = NEW.fechaAlta,
        idCiaUsuarioAlta              = NEW.idCiaUsuarioAlta,
        fechaModi                     = NEW.fechaModi,
        idCiaUsuarioModi              = NEW.idCiaUsuarioModi;
END;

create definer = intranet@`%` trigger vc_solicitudes_vacaciones_proyecto_before_update
    before update
    on VC_SOLICITUDES_VACACIONES_PROYECTO
    for each row
BEGIN
    INSERT INTO VC_SOLICITUDES_VACACIONES_PROYECTO_H
    SET idSolicitudVacacionesProyecto = OLD.idSolicitudVacacionesProyecto,
        idSolicitudVacaciones         = OLD.idSolicitudVacaciones,
        idProyecto                    = OLD.idProyecto,
        idEstadoVacaciones            = OLD.idEstadoVacaciones,
        fechaAlta                     = OLD.fechaAlta,
        idCiaUsuarioAlta              = OLD.idCiaUsuarioAlta,
        fechaModi                     = CURRENT_TIMESTAMP(),
        idCiaUsuarioModi              = NEW.idCiaUsuarioModi;
END;

create table VC_SOLICITUDES_VACACIONES_PROYECTO_H
(
    idSolicitudVacacionesProyectoH int auto_increment comment 'Identificador unico para el registro en esta tabla'
        primary key,
    idSolicitudVacacionesProyecto  int                                 null comment 'Identificador unico para el registro en la tabla VC_SOLICITUDES_VACACIONES_PROYECTO',
    idSolicitudVacaciones          int                                 null comment 'Identificador unico de la solicitud de vacaciones con el proyecto que tiene relaciÃ³n, esta columna tiene FK a la tabla VC_SOLICITUDES_VACACIONES',
    idProyecto                     int                                 null comment 'Id del proyecto al que afecta la solicitud de vacaciones. Con FK a PR_PROYECTOS',
    idEstadoVacaciones             int                                 null comment 'Id del estado de la solicitud. Cuando un PL valida una solicitud se cambia el estado solo en los registros en los que el id del proyecto corresponde al de los proyectos de los que el PL es RT. Asi se puede hacer un seguimiento de que PL han validado y cuales faltan por validar.',
    fechaAlta                      timestamp default CURRENT_TIMESTAMP not null,
    idCiaUsuarioAlta               int                                 null comment 'IdCia del empleado que ha dado de alta el registro',
    fechaModi                      timestamp                           null on update CURRENT_TIMESTAMP comment 'Fecha en la que se ha modificado el registro',
    idCiaUsuarioModi               int                                 null comment 'IdCia del empleado que ha modificado el registro'
)
    comment 'Tabla historico para VC_SOLICITUDES_VACACIONES_PROYECTO' collate = utf8_bin;

