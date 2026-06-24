# Banco Digital — API REST

API REST de um banco digital com cadastro de usuários e autenticação JWT, contas (um usuário pode ter várias), transferências entre contas com garantias de concorrência e idempotência, e notificação assíncrona após cada transferência concluída.

---

## Sumário

- [Stack](#stack)
- [Como rodar](#como-rodar)
- [Acesso rápido](#acesso-rápido)
- [Endpoints](#endpoints)
- [Testes](#testes)
- [Decisões de design e arquitetura](#decisões-de-design-e-arquitetura)
- [Variáveis de ambiente](#variáveis-de-ambiente)

---

## Stack

| Camada | Tecnologia |
|---|---|
| Linguagem / runtime | Java 21 |
| Framework | Spring Boot 3.5.x |
| Banco | PostgreSQL 16 |
| Banco (test) | H2 em memória |
| Migrations | Flyway |
| Mensageria | RabbitMQ |
| Autenticação | JWT |
| Documentação | Swagger UI |
| Build | Maven |
| Infra local | Docker Compose |

---

## Como rodar

### Pré-requisitos
- **JDK 21+**
- **Docker** + **Docker Compose**

### 1. Subir a infraestrutura (PostgreSQL + RabbitMQ)

```bash
docker compose up -d
```

Isso provê:
- PostgreSQL em `localhost:5432` (db/usuário/senha: `bancodigital`)
- RabbitMQ em `localhost:5672` e painel de gerência em `http://localhost:15672` (login `bancodigital` / `bancodigital`)

### 2. Rodar a aplicação

```bash
# Linux/macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Ou, gerando o JAR:

```bash
./mvnw clean package
java -jar target/bancodigital-0.0.1-SNAPSHOT.jar
```

A aplicação sobe em `http://localhost:8080` no profile **`dev`** (PostgreSQL) por padrão. O Flyway aplica as migrations automaticamente, incluindo pré cadastros.

### Profiles

| Profile | Banco | Quando |
|---|---|---|
| `dev` (padrão) | PostgreSQL | execução local / produção |
| `test` | H2 em memória | testes automatizados |

O profile é controlado por `SPRING_PROFILES_ACTIVE` (padrão `dev`).

---

## Como testar

### Documentação Swagger
`http://localhost:8080/swagger-ui.html`

### Usuário pré-cadastrado

A migration V4 cria um usuário com **3 contas** para facilitar os testes manuais:

- **E-mail:** `maria@email.com`
- **Senha:** `senha123`
- **Contas:** Conta Corrente (1000,00), Conta Poupança (5000,00), Conta Salário (250,00)

### Fluxo de uso (exemplo com `curl`)

```bash
# 1) Login -> retorna o token JWT
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"maria@email.com","senha":"senha123"}' | jq -r .token)

# 2) Listar as contas do usuário autenticado
curl -s http://localhost:8080/contas -H "Authorization: Bearer $TOKEN"

# 3) Transferir entre duas contas (header de idempotência obrigatório)
curl -s -X POST http://localhost:8080/transferencias \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: $(uuidgen)" \
  -d '{"contaOrigemId":1,"contaDestinoId":2,"valor":100.00}'
```

> Há também uma coleção pronta em [`insomnia/bancodigital-insomnia.json`](insomnia/bancodigital-insomnia.json) para importar no Insomnia.

---

## Endpoints

| Método | Rota | Autenticação | Descrição |
|---|---|---|---|
| `POST` | `/auth/registrar` | Pública | Cadastra um novo usuário |
| `POST` | `/auth/login` | Pública | Autentica e retorna o token JWT |
| `POST` | `/contas` | Bearer | Cria uma conta para o usuário autenticado |
| `GET` | `/contas` | Bearer | Lista as contas do usuário autenticado |
| `GET` | `/contas/{id}` | Bearer | Consulta uma conta do usuário autenticado |
| `POST` | `/transferencias` | Bearer | Transfere valor entre contas (requer header `Idempotency-Key`) |

---

## Testes

```bash
./mvnw test
```

Os testes usam o profile `test` (H2 em memória, sem necessidade de Docker). A suíte cobre:

- **Unitários:** regras dos services e notificação.
- **Repositório:** persistência, lock pessimista e filtro por usuário.
- **Integração:** fluxo completo de auth, contas e transferências.
- **Concorrência:** 100 threads transferindo simultaneamente, validando a conservação do saldo no final.

---

## Decisões de design e arquitetura

### Organização em camadas
Pacotes por responsabilidade: `controller`, `service`, `repository`, `model`, `dto`, `event`, `notificacao`, `security`, `config`, `exception`. Para um projeto de grande porte, penso que a arquitetura hexagonal seria mais interessante para esse contexto.

### Concorrência em transferências (lock pessimista)
- O débito/crédito ocorre dentro de uma transação que bloqueia as contas com PESSIMISTIC_WRITE.
- Optei por lock pessimista por ser o cenário esperado em saldo de conta, evita o retrabalho de retentar transações que falhariam por conflito.
- Coberto por teste de 100 threads que valida a conservação do total.

### Idempotência
- `POST /transferencias` exige o header **`Idempotency-Key`**.
- Reenvio com a mesma chave retorna a transferência original sem executar novamente a transação.
- Em um race condition a requisição perdedora sofre rollback.

### Notificações assíncronas com RabbitMQ
- O listener `@TransactionalEventListener(AFTER_COMMIT)` envia a mensagem ao RabbitMQ somente após o commit da transferência, transferências com rollback não produzem notificação.
- Para esse teste, a notificação é registrada nos logs da aplicação.

### Autenticação com JWT
- Autenticação com JWT stateless.
- Cada usuário só enxerga e opera suas próprias contas.
- Transferência só é permitida a partir de uma conta do usuário autenticado.

### Valores monetários
`BigDecimal` com arredondamento `HALF_EVEN`, evitando erros de ponto flutuante nas transações.

### Documentação Swagger
Documentação Swagger gerada em http://localhost:8080/swagger-ui.html.

