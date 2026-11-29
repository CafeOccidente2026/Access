-- 28-nov (Yacuanquer): Access tiene compras ANULADAS con Cod_Prod 0, que no esta en PRODUCTO. Se cargan tal cual, sin
-- producto (no se inventa uno). Solo una compra ANULADA puede quedar sin producto; una VALIDA lo sigue exigiendo.
ALTER TABLE compras_cafe_seco
    ALTER COLUMN producto_id DROP NOT NULL,
    ADD CONSTRAINT ck_compras_cafe_seco_producto_o_anulada CHECK (producto_id IS NOT NULL OR estado = 'ANULADA');
ALTER TABLE compras_cafe_verde
    ALTER COLUMN producto_id DROP NOT NULL,
    ADD CONSTRAINT ck_compras_cafe_verde_producto_o_anulada CHECK (producto_id IS NOT NULL OR estado = 'ANULADA');
ALTER TABLE compras_pasilla
    ALTER COLUMN producto_id DROP NOT NULL,
    ADD CONSTRAINT ck_compras_pasilla_producto_o_anulada CHECK (producto_id IS NOT NULL OR estado = 'ANULADA');
