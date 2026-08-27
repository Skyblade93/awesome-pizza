# Awesome Pizzeria 🍕

Backend REST API in Java e Spring Boot per la gestione del ciclo di vita degli ordini di una pizzeria.

Questa versione del README è organizzata per essere chiara, professionale e utile sia per sviluppatori che per manutentori.

---

## Indice

- [Descrizione](#descrizione)
- [Architettura](#architettura)
- [Tecnologie](#tecnologie)
- [Quickstart](#quickstart)
- [Configurazione](#configurazione)
- [Database & Docker](#database--docker)
- [API principali](#api-principali)
- [Esempi rapidi](#esempi-rapidi)
- [Testing](#testing)
- [Evoluzioni consigliate](#evoluzioni-consigliate)
- [Autore e licenza](#autore-e-licenza)

---

## Descrizione

`awesome-pizzeria` è un'applicazione REST che gestisce il ciclo di vita degli ordini di una pizzeria: creazione, presa in carico, preparazione e completamento. È pensata come progetto didattico/esemplare per mostrare buone pratiche di progettazione backend con Spring Boot.

Caratteristiche principali:
- Workflow degli ordini con stati controllati
- Separazione tra DTO e Entity
- Mapping automatico con MapStruct
- Persistenza con Spring Data JPA e PostgreSQL
- Documentazione OpenAPI (Swagger)

---

## Architettura

Livelli:
- Controller: esposizione REST
- Service: logica di business e validazione delle transizioni di stato
- Repository: accesso dati (Spring Data JPA)
- Mapper: conversione Entity ↔ DTO (MapStruct)

Schema semplificato:
```
Client → Controller → Service → Repository → PostgreSQL
```

---

## Tecnologie

- Java 21
- Spring Boot
- Spring Web / MVC
- Spring Data JPA + Hibernate
- PostgreSQL
- MapStruct
- Lombok
- Jakarta Bean Validation
- JUnit 5, Mockito, MockMvc
- Swagger / OpenAPI
- Maven, Docker

---

## Quickstart

Prerequisiti: Java 21, Maven. Docker opzionale per PostgreSQL.

1. Copiare/definire le variabili d'ambiente necessarie o modificare `src/main/resources/application.properties`.
2. Compilare il progetto:

```bash
mvn clean install
```

3. Avviare l'applicazione:

```bash
mvn spring-boot:run
```

---

## Configurazione

Esempio (consigliato: usare variabili d'ambiente):

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/awesome_pizza}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Non inserire credenziali sensibili nel repository. In ambienti di produzione usare secret manager o variabili d'ambiente sicure.

---

## Database & Docker

Esempio `docker-compose.yml` minimo per lo sviluppo:

```yaml
services:
  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: awesome_pizza
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

Note pratiche:
- Se l'app è eseguita all'interno di Docker Compose, usare `jdbc:postgresql://postgres:5432/awesome_pizza` come DB URL.
- Se l'app è eseguita localmente, usare `localhost` (o una porta alternativa se il sistema host occupa `5432`).
- Per applicare nuove credenziali su un DB già persistente, ricreare il volume: `docker compose down -v` → `docker compose up -d`.

---

## API principali

Base URL: `/api/v1/orders`

- `POST /api/v1/orders` — crea un ordine (stato iniziale: `RECEIVED`)
- `GET /api/v1/orders/{orderCode}` — recupera un ordine
- `GET /api/v1/orders/queue` — ordine in coda (`RECEIVED`) ordinati per `createdAt` (FIFO)
- `PATCH /api/v1/orders/next` — prende il prossimo ordine (`RECEIVED` → `IN_PREPARATION`)
- `PATCH /api/v1/orders/{orderCode}/ready` — imposta `READY` (`IN_PREPARATION` → `READY`)
- `PATCH /api/v1/orders/{orderCode}/complete` — completa ordine (`READY` → `COMPLETED`)

La documentazione completa dei payload è disponibile tramite Swagger UI.

---

## Esempi rapidi

Creazione ordine (request):
```json
{
  "customerName": "Mario Rossi",
  "pizzas": [ { "type": "Margherita", "quantity": 2 } ]
}
```
Risposta (201):
```json
{
  "orderCode": "ORD-12345678",
  "customerName": "Mario Rossi",
  "orderStatus": "RECEIVED"
}
```

Presa in carico (esempio):
```
PATCH /api/v1/orders/next
Response 200: { "orderCode": "ORD-001", "orderStatus": "IN_PREPARATION" }
```

---

## Testing

- Unit tests (service): JUnit 5 + Mockito
- Controller tests: MockMvc (`@WebMvcTest`)
- Suggerimento: aggiungere Testcontainers per test di integrazione con PostgreSQL

Eseguire tutti i test:
```
mvn test
```

---

## Evoluzioni consigliate

- Spring Security per autenticazione/ruoli
- Testcontainers per integrazione DB
- `@RestControllerAdvice` per gestione globale degli errori
- Dockerfile e servizio `app` in Docker Compose
- CI/CD, metriche (Actuator), logging strutturato

---

## Autore e licenza

Progetto di esempio per esercitazioni Java/Spring Boot. Aggiungere qui la licenza desiderata (es. MIT) per rendere il progetto condivisibile.

---

Se desideri, applico questa versione direttamente su `README.md` (sovrascrivendo il file esistente).