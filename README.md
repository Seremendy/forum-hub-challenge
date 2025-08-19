# CRUD Fórum – Spring Boot + JWT

Projeto de API REST para gerenciamento de tópicos de um fórum, com autenticação via **JWT**. Endpoints principais para **CRUD de tópicos** e **login**.

## ✅ Tecnologias

- Java 21 (ou 17+)
- Spring Boot (Web, Validation, Data JPA, Security)
- MySQL
- Auth0 **java-jwt** (HS256)
- Maven

---

## 📦 Dependências (pom.xml)

```xml
<dependencies>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
  </dependency>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
  </dependency>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
  </dependency>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
  </dependency>

  <!-- JWT Auth0 -->
  <dependency>
    <groupId>com.auth0</groupId>
    <artifactId>java-jwt</artifactId>
    <version>4.4.0</version>
  </dependency>

  <!-- Driver MySQL -->
  <dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
  </dependency>

  <!-- Flyway (opcional) -->
  <!--
  <dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
  </dependency>
  -->
</dependencies>
```

---

## ⚙️ Configuração

Arquivo `src/main/resources/application.properties`:

```properties
# DB
spring.datasource.url=jdbc:mysql://localhost:3306/forumhub?createDatabaseIfNotExist=true&serverTimezone=UTC
spring.datasource.username=${USER}
spring.datasource.password=${PASSWORD}

# JPA
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect

# JWT
jwt.secret=coloque-um-segredo-bem-grande-32chars-ou-mais
jwt.expiration=86400000
jwt.issuer=crud-forum
```

> Durante o desenvolvimento você pode usar `spring.jpa.hibernate.ddl-auto=update` até estabilizar o schema.

---

## 🗃️ Banco de Dados

### Tabelas (SQL)

```sql
CREATE TABLE IF NOT EXISTS topicos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  titulo VARCHAR(100) NOT NULL,
  mensagem VARCHAR(100) NOT NULL,
  data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  estado_do_topico VARCHAR(50) NOT NULL,
  autor VARCHAR(60) NOT NULL,
  curso VARCHAR(60) NOT NULL,
  CONSTRAINT uk_topicos_titulo_mensagem UNIQUE (titulo, mensagem)
);

CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  login VARCHAR(60) NOT NULL UNIQUE,
  senha VARCHAR(255) NOT NULL,
  role  VARCHAR(20)  NOT NULL
);
```

### Usuário de desenvolvimento (opcional)
Crie um usuário com senha **BCrypt** (ex.: `rod / 123456`). Dica rápida com `CommandLineRunner`:

```java
@Bean
CommandLineRunner seed(UsuarioRepository repo, PasswordEncoder enc) {
  return args -> repo.findByLogin("rod").orElseGet(() ->
    repo.save(new Usuario("rod", enc.encode("123456"), Role.ROLE_USER))
  );
}
```

---

## ▶️ Rodando o projeto

```bash
# clonar, abrir no IntelliJ/VSCode, configurar JDK 21

# rodar com maven wrapper
./mvnw spring-boot:run

# ou
mvn spring-boot:run
```

App padrão: `http://localhost:8080`

---

## 🔐 Autenticação (JWT)

Fluxo:
1. **POST** `/auth/login` → recebe `{login, senha}`
2. Resposta: `{ token, type: "Bearer" }`
3. Envie **Authorization: Bearer <token>** em todas as rotas protegidas

### Login (curl)
```bash
curl -X POST http://localhost:8080/auth/login   -H "Content-Type: application/json"   -d '{"login":"rod","senha":"123456"}'
```

Resposta:
```json
{ "token": "eyJhbGciOiJIUzI1NiIs...", "type": "Bearer" }
```

---

## 📚 Endpoints – Tópicos

> Todos exigem header `Authorization: Bearer <token>`.

### Listar todos
```
GET /topicos
```

### Detalhar por ID
```
GET /topicos/{id}
```

### Criar
```
POST /topicos
Content-Type: application/json
Body:
{
  "titulo": "Como configurar CORS no Spring",
  "mensagem": "Estou com erro de CORS",
  "autor": "Rodrigo Morello",
  "curso": "Spring Boot"
}
```

### Atualizar (PUT)
```
PUT /topicos/{id}
Content-Type: application/json
Body:
{
  "titulo": "Como configurar CORS (atualizado)",
  "mensagem": "Corrigi o 403 desabilitando CSRF no dev.",
  "autor": "Rodrigo Morello",
  "curso": "Spring Boot",
  "status": "RESOLVIDO"
}
```

### Remover
```
DELETE /topicos/{id}
```

---

## 🧪 Exemplos (curl)

Listar:
```bash
curl -X GET http://localhost:8080/topicos   -H "Authorization: Bearer $TOKEN"
```

Criar:
```bash
curl -X POST http://localhost:8080/topicos   -H "Authorization: Bearer $TOKEN"   -H "Content-Type: application/json"   -d '{"titulo":"Exemplo","mensagem":"Primeiro topico","autor":"Rodrigo","curso":"Spring Boot"}'
```

Atualizar:
```bash
curl -X PUT http://localhost:8080/topicos/1   -H "Authorization: Bearer $TOKEN"   -H "Content-Type: application/json"   -d '{"titulo":"Exemplo (editado)","mensagem":"Atualizado","autor":"Rodrigo","curso":"Spring Boot","status":"RESOLVIDO"}'
```

Deletar:
```bash
curl -X DELETE http://localhost:8080/topicos/1   -H "Authorization: Bearer $TOKEN"
```

---

## 🧰 Insomnia

1. Importe o arquivo **insomnia_crud_forum.json** (anexo neste chat).
2. Configure o ambiente:
   - `baseUrl` = `http://localhost:8080`
   - `token` = cole o token retornado pelo login
3. Use as requisições já prontas.

---

## 🩺 Troubleshooting

- **401 Unauthorized** → faltou `Authorization: Bearer <token>` ou token inválido/expirado
- **403 Forbidden** → autenticou, mas sem permissão (se você restringir por role futuramente)
- **415 Unsupported Media Type** → faltou `Content-Type: application/json`
- **400 Bad Request** → validação: campos obrigatórios no DTO
- **409 Conflict** → tópico duplicado (título + mensagem já existem)
- **Erro de login** → verifique se a senha no banco está **BCrypt** e o `PasswordEncoder` é `BCryptPasswordEncoder`

---

## 📁 Estrutura sugerida

```
src/main/java/com/morello/crud_forum/
├─ topicos/
│  ├─ entity/Topico.java
│  ├─ dto/{TopicoRequest,TopicoListResponse,TopicoDetalheResponse,TopicoUpdateRequest}.java
│  ├─ TopicoRepository.java
│  ├─ TopicoService.java
│  └─ TopicoController.java
├─ auth/
│  ├─ controller/AutenticacaoController.java
│  ├─ dto/{LoginRequest,TokenResponse}.java
│  ├─ domain/{Usuario.java,Role.java}
│  └─ UsuarioRepository.java
├─ security/{SecurityConfigurations.java,SecurityFilter.java,TokenService.java,AutenticacaoService.java}
└─ common/exception/{ApiExceptionHandler.java,ResourceNotFoundException.java,DuplicateResourceException.java}
```

---

> Dica: mantenha apenas **uma** classe de segurança criando `SecurityFilterChain`. Evite `spring.main.allow-bean-definition-overriding=true`.

Boa codificação! 🚀
