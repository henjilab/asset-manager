# Assets API

API REST para cadastro e controle de assets de TI (notebooks, monitores, periféricos), construída como projeto de estudo de **Java + Spring Boot**.

## Tecnologias

- Java 25
- Spring Boot 4.2.1 (Spring Web + Spring Data JPA)
- H2 Database (banco em memória para desenvolvimento)
- Lombok
- Maven

## Arquitetura

O projeto segue a separação em camadas:

- `controller` — recebe as requisições HTTP e devolve as respostas em JSON
- `repository` — conversa com o banco de dados (Spring Data JPA, sem SQL manual)
- `Asset` — entidade JPA que representa a tabela de assets

## Endpoints

| Método | Rota          | Descrição                              |
|--------|---------------|----------------------------------------|
| POST   | `/assets`     | Cadastra um novo asset                 |
| GET    | `/assets`     | Lista todos os assets                  |
| GET    | `/assets/{id}`| Busca um asset pelo id                 |
| PATCH  | `/assets/{id}`| Atualiza parcialmente um asset         |
| DELETE | `/assets/{id}`| Remove um asset                        |

O PATCH é parcial: só os campos enviados no JSON são alterados, os demais mantêm o valor original.

## Como rodar

Pré-requisitos: JDK 25 e Maven (ou abrir o projeto no IntelliJ IDEA).

```bash
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

## Exemplo de uso

Cadastrar um asset:

```http
POST http://localhost:8080/assets
Content-Type: application/json

{
  "patrimonio": "077990",
  "categoria": "Notebook",
  "marca": "Dell",
  "modelo": "Pro 16",
  "local": "TI",
  "responsavel": "marcos.rsantos"
}
```

Atualizar só o local do asset 1:

```http
PATCH http://localhost:8080/assets/1
Content-Type: application/json

{
  "local": "Suporte"
}
```

## Próximos passos

- [ ] Tratamento de erros (404 para asset não encontrado)
- [ ] Validação dos dados de entrada (Bean Validation)
- [ ] Camada de serviço (service)
- [ ] PostgreSQL no lugar do H2
- [ ] Documentação com Swagger/OpenAPI
- [ ] Testes automatizados
