# CameloCare — Client Service

O CameloCare conecta ciclistas a oficinas especializadas em manutenção de bicicletas. O Client Service gerencia o cadastro de ciclistas e seus equipamentos. O serviço é responsável por seus dados e usa um banco PostgreSQL independente dos demais microsserviços.

## Funcionalidades

- **Ciclistas** — Cadastro, consulta por ID, listagem e atualização. O serviço valida os dígitos verificadores do CPF, rejeita sequências repetidas, remove a máscara do CPF e normaliza o e-mail para minúsculas. CPF e e-mail são verificados para evitar duplicidade.
- **Equipamentos** — Cadastro vinculado a um ciclista existente, consulta por ID, listagem por ciclista e atualização. O serviço valida o tipo de equipamento e preserva o proprietário na atualização.

## Tecnologias

| Tecnologia | Uso |
| --- | --- |
| Java 21 e Spring Boot 3.5.16 | Linguagem e configuração da aplicação |
| Spring Web (Spring MVC) e Jakarta Bean Validation | API REST e validação dos campos de entrada |
| Spring Data JPA, Hibernate e PostgreSQL 16 | Persistência de ciclistas e equipamentos |
| Flyway | Migrações SQL versionadas |
| Spring Boot Actuator | Verificação de saúde da aplicação |
| Lombok | Geração de acessores nas entidades |
| H2 em memória | Banco do perfil de testes |
| JUnit 5, Mockito e MockMvc | Testes automatizados |
| Maven 3.9.9 | Build via Maven Wrapper incluído no projeto |

## Arquitetura e organização

O fluxo de persistência segue **Controller → Service → Repository → PostgreSQL**.

| Pacote ou recurso | Responsabilidade |
| --- | --- |
| `controller` | Rotas HTTP, validação da requisição e tratamento de exceções HTTP. |
| `dto` | Campos de entrada e saída da API. Os DTOs de resposta selecionam os campos expostos, incluindo apenas o ID do proprietário no equipamento. |
| `service` e `service/command` | Regras de negócio e transações. Os comandos representam a entrada interna dos serviços. |
| `repository` | Persistência e consultas derivadas com Spring Data JPA. |
| `entity` e `enums` | Mapeamentos JPA e tipos de equipamento. |
| `exception` | Exceções de validação de negócio, duplicidade e recurso inexistente. |
| `db/migration` | Scripts Flyway que definem e evoluem o esquema. |
| `src/test` | Testes de serviço, persistência, HTTP e contexto Spring. |

```text
xpe-camelocare-client-service/
├── .mvn/wrapper/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src/
    ├── main/
    │   ├── java/br/com/rfsoft/camelocare/client/
    │   │   ├── ClientServiceApplication.java
    │   │   ├── controller/
    │   │   ├── dto/
    │   │   ├── entity/
    │   │   ├── enums/
    │   │   ├── exception/
    │   │   ├── repository/
    │   │   └── service/command/
    │   └── resources/
    │       ├── application.yml
    │       └── db/migration/V1__create_cyclist_and_equipment.sql
    └── test/
        ├── java/br/com/rfsoft/camelocare/client/
        └── resources/application-test.yml
```

## Modelo de dados

| Entidade | Tabela | Campos |
| --- | --- | --- |
| `Cyclist` | `cyclist` | `id`, `name`, `cpf`, `email`, `phone`, `createdAt`, `updatedAt` |
| `Equipment` | `equipment` | `id`, `cyclist`, `name`, `type`, `brand`, `model`, `createdAt`, `updatedAt` |

Um ciclista pode ter zero ou mais equipamentos. Cada equipamento pertence a um ciclista pela chave estrangeira obrigatória `equipment.cyclist_id → cyclist.id`, com índice em `cyclist_id`. CPF e e-mail têm restrições de unicidade em `cyclist`. O CPF é armazenado como texto de até 11 caracteres, preservando zeros à esquerda. O tipo de equipamento é persistido pelo nome da constante do enum.

## API REST

| Método | Endpoint | Descrição |
| --- | --- | --- |
| `POST` | `/api/v1/cyclists` | Cadastra um ciclista. |
| `GET` | `/api/v1/cyclists` | Lista os ciclistas. |
| `GET` | `/api/v1/cyclists/{id}` | Consulta um ciclista por ID. |
| `PUT` | `/api/v1/cyclists/{id}` | Atualiza os dados de um ciclista. |
| `POST` | `/api/v1/cyclists/{cyclistId}/equipment` | Cadastra um equipamento para o ciclista informado. |
| `GET` | `/api/v1/cyclists/{cyclistId}/equipment` | Lista os equipamentos do ciclista. |
| `GET` | `/api/v1/equipment/{id}` | Consulta um equipamento por ID. |
| `PUT` | `/api/v1/equipment/{id}` | Atualiza um equipamento e preserva o proprietário. |

| Código | Quando ocorre |
| --- | --- |
| `200 OK` | Consulta ou atualização concluída. Uma coleção sem registros retorna `[]`. |
| `201 Created` | Cadastro concluído, com o recurso criado no corpo e sua URI no cabeçalho `Location`. |
| `400 Bad Request` | Campos obrigatórios ausentes, JSON inválido, parâmetro incompatível ou violação de regra de negócio. |
| `404 Not Found` | Ciclista ou equipamento inexistente. Na listagem de equipamentos, distingue ciclista inexistente de ciclista sem equipamentos. |
| `409 Conflict` | Duplicidade identificada pelo serviço ou violação de unicidade confirmada pelo banco. |

O tratamento global usa `ProblemDetail` com `application/problem+json`. Erros de validação de campos podem incluir a lista `fields` com os nomes dos campos rejeitados.

### Exemplos de requisições

Envie os corpos com `Content-Type: application/json`. Os exemplos usam dados fictícios.

**Cadastrar ciclista** com `POST /api/v1/cyclists`. Nome, CPF e e-mail são obrigatórios. Telefone é opcional.

```json
{
  "name": "Ciclista de Exemplo",
  "cpf": "012.345.678-90",
  "email": "ciclista@example.test"
}
```

**Cadastrar equipamento** com `POST /api/v1/cyclists/{cyclistId}/equipment`. Use o ID devolvido pelo cadastro do ciclista. Nome e tipo são obrigatórios. Marca e modelo são opcionais.

```json
{
  "name": "Bicicleta urbana",
  "type": "BICYCLE",
  "brand": "Marca Exemplo",
  "model": "Urbana"
}
```

Os tipos permitidos são `BICYCLE` e `ELECTRIC_BICYCLE`. O enum reserva `SCOOTER` e `OTHER` para evolução futura, e o serviço rejeita esses valores no cadastro e na atualização.

## Configuração e execução local

Instale o JDK 21 e disponibilize o PostgreSQL com o banco `camelocare_client_db`. O Maven Wrapper está incluído. A conexão padrão em `src/main/resources/application.yml` é `jdbc:postgresql://localhost:5432/camelocare_client_db`.

Use uma conta local autorizada a conectar-se ao banco e a aplicar as migrações no esquema de destino. Para usar credenciais do seu ambiente, configure `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` na sessão que iniciará a aplicação. Para sobrescrever o endereço JDBC, use `SPRING_DATASOURCE_URL`.

Na raiz do serviço, execute no PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

A aplicação atende em `http://localhost:8081`. Consulte `http://localhost:8081/actuator/health` para verificar a saúde da aplicação.

Durante a inicialização, o Flyway aplica as migrações pendentes em `classpath:db/migration`. A V1 cria as tabelas `cyclist` e `equipment`. Em seguida, o Hibernate valida o esquema com `spring.jpa.hibernate.ddl-auto: validate`.

## Testes automatizados

```powershell
.\mvnw.cmd -B -ntp clean test
```

| Categoria | Cobertura | Casos aprovados nos relatórios locais do Surefire |
| --- | --- | ---: |
| Service | Regras de negócio com JUnit 5 e Mockito, com repositórios simulados. | 40 |
| Repository | Consultas derivadas e restrições de persistência com H2 em memória. | 11 |
| Controller | Endpoints, códigos HTTP, cabeçalho `Location`, validação e `ProblemDetail` com MockMvc e serviços simulados. | 23 |
| Contexto | Inicialização da aplicação com o perfil `test`. | 1 |
| **Total** | | **75** |

Os testes de repositório e contexto usam H2 em memória no perfil `test`. O Flyway aplica a V1 nesse banco e o Hibernate valida o esquema. A suíte automatizada dispensa uma instância PostgreSQL.

## Limitações do MVP

Exclusão de cadastros, autenticação e autorização, paginação e integração HTTP com os demais microsserviços seguem pendentes. A cobertura de unicidade inclui testes com H2 e simulação de conflito na camada HTTP. Gravações concorrentes no PostgreSQL ainda carecem de um teste específico.

## Contexto acadêmico

O CameloCare é desenvolvido na pós-graduação em Arquitetura de Software com IA da XP Educação.

## Swagger UI e OpenAPI

- [Swagger UI](http://localhost:8081/swagger-ui/index.html)
- [Documento OpenAPI](http://localhost:8081/v3/api-docs)

Inicie o serviço na porta 8081 e abra a interface para consultar parâmetros, corpos e respostas.
