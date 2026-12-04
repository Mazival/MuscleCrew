DROP DATABASE IF EXISTS MuscleCrew;
CREATE DATABASE MuscleCrew CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE MuscleCrew;

CREATE TABLE tipo_membresia (
    id_tipo     INT         NOT NULL,
    descripcion VARCHAR(35) NOT NULL,
    CONSTRAINT pk_tipo_membresia PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_membresia_desc UNIQUE (descripcion)
);

CREATE TABLE socio (
   rut             VARCHAR(12)  NOT NULL,
   nombre_completo VARCHAR(100) NOT NULL,
   telefono        VARCHAR(9)   NOT NULL,
   correo          VARCHAR(100) NOT NULL,
   CONSTRAINT pk_socio PRIMARY KEY (rut),
   CONSTRAINT ck_socio_rut CHECK (rut REGEXP '^[0-9]{7,8}-[0-9kK]$'),
    CONSTRAINT ck_socio_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

CREATE TABLE membresia (
   codigo                 VARCHAR(12)    NOT NULL,
   id_tipo                INT            NOT NULL,
   rut_socio              VARCHAR(12)    NOT NULL,
   fecha_inicio           INT            NOT NULL,
   duracion_meses         INT            NOT NULL,
   horario_acceso         VARCHAR(20)    NULL,
   eval_fisica            BOOLEAN        NULL,
   clases_semanales       INT            NULL,
   disciplina_principal   VARCHAR(25)    NULL,
   sesiones_mensuales     INT            NULL,
   objetivo_entrenamiento VARCHAR(30)    NULL,
   costo_mensual          DECIMAL(10, 2) NOT NULL,
   CONSTRAINT pk_membresia PRIMARY KEY (codigo),
   CONSTRAINT fk_membresia_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_membresia (id_tipo),
   CONSTRAINT fk_membresia_socio FOREIGN KEY (rut_socio) REFERENCES socio (rut)
       ON UPDATE CASCADE ON DELETE RESTRICT,
   CONSTRAINT ck_membresia_codigo CHECK (codigo REGEXP '^MEM-[SCP]-[0-9]{4}$'),
    CONSTRAINT ck_membresia_duracion CHECK (duracion_meses BETWEEN 1 AND 12),
    CONSTRAINT ck_membresia_clases CHECK (clases_semanales IS NULL OR clases_semanales BETWEEN 2 AND 7),
    CONSTRAINT ck_membresia_sesiones CHECK (sesiones_mensuales IS NULL OR sesiones_mensuales BETWEEN 4 AND 20)
);

INSERT INTO tipo_membresia (id_tipo, descripcion) VALUES (1, 'Plan Sala');
INSERT INTO tipo_membresia (id_tipo, descripcion) VALUES (2, 'Plan Clases Grupales');
INSERT INTO tipo_membresia (id_tipo, descripcion) VALUES (3, 'Plan Personalizado');

INSERT INTO socio (rut, nombre_completo, telefono, correo) VALUES
    ('18456789-2', 'Camila Andrea Soto', '987654321', 'camila.soto@ironpulse-demo.cl'),
    ('19234567-K', 'Matías Ignacio Rojas', '912345678', 'matias.rojas@ironpulse-demo.cl'),
    ('16789123-4', 'Valentina Paz Muñoz', '956781234', 'valentina.munoz@ironpulse-demo.cl');

INSERT INTO membresia (
    codigo, id_tipo, rut_socio, fecha_inicio, duracion_meses,
    horario_acceso, eval_fisica, clases_semanales, disciplina_principal,
    sesiones_mensuales, objetivo_entrenamiento, costo_mensual
) VALUES
    ('MEM-S-1001', 1, '18456789-2', 3, 6,
    'Full Day', TRUE, NULL, NULL, NULL, NULL, 37000.00),

    ('MEM-C-2001', 2, '18456789-2', 5, 3,
    'Horario Valle', NULL, 4, 'Funcional', NULL, NULL, 37000.00),

    ('MEM-P-3001', 3, '19234567-K', 8, 2,
    'Full Day', NULL, NULL, NULL, 8, 'Hipertrofia', 88000.00),

    ('MEM-S-1002', 1, '16789123-4', 1, 6,
    'Horario Valle', FALSE, NULL, NULL, NULL, NULL, 25000.00);
