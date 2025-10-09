
---

# Projet TP2 : JaxRS & OpenAPI & Swagger

## 1. Introduction

Ce projet constitue les TP2 du cours. Il implémente un système de gestion de quiz avec :

* Une **base de données relationnelle** (HSQLDB par défaut)
* La **couche JPA** pour la persistance des données via le pattern DAO
* **JAX-RS** pour l’implémentation des API RESTful
* **Swagger/OpenAPI** pour la documentation interactive des routes
* Une architecture modulaire séparant les responsabilités **DAO, Service, DTO, et MVC**


---

## 2. Structure du projet

```
src/
└─ main/
   ├─ java/
   │  └─ fr/
   │     └─ istic/
   │        └─ taa/
   │           └─ jaxrs/
   │              ├─ RestServer.java                # Point d'entrée du serveur JAX-RS
   │              ├─ TestApplication.java           # Configuration de l'application JAX-RS
   │              ├─ dao/                           # DAO JPA pour chaque entité
   │              │    ├─ ParticipationDao.java
   │              │    ├─ PlayerDao.java
   │              │    ├─ QuestionDao.java
   │              │    ├─ QuizDao.java
   │              │    ├─ ResponseDao.java
   │              │    └─ generic/
   │              │         ├─ AbstractJpaDao.java  # DAO générique abstrait
   │              │         ├─ EntityManagerHelper.java # Gestion EntityManager
   │              │         └─ IGenericDao.java     # Interface DAO générique
   │              ├─ facade/                        # Interfaces DAO (abstractions)
   │              │    ├─ ParticipationDao.java
   │              │    ├─ PlayerDao.java
   │              │    ├─ QuestionDao.java
   │              │    ├─ QuizDao.java
   │              │    └─ ResponseDao.java
   │              ├─ model/                         # Entités JPA
   │              │    ├─ Participation.java
   │              │    ├─ Player.java
   │              │    ├─ Question.java
   │              │    ├─ Quiz.java
   │              │    └─ Response.java
   │              ├─ routes/                        # Endpoints REST JAX-RS
   │              │    ├─ ParticipationRoute.java
   │              │    ├─ PlayerRoute.java
   │              │    ├─ QuestionRoute.java
   │              │    ├─ QuizRoute.java
   │              │    ├─ ResponseRoute.java
   │              │    └─ documentation/
   │              │         └─ SwaggerResource.java # Route pour la doc Swagger/OpenAPI
   │              ├─ services/                      # Logique métier
   │              │    ├─ ParticipationService.java
   │              │    ├─ PlayersService.java
   │              │    ├─ QuestionsService.java
   │              │    ├─ QuizService.java
   │              │    └─ ResponseService.java
   │              └─ utils/
   │                   └─ Queries.java              # Requêtes utilitaires JPA
   ├─ resources/
   │    ├─ log4j.properties                         # Configuration logging
   │    └─ META-INF/
   │         └─ persistence.xml                     # Configuration JPA (datasource, mapping)
   └─ webapp/
        └─ swagger/                                # Interface Swagger UI statique
             ├─ favicon-16x16.png
             ├─ favicon-32x32.png
             ├─ index.css
             ├─ index.html
             ├─ oauth2-redirect.html
             ├─ oauth2-redirect.js
             ├─ swagger-initializer.js
             ├─ swagger-ui-bundle.js
             ├─ swagger-ui-es-bundle-core.js
             ├─ swagger-ui-es-bundle.js
             ├─ swagger-ui-standalone-preset.js
             ├─ swagger-ui.css
             └─ swagger-ui.js
```

---

## 3. Entités et relations (modèle)

### 3.1. Diagramme Mermaid : relations principales

```mermaid
classDiagram
    Player "1" --> "0..*" Quiz : authors
    Quiz "1" --> "0..*" Question : contains
    Question "1" --> "0..*" Response : possible answers
    Player "0..*" --> "0..*" Participation : participates
    Quiz "0..*" --> "0..*" Participation : has participants

    class Player {
        +Long id
        +String name
        +String email
        +Role role
    }
    class Quiz {
        +Long id
        +String title
        +String description
        +Player author
    }
    class Question {
        +Long id
        +String body
        +int timeLimit
        +Quiz quiz
    }
    class Response {
        +Long id
        +String text
        +boolean isCorrect
        +Question question
    }
    class Participation {
        +Long id
        +Player player
        +Quiz quiz
        +int score
    }
```

---

### 3.3 Diagramme des services pour chaque entité

```mermaid
classDiagram
    class PlayersService {
        +save()
        +update()
        +delete()
        +deleteById()
        +findOne()
        +findAll()
        +findByEmail()
        +findParticipationsByPlayer()
        +findQuizByPlayer()
        +authenticate()
        +listTeachers()
        +listStudents()
    }
    class QuizService {
        +save()
        +update()
        +delete()
        +deleteById()
        +findOne()
        +findAll()
        +findByAuthor()
        +findQuestionsByQuiz()
        +findParticipationsByQuiz()
        +addQuestionToQuiz()
        +removeQuestionFromQuiz()
    }
    class QuestionsService {
        +save()
        +update()
        +delete()
        +deleteById()
        +findOne()
        +findAll()
        +findByQuiz()
        +findResponsesByQuestion()
        +addResponseToQuestion()
        +removeResponseFromQuestion()
        +checkAnswer()
    }
    class ResponseService {
        +save()
        +update()
        +delete()
        +deleteById()
        +findOne()
        +findAll()
        +findByQuestion()
        +findCorrectResponsesByQuestion()
    }
    class ParticipationService {
        +findOne()
        +findAll()
        +save()
        +update()
        +delete()
        +deleteById()
        +findByPlayer()
        +findByQuiz()
        +calculateScore()
    }

    PlayersService --> QuizService : canAuthorQuiz()
    QuizService --> QuestionsService : manages questions
    QuestionsService --> ResponseService : manages responses
    ParticipationService --> QuizService : score/quiz info
    ParticipationService --> PlayersService : player info

```
---

### 3.2. Description des entités

| Entité        | Description                         | Relations                                                            | Règles Métier                     |
| ------------- | ----------------------------------- | -------------------------------------------------------------------- | --------------------------------- |
| Player        | Utilisateur (STUDENT ou TEACHER)    | Peut créer des quizzes (TEACHER), participer à des quizzes (STUDENT) | Email unique, rôle obligatoire    |
| Quiz          | Quiz créé par un Player             | Contient Questions, lié aux Participations                           | Seul un TEACHER peut être auteur  |
| Question      | Question appartenant à un Quiz      | Contient Responses                                                   | Temps limite pour répondre        |
| Response      | Réponse possible pour une Question  | Liée à Question                                                      | Indique si correcte               |
| Participation | Participation d’un Player à un Quiz | Relie Player et Quiz                                                 | Score calculé après participation |

---

## 4. Couche DAO et Facade

### 4.1. Interfaces DAO (`facade/`)

| Interface        | Description                                                                     |
| ---------------- | ------------------------------------------------------------------------------- |
| IGenericDao      | CRUD générique (`findOne`, `findAll`, `save`, `update`, `delete`, `deleteById`) |
| PlayerDao        | CRUD spécifique Player                                                          |
| QuizDao          | CRUD spécifique Quiz                                                            |
| QuestionDao      | CRUD spécifique Question                                                        |
| ResponseDao      | CRUD spécifique Response                                                        |
| ParticipationDao | CRUD spécifique Participation                                                   |

### 4.2. Implémentations DAO (`dao/`)

* `AbstractJpaDao` : base générique pour toutes les entités
* `PlayerDao`, `QuizDao`, `QuestionDao`, `ResponseDao`, `ParticipationDao` : implémentent leurs interfaces via `AbstractJpaDao`

---

## 5. Services (logique métier)

### 5.1. PlayersService

* CRUD complet sur Player
* Logique métier pour rôles :

    * TEACHER : peut créer des quizzes
    * STUDENT : peut participer à des quizzes
* Méthodes principales :  `save`, `update`,`delete`,`deleteById`,`findOne`,`findAll`,
  `findByEmail`,`findParticipationsByPlayer`,`findQuizByPlayer`,`authenticate`,
  `listTeachers`,`listStudents`

### 5.2. QuizService

* CRUD complet sur Quiz
* Filtrage par auteur (Player)
* Méthodes principales :  `save`, `update`,`delete`,`deleteById`,`findOne`,`findAll`,
  `findByAuthor`,`findQuestionsByQuiz`,`findParticipationsByQuiz`,
  `addQuestionToQuiz`,`removeQuestionFromQuiz`

### 5.3. QuestionsService / ResponseService / ParticipationService

* CRUD et logique métier similaire pour chaque entité

---

## 6. Routes REST (JAX-RS & Swagger)

### 6.1. PlayerRoute
#### Description :
Expose les endpoints REST pour la gestion des joueurs (Player).
Toutes les routes sont documentées avec Swagger/OpenAPI.

#### Endpoints principaux :

* `GET /players`
Récupère la liste de tous les joueurs.

* `GET /players/{id}`
Récupère un joueur par son identifiant.

* `POST /players`
Crée un nouveau joueur.

* `PUT /players/{id}`
Met à jour un joueur existant.

* `DELETE /players/{id}`
Supprime un joueur par son identifiant.

* `GET /players/email/{email}`
Recherche un joueur par email.

* `GET /players/{id}/participations`
Liste les participations d’un joueur.

* `GET /players/{id}/quizzes`
Liste les quizzes créés ou auxquels le joueur a participé.


#### Exemple d’annotations JAX-RS et Swagger :

```java
@Path("/players")
@Tag(name = "Player", description = "Opérations sur les joueurs")
public class PlayerRoute {

    @GET
    @Operation(summary = "Liste tous les joueurs", description = "Retourne la liste de tous les joueurs")
    @APIResponse(responseCode = "200", description = "Liste des joueurs")
    public List<Player> getAllPlayers() { ... }

    @GET
    @Path("/{id}")
    @Operation(summary = "Trouve un joueur par ID", description = "Retourne un joueur selon son identifiant")
    @APIResponse(responseCode = "200", description = "Joueur trouvé")
    @APIResponse(responseCode = "404", description = "Joueur non trouvé")
    public Player getPlayerById(@PathParam("id") Long id) { ... }

    @POST
    @Operation(summary = "Crée un joueur", description = "Ajoute un nouveau joueur")
    @APIResponse(responseCode = "201", description = "Joueur créé")
    public Response createPlayer(Player player) { ... }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Met à jour un joueur", description = "Met à jour les informations d’un joueur")
    @APIResponse(responseCode = "200", description = "Joueur mis à jour")
    public Player updatePlayer(@PathParam("id") Long id, Player player) { ... }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Supprime un joueur", description = "Supprime un joueur par ID")
    @APIResponse(responseCode = "204", description = "Joueur supprimé")
    public Response deletePlayer(@PathParam("id") Long id) { ... }

    @GET
    @Path("/email/{email}")
    @Operation(summary = "Trouve un joueur par email", description = "Recherche un joueur par son email")
    @APIResponse(responseCode = "200", description = "Joueur trouvé")
    public Player getPlayerByEmail(@PathParam("email") String email) { ... }

    @GET
    @Path("/{id}/participations")
    @Operation(summary = "Liste les participations d’un joueur", description = "Retourne toutes les participations d’un joueur")
    public List<Participation> getParticipations(@PathParam("id") Long id) { ... }

    @GET
    @Path("/{id}/quizzes")
    @Operation(summary = "Liste les quizzes d’un joueur", description = "Retourne tous les quizzes associés à un joueur")
    public List<Quiz> getQuizzes(@PathParam("id") Long id) { ... }
}
```


### 6.2. QuizRoute
#### Description :
Expose les endpoints REST pour la gestion des quizzes (Quiz).
Toutes les routes sont documentées avec Swagger/OpenAPI.

#### Endpoints principaux :

*`GET /quizzes`
Récupère la liste de tous les quizzes.

*`GET /quizzes/{id}`
Récupère un quiz par son identifiant.

*`POST /quizzes`
Crée un nouveau quiz.

*`PUT /quizzes/{id}`
Met à jour un quiz existant.

*`DELETE /quizzes/{id}`
Supprime un quiz par son identifiant.

*`GET /quizzes/author/{playerId}`
Liste les quizzes créés par un auteur (Player).

*`GET /quizzes/{id}/questions`
Liste les questions d’un quiz.

*`POST /quizzes/{id}/questions`
Ajoute une question à un quiz.

*`DELETE /quizzes/{id}/questions/{questionId}`
Supprime une question d’un quiz.

#### Exemple d’annotations JAX-RS et Swagger :

```java
@Path("/quizzes")
@Tag(name = "Quiz", description = "Opérations sur les quizzes")
public class QuizRoute {

    @GET
    @Operation(summary = "Liste tous les quizzes", description = "Retourne la liste de tous les quizzes")
    @APIResponse(responseCode = "200", description = "Liste des quizzes")
    public List<Quiz> getAllQuizzes() { ... }

    @GET
    @Path("/{id}")
    @Operation(summary = "Trouve un quiz par ID", description = "Retourne un quiz selon son identifiant")
    @APIResponse(responseCode = "200", description = "Quiz trouvé")
    @APIResponse(responseCode = "404", description = "Quiz non trouvé")
    public Quiz getQuizById(@PathParam("id") Long id) { ... }

    @POST
    @Operation(summary = "Crée un quiz", description = "Ajoute un nouveau quiz")
    @APIResponse(responseCode = "201", description = "Quiz créé")
    public Response createQuiz(Quiz quiz) { ... }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Met à jour un quiz", description = "Met à jour les informations d’un quiz")
    @APIResponse(responseCode = "200", description = "Quiz mis à jour")
    public Quiz updateQuiz(@PathParam("id") Long id, Quiz quiz) { ... }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Supprime un quiz", description = "Supprime un quiz par ID")
    @APIResponse(responseCode = "204", description = "Quiz supprimé")
    public Response deleteQuiz(@PathParam("id") Long id) { ... }

    @GET
    @Path("/author/{playerId}")
    @Operation(summary = "Liste les quizzes par auteur", description = "Retourne tous les quizzes créés par un joueur")
    public List<Quiz> getQuizzesByAuthor(@PathParam("playerId") Long playerId) { ... }

    @GET
    @Path("/{id}/questions")
    @Operation(summary = "Liste les questions d’un quiz", description = "Retourne toutes les questions d’un quiz")
    public List<Question> getQuestions(@PathParam("id") Long id) { ... }

    @POST
    @Path("/{id}/questions")
    @Operation(summary = "Ajoute une question à un quiz", description = "Ajoute une nouvelle question à un quiz")
    public Response addQuestionToQuiz(@PathParam("id") Long id, Question question) { ... }

    @DELETE
    @Path("/{id}/questions/{questionId}")
    @Operation(summary = "Supprime une question d’un quiz", description = "Supprime une question d’un quiz")
    public Response removeQuestionFromQuiz(@PathParam("id") Long id, @PathParam("questionId") Long questionId) { ... }
}
```

---

### 6.3. SwaggerRoute
#### Description :
Expose les endpoints REST pour la gestion Swagger/OpenAPI.

#### Endpoints principaux :

*`GET /api/"`
Récupère toute la documentation de toutes les routes.

*`GET /api/{path:.*}`
Récupère la documentation d'une route spécifique.


#### Exemple d’annotations JAX-RS et Swagger :

```java
@Path("/api")
public class SwaggerResource {

    @GET
    public byte[] Get1() { ... }

    @GET
    @Path("{path:.*}")
    public byte[] Get(@PathParam("path") String path) { ... }
    
}
```

---

## 6. Client Rest → JaxRS → Service → DAO → Modèle → BDD ...

```mermaid
sequenceDiagram

    participant User
    participant SwaggerUI as "Swagger UI / Client REST"
    participant JAXRS as "JAX-RS Route"
    participant Service
    participant DAO
    participant DB

    User->>SwaggerUI: Utilise l'interface Swagger ou un client REST
    SwaggerUI->>JAXRS: Envoie requête HTTP (GET/POST/PUT/DELETE)
    JAXRS->>Service: Appelle méthode métier (QuizService, PlayerService, etc.)
    Service->>DAO: Persistance via JPA / requêtes DAO
    DAO->>DB: SQL / JPA / Hibernate
    DB-->>DAO: Résultat
    DAO-->>Service: Retour entité ou liste
    Service-->>JAXRS: Retour DTO ou entité
    JAXRS-->>SwaggerUI: Réponse HTTP (JSON)
    SwaggerUI-->>User: Affichage du résultat ou de la documentation
```

>>Swagger UI ou tout client REST (Postman, curl, etc.) remplace la couche JSP/Servlet.
Les routes JAX-RS (dans routes/) reçoivent les requêtes HTTP.
La logique métier est dans la couche services/.
La persistance est gérée par les DAO JPA (dao/).
La base de données est accédée via JPA/Hibernate.
Les réponses sont renvoyées en JSON via JAX-RS, et documentées/interactives grâce à Swagger/OpenAPI.

---

## 7. Couche Web (Swagger)

#### Exemple : Screenshots de la documentation Swagger :

![Logo ISTIC](src/main/webapp/swagger/screen1.png)
![Logo ISTIC](src/main/webapp/swagger/screen2.png)
![Logo ISTIC](src/main/webapp/swagger/screen3.png)

-----

## 8. Lombok pour la Rédondance de Code

**Exemple pour l'Entité `Player` :**

```java
package com.example.springtp.domain;

import jakarta.persistence.*;
import lombok.*;

// ... autres imports ...

@Entity
@Getter // Génère tous les getters
@Setter // Génère tous les setters
@NoArgsConstructor // Requis par JPA pour la création de proxy
@ToString(exclude = {"quizzes", "participations"}) // Exclut les collections de la méthode toString()
@EqualsAndHashCode(exclude = {"quizzes", "participations"}) // Exclut les collections de equals/hashCode
@AllArgsConstructor // Constructeur avec tous les arguments
public class Player implements Serializable {

    @Id
    @GeneratedValue
    private Long id;

    @Column(length = 100)
    private String name;
    private String role;
    private String email;

    // Relations exclues de ToString et EqualsAndHashCode :
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL)
    private List<Quiz> quizzes = new ArrayList<>();

    @OneToMany(mappedBy = "player", cascade = CascadeType.ALL)
    private List<Participation> participations = new ArrayList<>();

    // Constructeur personnalisé conservé
    public Player(String name, String role, String email) { /* ... */ }
}
```

* **`@Getter`, `@Setter`**: Remplacent toutes les méthodes d'accès manuelles.
* **`@NoArgsConstructor`**: Indispensable pour la création d'instances par JPA.
* **`@ToString(exclude = {..})`** et **`@EqualsAndHashCode(exclude = {..})`**: Ces exclusions sont **obligatoires** sur les relations bidirectionnelles pour garantir la stabilité de l'application (prévention de l'exception `StackOverflowError` et des problèmes de *Lazy Loading*).

---

## 9. Logique métier détaillée

>> **Note importante :**  
> Les vrais services métier + MapStruct avec la bonne logique seront introduites dans le TP3 Spring.  


### 9.1. Players

* TEACHER :

    * Peut créer des quizzes
    * Peut être sélectionné comme auteur
* STUDENT :

    * Peut participer aux quizzes
    * Ne peut pas être auteur

### 9.2. Quizzes

* Contient Questions et réponses possibles
* Lié à un Player (auteur)
* Participation et score calculé côté ParticipationService

### 9.3. Participation

* Liée à Player et Quiz
* Contient le score final
* Permet le suivi des performances des étudiants

---

## 10. Persistence et Configuration

* **HSQLDB** par défaut, scripts pour démarrage et consultation inclus
* **persistence.xml** : configuration JPA & Swagger
* **log4j.properties** : configuration logging
* **swagger-initializer** : configuration Swagger interface

---

## 11. Exemple d’utilisation

```
./run-hsqldb-server.sh      # ou run-hsqldb-server.bat sous Windows
./show-hsqldb.sh            # pour ouvrir le manager HSQLDB
run restServer main class   # Lancer l’application
```

1. Accéder à `/api/` pour voire tout la documenation swagger
2. Accéder à `/quizzes` `/players` `questions` ..... pour gérer les Kahoots

---