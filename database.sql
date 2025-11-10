-- ============================================
-- Script SQL para VRaptor CRUD Exemplo
-- ============================================
--
-- Este script cria:
-- 1. Banco de dados
-- 2. Tabelas (grupo e produto)
-- 3. Índices para performance
-- 4. Dados de exemplo
--
-- Banco de Dados: MySQL 8.0+
-- Encoding: UTF-8
-- Collation: utf8mb4_unicode_ci
--
-- Como executar:
-- 1. Abra o MySQL Workbench ou linha de comando
-- 2. Execute este script completo
-- 3. Verifique se as tabelas foram criadas corretamente
--
-- ============================================

-- ============================================
-- 1. CRIAR E SELECIONAR BANCO DE DADOS
-- ============================================

-- Remove o banco se já existir (CUIDADO: apaga todos os dados!)
DROP DATABASE IF EXISTS vraptor_crud;

-- Cria o banco com encoding UTF-8
CREATE DATABASE vraptor_crud
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Seleciona o banco criado
USE vraptor_crud;

-- ============================================
-- 2. CRIAR TABELAS
-- ============================================

-- Tabela: grupo
-- Armazena os grupos/categorias de produtos
CREATE TABLE grupo (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(500),

    -- Chave primária
    PRIMARY KEY (id),

    -- Índices para performance
    INDEX idx_grupo_nome (nome)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Grupos/categorias de produtos';

-- Tabela: produto
-- Armazena os produtos com relacionamento para grupo
CREATE TABLE produto (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(200) NOT NULL,
    valor DECIMAL(10, 2) NOT NULL,
    descricao VARCHAR(1000),
    grupo_id BIGINT NOT NULL,

    -- Chave primária
    PRIMARY KEY (id),

    -- Chave estrangeira
    CONSTRAINT fk_produto_grupo
        FOREIGN KEY (grupo_id)
        REFERENCES grupo(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    -- Índices para performance
    INDEX idx_produto_nome (nome),
    INDEX idx_produto_valor (valor),
    INDEX idx_produto_grupo_id (grupo_id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Produtos com relacionamento para grupos';

-- ============================================
-- 3. DADOS DE EXEMPLO
-- ============================================

-- Inserir Grupos
INSERT INTO grupo (nome, descricao) VALUES
('Eletrônicos', 'Produtos eletrônicos como celulares, tablets, notebooks e acessórios'),
('Alimentos', 'Alimentos perecíveis e não perecíveis'),
('Roupas', 'Vestuário masculino e feminino'),
('Livros', 'Livros físicos e digitais de diversos gêneros'),
('Esportes', 'Artigos esportivos e equipamentos para atividades físicas'),
('Casa e Decoração', 'Móveis, decoração e utilidades domésticas'),
('Beleza e Cuidados', 'Produtos de beleza, higiene e cuidados pessoais'),
('Brinquedos', 'Brinquedos e jogos para todas as idades');

-- Inserir Produtos (Eletrônicos)
INSERT INTO produto (nome, valor, descricao, grupo_id) VALUES
('Notebook Dell Inspiron 15', 3299.90, 'Notebook com processador Intel Core i5, 8GB RAM, SSD 256GB, tela 15.6 polegadas Full HD', 1),
('Mouse Logitech MX Master 3', 489.90, 'Mouse ergonômico sem fio com sensor de alta precisão e bateria recarregável', 1),
('Teclado Mecânico Redragon', 299.90, 'Teclado mecânico RGB com switches blue, layout ABNT2', 1),
('Monitor LG 27 UltraWide', 1899.00, 'Monitor 27 polegadas ultrawide, resolução 2560x1080, IPS, 75Hz', 1),
('Smartphone Samsung Galaxy S23', 3499.00, 'Smartphone Android com tela 6.1 polegadas AMOLED, 128GB, câmera 50MP', 1),
('Fone de Ouvido Sony WH-1000XM5', 1999.00, 'Fone over-ear com cancelamento de ruído ativo, Bluetooth 5.2, bateria 30h', 1),
('Tablet iPad Air', 4799.00, 'Tablet Apple com tela 10.9 polegadas Liquid Retina, chip M1, 64GB', 1);

-- Inserir Produtos (Alimentos)
INSERT INTO produto (nome, valor, descricao, grupo_id) VALUES
('Arroz Tipo 1 - 5kg', 24.90, 'Arroz branco tipo 1, pacote de 5 quilos', 2),
('Feijão Preto - 1kg', 7.50, 'Feijão preto selecionado, pacote de 1 quilo', 2),
('Azeite Extra Virgem Português', 45.90, 'Azeite de oliva extra virgem importado de Portugal, 500ml', 2),
('Café em Grãos Gourmet', 32.00, 'Café especial torrado em grãos, 250g, sabor intenso e aromático', 2),
('Chocolate Belga 70% Cacau', 18.90, 'Chocolate belga meio amargo com 70% de cacau, barra 100g', 2);

-- Inserir Produtos (Roupas)
INSERT INTO produto (nome, valor, descricao, grupo_id) VALUES
('Camiseta Básica 100% Algodão', 39.90, 'Camiseta básica masculina/feminina, 100% algodão, diversas cores disponíveis', 3),
('Calça Jeans Skinny', 129.90, 'Calça jeans skinny de corte moderno, lavagem escura', 3),
('Tênis Esportivo Nike', 399.00, 'Tênis esportivo para corrida, tecnologia Air, solado antiderrapante', 3),
('Jaqueta de Couro Sintético', 249.00, 'Jaqueta masculina em couro sintético, forro interno, bolsos laterais', 3);

-- Inserir Produtos (Livros)
INSERT INTO produto (nome, valor, descricao, grupo_id) VALUES
('Clean Code - Robert Martin', 89.90, 'Livro sobre boas práticas de programação e código limpo', 4),
('Design Patterns - GoF', 95.00, 'Livro clássico sobre padrões de projeto orientado a objetos', 4),
('O Senhor dos Anéis - Trilogia', 149.90, 'Box com os três livros da trilogia de J.R.R. Tolkien', 4),
('Sapiens - Yuval Harari', 59.90, 'Livro sobre a história da humanidade desde a Idade da Pedra', 4);

-- Inserir Produtos (Esportes)
INSERT INTO produto (nome, valor, descricao, grupo_id) VALUES
('Bola de Futebol Profissional', 149.90, 'Bola oficial de futebol, tamanho padrão FIFA, costura reforçada', 5),
('Halteres 10kg (Par)', 189.00, 'Par de halteres de 10kg cada, revestimento emborrachado', 5),
('Esteira Ergométrica Elétrica', 1899.00, 'Esteira elétrica dobrável, velocidade até 12km/h, monitor LCD', 5),
('Bicicleta Mountain Bike Aro 29', 2499.00, 'Bicicleta MTB com quadro de alumínio, 21 marchas, freios a disco', 5);

-- Inserir Produtos (Casa e Decoração)
INSERT INTO produto (nome, valor, descricao, grupo_id) VALUES
('Sofá Retrátil 3 Lugares', 1899.00, 'Sofá retrátil e reclinável, revestimento em suede, cor cinza', 6),
('Luminária de Mesa LED', 89.90, 'Luminária de mesa com luz LED regulável, braço articulado', 6),
('Jogo de Panelas Antiaderente', 299.00, 'Jogo com 5 panelas antiaderentes, cabos de baquelite, tampas de vidro', 6);

-- Inserir Produtos (Beleza e Cuidados)
INSERT INTO produto (nome, valor, descricao, grupo_id) VALUES
('Shampoo Antiqueda', 34.90, 'Shampoo antiqueda com biotina e queratina, 400ml', 7),
('Perfume Importado 100ml', 249.00, 'Perfume importado masculino/feminino, fragrância amadeirada', 7),
('Kit Cuidados com a Pele', 159.90, 'Kit completo com sabonete facial, tônico e hidratante', 7);

-- Inserir Produtos (Brinquedos)
INSERT INTO produto (nome, valor, descricao, grupo_id) VALUES
('LEGO Star Wars Millennium Falcon', 899.00, 'Kit LEGO com 1351 peças, réplica da Millennium Falcon', 8),
('Boneca Baby Alive', 189.90, 'Boneca interativa que come, bebe e faz xixi', 8),
('Carrinho de Controle Remoto', 249.00, 'Carrinho 4x4 com controle remoto, bateria recarregável, escala 1:16', 8);

-- ============================================
-- 4. VERIFICAÇÕES E CONSULTAS
-- ============================================

-- Verifica quantos grupos foram inseridos
SELECT COUNT(*) AS total_grupos FROM grupo;

-- Verifica quantos produtos foram inseridos
SELECT COUNT(*) AS total_produtos FROM produto;

-- Lista todos os grupos com quantidade de produtos
SELECT
    g.id,
    g.nome,
    g.descricao,
    COUNT(p.id) AS quantidade_produtos
FROM grupo g
LEFT JOIN produto p ON g.id = p.grupo_id
GROUP BY g.id, g.nome, g.descricao
ORDER BY g.nome;

-- Lista todos os produtos com seus grupos
SELECT
    p.id,
    p.nome AS produto,
    p.valor,
    g.nome AS grupo
FROM produto p
INNER JOIN grupo g ON p.grupo_id = g.id
ORDER BY g.nome, p.nome;

-- Produtos mais caros
SELECT
    p.nome AS produto,
    p.valor,
    g.nome AS grupo
FROM produto p
INNER JOIN grupo g ON p.grupo_id = g.id
ORDER BY p.valor DESC
LIMIT 10;

-- Valor total por grupo
SELECT
    g.nome AS grupo,
    COUNT(p.id) AS quantidade_produtos,
    SUM(p.valor) AS valor_total,
    AVG(p.valor) AS valor_medio
FROM grupo g
LEFT JOIN produto p ON g.id = p.grupo_id
GROUP BY g.id, g.nome
ORDER BY valor_total DESC;

-- ============================================
-- 5. INFORMAÇÕES DO BANCO
-- ============================================

-- Informações das tabelas
SHOW TABLE STATUS;

-- Estrutura da tabela grupo
DESCRIBE grupo;

-- Estrutura da tabela produto
DESCRIBE produto;

-- Índices da tabela produto
SHOW INDEX FROM produto;

-- ============================================
-- 6. USUÁRIO DO BANCO (OPCIONAL)
-- ============================================

-- Criar usuário específico para a aplicação (recomendado para produção)
-- Descomente as linhas abaixo se desejar criar um usuário dedicado

/*
-- Criar usuário
CREATE USER 'vraptor_user'@'localhost' IDENTIFIED BY 'senha_segura_aqui';

-- Conceder privilégios
GRANT SELECT, INSERT, UPDATE, DELETE ON vraptor_crud.* TO 'vraptor_user'@'localhost';

-- Aplicar mudanças
FLUSH PRIVILEGES;

-- Verificar privilégios
SHOW GRANTS FOR 'vraptor_user'@'localhost';
*/

-- ============================================
-- 7. MANUTENÇÃO E LIMPEZA (PARA TESTES)
-- ============================================

-- Para limpar os dados mantendo a estrutura:
/*
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE produto;
TRUNCATE TABLE grupo;
SET FOREIGN_KEY_CHECKS = 1;
*/

-- Para remover e recriar tudo:
/*
DROP TABLE IF EXISTS produto;
DROP TABLE IF EXISTS grupo;
-- Execute novamente as instruções CREATE TABLE
*/

-- ============================================
-- FIM DO SCRIPT
-- ============================================

-- Mensagem de sucesso
SELECT 'Banco de dados criado com sucesso!' AS status;
SELECT 'Execute a aplicação VRaptor e acesse http://localhost:8080' AS proximo_passo;
