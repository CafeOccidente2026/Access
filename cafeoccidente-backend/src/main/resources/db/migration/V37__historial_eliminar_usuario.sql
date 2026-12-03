-- Gestion de usuarios (3-dic): eliminar un usuario sin actividad queda en el historial con la accion ELIMINAR.
ALTER TABLE historial_cambios DROP CONSTRAINT ck_historial_cambios_accion;
ALTER TABLE historial_cambios ADD CONSTRAINT ck_historial_cambios_accion CHECK (accion IN
    ('CREAR', 'MODIFICAR', 'REASIGNAR', 'ACTIVAR', 'DESACTIVAR', 'PUBLICAR', 'CONCEDER', 'RETIRAR', 'DESMARCAR', 'RESTAURAR',
     'CORREGIR', 'ANULAR', 'ELIMINAR'));
