# Avvio del progetto - Incident Management Platform

Questa guida parte dal metodo più semplice: **Docker Desktop**. In questo modo non devi installare PostgreSQL, Kafka, Maven o Node.js sul PC per vedere funzionare l'intera piattaforma.

## 1. Prerequisiti consigliati

Per il percorso Docker servono:

- Windows 10/11
- Docker Desktop con Docker Compose
- connessione Internet per il primo download delle immagini/dipendenze
- almeno 6 GB di RAM disponibili a Docker consigliati

Verifica da PowerShell:

```powershell
docker version
docker compose version
```

## 2. Estrai lo ZIP

Per esempio:

```text
C:\Projects\incident-management-platform
```

Apri PowerShell nella cartella root, cioè quella che contiene `docker-compose.yml`.

## 3. Configurazione locale

Nel pacchetto ZIP è già presente un file `.env` configurato per lo sviluppo locale, quindi non devi modificarlo per il primo avvio.

Se invece cloni il repository da Git, `.env` non sarà versionato: crealo a partire dal template con:

```powershell
Copy-Item .env.example .env
```

Le credenziali contenute nel file sono esclusivamente per l'ambiente locale. Prima di utilizzare la piattaforma in un ambiente condiviso o remoto, modifica almeno `POSTGRES_PASSWORD`, `JWT_SECRET` e le password degli utenti iniziali.

## 4. Avvia tutta la piattaforma

Metodo diretto:

```powershell
docker compose up --build -d
```

Oppure usa lo script incluso:

```powershell
.\scripts\start.ps1
```

Il primo avvio deve scaricare immagini Docker e dipendenze Maven/NPM.

Controlla i container:

```powershell
docker compose ps
```

I componenti principali sono:

```text
incident-postgres
incident-kafka
incident-kafka-ui
incident-mailpit
incident-service
notification-service
incident-frontend
```

## 5. Apri l'applicazione

Frontend Angular:

```text
http://localhost:4200
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

Kafka UI:

```text
http://localhost:8082
```

Email catturate localmente (Mailpit):

```text
http://localhost:8025
```

Kafka UI permette di vedere direttamente dal browser i topic, i messaggi pubblicati, le partition, gli offset e i consumer group.

Health Incident Service:

```text
http://localhost:8080/actuator/health
```

Health Notification Service:

```text
http://localhost:8081/actuator/health
```

Le email generate da `notification-service` sono visibili in Mailpit e non vengono inviate a caselle reali. Le liste per ruolo si configurano con `NOTIFICATION_RECIPIENTS_ADMIN`, `NOTIFICATION_RECIPIENTS_OPERATOR` e `NOTIFICATION_RECIPIENTS_VIEWER` nel file `.env`; per SMTP reale configura anche le variabili `MAIL_*`.

### Collegamento a PostgreSQL con DBeaver

Puoi ispezionare direttamente il database PostgreSQL con **DBeaver**. Crea una nuova connessione PostgreSQL usando questi parametri:

```text
Host: localhost
Porta: 5432
Database: incidents
Username: incident
Password: IncidentDb_Local_2026!
```

La password corrisponde al valore `POSTGRES_PASSWORD` presente nel file `.env`. Se modifichi quel valore, usa la nuova password anche in DBeaver.

Una volta collegato puoi consultare le tabelle degli utenti, degli incident, dei commenti e dello storico, oltre a eseguire query SQL direttamente sul database locale.

### Kafka UI

Kafka UI è disponibile all'indirizzo:

```text
http://localhost:8082
```

Apri il cluster **Incident Management Platform** per consultare:

- topic `incident-events`;
- topic `incident-events-dlt`;
- payload dei messaggi;
- key, partition e offset;
- consumer group `notification-service`;
- consumer lag.

### Utenti iniziali locali

ADMIN:

```text
username: admin
password: Admin_Local_2026!
```

OPERATOR:

```text
username: operator
password: Operator_Local_2026!
```

VIEWER:

```text
username: viewer
password: Viewer_Local_2026!
```

Le password sono definite nel `.env` e vengono usate soltanto alla creazione iniziale degli utenti. Se le modifichi **dopo** che PostgreSQL è già stato inizializzato, gli utenti esistenti non vengono ricreati automaticamente. Per riallineare un ambiente locale puoi usare il reset descritto più avanti.

## 6. Primo test manuale

Accedi come `admin` e prova questo flusso:

1. apri **Incidents**;
2. crea un incident `HIGH`;
3. apri il dettaglio;
4. assegnalo a `operator`;
5. cambia lo stato in `IN_PROGRESS`;
6. aggiungi un commento;
7. inserisci una resolution e premi **Resolve**;
8. premi **Close**;
9. controlla commenti e history;
10. controlla i log del Notification Service.

Log del consumer:

```powershell
docker compose logs -f notification-service
```

Nei log vedrai gli eventi Kafka consumati.

## 7. Smoke test automatico

Con la piattaforma già avviata:

```powershell
.\scripts\smoke-test.ps1
```

Lo script:

- effettua login ADMIN;
- recupera il JWT;
- genera un correlation ID;
- crea un incident via REST;
- recupera l'incident appena creato.

## 8. Correlation ID e troubleshooting

Puoi inviare manualmente questo header:

```text
X-Correlation-ID: local-request-123
```

Se non lo invii, il backend ne genera uno automaticamente.

Il valore viene:

- restituito nell'header HTTP `X-Correlation-ID`;
- inserito nell'MDC dei log JSON;
- propagato nel `IncidentEvent` Kafka;
- ripristinato nell'MDC del Notification Service.

Quindi puoi seguire lo stesso flusso da HTTP fino al consumer.

Per vedere i log completi:

```powershell
docker compose logs -f
```

Solo Incident Service:

```powershell
docker compose logs -f incident-service
```

Solo PostgreSQL/Kafka:

```powershell
docker compose logs -f postgres kafka
```

## 9. Verifica del flusso Kafka

Il metodo più semplice è aprire Kafka UI:

```text
http://localhost:8082
```

Seleziona il cluster **Incident Management Platform**, poi `Topics` -> `incident-events` -> `Messages`. Qui puoi vedere gli eventi che transitano, con payload, partition e offset. In `Consumer Groups` puoi invece controllare il gruppo `notification-service` e il relativo lag.

Dopo aver creato o aggiornato un incident, puoi anche osservare il consumer dai log:

```powershell
docker compose logs -f notification-service
```

Per elencare i topic Kafka:

```powershell
docker exec incident-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list
```

Il consumer utilizza retry con backoff esponenziale. Se l'elaborazione continua a fallire, il record viene pubblicato su:

```text
incident-events-dlt
```

Retry e DLT intervengono quando il consumer non riesce a processare correttamente un evento dopo i tentativi configurati.

Nota sulle porte Kafka:

```text
Da un altro container Docker: kafka:9092
Dal PC host:              localhost:29092
```

## 10. Swagger con JWT

Apri:

```text
http://localhost:8080/swagger-ui.html
```

Poi:

1. esegui `POST /api/auth/login`;
2. copia il campo `token`;
3. premi **Authorize**;
4. inserisci il JWT;
5. prova le API protette.

## 11. Fermare e riavviare

Fermare mantenendo i dati:

```powershell
docker compose down
```

oppure:

```powershell
.\scripts\stop.ps1
```

Riavviare:

```powershell
docker compose up -d
```

## 12. Reset completo

Questo elimina i volumi locali PostgreSQL e Kafka:

```powershell
docker compose down -v
```

oppure:

```powershell
.\scripts\reset.ps1
```

Usalo se vuoi ripartire da zero o se hai cambiato le password bootstrap dopo la prima inizializzazione.

## 13. Sviluppo locale: Java/Angular sul PC

Questa modalità è utile per debug da IntelliJ e VS Code.

### Prerequisiti aggiuntivi

- JDK 21
- Maven 3.9+
- Node.js compatibile con Angular 22
- npm

Angular 22 richiede una versione Node supportata, ad esempio Node 22.22.3+, Node 24.15+ oppure Node 26+.

### Avvia solo PostgreSQL e Kafka con Docker

```powershell
docker compose up -d postgres kafka
```

Quando i servizi Java girano **sul PC** e non nella rete Docker, Kafka è raggiungibile dal PC sulla porta `29092`. Prima di avviare i backend:

```powershell
$env:KAFKA_BOOTSTRAP_SERVERS="localhost:29092"
$env:DB_URL="jdbc:postgresql://localhost:5432/incidents"
$env:DB_USERNAME="incident"
$env:DB_PASSWORD="IncidentDb_Local_2026!"
$env:JWT_SECRET="9f4b7d2e8c1a6f305b7e9d4c2a8f1e6b3c9d5a7f2e4b8c1d6a0f3e7b9c2d5a8f"
$env:APP_BOOTSTRAP_ENABLED="true"
$env:BOOTSTRAP_ADMIN_PASSWORD="Admin_Local_2026!"
$env:BOOTSTRAP_OPERATOR_PASSWORD="Operator_Local_2026!"
$env:BOOTSTRAP_VIEWER_PASSWORD="Viewer_Local_2026!"
```

Se nel `.env` hai cambiato utente/password PostgreSQL, usa gli stessi valori qui.

### Avvia Incident Service

Dalla root:

```powershell
mvn -pl backend/incident-service spring-boot:run
```

Backend:

```text
http://localhost:8080
```

### Avvia Notification Service

In una seconda PowerShell dalla root:

```powershell
$env:KAFKA_BOOTSTRAP_SERVERS="localhost:29092"
$env:MAIL_HOST="localhost"
$env:MAIL_PORT="1025"
$env:NOTIFICATION_RECIPIENTS_ADMIN="admin@example.test"
$env:NOTIFICATION_RECIPIENTS_OPERATOR="operator@example.test"
$env:NOTIFICATION_RECIPIENTS_VIEWER="viewer@example.test"
mvn -pl backend/notification-service spring-boot:run
```

Health:

```text
http://localhost:8081/actuator/health
```

### Avvia Angular

In una terza PowerShell:

```powershell
cd frontend\incident-management-ui
npm install
npm start
```

Angular usa `proxy.conf.json`: le richieste `/api` vengono inoltrate a `http://localhost:8080`.

Apri:

```text
http://localhost:4200
```

## 14. Build e test

Backend, dalla root:

```powershell
mvn clean test
mvn clean package
```

Solo Incident Service:

```powershell
mvn -pl backend/incident-service test
```

Integration test con PostgreSQL e Kafka Testcontainers:

```powershell
mvn -pl backend/incident-service -Pintegration test
```

Docker deve essere attivo per Testcontainers.

Frontend:

```powershell
cd frontend\incident-management-ui
npm install
npm run build
```

## 15. Kubernetes con Minikube

I manifest in `k8s/` descrivono un deployment self-hosted per cluster locale o di sviluppo. Per produzione vanno aggiunti requisiti di HA, backup, gestione avanzata dei secret e servizi stateful più robusti.

Avvia Minikube:

```powershell
minikube start
minikube addons enable ingress
```

Costruisci le tre immagini dalla **root del progetto**:

```powershell
docker build -f backend/incident-service/Dockerfile -t incident-management/incident-service:local .
docker build -f backend/notification-service/Dockerfile -t incident-management/notification-service:local .
docker build -f frontend/incident-management-ui/Dockerfile -t incident-management/frontend:local .
```

Caricale in Minikube:

```powershell
minikube image load incident-management/incident-service:local
minikube image load incident-management/notification-service:local
minikube image load incident-management/frontend:local
```

Crea namespace e configurazione:

```powershell
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/configmap.yaml
```

Crea il Secret senza versionarlo:

```powershell
kubectl -n incident-platform create secret generic incident-secrets `
  --from-literal=POSTGRES_PASSWORD='IncidentDb_K8s_2026!' `
  --from-literal=DB_PASSWORD='IncidentDb_K8s_2026!' `
  --from-literal=JWT_SECRET='7a1d3f9c5e2b8a4d6c0f1e7b9d3a5c8e2f4b6d0a1c3e5f7b9d2a4c6e8f0b1d3' `
  --from-literal=BOOTSTRAP_ADMIN_PASSWORD='Admin_K8s_2026!' `
  --from-literal=BOOTSTRAP_OPERATOR_PASSWORD='Operator_K8s_2026!' `
  --from-literal=BOOTSTRAP_VIEWER_PASSWORD='Viewer_K8s_2026!'
```

Applica i componenti stateful:

```powershell
kubectl apply -f k8s/postgres-service.yaml
kubectl apply -f k8s/postgres-statefulset.yaml
kubectl apply -f k8s/kafka-service.yaml
kubectl apply -f k8s/kafka-statefulset.yaml
```

Poi i servizi applicativi:

```powershell
kubectl apply -f k8s/incident-service-service.yaml
kubectl apply -f k8s/incident-service-deployment.yaml
kubectl apply -f k8s/notification-service-service.yaml
kubectl apply -f k8s/notification-service-deployment.yaml
kubectl apply -f k8s/frontend-service.yaml
kubectl apply -f k8s/frontend-deployment.yaml
kubectl apply -f k8s/ingress.yaml
```

Controlla:

```powershell
kubectl -n incident-platform get pods,svc,pvc,ingress
```

Per provare senza modificare il file `hosts`:

```powershell
kubectl -n incident-platform port-forward service/frontend 4200:80
```

In un'altra shell, per Swagger/API:

```powershell
kubectl -n incident-platform port-forward service/incident-service 8080:8080
```

## 16. Problemi frequenti

### Porta già occupata

Esempio per 8080:

```powershell
netstat -ano | findstr :8080
```

Puoi fermare il processo oppure cambiare solo il mapping host nel `docker-compose.yml`.

### Backend non raggiunge PostgreSQL

```powershell
docker compose ps
docker compose logs postgres incident-service
```

Controlla `DB_URL`, username e password.

### Backend/consumer non raggiunge Kafka

```powershell
docker compose logs kafka incident-service notification-service
```

Ricorda:

```text
Docker -> kafka:9092
Host   -> localhost:29092
```

### Login fallisce dopo aver cambiato password bootstrap

Le password bootstrap vengono usate solo quando gli utenti vengono creati. Se il DB esiste già, fai un reset locale con:

```powershell
docker compose down -v
```

### Flyway fallisce

```powershell
docker compose logs incident-service
```

Non modificare una migration già applicata. In un progetto reale aggiungi una nuova migration versionata.

### UI mostra 502 su `/api`

Controlla che `incident-service` sia avviato:

```powershell
docker compose ps
docker compose logs frontend incident-service
```

Per altri casi consulta:

```text
docs/troubleshooting.md
```

## 17. Ordine consigliato per studiare il progetto

Per comprendere l’architettura e il flusso completo del progetto, leggilo in questo ordine:

1. `docs/architecture.md`
2. `incident/model` e migration Flyway
3. Controller -> Service -> Repository
4. `SlaService` e `StatusTransitionPolicy`
5. Security/JWT
6. `IncidentEventPublisher`
7. Notification Service + DLT
8. Angular interceptor/guard/API service
9. `docker-compose.yml`
10. manifest `k8s/`
11. `docs/troubleshooting.md`

Questo ordine collega il codice ai concetti architetturali e ai principali flussi runtime.
