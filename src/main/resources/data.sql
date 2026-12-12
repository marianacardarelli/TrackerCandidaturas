
create table if not exists Empresa
(
    id             bigint auto_increment primary key,
    nombre         varchar(100) not null unique,
    sector         varchar(100) null,
    web            varchar(255) null,
    fecha_registro date         not null default (current_date)
    );

create table if not exists Oferta
(
    id                bigint auto_increment primary key,
    id_empresa        bigint       not null,
    titulo            varchar(150) not null,
    descripcion       varchar(2000) null,
    estado            varchar(20)  not null default 'pendiente',
    fecha_postulacion date         null,
    enlace            varchar(500) null,
    salario           double       null,
    constraint fk_oferta_empresa foreign key (id_empresa) references Empresa (id) on delete restrict,
    index idx_oferta_estado (estado),
    index idx_oferta_fecha (fecha_postulacion)
    );

create table if not exists Entrevista
(
    id         bigint auto_increment primary key,
    id_oferta  bigint       not null,
    fecha      date         not null,
    tipo       varchar(20)  not null,
    notas      varchar(1000) null,
    resultado  varchar(20)  not null default 'pendiente',
    constraint fk_entrevista_oferta foreign key (id_oferta) references Oferta (id) on delete cascade
    );

create table if not exists Nota
(
    id         bigint auto_increment primary key,
    id_oferta  bigint        not null,
    contenido  varchar(1000) not null,
    fecha      date          not null default (current_date),
    constraint fk_nota_oferta foreign key (id_oferta) references Oferta (id) on delete cascade
    );

create table if not exists Contacto
(
    id             bigint auto_increment primary key,
    id_empresa     bigint        not null,
    nombre         varchar(100)  not null,
    email          varchar(150)  not null,
    telefono       varchar(20)   null,
    puesto         varchar(100)  not null,
    fecha_contacto date          not null default (current_date),
    notas          varchar(1000) null,
    constraint fk_contacto_empresa foreign key (id_empresa) references Empresa (id) on delete restrict
    );
