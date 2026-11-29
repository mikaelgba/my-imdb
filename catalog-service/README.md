# Media Catalog Service

Microserviço responsável pelo gerenciamento centralizado do catálogo de **Filmes, Séries, Animes e Documentários**, incluindo temporadas, episódios, elenco/equipe técnica, gêneros, auditoria de usuários via JWT, cache distribuído e publicação garantida de eventos de domínio.

---

## Tecnologias & Arquitetura

* **Java 24** com **Virtual Threads** habilitadas (`spring.threads.virtual.enabled=true`)
* **Spring Boot 4.2.0** (Web MVC, Data JPA, Validation, OAuth2 Resource Server, Actuator)
* **Arquitetura Hexagonal (Ports & Adapters) + DDD (Domínio Rico)** garantida por **ArchUnit**
* **PostgreSQL 17** + **Flyway** (Migrations versionadas, índices parciais e `UUIDv7`)
* **Redis 7.4** (Padrão *Cache-Aside* resiliente com invalidação automática)
* **Apache Kafka (KRaft)** + **Transactional Outbox Pattern** (`FOR UPDATE SKIP LOCKED` + *Housekeeping* automático)
* **OpenTelemetry / Micrometer Tracing** (Rastreabilidade distribuída via `traceId`)
* **Springdoc OpenAPI 3 / Swagger UI** com autenticação Bearer JWT
* **JUnit 5 + Mockito + MockMvc** (Testes de Domínio, Use Cases, Controllers e Arquitetura)

---

## Visão Geral da Arquitetura

```text
src/main/java/catalog_service/
├── domain/          # Entidades ricas (Title, Season, Episode, Person), VOs, Regras e Eventos (100% puro)
├── application/     # Use Cases transacionais, Ports (in/out) e resolução de créditos
└── infrastructure/  # Adapters REST, JPA/Postgres, Redis Cache, Kafka Outbox Relay e Segurança JWT
```

### Principais Decisões Técnicas
* **Domínio Rico & Invariantes:** Filmes (`MOVIE`) exigem duração e bloqueiam temporadas; Séries e Animes (`SERIES` / `ANIME`) calculam a duração efetiva automaticamente a partir dos episódios ativos e permitem elenco/direção específicos por episódio.
* **Transactional Outbox:** Toda criação, edição ou exclusão lógica (`Soft Delete`) de um título grava o evento (`TITLE_CREATED`, `TITLE_UPDATED`, `TITLE_DELETED`) na tabela `outbox_events` dentro da mesma transação do banco, garantindo entrega *at-least-once* ao Kafka sem perda de mensagens.
* **Segurança & Auditoria JWT:** Validação assimétrica via JWKS (`auth-user-service`), controle de acesso por roles (`ADMIN` e `EDITOR` para escrita; leitura pública) e rastreamento automático de `createdBy` / `updatedBy` extraído do `sub` do token.

---

## Pré-requisitos

* **Java 24 (JDK 24)**
* **Docker** e **Docker Compose**
* **Maven 3.9+** (ou `./mvnw` incluído no projeto)

---

## Como Executar Localmente (Desenvolvimento)

### 1. Subir a infraestrutura (PostgreSQL, Redis, Kafka e Kafka UI)
```bash
docker compose -f docker-compose.dev.yml up -d
```

### 2. Executar a aplicação
```bash
./mvnw spring-boot:run
```
*(O Flyway aplicará automaticamente as migrations `V1` a `V4`, populando gêneros e 5 títulos iniciais no catálogo.)*

### 3. Acessar os serviços locais

| Serviço | URL |
| :--- | :--- |
| **API Base** | `http://localhost:8082/api/v1` |
| **Swagger UI** | `http://localhost:8082/swagger-ui.html` |
| **Health Check (Actuator)** | `http://localhost:8082/actuator/health` |
| **Kafka UI** | `http://localhost:8090` |

---

## Execução em Produção (Docker)

1. Crie o arquivo `.env` a partir do modelo:
   ```bash
   cp .env.example .env
   ```
2. Preencha as senhas fortes e a URL do JWKS (`JWT_JWK_SET_URI`) no `.env`.
3. Suba a stack completa:
   ```bash
   docker compose up -d --build
   ```

---

## Testes Automatizados

Executar toda a suíte (Domínio, Use Cases, Controllers WebMvc e regras de Arquitetura Hexagonal):
```bash
./mvnw test
```

---

## Principais Endpoints (`/api/v1`)

### Títulos (`/titles`)
* `GET /api/v1/titles` — Lista títulos ativos paginados (`?type=ANIME&status=ONGOING&genre=acao&search=frieren`)
* `GET /api/v1/titles/{id}` — Detalhes completos com temporadas, episódios, créditos e auditoria (Cache Redis)
* `POST /api/v1/titles` — Cadastra filme, série ou anime *(Requer `ADMIN` ou `EDITOR`)*
* `PUT /api/v1/titles/{id}` — Atualiza título e publica `TITLE_UPDATED` *(Requer `ADMIN` ou `EDITOR`)*
* `DELETE /api/v1/titles/{id}` — Exclusão lógica em cascata e publica `TITLE_DELETED` *(Requer `ADMIN` ou `EDITOR`)*

### Temporadas & Episódios
* `POST /api/v1/titles/{titleId}/seasons` — Adiciona temporada *(Requer `ADMIN` ou `EDITOR`)*
* `POST /api/v1/titles/{titleId}/seasons/{seasonId}/episodes` — Adiciona episódio com duração e créditos próprios *(Requer `ADMIN` ou `EDITOR`)*

### Gêneros & Pessoas
* `GET /api/v1/genres` | `POST /api/v1/genres` | `PUT /api/v1/genres/{id}` | `DELETE /api/v1/genres/{id}`
* `GET /api/v1/people` | `GET /api/v1/people/{id}` | `POST /api/v1/people` | `PUT /api/v1/people/{id}` | `DELETE /api/v1/people/{id}`

---

## Exemplo de Payload (`POST /api/v1/titles`)

```json
{
  "originalTitle": "Sousou no Frieren",
  "localizedTitle": "Frieren e a Jornada para o Além",
  "synopsis": "Após derrotar o Rei Demônio, a maga elfa Frieren inicia uma nova jornada.",
  "type": "ANIME",
  "status": "ONGOING",
  "ageRating": "AGE_12",
  "releaseDate": "2023-09-29",
  "posterUrl": "https://catalogo.com",
  "bannerUrl": "https://catalogo.com",
  "genreIds": [
    "01950000-0000-7000-8000-000000000002",
    "01950000-0000-7000-8000-000000000006"
  ],
  "credits": [
    {
      "personId": "01950000-0000-7000-8000-000000000104",
      "role": "VOICE_ACTOR",
      "characterName": "Frieren",
      "displayOrder": 0
    }
  ]
}
```
