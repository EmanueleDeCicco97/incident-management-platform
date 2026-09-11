# Validation Notes

## Repository checks

The repository has been checked for:

- valid JSON syntax;
- valid XML syntax for Maven/configuration files;
- valid YAML syntax for Spring, Docker Compose and Kubernetes manifests;
- Java source syntax parsing;
- consistency of Docker/Kafka hostnames and ports in the documentation;
- presence of the required project areas, documentation and startup scripts;
- absence of build outputs and local environment files from the distributable archive.

## Runtime acceptance check

Before publishing a new release, run the full stack on a developer machine:

```powershell
docker compose config
docker compose up --build -d
docker compose ps
.\scripts\smoke-test.ps1
```

After startup, verify:

- frontend: `http://localhost:4200`
- Swagger: `http://localhost:8080/swagger-ui.html`
- Incident Service health: `http://localhost:8080/actuator/health`
- Notification Service health: `http://localhost:8081/actuator/health`

When dependency or container versions change, rerun these checks and record any compatibility adjustment in the repository history.


## Local configuration note

The packaged archive includes a `.env` file so the local stack can be started immediately. The file is excluded by `.gitignore`; the version-controlled template is `.env.example`.
