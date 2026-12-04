-- Fieles que trabajan en varios puntos (pedido del area, 3-dic): las agencias en que cada usuario puede trabajar.
-- Con una sola entra directo; con varias escoge una en cada inicio de sesion. Al borrar el usuario se borran sus filas.
CREATE TABLE usuarios_agencias (
    id BIGSERIAL,
    usuario_id bigint NOT NULL,
    agencia_id bigint NOT NULL,
    CONSTRAINT pk_usuarios_agencias PRIMARY KEY (id),
    CONSTRAINT fk_usuarios_agencias_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    CONSTRAINT fk_usuarios_agencias_agencia FOREIGN KEY (agencia_id) REFERENCES agencias(id),
    CONSTRAINT uq_usuarios_agencias_usuario_agencia UNIQUE (usuario_id, agencia_id)
);
CREATE INDEX ix_usuarios_agencias_agencia ON usuarios_agencias (agencia_id);

-- La agencia actual de cada usuario queda como su primera permitida.
INSERT INTO usuarios_agencias (usuario_id, agencia_id) SELECT id, agencia_id FROM usuarios;
