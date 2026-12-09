-- Esquema e dados iniciais da Loja Web.
-- Executado automaticamente pelo PostgreSQL (docker-entrypoint-initdb.d) na primeira subida do banco.
-- Para recriar do zero: docker compose down -v && docker compose up --build

-- pgcrypto: permite guardar a senha como hash (bcrypt) e não em texto puro.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS usuario (
    id    SERIAL PRIMARY KEY,
    nome  VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,           -- hash bcrypt gerado por crypt()
    ativo BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS produto (
    id        SERIAL PRIMARY KEY,
    nome      VARCHAR(120)   NOT NULL,
    descricao VARCHAR(255)   NOT NULL,
    icone     VARCHAR(16)    NOT NULL,
    preco     NUMERIC(10, 2) NOT NULL CHECK (preco >= 0),
    ativo     BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS pedido (
    id         SERIAL PRIMARY KEY,
    usuario_id INTEGER        NOT NULL REFERENCES usuario (id),
    data_hora  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total      NUMERIC(12, 2) NOT NULL CHECK (total >= 0)
);

CREATE TABLE IF NOT EXISTS pedido_item (
    id             SERIAL PRIMARY KEY,
    pedido_id      INTEGER        NOT NULL REFERENCES pedido (id) ON DELETE CASCADE,
    produto_id     INTEGER        NOT NULL REFERENCES produto (id),
    quantidade     INTEGER        NOT NULL CHECK (quantidade > 0),
    preco_unitario NUMERIC(10, 2) NOT NULL CHECK (preco_unitario >= 0)
);

CREATE INDEX IF NOT EXISTS idx_pedido_usuario     ON pedido (usuario_id);
CREATE INDEX IF NOT EXISTS idx_pedido_item_pedido ON pedido_item (pedido_id);

INSERT INTO produto (id, nome, descricao, icone, preco) VALUES
    (1, 'Notebook',         'Notebook para trabalho e estudos.',      '💻', 3500.00),
    (2, 'Mouse',            'Mouse óptico USB.',                      '🖱️',   80.00),
    (3, 'Teclado Mecânico', 'Teclado mecânico para produtividade.',   '⌨️',  250.00),
    (4, 'Monitor',          'Monitor para estação de trabalho.',      '🖥️', 1200.00),
    (5, 'Headset',          'Headset para aulas e reuniões.',         '🎧',  180.00)
ON CONFLICT (id) DO NOTHING;

-- Como os ids acima foram informados à mão, alinha a sequência para os próximos INSERTs.
SELECT setval(pg_get_serial_sequence('produto', 'id'), (SELECT MAX(id) FROM produto));

INSERT INTO usuario (id, nome, email, senha) VALUES
    (1, 'Administrador', 'adm@adm.com',   crypt('123', gen_salt('bf'))),
    (2, 'Usuario',       'user@user.com', crypt('123', gen_salt('bf')))
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('usuario', 'id'), (SELECT MAX(id) FROM usuario));
