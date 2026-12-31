# Asset Manager API

API REST para cadastro e controle de ativos de TI (notebooks, monitores, periféricos), construída como projeto de estudo de **Java + Spring Boot** por um técnico de suporte de campo em transição para backend.

## Tecnologias

- Java 25
- Spring Boot 4.2.1 (Spring Web, Spring Data JPA, Bean Validation)
- Spring Security com autenticação JWT (OAuth2 Resource Server)
- PostgreSQL 17 via Docker Compose (banco padrão)
- Flyway (migrations versionadas do schema)
- RabbitMQ (mensageria assíncrona com Spring AMQP)
- MySQL 8.4 via Docker Compose (profile alternativo `mysql`)
- Swagger/OpenAPI (springdoc)
- JUnit 5, Mockito e MockMvc (testes de service e controller)
- H2 em memória apenas nos testes
- Lombok
- Maven

## Arquitetura

O projeto segue a separação em camadas, cada uma com uma responsabilidade:

- `controller` — recebe as requisições HTTP e devolve as respostas em JSON. Só conhece os DTOs.
- `service` — concentra as regras de negócio e a conversão entre DTOs e entidade.
- `repository` — conversa com o banco de dados (Spring Data JPA, sem SQL manual).
- `dto` — contrato da API: `AssetRequest` (entrada do cadastro), `AssetUpdateRequest` (entrada da atualização parcial), `AssetResponse` (saída), `LoginRequest` e `LoginResponse`. A entidade nunca é exposta diretamente.
- `config` — configuração do Spring Security, da emissão/validação do JWT e da mensageria (exchange, fila e binding do RabbitMQ).
- `messaging` — evento `AssetCreatedEvent` e o consumidor que registra a notificação de ativo criado.
- `exception` — exceções próprias e tratamento global de erros.
- `Asset` — entidade JPA que representa a tabela de ativos.

## Endpoints

| Método | Rota           | Descrição                                          |
|--------|----------------|----------------------------------------------------|
| POST   | `/auth/login`  | Autentica e retorna um JWT                         |
| POST   | `/assets`      | Cadastra um novo ativo                             |
| GET    | `/assets`      | Lista ativos com paginação e filtros               |
| GET    | `/assets/{id}` | Busca um ativo pelo id                             |
| PATCH  | `/assets/{id}` | Atualiza parcialmente um ativo                     |
| DELETE | `/assets/{id}` | Remove um ativo                                    |

O PATCH é parcial: só os campos enviados no JSON são alterados, os demais mantêm o valor original.

### Paginação e filtros

A listagem é paginada e aceita filtros opcionais por categoria e local:

```http
GET /assets?page=0&size=10&sort=id,asc
GET /assets?category=Notebook
GET /assets?location=TI&page=0&size=2
```

- `page` começa em 0 e o tamanho padrão é 10, com teto de 100 por página.
- Os filtros `category` e `location` são opcionais, combináveis e ignoram maiúsculas/minúsculas.
- A resposta traz os itens em `content` e os totais em `page` (`totalElements` e `totalPages`), refletindo o filtro aplicado.
- Filtro sem resultado retorna página vazia com status 200.

## Autenticação

A API é stateless e usa JWT. Faça login em `POST /auth/login` e envie o token retornado nas demais requisições:

```http
Authorization: Bearer <token>
```

Sem token válido, os endpoints de ativos retornam **401 Unauthorized**. Credenciais inválidas no login também retornam **401**, com a mensagem genérica `Invalid username or password`. O token expira em 30 minutos.

As credenciais e o segredo de assinatura são configurados por variáveis de ambiente (`APP_USERNAME`, `APP_PASSWORD` e `JWT_SECRET`). Os valores padrão do projeto são apenas para desenvolvimento local.

## Validação e erros

- Os campos do cadastro são obrigatórios (`@NotBlank`), exceto `notes`, uma observação opcional sobre o ativo.
- O `assetTag` (número de patrimônio) precisa ter exatamente 6 dígitos. A regra é reforçada em três camadas: validação no DTO, `length = 6` na entidade e coluna `varchar(6)` única no banco.
- Dado inválido retorna **400** com um mapa campo → mensagem de erro.
- Id inexistente retorna **404** com mensagem clara: `{"error": "Asset not found: id 99"}`.
- Patrimônio (`assetTag`) duplicado retorna **409 Conflict** — a unicidade é garantida por restrição no banco e tratada na API.

## Banco de dados e migrations

O schema é versionado com Flyway: cada mudança no banco é uma migration numerada em `src/main/resources/db/migration`, aplicada automaticamente na subida da aplicação. O Hibernate roda com `ddl-auto=validate` — ele apenas confere se a entidade bate com a tabela, sem criar ou alterar nada.

- `V1__create_asset_table.sql` — cria a sequence e a tabela de ativos.
- `V2__add_notes_to_asset.sql` — adiciona a coluna de observações (`notes`).

Migration que já foi aplicada não é editada; correções e evoluções entram como uma nova versão.

## Mensageria

Ao cadastrar um ativo, a API publica um evento `asset.created` no RabbitMQ (exchange topic `asset.events`, fila durável `asset.created.notifications`). Um consumidor na própria aplicação recebe o evento e registra a notificação no log.

A publicação é assíncrona: se o consumidor estiver fora do ar, a mensagem fica guardada na fila e é entregue quando ele voltar, sem travar o cadastro. A interface de gerenciamento do RabbitMQ fica em `http://localhost:15672` (usuário e senha `guest` em desenvolvimento local).

## Como rodar

Pré-requisitos: JDK 25 e Docker. O projeto usa o Maven Wrapper, então não é necessário instalar o Maven separadamente.

### PostgreSQL (padrão)

Sobe o PostgreSQL e o RabbitMQ:

```bash
docker compose up -d
```

Sobe a API:

```bash
./mvnw spring-boot:run
```

No Windows PowerShell, use `.\mvnw.cmd` no lugar de `./mvnw`.

### MySQL (alternativo)

Sobe o MySQL pelo profile do Docker Compose:

```bash
docker compose --profile mysql up -d mysql
```

Sobe a API com o profile `mysql` do Spring:

```bash
./mvnw spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

A API fica em `http://localhost:8080` e a documentação interativa em
`http://localhost:8080/swagger-ui.html`.

### Testes

```bash
./mvnw test
```

São 12 testes automatizados: service, controllers, autenticação JWT e carregamento do contexto. Eles usam H2 em memória e não dependem do PostgreSQL ou do MySQL estarem ligados.

## Exemplo de uso

Fazer login:

```http
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "field.tech",
  "password": "field-password"
}
```

Cadastrar um ativo com o token retornado:

```http
POST http://localhost:8080/assets
Authorization: Bearer <token>
Content-Type: application/json

{
  "assetTag": "077990",
  "category": "Notebook",
  "brand": "Dell",
  "model": "Pro 16",
  "location": "TI",
  "owner": "marcos.rsantos",
  "notes": "Screen has a small scratch"
}
```

Listar notebooks paginados:

```http
GET http://localhost:8080/assets?category=Notebook&page=0&size=10
Authorization: Bearer <token>
```

Atualizar só o local do ativo 1:

```http
PATCH http://localhost:8080/assets/1
Authorization: Bearer <token>
Content-Type: application/json

{
  "location": "Suporte"
}
```

## Próximos passos

- [x] Tratamento de erros (404 para ativo não encontrado)
- [x] Validação dos dados de entrada (Bean Validation)
- [x] Camada de serviço (service)
- [x] DTOs de entrada e saída
- [x] PostgreSQL no lugar do H2
- [x] Documentação com Swagger/OpenAPI
- [x] Testes unitários do service (JUnit/Mockito)
- [x] Testes do controller (MockMvc)
- [x] Compatibilidade com MySQL via profile
- [x] Autenticação com Spring Security e JWT
- [x] Paginação e filtros na listagem de ativos
- [x] Migrations versionadas com Flyway
- [x] Mensageria com RabbitMQ
- [ ] Registro de auditoria (quem criou/alterou e quando)
