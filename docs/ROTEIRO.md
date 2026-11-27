# Roteiro de Implementação — Workshop Spring Boot + MongoDB

Este roteiro acompanha **todas as 18 etapas** do material oficial (Prof. Dr. Nelio Alves), implementadas em **Spring Boot 4.0.10 + Java 25 LTS** e validadas com testes automatizados.

---

## Fase 1 — Fundação e Primeiro Endpoint REST

### Etapa 1 — Estrutura inicial do projeto
- [x] Projeto Spring Boot 4.0.10 + Java 25 gerado com `spring-boot-starter-webmvc` e `spring-boot-starter-data-mongodb`
- [x] Pacotes da arquitetura criados (`config`, `domain`, `dto`, `repository`, `services`, `resources`)
- [x] Repositório Git inicializado e conectado ao GitHub

### Etapa 2 — Entity `User` e REST funcionando
- [x] `domain/User.java` implementada com atributos básicos, construtores (sem coleções no construtor parametrizado), getters/setters, `hashCode`/`equals` apenas por `id` e `Serializable` (`1L`)
- [x] `resources/UserResource.java` anotada com `@RestController` e `@RequestMapping(value = "/users")`
- [x] Endpoint `GET /users` funcionando com `ResponseEntity`

---

## Fase 2 — Conexão com MongoDB, Carga Inicial e Padrão DTO

### Etapa 3 — Conectando ao MongoDB com Repository e Service
- [x] `User` anotada com `@Document(collection = "user")` e `@Id`
- [x] `repository/UserRepository.java` estendendo `MongoRepository<User, String>`
- [x] `services/UserService.java` com `findAll()` e injeção por construtor
- [x] `UserResource` integrada ao `UserService`
- [x] `spring.mongodb.uri=mongodb://localhost:27017/workshop_mongo` configurada em `application.properties`

### Etapa 4 — Operação de instanciação da base de dados
- [x] `config/Instantiation.java` (`@Configuration`, `@Profile("!test")`, `CommandLineRunner`) criada limpando coleções e populando `Maria Brown`, `Alex Green` e `Bob Grey` com `saveAll`

### Etapa 5 — Usando padrão DTO para retornar usuários
- [x] `dto/UserDTO.java` criada (`Serializable`, `id`, `name`, `email`)
- [x] `UserResource.findAll()` refatorado para retornar `List<UserDTO>`

---

## Fase 3 — CRUD Completo de `User` e Tratamento de Exceções

### Etapa 6 — Obtendo um usuário por ID + Tratamento de Erro 404
- [x] `services/exception/ObjectNotFoundException.java` criada (`RuntimeException`)
- [x] `UserService.findById(String id)` implementada com `Optional<User>` + `orElseThrow`
- [x] `GET /users/{id}` implementada em `UserResource` retornando `UserDTO`
- [x] `resources/exception/StandardError.java` e `ResourceExceptionHandler.java` (`@ControllerAdvice`, `jakarta.servlet.http.HttpServletRequest`, HTTP `404`)

### Etapa 7 — Inserção de usuário com `POST`
- [x] `UserService.insert(User)` e `UserService.fromDTO(UserDTO)` implementados
- [x] `POST /users` em `UserResource` retornando HTTP `201 Created` + header `Location`

### Etapa 8 — Deleção de usuário com `DELETE`
- [x] `UserService.delete(String id)` validando existência com `findById` e removendo via `deleteById`
- [x] `DELETE /users/{id}` em `UserResource` retornando HTTP `204 No Content`

### Etapa 9 — Atualização de usuário com `PUT`
- [x] `UserService.update(User)` + `updateData(User, User)` implementados
- [x] `PUT /users/{id}` em `UserResource` retornando HTTP `204 No Content`

---

## Fase 4 — Modelagem NoSQL: Aninhamento, Projeções e Referências

### Etapa 10 — Criando entity `Post` com autor aninhado
- [x] `domain/Post.java` (`@Document`, `@Id`, `date`, `title`, `body`, `author`, `comments`) criada
- [x] `repository/PostRepository.java` estendendo `MongoRepository<Post, String>`
- [x] Carga inicial em `Instantiation` populando os 2 posts da Maria Brown (`"Partiu viagem"` e `"Bom dia"`)

### Etapa 11 — Projeção dos dados do autor com `AuthorDTO`
- [x] `dto/AuthorDTO.java` (`id`, `name`) criada e utilizada em `Post`
- [x] `Instantiation` salva os `User` antes de criar os `AuthorDTO`

### Etapa 12 — Referenciando os posts do usuário (`@DBRef`)
- [x] Atributo `posts` adicionado em `User` com `@DBRef(lazy = true)`
- [x] `Instantiation` associa os posts à Maria e salva o documento atualizado

### Etapa 13 — Endpoint para retornar os posts de um usuário
- [x] `GET /users/{id}/posts` implementada em `UserResource`

### Etapa 14 — Obtendo um post por ID
- [x] `services/PostService.java` com `findById(String id)` criada
- [x] `resources/PostResource.java` (`/posts`) com `GET /posts/{id}` criada

### Etapa 15 — Acrescentando comentários aninhados aos posts
- [x] `dto/CommentDTO.java` (`text`, `date`, `author`) criada
- [x] `List<CommentDTO> comments` incluída em `Post`
- [x] `Instantiation` populando os 3 comentários nos 2 posts

---

## Fase 5 — Consultas Avançadas com Spring Data MongoDB

### Etapa 16 — Consulta simples com Query Methods
- [x] `PostRepository.findByTitleContainingIgnoreCase(String text)` declarada
- [x] `resources/util/URL.java` com `decodeParam(String text)` (UTF-8) implementada
- [x] `GET /posts/titlesearch?text=...` implementada em `PostResource`

### Etapa 17 — Consulta simples com `@Query` e `$regex`
- [x] `PostRepository.searchTitle(String text)` com `@Query("{ 'title': { $regex: ?0, $options: 'i' } }")` implementada
- [x] `PostService.findByTitle(String text)` conectada à `searchTitle`

### Etapa 18 — Consulta com vários critérios (`fullSearch`)
- [x] `PostRepository.fullSearch(String text, Date minDate, Date maxDate)` com `$and`, `$or`, `$gte`, `$lte` e `$regex` sobre `title`, `body` e `comments.text`
- [x] `PostService.fullSearch` somando +24 horas a `maxDate` para abranger o dia inteiro
- [x] `URL.convertDate(String textDate, Date defaultValue)` implementada (`yyyy-MM-dd`, GMT)
- [x] `GET /posts/fullsearch?text=...&minDate=...&maxDate=...` implementada em `PostResource`

---

## Fase 6 — Qualidade e Validação Automatizada
- [x] Testes unitários de `URL`, `UserService` e `PostService`
- [x] Testes de camada web (`@WebMvcTest` + `MockMvc`) para `UserResource`, `PostResource` e `ResourceExceptionHandler`
- [x] Teste de contexto Spring Boot (`WorkshopmongoApplicationTests` com `@ActiveProfiles("test")`)
