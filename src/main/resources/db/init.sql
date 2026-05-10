-- Script de inicialização do banco de dados
-- Este script é opcional e serve apenas para adicionar dados de exemplo

-- Criar extensão UUID se não existir (para PostgreSQL)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Limpar dados existentes (opcional)
-- TRUNCATE TABLE products CASCADE;

-- Inserir dados de exemplo
INSERT INTO products (id, name, description, price, stock, category, created_at, updated_at)
VALUES
    (gen_random_uuid(), 'Notebook Dell', 'Notebook com processador Intel i7, 16GB RAM', 3500.00, 10, 'Eletrônicos', NOW(), NOW()),
    (gen_random_uuid(), 'Mouse Logitech', 'Mouse sem fio com bateria de 18 meses', 150.00, 50, 'Periféricos', NOW(), NOW()),
    (gen_random_uuid(), 'Teclado Mecânico', 'Teclado mecânico RGB com switches Cherry MX', 450.00, 25, 'Periféricos', NOW(), NOW()),
    (gen_random_uuid(), 'Monitor LG 27"', 'Monitor 4K UHD 27 polegadas IPS', 1200.00, 8, 'Eletrônicos', NOW(), NOW()),
    (gen_random_uuid(), 'Headset Gamer', 'Headset gamer wireless com som surround 7.1', 300.00, 15, 'Periféricos', NOW(), NOW()),
    (gen_random_uuid(), 'Webcam Logitech', 'Webcam Full HD 1080p com microfone', 250.00, 20, 'Periféricos', NOW(), NOW()),
    (gen_random_uuid(), 'SSD 512GB', 'SSD NVMe M.2 512GB velocidade de leitura 3500MB/s', 400.00, 30, 'Armazenamento', NOW(), NOW()),
    (gen_random_uuid(), 'Fonte 650W', 'Fonte 650W Gold modular com proteção de 10 anos', 450.00, 12, 'Componentes', NOW(), NOW()),
    (gen_random_uuid(), 'Hub USB 3.0', 'Hub USB 3.0 com 7 portas', 99.00, 40, 'Acessórios', NOW(), NOW()),
    (gen_random_uuid(), 'Suporte para Laptop', 'Suporte ajustável para notebook de alumínio', 180.00, 35, 'Acessórios', NOW(), NOW())
ON CONFLICT DO NOTHING;

-- Criar índices para melhor performance
CREATE INDEX IF NOT EXISTS idx_products_category ON products(category);
CREATE INDEX IF NOT EXISTS idx_products_name ON products(name);
CREATE INDEX IF NOT EXISTS idx_products_created_at ON products(created_at DESC);

-- Mostrar estatísticas
SELECT 'Total de produtos' as description, COUNT(*) as total FROM products;
SELECT 'Categorias' as description, COUNT(DISTINCT category) as total FROM products;

