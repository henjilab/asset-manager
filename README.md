# Asset Manager API

[![CI](https://github.com/henjilab/asset-manager/actions/workflows/ci.yml/badge.svg)](https://github.com/henjilab/asset-manager/actions/workflows/ci.yml)

API REST para cadastro e controle de ativos de TI (notebooks, monitores, periféricos), construída como projeto de estudo de **Java + Spring Boot** por um técnico de suporte de campo em transição para backend.

## Tecnologias

- Java 25
- Spring Boot 4.2.1 (Spring Web, Spring Data JPA, Bean Validation)
- Spring Security com autenticação JWT (OAuth2 Resource Server)
- PostgreSQL 17 via Docker Compose
- Flyway (migrations versionadas do schema)
- RabbitMQ (mensageria assíncrona com Spring AMQP)
- Swagger/OpenAPI (springdoc)
- JUnit 5, Mockito e MockMvc (testes de service e controller)
- GitHub Actions (CI rodando a suíte de testes a cada push e pull request)
- Testcontainers (PostgreSQL 17 real e descartável nos testes)
- Lombok
- Maven

## Arquitetura

O projeto segue a separação em camadas, cada uma com uma responsabilidade:

- `controller` — recebe as requisições HTTP e devolve as respostas em JSON. Só conhece os DTOs.
- `service` — concentra as regras de negócio e a conversão entre DTOs e entidade.
- `repository` — conversa com o banco de dados (Spring Data JPA, sem SQL manual).
- `dto` — contrato da API: `AssetRequest` (entrada do cadastro), `AssetUpdateRequest` (entrada da atualização parcial), `AssetResponse` (saída), `AssetHistoryResponse` (saída do histórico), `LoginRequest` e `LoginResponse`. A entidade nunca é exposta diretamente.
- `config` — configuração do Spring Security, da emissão/validação do JWT, da mensageria (exchange, fila e binding do RabbitMQ) e da auditoria (quem é o usuário logado).
- `messaging` — evento `AssetCreatedEvent`, o publicador que o envia ao RabbitMQ após o commit da transação e o consumidor que registra a notificação de ativo criado.
- `exception` — exceções próprias e tratamento global de erros.
- `domain` — entidades JPA: `Asset` (tabela de ativos) e `AssetHistory` (tabela de histórico de alterações).

## Endpoints

| Método | Rota           | Descrição                                          |
|--------|----------------|----------------------------------------------------|
| POST   | `/auth/login`  | Autentica e retorna um JWT                         |
| POST   | `/assets`      | Cadastra um novo ativo                             |
| GET    | `/assets`      | Lista ativos com paginação e filtros               |
| GET    | `/assets/{id}` | Busca um ativo pelo id                             |
| PATCH  | `/assets/{id}` | Atualiza parcialmente um ativo                     |
| DELETE | `/assets/{id}` | Remove um ativo                                    |
| GET    | `/assets/{id}/history` | Histórico de alterações do ativo, paginado |

O PATCH é parcial: só os campos enviados no JSON são alterados, os demais mantêm o valor original. Campo enviado vazio é recusado com **400** — ausência significa “não alterar”, vazio não apaga campo obrigatório. O cadastro responde **201 Created** e a remoção, **204 No Content**.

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

As credenciais e o segredo de assinatura são configurados por variáveis de ambiente (`APP_USERNAME`, `APP_PASSWORD` e `JWT_SECRET`), sem valor padrão: sem elas, a aplicação recusa subir. Para desenvolvimento local, o perfil `local` (`application-local.properties`) traz valores de exemplo — nunca use esses valores fora da sua máquina.

## Validação e erros

- Os campos do cadastro são obrigatórios (`@NotBlank`), exceto `notes`, uma observação opcional sobre o ativo, limitada a 1000 caracteres (`@Size`). Os campos de texto têm limite de 255 caracteres, espelhando as colunas do banco, para o erro ser recusado na validação nomeando o campo — e não estourar no banco.
- O `assetTag` (número de patrimônio) precisa ter exatamente 6 dígitos. A regra é reforçada em três camadas: validação no DTO, `length = 6` na entidade e coluna `varchar(6)` única no banco.
- Dado inválido retorna **400** com um mapa campo → mensagem de erro.
- Id inexistente retorna **404** com mensagem clara: `{"error": "Asset not found: id 99"}`.
- Patrimônio (`assetTag`) duplicado retorna **409 Conflict** — a unicidade é garantida por restrição no banco e tratada na API. Outra violação de integridade retorna **400** com a mensagem genérica `Invalid data`, sem inventar uma causa que a API não conhece.

## Banco de dados e migrations

O schema é versionado com Flyway: cada mudança no banco é uma migration numerada em `src/main/resources/db/migration`, aplicada automaticamente na subida da aplicação. O Hibernate roda com `ddl-auto=validate` — ele apenas confere se a entidade bate com a tabela, sem criar ou alterar nada.

- `V1__create_asset_table.sql` — cria a sequence e a tabela de ativos.
- `V2__add_notes_to_asset.sql` — adiciona a coluna de observações (`notes`).
- `V3__add_audit_columns_to_asset.sql` — adiciona as colunas de auditoria (`created_at`, `created_by`, `updated_at`, `updated_by`).
- `V4__create_asset_history_table.sql` — cria a tabela de histórico de alterações, com índice por ativo.
- `V5__change_asset_history_values_to_text.sql` — amplia as colunas de valor do histórico para `text`, para a foto completa do ativo caber mesmo com observação longa.

Migration que já foi aplicada não é editada; correções e evoluções entram como uma nova versão.

## Auditoria e histórico

Cada ativo carrega quem o criou e quem o alterou por último, e quando: `createdAt`, `createdBy`, `updatedAt` e `updatedBy`, preenchidos automaticamente pelo Spring Data JPA a partir do usuário do JWT. Os campos de criação nunca são sobrescritos.

Além disso, toda alteração fica registrada numa tabela de histórico, uma linha por campo alterado, com valor antigo, valor novo, quem alterou e quando. A criação e a remoção do ativo também geram registro, com uma foto completa do ativo em JSON — dá para ver como ele nasceu e como estava quando foi removido.

O histórico é consultado em `GET /assets/{id}/history`, paginado, do registro mais recente para o mais antigo. Ele sobrevive à remoção do ativo: um ativo deletado continua tendo seu histórico consultável. O endpoint só retorna **404** quando não existe ativo nem histórico para o id informado; página além do fim retorna lista vazia com os totais da paginação.

## Mensageria

Ao cadastrar um ativo, a API publica um evento `asset.created` no RabbitMQ (exchange topic `asset.events`, fila durável `asset.created.notifications`). Um consumidor na própria aplicação recebe o evento e registra a notificação no log.

O service não fala direto com o RabbitMQ: ele anuncia um evento de domínio dentro da transação, e um listener transacional (`@TransactionalEventListener`, fase `AFTER_COMMIT`) só repassa o evento ao broker depois que a transação confirma no banco. Se o cadastro sofrer rollback, nenhum aviso é publicado — ninguém é notificado de um ativo que não nasceu. A janela restante (a aplicação cair entre o commit e a publicação) é o que o padrão outbox, nos próximos passos, vai fechar.

A publicação é assíncrona: se o consumidor estiver fora do ar, a mensagem fica guardada na fila e é entregue quando ele voltar, sem travar o cadastro. A interface de gerenciamento do RabbitMQ fica em `http://localhost:15672` (usuário e senha `guest` em desenvolvimento local).

## Como rodar

Pré-requisitos: JDK 25 e Docker. O projeto usa o Maven Wrapper, então não é necessário instalar o Maven separadamente.

Sobe o PostgreSQL e o RabbitMQ (portas amarradas em `127.0.0.1`, acessíveis só da própria máquina):

```bash
docker compose up -d
```

Sobe a API com o perfil de desenvolvimento local:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

No Windows PowerShell, use `.\mvnw.cmd` no lugar de `./mvnw` e coloque o argumento entre aspas: `"-Dspring-boot.run.profiles=local"`. Sem o perfil `local`, defina as variáveis `APP_USERNAME`, `APP_PASSWORD` e `JWT_SECRET` — sem elas a aplicação não sobe, de propósito.

A API fica em `http://localhost:8080` e a documentação interativa em
`http://localhost:8080/swagger-ui.html`.

### Testes

```bash
./mvnw test
```

São 19 testes automatizados: service, controllers, autenticação JWT, validação de entrada, tratamento de erros, carregamento do contexto e um teste de integração do fluxo completo. Os testes que tocam o banco sobem um PostgreSQL 17 real e descartável via Testcontainers e aplicam as migrations do Flyway do zero, provando que o schema sobe no mesmo banco usado pela aplicação — é preciso ter o Docker rodando. O teste de integração cadastra um ativo com observação no limite, altera um campo, exclui o ativo e confere o histórico do mais recente para o mais antigo. A mesma suíte roda no CI (GitHub Actions) a cada push e pull request — o selo no topo deste README mostra o status da última execução.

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
- [x] Autenticação com Spring Security e JWT
- [x] Paginação e filtros na listagem de ativos
- [x] Migrations versionadas com Flyway
- [x] Mensageria com RabbitMQ
- [x] Registro de auditoria (quem criou/alterou e quando)
- [x] Histórico completo de alterações por ativo
- [x] CI com GitHub Actions rodando os testes
- [x] Testes de integração com Testcontainers (PostgreSQL real)
- [x] Publicação de eventos só após o commit da transação
- [ ] Padrão outbox para publicação de eventos
- [ ] `publicId` UUIDv7 exposto na API
- [ ] Front-end Angular consumindo a API
