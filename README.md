# Mini agenda de exames em Spring

## Tecnologias

- Java 25
- Spring Boot 4.2 — Web, Data JPA e Validation
- PostgreSQL
- Flyway
- Maven com Maven Wrapper
- Lombok
- JUnit 5 e Mockito

## Como subir o banco e rodar a aplicação

1. Tenha o **Java 25** e o **PostgreSQL** instalados na porta `5432`.
2. Crie um banco de dados vazio chamado `agenda_exames`.
3. Se o seu usuário e senha do PostgreSQL não forem `postgres`, copie o arquivo `.env.example` para `.env` na raiz do projeto e coloque seus dados.
4. Na raiz do projeto, suba a aplicação. O Flyway cria as tabelas automaticamente ao iniciar:

```bash
# Windows PowerShell
.\mvnw.cmd spring-boot:run

# Linux / Mac
./mvnw spring-boot:run
```

A API fica disponível em `http://localhost:8080`.

## Como rodar os testes

Para rodar todos os testes com o PostgreSQL:

```bash
.\mvnw.cmd test
```

Para rodar apenas os testes unitários, sem precisar do banco:

```bash
.\mvnw.cmd test -Dtest=*ValidatorTest,*ServiceTest
```

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/pacientes` | Cadastra um paciente |
| `GET` | `/pacientes/{id}` | Busca paciente por ID |
| `POST` | `/salas` | Cadastra uma sala |
| `POST` | `/tipos-exame` | Cadastra um tipo de exame |
| `POST` | `/agendamentos` | Cria um agendamento |
| `PATCH` | `/agendamentos/{id}/status` | Altera o status do agendamento; `motivoCancelamento` é obrigatório ao cancelar |
| `GET` | `/agendamentos?data=2027-12-10&salaId=1&status=AGENDADO&page=0&size=20` | Lista a agenda do dia paginada; `salaId` e `status` são opcionais |

## Documentação OpenAPI / Swagger

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Decisões tomadas

- **Tipos de exame:** o `POST /tipos-exame` verifica se já não existe um exame com o mesmo nome e a mesma duração cadastrados.
- **Validação de schema:** foi usado `spring.jpa.hibernate.ddl-auto=validate` em vez de `none` para o Hibernate conferir se as entidades batem com as migrations do Flyway.
- **Mudança de status com `PATCH`:** atualiza apenas o status e o motivo em caso de cancelamento.
- **Sala ativa por padrão:** se o campo `ativa` não vier no `POST /salas`, a sala é salva como `true`.
- **Lombok:** usado nas entidades e DTOs para evitar getters, setters e construtores repetitivos.

## Uso de IA

- Apoio na estruturação geral do projeto e para tirar dúvidas pontuais durante o desenvolvimento.
- Auxílio na definição do tratamento e retorno de erros da API.
- Auxílio na definição e escrita dos testes unitários a partir dos critérios de aceite do enunciado.
- Apoio na organização e revisão do README.
- Escrita dos testes de integração com o Postgresql

## O que faria com mais tempo