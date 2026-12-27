# Asset Manager API

API REST para cadastro e controle de ativos de TI (notebooks, monitores, periféricos), construída como projeto de estudo de **Java + Spring Boot** por um técnico de suporte de campo em transição para backend.

## Tecnologias

- Java 25
- Spring Boot 4.2.1 (Spring Web, Spring Data JPA, Bean Validation)
- PostgreSQL 17 via Docker Compose
- Swagger/OpenAPI (springdoc)
- JUnit 5 e Mockito (testes unitários)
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

Pré-requisitos: JDK 25, Maven (ou abrir o projeto no IntelliJ IDEA) e Docker.

Sobe o PostgreSQL:

```bash
docker compose up -d
```

Sobe a API:

```bash
mvn spring-boot:run
```

A API fica em `http://localhost:8080` e a documentação interativa em
`http://localhost:8080/swagger-ui.html`.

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
- [ ] Ampliar a cobertura de testes (controller)
- [ ] Paginação e filtros na listagem de ativos
- [ ] Autenticação com Spring Security
