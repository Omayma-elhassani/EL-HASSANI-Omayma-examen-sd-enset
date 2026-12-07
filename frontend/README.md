# Frontend React (Vite)

```bash
npm install
npm run dev      # http://localhost:5173
```
Les appels `/api/**` sont redirigés (proxy Vite) vers la passerelle `gateway-service` (http://localhost:8080),
qui route vers les micro-services enregistrés dans Eureka.

Pages : Bénéficiaires (liste, recherche, création, modification), Virements (création, filtres par statut,
exécuter / rejeter / annuler, historique), Assistant (chatbot MCP).
