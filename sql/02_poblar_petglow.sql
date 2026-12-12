SET NAMES utf8mb4;

USE petglow2026;

-- =============================================
-- DATOS DE PRUEBA PETGLOW (ficticios, C8)
-- Ejecutar DESPUÉS de 01_crear_petglow.sql, con las tablas vacías
-- =============================================


-- =============================================
-- INSERTAR TUTORES
-- =============================================

-- codigo, nombre completo, teléfono (9 dígitos)

INSERT INTO tutor (
    codigo,
    nombre_completo,
    telefono
) VALUES
    ('T-001', 'Camila Rojas Fuentes',   '912345678'),
    ('T-002', 'Diego Morales Soto',     '987654321'),
    ('T-003', 'Valentina Pérez Muñoz',  '956781234'),
    ('T-004', 'Matías González Lagos',  '934567812');


-- =============================================
-- INSERTAR MASCOTAS
-- =============================================

-- id, nombre, raza, tamaño, edad, condición de salud, requiere cuidado, tutor

INSERT INTO mascota (
    id,
    nombre,
    raza,
    tamano,
    edad_anios,
    condicion_salud,
    requiere_cuidado,
    tutor_codigo
) VALUES
    (1, 'Toby',  'Poodle',           'PEQUENO',  4, NULL,                                    FALSE, 'T-001'),
    (2, 'Luna',  'Golden Retriever', 'GRANDE',   6, 'Piel sensible, alergia a perfumes',     TRUE,  'T-001'),
    (3, 'Rocky', 'Bulldog Francés',  'MEDIANO',  3, 'Problemas respiratorios leves',         TRUE,  'T-002'),
    (4, 'Maya',  'Schnauzer',        'MEDIANO',  8, NULL,                                    FALSE, 'T-003'),
    (5, 'Coco',  'Chihuahua',        'PEQUENO', 12, 'Cardiopatía, evitar estrés prolongado', TRUE,  'T-003'),
    (6, 'Bruno', 'Pastor Alemán',    'GRANDE',   5, NULL,                                    FALSE, 'T-004');


-- =============================================
-- INSERTAR ÓRDENES DE ATENCIÓN (datos comunes)
-- =============================================

-- código, mascota, tipo de servicio, estado
-- T-001 (Toby + Luna) suma 3 órdenes -> se le aplica el descuento R4

INSERT INTO orden_atencion (
    codigo,
    mascota_id,
    tipo_servicio,
    estado
) VALUES
    ('PG-0001', 1, 'BANO',     'REGISTRADA'),
    ('PG-0002', 2, 'BANO',     'EN_ATENCION'),
    ('PG-0003', 1, 'CORTE',    'FINALIZADA'),
    ('PG-0004', 3, 'LIMPIEZA', 'REGISTRADA'),
    ('PG-0005', 4, 'CORTE',    'EN_ATENCION'),
    ('PG-0006', 5, 'LIMPIEZA', 'FINALIZADA'),
    ('PG-0007', 6, 'BANO',     'REGISTRADA'),
    ('PG-0008', 6, 'CORTE',    'REGISTRADA');


-- =============================================
-- INSERTAR DATOS PROPIOS DE CADA SUBTIPO
-- (el código debe ser de una orden con el mismo tipo_servicio)
-- =============================================

-- código, shampoo, secado, perfume, deslanado

INSERT INTO bano (
    codigo_orden,
    tipo_shampoo,
    tipo_secado,
    incluye_perfume,
    incluye_deslanado
) VALUES
    ('PG-0001', 'ESTANDAR',      'SECADOR', TRUE,  FALSE),
    ('PG-0002', 'PIEL_SENSIBLE', 'TOALLA',  FALSE, TRUE),
    ('PG-0007', 'ESTANDAR',      'SECADOR', FALSE, TRUE);


-- código, acabado de uñas, cepillado, oídos, lagrimales

INSERT INTO limpieza (
    codigo_orden,
    acabado_una,
    metodo_cepillado,
    limpieza_oidos,
    limpieza_lagrimales
) VALUES
    ('PG-0004', 'CORTE_LIMADO',   'DEDAL',   TRUE,  TRUE),
    ('PG-0006', 'CORTE_LIMPIEZA', 'CEPILLO', FALSE, TRUE);


-- código, tipo de corte, enredos, largo (cm), accesorio

INSERT INTO corte (
    codigo_orden,
    tipo_corte,
    nivel_enredos,
    largo_pelo_cm,
    accesorio
) VALUES
    ('PG-0003', 'ESTILO',    'LEVE',     3, 'MONO'),
    ('PG-0005', 'SANITARIO', 'MODERADO', 5, 'NINGUNO'),
    ('PG-0008', 'SANITARIO', 'ALTO',     2, 'PANOLETA');


-- =============================================
-- VERIFICAR REGISTROS
-- =============================================

SELECT * FROM tutor;

SELECT * FROM mascota;

-- Vista completa: cada orden con su mascota y su tutor
SELECT o.codigo,
       o.tipo_servicio,
       o.estado,
       m.nombre  AS mascota,
       m.tamano,
       t.codigo  AS tutor,
       t.nombre_completo
  FROM orden_atencion o
  JOIN mascota m ON m.id = o.mascota_id
  JOIN tutor   t ON t.codigo = m.tutor_codigo
 ORDER BY o.codigo;

-- Cantidad de órdenes por tutor (R4: 3 o más = descuento)
SELECT t.codigo,
       t.nombre_completo,
       COUNT(o.codigo) AS cantidad_ordenes
  FROM tutor t
  LEFT JOIN mascota m        ON m.tutor_codigo = t.codigo
  LEFT JOIN orden_atencion o ON o.mascota_id = m.id
 GROUP BY t.codigo, t.nombre_completo
 ORDER BY t.codigo;
