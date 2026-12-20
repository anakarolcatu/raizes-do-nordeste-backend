-- 1. Unidades da rede
CREATE TABLE unidades (
                          id BIGSERIAL PRIMARY KEY,
                          nome VARCHAR(120) NOT NULL,
                          cidade VARCHAR(100) NOT NULL,
                          estado CHAR(2) NOT NULL,
                          ativo BOOLEAN NOT NULL DEFAULT TRUE
);

-- 2. Usuários (autenticação e perfis)
CREATE TABLE usuarios (
                          id BIGSERIAL PRIMARY KEY,
                          nome VARCHAR(120) NOT NULL,
                          email VARCHAR(150) NOT NULL UNIQUE,
                          senha_hash VARCHAR(255) NOT NULL,
                          perfil VARCHAR(30) NOT NULL,
                          unidade_id BIGINT REFERENCES unidades(id),
                          ativo BOOLEAN NOT NULL DEFAULT TRUE,
                          criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. Catálogo de produtos
CREATE TABLE produtos (
                          id BIGSERIAL PRIMARY KEY,
                          sku VARCHAR(50) NOT NULL UNIQUE,
                          nome VARCHAR(150) NOT NULL,
                          descricao TEXT,
                          preco_unitario NUMERIC(10, 2) NOT NULL CHECK (preco_unitario >= 0),
                          ativo BOOLEAN NOT NULL DEFAULT TRUE
);

-- 4. Estoque por unidade
CREATE TABLE estoque_unidade (
                                 id BIGSERIAL PRIMARY KEY,
                                 unidade_id BIGINT NOT NULL REFERENCES unidades(id),
                                 produto_id BIGINT NOT NULL REFERENCES produtos(id),
                                 quantidade_disponivel INTEGER NOT NULL CHECK (quantidade_disponivel >= 0),
                                 atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 CONSTRAINT uk_estoque_unidade_produto UNIQUE (unidade_id, produto_id)
);

-- 5. Pedidos (canal_pedido obrigatório)
CREATE TABLE pedidos (
                         id BIGSERIAL PRIMARY KEY,
                         unidade_id BIGINT NOT NULL REFERENCES unidades(id),
                         cliente_id BIGINT REFERENCES usuarios(id),
                         canal_pedido VARCHAR(20) NOT NULL,
                         status VARCHAR(30) NOT NULL,
                         valor_total NUMERIC(10, 2) NOT NULL CHECK (valor_total >= 0),
                         criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 6. Itens do pedido
CREATE TABLE itens_pedido (
                              id BIGSERIAL PRIMARY KEY,
                              pedido_id BIGINT NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
                              produto_id BIGINT NOT NULL REFERENCES produtos(id),
                              quantidade INTEGER NOT NULL CHECK (quantidade > 0),
                              preco_unitario NUMERIC(10, 2) NOT NULL CHECK (preco_unitario >= 0),
                              subtotal NUMERIC(10, 2) NOT NULL CHECK (subtotal >= 0)
);

-- 7. Pagamentos (mock desacoplado)
CREATE TABLE pagamentos (
                            id BIGSERIAL PRIMARY KEY,
                            pedido_id BIGINT NOT NULL REFERENCES pedidos(id),
                            forma_pagamento VARCHAR(30) NOT NULL,
                            status VARCHAR(30) NOT NULL,
                            valor NUMERIC(10, 2) NOT NULL CHECK (valor >= 0),
                            referencia_externa VARCHAR(100),
                            criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 8. Auditoria de ações críticas
CREATE TABLE logs_auditoria (
                                id BIGSERIAL PRIMARY KEY,
                                usuario_id BIGINT REFERENCES usuarios(id),
                                acao VARCHAR(60) NOT NULL,
                                entidade VARCHAR(60) NOT NULL,
                                entidade_id BIGINT,
                                detalhes TEXT,
                                criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);