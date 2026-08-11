-- Massa de teste do inventario domestico.
--
-- O banco e um H2 em arquivo e este script roda a cada boot, por isso cada
-- INSERT e condicionado a ausencia do nome normalizado: reexecutar nao duplica
-- nem viola a unicidade de C-01, e os UUIDs ja gerados permanecem estaveis.
--
-- Os cinco itens cobrem, de proposito, os quatro estados que a lista de
-- compras precisa distinguir -- CRITICA, ALTA, NORMAL e fora da lista.

INSERT INTO categoria (nome, nome_normalizado, descricao, uuid_identificador, created_at)
SELECT 'Alimentos', 'alimentos', 'Despensa seca e mantimentos', RANDOM_UUID(), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM categoria WHERE nome_normalizado = 'alimentos');

INSERT INTO categoria (nome, nome_normalizado, descricao, uuid_identificador, created_at)
SELECT 'Limpeza', 'limpeza', 'Produtos de limpeza e descartaveis', RANDOM_UUID(), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM categoria WHERE nome_normalizado = 'limpeza');

-- Saldo zerado: urgencia CRITICA.
INSERT INTO item (nome, nome_normalizado, categoria_id, unidade_medida, saldo, estoque_minimo, ativo, uuid_identificador, created_at)
SELECT 'Arroz', 'arroz', (SELECT id FROM categoria WHERE nome_normalizado = 'alimentos'),
       'KG', 0.000, 5.000, TRUE, RANDOM_UUID(), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM item WHERE nome_normalizado = 'arroz');

-- Saldo em metade do minimo ou menos: urgencia ALTA.
INSERT INTO item (nome, nome_normalizado, categoria_id, unidade_medida, saldo, estoque_minimo, ativo, uuid_identificador, created_at)
SELECT 'Feijao', 'feijao', (SELECT id FROM categoria WHERE nome_normalizado = 'alimentos'),
       'KG', 1.000, 4.000, TRUE, RANDOM_UUID(), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM item WHERE nome_normalizado = 'feijao');

-- Abaixo do minimo, acima da metade: urgencia NORMAL.
INSERT INTO item (nome, nome_normalizado, categoria_id, unidade_medida, saldo, estoque_minimo, ativo, uuid_identificador, created_at)
SELECT 'Detergente', 'detergente', (SELECT id FROM categoria WHERE nome_normalizado = 'limpeza'),
       'UNIDADE', 3.000, 4.000, TRUE, RANDOM_UUID(), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM item WHERE nome_normalizado = 'detergente');

-- Saldo acima do minimo: nao entra na lista de compras.
INSERT INTO item (nome, nome_normalizado, categoria_id, unidade_medida, saldo, estoque_minimo, ativo, uuid_identificador, created_at)
SELECT 'Cafe', 'cafe', (SELECT id FROM categoria WHERE nome_normalizado = 'alimentos'),
       'GRAMA', 1000.000, 500.000, TRUE, RANDOM_UUID(), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM item WHERE nome_normalizado = 'cafe');

-- Estoque minimo zero: opt-out explicito da lista de compras (regra C-04),
-- mesmo com o saldo zerado.
INSERT INTO item (nome, nome_normalizado, categoria_id, unidade_medida, saldo, estoque_minimo, ativo, uuid_identificador, created_at)
SELECT 'Papel Aluminio', 'papel aluminio', (SELECT id FROM categoria WHERE nome_normalizado = 'limpeza'),
       'PACOTE', 0.000, 0.000, TRUE, RANDOM_UUID(), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM item WHERE nome_normalizado = 'papel aluminio');
