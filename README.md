# Incident Management Platform

Piattaforma full-stack per la gestione del ciclo di vita degli incident, il monitoraggio degli SLA, il controllo degli accessi basato sui ruoli e l'elaborazione asincrona degli eventi.

**Autore:** Emanuele De Cicco

## Panoramica

Il sistema gestisce l'intero ciclo di vita degli incident operativi. Il servizio principale, `incident-service`, contiene la logica di dominio e gestisce la persistenza su PostgreSQL. Gli eventi significativi del ciclo di vita degli incident vengono pubblicati su Apache Kafka e consumati in modo asincrono da `notification-service`, che invia email tramite SMTP ai destinatari configurati per ruolo.

L'architettura mantiene responsabilità ben separate e utilizza esclusivamente i componenti necessari allo scopo dell'applicazione, evitando complessità infrastrutturale non giustificata.

## Architettura

```mermaid
flowchart LR
    U[Utente] --> F[Angular + Nginx]
    F -->|REST + JWT| I[Incident Service]
    I -->|JPA / Hibernate| P[(PostgreSQL)]
    I -->|IncidentEvent| K[(Apache Kafka)]
    K --> N[Notification Service]
    K --> D[incident-events-dlt]
```

Flusso sincrono:

```text
Browser -> Angular/Nginx -> Incident Service -> PostgreSQL
```

Flusso asincrono:

```text
Incident Service -> Kafka -> Notification Service
```

Non esistono dipendenze HTTP dirette o accessi condivisi al database tra i due servizi backend.

## Stack tecnologico

- Java 21 LTS
- Spring Boot 4.1.1
- Spring MVC
- Spring Validation
- Spring Security
- Spring Data JPA / Hibernate
- PostgreSQL 18
- Flyway
- Apache Kafka 4.1 in modalità KRaft
- JWT
- BCrypt
- Spring Boot Actuator
- springdoc OpenAPI / Swagger
- JUnit 5
- Mockito
- Testcontainers
- Angular 22
- TypeScript
- RxJS
- Angular Material
- Docker
- Docker Compose
- Kubernetes

## Funzionalità principali

- autenticazione tramite JWT;
- autorizzazione basata sui ruoli `ADMIN`, `OPERATOR` e `VIEWER`;
- gestione degli utenti e disabilitazione degli account;
- creazione, modifica e cancellazione controllata degli incident;
- assegnazione degli incident a un operatore;
- presa in carico dell'incident;
- gestione e validazione delle transizioni di stato;
- modifica della priorità;
- calcolo e ricalcolo degli SLA;
- rilevamento schedulato delle violazioni SLA;
- risoluzione, chiusura e riapertura degli incident;
- ricerca, filtri, ordinamento e paginazione;
- gestione dei commenti;
- storico delle modifiche e audit applicativo;
- optimistic locking tramite JPA `@Version`;
- correlation ID per ogni richiesta HTTP;
- propagazione del correlation ID negli eventi Kafka;
- logging strutturato JSON;
- pubblicazione degli eventi Kafka dopo il commit della transazione database;
- retry del consumer Kafka con backoff esponenziale;
- Dead Letter Topic per gli eventi non processabili;
- notifiche email SMTP per gli aggiornamenti degli incident, con destinatari configurabili per ruolo;
- dashboard Angular;
- lista e dettaglio degli incident;
- creazione degli incident dal frontend;
- gestione utenti tramite interfaccia ADMIN;
- documentazione OpenAPI / Swagger;
- health check tramite Spring Boot Actuator.

## Struttura del progetto

```text
incident-management-platform/
├── backend/
│   ├── incident-service/
│   └── notification-service/
├── frontend/
│   └── incident-management-ui/
├── docker/
├── docs/
├── k8s/
├── scripts/
├── docker-compose.yml
├── .env.example
├── pom.xml
├── AVVIO.md
└── README.md
```

## Modello dati

Le principali tabelle sono:

- `app_user`
- `incident`
- `incident_comment`
- `incident_history`

Le modifiche allo schema vengono gestite esclusivamente tramite Flyway.

Hibernate utilizza:

```text
ddl-auto=validate
```

In questo modo l'applicazione verifica all'avvio che il modello JPA sia coerente con lo schema creato dalle migration e termina immediatamente in caso di incongruenze.

Il campo `incident.version` è gestito tramite `@Version` per implementare l'optimistic locking e ridurre il rischio di aggiornamenti concorrenti non controllati.

Gli enum vengono salvati nel database come stringhe leggibili e non come valori ordinali.

Per maggiori dettagli consultare:

```text
docs/database.md
```

## Gestione SLA

Gli SLA vengono calcolati automaticamente in base alla priorità dell'incident:

| Priorità | SLA |
|---|---:|
| CRITICAL | 4 ore |
| HIGH | 8 ore |
| MEDIUM | 24 ore |
| LOW | 72 ore |

Alla creazione di un incident viene calcolato automaticamente `slaDeadline`.

Quando un incident viene risolto, il sistema confronta `resolvedAt` con la deadline per determinare l'eventuale violazione dell'SLA.

Un processo schedulato controlla inoltre periodicamente gli incident ancora aperti e rileva quelli che hanno superato la scadenza.

## Architettura Kafka

Topic principale:

```text
incident-events
```

Dead Letter Topic:

```text
incident-events-dlt
```

Eventi pubblicati:

- `INCIDENT_CREATED`
- `INCIDENT_UPDATED`
- `INCIDENT_DELETED`
- `INCIDENT_ASSIGNED`
- `INCIDENT_STATUS_CHANGED`
- `INCIDENT_PRIORITY_CHANGED`
- `INCIDENT_RESOLUTION_UPDATED`
- `INCIDENT_COMMENT_ADDED`
- `INCIDENT_RESOLVED`
- `INCIDENT_CLOSED`
- `SLA_VIOLATED`

Gli eventi utilizzano `incidentId` come chiave Kafka. In questo modo gli eventi relativi allo stesso incident vengono instradati nella stessa partition e ne viene preservato l'ordinamento all'interno della partition.

I messaggi Kafka utilizzano un DTO dedicato `IncidentEvent` e non espongono Entity JPA.

Il consumer group utilizzato dal servizio notifiche è:

```text
notification-service
```

### Kafka UI

L'ambiente Docker Compose include anche **Kafbat UI**, un'interfaccia web per ispezionare Kafka durante lo sviluppo locale.

```text
http://localhost:8082
```

Dall'interfaccia è possibile consultare topic, partition, offset, messaggi e consumer group. Per verificare il flusso applicativo, aprire il topic `incident-events` dopo aver creato o modificato un incident e controllare gli eventi pubblicati dal backend.

In caso di errore, il consumer effettua retry con backoff. Dopo l'esaurimento dei tentativi, il messaggio viene pubblicato su:

```text
incident-events-dlt
```

Per maggiori dettagli consultare:

```text
docs/kafka.md
```

## Autenticazione e autorizzazione

Endpoint di autenticazione:

```text
POST /api/auth/login
```

Le password vengono memorizzate esclusivamente come hash BCrypt.

Il secret utilizzato per la firma dei JWT e le credenziali del database vengono forniti tramite variabili d'ambiente o Kubernetes Secret e non sono inseriti direttamente nel codice sorgente.

### Ruoli

**ADMIN**

- gestione completa degli incident;
- gestione degli utenti;
- modifica dei ruoli;
- disabilitazione degli account.

**OPERATOR**

- visualizzazione degli incident;
- presa in carico;
- assegnazione consentita dalle regole applicative;
- modifica dello stato;
- commenti;
- risoluzione degli incident.

**VIEWER**

- accesso in sola lettura.

Il frontend Angular conserva il Bearer token in `sessionStorage`.

Per scenari con requisiti di sicurezza browser più stringenti è possibile evolvere il sistema utilizzando cookie `HttpOnly`/`Secure` oppure un'architettura BFF.

## Avvio rapido con Docker

Il metodo più semplice utilizza Docker Desktop.

La versione del progetto distribuita come archivio contiene già un file `.env` per l'ambiente locale, quindi è sufficiente eseguire dalla cartella principale:

```powershell
docker compose up --build -d
```

Se invece il repository viene clonato da Git, creare prima il file locale:

```powershell
Copy-Item .env.example .env
```

Il file `.env` è escluso dal versionamento tramite `.gitignore`.

Dopo l'avvio sono disponibili:

- Frontend: `http://localhost:4200`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health Incident Service: `http://localhost:8080/actuator/health`
- Health Notification Service: `http://localhost:8081/actuator/health`

### Utenti iniziali per l'ambiente locale

| Ruolo | Username | Password |
|---|---|---|
| ADMIN | `admin` | `Admin_Local_2026!` |
| OPERATOR | `operator` | `Operator_Local_2026!` |
| VIEWER | `viewer` | `Viewer_Local_2026!` |

Questi account vengono utilizzati esclusivamente come utenti bootstrap per l'ambiente locale e permettono di verificare immediatamente il comportamento dei tre livelli di autorizzazione.

Le credenziali possono essere modificate tramite il file `.env`.

Per la procedura completa consultare:

```text
AVVIO.md
```

## Docker Compose

Docker Compose avvia i seguenti componenti:

- `postgres`
- `kafka`
- `kafka-ui`
- `mailpit`
- `incident-service`
- `notification-service`
- `frontend`

I container condividono la rete Docker:

```text
incident-network
```

La comunicazione interna utilizza il DNS Docker e i nomi dei servizi, ad esempio:

```text
postgres
kafka
incident-service
```

Il browser non comunica direttamente con l'hostname Docker `incident-service`.

Angular utilizza URL relativi:

```text
/api
```

Nginx esegue il reverse proxy delle richieste verso il backend.

## Deployment Kubernetes

La directory `k8s/` contiene i manifest per eseguire la piattaforma su Kubernetes.

Sono inclusi i principali oggetti necessari al deployment dei servizi applicativi, del frontend, di PostgreSQL e Kafka, insieme a configurazioni, secret, probe e persistenza dei dati.

I manifest sono pensati soprattutto per ambienti locali o di sviluppo e permettono di mostrare come l'applicazione possa essere distribuita anche al di fuori di Docker Compose.

Per maggiori dettagli consultare:

```text
docs/deployment.md
AVVIO.md
```

## Documentazione API

Swagger UI è disponibile all'indirizzo:

```text
http://localhost:8080/swagger-ui.html
```

Principali endpoint:

```text
POST   /api/auth/login

GET    /api/incidents
POST   /api/incidents
GET    /api/incidents/{id}
PUT    /api/incidents/{id}
DELETE /api/incidents/{id}

PATCH  /api/incidents/{id}/assign
PATCH  /api/incidents/{id}/take
PATCH  /api/incidents/{id}/status
PATCH  /api/incidents/{id}/priority
PATCH  /api/incidents/{id}/resolution

POST   /api/incidents/{id}/resolve
POST   /api/incidents/{id}/close
POST   /api/incidents/{id}/reopen

GET    /api/incidents/{id}/comments
POST   /api/incidents/{id}/comments

GET    /api/incidents/{id}/history
GET    /api/incidents/statistics

GET    /api/users
POST   /api/users
```

La documentazione dettagliata delle API si trova in:

```text
docs/api.md
```

## Testing

### Unit test backend

Dalla root del progetto:

```powershell
mvn test
```

### Integration test con Testcontainers

```powershell
mvn -pl backend/incident-service -Pintegration test
```

Per i test di integrazione Docker deve essere in esecuzione, perché Testcontainers avvia istanze reali di PostgreSQL e Kafka all'interno di container temporanei.

### Build frontend

```powershell
cd frontend/incident-management-ui
npm install
npm run build
```

### Smoke test

È incluso anche uno script PowerShell per effettuare un controllo rapido dell'applicazione:

```powershell
.\scripts\smoke-test.ps1
```

## Logging e troubleshooting

L'applicazione è stata configurata per rendere più semplice il troubleshooting distribuito.

Ogni richiesta HTTP riceve un header:

```text
X-Correlation-ID
```

Il valore viene:

1. generato o recuperato dalla richiesta;
2. inserito nell'MDC;
3. incluso nei log strutturati;
4. propagato negli eventi Kafka;
5. utilizzato anche dal `notification-service`.

Questo permette di seguire una singola operazione attraverso i diversi componenti.

Spring Boot Actuator espone inoltre gli endpoint di health utilizzati anche dalle probe Kubernetes.

Gli errori del consumer Kafka vengono gestiti tramite retry e, al termine dei tentativi disponibili, tramite Dead Letter Topic.

I principali scenari di troubleshooting sono documentati in:

```text
docs/troubleshooting.md
```

Sono inclusi casi relativi a:

- connessione PostgreSQL;
- broker Kafka non raggiungibile;
- consumer che non processa eventi;
- JWT scaduto o non valido;
- porte Docker occupate;
- migration Flyway fallita;
- problemi di proxy del frontend.

## Scelte architetturali e trade-off

L'architettura è volutamente semplice e utilizza solo i componenti necessari allo scope attuale. Non sono stati introdotti servizi aggiuntivi come API Gateway, Eureka, Redis, Keycloak o service mesh perché al momento non porterebbero un beneficio concreto proporzionato alla complessità aggiunta.

La persistenza su PostgreSQL e la pubblicazione degli eventi Kafka sono separate: gli eventi vengono inviati solo dopo il completamento della transazione sul database. In futuro il **Transactional Outbox Pattern** potrebbe rendere questo flusso ancora più robusto.

Lo scheduler SLA è pensato per l'attuale configurazione dell'`incident-service`. In caso di più istanze sarebbe necessario introdurre un meccanismo di coordinamento, ad esempio un distributed lock.

In sviluppo, `mailpit` intercetta le email senza inviarle a caselle reali. Per configurare un SMTP reale impostare le variabili `MAIL_*` e `NOTIFICATION_RECIPIENTS_ADMIN`, `NOTIFICATION_RECIPIENTS_OPERATOR`, `NOTIFICATION_RECIPIENTS_VIEWER`; i messaggi sono consegnati a tutte le liste ruolo configurate.

## Possibili evoluzioni

- Transactional Outbox Pattern;
- refresh token;
- autenticazione tramite cookie HttpOnly o architettura BFF;
- notifiche tramite Microsoft Teams o Slack;
- distributed locking per lo scheduler SLA;
- Kafka Schema Registry e Avro per l'evoluzione dei contratti;
- metriche avanzate con Micrometer;
- Prometheus e Grafana;
- ricerca ed esportazione dell'audit;
- allegati agli incident;
- object storage per allegati, ad esempio tramite bucket Amazon S3;
- pipeline CI/CD;
- scansione automatica delle immagini Docker;
- Helm o Kustomize per la gestione di ambienti Kubernetes multipli.

## Documentazione

La documentazione tecnica del progetto è organizzata nei seguenti file:

- `AVVIO.md` — avvio dell'applicazione e procedure operative;
- `docs/architecture.md` — architettura generale;
- `docs/database.md` — modello dati e persistenza;
- `docs/kafka.md` — eventi Kafka e comunicazione asincrona;
- `docs/api.md` — API REST;
- `docs/deployment.md` — Docker e Kubernetes;
- `docs/troubleshooting.md` — diagnosi e risoluzione dei problemi.
