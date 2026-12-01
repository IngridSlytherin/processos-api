# Processos API

API REST de estudo em **Java 17 + Spring Boot 3** para cadastrar processos judiciais e suas movimentações.

Projeto criado para praticar o ecossistema Java na prática: orientação a objetos, Spring (MVC, injeção de dependência), JPA/Hibernate, Bean Validation, testes com JUnit 5 e Mockito, Docker e integração contínua.

## Tecnologias

| Tecnologia | Onde aparece no projeto |
| --- | --- |
| Java 17 (records, streams, lambdas, `Optional`, `LocalDate`) | `dto/`, `service/ProcessoService.java` |
| Spring Boot 3 / Spring MVC | `controller/ProcessoController.java` |
| Injeção de dependência (por construtor) | `ProcessoService`, `ProcessoController` |
| JPA / Hibernate (`@Entity`, `@OneToMany`, `@ManyToOne`, JPQL com `JOIN FETCH`) | `model/`, `repository/` |
| Migrações de banco com Flyway | `src/main/resources/db/migration/` |
| Bean Validation (`@NotBlank`, `@Valid`) | `dto/ProcessoRequest.java` |
| Tratamento de erros global (`@RestControllerAdvice`, `ProblemDetail`) | `exception/TratadorDeErros.java` |
| JUnit 5 + Mockito (testes de unidade) | `ProcessoServiceTest.java` |
| MockMvc + H2 (testes de integração) | `ProcessoControllerTest.java` |
| Docker e Docker Compose (API + PostgreSQL) | `Dockerfile`, `docker-compose.yml` |
| Integração contínua com GitHub Actions | `.github/workflows/ci.yml` |

## Arquitetura

```
Requisição HTTP
   ↓
ProcessoController   (camada web: recebe, valida, devolve o status HTTP)
   ↓
ProcessoService      (regras de negócio, transações)
   ↓
ProcessoRepository   (Spring Data JPA → Hibernate → banco)
```

Regras de negócio implementadas:

- não pode haver dois processos com o mesmo número;
- todo processo nasce com a movimentação "Processo distribuído";
- um processo arquivado não pode ser arquivado de novo nem receber movimentações.

## Migrações (Flyway)

A estrutura do banco é versionada em arquivos SQL, aplicados automaticamente quando a aplicação sobe:

| Versão | Arquivo | O que faz |
| --- | --- | --- |
| V1 | `V1__cria_tabelas.sql` | Cria as tabelas `processo` e `movimentacao` e o índice da chave estrangeira |
| V2 | `V2__dados_iniciais.sql` | Insere 3 processos de exemplo com movimentações |

O Flyway registra o que já rodou na tabela `flyway_schema_history`. Para mudar o banco, cria-se uma nova versão (`V3__...sql`); migrações já aplicadas nunca são editadas.

## Endpoints

| Método | Rota | O que faz | Status |
| --- | --- | --- | --- |
| `GET` | `/processos` | Lista do mais recente ao mais antigo (filtro opcional `?status=ATIVO`) | 200 |
| `GET` | `/processos/{id}` | Busca um processo com as movimentações | 200 / 404 |
| `POST` | `/processos` | Cadastra um processo | 201 / 400 / 422 |
| `POST` | `/processos/{id}/movimentacoes` | Adiciona uma movimentação | 200 / 404 / 422 |
| `PATCH` | `/processos/{id}/arquivar` | Arquiva o processo | 200 / 404 / 422 |

Exemplo de cadastro:

```bash
curl -X POST http://localhost:8080/processos \
  -H "Content-Type: application/json" \
  -d '{"numero":"0001234-56.2026.8.26.0100","classe":"Cível","assunto":"Cobrança","dataDistribuicao":"2026-03-10"}'
```

## Como rodar

**Com Java 17 e Maven instalados** (usa banco H2 em memória):

```bash
mvn spring-boot:run
```

Console do H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:processos`, usuário `sa`).

**Com Docker** (API + PostgreSQL):

```bash
docker compose up --build
```

**Rodar os testes:**

```bash
mvn test
```

## Próximos passos de estudo

- [x] Migrações de banco com Flyway
- [ ] Paginação com `Pageable`
- [ ] Documentação da API com Swagger (springdoc-openapi)
- [ ] Uma tela simples com JSF ou Thymeleaf
