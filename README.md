# Examen Systèmes Distribués Agentiques — ENSET

**Étudiante :** EL HASSANI Omayma
**Sujet :** POC bancaire — gestion des bénéficiaires et des virements (micro-services, CQRS, Event Sourcing, MCP)

## Stack

- Backend : Java 17, Spring Boot 3.4, Spring Cloud 2024.0 (Gateway réactif, Eureka, Config), Axon Framework 4.10 + Axon Server
- IA : Spring AI 1.0 (ChatClient + MCP Client / MCP Server)
- Base de données : H2 (modèle de lecture de chaque service)
- Frontend : React + Vite
- DevOps : Docker, Docker Compose, GitHub Actions

## Modules Maven

| Module | Port | Description |
|---|---|---|
| `common-api` | — | Commandes, événements, requêtes, DTOs partagés |
| `config-service` | 8888 | Configuration centralisée |
| `discovery-service` | 8761 | Eureka Server |
| `gateway-service` | 8080 | Spring Cloud Gateway (réactif) |
| `beneficiaire-service` | 8081 | Gestion des bénéficiaires (CQRS/ES) |
| `virement-service` | 8082 | Gestion des virements (CQRS/ES) |
| `chat-bot-service` | 8083 | Assistant conversationnel (MCP) |
| `frontend` | 5173 | Interface React |

Voir [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) pour l'architecture et le diagramme de classes.

## Démarrage (local)

1. Axon Server : `docker run -d --name axonserver -p 8024:8024 -p 8124:8124 -e AXONIQ_AXONSERVER_DEVMODE_ENABLED=true -e AXONIQ_AXONSERVER_STANDALONE=true axoniq/axonserver`
2. `mvn clean install`
3. Démarrer dans l'ordre : `config-service` → `discovery-service` → `gateway-service` → `beneficiaire-service` → `virement-service` → `chat-bot-service`
4. Frontend : `cd frontend && npm install && npm run dev` → http://localhost:5173
