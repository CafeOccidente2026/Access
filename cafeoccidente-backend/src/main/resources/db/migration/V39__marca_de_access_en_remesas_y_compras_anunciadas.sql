-- 4-dic: lo que viene de Access no se desmarca (remesas) ni se restaura (compras anunciadas). La carga marca
-- de_access; desde V31 toda remesa de la web sale de una remision, asi que una remesa sin remision es de Access.
ALTER TABLE remesas ADD COLUMN de_access boolean NOT NULL DEFAULT false;
UPDATE remesas SET de_access = true WHERE remision_id IS NULL;

ALTER TABLE compras_anunciadas ADD COLUMN de_access boolean NOT NULL DEFAULT false;
