# Sistema ERP SaaS

Sistema de Gestão Empresarial (ERP) em modelo SaaS com arquitetura Multitenant.

## 🚀 Stack Tecnológica

| Camada     | Tecnologia                |
| ---------- | ------------------------- |
| Backend    | Java 21 + Spring Boot 3.2 |
| Banco      | MySQL 8.0                 |
| Cache      | Redis 7                   |
| Mensageria | RabbitMQ 3.12             |
| Migração   | Flyway                    |
| Testes     | JUnit 5 + Testcontainers  |

## 📋 Pré-requisitos

- **Java 21+** ([Download](https://adoptium.net/))
- **Maven 3.9+**
- **Docker Desktop** ([Download](https://www.docker.com/products/docker-desktop/))

## 🛠️ Configuração e Execução

### 1. Subir infraestrutura (Docker)

```bash
cd backend
docker compose up -d
```

### 2. Compilar e rodar testes

```bash
cd backend
mvn clean verify
```

### 3. Executar a aplicação

```bash
cd backend
mvn spring-boot:run
```

### 4. Verificar health check

```bash
curl http://localhost:8080/health
```

Resposta esperada:

```json
{
  "status": "UP",
  "service": "Sistema ERP SaaS",
  "version": "1.0.0-SNAPSHOT"
}
```

## 🏗️ Arquitetura Multitenant

O isolamento de dados entre tenants é feito via:

1. **Interceptor HTTP** (`MultitenantInterceptor`) - Extrai o `X-Tenant-Id` do header
2. **ThreadLocal** (`TenantContext`) - Armazena o tenant ativo na thread
3. **Hibernate Filter** (`MultitenantFilter`) - Injeta `tenant_id` automaticamente em todas as queries

### Como usar

Adicione o filtro nas entidades operacionais:

```java
@Entity
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = Long.class))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class Product {
    // ...
}
```

E nas requisições, envie o header:

```
X-Tenant-Id: 1
```

## 🧪 Testes

```bash
# Rodar todos os testes
mvn test

# Rodar testes com coverage
mvn verify
```

Os testes utilizam **Testcontainers** para subir um MySQL isolado automaticamente.

## 🌿 Gitflow

- `main` - produção
- `develop` - desenvolvimento
- `feature/*` - novas funcionalidades
- `release/*` - preparação de release
- `hotfix/*` - correções urgentes

## 📦 Estrutura do Projeto

```
backend/
├── docker-compose.yml
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/erp/
│   │   │   ├── config/        # Configurações (Multitenant, Web)
│   │   │   ├── controller/    # Endpoints REST
│   │   │   ├── model/         # Entidades JPA
│   │   │   └── repository/    # Repositórios
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/  # Scripts Flyway
│   └── test/
│       └── java/com/erp/      # Testes
```

## 📄 Licença

Proprietária - Todos os direitos reservados.
