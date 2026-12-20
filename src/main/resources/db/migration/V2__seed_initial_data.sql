-- Unidades iniciais
INSERT INTO unidades (nome, cidade, estado, ativo) VALUES
('Raízes do Nordeste - São Paulo', 'São Paulo', 'SP', TRUE),
('Raízes do Nordeste - Minas Gerais', 'Belo Horizonte', 'MG', TRUE);

-- Produtos iniciais
INSERT INTO produtos (sku, nome, descricao, preco_unitario, ativo) VALUES
('TAP-CARNE-01', 'Tapioca de Carne de Sol', 'Tapioca artesanal com carne de sol desfiada e queijo coalho', 24.90, TRUE),
('CUS-COMP-02', 'Cuscuz Nordestino Completo', 'Cuscuz de milho com ovo, manteiga de garrafa e queijo coalho', 19.50, TRUE),
('SUC-CAJA-03', 'Suco Natural de Cajá 400ml', 'Suco da fruta preparado na hora', 9.00, TRUE);

-- Estoque por unidade (unidade 1 = Recife, unidade 2 = Salvador)
INSERT INTO estoque_unidade (unidade_id, produto_id, quantidade_disponivel) VALUES
(1, 1, 20),
(1, 2, 15),
(1, 3, 30),
(2, 1, 10),
(2, 2, 0),
(2, 3, 25);