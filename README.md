# Ativos API

API REST para cadastro e controle de ativos de TI (notebooks, monitores, periféricos), construída como projeto de estudo de **Java + Spring Boot**.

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
- `Ativo` — entidade JPA que representa a tabela de ativos

## Endpoints

| Método | Rota          | Descrição                              |
|--------|---------------|----------------------------------------|
| POST   | `/ativos`     | Cadastra um novo ativo                 |
| GET    | `/ativos`     | Lista todos os ativos                  |
| GET    | `/ativos/{id}`| Busca um ativo pelo id                 |
| PATCH  | `/ativos/{id}`| Atualiza parcialmente um ativo         |
| DELETE | `/ativos/{id}`| Remove um ativo                        |

O PATCH é parcial: só os campos enviados no JSON são alterados, os demais mantêm o valor original.

## Como rodar

Pré-requisitos: JDK 25 e Maven (ou abrir o projeto no IntelliJ IDEA).

```bash
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

## Exemplo de uso

Cadastrar um ativo:

```http
POST http://localhost:8080/ativos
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

Atualizar só o local do ativo 1:

```http
PATCH http://localhost:8080/ativos/1
Content-Type: application/json

{
  "local": "Suporte"
}
```

## Próximos passos

- [ ] Tratamento de erros (404 para ativo não encontrado)
- [ ] Validação dos dados de entrada (Bean Validation)
- [ ] Camada de serviço (service)
- [ ] PostgreSQL no lugar do H2
- [ ] Documentação com Swagger/OpenAPI
- [ ] Testes automatizados
