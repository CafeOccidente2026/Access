-- RF-29 Contabilizado (7-dic, el area lo reabre): la web arma ArchPlano y ArchPlanoDS como el Access central
-- (CENTRAL2026, Form_MENUS COMPRAS.Comando18) y marca las compras contabilizadas (COMPRAS.Contab).

-- 1. Marca de contabilizado: todo lo que ya existe (Access y el ensayo) queda contabilizado; lo nuevo entra en 0.
ALTER TABLE compras_cafe_seco ADD COLUMN contab boolean NOT NULL DEFAULT true;
ALTER TABLE compras_cafe_verde ADD COLUMN contab boolean NOT NULL DEFAULT true;
ALTER TABLE compras_pasilla ADD COLUMN contab boolean NOT NULL DEFAULT true;
ALTER TABLE compras_cafe_seco ALTER COLUMN contab SET DEFAULT false;
ALTER TABLE compras_cafe_verde ALTER COLUMN contab SET DEFAULT false;
ALTER TABLE compras_pasilla ALTER COLUMN contab SET DEFAULT false;
CREATE INDEX ix_compras_cafe_seco_por_contabilizar ON compras_cafe_seco (agencia_id) WHERE NOT contab;
CREATE INDEX ix_compras_cafe_verde_por_contabilizar ON compras_cafe_verde (agencia_id) WHERE NOT contab;
CREATE INDEX ix_compras_pasilla_por_contabilizar ON compras_pasilla (agencia_id) WHERE NOT contab;

-- 2. Cedula de quien registro la compra (en Access, COMPRAS.Fiel): va en la Secuencia 6. La pone la base al insertar,
-- desde el usuario que la crea, para que ninguna forma de crear una compra la olvide. Las de antes quedan vacias:
-- ya estan contabilizadas.
ALTER TABLE compras_cafe_seco ADD COLUMN cedula_registro character varying(20);
ALTER TABLE compras_cafe_verde ADD COLUMN cedula_registro character varying(20);
ALTER TABLE compras_pasilla ADD COLUMN cedula_registro character varying(20);
CREATE FUNCTION tg_cedula_registro() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.cedula_registro IS NULL THEN
        NEW.cedula_registro := (SELECT cedula FROM usuarios WHERE id = NEW.creado_por_usuario_id);
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER tg_compras_cafe_seco_cedula_registro BEFORE INSERT ON compras_cafe_seco
    FOR EACH ROW EXECUTE FUNCTION tg_cedula_registro();
CREATE TRIGGER tg_compras_cafe_verde_cedula_registro BEFORE INSERT ON compras_cafe_verde
    FOR EACH ROW EXECUTE FUNCTION tg_cedula_registro();
CREATE TRIGGER tg_compras_pasilla_cedula_registro BEFORE INSERT ON compras_pasilla
    FOR EACH ROW EXECUTE FUNCTION tg_cedula_registro();

-- 3. Lineas de cada archivo y tipo de compra (las cuentas que el central tiene dentro de sus consultas). El valor de
-- cada linea sale de la compra segun concepto; cedula: la del vendedor o la de quien registro; centro de costo: el
-- de la agencia o la ciudad del tercero (Asociados.Ciu en Access). CV = cafe verde, de cualquier fondo.
CREATE TABLE cuentas_contabilizado (
    id bigserial,
    archivo character varying(5) NOT NULL,
    tipo character varying(2) NOT NULL,
    secuencia smallint NOT NULL,
    concepto character varying(20) NOT NULL,
    descripcion character varying(60) NOT NULL,
    cuenta character varying(20) NOT NULL,
    deb_cred character(1) NOT NULL,
    forma_de_pago character varying(10) NOT NULL DEFAULT '',
    cedula character varying(10) NOT NULL DEFAULT 'VENDEDOR',
    centro_costo character varying(10) NOT NULL DEFAULT 'AGENCIA',
    con_producto boolean NOT NULL DEFAULT false,
    CONSTRAINT pk_cuentas_contabilizado PRIMARY KEY (id),
    CONSTRAINT uq_cuentas_contabilizado_archivo_tipo_secuencia UNIQUE (archivo, tipo, secuencia),
    CONSTRAINT ck_cuentas_contabilizado_archivo CHECK (archivo IN ('PLANO', 'DS')),
    CONSTRAINT ck_cuentas_contabilizado_tipo CHECK (tipo IN ('RP', 'LF', 'CV')),
    CONSTRAINT ck_cuentas_contabilizado_concepto CHECK (concepto IN ('VR_INVENTARIO', 'APORTE_SOCIO', 'DESCUENTO_COOP',
        'RETEFUENTE', 'DESCUENTO_FRO', 'NETO_A_PAGAR', 'OTROS_DESCUENTOS')),
    CONSTRAINT ck_cuentas_contabilizado_deb_cred CHECK (deb_cred IN ('D', 'C')),
    CONSTRAINT ck_cuentas_contabilizado_cedula CHECK (cedula IN ('VENDEDOR', 'REGISTRO')),
    CONSTRAINT ck_cuentas_contabilizado_centro_costo CHECK (centro_costo IN ('AGENCIA', 'CIUDAD'))
);

INSERT INTO cuentas_contabilizado (archivo, tipo, secuencia, concepto, descripcion, cuenta, deb_cred, forma_de_pago,
    cedula, centro_costo, con_producto)
SELECT 'PLANO', t.tipo, s.secuencia, s.concepto,
       CASE WHEN s.secuencia = 6 AND t.tipo = 'LF' THEN 'COMPRA CAFE LFTO' ELSE s.descripcion END,
       CASE WHEN s.secuencia = 6 AND t.tipo = 'LF' THEN '1630152000' ELSE s.cuenta END,
       s.deb_cred, s.forma_de_pago, s.cedula, s.centro_costo, s.con_producto
FROM (VALUES ('RP'), ('LF'), ('CV')) t(tipo)
CROSS JOIN (VALUES
    (1, 'VR_INVENTARIO', 'CTA POR PAGAR DCTO SOPORTE', '2420051600', 'D', '', 'VENDEDOR', 'AGENCIA', true),
    (2, 'APORTE_SOCIO', 'APORTE SOCIO POR COMPRA CAFE', '3105050100', 'C', '', 'VENDEDOR', 'CIUDAD', false),
    (3, 'DESCUENTO_COOP', 'DESCUENTO COOPERATIVO P/COMPRA CAFE', '4230950100', 'C', '', 'VENDEDOR', 'AGENCIA', false),
    (4, 'RETEFUENTE', 'RETEFUENTE P/COMPRA CAFE', '2445400200', 'C', '', 'VENDEDOR', 'AGENCIA', false),
    (5, 'DESCUENTO_FRO', 'DCTO FINANCIERO P/COMPRA CAFE', '4240900800', 'C', '', 'VENDEDOR', 'AGENCIA', false),
    (6, 'NETO_A_PAGAR', 'COMPRA CAFE RP', '1630151500', 'C', 'VALIDA', 'REGISTRO', 'AGENCIA', false),
    (7, 'OTROS_DESCUENTOS', 'ABONO CREDITOS CUENTA PUENTE', '1630951000', 'C', '', 'VENDEDOR', 'AGENCIA', false)
) s(secuencia, concepto, descripcion, cuenta, deb_cred, forma_de_pago, cedula, centro_costo, con_producto);

INSERT INTO cuentas_contabilizado (archivo, tipo, secuencia, concepto, descripcion, cuenta, deb_cred, forma_de_pago,
    cedula, centro_costo, con_producto)
SELECT 'DS', t.tipo, s.secuencia, 'VR_INVENTARIO', s.descripcion,
       CASE WHEN s.secuencia = 1 AND t.tipo = 'LF' THEN '1305142000' ELSE s.cuenta END,
       s.deb_cred, s.forma_de_pago, 'VENDEDOR', 'AGENCIA', s.secuencia = 1
FROM (VALUES ('RP'), ('LF'), ('CV')) t(tipo)
CROSS JOIN (VALUES
    (1, 'COMPRA CAFE', '1305142500', 'D', '0'),
    (2, 'CTA POR PAGAR DCTO SOPORTE', '2420051600', 'C', '112')
) s(secuencia, descripcion, cuenta, deb_cred, forma_de_pago);

-- 4. Codigos contables de cada agencia (en Access, columnas de cada compra; constantes por punto). nombre_plano es la
-- Agencia del archivo (la del central). cod_comp_ds: macro ActualizaDS. cuenta_sec6/descripcion_sec6: excepcion de la
-- Secuencia 6 de ArchPlano (Sec6BU2). Una agencia sin todos sus codigos no se deja contabilizar.
CREATE TABLE codigos_contables_agencia (
    agencia_id bigint NOT NULL,
    nombre_plano character varying(60),
    ccosto integer,
    sccosto integer,
    cod_vend integer,
    cod_ciudad integer,
    cod_bodega integer,
    tipo_comp character varying(2),
    cod_comp integer,
    cod_comp_ds integer,
    cuenta_sec6 character varying(20),
    descripcion_sec6 character varying(60),
    CONSTRAINT pk_codigos_contables_agencia PRIMARY KEY (agencia_id),
    CONSTRAINT fk_codigos_contables_agencia_agencia FOREIGN KEY (agencia_id) REFERENCES agencias(id)
);

INSERT INTO codigos_contables_agencia (agencia_id, nombre_plano, ccosto, sccosto, cod_vend, cod_ciudad, cod_bodega,
    tipo_comp, cod_comp, cod_comp_ds, cuenta_sec6, descripcion_sec6)
SELECT a.id, v.nombre_plano, v.ccosto, v.sccosto, v.cod_vend, v.cod_ciudad, v.cod_bodega, v.tipo_comp, v.cod_comp,
       v.cod_comp_ds, v.cuenta_sec6, v.descripcion_sec6
FROM agencias a JOIN (VALUES
    ('BUESACO1 OCCIDENTE', 'BUESACO1 OCCIDENTE', 14, 202, 1, 14, 1402, 'P', 24, 114, NULL, NULL),
    ('ANCUYA', 'ANCUYA', 1, 202, 1, 1, 102, 'P', 11, 101, NULL, NULL),
    ('CONSACA', 'CONSACA', 2, 202, 1, 2, 202, 'P', 12, 102, NULL, NULL),
    ('EL TAMBO', 'EL TAMBO', 3, 202, 1, 3, 302, 'P', 13, 103, NULL, NULL),
    ('LA FLORIDA', 'LA FLORIDA', 4, 202, 1, 4, 402, 'P', 14, 104, NULL, NULL),
    ('LINARES', 'LINARES', 5, 202, 1, 5, 502, 'P', 15, 105, NULL, NULL),
    ('MALLAMA', 'MALLAMA', 6, 202, 1, 6, 602, 'P', 16, 106, NULL, NULL),
    ('PASTO', 'PASTO SEDE', 7, 202, 1, 7, 702, 'P', 17, 107, NULL, NULL),
    ('PASTO LAS LUNAS', 'PASTO LAS LUNAS', 7, 202, 1, 7, 711, 'P', 37, 137, NULL, NULL),
    ('SAMANIEGO', 'SAMANIEGO', 8, 202, 1, 8, 802, 'P', 18, 108, NULL, NULL),
    ('SANDONA', 'SANDONA', 9, 202, 1, 9, 902, 'P', 19, 109, NULL, NULL),
    ('LOS ANDES', 'SOTOMAYOR', 10, 202, 1, 10, 1002, 'P', 20, 110, NULL, NULL),
    ('CHACHAGUI', 'CHACHAGUI', 12, 202, 1, 12, 1202, 'P', 22, 112, NULL, NULL),
    ('EL INGENIO', 'EL INGENIO', 13, 202, 1, 13, 1302, 'P', 23, 113, NULL, NULL),
    ('EL PEÑOL', 'EL PEÑOL', 15, 202, 1, 15, 1502, 'P', 25, 115, NULL, NULL),
    ('MATITUY', 'MATITUY', 16, 202, 1, 16, 1602, 'P', 26, 116, NULL, NULL),
    ('TUNJA', 'TUNJA', 17, 202, 1, 4, 1702, 'P', 27, 117, NULL, NULL),
    ('SANTA MARIA', 'SANTA MARIA', 19, 202, 1, 19, 1902, 'P', 29, 119, NULL, NULL),
    ('YACUANQUER', 'YACUANQUER', 26, 202, 1, 26, 2602, 'P', 36, 126, NULL, NULL),
    -- ActualizaDS no tiene consulta para Funes: su DS sale con el mismo CodComp, como en Access.
    ('FUNES', 'FUNES', 32, 202, 1, 32, 3202, 'P', 32, 32, NULL, NULL),
    -- Buesaco 2 no tiene compras en el central de 2026: faltan sus codigos (los completa el Administrador).
    ('BUESACO2', 'BUESACO2 OCCIDENTE', NULL, NULL, NULL, NULL, NULL, NULL, 28, 118, '1630950700', 'COMPRA CAFE')
) v(nombre_access, nombre_plano, ccosto, sccosto, cod_vend, cod_ciudad, cod_bodega, tipo_comp, cod_comp, cod_comp_ds,
    cuenta_sec6, descripcion_sec6) ON v.nombre_access = a.nombre_access;

-- 5. Cada contabilizado: quien, cuando, cuantas compras y el .zip generado (se puede volver a descargar).
CREATE TABLE contabilizaciones (
    id bigserial,
    creado_en timestamp with time zone NOT NULL,
    creado_por_usuario_id bigint NOT NULL,
    compras integer NOT NULL,
    lineas_plano integer NOT NULL,
    lineas_ds integer NOT NULL,
    archivo bytea NOT NULL,
    CONSTRAINT pk_contabilizaciones PRIMARY KEY (id),
    CONSTRAINT fk_contabilizaciones_creado_por_usuario FOREIGN KEY (creado_por_usuario_id) REFERENCES usuarios(id)
);

-- 6. Historial: generar un contabilizado y cambiar sus parametros.
ALTER TABLE historial_cambios DROP CONSTRAINT ck_historial_cambios_entidad;
ALTER TABLE historial_cambios ADD CONSTRAINT ck_historial_cambios_entidad CHECK (entidad IN
    ('REGISTRO_CONTROL', 'ANUNCIO', 'USUARIO', 'AGENCIA', 'PERMISO', 'TERCERO', 'REMESA', 'COMPRA_ANUNCIADA', 'COMPRA',
     'REMISION', 'CONTABILIZADO', 'PARAMETRO_CONTABLE'));
