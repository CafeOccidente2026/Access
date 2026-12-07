-- 7-dic (pedido del area): la remision y el anuncio llevan las iniciales del punto, como en Access (YA0611, YA4556),
-- no el prefijo DIAN del documento soporte (SDYA). El prefijo no siempre sale del Registro de Control (El Penol: DSPE
-- en el RegControl y PÑ en sus remisiones; Santa Maria: SDSM y STM), asi que se toma de las remisiones de Access.
-- Sin prefijo_punto la agencia no genera remisiones ni anuncios (el Administrador lo pone en Usuarios > Agencias).
ALTER TABLE agencias ADD COLUMN prefijo_punto character varying(5);
ALTER TABLE agencias ADD CONSTRAINT ck_agencias_prefijo_punto CHECK (prefijo_punto ~ '^[A-ZÑ]{1,5}$');

-- El prefijo mas usado en las remesas y remisiones de Access de la agencia (las letras antes del numero, en
-- mayusculas: "pa 2917" y "PA2917" cuentan como PA). Empate: el primero en orden alfabetico. NULL si no hay.
-- Lo usan esta migracion y la carga de Access (cargar_remesas_access.py), para que las dos den lo mismo.
CREATE FUNCTION prefijo_punto_de_access(p_agencia_id bigint) RETURNS character varying
LANGUAGE sql STABLE AS $$
    SELECT prefijo FROM (
        SELECT translate(upper(substring(numero FROM '^([^0-9 -]+)')), 'ñ', 'Ñ') AS prefijo FROM (
            SELECT numero_remesa AS numero FROM remesas WHERE agencia_id = p_agencia_id AND de_access
            UNION ALL
            SELECT numero_remision FROM remisiones WHERE agencia_id = p_agencia_id AND de_access
        ) numeros
    ) prefijos
    WHERE prefijo ~ '^[A-ZÑ]{1,5}$'
    GROUP BY prefijo
    ORDER BY count(*) DESC, prefijo
    LIMIT 1
$$;

UPDATE agencias SET prefijo_punto = prefijo_punto_de_access(id);

-- Las compras guardan el anuncio como texto ("SDYA-4556" o "4556" de una carga vieja): pasa a "YA4556", el mismo
-- formato con que la web lo arma ahora (Agency.announcementNumber), para que los kilos de los cupos sigan sumando.
UPDATE compras_cafe_seco t SET numero_anuncio = a.prefijo_punto || substring(t.numero_anuncio FROM '([0-9]+)$')
FROM agencias a WHERE a.id = t.agencia_id AND a.prefijo_punto IS NOT NULL AND t.numero_anuncio ~ '^[^0-9]*[0-9]+$';
UPDATE compras_cafe_verde t SET numero_anuncio = a.prefijo_punto || substring(t.numero_anuncio FROM '([0-9]+)$')
FROM agencias a WHERE a.id = t.agencia_id AND a.prefijo_punto IS NOT NULL AND t.numero_anuncio ~ '^[^0-9]*[0-9]+$';
UPDATE compras_pasilla t SET numero_anuncio = a.prefijo_punto || substring(t.numero_anuncio FROM '([0-9]+)$')
FROM agencias a WHERE a.id = t.agencia_id AND a.prefijo_punto IS NOT NULL AND t.numero_anuncio ~ '^[^0-9]*[0-9]+$';
UPDATE compras_anunciadas t SET numero_anuncio = a.prefijo_punto || substring(t.numero_anuncio FROM '([0-9]+)$')
FROM agencias a WHERE a.id = t.agencia_id AND a.prefijo_punto IS NOT NULL AND t.numero_anuncio ~ '^[^0-9]*[0-9]+$';
