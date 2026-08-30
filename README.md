# Awesome Pizzeria 🍕

Backend REST API in Java e Spring Boot per la gestione del ciclo di vita degli ordini di una pizzeria.

Questa versione del README è organizzata per essere chiara, professionale e utile sia per sviluppatori che per manutentori.

---

## Indice

- [Descrizione](#descrizione)
- [Novità](#novità)
- [Architettura](#architettura)
- [Tecnologie](#tecnologie)
- [Quickstart](#quickstart)
- [Configurazione](#configurazione)
- [Database & Docker](#database--docker)
- [Dockerfile & Docker Compose (app)](#dockerfile--docker-compose-app)
- [API principali](#api-principali)
- [Esempi rapidi](#esempi-rapidi)
- [Testing](#testing)
- [CI (GitHub Actions)](#ci-github-actions)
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

## Novità

Questa versione del README include le seguenti aggiunte:
- Esempio di Dockerfile e servizio `app` in `docker-compose.yml` (per containerizzare l'app)
- Istruzioni e snippet per Testcontainers (test di integrazione con PostgreSQL)
- Esempio di workflow GitHub Actions per CI (build + test)
- Note su Spring Security (attivazione e suggerimenti di integrazione)
- Aggiornamento sezione licenza (MIT) e autore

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

Esempio `docker-compose.yml` minimo per lo sviluppo (solo DB):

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

## Dockerfile & Docker Compose (app)

Esempio minimo di `Dockerfile` per costruire l'app:

```dockerfile
FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app
COPY target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]
```

Esempio di `docker-compose.yml` con servizio `app`:

```yaml
version: '3.8'
services:
  app:
    build: .
    image: awesome-pizzeria:latest
    environment:
      - DB_URL=jdbc:postgresql://postgres:5432/awesome_pizza
      - DB_USERNAME=postgres
      - DB_PASSWORD=postgres
    depends_on:
      - postgres
    ports:
      - "8080:8080"
  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: awesome_pizza
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    volumes:
      - postgres_data:/var/lib/postgresql/data
volumes:
  postgres_data:
```

Consiglio: aggiungere un `Dockerfile` e includere `app` nel Compose per replicare l'ambiente di produzione più facilmente.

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

Esempio minimo (JUnit + Testcontainers):
```java
@Container
static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
  .withDatabaseName("awesome_pizza")
  .withUsername("postgres")
  .withPassword("postgres");
```

Eseguire tutti i test:
```
mvn test
```

---

## CI (GitHub Actions)

Esempio di workflow `.github/workflows/ci.yml` (build + test):

```yaml
name: CI
on: [push, pull_request]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Set up JDK 21
        uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
      - name: Build and test
        run: mvn -B -DskipTests=false clean verify
```

Aggiungere Testcontainers al job CI richiede l'uso di servizi Docker o action che avviano container (ad es. `docker/setup-buildx-action`), verifica la documentazione del runner.

---

## Spring Security (note)

Suggerimenti rapidi per integrare Spring Security:
- Aggiungere dipendenza `spring-boot-starter-security` e configurare `SecurityFilterChain`.
- Proteggere gli endpoint amministrativi (es. PATCH) con ruoli (ROLE_CHEF, ROLE_ADMIN).
- Usare JWT o BasicAuth per sviluppo iniziale; in produzione valutare OAuth2 / OIDC.

Esempio minimale di configurazione:
```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
  http.csrf().disable()
      .authorizeHttpRequests(auth -> auth.requestMatchers("/api/v1/orders/**").authenticated())
      .httpBasic();
  return http.build();
}
```

---

## Evoluzioni consigliate

- Spring Security per autenticazione/ruoli
- Testcontainers per integrazione DB
- `@RestControllerAdvice` per gestione globale degli errori
- CI/CD, metriche (Actuator), logging strutturato
- Migliorare la documentazione OpenAPI (es. esempi di request/response)

---

## Autore e licenza

Autore: Vincenzo (contributi multipli)

Licenza: MIT — vedi `LICENSE` per il testo completo.

---

Se vuoi, posso creare anche `Dockerfile`, aggiornare `docker-compose.yml`, aggiungere il workflow GitHub Actions e uno snippet per Testcontainers nel codice di test. Se sì, procedo a creare i file e a fare una commit con le modifiche.
