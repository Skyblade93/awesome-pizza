# Awesome Pizzeria 🍕

Backend REST API sviluppata con **Java e Spring Boot** per la gestione del ciclo di vita degli ordini di una pizzeria.

Il progetto implementa una classica architettura a livelli, con separazione delle responsabilità tra **Controller, Service, Repository, Entity, DTO e Mapper**, e include validazione degli input, gestione delle transizioni di stato, persistenza PostgreSQL e testing automatizzato.

---

## 📋 Indice

- [Descrizione](#-descrizione)
- [Funzionalità](#-funzionalità)
- [Architettura](#-architettura)
- [Tecnologie](#-tecnologie)
- [Struttura del progetto](#-struttura-del-progetto)
- [Modello dati](#-modello-dati)
- [Ciclo di vita dell'ordine](#-ciclo-di-vita-dellordine)
- [API](#-api)
- [Validazione](#-validazione)
- [Gestione degli errori](#-gestione-degli-errori)
- [Database](#-database)
- [Swagger / OpenAPI](#-swagger--openapi)
- [Testing](#-testing)
- [Configurazione](#-configurazione)
- [Avvio del progetto](#-avvio-del-progetto)
- [Docker](#-docker)
- [Workflow completo](#-workflow-completo)
- [Possibili evoluzioni](#-possibili-evoluzioni)
- [Obiettivo del progetto](#-obiettivo-del-progetto)
- [Author](#-author)

---

# 📖 Descrizione

**Awesome Pizzeria** è un'applicazione backend REST che simula la gestione degli ordini di una pizzeria.

L'applicazione permette di gestire l'intero ciclo di vita di un ordine, dalla sua creazione fino al completamento.

Il progetto è stato sviluppato con particolare attenzione a:

- separazione delle responsabilità;
- progettazione REST;
- gestione del dominio tramite Entity e DTO;
- validazione degli input;
- persistenza relazionale;
- gestione delle transizioni di stato;
- testing unitario;
- testing dei controller;
- documentazione delle API tramite Swagger/OpenAPI.

---

# ⚙️ Funzionalità

L'applicazione permette di:

- creare un nuovo ordine;
- associare una o più pizze all'ordine;
- visualizzare un ordine tramite `orderCode`;
- visualizzare la coda degli ordini ricevuti;
- selezionare il prossimo ordine da preparare;
- portare un ordine in preparazione;
- segnare un ordine come pronto;
- completare un ordine;
- impedire transizioni di stato non valide;
- validare i dati ricevuti tramite Bean Validation.

---

# 🏗 Architettura

Il progetto utilizza una **layered architecture**.

```text
                    Client
                      |
                      v
                +-------------+
                | Controller  |
                +-------------+
                      |
                      v
                +-------------+
                |   Service   |
                +-------------+
                      |
                      v
                +-------------+
                | Repository  |
                +-------------+
                      |
                      v
                +-------------+
                | PostgreSQL  |
                +-------------+
```

### Controller

Gestisce le richieste HTTP e definisce gli endpoint REST.

### Service

Contiene la logica applicativa e le regole relative al ciclo di vita dell'ordine.

### Repository

Gestisce la persistenza tramite **Spring Data JPA**.

### Entity

Rappresenta il modello persistente utilizzato da JPA/Hibernate.

### DTO

I DTO vengono utilizzati per separare il modello esposto dalle API dal modello persistente.

### Mapper

**MapStruct** viene utilizzato per effettuare il mapping tra DTO ed Entity.

```text
Request DTO
     |
     v
  Mapper
     |
     v
  Entity
     |
     v
Repository
```

e viceversa:

```text
Entity
   |
   v
 Mapper
   |
   v
Response DTO
```

---

# 🛠 Tecnologie

| Tecnologia | Utilizzo |
|---|---|
| Java | Linguaggio principale |
| Spring Boot | Framework applicativo |
| Spring Web | REST API |
| Spring Data JPA | Persistenza |
| Hibernate | ORM |
| PostgreSQL | Database relazionale |
| MapStruct | Mapping Entity / DTO |
| Lombok | Riduzione del boilerplate |
| Jakarta Bean Validation | Validazione input |
| JUnit 5 | Unit testing |
| Mockito | Mocking |
| MockMvc | Controller testing |
| Swagger / OpenAPI | Documentazione API |
| Maven | Build e dependency management |
| Docker | Containerizzazione |

---

# 📂 Struttura del progetto

```text
src
├── main
│   └── java
│       └── it.test.awesome_pizzeria
│           │
│           ├── controller
│           │   └── OrderController.java
│           │
│           ├── dto
│           │   ├── request
│           │   │   ├── CreateOrderRequest.java
│           │   │   └── PizzaRequest.java
│           │   │
│           │   └── response
│           │       └── OrderResponse.java
│           │
│           ├── entity
│           │   ├── BaseEntity.java
│           │   ├── Order.java
│           │   ├── OrderStatus.java
│           │   └── Pizza.java
│           │
│           ├── exception
│           │   ├── InvalidOrderStatusException.java
│           │   └── OrderNotFoundException.java
│           │
│           ├── mapper
│           │   ├── OrderMapper.java
│           │   └── PizzaMapper.java
│           │
│           ├── repository
│           │   └── OrderRepository.java
│           │
│           ├── service
│           │   ├── OrderService.java
│           │   └── impl
│           │       └── OrderServiceImpl.java
│           │
│           └── util
│               └── GenerateCode.java
│
└── test
    └── java
        └── it.test.awesome_pizzeria
            │
            ├── controllerTest
            │   └── OrderControllerTest.java
            │
            └── serviceTest
                └── OrderServiceImplTest.java
```

---

# 🗄 Modello dati

L'entità principale dell'applicazione è `Order`.

Un ordine contiene:

```text
Order
 |
 ├── orderCode
 ├── customerName
 ├── orderStatus
 ├── createdAt
 └── pizzas
```

La relazione tra `Order` e `Pizza` è:

```text
Order 1 -------- N Pizza
```

Ogni pizza appartiene quindi a uno specifico ordine.

La relazione è gestita tramite JPA con:

```java
@OneToMany(
    mappedBy = "order",
    cascade = CascadeType.ALL,
    orphanRemoval = true
)
private List<Pizza> pizzas;
```

L'identificativo applicativo dell'ordine è rappresentato da `orderCode`.

```java
@Column(
    nullable = false,
    unique = true,
    updatable = false
)
private String orderCode;
```

---

# 🔄 Ciclo di vita dell'ordine

Ogni ordine segue un workflow definito:

```text
RECEIVED
    |
    v
IN_PREPARATION
    |
    v
READY
    |
    v
COMPLETED
```

## Stati disponibili

### `RECEIVED`

L'ordine è stato creato ed è presente nella coda.

### `IN_PREPARATION`

L'ordine è stato preso in carico e si trova in preparazione.

### `READY`

La preparazione è terminata e l'ordine è pronto.

### `COMPLETED`

L'ordine è stato completato.

---

# 🔐 Transizioni di stato

Le transizioni vengono controllate dall'applicazione.

| Operazione | Transizione |
|---|---|
| Creazione ordine | → `RECEIVED` |
| `takeNextOrder` | `RECEIVED` → `IN_PREPARATION` |
| `markOrderReady` | `IN_PREPARATION` → `READY` |
| `completeOrder` | `READY` → `COMPLETED` |

Non sono consentite transizioni arbitrarie.

Ad esempio:

```text
RECEIVED → READY
```

non è valida.

Analogamente:

```text
IN_PREPARATION → COMPLETED
```

non è consentita.

La logica di avanzamento è incapsulata nell'enum `OrderStatus`.

L'entità `Order` espone inoltre:

```java
public void advanceStatus() {
    this.orderStatus = this.orderStatus.next();
}
```

Questo permette di centralizzare la logica relativa all'avanzamento dello stato.

---

# 🌐 API

Base URL:

```text
/api/v1/orders
```

---

## 1. Creazione ordine

### `POST /api/v1/orders`

Crea un nuovo ordine.

Il nuovo ordine viene automaticamente impostato nello stato:

```text
RECEIVED
```

### Request

```json
{
  "customerName": "Mario Rossi",
  "pizzas": [
    {
      "type": "Margherita",
      "quantity": 2
    }
  ]
}
```

### Response

```text
201 Created
```

```json
{
  "orderCode": "ORD-12345678",
  "customerName": "Mario Rossi",
  "orderStatus": "RECEIVED"
}
```

---

## 2. Recupero ordine

### `GET /api/v1/orders/{orderCode}`

Recupera un ordine tramite il relativo codice.

### Esempio

```http
GET /api/v1/orders/ORD-12345678
```

### Response

```text
200 OK
```

```json
{
  "orderCode": "ORD-12345678",
  "customerName": "Mario Rossi",
  "orderStatus": "RECEIVED"
}
```

Se l'ordine non esiste viene sollevata un'eccezione applicativa dedicata.

---

## 3. Recupero della coda

### `GET /api/v1/orders/queue`

Restituisce gli ordini nello stato:

```text
RECEIVED
```

Gli ordini vengono ordinati dal più vecchio al più recente utilizzando:

```text
createdAt ASC
```

Questo permette di implementare una logica FIFO:

```text
First In → First Out
```

### Response

```text
200 OK
```

```json
[
  {
    "orderCode": "ORD-001",
    "customerName": "Mario",
    "orderStatus": "RECEIVED"
  },
  {
    "orderCode": "ORD-002",
    "customerName": "Luigi",
    "orderStatus": "RECEIVED"
  }
]
```

Se la coda è vuota viene restituita una lista vuota.

---

## 4. Prendere il prossimo ordine

### `PATCH /api/v1/orders/next`

Recupera il primo ordine disponibile nella coda e lo porta da:

```text
RECEIVED
```

a:

```text
IN_PREPARATION
```

La selezione viene effettuata in base a:

```text
createdAt ASC
```

### Response

```text
200 OK
```

```json
{
  "orderCode": "ORD-001",
  "customerName": "Mario",
  "orderStatus": "IN_PREPARATION"
}
```

Se non sono presenti ordini nella coda:

```text
204 No Content
```

---

## 5. Segnare l'ordine come pronto

### `PATCH /api/v1/orders/{orderCode}/ready`

Porta l'ordine da:

```text
IN_PREPARATION
```

a:

```text
READY
```

### Esempio

```http
PATCH /api/v1/orders/ORD-001/ready
```

### Response

```text
200 OK
```

```json
{
  "orderCode": "ORD-001",
  "customerName": "Mario",
  "orderStatus": "READY"
}
```

La transizione è consentita esclusivamente se l'ordine si trova nello stato:

```text
IN_PREPARATION
```

---

## 6. Completare l'ordine

### `PATCH /api/v1/orders/{orderCode}/complete`

Porta l'ordine da:

```text
READY
```

a:

```text
COMPLETED
```

### Esempio

```http
PATCH /api/v1/orders/ORD-001/complete
```

### Response

```text
200 OK
```

```json
{
  "orderCode": "ORD-001",
  "customerName": "Mario",
  "orderStatus": "COMPLETED"
}
```

---

# 📊 Riepilogo API

| Metodo | Endpoint | Descrizione |
|---|---|---|
| `POST` | `/api/v1/orders` | Crea un ordine |
| `GET` | `/api/v1/orders/{orderCode}` | Recupera un ordine |
| `GET` | `/api/v1/orders/queue` | Recupera la coda |
| `PATCH` | `/api/v1/orders/next` | Prende il prossimo ordine |
| `PATCH` | `/api/v1/orders/{orderCode}/ready` | Imposta l'ordine come pronto |
| `PATCH` | `/api/v1/orders/{orderCode}/complete` | Completa l'ordine |

---

# ✅ Validazione

Le request vengono validate tramite **Jakarta Bean Validation**.

Per il nome del cliente viene utilizzato:

```java
@NotBlank
private String customerName;
```

Il campo non può quindi essere:

```text
null
""
"   "
```

La lista delle pizze viene invece validata tramite:

```java
@NotEmpty
private List<@Valid PizzaRequest> pizzas;
```

È quindi necessario specificare almeno una pizza.

Gli oggetti `PizzaRequest` vengono inoltre validati grazie a:

```java
@Valid
```

---

# ❌ Gestione degli errori

Il progetto prevede eccezioni dedicate per gli errori applicativi.

## `OrderNotFoundException`

Viene utilizzata quando viene richiesto un ordine inesistente.

Esempio:

```text
Order not found: ORD-UNKNOWN
```

## `InvalidOrderStatusException`

Viene utilizzata quando viene richiesta una transizione di stato non consentita.

Esempio:

```text
Order cannot be completed from status RECEIVED
```

---

# 🗃 Database

Il progetto utilizza:

```text
PostgreSQL
```

L'accesso al database viene gestito attraverso:

```text
Spring Data JPA
       |
       v
   Hibernate
       |
       v
  PostgreSQL
```

L'entità `Order` viene mappata sulla tabella:

```text
orders
```

Gli stati dell'ordine vengono persistiti come stringhe tramite:

```java
@Enumerated(EnumType.STRING)
```

Nel database possono quindi essere presenti valori come:

```text
RECEIVED
IN_PREPARATION
READY
COMPLETED
```

anziché il valore numerico dell'enum.

---

# 📚 Swagger / OpenAPI

L'applicazione espone la documentazione delle API tramite **Swagger/OpenAPI**.

Swagger UI permette di:

- visualizzare gli endpoint;
- consultare request e response;
- visualizzare i codici HTTP;
- provare direttamente le API;
- consultare la documentazione degli endpoint.

Una volta avviata l'applicazione:

### Swagger UI

```text
http://localhost:8080/swagger-ui/index.html
```

### OpenAPI JSON

```text
http://localhost:8080/v3/api-docs
```

---

# 🧪 Testing

Il progetto include test dedicati ai principali layer applicativi.

## Service Test

I test del service verificano la logica applicativa, tra cui:

- creazione ordine;
- recupero ordine;
- recupero della coda;
- selezione del prossimo ordine;
- transizione `RECEIVED → IN_PREPARATION`;
- transizione `IN_PREPARATION → READY`;
- transizione `READY → COMPLETED`;
- gestione degli ordini inesistenti;
- gestione delle transizioni non valide;
- gestione della coda vuota.

Le dipendenze vengono isolate tramite:

```text
Mockito
```

---

## Controller Test

I controller vengono testati tramite:

```text
MockMvc
```

utilizzando:

```java
@WebMvcTest(OrderController.class)
```

I test verificano:

- HTTP method;
- endpoint;
- HTTP status;
- JSON response;
- path variable;
- validazione delle request;
- chiamate al service;
- gestione delle risposte vuote.

Il service viene isolato tramite:

```java
@MockitoBean
private OrderService orderService;
```

---

# ⚙️ Configurazione

La configurazione del database può essere impostata tramite:

```text
application.properties
```

Esempio:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/awesome_pizzeria
spring.datasource.username=postgres
spring.datasource.password=postgres

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Per ambienti reali è consigliato evitare di inserire direttamente le credenziali nel repository.

È possibile utilizzare environment variables:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

---

# ▶️ Avvio del progetto

## Prerequisiti

Sono necessari:

- Java;
- Maven;
- PostgreSQL.

Verificare Java:

```bash
java -version
```

Verificare Maven:

```bash
mvn -version
```

---

## Build

Per compilare il progetto:

```bash
mvn clean install
```

---

## Test

Per eseguire tutti i test:

```bash
mvn test
```

---

## Avvio

È possibile avviare l'applicazione tramite:

```bash
mvn spring-boot:run
```

oppure eseguendo direttamente la classe principale Spring Boot.

Una volta avviata, l'API sarà disponibile tramite:

```text
http://localhost:8080
```

---

# 🐳 Docker

Il database PostgreSQL può essere eseguito tramite Docker.

Esempio:

```bash
docker run --name awesome-pizzeria-db \
  -e POSTGRES_DB=awesome_pizzeria \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres
```

Verificare il container:

```bash
docker ps
```

L'applicazione Spring Boot potrà quindi collegarsi al database tramite:

```text
localhost:5432
```

Database:

```text
awesome_pizzeria
```

---

# 🔁 Workflow completo

Un esempio completo del ciclo di vita di un ordine è il seguente.

## 1. Creazione

```http
POST /api/v1/orders
```

Risultato:

```text
RECEIVED
```

---

## 2. Presa in carico

```http
PATCH /api/v1/orders/next
```

Risultato:

```text
RECEIVED
     ↓
IN_PREPARATION
```

---

## 3. Preparazione completata

```http
PATCH /api/v1/orders/ORD-001/ready
```

Risultato:

```text
IN_PREPARATION
     ↓
READY
```

---

## 4. Ordine completato

```http
PATCH /api/v1/orders/ORD-001/complete
```

Risultato:

```text
READY
     ↓
COMPLETED
```

Workflow completo:

```text
        CREATE
           |
           v
       RECEIVED
           |
           | takeNextOrder()
           v
   IN_PREPARATION
           |
           | markOrderReady()
           v
         READY
           |
           | completeOrder()
           v
      COMPLETED
```

---

# 🧠 Business Logic

La logica relativa al ciclo di vita dell'ordine è centralizzata nell'enum `OrderStatus`.

Il modello concettuale è:

```text
RECEIVED
    ↓
IN_PREPARATION
    ↓
READY
    ↓
COMPLETED
```

L'utilizzo di una macchina a stati semplificata permette di evitare la gestione manuale di tutte le possibili combinazioni.

L'entità `Order` espone il metodo:

```java
public void advanceStatus()
```

che permette di avanzare allo stato successivo previsto dal workflow.

Le operazioni esposte tramite API mantengono comunque transizioni esplicite quando è necessario applicare una specifica regola di business.

---

# 🚀 Possibili evoluzioni

Il progetto può essere ulteriormente esteso introducendo:

- autenticazione tramite Spring Security;
- autorizzazione tramite ruoli;
- gestione utenti;
- gestione clienti;
- paginazione della coda;
- gestione dei prezzi;
- calcolo del totale dell'ordine;
- gestione dei metodi di pagamento;
- Docker Compose;
- gestione centralizzata degli errori tramite `@RestControllerAdvice`;
- logging strutturato;
- Testcontainers per test di integrazione PostgreSQL;
- CI/CD;
- metriche tramite Spring Boot Actuator;
- caching;
- eventi asincroni tramite Apache Kafka;
- separazione in microservizi.

---

# 📌 Obiettivo del progetto

**Awesome Pizzeria** nasce come progetto pratico per dimostrare la progettazione e implementazione di una REST API backend utilizzando Java e Spring Boot.

Il progetto dimostra competenze relative a:

- progettazione di REST API;
- architettura a livelli;
- Spring Boot;
- Spring Data JPA;
- Hibernate;
- PostgreSQL;
- DTO;
- MapStruct;
- Bean Validation;
- gestione delle eccezioni;
- gestione del ciclo di vita di un'entità;
- business logic;
- testing unitario;
- testing dei controller;
- Mockito;
- MockMvc;
- Swagger/OpenAPI;
- Maven;
- Docker.

---

# 👨‍💻 Author

Developed as a backend project using:

- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL
- MapStruct
- JUnit 5
- Mockito
- MockMvc
- Swagger / OpenAPI
- Maven
- Docker