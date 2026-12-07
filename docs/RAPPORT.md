# Rapport — Examen Systèmes Distribués Agentiques

**Étudiante :** EL HASSANI Omayma — ENSET
**Encadrant :** Pr. Mohamed YOUSSFI
**Dépôt GitHub :** https://github.com/Omayma-elhassani/EL-HASSANI-Omayma-examen-sd-enset

---

## Q1. Préparation

- Dépôt GitHub `EL-HASSANI-Omayma-examen-sd-enset` créé (privé pendant l'épreuve, public à la fin).
- Projet Maven multi-modules : un module par micro-service + un module `common-api` partagé
  (commandes, événements, requêtes, DTOs).
- Commits réguliers (toutes les ~15 minutes), un commit par étape.

![Structure du projet Maven multi-modules](captures/01-structure-projet.png)
![Dépôt GitHub et historique des commits](captures/02-github-commits.png)

## Q2. Architecture technique et diagramme de classes

L'application suit une architecture micro-services où chaque service métier applique **CQRS** (séparation
du côté commande — agrégats Axon — et du côté requête — projections JPA) et **Event Sourcing** (l'état des
agrégats est reconstruit à partir des événements stockés dans Axon Server).

- **Axon Server** joue à la fois le rôle de bus de messages (commandes, requêtes, événements) et d'Event Store.
- **Gateway** (Spring Cloud Gateway réactif) est le point d'entrée unique ; il route vers les services via
  `lb://NOM-SERVICE` grâce à **Eureka**.
- **Config Service** centralise la configuration commune (Eureka, Axon, H2, actuator).
- Le **chat-bot-service** utilise Spring AI ; il consomme, via le protocole **MCP**, les outils de lecture
  exposés par les services métier (MCP Server sur la partie requête).

Les diagrammes (architecture, séquence CQRS, diagramme de classes, machine à états) sont dans
`docs/ARCHITECTURE.md`.

![Architecture technique](captures/03-architecture.png)
![Diagramme de classes](captures/04-diagramme-classes.png)

## Q6. Services techniques

### config-service (Spring Cloud Config Server)
- `@EnableConfigServer`, port **8888**, profil `native` : les fichiers de configuration sont dans
  `config-service/src/main/resources/config-repo/`.
- `application.properties` (commun) : URL Eureka, Axon Server, sérialiseur Jackson, actuator.
- `beneficiaire-service.properties`, `virement-service.properties`, … : configuration propre à chaque service
  (base H2, règles métier paramétrables comme `virement.montant-minimum=100`).
- Chaque service importe la configuration avec
  `spring.config.import=optional:configserver:http://localhost:8888`.

![Config service : http://localhost:8888/virement-service/default](captures/10-config-service.png)

### discovery-service (Eureka Server)
- `@EnableEurekaServer`, port **8761** ; ne s'enregistre pas lui-même
  (`register-with-eureka=false`, `fetch-registry=false`).

![Tableau de bord Eureka avec les services enregistrés](captures/11-eureka.png)

### gateway-service (Spring Cloud Gateway réactif)
- Port **8080**, basé sur WebFlux (Netty).
- Routes statiques avec équilibrage de charge via Eureka :
  `/api/beneficiaires/** → lb://BENEFICIAIRE-SERVICE`, `/api/virements/** → lb://VIREMENT-SERVICE`,
  `/api/chat/** → lb://CHAT-BOT-SERVICE`.
- Routes dynamiques (`discovery.locator.enabled=true`) : `http://localhost:8080/VIREMENT-SERVICE/...`.
- CORS global pour le frontend React (`http://localhost:5173`).

![Gateway : routes (http://localhost:8080/actuator/gateway/routes)](captures/12-gateway-routes.png)
