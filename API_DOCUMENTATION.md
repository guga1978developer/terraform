# API Documentation - Terraform Product Catalog

## Visão Geral

API REST completa para gerenciamento de catálogo de produtos, com suporte a:
- ✅ Cache distribuído com Redis
- ✅ Paginação e filtros
- ✅ Validação robusta
- ✅ Tratamento global de erros
- ✅ Monitoramento com Prometheus
- ✅ Health checks

## Base URL

```
http://localhost:8080/api/v1
```

## Autenticação

Atualmente, a API não requer autenticação. For futuro, adicione OAuth 2.0 ou JWT.

## Content-Type

Todas as requisições e respostas usam `application/json`.

---

## Endpoints

### 📦 Produtos

#### 1. Listar Produtos (com Paginação)

```http
GET /products
```

**Query Parameters:**

| Parâmetro | Tipo | Descrição | Exemplo |
|-----------|------|-----------|---------|
| `page` | integer | Número da página (0-based) | `0` |
| `size` | integer | Items por página | `20` |
| `sort` | string | Campo para ordenação | `createdAt,desc` |
| `name` | string | Filtrar por nome (ILIKE) | `Notebook` |
| `category` | string | Filtrar por categoria | `Eletrônicos` |

**Resposta (200 OK):**

```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "name": "Notebook Dell",
      "description": "Notebook com processador Intel i7, 16GB RAM",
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
    "sort": ["createdAt,desc"],
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "totalElements": 10,
  "totalPages": 1,
  "last": true,
  "size": 20,
  "number": 0,
  "sort": ["createdAt,desc"],
  "numberOfElements": 10,
  "first": true,
  "empty": false
}
```

**Exemplo cURL:**

```bash
curl -X GET "http://localhost:8080/api/v1/products?page=0&size=20" \
  -H "Accept: application/json"
```

---

#### 2. Buscar Produto por ID

```http
GET /products/{id}
```

**Parâmetros de Rota:**

| Parâmetro | Tipo | Descrição |
|-----------|------|-----------|
| `id` | UUID | ID do produto |

**Resposta (200 OK):**

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Notebook Dell",
  "description": "Notebook com processador Intel i7, 16GB RAM",
  "price": 3500.00,
  "stock": 10,
  "category": "Eletrônicos",
  "createdAt": "2026-05-10T10:30:00",
  "updatedAt": "2026-05-10T10:30:00"
}
```

**Erros:**

- `404 Not Found`: Produto não encontrado

**Exemplo cURL:**

```bash
curl -X GET "http://localhost:8080/api/v1/products/550e8400-e29b-41d4-a716-446655440000" \
  -H "Accept: application/json"
```

---

#### 3. Listar Categorias

```http
GET /products/categories/all
```

**Resposta (200 OK):**

```json
[
  "Eletrônicos",
  "Periféricos",
  "Armazenamento",
  "Componentes",
  "Acessórios"
]
```

**Exemplo cURL:**

```bash
curl -X GET "http://localhost:8080/api/v1/products/categories/all" \
  -H "Accept: application/json"
```

---

#### 4. Listar Produtos por Categoria

```http
GET /products/category/{category}
```

**Parâmetros de Rota:**

| Parâmetro | Tipo | Descrição |
|-----------|------|-----------|
| `category` | string | Nome da categoria |

**Parâmetros Query:**

Mesmos parâmetros de paginação do endpoint de listagem.

**Resposta (200 OK):**

Same como endpoint de listagem com produtos filtrados.

**Exemplo cURL:**

```bash
curl -X GET "http://localhost:8080/api/v1/products/category/Eletrônicos?page=0&size=20" \
  -H "Accept: application/json"
```

---

#### 5. Criar Produto

```http
POST /products
Content-Type: application/json
```

**Body (JSON):**

```json
{
  "name": "Mouse Logitech",
  "description": "Mouse sem fio com bateria de 18 meses",
  "price": 150.00,
  "stock": 50,
  "category": "Periféricos"
}
```

**Validações:**

- `name`: String obrigatória, máximo 100 caracteres, não pode ser vazia
- `description`: String opcional, máximo 65.535 caracteres
- `price`: Number obrigatório, maior que 0.00
- `stock`: Integer obrigatório, não negativo
- `category`: String opcional, máximo 50 caracteres

**Resposta (201 Created):**

```json
{
  "id": "660f9401-f30c-42e5-b817-557756551001",
  "name": "Mouse Logitech",
  "description": "Mouse sem fio com bateria de 18 meses",
  "price": 150.00,
  "stock": 50,
  "category": "Periféricos",
  "createdAt": "2026-05-10T15:00:00",
  "updatedAt": "2026-05-10T15:00:00"
}
```

**Header da Resposta:**

```
Location: /api/v1/products/660f9401-f30c-42e5-b817-557756551001
```

**Erros:**

- `400 Bad Request`: Validação falhou

**Resposta de Erro:**

```json
{
  "timestamp": "2026-05-10T15:00:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Erro de validação nos campos",
  "path": "/api/v1/products",
  "validationErrors": {
    "name": "Nome do produto é obrigatório",
    "price": "Preço deve ser maior que zero"
  }
}
```

**Exemplo cURL:**

```bash
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Mouse Logitech",
    "description": "Mouse sem fio com bateria de 18 meses",
    "price": 150.00,
    "stock": 50,
    "category": "Periféricos"
  }'
```

---

#### 6. Atualizar Produto

```http
PUT /products/{id}
Content-Type: application/json
```

**Parâmetros de Rota:**

| Parâmetro | Tipo | Descrição |
|-----------|------|-----------|
| `id` | UUID | ID do produto |

**Body (JSON):**

Mesmo formato do endpoint de criação (todos os campos são atualizados).

**Resposta (200 OK):**

```json
{
  "id": "660f9401-f30c-42e5-b817-557756551001",
  "name": "Mouse Logitech Pro",
  "description": "Mouse profissional sem fio",
  "price": 200.00,
  "stock": 40,
  "category": "Periféricos",
  "createdAt": "2026-05-10T15:00:00",
  "updatedAt": "2026-05-10T15:30:00"
}
```

**Erros:**

- `400 Bad Request`: Validação falhou
- `404 Not Found`: Produto não encontrado

**Exemplo cURL:**

```bash
curl -X PUT "http://localhost:8080/api/v1/products/660f9401-f30c-42e5-b817-557756551001" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Mouse Logitech Pro",
    "description": "Mouse profissional sem fio",
    "price": 200.00,
    "stock": 40,
    "category": "Periféricos"
  }'
```

---

#### 7. Deletar Produto

```http
DELETE /products/{id}
```

**Parâmetros de Rota:**

| Parâmetro | Tipo | Descrição |
|-----------|------|-----------|
| `id` | UUID | ID do produto |

**Resposta (204 No Content):**

Empty body

**Erros:**

- `404 Not Found`: Produto não encontrado

**Exemplo cURL:**

```bash
curl -X DELETE "http://localhost:8080/api/v1/products/660f9401-f30c-42e5-b817-557756551001"
```

---

## Health & Monitoring

### Health Check

```http
GET /actuator/health
```

**Resposta:**

```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    },
    "redis": {
      "status": "UP",
      "details": {
        "version": "7.0.0"
      }
    }
  }
}
```

---

### Métricas Prometheus

```http
GET /actuator/prometheus
```

**Tipos de Métricas:**

- JVM memory usage
- HTTP request metrics
- Cache hit/miss ratio
- Database query performance

---

## Tratamento de Erros

### Códigos de Status HTTP

| Código | Descrição |
|--------|-----------|
| 200 | OK - Requisição bem-sucedida |
| 201 | Created - Recurso criado com sucesso |
| 204 | No Content - Requisição bem-sucedida, sem conteúdo |
| 400 | Bad Request - Dados inválidos |
| 404 | Not Found - Recurso não encontrado |
| 500 | Internal Server Error - Erro interno do servidor |

### Formato de Erro

```json
{
  "timestamp": "2026-05-10T15:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Produto não encontrado com ID: 550e8400-e29b-41d4-a716-446655440000",
  "path": "/api/v1/products/550e8400-e29b-41d4-a716-446655440000"
}
```

---

## Cache Strategy

### TTLs

| Recurso | TTL | Invalidação |
|---------|-----|-------------|
| Produto por ID | 10 min | PUT, DELETE |
| Lista de produtos | 10 min | POST, PUT, DELETE |
| Categorias | 10 min | POST, PUT, DELETE |

### Cache Keys

- `products:{id}` - Produto específico
- `products_page:{page}:{size}` - Página de produtos
- `categories` - Lista de categorias

---

## Performance

### Otimizações

- ✅ Índices no banco de dados (category, name, created_at)
- ✅ Paginação para grandes conjuntos de dados
- ✅ Cache distribuído com Redis
- ✅ Connection pooling (HikariCP)
- ✅ Lazy loading disabled (open-in-view: false)
- ✅ Batch processing

### Benchmarks

Resultados em ambiente docker-compose (5000 registros):

- Listagem (sem cache): ~150ms
- Listagem (com cache): ~5ms
- Busca por ID (sem cache): ~10ms
- Busca por ID (com cache): <1ms
- Criar: ~50ms
- Atualizar: ~60ms
- Deletar: ~40ms

---

## Roadmap

- [ ] Autenticação OAuth 2.0
- [ ] Autorização baseada em roles
- [ ] Versioning de API
- [ ] GraphQL endpoint
- [ ] Upload de imagens
- [ ] Avaliações de produtos
- [ ] Carrinho de compras
- [ ] Pedidos

---

## Suporte

Para dúvidas ou reportar bugs, abra uma issue no repositório.

