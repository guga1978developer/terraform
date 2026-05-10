# 🚀 Projeto Terraform + Spring Boot - Cadastro de Produtos

## 🎯 Objetivo

Criar uma infraestrutura completa na AWS utilizando Terraform para hospedar uma API REST de cadastro de produtos desenvolvida com:

- Java 21 (LTS)
- Spring Boot 3.5.x (última versão compatível com Java 21)
- Spring Data JPA
- PostgreSQL
- Redis para cache
- Docker
- AWS ECS Fargate

---

## 🛠️ Stack Tecnológica da Aplicação

### Backend

- Java 21
- Spring Boot 3.5.x
- Spring Web
- Spring Data JPA
- Spring Validation
- Spring Cache
- Spring Data Redis
- Spring Actuator
- PostgreSQL Driver
- Lombok
- Testcontainers
- JUnit 5

### Cache

Utilizar Redis para:

- Cache de produtos por ID
- Cache de listagem paginada
- Cache de categorias
- Invalidação automática em operações de escrita

### Infraestrutura

- Terraform >= 1.6
- AWS Provider ~> 5.0
- Docker
- AWS ECS Fargate
- Amazon RDS PostgreSQL
- Amazon ElastiCache Redis
- Amazon ECR
- Application Load Balancer
- CloudWatch
- Secrets Manager

---

## 📦 Entidade Produto

| Campo        | Tipo            | Obrigatório | Descrição                    |
|-------------|----------------|------------|------------------------------|
| id          | UUID           | Sim        | Identificador único          |
| name        | VARCHAR(100)   | Sim        | Nome do produto              |
| description | TEXT           | Não        | Descrição                    |
| price       | DECIMAL(10,2)  | Sim        | Preço                        |
| stock       | INTEGER        | Sim        | Quantidade em estoque        |
| category    | VARCHAR(50)    | Não        | Categoria                    |
| created_at  | TIMESTAMP      | Sim        | Data de criação              |
| updated_at  | TIMESTAMP      | Sim        | Data de atualização          |

---

## 🧩 Funcionalidades da API

### CRUD

- Criar produto
- Buscar produto por ID
- Listar produtos com paginação
- Atualizar produto
- Remover produto

### Cache com Redis

#### Métodos Cacheados

- `GET /products/{id}`
- `GET /products`
- `GET /products/categories`

#### Invalidação

- `POST /products`
- `PUT /products/{id}`
- `DELETE /products/{id}`

### Health Check

- `/actuator/health`
- `/actuator/prometheus`

---

## ☕ Configuração Java e Spring Boot

### Requisitos

- Java 21
- Maven 3.9+

### `pom.xml`

Definir:

- `java.version = 21`
- `spring-boot.version = 3.5.x`

### Dependências Principais

- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-validation`
- `spring-boot-starter-cache`
- `spring-boot-starter-data-redis`
- `spring-boot-starter-actuator`
- `postgresql`
- `lombok`
- `spring-boot-starter-test`
- `testcontainers`

---

## 🗄️ Banco PostgreSQL

### Configuração

- Engine: PostgreSQL 16
- Classe: `db.t4g.micro`
- Storage: 20 GB
- Multi-AZ:
  - `false` em `dev`
  - `true` em `prod`
- Backup retention: 7 dias
- Public access: false

---

## ⚡ Redis (Amazon ElastiCache)

### Configuração

- Engine: Redis 7.x
- Node Type: `cache.t4g.micro`
- Port: 6379
- Automatic Failover:
  - `false` em `dev`
  - `true` em `prod`

### Configuração Spring

```yaml
spring:
  cache:
    type: redis
  data:
    redis:
      host: ${REDIS_HOST}
      port: 6379
```

### TTLs Recomendados

| Cache                  | TTL     |
|-----------------------|---------|
| Produto por ID        | 10 min  |
| Lista paginada        | 5 min   |
| Categorias            | 30 min  |

---

## 🏗️ Arquitetura AWS

- VPC com 2 Availability Zones
- 2 subnets públicas
- 2 subnets privadas
- Internet Gateway
- NAT Gateway
- Security Groups
- Application Load Balancer
- ECS Cluster
- ECS Service
- ECS Task Definition
- Amazon RDS PostgreSQL
- Amazon ElastiCache Redis
- Amazon ECR
- CloudWatch Logs
- IAM Roles
- Secrets Manager

---

## 📁 Estrutura de Diretórios

```text
terraform-product-catalog/
├── main.tf
├── variables.tf
├── outputs.tf
├── versions.tf
├── providers.tf
├── locals.tf
├── terraform.tfvars
├── README.md
├── modules/
│   ├── vpc/
│   ├── security/
│   ├── ecr/
│   ├── alb/
│   ├── ecs/
│   ├── rds/
│   ├── redis/
│   ├── iam/
│   └── monitoring/
└── environments/
    ├── dev/
    ├── staging/
    └── prod/
```

---

## 🎯 Resultado Esperado

Ao executar `terraform apply`:

- Infraestrutura AWS completa será provisionada
- API Spring Boot Java 21 será executada no ECS Fargate
- PostgreSQL armazenará os dados
- Redis acelerará consultas com cache
- API estará disponível via ALB
- Monitoramento estará habilitado no CloudWatch
