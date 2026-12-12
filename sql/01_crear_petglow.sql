SET NAMES utf8mb4;

USE petglow2026;

-- =============================================
-- MODELO RELACIONAL PETGLOW
--   tutor 1 ── N mascota 1 ── N orden_atencion
--   orden_atencion 1 ── 1 (bano | limpieza | corte)
--
-- Herencia: tabla común (orden_atencion) + una tabla por subtipo
-- cuya PK es también FK a la orden. Así el código PG-XXXX es único
-- entre TODOS los servicios.
--
-- El precio NO se guarda: lo calcula Java (C2), incluyendo el
-- recargo por tamaño de la mascota y el descuento R4.
-- =============================================


-- =============================================
-- TABLA TUTOR (dueño de una o varias mascotas)
-- =============================================

CREATE TABLE IF NOT EXISTS tutor (
    codigo           CHAR(5)      NOT NULL,      -- T-001
    nombre_completo  VARCHAR(120) NOT NULL,
    telefono         CHAR(9)      NOT NULL,

    PRIMARY KEY (codigo),

    CONSTRAINT chk_tutor_codigo
        CHECK (REGEXP_LIKE(codigo, '^T-[0-9]{3}$')),

    CONSTRAINT chk_tutor_nombre
        CHECK (CHAR_LENGTH(TRIM(nombre_completo)) > 0),

    CONSTRAINT chk_tutor_telefono
        CHECK (REGEXP_LIKE(telefono, '^[0-9]{9}$'))

) ENGINE = InnoDB;


-- =============================================
-- TABLA MASCOTA (tabla principal: datos del perro y su salud)
-- =============================================

CREATE TABLE IF NOT EXISTS mascota (
    id                  INT          NOT NULL AUTO_INCREMENT,
    nombre              VARCHAR(60)  NOT NULL,
    raza                VARCHAR(60)  NOT NULL,
    tamano              VARCHAR(10)  NOT NULL,      -- define el recargo en baño y corte
    edad_anios          INT          NOT NULL,
    condicion_salud     VARCHAR(200) NULL,          -- alergias, problemas de piel, etc.
    requiere_cuidado    BOOLEAN      NOT NULL DEFAULT FALSE,
    tutor_codigo        CHAR(5)      NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_mascota_tutor
        FOREIGN KEY (tutor_codigo) REFERENCES tutor (codigo),

    CONSTRAINT chk_mascota_nombre
        CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),

    CONSTRAINT chk_mascota_raza
        CHECK (CHAR_LENGTH(TRIM(raza)) > 0),

    CONSTRAINT chk_mascota_tamano
        CHECK (tamano IN ('PEQUENO', 'MEDIANO', 'GRANDE')),

    CONSTRAINT chk_mascota_edad
        CHECK (edad_anios BETWEEN 0 AND 25)

) ENGINE = InnoDB;


-- =============================================
-- TABLA ORDEN_ATENCION (superclase, datos comunes C1)
-- El tutor de la orden se obtiene a través de la mascota.
-- =============================================

CREATE TABLE IF NOT EXISTS orden_atencion (
    codigo         CHAR(7)      NOT NULL,                       -- PG-0001 (C5)
    mascota_id     INT          NOT NULL,
    tipo_servicio  VARCHAR(10)  NOT NULL,                       -- BANO | LIMPIEZA | CORTE
    estado         VARCHAR(12)  NOT NULL DEFAULT 'REGISTRADA',  -- C6

    PRIMARY KEY (codigo),

    CONSTRAINT fk_orden_mascota
        FOREIGN KEY (mascota_id) REFERENCES mascota (id),

    CONSTRAINT chk_orden_codigo
        CHECK (REGEXP_LIKE(codigo, '^PG-[0-9]{4}$')),

    CONSTRAINT chk_orden_tipo
        CHECK (tipo_servicio IN ('BANO', 'LIMPIEZA', 'CORTE')),

    CONSTRAINT chk_orden_estado
        CHECK (estado IN ('REGISTRADA', 'EN_ATENCION', 'FINALIZADA'))

) ENGINE = InnoDB;


-- =============================================
-- TABLA BANO (subtipo)
-- precio: 20.000 + 5.000 si piel sensible + recargo por tamaño
-- =============================================

CREATE TABLE IF NOT EXISTS bano (
    codigo_orden       CHAR(7)      NOT NULL,
    tipo_shampoo       VARCHAR(15)  NOT NULL,
    tipo_secado        VARCHAR(10)  NOT NULL,
    incluye_perfume    BOOLEAN      NOT NULL DEFAULT FALSE,
    incluye_deslanado  BOOLEAN      NOT NULL DEFAULT FALSE,

    PRIMARY KEY (codigo_orden),

    CONSTRAINT fk_bano_orden
        FOREIGN KEY (codigo_orden) REFERENCES orden_atencion (codigo)
        ON DELETE CASCADE,

    CONSTRAINT chk_bano_shampoo
        CHECK (tipo_shampoo IN ('ESTANDAR', 'PIEL_SENSIBLE')),

    CONSTRAINT chk_bano_secado
        CHECK (tipo_secado IN ('TOALLA', 'SECADOR'))

) ENGINE = InnoDB;


-- =============================================
-- TABLA LIMPIEZA (subtipo)
-- precio: 12.000 + 3.000 si limado (sin recargo por tamaño)
-- =============================================

CREATE TABLE IF NOT EXISTS limpieza (
    codigo_orden         CHAR(7)      NOT NULL,
    acabado_una          VARCHAR(15)  NOT NULL,
    metodo_cepillado     VARCHAR(10)  NOT NULL,
    limpieza_oidos       BOOLEAN      NOT NULL DEFAULT FALSE,
    limpieza_lagrimales  BOOLEAN      NOT NULL DEFAULT FALSE,

    PRIMARY KEY (codigo_orden),

    CONSTRAINT fk_limpieza_orden
        FOREIGN KEY (codigo_orden) REFERENCES orden_atencion (codigo)
        ON DELETE CASCADE,

    CONSTRAINT chk_limpieza_acabado
        CHECK (acabado_una IN ('CORTE_LIMPIEZA', 'CORTE_LIMADO')),

    CONSTRAINT chk_limpieza_cepillado
        CHECK (metodo_cepillado IN ('CEPILLO', 'DEDAL'))

) ENGINE = InnoDB;


-- =============================================
-- TABLA CORTE (subtipo)
-- precio: 24.000 + 8.000 si corte de estilo + recargo por tamaño
-- =============================================

CREATE TABLE IF NOT EXISTS corte (
    codigo_orden   CHAR(7)      NOT NULL,
    tipo_corte     VARCHAR(10)  NOT NULL,
    nivel_enredos  VARCHAR(10)  NOT NULL,
    largo_pelo_cm  INT          NOT NULL,      -- largo final deseado
    accesorio      VARCHAR(10)  NOT NULL DEFAULT 'NINGUNO',

    PRIMARY KEY (codigo_orden),

    CONSTRAINT fk_corte_orden
        FOREIGN KEY (codigo_orden) REFERENCES orden_atencion (codigo)
        ON DELETE CASCADE,

    CONSTRAINT chk_corte_tipo
        CHECK (tipo_corte IN ('SANITARIO', 'ESTILO')),

    CONSTRAINT chk_corte_enredos
        CHECK (nivel_enredos IN ('LEVE', 'MODERADO', 'ALTO')),

    CONSTRAINT chk_corte_largo
        CHECK (largo_pelo_cm BETWEEN 1 AND 15),

    CONSTRAINT chk_corte_accesorio
        CHECK (accesorio IN ('NINGUNO', 'MONO', 'PANOLETA'))

) ENGINE = InnoDB;


-- =============================================
-- PERMISOS DEL USUARIO DE LA APLICACIÓN
-- =============================================

REVOKE ALL PRIVILEGES
ON petglow2026.*
FROM 'petglow2026'@'%';

GRANT SELECT, INSERT, UPDATE, DELETE
ON petglow2026.*
TO 'petglow2026'@'%';


-- =============================================
-- CONSULTAS DE APOYO (las usa Java)
-- =============================================

-- R4: cantidad de órdenes de un tutor, sumando TODAS sus mascotas
--     (3 o más = 10% de descuento en cada una de esas órdenes)
-- SELECT COUNT(*) FROM orden_atencion o
--   JOIN mascota m ON m.id = o.mascota_id
--  WHERE m.tutor_codigo = ?;

-- Siguiente código PG-XXXX
-- SELECT CONCAT('PG-', LPAD(COALESCE(MAX(CAST(SUBSTRING(codigo, 4) AS UNSIGNED)), 0) + 1, 4, '0'))
--   FROM orden_atencion;


-- =============================================
-- VERIFICACIÓN
-- =============================================

SHOW TABLES;

SHOW GRANTS FOR 'petglow2026'@'%';
