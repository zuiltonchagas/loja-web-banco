-- Esquema e dados iniciais da Loja Web.
-- Executado automaticamente pelo PostgreSQL (docker-entrypoint-initdb.d) na primeira subida do banco.

-- pgcrypto: permite guardar a senha como hash (bcrypt) e não em texto puro.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS produtos (
    id        SERIAL PRIMARY KEY,
    nome      VARCHAR(120)   NOT NULL,
    descricao VARCHAR(255)   NOT NULL,
    icone     VARCHAR(16)    NOT NULL,
    preco     NUMERIC(10, 2) NOT NULL CHECK (preco >= 0)
);

CREATE TABLE IF NOT EXISTS usuarios (
    id    SERIAL PRIMARY KEY,
    nome  VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL  -- hash bcrypt gerado por crypt()
);

INSERT INTO produtos (id, nome, descricao, icone, preco) VALUES
    (1, 'Notebook',         'Notebook para trabalho e estudos.',      '💻', 3500.00),
    (2, 'Mouse',            'Mouse óptico USB.',                      '🖱️',   80.00),
    (3, 'Teclado Mecânico', 'Teclado mecânico para produtividade.',   '⌨️',  250.00),
    (4, 'Monitor',          'Monitor para estação de trabalho.',      '🖥️', 1200.00),
    (5, 'Headset',          'Headset para aulas e reuniões.',         '🎧',  180.00)
ON CONFLICT (id) DO NOTHING;

-- Como os ids acima foram informados à mão, alinha a sequência para os próximos INSERTs.
SELECT setval(pg_get_serial_sequence('produtos', 'id'), (SELECT MAX(id) FROM produtos));

INSERT INTO usuarios (id, nome, email, senha) VALUES
    (1, 'Administrador', 'adm@adm.com',    crypt('123', gen_salt('bf'))),
    (2, 'Usuario',       'user@user.com',  crypt('123', gen_salt('bf')))
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('usuarios', 'id'), (SELECT MAX(id) FROM usuarios));
