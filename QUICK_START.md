# 🚀 Quick Start Guide

## Como Rodar o Projeto em 5 Minutos

### 1️⃣ Com Docker Compose (Mais Fácil)

```bash
cd C:\dev\projetos\terraform

# Iniciar tudo
docker-compose up

# Aguarde until:
# terraform_app | Started TerraformApplication in 5.123 seconds
```

A aplicação estará disponível em: **http://localhost:8080**

---

## 2️⃣ Testando a API

### Opção A: cURL

#### Criar um produto
```bash
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Mouse Gamer",
    "description": "Mouse RGB com 8 botões",
    "price": 250.00,
    "stock": 50,
    "category": "Periféricos"
  }'
```

#### Listar todos os produtos
```bash
curl "http://localhost:8080/api/v1/products"
```

#### Buscar um produto (substitua o ID)
```bash
curl "http://localhost:8080/api/v1/products/550e8400-e29b-41d4-a716-446655440000"
```

#### Health check
```bash
curl "http://localhost:8080/actuator/health"
```

---

### Opção B: Postman

1. **Importar Coleção**
   - Abra o Postman
   - Clique em "Import"
   - Selecione arquivo: `Terraform-API.postman_collection.json`

2. **Executar Requests**
   - Selecione o ambiente (localhost:8080 já está configurado)
   - Clique em qualquer request para testar

---

## 3️⃣ Estrutura de Pastas da Coleção Postman

```
Terraform - Product Catalog API
├── Products
│   ├── List All Products
│   ├── Get Product by ID
│   ├── Get All Categories
│   ├── Get Products by Category
│   ├── Create Product
│   ├── Update Product
│   └── Delete Product
└── Health & Monitoring
    ├── Health Check
    ├── Application Info
    ├── Metrics
    └── Prometheus Metrics
```

---

## 4️⃣ Dados de Exemplo

O banco de dados já vem com 10 produtos pré-carregados:

```
1. Notebook Dell - R$ 3.500,00
2. Mouse Logitech - R$ 150,00
3. Teclado Mecânico - R$ 450,00
4. Monitor LG 27" - R$ 1.200,00
5. Headset Gamer - R$ 300,00
6. Webcam Logitech - R$ 250,00
7. SSD 512GB - R$ 400,00
8. Fonte 650W - R$ 450,00
9. Hub USB 3.0 - R$ 99,00
10. Suporte para Laptop - R$ 180,00
```

---

## 5️⃣ Verificar Status

### Health da Aplicação
```bash
curl http://localhost:8080/actuator/health
```

**Resposta esperada:**
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP"
    },
    "redis": {
      "status": "UP"
    }
  }
}
```

### Métricas Prometheus
```bash
curl http://localhost:8080/actuator/prometheus
```

---

## 6️⃣ Parar a Aplicação

```bash
# Parar todos os containers
docker-compose down

# Remover volumes (apaga dados)
docker-compose down -v
```

---

## 🐛 Troubleshooting

### Erro: Port 8080 já em uso

```bash
# Mude a porta no .env
SERVER_PORT=8081

# Ou mate o processo
Get-Process | Where-Object {$_.Id -eq <PID>} | Stop-Process
```

### Erro: PostgreSQL não conecta

```bash
# Reinicie o container
docker-compose restart postgresql

# Ou pare e inicie novamente
docker-compose down
docker-compose up
```

### Erro: Redis não conecta

```bash
# Verifique se o Redis está rodando
docker ps | grep redis

# Reinicie
docker-compose restart redis
```

---

## 📊 Endpoints Principais

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/v1/products` | Listar com paginação |
| GET | `/api/v1/products/{id}` | Buscar por ID |
| POST | `/api/v1/products` | Criar |
| PUT | `/api/v1/products/{id}` | Atualizar |
| DELETE | `/api/v1/products/{id}` | Deletar |
| GET | `/api/v1/products/categories/all` | Listar categorias |
| GET | `/api/v1/products/category/{name}` | Filtrar por categoria |
| GET | `/actuator/health` | Status da app |
| GET | `/actuator/prometheus` | Métricas |

---

## 🔑 Parâmetros Úteis

### Paginação
```bash
# Página 0, 20 items
curl "http://localhost:8080/api/v1/products?page=0&size=20"

# Ordenar por preço descendente
curl "http://localhost:8080/api/v1/products?sort=price,desc"
```

### Filtros
```bash
# Buscar por nome
curl "http://localhost:8080/api/v1/products?name=Notebook"

# Filtrar por categoria
curl "http://localhost:8080/api/v1/products?category=Eletrônicos"
```

---

## 🧪 Testar Cache

### 1ª Requisição (sem cache)
```bash
# Tempo: ~20ms
curl "http://localhost:8080/api/v1/products/550e8400-e29b-41d4-a716-446655440000"
```

### 2ª Requisição (com cache)
```bash
# Tempo: ~2ms (10x mais rápido!)
curl "http://localhost:8080/api/v1/products/550e8400-e29b-41d4-a716-446655440000"
```

---

## 📚 Documentação Completa

- **`README.md`** - Visão geral e setup
- **`API_DOCUMENTATION.md`** - Referência completa dos endpoints
- **`PROJECT_CHECKLIST.md`** - Checklist de implementação
- **`IMPLEMENTATION_SUMMARY.md`** - Resumo técnico

---

## 🎯 Próximas Ações Sugeridas

1. ✅ Testar todos os endpoints com Postman
2. ✅ Executar testes locais: `mvn test`
3. ✅ Analisar logs: `docker logs terraform_app`
4. ✅ Verificar banco: `docker exec terraform_postgres psql -U postgres -d terraform_db -c "SELECT * FROM products;"`
5. ✅ Monitorar métricas: Abrir `http://localhost:8080/actuator/prometheus`

---

**🎉 Parabéns! Você tem um projeto Spring Boot production-ready!**

Para dúvidas, consulte a documentação ou abra uma issue no repositório.

