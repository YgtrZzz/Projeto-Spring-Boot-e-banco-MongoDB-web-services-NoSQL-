# Workshop Spring Boot + MongoDB

API RESTful para gerenciamento de **usuários**, **postagens** e **comentários**, desenvolvida com **Spring Boot 4**, **Java 25** e **MongoDB**. O projeto aplica modelagem orientada a documentos (objetos aninhados e referências `@DBRef`), padrão DTO, tratamento global de exceções e consultas personalizadas com Spring Data MongoDB.

---

## Tecnologias utilizadas

- **Java 25** (LTS)
- **Spring Boot 4.0.10**
- **Spring WebMVC** (`spring-boot-starter-webmvc`)
- **Spring Data MongoDB** (`spring-boot-starter-data-mongodb`)
- **MongoDB** (banco NoSQL orientado a documentos)
- **Maven Wrapper** (`mvnw` / `mvnw.cmd`)
- **JUnit 5**, **Mockito** e **MockMvc** (testes automatizados)

---

## Estrutura do projeto

```text
src/main/java/com/nelioalves/workshopmongo/
├── WorkshopmongoApplication.java   # Ponto de entrada da aplicação
├── config/                         # Carga inicial da base (Instantiation)
├── domain/                         # Documentos MongoDB (User e Post)
├── dto/                            # Projeções e objetos aninhados (UserDTO, AuthorDTO, CommentDTO)
├── repository/                     # Interfaces MongoRepository e consultas personalizadas
├── services/                       # Regras de negócio (UserService, PostService)
│   └── exception/                  # ObjectNotFoundException
└── resources/                      # Controladores REST (UserResource, PostResource)
    ├── exception/                  # Tratamento global de erros (StandardError, ResourceExceptionHandler)
    └── util/                       # Utilitário de decodificação de URL e conversão de datas
```

### Modelo de dados

- **`user`**: armazena os usuários e mantém referências *lazy* (`@DBRef(lazy = true)`) para seus posts.
- **`post`**: armazena as publicações com os dados resumidos do autor (`AuthorDTO`) e a lista de comentários (`CommentDTO`) aninhados no próprio documento.

---

## Endpoints da API

### Usuários (`/users`)

| Método | Rota | Descrição | Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/users` | Lista todos os usuários (`UserDTO`) | `200 OK` |
| `GET` | `/users/{id}` | Busca um usuário por ID | `200 OK` / `404 Not Found` |
| `POST` | `/users` | Cadastra um novo usuário | `201 Created` (`Location`) |
| `PUT` | `/users/{id}` | Atualiza `name` e `email` do usuário | `204 No Content` / `404 Not Found` |
| `DELETE` | `/users/{id}` | Remove um usuário por ID | `204 No Content` / `404 Not Found` |
| `GET` | `/users/{id}/posts` | Lista os posts de um usuário | `200 OK` / `404 Not Found` |

### Posts (`/posts`)

| Método | Rota | Descrição | Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/posts/{id}` | Busca um post completo por ID (com autor e comentários) | `200 OK` / `404 Not Found` |
| `GET` | `/posts/titlesearch?text=...` | Busca posts por texto no título (*case-insensitive* via `$regex`) | `200 OK` |
| `GET` | `/posts/fullsearch?text=...&minDate=...&maxDate=...` | Busca posts por texto (título, corpo ou comentários) e intervalo de datas (`yyyy-MM-dd`) | `200 OK` |

Uma coleção pronta com exemplos de todas as requisições está disponível em [`docs/requests.http`](docs/requests.http).

---

## Como executar

### Pré-requisitos

- **Java 25** instalado e configurado no `PATH`
- **MongoDB** em execução localmente na porta padrão `27017` (ou uma URI do MongoDB Atlas)

### 1. Clonar o repositório

```bash
git clone https://github.com/YgtrZzz/workshop-springboot4-mongodb.git
cd workshop-springboot4-mongodb
```

### 2. Configurar a conexão (opcional)

Por padrão, a aplicação conecta ao MongoDB local em `src/main/resources/application.properties`:

```properties
spring.mongodb.uri=mongodb://localhost:27017/workshop_mongo
```

### 3. Executar a aplicação

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

Ao iniciar, a aplicação sobe na porta **`8080`** e executa automaticamente a classe `Instantiation`, populando o banco `workshop_mongo` com usuários, posts e comentários de exemplo.

### 4. Executar os testes automatizados

```powershell
# Windows
.\mvnw.cmd test

# Linux / macOS
./mvnw test
```

Os testes rodam sob o perfil `test` (`@ActiveProfiles("test")`), isolados da carga inicial e sem necessidade de uma instância ativa do MongoDB.

---

## Referência

Projeto desenvolvido com base no curso *Programação Orientada a Objetos com Java* — Prof. Dr. Nelio Alves (Educandoweb), atualizado para Spring Boot 4 e Java 25.
