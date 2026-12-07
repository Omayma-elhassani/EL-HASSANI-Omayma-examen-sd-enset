# Q2 — Architecture technique et diagramme de classes

## 1. Architecture technique

```mermaid
flowchart LR
    subgraph Clients
        WEB["Frontend React<br/>(Vite :5173)"]
        MOB["Client mobile"]
    end

    WEB -->|HTTP/JSON| GW
    MOB -->|HTTP/JSON| GW

    subgraph Technique["Services techniques (Spring Cloud)"]
        GW["gateway-service<br/>Spring Cloud Gateway réactif<br/>:8080"]
        DS["discovery-service<br/>Eureka Server<br/>:8761"]
        CS["config-service<br/>Spring Cloud Config<br/>:8888"]
    end

    subgraph Metier["Micro-services fonctionnels"]
        direction TB
        subgraph BEN["beneficiaire-service :8081"]
            BC["Command side<br/>BeneficiaireAggregate"]
            BQ["Query side<br/>H2 + MCP Server"]
        end
        subgraph VIR["virement-service :8082"]
            VC["Command side<br/>VirementAggregate"]
            VQ["Query side<br/>H2 + MCP Server"]
        end
        CB["chat-bot-service :8083<br/>Spring AI + MCP Client + LLM"]
    end

    AX[("Axon Server<br/>Event Store + Bus<br/>:8024 / :8124")]

    GW -->|lb://| BEN
    GW -->|lb://| VIR
    GW -->|lb://| CB

    BC -- "Commandes / Événements" --> AX
    AX -- "Événements" --> BQ
    VC -- "Commandes / Événements" --> AX
    AX -- "Événements" --> VQ

    CB -- "MCP (SSE) : outils lecture" --> BQ
    CB -- "MCP (SSE) : outils lecture" --> VQ

    BEN & VIR & CB & GW -. "enregistrement" .-> DS
    BEN & VIR & CB & GW & DS -. "configuration" .-> CS
```

| Composant | Technologie | Port | Rôle |
|---|---|---|---|
| `config-service` | Spring Cloud Config Server (profil `native`) | 8888 | Configuration centralisée (`config-repo/`) |
| `discovery-service` | Eureka Server | 8761 | Enregistrement / découverte des services |
| `gateway-service` | Spring Cloud Gateway (WebFlux, réactif) | 8080 | Point d'entrée unique, routage `lb://`, CORS |
| `beneficiaire-service` | Spring Boot + Axon + JPA/H2 + MCP Server | 8081 | CQRS/ES des bénéficiaires |
| `virement-service` | Spring Boot + Axon + JPA/H2 + MCP Server | 8082 | CQRS/ES des virements + machine à états |
| `chat-bot-service` | Spring AI (ChatClient) + MCP Client | 8083 | Assistant conversationnel |
| Axon Server | AxonIQ Axon Server | 8024 (UI) / 8124 (gRPC) | Bus de commandes/requêtes/événements + Event Store |
| `frontend` | React + Vite | 5173 | Interface web |
| `common-api` | Bibliothèque Java | — | Commandes, événements, requêtes, DTOs partagés |

### Flux CQRS / Event Sourcing (création d'un virement)

```mermaid
sequenceDiagram
    participant UI as React
    participant GW as Gateway
    participant CMD as VirementCommandController
    participant AGG as VirementAggregate
    participant AX as Axon Server (Event Store)
    participant PRJ as VirementEventHandler (projection)
    participant DB as H2 (modèle lecture)

    UI->>GW: POST /api/virements/commands/create
    GW->>CMD: lb://VIREMENT-SERVICE
    CMD->>AX: CreateVirementCommand
    AX->>AGG: @CommandHandler (montant > 100, solde suffisant)
    AGG->>AX: apply(VirementCreatedEvent) → stocké
    AX->>PRJ: VirementCreatedEvent
    PRJ->>DB: INSERT virement (PENDING)
    UI->>GW: GET /api/virements/queries
    GW->>DB: (QueryGateway → @QueryHandler)
```

## 2. Diagramme de classes global

```mermaid
classDiagram
    direction LR

    class TypePersonne { <<enumeration>> PHYSIQUE MORALE }
    class TypeVirement { <<enumeration>> NORMAL INSTANTANE }
    class StatutVirement {
        <<enumeration>>
        PENDING
        EXECUTED
        REJECTED
        CANCELED
        +transitionsAutorisees() Set
        +peutPasserA(StatutVirement) boolean
    }

    class Beneficiaire {
        <<Entity - modèle lecture>>
        -String id
        -String nom
        -String prenom
        -String rib
        -TypePersonne typePersonne
        -Date dateCreation
    }

    class Virement {
        <<Entity - modèle lecture>>
        -String id
        -String beneficiaireId
        -String ribSource
        -double montant
        -String description
        -Date date
        -TypeVirement type
        -StatutVirement statut
    }

    class VirementOperation {
        <<Entity - historique>>
        -Long id
        -Date date
        -StatutVirement ancienStatut
        -StatutVirement nouveauStatut
        -String motif
    }

    class BeneficiaireAggregate {
        <<Aggregate>>
        -String beneficiaireId
        -String nom
        -String prenom
        -String rib
        -TypePersonne typePersonne
        +handle(CreateBeneficiaireCommand)
        +handle(UpdateBeneficiaireCommand)
        +on(BeneficiaireCreatedEvent)
        +on(BeneficiaireUpdatedEvent)
        -ribValide(String) boolean
    }

    class VirementAggregate {
        <<Aggregate>>
        -String virementId
        -double montant
        -TypeVirement type
        -StatutVirement statut
        +handle(CreateVirementCommand)
        +handle(ChangeStatutVirementCommand)
        +on(VirementCreatedEvent)
        +on(VirementStatutChangedEvent)
        -soldeCompte(String) double
    }

    Beneficiaire "1" <-- "*" Virement : beneficiaireId
    Virement "1" *-- "*" VirementOperation : historique
    Beneficiaire --> TypePersonne
    Virement --> TypeVirement
    Virement --> StatutVirement
    BeneficiaireAggregate ..> Beneficiaire : événements → projection
    VirementAggregate ..> Virement : événements → projection

    class CreateBeneficiaireCommand
    class UpdateBeneficiaireCommand
    class CreateVirementCommand
    class ChangeStatutVirementCommand
    class BeneficiaireCreatedEvent
    class BeneficiaireUpdatedEvent
    class VirementCreatedEvent
    class VirementStatutChangedEvent

    CreateBeneficiaireCommand ..> BeneficiaireAggregate
    UpdateBeneficiaireCommand ..> BeneficiaireAggregate
    BeneficiaireAggregate ..> BeneficiaireCreatedEvent : apply
    BeneficiaireAggregate ..> BeneficiaireUpdatedEvent : apply
    CreateVirementCommand ..> VirementAggregate
    ChangeStatutVirementCommand ..> VirementAggregate
    VirementAggregate ..> VirementCreatedEvent : apply
    VirementAggregate ..> VirementStatutChangedEvent : apply
```

### Machine à états d'un virement

```mermaid
stateDiagram-v2
    [*] --> PENDING : création (NORMAL)
    [*] --> EXECUTED : création (INSTANTANE)
    PENDING --> EXECUTED : exécuter
    PENDING --> REJECTED : rejeter (motif)
    PENDING --> CANCELED : annuler (client)
    EXECUTED --> [*]
    REJECTED --> [*]
    CANCELED --> [*]
```

Un virement instantané passe par `PENDING` puis est immédiatement exécuté (deux événements sont émis :
`VirementCreatedEvent` puis `VirementStatutChangedEvent(PENDING → EXECUTED)`).
Toute autre transition (par exemple `EXECUTED → CANCELED`) est refusée par l'agrégat.
