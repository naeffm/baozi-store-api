-- Categorias
INSERT INTO categoria (nome) VALUES ('Salgados');
INSERT INTO categoria (nome) VALUES ('Bebidas');

-- Produtos
INSERT INTO produto (nome, descricao, preco, categoria_id, ativo) VALUES
  ('Baozi de Porco',   'Pao no vapor recheado com porco', 12.50, (SELECT id FROM categoria WHERE nome='Salgados'), TRUE);
INSERT INTO produto (nome, descricao, preco, categoria_id, ativo) VALUES
  ('Baozi de Legumes', 'Pao no vapor vegetariano',        11.00, (SELECT id FROM categoria WHERE nome='Salgados'), TRUE);
INSERT INTO produto (nome, descricao, preco, categoria_id, ativo) VALUES
  ('Bolinho de costela (6 un)',    'Porcao de Bolinho de costela',       18.00, (SELECT id FROM categoria WHERE nome='Salgados'), TRUE);
INSERT INTO produto (nome, descricao, preco, categoria_id, ativo) VALUES
  ('Coca Cola',       'Coca 2 l',       8.00, (SELECT id FROM categoria WHERE nome='Bebidas'),  TRUE);

-- Unidades
INSERT INTO unidade (nome, endereco, ativo) VALUES ('Loja Centro',   'Rua das Flores, 100', TRUE);
INSERT INTO unidade (nome, endereco, ativo) VALUES ('Loja Shopping', 'Av. Central, 2000',   TRUE);

-- Estoque (Loja Centro tem todos; Loja Shopping so alguns)
INSERT INTO estoque (unidade_id, produto_id, quantidade) VALUES
  ((SELECT id FROM unidade WHERE nome='Loja Centro'), (SELECT id FROM produto WHERE nome='Baozi de Porco'),   50);
INSERT INTO estoque (unidade_id, produto_id, quantidade) VALUES
  ((SELECT id FROM unidade WHERE nome='Loja Centro'), (SELECT id FROM produto WHERE nome='Baozi de Legumes'), 40);
INSERT INTO estoque (unidade_id, produto_id, quantidade) VALUES
  ((SELECT id FROM unidade WHERE nome='Loja Centro'), (SELECT id FROM produto WHERE nome='Bolinho de costela (6 un)'),    30);
INSERT INTO estoque (unidade_id, produto_id, quantidade) VALUES
  ((SELECT id FROM unidade WHERE nome='Loja Centro'), (SELECT id FROM produto WHERE nome='Coca Cola'),       60);
INSERT INTO estoque (unidade_id, produto_id, quantidade) VALUES
  ((SELECT id FROM unidade WHERE nome='Loja Shopping'), (SELECT id FROM produto WHERE nome='Baozi de Porco'), 20);

-- Usuarios (senha dos dois: senha123, ja em hash BCrypt)
INSERT INTO usuario (nome, email, senha_hash, perfil, ativo, criado_em) VALUES
  ('Naeff Admin',    'admin@baozi.com',   '$2b$10$Kx0PdPYhColLUMmVIkPlPe8PChVXI8sdZ45obNFLV.IW9rrbtPn8m', 'ADMIN',   TRUE, CURRENT_TIMESTAMP);
INSERT INTO usuario (nome, email, senha_hash, perfil, ativo, criado_em) VALUES
  ('Bruna Cliente','cliente@baozi.com', '$2b$10$04AvSHcSiAng5byZBuSBuu/5C4qFC8M.AdCSKN7fL4HttbYxTPnNa', 'CLIENTE', TRUE, CURRENT_TIMESTAMP);

-- Promocao ativa: 10% em Salgados
INSERT INTO promocao (descricao, tipo, valor, categoria_id, inicio, fim, ativo) VALUES
  ('10% em Salgados', 'PERCENTUAL', 10.00, (SELECT id FROM categoria WHERE nome='Salgados'), DATE '2026-01-01', DATE '2026-12-31', TRUE);
