# 🚀 Terraform + Spring Boot - Cadastro de Produtos

API REST completa para gestão de catálogo de produtos desenvolvida com Java 21 e Spring Boot 3.5.x, com suporte a cache Redis e banco de dados PostgreSQL.

## 📋 Requisitos

- Java 21 (LTS)
- Maven 3.9+
- Docker & Docker Compose (opcional)
- PostgreSQL 16 (para desenvolvimento)
- Redis 7.x (para cache)

## 🏗️ Stack Tecnológico

### Backend
- **Java**: 21 (LTS)
- **Spring Boot**: 3.5.0
- **Spring Data JPA**: ORM para persistência
- **Spring Validation**: Validação de dados
- **Spring Cache**: Cache com Redis
- **Spring Data Redis**: Cliente Redis
- **Spring Actuator**: Monitoramento e métricas
- **PostgreSQL Driver**: Driver para banco de dados
- **Lombok**: Redução de boilerplate
- **ModelMapper**: Mapeamento de DTOs

### Testing
- **JUnit 5**: Framework de testes
- **Spring Boot Test**: Testes de integração
- **Testcontainers**: Containers para testes

## 🚀 Quick Start

### 1. Clone o Repositório

```bash
git clone <seu-repositorio>
cd terraform
```

### 2. Configurar Variáveis de Ambiente

```bash
cp .env.example .env
# Editar .env conforme necessário
```

### 3. Iniciar Infraestrutura com Docker Compose

```bash
docker-compose up -d
```

Isso iniciará:
- PostgreSQL em localhost:5432
- Redis em localhost:6379

### 4. Compilar o Projeto

```bash
mvn clean install
```

### 5. Executar a Aplicação

#### Com Maven
```bash
mvn spring-boot:run
```

#### Com Docker
```bash
docker build -t terraform-app .
docker run -p 8080:8080 --env-file .env terraform-app
```

## 📚 Endpoints da API

### Produtos

#### Listar todos os produtos
```
GET /api/v1/products
Query Parameters:
  - page: número da página (padrão: 0)
  - size: items por página (padrão: 20)
  - sort: ordenação (padrão: createdAt,desc)
  - name: filtrar por nome
  - category: filtrar por categoria
```

**Resposta:**
```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "name": "Notebook",
      "description": "Notebook de alta performance",
      "price": 3500.00,
      "stock": 10,
      "category": "Eletrônicos",
      "createdAt": "2026-05-10T10:30:00",
      "updatedAt": "2026-05-10T10:30:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "sort": ["createdAt,desc"]
  },
  "totalElements": 1,
  "totalPages": 1
}
```

#### Buscar produto por ID
```
GET /api/v1/products/{id}
```

#### Listar categorias
```
GET /api/v1/products/categories/all
```

**Resposta:**
```json
[
  "Eletrônicos",
  "Livros",
  "Roupas"
]
```

#### Listar produtos por categoria
```
GET /api/v1/products/category/{category}
```

#### Criar produto
```
POST /api/v1/products
Content-Type: application/json

{
  "name": "Notebook",
  "description": "Notebook de alta performance",
  "price": 3500.00,
  "stock": 10,
  "category": "Eletrônicos"
}
```

**Validações:**
- `name`: obrigatório, máx 100 caracteres
- `price`: obrigatório, maior que 0
- `stock`: obrigatório, não negativo
- `category`: opcional, máx 50 caracteres

#### Atualizar produto
```
PUT /api/v1/products/{id}
Content-Type: application/json

{
  "name": "Notebook Atualizado",
  "description": "Nova descrição",
  "price": 4000.00,
  "stock": 5,
  "category": "Eletrônicos"
}
```

#### Deletar produto
```
DELETE /api/v1/products/{id}
```

### Health Check

```
GET /actuator/health
```

### Métricas (Prometheus)

```
GET /actuator/prometheus
```

## 🗄️ Banco de Dados

### Schema

```sql
CREATE TABLE products (
  id UUID PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  description TEXT,
  price DECIMAL(10,2) NOT NULL,
  stock INTEGER NOT NULL,
  category VARCHAR(50),
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_name ON products(name);
```

## ⚡ Cache com Redis

### TTLs Configurados

| Cache | TTL | Chave |
|-------|-----|-------|
| Produto por ID | 10 min | `products:id` |
| Lista paginada | 10 min | `products_page:page:size` |
| Categorias | 10 min | `categories` |

### Estratégia de Invalidação

- **Criar produto** (`POST /products`): invalida `products_page` e `categories`
- **Atualizar produto** (`PUT /products/{id}`): invalida todos os caches
- **Deletar produto** (`DELETE /products/{id}`): invalida todos os caches

## 🧪 Testes

### Executar todos os testes
```bash
mvn test
```

### Executar testes de integração
```bash
mvn verify
```

### Testes Inclusos

- **ProductServiceTest**: Testes unitários do serviço
- **ProductControllerTest**: Testes de integração do controller

## 📊 Monitoramento

### Actuator Endpoints

- `/actuator/health` - Status da aplicação
- `/actuator/info` - Informações da aplicação
- `/actuator/metrics` - Métricas da JVM
- `/actuator/prometheus` - Métricas no formato Prometheus
- `/actuator/caches` - Informações de cache

## 🔐 Segurança

- Validação automática com Jakarta Validation
- Tratamento global de exceções
- Proteção contra SQL Injection (JPA com prepared statements)
- Conexão segura com PostgreSQL
- Lettuce como cliente Redis (seguro)

## 📝 Logging

### Níveis de Log

- **PROD**: INFO para aplicação, WARN para frameworks
- **DEV**: DEBUG para aplicação, DEBUG para frameworks
- **TEST**: WARN para todos

### Exemplo de Log

```
2026-05-10 10:30:00 [main] INFO com.br.springbootexemples.terraform.service.ProductService - Criando novo produto: Notebook
2026-05-10 10:30:01 [main] INFO com.br.springbootexemples.terraform.service.ProductService - Produto criado com sucesso. ID: 550e8400-e29b-41d4-a716-446655440000
```

## 🐳 Docker

### Build da Imagem

```bash
docker build -t terraform-app:latest .
```

### Executar Container

```bash
docker run -d \
  --name terraform \
  -p 8080:8080 \
  -e DB_HOST=postgres \
  -e REDIS_HOST=redis \
  --network terraform_network \
  terraform-app:latest
```

## 🌐 Profiles do Spring

- **dev**: Desenvolvimento local com logs detalhados
- **prod**: Produção com otimizações
- **test**: Testes com H2 em memória

### Ativar Profile

```bash
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run
```

Ou via Docker:
```bash
docker-compose up -e SPRING_PROFILES_ACTIVE=prod
```

## 🛠️ Troubleshooting

### Erro de Conexão com PostgreSQL

```bash
# Verificar se PostgreSQL está rodando
docker ps | grep postgres

# Reiniciar container
docker-compose restart postgresql
```

### Erro de Conexão com Redis

```bash
# Verificar se Redis está rodando
docker ps | grep redis

# Testar conexão
redis-cli ping
```

### Erro de Porta em Uso

```bash
# Listar processos na porta 8080
netstat -ano | findstr :8080

# Mudar porta via .env
SERVER_PORT=8081
```

## 📖 Documentação Adicional

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Spring Cache](https://spring.io/projects/spring-framework)
- [Redis Documentation](https://redis.io/documentation)

## 📄 Licença

Este projeto está sob a licença MIT.

## 👨‍💻 Contribuindo

1. Faça um Fork do projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📧 Suporte

Para dúvidas ou problemas, abra uma issue no repositório.

