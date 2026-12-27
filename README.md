# Asset Manager API

API REST para cadastro e controle de ativos de TI (notebooks, monitores, periféricos), construída como projeto de estudo de **Java + Spring Boot** por um técnico de suporte de campo em transição para backend.

## Tecnologias

- Java 25
- Spring Boot 4.2.1 (Spring Web, Spring Data JPA, Bean Validation)
- PostgreSQL 17 via Docker Compose (banco padrão)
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
- `dto` — contrato da API: `AssetRequest` (entrada do cadastro), `AssetUpdateRequest` (entrada da atualização parcial) e `AssetResponse` (saída). A entidade nunca é exposta diretamente.
- `exception` — exceções próprias e tratamento global de erros.
- `Asset` — entidade JPA que representa a tabela de ativos.

## Endpoints

| Método | Rota           | Descrição                              |
|--------|----------------|----------------------------------------|
| POST   | `/assets`      | Cadastra um novo ativo                 |
| GET    | `/assets`      | Lista todos os ativos                  |
| GET    | `/assets/{id}` | Busca um ativo pelo id                 |
| PATCH  | `/assets/{id}` | Atualiza parcialmente um ativo         |
| DELETE | `/assets/{id}` | Remove um ativo                        |

O PATCH é parcial: só os campos enviados no JSON são alterados, os demais mantêm o valor original.

## Validação e erros

- Todos os campos do cadastro são obrigatórios (`@NotBlank`).
- O `assetTag` (número de patrimônio) precisa ter exatamente 6 dígitos.
- Dado inválido retorna **400** com um mapa campo → mensagem de erro.
- Id inexistente retorna **404** com mensagem clara: `{"error": "Asset not found: id 99"}`.
- Patrimônio (`assetTag`) duplicado retorna **409 Conflict** — a unicidade é garantida por restrição no banco e tratada na API.

## Como rodar

Pré-requisitos: JDK 25 e Docker. O projeto usa o Maven Wrapper, então não é necessário instalar o Maven separadamente.

### PostgreSQL (padrão)

Sobe o PostgreSQL:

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

Os testes usam H2 em memória e não dependem do PostgreSQL ou do MySQL estarem ligados.

## Exemplo de uso

Cadastrar um ativo:

```http
POST http://localhost:8080/assets
Content-Type: application/json

{
  "assetTag": "077990",
  "category": "Notebook",
  "brand": "Dell",
  "model": "Pro 16",
  "location": "TI",
  "owner": "marcos.rsantos"
}
```

Atualizar só o local do ativo 1:

```http
PATCH http://localhost:8080/assets/1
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
- [ ] Paginação e filtros na listagem de ativos
- [ ] Autenticação com Spring Security e JWT
