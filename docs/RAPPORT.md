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

## Q3. Service de gestion des bénéficiaires (CQRS + Event Sourcing)

### Organisation du module `beneficiaire-service`

| Couche | Classe | Rôle |
|---|---|---|
| Commande | `BeneficiaireCommandController` | `POST /api/beneficiaires/commands`, `PUT /api/beneficiaires/commands/{id}`, `GET /api/beneficiaires/commands/eventStore/{id}` |
| Commande | `BeneficiaireAggregate` (`@Aggregate`) | Vérifie les règles métier puis émet les événements (`apply`) |
| Événements | `BeneficiaireCreatedEvent`, `BeneficiaireUpdatedEvent` (common-api) | Stockés dans l'Event Store d'Axon Server |
| Requête | `BeneficiaireEventHandler` | Projection : met à jour la table `BENEFICIAIRE` (H2) |
| Requête | `BeneficiaireQueryHandler` (`@QueryHandler`) | Répond aux requêtes `GetAllBeneficiairesQuery`, `GetBeneficiaireByIdQuery` |
| Requête | `BeneficiaireQueryController` | `GET /api/beneficiaires/queries[?motCle=]`, `GET /api/beneficiaires/queries/{id}` via `QueryGateway` |
| MCP | `BeneficiaireMcpTools` | Outils `listerBeneficiaires`, `consulterBeneficiaire` exposés au chatbot |

### Règles métier vérifiées à la création / modification
- nom obligatoire, type de personne obligatoire (`PHYSIQUE` ou `MORALE`) ;
- prénom obligatoire pour une personne physique ;
- **validité du RIB** : la méthode privée `ribValide(String)` de l'agrégat **simule l'appel au service REST de
  validation** : RIB marocain de 24 chiffres (banque 3 + ville 3 + compte 16 + clé 2) dont la valeur numérique
  doit être divisible par 97 (contrôle de la clé RIB).

Exemples : `011780000012345678901296` (valide), `011780000012345678901297` (clé fausse → rejet).

### Event Sourcing
L'état de l'agrégat n'est pas stocké : il est reconstruit en rejouant les événements par les méthodes
`@EventSourcingHandler`. L'endpoint `/eventStore/{id}` affiche la suite des événements d'un bénéficiaire.

### Tests
Tests unitaires `BeneficiaireAggregateTest` (fixture Axon given/when/then) : création valide, personne morale
sans prénom, RIB à clé fausse, RIB de mauvaise longueur, personne physique sans prénom, modification.

![Tests unitaires de l'agrégat bénéficiaire (IntelliJ)](captures/20-tests-beneficiaire.png)
![Swagger : création d'un bénéficiaire valide](captures/21-beneficiaire-create-ok.png)
![Swagger : RIB invalide rejeté (HTTP 400)](captures/22-beneficiaire-rib-invalide.png)
![Liste des bénéficiaires (côté requête)](captures/23-beneficiaire-queries.png)
![Event Store d'un bénéficiaire](captures/24-beneficiaire-eventstore.png)
![Axon Server : événements stockés](captures/25-axon-server-events.png)

## Q4. Service de gestion des virements (CQRS + Event Sourcing)

### Organisation du module `virement-service` (port 8092)

| Couche | Classe | Rôle |
|---|---|---|
| Commande | `VirementCommandController` | `POST /api/virements/commands`, `PUT /{id}/statut`, `PUT /{id}/executer`, `PUT /{id}/rejeter?motif=`, `PUT /{id}/annuler`, `GET /eventStore/{id}` |
| Commande | `VirementAggregate` (`@Aggregate`) | Vérifie les règles métier et la machine à états, puis émet les événements |
| Événements | `VirementCreatedEvent`, `VirementStatutChangedEvent` | Stockés dans l'Event Store (Axon Server) |
| Requête | `VirementEventHandler` | Projection vers les tables `VIREMENT` et `VIREMENT_OPERATION` (historique) |
| Requête | `VirementQueryHandler` / `VirementQueryController` | `GET /api/virements/queries[?statut=]`, `/{id}`, `/beneficiaire/{id}`, `/{id}/historique` |
| MCP | `VirementMcpTools` | Outils `listerVirements`, `consulterVirement`, `virementsParBeneficiaire`, `historiqueVirement` |

### Règles métier à la création
- le montant doit être **strictement supérieur à 100 DH** (`MontantInvalideException` sinon) ;
- le **solde du compte source doit couvrir le montant** : la méthode privée `soldeCompte(rib)` simule l'appel au
  service REST des comptes (solde simulé : 50 000 DH) → `SoldeInsuffisantException` sinon ;
- le RIB source doit comporter 24 chiffres, le type (NORMAL / INSTANTANE) est obligatoire ;
- le bénéficiaire doit exister : le contrôleur envoie une requête Axon `GetBeneficiaireByIdQuery`, traitée par
  `beneficiaire-service` (communication inter-services via Axon Server).

### Transitions d'état autorisées

| Depuis \ Vers | PENDING | EXECUTED | REJECTED | CANCELED |
|---|---|---|---|---|
| **PENDING** | ✗ | ✓ (solde revérifié) | ✓ (motif obligatoire) | ✓ |
| **EXECUTED** | ✗ | ✗ | ✗ | ✗ |
| **REJECTED** | ✗ | ✗ | ✗ | ✗ |
| **CANCELED** | ✗ | ✗ | ✗ | ✗ |

- Un virement **NORMAL** est créé à l'état `PENDING`.
- Un virement **INSTANTANE** est créé puis exécuté immédiatement (deux événements : création puis `PENDING → EXECUTED`).
- Les transitions sont définies dans l'énumération `StatutVirement.transitionsAutorisees()` et contrôlées par
  l'agrégat (`TransitionInvalideException`).

![Machine à états d'un virement](captures/04b-machine-etats-virement.png)

### Tests
- `VirementAggregateTest` (14 tests) : création normale, instantanée, montant = 100, montant < 100, solde
  insuffisant, RIB invalide, transitions autorisées (EXECUTED, REJECTED, CANCELED), rejet sans motif, transitions
  interdites (EXECUTED → CANCELED, CANCELED → EXECUTED, REJECTED → PENDING, PENDING → PENDING).
- `StatutVirementTest` : test paramétré de la matrice complète des 16 transitions.

![Tests unitaires du service virement](captures/30-tests-virement.png)
![Création d'un virement NORMAL (PENDING)](captures/31-virement-create.png)
![Montant ≤ 100 DH refusé](captures/32-virement-montant-invalide.png)
![Solde insuffisant](captures/33-virement-solde-insuffisant.png)
![Exécution d'un virement PENDING](captures/34-virement-executer.png)
![Transition interdite EXECUTED → CANCELED](captures/35-virement-transition-interdite.png)
![Historique des états d'un virement](captures/36-virement-historique.png)
![Event Store d'un virement](captures/37-virement-eventstore.png)

## Q5. Assistant conversationnel (chat-bot-service + MCP)

### Principe
Le protocole **MCP (Model Context Protocol)** permet à un LLM d'utiliser des « outils » exposés par des serveurs.
- **Serveurs MCP** : `beneficiaire-service` et `virement-service` exposent, via `spring-ai-starter-mcp-server-webmvc`
  (transport SSE, endpoint `/sse`), des méthodes annotées `@Tool` qui interrogent **uniquement la partie lecture**
  (QueryGateway → `@QueryHandler`).
- **Client MCP** : `chat-bot-service` (port 8093) utilise `spring-ai-starter-mcp-client`. Au démarrage il se connecte aux
  deux serveurs, découvre leurs outils et les fournit au `ChatClient` de Spring AI (`defaultToolCallbacks`).
- **LLM** : OpenAI `gpt-4o-mini` (configurable : toute API compatible OpenAI, ex. Ollama).
- **Mémoire** : `MessageChatMemoryAdvisor` (20 derniers messages par `conversationId`).

| Serveur MCP | Outils exposés |
|---|---|
| beneficiaire-service | `listerBeneficiaires(motCle)`, `consulterBeneficiaire(id)` |
| virement-service | `listerVirements(statut)`, `consulterVirement(id)`, `virementsParBeneficiaire(beneficiaireId)`, `historiqueVirement(id)` |

### Endpoints
- `POST /api/chat` `{"message": "...", "conversationId": "..."}` → réponse de l'assistant
- `GET /api/chat?question=...`
- `GET /api/chat/tools` → liste des outils découverts via MCP

### Sécurité de la clé API
La clé OpenAI n'est jamais versionnée : elle est lue depuis la variable d'environnement `OPENAI_API_KEY` ou depuis
un fichier local `secrets.properties` exclu par `.gitignore`.

![Outils MCP découverts par le chatbot](captures/40-chatbot-tools.png)
![Question : liste de mes bénéficiaires](captures/41-chatbot-beneficiaires.png)
![Question : virements en attente / montant total](captures/42-chatbot-virements.png)
![Question : historique d'un virement](captures/43-chatbot-historique.png)

## Q7. Interface web (React)

Application **React 18 + Vite** (`frontend/`), stylée avec Bootstrap 5 et Bootstrap Icons, routage `react-router-dom`.
Toutes les requêtes `/api/**` passent par le **proxy Vite → gateway-service (8080)**, qui route vers les services
découverts dans Eureka (`lb://BENEFICIAIRE-SERVICE`, `lb://VIREMENT-SERVICE`, `lb://CHAT-BOT-SERVICE`).

| Page | Fonctionnalités | Endpoints utilisés (via la gateway) |
|---|---|---|
| Bénéficiaires | liste, recherche par mot clé, création (contrôle RIB côté serveur), modification | `GET /api/beneficiaires/queries`, `POST /api/beneficiaires/commands`, `PUT /api/beneficiaires/commands/{id}` |
| Virements | création (sélection du bénéficiaire, type normal / instantané), filtre par statut, statistiques, actions Exécuter / Rejeter / Annuler (uniquement si PENDING), historique des états | `GET /api/virements/queries`, `POST /api/virements/commands`, `PUT /{id}/executer|rejeter|annuler`, `GET /{id}/historique` |
| Assistant | fenêtre de chat, suggestions de questions, réponses en Markdown (tableaux) | `POST /api/chat` |

Le modèle de lecture étant mis à jour de manière asynchrone (projection CQRS), l'interface recharge la liste
~600 ms après chaque commande.

![Page Bénéficiaires](captures/50-front-beneficiaires.png)
![Erreur RIB invalide affichée dans l'interface](captures/51-front-rib-invalide.png)
![Page Virements](captures/52-front-virements.png)
![Historique d'un virement](captures/53-front-historique.png)
![Assistant conversationnel](captures/54-front-chatbot.png)
![Eureka : services enregistrés](captures/11-eureka.png)
