# Workshop Spring Boot + MongoDB

Projeto prático baseado no capítulo **Projeto MongoDB com Spring Boot** e no **Nivelamento sobre NoSQL e MongoDB** do curso *Programação Orientada a Objetos com Java* (Prof. Dr. Nelio Alves — Educandoweb), estruturado com **Spring Boot 4** e **Java 25 LTS**.

---

## 1. O que é este projeto?

Uma **API RESTful** de um domínio de publicações/blog social composta por **Usuários (`User`)**, **Postagens (`Post`)** e **Comentários (`Comment`)**, persistida em um banco de dados NoSQL orientado a documentos (**MongoDB**).

Mais do que um simples CRUD, o objetivo do projeto é ensinar **como pensar e modelar dados no paradigma orientado a documentos** em contraste com bancos relacionais (SQL), aplicando:

- Operações completas de **CRUD** (Create, Read, Update, Delete) com padrão **DTO** e tratamento global de exceções HTTP.
- Decisões arquiteturais entre **objetos aninhados (embedded documents)** e **referências (`@DBRef`)**.
- Carga inicial automatizada da base de dados com `CommandLineRunner`.
- Consultas personalizadas no MongoDB usando **Spring Data Query Methods**, anotações **`@Query` com `$regex`** e **consultas multicritério** combinando texto em campos aninhados e intervalos de datas (`$and`, `$or`, `$gte`, `$lte`).

---

## 2. Base Teórica: Por que NoSQL e MongoDB?

O material de nivelamento fundamenta a escolha do MongoDB em **dois grandes problemas** dos bancos relacionais tradicionais:

1. **Incompatibilidade de impedância:** aplicações orientadas a objetos lidam com grafos de objetos em memória, enquanto bancos relacionais armazenam dados fragmentados em tabelas normalizadas. Frameworks ORM (como JPA/Hibernate) aliviam o trabalho do desenvolvedor, mas geram consultas pesadas com dezenas de `LEFT OUTER JOIN` e transações custosas que degradam performance.
2. **Grande volume de dados e acessos (Escalabilidade):** escalar **verticalmente** (máquina única cada vez mais potente) tem limite físico e alto custo; escalar **horizontalmente** (cluster de máquinas menores) oferece menor custo, resiliência, virtualização e crescimento flexível — cenário no qual bancos relacionais tradicionais enfrentam forte dificuldade para manter `JOIN`s e transações distribuídas.

### O conceito de Agregado

No universo NoSQL, existem duas grandes famílias:
- **Bancos orientados a agregados:** Chave-Valor (*Redis, Riak*), Documentos (*MongoDB, CouchDB*) e Família de Colunas (*Cassandra, HBase*).
- **Bancos de grafos:** (*Neo4j*), voltados a relacionamentos altamente interconectados.

> **Agregado** é um conjunto de objetos relacionados que desejamos tratar como uma única unidade.

No MongoDB (modelo de documentos JSON/BSON), prioriza-se:

```text
Dados frequentemente acessados juntos  >  Normalização
```

Benefícios diretos:
- Elimina boa parte da incompatibilidade de impedância (o documento já espelha a estrutura de objetos).
- Funciona como unidade natural de **replicação e fragmentação (sharding)** — todos os dados do agregado ficam juntos no mesmo nó do cluster.
- Garante **atomicidade no nível do agregado** (documento).

---

## 3. Decisão de Modelagem do Domínio

O domínio conceitual possui três entidades:
- Um `User` (`id`, `name`, `email`) pode criar vários `Post` (`0..*`).
- Um `Post` (`id`, `date`, `title`, `body`) pertence a um `User` autor (`1`) e possui vários `Comment` (`0..*`).
- Um `Comment` (`text`, `date`) pertence a um `Post` (`1`) e possui um `User` autor (`1`).

### Comparação das 3 abordagens analisadas no material

| Abordagem | Estrutura | Prós | Contras |
| :--- | :--- | :--- | :--- |
| **1. Relacional (SQL)** | 3 tabelas (`user`, `post`, `comment`) com chaves estrangeiras (`author_id`, `post_id`) | Sem redundância; integridade referencial rígida | Muitos `JOIN`s para montar um post com autor e comentários |
| **2. Tudo Aninhado em `User`** | Coleção única `user` contendo `posts[]` e, dentro deles, `comments[]` | Uma única consulta carrega tudo do usuário | Documento cresce sem limite (risco ao teto de 16 MB do BSON); difícil consultar/buscar posts de forma independente |
| **3. Modelo Híbrido (Adotado)** | **2 coleções (`user` e `post`)**: `Post` aninha `AuthorDTO` e `CommentDTO[]`; `User` referencia `Post` via `@DBRef(lazy = true)` | Posts independentes e pesquisáveis; leitura de um post já traz autor e comentários em 1 consulta; usuário carrega posts sob demanda | Pequena redundância controlada do nome do autor em `AuthorDTO` |

### Representação JSON dos documentos no MongoDB (Modelo Adotado)

**Coleção `user`:**
```json
{
  "_id": "1001",
  "name": "Maria Brown",
  "email": "maria@gmail.com",
  "posts": [
    { "$ref": "post", "$id": "5001" },
    { "$ref": "post", "$id": "5010" }
  ]
}
```

**Coleção `post`:**
```json
{
  "_id": "5001",
  "date": "2018-03-21T00:00:00Z",
  "title": "Partiu viagem",
  "body": "Vou viajar para São Paulo. Abraços!",
  "author": {
    "id": "1001",
    "name": "Maria Brown"
  },
  "comments": [
    {
      "text": "Boa viagem mano!",
      "date": "2018-03-21T00:00:00Z",
      "author": { "id": "1013", "name": "Alex Green" }
    },
    {
      "text": "Aproveite!",
      "date": "2018-03-22T00:00:00Z",
      "author": { "id": "1027", "name": "Bob Grey" }
    }
  ]
}
```

---

## 4. Arquitetura em Camadas e Estrutura de Pastas

```mermaid
flowchart LR
    Client["Aplicação Cliente\n(Postman / REST Client / Browser)"]
    Rest["Controladores REST\n(resources)"]
    Service["Camada de Serviço\n(services)"]
    Repo["Acesso a Dados\n(repository)"]
    DB[("MongoDB\nworkshop_mongo")]
    Domain["Camada de Domínio & DTOs\n(domain / dto)"]

    Client <--> Rest
    Rest <--> Service
    Service <--> Repo
    Repo <--> DB
    Rest -. usa .-> Domain
    Service -. usa .-> Domain
    Repo -. persiste .-> Domain
```

### Mapa de pacotes preparados

```text
src/main/java/com/nelioalves/workshopmongo/
├── WorkshopmongoApplication.java   # Classe principal (@SpringBootApplication)
├── config/                         # Instantiation (CommandLineRunner — carga inicial)
├── domain/                         # User (@Document, @DBRef) e Post (@Document)
├── dto/                            # UserDTO, AuthorDTO, CommentDTO
├── repository/                     # UserRepository e PostRepository (MongoRepository)
├── services/                       # UserService e PostService
│   └── exception/                  # ObjectNotFoundException
└── resources/                      # UserResource e PostResource (@RestController)
    ├── exception/                  # StandardError e ResourceExceptionHandler (@ControllerAdvice)
    └── util/                       # URL (decodeParam e convertDate)
```

---

## 5. Stack Tecnológica e Pontos de Atenção (Spring Boot 4 + Java 25)

| Componente | Versão / Configuração | Observações |
| :--- | :--- | :--- |
| **Java** | OpenJDK 25 LTS | Já instalado no ambiente (`Zulu 25.0.2`) |
| **Spring Boot** | `4.0.10` | Linha 4.0 alinhada ao repositório atualizado `acenelio/workshop-springboot4-mongodb` |
| **Build Tool** | Maven Wrapper (`mvnw.cmd`) | Dispensa instalação global do Maven |
| **Web Starter** | `spring-boot-starter-webmvc` | Nome modularizado do starter MVC no Spring Boot 4 |
| **Data Starter** | `spring-boot-starter-data-mongodb` | Integração Spring Data + Driver MongoDB |
| **Banco de Dados** | MongoDB Community + Compass | Banco local `workshop_mongo` na porta `27017` |

### Diferenças importantes em relação ao PDF original (Spring Boot 1.x/2.x → 4.x)

1. **Propriedade de conexão MongoDB:** no Spring Boot 4, o prefixo mudou de `spring.data.mongodb.uri` para **`spring.mongodb.uri`** (já configurado em `src/main/resources/application.properties`).
2. **Pacote Servlet:** use `jakarta.servlet.http.HttpServletRequest` (não `javax.servlet...`) em `ResourceExceptionHandler`.
3. **Métodos do `MongoRepository`:**
   - `repo.findOne(id)` → **`repo.findById(id)`** (retorna `Optional<T>`, usar `.orElseThrow(...)`).
   - `repo.save(Arrays.asList(...))` → **`repo.saveAll(Arrays.asList(...))`**.
   - `repo.delete(id)` → **`repo.deleteById(id)`**.
4. **Atualização (`update`):** reutilizar `findById(obj.getId())` internamente para já lançar `ObjectNotFoundException` se o ID não existir.

---

## 6. Catálogo Completo de Endpoints REST

### Usuários (`/users`)

| Método | Rota | Descrição | Retorno esperado |
| :--- | :--- | :--- | :--- |
| `GET` | `/users` | Lista todos os usuários | `200 OK` — `List<UserDTO>` |
| `GET` | `/users/{id}` | Busca usuário por ID | `200 OK` — `UserDTO` (ou `404 Not Found`) |
| `POST` | `/users` | Insere novo usuário | `201 Created` + header `Location` |
| `DELETE` | `/users/{id}` | Remove usuário por ID | `204 No Content` (ou `404 Not Found`) |
| `PUT` | `/users/{id}` | Atualiza `name` e `email` do usuário | `204 No Content` (ou `404 Not Found`) |
| `GET` | `/users/{id}/posts` | Lista os posts de um usuário (carregamento lazy via `@DBRef`) | `200 OK` — `List<Post>` |

### Posts (`/posts`)

| Método | Rota | Descrição | Retorno esperado |
| :--- | :--- | :--- | :--- |
| `GET` | `/posts/{id}` | Busca post completo por ID (com autor e comentários) | `200 OK` — `Post` (ou `404 Not Found`) |
| `GET` | `/posts/titlesearch?text=...` | Busca posts cujo título contém o texto (case-insensitive) | `200 OK` — `List<Post>` |
| `GET` | `/posts/fullsearch?text=...&minDate=...&maxDate=...` | Busca posts por texto (em `title`, `body` ou `comments.text`) e intervalo de datas (`yyyy-MM-dd`) | `200 OK` — `List<Post>` |

---

## 7. Como Preparar o Ambiente e Executar

### Passo 1 — Instalar MongoDB Community Server e MongoDB Compass

> No seu Windows, o **Java 25 LTS** e o **Git** já estão instalados, e o projeto usa o **Maven Wrapper** (`.\mvnw.cmd`). Falta apenas instalar o MongoDB!

**Opção A — Via `winget` (PowerShell):**
```powershell
winget install MongoDB.Server
winget install MongoDB.Compass.Full
```

**Opção B — Instaladores oficiais:**
- MongoDB Community Server: https://www.mongodb.com/try/download/community
- MongoDB Compass (GUI): https://www.mongodb.com/products/compass

*(Alternativa em nuvem sem instalar nada localmente: criar um cluster gratuito no **MongoDB Atlas** e trocar `spring.mongodb.uri` em `src/main/resources/application.properties`.)*

### Passo 2 — Compilar e executar a aplicação

Na raiz do projeto:

```powershell
# Compilar o projeto
.\mvnw.cmd test-compile

# Subir a aplicação Spring Boot (porta padrão 8080)
.\mvnw.cmd spring-boot:run
```

---

## 8. Próximos Passos

Siga o guia detalhado etapa por etapa em **[docs/ROTEIRO.md](docs/ROTEIRO.md)** e valide cada endpoint usando **[docs/requests.http](docs/requests.http)**.
